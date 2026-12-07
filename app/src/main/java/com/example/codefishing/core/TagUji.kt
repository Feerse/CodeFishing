package com.example.codefishing.core

/**
 * Penanda (test tag) untuk pengujian UI otomatis.
 *
 * Aplikasi ini seluruhnya Jetpack Compose, jadi tidak ada `android:id` seperti pada layout XML.
 * Espresso versi klasik mencari view lewat `R.id`, sehingga yang dipakai di sini adalah pencarian
 * berbasis semantik Compose (`onNodeWithTag`) — mekanisme yang sama dipakai Espresso untuk menekan
 * dan memeriksa tampilan.
 *
 * Penanda dikumpulkan di satu tempat supaya nama di kode aplikasi dan di berkas uji tidak pernah
 * berbeda. Teks tidak dipakai sebagai penanda karena seluruh antarmuka bisa berganti bahasa
 * (Indonesia/Inggris) dan akan membuat uji gagal hanya karena bahasa berubah.
 */
object TagUji {
    // --- Layar -----------------------------------------------------------------------------
    const val LAYAR_HOME = "layar_home"
    const val LAYAR_PETA = "layar_peta"
    const val LAYAR_MATERI = "layar_materi"
    const val LAYAR_KUIS = "layar_kuis"
    const val LAYAR_PENGATURAN = "layar_pengaturan"
    const val LAYAR_PENGENALAN = "layar_pengenalan"

    // --- Tombol penting --------------------------------------------------------------------
    const val TOMBOL_MULAI_MAIN = "tombol_mulai_main"
    const val TOMBOL_MULAI_KUIS = "tombol_mulai_kuis"
    /** Tombol "Berlayar" pada lembar detail stage di peta. */
    const val TOMBOL_BERLAYAR = "tombol_berlayar"
    const val PENGENALAN_LEWATI = "pengenalan_lewati"
    const val PENGENALAN_LANJUT = "pengenalan_lanjut"

    // --- Panduan maskot -------------------------------------------------------------------
    const val PANDUAN_OVERLAY = "panduan_overlay"
    const val PANDUAN_KARTU = "panduan_kartu"
    /** Tombol aksi pada halaman pembuka panduan. */
    const val PANDUAN_MULAI = "panduan_mulai"
    /** Tombol aksi pada halaman sorotan berikutnya. */
    const val PANDUAN_LANJUT = "panduan_lanjut"
    const val PANDUAN_LEWATI = "panduan_lewati"
    const val PANDUAN_PUTAR = "panduan_putar"

    // --- Navigasi bawah --------------------------------------------------------------------
    const val NAV_HOME = "nav_home"
    const val NAV_PETA = "nav_peta"
    const val NAV_KOLEKSI = "nav_koleksi"
    const val NAV_EXPERT = "nav_expert"

    // --- Peta ------------------------------------------------------------------------------
    /** Node stage pada peta; nomor stage disisipkan, mis. `node_stage_1`. */
    const val NODE_STAGE_PREFIX = "node_stage_"

    fun nodeStage(nomor: Int) = "$NODE_STAGE_PREFIX$nomor"

    // --- Kartu judul stage ----------------------------------------------------------------
    const val JUDUL_STAGE = "judul_stage"

    // --- Musik ----------------------------------------------------------------------------
    /** Chip pilihan lagu global; mis. `musik_lagu_PIANO`. */
    fun chipLagu(lagu: String) = "musik_lagu_$lagu"

    /** Slider volume musik. */
    const val SLIDER_VOLUME = "slider_volume_musik"
}
