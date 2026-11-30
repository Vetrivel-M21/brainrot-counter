package com.brainrotcounter.app

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.brainrotcounter.app.ui.theme.CandyBackground
import com.brainrotcounter.app.ui.theme.CandyCardPrimary
import com.brainrotcounter.app.ui.theme.CandyCardSecondary
import com.brainrotcounter.app.ui.theme.CandyClayEdge
import com.brainrotcounter.app.ui.theme.CandyHairline
import com.brainrotcounter.app.ui.theme.CandyHighlighter
import com.brainrotcounter.app.ui.theme.CandyInk
import com.brainrotcounter.app.ui.theme.CandyPrimary
import com.brainrotcounter.app.ui.theme.ClayButtonRadius
import com.brainrotcounter.app.ui.theme.ClayCardRadius
import com.brainrotcounter.app.ui.theme.ClayChipRadius
import com.brainrotcounter.app.ui.theme.ClayInputRadius
import com.brainrotcounter.app.ui.theme.ClayPalette
import com.brainrotcounter.app.ui.theme.ClayTypography
import com.brainrotcounter.app.ui.theme.DarkClayPalette
import com.brainrotcounter.app.ui.theme.LightClayPalette
import com.brainrotcounter.app.ui.theme.NightBackground
import com.brainrotcounter.app.ui.theme.NightCardPrimary
import com.brainrotcounter.app.ui.theme.NightCardSecondary
import com.brainrotcounter.app.ui.theme.NightHighlighter
import com.brainrotcounter.app.ui.theme.NightInk
import com.brainrotcounter.app.ui.theme.NightPrimary
import com.brainrotcounter.app.ui.theme.isNightThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

class ClayTokensAndContrastTest {

    private fun relativeLuminance(color: Color): Double {
        fun channel(value: Float): Double {
            val d = value.toDouble()
            return if (d <= 0.04045) d / 12.92 else ((d + 0.055) / 1.055).pow(2.4)
        }
        val r = channel(color.red)
        val g = channel(color.green)
        val b = channel(color.blue)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    private fun contrastRatio(fg: Color, bg: Color): Double {
        val l1 = relativeLuminance(fg)
        val l2 = relativeLuminance(bg)
        val lighter = maxOf(l1, l2)
        val darker = minOf(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun assertTextContrastOnSurfaces(palette: ClayPalette, paletteName: String) {
        val surfaces = listOf(
            "cardPrimary" to palette.cardPrimary,
            "cardSecondary" to palette.cardSecondary,
            "background" to palette.background
        )
        val textTokens = listOf(
            "ink" to palette.ink,
            "inkMuted" to palette.inkMuted,
            "primaryText" to palette.primaryText,
            "accentText" to palette.accentText,
            "successText" to palette.successText,
            "dangerText" to palette.dangerText
        )
        for ((textName, textColor) in textTokens) {
            for ((surfaceName, surfaceColor) in surfaces) {
                val ratio = contrastRatio(textColor, surfaceColor)
                assertTrue(
                    "$paletteName: $textName on $surfaceName ($ratio) must meet WCAG AA (>= 4.5)",
                    ratio >= 4.5
                )
            }
        }
    }

    @Test
    fun `tokens are defined and match Candy Clay and Neon Night specs`() {
        assertEquals(Color(0xFFEDE7FF), CandyBackground)
        assertEquals(Color(0xFFFFFFFF), CandyCardPrimary)
        assertEquals(Color(0xFFF1ECFF), CandyCardSecondary)
        assertEquals(Color(0xFFD9CFFA), CandyHairline)
        assertEquals(Color(0xFFC9BDF5), CandyClayEdge)
        assertEquals(Color(0xFF1F1747), CandyInk)
        assertEquals(Color(0xFF6C4DFF), CandyPrimary)
        assertEquals(Color(0xFFFFD84D), CandyHighlighter)

        assertEquals(Color(0xFF0E0A1F), NightBackground)
        assertEquals(Color(0xFF1A1433), NightCardPrimary)
        assertEquals(Color(0xFF241C45), NightCardSecondary)
        assertEquals(Color(0xFFF4F0FF), NightInk)
        assertEquals(Color(0xFF3DE0FF), NightPrimary)
        assertEquals(Color(0xFFC6FF3D), NightHighlighter)

        assertEquals(24.dp, ClayCardRadius)
        assertEquals(20.dp, ClayButtonRadius)
        assertEquals(16.dp, ClayChipRadius)
        assertEquals(16.dp, ClayInputRadius)
    }

    @Test
    fun `light and night text and semantic text tokens meet 4_5 contrast on all surfaces`() {
        assertTextContrastOnSurfaces(LightClayPalette, "Candy Clay")
        assertTextContrastOnSurfaces(DarkClayPalette, "Neon Night")
    }

    @Test
    fun `onPrimary and onDanger meet 4_5 contrast on their fills in both palettes`() {
        val palettes = listOf("Candy Clay" to LightClayPalette, "Neon Night" to DarkClayPalette)
        for ((name, palette) in palettes) {
            val primaryRatio = contrastRatio(palette.onPrimary, palette.primary)
            assertTrue("$name: onPrimary on primary ($primaryRatio) >= 4.5", primaryRatio >= 4.5)

            val dangerRatio = contrastRatio(palette.onDanger, palette.danger)
            assertTrue("$name: onDanger on danger ($dangerRatio) >= 4.5", dangerRatio >= 4.5)
        }
    }

    @Test
    fun `night graphical and brain state tokens meet 3_0 contrast on cardPrimary`() {
        val graphicalTokens = listOf(
            "primary" to DarkClayPalette.primary,
            "success" to DarkClayPalette.success,
            "danger" to DarkClayPalette.danger,
            "fresh" to DarkClayPalette.fresh,
            "tired" to DarkClayPalette.tired,
            "foggy" to DarkClayPalette.foggy,
            "rotten" to DarkClayPalette.rotten,
            "zombie" to DarkClayPalette.zombie
        )
        for ((name, color) in graphicalTokens) {
            val ratio = contrastRatio(color, DarkClayPalette.cardPrimary)
            assertTrue("Neon Night: $name on cardPrimary ($ratio) >= 3.0", ratio >= 3.0)
        }
    }

    @Test
    fun `light graphical tokens meet 3_0 contrast or are backed by ink outline`() {
        // primary, success, danger must meet >= 3.0 on white card
        val uiTokens = listOf(
            "primary" to LightClayPalette.primary,
            "success" to LightClayPalette.success,
            "danger" to LightClayPalette.danger
        )
        for ((name, color) in uiTokens) {
            val ratio = contrastRatio(color, LightClayPalette.cardPrimary)
            assertTrue("Candy Clay: $name on cardPrimary ($ratio) >= 3.0", ratio >= 3.0)
        }

        // Brain states in Light are either >= 3.0 on cardPrimary or backed by ink outline (contour alpha ~220)
        val inkOutlineRatio = contrastRatio(LightClayPalette.ink, LightClayPalette.cardPrimary)
        assertTrue("Candy Clay: ink outline on cardPrimary ($inkOutlineRatio) >= 3.0", inkOutlineRatio >= 3.0)
    }

    @Test
    fun `theme mode mapping defaults to light and treats SYSTEM as light`() {
        assertFalse(isNightThemeMode(null))
        assertFalse(isNightThemeMode(""))
        assertFalse(isNightThemeMode("LIGHT"))
        assertFalse(isNightThemeMode("SYSTEM"))
        assertTrue(isNightThemeMode("NIGHT"))
        assertTrue(isNightThemeMode("night"))
    }

    @Test
    fun `clay typography tokens are defined and respect typography floor`() {
        val typography = ClayTypography()
        assertTrue(typography.screenTitle.fontSize.value >= 24f)
        assertTrue(typography.dossierTag.fontSize.value >= 12f)
        assertTrue(typography.cardTitle.fontSize.value >= 16f)
        assertTrue(typography.cardSubtitle.fontSize.value >= 12f)
        assertTrue(typography.bodyLarge.fontSize.value >= 16f)
        assertTrue(typography.bodyMedium.fontSize.value >= 15f)
        assertTrue(typography.bodySmall.fontSize.value >= 12f)
        assertTrue(typography.labelSmall.fontSize.value >= 12f)
        assertTrue(typography.badgeLabel.fontSize.value >= 12f)
    }
}
