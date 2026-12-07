package com.example.codefishing.frontend.panduan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.codefishing.core.TagUji
import com.example.codefishing.core.i18n.t
import com.example.codefishing.frontend.components.Kartu
import com.example.codefishing.frontend.components.TombolSekunder
import com.example.codefishing.frontend.components.TombolUtama
import com.example.codefishing.ui.theme.LocalWarna

/**
 * Kartu ucapan panduan: nama pembicara, titik langkah, judul, isi, dan dua tombol.
 *
 * Sengaja ringkas supaya tidak menutupi tombol yang sedang disorot di belakangnya. Kartu ini
 * ditambatkan ke sisi layar yang lapang oleh [PanduanHomeOverlay].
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
