package com.example.codefishing.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.codefishing.core.data.LocalEfekVisual
import com.example.codefishing.core.data.ThemeMode
import com.example.codefishing.core.data.hemat
import kotlin.math.abs

private val SkemaGelap = darkColorScheme(
    primary = Primary,
    onPrimary = Color(0xFF06212B),
    primaryContainer = Color(0xFF4A2410),
    onPrimaryContainer = Color(0xFFFFD9C7),
    secondary = Tertiary,
    onSecondary = Neutral,
    secondaryContainer = Secondary,
    onSecondaryContainer = OnDark,
    tertiary = Tertiary,
    onTertiary = Neutral,
    background = Neutral,
    onBackground = OnDark,
    surface = Secondary,
    onSurface = OnDark,
    surfaceVariant = Secondary,
    onSurfaceVariant = OnDarkMuted,
    surfaceContainerLowest = Color(0xFF071923),
    surfaceContainerLow = Color(0xFF0B2432),
    surfaceContainer = Secondary,
    surfaceContainerHigh = Color(0xFF173F4E),
    surfaceContainerHighest = Color(0xFF1B4A5F),
    outline = Color(0xFF41616F),
    outlineVariant = Color(0xFF244754),
    inverseSurface = OnDark,
    inverseOnSurface = Neutral,
    error = ErrorRed,
    onError = Color(0xFF3A0A12),
)

private val SkemaTerang = lightColorScheme(
    primary = PrimaryLight,
    onPrimary = OnPrimaryLight,
    primaryContainer = Color(0xFFFFE2D3),
    onPrimaryContainer = Color(0xFF5A1A00),
    secondary = SecondaryLight,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCEEF3),
    onSecondaryContainer = Color(0xFF06282F),
    tertiary = TertiaryLight,
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD8F2E6),
    onTertiaryContainer = Color(0xFF04372A),
    background = NeutralLight,
    onBackground = OnLight,
    surface = Color(0xFFFFFFFF),
    onSurface = OnLight,
    surfaceVariant = Color(0xFFF5EAD8),
    onSurfaceVariant = OnLightMuted,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFCF6),
    surfaceContainer = Color(0xFFFBF3E4),
    surfaceContainerHigh = Color(0xFFF6EAD7),
    surfaceContainerHighest = Color(0xFFF0E0C8),
    outline = Color(0xFFC9B79B),
    outlineVariant = Color(0xFFE7D8BF),
    inverseSurface = Secondary,
    inverseOnSurface = OnDark,
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
)

val LocalWarna = staticCompositionLocalOf { WarnaGelap }

/** Campur skema Material pada fraksi 0..1 (0 = terang, 1 = gelap). */
private fun campurSkema(terang: ColorScheme, gelap: ColorScheme, f: Float): ColorScheme {
    if (f <= 0f) return terang
    if (f >= 1f) return gelap
    val dasar = if (f >= 0.5f) gelap else terang
    fun c(a: Color, b: Color): Color = lerp(a, b, f)
    return dasar.copy(
        primary = c(terang.primary, gelap.primary),
        onPrimary = c(terang.onPrimary, gelap.onPrimary),
        primaryContainer = c(terang.primaryContainer, gelap.primaryContainer),
        onPrimaryContainer = c(terang.onPrimaryContainer, gelap.onPrimaryContainer),
        secondary = c(terang.secondary, gelap.secondary),
        onSecondary = c(terang.onSecondary, gelap.onSecondary),
        secondaryContainer = c(terang.secondaryContainer, gelap.secondaryContainer),
        onSecondaryContainer = c(terang.onSecondaryContainer, gelap.onSecondaryContainer),
        tertiary = c(terang.tertiary, gelap.tertiary),
        onTertiary = c(terang.onTertiary, gelap.onTertiary),
        tertiaryContainer = c(terang.tertiaryContainer, gelap.tertiaryContainer),
        onTertiaryContainer = c(terang.onTertiaryContainer, gelap.onTertiaryContainer),
        background = c(terang.background, gelap.background),
        onBackground = c(terang.onBackground, gelap.onBackground),
        surface = c(terang.surface, gelap.surface),
        onSurface = c(terang.onSurface, gelap.onSurface),
        surfaceVariant = c(terang.surfaceVariant, gelap.surfaceVariant),
        onSurfaceVariant = c(terang.onSurfaceVariant, gelap.onSurfaceVariant),
        surfaceContainerLowest = c(terang.surfaceContainerLowest, gelap.surfaceContainerLowest),
        surfaceContainerLow = c(terang.surfaceContainerLow, gelap.surfaceContainerLow),
        surfaceContainer = c(terang.surfaceContainer, gelap.surfaceContainer),
        surfaceContainerHigh = c(terang.surfaceContainerHigh, gelap.surfaceContainerHigh),
        surfaceContainerHighest = c(terang.surfaceContainerHighest, gelap.surfaceContainerHighest),
        outline = c(terang.outline, gelap.outline),
        outlineVariant = c(terang.outlineVariant, gelap.outlineVariant),
        inverseSurface = c(terang.inverseSurface, gelap.inverseSurface),
        inverseOnSurface = c(terang.inverseOnSurface, gelap.inverseOnSurface),
        error = c(terang.error, gelap.error),
        onError = c(terang.onError, gelap.onError),
    )
}

@Composable
fun CodeFishingTheme(
    mode: ThemeMode = ThemeMode.Sistem,
    content: @Composable () -> Unit,
) {
    val targetGelap = mode.gelap(isSystemInDarkTheme())
    val hemat = LocalEfekVisual.current.hemat
    val tujuan = if (targetGelap) 1f else 0f
    // Fraksi warna yang sedang ditampilkan: 0 = terang, 1 = gelap. Saat tema diganti,
    // nilai ini dianimasikan agar seluruh antarmuka berganti seperti siang menuju malam
    // (atau sebaliknya), bukan melompat seketika.
    val kemajuan = remember { Animatable(1f) }
    var mulai by remember { mutableFloatStateOf(tujuan) }
    var akhir by remember { mutableFloatStateOf(tujuan) }
    var transisiAktif by remember { mutableStateOf(false) }
    LaunchedEffect(targetGelap) {
        val sekarang = mulai + (akhir - mulai) * kemajuan.value
        if (abs(sekarang - tujuan) < 0.0001f) {
            transisiAktif = false
            return@LaunchedEffect
        }
        mulai = sekarang
        akhir = tujuan
        kemajuan.snapTo(0f)
        transisiAktif = true
        try {
            kemajuan.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = if (hemat) 420 else 900,
                    easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f),
                ),
            )
        } finally {
            transisiAktif = false
        }
    }

    val f = (mulai + (akhir - mulai) * kemajuan.value).coerceIn(0f, 1f)
    val gelap = f >= 0.5f
    val warna = campurWarna(WarnaTerang, WarnaGelap, f)
    val skema = campurSkema(SkemaTerang, SkemaGelap, f)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.cariActivity()?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !gelap
                isAppearanceLightNavigationBars = !gelap
            }
        }
    }

    CompositionLocalProvider(LocalWarna provides warna) {
        MaterialTheme(
            colorScheme = skema,
            typography = Typography,
        ) {
            Box(Modifier.fillMaxSize()) {
                content()
                if (transisiAktif) {
                    KanvasTransisiTema(
                        menujuMalam = akhir >= 0.5f,
                        kemajuan = kemajuan.value,
                        hemat = hemat,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

private tailrec fun Context.cariActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.cariActivity()
    else -> null
}
