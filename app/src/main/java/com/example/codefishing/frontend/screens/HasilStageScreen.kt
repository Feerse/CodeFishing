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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.codefishing.core.LocalContainer
import com.example.codefishing.core.audio.Sfx
import com.example.codefishing.core.data.HasilStageData
import com.example.codefishing.core.data.formatKailSetengah
import com.example.codefishing.core.db.StageEntity
import com.example.codefishing.core.i18n.t
import com.example.codefishing.core.nav.AppNavigator
import com.example.codefishing.core.nav.Screen
import com.example.codefishing.frontend.components.gambarIkanKecil
import com.example.codefishing.frontend.components.GambarKontras
import com.example.codefishing.frontend.components.AuraIkan
import com.example.codefishing.frontend.components.Bintang
import com.example.codefishing.frontend.components.ChipTier
import com.example.codefishing.core.art.Art
import com.example.codefishing.frontend.components.Gambar
import com.example.codefishing.frontend.components.Kartu
import com.example.codefishing.frontend.components.LabelNilai
import com.example.codefishing.frontend.components.Memuat
import com.example.codefishing.frontend.components.TombolSekunder
import com.example.codefishing.frontend.components.TombolUtama
import com.example.codefishing.frontend.components.gambarIkan
import com.example.codefishing.frontend.peta.AturanBerlayarStage
import com.example.codefishing.frontend.peta.PermintaanBerlayar
import com.example.codefishing.pemula.AksesSandbox
import com.example.codefishing.ui.theme.LocalWarna

@Composable
fun HasilStageScreen(
    nav: AppNavigator,
    padding: PaddingValues,
    onBerlayar: (PermintaanBerlayar) -> Unit,
) {
    val c = LocalContainer.current
    val warna = LocalWarna.current
    val stageId = nav.current.stage.takeIf { it > 0 } ?: 1
    val hasil = c.game.hasilStageTerakhir?.takeIf { it.stage.id == stageId }
    val fallback by produceState<StageEntity?>(null, stageId, hasil) {
        value = c.game.stageById(stageId)
    }
    val stage = hasil?.stage ?: fallback

    if (stage == null) {
        Memuat(padding)
        return
    }

    val statistik by c.game.observeStatistik().collectAsState(null)
    val sandboxTerbuka = AksesSandbox.terbuka(
        pengalaman = c.progress.pengalamanPython,
        selesai = statistik?.stage_selesai ?: 0,
        dibukaManual = c.progress.sandboxDibukaManual,
    )
    // Banner hanya sekali per pemasangan: setelah ditampilkan, status disimpan agar tidak
    // menghalangi hasil stage berikutnya.
    val tampilkanBukaSandbox =
        hasil?.lulus == true && sandboxTerbuka && !c.progress.sandboxDiumumkan
    LaunchedEffect(tampilkanBukaSandbox) {
        if (tampilkanBukaSandbox) c.progress.sandboxDiumumkan = true
    }

    Box(
        Modifier
            .fillMaxSize()
            .padding(padding)
            .background(
                Brush.verticalGradient(
                    if (hasil?.lulus == true) listOf(warna.suksesLatar, warna.latarBawah)
                    else listOf(warna.bahayaLatar, warna.latarBawah),
                ),
            ),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            GambarKontras(
                when {
                    hasil?.lulus == true && stage.tipe == "boss" -> Art.trofi_boss
                    hasil?.lulus == true -> Art.medali_misi_selesai
                    else -> Art.kail_putus
                },
                t(if (hasil?.lulus == true) "Lulus" else "Belum lulus"),
                Modifier.size(104.dp),
            )
            Text(
                if (hasil?.lulus == true) {
                    t(if (stage.tipe == "boss") "Boss Dikalahkan!" else "Stage Selesai!")
                } else if (hasil == null) stage.nama else t("Belum Lulus"),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Text(stage.nama, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)

            if (tampilkanBukaSandbox) {
                Kartu(
                    Modifier.fillMaxWidth(),
                    warna = warna.kartuLembut,
                    warnaGaris = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            t("Mode Sandbox terbuka!"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                        Text(
                            t(
                                "Kamu sudah menyelesaikan {} stage belajar. Sekarang kamu bisa menulis program Python sendiri di tab Expert.",
                                AksesSandbox.SYARAT_STAGE,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TombolSekunder(
                            t("Coba Sandbox"),
                            onClick = {
                                c.audio.play(Sfx.Klik)
                                nav.resetTo(Screen.Sandbox)
                            },
                        )
                    }
                }
            }

            if (hasil != null) {
                Bintang(
                    if (hasil.lulus) if (hasil.sempurna) 3 else 2 else 0,
                    ukuran = 24,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    LabelNilai(t("Skor"), "${hasil.skor}%")
                    LabelNilai(t("Benar"), "${hasil.benar}/${hasil.total}")
                    LabelNilai("XP", "+${hasil.xpDidapat}")
                }
                if (hasil.pakanStandar > 0 || hasil.pakanPremium > 0) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (hasil.pakanStandar > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Gambar(Art.ikon_pakan_standar, null, Modifier.size(22.dp))
                                Text(
                                    t("+{} Pakan Standar", hasil.pakanStandar),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.tertiary,
                                )
                            }
                        }
                        if (hasil.pakanPremium > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Gambar(Art.ikon_pakan_premium, null, Modifier.size(22.dp))
                                Text(
                                    t("+{} Pakan Premium", hasil.pakanPremium),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.tertiary,
                                )
                            }
                        }
                    }
                }

                if (hasil.umpanTerpakaiSetengah > 0) {
                    Text(
                        t(
                            "Umpan −{} · {} jawaban salah",
                            formatKailSetengah(hasil.umpanTerpakaiSetengah),
                            (hasil.total - hasil.benar).coerceAtLeast(0),
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = warna.bahayaTeks,
                        textAlign = TextAlign.Center,
                    )
                }

                if (hasil.tangkapan != null) {
                    Kartu(Modifier.fillMaxWidth(), warna = warna.kartuLembut) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                t(
                                    when {
                                        hasil.naikTier -> "Ikan naik tier!"
                                        hasil.tangkapan.baru -> "Ikan baru masuk koleksi"
                                        else -> "Ikan target tertangkap"
                                    },
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                            AuraIkan(hasil.tangkapan.tier, Modifier.size(190.dp)) {
                                GambarKontras(gambarIkan(hasil.tangkapan.ikan.gambar), hasil.tangkapan.ikan.nama, Modifier.size(140.dp))
                            }
                            Text(hasil.tangkapan.ikan.nama, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                ChipTier(hasil.tangkapan.tier)
                                Text("${"%.1f".format(hasil.tangkapan.bobot)} kg", style = MaterialTheme.typography.labelLarge)
                                if (hasil.tangkapan.xpDidapat > 0) {
                                    Text("+${hasil.tangkapan.xpDidapat} XP", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }

                if (hasil.bonus.isNotEmpty()) {
                    Kartu(Modifier.fillMaxWidth(), warna = warna.peringatanLatar) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(t("Bonus combo"), style = MaterialTheme.typography.labelLarge, color = warna.peringatanTeks)
                            hasil.bonus.forEach { b ->
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    GambarKontras(gambarIkanKecil(b.ikan.gambar), b.ikan.nama, Modifier.size(44.dp))
                                    Text(b.ikan.nama, modifier = Modifier.weight(1f))
                                    ChipTier(b.tier)
                                }
                            }
                        }
                    }
                }

                if (hasil.sampingan.isNotEmpty()) {
                    Kartu(Modifier.fillMaxWidth(), warna = warna.kartuLembut) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                t("Tangkapan sampingan"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                            hasil.sampingan.forEach { s ->
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    GambarKontras(gambarIkanKecil(s.ikan.gambar), s.ikan.nama, Modifier.size(44.dp))
                                    Text(
                                        if (s.baru) t("{} · ikan baru", s.ikan.nama) else s.ikan.nama,
                                        modifier = Modifier.weight(1f),
                                    )
                                    ChipTier(s.tier)
                                }
                            }
                        }
                    }
                }

                if (hasil.rekorBaru) {
                    Text(t("Rekor baru!"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.tertiary)
                }
            } else {
                Text(
                    t("Skor terbaik stage ini belum tersedia. Selesaikan kuis untuk melihat hasil lengkap."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }

            if (hasil?.lulus == true && hasil.stageBerikut != null) {
                TombolUtama(
                    teks = t(if (hasil.stageBerikutBoss) "Menuju Boss" else "Stage Berikutnya"),
                    onClick = {
                        c.audio.play(Sfx.KlikUtama)
                        val tujuan = AturanBerlayarStage.tujuan(
                            dariNomor = hasil.stage.nomor,
                            keNomor = hasil.stageBerikut,
                            keNama = hasil.stageBerikutData?.nama,
                            keBoss = hasil.stageBerikutBoss,
                        )
                        if (tujuan != null) {
                            onBerlayar(tujuan)
                        } else {
                            // Cadangan bila data stage tujuan tidak tersedia (mis. hasil lama).
                            nav.replace(
                                if (hasil.stageBerikutBoss) Screen.Boss else Screen.Materi,
                                hasil.stageBerikut,
                            )
                        }
                    },
                )
            } else if (hasil != null && !hasil.lulus) {
                TombolUtama(
                    teks = t("Coba Lagi"),
                    onClick = {
                        c.audio.play(Sfx.Klik)
                        nav.replace(Screen.Materi, stage.id)
                    },
                )
            }
            TombolSekunder(t("Kembali ke Peta"), onClick = {
                c.audio.play(Sfx.Klik)
                nav.resetTo(Screen.Peta)
            })
            Spacer(Modifier.height(8.dp))
        }
    }
}
