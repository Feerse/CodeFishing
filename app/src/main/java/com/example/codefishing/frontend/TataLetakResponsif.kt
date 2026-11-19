package com.example.codefishing.frontend

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Kelompok ukuran layar yang dipakai layar Kuis dan Sandbox. */
enum class BentukLayar {
    /** Layar pendek (mis. 320×568 atau HP miring): semua elemen dirapatkan. */
    RINGKAS,

    /** HP biasa (360×640 ke atas). */
    SEDANG,

    /** Tablet atau HP miring yang cukup lebar: dua kolom. */
    LEBAR,
}

/** Tata letak layar kuis. Adegan selalu di luar area gulir. */
data class TataLetakKuis(
    val duaKolom: Boolean,
    val tinggiAdegan: Dp,
    val kolomOpsi: Int,
    val pad: Dp,
    val ringkas: Boolean,
)

/** Tata letak layar Sandbox. Papan selalu di luar area gulir. */
data class TataLetakSandbox(
    val duaKolom: Boolean,
    val tinggiPapan: Dp,
    val tinggiEditorMin: Dp,
    val pad: Dp,
    val ringkas: Boolean,
)

/**
 * Aturan tata letak adaptif untuk dua layar terpadat aplikasi.
 *
 * Semua keputusan berupa angka murni supaya bisa diuji tanpa emulator. Tujuannya satu: adegan
 * memancing dan papan misi tidak boleh ikut ter-scroll atau terdorong keluar layar oleh daftar
 * jawaban/editor. Karena itu tinggi keduanya dihitung dari tinggi layar yang tersedia, bukan
 * angka mati seperti 210dp.
 */
object TataLetakResponsif {
    /** Lebar mulai dua kolom: tablet potret dan HP miring. */
    val LEBAR_DUA_KOLOM: Dp = 600.dp

    /** Di bawah tinggi ini (setelah toolbar) layar dianggap pendek. */
    val TINGGI_RINGKAS: Dp = 640.dp

    /** Tinggi minimum adegan agar animasi memancing masih terbaca. */
    val TINGGI_ADEGAN_MIN: Dp = 96.dp

    /** Tinggi maksimum adegan supaya soal tetap kebagian ruang di layar tinggi. */
    val TINGGI_ADEGAN_MAKS: Dp = 300.dp

    fun bentuk(lebar: Dp, tinggi: Dp): BentukLayar = when {
        lebar >= LEBAR_DUA_KOLOM -> BentukLayar.LEBAR
        tinggi < TINGGI_RINGKAS -> BentukLayar.RINGKAS
        else -> BentukLayar.SEDANG
    }

    fun kuis(lebar: Dp, tinggi: Dp): TataLetakKuis = when (bentuk(lebar, tinggi)) {
        BentukLayar.LEBAR -> TataLetakKuis(
            duaKolom = true,
            tinggiAdegan = (tinggi * 0.5f).coerceIn(180.dp, TINGGI_ADEGAN_MAKS),
            kolomOpsi = 2,
            pad = if (tinggi < 480.dp) 10.dp else 16.dp,
            ringkas = tinggi < 480.dp,
        )

        BentukLayar.RINGKAS -> TataLetakKuis(
            duaKolom = false,
            tinggiAdegan = (tinggi * 0.24f).coerceIn(TINGGI_ADEGAN_MIN, 130.dp),
            kolomOpsi = 2,
            pad = 10.dp,
            ringkas = true,
        )

        BentukLayar.SEDANG -> TataLetakKuis(
            duaKolom = false,
            tinggiAdegan = (tinggi * 0.27f).coerceIn(130.dp, 190.dp),
            kolomOpsi = 2,
            pad = 14.dp,
            ringkas = tinggi < 720.dp,
        )
    }

    /**
     * Saat keyboard terbuka ([ime] = true), papan dipaksa menjadi mini-map supaya editor tetap
     * lega. Tinggi 82–88dp masih cukup untuk melihat posisi kapal dan ikan.
     */
    fun sandbox(lebar: Dp, tinggi: Dp, ime: Boolean = false): TataLetakSandbox =
        when (bentuk(lebar, tinggi)) {
            BentukLayar.LEBAR -> TataLetakSandbox(
                duaKolom = true,
                tinggiPapan = if (ime) 96.dp else (tinggi * 0.62f).coerceIn(220.dp, 380.dp),
                tinggiEditorMin = 120.dp,
                pad = if (tinggi < 480.dp) 10.dp else 16.dp,
                ringkas = tinggi < 480.dp,
            )

            BentukLayar.RINGKAS -> TataLetakSandbox(
                duaKolom = false,
                tinggiPapan = if (ime) 82.dp else (tinggi * 0.24f).coerceIn(120.dp, 165.dp),
                tinggiEditorMin = 100.dp,
                pad = 10.dp,
                ringkas = true,
            )

            BentukLayar.SEDANG -> TataLetakSandbox(
                duaKolom = false,
                tinggiPapan = if (ime) 88.dp else (tinggi * 0.26f).coerceIn(145.dp, 195.dp),
                tinggiEditorMin = 120.dp,
                pad = 14.dp,
                ringkas = tinggi < 720.dp,
            )
        }
}
