package com.example.codefishing.frontend.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.codefishing.core.LocalContainer
import com.example.codefishing.core.audio.Sfx
import com.example.codefishing.core.data.TangkapanMasuk
import com.example.codefishing.core.data.LocalEfekVisual
import com.example.codefishing.core.data.hemat
import com.example.codefishing.core.db.IkanEntity
import com.example.codefishing.core.i18n.LocalTeks
import com.example.codefishing.core.i18n.t
import com.example.codefishing.expert.EditorKode
import com.example.codefishing.expert.MisiPeta
import com.example.codefishing.expert.SandboxContent
import com.example.codefishing.expert.SandboxDraft
import com.example.codefishing.expert.SandboxEngine
import com.example.codefishing.expert.SandboxRun
import com.example.codefishing.expert.py.Langkah
import com.example.codefishing.core.nav.AppNavigator
import com.example.codefishing.frontend.components.BarisPintasanKode
import com.example.codefishing.frontend.components.Bintang
import com.example.codefishing.core.art.Art
import com.example.codefishing.frontend.TataLetakResponsif
import com.example.codefishing.frontend.components.Gambar
import com.example.codefishing.frontend.components.BarProgres
import com.example.codefishing.frontend.components.Kartu
import com.example.codefishing.frontend.components.KodeBlok
import com.example.codefishing.frontend.components.Memuat
import com.example.codefishing.frontend.components.PanduanExpertSheet
import com.example.codefishing.frontend.components.PapanMisi
import com.example.codefishing.frontend.components.TombolSekunder
import com.example.codefishing.frontend.components.TombolUtama
import com.example.codefishing.core.nav.Screen
import com.example.codefishing.pemula.AksesSandbox
import com.example.codefishing.pemula.FishRules
import com.example.codefishing.pemula.MODE_BELAJAR
import com.example.codefishing.pemula.PengalamanPython
import com.example.codefishing.ui.theme.CodeFont
import com.example.codefishing.ui.theme.LocalWarna
import com.example.codefishing.ui.theme.WarnaCodeFishing
import com.example.codefishing.ui.theme.aksenMisi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.sin

/**
 * 07 Mode Expert: daftar 11 misi dan editor kode Python.
 * Hasil eksekusi tampil inline di editor (tanpa pindah layar).
 * 15 angka batas tick, 3 bintang di par, 2 bintang di 1,5x par, bonus 40 XP saat 3 bintang pertama.
 */
private val kataKunciPython = Regex(
    """\b(def|return|if|elif|else|for|while|in|and|or|not|True|False|None|print|range|len|int|str|float|bool)\b""",
)
private val komentarPython = Regex("""#[^\n]*""")

private fun warnaiKode(teks: String, warna: WarnaCodeFishing): AnnotatedString = buildAnnotatedString {
    append(teks)
    kataKunciPython.findAll(teks).forEach {
        addStyle(SpanStyle(color = warna.kodeKataKunci), it.range.first, it.range.last + 1)
    }
    // Komentar diberi warna terakhir agar tetap menutupi kata kunci di dalamnya.
    komentarPython.findAll(teks).forEach {
        addStyle(SpanStyle(color = warna.kodeKomentar), it.range.first, it.range.last + 1)
    }
}

/** Tambahkan indentasi otomatis hanya saat satu newline baru diketik. */
private fun autoIndent(lama: TextFieldValue, baru: TextFieldValue): TextFieldValue {
    if (!baru.selection.collapsed) return baru
    val indent = EditorKode.indentasiUntukBarisBaru(
        lama = lama.text,
        baru = baru.text,
        kursor = baru.selection.start,
    )
    if (indent.isNullOrEmpty()) return baru
    val pos = baru.selection.start
    val teks = baru.text.substring(0, pos) + indent + baru.text.substring(pos)
    return TextFieldValue(teks, TextRange(pos + indent.length))
}

@Composable
fun SandboxScreen(nav: AppNavigator, padding: PaddingValues) {
    val context = LocalContext.current
    val misi = remember { SandboxContent.misi(context) }
    val c = LocalContainer.current
    val warna = LocalWarna.current
    val bintang by c.game.observeBintangMisi().collectAsState(emptyList())
    val statistik by c.game.observeStatistik().collectAsState(null)
    val scope = rememberCoroutineScope()
    // Status buka manual disimpan juga di state lokal supaya layar gerbang langsung berubah
    // tanpa menunggu layar dibuat ulang (SharedPreferences tidak observable).
    var dibukaManual by remember { mutableStateOf(c.progress.sandboxDibukaManual) }
    val terbuka = AksesSandbox.terbuka(
        pengalaman = c.progress.pengalamanPython,
        selesai = statistik?.stage_selesai ?: 0,
        dibukaManual = dibukaManual,
    )
    val petaBintang = bintang.associateBy { it.id }
    val petaBintangInt = remember(bintang) { bintang.associate { it.id to it.bintang } }
    var panduan by remember { mutableStateOf(false) }
    var aktif by remember(nav.current.misi) {
        mutableStateOf(misi.firstOrNull { it.nomor == nav.current.misi })
    }

    BackHandler(enabled = aktif != null) { aktif = null }

    Box(
        Modifier
            .fillMaxSize()
            .padding(padding)
            .background(Brush.verticalGradient(listOf(warna.latarAtas, warna.latarBawah)))
            // IME tidak lagi mengecilkan window (edge-to-edge, targetSdk 37), jadi
            // viewport scroll harus dipersempit sendiri agar isi editor tidak
            // terkubur di bawah keyboard. consumeWindowInsets mencegah tinggi
            // bottom bar dihitung dua kali.
            .consumeWindowInsets(padding)
            .imePadding(),
    ) {
        val m = aktif
        when {
            // Statistik belum siap: jangan tampilkan gerbang terkunci hanya karena hitungan
            // stage masih 0 saat pemuatan pertama.
            statistik == null && !terbuka -> Memuat(PaddingValues(0.dp))
            !terbuka -> SandboxTerkunci(
                selesai = statistik?.stage_selesai ?: 0,
                onKeBelajar = {
                    c.audio.play(Sfx.Klik)
                    scope.launch {
                        c.game.masukMode(MODE_BELAJAR)
                        nav.resetTo(Screen.Peta)
                    }
                },
                onBukaManual = {
                    c.audio.play(Sfx.KlikUtama)
                    c.progress.sandboxDibukaManual = true
                    // Pemain membukanya sendiri, jadi tidak perlu banner perayaan.
                    c.progress.sandboxDiumumkan = true
                    dibukaManual = true
                },
            )
            m == null -> LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    KepalaExpert(
                        jumlahMisi = misi.size,
                        bintang = statistik?.total_bintang ?: 0,
                    )
                    Spacer(Modifier.height(8.dp))
                }
                item {
                    Kartu(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                c.audio.play(Sfx.Klik)
                                panduan = true
                            },
                        warna = warna.kartuLembut,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Gambar(Art.ikon_kode, null, Modifier.size(40.dp))
                            Column(Modifier.weight(1f)) {
                                Text(t("Panduan Expert"), style = MaterialTheme.typography.titleMedium)
                                Text(
                                    t("Perintah, sintaks Python, dan petunjuk semua misi"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                t("Buka"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
                itemsIndexed(misi, key = { _, item -> item.kode }) { indeks, item ->
                    val b = petaBintang[item.dbId]
                    MunculBertahap(indeks) {
                        KartuMisi(
                            item = item,
                            bintang = b?.bintang ?: 0,
                            aksen = aksenMisi(item.nomor, warna.gelap),
                            onClick = {
                                c.audio.play(Sfx.Klik)
                                aktif = item
                            },
                        )
                    }
                }
                item {
                    Text(
                        t("Semua program berjalan offline di perangkat. Tidak ada koneksi internet."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            else -> {
                EditorMisi(
                    misi = m,
                    semuaMisi = misi,
                    petaBintang = petaBintangInt,
                    onKembali = { aktif = null },
                    onLanjut = { nomor -> aktif = misi.firstOrNull { it.nomor == nomor } },
                )
            }
        }
        if (m == null && panduan) {
            PanduanExpertSheet(
                semuaMisi = misi,
                misiAktif = null,
                bintang = petaBintangInt,
                onTutup = { panduan = false },
                onPilihMisi = { nomor ->
                    c.audio.play(Sfx.Klik)
                    aktif = misi.firstOrNull { it.nomor == nomor }
                    panduan = false
                },
                onSisip = null,
            )
        }
    }
}

/**
 * Gerbang Mode Sandbox untuk pemain baru.
 *
 * Layar ini bukan hukuman, tapi penjelasan: pemain baru perlu mengenal variabel, tipe data, dan
 * operator dari beberapa stage kuis sebelum menulis program sendiri. Pemain yang sudah bisa
 * Python tetap bisa membuka Sandbox lewat tombol kedua (satu kali konfirmasi).
 */
@Composable
private fun SandboxTerkunci(
    selesai: Int,
    onKeBelajar: () -> Unit,
    onBukaManual: () -> Unit,
) {
    val warna = LocalWarna.current
    var konfirmasi by remember { mutableStateOf(false) }
    val selesaiTampil = selesai.coerceAtMost(AksesSandbox.SYARAT_STAGE)
    val sisa = AksesSandbox.sisaStage(selesai)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Gambar(Art.node_terkunci, null, Modifier.size(56.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(
            t("Mode Sandbox masih terkunci"),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Text(
            t(
                "Selesaikan {} stage belajar dulu supaya kamu sudah mengenal variabel, tipe data, dan operator sebelum menulis program sendiri.",
                AksesSandbox.SYARAT_STAGE,
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
        Kartu(
            Modifier
                .fillMaxWidth()
                .padding(top = 18.dp),
            warna = warna.kartuLembut,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        t("Stage selesai"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "$selesaiTampil / ${AksesSandbox.SYARAT_STAGE}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
                BarProgres(
                    AksesSandbox.progres(selesai),
                    warna = MaterialTheme.colorScheme.tertiary,
                )
                Text(
                    if (sisa > 0) t("Kurang {} stage lagi.", sisa) else t("Syarat sudah terpenuhi."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        TombolUtama(t("Ke Mode Belajar"), onKeBelajar)
        Spacer(Modifier.height(8.dp))
        TombolSekunder(t("Saya sudah bisa Python"), { konfirmasi = true })
        Text(
            t("Membuka Sandbox lebih awal tetap bisa dilakukan kapan saja."),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 10.dp),
        )
    }

    if (konfirmasi) {
        AlertDialog(
            onDismissRequest = { konfirmasi = false },
            title = { Text(t("Buka Mode Sandbox?")) },
            text = {
                Text(
                    t(
                        "Mode Sandbox membebaskanmu menulis program Python sendiri. Pastikan kamu sudah paham variabel dan tipe data agar tidak bingung.",
                    ),
                )
            },
            confirmButton = {
                TextButton({
                    konfirmasi = false
                    onBukaManual()
                }) { Text(t("Ya, buka")) }
            },
            dismissButton = {
                TextButton({ konfirmasi = false }) { Text(t("Batal")) }
            },
        )
    }
}

@Composable
private fun EditorMisi(
    misi: MisiPeta,
    semuaMisi: List<MisiPeta>,
    petaBintang: Map<Int, Int>,
    onKembali: () -> Unit,
    onLanjut: (Int) -> Unit,
) {
    val c = LocalContainer.current
    val scope = rememberCoroutineScope()
    val engine = remember { SandboxEngine() }
    val warna = LocalWarna.current
    val aksen = aksenMisi(misi.nomor, warna.gelap)
    // Untuk teks di dalam lambda non-@Composable (onClick, scope.launch).
    val tr = LocalTeks.current
    val semuaIkan by produceState<List<IkanEntity>>(emptyList()) { value = c.game.semuaIkan() }
    val pengaturan by c.game.observeSettings().collectAsState(null)
    val petaIkan = semuaIkan.associateBy { it.nama.lowercase() }
    val transformasi = remember(pengaturan?.pewarnaan_sintaks, warna) {
        if (pengaturan?.pewarnaan_sintaks == 0) {
            VisualTransformation.None
        } else {
            VisualTransformation { teks ->
                TransformedText(warnaiKode(teks.text, warna), OffsetMapping.Identity)
            }
        }
    }

    var kode by remember(misi.nomor) {
        val awal = SandboxDraft.ambil(misi.nomor, misi.kodeAwal)
        mutableStateOf(TextFieldValue(awal, TextRange(awal.length)))
    }
    var hasil by remember(misi.nomor) { mutableStateOf<SandboxRun?>(null) }
    var tampilHasil by remember(misi.nomor, hasil) { mutableStateOf(hasil == null) }
    var berjalan by remember(misi.nomor) { mutableStateOf(false) }
    var pesanSimpan by remember(misi.nomor) { mutableStateOf<String?>(null) }
    var xpDidapat by remember(misi.nomor) { mutableIntStateOf(0) }
    var panduan by remember(misi.nomor) { mutableStateOf(false) }
    var panduanSintaks by remember(misi.nomor) { mutableStateOf(false) }
    var pesanKodeAwal by remember(misi.nomor) { mutableStateOf<String?>(null) }
    var infoMisi by remember(misi.nomor) { mutableStateOf(false) }
    var hasilSheet by remember(misi.nomor) { mutableStateOf(false) }
    // Tampilan papan penuh saat pemain mengetik; papan inline disembunyikan agar editor lega.
    var papanPenuh by remember(misi.nomor) { mutableStateOf(false) }
    // Membuka peta penuh menutup keyboard. Setelah dialog ditutup, fokus dan keyboard
    // dikembalikan supaya pemain tetap berada di mode mengetik tanpa mengetuk editor lagi.
    var memulihkanKetik by remember(misi.nomor) { mutableStateOf(false) }
    val fokus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val pengungkapPintasan = remember { BringIntoViewRequester() }

    LaunchedEffect(papanPenuh, memulihkanKetik) {
        if (papanPenuh || !memulihkanKetik) return@LaunchedEffect
        // Satu frame agar dialog benar-benar lepas dari jendela utama sebelum fokus diminta.
        withFrameNanos { }
        fokus.requestFocus()
        keyboard?.show()
        // Bila keyboard tidak muncul (mis. perangkat berkeyboard fisik), papan tetap dipulihkan
        // agar layar tidak tertahan pada baris peta.
        delay(700)
        memulihkanKetik = false
    }

    fun terapkanKode(nilai: TextFieldValue) {
        kode = nilai
        SandboxDraft.simpan(misi.nomor, nilai.text)
        hasil = null
        pesanSimpan = null
        xpDidapat = 0
    }

    fun sisip(potongan: String, kursorMundur: Int) {
        if (berjalan) return
        pesanKodeAwal = null
        val baru = EditorKode.sisipkan(
            teks = kode.text,
            mulai = kode.selection.start,
            akhir = kode.selection.end,
            potongan = potongan,
            kursorMundur = kursorMundur,
        )
        terapkanKode(TextFieldValue(baru.teks, TextRange(baru.kursor)))
        fokus.requestFocus()
        keyboard?.show()
        scope.launch {
            delay(350)
            pengungkapPintasan.bringIntoView()
        }
    }

    // Jangan tinggalkan editor saat program masih dijalankan/disimpan.
    BackHandler(enabled = berjalan) { }

    // Setelah dijalankan, papan langsung memutar ulang gerak kapal; lembar hasil dibuka
    // lewat tombol ringkasan di bawah papan agar animasi tidak tertutup.

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        // Keyboard dihitung eksplisit: saat terbuka, papan dipaksa jadi mini-map agar editor
        // tetap lega dan papan tidak hilang di balik keyboard.
        val ime = WindowInsets.ime.getBottom(density) > 0
        // Satu susunan proporsional untuk semua HP: lebar isi dibatasi, lalu dipusatkan.
        val lebarIsi = TataLetakResponsif.lebarKonten(maxWidth)
        val tata = remember(lebarIsi, maxHeight, ime) {
            TataLetakResponsif.sandbox(lebarIsi, maxHeight, ime)
        }
        val gulirEditor = rememberScrollState()

        val kepala: @Composable () -> Unit = {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        t("Misi {}", misi.nomor),
                        style = MaterialTheme.typography.labelMedium,
                        color = aksen,
                        maxLines = 1,
                    )
                    Text(
                        misi.judul,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                TextButton(
                    onClick = {
                        c.audio.play(Sfx.Klik)
                        keyboard?.hide()
                        infoMisi = true
                    },
                    enabled = !berjalan,
                    contentPadding = PaddingValues(horizontal = 8.dp),
                ) { Text(t("Info")) }
                Spacer(Modifier.width(4.dp))
                TombolSekunder(
                    teks = t("Daftar"),
                    onClick = onKembali,
                    modifier = Modifier.width(104.dp),
                    enabled = !berjalan,
                    contentPadding = PaddingValues(horizontal = 8.dp),
                )
            }
        }
        val papan: @Composable () -> Unit = {
            PapanMisi(
                misi = misi,
                hasil = hasil,
                petaIkan = petaIkan,
                memuat = semuaIkan.isEmpty(),
                haptikAktif = (pengaturan?.haptik ?: 1) != 0,
                aksen = aksen,
                onSelesaiAnimasi = { tampilHasil = true },
                batasTinggi = tata.tinggiPapan,
                ringkas = true,
            )
        }
        // Saat mengetik, papan diganti baris tipis berisi konteks misi + tombol peta.
        val barisPeta: @Composable () -> Unit = {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        t("Misi {}", misi.nomor),
                        style = MaterialTheme.typography.labelSmall,
                        color = aksen,
                        maxLines = 1,
                    )
                    Text(
                        misi.judul,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    Modifier
                        .clip(RoundedCornerShape(50))
                        .background(warna.kartu)
                        .border(1.dp, warna.garis, RoundedCornerShape(50))
                        .clickable {
                            c.audio.play(Sfx.Klik)
                            // Tandai dulu: setelah peta ditutup, keyboard harus kembali sehingga
                            // mode mengetik tidak berakhir hanya karena dialog merebut fokus.
                            memulihkanKetik = true
                            keyboard?.hide()
                            papanPenuh = true
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Gambar(
                        if (warna.gelap) Art.kompas_terang else Art.kompas,
                        t("Lihat studi kasus"),
                        Modifier.size(18.dp),
                    )
                    Text(t("Peta"), style = MaterialTheme.typography.labelMedium)
                }
            }
        }
        val ringkasan: @Composable () -> Unit = {
            val r = hasil
            if (r != null && tampilHasil) {
                RingkasanHasil(
                    hasil = r,
                    xpDidapat = xpDidapat,
                    onClick = {
                        c.audio.play(Sfx.Klik)
                        keyboard?.hide()
                        hasilSheet = true
                    },
                )
            }
        }
        val editor: @Composable (Modifier) -> Unit = { mod ->
            OutlinedTextField(
                value = kode,
                onValueChange = { baru ->
                    pesanKodeAwal = null
                    terapkanKode(autoIndent(kode, baru))
                },
                modifier = mod
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = tata.tinggiEditorMin)
                    .focusRequester(fokus)
                    .onFocusChanged { status ->
                        if (status.isFocused) {
                            scope.launch {
                                delay(350)
                                pengungkapPintasan.bringIntoView()
                            }
                        }
                    }
                    .onPreviewKeyEvent { event ->
                        if (berjalan || event.type != KeyEventType.KeyDown || event.key != Key.Tab) {
                            false
                        } else {
                            if (event.isShiftPressed) {
                                val kurang = EditorKode.kurangiIndentasi(kode.text, kode.selection.start)
                                terapkanKode(TextFieldValue(kurang.teks, TextRange(kurang.kursor)))
                            } else {
                                sisip("    ", 0)
                            }
                            true
                        }
                    },
                textStyle = TextStyle(
                    fontFamily = CodeFont,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                ),
                label = { Text("main.py") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.None),
                visualTransformation = transformasi,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = warna.kodeLatar,
                    unfocusedContainerColor = warna.kodeLatar,
                    focusedTextColor = warna.kodeTeks,
                    unfocusedTextColor = warna.kodeTeks,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = warna.garis,
                ),
            )
        }
        val pintasan: @Composable () -> Unit = {
            BarisPintasanKode(
                onSisip = { tombol ->
                    c.audio.play(Sfx.Klik)
                    sisip(tombol.potongan, tombol.kursorMundur)
                },
                enabled = !berjalan,
                modifier = Modifier.bringIntoViewRequester(pengungkapPintasan),
            )
        }
        val aksi: @Composable () -> Unit = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TombolUtama(
                    teks = t(if (berjalan) "Menjalankan..." else "Jalankan"),
                    onClick = {
                        if (berjalan || semuaIkan.isEmpty()) return@TombolUtama
                        // Tutup mode mengetik agar papan inline kembali dan animasi kapal terlihat.
                        keyboard?.hide()
                        papanPenuh = false
                        memulihkanKetik = false
                        berjalan = true
                        pesanSimpan = null
                        pesanKodeAwal = null
                        xpDidapat = 0
                        c.audio.play(Sfx.KlikUtama)
                        scope.launch {
                            try {
                                val run = withContext(Dispatchers.Default) { engine.jalankan(kode.text, misi) }
                                hasil = run
                                val status = when {
                                    !run.hasil.berhasil -> "error"
                                    run.evaluasi.sukses -> "sukses"
                                    else -> "gagal"
                                }
                                val tangkapan = run.dunia.tangkapan
                                    .groupingBy { it }
                                    .eachCount()
                                    .map { (nama, jumlah) ->
                                        val ikan = petaIkan[nama.lowercase()]
                                        TangkapanMasuk(
                                            nama = ikan?.nama ?: nama,
                                            bobot = FishRules.bobotAcak(ikan?.bobot_kg ?: 1.0),
                                            jumlah = jumlah,
                                        )
                                    }
                                try {
                                    val simpan = c.game.simpanHasilProgram(
                                        misiId = misi.dbId,
                                        kode = kode.text,
                                        output = run.hasil.keluaran.joinToString("\n"),
                                        error = run.hasil.pesanError,
                                        ticks = run.hasil.ticks,
                                        status = status,
                                        tangkapan = tangkapan,
                                    )
                                    if (simpan != null) {
                                        xpDidapat = simpan.hasil.xp + simpan.tangkapan.sumOf { it.xpDidapat }
                                    } else {
                                        pesanSimpan = tr("Program berjalan, tetapi hasil tidak dapat dibaca kembali dari penyimpanan.")
                                    }
                                } catch (e: Exception) {
                                    pesanSimpan = tr.format(
                                        "Program berjalan, tetapi hasil gagal disimpan: {}",
                                        e.message ?: "kesalahan penyimpanan",
                                    )
                                }
                                c.audio.play(if (status == "sukses") Sfx.Benar else Sfx.Salah)
                            } catch (e: Exception) {
                                pesanSimpan = tr.format(
                                    "Gagal menjalankan program: {}",
                                    e.message ?: "kesalahan tidak dikenal",
                                )
                                c.audio.play(Sfx.Salah)
                            } finally {
                                berjalan = false
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    enabled = semuaIkan.isNotEmpty() && !berjalan,
                )
                TombolSekunder(
                    teks = t("Kode Awal"),
                    onClick = {
                        val sudahAwal = kode.text == misi.kodeAwal
                        terapkanKode(TextFieldValue(misi.kodeAwal, TextRange(0)))
                        pesanKodeAwal = if (sudahAwal) {
                            tr("Kode memang sudah memakai contoh awal.")
                        } else {
                            tr("Kode awal dimuat.")
                        }
                    },
                    modifier = Modifier.width(110.dp),
                    enabled = !berjalan,
                    contentPadding = PaddingValues(horizontal = 8.dp),
                )
            }
            pesanKodeAwal?.let { pesan ->
                Text(
                    pesan,
                    style = MaterialTheme.typography.labelMedium,
                    color = warna.suksesTeks,
                )
            }
            pesanSimpan?.let { pesan ->
                Text(
                    pesan,
                    style = MaterialTheme.typography.bodySmall,
                    color = warna.bahayaTeks,
                )
            }
        }

        // Satu susunan untuk semua keadaan. Saat ruang pendek/keyboard terbuka, hanya bagian
        // editor yang bisa menggulir; papan tetap dipatok dan node editor tidak berpindah
        // cabang supaya fokus serta keyboard tidak hilang saat IME terbuka.
        Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                Modifier
                    .widthIn(max = TataLetakResponsif.LEBAR_KONTEN)
                    .fillMaxSize()
                    .padding(tata.pad),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!ime) kepala()
                if (tata.tampilPapan && !memulihkanKetik) {
                    papan()
                } else {
                    barisPeta()
                }
                Column(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .then(
                            if (tata.gulir) Modifier.verticalScroll(gulirEditor) else Modifier,
                        ),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (!ime) ringkasan()
                    editor(
                        if (tata.gulir) Modifier.fillMaxWidth() else Modifier.weight(1f),
                    )
                    pintasan()
                    aksi()
                }
            }
        }
    }

    // Tampilan penuh studi kasus: dibuka dari tombol Peta saat pemain mengetik.
    if (papanPenuh) {
        Dialog(
            onDismissRequest = { papanPenuh = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(warna.latarAtas, warna.latarBawah)))
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(16.dp),
            ) {
                Column(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                t("Studi Kasus"),
                                style = MaterialTheme.typography.labelMedium,
                                color = aksen,
                            )
                            Text(
                                t("Misi {} · {}", misi.nomor, misi.judul),
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        TombolSekunder(
                            teks = t("Tutup"),
                            onClick = {
                                c.audio.play(Sfx.Klik)
                                papanPenuh = false
                            },
                            modifier = Modifier.width(96.dp),
                        )
                    }
                    BoxWithConstraints(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    ) {
                        // Papan penuh memakai seluruh tinggi yang tersedia, bukan tinggi mini-map.
                        val tinggiPapanPenuh = maxHeight
                            .coerceAtMost(520.dp)
                            .coerceAtLeast(160.dp)
                        PapanMisi(
                            misi = misi,
                            hasil = hasil,
                            petaIkan = petaIkan,
                            memuat = semuaIkan.isEmpty(),
                            haptikAktif = (pengaturan?.haptik ?: 1) != 0,
                            aksen = aksen,
                            onSelesaiAnimasi = { tampilHasil = true },
                            batasTinggi = tinggiPapanPenuh,
                            ringkas = false,
                        )
                    }
                }
            }
        }
    }

    if (infoMisi) {
        InfoMisiSheet(
            misi = misi,
            onTutup = { infoMisi = false },
            onPanduan = {
                infoMisi = false
                keyboard?.hide()
                panduanSintaks = false
                panduan = true
            },
        )
    }

    val rSheet = hasil
    if (hasilSheet && rSheet != null) {
        HasilMisiSheet(
            misi = misi,
            hasil = rSheet,
            kode = kode.text,
            xpDidapat = xpDidapat,
            nomorBerikut = semuaMisi
                .filter { it.nomor > misi.nomor }
                .minByOrNull { it.nomor }
                ?.nomor,
            onTutup = { hasilSheet = false },
            onLanjut = { nomor ->
                hasilSheet = false
                onLanjut(nomor)
            },
            onKembali = {
                hasilSheet = false
                onKembali()
            },
            onPanduan = {
                hasilSheet = false
                keyboard?.hide()
                panduanSintaks = true
                panduan = true
            },
        )
    }

    if (panduan) {
        PanduanExpertSheet(
            semuaMisi = semuaMisi,
            misiAktif = misi.nomor,
            bintang = petaBintang,
            onTutup = { panduan = false },
            onPilihMisi = { nomor ->
                c.audio.play(Sfx.Klik)
                panduan = false
                onLanjut(nomor)
            },
            onSisip = { potongan, kursorMundur ->
                sisip(potongan, kursorMundur)
                panduan = false
            },
            bukaSintaks = panduanSintaks,
        )
    }
}

/**
 * Ringkasan singkat di bawah papan misi. Sengaja hanya satu kartu setinggi dua baris:
 * pemain melihat status dan statistik tanpa kehilangan ruang editor, lalu membuka
 * [HasilMisiSheet] untuk detail lengkap.
 */
@Composable
private fun RingkasanHasil(
    hasil: SandboxRun,
    xpDidapat: Int,
    onClick: () -> Unit,
) {
    val warna = LocalWarna.current
    Kartu(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        warna = when {
            !hasil.hasil.berhasil -> warna.bahayaLatar
            hasil.evaluasi.sukses -> warna.suksesLatar
            else -> warna.peringatanLatar
        },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    t(
                        when {
                            !hasil.hasil.berhasil -> "Kode error"
                            hasil.evaluasi.sukses -> "Misi berhasil!"
                            else -> "Target belum tercapai"
                        },
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    t(
                        "Tick {} · Tangkap {} · Sampah {}",
                        hasil.hasil.ticks,
                        hasil.hasil.tertangkap,
                        hasil.hasil.sampah,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            if (xpDidapat > 0) {
                Text(
                    "+$xpDidapat XP",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }
            Bintang(hasil.evaluasi.bintang, ukuran = 14)
            Text(
                t("Lihat hasil"),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

/**
 * Lembar info misi: judul, tujuan, dan petunjuk. Dibuka dari tombol Info supaya
 * deskripsi panjang tidak memakan tinggi editor.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InfoMisiSheet(
    misi: MisiPeta,
    onTutup: () -> Unit,
    onPanduan: () -> Unit,
) {
    val warna = LocalWarna.current
    ModalBottomSheet(
        onDismissRequest = onTutup,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        dragHandle = { BottomSheetDefaults.DragHandle(color = MaterialTheme.colorScheme.onSurfaceVariant) },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                t("Misi {} · {}", misi.nomor, misi.judul),
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                misi.deskripsi,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Kartu(Modifier.fillMaxWidth(), warna = warna.peringatanLatar) {
                Text(
                    t("Petunjuk"),
                    style = MaterialTheme.typography.labelLarge,
                    color = warna.peringatanTeks,
                )
                Spacer(Modifier.height(4.dp))
                Text(misi.hint, style = MaterialTheme.typography.bodySmall)
            }
            Text(
                t("Butuh referensi perintah dan sintaks? Buka panduan lengkap."),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TombolSekunder(
                    teks = t("Tutup"),
                    onClick = onTutup,
                    modifier = Modifier.weight(1f),
                )
                TombolUtama(
                    teks = t("Buka panduan lengkap"),
                    onClick = onPanduan,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/**
 * Lembar hasil lengkap: alasan, baris error, statistik, output, dan jejak gerak.
 * Dipisah dari papan agar animasi kapal selesai dulu sebelum detail ditampilkan.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HasilMisiSheet(
    misi: MisiPeta,
    hasil: SandboxRun,
    kode: String,
    xpDidapat: Int,
    nomorBerikut: Int?,
    onTutup: () -> Unit,
    onLanjut: (Int) -> Unit,
    onKembali: () -> Unit,
    onPanduan: () -> Unit,
) {
    val warna = LocalWarna.current
    val judul = when {
        !hasil.hasil.berhasil -> "Kode error"
        hasil.evaluasi.sukses -> "Misi berhasil!"
        else -> "Target belum tercapai"
    }
    ModalBottomSheet(
        onDismissRequest = onTutup,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        dragHandle = { BottomSheetDefaults.DragHandle(color = MaterialTheme.colorScheme.onSurfaceVariant) },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(t(judul), style = MaterialTheme.typography.titleLarge)
                    Text(
                        t("Misi {} · {}", misi.nomor, misi.judul),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(onClick = onTutup) { Text(t("Tutup")) }
            }

            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Text(
                        hasil.hasil.pesanError ?: hasil.evaluasi.alasan,
                        style = MaterialTheme.typography.bodyMedium,
                        color = when {
                            !hasil.hasil.berhasil -> warna.bahayaTeks
                            hasil.evaluasi.sukses -> warna.suksesTeks
                            else -> warna.peringatanTeks
                        },
                    )
                }
                // Editor tidak punya nomor baris, jadi baris bermasalah ditampilkan di sini.
                if (hasil.hasil.errorBaris > 0) {
                    item {
                        val potongan = EditorKode.barisKe(kode, hasil.hasil.errorBaris)
                        Text(
                            if (potongan != null) {
                                t("Baris {} · {}", hasil.hasil.errorBaris, potongan)
                            } else {
                                t("Baris {}", hasil.hasil.errorBaris)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = CodeFont,
                            color = warna.bahayaTeks,
                        )
                    }
                }
                item {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(t("Tick {}", hasil.hasil.ticks), style = MaterialTheme.typography.labelMedium)
                        Text(t("Tangkap {}", hasil.hasil.tertangkap), style = MaterialTheme.typography.labelMedium)
                        Text(t("Sampah {}", hasil.hasil.sampah), style = MaterialTheme.typography.labelMedium)
                        if (xpDidapat > 0) {
                            Text(
                                "+$xpDidapat XP",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                        Bintang(hasil.evaluasi.bintang, ukuran = 16)
                    }
                }
                if (!hasil.evaluasi.sukses) {
                    item {
                        TextButton(
                            onClick = onPanduan,
                            contentPadding = PaddingValues(),
                        ) { Text(t("Cari solusi di panduan")) }
                    }
                }
                if (hasil.hasil.keluaran.isNotEmpty()) {
                    item {
                        KodeBlok(hasil.hasil.keluaran.joinToString("\n"), judul = t("OUTPUT"))
                    }
                }
                if (hasil.hasil.trace.isNotEmpty()) {
                    item {
                        Text(t("Jejak gerak"), style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(4.dp))
                        JejakRingkas(hasil.hasil.trace)
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (nomorBerikut != null) {
                    TombolUtama(
                        teks = t("Misi Berikutnya"),
                        onClick = { onLanjut(nomorBerikut) },
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    TombolUtama(
                        teks = t("Kembali ke Daftar"),
                        onClick = onKembali,
                        modifier = Modifier.weight(1f),
                    )
                }
                TombolSekunder(
                    teks = t(if (nomorBerikut != null) "Daftar" else "Tutup"),
                    onClick = if (nomorBerikut != null) onKembali else onTutup,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

/**
 * Banner kepala layar Mode Expert.
 *
 * Sebelumnya kepala layar hanya dua baris teks di atas gradien datar. Diukur dari tangkapan
 * layar emulator, layar Expert jadi layar paling tidak berwarna di aplikasi: saturasi rata-rata
 * 0,059 dengan 82% piksel berwarna jatuh di satu sektor hue, dibanding 0,211 di layar kuis.
 * Banner ini memberi satu bidang bergambar (tiga warna aksen misi, dua pita ombak, kapal)
 * supaya layar punya tempat mata beristirahat yang bukan teks.
 */
@Composable
private fun KepalaExpert(jumlahMisi: Int, bintang: Int, modifier: Modifier = Modifier) {
    val warna = LocalWarna.current
    // Chip memakai aksen tema: di tema terang berupa warna pekat yang lolos kontras sebagai teks.
    val a1 = aksenMisi(1, warna.gelap)
    val a3 = aksenMisi(3, warna.gelap)
    // Banner butuh warna bidang, bukan warna teks. Di tema terang aksen pekat dicampur di atas
    // putih jadi keruh (hijau tua + ungu tua + emas tua = abu-abu), sedangkan aksen cerah palet
    // gelap di atas putih tetap bersih. Teks banner tetap tinta gelap sehingga kontras aman.
    val b1 = aksenMisi(1, true)
    val b3 = aksenMisi(3, true)
    val b6 = aksenMisi(6, true)
    // Hemat: ombak berhenti di fase tetap, jadi tidak ada yang terus-menerus menggambar.
    // Nilai fase dibaca di dalam Canvas (fase gambar), bukan di sini: kalau dibaca saat komposisi,
    // seluruh banner disusun ulang 60 kali per detik hanya untuk menggeser dua pita ombak.
    val faseOmbak = if (LocalEfekVisual.current.hemat) null else rememberFaseOmbakExpert()
    val bentuk = RoundedCornerShape(24.dp)
    // Tema terang perlu bidang yang benar-benar berwarna; tema gelap justru perlu lebih tipis,
    // karena latarnya sudah pekat dan teks terang di atasnya bisa turun kontras.
    val alfa = if (warna.gelap) 0.34f else 0.92f
    // Ujung kanan banner digeser ke arah koral: emas yang dicampur ungu/putih terbaca pucat,
    // sedangkan emas-koral memberi transisi jingga yang hangat.
    val ujung = if (warna.gelap) b6 else lerp(b6, warna.aksi, 0.45f)

    Box(
        modifier
            .fillMaxWidth()
            .height(176.dp)
            .then(
                if (warna.gelap) {
                    Modifier
                } else {
                    Modifier.shadow(
                        elevation = 6.dp,
                        shape = bentuk,
                        ambientColor = warna.bayangan,
                        spotColor = warna.bayangan,
                    )
                },
            )
            .clip(bentuk)
            // Dasar putih hanya untuk tema terang; tema gelap tetap gradien di atas latar kartu
            // seperti sebelumnya supaya tampilannya tidak berubah.
            .then(if (warna.gelap) Modifier else Modifier.background(warna.kartu))
            .background(
                Brush.linearGradient(
                    listOf(
                        b1.copy(alpha = alfa),
                        b3.copy(alpha = alfa * 0.85f),
                        ujung.copy(alpha = alfa * 0.72f),
                    ),
                ),
            )
            .border(1.dp, warna.garis, bentuk),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            repeat(2) { i ->
                val dasar = h * (0.60f + i * 0.15f)
                val amplitudo = h * 0.035f
                val geser = (faseOmbak?.value ?: 0f) * (if (i == 0) 1f else -0.7f) * w
                val path = Path()
                path.moveTo(0f, h)
                var x = 0f
                while (x <= w) {
                    val y = dasar + sin((x + geser) / w * 2f * PI.toFloat() + i) * amplitudo
                    path.lineTo(x, y)
                    x += w / 24f
                }
                path.lineTo(w, h)
                path.close()
                // Tema terang memakai kilau putih tipis, bukan lapisan aksen gelap: aksen gelap
                // yang ditumpuk dua kali membuat paruh bawah banner terlihat keruh/abu-abu.
                val isi = if (warna.gelap) {
                    (if (i == 0) a1 else a3).copy(alpha = if (i == 0) alfa * 0.40f else alfa * 0.26f)
                } else {
                    Color.White.copy(alpha = if (i == 0) 0.26f else 0.15f)
                }
                drawPath(path, isi)
            }
        }
        Row(
            Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    t("Mode Expert"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = warna.petaTeks,
                )
                Text(
                    t("Tulis Python, gerakkan kapal, tangkap ikan."),
                    style = MaterialTheme.typography.bodySmall,
                    color = warna.petaTeks,
                )
                Spacer(Modifier.height(2.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ChipAksen(t("{} misi", jumlahMisi), a1)
                    // Progres bintang dipakai sebagai alasan mengulang misi: 3 bintang pertama
                    // juga memberi bonus XP, jadi jumlah bintang adalah target yang terlihat.
                    ChipAksen(t("{} / {} bintang", bintang, jumlahMisi * 3), a3)
                }
            }
            Gambar(Art.kapal_peta, t("Kapal pemain"), Modifier.size(84.dp))
        }
    }
}

@Composable
private fun rememberFaseOmbakExpert(): State<Float> {
    val transisi = rememberInfiniteTransition(label = "ombakExpert")
    return transisi.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "faseOmbakExpert",
    )
}

@Composable
private fun ChipAksen(teks: String, aksen: Color) {
    val warna = LocalWarna.current
    Text(
        teks,
        Modifier
            .background(warna.kartu, RoundedCornerShape(50))
            .border(1.dp, aksen.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelSmall,
        color = aksen,
        fontWeight = FontWeight.Bold,
    )
}

/**
 * Kartu satu misi. Sisi kiri, cincin lencana, dan teks par memakai warna aksen misi itu sendiri,
 * sehingga misi bisa dibedakan dari warnanya tanpa membaca judul.
 *
 * Status juga terbaca dari bentuk: kartu yang belum pernah selesai bersudut bulat biasa, kartu
 * yang sudah selesai lebih kotak, dan kartu sempurna (3 bintang) memakai sudut asimetris dengan
 * garis tepi lebih tebal serta label "Sempurna". Jadi status tidak bergantung pada warna saja.
 */
@Composable
private fun KartuMisi(
    item: MisiPeta,
    bintang: Int,
    aksen: Color,
    onClick: () -> Unit,
) {
    val warna = LocalWarna.current
    val selesai = bintang > 0
    val sempurna = bintang >= 3
    val bentuk = when {
        sempurna -> RoundedCornerShape(topStart = 26.dp, topEnd = 6.dp, bottomEnd = 26.dp, bottomStart = 6.dp)
        selesai -> RoundedCornerShape(10.dp)
        else -> RoundedCornerShape(20.dp)
    }
    Kartu(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        // Kartu ikut diwarnai tipis dengan aksen misinya: sisi kiri saja terlalu sempit untuk
        // mengubah kesan layar, sedangkan tint seluas kartu membuat misi terlihat berbeda.
        warna = lerp(warna.kartu, aksen, if (warna.gelap) 0.12f else 0.08f),
        aksenSisi = aksen,
        bentuk = bentuk,
        warnaGaris = if (selesai) aksen.copy(alpha = 0.55f) else null,
        tebalGaris = if (sempurna) 2.dp else if (selesai) 1.5.dp else 1.dp,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier
                    .size(56.dp)
                    .background(aksen.copy(alpha = 0.20f), CircleShape)
                    .border(1.5.dp, aksen.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                val lencana = lencanaMisi(item.nomor)
                if (lencana != null) {
                    Gambar(lencana, t("Misi {}", item.nomor), Modifier.size(44.dp))
                } else {
                    // Misi lanjutan belum punya ilustrasi lencana; nomornya dipakai sebagai
                    // lencana supaya tidak semua misi baru tampil dengan gambar yang sama.
                    Text(
                        "${item.nomor}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = aksen,
                    )
                }
            }
            Column(Modifier.weight(1f)) {
                Text(item.judul, style = MaterialTheme.typography.titleMedium)
                Text(
                    item.deskripsi,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BintangPop(bintang, ukuran = 14)
                    if (item.par != null) {
                        Text(t("Par {} tick", item.par), style = MaterialTheme.typography.labelSmall, color = aksen)
                    }
                    if (sempurna) {
                        Text(
                            t("Sempurna"),
                            Modifier
                                .background(aksen.copy(alpha = 0.18f), RoundedCornerShape(50))
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = aksen,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Bintang yang memantul sekali saat misi pertama kali punya bintang. Tanpa ini bintang baru
 * muncul diam-diam dan pemain tidak sadar misinya sudah bernilai.
 */
@Composable
private fun BintangPop(jumlah: Int, ukuran: Int) {
    val kurangiGerak = LocalEfekVisual.current.hemat
    val skala = remember { Animatable(if (kurangiGerak || jumlah == 0) 1f else 0.5f) }
    LaunchedEffect(jumlah) {
        if (jumlah > 0 && !kurangiGerak) {
            skala.snapTo(0.5f)
            skala.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 520f))
        } else {
            skala.snapTo(1f)
        }
    }
    Box(
        Modifier.graphicsLayer {
            scaleX = skala.value
            scaleY = skala.value
        },
    ) {
        Bintang(jumlah, ukuran = ukuran)
    }
}

/** Kartu masuk satu per satu dari bawah; dilewati saat efek visual disetel Hemat. */
@Composable
private fun MunculBertahap(indeks: Int, isi: @Composable () -> Unit) {
    val kurangiGerak = LocalEfekVisual.current.hemat
    val progres = remember { Animatable(if (kurangiGerak) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!kurangiGerak) {
            delay(indeks.coerceAtMost(8) * 55L)
            progres.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
        }
    }
    Box(
        Modifier.graphicsLayer {
            alpha = progres.value
            translationY = (1f - progres.value) * 30f
        },
    ) { isi() }
}

/** Lencana bergambar untuk misi 1-6 dan mode bebas; misi lanjutan memakai nomor sebagai lencana. */
private fun lencanaMisi(nomor: Int): Int? = when (nomor) {
    1 -> Art.lencana_misi_1
    2 -> Art.lencana_misi_2
    3 -> Art.lencana_misi_3
    4 -> Art.lencana_misi_4
    5 -> Art.lencana_misi_5
    6 -> Art.lencana_misi_6
    11 -> Art.lencana_misi_bebas
    else -> null
}

@Composable
private fun JejakRingkas(trace: List<Langkah>) {
    val tampil = trace.takeLast(18)
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        tampil.forEach { l ->
            Text(
                t("baris {} · {}{} · tick {}", l.baris, l.aksi, l.pesan?.let { " · $it" } ?: "", l.tick),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontFamily = CodeFont,
            )
        }
    }
}
