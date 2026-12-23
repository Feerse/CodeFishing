package com.example.codefishing.frontend.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.example.codefishing.core.LocalContainer
import com.example.codefishing.core.TagUji
import com.example.codefishing.core.art.Art
import com.example.codefishing.core.audio.Bgm
import com.example.codefishing.core.audio.Sfx
import com.example.codefishing.core.data.EfekVisual
import com.example.codefishing.core.data.Ekonomi
import com.example.codefishing.core.data.ThemeMode
import com.example.codefishing.core.db.PengaturanEntity
import com.example.codefishing.core.i18n.Bahasa
import com.example.codefishing.core.i18n.LocalTeks
import com.example.codefishing.core.i18n.t
import com.example.codefishing.core.nav.AppNavigator
import com.example.codefishing.core.nav.Screen
import com.example.codefishing.core.notifikasi.OptimasiBaterai
import com.example.codefishing.core.notifikasi.PengingatPakan
import com.example.codefishing.expert.SandboxContent
import com.example.codefishing.frontend.components.BarProgres
import com.example.codefishing.frontend.components.Gambar
import com.example.codefishing.frontend.components.Kartu
import com.example.codefishing.frontend.components.LabelNilai
import com.example.codefishing.frontend.components.TombolSekunder
import com.example.codefishing.pemula.AksesSandbox
import com.example.codefishing.pemula.PengalamanPython
import com.example.codefishing.pemula.ProgresPeta
import com.example.codefishing.ui.theme.LocalWarna
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun PengaturanScreen(
    nav: AppNavigator,
    padding: PaddingValues,
    onPutarPanduan: () -> Unit,
) {
    val c = LocalContainer.current
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val debug = (ctx.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    val tersimpan by c.game.observeSettings().collectAsState(null)
    val statistik by c.game.observeStatistik().collectAsState(null)
    val stages by c.game.observeStages().collectAsState(emptyList())
    val tema by c.theme.mode.collectAsState()
    val sistemGelap = isSystemInDarkTheme()
    val efekPilihan by c.efekVisual.pilihan.collectAsState()
    val efekAktif by c.efekVisual.aktifSekarang.collectAsState()
    val bahasa by c.bahasa.pilihan.collectAsState()
    val warna = LocalWarna.current
    // Untuk teks yang disusun di dalam lambda (bukan di posisi @Composable).
    val teks = LocalTeks.current
    val totalIkan by produceState<Int?>(null) { value = c.game.jumlahIkan() }
    val totalStage by produceState<Int?>(null) { value = c.game.jumlahStage() }
    val totalMisi = remember { SandboxContent.misi(ctx).size }
    var konfirmasi by remember { mutableStateOf(false) }
    var konfirmasiBuka by remember { mutableStateOf(false) }
    var pesanCheat by remember { mutableStateOf<String?>(null) }
    var pengalaman by remember { mutableStateOf(c.progress.pengalamanPython) }

    // Pengingat pakan: saklar baru tersimpan setelah izin notifikasi benar-benar aktif.
    val pengingat by c.notifikasi.pengingat.collectAsState()
    var izinNotif by remember { mutableStateOf(PengingatPakan.notifikasiAktif(ctx)) }
    var dialogIzin by remember { mutableStateOf(false) }
    val niatAktifkan = remember { mutableStateOf(false) }
    val mintaIzinNotif = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { diberikan ->
        val efektif = diberikan && PengingatPakan.notifikasiAktif(ctx)
        izinNotif = efektif
        if (efektif) {
            niatAktifkan.value = false
            c.notifikasi.setPengingat(true)
            PengingatPakan.sinkronkan(ctx)
            dialogIzin = false
        } else {
            dialogIzin = true
        }
    }
    // Status pengecualian optimasi baterai & mode hemat daya, disegarkan saat kembali dari sistem.
    var bebasOptimasi by remember { mutableStateOf(OptimasiBaterai.dikecualikan(ctx)) }
    var hematDaya by remember { mutableStateOf(OptimasiBaterai.modeHematDayaAktif(ctx)) }
    // Segarkan status izin saat kembali dari pengaturan sistem; aktifkan pengingat bila tadi
    // pemain memang sedang menyalakannya lalu memberi izin lewat pengaturan.
    val lifecycleOwner = ctx as? LifecycleOwner
    DisposableEffect(lifecycleOwner) {
        val pengamat = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val aktif = PengingatPakan.notifikasiAktif(ctx)
                izinNotif = aktif
                bebasOptimasi = OptimasiBaterai.dikecualikan(ctx)
                hematDaya = OptimasiBaterai.modeHematDayaAktif(ctx)
                if (aktif && niatAktifkan.value) {
                    niatAktifkan.value = false
                    c.notifikasi.setPengingat(true)
                    PengingatPakan.sinkronkan(ctx)
                    dialogIzin = false
                }
            }
        }
        lifecycleOwner?.lifecycle?.addObserver(pengamat)
        onDispose { lifecycleOwner?.lifecycle?.removeObserver(pengamat) }
    }
    // Nama kanal notifikasi mengikuti bahasa aplikasi saat ini.
    LaunchedEffect(bahasa) {
        if (c.notifikasi.pengingatAktif) PengingatPakan.pastikanKanal(ctx)
    }

    val pengaturan = tersimpan ?: PengaturanEntity()

    // Piano adalah tema Antartika, jadi pilihannya untuk layar utama baru terbuka setelah
    // seluruh stage Samudra Pasifik selesai.
    val selesaiPasifik = stages.count {
        it.nomor <= ProgresPeta.STAGE_PASIFIK_TERAKHIR && it.status == "selesai"
    }
    val pianoTerbuka = ProgresPeta.antartikaTerbuka(selesaiPasifik)

    fun ubah(baru: PengaturanEntity) {
        scope.launch { c.game.simpanPengaturan(baru) }
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(padding)
            .background(Brush.verticalGradient(listOf(warna.latarAtas, warna.latarBawah)))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Kartu(Modifier.fillMaxWidth(), warna = warna.kartuLembut) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(t("Nakhoda"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary)
                statistik?.let { s ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        LabelNilai(t("Level"), "${s.level}")
                        LabelNilai("XP", "${s.xp}")
                        LabelNilai(t("Stage"), "${s.stage_selesai}/${totalStage ?: "…"}")
                        LabelNilai(t("Ikan"), "${s.ikan_terkumpul}/${totalIkan ?: "…"}")
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        LabelNilai(t("Bintang Expert"), "${s.total_bintang}/${totalMisi * 3}")
                        LabelNilai(t("Misi Expert"), "$totalMisi")
                    }
                } ?: Text(t("Memuat statistik..."), style = MaterialTheme.typography.bodySmall)
            }
        }

        // Pengalaman Python menentukan gerbang Sandbox dan bisa diubah kapan saja di sini,
        // sesuai janji pada halaman pengenalan.
        val selesaiStage = statistik?.stage_selesai ?: 0
        val sandboxTerbuka = AksesSandbox.terbuka(
            pengalaman = pengalaman,
            selesai = selesaiStage,
            dibukaManual = c.progress.sandboxDibukaManual,
        )
        Text(t("Mode Sandbox"), style = MaterialTheme.typography.titleMedium)
        Text(
            t("Jawaban ini menentukan kapan Mode Sandbox terbuka."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            PengalamanPython.entries.forEachIndexed { index, p ->
                SegmentedButton(
                    selected = pengalaman == p,
                    onClick = {
                        c.audio.play(Sfx.Klik)
                        c.progress.pengalamanPython = p
                        pengalaman = p
                        if (p == PengalamanPython.MAHIR) {
                            // Sudah paham Python: jangan tampilkan banner "Sandbox terbuka".
                            c.progress.sandboxDiumumkan = true
                        } else {
                            // Memilih "baru belajar" mencabut pembukaan manual supaya gerbang
                            // benar-benar berlaku lagi (kecuali syarat stage sudah terpenuhi).
                            c.progress.sandboxDibukaManual = false
                        }
                    },
                    shape = SegmentedButtonDefaults.itemShape(index, PengalamanPython.entries.size),
                    label = {
                        Text(
                            t(
                                when (p) {
                                    PengalamanPython.BARU -> "Baru belajar"
                                    PengalamanPython.MAHIR -> "Sudah bisa"
                                },
                            ),
                        )
                    },
                )
            }
        }
        Text(
            if (sandboxTerbuka) {
                t("Sandbox terbuka. Kamu bisa langsung menulis program.")
            } else {
                t(
                    "Terkunci · {} dari {} stage belajar selesai.",
                    selesaiStage.coerceAtMost(AksesSandbox.SYARAT_STAGE),
                    AksesSandbox.SYARAT_STAGE,
                )
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (sandboxTerbuka) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (!sandboxTerbuka) {
            BarProgres(
                AksesSandbox.progres(selesaiStage),
                warna = MaterialTheme.colorScheme.tertiary,
            )
        }

        Text(t("Tampilan"), style = MaterialTheme.typography.titleMedium)
        Text(
            t("Pilih tema terang, gelap, atau ikuti pengaturan perangkat. Bila warna berubah, kamu langsung dibawa ke Beranda."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            ThemeMode.entries.forEachIndexed { index, mode ->
                SegmentedButton(
                    selected = tema == mode,
                    onClick = {
                        c.audio.play(Sfx.Klik)
                        // Bila warna benar-benar berganti siang/malam, langsung pulang ke Beranda
                        // supaya transisi bisa dinikmati di layar utama, bukan tertahan di Pengaturan.
                        val berubah = mode.gelap(sistemGelap) != tema.gelap(sistemGelap)
                        c.theme.pilih(mode)
                        if (berubah) nav.resetTo(Screen.Home)
                    },
                    shape = SegmentedButtonDefaults.itemShape(index, ThemeMode.entries.size),
                    label = { Text(t(mode.label)) },
                )
            }
        }

        Text(t("Efek visual"), style = MaterialTheme.typography.titleMedium)
        Text(
            t(efekPilihan.keterangan),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            EfekVisual.entries.forEachIndexed { index, mode ->
                SegmentedButton(
                    selected = efekPilihan == mode,
                    onClick = {
                        c.audio.play(Sfx.Klik)
                        c.efekVisual.pilih(mode)
                    },
                    shape = SegmentedButtonDefaults.itemShape(index, EfekVisual.entries.size),
                    label = { Text(t(mode.label)) },
                )
            }
        }
        // Ketajaman tidak pernah diturunkan oleh pilihan di atas; hanya jumlah efeknya.
        Text(
            t("Ketajaman gambar tetap sama di semua pilihan. Yang berkurang hanya jumlah animasi dan partikel."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        // Tingkat yang benar-benar berjalan ditampilkan apa adanya. Tanpa baris ini pemain tidak
        // punya cara tahu bahwa mode Otomatis sudah menyesuaikan diri dengan perangkatnya.
        Row(
            Modifier
                .fillMaxWidth()
                .background(warna.kartuLembut.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                .border(1.dp, warna.garis, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                Modifier
                    .size(8.dp)
                    .background(
                        if (efekAktif == EfekVisual.Hemat) warna.peringatanTeks else MaterialTheme.colorScheme.tertiary,
                        CircleShape,
                    ),
            )
            Text(
                t(
                    "Berjalan sekarang: {}. Mode Otomatis menyesuaikan sendiri dari waktu frame perangkat.",
                    t(efekAktif.label),
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Text(t("Bahasa"), style = MaterialTheme.typography.titleMedium)
        Text(
            t("Bahasa antarmuka. Soal kuis dan materi pelajaran masih berbahasa Indonesia."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            Bahasa.entries.forEachIndexed { index, pilihan ->
                SegmentedButton(
                    selected = bahasa == pilihan,
                    onClick = {
                        c.audio.play(Sfx.Klik)
                        c.bahasa.pilih(pilihan)
                    },
                    shape = SegmentedButtonDefaults.itemShape(index, Bahasa.entries.size),
                    // Nama bahasa tidak diterjemahkan: pemain harus tetap bisa menemukan bahasanya
                    // walau antarmuka sedang memakai bahasa yang tidak ia mengerti.
                    label = { Text(pilihan.label) },
                )
            }
        }

        Text(t("Preferensi"), style = MaterialTheme.typography.titleMedium)
        val musikOn by c.audioStore.musikOn.collectAsState()
        val sfxOn by c.audioStore.sfxOn.collectAsState()
        val volumeMusik by c.audioStore.volume.collectAsState()
        val lagu by c.audioStore.lagu.collectAsState()

        BarisSaklar(Art.ikon_suara, Art.ikon_suara_terang, t("Efek suara"), sfxOn) {
            c.audioStore.setSfx(it)
            if (it) c.audio.play(Sfx.Klik)
        }
        BarisSaklar(Art.ikon_musik, Art.ikon_musik_terang, t("Musik"), musikOn) {
            c.audioStore.setMusik(it)
        }
        // Lagu utama hanya untuk layar non-peta; tema peta, Boss, dan Akuarium ditentukan otomatis.
        // Slider di bawahnya langsung mengubah volume lagu yang sedang berbunyi, jadi tidak perlu
        // tombol "terapkan".
        Text(
            t("Lagu utama dipakai di Home, Koleksi, dan Sandbox. Peta Pasifik memakai Jepang, peta Antartika memakai Piano, dan stage Boss memakai Badai."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(t("Volume musik"), style = MaterialTheme.typography.labelLarge)
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Slider(
                value = volumeMusik,
                onValueChange = { c.audioStore.setVolume(it) },
                valueRange = 0f..1f,
                modifier = Modifier
                    .weight(1f)
                    .testTag(TagUji.SLIDER_VOLUME),
            )
            Text(
                "${(volumeMusik * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(t("Lagu utama"), style = MaterialTheme.typography.labelLarge)
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Bgm.entries.filter { it.pilihan }.forEach { track ->
                val terkunci = track == Bgm.Piano && !pianoTerbuka
                ChipMusik(
                    teks = t(track.label),
                    terpilih = lagu == track,
                    tag = TagUji.chipLagu(track.name),
                    aktif = !terkunci,
                ) {
                    c.audio.play(Sfx.Klik)
                    c.audioStore.setLagu(track)
                }
            }
        }
        if (!pianoTerbuka) {
            Text(
                t("Piano terbuka setelah seluruh stage Samudra Pasifik selesai."),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        BarisSaklar(Art.ikon_suara, Art.ikon_suara_terang, t("Getar (haptik)"), pengaturan.haptik == 1) {
            ubah(pengaturan.copy(haptik = if (it) 1 else 0))
        }
        BarisSaklar(Art.ikon_mode_expert, Art.ikon_mode_expert_terang, t("Pewarnaan sintaks"), pengaturan.pewarnaan_sintaks == 1) {
            ubah(pengaturan.copy(pewarnaan_sintaks = if (it) 1 else 0))
        }

        Text(t("Notifikasi"), style = MaterialTheme.typography.titleMedium)
        Text(
            t("Kirim pengingat sekali sehari pukul 09.00 bila ada ikan lapar di akuarium."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        BarisSaklar(
            Art.ikon_beri_makan,
            Art.ikon_beri_makan,
            t("Pengingat pakan"),
            pengingat,
        ) { aktif ->
            c.audio.play(Sfx.Klik)
            if (!aktif) {
                niatAktifkan.value = false
                c.notifikasi.setPengingat(false)
                PengingatPakan.sinkronkan(ctx)
            } else if (PengingatPakan.notifikasiAktif(ctx)) {
                niatAktifkan.value = false
                c.notifikasi.setPengingat(true)
                PengingatPakan.sinkronkan(ctx)
                izinNotif = true
            } else {
                niatAktifkan.value = true
                izinNotif = false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    !PengingatPakan.izinDiberikan(ctx)
                ) {
                    mintaIzinNotif.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    // Izin runtime sudah ada tetapi notifikasi dimatikan di pengaturan sistem.
                    dialogIzin = true
                }
            }
        }
        if (pengingat && !izinNotif) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    t("Izin notifikasi belum aktif. Pengingat tidak akan tampil sampai notifikasi diizinkan."),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error,
                )
                TombolSekunder(t("Buka pengaturan notifikasi"), {
                    c.audio.play(Sfx.Klik)
                    bukaPengaturanNotifikasi(ctx)
                })
            }
        }

        // Pengecualian optimasi baterai: alarm pengingat tidak ditunda sistem saat mode hemat daya.
        Text(
            t("Mode hemat daya"),
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(top = 4.dp),
        )
        Text(
            if (bebasOptimasi) {
                t(
                    "CodeFishing sudah dikecualikan dari optimasi baterai. " +
                        "Pengingat tetap berjalan saat mode hemat daya.",
                )
            } else {
                t(
                    "Agar pengingat tidak tertunda saat mode hemat daya, " +
                        "kecualikan CodeFishing dari optimasi baterai.",
                )
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (hematDaya) {
            Text(
                t("Mode hemat daya sedang aktif."),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        if (bebasOptimasi) {
            TombolSekunder(t("Buka pengaturan baterai"), {
                c.audio.play(Sfx.Klik)
                OptimasiBaterai.bukaPengaturanBaterai(ctx)
            })
        } else {
            TombolSekunder(t("Kecualikan dari optimasi baterai"), {
                c.audio.play(Sfx.Klik)
                OptimasiBaterai.mintaPengecualian(ctx)
            })
        }

        Text(t("Tentang"), style = MaterialTheme.typography.titleMedium)
        TombolSekunder(t("Lihat Pengenalan"), {
            c.audio.play(Sfx.Klik)
            nav.go(Screen.Pengenalan)
        })
        TombolSekunder(t("Putar panduan lagi"), {
            c.audio.play(Sfx.Klik)
            onPutarPanduan()
        }, Modifier.testTag(TagUji.PANDUAN_PUTAR))
        Text(
            t("Panduan singkat tentang menu dan tombol utama."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        TombolSekunder(t("Reset progres"), {
            c.audio.play(Sfx.Klik)
            konfirmasi = true
        })
        if (debug) {
            Text(t("Mode Cheat (debug)"), style = MaterialTheme.typography.titleMedium)
            Text(
                t("Alat bantu pengembangan; tidak muncul di build rilis."),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            TombolSekunder(t("Tambah 1.000 koin"), {
                c.audio.play(Sfx.Klik)
                scope.launch {
                    c.game.tambahKoinCheat(1_000)
                    pesanCheat = teks.format(
                        "Koin +1.000. Sekarang {} koin.",
                        c.game.player().koin,
                    )
                }
            })
            TombolSekunder(t("Tambah 10 pakan standar"), {
                c.audio.play(Sfx.Klik)
                scope.launch {
                    c.game.tambahPakan(Ekonomi.ITEM_PAKAN_STANDAR, 10)
                    pesanCheat = teks.format(
                        "Pakan standar +10. Sekarang {} di tas.",
                        c.game.jumlahPakan(Ekonomi.ITEM_PAKAN_STANDAR),
                    )
                }
            })
            TombolSekunder(t("Tambah 10 pakan premium"), {
                c.audio.play(Sfx.Klik)
                scope.launch {
                    c.game.tambahPakan(Ekonomi.ITEM_PAKAN_PREMIUM, 10)
                    pesanCheat = teks.format(
                        "Pakan premium +10. Sekarang {} di tas.",
                        c.game.jumlahPakan(Ekonomi.ITEM_PAKAN_PREMIUM),
                    )
                }
            })
            TombolSekunder(t("Isi umpan penuh"), {
                c.audio.play(Sfx.Klik)
                scope.launch {
                    c.game.isiUmpanPenuhCheat()
                    pesanCheat = teks("Umpan diisi penuh.")
                }
            })
            TombolSekunder(t("Tambah 1.000 XP (+10 level)"), {
                c.audio.play(Sfx.Klik)
                scope.launch {
                    c.game.tambahXp(1_000)
                    pesanCheat = teks.format(
                        "XP +1.000. Sekarang level {}.",
                        c.game.player().level,
                    )
                }
            })
            TombolSekunder(t("Buka semua progres (debug)"), {
                c.audio.play(Sfx.Klik)
                konfirmasiBuka = true
            })
            pesanCheat?.let { pesan ->
                Text(
                    pesan,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }
            TombolSekunder(t("Galeri Aset (debug)"), {
                c.audio.play(Sfx.Klik)
                nav.go(Screen.GaleriAset)
            })
        }
        Text(
            t("CodeFishing · offline · data tersimpan di perangkat"),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    if (konfirmasi) {
        AlertDialog(
            onDismissRequest = { konfirmasi = false },
            title = { Text(t("Reset progres?")) },
            text = { Text(t("Semua progres stage, ikan, hasil program, tantangan harian, dan nama ikan akan dihapus. Pengaturan tetap disimpan.")) },
            confirmButton = {
                TextButton({
                    konfirmasi = false
                    scope.launch {
                        c.game.resetProgres()
                        c.progress.resetProgres()
                        c.audio.play(Sfx.Salah)
                        nav.resetTo(Screen.Home)
                    }
                }) { Text(t("Reset")) }
            },
            dismissButton = { TextButton({ konfirmasi = false }) { Text(t("Batal")) } },
        )
    }

    if (dialogIzin) {
        AlertDialog(
            onDismissRequest = {
                dialogIzin = false
                niatAktifkan.value = false
            },
            title = { Text(t("Izin notifikasi diperlukan")) },
            text = {
                Text(
                    t(
                        "Pengingat pakan membutuhkan izin notifikasi. " +
                            "Aktifkan notifikasi untuk CodeFishing di pengaturan sistem.",
                    ),
                )
            },
            confirmButton = {
                TextButton({
                    dialogIzin = false
                    bukaPengaturanNotifikasi(ctx)
                }) { Text(t("Buka pengaturan notifikasi")) }
            },
            dismissButton = {
                TextButton({
                    dialogIzin = false
                    niatAktifkan.value = false
                }) { Text(t("Nanti")) }
            },
        )
    }

    if (konfirmasiBuka) {
        AlertDialog(
            onDismissRequest = { konfirmasiBuka = false },
            title = { Text(t("Buka semua progres?")) },
            text = {
                Text(
                    t(
                        "Semua stage akan ditandai selesai sehingga peta Antartika terbuka dan pratinjau Bermuda " +
                            "menampilkan progres penuh. Semua ikan juga masuk koleksi dan umpan diisi penuh. Skor " +
                            "terbaik yang sudah lebih tinggi tetap disimpan; gunakan \"Reset progres\" untuk " +
                            "mengembalikannya.",
                    ),
                )
            },
            confirmButton = {
                TextButton({
                    konfirmasiBuka = false
                    scope.launch {
                        val hasil = c.game.bukaSemuaProgres()
                        c.audio.play(Sfx.Benar)
                        pesanCheat = teks.format(
                            "Terbuka: {} stage, {} ikan baru, +{} XP.",
                            hasil.jumlahStage,
                            hasil.jumlahIkanBaru,
                            hasil.tambahanXp,
                        )
                    }
                }) { Text(t("Buka semua")) }
            },
            dismissButton = { TextButton({ konfirmasiBuka = false }) { Text(t("Batal")) } },
        )
    }
}

/**
 * Buka pengaturan notifikasi aplikasi ini di sistem. Bila layar khusus notifikasi tidak
 * tersedia di perangkat, jatuh ke halaman detail aplikasi.
 */
private fun bukaPengaturanNotifikasi(ctx: Context) {
    val app = ctx.applicationContext
    val utama = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, app.packageName)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        app.startActivity(utama)
    } catch (_: Exception) {
        val cadangan = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", app.packageName, null),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            app.startActivity(cadangan)
        } catch (_: Exception) {
            // Tidak ada layar pengaturan yang bisa dibuka; biarkan pemain menutup dialog.
        }
    }
}

@Composable
private fun ChipMusik(
    teks: String,
    terpilih: Boolean,
    tag: String,
    aktif: Boolean = true,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = terpilih,
        onClick = onClick,
        label = { Text(teks) },
        enabled = aktif,
        modifier = Modifier.testTag(tag),
    )
}

@Composable
private fun BarisSaklar(
    ikon: Int,
    ikonTerang: Int,
    label: String,
    nilai: Boolean,
    onUbah: (Boolean) -> Unit,
) {
    val gelap = LocalWarna.current.gelap
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Gambar(if (gelap) ikon else ikonTerang, null, Modifier.size(28.dp))
        Text(label, Modifier.weight(1f))
        Switch(checked = nilai, onCheckedChange = onUbah)
    }
}
