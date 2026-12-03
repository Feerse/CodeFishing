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
 * - Semua perubahan volume memakai satu jalur: [volumeDasar] × [faktorRedam], di-fade halus
 *   dengan [Handler]. Tidak ada `Thread.sleep` di thread kerja, jadi pindah layar beruntun tidak
 *   menumpuk antrean.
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

    private var bgm: MediaPlayer? = null
    private var trekDimuat: Bgm? = null

    /** Trek yang sedang dimuat/diminta. Mencegah permintaan beruntun memuat trek yang sama. */
    private var trekDiminta: Bgm? = null

    /** Volume trek setelah pengali per trek (mis. ambience akuarium 0,55). */
    private var volumeDasar = 0f

    /** Pengali sementara dari ducking / focus loss. 1 = normal. */
    private var faktorRedam = 1f

    /** Nilai volume yang terakhir benar-benar dipasang ke pemutar; titik awal fade berikutnya. */
    private var volumeTerpasang = 0f

    private var fadeRunnable: Runnable? = null
    private var redamKembali: Runnable? = null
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
        fadeRunnable = null
        redamKembali = null
        val p = bgm
        bgm = null
        trekDimuat = null
        trekDiminta = null
        pekerja.execute { runCatching { p?.release() } }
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
        if (trekDimuat == target && bgm != null) {
            val p = bgm
            pekerja.execute { runCatching { p?.let { if (!it.isPlaying) it.start() } } }
            fadeKe(volumeTarget(), 200)
            return
        }
        // Sudah ada permintaan muat untuk trek yang sama; jangan reset pemutar berkali-kali
        // hanya karena saklar, pilihan lagu, dan lifecycle memanggil perbarui() beruntun.
        if (trekDiminta == target) return
        gantiTrek(target)
    }

    /** Volume berubah dari slider: terapkan tanpa memuat ulang trek. */
    private fun perbaruiVolume() {
        if (trekDimuat != null) {
            volumeDasar = store.volumeSekarang * (trekDimuat?.volume ?: 1f)
        }
        fadeKe(volumeTarget(), 120)
    }

    private fun volumeTarget(): Float = (volumeDasar * faktorRedam).coerceIn(0f, 1f)

    private fun gantiTrek(target: Bgm) {
        val token = ++tokenTrek
        trekDiminta = target
        val lama = bgm
        fadeKe(0f, 140)
        // Muat trek setelah fade-out, tetapi lewat antrean sendiri: fade lain (mis. ducking efek
        // suara) tidak boleh membatalkan pemuatan seperti kalau digantungkan pada fadeKe(setelah).
        val tunda = if (lama != null) 140L else 0L
        main.postDelayed({
            if (token != tokenTrek || sudahRelease) return@postDelayed
            pekerja.execute {
                val hasil = buatPemutar(target)
                main.post {
                    if (token != tokenTrek || sudahRelease) {
                        hasil?.player?.release()
                        return@post
                    }
                    runCatching { lama?.release() }
                    bgm = hasil?.player
                    trekDimuat = hasil?.trek
                    if (hasil == null) {
                        trekDiminta = null
                        volumeDasar = 0f
                        volumeTerpasang = 0f
                        return@post
                    }
                    volumeDasar = store.volumeSekarang * hasil.trek.volume
                    volumeTerpasang = 0f
                    runCatching {
                        hasil.player.setVolume(0f, 0f)
                        hasil.player.start()
                    }
                    fadeKe(volumeTarget(), 240)
                }
            }
        }, tunda)
    }

    private fun hentikan() {
        // Batalkan pergantian trek yang belum selesai.
        tokenTrek++
        trekDiminta = null
        val p = bgm ?: return
        fadeKe(0f, 160) {
            pekerja.execute { runCatching { if (p.isPlaying) p.pause() } }
        }
    }

    /**
     * Fade [bgm] ke [target]. Selalu dipanggil di main thread. Fade sebelumnya dibatalkan, jadi
     * perubahan beruntun (kuis -> peta -> kuis) tidak menumpuk.
     */
    private fun fadeKe(target: Float, durasiMs: Long, setelah: (() -> Unit)? = null) {
        fadeRunnable?.let { main.removeCallbacks(it) }
        fadeRunnable = null
        val p = bgm
        if (p == null) {
            setelah?.invoke()
            return
        }
        val dari = volumeTerpasang
        val langkah = 16L
        val total = durasiMs.coerceAtLeast(langkah)
        val mulai = SystemClock.uptimeMillis()
        lateinit var r: Runnable
        r = Runnable {
            val t = ((SystemClock.uptimeMillis() - mulai).toFloat() / total).coerceIn(0f, 1f)
            val v = dari + (target - dari) * t
            volumeTerpasang = v
            runCatching { p.setVolume(v, v) }
            if (t < 1f) {
                main.postDelayed(r, langkah)
            } else {
                if (fadeRunnable === r) fadeRunnable = null
                setelah?.invoke()
            }
        }
        fadeRunnable = r
        main.postDelayed(r, langkah)
    }

    /** Redam musik sesaat supaya efek suara penting terdengar jelas. */
    private fun redamSesaat() {
        main.post {
            if (sudahRelease || bgm == null || trekDimuat == null) return@post
            redamKembali?.let { main.removeCallbacks(it) }
            faktorRedam = 0.30f
            fadeKe(volumeTarget(), 90)
            val kembali = Runnable {
                if (sudahRelease) return@Runnable
                faktorRedam = 1f
                fadeKe(volumeTarget(), 220)
            }
            redamKembali = kembali
            main.postDelayed(kembali, 320)
        }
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
                fadeKe(volumeTarget(), 150)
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
