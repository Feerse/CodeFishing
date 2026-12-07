package com.example.codefishing.frontend.panduan

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.codefishing.R
import com.example.codefishing.core.TagUji
import com.example.codefishing.core.data.LocalEfekVisual
import com.example.codefishing.core.data.hemat
import com.example.codefishing.core.i18n.t
import com.example.codefishing.frontend.components.Gambar
import com.example.codefishing.frontend.components.Kartu
import com.example.codefishing.frontend.components.TombolSekunder
import com.example.codefishing.frontend.components.TombolUtama
import com.example.codefishing.ui.theme.LocalWarna

/**
 * Rasio lebar:tinggi aset maskot yang sudah dipangkas bingkai transparannya. Dipakai pemanggil
 * untuk menghitung ukuran karakter tanpa membuat gambarnya gepeng.
 */
internal const val RASIO_NAKHODA = 390f / 536f

/**
 * Nakhoda versi besar yang mengisi satu sisi layar, bukan ikon kecil di dalam kartu.
 *
 * Karakter masuk dengan geser halus dari sisi tempat ia berdiri (kiri/kanan), lalu mengambang
 * naik-turun pelan seperti sedang berbicara. Di mode Hemat semua gerak dimatikan supaya tidak
 * menambah beban render.
 */
@Composable
fun PanduanNakhoda(
    modifier: Modifier = Modifier,
    sisiKanan: Boolean = true,
) {
    val aksen = MaterialTheme.colorScheme.primary
    val hemat = LocalEfekVisual.current.hemat

    val goyang: Float = if (hemat) {
        0f
    } else {
        val transisi = rememberInfiniteTransition(label = "nakhoda-bicara")
        val nilai by transisi.animateFloat(
            initialValue = -3f,
            targetValue = 3f,
            animationSpec = infiniteRepeatable(
                tween(2600, easing = FastOutSlowInEasing),
                RepeatMode.Reverse,
            ),
            label = "nakhoda-goyang",
        )
        nilai
    }

    // Dipakai bersama `key(langkah)` di pemanggil: tiap halaman baru membuat Animatable ini
    // mulai dari nol lagi, jadi karakter selalu "masuk" dari sisinya saat ganti langkah.
    val masuk = remember { Animatable(if (hemat) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!hemat) masuk.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
    }

    val arah = if (sisiKanan) 1f else -1f
    Box(modifier, contentAlignment = Alignment.Center) {
        // Halo lembut memisahkan karakter dari skrim gelap tanpa menambah bentuk keras.
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = 0.55f * masuk.value
                    val skala = 0.90f + 0.10f * masuk.value
                    scaleX = skala
                    scaleY = skala
                }
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            aksen.copy(alpha = 0.30f),
                            aksen.copy(alpha = 0.10f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        Gambar(
            R.drawable.nelayan_nakhoda,
            null,
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationY = goyang.dp.toPx()
                    translationX = (1f - masuk.value) * 70f * arah
                    alpha = 0.20f + 0.80f * masuk.value
                },
        )
    }
}

/**
 * Panel ucapan Nakhoda: nama, judul, isi, titik langkah, dan dua tombol.
 *
 * Sengaja ringkas dan selebar layar supaya karakter di atasnya tetap terlihat besar. Panel ini
 * bisa ditambatkan di atas atau di bawah karakter oleh [PanduanHomeOverlay].
 */
@Composable
fun PanduanDialog(
    judul: String,
    pesan: String,
    langkah: Int,
    jumlah: Int,
    teksAksi: String,
    tagAksi: String,
    onAksi: () -> Unit,
    onLewati: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val warna = LocalWarna.current
    val aksen = MaterialTheme.colorScheme.primary

    Kartu(
        modifier = modifier.testTag(TagUji.PANDUAN_KARTU),
        warna = warna.kartuTinggi,
        warnaGaris = aksen.copy(alpha = 0.55f),
        tebalGaris = 1.5.dp,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(aksen.copy(alpha = 0.16f))
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                    ) {
                        Text(
                            t("Nakhoda"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        repeat(jumlah) { n ->
                            Box(
                                Modifier
                                    .size(if (n == langkah) 8.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (n == langkah) aksen else warna.garis),
                            )
                        }
                    }
                }
                Text(
                    t("Langkah {} dari {}", langkah + 1, jumlah),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Column(
                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    t(judul),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    t(pesan),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TombolSekunder(
                    teks = t("Lewati"),
                    onClick = onLewati,
                    modifier = Modifier
                        .weight(1f)
                        .testTag(TagUji.PANDUAN_LEWATI),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                )
                TombolUtama(
                    teks = teksAksi,
                    onClick = onAksi,
                    modifier = Modifier
                        .weight(1f)
                        .testTag(tagAksi),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                )
            }
        }
    }
}
