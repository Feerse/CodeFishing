package com.example.codefishing.frontend.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.codefishing.core.LocalContainer
import com.example.codefishing.core.art.Art
import com.example.codefishing.core.audio.Sfx
import com.example.codefishing.core.data.Ekonomi
import com.example.codefishing.core.data.HasilBeli
import com.example.codefishing.core.data.LocalEfekVisual
import com.example.codefishing.core.data.hemat
import com.example.codefishing.core.db.KoleksiLengkapView
import com.example.codefishing.core.i18n.LocalTeks
import com.example.codefishing.core.i18n.t
import com.example.codefishing.core.nav.AppNavigator
import com.example.codefishing.frontend.components.AuraIkan
import com.example.codefishing.frontend.components.ChipKantong
import com.example.codefishing.frontend.components.ChipTier
import com.example.codefishing.frontend.components.Gambar
import com.example.codefishing.frontend.components.GambarKontras
import com.example.codefishing.frontend.components.KantongState
import com.example.codefishing.frontend.components.Kartu
import com.example.codefishing.frontend.components.ToastPesan
import com.example.codefishing.frontend.components.TombolSekunder
import com.example.codefishing.frontend.components.TombolUtama
import com.example.codefishing.frontend.components.formatAngka
import com.example.codefishing.frontend.components.gambarIkanKecil
import com.example.codefishing.frontend.components.rememberKantong
import com.example.codefishing.frontend.components.tierLabel
import com.example.codefishing.frontend.components.tierWarna
import com.example.codefishing.ui.theme.Gerak
import com.example.codefishing.ui.theme.LocalWarna
import com.example.codefishing.ui.theme.masuk
import com.example.codefishing.ui.theme.masukSekali
import com.example.codefishing.ui.theme.skalaTekan
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.sin

/** Dua tab Toko: beli pakan atau jual ikan dari koleksi. */
private enum class TabToko(val kunci: String) {
    Beli("Beli Pakan"),
    Jual("Jual Ikan"),
}

/** Isi dialog konfirmasi penjualan. */
private data class KonfirmasiToko(
    val judul: String,
    val isi: String,
    val tombol: String,
    val aksi: () -> Unit,
)

/** Satu baris harga pasar: tier, pengali harian, harga, dan panjang batang relatif. */
private data class HargaTier(
    val tier: String,
    val pengali: Double,
    val harga: Int,
    val fraksi: Float,
)

/** Urutan daftar jual: tier termahal dulu, lalu nama. */
private val URUTAN_TIER_JUAL = mapOf(
    "mitos" to 0,
    "legenda" to 1,
    "epik" to 2,
    "langka" to 3,
    "biasa" to 4,
)

/** Tier yang penjualannya selalu dikonfirmasi lebih dulu. */
private val TIER_EPIK_KE_ATAS = setOf("epik", "legenda", "mitos")

/** Urutan kartu harga pasar: dari termahal ke termurah. */
private val TIER_HARGA = listOf("mitos", "legenda", "epik", "langka", "biasa")

/**
 * Fase idle 0..1 berulang untuk animasi dekoratif di Toko.
 *
 * Mengembalikan null (tanpa membuat transisi) saat daftar sedang digulir, saat mode Hemat aktif,
 * atau saat sistem meminta animasi dimatikan. Pemanggil cukup membaca `state?.value` di dalam
 * `graphicsLayer`/lambda gambar supaya tidak ada rekomposisi per frame.
 */
@Composable
private fun rememberIdleToko(aktif: Boolean, durasi: Int, label: String): State<Float>? {
    val hemat = LocalEfekVisual.current.hemat
    val kurangiGerak = remember { !android.animation.ValueAnimator.areAnimatorsEnabled() }
    if (!aktif || hemat || kurangiGerak) return null
    val transisi = rememberInfiniteTransition(label = label)
    return transisi.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durasi, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "$label-fase",
    )
}

/**
 * 15 Toko Pelabuhan: tempat membeli pakan dengan koin dan menjual ikan dari koleksi.
 *
 * Harga pakan dan harga jual dihitung dari aturan [Ekonomi] yang sama dengan repositori; harga
 * jual memakai tanggal hari ini (`LocalDate.now().toEpochDay()`), sama seperti saat transaksi
 * dicatat. Ikan yang sedang dipajang di akuarium tidak ikut terjual.
 */
@Composable
fun TokoScreen(nav: AppNavigator, padding: PaddingValues) {
    val c = LocalContainer.current
    val warna = LocalWarna.current
    val tr = LocalTeks.current
    val kantong = rememberKantong()

    val koleksiFlow = remember(c) { c.game.observeKoleksi(null) }
    val koleksi by koleksiFlow.collectAsState(emptyList())
    val akuariumFlow = remember(c) { c.game.observeJumlahAkuarium() }
    val diAkuarium by akuariumFlow.collectAsState(emptyMap())
    val hariIni = remember { LocalDate.now().toEpochDay() }
    val listState = rememberLazyListState()

    var tab by rememberSaveable { mutableStateOf(TabToko.Beli) }
    var pesan by remember { mutableStateOf<String?>(null) }
    var konfirmasi by remember { mutableStateOf<KonfirmasiToko?>(null) }
    val sudahMasuk = remember { mutableSetOf<Any>() }
    val scope = rememberCoroutineScope()
    // Penghitung pemicu animasi ChipKantong di banner: koin masuk (denyut) dan gagal (goyang).
    var pulsaKoin by remember { mutableIntStateOf(0) }
    var guncangKantong by remember { mutableIntStateOf(0) }

    // Daftar ikan yang stoknya masih ada; urut tier menurun lalu nama.
    val daftarJual = remember(koleksi) {
        koleksi
            .filter { it.jumlah > 0 }
            .sortedWith(
                compareBy<KoleksiLengkapView> { URUTAN_TIER_JUAL[it.tier] ?: 5 }
                    .thenBy { it.nama },
            )
    }
    val totalDuplikat = koleksi.sumOf { k ->
        Ekonomi.duplikatDijual(k.jumlah, diAkuarium[k.ikan_id] ?: 0)
    }
    val totalKoinDuplikat = koleksi.sumOf { k ->
        val n = Ekonomi.duplikatDijual(k.jumlah, diAkuarium[k.ikan_id] ?: 0)
        Ekonomi.hargaJual(k.tier, hariIni) * n
    }
    val koinKurang = tr("Koin belum cukup. Jual ikan di tab Jual Ikan.")

    fun lakukanJual(ikan: KoleksiLengkapView, jumlah: Int) {
        scope.launch {
            val h = c.game.jualIkan(ikan.ikan_id, jumlah)
            if (h.terjual > 0) {
                c.audio.play(Sfx.Benar)
                pesan = tr.format("Terjual {} ekor, +{} koin", h.terjual, formatAngka(h.koin))
                pulsaKoin++
            } else {
                c.audio.play(Sfx.Salah)
                guncangKantong++
            }
        }
    }

    fun mintaJual(ikan: KoleksiLengkapView, jumlah: Int) {
        val stok = ikan.jumlah
        val diAku = diAkuarium[ikan.ikan_id] ?: 0
        val n = jumlah.coerceAtMost(Ekonomi.bisaDijual(stok, diAku))
        if (n <= 0) return
        val terakhir = stok - n <= 0
        val epikKeAtas = ikan.tier in TIER_EPIK_KE_ATAS
        if (terakhir || epikKeAtas) {
            val isi = buildList {
                if (epikKeAtas) {
                    add(
                        tr.format(
                            "{} tergolong ikan {}. Penjualan tidak bisa dibatalkan.",
                            ikan.nama,
                            tr(tierLabel(ikan.tier)),
                        ),
                    )
                }
                if (terakhir) {
                    add(
                        tr.format(
                            "Ini ekor terakhir {}. Ikan tetap tercatat di koleksi, tetapi stoknya menjadi 0.",
                            ikan.nama,
                        ),
                    )
                }
            }.joinToString(" ")
            konfirmasi = KonfirmasiToko(
                judul = tr("Jual ikan?"),
                isi = isi,
                tombol = tr("Jual"),
            ) {
                lakukanJual(ikan, n)
            }
        } else {
            lakukanJual(ikan, n)
        }
    }

    fun mintaJualDuplikat() {
        if (totalDuplikat <= 0) return
        konfirmasi = KonfirmasiToko(
            judul = tr("Jual duplikat?"),
            isi = tr.format(
                "{} ekor duplikat akan dijual ({} koin). Satu ekor tiap jenis tetap disimpan, dan ikan yang dipajang tidak ikut dijual.",
                totalDuplikat,
                formatAngka(totalKoinDuplikat),
            ),
            tombol = tr("Jual Semua"),
        ) {
            scope.launch {
                val h = c.game.jualSemuaDuplikat()
                if (h.terjual > 0) {
                    c.audio.play(Sfx.Benar)
                    pesan = tr.format("Terjual {} ekor, +{} koin", h.terjual, formatAngka(h.koin))
                    pulsaKoin++
                } else {
                    c.audio.play(Sfx.Salah)
                    guncangKantong++
                }
            }
        }
    }

    fun beli(item: Ekonomi.ItemPakan, jumlah: Int) {
        scope.launch {
            when (c.game.beliPakan(item.id, jumlah)) {
                HasilBeli.Berhasil -> {
                    c.audio.play(Sfx.Benar)
                    pesan = tr.format("{} ×{} dibeli.", tr(item.nama), jumlah)
                    pulsaKoin++
                }
                HasilBeli.KoinKurang -> {
                    c.audio.play(Sfx.Salah)
                    pesan = koinKurang
                    guncangKantong++
                }
                HasilBeli.TidakAda -> {
                    c.audio.play(Sfx.Salah)
                    pesan = tr("Pakan tidak tersedia.")
                    guncangKantong++
                }
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .padding(padding)
            .background(Brush.verticalGradient(listOf(warna.latarAtas, warna.latarBawah))),
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "banner") {
                BannerToko(
                    kantong = kantong,
                    pulsaKoin = pulsaKoin,
                    guncangKantong = guncangKantong,
                    animasi = !listState.isScrollInProgress,
                    onClickKantong = {
                        c.audio.play(Sfx.Klik)
                        scope.launch { listState.animateScrollToItem(2) }
                    },
                    modifier = Modifier.masuk(0),
                )
            }
            item(key = "tab") {
                TabTokoBar(
                    tab = tab,
                    onPilih = { pilihan ->
                        c.audio.play(Sfx.Klik)
                        tab = pilihan
                    },
                    modifier = Modifier.masuk(1),
                )
            }

            when (tab) {
                TabToko.Beli -> {
                    itemsIndexed(
                        items = Ekonomi.PAKAN,
                        key = { _, pakan -> "beli_${pakan.id}" },
                    ) { idx, pakan ->
                        KartuPakan(
                            pakan = pakan,
                            stok = if (pakan.id == Ekonomi.ITEM_PAKAN_STANDAR) {
                                kantong.pakanStandar
                            } else {
                                kantong.pakanPremium
                            },
                            koin = kantong.koin,
                            koinKurang = koinKurang,
                            animasi = !listState.isScrollInProgress,
                            onBeli = { jumlah -> beli(pakan, jumlah) },
                            modifier = Modifier.masukSekali(sudahMasuk, "beli_${pakan.id}", idx + 2),
                        )
                    }
                    item(key = "info_pakan") {
                        KartuInfoPakan(
                            modifier = Modifier.masukSekali(sudahMasuk, "info_pakan", 4),
                        )
                    }
                }

                TabToko.Jual -> {
                    item(key = "harga_pasar") {
                        KartuHargaPasar(
                            hariIni = hariIni,
                            animasi = !listState.isScrollInProgress,
                            modifier = Modifier.masukSekali(sudahMasuk, "harga_pasar", 2),
                        )
                    }
                    item(key = "jual_semua") {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .masukSekali(sudahMasuk, "jual_semua", 3),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            TombolUtama(
                                teks = t(
                                    "Jual semua duplikat ({} ekor · {} koin)",
                                    totalDuplikat,
                                    formatAngka(totalKoinDuplikat),
                                ),
                                onClick = { mintaJualDuplikat() },
                                enabled = totalDuplikat > 0,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                            )
                            Text(
                                t("Satu ekor tiap jenis tetap disimpan. Ikan yang dipajang di akuarium tidak ikut dijual."),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    if (daftarJual.isEmpty()) {
                        item(key = "jual_kosong") {
                            KosongJual(
                                animasi = !listState.isScrollInProgress,
                                modifier = Modifier.masukSekali(sudahMasuk, "jual_kosong", 4),
                            )
                        }
                    } else {
                        itemsIndexed(
                            items = daftarJual,
                            key = { _, ikan -> "jual_${ikan.ikan_id}" },
                        ) { idx, ikan ->
                            BarisJual(
                                ikan = ikan,
                                diAkuarium = diAkuarium[ikan.ikan_id] ?: 0,
                                harga = Ekonomi.hargaJual(ikan.tier, hariIni),
                                animasi = !listState.isScrollInProgress,
                                onJual = { jumlah -> mintaJual(ikan, jumlah) },
                                modifier = Modifier.masukSekali(
                                    sudahMasuk,
                                    "jual_${ikan.ikan_id}",
                                    idx + 4,
                                ),
                            )
                        }
                    }
                }
            }
        }

        ToastPesan(
            pesan = pesan,
            onHabis = { pesan = null },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 86.dp),
        )
    }

    konfirmasi?.let { k ->
        AlertDialog(
            onDismissRequest = { konfirmasi = null },
            containerColor = warna.kartuTinggi,
            title = { Text(k.judul) },
            text = {
                Text(
                    k.isi,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        konfirmasi = null
                        k.aksi()
                    },
                ) {
                    Text(k.tombol)
                }
            },
            dismissButton = {
                TextButton(onClick = { konfirmasi = null }) {
                    Text(t("Batal"))
                }
            },
        )
    }
}

/**
 * Banner ilustrasi pedagang dengan judul di dalam banner dan pil kantong di pojok kanan atas.
 *
 * Ilustrasi bernapas pelan dan koin hiasan melayang naik ke arah pil kantong. Pil kantong ikut
 * berdenyut saat transaksi berhasil dan bergoyang saat gagal. Semua animasi hanya mengubah
 * `graphicsLayer` (baca state di fase gambar) dan berhenti saat digulir atau mode Hemat.
 */
@Composable
private fun BannerToko(
    kantong: KantongState,
    pulsaKoin: Int,
    guncangKantong: Int,
    animasi: Boolean,
    onClickKantong: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hemat = LocalEfekVisual.current.hemat
    val fase = rememberIdleToko(animasi, 5200, "banner-toko")
    val pulsa = remember { Animatable(1f) }
    val guncang = remember { Animatable(1f) }
    LaunchedEffect(pulsaKoin) {
        if (pulsaKoin == 0 || hemat) return@LaunchedEffect
        pulsa.snapTo(0f)
        pulsa.animateTo(1f, tween(520, easing = LinearOutSlowInEasing))
    }
    LaunchedEffect(guncangKantong) {
        if (guncangKantong == 0 || hemat) return@LaunchedEffect
        guncang.snapTo(0f)
        guncang.animateTo(1f, tween(420, easing = LinearEasing))
    }
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(184.dp)
            .clip(RoundedCornerShape(24.dp)),
    ) {
        val lebar = maxWidth
        Gambar(
            Art.ilustrasi_pedagang,
            t("Pedagang pelabuhan menyodorkan koin di depan lapak ikan"),
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val f = fase?.value ?: 0f
                    val napas = sin(f * 2f * PI.toFloat())
                    val s = 1.05f + 0.018f * napas
                    scaleX = s
                    scaleY = s
                    translationY = 2.5.dp.toPx() * napas
                },
            skala = ContentScale.Crop,
        )
        if (fase != null) {
            repeat(5) { i ->
                Gambar(
                    Art.ikon_koin,
                    null,
                    Modifier
                        .align(Alignment.TopStart)
                        .offset(x = lebar * (0.60f + 0.06f * i), y = 96.dp)
                        .size(if (i % 2 == 0) 22.dp else 18.dp)
                        .graphicsLayer {
                            val f = (fase.value + i * 0.19f) % 1f
                            val lengkung = sin(f * PI.toFloat()).coerceAtLeast(0f)
                            translationY = -f * 76.dp.toPx()
                            translationX = sin((f * 2f + i) * PI.toFloat()) * 6.dp.toPx()
                            alpha = lengkung
                            val s = 0.65f + 0.55f * lengkung
                            scaleX = s
                            scaleY = s
                        },
                )
            }
        }
        // Lapis gelap di bagian bawah agar judul putih selalu terbaca di kedua tema.
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.46f to Color(0xB3061C26),
                        1f to Color(0xF2061C26),
                    ),
                ),
        )
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                t("Toko Pelabuhan"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            Text(
                t("Beli pakan untuk akuarium atau jual ikan dari koleksimu."),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.86f),
            )
        }
        ChipKantong(
            kantong = kantong,
            onClick = onClickKantong,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .graphicsLayer {
                    val g = pulsa.value
                    val sk = 1f + 0.12f * sin(g * PI.toFloat())
                    scaleX = sk
                    scaleY = sk
                    val goyang = guncang.value
                    translationX = sin(goyang * 3f * 2f * PI.toFloat()) * (1f - goyang) * 9.dp.toPx()
                },
        )
    }
}

/**
 * Bilah tab Beli Pakan / Jual Ikan dengan indikator yang meluncur mulus mengikuti pilihan.
 * Di mode Hemat indikator langsung berpindah tanpa pegas.
 */
@Composable
private fun TabTokoBar(
    tab: TabToko,
    onPilih: (TabToko) -> Unit,
    modifier: Modifier = Modifier,
) {
    val warna = LocalWarna.current
    val hemat = LocalEfekVisual.current.hemat
    val bentuk = RoundedCornerShape(50)
    val p by animateFloatAsState(
        targetValue = if (tab == TabToko.Jual) 1f else 0f,
        animationSpec = if (hemat) {
            snap()
        } else {
            spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
        },
        label = "indikator-tab-toko",
    )
    Box(
        modifier
            .fillMaxWidth()
            .background(warna.kartuLembut, bentuk)
            .border(1.dp, warna.garis, bentuk)
            .padding(4.dp),
    ) {
        Box(Modifier.matchParentSize()) {
            Box(
                Modifier
                    .fillMaxWidth(0.5f)
                    .fillMaxHeight()
                    .graphicsLayer { translationX = p * size.width }
                    .clip(bentuk)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                lerp(warna.aksi, Color.White, 0.16f),
                                warna.aksi,
                                lerp(warna.aksi, Color.Black, 0.10f),
                            ),
                        ),
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.22f), bentuk),
            )
        }
        Row(Modifier.fillMaxWidth()) {
            TabToko.entries.forEach { pilihan ->
                TabTokoItem(
                    teks = t(pilihan.kunci),
                    aktif = tab == pilihan,
                    onClick = { if (tab != pilihan) onPilih(pilihan) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/** Satu tab di [TabTokoBar]: teks mewarnai ulang saat terpilih dan sedikit mengecil saat ditekan. */
@Composable
private fun TabTokoItem(
    teks: String,
    aktif: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val warna = LocalWarna.current
    val hemat = LocalEfekVisual.current.hemat
    val warnaTeks by animateColorAsState(
        targetValue = if (aktif) warna.diAksi else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = if (hemat) snap() else tween(Gerak.SENTUH),
        label = "teks-tab-toko",
    )
    val interaksi = remember { MutableInteractionSource() }
    val skala = skalaTekan(interaksi)
    Box(
        modifier
            .defaultMinSize(minHeight = 46.dp)
            .graphicsLayer {
                scaleX = skala
                scaleY = skala
            }
            .clip(RoundedCornerShape(50))
            .clickable(
                interactionSource = interaksi,
                indication = LocalIndication.current,
                role = Role.Tab,
                onClick = onClick,
            )
            .semantics { selected = aktif }
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            teks,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = warnaTeks,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

/** Kartu satu jenis pakan di tab Beli: podium ikon, info, stok, harga, dan tombol beli 1 / 5. */
@Composable
private fun KartuPakan(
    pakan: Ekonomi.ItemPakan,
    stok: Int,
    koin: Int,
    koinKurang: String,
    animasi: Boolean,
    onBeli: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val warna = LocalWarna.current
    val ikon = if (pakan.id == Ekonomi.ITEM_PAKAN_PREMIUM) Art.ikon_pakan_premium else Art.ikon_pakan_standar
    val aksen = if (pakan.id == Ekonomi.ITEM_PAKAN_PREMIUM) warna.rarityLegenda else MaterialTheme.colorScheme.tertiary
    val bentukIkon = RoundedCornerShape(20.dp)
    val fase = rememberIdleToko(animasi, 3400, "pakan-${pakan.id}")
    val bisa1 = koin >= pakan.harga
    val bisa5 = koin >= pakan.harga * 5
    Kartu(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier
                    .size(68.dp)
                    .clip(bentukIkon)
                    .background(
                        Brush.radialGradient(
                            listOf(aksen.copy(alpha = 0.30f), aksen.copy(alpha = 0.07f)),
                        ),
                    )
                    .border(1.dp, aksen.copy(alpha = 0.28f), bentukIkon),
                contentAlignment = Alignment.Center,
            ) {
                Gambar(
                    ikon,
                    null,
                    Modifier
                        .size(54.dp)
                        .graphicsLayer {
                            val f = fase?.value ?: 0f
                            val napas = sin(f * 2f * PI.toFloat())
                            val s = 1f + 0.045f * napas
                            scaleX = s
                            scaleY = s
                            translationY = 2.2.dp.toPx() * napas
                        },
                )
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    t(pakan.nama),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    t(pakan.deskripsi),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    t("Kamu punya: {}", formatAngka(stok)),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .background(warna.kartuLembut, RoundedCornerShape(50))
                        .border(1.dp, warna.garis, RoundedCornerShape(50))
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Gambar(Art.ikon_koin, null, Modifier.size(18.dp))
            Text(
                t("{} koin / butir", formatAngka(pakan.harga)),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.tertiary,
            )
            Spacer(Modifier.weight(1f))
            Text(
                t("+{}% kenyang", pakan.poinKenyang),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = aksen,
                modifier = Modifier
                    .background(aksen.copy(alpha = 0.14f), RoundedCornerShape(50))
                    .border(1.dp, aksen.copy(alpha = 0.30f), RoundedCornerShape(50))
                    .padding(horizontal = 9.dp, vertical = 4.dp),
            )
        }
        if (!bisa1) {
            Spacer(Modifier.height(6.dp))
            Text(
                koinKurang,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TombolSekunder(
                teks = t("Beli 5"),
                onClick = { onBeli(5) },
                modifier = Modifier.weight(1f),
                enabled = bisa5,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            )
            TombolUtama(
                teks = t("Beli 1"),
                onClick = { onBeli(1) },
                modifier = Modifier.weight(1f),
                enabled = bisa1,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            )
        }
    }
}

/** Kartu informasi empat sumber pakan gratis. */
@Composable
private fun KartuInfoPakan(modifier: Modifier = Modifier) {
    val warna = LocalWarna.current
    Kartu(modifier.fillMaxWidth(), warna = warna.kartuLembut) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Gambar(Art.ikon_pakan_standar, null, Modifier.size(24.dp))
            Text(
                t("Pakan gratis"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(8.dp))
        val sumber = listOf(
            "Lulus stage untuk pertama kali: +2 Pakan Standar.",
            "Kalahkan stage boss untuk pertama kali: +3 Pakan Standar dan +1 Pakan Premium.",
            "Misi Sandbox pertama kali berhasil: +1 Pakan Standar.",
            "Klaim tantangan harian: +2 Pakan Standar.",
        )
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            sumber.forEach { baris ->
                Text(
                    "• ${t(baris)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * Kartu harga pasar hari ini untuk kelima tier: harga, lencana naik/turun yang mengangguk pelan,
 * dan batang relatif terhadap tier termahal yang tumbuh bertahap saat kartu pertama tampil.
 */
@Composable
private fun KartuHargaPasar(hariIni: Long, animasi: Boolean, modifier: Modifier = Modifier) {
    val tr = LocalTeks.current
    val hemat = LocalEfekVisual.current.hemat
    val labelNaik = tr("Harga naik")
    val labelTurun = tr("Harga turun")
    val fase = rememberIdleToko(animasi, 3000, "harga-toko")
    val daftar = remember(hariIni) {
        val harga = TIER_HARGA.map { Ekonomi.hargaJual(it, hariIni) }
        val tertinggi = (harga.maxOrNull() ?: 1).coerceAtLeast(1)
        TIER_HARGA.mapIndexed { i, tier ->
            HargaTier(
                tier = tier,
                pengali = Ekonomi.pengaliPasar(tier, hariIni),
                harga = harga[i],
                fraksi = (harga[i].toFloat() / tertinggi).coerceIn(0.06f, 1f),
            )
        }
    }
    var tumbuh by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { tumbuh = true }
    Kartu(modifier.fillMaxWidth()) {
        Text(
            t("Harga pasar hari ini"),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            t("Harga berubah tiap hari. Ikan yang sedang dipajang tidak ikut dijual."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        daftar.forEachIndexed { i, baris ->
            val warnaTier = tierWarna(baris.tier)
            val naik = baris.pengali >= 1.05
            val turun = baris.pengali <= 0.95
            val bar by animateFloatAsState(
                targetValue = if (tumbuh || hemat) baris.fraksi else 0f,
                animationSpec = if (hemat) {
                    snap()
                } else {
                    tween(520, delayMillis = i * 65, easing = LinearOutSlowInEasing)
                },
                label = "bar-harga-${baris.tier}",
            )
            Column(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ChipTier(baris.tier)
                    Spacer(Modifier.weight(1f))
                    Text(
                        t("{} koin", formatAngka(baris.harga)),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End,
                        modifier = Modifier.widthIn(min = 76.dp),
                    )
                    if (naik || turun) {
                        val warnaLencana = if (naik) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                        Box(
                            Modifier
                                .size(24.dp)
                                .graphicsLayer {
                                    if (fase != null) {
                                        val f = (fase.value + i * 0.18f) % 1f
                                        translationY = 1.6.dp.toPx() * sin(f * 2f * PI.toFloat())
                                    }
                                }
                                .clip(RoundedCornerShape(8.dp))
                                .background(warnaLencana.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                if (naik) "▲" else "▼",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = warnaLencana,
                                modifier = Modifier.semantics {
                                    contentDescription = if (naik) labelNaik else labelTurun
                                },
                            )
                        }
                    } else {
                        Spacer(Modifier.size(24.dp))
                    }
                }
                // Batang harga: lebar penuh, lalu diskalakan dari kiri lewat graphicsLayer agar
                // pertumbuhannya tidak memicu pengukuran ulang tata letak.
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                ) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = bar
                                transformOrigin = TransformOrigin(0f, 0.5f)
                            }
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(warnaTier.copy(alpha = 0.55f), warnaTier),
                                ),
                            ),
                    )
                }
            }
        }
    }
}

/** Satu baris ikan di tab Jual: podium ikan beraura yang bergoyang pelan, stok, harga, dan tombol jual. */
@Composable
private fun BarisJual(
    ikan: KoleksiLengkapView,
    diAkuarium: Int,
    harga: Int,
    animasi: Boolean,
    onJual: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val warna = LocalWarna.current
    val tint = tierWarna(ikan.tier)
    val bentukIkon = RoundedCornerShape(20.dp)
    val fase = rememberIdleToko(animasi, 3600, "jual-${ikan.ikan_id}")
    val bisa = Ekonomi.bisaDijual(ikan.jumlah, diAkuarium)
    Kartu(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                Modifier
                    .size(68.dp)
                    .clip(bentukIkon)
                    .background(
                        Brush.radialGradient(
                            listOf(tint.copy(alpha = 0.24f), tint.copy(alpha = 0.06f)),
                        ),
                    )
                    .border(1.dp, tint.copy(alpha = 0.22f), bentukIkon),
                contentAlignment = Alignment.Center,
            ) {
                AuraIkan(
                    ikan.tier,
                    Modifier
                        .size(64.dp)
                        .graphicsLayer {
                            if (fase != null) {
                                val f = (fase.value + (ikan.ikan_id % 9) * 0.11f) % 1f
                                val ayun = sin(f * 2f * PI.toFloat())
                                translationY = 2.2.dp.toPx() * ayun
                                rotationZ = 0.8f * ayun
                            }
                        },
                    animasi = animasi,
                ) {
                    GambarKontras(
                        gambarIkanKecil(ikan.gambar),
                        ikan.nama,
                        Modifier.size(52.dp),
                    )
                }
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        ikan.nama,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    ChipTier(ikan.tier)
                }
                Text(
                    t("Stok {} · {} di akuarium", ikan.jumlah, diAkuarium),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    Modifier
                        .background(warna.kartuLembut, RoundedCornerShape(50))
                        .border(1.dp, warna.garis, RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Gambar(Art.ikon_koin, null, Modifier.size(14.dp))
                    Text(
                        t("{} koin / ekor", formatAngka(harga)),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        if (bisa > 0) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TombolSekunder(
                    teks = t("Jual 1"),
                    onClick = { onJual(1) },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                )
                TombolUtama(
                    teks = t("Semua ({})", bisa),
                    onClick = { onJual(bisa) },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                )
            }
        } else {
            Text(
                t("Dipajang"),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .background(
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                        RoundedCornerShape(50),
                    )
                    .padding(horizontal = 12.dp, vertical = 5.dp),
            )
        }
    }
}

/** Keadaan kosong tab Jual: ikon toko mengambang pelan di podium bulat dengan ajakan menangkap ikan. */
@Composable
private fun KosongJual(animasi: Boolean, modifier: Modifier = Modifier) {
    val warna = LocalWarna.current
    val fase = rememberIdleToko(animasi, 3200, "jual-kosong")
    Kartu(modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                Modifier
                    .size(76.dp)
                    .graphicsLayer {
                        if (fase != null) {
                            translationY = 3.dp.toPx() * sin(fase.value * 2f * PI.toFloat())
                        }
                    }
                    .clip(CircleShape)
                    .background(warna.kartuLembut)
                    .border(1.dp, warna.garis, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Gambar(
                    if (warna.gelap) Art.ikon_toko else Art.ikon_toko_terang,
                    null,
                    Modifier.size(54.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                t("Belum ada ikan untuk dijual"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                t("Tangkap ikan di stage atau Sandbox, lalu jual duplikatnya di sini."),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
