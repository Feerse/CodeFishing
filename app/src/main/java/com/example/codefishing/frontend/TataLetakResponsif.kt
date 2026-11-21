package com.example.codefishing.frontend

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Tata letak layar Sandbox. Papan misi tampil penuh saat tidak mengetik. */
data class TataLetakSandbox(
    val tinggiPapan: Dp,
    val tinggiEditorMin: Dp,
    val pad: Dp,
    /** True bila sisa ruang terlalu pendek: bagian editor boleh menggulir di dalam. */
    val gulir: Boolean,
    /**
     * False saat keyboard terbuka. Papan tidak dikecilkan menjadi mini-map, melainkan
     * disembunyikan; pemain dapat membukanya penuh lewat tombol peta di atas editor.
     */
    val tampilPapan: Boolean,
)

/**
 * Aturan tata letak layar Sandbox.
 *
 * Lebar isi dibatasi [LEBAR_KONTEN] lalu dipusatkan, jadi tablet tidak ikut melar. Tinggi papan
 * dihitung dari lebar isi dan tinggi yang tersedia. Saat pemain mengetik, papan hilang dari
 * susunan (bukan mengecil) supaya editor memakai seluruh ruang; tombol peta membuka versi penuh.
 */
object TataLetakResponsif {
    /** Lebar maksimum isi layar Kuis/Sandbox. */
    val LEBAR_KONTEN: Dp = 480.dp

    /** Lebar maksimum isi layar umum lain (Home, Peta, Materi, ...). */
    val LEBAR_KONTEN_UMUM: Dp = 560.dp

    /** Jarak tepi yang sama di semua ukuran layar. */
    val PAD: Dp = 16.dp

    /** Tinggi minimum papan misi. */
    val TINGGI_PAPAN_MIN: Dp = 120.dp

    /** Tinggi minimum editor saat keyboard tertutup. */
    val TINGGI_EDITOR_MIN: Dp = 120.dp

    /** Tinggi minimum editor saat keyboard terbuka; papan tidak ikut memakai ruang. */
    val TINGGI_EDITOR_MIN_IME: Dp = 100.dp

    /**
     * Di bawah tinggi ini bagian editor dipaksa bisa menggulir supaya pintasan dan tombol
     * Jalankan tidak saling menimpa di HP pendek.
     */
    val TINGGI_MIN_TANPA_GULIR: Dp = 560.dp

    /**
     * Lebar kolom isi setelah dibatasi [LEBAR_KONTEN] dan dikurangi jarak tepi.
     * Dipusatkan oleh layar masing-masing lewat `widthIn(max = LEBAR_KONTEN)`.
     */
    fun lebarKonten(lebarTersedia: Dp): Dp =
        (lebarTersedia.coerceAtMost(LEBAR_KONTEN) - PAD * 2).coerceAtLeast(0.dp)

    fun sandbox(lebarKonten: Dp, tinggiTersedia: Dp, ime: Boolean = false): TataLetakSandbox {
        val papan = (lebarKonten * 0.52f)
            .coerceAtMost(tinggiTersedia * 0.40f)
            .coerceAtLeast(TINGGI_PAPAN_MIN)
        return TataLetakSandbox(
            tinggiPapan = papan,
            tinggiEditorMin = if (ime) TINGGI_EDITOR_MIN_IME else TINGGI_EDITOR_MIN,
            pad = PAD,
            gulir = ime || tinggiTersedia < TINGGI_MIN_TANPA_GULIR,
            tampilPapan = !ime,
        )
    }
}
