package com.example.codefishing.frontend.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codefishing.core.LocalContainer
import com.example.codefishing.core.audio.Sfx
import com.example.codefishing.core.data.QuizData
import com.example.codefishing.core.data.SesiKuis
import com.example.codefishing.core.i18n.t
import com.example.codefishing.core.nav.AppNavigator
import com.example.codefishing.core.nav.Screen
import com.example.codefishing.frontend.components.gambarIkanKecil
import com.example.codefishing.frontend.components.BarProgres
import com.example.codefishing.frontend.components.FasePancing
import com.example.codefishing.core.art.Art
import com.example.codefishing.frontend.components.Gambar
import com.example.codefishing.frontend.components.Kartu
import com.example.codefishing.frontend.components.KodeBlok
import com.example.codefishing.frontend.components.MemancingScene
import com.example.codefishing.frontend.components.JenisAdegan
import com.example.codefishing.frontend.components.adeganStage
import com.example.codefishing.frontend.components.durasiLemparAdegan
import com.example.codefishing.frontend.components.gambarIkan
import com.example.codefishing.frontend.components.jenisAdeganStage
import com.example.codefishing.core.db.IkanEntity
import com.example.codefishing.frontend.components.Memuat
import com.example.codefishing.ui.theme.LocalWarna
import com.example.codefishing.frontend.components.TombolSekunder
import com.example.codefishing.frontend.components.TombolUtama
import com.example.codefishing.frontend.TataLetakResponsif
import com.example.codefishing.pemula.PilihanKuis
import com.example.codefishing.pemula.SoalKuis
import com.example.codefishing.pemula.minimalBenar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KuisScreen(nav: AppNavigator, padding: PaddingValues, stagePaksa: Int? = null) {
    val c = LocalContainer.current
    val warna = LocalWarna.current
    val stageId = stagePaksa ?: nav.current.stage.takeIf { it > 0 } ?: 1
    val data by produceState<QuizData?>(null, stageId) { value = c.game.quiz(stageId) }
    val umpanAwal by produceState<Int?>(null, stageId) { value = c.game.muatUmpan().sisa }
    val pengaturan by c.game.observeSettings().collectAsState(null)
    val haptik = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val d = data
    if (d == null) {
        Memuat(padding)
        return
    }

    LaunchedEffect(umpanAwal) {
        if (umpanAwal != null && umpanAwal!! <= 0) {
            nav.replace(Screen.UmpanHabis, stageId)
        }
    }

    // Sesi yang belum selesai dipulihkan agar pemain kembali tepat di soal terakhir.
    val sesiTersimpan = remember(d) {
        c.progress.sesiKuis?.takeIf { sesi ->
            sesi.stageId == d.stage.id &&
                sesi.indeks in 0 until sesi.soalIds.size &&
                sesi.soalIds.size == d.soal.size &&
                sesi.soalIds.toSet() == d.soal.map { it.id }.toSet()
        }
    }
    // Urutan soal mengikuti sesi (bisa hasil acak) supaya nomor soal tidak bergeser.
    val daftarSoal = remember(d, sesiTersimpan) {
        val sesi = sesiTersimpan
        if (sesi == null) d.soal
        else sesi.soalIds.mapNotNull { id -> d.soal.firstOrNull { it.id == id } }
    }

    var indeks by remember(d) { mutableIntStateOf(sesiTersimpan?.indeks ?: 0) }
    var benar by remember(d) { mutableIntStateOf(sesiTersimpan?.benar ?: 0) }
    var salah by remember(d) { mutableIntStateOf(sesiTersimpan?.salah ?: 0) }
    var combo by remember(d) { mutableIntStateOf(sesiTersimpan?.combo ?: 0) }
    var comboMaks by remember(d) { mutableIntStateOf(sesiTersimpan?.comboMaks ?: 0) }
    var xp by remember(d) { mutableIntStateOf(sesiTersimpan?.xp ?: 0) }
    var terpilih by remember(d) { mutableStateOf(sesiTersimpan?.terpilih?.takeIf { it >= 0 }) }
    var kandidat by remember(d) { mutableStateOf<Int?>(null) }
    var fase by remember(d) {
        mutableStateOf(
            when {
                sesiTersimpan == null || sesiTersimpan.terpilih < 0 -> FasePancing.Diam
                sesiTersimpan.jawabanBenar -> FasePancing.Dapat
                else -> FasePancing.Lepas
            },
        )
    }
    var jawabanBenar by remember(d) { mutableStateOf(sesiTersimpan?.jawabanBenar ?: false) }
    var menyimpan by remember(d) { mutableStateOf(false) }
    var menungguAksi by remember(d) { mutableStateOf(false) }
    var menyelesaikan by remember(d) { mutableStateOf(false) }

    /** Menyimpan stage terakhir + seluruh isi sesi agar bisa dilanjutkan nanti. */
    fun simpanSesi() {
        c.progress.kuisTerakhirStage = d.stage.id
        c.progress.sesiKuis = SesiKuis(
            stageId = d.stage.id,
            soalIds = daftarSoal.map { it.id },
            indeks = indeks,
            benar = benar,
            salah = salah,
            combo = combo,
            comboMaks = comboMaks,
            xp = xp,
            terpilih = terpilih ?: -1,
            jawabanBenar = jawabanBenar,
        )
    }

    // Sesi baru disimpan setelah umpan dipastikan tersedia, agar layar Umpan Habis
    // tidak menimpa sesi stage lain.
    LaunchedEffect(d.stage.id, umpanAwal) {
        val sisa = umpanAwal
        if (sisa != null && sisa > 0) {
            simpanSesi()
            // Posisi pemain ikut pindah ke stage yang sedang dimainkan, supaya peta dan tombol
            // "Lanjutkan" tidak menunjuk stage lama selama stage ini belum selesai.
            c.game.tandaiStageDibuka(d.stage.id)
        }
    }
    // Ikan target stage: tampil di adegan saat jawaban benar.
    val ikanTarget by produceState<IkanEntity?>(null, d.stage.ikan_target_id) {
        value = d.stage.ikan_target_id?.let { c.game.ikan(it) }
    }

    // Jangan biarkan Back sistem membatalkan penyimpanan jawaban/hasil ke Room.
    BackHandler(enabled = menyimpan || menyelesaikan) { }

    val soal = daftarSoal[indeks]
    val terkunci = terpilih != null
    val selesaiSoal = terkunci && !menungguAksi
    val jenisAdegan = jenisAdeganStage(d.stage.nomor, d.stage.tipe == "boss")

    // Suara aksi sesuai adegan: cipratan diputar tepat saat alat menyentuh air (bukan saat
    // aksi baru mulai), dan hanya untuk aksi di permukaan air.
    LaunchedEffect(fase) {
        if (fase == FasePancing.Lempar) {
            val saatMenyentuhAir = when (jenisAdegan) {
                JenisAdegan.Selam, JenisAdegan.Bubu -> -1f
                JenisAdegan.Kapal, JenisAdegan.Dermaga -> 0.66f
                JenisAdegan.PerahuCadik -> 0.58f
                JenisAdegan.Badai -> 0.50f
                JenisAdegan.LubangEs -> 0.60f
            }
            if (saatMenyentuhAir >= 0f) {
                delay((durasiLemparAdegan(jenisAdegan) * saatMenyentuhAir).toLong())
                c.audio.play(Sfx.Cipratan)
            }
        }
    }

    /**
     * Mengunci jawaban SETELAH dikonfirmasi pemain. Hanya di sini skor, combo, XP,
     * umpan, dan riwayat Room berubah — menekan opsi saja tidak menyentuh apa pun.
     */
    fun kunciJawaban(pilihan: PilihanKuis, posisi: Int) {
        if (menyimpan || terpilih != null) return
        terpilih = posisi
        jawabanBenar = pilihan.benar
        menyimpan = true
        menungguAksi = true
        // Animasi aksi baru dimulai setelah jawaban benar-benar dikunci.
        fase = FasePancing.Lempar
        if (pengaturan?.haptik != 0) {
            haptik.performHapticFeedback(
                if (pilihan.benar) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove,
            )
        }
        val faseHasil = if (pilihan.benar) FasePancing.Dapat else FasePancing.Lepas
        if (pilihan.benar) {
            benar++
            combo++
            comboMaks = maxOf(comboMaks, combo)
            xp += soal.poin
            scope.launch {
                c.game.catatJawaban(soal.id, pilihan.id, true, combo, soal.poin)
                menyimpan = false
                delay(durasiLemparAdegan(jenisAdegan).toLong())
                c.audio.play(Sfx.Benar)
                fase = faseHasil
                menungguAksi = false
            }
        } else {
            salah++
            combo = 0
            scope.launch {
                c.game.catatJawaban(soal.id, pilihan.id, false, 0, soal.poin)
                menyimpan = false
                delay(durasiLemparAdegan(jenisAdegan).toLong())
                c.audio.play(Sfx.Salah)
                fase = faseHasil
                menungguAksi = false
            }
        }
        // Simpan jawaban terkunci + skor berjalan agar sesi bisa dilanjutkan.
        simpanSesi()
    }

    /** Membatalkan pilihan yang belum dikunci: umpan dan progres tetap utuh. */
    fun batalPilih() {
        kandidat = null
        fase = FasePancing.Diam
    }

    fun selesaikan() {
        if (menyelesaikan) return
        menyelesaikan = true
        scope.launch {
            val hasil = c.game.selesaikanStage(
                stageId = d.stage.id,
                benar = benar,
                total = daftarSoal.size,
                comboMaks = comboMaks,
                sempurna = salah == 0,
            )
            if (hasil != null) {
                // Sesi selesai: kunjungan berikutnya memulai kuis baru (dan diacak bila mengulang).
                c.progress.sesiKuis = null
                c.audio.play(if (hasil.lulus) Sfx.Benar else Sfx.Salah)
                nav.replace(Screen.HasilStage, d.stage.id)
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .padding(padding)
            .background(Brush.verticalGradient(listOf(warna.latarAtas, warna.latarBawah))),
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val tata = remember(maxWidth, maxHeight) {
                TataLetakResponsif.kuis(maxWidth, maxHeight)
            }

            // Adegan dan kepala layar berada di luar area gulir. Hanya panel soal yang
            // menggulir, jadi pemancingan selalu terlihat di ukuran layar mana pun.
            val kepala: @Composable () -> Unit = {
                KepalaKuis(
                    nama = d.stage.nama,
                    info = t(
                        "Soal {} dari {} · {}",
                        indeks + 1,
                        daftarSoal.size,
                        d.stage.tipe.uppercase(),
                    ),
                    xp = xp,
                    benar = benar,
                    salah = salah,
                    combo = combo,
                    ringkas = tata.ringkas,
                )
            }
            val adegan: @Composable () -> Unit = {
                Box(Modifier.fillMaxWidth()) {
                    MemancingScene(
                        fase = fase,
                        varianBoss = d.stage.tipe == "boss",
                        modifier = Modifier.fillMaxWidth(),
                        adegan = adeganStage(d.stage.nomor, d.stage.tipe == "boss"),
                        ikan = gambarIkanKecil(ikanTarget?.gambar ?: "ikan_teri"),
                        poin = soal.poin,
                        combo = combo,
                        nomorStage = d.stage.nomor,
                        berhasil = jawabanBenar,
                        tier = ikanTarget?.tier ?: "biasa",
                        tinggi = tata.tinggiAdegan,
                    )
                    if (d.stage.tipe == "boss") {
                        BadgeBoss(
                            jumlahSoal = daftarSoal.size,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(8.dp),
                        )
                    }
                }
            }
            val panel: @Composable (Modifier) -> Unit = { mod ->
                PanelJawaban(
                    soal = soal,
                    terpilih = terpilih,
                    kandidat = kandidat,
                    jawabanBenar = jawabanBenar,
                    selesaiSoal = selesaiSoal,
                    kolomOpsi = tata.kolomOpsi,
                    ringkas = tata.ringkas,
                    modifier = mod,
                    onPilih = { i ->
                        c.audio.play(Sfx.Klik)
                        if (pengaturan?.haptik != 0) {
                            haptik.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                        kandidat = i
                    },
                )
            }
            val aksi: @Composable () -> Unit = {
                AksiKuis(
                    terkunci = terkunci,
                    menyimpan = menyimpan,
                    menungguAksi = menungguAksi,
                    terakhir = indeks == daftarSoal.size - 1,
                    onLanjut = {
                        c.audio.play(Sfx.Klik)
                        if (indeks == daftarSoal.size - 1) {
                            selesaikan()
                        } else {
                            indeks++
                            terpilih = null
                            jawabanBenar = false
                            kandidat = null
                            fase = FasePancing.Diam
                            simpanSesi()
                        }
                    },
                )
            }

            if (tata.duaKolom) {
                Row(
                    Modifier
                        .fillMaxSize()
                        .padding(tata.pad),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        kepala()
                        BarProgres((indeks + 1f) / daftarSoal.size)
                        adegan()
                    }
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        panel(Modifier.weight(1f).fillMaxWidth())
                        aksi()
                    }
                }
            } else {
                Column(
                    Modifier
                        .fillMaxSize()
                        .padding(tata.pad),
                    verticalArrangement = Arrangement.spacedBy(if (tata.ringkas) 6.dp else 10.dp),
                ) {
                    kepala()
                    BarProgres((indeks + 1f) / daftarSoal.size)
                    adegan()
                    panel(Modifier.weight(1f).fillMaxWidth())
                    aksi()
                }
            }
        }
    }

    // Lembar konfirmasi: jawaban belum tersubmit sampai pemain menekan tombol kunci.
    val pilihanKandidat = kandidat
    if (pilihanKandidat != null) {
        val opsi = soal.pilihan[pilihanKandidat]
        ModalBottomSheet(
            onDismissRequest = { batalPilih() },
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            dragHandle = { BottomSheetDefaults.DragHandle(color = MaterialTheme.colorScheme.onSurfaceVariant) },
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(t("Kunci jawaban ini?"), style = MaterialTheme.typography.titleLarge)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(warna.kartuLembut, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        Modifier
                            .size(32.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            ('A' + pilihanKandidat).toString(),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                    Text(opsi.teks, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                }
                Text(
                    t("Jawaban yang sudah dikunci tidak dapat diubah. Umpan hanya berkurang 1 jika stage selesai dengan minimal 3 jawaban salah."),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TombolUtama(t("Ya, kunci jawaban"), onClick = {
                    c.audio.play(Sfx.Klik)
                    kandidat = null
                    kunciJawaban(opsi, pilihanKandidat)
                })
                TombolSekunder(t("Periksa lagi"), onClick = {
                    c.audio.play(Sfx.Klik)
                    batalPilih()
                })
            }
        }
    }
}

/** Kepala kuis: judul stage, nomor soal, XP, dan statistik ringkas. */
@Composable
private fun KepalaKuis(
    nama: String,
    info: String,
    xp: Int,
    benar: Int,
    salah: Int,
    combo: Int,
    ringkas: Boolean,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                nama,
                style = if (ringkas) {
                    MaterialTheme.typography.titleMedium
                } else {
                    MaterialTheme.typography.titleLarge
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                info,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!ringkas) {
                Text(
                    t("Benar {} · Salah {} · Combo {}", benar, salah, combo),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Text(
            "$xp XP",
            color = MaterialTheme.colorScheme.tertiary,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

/** Lencana boss kecil di atas adegan, menggantikan kartu penjelasan setinggi ±90dp. */
@Composable
private fun BadgeBoss(jumlahSoal: Int, modifier: Modifier = Modifier) {
    val warna = LocalWarna.current
    Row(
        modifier
            .background(warna.bahayaLatar.copy(alpha = 0.94f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Gambar(Art.ikan_boss_gabus, t("Boss Gabus"), Modifier.size(22.dp))
        Text(
            t(
                "Ujian Boss · minimal {} dari {} benar",
                minimalBenar(jumlahSoal, 80),
                jumlahSoal,
            ),
            style = MaterialTheme.typography.labelSmall,
            color = warna.bahayaTeks,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Panel soal yang boleh menggulir. Adegan tidak ada di sini supaya tidak pernah ikut ter-scroll.
 * Saat jawaban dikunci, panel otomatis menggulir ke pembahasan di bagian bawah.
 */
@Composable
private fun PanelJawaban(
    soal: SoalKuis,
    terpilih: Int?,
    kandidat: Int?,
    jawabanBenar: Boolean,
    selesaiSoal: Boolean,
    kolomOpsi: Int,
    ringkas: Boolean,
    onPilih: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val warna = LocalWarna.current
    val terkunci = terpilih != null
    val scroll = rememberScrollState()

    LaunchedEffect(soal.id) { scroll.scrollTo(0) }
    LaunchedEffect(selesaiSoal) {
        if (selesaiSoal) {
            // Tunggu satu frame agar tinggi panel sudah memperhitungkan kartu pembahasan.
            withFrameNanos { }
            scroll.animateScrollTo(scroll.maxValue)
        }
    }

    Column(
        modifier.verticalScroll(scroll),
        verticalArrangement = Arrangement.spacedBy(if (ringkas) 6.dp else 10.dp),
    ) {
        KartuSoal(soal.teks, ringkas)
        if (soal.kode.isNotBlank()) {
            KodeBlok(soal.kode, judul = t("KODE · PYTHON"), ringkas = ringkas)
        }
        GridPilihan(
            pilihan = soal.pilihan,
            terpilih = terpilih,
            kandidat = kandidat,
            terkunci = terkunci,
            kolom = kolomOpsi,
            ringkas = ringkas,
            onPilih = onPilih,
        )
        if (selesaiSoal) {
            Kartu(
                Modifier.fillMaxWidth(),
                warna = if (jawabanBenar) warna.suksesLatar else warna.bahayaLatar,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        if (jawabanBenar) t("Tepat!") else t("Belum tepat"),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (jawabanBenar) warna.suksesTeks else warna.bahayaTeks,
                    )
                    Text(soal.pembahasan, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

/**
 * Pilihan jawaban dalam grid dua kolom. Empat baris penuh dulu memakan ±100dp lebih banyak,
 * yang membuat adegan terdorong keluar layar di HP pendek.
 */
@Composable
private fun GridPilihan(
    pilihan: List<PilihanKuis>,
    terpilih: Int?,
    kandidat: Int?,
    terkunci: Boolean,
    kolom: Int,
    ringkas: Boolean,
    onPilih: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        pilihan.chunked(kolom).forEachIndexed { baris, isi ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                isi.forEachIndexed { kolomKe, p ->
                    val i = baris * kolom + kolomKe
                    OpsiJawaban(
                        huruf = ('A' + i).toString(),
                        teks = p.teks,
                        dipilih = terpilih == i,
                        kandidatIni = kandidat == i,
                        benarIni = p.benar,
                        terkunci = terkunci,
                        bisaPilih = !terkunci && kandidat == null,
                        ringkas = ringkas,
                        onClick = { onPilih(i) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(kolom - isi.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun OpsiJawaban(
    huruf: String,
    teks: String,
    dipilih: Boolean,
    kandidatIni: Boolean,
    benarIni: Boolean,
    terkunci: Boolean,
    bisaPilih: Boolean,
    ringkas: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val warna = LocalWarna.current
    val warnaOpsi = when {
        !terkunci && kandidatIni -> warna.kartuTinggi
        !terkunci -> warna.kartu
        benarIni -> warna.suksesLatar
        dipilih -> warna.bahayaLatar
        else -> warna.kartu
    }
    val border = when {
        !terkunci && kandidatIni -> MaterialTheme.colorScheme.primary
        !terkunci -> warna.garis
        benarIni -> warna.suksesTeks
        dipilih -> warna.bahayaTeks
        else -> warna.garis
    }
    Row(
        modifier
            .fillMaxHeight()
            .background(warnaOpsi, RoundedCornerShape(14.dp))
            .border(1.dp, border, RoundedCornerShape(14.dp))
            .clickable(enabled = bisaPilih, onClick = onClick)
            .padding(if (ringkas) 10.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (ringkas) 8.dp else 12.dp),
    ) {
        Box(
            Modifier
                .size(if (ringkas) 26.dp else 32.dp)
                .background(warna.garis, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                huruf,
                fontWeight = FontWeight.Bold,
                style = if (ringkas) {
                    MaterialTheme.typography.labelMedium
                } else {
                    MaterialTheme.typography.bodyMedium
                },
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            teks,
            style = if (ringkas) {
                MaterialTheme.typography.bodyMedium
            } else {
                MaterialTheme.typography.bodyLarge
            },
            modifier = Modifier.weight(1f),
        )
        if (terkunci && benarIni) {
            Gambar(Art.ikon_berhasil, t("Jawaban benar"), Modifier.size(if (ringkas) 20.dp else 26.dp))
        }
        if (terkunci && dipilih && !benarIni) {
            Gambar(Art.ikon_error, t("Jawaban salah"), Modifier.size(if (ringkas) 20.dp else 26.dp))
        }
    }
}

/** Tombol aksi yang selalu terlihat di bawah panel soal. */
@Composable
private fun AksiKuis(
    terkunci: Boolean,
    menyimpan: Boolean,
    menungguAksi: Boolean,
    terakhir: Boolean,
    onLanjut: () -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        if (terkunci) {
            val sibuk = menyimpan || menungguAksi
            TombolUtama(
                teks = when {
                    sibuk -> t("Menyimpan jawaban...")
                    terakhir -> t("Lihat Hasil")
                    else -> t("Soal Berikutnya")
                },
                enabled = !sibuk,
                onClick = onLanjut,
            )
        } else {
            Text(
                t("Ketuk jawaban, lalu konfirmasi untuk menguncinya."),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Instruksi soal sebagai kartu tersendiri, dengan pita aksen dan label "SOAL".
 *
 * Tujuannya memisahkan instruksi dari blok kode di bawahnya: keduanya dulu berada dalam satu
 * kartu sehingga pemain sulit tahu mana yang harus dibaca sebagai pertanyaan.
 */
@Composable
private fun KartuSoal(teks: String, ringkas: Boolean = false) {
    val warna = LocalWarna.current
    val bentuk = RoundedCornerShape(20.dp)
    val aksen = MaterialTheme.colorScheme.primary
    Row(
        Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(warna.kartu, bentuk)
            .border(1.dp, warna.garis, bentuk)
            .clip(bentuk),
    ) {
        // Pita kiri berwarna aksen: penanda visual "ini instruksi", bukan kode.
        Box(Modifier.width(5.dp).fillMaxHeight().background(aksen))
        Column(
            Modifier.weight(1f).padding(if (ringkas) 12.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(if (ringkas) 6.dp else 10.dp),
        ) {
            Row(
                Modifier
                    .background(aksen.copy(alpha = 0.14f), RoundedCornerShape(50))
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(Modifier.size(6.dp).background(aksen, CircleShape))
                Text(
                    t("SOAL"),
                    color = aksen,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                )
            }
            Text(
                teks,
                style = if (ringkas) {
                    MaterialTheme.typography.bodyMedium
                } else {
                    MaterialTheme.typography.bodyLarge
                },
                fontWeight = FontWeight.Medium,
                lineHeight = if (ringkas) 22.sp else 26.sp,
            )
        }
    }
}
