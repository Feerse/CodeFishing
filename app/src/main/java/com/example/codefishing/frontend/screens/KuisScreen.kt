package com.example.codefishing.frontend.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codefishing.core.LocalContainer
import com.example.codefishing.core.TagUji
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
import com.example.codefishing.frontend.components.durasiFaseAdegan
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
import com.example.codefishing.pemula.minimalBenar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KuisScreen(nav: AppNavigator, padding: PaddingValues, stagePaksa: Int? = null) {
    val c = LocalContainer.current
    val warna = LocalWarna.current
    val stageId = stagePaksa ?: nav.current.stage.takeIf { it > 0 } ?: 1
    var sesiBaru by remember { mutableIntStateOf(0) }
    val data by produceState<QuizData?>(null, stageId, sesiBaru) { value = c.game.quiz(stageId) }
    val umpanAwal by produceState<Int?>(null, stageId, sesiBaru) { value = c.game.muatUmpan().sisaSetengah }
    val pengaturan by c.game.observeSettings().collectAsState(null)
    val haptik = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val d = data
    if (d == null) {
        Memuat(padding)
        return
    }

    LaunchedEffect(umpanAwal) {
        // Hanya layar kuis yang masih aktif yang boleh dialihkan. Saat kuis sedang keluar
        // (transisi ke Peta/Materi), nav.current sudah menunjuk layar lain dan stageId sempat
        // jatuh ke 1, jadi tanpa penjagaan ini overlay Kail Habis bisa membuka Umpan Habis stage 1.
        if (umpanAwal != null && umpanAwal!! <= 0 && nav.current.screen == Screen.Kuis) {
            nav.replace(Screen.UmpanHabis, stageId)
        }
    }

    // Sesi yang belum selesai dipulihkan agar pemain kembali tepat di soal terakhir.
    val sesiTersimpan = remember(d, sesiBaru) {
        c.progress.sesiKuis?.takeIf { sesi ->
            sesi.stageId == d.stage.id &&
                sesi.indeks in 0 until sesi.soalIds.size &&
                sesi.soalIds.size == d.soal.size &&
                sesi.soalIds.toSet() == d.soal.map { it.id }.toSet()
        }
    }
    // Urutan soal mengikuti sesi (bisa hasil acak) supaya nomor soal tidak bergeser.
    // Opsi juga diacak per sesi, lalu urutannya dipulihkan dari SesiKuis.pilihanIds.
    val urutanSoalIds = remember(d, sesiTersimpan, sesiBaru) {
        sesiTersimpan?.soalIds ?: d.soal.map { it.id }
    }
    val daftarSoal = remember(d, sesiTersimpan, sesiBaru) {
        val acakOpsi = sesiTersimpan == null
        urutanSoalIds.mapNotNull { id ->
            val soal = d.soal.firstOrNull { it.id == id } ?: return@mapNotNull null
            val tersimpan = if (sesiTersimpan != null) {
                val posisi = urutanSoalIds.indexOf(id)
                sesiTersimpan.pilihanIds.getOrNull(posisi)
            } else {
                null
            }
            val urutan = tersimpan?.takeIf { ids ->
                ids.size == soal.pilihan.size &&
                    ids.toSet() == soal.pilihan.map { it.id }.toSet()
            }
            val pilihan = when {
                urutan != null -> {
                    val peta = soal.pilihan.associateBy { it.id }
                    urutan.mapNotNull { peta[it] }
                }
                acakOpsi -> soal.pilihan.shuffled()
                else -> soal.pilihan
            }
            soal.copy(pilihan = pilihan)
        }
    }
    val pilihanIds = remember(daftarSoal) {
        daftarSoal.map { soal -> soal.pilihan.map { it.id } }
    }

    var indeks by remember(d, sesiBaru) { mutableIntStateOf(sesiTersimpan?.indeks ?: 0) }
    var benar by remember(d, sesiBaru) { mutableIntStateOf(sesiTersimpan?.benar ?: 0) }
    var salah by remember(d, sesiBaru) { mutableIntStateOf(sesiTersimpan?.salah ?: 0) }
    var combo by remember(d, sesiBaru) { mutableIntStateOf(sesiTersimpan?.combo ?: 0) }
    var comboMaks by remember(d, sesiBaru) { mutableIntStateOf(sesiTersimpan?.comboMaks ?: 0) }
    var xp by remember(d, sesiBaru) { mutableIntStateOf(sesiTersimpan?.xp ?: 0) }
    var terpilih by remember(d, sesiBaru) { mutableStateOf(sesiTersimpan?.terpilih?.takeIf { it >= 0 }) }
    var kandidat by remember(d, sesiBaru) { mutableStateOf<Int?>(null) }
    var fase by remember(d, sesiBaru) {
        mutableStateOf(
            when {
                sesiTersimpan == null || sesiTersimpan.terpilih < 0 -> FasePancing.Diam
                sesiTersimpan.jawabanBenar -> FasePancing.Dapat
                else -> FasePancing.Lepas
            },
        )
    }
    var jawabanBenar by remember(d, sesiBaru) { mutableStateOf(sesiTersimpan?.jawabanBenar ?: false) }
    var menyimpan by remember(d, sesiBaru) { mutableStateOf(false) }
    var menungguAksi by remember(d, sesiBaru) { mutableStateOf(false) }
    var menyelesaikan by remember(d, sesiBaru) { mutableStateOf(false) }
    var kailHabis by remember(d, sesiBaru) { mutableStateOf(false) }
    var tampilKailHabis by remember(d, sesiBaru) { mutableStateOf(false) }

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
            pilihanIds = pilihanIds,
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
    BackHandler(enabled = menyimpan || menyelesaikan || tampilKailHabis) { }

    val soal = daftarSoal[indeks]
    val terkunci = terpilih != null
    val selesaiSoal = terkunci && !menungguAksi
    val jenisAdegan = jenisAdeganStage(d.stage.nomor, d.stage.tipe == "boss")

    // Halaman kuis menggulir sebagai satu kesatuan, seperti layout awal. Adegan ditonton dulu
    // sampai ikan tertangkap atau kail putus; baru setelah animasi itu selesai halaman bergeser
    // ke pembahasan. Menggulir terlalu cepat membuat hasil pancingan tidak sempat terlihat.
    val gulirHalaman = rememberScrollState()
    val pengungkapAdegan = remember { BringIntoViewRequester() }
    var adeganSelesai by remember(d, sesiBaru) { mutableStateOf(false) }
    var tampilBadgeBoss by remember(d.stage.id) {
        mutableStateOf(d.stage.tipe == "boss")
    }
    LaunchedEffect(soal.id) {
        adeganSelesai = false
        gulirHalaman.scrollTo(0)
    }
    // Jawaban dikunci: naikkan adegan dulu supaya lemparan, tarikan ikan, atau kail yang putus
    // terlihat utuh. Gulir ke pembahasan baru dilakukan setelah animasi itu selesai.
    LaunchedEffect(fase) {
        when (fase) {
            FasePancing.Lempar -> pengungkapAdegan.bringIntoView()
            FasePancing.Dapat, FasePancing.Lepas -> {
                delay(durasiFaseAdegan(fase, jenisAdegan).toLong())
                adeganSelesai = true
            }
            FasePancing.Diam -> Unit
        }
    }
    LaunchedEffect(adeganSelesai, selesaiSoal) {
        if (adeganSelesai && selesaiSoal) {
            // Dua frame: satu untuk kartu pembahasan masuk komposisi, satu untuk tingginya stabil.
            withFrameNanos { }
            withFrameNanos { }
            gulirHalaman.animateScrollTo(gulirHalaman.maxValue)
        }
    }
    // Peringatan boss hanya singkat; setelah itu adegan bebas dari tumpukan lencana.
    LaunchedEffect(d.stage.id) {
        if (d.stage.tipe == "boss") {
            delay(2200)
            tampilBadgeBoss = false
        }
    }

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

    /** Kail habis: catat percobaan gagal, hapus sesi, lalu tampilkan overlay. */
    fun gagalkan() {
        if (menyelesaikan) return
        menyelesaikan = true
        scope.launch {
            c.game.gagalkanStage(
                stageId = d.stage.id,
                benar = benar,
                total = daftarSoal.size,
                comboMaks = comboMaks,
            )
            c.progress.sesiKuis = null
            tampilKailHabis = true
            menyelesaikan = false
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
                val sisa = c.game.pakaiSetengahUmpan().sisaSetengah
                if (sisa <= 0) kailHabis = true
                menyimpan = false
                delay(durasiLemparAdegan(jenisAdegan).toLong())
                c.audio.play(Sfx.Salah)
                fase = faseHasil
                if (kailHabis) {
                    // Pembahasan tetap sempat terlihat, baru stage dinyatakan gagal.
                    menungguAksi = false
                    delay(1800)
                    gagalkan()
                } else {
                    menungguAksi = false
                }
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
                umpanTerpakaiSetengah = salah,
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
            .testTag(TagUji.LAYAR_KUIS)
            .background(Brush.verticalGradient(listOf(warna.latarAtas, warna.latarBawah))),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            // Kuis memakai satu kolom yang menggulir seperti layout awal: adegan, soal, empat
            // pilihan bertumpuk, lalu pembahasan. Setelah jawaban dikunci halaman bergeser
            // otomatis ke pembahasan.
            Column(
                Modifier
                    .widthIn(max = TataLetakResponsif.LEBAR_KONTEN)
                    .fillMaxSize()
                    .verticalScroll(gulirHalaman)
                    .padding(TataLetakResponsif.PAD),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                KepalaKuis(
                    nama = d.stage.nama,
                    nomor = indeks + 1,
                    total = daftarSoal.size,
                    xp = xp,
                )
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    BarProgres(
                        (indeks + 1f) / daftarSoal.size,
                        Modifier.weight(1f),
                    )
                    Text(
                        "${indeks + 1}/${daftarSoal.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Box(
                    Modifier
                        .fillMaxWidth()
                        .bringIntoViewRequester(pengungkapAdegan),
                ) {
                    MemancingScene(
                        fase = fase,
                        varianBoss = d.stage.tipe == "boss",
                        modifier = Modifier.fillMaxWidth(),
                        adegan = adeganStage(d.stage.nomor, d.stage.tipe == "boss", pagi = !warna.gelap),
                        ikan = gambarIkanKecil(ikanTarget?.gambar ?: "ikan_teri"),
                        poin = soal.poin,
                        combo = combo,
                        nomorStage = d.stage.nomor,
                        berhasil = jawabanBenar,
                        tier = ikanTarget?.tier ?: "biasa",
                    )
                    if (d.stage.tipe == "boss") {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = tampilBadgeBoss,
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 8.dp),
                            enter = fadeIn(tween(200)),
                            exit = fadeOut(tween(350)),
                        ) {
                            BadgeBoss(jumlahSoal = daftarSoal.size)
                        }
                    }
                }

                KartuSoal(soal.teks)
                if (soal.kode.isNotBlank()) {
                    KodeBlok(soal.kode, judul = t("KODE · PYTHON"))
                }

                soal.pilihan.forEachIndexed { i, p ->
                    OpsiJawaban(
                        huruf = ('A' + i).toString(),
                        teks = p.teks,
                        penjelasan = p.penjelasan,
                        dipilih = terpilih == i,
                        kandidatIni = kandidat == i,
                        benarIni = p.benar,
                        terkunci = terkunci,
                        bisaPilih = !terkunci && kandidat == null,
                        onClick = {
                            c.audio.play(Sfx.Klik)
                            if (pengaturan?.haptik != 0) {
                                haptik.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            kandidat = i
                        },
                    )
                }

                if (selesaiSoal) {
                    KartuPembahasan(jawabanBenar, soal.pembahasan)
                }

                AksiKuis(
                    terkunci = terkunci,
                    menyimpan = menyimpan,
                    menungguAksi = menungguAksi,
                    kailHabis = kailHabis,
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
                    t("Jawaban yang sudah dikunci tidak dapat diubah. Setiap jawaban salah memotong ½ kail; kail habis berarti stage gagal dan diulang dari soal pertama."),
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

    if (tampilKailHabis) {
        KailHabisOverlay(
            namaStage = d.stage.nama,
            benar = benar,
            total = daftarSoal.size,
            onCobaLagi = {
                c.progress.sesiKuis = null
                tampilKailHabis = false
                kailHabis = false
                menyelesaikan = false
                sesiBaru++
            },
            onKembali = {
                c.progress.sesiKuis = null
                nav.resetTo(Screen.Peta)
            },
        )
    }
}

/**
 * Kepala kuis dua baris: nama stage + XP, lalu progres + nomor soal. Statistik benar/salah
 * sengaja tidak ditampilkan terus-menerus agar tidak mengambil perhatian dari soal; combo
 * tetap terlihat di adegan dan rekap lengkap ada di layar hasil.
 */
@Composable
private fun KepalaKuis(
    nama: String,
    nomor: Int,
    total: Int,
    xp: Int,
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            nama,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Box(
            Modifier
                .background(
                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f),
                    RoundedCornerShape(50),
                )
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Text(
                "$xp XP",
                color = MaterialTheme.colorScheme.tertiary,
                style = MaterialTheme.typography.labelMedium,
            )
        }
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

/** Ringkasan jawaban setelah dikunci, menjadi sasaran gulir otomatis. */
@Composable
private fun KartuPembahasan(benar: Boolean, teks: String) {
    val warna = LocalWarna.current
    Kartu(
        Modifier.fillMaxWidth(),
        warna = if (benar) warna.suksesLatar else warna.bahayaLatar,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                if (benar) t("Tepat!") else t("Belum tepat"),
                style = MaterialTheme.typography.titleMedium,
                color = if (benar) warna.suksesTeks else warna.bahayaTeks,
            )
            Text(teks, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun OpsiJawaban(
    huruf: String,
    teks: String,
    penjelasan: String,
    dipilih: Boolean,
    kandidatIni: Boolean,
    benarIni: Boolean,
    terkunci: Boolean,
    bisaPilih: Boolean,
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
    Column(
        modifier
            .fillMaxWidth()
            .background(warnaOpsi, RoundedCornerShape(14.dp))
            .border(1.dp, border, RoundedCornerShape(14.dp))
            .clickable(enabled = bisaPilih, onClick = onClick)
            .padding(14.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                Modifier
                    .size(32.dp)
                    .background(warna.garis, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    huruf,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                teks,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            if (terkunci && benarIni) {
                Gambar(Art.ikon_berhasil, t("Jawaban benar"), Modifier.size(26.dp))
            }
            if (terkunci && dipilih && !benarIni) {
                Gambar(Art.ikon_error, t("Jawaban salah"), Modifier.size(26.dp))
            }
        }
        if (terkunci && penjelasan.isNotBlank()) {
            // Penjelasan tiap opsi sejajar dengan teks jawaban, bukan dengan huruf A/B/C/D.
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 44.dp, top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    if (benarIni) t("Benar:") else t("Salah:"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (benarIni) warna.suksesTeks else warna.bahayaTeks,
                )
                Text(
                    penjelasan,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/** Tombol aksi yang selalu terlihat di bawah panel soal. */
@Composable
private fun AksiKuis(
    terkunci: Boolean,
    menyimpan: Boolean,
    menungguAksi: Boolean,
    kailHabis: Boolean,
    terakhir: Boolean,
    onLanjut: () -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        if (terkunci) {
            val sibuk = menyimpan || menungguAksi || kailHabis
            TombolUtama(
                teks = when {
                    kailHabis -> t("Kail habis…")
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
private fun KartuSoal(teks: String) {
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
            Modifier.weight(1f).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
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
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                lineHeight = 26.sp,
            )
        }
    }
}
