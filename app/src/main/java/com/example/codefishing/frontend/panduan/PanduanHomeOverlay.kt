package com.example.codefishing.frontend.panduan

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.codefishing.core.LocalContainer
import com.example.codefishing.core.TagUji
import com.example.codefishing.core.audio.Sfx
import com.example.codefishing.core.i18n.t
import com.example.codefishing.ui.theme.LocalWarna

/** Satu halaman panduan. [kunci] null berarti halaman tanpa sorotan (pembuka/penutup). */
private data class LangkahPanduan(
    val kunci: String?,
    val judul: String,
    val pesan: String,
    val aksi: String,
)

/**
 * Urutan sengaja dibuat pendek: sapaan, tiga tombol yang benar-benar ada di Home, lalu penutup.
 * Isi drawer dijelaskan di halaman Pengenalan karena drawer berada di bawah scrim overlay.
 */
private val langkahPanduan = listOf(
    LangkahPanduan(
        null,
        "Halo, aku Nakhoda!",
        "Aku akan menunjukkan cara berlayar sebentar, ya.",
        "Lanjut",
    ),
    LangkahPanduan(
        KunciPanduan.HAMBURGER,
        "Menu utama",
        "Semua menu ada di sini: Home, Mode Belajar, Mode Expert, Akuarium, dan Pengaturan.",
        "Lanjut",
    ),
    LangkahPanduan(
        KunciPanduan.BAWAH,
        "Pindah cepat",
        "Gunakan bilah bawah untuk berpindah bagian tanpa kehilangan progres.",
        "Lanjut",
    ),
    LangkahPanduan(
        KunciPanduan.LANJUT,
        "Mulai memancing",
        "Tekan Mulai Main untuk memilih cara bermain. Progresmu tersimpan otomatis.",
        "Lanjut",
    ),
    LangkahPanduan(
        null,
        "Selamat berlayar!",
        "Panduan ini bisa diputar lagi kapan saja dari Pengaturan.",
        "Mengerti",
    ),
)

/**
 * Sorotan interaktif di Home: layar diredupkan, satu tombol asli dibiarkan terlihat, dan kartu
 * ucapan menjelaskannya dari ruang kosong terdekat.
 *
 * Kartu ditaruh di sisi yang lebih lapang terhadap tombol yang disorot, jadi sorotan tidak pernah
 * tertutup. Untuk bilah lebar di tengah layar (tombol "Mulai Main"), kartu memilih sisi atas atau
 * bawah yang menyisakan ruang paling banyak.
 *
 * Posisi tombol diambil dari [PanduanAnchorState] yang diisi `Modifier.panduanAnchor` saat layout.
 * Tidak ada koordinat yang dipatok, jadi sorotan tetap tepat di layar kecil, tablet, maupun
 * perangkat dengan inset status bar yang berbeda.
 */
@Composable
fun PanduanHomeOverlay(
    anchors: PanduanAnchorState,
    onSelesai: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val audio = LocalContainer.current.audio
    val warna = LocalWarna.current
    var langkah by rememberSaveable { mutableIntStateOf(0) }
    val halaman = langkahPanduan[langkah]
    val kotak = halaman.kunci?.let { anchors.ambil(it) }

    fun lanjut() {
        audio.play(Sfx.Klik)
        if (PanduanLangkah.selesai(langkah, langkahPanduan.size)) onSelesai() else langkah++
    }

    fun lewati() {
        audio.play(Sfx.Klik)
        onSelesai()
    }

    // Back di tengah panduan sama dengan melewatinya; pemain tidak perlu mencari tombol.
    BackHandler { lewati() }

    val tagAksi = if (langkah == 0) TagUji.PANDUAN_MULAI else TagUji.PANDUAN_LANJUT

    BoxWithConstraints(
        modifier
            .fillMaxSize()
            .testTag(TagUji.PANDUAN_OVERLAY)
            // Menelan ketukan di mana pun, termasuk di dalam lubang sorotan, supaya tombol di
            // bawah overlay tidak tertekan tanpa sengaja. Tombol di kartu tetap menerima
            // ketukan lebih dulu karena berada di lapisan atas.
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {},
    ) {
        val skrim = Color.Black.copy(alpha = 0.72f)
        val jariJari = 18.dp

        Canvas(Modifier.fillMaxSize()) {
            if (kotak == null) {
                drawRect(skrim)
                return@Canvas
            }
            // Lubang dibuat dengan aturan EvenOdd: persegi penuh dikurangi satu round-rect.
            // Tidak perlu BlendMode.Clear maupun lapisan offscreen, jadi aman di semua API.
            val luar = 6.dp.toPx()
            val r = jariJari.toPx()
            val lubang = Rect(
                left = kotak.left - luar,
                top = kotak.top - luar,
                right = kotak.right + luar,
                bottom = kotak.bottom + luar,
            )
            val path = Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(Rect(Offset.Zero, size))
                addRoundRect(
                    RoundRect(
                        left = lubang.left,
                        top = lubang.top,
                        right = lubang.right,
                        bottom = lubang.bottom,
                        topLeftCornerRadius = CornerRadius(r, r),
                        topRightCornerRadius = CornerRadius(r, r),
                        bottomRightCornerRadius = CornerRadius(r, r),
                        bottomLeftCornerRadius = CornerRadius(r, r),
                    ),
                )
            }
            drawPath(path, skrim)
            // Garis ganda: lingkar lembut sebagai "cahaya", lalu garis koral tipis sebagai penegas.
            drawRoundRect(
                color = warna.aksi.copy(alpha = 0.30f),
                topLeft = lubang.topLeft,
                size = lubang.size,
                cornerRadius = CornerRadius(r, r),
                style = Stroke(width = 8.dp.toPx()),
            )
            drawRoundRect(
                color = warna.aksi,
                topLeft = lubang.topLeft,
                size = lubang.size,
                cornerRadius = CornerRadius(r, r),
                style = Stroke(width = 2.dp.toPx()),
            )
        }

        val kerapatan = LocalDensity.current
        val margin = 16.dp
        val marginPx = with(kerapatan) { margin.toPx() }
        val layarHPx = with(kerapatan) { maxHeight.toPx() }

        val adaSorot = kotak != null
        val ruangAtasPx = if (kotak != null) (kotak.top - marginPx).coerceAtLeast(0f) else layarHPx
        val ruangBawahPx = if (kotak != null) (layarHPx - kotak.bottom - marginPx).coerceAtLeast(0f) else layarHPx

        // Kartu ditaruh di ruang kosong yang lebih lapang supaya tidak menutupi tombol yang
        // disorot. Halaman pembuka/penutup (tanpa sorotan) menaruh kartu di bawah.
        val kartuDiAtas = adaSorot && ruangAtasPx > ruangBawahPx

        Box(
            Modifier
                .align(if (kartuDiAtas) Alignment.TopCenter else Alignment.BottomCenter)
                .padding(horizontal = margin, vertical = margin)
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
        ) {
            PanduanDialog(
                judul = halaman.judul,
                pesan = halaman.pesan,
                langkah = langkah,
                jumlah = langkahPanduan.size,
                teksAksi = t(halaman.aksi),
                tagAksi = tagAksi,
                onAksi = { lanjut() },
                onLewati = { lewati() },
            )
        }
    }
}
