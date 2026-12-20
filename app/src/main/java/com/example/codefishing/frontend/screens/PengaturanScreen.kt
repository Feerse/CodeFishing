package com.example.codefishing.frontend.screens

import android.content.pm.ApplicationInfo
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
            t("Pilih tema terang, gelap, atau ikuti pengaturan perangkat."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            ThemeMode.entries.forEachIndexed { index, mode ->
                SegmentedButton(
                    selected = tema == mode,
                    onClick = {
                        c.audio.play(Sfx.Klik)
                        c.theme.pilih(mode)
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
