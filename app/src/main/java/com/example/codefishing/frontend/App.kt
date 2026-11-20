package com.example.codefishing.frontend

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.example.codefishing.core.LocalContainer
import com.example.codefishing.core.art.Art
import com.example.codefishing.core.audio.Bgm
import com.example.codefishing.core.i18n.t
import com.example.codefishing.core.nav.AppNavigator
import com.example.codefishing.core.nav.BottomItem
import com.example.codefishing.core.nav.DrawerItem
import com.example.codefishing.core.nav.Screen
import com.example.codefishing.frontend.components.AppScaffold
import com.example.codefishing.frontend.components.Gambar
import com.example.codefishing.frontend.components.IndikatorUmpan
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
import com.example.codefishing.frontend.screens.UmpanHabisScreen
import com.example.codefishing.frontend.peta.PermintaanBerlayar
import com.example.codefishing.frontend.peta.TransisiStage
import com.example.codefishing.pemula.AksesSandbox
import com.example.codefishing.ui.theme.LocalWarna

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
)

/** Layar mana yang menyorot item drawer yang mana. */
private fun aktifDrawer(s: Screen): DrawerItem? = when (s) {
    Screen.Home, Screen.PilihMode -> DrawerItem.Home
    Screen.Peta, Screen.Materi, Screen.Kuis, Screen.HasilStage, Screen.UmpanHabis, Screen.Boss -> DrawerItem.ModeBelajar
    Screen.Sandbox, Screen.HasilProgram -> DrawerItem.ModeExpert
    Screen.Akuarium -> DrawerItem.Akuarium
    Screen.Pengaturan, Screen.GaleriAset -> DrawerItem.Pengaturan
    Screen.Koleksi, Screen.Pengenalan -> null
}

private fun aktifBottom(s: Screen): BottomItem? = when (s) {
    Screen.Home, Screen.PilihMode -> BottomItem.Home
    Screen.Peta, Screen.Materi, Screen.Kuis, Screen.HasilStage, Screen.UmpanHabis, Screen.Boss -> BottomItem.Peta
    Screen.Sandbox, Screen.HasilProgram -> BottomItem.Expert
    Screen.Koleksi, Screen.Akuarium -> BottomItem.Koleksi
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
    // Musik: trek umum di semua layar, trek khusus di Akuarium.
    LaunchedEffect(saatIni.screen) {
        c.audio.pilihBgm(if (saatIni.screen == Screen.Akuarium) Bgm.Akuarium else Bgm.Umum)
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
            kanan = { if (saatIni.screen in layarUmpan) IndikatorUmpan(umpan?.sisa ?: 0) },
            bottomBar = {
                if (saatIni.screen in layarBottom) {
                    val aktif = aktifBottom(saatIni.screen)
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        BottomItem.entries.forEach { item ->
                            NavigationBarItem(
                                selected = aktif == item,
                                onClick = { nav.resetTo(item.target) },
                                icon = {
                                    Box {
                                        Gambar(
                                            if (gelap) item.ikon else item.ikonTerang,
                                            null,
                                            Modifier.size(28.dp).alpha(if (aktif == item) 1f else 0.7f),
                                        )
                                        // Tab Expert tetap bisa dibuka untuk melihat syaratnya, tapi
                                        // lencana gembok menjelaskan kenapa isinya belum bisa dipakai.
                                        if (item == BottomItem.Expert && !sandboxTerbuka) {
                                            Box(
                                                Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .size(14.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.surface),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Gambar(
                                                    Art.node_terkunci,
                                                    t("Terkunci"),
                                                    Modifier.size(11.dp),
                                                )
                                            }
                                        }
                                    }
                                },
                                label = { Text(t(item.label)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                ),
                            )
                        }
                    }
                }
            },
        ) { padding ->
            // Semua layar dibatasi lebarnya lalu dipusatkan supaya tablet tidak melar.
            // Peta dikecualikan karena memang kanvas penuh. Gradien dipasang di luar batas
            // lebar agar warna latar tidak terpotong di sisi layar besar.
            val warnaApp = LocalWarna.current
            val layarPenuh = saatIni.screen == Screen.Peta
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(listOf(warnaApp.latarAtas, warnaApp.latarBawah)),
                    ),
                contentAlignment = Alignment.TopCenter,
            ) {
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
                        // Transisi dibuat singkat dan tanpa animasi ukuran. Selama transisi layar lama dan baru
                        // sama-sama tersusun dan digambar; bawaan (300 ms masuk + SizeTransform pegas) membuat
                        // jendela patah-patah itu lebih panjang di HP menengah.
                        transitionSpec = {
                            ContentTransform(
                                targetContentEnter = fadeIn(tween(150, easing = LinearOutSlowInEasing)),
                                initialContentExit = fadeOut(tween(90, easing = LinearEasing)),
                                sizeTransform = null,
                            )
                        },
                        label = "screen_transition"
                    ) { (screen, _) ->
                        when (screen) {
                            Screen.Home -> HomeScreen(nav, padding)
                            Screen.PilihMode -> PilihModeScreen(nav, padding)
                            Screen.Peta -> PetaScreen(nav, padding)
                            Screen.Materi -> MateriScreen(nav, padding)
                            Screen.Kuis -> KuisScreen(nav, padding)
                            Screen.HasilStage -> HasilStageScreen(nav, padding, onBerlayar = { berlayar = it })
                            Screen.Sandbox -> SandboxScreen(nav, padding)
                            Screen.HasilProgram -> HasilProgramScreen(nav, padding)
                            Screen.Koleksi -> KoleksiScreen(nav, padding)
                            Screen.Pengaturan -> PengaturanScreen(nav, padding)
                            Screen.UmpanHabis -> UmpanHabisScreen(nav, padding)
                            Screen.Boss -> BossScreen(nav, padding)
                            Screen.Akuarium -> AkuariumScreen(nav, padding)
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
    }
}
