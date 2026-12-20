package com.example.codefishing.frontend

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codefishing.core.LocalContainer
import com.example.codefishing.core.TagUji
import com.example.codefishing.core.audio.TemaMusik
import com.example.codefishing.core.data.LocalEfekVisual
import com.example.codefishing.core.data.hemat
import com.example.codefishing.core.i18n.t
import com.example.codefishing.core.nav.AppNavigator
import com.example.codefishing.core.nav.BottomItem
import com.example.codefishing.core.nav.DrawerItem
import com.example.codefishing.core.nav.Screen
import com.example.codefishing.frontend.components.AppScaffold
import com.example.codefishing.frontend.components.IndikatorUmpan
import com.example.codefishing.frontend.components.NavigasiBawah
import com.example.codefishing.frontend.panduan.LocalPanduanAnchor
import com.example.codefishing.frontend.panduan.PanduanAnchorState
import com.example.codefishing.frontend.panduan.PanduanHomeOverlay
import com.example.codefishing.frontend.panduan.VERSI_PANDUAN
import com.example.codefishing.frontend.screens.AkuariumScreen
import com.example.codefishing.frontend.screens.BossScreen
import com.example.codefishing.frontend.screens.GaleriAsetScreen
import com.example.codefishing.frontend.screens.HasilProgramScreen
import com.example.codefishing.frontend.screens.HasilStageScreen
import com.example.codefishing.frontend.screens.HomeScreen
import com.example.codefishing.frontend.screens.KoleksiScreen
import com.example.codefishing.frontend.screens.KuisScreen
import com.example.codefishing.frontend.screens.MateriScreen
import com.example.codefishing.frontend.screens.PengaturanScreen
import com.example.codefishing.frontend.screens.PengenalanScreen
import com.example.codefishing.frontend.screens.PetaScreen
import com.example.codefishing.frontend.screens.PilihModeScreen
import com.example.codefishing.frontend.screens.SandboxScreen
import com.example.codefishing.frontend.screens.TokoScreen
import com.example.codefishing.frontend.screens.UmpanHabisScreen
import com.example.codefishing.frontend.peta.PermintaanBerlayar
import com.example.codefishing.frontend.peta.TransisiStage
import com.example.codefishing.pemula.AksesSandbox
import com.example.codefishing.ui.theme.LocalWarna
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** Layar Mode Belajar yang menampilkan indikator umpan di kanan toolbar. */
private val layarUmpan = setOf(
    Screen.Peta, Screen.Materi, Screen.Kuis, Screen.HasilStage, Screen.UmpanHabis, Screen.Boss,
)

/**
 * Layar yang sedang menyimpan sesi berjalan dan tidak boleh dibuang dari tumpukan.
 *
 * Kuis: pemain kadang perlu membuka Pengaturan di tengah kuis (mis. mematikan musik). Dengan
 * menu ditaruh DI ATAS kuis, tombol Back mengembalikan pemain ke soal yang sama alih-alih
 * menutup aplikasi.
 */
private val layarSesi = setOf(Screen.Kuis)

/** Layar yang menampilkan bottom navigation 4 tab. */
private val layarBottom = setOf(
    Screen.Home, Screen.PilihMode, Screen.Peta, Screen.Materi, Screen.HasilStage,
    Screen.Sandbox, Screen.HasilProgram, Screen.Koleksi, Screen.Akuarium, Screen.Pengaturan,
    Screen.Toko,
)

/** Layar stage yang tema musiknya ditentukan oleh nomor stage (peta asalnya). */
private val layarTemaPeta = setOf(
    Screen.Materi, Screen.Kuis, Screen.HasilStage, Screen.UmpanHabis,
)

/** Data yang ditampilkan kartu judul saat pemain masuk sebuah stage. */
private data class JudulStage(val nomor: Int, val nama: String, val boss: Boolean)

/**
 * Kartu judul stage: layar hitam penuh dengan tulisan "STAGE 3 / Nama Stage", lalu memudar
 * memperlihatkan layar di belakangnya.
 *
 * Urutannya disengaja: hitam muncul seketika (bukan memudar masuk), teks menyusul, lalu teks
 * memudar lebih dulu dan baru hitamnya menguar. Jadi pemain tidak pernah melihat soal berkedip
 * sebelum judul tampil, dan perpindahan ke soal terasa seperti "fade in" dari gelap.
 *
 * Bisa dilewati dengan satu ketukan. Di mode Hemat tidak ada animasi sama sekali.
 */
@Composable
private fun KartuJudulStage(judul: JudulStage, onSelesai: () -> Unit) {
    val warna = LocalWarna.current
    val hemat = LocalEfekVisual.current.hemat
    // Tirai mulai dari 1f: frame pertama kartu ini sudah menutup layar sepenuhnya dengan hitam.
    val tirai = remember { Animatable(1f) }
    val teks = remember { Animatable(0f) }
    val aksen = if (judul.boss) warna.bahayaTeks else warna.aksi

    LaunchedEffect(judul) {
        if (hemat) {
            teks.snapTo(1f)
            delay(750)
            teks.snapTo(0f)
            tirai.snapTo(0f)
            onSelesai()
            return@LaunchedEffect
        }
        teks.animateTo(1f, tween(300, easing = LinearOutSlowInEasing))
        delay(900)
        teks.animateTo(0f, tween(180, easing = FastOutLinearInEasing))
        tirai.animateTo(0f, tween(280, easing = LinearOutSlowInEasing))
        onSelesai()
    }

    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = tirai.value }
            .testTag(TagUji.JUDUL_STAGE)
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) { onSelesai() },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = TataLetakResponsif.LEBAR_KONTEN_UMUM)
                .padding(horizontal = 32.dp)
                .graphicsLayer {
                    alpha = teks.value
                    val s = 0.94f + 0.06f * teks.value
                    scaleX = s
                    scaleY = s
                    translationY = (1f - teks.value) * 18.dp.toPx()
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (judul.boss) t("BOSS STAGE {}", judul.nomor) else t("STAGE {}", judul.nomor),
                style = MaterialTheme.typography.labelLarge,
                color = aksen,
                letterSpacing = 5.sp,
                fontWeight = FontWeight.Bold,
            )
            Box(
                Modifier
                    .widthIn(min = 64.dp)
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, aksen, Color.Transparent),
                        ),
                    ),
            )
            Text(
                text = judul.nama,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
            )
            Text(
                text = t("Ketuk untuk lanjut"),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.45f),
            )
        }
    }
}

/** Layar mana yang menyorot item drawer yang mana. */
private fun aktifDrawer(s: Screen): DrawerItem? = when (s) {
    Screen.Home, Screen.PilihMode -> DrawerItem.Home
    Screen.Peta, Screen.Materi, Screen.Kuis, Screen.HasilStage, Screen.UmpanHabis, Screen.Boss -> DrawerItem.ModeBelajar
    Screen.Sandbox, Screen.HasilProgram -> DrawerItem.ModeExpert
    Screen.Akuarium -> DrawerItem.Akuarium
    Screen.Toko -> DrawerItem.Toko
    Screen.Pengaturan, Screen.GaleriAset -> DrawerItem.Pengaturan
    Screen.Koleksi, Screen.Pengenalan -> null
}

private fun aktifBottom(s: Screen): BottomItem? = when (s) {
    Screen.Home, Screen.PilihMode -> BottomItem.Home
    Screen.Peta, Screen.Materi, Screen.Kuis, Screen.HasilStage, Screen.UmpanHabis, Screen.Boss -> BottomItem.Peta
    Screen.Sandbox, Screen.HasilProgram -> BottomItem.Expert
    Screen.Koleksi, Screen.Akuarium, Screen.Toko -> BottomItem.Koleksi
    Screen.Pengaturan, Screen.GaleriAset, Screen.Pengenalan -> null
}

/** Akar tampilan: memilih layar dari navigator, memasang toolbar + bottom navigation seragam. */
@Composable
fun App() {
    val c = LocalContainer.current
    val nav = remember {
        AppNavigator(if (c.progress.onboardingSeen) Screen.Home else Screen.Pengenalan)
    }
    val aktivitas = LocalActivity.current
    var konfirmasiKeluar by remember { mutableStateOf(false) }
    // Animasi berlayar antar-stage hidup di sini, bukan di HasilStageScreen: layar hasil
    // diganti tepat di tengah animasi, jadi tirai tidak boleh ikut terbuang.
    var berlayar by remember { mutableStateOf<PermintaanBerlayar?>(null) }
    // Tirai berlayar antar-peta digambar di dalam layar Peta, jadi ia berada DI BAWAH bottom bar
    // Scaffold. Saat tirai terbuka penuh, pill navigasi harus disembunyikan dulu supaya tirai
    // benar-benar menutup layar, bukan tertimpa toolbar.
    var petaBerlayar by remember { mutableStateOf(false) }

    // Kartu judul stage. Muncul saat pemain benar-benar mulai menjawab soal, bukan saat membaca
    // materi — supaya tidak langsung melempar mereka ke soal tanpa jeda.
    var judulStage by remember { mutableStateOf<JudulStage?>(null) }

    // Penanda posisi tombol untuk panduan maskot. State ini hidup selama aplikasi berjalan dan
    // diisi oleh Modifier.panduanAnchor saat layout; tidak ada koordinat yang dipatok.
    val anchorPanduan = remember { PanduanAnchorState() }
    var panduanTampil by rememberSaveable { mutableStateOf(false) }
    var panduanDitawarkan by rememberSaveable { mutableStateOf(false) }

    fun selesaikanPanduan() {
        panduanTampil = false
        c.progress.panduanVersi = VERSI_PANDUAN
    }

    // Back di layar akar berarti keluar dari aplikasi, jadi minta konfirmasi dulu.
    // Tanpa ini satu ketukan Back langsung menutup permainan di tengah sesi.
    // Tab lain (Expert, Koleksi, Pengaturan, ...) kembali ke Home lebih dulu supaya
    // dialog keluar hanya muncul saat pemain benar-benar ingin berhenti.
    BackHandler {
        val layar = nav.current.screen
        when {
            nav.canGoBack -> nav.back()
            layar != Screen.Home && layar != Screen.Pengenalan -> nav.resetTo(Screen.Home)
            else -> konfirmasiKeluar = true
        }
    }

    if (konfirmasiKeluar) {
        AlertDialog(
            onDismissRequest = { konfirmasiKeluar = false },
            title = { Text(t("Keluar dari CodeFishing?")) },
            text = {
                Text(t("Kamu yakin ingin meninggalkan permainan? Progres dan kode yang sudah tersimpan tetap aman."))
            },
            confirmButton = {
                TextButton({
                    konfirmasiKeluar = false
                    aktivitas?.finish()
                }) { Text(t("Keluar")) }
            },
            dismissButton = {
                TextButton({ konfirmasiKeluar = false }) { Text(t("Batal")) }
            },
        )
    }

    val saatIni = nav.current
    val gelap = LocalWarna.current.gelap
    // AudioManager sendiri yang membaca AudioStore dan mengurus fade, audio focus, serta saklar
    // musik. Layar hanya memberi tahu trek yang dipakai: lagu utama untuk layar non-peta, tema
    // peta untuk stage, Badai untuk Boss, dan ambience untuk Akuarium. Layar Peta mengurus
    // temanya sendiri karena hanya di sana peta Pasifik/Antartika bisa berganti tanpa pindah layar.
    LaunchedEffect(saatIni.screen, saatIni.stage) {
        if (saatIni.screen == Screen.Peta) return@LaunchedEffect
        val nomorStage = if (saatIni.screen in layarTemaPeta && saatIni.stage != 0) {
            withContext(Dispatchers.IO) { c.game.stageById(saatIni.stage)?.nomor }
        } else {
            null
        }
        c.audio.setLayarMusik(TemaMusik.untuk(saatIni.screen, nomorStage))
    }

    // Kartu judul muncul saat pemain benar-benar mulai menjawab soal: masuk layar Kuis (setelah
    // materi) atau masuk stage Boss. Layar materi sengaja tidak memicunya — pemain masih membaca,
    // dan judul stage akan terasa lebih tepat tepat sebelum soal pertama.
    LaunchedEffect(saatIni.screen, saatIni.stage) {
        val mulaiKuis = saatIni.screen == Screen.Kuis || saatIni.screen == Screen.Boss
        if (!mulaiKuis) {
            // Keluar dari kuis saat kartu masih tampil (mis. tombol Back): jangan biarkan
            // kartunya tertinggal di atas layar lain.
            judulStage = null
            return@LaunchedEffect
        }
        val id = saatIni.stage ?: return@LaunchedEffect
        val stage = withContext(Dispatchers.IO) { c.game.stageById(id) } ?: return@LaunchedEffect
        // Tirai pelayaran peta masih menutup layar saat stage boss dibuka; tunggu sampai terbuka
        // supaya kartu judul tidak tampil di baliknya.
        withTimeoutOrNull(2_500) { snapshotFlow { berlayar == null }.first { it } }
        judulStage = JudulStage(nomor = stage.nomor, nama = stage.nama, boss = stage.tipe == "boss")
    }
    if (saatIni.screen == Screen.Pengenalan) {
        PengenalanScreen(onSelesai = {
            c.progress.onboardingSeen = true
            if (nav.canGoBack) nav.back() else nav.resetTo(Screen.Home)
        })
        return
    }

    val umpan by c.game.observeUmpan().collectAsState(null)
    val statistik by c.game.observeStatistik().collectAsState(null)
    val sandboxTerbuka = AksesSandbox.terbuka(
        pengalaman = c.progress.pengalamanPython,
        selesai = statistik?.stage_selesai ?: 0,
        dibukaManual = c.progress.sandboxDibukaManual,
    )
    LaunchedEffect(saatIni.screen) {
        c.game.muatUmpan()
    }

    // Panduan singkat muncul sekali setelah pemain sampai di Home. Jeda 600 ms memberi waktu
    // Home menyelesaikan transisi dan mengukur posisi tombol, jadi sorotan tidak jatuh di tempat
    // kosong pada frame pertama.
    LaunchedEffect(saatIni.screen) {
        if (saatIni.screen != Screen.Home) {
            if (panduanTampil) panduanTampil = false
            return@LaunchedEffect
        }
        if (!panduanTampil && !panduanDitawarkan && c.progress.panduanVersi < VERSI_PANDUAN) {
            panduanDitawarkan = true
            delay(600)
            if (nav.current.screen == Screen.Home) panduanTampil = true
        }
    }

    CompositionLocalProvider(LocalPanduanAnchor provides anchorPanduan) {
        Box(Modifier.fillMaxSize()) {
            AppScaffold(
                judul = t(saatIni.screen.judul),
                aktif = aktifDrawer(saatIni.screen),
                onDrawerItem = { item ->
                    // Dari kuis, menu ditumpuk di atas kuis (kecuali Peta, awal Mode Belajar) supaya
                    // kembali ke soal tidak perlu mengulang dari awal.
                    if (saatIni.screen in layarSesi && item.target != Screen.Peta) nav.go(item.target)
                    else nav.resetTo(item.target)
                },
                kanan = {
                    if (saatIni.screen in layarUmpan) {
                        IndikatorUmpan(
                            sisaSetengah = umpan?.sisa ?: 0,
                            maks = umpan?.maks ?: 5,
                            intervalMenit = umpan?.interval_menit ?: 15,
                            onMuat = { c.game.muatUmpan() },
                        )
                    }
                },
                bottomBar = {
                    if (saatIni.screen in layarBottom && !petaBerlayar) {
                        NavigasiBawah(
                            aktif = aktifBottom(saatIni.screen),
                            gelap = gelap,
                            onPilih = { item -> nav.resetTo(item.target) },
                            terkunci = { item -> item == BottomItem.Expert && !sandboxTerbuka },
                        )
                    }
                },
                // Toolbar juga disembunyikan selama tirai berlayar antar-peta: tirai digambar di dalam
                // layar Peta dan berada DI BAWAH toolbar Scaffold, jadi tanpa ini judul dan ikon menu
                // tetap mengambang di atas tirai pelayaran.
                toolbarTampil = !petaBerlayar,
            ) { padding ->
                // Semua layar dibatasi lebarnya lalu dipusatkan supaya tablet tidak melar.
                // Peta dikecualikan karena memang kanvas penuh. Gradien dipasang di luar batas
                // lebar agar warna latar tidak terpotong di sisi layar besar.
                val warnaApp = LocalWarna.current
                val layarPenuh = saatIni.screen == Screen.Peta
                val hematGerak = LocalEfekVisual.current.hemat
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(listOf(warnaApp.latarAtas, warnaApp.latarBawah)),
                        ),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    // Cahaya lembut dari tepi atas. Gradien statis seperti ini tidak meminta frame
                    // baru, tetapi membuat latar tidak lagi terasa sebagai dua warna datar.
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        warnaApp.aksi.copy(alpha = if (warnaApp.gelap) 0.10f else 0.07f),
                                        Color.Transparent,
                                    ),
                                ),
                            ),
                    )
                    Box(
                        if (layarPenuh) {
                            Modifier.fillMaxSize()
                        } else {
                            Modifier
                                .widthIn(max = TataLetakResponsif.LEBAR_KONTEN_UMUM)
                                .fillMaxSize()
                        },
                    ) {
                        AnimatedContent(
                            targetState = saatIni.screen to saatIni.stage,
                            transitionSpec = {
                                // Tiga jenis perpindahan, tiga biaya yang berbeda:
                                //
                                // 1. Pindah tab lewat bottom navigation (Home, Peta, Koleksi, Expert, ...)
                                //    TIDAK dianimasikan sama sekali. Tab bukan "masuk ke halaman baru";
                                //    pemain menuntut layar langsung berganti. Cross-fade dua layar penuh
                                //    berarti dua lapisan alpha penuh digambar berbarengan selama 200 ms —
                                //    di HP kelas bawah itu persis terasa sebagai patah-patah, dan pada peta
                                //    yang penuh sampai tepi layar, skala masuk 97% malah memperlihatkan
                                //    latar di pinggir sehingga seperti ada bingkai.
                                // 2. Peta (layar penuh sampai tepi): hanya memudar, tanpa skala, supaya
                                //    tidak pernah ada pinggiran latar yang terlihat.
                                // 3. Perpindahan biasa (Materi -> Kuis, hasil stage, dsb.): memudar sambil
                                //    mengembang tipis dari 98,5%. Semua transformasi di fase gambar, jadi
                                //    tidak ada pengukuran ulang layout di tengah transisi.
                                val dari = initialState.first
                                val ke = targetState.first
                                val gantiTab = dari in layarBottom && ke in layarBottom
                                val sentuhPeta = dari == Screen.Peta || ke == Screen.Peta
                                when {
                                    hematGerak || gantiTab -> ContentTransform(
                                        targetContentEnter = EnterTransition.None,
                                        initialContentExit = ExitTransition.None,
                                        sizeTransform = null,
                                    )

                                    sentuhPeta -> ContentTransform(
                                        targetContentEnter = fadeIn(tween(180, easing = LinearOutSlowInEasing)),
                                        initialContentExit = fadeOut(tween(120, easing = LinearEasing)),
                                        sizeTransform = null,
                                    )

                                    else -> ContentTransform(
                                        targetContentEnter = fadeIn(
                                            tween(200, easing = LinearOutSlowInEasing),
                                        ) + scaleIn(
                                            initialScale = 0.985f,
                                            animationSpec = tween(240, easing = LinearOutSlowInEasing),
                                        ),
                                        initialContentExit = fadeOut(
                                            tween(110, easing = FastOutLinearInEasing),
                                        ) + scaleOut(
                                            targetScale = 1.008f,
                                            animationSpec = tween(150, easing = FastOutLinearInEasing),
                                        ),
                                        sizeTransform = null,
                                    )
                                }
                            },
                            label = "screen_transition"
                        ) { (screen, _) ->
                            when (screen) {
                                Screen.Home -> HomeScreen(nav, padding)
                                Screen.PilihMode -> PilihModeScreen(nav, padding)
                                Screen.Peta -> PetaScreen(
                                    nav,
                                    padding,
                                    onTransisi = { petaBerlayar = it },
                                )
                                Screen.Materi -> MateriScreen(nav, padding)
                                Screen.Kuis -> KuisScreen(nav, padding)
                                Screen.HasilStage -> HasilStageScreen(nav, padding, onBerlayar = { berlayar = it })
                                Screen.Sandbox -> SandboxScreen(nav, padding)
                                Screen.HasilProgram -> HasilProgramScreen(nav, padding)
                                Screen.Koleksi -> KoleksiScreen(nav, padding)
                                Screen.Pengaturan -> PengaturanScreen(
                                    nav,
                                    padding,
                                    onPutarPanduan = {
                                        // Kembalikan versi panduan ke nol lalu pulang; efek di App
                                        // akan menawarkan panduan lagi setelah Home siap.
                                        c.progress.panduanVersi = 0
                                        panduanDitawarkan = false
                                        nav.resetTo(Screen.Home)
                                    },
                                )
                                Screen.UmpanHabis -> UmpanHabisScreen(nav, padding)
                                Screen.Boss -> BossScreen(nav, padding)
                                Screen.Akuarium -> AkuariumScreen(nav, padding)
                                Screen.Toko -> TokoScreen(nav, padding)
                                Screen.GaleriAset -> GaleriAsetScreen(padding)
                                Screen.Pengenalan -> Unit
                            }
                        }
                    }
                }
            }

            berlayar?.let { permintaan ->
                TransisiStage(
                    permintaan = permintaan,
                    onGanti = {
                        nav.replace(
                            if (permintaan.keBoss) Screen.Boss else Screen.Materi,
                            permintaan.keNomor,
                        )
                    },
                    onSelesai = { berlayar = null },
                )
            }

            // Kartu judul stage digambar paling atas: menutup toolbar, bottom bar, dan tirai pelayaran
            // yang mungkin masih memudar.
            judulStage?.let { judul ->
                KartuJudulStage(judul = judul, onSelesai = { judulStage = null })
            }

            // Panduan maskot paling akhir supaya menutup toolbar, bottom bar, dan kartu judul sekaligus.
            if (panduanTampil && saatIni.screen == Screen.Home) {
                PanduanHomeOverlay(
                    anchors = anchorPanduan,
                    onSelesai = { selesaikanPanduan() },
                )
            }
        }
    }
}
