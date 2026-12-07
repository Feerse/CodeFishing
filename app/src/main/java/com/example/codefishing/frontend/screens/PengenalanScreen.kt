package com.example.codefishing.frontend.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.codefishing.core.LocalContainer
import com.example.codefishing.core.TagUji
import com.example.codefishing.core.art.Art
import com.example.codefishing.core.i18n.t
import com.example.codefishing.core.nav.BottomItem
import com.example.codefishing.core.nav.DrawerItem
import com.example.codefishing.pemula.AksesSandbox
import com.example.codefishing.pemula.PengalamanPython
import com.example.codefishing.frontend.components.Gambar
import com.example.codefishing.frontend.components.GambarKontras
import com.example.codefishing.frontend.components.TombolSekunder
import com.example.codefishing.frontend.components.TombolUtama
import com.example.codefishing.frontend.components.gambarIkanKecil
import com.example.codefishing.ui.theme.LocalWarna
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private data class Halaman(
    val judul: String,
    val isi: String,
    /** Null berarti halaman memakai ilustrasi khusus (lihat [PratinjauAkuarium]/[PratinjauMenu]). */
    val gambar: Int?,
    val gambarTerang: Int? = gambar,
    /** True bila halaman tanpa gambar memakai pratinjau menu, bukan akuarium. */
    val menu: Boolean = false,
)

private val halaman = listOf(
    Halaman("Belajar Python sambil memancing", "Semua soal dan kode memakai Python.", Art.logo_codefishing),
    // Halaman statis untuk isi drawer: drawer asli berada di bawah scrim overlay panduan, jadi
    // lebih aman dijelaskan di sini daripada dibuka saat sorotan berlangsung.
    Halaman(
        "Kenali menumu",
        "Menu di kiri atas membuka semua bagian. Bilah bawah memindahkanmu cepat antar bagian.",
        null,
        menu = true,
    ),
    Halaman("Pilih umpan kode yang benar", "Jawaban benar menangkap ikan.", Art.kaleng_umpan),
    Halaman(
        "Tulis programmu sendiri",
        "Mode Expert: kodemu menggerakkan kapal.",
        Art.ilustrasi_editor_kode,
        Art.ilustrasi_editor_kode_terang,
    ),
    // Halaman terakhir memakai pratinjau akuarium berisi ikan, bukan gambar latar kosong.
    Halaman("Kumpulkan ikan di akuarium", "Semua jalan offline, tanpa internet.", null),
)

/**
 * Halaman pertanyaan pengalaman Python. Hanya ditambahkan pada pembukaan pertama yang belum
 * pernah dijawab, supaya pemain baru bisa langsung memakai Mode Sandbox bila memang sudah paham.
 */
private val halamanTanya = Halaman(
    "Apakah kamu baru belajar Python?",
    "Jawabanmu menentukan kapan Mode Sandbox terbuka. Bisa diubah nanti di Pengaturan.",
    null,
)

/** Ikan yang berenang di pratinjau: nama aset, ukuran relatif tinggi panggung, dan lajur vertikal. */
private data class IkanPratinjau(val gambar: String, val ukuran: Float, val lajur: Float, val laju: Float)

private val ikanPratinjau = listOf(
    IkanPratinjau("ikan_hiu_merah", 0.34f, 0.30f, 0.52f),
    IkanPratinjau("ikan_kakap_merah", 0.23f, 0.50f, 0.68f),
    IkanPratinjau("ikan_mas", 0.17f, 0.70f, 0.86f),
)

/**
 * 14 Pengenalan. Frontend.
 * Halaman bergambar TANPA toolbar. Muncul sekali saat pertama dibuka, bisa dilihat lagi dari
 * Pengaturan. Pada pembukaan pertama, satu halaman pertanyaan pengalaman Python ditambahkan di
 * akhir agar Mode Sandbox bisa langsung terbuka bagi pemain yang sudah paham Python.
 */
@Composable
fun PengenalanScreen(onSelesai: () -> Unit) {
    val c = LocalContainer.current
    // Hanya pembukaan pertama yang belum menjawab. Saat dibuka ulang dari Pengaturan,
    // halaman pertanyaan dilewati sehingga pemain melihat pengenalan yang sama seperti dulu.
    val perluTanya = remember { !c.progress.onboardingSeen && c.progress.pengalamanPython == null }
    val daftar = remember(perluTanya) { if (perluTanya) halaman + halamanTanya else halaman }
    var i by rememberSaveable { mutableIntStateOf(0) }
    val warna = LocalWarna.current
    val h = daftar[i]
    val terakhir = i == daftar.lastIndex
    val tanya = perluTanya && terakhir

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag(TagUji.LAYAR_PENGENALAN)
            .background(Brush.verticalGradient(listOf(warna.latarAtas, warna.latarBawah)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (tanya) {
                PilihanPengalaman(
                    onPilih = { pengalaman ->
                        c.progress.pengalamanPython = pengalaman
                        // Pemain yang sudah bisa Python tidak perlu melihat banner "Sandbox terbuka".
                        if (pengalaman == PengalamanPython.MAHIR) c.progress.sandboxDiumumkan = true
                        onSelesai()
                    },
                )
            } else {
                val gambar = if (warna.gelap) h.gambar else h.gambarTerang
                if (gambar != null) {
                    Gambar(gambar, null, Modifier.fillMaxWidth().height(260.dp))
                } else if (h.menu) {
                    PratinjauMenu(Modifier.fillMaxWidth().aspectRatio(1f))
                } else {
                    PratinjauAkuarium(Modifier.fillMaxWidth().aspectRatio(4f / 3f))
                }
            }
        }
        Text(t(h.judul), style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        Text(
            t(h.isi),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp, bottom = 16.dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 16.dp)) {
            daftar.indices.forEach { n ->
                Box(
                    Modifier.size(8.dp).clip(CircleShape).background(
                        if (n == i) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    ),
                )
            }
        }
        // Halaman pertanyaan memakai dua kartu pilihan sebagai tombol utama, jadi baris tombol
        // "Lewati/Mulai" tidak ditampilkan.
        if (!tanya) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!terakhir) {
                    TombolSekunder(t("Lewati"), onSelesai, Modifier.weight(1f).testTag(TagUji.PENGENALAN_LEWATI))
                }
                TombolUtama(t(if (terakhir) "Mulai" else "Lanjut"), { if (terakhir) onSelesai() else i++ }, Modifier.weight(1f).testTag(TagUji.PENGENALAN_LANJUT))
            }
        }
    }
}

/** Dua pilihan pengalaman Python pada halaman terakhir pengenalan. */
@Composable
private fun PilihanPengalaman(onPilih: (PengalamanPython) -> Unit) {
    val warna = LocalWarna.current
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        KartuPilihan(
            judul = t("Aku baru di Python"),
            isi = t("Mulai dari dasar: Sandbox terbuka setelah {} stage kuis.", AksesSandbox.SYARAT_STAGE),
            ikon = if (warna.gelap) Art.ikon_mode_belajar else Art.ikon_mode_belajar_terang,
            aksen = MaterialTheme.colorScheme.primary,
            onClick = { onPilih(PengalamanPython.BARU) },
        )
        KartuPilihan(
            judul = t("Aku sudah bisa Python"),
            isi = t("Mode Sandbox langsung terbuka untukmu."),
            ikon = if (warna.gelap) Art.ikon_mode_expert else Art.ikon_mode_expert_terang,
            aksen = MaterialTheme.colorScheme.tertiary,
            onClick = { onPilih(PengalamanPython.MAHIR) },
        )
    }
}

/** Kartu pilihan besar dengan ikon; satu ketukan langsung menyelesaikan pengenalan. */
@Composable
private fun KartuPilihan(
    judul: String,
    isi: String,
    ikon: Int,
    aksen: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
) {
    val warna = LocalWarna.current
    val bentuk = RoundedCornerShape(22.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(bentuk)
            .background(warna.kartu)
            .border(1.dp, aksen.copy(alpha = 0.45f), bentuk)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(aksen.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Gambar(ikon, null, Modifier.size(30.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(judul, style = MaterialTheme.typography.titleMedium)
            Text(
                isi,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Pratinjau mini toolbar, isi drawer, dan bottom navigation. Dipakai pada halaman
 * "Kenali menumu" supaya pemain mengenali menu sebelum benar-benar masuk ke Home.
 *
 * Ikon diambil dari [DrawerItem] dan [BottomItem] yang sama dengan menu asli, jadi pratinjau
 * tidak akan melenceng bila suatu saat ada menu baru.
 */
@Composable
private fun PratinjauMenu(modifier: Modifier = Modifier) {
    val warna = LocalWarna.current
    val gelap = warna.gelap
    val bentuk = RoundedCornerShape(24.dp)
    val bentukPill = RoundedCornerShape(50)

    Column(
        modifier
            .clip(bentuk)
            .background(warna.kartu)
            .border(1.dp, warna.garis, bentuk)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HamburgerMini()
            Text(
                "CodeFishing",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )
            Box(
                Modifier
                    .clip(bentukPill)
                    .background(warna.aksi.copy(alpha = 0.14f))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    t("Menu"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(warna.garis))
        DrawerItem.entries.forEach { item ->
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Gambar(
                    if (gelap) item.ikon else item.ikonTerang,
                    null,
                    Modifier.size(18.dp),
                )
                Text(
                    t(item.label),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(warna.garis))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(bentukPill)
                .background(warna.kartuLembut)
                .border(1.dp, warna.garis, bentukPill)
                .padding(vertical = 6.dp),
        ) {
            BottomItem.entries.forEach { item ->
                Column(
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Gambar(
                        if (gelap) item.ikon else item.ikonTerang,
                        null,
                        Modifier.size(17.dp),
                    )
                    Text(
                        t(item.label),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** Tiga garis hamburger kecil untuk pratinjau toolbar. */
@Composable
private fun HamburgerMini() {
    Column(
        Modifier.size(20.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        repeat(3) {
            Box(
                Modifier
                    .fillMaxWidth(0.8f)
                    .height(2.dp)
                    .background(
                        MaterialTheme.colorScheme.onSurface,
                        RoundedCornerShape(1.dp),
                    ),
            )
        }
    }
}

/**
 * Pratinjau akuarium: air, pasir, karang, dan rumput laut yang sama dengan layar Akuarium,
 * ditambah tiga ikan yang berenang pelan dan gelembung yang naik. Dipakai di halaman terakhir
 * pengenalan agar pemain melihat isi akuarium, bukan gambar latar kosong.
 */
@Composable
private fun PratinjauAkuarium(modifier: Modifier = Modifier) {
    val warna = LocalWarna.current
    val kepadatan = LocalDensity.current
    val transisi = rememberInfiniteTransition(label = "pratinjau_akuarium")
    val waktu by transisi.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing)),
        label = "waktu_akuarium",
    )
    val bentuk = RoundedCornerShape(24.dp)

    Box(modifier.clip(bentuk).background(warna.akuariumBawah)) {
        Gambar(
            if (warna.gelap) Art.latar_akuarium else Art.latar_akuarium_terang,
            null,
            Modifier.fillMaxSize(),
            ContentScale.Crop,
        )

        BoxWithConstraints(Modifier.fillMaxSize()) {
            val lebarPx = with(kepadatan) { maxWidth.toPx() }
            val tinggiPx = with(kepadatan) { maxHeight.toPx() }

            // Dasar akuarium, ukurannya mengikuti tinggi panggung agar tetap rapi di layar kecil.
            Gambar(
                Art.pasir_dasar,
                null,
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(maxHeight * 0.16f),
                ContentScale.FillBounds,
            )
            Gambar(
                Art.kelp_1,
                null,
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = maxWidth * 0.02f, bottom = maxHeight * 0.10f)
                    .size(maxHeight * 0.16f, maxHeight * 0.44f),
            )
            Gambar(
                Art.karang_oranye,
                null,
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = maxWidth * 0.14f, bottom = maxHeight * 0.08f)
                    .size(maxHeight * 0.16f),
            )
            Gambar(
                Art.batu_1,
                null,
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(end = maxWidth * 0.16f, bottom = maxHeight * 0.09f)
                    .size(maxHeight * 0.26f, maxHeight * 0.16f),
            )
            Gambar(
                Art.karang_pink,
                null,
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = maxWidth * 0.06f, bottom = maxHeight * 0.10f)
                    .size(maxHeight * 0.14f),
            )
            Gambar(
                Art.kelp_3,
                null,
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = maxWidth * 0.02f, bottom = maxHeight * 0.09f)
                    .size(maxHeight * 0.15f, maxHeight * 0.34f),
            )
            Gambar(
                Art.bintang_laut,
                null,
                Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = maxWidth * 0.26f, bottom = maxHeight * 0.04f)
                    .size(maxHeight * 0.11f),
            )

            // Gelembung naik pelan dari dasar.
            repeat(4) { b ->
                val fase = (waktu * 2.2f + b / 4f) % 1f
                Gambar(
                    Art.gelembung,
                    null,
                    Modifier
                        .offset {
                            IntOffset(
                                (lebarPx * (0.08f + 0.19f * b)).roundToInt(),
                                ((1f - fase) * tinggiPx * 0.74f).roundToInt(),
                            )
                        }
                        .size(maxHeight * (0.05f + (b % 2) * 0.015f))
                        .alpha(if (warna.gelap) 0.55f else 0.32f),
                    warna = if (warna.gelap) null else warna.petaGaris,
                )
            }

            ikanPratinjau.forEachIndexed { i, ikan ->
                val ukuran = maxHeight * ikan.ukuran
                val ukuranPx = with(kepadatan) { ukuran.toPx() }
                // Satu siklus penuh = berenang ke kanan lalu kembali, dengan laju berbeda per ikan.
                val fase = (waktu * ikan.laju + i * 0.31f) % 1f
                val x = ((sin(2 * PI * fase).toFloat()) + 1f) / 2f
                val arah = cos(2 * PI * fase).toFloat()
                val goyang = sin(2 * PI * (fase * 2f + i * 0.4f)).toFloat()
                // Sisip kecil di kiri-kanan agar ikan tidak terpotong sudut kartu.
                val sisip = lebarPx * 0.05f
                val rentang = (lebarPx - ukuranPx - sisip * 2f).coerceAtLeast(0f)
                Box(
                    Modifier
                        .offset {
                            IntOffset(
                                (sisip + x * rentang).roundToInt(),
                                ((ikan.lajur + goyang * 0.04f) * tinggiPx - ukuranPx / 2f).roundToInt(),
                            )
                        }
                        .size(ukuran),
                ) {
                    GambarKontras(
                        gambarIkanKecil(ikan.gambar),
                        null,
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                // Aset ikan menghadap kanan; balik saat berenang ke kiri.
                                scaleX = if (arah >= 0f) 1f else -1f
                                rotationZ = goyang * 4f
                            },
                    )
                }
            }
        }

        Box(Modifier.matchParentSize().border(1.dp, warna.garis, bentuk))
    }
}
