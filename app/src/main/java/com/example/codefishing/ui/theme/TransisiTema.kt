package com.example.codefishing.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import kotlin.math.PI
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * Mencampur dua palet tema berdasarkan fraksi 0..1 (0 = terang/siang, 1 = gelap/malam).
 * Dipakai selama animasi ganti tema agar seluruh warna antarmuka bergerak bertahap,
 * bukan melompat langsung dari satu tema ke tema lain.
 */
internal fun campurWarna(terang: WarnaCodeFishing, gelap: WarnaCodeFishing, f: Float): WarnaCodeFishing {
    if (f <= 0f) return terang
    if (f >= 1f) return gelap
    fun c(a: Color, b: Color): Color = lerp(a, b, f)
    return WarnaCodeFishing(
        gelap = f >= 0.5f,
        aksi = c(terang.aksi, gelap.aksi),
        diAksi = c(terang.diAksi, gelap.diAksi),
        petaTeksTerkunci = c(terang.petaTeksTerkunci, gelap.petaTeksTerkunci),
        bayangan = c(terang.bayangan, gelap.bayangan),
        latarAtas = c(terang.latarAtas, gelap.latarAtas),
        latarBawah = c(terang.latarBawah, gelap.latarBawah),
        kartu = c(terang.kartu, gelap.kartu),
        kartuTinggi = c(terang.kartuTinggi, gelap.kartuTinggi),
        kartuLembut = c(terang.kartuLembut, gelap.kartuLembut),
        garis = c(terang.garis, gelap.garis),
        suksesLatar = c(terang.suksesLatar, gelap.suksesLatar),
        suksesTeks = c(terang.suksesTeks, gelap.suksesTeks),
        peringatanLatar = c(terang.peringatanLatar, gelap.peringatanLatar),
        peringatanTeks = c(terang.peringatanTeks, gelap.peringatanTeks),
        bahayaLatar = c(terang.bahayaLatar, gelap.bahayaLatar),
        bahayaTeks = c(terang.bahayaTeks, gelap.bahayaTeks),
        kodeLatar = c(terang.kodeLatar, gelap.kodeLatar),
        kodeTeks = c(terang.kodeTeks, gelap.kodeTeks),
        kodeKataKunci = c(terang.kodeKataKunci, gelap.kodeKataKunci),
        kodeKomentar = c(terang.kodeKomentar, gelap.kodeKomentar),
        petaLatar = c(terang.petaLatar, gelap.petaLatar),
        petaLatarBawah = c(terang.petaLatarBawah, gelap.petaLatarBawah),
        petaTeks = c(terang.petaTeks, gelap.petaTeks),
        petaTeksRedup = c(terang.petaTeksRedup, gelap.petaTeksRedup),
        petaChipLatar = c(terang.petaChipLatar, gelap.petaChipLatar),
        petaLabelLatar = c(terang.petaLabelLatar, gelap.petaLabelLatar),
        petaGaris = c(terang.petaGaris, gelap.petaGaris),
        petaNomorTeks = c(terang.petaNomorTeks, gelap.petaNomorTeks),
        akuariumAtas = c(terang.akuariumAtas, gelap.akuariumAtas),
        akuariumBawah = c(terang.akuariumBawah, gelap.akuariumBawah),
        ombak = c(terang.ombak, gelap.ombak),
        teksDiAdegan = c(terang.teksDiAdegan, gelap.teksDiAdegan),
        teksDiAdeganRedup = c(terang.teksDiAdeganRedup, gelap.teksDiAdeganRedup),
        rarityBiasa = c(terang.rarityBiasa, gelap.rarityBiasa),
        rarityLangka = c(terang.rarityLangka, gelap.rarityLangka),
        rarityEpik = c(terang.rarityEpik, gelap.rarityEpik),
        rarityLegenda = c(terang.rarityLegenda, gelap.rarityLegenda),
        rarityMitos = c(terang.rarityMitos, gelap.rarityMitos),
    )
}

private data class BintangKanvas(
    val x: Float,
    val y: Float,
    val ukuran: Float,
    val fase: Float,
)

/**
 * Lapisan animasi perpindahan siang ↔ malam yang digambar di atas seluruh aplikasi
 * selama transisi tema berlangsung.
 *
 * [menujuMalam] true untuk siang → malam (matahari terbenam, bulan naik, bintang muncul,
 * langit hangat senja), false untuk malam → siang (bulan turun, matahari terbit, fajar).
 * Semua elemen memudar masuk dan keluar sehingga tidak ada kejutan saat lapisan dilepas.
 */
@Composable
internal fun KanvasTransisiTema(
    menujuMalam: Boolean,
    kemajuan: Float,
    hemat: Boolean,
    modifier: Modifier = Modifier,
) {
    // Posisi bintang dibuat tetap (bukan acak tiap frame) supaya tidak berkedip liar.
    val bintang = remember {
        val acak = Random(731)
        List(34) {
            BintangKanvas(
                x = acak.nextFloat(),
                y = acak.nextFloat() * 0.54f + 0.02f,
                ukuran = 0.6f + acak.nextFloat() * 0.9f,
                fase = acak.nextFloat() * (2f * PI.toFloat()),
            )
        }
    }
    Canvas(modifier) {
        val p = kemajuan.coerceIn(0f, 1f)
        if (p <= 0f || p >= 1f) return@Canvas
        val w = size.width
        val h = size.height
        val sisi = min(w, h)
        // Selubung yang naik lalu turun: nol di kedua ujung transisi.
        val puncak = sin(PI * p).toFloat().coerceIn(0f, 1f)

        if (hemat) {
            // Mode hemat: cukup satu lapisan warna yang lembut, tanpa partikel dan bulan.
            val warna = if (menujuMalam) Color(0xFFF08A4B) else Color(0xFFFFC27A)
            drawRect(warna.copy(alpha = 0.22f * puncak))
            return@Canvas
        }

        val langitAtas = if (menujuMalam) Color(0xFF4B2A5E) else Color(0xFF2C3E6B)
        val langitBawah = if (menujuMalam) Color(0xFFF28A4B) else Color(0xFFFFB46B)
        val kekuatan = 0.52f * puncak
        drawRect(
            brush = Brush.verticalGradient(
                0f to langitAtas.copy(alpha = kekuatan * 0.9f),
                0.52f to langitAtas.copy(alpha = kekuatan * 0.12f),
                0.8f to langitBawah.copy(alpha = kekuatan * 0.82f),
                1f to Color.Transparent,
            ),
        )

        // Pita cahaya hangat di sekitar garis horizon.
        val yHorizon = h * 0.66f
        val tinggiPita = h * 0.24f
        drawRect(
            brush = Brush.verticalGradient(
                0f to Color.Transparent,
                0.5f to langitBawah.copy(alpha = 0.34f * puncak),
                1f to Color.Transparent,
                startY = yHorizon - tinggiPita / 2f,
                endY = yHorizon + tinggiPita / 2f,
            ),
            topLeft = Offset(0f, yHorizon - tinggiPita / 2f),
            size = Size(w, tinggiPita),
        )

        // Bintang: muncul saat malam tiba, memudar saat fajar menyingsing.
        val alfaBintang = if (menujuMalam) {
            halus(0.28f, 0.70f, p) * (1f - halus(0.86f, 1f, p))
        } else {
            (1f - halus(0.06f, 0.46f, p)) * halus(0f, 0.10f, p)
        }
        if (alfaBintang > 0.01f) {
            for (b in bintang) {
                val kelip = 0.62f + 0.38f * sin(p * 11f + b.fase)
                drawCircle(
                    color = Color(0xFFFFF4D2),
                    radius = sisi * 0.0018f * b.ukuran,
                    center = Offset(w * b.x, h * b.y),
                    alpha = (alfaBintang * kelip * 0.9f).coerceIn(0f, 1f),
                )
            }
        }

        val rMatahari = sisi * 0.095f
        val rBulan = sisi * 0.06f
        if (menujuMalam) {
            // Matahari perlahan turun ke horizon.
            val turun = halus(0.05f, 0.62f, p)
            val posMatahari = Offset(
                w * (0.78f + 0.08f * turun),
                h * (0.18f + 0.48f * turun),
            )
            val alfaMatahari = halus(0f, 0.10f, p) * (1f - halus(0.50f, 0.72f, p))
            if (alfaMatahari > 0.01f) gambarMatahari(posMatahari, rMatahari, alfaMatahari)

            // Bulan naik dari balik horizon kiri atas.
            val naik = halus(0.42f, 0.86f, p)
            val posBulan = Offset(w * 0.24f, h * (0.44f - 0.28f * naik))
            val alfaBulan = halus(0.46f, 0.68f, p) * (1f - halus(0.88f, 1f, p))
            if (alfaBulan > 0.01f) gambarBulan(posBulan, rBulan, alfaBulan)
        } else {
            // Bulan turun perlahan saat fajar.
            val turun = halus(0.04f, 0.50f, p)
            val posBulan = Offset(
                w * (0.26f - 0.08f * turun),
                h * (0.18f + 0.42f * turun),
            )
            val alfaBulan = halus(0f, 0.08f, p) * (1f - halus(0.28f, 0.52f, p))
            if (alfaBulan > 0.01f) gambarBulan(posBulan, rBulan, alfaBulan)

            // Matahari terbit naik ke kanan atas.
            val naik = halus(0.34f, 0.88f, p)
            val posMatahari = Offset(
                w * (0.76f + 0.04f * naik),
                h * (0.70f - 0.50f * naik),
            )
            val alfaMatahari = halus(0.36f, 0.56f, p) * (1f - halus(0.88f, 1f, p))
            if (alfaMatahari > 0.01f) gambarMatahari(posMatahari, rMatahari, alfaMatahari)
        }
    }
}

/** Halus bertahap 0..1 di antara dua tepi, dengan kurva S. */
private fun halus(tepi0: Float, tepi1: Float, x: Float): Float {
    if (tepi1 <= tepi0) return if (x >= tepi1) 1f else 0f
    val t = ((x - tepi0) / (tepi1 - tepi0)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private fun DrawScope.gambarMatahari(pos: Offset, r: Float, alfa: Float) {
    // Halo lembut di sekitar matahari.
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFD27A).copy(alpha = 0.55f * alfa),
                Color(0xFFFF9D4D).copy(alpha = 0.18f * alfa),
                Color.Transparent,
            ),
            center = pos,
            radius = r * 3.2f,
        ),
        radius = r * 3.2f,
        center = pos,
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFF4C2).copy(alpha = alfa),
                Color(0xFFFFB24D).copy(alpha = alfa),
            ),
            center = pos,
            radius = r,
        ),
        radius = r,
        center = pos,
    )
}

private fun DrawScope.gambarBulan(pos: Offset, r: Float, alfa: Float) {
    // Cahaya bulan tipis di sekeliling cakram.
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFF3C4).copy(alpha = 0.32f * alfa),
                Color.Transparent,
            ),
            center = pos,
            radius = r * 2.6f,
        ),
        radius = r * 2.6f,
        center = pos,
    )
    drawCircle(color = Color(0xFFFFF6D8), radius = r, center = pos, alpha = alfa)
    // Kawah samar agar cakram terbaca sebagai bulan, bukan lingkaran polos.
    drawCircle(
        color = Color(0xFFE7D9AE),
        radius = r * 0.28f,
        center = Offset(pos.x - r * 0.28f, pos.y - r * 0.18f),
        alpha = 0.55f * alfa,
    )
    drawCircle(
        color = Color(0xFFE0D0A0),
        radius = r * 0.18f,
        center = Offset(pos.x + r * 0.36f, pos.y + r * 0.30f),
        alpha = 0.45f * alfa,
    )
    drawCircle(
        color = Color(0xFFE7D9AE),
        radius = r * 0.14f,
        center = Offset(pos.x + r * 0.10f, pos.y - r * 0.48f),
        alpha = 0.35f * alfa,
    )
}
