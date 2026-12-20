package com.example.codefishing.frontend.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.animation.ValueAnimator
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.selected
import android.content.Context
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import com.example.codefishing.frontend.peta.TransisiBerlayar
import com.example.codefishing.frontend.peta.SuasanaLaut
import com.example.codefishing.core.LocalContainer
import com.example.codefishing.core.TagUji
import com.example.codefishing.core.art.Art
import com.example.codefishing.core.audio.Sfx
import com.example.codefishing.core.audio.TemaMusik
import com.example.codefishing.core.db.IkanEntity
import com.example.codefishing.core.db.StageStatusRow
import com.example.codefishing.core.i18n.LocalTeks
import com.example.codefishing.core.i18n.t
import com.example.codefishing.core.nav.AppNavigator
import com.example.codefishing.core.nav.Screen
import com.example.codefishing.frontend.components.gambarIkanKecil
import com.example.codefishing.frontend.components.GambarKontras
import com.example.codefishing.frontend.components.AuraIkan
import com.example.codefishing.frontend.components.BarProgres
import com.example.codefishing.frontend.components.ChipTier
import com.example.codefishing.frontend.components.Gambar
import com.example.codefishing.frontend.components.Kartu
import com.example.codefishing.frontend.components.TombolUtama
import com.example.codefishing.frontend.components.gambarIkan
import com.example.codefishing.frontend.peta.PetaGeometri
import com.example.codefishing.frontend.peta.PetaLatar
import com.example.codefishing.frontend.peta.TitikPeta
import com.example.codefishing.pemula.ProgresPeta
import com.example.codefishing.ui.theme.LocalWarna
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

private sealed interface PilihanPeta {
    data class Stage(val nomor: Int) : PilihanPeta
    data object Gerbang : PilihanPeta
    /** Pratinjau Segitiga Bermuda di ujung peta Antartika (belum bisa dimainkan). */
    data object Bermuda : PilihanPeta
}

/** Peta yang sedang ditampilkan. Antartika terbuka setelah stage 1-10 selesai. */
private enum class PetaAktif { PASIFIK, ANTARTIKA }

/**
 * Jarak dari tepi bawah layar ke tepi atas pill navigasi, di luar inset bilah sistem: 8dp padding
 * + 56dp pill + 8dp sela. Dipakai elemen yang menempel ke tepi bawah (kompas, lembar detail stage)
 * supaya tidak tertabrak pill. Inset bilah sistem dihitung terpisah lewat [WindowInsets].
 */
private val JARAK_NAV_PETA = 72.dp

/**
 * Tinggi selubung pudar tipis di tepi bawah peta. Peta digambar penuh sampai tepi bawah, jadi ini
 * hanya alas tempat pill navigasi duduk (setinggi pill + inset bilah sistem). Node stage terakhir
 * maupun laut di ujung peta tetap terlihat di atasnya — tidak ada bidang kosong yang tersisa.
 */
private val PUDAR_PETA = 108.dp

/**
 * 03 Peta Perairan: peta nautical vertikal yang digeser ke atas-bawah.
 * Latar peta dirender dari SVG; rute, node stage, kapal, dan info dibuat native Compose.
 */
@Composable
fun PetaScreen(
    nav: AppNavigator,
    padding: PaddingValues,
    onTransisi: (Boolean) -> Unit = {},
) {
    val c = LocalContainer.current
    val warna = LocalWarna.current
    val stages by c.game.observeStages().collectAsState(emptyList())
    val ikan by produceState<List<IkanEntity>>(emptyList()) { value = c.game.semuaIkan() }
    val petaIkan = remember(ikan) { ikan.associateBy { it.id } }
    val context = LocalContext.current
    // Untuk teks di dalam lambda non-@Composable (semantics, clickable).
    val tr = LocalTeks.current

    // Pilihan manual pemain; null = ikut peta stage terakhir / stage yang sedang aktif.
    var petaPilihan by rememberSaveable { mutableStateOf<PetaAktif?>(null) }
    // Stage yang diketuk: kapal ikut pindah ke node tersebut.
    var kapalPilihan by remember { mutableStateOf<Int?>(null) }
    val selesaiPasifik = stages.count {
        it.nomor <= ProgresPeta.STAGE_PASIFIK_TERAKHIR && it.status == "selesai"
    }
    val antartikaTerbuka = ProgresPeta.antartikaTerbuka(selesaiPasifik)
    val stageAktifGlobal = ProgresPeta.stageAktif(stages, { it.status }, { it.terbuka == 1 })
    // Peta awal mengikuti peta tempat stage aktif global berada — bukan stage yang terakhir
    // dimainkan. Pemain yang sudah di Antartika lalu mengulang stage Pasifik tetap dibawa ke
    // Antartika saat peta dibuka. Pilihan manual pemain ([petaPilihan]) tetap menimpa.
    val petaAktif = petaPilihan ?: if (
        ProgresPeta.awalDiAntartika(antartikaTerbuka, stageAktifGlobal?.nomor)
    ) {
        PetaAktif.ANTARTIKA
    } else {
        PetaAktif.PASIFIK
    }
    // Sebelum data stage termuat, peta masih menebak Pasifik. Jangan ikut mengganti musik
    // berdasarkan tebakan itu; tunggu data (atau pilihan manual pemain) dulu.
    val petaSiap = petaPilihan != null || stages.isNotEmpty()

    fun nomorLokal(nomor: Int): Int =
        if (petaAktif == PetaAktif.ANTARTIKA) nomor - ProgresPeta.STAGE_PASIFIK_TERAKHIR else nomor

    fun diPeta(nomor: Int): Boolean =
        if (petaAktif == PetaAktif.ANTARTIKA) {
            ProgresPeta.diAntartika(nomor)
        } else {
            !ProgresPeta.diAntartika(nomor)
        }

    fun titikLokal(lokal: Int): TitikPeta? =
        if (petaAktif == PetaAktif.ANTARTIKA) {
            PetaGeometri.titikStageAntartika(lokal)
        } else {
            PetaGeometri.titikStage(lokal)
        }

    val stagePeta = stages.filter { diPeta(it.nomor) }
    val jumlahSelesaiPeta = stagePeta.count { it.status == "selesai" }
    // Progres keseluruhan (Pasifik + Antartika) supaya angka terus bertambah sampai stage 20,
    // tidak mentok di 10 saat peta Pasifik selesai.
    val jumlahSelesaiTotal = stages.count { it.status == "selesai" }
    // Bermuda adalah lanjutan Antartika, jadi pratinjaunya selalu memakai progres Antartika
    // meskipun toolbar dibuka saat peta Pasifik sedang tampil.
    val jumlahSelesaiAntartika = stages.count {
        ProgresPeta.diAntartika(it.nomor) && it.status == "selesai"
    }
    val totalStage = stages.size.coerceAtLeast(PetaGeometri.JUMLAH_STAGE)
    val stageAktif = stagePeta.firstOrNull { it.status != "selesai" && it.terbuka == 1 }
        ?: stagePeta.lastOrNull()
    // Kapal berlabuh di stage aktif pada peta yang sedang tampil (atau stage terakhir peta itu
    // bila semua selesai), kecuali pemain mengetuk node lain. Posisi terakhir yang dimainkan
    // (stage_terakhir_id) tidak lagi mempengaruhi kapal.
    val nomorKapal = PetaGeometri.nomorKapal(
        kapalPilihan?.takeIf { diPeta(it) }?.let { nomorLokal(it) },
        stageAktif?.nomor?.let { nomorLokal(it) },
    )
    val titikKapal = titikLokal(nomorKapal) ?: PetaGeometri.stage.first()

    // Fokus kapal hanya berlaku di peta tempat node diketuk.
    LaunchedEffect(petaAktif) { kapalPilihan = null }

    // Beri tahu AudioManager tema peta yang sedang tampil. Hanya layar ini yang bisa berganti
    // tema tanpa pindah layar (Pasifik <-> Antartika), jadi hanya di sini treknya diatur.
    LaunchedEffect(petaAktif, petaSiap) {
        if (petaSiap) {
            c.audio.setLayarMusik(
                TemaMusik.untuk(Screen.Peta, antartika = petaAktif == PetaAktif.ANTARTIKA),
            )
        }
    }

    // Peta berupa WebP hasil render sekali (PetaLatar): bila sudah ada di memori langsung tampil,
    // bila belum didekode di thread latar tanpa menahan komposisi layar.
    val latarPeta by produceState(
        PetaLatar.dapat(!warna.gelap, petaAktif == PetaAktif.ANTARTIKA),
        warna.gelap,
        petaAktif,
    ) {
        val antartika = petaAktif == PetaAktif.ANTARTIKA
        value = PetaLatar.dapat(!warna.gelap, antartika) ?: withContext(Dispatchers.IO) {
            PetaLatar.ambil(context, !warna.gelap, antartika)
        }
    }
    var terpilih by remember { mutableStateOf<PilihanPeta?>(null) }
    var pilihanTampil by remember { mutableStateOf<PilihanPeta?>(null) }

    // Peta lawan dimuat lebih dulu di latar (PetaLatar menyimpan dua peta) sehingga pelayaran antar
    // peta langsung menampilkan peta tujuan begitu layar transisi terbuka.
    LaunchedEffect(antartikaTerbuka, warna.gelap, petaAktif) {
        if (antartikaTerbuka) {
            withContext(Dispatchers.IO) {
                PetaLatar.ambil(context, !warna.gelap, petaAktif != PetaAktif.ANTARTIKA)
            }
        }
    }

    // Status tampil/sembunyi toolbar peta disimpan antar sesi.
    val prefsPeta = remember(context) { context.getSharedPreferences("peta_prefs", Context.MODE_PRIVATE) }
    var toolbarTampil by rememberSaveable { mutableStateOf(prefsPeta.getBoolean("toolbar_tampil", false)) }
    fun aturToolbar(tampil: Boolean) {
        toolbarTampil = tampil
        prefsPeta.edit().putBoolean("toolbar_tampil", tampil).apply()
    }

    // Pelayaran antar peta: petaAktif baru diganti saat layar transisi tertutup penuh.
    var berlayarKe by remember { mutableStateOf<PetaAktif?>(null) }
    var berlayarDari by remember { mutableStateOf(PetaAktif.PASIFIK) }
    // Tirai berlayar digambar di dalam layar ini, jadi bottom bar Scaffold ada di atasnya. Layar
    // induk diberi tahu supaya menyembunyikan pill navigasi selama tirai terbuka.
    LaunchedEffect(berlayarKe != null) { onTransisi(berlayarKe != null) }
    DisposableEffect(Unit) { onDispose { onTransisi(false) } }
    fun mulaiBerlayar(tujuan: PetaAktif) {
        if (berlayarKe != null || tujuan == petaAktif) return
        terpilih = null
        berlayarDari = petaAktif
        berlayarKe = tujuan
        c.audio.play(Sfx.Cipratan)
    }
    val scroll = rememberScrollState()
    // Dinaikkan setiap kompas diketuk agar peta bergeser ke stage terakhir.
    var mintaGeser by remember { mutableIntStateOf(0) }

    LaunchedEffect(terpilih) {
        if (terpilih != null) pilihanTampil = terpilih
    }
    BackHandler(enabled = terpilih != null) { terpilih = null }

    // Tinggi bilah atas Scaffold (bilah status + toolbar hamburger). Peta digambar sampai tepi
    // layar, jadi nilai ini dipakai ulang untuk menjorokkan chip peta dari bawah toolbar dan untuk
    // tinggi selubung pudar di tepi atas.
    val tinggiToolbar = padding.calculateTopPadding()
    // Jarak bebas bawah untuk elemen yang menempel ke tepi: pill navigasi (di luar inset bilah
    // sistem). Dihitung dari inset nyata perangkat supaya tidak meleset di HP ber-tombol maupun
    // bergestur.
    val ruangBawahNav = WindowInsets.navigationBars.asPaddingValues()
        .calculateBottomPadding() + JARAK_NAV_PETA

    Box(
        Modifier
            .fillMaxSize()
            // Atas dan bawah sengaja tanpa padding Scaffold: peta mengisi seluruh layar dan toolbar
            // hamburger maupun pill navigasi mengapung DI ATASNYA. Dulu peta berhenti di bawah
            // toolbar, sehingga muncul pita warna latar aplikasi yang berbeda dari peta — itulah
            // yang membuat toolbar terbaca seperti tempelan (plosan).
            .padding(
                start = padding.calculateStartPadding(LocalLayoutDirection.current),
                end = padding.calculateEndPadding(LocalLayoutDirection.current),
            )
            .background(warna.petaLatar),
    ) {
        Column(Modifier.fillMaxSize()) {
            // Ruang untuk toolbar hamburger Scaffold. Scaffold menggambar toolbarnya DI ATAS konten,
            // jadi ruang setinggi itu disisakan di alur. Band-nya memakai warna laut peta (bukan
            // gradien latar aplikasi) supaya toolbar tidak terbaca sebagai pita tempelan.
            Spacer(Modifier.height(tinggiToolbar))
            // Peta mengisi seluruh sisa tinggi layar. Toolbar peta tidak lagi ikut alur kolom ini;
            // ia mengambang sebagai panel kaca di atas peta (lihat panel kaca di bawah), sehingga
            // membuka atau menutup daftar peta tidak menggeser gambar peta sama sekali.
            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag(TagUji.LAYAR_PETA),
            ) {
            if (stages.isEmpty()) {
                // Data stage belum tiba: jangan menggambar peta apa pun dulu supaya tidak ada kilasan
                // Pasifik sebelum peta awal yang benar (bisa Antartika) ditentukan.
                Box(Modifier.fillMaxSize().background(warna.petaLatar))
            } else {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val lebar = maxWidth
                val tinggi = lebar * (PetaGeometri.TINGGI_DUNIA / PetaGeometri.LEBAR_DUNIA)
                val density = LocalDensity.current

                suspend fun geserKe(titik: TitikPeta, halus: Boolean = true) {
                    val tinggiPeta = with(density) { tinggi.toPx() }
                    val tinggiLayar = with(density) { maxHeight.toPx() }
                    val target = tinggiPeta * (titik.y / PetaGeometri.TINGGI_DUNIA) - tinggiLayar / 2f
                    val posisi = target.toInt().coerceIn(0, scroll.maxValue)
                    if (halus) scroll.animateScrollTo(posisi) else scroll.scrollTo(posisi)
                }

                LaunchedEffect(stageAktif?.nomor, tinggi, petaAktif) {
                    if (stages.isNotEmpty()) {
                        // Tunggu sampai tinggi konten benar-benar terukur (maxValue > 0) alih-alih
                        // menunggu 120 ms tetap. Peta sekarang muncul tanpa animasi layar, jadi
                        // penundaan tetap akan terlihat sebagai lompatan dari puncak peta ke kapal.
                        withTimeoutOrNull(1_500) {
                            snapshotFlow { scroll.maxValue }.first { it > 0 }
                        }
                        // Langsung pasang posisi awal (tanpa animasi gulir) supaya peta tidak terlihat
                        // bergerak dari stage awal ke stage terakhir saat dibuka.
                        geserKe(titikKapal, halus = false)
                    }
                }

                // Kompas: geser peta ke kapal, yaitu node yang sedang dipakai pemain. Dulu sasarannya
                // `kuisTerakhirStage` dari SharedPreferences, sehingga kompas bisa meleset ke stage lain
                // (bahkan ke stage awal peta ini) padahal kapal ada di node lain; sekarang sasarannya
                // persis titik kapal yang tampil, jadi mengetuk kompas selalu membawa kapal ke layar.
                LaunchedEffect(mintaGeser) {
                    if (mintaGeser == 0) return@LaunchedEffect
                    geserKe(titikKapal)
                }

                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(scroll),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(tinggi)
                            .semantics {
                                contentDescription = if (petaAktif == PetaAktif.ANTARTIKA) {
                                    tr("Peta perairan Antartika, stage 11 sampai 20")
                                } else {
                                    tr("Peta perairan Samudra Pasifik, stage 1 sampai 10")
                                }
                            },
                    ) {
                        if (latarPeta != null) {
                            Image(
                                bitmap = latarPeta!!,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.FillBounds,
                            )
                        } else {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(warna.petaLatar, warna.petaLatarBawah),
                                        ),
                                    ),
                            )
                        }

                        RutePeta(petaAktif, jumlahSelesaiPeta, Modifier.fillMaxSize())

                        stagePeta.forEach { stage ->
                            val titik = titikLokal(nomorLokal(stage.nomor)) ?: return@forEach
                            val ukuran = if (stage.tipe == "boss") 68.dp else 54.dp
                            NodePeta(
                                stage = stage,
                                terpilih = terpilih == PilihanPeta.Stage(stage.nomor),
                                onClick = {
                                    c.audio.play(Sfx.Klik)
                                    if (stage.terbuka == 1) kapalPilihan = stage.nomor
                                    terpilih = PilihanPeta.Stage(stage.nomor)
                                },
                                modifier = Modifier.tempatNode(titik, lebar, tinggi, ukuran)
                                    .testTag(TagUji.nodeStage(stage.nomor)),
                            )
                            if (stage.tipe == "boss") {
                                Box(
                                    Modifier
                                        .offset(
                                            x = lebar * (titik.x / PetaGeometri.LEBAR_DUNIA) - 60.dp,
                                            y = tinggi * (titik.y / PetaGeometri.TINGGI_DUNIA) + 38.dp,
                                        )
                                        .width(120.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        t("BOSS"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = warna.bahayaTeks,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 2.sp,
                                    )
                                }
                            } else {
                                val lebarLabel = 104.dp
                                Box(
                                    Modifier
                                        .offset(
                                            x = lebar * (titik.x / PetaGeometri.LEBAR_DUNIA) - lebarLabel / 2,
                                            y = tinggi * (titik.y / PetaGeometri.TINGGI_DUNIA) + ukuran / 2 + 1.dp,
                                        )
                                        .width(lebarLabel)
                                        .background(warna.petaLabelLatar, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 4.dp, vertical = 1.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        stage.nama,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 11.sp),
                                        color = if (stage.terbuka == 1) warna.petaTeks else warna.petaTeksTerkunci,
                                    )
                                }
                            }
                        }

                        if (petaAktif == PetaAktif.PASIFIK) {
                            val g = PetaGeometri.gerbang
                            NodeGerbang(
                                terbuka = antartikaTerbuka,
                                terpilih = terpilih == PilihanPeta.Gerbang,
                                onClick = {
                                    c.audio.play(Sfx.Klik)
                                    terpilih = PilihanPeta.Gerbang
                                },
                                modifier = Modifier.tempatNode(g, lebar, tinggi, 58.dp),
                            )
                            Box(
                                Modifier
                                    .offset(
                                        x = lebar * (g.x / PetaGeometri.LEBAR_DUNIA) - 74.dp,
                                        y = tinggi * (g.y / PetaGeometri.TINGGI_DUNIA) + 34.dp,
                                    )
                                    .width(148.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        t("ANTARTIKA"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = warna.petaTeks,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.4.sp,
                                    )
                                    Text(
                                        t(if (antartikaTerbuka) "rute terbuka" else "terkunci"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (warna.gelap) warna.petaTeksRedup.copy(alpha = 0.75f) else warna.petaTeksTerkunci,
                                    )
                                }
                            }
                        }

                        if (petaAktif == PetaAktif.ANTARTIKA) {
                            val b = PetaGeometri.gerbangBermuda
                            NodeBermuda(
                                terpilih = terpilih == PilihanPeta.Bermuda,
                                onClick = {
                                    c.audio.play(Sfx.Klik)
                                    terpilih = PilihanPeta.Bermuda
                                },
                                modifier = Modifier.tempatNode(b, lebar, tinggi, 58.dp),
                            )
                            Box(
                                Modifier
                                    .offset(
                                        x = lebar * (b.x / PetaGeometri.LEBAR_DUNIA) - 74.dp,
                                        y = tinggi * (b.y / PetaGeometri.TINGGI_DUNIA) + 34.dp,
                                    )
                                    .width(148.dp)
                                    .background(warna.petaLabelLatar, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        t("SEGITIGA BERMUDA"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = warna.petaTeks,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.2.sp,
                                    )
                                    Text(
                                        t("segera hadir · ketuk untuk pratinjau"),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = warna.petaTeksRedup,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }

                        // Catatan: dulu ada judul dunia "perairan berikutnya" di dekat ujung peta.
                        // Judul itu dihapus karena duduk tepat di bawah label node Antartika/Bermuda
                        // (node y + 34dp) sehingga dua blok teks bertumpuk; selain itu nama perairan
                        // berikutnya sudah tertera pada label node itu sendiri.

                        val titikMulai =
                            if (petaAktif == PetaAktif.PASIFIK) PetaGeometri.mulai else PetaGeometri.mulaiAntartika
                        titikMulai.let { awal ->
                            Gambar(
                                Art.bendera_start,
                                t("Titik awal pelayaran"),
                                Modifier
                                    .offset(
                                        x = lebar * (awal.x / PetaGeometri.LEBAR_DUNIA) + 22.dp,
                                        y = tinggi * (awal.y / PetaGeometri.TINGGI_DUNIA) - 18.dp,
                                    )
                                    .size(34.dp),
                            )
                        }
                        KapalPeta(
                            titik = titikKapal,
                            lebar = lebar,
                            tinggi = tinggi,
                            // Kapal hanya berlayar saat pemain mengetuk node. Saat peta dibuka,
                            // kapal langsung muncul di posisi terakhir tanpa animasi dari stage 1.
                            animasi = kapalPilihan != null,
                        )
                    }
                }
            }
                    // Selubung pudar: tepi atas gambar peta memudar ke warna band header supaya tepi
                    // lurusnya tidak terlihat sebagai garis.
                    Box(
                        Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .height(32.dp)
                            .background(
                                Brush.verticalGradient(
                                    0f to warna.petaLatar,
                                    0.45f to warna.petaLatar.copy(alpha = 0.55f),
                                    1f to Color.Transparent,
                                ),
                            ),
                    )
            }
            }
        }

        // Panel kaca mengambang di atas peta: daftar peta dan chip progres.
        // Karena berada di luar alur kolom peta, tinggi panel tidak mengubah tinggi area peta;
        // peta tetap di tempat saat toolbar dibuka maupun disembunyikan.
        Column(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = tinggiToolbar + 8.dp, start = 12.dp, end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                // Toolbar pergantian peta: daftar peta Pasifik / Antartika / Bermuda. Mengetuk peta
                // lain memicu animasi berlayar; Antartika terkunci membuka lembar gerbang.
                AreaToolbarPeta(
                    tampil = toolbarTampil,
                    aktif = petaAktif,
                    antartikaTerbuka = antartikaTerbuka,
                    onPilih = { tujuan ->
                        c.audio.play(Sfx.Klik)
                        // Toolbar ditutup lagi setelah memilih agar peta langsung terlihat penuh.
                        aturToolbar(false)
                        if (tujuan == PetaAktif.ANTARTIKA && !antartikaTerbuka) {
                            terpilih = PilihanPeta.Gerbang
                        } else {
                            mulaiBerlayar(tujuan)
                        }
                    },
                    onBermuda = {
                        c.audio.play(Sfx.Klik)
                        aturToolbar(false)
                        terpilih = PilihanPeta.Bermuda
                    },
                    onSembunyikan = {
                        c.audio.play(Sfx.Klik)
                        aturToolbar(false)
                    },
                    onTampilkan = {
                        c.audio.play(Sfx.Klik)
                        aturToolbar(true)
                    },
                )
                ChipPeta("$jumlahSelesaiTotal/$totalStage", t("stage selesai"), alignEnd = true)
            }
        }

        // Selubung pudar di tepi bawah: hanya alas tipis tempat pill navigasi duduk. Tinggi dan
        // kepekatannya sengaja dibatasi supaya laut di ujung peta tetap terlihat — peta sudah
        // digambar penuh sampai tepi bawah, jadi tidak ada lagi bidang kosong di sini.
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(PUDAR_PETA)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.55f to warna.petaLatar.copy(alpha = 0.30f),
                        1f to warna.petaLatar.copy(alpha = 0.85f),
                    ),
                ),
        )

        Box(
            Modifier
                .align(Alignment.BottomEnd)
                // Naik sedikit di atas ruang pill supaya lingkaran kompas tidak menutupi label node
                // di ujung peta (label "SEGITIGA BERMUDA" + "segera hadir · ketuk untuk pratinjau"
                // berada tepat di ketinggian kompas saat peta digulir penuh).
                .padding(end = 8.dp, bottom = ruangBawahNav + 26.dp)
                .size(48.dp)
                // Lingkaran tembus pandang senada pill navigasi: peta di bawahnya masih terlihat,
                // tapi ikon kompas tidak lagi mengambang di atas gambar yang ramai (terbaca seperti
                // tempelan).
                .background(warna.kartu.copy(alpha = 0.82f), CircleShape)
                .border(1.dp, warna.garis, CircleShape)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClickLabel = t("Geser ke soal terakhir")) {
                    c.audio.play(Sfx.Klik)
                    mintaGeser++
                }
                .semantics { contentDescription = tr("Geser peta ke soal terakhir dikerjakan") },
            contentAlignment = Alignment.Center,
        ) {
            Gambar(
                if (warna.gelap) Art.kompas else Art.kompas_terang,
                null,
                Modifier.size(46.dp),
            )
        }

        AnimatedVisibility(
            visible = terpilih != null,
            // Lembar detail muncul dari bawah; dinaikkan setinggi pill navigasi yang mengapung
            // supaya tombol di kaki lembar tidak tertutup.
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = ruangBawahNav),
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
        ) {
            when (val p = pilihanTampil) {
                is PilihanPeta.Stage -> {
                    val stage = stages.firstOrNull { it.nomor == p.nomor }
                    if (stage != null) {
                        LembarStage(
                            stage = stage,
                            ikan = stage.ikan_target_id?.let { petaIkan[it] },
                            onTutup = { terpilih = null },
                            onBerlayar = {
                                c.audio.play(Sfx.KlikUtama)
                                terpilih = null
                                nav.go(if (stage.tipe == "boss") Screen.Boss else Screen.Materi, stage.id)
                            },
                        )
                    }
                }
                PilihanPeta.Gerbang -> LembarGerbang(
                    terbuka = antartikaTerbuka,
                    onTutup = { terpilih = null },
                    onMasuk = {
                        c.audio.play(Sfx.KlikUtama)
                        mulaiBerlayar(PetaAktif.ANTARTIKA)
                    },
                )
                PilihanPeta.Bermuda -> LembarBermuda(
                    jumlahSelesai = jumlahSelesaiAntartika,
                    onTutup = { terpilih = null },
                )
                null -> Unit
            }
        }

        berlayarKe?.let { tujuan ->
            TransisiBerlayar(
                tujuan = tr(namaPeta(tujuan)),
                suasana = if (tujuan == PetaAktif.ANTARTIKA) SuasanaLaut.ES else SuasanaLaut.TROPIS,
                kekanan = tujuan == PetaAktif.ANTARTIKA,
                onGanti = { petaPilihan = tujuan },
                onSelesai = { berlayarKe = null },
            )
        }
    }
}

/**
 * Permukaan kaca untuk panel yang mengambang di atas peta: tembus pandang supaya laut di bawahnya
 * masih tampak samar, dengan kilau tipis di bagian atas dan garis tepi berkilau. Dipakai toolbar
 * peta, penanda "Peta ▾", chip progres, dan baris petunjuk agar semuanya terasa satu bahan.
 */
@Composable
private fun Modifier.kacaPeta(
    bentuk: Shape,
    aksen: Color? = null,
    tebalGaris: Dp = 1.dp,
): Modifier {
    val warna = LocalWarna.current
    // Tema gelap: kaca biru tua yang masih memperlihatkan peta di bawahnya. Tema terang: kaca
    // krem susu (token chip peta) di atas laut biru muda.
    val latar = warna.petaChipLatar.copy(alpha = if (warna.gelap) 0.74f else 0.86f)
    val tepiAtas = (aksen ?: Color.White).copy(alpha = if (warna.gelap) 0.42f else 0.95f)
    val tepiBawah = (aksen ?: warna.petaTeks).copy(alpha = if (warna.gelap) 0.10f else 0.20f)
    val kilau = Color.White.copy(alpha = if (warna.gelap) 0.10f else 0.45f)
    // Tema gelap tidak memakai bayangan (konsisten dengan kartu lain); tema terang mengangkat kaca
    // sedikit dari peta supaya terbaca sebagai panel yang melayang.
    val angkat = if (warna.gelap) {
        Modifier
    } else {
        Modifier.shadow(6.dp, bentuk, ambientColor = warna.bayangan, spotColor = warna.bayangan)
    }
    return this
        .then(angkat)
        .clip(bentuk)
        .background(latar, bentuk)
        .drawBehind {
            drawRect(
                Brush.verticalGradient(
                    0f to kilau,
                    0.42f to Color.Transparent,
                    1f to Color.Transparent,
                ),
            )
        }
        .border(
            tebalGaris,
            Brush.verticalGradient(listOf(tepiAtas, tepiBawah)),
            bentuk,
        )
}

@Composable
private fun ChipPeta(
    judul: String,
    sub: String? = null,
    alignEnd: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val warna = LocalWarna.current
    val bentuk = RoundedCornerShape(14.dp)
    Column(
        Modifier
            .kacaPeta(bentuk)
            .then(
                if (onClick != null) {
                    Modifier
                        .clickable(role = Role.Button, onClick = onClick)
                        .semantics { contentDescription = listOfNotNull(judul, sub).joinToString(", ") }
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 12.dp, vertical = 7.dp),
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start,
    ) {
        Text(
            judul,
            style = MaterialTheme.typography.labelLarge,
            color = warna.petaTeks,
            fontWeight = FontWeight.Bold,
        )
        if (sub != null) {
            Text(
                sub,
                style = MaterialTheme.typography.labelSmall,
                color = warna.petaTeksRedup,
            )
        }
    }
}

private fun namaPeta(p: PetaAktif): String = when (p) {
    PetaAktif.PASIFIK -> "Samudra Pasifik"
    PetaAktif.ANTARTIKA -> "Lautan Antartika"
}

private fun rentangPeta(p: PetaAktif): String = when (p) {
    PetaAktif.PASIFIK -> "Stage 1–10"
    PetaAktif.ANTARTIKA -> "Stage 11–20"
}

/**
 * Toolbar peta dengan animasi sembunyi/tampil. Sengaja berupa fungsi tersendiri (bukan di dalam `Row`
 * header): di dalam `Row`, `AnimatedVisibility` ambigu antara versi biasa dan `RowScope.AnimatedVisibility`.
 */
@Composable
private fun AreaToolbarPeta(
    tampil: Boolean,
    aktif: PetaAktif,
    antartikaTerbuka: Boolean,
    onPilih: (PetaAktif) -> Unit,
    onBermuda: () -> Unit,
    onSembunyikan: () -> Unit,
    onTampilkan: () -> Unit,
) {
    Box {
        AnimatedVisibility(
            visible = tampil,
            enter = fadeIn(tween(170)) +
                expandVertically(
                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                    expandFrom = Alignment.Top,
                ) +
                slideInVertically(
                    animationSpec = tween(220, easing = FastOutSlowInEasing),
                    initialOffsetY = { -it / 8 },
                ) +
                scaleIn(
                    animationSpec = spring(
                        dampingRatio = 0.76f,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                    initialScale = 0.92f,
                    transformOrigin = TransformOrigin(0f, 0f),
                ),
            exit = fadeOut(tween(110)) +
                shrinkVertically(
                    animationSpec = tween(140, easing = FastOutSlowInEasing),
                    shrinkTowards = Alignment.Top,
                ) +
                slideOutVertically(
                    animationSpec = tween(140),
                    targetOffsetY = { -it / 10 },
                ) +
                scaleOut(
                    animationSpec = tween(140),
                    targetScale = 0.94f,
                    transformOrigin = TransformOrigin(0f, 0f),
                ),
        ) {
            ToolbarPeta(
                aktif = aktif,
                antartikaTerbuka = antartikaTerbuka,
                onPilih = onPilih,
                onBermuda = onBermuda,
                onSembunyikan = onSembunyikan,
            )
        }
        AnimatedVisibility(
            visible = !tampil,
            enter = fadeIn(tween(130)) +
                scaleIn(
                    animationSpec = tween(170, easing = FastOutSlowInEasing),
                    initialScale = 0.9f,
                ),
            exit = fadeOut(tween(80)) +
                scaleOut(
                    animationSpec = tween(100),
                    targetScale = 0.9f,
                ),
        ) {
            PenandaToolbar(aktif = aktif, onClick = onTampilkan)
        }
    }
}

/**
 * Toolbar perpindahan peta. Judul kecil "DAFTAR PETA" di atas, lalu daftar peta yang disusun ke bawah
 * (bukan ke samping), sehingga menambah peta baru hanya menambah baris dan tidak melebarkan toolbar
 * sampai menutupi peta. Daftar dibatasi tingginya dan bisa digulir bila peta sudah banyak.
 * Peta yang belum terbuka memakai ikon gembok; Bermuda ditandai "Segera hadir".
 */
@Composable
private fun ToolbarPeta(
    aktif: PetaAktif,
    antartikaTerbuka: Boolean,
    onPilih: (PetaAktif) -> Unit,
    onBermuda: () -> Unit,
    onSembunyikan: () -> Unit,
) {
    val warna = LocalWarna.current
    val tr = LocalTeks.current
    val bentuk = RoundedCornerShape(18.dp)
    Column(
        Modifier
            .width(196.dp)
            .kacaPeta(bentuk)
            .padding(vertical = 6.dp),
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                t("DAFTAR PETA"),
                style = MaterialTheme.typography.labelSmall,
                color = warna.petaTeksRedup,
                letterSpacing = 1.4.sp,
                modifier = Modifier
                    .weight(1f)
                    .semantics {
                        contentDescription = tr.format(
                            "Daftar peta. Peta aktif: {}",
                            tr[namaPeta(aktif)],
                        )
                    },
            )
        }
        Box(
            Modifier
                .padding(horizontal = 10.dp, vertical = 5.dp)
                .fillMaxWidth()
                .height(1.dp)
                .background(warna.petaTeks.copy(alpha = 0.14f)),
        )
        Column(
            Modifier
                .heightIn(max = 168.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            BarisPeta(
                teks = t("Samudra Pasifik"),
                keterangan = t(rentangPeta(PetaAktif.PASIFIK)),
                ikon = Art.ikon_air_tenang,
                aktif = aktif == PetaAktif.PASIFIK,
                indeks = 0,
            ) { onPilih(PetaAktif.PASIFIK) }
            BarisPeta(
                teks = t("Lautan Antartika"),
                keterangan = t(if (antartikaTerbuka) rentangPeta(PetaAktif.ANTARTIKA) else "Terkunci"),
                ikon = Art.ikon_air_dingin,
                aktif = aktif == PetaAktif.ANTARTIKA,
                terkunci = !antartikaTerbuka,
                indeks = 1,
            ) { onPilih(PetaAktif.ANTARTIKA) }
            BarisPeta(
                teks = t("Segitiga Bermuda"),
                keterangan = t("Segera hadir"),
                ikon = Art.gerbang_bermuda,
                aktif = false,
                terkunci = true,
                segeraHadir = true,
                indeks = 2,
                onClick = onBermuda,
            )
        }
        // Tombol sembunyikan selebar toolbar: teks jelas (bukan ikon panah kecil) supaya mudah
        // ditemukan saat toolbar menutupi peta.
        val bentukTombol = RoundedCornerShape(10.dp)
        Box(
            Modifier
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .fillMaxWidth()
                .defaultMinSize(minHeight = 36.dp)
                .clip(bentukTombol)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f), bentukTombol)
                .clickable(
                    role = Role.Button,
                    onClickLabel = t("Sembunyikan toolbar peta"),
                    onClick = onSembunyikan,
                )
                .semantics { contentDescription = tr("Sembunyikan toolbar peta") },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                t("▴  Sembunyikan"),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

/** Penanda kecil pengganti toolbar saat disembunyikan: ikon peta aktif + "Peta ▾". Ketuk untuk
 * menampilkan toolbar lagi.
 */
@Composable
private fun PenandaToolbar(aktif: PetaAktif, onClick: () -> Unit) {
    val tr = LocalTeks.current
    val bentuk = RoundedCornerShape(50)
    val primer = MaterialTheme.colorScheme.primary
    Row(
        Modifier
            .kacaPeta(bentuk, aksen = primer, tebalGaris = 1.5.dp)
            .clickable(
                role = Role.Button,
                onClickLabel = t("Tampilkan daftar peta"),
                onClick = onClick,
            )
            .semantics {
                contentDescription = tr.format(
                    "Tampilkan daftar peta. Peta aktif: {}",
                    tr[namaPeta(aktif)],
                )
            }
            .defaultMinSize(minHeight = 38.dp)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        GambarKontras(
            if (aktif == PetaAktif.ANTARTIKA) Art.ikon_air_dingin else Art.ikon_air_tenang,
            null,
            Modifier.size(16.dp),
        )
        // Penanda menyebut dirinya "Peta" dengan panah: ikon peta aktif tetap menunjukkan peta
        // mana yang sedang dibuka, sedangkan teks mengajak mengetuk untuk menampilkan toolbar.
        Text(
            t("Peta ▾"),
            color = primer,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}

/**
 * Satu baris peta pada toolbar: ikon (atau gembok bila belum terbuka), nama, dan keterangan singkat.
 * Baris peta yang sedang dibuka diberi latar aksen dan tidak bisa diketuk lagi.
 */
@Composable
private fun BarisPeta(
    teks: String,
    keterangan: String,
    @DrawableRes ikon: Int,
    aktif: Boolean,
    terkunci: Boolean = false,
    segeraHadir: Boolean = false,
    indeks: Int = 0,
    onClick: () -> Unit,
) {
    val warna = LocalWarna.current
    val primer = MaterialTheme.colorScheme.primary
    val bentuk = RoundedCornerShape(10.dp)
    val tr = LocalTeks.current
    val status = when {
        segeraHadir -> tr("segera hadir, belum bisa dimainkan")
        terkunci -> tr("terkunci")
        aktif -> tr("sedang dibuka")
        else -> tr("ketuk untuk berlayar")
    }
    // Baris muncul bergiliran saat toolbar diperluas: geser sedikit ke bawah lalu naik ke tempatnya.
    var siap by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { siap = true }
    val kemunculan by animateFloatAsState(
        targetValue = if (siap) 1f else 0f,
        animationSpec = tween(
            durationMillis = 260,
            delayMillis = indeks * 45,
            easing = LinearOutSlowInEasing,
        ),
        label = "baris-peta-$indeks",
    )
    Row(
        Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = kemunculan
                translationY = (1f - kemunculan) * 6.dp.toPx()
            }
            .clip(bentuk)
            .then(if (aktif) Modifier.background(primer.copy(alpha = 0.18f)) else Modifier)
            .then(
                if (aktif) {
                    Modifier.border(1.dp, primer.copy(alpha = 0.5f), bentuk)
                } else {
                    Modifier
                },
            )
            .then(
                if (aktif) {
                    Modifier
                } else {
                    Modifier
                        .clickable(
                            role = Role.Tab,
                            onClickLabel = tr.format(
                                if (terkunci) "Lihat info peta {}" else "Berlayar ke peta {}",
                                teks,
                            ),
                            onClick = onClick,
                        )
                },
            )
            .semantics {
                selected = aktif
                contentDescription = tr.format("Peta {}, {}", teks, status)
            }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (terkunci) {
            Gambar(
                if (warna.gelap) Art.ikon_gembok else Art.ikon_gembok_terang,
                null,
                Modifier.size(14.dp),
            )
        } else {
            GambarKontras(ikon, null, Modifier.size(16.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                teks,
                style = MaterialTheme.typography.labelMedium,
                color = if (aktif || !terkunci) warna.petaTeks else warna.petaTeksRedup,
                fontWeight = if (aktif) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                keterangan,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 11.sp),
                color = if (segeraHadir) warna.petaTeksRedup else warna.petaTeksRedup.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Node pratinjau Segitiga Bermuda di ujung rute Antartika, diselimuti kabut yang berdenyut pelan. */
@Composable
private fun NodeBermuda(
    terpilih: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val warna = LocalWarna.current
    val tr = LocalTeks.current
    val kurangiGerak = remember { !ValueAnimator.areAnimatorsEnabled() }
    val transisi = rememberInfiniteTransition(label = "bermuda")
    val kabut by transisi.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3600, easing = LinearEasing), RepeatMode.Reverse),
        label = "kabut",
    )
    Box(modifier.size(58.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.requiredSize(120.dp)) {
            val k = if (kurangiGerak) 0.5f else kabut
            for (i in 0 until 3) {
                drawCircle(
                    Color(0xFF7CF2C8).copy(alpha = (0.18f - 0.045f * i) * (0.6f + 0.8f * k)),
                    radius = size.minDimension * (0.28f + 0.09f * i + 0.03f * k),
                )
            }
        }
        Box(
            Modifier
                .size(58.dp)
                .clip(CircleShape)
                .clickable(onClick = onClick)
                .semantics {
                    contentDescription = tr("Segitiga Bermuda, segera hadir. Ketuk untuk melihat pratinjau")
                },
            contentAlignment = Alignment.Center,
        ) {
            Gambar(Art.gerbang_bermuda, null, Modifier.fillMaxSize())
            if (terpilih) {
                Canvas(Modifier.fillMaxSize()) {
                    drawCircle(
                        warna.petaTeks,
                        radius = size.minDimension / 2f - 1.dp.toPx(),
                        style = Stroke(
                            2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 5.dp.toPx())),
                        ),
                    )
                }
            }
        }
    }
}

/**
 * Lembar pratinjau Segitiga Bermuda. Hanya teaser: peta ini belum bisa dimainkan, jadi tidak ada
 * tombol berlayar dan tidak ada syarat yang harus dipenuhi.
 */
@Composable
private fun LembarBermuda(jumlahSelesai: Int, onTutup: () -> Unit) {
    val warna = LocalWarna.current
    val tr = LocalTeks.current
    Kartu(
        Modifier
            .fillMaxWidth()
            .padding(12.dp),
        warna = warna.kartu.copy(alpha = 0.97f),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        t("PERAIRAN BERIKUTNYA"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 1.sp,
                    )
                    Text(t("Segitiga Bermuda"), style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    "✕",
                    Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onTutup)
                        .padding(8.dp)
                        .semantics { contentDescription = tr("Tutup pratinjau Segitiga Bermuda") },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 16.sp,
                )
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(14.dp)),
            ) {
                Gambar(
                    Art.preview_bermuda,
                    t("Pratinjau Segitiga Bermuda: laut berkabut dengan segitiga bercahaya dan kapal hantu"),
                    Modifier.fillMaxSize(),
                    ContentScale.Crop,
                )
                Text(
                    t("SEGERA HADIR"),
                    Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .background(Color(0xE60B2F36), RoundedCornerShape(50))
                        .border(1.dp, Color(0xFF7CF2C8), RoundedCornerShape(50))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    color = Color(0xFF7CF2C8),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                )
            }
            Text(
                t(
                    "Perairan paling misterius: kompas berputar tanpa arah, kabut menelan kapal, dan arus sulit ditebak. " +
                        "Di sinilah pelayaranmu setelah Antartika berlanjut.",
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                if (jumlahSelesai >= PetaGeometri.JUMLAH_STAGE) {
                    t("Pelayaran Antartika selesai. Nantikan pembaruan berikutnya.")
                } else {
                    t(
                        "Kemajuan Antartika: {}/{} stage. Selesaikan semuanya sebelum peta ini dibuka.",
                        jumlahSelesai,
                        PetaGeometri.JUMLAH_STAGE,
                    )
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.tertiary,
            )
            TombolUtama(teks = t("Mengerti"), onClick = onTutup)
        }
    }
}

@Composable
private fun RutePeta(peta: PetaAktif, jumlahSelesai: Int, modifier: Modifier = Modifier) {
    val warna = LocalWarna.current
    val warnaAktif = MaterialTheme.colorScheme.primary
    val antartika = peta == PetaAktif.ANTARTIKA
    // Path rute dibangun di dalam cache: hasilnya dipakai ulang selama ukuran kanvas tidak berubah.
    // Sebelumnya setiap gambar ulang (mis. saat peta digeser) menyusun dua path baru berisi ratusan
    // titik, dan itu justru terjadi saat pemain sedang menggeser peta — momen paling butuh mulus.
    Spacer(
        modifier.drawWithCache {
            val sx = size.width / PetaGeometri.LEBAR_DUNIA
            val sy = size.height / PetaGeometri.TINGGI_DUNIA
            val semua = PetaGeometri.pathDari(
                if (antartika) PetaGeometri.ruteLengkapAntartika() else PetaGeometri.ruteLengkap(),
                sx,
                sy,
            )
            val sudah = if (antartika) {
                PetaGeometri.ruteSelesaiAntartika(jumlahSelesai)
            } else {
                PetaGeometri.ruteSelesai(jumlahSelesai)
            }
            val pathSudah = if (sudah.size > 1) PetaGeometri.pathDari(sudah, sx, sy) else null
            // Garis putus-putus dibuat SEKALI di sini sebagai path berisi potongan-potongan, bukan
            // lewat PathEffect.dashPathEffect. PathEffect menghitung ulang seluruh interval garis
            // setiap kali path digambar — pada kurva sepanjang peta, itu pekerjaan CPU berat yang
            // terjadi di tiap frame gulir. Hasil potongannya identik secara visual.
            val pathPutus = pathPutusPutus(semua, 3.dp.toPx(), 12.dp.toPx())
            val tebalDasar = 3.dp.toPx()
            val tebalAktif = 6.dp.toPx()
            onDrawBehind {
                drawPath(
                    path = pathPutus,
                    color = warna.petaGaris.copy(alpha = if (warna.gelap) 0.55f else 0.80f),
                    style = Stroke(width = tebalDasar, cap = StrokeCap.Round),
                )
                if (pathSudah != null) {
                    drawPath(
                        path = pathSudah,
                        color = warnaAktif,
                        style = Stroke(width = tebalAktif, cap = StrokeCap.Round),
                    )
                }
            }
        },
    )
}

/**
 * Memotong [sumber] menjadi garis putus-putus: potongan sepanjang [panjang] dengan jeda [jeda].
 *
 * Hasilnya path biasa tanpa `PathEffect`, jadi rute bisa digambar tanpa menghitung ulang seluruh
 * interval garis di setiap frame. Perhitungan ini hanya berjalan sekali per perubahan ukuran peta.
 */
private fun pathPutusPutus(sumber: Path, panjang: Float, jeda: Float): Path {
    if (panjang <= 0f || jeda < 0f) return sumber
    val ukur = PathMeasure()
    ukur.setPath(sumber, false)
    val total = ukur.length
    if (total <= 0f) return sumber
    val hasil = Path()
    var mulai = 0f
    while (mulai < total) {
        ukur.getSegment(mulai, (mulai + panjang).coerceAtMost(total), hasil, true)
        mulai += panjang + jeda
    }
    return hasil
}

@Composable
private fun NodePeta(
    stage: StageStatusRow,
    terpilih: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val warna = LocalWarna.current
    val tr = LocalTeks.current
    val warnaProgres = MaterialTheme.colorScheme.tertiary
    val buka = stage.terbuka == 1
    val selesai = stage.status == "selesai"
    val boss = stage.tipe == "boss"
    val ukuran = if (boss) 68.dp else 54.dp
    val progres = (stage.skor_terbaik.coerceIn(0, 100)) / 100f
    val aset = when {
        !buka -> Art.node_terkunci
        selesai -> Art.node_selesai
        boss -> Art.node_boss
        else -> Art.node_aktif
    }
    val status = when {
        !buka -> tr("terkunci")
        selesai -> tr("selesai")
        else -> tr("aktif")
    }

    Box(
        modifier
            .size(ukuran)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = tr.format(
                    "Stage {}, {}, {}, skor {} persen",
                    stage.nomor,
                    stage.nama,
                    status,
                    stage.skor_terbaik,
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        // Node memakai aset final: node_aktif / node_selesai / node_terkunci / node_boss.
        Gambar(aset, null, Modifier.fillMaxSize())
        if (buka && progres > 0f && !selesai) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = 3.dp.toPx()
                val rr = size.minDimension / 2f - stroke / 2f
                drawArc(
                    color = warnaProgres,
                    startAngle = -90f,
                    sweepAngle = progres * 360f,
                    useCenter = false,
                    topLeft = Offset(center.x - rr, center.y - rr),
                    size = Size(rr * 2f, rr * 2f),
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
        if (buka && !boss) {
            // Nomor stage di lencana kecil agar node tetap bisa dibaca.
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 3.dp)
                    .size(20.dp)
                    .background(warna.petaLatar, CircleShape)
                    .border(1.dp, MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "${stage.nomor}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = warna.petaNomorTeks,
                )
            }
        }
        if (terpilih) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(
                    color = warna.petaTeks,
                    radius = size.minDimension / 2f - 1.dp.toPx(),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 5.dp.toPx())),
                    ),
                )
            }
        }
    }
}

@Composable
private fun NodeGerbang(
    terbuka: Boolean,
    terpilih: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val warna = LocalWarna.current
    val tr = LocalTeks.current
    Box(
        modifier
            .size(58.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = tr(
                    if (terbuka) "Gerbang Antartika, rute terbuka" else "Gerbang Antartika, terkunci",
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Gambar(if (terbuka) Art.node_aktif else Art.node_terkunci, null, Modifier.fillMaxSize())
        if (terpilih) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(
                    warna.petaTeks,
                    radius = size.minDimension / 2f - 1.dp.toPx(),
                    style = Stroke(
                        2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 5.dp.toPx())),
                    ),
                )
            }
        }
    }
}

@Composable
private fun KapalPeta(
    titik: TitikPeta,
    lebar: Dp,
    tinggi: Dp,
    animasi: Boolean,
) {
    val transisi = rememberInfiniteTransition(label = "kapal-peta")
    val naikTurun by transisi.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(1700, easing = LinearEasing), RepeatMode.Reverse),
        label = "ombak-kapal",
    )
    // Posisi dianimasikan hanya saat pemain mengetuk node. Pada pemuatan data pertama dan
    // perpindahan peta, posisi langsung dipasang (snap) agar kapal tidak terlihat berlayar
    // dari stage awal ke stage terakhir.
    val xTarget = lebar * (titik.x / PetaGeometri.LEBAR_DUNIA) - 34.dp
    val yTarget = tinggi * (titik.y / PetaGeometri.TINGGI_DUNIA) - 82.dp
    val spesifikasi: AnimationSpec<Dp> = if (animasi) tween(420) else snap()
    val x by animateDpAsState(xTarget, spesifikasi, label = "kapal-x")
    val y by animateDpAsState(yTarget, spesifikasi, label = "kapal-y")
    Box(
        Modifier
            .offset {
                IntOffset(
                    x.roundToPx(),
                    y.roundToPx(),
                )
            }
            .size(68.dp),
        contentAlignment = Alignment.Center,
    ) {
        Gambar(
            Art.kapal_peta,
            t("Kapal pemain"),
            Modifier
                .size(68.dp)
                // Naik-turun kapal dibaca di fase gambar, bukan di dalam `offset { }`. Dulu nilainya
                // masuk ke offset sehingga setiap frame memicu tata letak ulang simpul ini — dan itu
                // terjadi terus-menerus, termasuk saat peta sedang digulir.
                .graphicsLayer { translationY = naikTurun.dp.toPx() },
        )
    }
}

@Composable
private fun LembarStage(
    stage: StageStatusRow,
    ikan: IkanEntity?,
    onTutup: () -> Unit,
    onBerlayar: () -> Unit,
) {
    val warna = LocalWarna.current
    val tr = LocalTeks.current
    val buka = stage.terbuka == 1
    val selesai = stage.status == "selesai"
    Kartu(
        Modifier
            .fillMaxWidth()
            .padding(12.dp),
        warna = warna.kartu.copy(alpha = 0.97f),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        t(if (stage.tipe == "boss") "STAGE {} · BOSS" else "STAGE {}", stage.nomor),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.tertiary,
                        letterSpacing = 1.sp,
                    )
                    Text(stage.nama, style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    "✕",
                    Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onTutup)
                        .padding(8.dp)
                        .semantics { contentDescription = tr("Tutup info stage") },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 16.sp,
                )
            }
            Text(
                "${stage.zona} · ${stage.konsep}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (ikan != null) {
                    AuraIkan(ikan.tier, Modifier.size(68.dp)) {
                        GambarKontras(gambarIkanKecil(ikan.gambar), ikan.nama, Modifier.size(58.dp))
                    }
                    Column(Modifier.weight(1f)) {
                        Text(ikan.nama, style = MaterialTheme.typography.titleMedium)
                        ChipTier(ikan.tier)
                    }
                } else {
                    Spacer(Modifier.weight(1f))
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        t(
                            when {
                                !buka -> "Terkunci"
                                selesai -> "Selesai"
                                stage.skor_terbaik > 0 -> "Skor terbaik"
                                else -> "Belum dimulai"
                            },
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (buka) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (buka) {
                        Text(
                            "${stage.skor_terbaik}%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            if (buka) {
                BarProgres(
                    stage.skor_terbaik / 100f,
                    warna = if (selesai) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                )
            } else {
                Text(
                    t("Selesaikan Stage {} untuk membuka rute ini.", stage.nomor - 1),
                    style = MaterialTheme.typography.bodySmall,
                    color = warna.bahayaTeks,
                )
            }
            Spacer(Modifier.height(2.dp))
            TombolUtama(
                modifier = Modifier.testTag(TagUji.TOMBOL_BERLAYAR),
                teks = t(
                    when {
                        !buka -> "Terkunci"
                        selesai -> "Coba Tantang Ulang"
                        stage.tipe == "boss" -> "Hadapi Boss"
                        else -> "Berlayar"
                    },
                ),
                onClick = onBerlayar,
                enabled = buka,
            )
        }
    }
}

@Composable
private fun LembarGerbang(terbuka: Boolean, onTutup: () -> Unit, onMasuk: () -> Unit) {
    val warna = LocalWarna.current
    val tr = LocalTeks.current
    Kartu(
        Modifier
            .fillMaxWidth()
            .padding(12.dp),
        warna = warna.kartu.copy(alpha = 0.97f),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(t("PERAIRAN BERIKUTNYA"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, letterSpacing = 1.sp)
                    Text(t("Antartika"), style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    "✕",
                    Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onTutup)
                        .padding(8.dp)
                        .semantics { contentDescription = tr("Tutup info gerbang") },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 16.sp,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GambarKontras(Art.gunung_es, t("Gunung es"), Modifier.size(62.dp))
                Text(
                    if (terbuka) {
                        t("Dingin, es mengapung. Seluruh Samudra Pasifik selesai — rute ke 10 stage Antartika sudah terbuka.")
                    } else {
                        t("Dingin, es mengapung. Selesaikan seluruh stage 1-10 di Samudra Pasifik untuk membuka rute ini.")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TombolUtama(
                teks = t(if (terbuka) "Berlayar ke Antartika" else "Terkunci"),
                onClick = onMasuk,
                enabled = terbuka,
            )
        }
    }
}

private fun Modifier.tempatNode(titik: TitikPeta, lebar: Dp, tinggi: Dp, ukuran: Dp): Modifier =
    offset(
        x = lebar * (titik.x / PetaGeometri.LEBAR_DUNIA) - ukuran / 2f,
        y = tinggi * (titik.y / PetaGeometri.TINGGI_DUNIA) - ukuran / 2f,
    )
