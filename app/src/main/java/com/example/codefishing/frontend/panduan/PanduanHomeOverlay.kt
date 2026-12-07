package com.example.codefishing.frontend.panduan

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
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
 * Tinggi Nakhoda saat mengintip, sebagai pecahan tinggi layar. Karakter sengaja dibuat kecil:
 * ia hanya menampakkan diri dari sisi layar, bukan tokoh besar di tengah panggung.
 */
private const val FRaksiTinggiMaskot = 0.28f

/** Seberapa jauh karakter digeser keluar layar (pecahan lebarnya) supaya terlihat mengintip. */
private const val FRaksiKeluar = 0.35f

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
 * Sorotan interaktif di Home: layar diredupkan, satu tombol asli dibiarkan terlihat, dan Nakhoda
 * menjelaskannya dari sisi layar yang tidak menutupi tombol tersebut.
 *
 * Karakter digambar sebesar mungkin (satu sisi layar) dan panel ucapannya ditambatkan di sisi
 * yang berlawanan. Bila tombol yang disorot berada di kiri, Nakhoda pindah ke kanan, dan
 * sebaliknya. Untuk bilah lebar di tengah layar (tombol "Mulai Main"), karakter dan panel
 * diletakkan di atas dan di bawah bilah itu supaya sorotan tetap terlihat.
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
            // bawah overlay tidak tertekan tanpa sengaja. Tombol di panel tetap menerima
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
        val layarWPx = with(kerapatan) { maxWidth.toPx() }
        val layarHPx = with(kerapatan) { maxHeight.toPx() }
        // Tinggi karakter saat mengintip. Dihitung dari tinggi layar supaya ukurannya konsisten
        // di semua langkah, tidak membesar mengikuti sisa ruang panggung.
        val tinggiMaskotTarget = maxHeight * FRaksiTinggiMaskot

        val adaSorot = kotak != null
        // Karakter berdiri di sisi yang berlawanan dengan tombol yang sedang dijelaskan.
        val maskotKanan = kotak == null || kotak.center.x <= layarWPx / 2f

        val ruangAtasPx = if (kotak != null) (kotak.top - marginPx).coerceAtLeast(0f) else layarHPx
        val ruangBawahPx = if (kotak != null) (layarHPx - kotak.bottom - marginPx).coerceAtLeast(0f) else layarHPx

        // Bilah lebar di bagian tengah (mis. tombol "Mulai Main") tidak menyisakan sisi kiri/kanan
        // yang cukup. Untuk kasus ini karakter dan panel dipisah ke atas dan bawah bilah.
        val pitaTengah = kotak != null &&
            kotak.width > layarWPx * 0.70f &&
            kotak.height < layarHPx * 0.18f &&
            kotak.top > layarHPx * 0.20f &&
            kotak.bottom < layarHPx * 0.85f

        if (pitaTengah) {
            val maskotDiAtas = ruangAtasPx >= ruangBawahPx
            val tinggiMaskot = with(kerapatan) {
                (if (maskotDiAtas) ruangAtasPx else ruangBawahPx).toDp()
            }
            val tinggiPanel = with(kerapatan) {
                (if (maskotDiAtas) ruangBawahPx else ruangAtasPx).toDp()
            }
            Box(Modifier.fillMaxSize()) {
                Box(
                    Modifier
                        .align(if (maskotDiAtas) Alignment.TopCenter else Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(tinggiMaskot)
                        .padding(horizontal = margin),
                ) {
                    KotakMaskot(
                        modifier = Modifier.fillMaxSize(),
                        sisiKanan = maskotKanan,
                        langkah = langkah,
                        tinggiMaks = tinggiMaskotTarget,
                        rapatBawah = maskotDiAtas,
                    )
                }
                Box(
                    Modifier
                        .align(if (maskotDiAtas) Alignment.BottomCenter else Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(tinggiPanel)
                        .padding(horizontal = margin, vertical = margin),
                    contentAlignment = if (maskotDiAtas) Alignment.BottomCenter else Alignment.TopCenter,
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
                        modifier = Modifier
                            .widthIn(max = 560.dp)
                            .fillMaxWidth(),
                    )
                }
            }
        } else {
            // Seluruh panggung (panel + karakter) ditaruh di ruang yang lebih lapang terhadap
            // sorotan. Panel ditambatkan ke ujung terjauh dari sorotan; karakter kecil mengintip
            // dari sisi layar tepat di sebelah panel, bukan mengisi seluruh ruang.
            val panggungDiAtas = adaSorot && ruangAtasPx >= ruangBawahPx
            val tinggiPanggung = with(kerapatan) {
                (if (adaSorot) {
                    if (panggungDiAtas) ruangAtasPx else ruangBawahPx
                } else {
                    layarHPx
                }).toDp()
            }
            Box(Modifier.fillMaxSize()) {
                Column(
                    Modifier
                        .align(if (panggungDiAtas) Alignment.TopCenter else Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(tinggiPanggung)
                        .padding(horizontal = margin),
                ) {
                    if (panggungDiAtas) {
                        PanelPanduan(
                            halaman = halaman,
                            langkah = langkah,
                            tagAksi = tagAksi,
                            onAksi = { lanjut() },
                            onLewati = { lewati() },
                            modifier = Modifier.padding(top = margin),
                        )
                        Spacer(Modifier.height(12.dp))
                        // Panel di atas: karakter menempel ke tepi atas ruangnya supaya
                        // kepalanya mengintip tepat di bawah panel.
                        KotakMaskot(
                            modifier = Modifier.weight(1f),
                            sisiKanan = maskotKanan,
                            langkah = langkah,
                            tinggiMaks = tinggiMaskotTarget,
                            rapatBawah = false,
                        )
                    } else {
                        // Panel di bawah: karakter menempel ke tepi bawah ruangnya supaya
                        // badannya mengintip tepat di atas panel.
                        KotakMaskot(
                            modifier = Modifier.weight(1f),
                            sisiKanan = maskotKanan,
                            langkah = langkah,
                            tinggiMaks = tinggiMaskotTarget,
                            rapatBawah = true,
                        )
                        Spacer(Modifier.height(12.dp))
                        PanelPanduan(
                            halaman = halaman,
                            langkah = langkah,
                            tagAksi = tagAksi,
                            onAksi = { lanjut() },
                            onLewati = { lewati() },
                            modifier = Modifier.padding(bottom = margin),
                        )
                    }
                }
            }
        }
    }
}

/** Panel ucapan dengan lebar maksimum supaya tetap nyaman di tablet. */
@Composable
private fun PanelPanduan(
    halaman: LangkahPanduan,
    langkah: Int,
    tagAksi: String,
    onAksi: () -> Unit,
    onLewati: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        PanduanDialog(
            judul = halaman.judul,
            pesan = halaman.pesan,
            langkah = langkah,
            jumlah = langkahPanduan.size,
            teksAksi = t(halaman.aksi),
            tagAksi = tagAksi,
            onAksi = onAksi,
            onLewati = onLewati,
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
        )
    }
}

/**
 * Karakter Nakhoda yang mengintip dari sisi layar.
 *
 * Ukurannya dikunci ke [tinggiMaks] (pecahan tinggi layar) agar tidak membesar mengikuti sisa
 * ruang. Karakter menempel ke tepi vertikal ruangnya sesuai [rapatBawah] (dekat panel di atas atau
 * di bawahnya), lalu digeser keluar layar sebagian supaya hanya menampakkan diri dari pinggir.
 * `key(langkah)` memulai ulang animasi masuk setiap halaman berganti.
 */
@Composable
private fun KotakMaskot(
    modifier: Modifier,
    sisiKanan: Boolean,
    langkah: Int,
    tinggiMaks: Dp,
    rapatBawah: Boolean,
) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val tinggi = min(maxHeight, tinggiMaks)
        val lebar = min(tinggi * RASIO_NAKHODA, maxWidth * 0.9f)
        val tinggiFinal = lebar / RASIO_NAKHODA
        // Sebagian badan sengaja dibiarkan keluar layar: itu yang membuatnya terbaca "mengintip",
        // bukan berdiri penuh di tengah.
        val geser = lebar * FRaksiKeluar
        val penempatan = when {
            rapatBawah && sisiKanan -> Alignment.BottomEnd
            rapatBawah -> Alignment.BottomStart
            sisiKanan -> Alignment.TopEnd
            else -> Alignment.TopStart
        }
        key(langkah) {
            PanduanNakhoda(
                modifier = Modifier
                    .align(penempatan)
                    .offset(x = if (sisiKanan) geser else -geser)
                    .size(lebar, tinggiFinal),
                sisiKanan = sisiKanan,
            )
        }
    }
}
