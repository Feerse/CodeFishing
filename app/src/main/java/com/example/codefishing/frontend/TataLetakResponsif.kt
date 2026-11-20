package com.example.codefishing.frontend

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Tata letak layar kuis. Adegan selalu di luar area gulir. */
data class TataLetakKuis(
    val tinggiAdegan: Dp,
    val kolomOpsi: Int,
    val pad: Dp,
)

/** Tata letak layar Sandbox. Papan selalu di luar area gulir. */
data class TataLetakSandbox(
    val tinggiPapan: Dp,
    val tinggiEditorMin: Dp,
    val pad: Dp,
    /** True bila sisa ruang terlalu pendek: bagian editor boleh menggulir di dalam. */
    val gulir: Boolean,
)

/**
 * Aturan tata letak Kuis dan Sandbox.
 *
 * Semua HP memakai satu susunan yang sama: satu kolom, urutan yang sama, dan grid jawaban 2×2.
 * Tidak ada mode dua kolom atau versi "ringkas" yang mengubah ukuran huruf. Lebar isi dibatasi
 * [LEBAR_KONTEN] lalu dipusatkan, jadi tablet tidak ikut melar. Tinggi adegan/papan dihitung dari
 * lebar isi dan tinggi yang tersedia, sehingga keduanya selalu terlihat tanpa perlu menggulir
 * halaman; hanya panel jawaban atau editor yang boleh menggulir di dalam dirinya.
 */
object TataLetakResponsif {
    /** Lebar maksimum isi layar Kuis/Sandbox. */
    val LEBAR_KONTEN: Dp = 480.dp

    /** Lebar maksimum isi layar umum lain (Home, Peta, Materi, ...). */
    val LEBAR_KONTEN_UMUM: Dp = 560.dp

    /** Jarak tepi yang sama di semua ukuran layar. */
    val PAD: Dp = 16.dp

    /** Jawaban selalu dua kolom. */
    val KOLOM_OPSI: Int = 2

    /** Tinggi minimum adegan agar animasi memancing masih terbaca. */
    val TINGGI_ADEGAN_MIN: Dp = 110.dp

    /** Tinggi minimum papan misi. */
    val TINGGI_PAPAN_MIN: Dp = 96.dp

    /** Tinggi papan saat keyboard terbuka: cukup untuk melihat posisi kapal dan ikan. */
    val TINGGI_PAPAN_IME: Dp = 82.dp

    /** Tinggi minimum editor saat keyboard tertutup. */
    val TINGGI_EDITOR_MIN: Dp = 120.dp

    /** Tinggi minimum editor saat keyboard terbuka; sisanya dipakai papan mini dan pintasan. */
    val TINGGI_EDITOR_MIN_IME: Dp = 100.dp

    /**
     * Di bawah tinggi ini bagian editor dipaksa bisa menggulir supaya papan, pintasan, dan
     * tombol Jalankan tidak saling menimpa di HP pendek.
     */
    val TINGGI_MIN_TANPA_GULIR: Dp = 560.dp

    /**
     * Lebar kolom isi setelah dibatasi [LEBAR_KONTEN] dan dikurangi jarak tepi.
     * Dipusatkan oleh layar masing-masing lewat `widthIn(max = LEBAR_KONTEN)`.
     */
    fun lebarKonten(lebarTersedia: Dp): Dp =
        (lebarTersedia.coerceAtMost(LEBAR_KONTEN) - PAD * 2).coerceAtLeast(0.dp)

    fun kuis(lebarKonten: Dp, tinggiTersedia: Dp): TataLetakKuis {
        // 0,56 × lebar isi menjaga adegan tetap proporsional terhadap soal; batas 40% tinggi
        // mencegah adegan mendorong panel jawaban keluar layar pada HP pendek.
        val adegan = (lebarKonten * 0.56f).coerceAtMost(tinggiTersedia * 0.40f)
        return TataLetakKuis(
            tinggiAdegan = adegan.coerceAtLeast(TINGGI_ADEGAN_MIN),
            kolomOpsi = KOLOM_OPSI,
            pad = PAD,
        )
    }

    fun sandbox(lebarKonten: Dp, tinggiTersedia: Dp, ime: Boolean = false): TataLetakSandbox {
        // Saat keyboard terbuka, papan dipaksa menjadi mini-map supaya editor tetap lega.
        val papan = if (ime) {
            TINGGI_PAPAN_IME
        } else {
            (lebarKonten * 0.52f)
                .coerceAtMost(tinggiTersedia * 0.40f)
                .coerceAtLeast(TINGGI_PAPAN_MIN)
        }
        return TataLetakSandbox(
            tinggiPapan = papan,
            tinggiEditorMin = if (ime) TINGGI_EDITOR_MIN_IME else TINGGI_EDITOR_MIN,
            pad = PAD,
            gulir = ime || tinggiTersedia < TINGGI_MIN_TANPA_GULIR,
        )
    }
}
