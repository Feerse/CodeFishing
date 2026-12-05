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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import com.example.codefishing.frontend.components.adeganStage
import com.example.codefishing.frontend.components.CacheGambar
import com.example.codefishing.core.LocalContainer
import com.example.codefishing.core.TagUji
import com.example.codefishing.core.art.Art
import com.example.codefishing.core.audio.Sfx
import com.example.codefishing.core.i18n.t
import com.example.codefishing.core.db.IkanEntity
import com.example.codefishing.core.db.MateriEntity
import com.example.codefishing.core.db.StageEntity
import com.example.codefishing.core.nav.AppNavigator
import com.example.codefishing.core.nav.Screen
import com.example.codefishing.pemula.minimalBenar
import com.example.codefishing.frontend.components.gambarIkanKecil
import com.example.codefishing.frontend.components.GambarKontras
import com.example.codefishing.frontend.components.AuraIkan
import com.example.codefishing.frontend.components.BlokKeluaran
import com.example.codefishing.frontend.components.ChipTier
import com.example.codefishing.frontend.components.Gambar
import com.example.codefishing.frontend.components.Kartu
import com.example.codefishing.frontend.components.KodeBlok
import com.example.codefishing.frontend.components.Memuat
import com.example.codefishing.frontend.components.TeksMateri
import com.example.codefishing.frontend.components.TombolUtama
import com.example.codefishing.frontend.components.gambarIkan
import com.example.codefishing.ui.theme.LocalWarna

data class DataMateri(
    val stage: StageEntity,
    val materi: MateriEntity?,
    val ikan: IkanEntity?,
    val jumlahSoal: Int,
)

@Composable
fun MateriScreen(nav: AppNavigator, padding: PaddingValues) {
    val c = LocalContainer.current
    val warna = LocalWarna.current
    val stageId = nav.current.stage.takeIf { it > 0 } ?: 1
    val data by produceState<DataMateri?>(null, stageId) {
        val stage = c.game.stageById(stageId)
        value = stage?.let {
            DataMateri(
                stage = it,
                materi = c.game.materi(it.id),
                ikan = it.ikan_target_id?.let { id -> c.game.ikan(id) },
                jumlahSoal = c.game.jumlahSoal(it.id),
            )
        }
        if (stage != null) c.game.mulaiStage(stage.id)
    }

    val d = data
    if (d == null) {
        Memuat(padding)
        return
    }

    // Kuis berikutnya memakai ilustrasi adegan ±4 MB; dimuat di thread latar selagi pemain membaca
    // materi agar layar kuis tidak mendekodenya di thread utama.
    val konteks = LocalContext.current
    LaunchedEffect(d.stage.id, warna.gelap) {
        CacheGambar.hangatkan(
            konteks,
            listOf(adeganStage(d.stage.nomor, d.stage.tipe == "boss", pagi = !warna.gelap)),
        )
    }

    // Sesi kuis yang belum selesai untuk stage ini, bila pemain sempat keluar di tengah kuis.
    val sesiBerjalan = remember(d.stage.id) {
        c.progress.sesiKuis?.takeIf {
            it.stageId == d.stage.id && it.indeks in 0 until it.soalIds.size
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .padding(padding)
            .testTag(TagUji.LAYAR_MATERI)
            .background(Brush.verticalGradient(listOf(warna.latarAtas, warna.latarBawah))),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    Modifier
                        .size(48.dp)
                        .background(MaterialTheme.colorScheme.primary, androidx.compose.foundation.shape.CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("${d.stage.nomor}", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.titleMedium)
                }
                Column(Modifier.weight(1f)) {
                    Text(d.stage.nama, style = MaterialTheme.typography.headlineSmall)
                    Text("${d.stage.zona} · ${d.stage.konsep}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (d.ikan != null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AuraIkan(d.ikan.tier, Modifier.size(76.dp)) {
                            GambarKontras(gambarIkanKecil(d.ikan.gambar), d.ikan.nama, Modifier.size(64.dp))
                        }
                        ChipTier(d.ikan.tier)
                    }
                }
            }

            Kartu(Modifier.fillMaxWidth(), warna = warna.kartuLembut) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(t("Materi"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary)
                    TeksMateri(d.materi?.isi_markdown ?: t("Siapkan dirimu. Stage ini adalah ujian akhir perairan."))
                    d.materi?.contoh_kode?.takeIf { it.isNotBlank() }?.let {
                        KodeBlok(it)
                    }
                    // Keluaran ditampilkan sebagai blok terminal, bukan baris "Output: ..." di dalam
                    // paragraf — supaya baris barunya terlihat dan bentuknya terbaca sebagai hasil
                    // program, bukan bagian dari penjelasan.
                    d.materi?.output_contoh?.takeIf { it.isNotBlank() }?.let {
                        BlokKeluaran(it)
                    }
                }
            }

            if (!d.materi?.trik_nelayan.isNullOrBlank()) {
                Kartu(Modifier.fillMaxWidth(), warna = warna.peringatanLatar) {
                    Text(t("Trik Nelayan"), style = MaterialTheme.typography.labelLarge, color = warna.peringatanTeks)
                    Spacer(Modifier.height(6.dp))
                    TeksMateri(d.materi!!.trik_nelayan!!, gaya = MaterialTheme.typography.bodyMedium)
                }
            }

            Kartu(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Gambar(Art.umpan_penuh, t("Umpan"), Modifier.size(30.dp))
                    Text(
                        t(
                            "{} soal · lulus min. {}/{} · +{} XP",
                            d.jumlahSoal,
                            minimalBenar(d.jumlahSoal, if (d.stage.tipe == "boss") 80 else d.stage.skor_lulus),
                            d.jumlahSoal,
                            d.stage.xp_reward,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            TombolUtama(
                modifier = Modifier.testTag(TagUji.TOMBOL_MULAI_KUIS),
                teks = when {
                    // Sesi belum selesai: sebut "Lanjutkan" supaya pemain tahu soal yang sudah
                    // dikerjakan tidak diulang setelah keluar sebentar (mis. mematikan musik).
                    sesiBerjalan != null ->
                        t("Lanjutkan Kuis · soal {} dari {}", sesiBerjalan.indeks + 1, sesiBerjalan.soalIds.size)
                    d.stage.tipe == "boss" -> t("Mulai Ujian Boss")
                    else -> t("Mulai Kuis")
                },
                onClick = {
                    c.audio.play(Sfx.KlikUtama)
                    nav.go(if (d.stage.tipe == "boss") Screen.Boss else Screen.Kuis, d.stage.id)
                },
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}
