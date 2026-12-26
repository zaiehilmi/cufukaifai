package com.zaie.cufukaifai.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.material3.rememberDynamicColorScheme
import java.time.LocalDate

// ─────────────────────────────────────────────
// Cufukaifai Theme
//
// Hierarki:
//   Dynamic Color (API 31+) → ambil dari wallpaper system
//   Fallback               → gunakan CufukaifaiBrandPalette
//
// Expressive design diterapkan melalui:
//   1. Shapes yang lebih dramatic (lebih bulat + mixed)
//   2. Typography yang bold dan berkarakter
//   3. Motion (akan disetup dalam Shape + komponen)
// ─────────────────────────────────────────────

// ── Fallback Color Schemes ──

private val LightColorScheme = lightColorScheme(
    primary = CufPrimary,
    onPrimary = CufOnPrimary,
    primaryContainer = CufPrimaryContainer,
    onPrimaryContainer = CufOnPrimaryContainer,
    secondary = CufSecondary,
    onSecondary = CufOnSecondary,
    secondaryContainer = CufSecondaryContainer,
    onSecondaryContainer = CufOnSecondaryContainer,
    tertiary = CufTertiary,
    onTertiary = CufOnTertiary,
    tertiaryContainer = CufTertiaryContainer,
    onTertiaryContainer = CufOnTertiaryContainer,
    error = CufError,
    onError = CufOnError,
    errorContainer = CufErrorContainer,
    onErrorContainer = CufOnErrorContainer,
    background = CufBackground,
    onBackground = CufOnBackground,
    surface = CufSurface,
    onSurface = CufOnSurface,
    surfaceVariant = CufSurfaceVariant,
    onSurfaceVariant = CufOnSurfaceVariant,
    outline = CufOutline,
    outlineVariant = CufOutlineVariant,
    inverseSurface = CufInverseSurface,
    inverseOnSurface = CufInverseOnSurface,
    inversePrimary = CufInversePrimary,
    surfaceTint = CufSurfaceTint,
    scrim = CufScrim,
    surfaceContainerLowest = CufSurfaceContainerLowest,
    surfaceContainerLow = CufSurfaceContainerLow,
    surfaceContainer = CufSurfaceContainer,
    surfaceContainerHigh = CufSurfaceContainerHigh,
    surfaceContainerHighest = CufSurfaceContainerHighest,
)

private val DarkColorScheme = darkColorScheme(
    primary = CufDarkPrimary,
    onPrimary = CufDarkOnPrimary,
    primaryContainer = CufDarkPrimaryContainer,
    onPrimaryContainer = CufDarkOnPrimaryContainer,
    secondary = CufDarkSecondary,
    onSecondary = CufDarkOnSecondary,
    secondaryContainer = CufDarkSecondaryContainer,
    onSecondaryContainer = CufDarkOnSecondaryContainer,
    tertiary = CufDarkTertiary,
    onTertiary = CufDarkOnTertiary,
    tertiaryContainer = CufDarkTertiaryContainer,
    onTertiaryContainer = CufDarkOnTertiaryContainer,
    error = CufDarkError,
    onError = CufDarkOnError,
    errorContainer = CufDarkErrorContainer,
    onErrorContainer = CufDarkOnErrorContainer,
    background = CufDarkBackground,
    onBackground = CufDarkOnBackground,
    surface = CufDarkSurface,
    onSurface = CufDarkOnSurface,
    surfaceVariant = CufDarkSurfaceVariant,
    onSurfaceVariant = CufDarkOnSurfaceVariant,
    outline = CufDarkOutline,
    outlineVariant = CufDarkOutlineVariant,
    inverseSurface = CufDarkInverseSurface,
    inverseOnSurface = CufDarkInverseOnSurface,
    inversePrimary = CufDarkInversePrimary,
    surfaceTint = CufDarkSurfaceTint,
    scrim = CufDarkScrim,
    surfaceContainerLowest = CufDarkSurfaceContainerLowest,
    surfaceContainerLow = CufDarkSurfaceContainerLow,
    surfaceContainer = CufDarkSurfaceContainer,
    surfaceContainerHigh = CufDarkSurfaceContainerHigh,
    surfaceContainerHighest = CufDarkSurfaceContainerHighest,
)

// ── Expressive Shapes ──
//
// M3 Expressive galakkan variasi shape yang lebih dramatic.
// Kita guna:
//   extraSmall → hampir flat (chip, badge)
//   small      → subtle round (input field)
//   medium     → round (card standard)
//   large      → very round (bottom sheet, dialog)
//   extraLarge → full pill / circular (FAB, hero card)

val CufukaifaiShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

val AppTextFieldShape: Shape
    @Composable get() = MaterialTheme.shapes.large
/**
 * Seed color mengikut bulan di Malaysia (cuaca/suasana tropika sepanjang tahun).
 */
fun seedColorUntukBulan(bulan: Int = LocalDate.now().monthValue): Color = when (bulan) {
    1 -> Color(0xFF1565C0)  // Jan: Monsun Timur Laut (Biru Hujan)
    2 -> Color(0xFFC62828)  // Feb: Tahun Baru Cina (Merah Angpau)
    3 -> Color(0xFF00696B)  // Mac: Peralihan Monsun (Teal Cufukaifai)
    4 -> Color(0xFFEF6C00)  // Apr: Panas Terik (Oren Matahari)
    5 -> Color(0xFF2E7D32)  // Mei: Awal Monsun Barat Daya (Hijau Tropika)
    6 -> Color(0xFF0277BD)  // Jun: Cuti Sekolah / Langit Cerah (Biru Laut)
    7 -> Color(0xFF8D6E00)  // Jul: Musim Durian (Emas Durian)
    8 -> Color(0xFFB71C1C)  // Ogos: Bulan Kemerdekaan (Merah Jalur)
    9 -> Color(0xFF00695C)  // Sep: Hari Malaysia (Zamrud Hutan)
    10 -> Color(0xFF6A1B9A) // Okt: Deepavali / Hujan Petang (Ungu)
    11 -> Color(0xFF283593) // Nov: Monsun Timur Laut Mula (Indigo Awan)
    12 -> Color(0xFF00838F) // Dis: Musim Hujan & Cuti (Cyan Monsun)
    else -> CufPrimary
}

@Composable
fun CufukaifaiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    seedColor: Color = seedColorUntukBulan(),
    content: @Composable () -> Unit,
) {
    val monthlyColorScheme = rememberDynamicColorScheme(
        seedColor = seedColor,
        isDark = darkTheme,
        style = PaletteStyle.TonalSpot,
        specVersion = ColorSpec.SpecVersion.SPEC_2021,
    )

    val colorScheme: ColorScheme = if (dynamicColor) {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context)
        else dynamicLightColorScheme(context)
    } else {
        monthlyColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        typography = CufukaifaiTypography,
        shapes = CufukaifaiShapes,
        motionScheme = MotionScheme.expressive(),
        content = content,
    )
}
