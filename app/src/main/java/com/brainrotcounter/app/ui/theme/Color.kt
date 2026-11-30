package com.brainrotcounter.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Clay Lab Light Paper & Clay Palette
val PaperBackground = Color(0xFFF2EBDD)
val ClayCardPrimary = Color(0xFFEADFC9)
val ClayCardSecondary = Color(0xFFE3D5BA)
val InkText = Color(0xFF2A2620)
val InkTextMuted = Color(0xFF5C5449)
val LabGreen = Color(0xFF2E7D5B)
val LabGreenText = Color(0xFF24694C) // High contrast (>= 4.5:1) small text green on light paper/clay
val LabGreenLight = Color(0xFF38966E)
val StampRed = Color(0xFFC2402F)
val StampRedText = Color(0xFFA93526) // High contrast (>= 4.5:1) small text red on light paper/clay
val StampRedLight = Color(0xFFF7DFDB)
val HighlighterYellow = Color(0xFFF2D45C)
val ClayShadowColor = Color(0xFF5B4636)
val InkOutline = Color(0x992A2620) // 60% alpha outline for selected/input states

// Aliases for seamless backward compatibility with existing screens
val PaperLight = PaperBackground
val SurfaceLight = ClayCardPrimary
val SurfaceLightHover = ClayCardSecondary
val InkLight = InkText
val InkMutedLight = InkTextMuted
val LineLight = Color(0xFFD4CBB6)
val TooltipYellowBackground = Color(0xFFFFF7D6)
val TooltipYellowBorder = Color(0xFFD6C262)

// State Clay Colors (Soft pastel clay yet WCAG AA readable)
val ClayFresh = Color(0xFFF4A3B8)
val ClayTired = Color(0xFFE0B25A)
val TextTiredLight = Color(0xFF8A6200) // High contrast (>=4.5:1) amber text for tired status on light paper
val ClayFoggy = Color(0xFFA9B0B8)
val ClayRotten = Color(0xFF8DB24A)
val ClayZombie = Color(0xFFB8473E)

// Aliases for brain colors
val BrainFreshColor = ClayFresh
val BrainTiredColor = ClayTired
val BrainFoggyColor = ClayFoggy
val BrainRottenColor = ClayRotten
val BrainZombieColor = ClayZombie

val com.brainrotcounter.app.domain.BrainState.color: Color
    get() = when (this) {
        com.brainrotcounter.app.domain.BrainState.FRESH -> ClayFresh
        com.brainrotcounter.app.domain.BrainState.TIRED -> ClayTired
        com.brainrotcounter.app.domain.BrainState.FOGGY -> ClayFoggy
        com.brainrotcounter.app.domain.BrainState.ROTTEN -> ClayRotten
        com.brainrotcounter.app.domain.BrainState.ZOMBIE -> ClayZombie
    }

// Night (Warm Charcoal) Palette
val BackgroundNight = Color(0xFF23201B)
val ClayCardNightPrimary = Color(0xFF3A342C)
val ClayCardNightSecondary = Color(0xFF2D2923)
val SurfaceNight = ClayCardNightPrimary
val SurfaceNightHover = ClayCardNightSecondary
val TextNight = Color(0xFFEADFC9)
val TextMutedNight = Color(0xFFB5AA99)
val LineNight = Color(0xFF474036)

@Immutable
data class ClayPalette(
    val background: Color,
    val cardPrimary: Color,
    val cardSecondary: Color,
    val ink: Color,
    val inkMuted: Color,
    val green: Color,
    val greenText: Color,
    val stampRed: Color,
    val stampRedText: Color,
    val highlighter: Color,
    val shadowColor: Color,
    val outline: Color,
    val isDark: Boolean,
    val fresh: Color = ClayFresh,
    val tired: Color = ClayTired,
    val foggy: Color = ClayFoggy,
    val rotten: Color = ClayRotten,
    val zombie: Color = ClayZombie,
)

val LightClayPalette = ClayPalette(
    background = PaperBackground,
    cardPrimary = ClayCardPrimary,
    cardSecondary = ClayCardSecondary,
    ink = InkText,
    inkMuted = InkTextMuted,
    green = LabGreen,
    greenText = LabGreenText,
    stampRed = StampRed,
    stampRedText = StampRedText,
    highlighter = HighlighterYellow,
    shadowColor = ClayShadowColor,
    outline = InkOutline,
    isDark = false
)

val DarkClayPalette = ClayPalette(
    background = BackgroundNight,
    cardPrimary = ClayCardNightPrimary,
    cardSecondary = ClayCardNightSecondary,
    ink = TextNight,
    inkMuted = TextMutedNight,
    green = LabGreenLight,
    greenText = LabGreenLight,
    stampRed = StampRed,
    stampRedText = StampRedLight,
    highlighter = HighlighterYellow,
    shadowColor = Color(0xFF141210),
    outline = LineNight,
    isDark = true
)

val LocalClayPalette = staticCompositionLocalOf { LightClayPalette }
