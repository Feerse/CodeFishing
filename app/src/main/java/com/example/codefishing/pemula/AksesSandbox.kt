package com.example.codefishing.pemula

/** Jawaban pemain atas pertanyaan "apakah kamu baru belajar Python?" saat pengenalan. */
enum class PengalamanPython(val nilai: String) {
    /** Baru mulai belajar: Sandbox menunggu sampai cukup stage kuis selesai. */
    BARU("baru"),

    /** Sudah paham Python: Sandbox langsung terbuka. */
    MAHIR("mahir");

    companion object {
        fun dari(nilai: String?): PengalamanPython? = entries.firstOrNull { it.nilai == nilai }
    }
}

/**
 * Aturan akses Mode Sandbox (Expert).
 *
 * Sandbox bukan mode pertama yang dibuka pemain baru: pemain perlu menyelesaikan beberapa stage
 * kuis dulu supaya sudah mengenal variabel, tipe data, dan operator sebelum menulis program
 * sendiri. Pemain yang menyatakan sudah bisa Python (lewat pengenalan atau tombol di layar
 * gerbang) tidak perlu menunggu.
 *
 * Semua angka syarat ditulis di sini agar layar Pilih Mode, Sandbox, Home, dan banner hasil
 * stage memakai aturan yang sama.
 */
object AksesSandbox {
    /** Jumlah stage kuis yang harus selesai sebelum Sandbox terbuka untuk pemain baru. */
    const val SYARAT_STAGE = 5

    /**
     * @param pengalaman jawaban pengenalan, null bila pemain belum pernah menjawab.
     * @param selesai jumlah stage kuis berstatus selesai.
     * @param dibukaManual true bila pemain membuka Sandbox sendiri dari layar gerbang.
     */
    fun terbuka(
        pengalaman: PengalamanPython?,
        selesai: Int,
        dibukaManual: Boolean,
    ): Boolean = dibukaManual || pengalaman == PengalamanPython.MAHIR || selesai >= SYARAT_STAGE

    /** Sisa stage yang masih harus diselesaikan; 0 berarti syarat sudah terpenuhi. */
    fun sisaStage(selesai: Int): Int = (SYARAT_STAGE - selesai).coerceAtLeast(0)

    /** Progres menuju syarat (0..1) untuk bilah di layar gerbang dan kartu Pilih Mode. */
    fun progres(selesai: Int): Float =
        (selesai.toFloat() / SYARAT_STAGE).coerceIn(0f, 1f)
}
