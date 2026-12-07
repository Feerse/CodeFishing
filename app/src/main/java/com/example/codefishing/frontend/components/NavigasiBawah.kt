package com.example.codefishing.frontend.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.codefishing.core.art.Art
import com.example.codefishing.core.data.LocalEfekVisual
import com.example.codefishing.core.data.hemat
import com.example.codefishing.core.i18n.t
import com.example.codefishing.core.nav.BottomItem
import com.example.codefishing.frontend.panduan.KunciPanduan
import com.example.codefishing.frontend.panduan.panduanAnchor
import com.example.codefishing.ui.theme.LocalWarna
import kotlin.math.roundToInt

/** Tinggi pill navigasi; cukup untuk ikon 26dp + label 9sp tanpa terasa sesak. */
private val TINGGI_NAV = 56.dp

/** Lebar maksimum pill; di tablet ia berhenti melebar dan tetap dipusatkan. */
private val LEBAR_MAKS_NAV = 480.dp

/**
 * Navigasi bawah berbentuk pill melayang dengan satu garis aksen yang meluncur ke tab aktif.
 *
 * Menggantikan `NavigationBar` Material: bar Material selebar layar dan menempel ke tepi bawah,
 * jadi ia terbaca sebagai bagian dari sistem, bukan bagian dari game. Pill ini memberi jarak dari
 * tepi layar, sudut penuh, dan satu-satunya elemen bergerak adalah garis penanda — sama seperti
 * referensi animasi toolbar yang dipakai desain.
 *
 * Tiga hal yang sengaja dibuat berbeda dari referensi:
 * - Garis memakai `warna.aksi` (koral) di kedua tema, bukan merah menyala, supaya identitas palet
 *   tidak pecah.
 * - Ikon tab aktif TIDAK diwarnai ulang. Ikonnya ilustrasi berwarna; menint-nya jadi siluet
 *   menghilangkan detail. Status aktif dibaca dari opacity (1,0 vs 0,55) dan garis penanda.
 * - Halo koral digambar sendiri dengan gradien radial, bukan `Modifier.shadow(spotColor = ...)`,
 *   karena bayangan berwarna baru tersedia sejak API 28 sedangkan `minSdk` aplikasi 26.
 *
 * @param aktif tab yang sedang dipilih; `null` berarti tidak ada tab tersorot.
 * @param gelap memilih set ikon terang/gelap. Palet diambil dari [LocalWarna].
 * @param terkunci tab yang isinya belum terbuka (mis. Expert sebelum Sandbox terbuka) sehingga
 *   perlu lencana gembok.
 */
@Composable
fun NavigasiBawah(
    aktif: BottomItem?,
    gelap: Boolean,
    onPilih: (BottomItem) -> Unit,
    modifier: Modifier = Modifier,
    terkunci: (BottomItem) -> Boolean = { false },
) {
    val warna = LocalWarna.current
    val hemat = LocalEfekVisual.current.hemat
    val item = BottomItem.entries
    val indeks = item.indexOf(aktif).coerceAtLeast(0)
    val bentuk = RoundedCornerShape(50)

    // Garis meluncur dengan spring, bukan tween: kurva referensi (overshoot 35%) memantul balik
    // sedikit di ujung, dan spring Compose memberi kesan itu tanpa perlu bezier kustom.
    val posisi by animateFloatAsState(
        targetValue = indeks.toFloat(),
        animationSpec = if (hemat) snap() else spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
        label = "navigasi-posisi",
    )

    Box(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            Modifier
                .fillMaxWidth()
                .widthIn(max = LEBAR_MAKS_NAV)
                .height(TINGGI_NAV)
                .panduanAnchor(KunciPanduan.BAWAH),
        ) {
            val lebarSel = maxWidth / item.size
            // Tema terang: pill putih di atas kertas krem butuh bayangan supaya terlihat melayang.
            // Tema gelap: kartu sudah kontras dengan latar, jadi tanpa bayangan seperti semula.
            val bayangan = if (gelap) {
                Modifier
            } else {
                Modifier.shadow(6.dp, bentuk, ambientColor = warna.bayangan, spotColor = warna.bayangan)
            }
            Box(
                Modifier
                    .matchParentSize()
                    .then(bayangan)
                    .clip(bentuk)
                    .background(warna.kartu)
                    .border(1.dp, warna.garis, bentuk),
            )
            // Lapisan isi dipotong ke bentuk pill. Penting untuk garis penanda: sudut atasnya
            // sengaja digambar di luar batas (y negatif) lalu terpotong, sehingga yang terlihat
            // hanya sudut bawah yang membulat — sama seperti garis di referensi.
            Box(Modifier.matchParentSize().clip(bentuk)) {
                Box(
                    Modifier
                        .offset { IntOffset((posisi * lebarSel.toPx()).roundToInt(), 0) }
                        .width(lebarSel)
                        .fillMaxHeight(),
                ) {
                    PenandaAktif(warna.aksi, hemat)
                }
                Row(Modifier.matchParentSize().selectableGroup()) {
                    item.forEach { tab ->
                        ItemNavigasi(
                            item = tab,
                            terpilih = tab == aktif,
                            gelap = gelap,
                            terkunci = terkunci(tab),
                            hemat = hemat,
                            onClick = { onPilih(tab) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Garis penanda + halo. Seluruh gambar diletakkan di dalam sel tab yang sedang aktif, jadi cukup
 * satu canvas untuk semua tab; saat tab berganti, hanya kotak pembungkusnya yang bergeser.
 */
@Composable
private fun PenandaAktif(aksen: Color, hemat: Boolean) {
    // Denyut halo dimatikan total di mode Hemat: transisi tak hingga tetap meminta frame baru
    // setiap detik walau nilainya tidak dibaca. Pola ini sama dengan jam ombak papan misi.
    val alfaHalo = if (hemat) {
        0.45f
    } else {
        val transisi = rememberInfiniteTransition(label = "navigasi-halo")
        val nilai by transisi.animateFloat(
            initialValue = 0.28f,
            targetValue = 0.55f,
            animationSpec = infiniteRepeatable(
                tween(2000, easing = FastOutSlowInEasing),
                RepeatMode.Reverse,
            ),
            label = "navigasi-halo-alfa",
        )
        nilai
    }
    Canvas(Modifier.fillMaxSize()) {
        val tengah = size.width / 2f
        val radiusHalo = 26.dp.toPx()
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(aksen.copy(alpha = alfaHalo), Color.Transparent),
                center = Offset(tengah, 1.dp.toPx()),
                radius = radiusHalo,
            ),
            radius = radiusHalo,
            center = Offset(tengah, 1.dp.toPx()),
        )
        // Tinggi total 7dp dengan sudut 4dp, digambar mulai 4dp di atas tepi pill: bagian atas
        // terpotong oleh clip induk, menyisakan 3dp dengan sudut bawah membulat.
        val radius = 4.dp.toPx()
        val setengahLebar = 11.dp.toPx()
        val atas = -radius
        val bawah = 3.dp.toPx()
        val path = Path().apply {
            addRoundRect(
                RoundRect(
                    left = tengah - setengahLebar,
                    top = atas,
                    right = tengah + setengahLebar,
                    bottom = bawah,
                    cornerRadius = CornerRadius(radius, radius),
                ),
            )
        }
        drawPath(path, aksen)
    }
}

@Composable
private fun ItemNavigasi(
    item: BottomItem,
    terpilih: Boolean,
    gelap: Boolean,
    terkunci: Boolean,
    hemat: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val warna = LocalWarna.current
    // Ikon tab aktif membesar sedikit: gerak kecil ini yang membuat perpindahan tab terasa
    // "mengunci" ke tujuan, tanpa perlu mengganti warna ilustrasi.
    val skala by animateFloatAsState(
        targetValue = if (terpilih) 1.10f else 1f,
        animationSpec = if (hemat) {
            snap()
        } else {
            spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium)
        },
        label = "ikon-navigasi",
    )
    Column(
        modifier
            .fillMaxHeight()
            .testTag("nav_${item.name.lowercase()}")
            .selectable(selected = terpilih, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box {
            Gambar(
                if (gelap) item.ikon else item.ikonTerang,
                null,
                Modifier
                    .size(26.dp)
                    .graphicsLayer {
                        scaleX = skala
                        scaleY = skala
                    }
                    .alpha(if (terpilih) 1f else 0.55f),
            )
            // Tab Expert tetap bisa dibuka untuk melihat syaratnya, tapi lencana gembok menjelaskan
            // kenapa isinya belum bisa dipakai.
            if (terkunci) {
                Box(
                    Modifier
                        .align(Alignment.BottomEnd)
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(warna.kartu),
                    contentAlignment = Alignment.Center,
                ) {
                    Gambar(Art.node_terkunci, t("Terkunci"), Modifier.size(11.dp))
                }
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            t(item.label),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 11.sp),
            // Tab aktif memakai primary: di tema terang koral mentah (#F26A2E) hanya 3,05:1 di
            // atas putih, sedangkan primary (#B23A0A) 6,0:1. Di tema gelap primary tetap koral.
            color = if (terpilih) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
