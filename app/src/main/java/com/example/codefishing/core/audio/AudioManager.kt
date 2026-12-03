package com.example.codefishing.core.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import androidx.annotation.RawRes
import com.example.codefishing.R
import com.example.codefishing.core.data.ProgressRepository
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
) {
    /** Trek lama aplikasi (130 detik), tetap disediakan sebagai pilihan "Laut". */
    Laut(R.raw.bgm_umum, "Laut"),

    /** Piano romantis — Blooming Melody (Keys Of Moon). */
    Piano(R.raw.bgm_piano, "Piano", acak = true),

    /** Orkestra klasik — The Huntress (Justin Allan Arnold). */
    Klasik(R.raw.bgm_klasik, "Klasik", acak = true),

    /** Musik Jepang lembut — Yugen (Keys Of Moon). */
    Jepang(R.raw.bgm_jepang, "Jepang", acak = true),

    /** Musik perang — Endless Storm (Makai Symphony). Khusus stage boss. */
    Badai(R.raw.bgm_badai, "Badai"),

    /**
     * Ambience akuarium: gelembung dan air, tanpa melodi. Ini bukan musik, jadi ia tetap enak
     * didengar berulang kali — dan sengaja diputar lebih pelan daripada trek lain.
     */
    Akuarium(R.raw.bgm_aquarium, "Akuarium", volume = 0.55f),
}

class AudioManager(context: Context, private val progress: ProgressRepository) {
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
    // Semua operasi musik latar berjalan di satu thread kerja. MediaPlayer.create menyiapkan dan
    // mendekode trek secara sinkron (puluhan hingga ratusan ms); di thread utama itu menahan layar
    // saat aplikasi dibuka dan saat masuk/keluar Akuarium (ganti trek).
    private val pekerja: ExecutorService = Executors.newSingleThreadExecutor { r ->
        Thread(r, "audio-bgm").apply { isDaemon = true }
    }
    // Thread terpisah untuk menurunkan volume musik sesaat saat efek suara penting berbunyi,
    // supaya peredaman tidak ikut menahan antrean ganti trek.
    private val penunda: ExecutorService = Executors.newSingleThreadExecutor { r ->
        Thread(r, "audio-duck").apply { isDaemon = true }
    }
    private fun kerja(blok: () -> Unit) {
        try {
            pekerja.execute(blok)
        } catch (_: RejectedExecutionException) {
            // Sudah di-release (activity dihancurkan); tidak ada yang perlu diputar lagi.
        }
    }

    private var bgm: MediaPlayer? = null
    @Volatile private var trackAktif: Bgm? = null
    private var trackDimuat: Bgm? = null
    /** Volume trek yang sedang diputar (sudah dikali pengali per trek). Dibaca [redamSesaat]. */
    private var volumeSekarang = VOLUME

    init {
        pool.setOnLoadCompleteListener { _, id, status -> if (status == 0) siap.add(id) }
        Sfx.entries.forEach { ids[it] = pool.load(appContext, it.res, 1) }
    }

    fun play(sfx: Sfx) {
        if (!progress.sfxOn) return
        val id = ids[sfx] ?: return
        if (id in siap) pool.play(id, 1f, 1f, 1, 0, 1f)
        if (sfx in SFX_PENTING) redamSesaat()
    }

    /** Mulai (atau lanjutkan) trek yang sedang dipilih. Aman dipanggil berulang. */
    fun startBgm() {
        kerja { mainkanDiLatar(if (progress.musicOn) trackAktif else null) }
    }

    /**
     * Hanya dipanggil dari [pekerja]. `null` berarti hening.
     *
     * Trek lama dan baru dinyalakan berbarengan sebentar lalu disilang volumenya, jadi tidak ada
     * potongan mendadak saat pemain berpindah layar.
     */
    private fun mainkanDiLatar(target: Bgm?) {
        if (target == null) {
            // Hening pun tidak dipotong mendadak: volume diturunkan dulu supaya perpindahan ke
            // layar tanpa musik tidak terasa seperti kerusakan.
            val p = bgm
            if (p != null) {
                silangVolume(null, p, MS_SILANG, 0f, volumeSekarang)
                runCatching { if (p.isPlaying) p.pause() }
                trackDimuat = null
            }
            return
        }
        if (trackDimuat == target && bgm != null) {
            bgm?.let { runCatching { if (!it.isPlaying) it.start() } }
            return
        }
        val lama = bgm
        val baru = buatPemutar(target)
        bgm = baru
        trackDimuat = target
        if (baru == null) {
            lama?.let { runCatching { it.release() } }
            return
        }
        // Trek ambience (akuarium) diputar lebih pelan daripada lagu; pengalinya ada di [Bgm.volume].
        val volLama = volumeSekarang
        val volBaru = VOLUME * target.volume
        volumeSekarang = volBaru
        baru.start()
        silangVolume(baru, lama, MS_SILANG, volBaru, volLama)
        lama?.let { runCatching { it.release() } }
    }

    private fun buatPemutar(track: Bgm): MediaPlayer? = runCatching {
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

    /**
     * Menyilangkan volume dua pemutar dalam [ms] milidetik.
     *
     * Berjalan di thread kerja dan menahannya selama ±0,4 detik. Itu disengaja: thread ini hanya
     * menangani musik latar, dan perintah berikutnya (ganti layar) datang jauh lebih lambat
     * daripada durasi silang ini.
     */
    private fun silangVolume(
        baru: MediaPlayer?,
        lama: MediaPlayer?,
        ms: Int,
        volBaru: Float,
        volLama: Float,
    ) {
        if (lama == null) {
            runCatching { baru?.setVolume(volBaru, volBaru) }
            return
        }
        val langkah = 20
        val jeda: Long = (ms / langkah).toLong().coerceAtLeast(8L)
        for (i in 0..langkah) {
            val t = i.toFloat() / langkah
            runCatching { baru?.setVolume(volBaru * t, volBaru * t) }
            runCatching { lama.setVolume(volLama * (1f - t), volLama * (1f - t)) }
            Thread.sleep(jeda)
        }
    }

    /**
     * Menurunkan musik ke 30% selama ±300 ms saat efek suara penting berbunyi, lalu
     * mengembalikannya. Tanpa ini musik bersaing dengan umpan balik permainan (benar/salah/lulus)
     * dan pemain cenderung mematikan musik karena terasa berisik.
     */
    private fun redamSesaat() {
        try {
            penunda.execute {
                val p = bgm ?: return@execute
                val v = volumeSekarang
                runCatching { p.setVolume(v * 0.30f, v * 0.30f) }
                Thread.sleep(300)
                runCatching { p.setVolume(v, v) }
            }
        } catch (_: RejectedExecutionException) {
            // Sudah di-release.
        }
    }

    /** Ganti trek musik latar (dipanggil saat layar berganti). Tidak melakukan apa-apa bila trek sama. */
    fun pilihBgm(track: Bgm?) {
        if (trackAktif == track && track != null) return
        trackAktif = track
        kerja { mainkanDiLatar(if (progress.musicOn) track else null) }
    }

    fun stopBgm() {
        kerja { bgm?.let { runCatching { if (it.isPlaying) it.pause() } } }
    }

    /** Dipanggil saat app ke latar belakang. */
    fun onAppPause() = stopBgm()

    /** Dipanggil saat app kembali tampil. */
    fun onAppResume() = startBgm()

    /** Dipanggil saat saklar Musik di Pengaturan berubah. */
    fun onMusicSettingChanged() {
        kerja { mainkanDiLatar(if (progress.musicOn) trackAktif else null) }
    }

    fun release() {
        kerja {
            bgm?.release()
            bgm = null
        }
        pekerja.shutdown() // tugas yang sudah antre (termasuk release di atas) tetap dijalankan
        penunda.shutdown()
        pool.release()
    }

    private companion object {
        /** Volume musik latar; cukup terdengar tanpa menutupi efek suara. */
        const val VOLUME = 0.38f
        const val MS_SILANG = 400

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
