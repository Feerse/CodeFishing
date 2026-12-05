package com.example.codefishing.frontend.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.codefishing.core.LocalContainer
import com.example.codefishing.core.art.Art
import com.example.codefishing.core.audio.Sfx
import com.example.codefishing.core.data.UmpanUi
import com.example.codefishing.core.data.formatDurasi
import com.example.codefishing.core.data.formatHitungMundur
import com.example.codefishing.core.i18n.t
import com.example.codefishing.frontend.components.Gambar
import com.example.codefishing.frontend.components.IndikatorUmpan
import com.example.codefishing.frontend.components.Kartu
import com.example.codefishing.frontend.components.TombolSekunder
import com.example.codefishing.frontend.components.TombolUtama
import com.example.codefishing.ui.theme.LocalWarna
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Overlay saat kail habis di tengah kuis. Stage sudah dicatat gagal oleh pemanggil; overlay
 * hanya menampilkan hitung mundur, opsi tukar umpan emas, dan jalan keluar.
 */
@Composable
fun KailHabisOverlay(
    namaStage: String,
    benar: Int,
    total: Int,
    onCobaLagi: () -> Unit,
    onKembali: () -> Unit,
) {
    val c = LocalContainer.current
    val warna = LocalWarna.current
    val scope = rememberCoroutineScope()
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

    val sisa = umpan?.sisaSetengah ?: 0
    val maksSetengah = (umpan?.maks ?: 5) * 2

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(warna.bahayaLatar, warna.latarBawah)))
                .padding(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            Kartu(Modifier.fillMaxWidth(), warna = warna.kartu) {
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Gambar(Art.ikon_umpan_habis, t("Kail habis"), Modifier.size(84.dp))
                    Text(
                        t("Kail habis!"),
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        t("Stage {} gagal. Kamu harus mengulang dari soal pertama.", namaStage),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        t("Benar {} dari {}", benar, total),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (sisa < maksSetengah) {
                        Text(
                            t("½ kail berikutnya: {}", formatHitungMundur(umpan?.sisaMs ?: 0)),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            t("Semua penuh: {}", formatDurasi(umpan?.sisaMsPenuh ?: 0)),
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
                    IndikatorUmpan(
                        sisaSetengah = sisa,
                        maks = umpan?.maks ?: 5,
                        intervalMenit = umpan?.intervalMenit ?: 15,
                        onMuat = { c.game.muatUmpan() },
                    )
                    TombolUtama(
                        t("Coba Lagi"),
                        onClick = onCobaLagi,
                        enabled = sisa > 0,
                    )
                    if (sisa < maksSetengah && emas > 0) {
                        TombolSekunder(t("Tukar 1 umpan emas"), {
                            c.audio.play(Sfx.Benar)
                            scope.launch {
                                if (c.game.tukarUmpanEmas()) versi++
                            }
                        })
                    }
                    TombolSekunder(t("Kembali ke Peta"), onClick = onKembali)
                }
            }
        }
    }
}
