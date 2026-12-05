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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codefishing.core.LocalContainer
import com.example.codefishing.core.art.Art
import com.example.codefishing.core.audio.Sfx
import com.example.codefishing.core.data.UmpanUi
import com.example.codefishing.core.data.formatDurasi
import com.example.codefishing.core.data.formatHitungMundur
import com.example.codefishing.core.data.formatKailSetengah
import com.example.codefishing.core.i18n.t
import com.example.codefishing.core.nav.AppNavigator
import com.example.codefishing.core.nav.Screen
import com.example.codefishing.frontend.components.Gambar
import com.example.codefishing.frontend.components.IndikatorUmpan
import com.example.codefishing.frontend.components.Kartu
import com.example.codefishing.frontend.components.TombolSekunder
import com.example.codefishing.ui.theme.CodeFont
import com.example.codefishing.ui.theme.LocalWarna
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun UmpanHabisScreen(nav: AppNavigator, padding: PaddingValues) {
    val c = LocalContainer.current
    val warna = LocalWarna.current
    val scope = rememberCoroutineScope()
    val stageId = nav.current.stage.takeIf { it > 0 } ?: 1
    var umpan by remember { mutableStateOf<UmpanUi?>(null) }
    var emas by remember { mutableIntStateOf(0) }
    var versi by remember { mutableIntStateOf(0) }

    LaunchedEffect(versi) {
        while (true) {
            umpan = c.game.muatUmpan()
            emas = c.game.player().umpan_emas
            delay(1000)
        }
    }

    val u = umpan
    Box(
        Modifier
            .fillMaxSize()
            .padding(padding)
            .background(Brush.verticalGradient(listOf(warna.bahayaLatar, warna.latarBawah))),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                Modifier
                    .size(130.dp)
                    .background(warna.kartuTinggi, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Gambar(Art.ikon_umpan_habis, t("Umpan habis"), Modifier.size(92.dp))
            }
            Spacer(Modifier.height(18.dp))
            Text(t("Umpan Habis"), style = MaterialTheme.typography.headlineMedium)
            Text(
                t("Setiap jawaban salah memotong ½ kail. Kail pulih ½ setiap 7,5 menit, jadi 1 kail penuh butuh 15 menit."),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            val sisa = u?.sisaSetengah ?: 0
            val maksSetengah = (u?.maks ?: 5) * 2
            Kartu(Modifier.fillMaxWidth(), warna = warna.kartuLembut) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Gambar(Art.jam_hitung_mundur, t("Hitung mundur pemulihan umpan"), Modifier.size(56.dp))
                    Text(
                        if (sisa > 0) t("Umpan tersedia: {}", formatKailSetengah(sisa)) else formatHitungMundur(u?.sisaMs ?: 0),
                        fontFamily = CodeFont,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (sisa > 0) MaterialTheme.colorScheme.primary else warna.bahayaTeks,
                    )
                    IndikatorUmpan(
                        sisaSetengah = sisa,
                        maks = u?.maks ?: 5,
                        intervalMenit = u?.intervalMenit ?: 15,
                        onMuat = { c.game.muatUmpan() },
                    )
                    if (sisa < maksSetengah) {
                        Text(
                            t("½ kail berikutnya: {}", formatHitungMundur(u?.sisaMs ?: 0)),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            t("Semua penuh: {}", formatDurasi(u?.sisaMsPenuh ?: 0)),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Text(
                            t("Kail penuh"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        t("1 kail penuh: 15 menit"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Gambar(Art.lencana_plus_satu, t("Umpan emas"), Modifier.size(20.dp))
                        Text(t("{} umpan emas", emas), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = {
                    c.audio.play(Sfx.KlikUtama)
                    nav.replace(Screen.Kuis, stageId)
                },
                enabled = sisa > 0,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(t("Lanjutkan Kuis")) }
            if (sisa < maksSetengah && emas > 0) {
                TombolSekunder(t("Tukar 1 umpan emas"), {
                    c.audio.play(Sfx.Benar)
                    scope.launch {
                        if (c.game.tukarUmpanEmas()) versi++
                    }
                })
            }
            TombolSekunder(t("Baca Materi"), {
                c.audio.play(Sfx.Klik)
                nav.replace(Screen.Materi, stageId)
            })
            TombolSekunder(t("Kembali ke Peta"), {
                c.audio.play(Sfx.Klik)
                nav.resetTo(Screen.Peta)
            })
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Gambar(Art.chip_umpan_kode, null, Modifier.size(20.dp))
                Text(t("Umpan emas didapat dari tantangan harian."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}


