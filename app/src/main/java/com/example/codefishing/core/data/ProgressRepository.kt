package com.example.codefishing.core.data

import android.content.Context
import android.content.SharedPreferences
import com.example.codefishing.pemula.PengalamanPython

/**
 * Penyimpanan progres offline (SharedPreferences) untuk tahap kerangka.
 * Tahap database/ERD nanti menggantikan isi kelas ini (mis. Room), antarmuka publiknya dijaga tetap.
 */
class ProgressRepository(context: Context) {
    private val sp: SharedPreferences =
        context.applicationContext.getSharedPreferences("codefishing_progress", Context.MODE_PRIVATE)

    var onboardingSeen: Boolean
        get() = sp.getBoolean("onboarding_seen", false)
        set(v) = sp.edit().putBoolean("onboarding_seen", v).apply()

    /**
     * Versi panduan maskot yang sudah dilihat pemain. 0 berarti belum pernah.
     * Disimpan sebagai angka, bukan boolean, supaya pembaruan berikutnya bisa menampilkan
     * panduan baru tanpa mengulang panduan lama.
     */
    var panduanVersi: Int
        get() = sp.getInt("panduan_versi", 0)
        set(v) = sp.edit().putInt("panduan_versi", v).apply()

    /**
     * Jawaban pemain saat pengenalan: baru belajar Python atau sudah paham.
     * Null berarti pertanyaan belum pernah dijawab (mis. pemasangan versi lama).
     */
    var pengalamanPython: PengalamanPython?
        get() = PengalamanPython.dari(sp.getString("pengalaman_python", null))
        set(v) = sp.edit().putString("pengalaman_python", v?.nilai).apply()

    /** Pemain membuka Mode Sandbox sendiri dari layar gerbang (tanpa menunggu 5 stage). */
    var sandboxDibukaManual: Boolean
        get() = sp.getBoolean("sandbox_dibuka_manual", false)
        set(v) = sp.edit().putBoolean("sandbox_dibuka_manual", v).apply()

    /** Banner "Mode Sandbox terbuka!" sudah pernah ditampilkan, jadi tidak muncul lagi. */
    var sandboxDiumumkan: Boolean
        get() = sp.getBoolean("sandbox_diumumkan", false)
        set(v) = sp.edit().putBoolean("sandbox_diumumkan", v).apply()

    /** Stage kuis terakhir yang dibuka. 0 berarti belum pernah bermain kuis. */
    var kuisTerakhirStage: Int
        get() = sp.getInt("kuis_terakhir_stage", 0)
        set(v) = sp.edit().putInt("kuis_terakhir_stage", v).apply()

    /**
     * Sesi kuis yang belum selesai. Disimpan sebagai JSON agar urutan soal hasil
     * pengacakan, posisi soal, dan skor sesi tetap konsisten saat pemain kembali.
     */
    var sesiKuis: SesiKuis?
        get() = sp.getString("sesi_kuis", null)?.let(::sesiKuisDariJson)
        set(v) {
            if (v == null) {
                sp.edit().remove("sesi_kuis").apply()
            } else {
                sp.edit().putString("sesi_kuis", v.keJson()).apply()
            }
        }

    /** Jumlah umpan tersimpan. -1 berarti belum pernah diset (anggap penuh). */
    var umpan: Int
        get() = sp.getInt("umpan", -1)
        set(v) = sp.edit().putInt("umpan", v).apply()

    /** Waktu (ms epoch) mulai hitung pemulihan umpan, 0 bila umpan penuh. */
    var umpanSejak: Long
        get() = sp.getLong("umpan_sejak", 0L)
        set(v) = sp.edit().putLong("umpan_sejak", v).apply()

    /** Persen terbaik tiap stage (0 bila belum pernah). Indeks 0..9. */
    fun bestPercent(stage: Int): Int = sp.getInt("stage_best_$stage", 0)

    fun setBestPercent(stage: Int, persen: Int) {
        if (persen > bestPercent(stage)) sp.edit().putInt("stage_best_$stage", persen).apply()
    }

    /** Stage berikutnya yang boleh dibuka (0 = hanya stage 1). */
    var stageTerbuka: Int
        get() = sp.getInt("stage_terbuka", 0)
        set(v) = sp.edit().putInt("stage_terbuka", v).apply()

    /** Bintang terbaik tiap misi sandbox (0..3). */
    fun misiBintang(id: String): Int = sp.getInt("misi_bintang_$id", 0)

    fun setMisiBintang(id: String, bintang: Int) {
        if (bintang > misiBintang(id)) sp.edit().putInt("misi_bintang_$id", bintang).apply()
    }

    /**
     * Hapus semua progres. Pengaturan audio tinggal di berkas `codefishing_audio` tersendiri, jadi
     * tidak ikut terhapus; status pengenalan dan jawaban pengalaman tetap dijaga.
     */
    fun resetProgres() {
        val seen = onboardingSeen
        val panduan = panduanVersi
        val pengalaman = pengalamanPython
        val sandboxManual = sandboxDibukaManual
        sp.edit().clear().apply()
        onboardingSeen = seen
        // Panduan yang sudah dilihat tetap dianggap selesai; pemain bisa memutarnya lagi dari
        // Pengaturan tanpa harus menyelesaikan ulang seluruh panduan setelah reset progres.
        panduanVersi = panduan
        // Jawaban "sudah bisa Python" tetap dihormati setelah reset; pengumuman unlock dibuat ulang
        // supaya perayaan "Sandbox terbuka" bisa muncul lagi pada permainan berikutnya.
        pengalamanPython = pengalaman
        sandboxDibukaManual = sandboxManual
    }
}
