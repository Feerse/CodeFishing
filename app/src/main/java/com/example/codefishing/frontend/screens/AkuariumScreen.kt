package com.example.codefishing.frontend.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.codefishing.core.LocalContainer
import com.example.codefishing.core.art.Art
import com.example.codefishing.core.audio.Sfx
import com.example.codefishing.core.data.Ekonomi
import com.example.codefishing.core.data.HasilMakan
import com.example.codefishing.core.data.IkanAkuarium
import com.example.codefishing.core.data.KAPASITAS_AKUARIUM
import com.example.codefishing.core.data.KENYANG_MAKS
import com.example.codefishing.core.data.LocalEfekVisual
import com.example.codefishing.core.data.MAKS_NAMA_AKUARIUM
import com.example.codefishing.core.data.StatusIkan
import com.example.codefishing.core.data.hemat
import com.example.codefishing.core.data.jumlahPerBaris
import com.example.codefishing.core.data.namaTampilAkuarium
import com.example.codefishing.core.data.sisaHidupMs
import com.example.codefishing.core.i18n.LocalTeks
import com.example.codefishing.core.i18n.t
import com.example.codefishing.core.nav.AppNavigator
import com.example.codefishing.core.nav.Screen
import com.example.codefishing.frontend.components.AuraIkan
import com.example.codefishing.frontend.components.ChipKantong
import com.example.codefishing.frontend.components.DialogIkanMati
import com.example.codefishing.frontend.components.Gambar
import com.example.codefishing.frontend.components.GambarKontras
import com.example.codefishing.frontend.components.KantongState
import com.example.codefishing.frontend.components.Kartu
import com.example.codefishing.frontend.components.ToastPesan
import com.example.codefishing.frontend.components.TombolSekunder
import com.example.codefishing.frontend.components.TombolUtama
import com.example.codefishing.frontend.components.gambarIkanKecil
import com.example.codefishing.frontend.components.rememberKantong
import com.example.codefishing.ui.theme.LocalWarna
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Warna serpihan makanan di mode terang: tint modulate untuk menggelapkan emas pucat aset,
 * dan halo gelap (alpha ±0.35) agar kontras terhadap air/pasir terang.
 */
private val MakananGelap = Color(0xFFA57430)
private val MakananHalo = Color(0x594A2E00)

/** Teks status kenyang untuk dialog detail ikan. */
private fun labelStatus(status: StatusIkan): String = when (status) {
    StatusIkan.Kenyang -> "Sehat"
    StatusIkan.Lapar -> "Lapar"
    StatusIkan.Kelaparan -> "Lemas"
    StatusIkan.Sekarat -> "Sekarat"
    StatusIkan.Mati -> "Mati"
}

/** Catatan status berwarna bahaya yang menempel pada label nama ikan di akuarium. */
private fun catatanStatus(status: StatusIkan): String? = when (status) {
    StatusIkan.Kenyang -> null
    StatusIkan.Lapar -> "· Lapar"
    StatusIkan.Kelaparan -> "· Lemas"
    StatusIkan.Sekarat -> "· Sekarat"
    StatusIkan.Mati -> null
}

/** Ikan memudar sesuai kondisinya: 1.0 (Kenyang/Lapar), 0.72 (Kelaparan), 0.5 (Sekarat). */
private fun alfaStatus(status: StatusIkan): Float = when (status) {
    StatusIkan.Kenyang, StatusIkan.Lapar -> 1f
    StatusIkan.Kelaparan -> 0.72f
    StatusIkan.Sekarat -> 0.5f
    StatusIkan.Mati -> 0f
}

/** Warna bilah kenyang: hijau (Kenyang), primary (Lapar), merah (Kelaparan/Sekarat). */
@Composable
private fun warnaKenyang(status: StatusIkan): Color = when (status) {
    StatusIkan.Kenyang -> MaterialTheme.colorScheme.tertiary
    StatusIkan.Lapar -> MaterialTheme.colorScheme.primary
    StatusIkan.Kelaparan, StatusIkan.Sekarat, StatusIkan.Mati -> MaterialTheme.colorScheme.error
}

/**
 * 13 Akuarium: maksimal 10 ekor ikan berenang di atas latar kertas.
 * Nama custom menggantikan nama spesies pada satu label di bawah ikan.
 * Ikan yang belum dimiliki tidak ditampilkan di sini.
 *
 * Tiap ikan punya tingkat kenyang sendiri yang dihitung dari waktu (tanpa proses latar).
 * Ikan yang sudah mati kelaparan dibersihkan lewat [perbaruiKelaparan] saat layar dibuka dan
 * setiap 30 detik, lalu dikabarkan lewat dialog.
 */
@Composable
fun AkuariumScreen(nav: AppNavigator, padding: PaddingValues) {
    val c = LocalContainer.current
    val warna = LocalWarna.current
    val hemat = LocalEfekVisual.current.hemat
    val tr = LocalTeks.current
    val akuariumFlow = remember(c) { c.game.observeAkuarium() }
    val ikan by akuariumFlow.collectAsState(emptyList())
    val kantong = rememberKantong()
    val scope = rememberCoroutineScope()
    var dipilih by remember { mutableStateOf<IkanAkuarium?>(null) }
    var dialogNama by remember { mutableStateOf(false) }
    var dialogKeluarkan by remember { mutableStateOf(false) }
    var namaBaru by remember { mutableStateOf("") }
    val pilihan = dipilih?.let { item -> ikan.firstOrNull { it.slotId == item.slotId } }

    // Jam untuk menghitung kenyang; diperbarui tiap 30 detik bersama pembersihan ikan mati.
    var sekarang by remember { mutableLongStateOf(System.currentTimeMillis()) }
    // Laporan ikan mati yang belum dibaca, ditampilkan sebagai dialog saat masuk Akuarium.
    val laporanFlow = remember(c) { c.game.observeLaporanMati() }
    val laporanMati by laporanFlow.collectAsState(emptyList())
    LaunchedEffect(Unit) {
        while (true) {
            val t = System.currentTimeMillis()
            c.game.perbaruiKelaparan(t)
            sekarang = t
            delay(30_000L)
        }
    }

    // Animasi serpihan makanan: naik 1 tiap pemberian makan yang BERHASIL; progres 0..1 saat jatuh.
    var makanKe by remember { mutableIntStateOf(0) }
    var serpihanTampil by remember { mutableStateOf(false) }
    val jatuh = remember { Animatable(0f) }
    LaunchedEffect(makanKe) {
        if (makanKe > 0) {
            jatuh.snapTo(0f)
            jatuh.animateTo(1f, tween(2200, easing = LinearEasing))
            serpihanTampil = false
        }
    }
    var pesan by remember { mutableStateOf<String?>(null) }

    /** Beri makan satu ikan di slot [slotId] dengan [item]; serpihan hanya bila berhasil. */
    fun beriMakan(slotId: Long, item: String, namaIkan: String) {
        scope.launch {
            when (c.game.beriMakanIkan(slotId, item)) {
                HasilMakan.Berhasil -> {
                    c.audio.play(Sfx.Benar)
                    if (!hemat) {
                        makanKe++
                        serpihanTampil = true
                    }
                    pesan = tr.format("{} diberi makan.", namaIkan)
                }
                HasilMakan.SudahKenyang -> pesan = tr("Ikan sudah kenyang.")
                HasilMakan.PakanHabis -> pesan = tr("Pakan habis. Dapatkan dari stage atau beli di Toko.")
                HasilMakan.TidakAda -> pesan = tr("Ikan tidak ditemukan di akuarium.")
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .padding(padding)
            .background(warna.akuariumBawah),
    ) {
        Gambar(
            if (warna.gelap) Art.latar_akuarium else Art.latar_akuarium_terang,
            t("Akuarium"),
            Modifier.fillMaxSize(),
            ContentScale.Crop,
        )
        Box(Modifier.fillMaxSize().background(if (warna.gelap) Color(0x33000000) else Color.Transparent))

        BoxWithConstraints(Modifier.fillMaxSize()) {
            val lebar = maxWidth
            val tinggi = maxHeight
            val lebarLabel = if (lebar < 360.dp) 100.dp else 112.dp
            // 10 ikan dibagi rata ke beberapa baris (maks. 3 per baris) agar label tidak bertumpuk.
            val perBaris = remember(ikan.size) { jumlahPerBaris(ikan.size) }
            val tataLetak = remember(ikan.size) {
                buildList {
                    perBaris.forEachIndexed { r, n ->
                        repeat(n) { c -> add(Triple(r, c, n)) }
                    }
                }
            }
            val areaAtas = 96.dp
            val areaBawah = 140.dp
            val areaIkan = (tinggi - areaAtas - areaBawah).coerceAtLeast(1.dp)
            val tinggiBaris = areaIkan / perBaris.size.coerceAtLeast(1)
            val transisi = rememberInfiniteTransition(label = "akuarium")

            // Dasar akuarium: pasir, rumput laut, batu, karang, bintang laut, kerang.
            Gambar(
                Art.pasir_dasar,
                null,
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(72.dp),
                ContentScale.FillBounds,
            )
            Gambar(Art.kelp_1, null, Modifier.align(Alignment.BottomStart).padding(start = 6.dp, bottom = 36.dp).size(60.dp, 150.dp))
            Gambar(Art.kelp_3, null, Modifier.align(Alignment.BottomStart).padding(start = 78.dp, bottom = 40.dp).size(66.dp, 112.dp))
            Gambar(Art.batu_1, null, Modifier.align(Alignment.BottomCenter).padding(start = 40.dp, bottom = 38.dp).size(84.dp, 56.dp))
            Gambar(Art.karang_oranye, null, Modifier.align(Alignment.BottomCenter).padding(end = 120.dp, bottom = 34.dp).size(58.dp))
            Gambar(Art.kerang, null, Modifier.align(Alignment.BottomEnd).padding(end = 96.dp, bottom = 30.dp).size(34.dp, 32.dp))
            Gambar(Art.batu_2, null, Modifier.align(Alignment.BottomEnd).padding(end = 6.dp, bottom = 36.dp).size(76.dp, 53.dp))
            Gambar(Art.karang_pink, null, Modifier.align(Alignment.BottomEnd).padding(end = 70.dp, bottom = 44.dp).size(52.dp))
            Gambar(Art.kelp_2, null, Modifier.align(Alignment.BottomEnd).padding(end = 150.dp, bottom = 38.dp).size(48.dp, 120.dp))
            Gambar(Art.bintang_laut, null, Modifier.align(Alignment.BottomStart).padding(start = 170.dp, bottom = 26.dp).size(34.dp))

            // Gelembung naik pelan dari dasar.
            val naik by transisi.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
                label = "gelembung",
            )
            repeat(6) { g ->
                val ukuranGel = (14 + (g % 3) * 4).dp
                Gambar(
                    Art.gelembung,
                    null,
                    Modifier
                        .offset {
                            val fase = (naik + g / 6f) % 1f
                            IntOffset(
                                ((lebar - ukuranGel) * (0.08f + 0.17f * g)).roundToPx(),
                                ((tinggi - ukuranGel) * (1f - fase)).roundToPx(),
                            )
                        }
                        .size(ukuranGel)
                        .alpha(if (warna.gelap) 0.7f else 0.28f),
                    warna = if (warna.gelap) null else warna.petaGaris,
                )
            }

            ikan.forEachIndexed { i, item ->
                val k = item.ikan
                // Satu siklus jelajah mengelilingi lebar akuarium. State animasi dibaca di dalam
                // lambda offset/graphicsLayer (fase tata letak & gambar), bukan di badan composable,
                // supaya ikan yang berenang tidak memicu rekomposisi 60x/detik.
                val durasiJelajah = 16000 + (i % 5) * 1600
                val jelajah = transisi.animateFloat(
                    initialValue = 0f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durasiJelajah, easing = LinearEasing),
                    ),
                    label = "jelajah-$i",
                )
                val (barisKe, kolom, jumlahKolom) = tataLetak[i]
                val ukuran = if (k.tier == "mitos" || k.tier == "legenda") 84.dp else 68.dp
                val namaTampil = namaTampilAkuarium(item.nama, k.nama)
                val status = item.status(sekarang)
                val alfa = alfaStatus(status)
                val catatan = catatanStatus(status)
                // Satu label di bawah ikan: nama custom menggantikan nama spesies.
                val tinggiKonten = ukuran + 26.dp
                // Fase berbeda per ikan agar tidak bergerak serempak.
                val faseX = (i * 0.27f + kolom * 0.05f) % 1f
                val faseY = (i * 0.41f + kolom * 0.09f) % 1f
                // Lajur vertikal per baris: ikan menjelajah seluruh lebar,
                // tetapi tetap berada di lajurnya agar label tidak bertumpuk.
                val laneAtas = areaAtas + tinggiBaris * barisKe
                val subLane = ((kolom - (jumlahKolom - 1) / 2f) * 7f).dp
                val laneTengah = laneAtas + tinggiBaris / 2 + subLane
                val amplitudoY = ((tinggiBaris - tinggiKonten) / 2 - 4.dp).coerceAtLeast(0.dp)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                    modifier = Modifier
                        .graphicsLayer { this.alpha = alfa }
                        .offset {
                            val j = jelajah.value
                            val xNorm = ((sin(2.0 * PI * (j + faseX)) + 1.0) / 2.0).toFloat()
                            val yNorm = ((sin(2.0 * PI * (j * 2.0 + faseY)) + 1.0) / 2.0).toFloat()
                            val maksX = (lebar - lebarLabel).toPx().coerceAtLeast(0f)
                            val x = maksX * xNorm
                            val yTengah = (laneTengah - tinggiKonten / 2).toPx()
                            val y = yTengah + (yNorm - 0.5f) * 2f * amplitudoY.toPx()
                            val maksY = (tinggi - tinggiKonten).toPx().coerceAtLeast(0f)
                            IntOffset(
                                x.roundToInt().coerceIn(0, maksX.roundToInt()),
                                y.roundToInt().coerceIn(0, maksY.roundToInt()),
                            )
                        }
                        .width(lebarLabel)
                        .clickable(onClickLabel = t("Lihat ikan {}", namaTampil)) { dipilih = item },
                ) {
                    // Aura sesuai kelangkaan ikut berenang bersama ikan (tidak ikut dibalik).
                    AuraIkan(k.tier, Modifier.size(ukuran)) {
                        GambarKontras(
                            gambarIkanKecil(k.gambar),
                            namaTampil,
                            Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    // Aset ikan menghadap kanan; balik saat berenang ke kiri.
                                    // Hanya gambar yang dibalik, label tetap terbaca.
                                    val j = jelajah.value
                                    scaleX = if (cos(2.0 * PI * (j + faseX)) >= 0.0) 1f else -1f
                                    rotationZ = (sin(2.0 * PI * (j * 2.0 + faseY)) * 2.5).toFloat()
                                },
                        )
                    }
                    LabelIkan(namaTampil, catatan)
                }
            }

            // Serpihan makanan jatuh saat pemberian makan berhasil.
            // Di mode terang warna aset (emas pucat) menyatu dengan air/pasir pucat, jadi serpihan
            // digelapkan dengan tint modulate dan diberi halo gelap agar tetap terlihat.
            if (serpihanTampil) {
                val terang = !warna.gelap
                val lebarSerpihan = if (terang) 22.dp else 20.dp
                val tinggiSerpihan = if (terang) 20.dp else 18.dp
                val pudar = if (terang) 0.72f else 0.5f
                val yAwal = tinggi * 0.12f
                val rentangJatuh = tinggi * 0.66f
                repeat(9) { s ->
                    Box(
                        Modifier
                            .offset {
                                IntOffset(
                                    (lebar * (0.08f + 0.10f * s)).roundToPx(),
                                    (yAwal + rentangJatuh * (jatuh.value * (0.8f + 0.03f * s))).roundToPx(),
                                )
                            }
                            .size(lebarSerpihan, tinggiSerpihan)
                            .graphicsLayer { alpha = (1f - pudar * jatuh.value).coerceIn(0f, 1f) },
                    ) {
                        if (terang) {
                            // Halo: siluet gelap sedikit lebih besar di belakang serpihan.
                            Gambar(
                                Art.serpihan_makanan,
                                null,
                                Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        scaleX = 1.2f
                                        scaleY = 1.2f
                                    },
                                warna = MakananHalo,
                            )
                        }
                        Gambar(
                            Art.serpihan_makanan,
                            null,
                            Modifier.fillMaxSize(),
                            warna = if (terang) MakananGelap else null,
                            blendMode = BlendMode.Modulate,
                        )
                    }
                }
            }

            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    t("Akuarium"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = warna.teksDiAdegan,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    if (ikan.isEmpty()) {
                        t("0/{} ikan · tambah dari Koleksi", KAPASITAS_AKUARIUM)
                    } else if (ikan.size >= KAPASITAS_AKUARIUM) {
                        t("{}/{} ikan · akuarium penuh", ikan.size, KAPASITAS_AKUARIUM)
                    } else {
                        t("{}/{} ikan berenang di sini", ikan.size, KAPASITAS_AKUARIUM)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = warna.teksDiAdeganRedup,
                )
            }

            Column(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (ikan.isEmpty()) {
                    Kartu(Modifier.fillMaxWidth(), warna = warna.kartu.copy(alpha = 0.95f)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(t("Akuarium masih kosong"), color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleMedium)
                            Text(t("Tambahkan ikan dari koleksimu, maksimal {} ekor.", KAPASITAS_AKUARIUM), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                            TombolUtama(
                                teks = t("Pilih dari Koleksi"),
                                onClick = {
                                    c.audio.play(Sfx.Klik)
                                    nav.resetTo(Screen.Koleksi)
                                },
                            )
                        }
                    }
                }

                if (ikan.isNotEmpty()) {
                    PanelAksiAkuarium(
                        kantong = kantong,
                        onKantong = {
                            c.audio.play(Sfx.Klik)
                            nav.go(Screen.Toko)
                        },
                        onBeriMakanSemua = {
                            scope.launch {
                                val h = c.game.beriMakanSemua(Ekonomi.ITEM_PAKAN_STANDAR)
                                when {
                                    h.diberi > 0 -> {
                                        c.audio.play(Sfx.Benar)
                                        if (!hemat) {
                                            makanKe++
                                            serpihanTampil = true
                                        }
                                        val dasar = tr.format("{} ikan diberi makan.", h.diberi)
                                        pesan = if (h.kurangPakan) {
                                            "$dasar ${tr("Pakan habis. Dapatkan dari stage atau beli di Toko.")}"
                                        } else {
                                            dasar
                                        }
                                    }
                                    h.kurangPakan -> pesan = tr("Pakan habis. Dapatkan dari stage atau beli di Toko.")
                                    else -> pesan = tr("Semua ikan sudah kenyang.")
                                }
                            }
                        },
                        enabledBeriMakan = kantong.pakanStandar > 0,
                        onToko = {
                            c.audio.play(Sfx.Klik)
                            nav.go(Screen.Toko)
                        },
                        onKoleksi = {
                            c.audio.play(Sfx.Klik)
                            nav.resetTo(Screen.Koleksi)
                        },
                    )
                }
            }
        }

        ToastPesan(
            pesan = pesan,
            onHabis = { pesan = null },
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 104.dp),
        )
    }

    if (pilihan != null) {
        val hematDialog = hemat
        val gerakDialog: Float = if (hematDialog) {
            0f
        } else {
            val transisiDialog = rememberInfiniteTransition(label = "dialog-ikan")
            val g by transisiDialog.animateFloat(
                initialValue = -1f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1800, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "gerak-dialog",
            )
            g
        }
        val px = LocalDensity.current.density
        val kenyang = pilihan.kenyang(sekarang)
        val status = pilihan.status(sekarang)
        val sisaMs = sisaHidupMs(pilihan.kenyangPoin, pilihan.kenyangWaktu, sekarang)
        val totalJam = sisaMs / 3_600_000L
        val hariMati = (totalJam / 24L).toInt()
        val jamMati = (totalJam % 24L).toInt()
        Dialog(
            onDismissRequest = {
                dipilih = null
                dialogNama = false
                dialogKeluarkan = false
            },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
                dismissOnClickOutside = true,
            ),
        ) {
            val panggilan = pilihan.nama
            val namaTampil = namaTampilAkuarium(panggilan, pilihan.ikan.nama)
            val interaksiKartu = remember { MutableInteractionSource() }
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.22f))
                    .clickable(onClickLabel = t("Tutup informasi ikan")) {
                        dipilih = null
                        dialogNama = false
                        dialogKeluarkan = false
                    },
            ) {
                Kartu(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp)
                        .clickable(
                            interactionSource = interaksiKartu,
                            indication = null,
                            onClick = {},
                        ),
                    warna = warna.kartu,
                ) {
                    Column(
                        Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            AuraIkan(pilihan.ikan.tier, Modifier.size(72.dp)) {
                                GambarKontras(
                                    gambarIkanKecil(pilihan.ikan.gambar),
                                    namaTampil,
                                    Modifier
                                        .size(64.dp)
                                        .graphicsLayer {
                                            translationX = gerakDialog * 3f * px
                                            translationY = gerakDialog * 1.5f * px
                                            rotationZ = gerakDialog * 2.5f
                                            scaleX = if (gerakDialog >= 0f) 1f else -1f
                                        },
                                )
                            }
                            Column(
                                Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    namaTampil,
                                    style = MaterialTheme.typography.titleLarge,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    t(
                                        "Jumlah ×{} · {} kg",
                                        pilihan.ikan.jumlah,
                                        "%.1f".format(pilihan.ikan.bobot_terbesar),
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        // Status kenyang per ekor: angka, label kondisi, dan bilah warna.
                        val warnaIkan = LocalWarna.current
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(
                                t("Kenyang {}% · {}", kenyang, t(labelStatus(status))),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (status == StatusIkan.Kenyang) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.error
                                },
                            )
                            val warnaBar = warnaKenyang(status)
                            LinearProgressIndicator(
                                progress = { kenyang.coerceIn(0, KENYANG_MAKS) / KENYANG_MAKS.toFloat() },
                                modifier = Modifier.fillMaxWidth().height(8.dp),
                                color = warnaBar,
                                trackColor = warnaIkan.garis,
                            )
                            if (kenyang < KENYANG_MAKS && status != StatusIkan.Mati) {
                                Text(
                                    t("Mati dalam ±{} hari {} jam", hariMati, jamMati),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (status == StatusIkan.Sekarat) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                        }

                        // Dua jenis pakan; nonaktif bila stok jenis itu habis.
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            TombolSekunder(
                                teks = t("Pakan Standar (×{})", kantong.pakanStandar),
                                onClick = { beriMakan(pilihan.slotId, Ekonomi.ITEM_PAKAN_STANDAR, namaTampil) },
                                modifier = Modifier.weight(1f),
                                enabled = kantong.pakanStandar > 0,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 12.dp),
                            )
                            TombolSekunder(
                                teks = t("Pakan Premium (×{})", kantong.pakanPremium),
                                onClick = { beriMakan(pilihan.slotId, Ekonomi.ITEM_PAKAN_PREMIUM, namaTampil) },
                                modifier = Modifier.weight(1f),
                                enabled = kantong.pakanPremium > 0,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 12.dp),
                            )
                        }
                        if (kantong.pakanStandar <= 0 && kantong.pakanPremium <= 0) {
                            Text(
                                t("Pakan habis. Dapatkan dari stage atau beli di Toko."),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                        TombolSekunder(
                            teks = t(if (panggilan == null) "Beri Nama" else "Ganti Nama"),
                            onClick = {
                                namaBaru = panggilan.orEmpty()
                                dialogNama = true
                            },
                            modifier = Modifier.height(48.dp),
                        )
                        TombolSekunder(
                            teks = t("Keluarkan dari Akuarium"),
                            onClick = { dialogKeluarkan = true },
                            modifier = Modifier.height(48.dp),
                        )
                    }
                }
            }
        }
    }

    if (dialogNama && pilihan != null) {
        val slotId = pilihan.slotId
        AlertDialog(
            onDismissRequest = { dialogNama = false },
            title = { Text(t(if (pilihan.nama == null) "Beri nama ikan" else "Ganti nama ikan")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = namaBaru,
                        onValueChange = { namaBaru = it.take(MAKS_NAMA_AKUARIUM) },
                        singleLine = true,
                        label = { Text(t("Nama di akuarium")) },
                        placeholder = { Text(t("Contoh: Si Kumis")) },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                scope.launch { c.game.gantiNamaAkuarium(slotId, namaBaru) }
                                dialogNama = false
                            },
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        t("Nama ini akan menggantikan nama yang tampil di akuarium."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (pilihan.nama != null) {
                        TextButton(
                            onClick = {
                                scope.launch { c.game.gantiNamaAkuarium(slotId, "") }
                                dialogNama = false
                            },
                            contentPadding = PaddingValues(0.dp),
                        ) {
                            Text(t("Kembalikan nama asli"))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch { c.game.gantiNamaAkuarium(slotId, namaBaru) }
                        dialogNama = false
                    },
                ) { Text(t("Simpan")) }
            },
            dismissButton = {
                TextButton(onClick = { dialogNama = false }) { Text(t("Batal")) }
            },
        )
    }

    if (dialogKeluarkan && pilihan != null) {
        AlertDialog(
            onDismissRequest = { dialogKeluarkan = false },
            title = { Text(t("Keluarkan ikan?")) },
            text = {
                Text(
                    t(
                        "{} akan dikeluarkan dari akuarium. Ikan tetap tersimpan di Koleksi.",
                        pilihan.nama ?: pilihan.ikan.nama,
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val slotId = pilihan.slotId
                        dialogKeluarkan = false
                        dipilih = null
                        dialogNama = false
                        scope.launch { c.game.keluarkanDariAkuarium(slotId) }
                    },
                ) { Text(t("Keluarkan")) }
            },
            dismissButton = {
                TextButton(onClick = { dialogKeluarkan = false }) { Text(t("Batal")) }
            },
        )
    }

    // Laporan ikan mati yang belum dibaca: ditandai terbaca saat dialog ditutup sehingga tidak
    // muncul lagi saat masuk berikutnya. Ikan sudah keluar dari akuarium tanpa mengurangi stok.
    DialogIkanMati(
        mati = laporanMati,
        onTutup = { scope.launch { c.game.tandaiLaporanMatiDibaca() } },
    )
}

/**
 * Label nama di bawah ikan; nama custom menggantikan nama spesies. Catatan kondisi (Lapar/Lemas/
 * Sekarat) ditulis menyambung dengan warna bahaya.
 */
@Composable
private fun LabelIkan(teks: String, catatan: String?) {
    val warna = LocalWarna.current
    val gaya = MaterialTheme.typography.labelSmall.copy(
        fontSize = 10.sp,
        lineHeight = 12.sp,
        fontWeight = FontWeight.Bold,
    )
    val catatanTerjemah = catatan?.let { t(it) }
    val isi = buildAnnotatedString {
        append(teks)
        if (catatanTerjemah != null) {
            append(" ")
            withStyle(SpanStyle(color = MaterialTheme.colorScheme.error)) { append(catatanTerjemah) }
        }
    }
    Text(
        isi,
        style = gaya,
        color = warna.teksDiAdegan,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .background(
                warna.kartu.copy(alpha = 0.80f),
                RoundedCornerShape(50),
            )
            .padding(horizontal = 6.dp, vertical = 1.dp),
    )
}

/** Panel bawah akuarium: kantong, beri makan semua, dan pintasan Toko/Koleksi. */
@Composable
private fun PanelAksiAkuarium(
    kantong: KantongState,
    onKantong: () -> Unit,
    onBeriMakanSemua: () -> Unit,
    enabledBeriMakan: Boolean,
    onToko: () -> Unit,
    onKoleksi: () -> Unit,
) {
    val warna = LocalWarna.current
    Column(
        Modifier
            .fillMaxWidth()
            .background(warna.kartu.copy(alpha = 0.95f), RoundedCornerShape(22.dp))
            .border(1.dp, warna.garis.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ChipKantong(kantong = kantong, onClick = onKantong)
        if (kantong.pakanStandar <= 0) {
            Text(
                t("Pakan habis. Dapatkan dari stage atau beli di Toko."),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Button(
                onClick = onBeriMakanSemua,
                enabled = enabledBeriMakan,
                modifier = Modifier.weight(1.4f).height(52.dp),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
            ) {
                Gambar(
                    Art.ikon_beri_makan,
                    null,
                    Modifier.size(19.dp),
                    warna = MaterialTheme.colorScheme.onPrimary,
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    t("Beri Makan Semua"),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            FilledTonalButton(
                onClick = onToko,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 6.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            ) {
                Gambar(
                    Art.ikon_toko,
                    null,
                    Modifier.size(19.dp),
                    warna = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    t("Toko"),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }
            FilledTonalButton(
                onClick = onKoleksi,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 6.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            ) {
                Gambar(
                    Art.ikon_koleksi,
                    null,
                    Modifier.size(19.dp),
                    warna = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    t("Koleksi"),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }
        }
    }
}
