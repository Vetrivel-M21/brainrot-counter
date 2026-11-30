package com.brainrotcounter.app

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.brainrotcounter.app.ui.theme.BackgroundNight
import com.brainrotcounter.app.ui.theme.ClayButtonRadius
import com.brainrotcounter.app.ui.theme.ClayCardNightPrimary
import com.brainrotcounter.app.ui.theme.ClayCardNightSecondary
import com.brainrotcounter.app.ui.theme.ClayCardPrimary
import com.brainrotcounter.app.ui.theme.ClayCardRadius
import com.brainrotcounter.app.ui.theme.ClayCardSecondary
import com.brainrotcounter.app.ui.theme.ClayChipRadius
import com.brainrotcounter.app.ui.theme.ClayFoggy
import com.brainrotcounter.app.ui.theme.ClayFresh
import com.brainrotcounter.app.ui.theme.ClayInputRadius
import com.brainrotcounter.app.ui.theme.ClayRotten
import com.brainrotcounter.app.ui.theme.ClayShadowColor
import com.brainrotcounter.app.ui.theme.ClayTired
import com.brainrotcounter.app.ui.theme.ClayZombie
import com.brainrotcounter.app.ui.theme.HighlighterYellow
import com.brainrotcounter.app.ui.theme.InkOutline
import com.brainrotcounter.app.ui.theme.InkText
import com.brainrotcounter.app.ui.theme.InkTextMuted
import com.brainrotcounter.app.ui.theme.LabGreen
import com.brainrotcounter.app.ui.theme.LabGreenText
import com.brainrotcounter.app.ui.theme.PaperBackground
import com.brainrotcounter.app.ui.theme.StampRed
import com.brainrotcounter.app.ui.theme.StampRedText
import com.brainrotcounter.app.ui.theme.TextMutedNight
import com.brainrotcounter.app.ui.theme.TextNight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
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

    @Test
    fun `tokens are defined and non-null`() {
        assertEquals(PaperBackground, Color(0xFFF2EBDD))
        assertEquals(ClayCardPrimary, Color(0xFFEADFC9))
        assertEquals(ClayCardSecondary, Color(0xFFE3D5BA))
        assertEquals(InkText, Color(0xFF2A2620))
        assertEquals(LabGreen, Color(0xFF2E7D5B))
        assertEquals(StampRed, Color(0xFFC2402F))
        assertEquals(HighlighterYellow, Color(0xFFF2D45C))
        assertEquals(ClayShadowColor, Color(0xFF5B4636))

        assertEquals(24.dp, ClayCardRadius)
        assertEquals(20.dp, ClayButtonRadius)
        assertEquals(16.dp, ClayChipRadius)
        assertEquals(16.dp, ClayInputRadius)
    }

    @Test
    fun `no disallowed pure black or pure white surfaces`() {
        val pureBlack = Color(0xFF000000)
        val pureWhite = Color(0xFFFFFFFF)

        // Ensure primary surfaces avoid pure black and pure white
        assertNotEquals(pureBlack, PaperBackground)
        assertNotEquals(pureWhite, PaperBackground)
        assertNotEquals(pureBlack, ClayCardPrimary)
        assertNotEquals(pureWhite, ClayCardPrimary)
        assertNotEquals(pureBlack, BackgroundNight)
        assertNotEquals(pureWhite, TextNight)
    }

    @Test
    fun `light theme text meets WCAG AA contrast across all clay surfaces`() {
        // WCAG AA requirement: >= 4.5:1 for regular text, >= 3.0:1 for large/graphical
        val paperRatio = contrastRatio(InkText, PaperBackground)
        assertTrue("InkText on PaperBackground ($paperRatio) must meet WCAG AA (>= 4.5)", paperRatio >= 4.5)

        val card1Ratio = contrastRatio(InkText, ClayCardPrimary)
        assertTrue("InkText on ClayCardPrimary ($card1Ratio) must meet WCAG AA (>= 4.5)", card1Ratio >= 4.5)

        val card2Ratio = contrastRatio(InkText, ClayCardSecondary)
        assertTrue("InkText on ClayCardSecondary ($card2Ratio) must meet WCAG AA (>= 4.5)", card2Ratio >= 4.5)

        val freshRatio = contrastRatio(InkText, ClayFresh)
        assertTrue("InkText on ClayFresh ($freshRatio) must meet WCAG AA (>= 4.5)", freshRatio >= 4.5)

        val tiredRatio = contrastRatio(InkText, ClayTired)
        assertTrue("InkText on ClayTired ($tiredRatio) must meet WCAG AA (>= 4.5)", tiredRatio >= 4.5)

        val foggyRatio = contrastRatio(InkText, ClayFoggy)
        assertTrue("InkText on ClayFoggy ($foggyRatio) must meet WCAG AA (>= 4.5)", foggyRatio >= 4.5)

        val rottenRatio = contrastRatio(InkText, ClayRotten)
        assertTrue("InkText on ClayRotten ($rottenRatio) must meet WCAG AA (>= 4.5)", rottenRatio >= 4.5)

        // On darker clay state (Zombie #B8473E), cream text (PaperBackground) is used on stamps/badges
        // WCAG AA requirement for large/bold text (>= 14sp bold like StampBadge & buttons) is >= 3.0:1
        val zombieRatio = contrastRatio(PaperBackground, ClayZombie)
        assertTrue("PaperBackground on ClayZombie ($zombieRatio) must meet WCAG AA for large/bold text (>= 3.0)", zombieRatio >= 3.0)
    }

    @Test
    fun `night theme text meets WCAG AA contrast across all night clay surfaces`() {
        val bgRatio = contrastRatio(TextNight, BackgroundNight)
        assertTrue("TextNight on BackgroundNight ($bgRatio) must meet WCAG AA (>= 4.5)", bgRatio >= 4.5)

        val card1NightRatio = contrastRatio(TextNight, ClayCardNightPrimary)
        assertTrue("TextNight on ClayCardNightPrimary ($card1NightRatio) must meet WCAG AA (>= 4.5)", card1NightRatio >= 4.5)

        val card2NightRatio = contrastRatio(TextNight, ClayCardNightSecondary)
        assertTrue("TextNight on ClayCardNightSecondary ($card2NightRatio) must meet WCAG AA (>= 4.5)", card2NightRatio >= 4.5)

        val greenNightOnBgRatio = contrastRatio(com.brainrotcounter.app.ui.theme.LabGreenLight, BackgroundNight)
        assertTrue("LabGreenLight on BackgroundNight ($greenNightOnBgRatio) must meet graphical/large AA (>= 3.0)", greenNightOnBgRatio >= 3.0)

        val greenNightOnCardRatio = contrastRatio(com.brainrotcounter.app.ui.theme.LabGreenLight, ClayCardNightPrimary)
        assertTrue("LabGreenLight on ClayCardNightPrimary ($greenNightOnCardRatio) must meet graphical/large AA (>= 3.0)", greenNightOnCardRatio >= 3.0)

        val mutedNightOnBgRatio = contrastRatio(TextMutedNight, BackgroundNight)
        assertTrue("TextMutedNight on BackgroundNight ($mutedNightOnBgRatio) must meet WCAG AA (>= 4.5)", mutedNightOnBgRatio >= 4.5)

        val mutedNightOnCardRatio = contrastRatio(TextMutedNight, ClayCardNightPrimary)
        assertTrue("TextMutedNight on ClayCardNightPrimary ($mutedNightOnCardRatio) must meet WCAG AA (>= 4.5)", mutedNightOnCardRatio >= 4.5)
    }

    @Test
    fun `small green and red text tokens meet WCAG AA contrast on light surfaces`() {
        val greenPaperRatio = contrastRatio(LabGreenText, PaperBackground)
        assertTrue("LabGreenText on PaperBackground ($greenPaperRatio) must meet WCAG AA (>= 4.5)", greenPaperRatio >= 4.5)

        val greenCardRatio = contrastRatio(LabGreenText, ClayCardPrimary)
        assertTrue("LabGreenText on ClayCardPrimary ($greenCardRatio) must meet WCAG AA (>= 4.5)", greenCardRatio >= 4.5)

        val redPaperRatio = contrastRatio(StampRedText, PaperBackground)
        assertTrue("StampRedText on PaperBackground ($redPaperRatio) must meet WCAG AA (>= 4.5)", redPaperRatio >= 4.5)

        val redCardRatio = contrastRatio(StampRedText, ClayCardPrimary)
        assertTrue("StampRedText on ClayCardPrimary ($redCardRatio) must meet WCAG AA (>= 4.5)", redCardRatio >= 4.5)
    }

    @Test
    fun `clay palettes provide complete light and night token coverage`() {
        val light = com.brainrotcounter.app.ui.theme.LightClayPalette
        val dark = com.brainrotcounter.app.ui.theme.DarkClayPalette

        assertEquals(false, light.isDark)
        assertEquals(true, dark.isDark)

        assertEquals(PaperBackground, light.background)
        assertEquals(BackgroundNight, dark.background)

        assertEquals(ClayCardPrimary, light.cardPrimary)
        assertEquals(ClayCardNightPrimary, dark.cardPrimary)

        assertEquals(InkText, light.ink)
        assertEquals(TextNight, dark.ink)
    }

    @Test
    fun `clay typography tokens are defined and respect typography floor`() {
        val typography = com.brainrotcounter.app.ui.theme.ClayTypography()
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
