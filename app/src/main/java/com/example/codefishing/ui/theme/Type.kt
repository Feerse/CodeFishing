package com.example.codefishing.ui.theme

import androidx.annotation.FontRes
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.codefishing.R

/*
 * Huruf aplikasi dimuat dari berkas sendiri di res/font, BUKAN dari font sistem.
 *
 * `FontFamily.SansSerif` dan `FontFamily.Default` diselesaikan Android lewat font bawaan
 * perangkat, sehingga pemain yang mengganti gaya huruf di pengaturan HP (Samsung "Font style",
 * Xiaomi, Oppo, dsb.) ikut mengubah seluruh tampilan aplikasi — termasuk huruf yang sengaja
 * dipilih untuk judul dan blok kode. Dengan membawa berkasnya sendiri, tampilan tetap sama di
 * semua perangkat. Skala ukuran huruf sistem (aksesibilitas) tetap dihormati; yang dikunci hanya
 * jenis hurufnya.
 *
 * Ketiga berkas adalah variable font, jadi satu berkas melayani banyak ketebalan lewat
 * [FontVariation] (didukung sejak Android 8 / API 26, sesuai minSdk proyek). Ini menghemat ukuran:
 * tiga berkas ±1,4 MB, bukan 8-10 berkas statis.
 *
 * Lisensi SIL Open Font License untuk masing-masing ada di assets/licenses/.
 */

/** Satu ketebalan dari variable font, dipilih lewat sumbu `wght`. */
@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private fun tebal(@FontRes id: Int, bobot: Int): Font = Font(
    resId = id,
    weight = FontWeight(bobot),
    variationSettings = FontVariation.Settings(FontVariation.weight(bobot)),
)

/** Bricolage Grotesque — judul dan nama stage. */
val HeadlineFont: FontFamily = FontFamily(
    tebal(R.font.bricolage_grotesque, 500),
    tebal(R.font.bricolage_grotesque, 600),
    tebal(R.font.bricolage_grotesque, 700),
)

/** Inter — seluruh teks isi. */
val BodyFont: FontFamily = FontFamily(
    tebal(R.font.inter, 400),
    tebal(R.font.inter, 500),
    tebal(R.font.inter, 600),
    tebal(R.font.inter, 700),
)

/** JetBrains Mono — blok kode, keluaran program, dan label teknis kecil. */
val CodeFont: FontFamily = FontFamily(
    tebal(R.font.jetbrains_mono, 400),
    tebal(R.font.jetbrains_mono, 500),
    tebal(R.font.jetbrains_mono, 700),
)

/**
 * Seluruh gaya teks didefinisikan di sini — termasuk yang tidak dipakai langsung.
 *
 * Ini bukan kelengkapan demi kelengkapan: gaya yang tidak diisi akan memakai bawaan Material yang
 * memakai font sistem, sehingga satu tombol atau dialog yang lupa diberi gaya akan kembali
 * mengikuti font HP pemain. Dengan 15 gaya terisi, tidak ada jalan masuk font sistem.
 */
val Typography = Typography(
    displayLarge = TextStyle(fontFamily = HeadlineFont, fontWeight = FontWeight.Bold, fontSize = 56.sp, lineHeight = 64.sp),
    displayMedium = TextStyle(fontFamily = HeadlineFont, fontWeight = FontWeight.Bold, fontSize = 44.sp, lineHeight = 52.sp),
    displaySmall = TextStyle(fontFamily = HeadlineFont, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 44.sp),
    headlineLarge = TextStyle(fontFamily = HeadlineFont, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 40.sp),
    headlineMedium = TextStyle(fontFamily = HeadlineFont, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 32.sp),
    headlineSmall = TextStyle(fontFamily = HeadlineFont, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 30.sp),
    titleLarge = TextStyle(fontFamily = HeadlineFont, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = HeadlineFont, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontFamily = HeadlineFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    labelMedium = TextStyle(fontFamily = BodyFont, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = CodeFont, fontWeight = FontWeight.Normal, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.8.sp),
)
