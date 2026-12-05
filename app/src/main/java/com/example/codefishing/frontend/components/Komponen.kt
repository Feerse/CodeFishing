package com.example.codefishing.frontend.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.LocalIndication
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.remember
import androidx.compose.runtime.produceState
import androidx.compose.runtime.getValue
import com.example.codefishing.core.art.Art
import com.example.codefishing.core.data.UmpanUi
import com.example.codefishing.core.data.formatDurasi
import com.example.codefishing.core.data.formatHitungMundur
import com.example.codefishing.core.data.formatKailSetengah
import com.example.codefishing.core.i18n.t
import com.example.codefishing.ui.theme.LocalWarna
import com.example.codefishing.ui.theme.skalaTekan

/**
 * Gambar dari katalog aset. Isi [deskripsi] dengan teks pembaca layar, atau null bila hanya hiasan.
 * [blendMode] dipakai bersama [warna]; `Modulate` menggelapkan tanpa menghapus bayangan aset.
 */
@Composable
fun Gambar(
    @DrawableRes id: Int,
    deskripsi: String?,
    modifier: Modifier = Modifier,
    skala: ContentScale = ContentScale.Fit,
    warna: Color? = null,
    blendMode: BlendMode = BlendMode.SrcIn,
) {
    val filter = warna?.let { ColorFilter.tint(it, blendMode) }
    // Bitmap diambil dari CacheGambar: didekode sekali lalu dipakai ulang di semua layar, bukan
    // didekode ulang di thread utama tiap layar dibuka (painterResource tidak menyimpan hasilnya).
    val context = LocalContext.current
    val bitmap = remember(id) { CacheGambar.ambil(context, id) }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = deskripsi,
            modifier = modifier,
            contentScale = skala,
            colorFilter = filter,
        )
    } else {
        Image(
            painterResource(id),
            contentDescription = deskripsi,
            modifier = modifier,
            contentScale = skala,
            colorFilter = filter,
        )
    }
}

/**
 * Gambar yang tetap tegas di tema terang. Aset ikan dan benda berwarna pucat (teri, bandeng,
 * albatros, gunung es, kail putus, dst.) dibuat untuk latar gelap dan menyatu dengan latar terang.
 * Di tema terang gambar diberi kontur gelap tipis dan bayangan lembut sehingga kontrasnya setara
 * tema gelap. Kontur dibuat sekali di thread latar ([CacheGambar.buatKontur]) lalu disimpan; selama
 * belum siap gambar polos yang tampil. Di tema gelap perilakunya sama persis dengan [Gambar].
 * Ketebalan kontur mengikuti ukuran gambar (±1,4% sisi terpanjang), jadi tampil ±1,4-2 dp.
 */
@Composable
fun GambarKontras(
    @DrawableRes id: Int,
    deskripsi: String?,
    modifier: Modifier = Modifier,
    skala: ContentScale = ContentScale.Fit,
) {
    if (LocalWarna.current.gelap) {
        Gambar(id, deskripsi, modifier, skala)
        return
    }
    val context = LocalContext.current
    // Nilai state harus selalu diambil ulang untuk [id] terbaru. `produceState` menyimpan state-nya
    // walau kunci berganti, jadi pola "hanya hitung bila value == null" membuat gambar lama tertinggal:
    // ikon chip peta tetap menampilkan ikon peta sebelumnya setelah peta berganti.
    val kontur by produceState(CacheGambar.daptKontur(id), id) {
        value = CacheGambar.daptKontur(id)
            ?: withContext(Dispatchers.Default) { CacheGambar.buatKontur(context, id) }
    }
    val k = kontur
    if (k == null) {
        Gambar(id, deskripsi, modifier, skala)
    } else {
        Image(
            bitmap = k.bitmap,
            contentDescription = deskripsi,
            // Bitmap berkontur lebih besar karena bantalan; diskalakan agar ikan tetap seukuran semula.
            modifier = modifier.graphicsLayer {
                scaleX = k.skala
                scaleY = k.skala
            },
            contentScale = skala,
        )
    }
}

/**
 * Indikator umpan di toolbar layar Mode Belajar.
 *
 * [sisaSetengah] memakai satuan setengah kail. Setiap ikon menampung dua setengah kail, jadi
 * kail penuh tampil utuh, sisa setengah tampil dengan separuh visual menghitam, dan kail habis
 * tampil kosong. Mengetuk indikator membuka ringkasan waktu pemulihan.
 */
@Composable
fun IndikatorUmpan(
    sisaSetengah: Int,
    maks: Int = 5,
    intervalMenit: Int = 15,
    onMuat: (suspend () -> UmpanUi)? = null,
) {
    val gelap = LocalWarna.current.gelap
    var terbuka by remember { mutableStateOf(false) }
    var ui by remember { mutableStateOf<UmpanUi?>(null) }
    LaunchedEffect(terbuka, onMuat) {
        if (terbuka && onMuat != null) {
            while (true) {
                ui = onMuat()
                delay(1000)
            }
        }
    }
    val sisa = if (terbuka) ui?.sisaSetengah ?: sisaSetengah else sisaSetengah
    val maksTampil = if (terbuka) ui?.maks ?: maks else maks
    val interval = if (terbuka) ui?.intervalMenit ?: intervalMenit else intervalMenit
    val deskripsiKail = t("Kail {} dari {}", formatKailSetengah(sisa), maksTampil)
    Box {
        Row(
            Modifier
                .clip(RoundedCornerShape(50))
                .clickable { terbuka = true }
                .padding(horizontal = 6.dp, vertical = 6.dp)
                .semantics {
                    contentDescription = deskripsiKail
                },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            repeat(maksTampil) { i ->
                val isi = sisa - i * 2
                when {
                    isi >= 2 -> Gambar(
                        if (gelap) Art.umpan_penuh else Art.umpan_penuh_terang,
                        t("Umpan terisi"),
                        Modifier.size(18.dp),
                    )
                    isi == 1 -> IkonUmpanSetengah(gelap)
                    else -> Gambar(
                        if (gelap) Art.umpan_kosong else Art.umpan_kosong_terang,
                        t("Umpan kosong"),
                        Modifier.size(18.dp),
                    )
                }
            }
            Text(
                "${formatKailSetengah(sisa)}/$maksTampil",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
        DropdownMenu(expanded = terbuka, onDismissRequest = { terbuka = false }) {
            Column(
                Modifier
                    .widthIn(min = 230.dp)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    t("Kail {} dari {}", formatKailSetengah(sisa), maksTampil),
                    style = MaterialTheme.typography.titleSmall,
                )
                if (sisa >= maksTampil * 2) {
                    Text(
                        t("Kail penuh"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    BarisUmpan(
                        t("½ kail berikutnya"),
                        ui?.let { formatHitungMundur(it.sisaMs) } ?: "—",
                    )
                    BarisUmpan(t("1 kail penuh"), formatDurasi(interval * 60_000L))
                    BarisUmpan(
                        t("Semua penuh"),
                        ui?.let { formatDurasi(it.sisaMsPenuh) } ?: "—",
                    )
                }
            }
        }
    }
}

@Composable
private fun IkonUmpanSetengah(gelap: Boolean) {
    Box(Modifier.size(18.dp)) {
        Gambar(
            if (gelap) Art.umpan_kosong else Art.umpan_kosong_terang,
            null,
            Modifier.size(18.dp),
        )
        Gambar(
            if (gelap) Art.umpan_penuh else Art.umpan_penuh_terang,
            null,
            Modifier
                .size(18.dp)
                .drawWithContent {
                    clipRect(right = size.width * 0.5f) {
                        this@drawWithContent.drawContent()
                    }
                },
        )
        Box(
            Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .fillMaxWidth(0.5f)
                .background(Color.Black.copy(alpha = 0.38f)),
        )
    }
}

@Composable
private fun BarisUmpan(label: String, nilai: String) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            nilai,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
fun TombolUtama(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
) {
    // Tema gelap dan terang sama-sama memakai koral pekat sebagai isi tombol; di tema terang
    // teksnya tinta gelap supaya kontras tetap 5,5:1 tanpa mengorbankan warna khas aplikasi.
    //
    // Tombol digambar sendiri (bukan Button Material) supaya bisa memakai gradien tipis di isinya
    // dan mengecil sedikit saat ditekan. Skala itu dijalankan di fase gambar, jadi tidak ada
    // pengukuran ulang layout di tengah ketukan.
    val warna = LocalWarna.current
    val bentuk = RoundedCornerShape(16.dp)
    val interaksi = remember { MutableInteractionSource() }
    val skala = skalaTekan(interaksi)
    val isi = if (enabled) warna.diAksi else warna.diAksi.copy(alpha = 0.55f)
    Box(
        modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = skala
                scaleY = skala
            }
            .then(
                if (warna.gelap) {
                    Modifier.shadow(12.dp, bentuk, spotColor = warna.aksi.copy(alpha = 0.45f))
                } else {
                    Modifier.shadow(
                        elevation = 8.dp,
                        shape = bentuk,
                        ambientColor = warna.bayangan,
                        spotColor = warna.aksi.copy(alpha = 0.40f),
                    )
                },
            )
            .clip(bentuk)
            .background(
                Brush.verticalGradient(
                    listOf(
                        lerp(warna.aksi, Color.White, 0.16f),
                        warna.aksi,
                        lerp(warna.aksi, Color.Black, 0.10f),
                    ),
                ),
            )
            .clickable(
                interactionSource = interaksi,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .defaultMinSize(minHeight = 50.dp)
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            teks,
            style = MaterialTheme.typography.titleMedium,
            color = isi,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun TombolSekunder(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
) {
    val warna = LocalWarna.current
    val bentuk = RoundedCornerShape(16.dp)
    val interaksi = remember { MutableInteractionSource() }
    val skala = skalaTekan(interaksi)
    val garis = if (enabled) warna.garis else warna.garis.copy(alpha = 0.5f)
    Box(
        modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = skala
                scaleY = skala
            }
            .clip(bentuk)
            .background(warna.kartuLembut.copy(alpha = 0.55f), bentuk)
            .border(1.2.dp, garis, bentuk)
            .clickable(
                interactionSource = interaksi,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .defaultMinSize(minHeight = 50.dp)
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            teks,
            style = MaterialTheme.typography.titleMedium,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
