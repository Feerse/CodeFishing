package com.example.codefishing.core.audio

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.annotation.RawRes
import com.example.codefishing.R
import com.example.codefishing.core.data.AudioStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import kotlin.random.Random

/**
 * Efek suara. Berkas ada di app/src/main/res/raw dan dicatat di assets-source/audio.
 * Pemetaan peristiwa -> suara adalah USUL awal, boleh diubah tim lewat enum ini saja.
 */
enum class Sfx(@RawRes val res: Int) {
    /** Klik tombol biasa. */
    Klik(R.raw.sfx_klik_1),
    /** Buka/tutup drawer hamburger dan tombol utama (Mulai Main, Lanjutkan). */
    KlikUtama(R.raw.sfx_klik_2),
    /** Jawaban kuis benar. */
    Benar(R.raw.sfx_benar),
    /** Jawaban kuis salah (umpan berkurang). */
    Salah(R.raw.sfx_salah_1),
    /** Stage gagal / umpan habis. */
    Gagal(R.raw.sfx_salah_2),
    /** Kode Sandbox error. */
    KodeError(R.raw.sfx_error),
    /** Lempar kail di Sandbox dan animasi kuis. */
    Cipratan(R.raw.sfx_cipratan),
    /** Ikan baru didapat (toast). */
    IkanBaru(R.raw.sfx_sukses_4),
    /** Misi Sandbox selesai (1 bintang). */
    Sukses1Bintang(R.raw.sfx_sukses_2),
    /** Stage lulus. */
    StageLulus(R.raw.sfx_sukses_1),
    /** Misi 3 bintang dan Boss lulus. */
    Sukses3Bintang(R.raw.sfx_sukses_3),
}

/**
 * Musik latar.
 *
 * Empat trek musik baru sudah dipotong ke 100 detik dengan sambungan loop yang di-crossfade, lalu
 * dikodekan ulang ke AAC 96 kbps: satu berkas ±1,2 MB. Berkas aslinya 2,3-3 menit pada 192 kbps
 * (3-4 MB per trek) — terlalu berat untuk dibawa utuh. Sambungan loop dibuat dengan menyilangkan
 * 2 detik ekor ke 2 detik kepala, jadi titik ulangnya tidak terdengar sebagai potongan.
 *
 * Trek [Akuarium] berbeda jenis: itu ambience gelembung dan air, bukan lagu. Ia diproses dengan
 * cara yang sama (30 detik, loop mulus) tetapi diputar lebih pelan lewat [volume].
 *
 * [acak] menandai trek yang boleh mulai dari posisi acak supaya tiap sesi tidak selalu dibuka
 * dengan kalimat musik yang sama. Trek boss sengaja mulai dari awal agar pembukaannya selalu
 * terasa sama.
 */
enum class Bgm(
    @RawRes val res: Int,
    val label: String,
    val acak: Boolean = false,
    /**
     * Pengali volume trek. Ambience (gelembung, ombak) bukan musik: kalau diputar sekeras lagu,
     * ia justru jadi bunyi latar yang mengganggu. 0,55 membuatnya terdengar seperti ruangan,
     * bukan seperti lagu.
     */
    val volume: Float = 1f,
    /**
     * Apakah trek boleh dipilih pemain di Pengaturan. Ambience akuarium tidak masuk daftar karena
     * ia terikat ke layarnya sendiri: layar Akuarium selalu memakainya otomatis.
     */
    val pilihan: Boolean = true,
) {
    /** Trek lama aplikasi (130 detik), tetap disediakan sebagai pilihan "Laut". */
    Laut(R.raw.bgm_umum, "Laut"),

    /** Piano romantis — Blooming Melody (Keys Of Moon). */
    Piano(R.raw.bgm_piano, "Piano", acak = true),

    /** Orkestra klasik — The Huntress (Justin Allan Arnold). */
    Klasik(R.raw.bgm_klasik, "Klasik", acak = true),

    /** Musik Jepang lembut — Yugen (Keys Of Moon). */
    Jepang(R.raw.bgm_jepang, "Jepang", acak = true),

    /**
     * Musik perang — Endless Storm (Makai Symphony). Terikat ke layar Boss dan dipakai otomatis di
     * sana, jadi tidak muncul sebagai pilihan pemain.
     */
    Badai(R.raw.bgm_badai, "Badai", pilihan = false),

    /**
     * Ambience akuarium: gelembung dan air, tanpa melodi. Ini bukan musik, jadi ia tetap enak
     * didengar berulang kali — dan sengaja diputar lebih pelan daripada trek lain. Terikat ke
     * layar Akuarium dan dipakai otomatis di sana, jadi tidak muncul sebagai pilihan pemain.
     */
    Akuarium(R.raw.bgm_aquarium, "Akuarium", volume = 0.55f, pilihan = false),
}

/**
 * Pemutar efek suara dan musik latar.
 *
 * Kebijakan yang dijaga di sini:
 * - Hanya ada satu sumber pengaturan: [AudioStore]. Kelas ini tidak menyimpan saklar sendiri.
 * - Musik berbunyi bila saklar musik menyala, aplikasi di depan, dan audio focus dipegang.
 * - Tiap layar boleh memakai lagu utama pilihan pemain (`null`) atau trek tetap seperti tema
 *   peta, Badai di Boss, dan ambience Akuarium.
 * - Semua perubahan volume memakai satu jalur: volume dasar per lapisan × [faktorRedam], di-fade
 *   halus dengan [Handler]. Tidak ada `Thread.sleep` di thread kerja, jadi pindah layar beruntun
 *   tidak menumpuk antrean.
 * - Pergantian trek memakai debounce singkat lalu crossfade dua pemutar, sehingga trek lama tetap
 *   berbunyi sampai trek baru siap — tidak ada jeda hening di antara layar.
 * - Audio focus dan kabel headset dicabut ikut menghentikan musik.
 */
class AudioManager(context: Context, private val store: AudioStore) {
    private val appContext = context.applicationContext

    private val pool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()

    private val ids = HashMap<Sfx, Int>()
    private val siap: MutableSet<Int> = ConcurrentHashMap.newKeySet()

    // Hanya pembuatan/pembebasan MediaPlayer yang berat; fade dan keputusan state berjalan di main.
    private val pekerja: ExecutorService = Executors.newSingleThreadExecutor { r ->
        Thread(r, "audio-bgm").apply { isDaemon = true }
    }
    private val main = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    /**
     * Semua pemutar yang masih hidup. Elemen terakhir yang tidak [Lapisan.keluar] adalah trek
     * yang sedang dituju; elemen sebelumnya boleh masih memudar keluar saat crossfade. Daftar ini
     * hanya disentuh di main thread, jadi tidak perlu sinkronisasi.
     */
    private val lapisan = ArrayList<Lapisan>()

    /**
     * Trek yang sedang dituju layar. Bisa berbeda dari berkas yang benar-benar diputar saat trek
     * pilihan gagal didekode dan jatuh ke Piano, jadi perbandingan memakai nilai ini.
     */
    private var trekAktif: Bgm? = null

    /** Trek yang sedang dimuat/diminta. Mencegah permintaan beruntun memuat trek yang sama. */
    private var trekDiminta: Bgm? = null

    /** Pengali sementara dari ducking / focus loss. 1 = normal. */
    private var faktorRedam = 1f

    private var redamKembali: Runnable? = null
    private var debounceTrek: Runnable? = null
    private var tokenTrek = 0

    /**
     * Trek tetap untuk layar saat ini (tema peta, Badai di Boss, ambience di Akuarium).
     * `null` berarti layar memakai lagu utama pilihan pemain.
     */
    @Volatile private var laguLayar: Bgm? = null

    /** Aplikasi sedang di depan. */
    @Volatile private var hidup = true

    private var fokusAudio = false
    private var sudahRelease = false

    private val sistemAudio =
        appContext.getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager

    private val fokusListener =
        android.media.AudioManager.OnAudioFocusChangeListener { perubahan ->
            main.post { tanganiFokus(perubahan) }
        }

    private val permintaanFokus = AudioFocusRequest.Builder(android.media.AudioManager.AUDIOFOCUS_GAIN)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build(),
        )
        .setOnAudioFocusChangeListener(fokusListener)
        .setWillPauseWhenDucked(false)
        .build()

    private val penerimaBerisik = object : BroadcastReceiver() {
        override fun onReceive(c: Context?, i: Intent?) {
            if (i?.action == android.media.AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                // Headset dicabut: jangan paksa pemain mendengar lewat speaker.
                main.post { hentikan() }
            }
        }
    }

    init {
        pool.setOnLoadCompleteListener { _, id, status -> if (status == 0) siap.add(id) }
        Sfx.entries.forEach { ids[it] = pool.load(appContext, it.res, 1) }
        daftarkanPenerimaBerisik()
        // AudioManager sendiri yang bereaksi ke pengaturan, jadi layar tidak perlu memanggil apa pun
        // saat pemain mengubah saklar, lagu, atau volume.
        scope.launch { store.musikOn.collect { perbarui() } }
        scope.launch { store.lagu.collect { perbarui() } }
        scope.launch { store.volume.collect { perbaruiVolume() } }
    }

    fun play(sfx: Sfx) {
        if (!store.sfxAktif) return
        val id = ids[sfx] ?: return
        if (id in siap) pool.play(id, 1f, 1f, 1, 0, 1f)
        if (sfx in SFX_PENTING) redamSesaat()
    }

    /**
     * Dipanggil layar saat berpindah. [lagu] `null` berarti layar memakai lagu utama; selain itu
     * trek tetap (tema peta, Badai di Boss, ambience di Akuarium).
     *
     * Pergantian trek ditunda sebentar di [jadwalkanGanti], jadi menjelajah Peta <-> Home dengan
     * cepat tidak memicu puluhan muat ulang; trek lama tetap berbunyi sampai layar benar-benar
     * menetap, lalu trek baru masuk lewat crossfade.
     */
    fun setLayarMusik(lagu: Bgm?) {
        if (laguLayar == lagu) return
        laguLayar = lagu
        perbarui()
    }

    /** Dipanggil dari `Activity.onStart`. */
    fun onAppStart() {
        hidup = true
        perbarui()
    }

    /** Dipanggil dari `Activity.onStop`. */
    fun onAppStop() {
        hidup = false
        hentikan()
        lepasFokus()
    }

    fun release() {
        if (sudahRelease) return
        sudahRelease = true
        scope.cancel()
        main.removeCallbacksAndMessages(null)
        redamKembali = null
        debounceTrek = null
        val semua = lapisan.toList()
        lapisan.clear()
        trekAktif = null
        trekDiminta = null
        semua.forEach { l -> pekerja.execute { runCatching { l.player.release() } } }
        pekerja.shutdown()
        lepasFokus()
        runCatching { appContext.unregisterReceiver(penerimaBerisik) }
        pool.release()
    }

    // --- Musik ---------------------------------------------------------------------------------

    /** Satu pintu masuk untuk semua perubahan: saklar, lagu, layar, dan lifecycle. */
    private fun perbarui() {
        if (sudahRelease) return
        // Trek tetap layar (tema peta/Boss/Akuarium) menang atas lagu utama. Saklar musik tetap
        // satu-satunya cara mematikan BGM di layar mana pun.
        val trek = laguLayar ?: store.laguSekarang
        val target = if (hidup && store.musikAktif) trek else null
        if (target == null) {
            hentikan()
            return
        }
        if (!mintaFokus()) {
            hentikan()
            return
        }
        val sekarang = lapisan.lastOrNull { !it.keluar }
        if (sekarang != null && trekAktif == target) {
            pekerja.execute { runCatching { if (!sekarang.player.isPlaying) sekarang.player.start() } }
            sekarang.dasar = store.volumeSekarang * sekarang.trek.volume
            fadeLapisan(sekarang, volumeTarget(sekarang), 200)
            return
        }
        // Sudah ada permintaan muat untuk trek yang sama; jangan reset pemutar berkali-kali
        // hanya karena saklar, pilihan lagu, dan lifecycle memanggil perbarui() beruntun.
        if (trekDiminta == target) return
        jadwalkanGanti(target)
    }

    /** Volume berubah dari slider: terapkan tanpa memuat ulang trek. */
    private fun perbaruiVolume() {
        lapisan.forEach { l ->
            l.dasar = store.volumeSekarang * l.trek.volume
            fadeLapisan(l, volumeTarget(l), 120)
        }
    }

    private fun volumeTarget(l: Lapisan): Float = (l.dasar * faktorRedam).coerceIn(0f, 1f)

    /**
     * Menunda pergantian trek sedikit. Selama pemain masih berpindah cepat, permintaan baru
     * membatalkan yang lama dan trek yang sedang berbunyi tidak disentuh sama sekali.
     */
    private fun jadwalkanGanti(target: Bgm) {
        debounceTrek?.let { main.removeCallbacks(it) }
        val baru = Runnable {
            debounceTrek = null
            if (sudahRelease || !hidup || !store.musikAktif) return@Runnable
            if ((laguLayar ?: store.laguSekarang) != target) return@Runnable
            gantiTrek(target)
        }
        debounceTrek = baru
        // Muat pertama tidak perlu ditunda; hanya pergantian saat sudah ada musik yang berbunyi.
        val adaMusik = lapisan.any { !it.keluar }
        main.postDelayed(baru, if (adaMusik) JEDA_GANTI_MS else 0L)
    }

    /**
     * Memuat trek baru di latar sambil trek lama tetap berbunyi, lalu menyeberangkan volume
     * keduanya. Tidak ada jendela hening seperti pada pola fade-out -> muat -> fade-in.
     */
    private fun gantiTrek(target: Bgm) {
        val token = ++tokenTrek
        trekDiminta = target
        pekerja.execute {
            val hasil = buatPemutar(target)
            main.post {
                if (token != tokenTrek || sudahRelease) {
                    if (trekDiminta == target) trekDiminta = null
                    hasil?.player?.release()
                    return@post
                }
                if (hasil == null) {
                    trekDiminta = null
                    return@post
                }
                // Trek lama tidak dipotong: ia hanya ditandai keluar dan memudar sambil trek baru
                // naik. Bila pengguna berpindah lagi, crossfade berikutnya mengambil alih sisanya.
                val lama = lapisan.filter { !it.keluar }
                lama.forEach { it.keluar = true }
                val baru = Lapisan(hasil.player, hasil.trek).apply {
                    dasar = store.volumeSekarang * hasil.trek.volume
                }
                lapisan.add(baru)
                trekAktif = target
                trekDiminta = null
                runCatching {
                    hasil.player.setVolume(0f, 0f)
                    hasil.player.start()
                }
                fadeLapisan(baru, volumeTarget(baru), CROSSFADE_MS)
                lama.forEach { l -> fadeLapisan(l, 0f, CROSSFADE_MS) { lepasLapisan(l) } }
            }
        }
    }

    private fun hentikan() {
        // Batalkan pergantian trek yang belum selesai.
        tokenTrek++
        trekDiminta = null
        debounceTrek?.let { main.removeCallbacks(it) }
        debounceTrek = null
        if (lapisan.isEmpty()) return
        // Pemutar aktif hanya dijeda (bukan dilepas) supaya bisa lanjut dari posisi yang sama
        // ketika aplikasi kembali ke depan. Pemutar yang sedang crossfade keluar dilepas.
        lapisan.toList().forEach { l ->
            fadeLapisan(l, 0f, 160) {
                runCatching { if (l.player.isPlaying) l.player.pause() }
                if (l.keluar) lepasLapisan(l)
            }
        }
    }

    /**
     * Fade satu lapisan ke [target]. Selalu dipanggil di main thread. Fade sebelumnya pada
     * lapisan yang sama dibatalkan, jadi perubahan beruntun tidak menumpuk.
     */
    private fun fadeLapisan(l: Lapisan, target: Float, durasiMs: Long, setelah: (() -> Unit)? = null) {
        l.fade?.let { main.removeCallbacks(it) }
        l.fade = null
        val dari = l.terpasang
        val langkah = 16L
        val total = durasiMs.coerceAtLeast(langkah)
        val mulai = SystemClock.uptimeMillis()
        lateinit var r: Runnable
        r = Runnable {
            val t = ((SystemClock.uptimeMillis() - mulai).toFloat() / total).coerceIn(0f, 1f)
            val v = dari + (target - dari) * t
            l.terpasang = v
            runCatching { l.player.setVolume(v, v) }
            if (t < 1f) {
                main.postDelayed(r, langkah)
            } else {
                if (l.fade === r) l.fade = null
                setelah?.invoke()
            }
        }
        l.fade = r
        main.postDelayed(r, langkah)
    }

    private fun lepasLapisan(l: Lapisan) {
        l.fade?.let { main.removeCallbacks(it) }
        l.fade = null
        lapisan.remove(l)
        pekerja.execute { runCatching { l.player.release() } }
    }

    /** Redam musik sesaat supaya efek suara penting terdengar jelas. */
    private fun redamSesaat() {
        main.post {
            if (sudahRelease || lapisan.none { !it.keluar }) return@post
            redamKembali?.let { main.removeCallbacks(it) }
            faktorRedam = 0.30f
            fadeSemua(90)
            val kembali = Runnable {
                if (sudahRelease) return@Runnable
                faktorRedam = 1f
                fadeSemua(220)
            }
            redamKembali = kembali
            main.postDelayed(kembali, 320)
        }
    }

    /** Fade setiap lapisan ke volume targetnya saat ini (dipakai ducking dan focus loss). */
    private fun fadeSemua(durasiMs: Long) {
        lapisan.forEach { l -> fadeLapisan(l, volumeTarget(l), durasiMs) }
    }

    // --- Fokus audio & headset -----------------------------------------------------------------

    private fun mintaFokus(): Boolean {
        if (fokusAudio) return true
        val hasil = sistemAudio.requestAudioFocus(permintaanFokus)
        fokusAudio = hasil == android.media.AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        return fokusAudio
    }

    private fun lepasFokus() {
        if (!fokusAudio) return
        sistemAudio.abandonAudioFocusRequest(permintaanFokus)
        fokusAudio = false
    }

    private fun tanganiFokus(perubahan: Int) {
        when (perubahan) {
            android.media.AudioManager.AUDIOFOCUS_LOSS -> {
                fokusAudio = false
                hentikan()
            }
            android.media.AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> hentikan()
            android.media.AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                faktorRedam = 0.30f
                fadeSemua(150)
            }
            android.media.AudioManager.AUDIOFOCUS_GAIN -> {
                faktorRedam = 1f
                fokusAudio = true
                perbarui()
            }
        }
    }

    @Suppress("UnspecifiedRegisterReceiverFlag")
    private fun daftarkanPenerimaBerisik() {
        val filter = IntentFilter(android.media.AudioManager.ACTION_AUDIO_BECOMING_NOISY)
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                appContext.registerReceiver(penerimaBerisik, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                appContext.registerReceiver(penerimaBerisik, filter)
            }
        }
    }

    // --- Pemuat trek ---------------------------------------------------------------------------

    private data class Pemutar(val player: MediaPlayer, val trek: Bgm)

    /**
     * Satu pemutar yang sedang hidup. [dasar] adalah volume setelah pengali trek; [terpasang]
     * adalah volume yang benar-benar dipasang saat ini (termasuk ducking) dan menjadi titik awal
     * fade berikutnya. [keluar] menandai pemutar yang sedang crossfade keluar lalu dilepas.
     */
    private class Lapisan(val player: MediaPlayer, val trek: Bgm) {
        var dasar = 0f
        var terpasang = 0f
        var fade: Runnable? = null
        var keluar = false
    }

    /** Membuat pemutar; bila trek pilihan gagal didekode, jatuh ke Piano sekali. */
    private fun buatPemutar(track: Bgm): Pemutar? {
        cobaBuat(track)?.let { return Pemutar(it, track) }
        if (track != Bgm.Piano) cobaBuat(Bgm.Piano)?.let { return Pemutar(it, Bgm.Piano) }
        return null
    }

    private fun cobaBuat(track: Bgm): MediaPlayer? = runCatching {
        MediaPlayer.create(appContext, track.res)?.apply {
            isLooping = true
            setVolume(0f, 0f)
            if (track.acak) {
                // Mulai dari posisi acak supaya sesi berikutnya tidak selalu dibuka dengan kalimat
                // musik yang sama. Dibatasi 60 detik pertama agar tidak melompat ke bagian yang
                // jelas terasa seperti "pertengahan lagu".
                val durasi = duration
                if (durasi > 65_000) seekTo(Random.nextInt(1_000, 60_000))
            }
        }
    }.getOrNull()

    private companion object {
        /**
         * Jeda sebelum trek benar-benar diganti. Cukup panjang untuk menelan transisi cepat
         * antar-layar, cukup pendek agar perpindahan yang disengaja tetap terasa responsif.
         */
        const val JEDA_GANTI_MS = 280L

        /** Lama crossfade antara trek lama dan baru. */
        const val CROSSFADE_MS = 520L

        /** Efek yang menandakan hasil penting, jadi musiknya direndam sebentar. */
        val SFX_PENTING = setOf(
            Sfx.Benar,
            Sfx.Salah,
            Sfx.Gagal,
            Sfx.IkanBaru,
            Sfx.Sukses1Bintang,
            Sfx.Sukses3Bintang,
            Sfx.StageLulus,
        )
    }
}
