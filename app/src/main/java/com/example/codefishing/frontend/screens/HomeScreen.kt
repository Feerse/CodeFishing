package com.example.codefishing.frontend.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.codefishing.core.LocalContainer
import com.example.codefishing.core.TagUji
import com.example.codefishing.core.art.Art
import com.example.codefishing.core.audio.Sfx
import com.example.codefishing.core.data.TantanganData
import com.example.codefishing.core.data.formatKailSetengah
import com.example.codefishing.core.i18n.t
import com.example.codefishing.core.nav.AppNavigator
import com.example.codefishing.core.nav.Screen
import com.example.codefishing.frontend.components.gambarIkanKecil
import com.example.codefishing.frontend.components.GambarKontras
import com.example.codefishing.frontend.components.BarProgres
import com.example.codefishing.frontend.components.Gambar
import com.example.codefishing.frontend.components.Kartu
import com.example.codefishing.frontend.components.TombolSekunder
import com.example.codefishing.frontend.components.TombolUtama
import com.example.codefishing.frontend.components.gambarIkan
import com.example.codefishing.frontend.panduan.KunciPanduan
import com.example.codefishing.frontend.panduan.panduanAnchor
import com.example.codefishing.pemula.JenisLanjut
import com.example.codefishing.pemula.AksesSandbox
import com.example.codefishing.pemula.LevelRules
import com.example.codefishing.pemula.ProgresPeta
import com.example.codefishing.pemula.tentukanTujuanLanjut
import com.example.codefishing.ui.theme.LocalWarna
import com.example.codefishing.ui.theme.masuk
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(nav: AppNavigator, padding: PaddingValues) {
    val c = LocalContainer.current
    val warna = LocalWarna.current
    val player by c.game.observePlayer().collectAsState(null)
    val stageList by c.game.observeStages().collectAsState(emptyList())
    val statistik by c.game.observeStatistik().collectAsState(null)
    var versiHarian by remember { mutableIntStateOf(0) }
    val harian by produceState<TantanganData?>(null, versiHarian) { value = c.game.pastikanHarian() }
    var umpan by remember { mutableIntStateOf(10) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { umpan = c.game.muatUmpan().sisaSetengah }

    val stageAktif = ProgresPeta.stageAktif(stageList, { it.status }, { it.terbuka == 1 })
    val posisi = player?.stage_terakhir_id?.let { id -> stageList.firstOrNull { it.id == id } }
    // Tombol "Lanjutkan" memakai aturan yang sama dengan repository, jadi tidak mungkin lagi
    // berakhir di Pilih Mode hanya karena posisi terakhir kosong.
    val tujuanLanjut = tentukanTujuanLanjut(
        modeTerakhir = player?.mode_terakhir,
        posisiTerakhirId = posisi?.id,
        posisiTerakhirBoss = posisi?.tipe == "boss",
        stageAktifId = stageAktif?.id,
        stageAktifBoss = stageAktif?.tipe == "boss",
        // Sandbox yang masih terkunci tidak boleh jadi tujuan "Lanjutkan" hanya karena
        // pemain pernah membukanya di versi sebelumnya.
        sandboxTerbuka = AksesSandbox.terbuka(
            pengalaman = c.progress.pengalamanPython,
            selesai = statistik?.stage_selesai ?: 0,
            dibukaManual = c.progress.sandboxDibukaManual,
        ),
    )
    val sasaranLanjut = posisi ?: stageAktif
    val judulLanjut = sasaranLanjut?.nama ?: t("Petualangan Baru")
    val xp = player?.xp ?: 0
    val level = player?.level ?: 1
    val terkumpul = statistik?.ikan_terkumpul ?: 0
    val totalIkan by produceState<Int?>(null) { value = c.game.jumlahIkan() }

    Box(Modifier.fillMaxSize().padding(padding).testTag(TagUji.LAYAR_HOME)) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(warna.latarAtas, warna.latarBawah))),
        )
        Gambar(
            Art.ombak_pola,
            null,
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(220.dp)
                .alpha(if (warna.gelap) 0.16f else 0.22f),
            ContentScale.Crop,
            warna = warna.ombak,
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                Modifier.masuk(0),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Gambar(Art.logo_codefishing, t("Logo CodeFishing"), Modifier.size(52.dp))
                Column(Modifier.weight(1f)) {
                    Text(t("CodeFishing"), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onBackground)
                    Text(t("Belajar Python sambil memancing"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Kartu(Modifier.fillMaxWidth().masuk(1)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(t("Nakhoda Python"), style = MaterialTheme.typography.titleMedium)
                            Text(t("Level {} · {}", level, t(LevelRules.rank(level))), color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.labelLarge)
                        }
                        Text(t("{} XP", xp), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                    BarProgres(LevelRules.progresLevel(xp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Gambar(Art.umpan_penuh, t("Umpan"), Modifier.size(22.dp))
                            Text(t("{} umpan", formatKailSetengah(umpan)), style = MaterialTheme.typography.labelMedium)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Gambar(Art.lencana_plus_satu, t("Umpan emas"), Modifier.size(20.dp))
                            Text(t("{} emas", player?.umpan_emas ?: 0), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Gambar(Art.bintang_penuh, t("Stage selesai"), Modifier.size(20.dp))
                            Text(t("{} stage", stageList.count { it.status == "selesai" }), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            if (harian != null) {
                Kartu(Modifier.fillMaxWidth().masuk(2), warna = warna.kartuTinggi) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GambarKontras(gambarIkanKecil(harian!!.ikan.gambar), harian!!.ikan.nama, Modifier.size(52.dp))
                        Column(Modifier.weight(1f)) {
                            Text(t("Tantangan Harian"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Text(t("Tangkap {}", harian!!.ikan.nama), style = MaterialTheme.typography.titleMedium)
                            Text(
                                when (harian!!.row.status) {
                                    "selesai" -> t("Selesai! Klaim 1 umpan emas.")
                                    "diklaim" -> t("Hadiah hari ini sudah diklaim.")
                                    else -> t("Selesaikan stage atau tangkap di Sandbox.")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (harian!!.row.status == "selesai") {
                            TombolSekunder(
                                teks = t("Klaim"),
                                onClick = {
                                    c.audio.play(Sfx.Klik)
                                    scope.launch {
                                        if (c.game.klaimHarian()) {
                                            c.audio.play(Sfx.Benar)
                                            versiHarian++
                                            umpan = c.game.muatUmpan().sisaSetengah
                                        }
                                    }
                                    Unit
                                },
                                modifier = Modifier.size(width = 90.dp, height = 44.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                            )
                        }
                    }
                }
            }

            Kartu(Modifier.fillMaxWidth().masuk(3), warna = warna.kartu) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(t("Lanjutkan perjalanan"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary)
                    Text(judulLanjut, style = MaterialTheme.typography.titleLarge)
                    Text(
                        t(
                            "Stage {} · {}",
                            sasaranLanjut?.nomor ?: 1,
                            sasaranLanjut?.konsep ?: t("Pilih mode untuk mulai"),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TombolUtama(
                        teks = t("Mulai Main"),
                        modifier = Modifier
                            .testTag(TagUji.TOMBOL_MULAI_MAIN)
                            .panduanAnchor(KunciPanduan.LANJUT),
                        onClick = {
                            c.audio.play(Sfx.KlikUtama)
                            // "Mulai Main" = pilih cara bermain; "Lanjutkan" = langsung ke stage.
                            nav.go(Screen.PilihMode)
                        },
                    )
                    TombolSekunder(
                        teks = t("Lanjutkan"),
                        onClick = {
                            c.audio.play(Sfx.Klik)
                            when (tujuanLanjut.jenis) {
                                JenisLanjut.Sandbox -> nav.go(Screen.Sandbox)
                                JenisLanjut.Stage -> {
                                    val id = tujuanLanjut.stageId
                                    if (id == null) {
                                        nav.go(Screen.PilihMode)
                                    } else {
                                        nav.go(
                                            if (tujuanLanjut.boss) Screen.Boss else Screen.Materi,
                                            id,
                                        )
                                    }
                                }
                                JenisLanjut.PilihMode -> nav.go(Screen.PilihMode)
                            }
                        },
                    )
                }
            }

            Kartu(Modifier.fillMaxWidth().masuk(4)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Gambar(Art.ikan_hiu_merah, t("Hiu Merah"), Modifier.size(56.dp))
                    Column(Modifier.weight(1f)) {
                        Text(t("Koleksi {}/{} ikan", terkumpul, totalIkan ?: "…"), style = MaterialTheme.typography.titleMedium)
                        Text(t("Semua ikan sudah berilustrasi. Lengkapi koleksimu!"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    CircularProgressIndicator(
                        progress = { totalIkan?.let { terkumpul / it.toFloat() } ?: 0f },
                        modifier = Modifier.size(36.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = warna.garis,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
