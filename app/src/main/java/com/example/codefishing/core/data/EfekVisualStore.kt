package com.example.codefishing.core.data

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.os.SystemClock
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.core.content.edit
import com.example.codefishing.core.perf.PemantauFrame
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Tingkat kepadatan efek visual.
 *
 * Yang berubah hanya jumlah dan jenis efek (partikel, lapisan air, goyangan papan), BUKAN
 * resolusi aset. Ketajaman gambar tetap sama di ketiga tingkat; ini penting karena menurunkan
 * resolusi justru membuat UI blur dan bukan itu tujuannya.
 */
enum class EfekVisual(val nilai: String, val label: String, val keterangan: String) {
    Otomatis(
        "otomatis",
        "Otomatis",
        "Ikuti kemampuan perangkat. Paling aman untuk semua HP.",
    ),
    Penuh(
        "penuh",
        "Penuh",
        "Semua efek aktif. Pilih bila perangkat Anda kuat.",
    ),
    Hemat(
        "hemat",
        "Hemat",
        "Efek dikurangi agar tetap mulus di perangkat kelas bawah.",
    );

    companion object {
        fun dari(nilai: String?): EfekVisual =
            entries.firstOrNull { it.nilai == nilai } ?: Otomatis

        /**
         * Skor kasar kemampuan perangkat, 0 = kuat.
         *
         * Satu sinyal saja tidak cukup: banyak HP menengah tidak ditandai low-RAM tetapi tetap
         * lambat karena GPU-nya tua, dan sebaliknya. Ambang tiap sinyal dipilih dari kelas
         * perangkat yang paling sering patah-patah, lalu digabung supaya satu nilai janggal
         * tidak langsung menjatuhkan kualitas.
         */
        fun skorPerangkat(context: Context): Int {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
                ?: return 0
            var skor = 0
            // Android sendiri menandai perangkat ini sebagai kandidat pemangkasan memori.
            if (am.isLowRamDevice) skor += 2
            // Heap <= 192 MB praktis selalu berarti RAM 2-3 GB.
            if (am.memoryClass <= 192) skor += 1
            // 4 inti atau kurang: biasanya Cortex-A53 lama, GPU-nya ikut lemah.
            if (Runtime.getRuntime().availableProcessors() <= 4) skor += 1
            // Di bawah OpenGL ES 3.0, lapisan gradien dan bayangan di aplikasi ini mahal.
            if (am.deviceConfigurationInfo.reqGlEsVersion < 0x30000) skor += 1
            return skor
        }

        fun perangkatLemah(context: Context): Boolean = skorPerangkat(context) >= 2
    }
}

/**
 * Menyimpan pilihan kepadatan efek di SharedPreferences.
 *
 * Sengaja tidak memakai tabel `pengaturan` di Room: nilai ini dibaca hampir semua komponen
 * gambar, jadi harus tersedia sebelum database selesai dibuka (sama seperti tema). Menyimpannya
 * di prefs juga menghindari migrasi skema yang berisiko menghapus progres pemain.
 *
 * Mode Otomatis tidak lagi hanya menebak sekali dari RAM. Saat aplikasi berjalan, [PemantauFrame]
 * mengukur waktu frame sungguhan; bila terlalu banyak frame terlewat, tingkat efek diturunkan
 * sendiri, dan bila kembali lancar ia dinaikkan lagi. Hasil terakhir disimpan supaya peluncuran
 * berikutnya langsung memakai tingkat yang cocok tanpa perlu belajar ulang.
 */
class EfekVisualStore(context: Context) {
    private val appContext = context.applicationContext
    private val sp = appContext.getSharedPreferences("codefishing_efek", Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _pilihan = MutableStateFlow(EfekVisual.dari(sp.getString(KEY_EFEK, null)))
    val pilihan: StateFlow<EfekVisual> = _pilihan.asStateFlow()

    /** Tingkat hasil pengukuran saat mode Otomatis; null berarti belum pernah diukur. */
    private val _otomatis = MutableStateFlow(bacaAdaptif())

    /**
     * Tebakan awal dari spesifikasi perangkat; dipakai sebelum ada data frame.
     *
     * HARUS dideklarasikan sebelum [aktifSekarang]: nilai awal StateFlow di bawah memanggil
     * [terjemahkan] yang membaca properti ini. Kalau urutannya terbalik, delegate `lazy` belum
     * terbentuk saat dibaca dan aplikasi gagal start dengan NullPointerException.
     */
    private val bawaan: EfekVisual by lazy {
        if (EfekVisual.perangkatLemah(appContext)) EfekVisual.Hemat else EfekVisual.Penuh
    }

    /** Tingkat yang benar-benar dipakai sekarang, apa pun pilihan pemainnya. */
    val aktifSekarang: StateFlow<EfekVisual> =
        combine(_pilihan, _otomatis) { p, o -> terjemahkan(p, o) }
            .stateIn(scope, SharingStarted.Eagerly, terjemahkan(_pilihan.value, _otomatis.value))

    /**
     * Tingkat yang benar-benar dipakai. "Otomatis" diterjemahkan di sini, bukan di setiap
     * komponen, supaya semua layar memakai keputusan yang sama.
     */
    fun aktif(pilihan: EfekVisual): EfekVisual = terjemahkan(pilihan, _otomatis.value)

    private fun terjemahkan(pilihan: EfekVisual, otomatis: EfekVisual?): EfekVisual = when (pilihan) {
        EfekVisual.Hemat, EfekVisual.Penuh -> pilihan
        EfekVisual.Otomatis -> otomatis ?: bawaan
    }

    fun pilih(mode: EfekVisual) {
        _pilihan.value = mode
        // Pemain yang memilih tingkat sendiri tidak boleh ditimpa pengukuran otomatis.
        baikBerturut = 0
        sp.edit { putString(KEY_EFEK, mode.nilai) }
    }

    // --- Penyesuaian otomatis -------------------------------------------------------------

    private var pemantau: PemantauFrame? = null
    private var pekerjaan: Job? = null
    private var terakhirUbah = 0L
    private var baikBerturut = 0

    /** Mulai mengukur kelancaran pada jendela milik [activity]. Aman dipanggil berulang. */
    fun pantau(activity: Activity) {
        if (pemantau != null) return
        val p = PemantauFrame()
        pemantau = p
        runCatching { p.pasang(activity) }
        pekerjaan = scope.launch {
            p.jendela.collect { j ->
                if (j.jumlahFrame > 0) nilaiKelancaran(j.rasioTerlambat)
            }
        }
    }

    /** Hentikan pengukuran (dipanggil saat activity selesai). */
    fun berhentiPantau() {
        pekerjaan?.cancel()
        pekerjaan = null
        pemantau?.lepas()
        pemantau = null
    }

    /**
     * Menilai satu jendela pengukuran.
     *
     * Turun cepat, naik lambat: menurunkan kualitas saat 20% frame terlewat langsung terasa,
     * sedangkan menaikkannya butuh empat jendela lancar berturut-turut (±6 detik) supaya
     * aplikasi tidak berpindah-pindah tingkat di perangkat yang kadang-kadang tersendat.
     */
    private fun nilaiKelancaran(rasioTerlambat: Float) {
        if (_pilihan.value != EfekVisual.Otomatis) {
            baikBerturut = 0
            return
        }
        val kini = _otomatis.value ?: bawaan
        val sekarang = SystemClock.elapsedRealtime()
        if (kini == EfekVisual.Penuh) {
            if (rasioTerlambat >= AMBANG_TURUN && sekarang - terakhirUbah >= JEDA_MIN) {
                ubahAdaptif(EfekVisual.Hemat)
            }
        } else {
            if (rasioTerlambat <= AMBANG_NAIK) {
                baikBerturut++
                if (baikBerturut >= JENDELA_NAIK && sekarang - terakhirUbah >= JEDA_NAIK) {
                    ubahAdaptif(EfekVisual.Penuh)
                }
            } else {
                baikBerturut = 0
            }
        }
    }

    private fun ubahAdaptif(mode: EfekVisual) {
        terakhirUbah = SystemClock.elapsedRealtime()
        baikBerturut = 0
        if (_otomatis.value == mode) return
        _otomatis.value = mode
        sp.edit { putString(KEY_ADAPTIF, mode.nilai) }
    }

    private fun bacaAdaptif(): EfekVisual? = when (sp.getString(KEY_ADAPTIF, null)) {
        EfekVisual.Hemat.nilai -> EfekVisual.Hemat
        EfekVisual.Penuh.nilai -> EfekVisual.Penuh
        else -> null
    }

    private companion object {
        const val KEY_EFEK = "efek_visual"
        const val KEY_ADAPTIF = "efek_adaptif"

        /** 20% frame terlewat: sudah terasa patah-patah, bukan sekadar sesekali. */
        const val AMBANG_TURUN = 0.20f

        /** Di bawah 4% praktis mulus (sekitar dua frame per 1,5 detik). */
        const val AMBANG_NAIK = 0.04f

        const val JENDELA_NAIK = 4
        const val JEDA_MIN = 6_000L
        const val JEDA_NAIK = 9_000L
    }
}

/**
 * Tingkat efek yang berlaku sekarang, dibagikan ke seluruh komponen gambar.
 *
 * Disimpan sebagai CompositionLocal agar `MemancingScene`, `PapanMisi`, dan `Kelangkaan` tidak
 * perlu mengumpulkan flow masing-masing (setiap kolektor berarti satu rekomposisi per perubahan).
 */
val LocalEfekVisual = staticCompositionLocalOf { EfekVisual.Penuh }

/** Apakah efek dekoratif harus dikurangi. */
val EfekVisual.hemat: Boolean get() = this == EfekVisual.Hemat
