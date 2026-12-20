package com.example.codefishing.ui.theme

import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.codefishing.core.data.LocalEfekVisual
import com.example.codefishing.core.data.hemat

/**
 * Token gerak aplikasi.
 *
 * Semua durasi dan kurva transisi diambil dari sini supaya irama antarlayar terasa satu sistem,
 * bukan kumpulan animasi yang masing-masing punya durasi sendiri. Nilainya sengaja pendek:
 * di HP kelas bawah, animasi 300-400 ms membuat transisi terasa "berat" karena setiap frame
 * harus digambar dua kali (layar lama + layar baru).
 */
object Gerak {
    /** Ketukan tombol dan umpan balik sentuh. */
    const val SENTUH = 120

    /** Perpindahan layar, munculnya kartu, perubahan isi. */
    const val PINDAH = 220

    /** Elemen yang butuh kesan "melayang" (lembar, dialog, banner). */
    const val LEMBUT = 320

    /** Jeda antaritem pada animasi bertahap. */
    const val JEDA_ITEM = 45

    val masuk = tween<Float>(PINDAH, easing = LinearOutSlowInEasing)
    val keluar = tween<Float>(SENTUH, easing = FastOutLinearInEasing)
    val melayang = tween<Float>(LEMBUT, easing = LinearOutSlowInEasing)

    /** Pegas untuk posisi/ukuran yang harus terasa hidup tapi tidak memantul berlebihan. */
    fun <T> pegas() = spring<T>(
        dampingRatio = 0.78f,
        stiffness = Spring.StiffnessMediumLow,
    )
}

/**
 * Skala saat ditekan, dipakai bersama [InteractionSource] milik komponen yang bisa diklik.
 *
 * Umpan balik ini dijalankan di fase gambar (`graphicsLayer`), bukan dengan mengubah ukuran
 * layout: tidak ada pengukuran ulang, jadi menekan tombol tidak memicu reflow.
 */
@Composable
fun skalaTekan(interaction: InteractionSource, skala: Float = 0.965f): Float {
    val hemat = LocalEfekVisual.current.hemat
    val ditekan by interaction.collectIsPressedAsState()
    val nilai by animateFloatAsState(
        targetValue = if (ditekan && !hemat) skala else 1f,
        animationSpec = if (hemat) tween(0) else spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessHigh),
        label = "skala-tekan",
    )
    return nilai
}

/**
 * Animasi masuk bertahap: naik sedikit, mengecil lalu mengembang, sambil memudar.
 *
 * Dipakai pada daftar kartu agar layar tidak "muncul sekaligus". [indeks] menggeser waktu mulai
 * sehingga item kedua dan seterusnya menyusul. Di mode Hemat animasi dilewati sama sekali supaya
 * daftar panjang tidak memaksa puluhan layer baru dibuat berbarengan.
 */
fun Modifier.masuk(
    indeks: Int = 0,
    jarak: Dp = 14.dp,
    durasi: Int = Gerak.PINDAH,
): Modifier = composed {
    val hemat = LocalEfekVisual.current.hemat
    if (hemat) return@composed this
    var aktif by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { aktif = true }
    val p by animateFloatAsState(
        targetValue = if (aktif) 1f else 0f,
        animationSpec = tween(
            durationMillis = durasi,
            delayMillis = indeks * Gerak.JEDA_ITEM,
            easing = LinearOutSlowInEasing,
        ),
        label = "masuk-$indeks",
    )
    if (p >= 1f) return@composed this
    graphicsLayer {
        alpha = p
        translationY = (1f - p) * jarak.toPx()
        val s = 0.96f + 0.04f * p
        scaleX = s
        scaleY = s
    }
}

/**
 * Versi [masuk] untuk item daftar yang didaur ulang (LazyColumn/LazyVerticalGrid).
 *
 * Animasi masuk hanya dijalankan sekali per [kunci]: kunci yang sudah tercatat di [sudah]
 * (MutableSet yang dipegang pemanggil selama layar hidup) tidak dianimasikan lagi saat item
 * keluar-masuk komposisi karena digulir. Di mode Hemat animasi dilewati dan kunci tidak dicatat.
 */
fun Modifier.masukSekali(
    sudah: MutableSet<Any>,
    kunci: Any,
    indeks: Int = 0,
    jarak: Dp = 14.dp,
    durasi: Int = Gerak.PINDAH,
): Modifier = composed {
    val hemat = LocalEfekVisual.current.hemat
    if (hemat) return@composed this
    val baru = remember(kunci) { sudah.add(kunci) }
    if (!baru) return@composed this
    var aktif by remember(kunci) { mutableStateOf(false) }
    LaunchedEffect(kunci) { aktif = true }
    val p by animateFloatAsState(
        targetValue = if (aktif) 1f else 0f,
        animationSpec = tween(
            durationMillis = durasi,
            delayMillis = (indeks % 8) * Gerak.JEDA_ITEM,
            easing = LinearOutSlowInEasing,
        ),
        label = "masuk-sekali",
    )
    if (p >= 1f) return@composed this
    graphicsLayer {
        alpha = p
        translationY = (1f - p) * jarak.toPx()
        val s = 0.96f + 0.04f * p
        scaleX = s
        scaleY = s
    }
}

/**
 * Denyut halus untuk elemen yang perlu terasa hidup (ikon hadiah, lencana baru).
 * Nilainya dibaca di fase gambar sehingga tidak ada rekomposisi.
 */
@Composable
fun denyutLembut(aktif: Boolean = true): Float {
    val hemat = LocalEfekVisual.current.hemat
    if (hemat || !aktif) return 1f
    val transisi = androidx.compose.animation.core.rememberInfiniteTransition(label = "denyut")
    val nilai by transisi.animateFloat(
        initialValue = 1f,
        targetValue = 1.045f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            animation = tween(1800, easing = LinearOutSlowInEasing),
            repeatMode = androidx.compose.animation.core.RepeatMode.Reverse,
        ),
        label = "denyut-nilai",
    )
    return nilai
}
