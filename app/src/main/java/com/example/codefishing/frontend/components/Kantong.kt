package com.example.codefishing.frontend.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.codefishing.core.LocalContainer
import com.example.codefishing.core.art.Art
import com.example.codefishing.core.data.Ekonomi
import com.example.codefishing.core.data.IkanMati
import com.example.codefishing.core.data.LocalEfekVisual
import com.example.codefishing.core.data.formatWaktu
import com.example.codefishing.core.data.hemat
import com.example.codefishing.core.i18n.t
import com.example.codefishing.ui.theme.LocalWarna
import com.example.codefishing.ui.theme.skalaTekan
import kotlinx.coroutines.delay

/** Angka dengan pemisah ribuan titik, mis. 12500 -> "12.500". */
fun formatAngka(n: Int): String {
    val negatif = n < 0
    val digit = kotlin.math.abs(n.toLong()).toString()
    val hasil = StringBuilder()
    for ((i, c) in digit.withIndex()) {
        if (i > 0 && (digit.length - i) % 3 == 0) hasil.append('.')
        hasil.append(c)
    }
    return if (negatif) "-$hasil" else hasil.toString()
}

/** Isi kantong pemain: koin dan stok pakan, untuk [ChipKantong]. */
@Immutable
data class KantongState(
    val koin: Int = 0,
    val pakanStandar: Int = 0,
    val pakanPremium: Int = 0,
)

/**
 * Amati koin + inventaris pakan. Flow diingat per container supaya tidak ada flow baru yang
 * dibuat di tiap rekomposisi.
 */
@Composable
fun rememberKantong(): KantongState {
    val c = LocalContainer.current
    val koinFlow = remember(c) { c.game.observeKoin() }
    val invFlow = remember(c) { c.game.observeInventaris() }
    val koin by koinFlow.collectAsState(0)
    val inv by invFlow.collectAsState(emptyMap())
    return KantongState(
        koin = koin,
        pakanStandar = inv[Ekonomi.ITEM_PAKAN_STANDAR] ?: 0,
        pakanPremium = inv[Ekonomi.ITEM_PAKAN_PREMIUM] ?: 0,
    )
}

/**
 * Angka yang bergulir naik/turun saat nilainya berubah. Pergeseran hanya mengubah properti
 * `graphicsLayer` (alpha + translationY) yang nilainya dibaca di lambda fase gambar, jadi tidak
 * ada rekomposisi per frame. Di mode Hemat angka langsung berganti tanpa animasi.
 */
@Composable
fun AngkaBergulir(
    nilai: Int,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.labelLarge,
    warna: Color = MaterialTheme.colorScheme.onSurface,
) {
    val hemat = LocalEfekVisual.current.hemat
    var sekarang by remember { mutableIntStateOf(nilai) }
    var sebelumnya by remember { mutableIntStateOf(nilai) }
    val p = remember { Animatable(1f) }
    LaunchedEffect(nilai) {
        if (nilai == sekarang) return@LaunchedEffect
        if (hemat) {
            sekarang = nilai
            sebelumnya = nilai
            return@LaunchedEffect
        }
        p.snapTo(0f)
        sebelumnya = sekarang
        sekarang = nilai
        p.animateTo(1f, tween(durationMillis = 280, easing = LinearOutSlowInEasing))
        sebelumnya = sekarang
    }
    Box(modifier) {
        if (sebelumnya != sekarang) {
            Text(
                formatAngka(sebelumnya),
                style = style,
                color = warna,
                maxLines = 1,
                modifier = Modifier.graphicsLayer {
                    alpha = 1f - p.value
                    translationY = -p.value * size.height
                },
            )
            Text(
                formatAngka(sekarang),
                style = style,
                color = warna,
                maxLines = 1,
                modifier = Modifier.graphicsLayer {
                    alpha = p.value
                    translationY = (1f - p.value) * size.height
                },
            )
        } else {
            Text(formatAngka(sekarang), style = style, color = warna, maxLines = 1)
        }
    }
}

/**
 * Pil kantong pemain: [ikon koin + angka][ikon pakan standar ×n][ikon premium ×n bila > 0].
 * Ketuk untuk membuka Toko. Angka bergulir menghormati level efek visual (hemat = tanpa animasi).
 */
@Composable
fun ChipKantong(
    kantong: KantongState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val warna = LocalWarna.current
    val interaksi = remember { MutableInteractionSource() }
    val skala = skalaTekan(interaksi)
    val bentuk = RoundedCornerShape(50)
    val deskripsi = if (kantong.pakanPremium > 0) {
        t(
            "Kantong: {} koin · {} pakan standar · {} pakan premium",
            formatAngka(kantong.koin),
            formatAngka(kantong.pakanStandar),
            formatAngka(kantong.pakanPremium),
        )
    } else {
        t(
            "Kantong: {} koin · {} pakan standar",
            formatAngka(kantong.koin),
            formatAngka(kantong.pakanStandar),
        )
    }
    Row(
        modifier
            .graphicsLayer {
                scaleX = skala
                scaleY = skala
            }
            .clip(bentuk)
            .background(warna.kartu)
            .border(1.dp, warna.garis, bentuk)
            .clickable(
                interactionSource = interaksi,
                indication = LocalIndication.current,
                role = Role.Button,
                onClickLabel = t("Buka Toko"),
                onClick = onClick,
            )
            .semantics(mergeDescendants = true) { contentDescription = deskripsi }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Gambar(Art.ikon_koin, null, Modifier.size(20.dp))
        AngkaBergulir(kantong.koin, style = MaterialTheme.typography.labelLarge, warna = MaterialTheme.colorScheme.onSurface)
        PemisahKantong()
        Gambar(Art.ikon_pakan_standar, null, Modifier.size(20.dp))
        Text("×", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        AngkaBergulir(kantong.pakanStandar, style = MaterialTheme.typography.labelLarge, warna = MaterialTheme.colorScheme.onSurface)
        if (kantong.pakanPremium > 0) {
            PemisahKantong()
            Gambar(Art.ikon_pakan_premium, null, Modifier.size(20.dp))
            Text("×", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            AngkaBergulir(kantong.pakanPremium, style = MaterialTheme.typography.labelLarge, warna = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun PemisahKantong() {
    Box(
        Modifier
            .padding(horizontal = 2.dp)
            .width(1.dp)
            .height(14.dp)
            .background(LocalWarna.current.garis),
    )
}

/**
 * Laporan ikan yang mati kelaparan saat pemain masuk Akuarium: gambar, nama/spesies, waktu
 * kematian, penjelasan bahwa stok koleksi tetap ada, dan batas akhir karantina spesiesnya.
 * Daftar bisa digulir bila ikan yang mati banyak.
 */
@Composable
fun DialogIkanMati(mati: List<IkanMati>, onTutup: () -> Unit) {
    if (mati.isEmpty()) return
    val warna = LocalWarna.current
    AlertDialog(
        onDismissRequest = onTutup,
        containerColor = warna.kartuTinggi,
        title = {
            Text(
                if (mati.size == 1) t("Seekor ikan mati") else t("{} ikan mati", mati.size),
            )
        },
        text = {
            Column(
                Modifier
                    .heightIn(max = 430.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                mati.forEach { m ->
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        GambarKontras(
                            gambarIkanKecil(m.gambar),
                            m.nama,
                            Modifier.size(52.dp),
                        )
                        Column(
                            Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                m.nama,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            if (m.nama != m.spesies) {
                                Text(
                                    m.spesies,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                t("Mati kelaparan {}", formatWaktu(m.matiPada)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                            Text(
                                t("Boleh ditambahkan lagi mulai {}", formatWaktu(m.karantinaSampai)),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Text(
                    t(
                        "Ikan dikeluarkan dari akuarium, tetapi stoknya tetap tersimpan di Koleksi. " +
                            "Spesies yang sama baru bisa ditambahkan lagi setelah masa karantina berakhir.",
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
                Text(
                    t("Beri makan ikan secara rutin sebelum kenyangnya habis, atau beli pakan di Toko."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onTutup) { Text(t("Mengerti")) }
        },
    )
}

/** Toast singkat dalam aplikasi (2,8 detik) untuk pesan hasil aksi. */
@Composable
fun ToastPesan(pesan: String?, onHabis: () -> Unit, modifier: Modifier = Modifier) {
    if (pesan == null) return
    LaunchedEffect(pesan) {
        delay(2_800)
        onHabis()
    }
    Box(modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
        Text(
            pesan,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.inverseOnSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .background(MaterialTheme.colorScheme.inverseSurface, RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp, vertical = 10.dp),
        )
    }
}
