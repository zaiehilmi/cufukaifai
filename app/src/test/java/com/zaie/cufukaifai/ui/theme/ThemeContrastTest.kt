package com.zaie.cufukaifai.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.material3.dynamicColorScheme
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

class ThemeContrastTest {

    private fun contrastRatio(a: Color, b: Color): Double {
        val l1 = a.luminance().toDouble()
        val l2 = b.luminance().toDouble()
        return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
    }

    @Test
    fun semuaBulanLepasKontrasLightDanDark() {
        for (bulan in 1..12) {
            val seed = seedColorUntukBulan(bulan)
            for (isDark in listOf(false, true)) {
                val scheme = dynamicColorScheme(
                    seedColor = seed,
                    isDark = isDark,
                    style = PaletteStyle.TonalSpot,
                    specVersion = ColorSpec.SpecVersion.SPEC_2021,
                )
                val mode = if (isDark) "Dark" else "Light"

                assertTrue(
                    "Bulan $bulan ($mode) onPrimaryContainer vs primaryContainer",
                    contrastRatio(scheme.onPrimaryContainer, scheme.primaryContainer) >= 4.5
                )
                assertTrue(
                    "Bulan $bulan ($mode) onTertiaryContainer vs tertiaryContainer",
                    contrastRatio(scheme.onTertiaryContainer, scheme.tertiaryContainer) >= 4.5
                )
                assertTrue(
                    "Bulan $bulan ($mode) primary vs primaryContainer (progress/badge)",
                    contrastRatio(scheme.primary, scheme.primaryContainer) >= 3.0
                )
                assertTrue(
                    "Bulan $bulan ($mode) tertiary vs tertiaryContainer (progress/badge)",
                    contrastRatio(scheme.tertiary, scheme.tertiaryContainer) >= 3.0
                )
                assertTrue(
                    "Bulan $bulan ($mode) onSurface vs surface",
                    contrastRatio(scheme.onSurface, scheme.surface) >= 4.5
                )
                assertTrue(
                    "Bulan $bulan ($mode) onPrimary vs primary",
                    contrastRatio(scheme.onPrimary, scheme.primary) >= 4.5
                )
                assertTrue(
                    "Bulan $bulan ($mode) onSecondary vs secondary",
                    contrastRatio(scheme.onSecondary, scheme.secondary) >= 4.5
                )
                assertTrue(
                    "Bulan $bulan ($mode) onTertiary vs tertiary",
                    contrastRatio(scheme.onTertiary, scheme.tertiary) >= 4.5
                )
            }
        }
    }

    @Test
    fun paletJenamaLepasKontrasLightDanDark() {
        for (isDark in listOf(false, true)) {
            val scheme = skemaWarnaJenama(isDark)
            val mode = if (isDark) "Dark" else "Light"

            assertTrue(
                "Jenama ($mode) onSurface vs surface",
                contrastRatio(scheme.onSurface, scheme.surface) >= 4.5
            )
            assertTrue(
                "Jenama ($mode) onPrimary vs primary",
                contrastRatio(scheme.onPrimary, scheme.primary) >= 4.5
            )
            assertTrue(
                "Jenama ($mode) onPrimaryContainer vs primaryContainer",
                contrastRatio(scheme.onPrimaryContainer, scheme.primaryContainer) >= 4.5
            )
            assertTrue(
                "Jenama ($mode) onSecondary vs secondary",
                contrastRatio(scheme.onSecondary, scheme.secondary) >= 4.5
            )
            assertTrue(
                "Jenama ($mode) onTertiary vs tertiary",
                contrastRatio(scheme.onTertiary, scheme.tertiary) >= 4.5
            )
        }
    }
}
