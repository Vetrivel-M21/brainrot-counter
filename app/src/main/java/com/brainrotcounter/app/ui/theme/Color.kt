package com.brainrotcounter.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.brainrotcounter.app.domain.BrainState

// Candy Clay (Light) Palette
val CandyBackground = Color(0xFFEDE7FF)
val CandyCardPrimary = Color(0xFFFFFFFF)
val CandyCardSecondary = Color(0xFFF1ECFF)
val CandyHairline = Color(0xFFD9CFFA)
val CandyClayEdge = Color(0xFFC9BDF5)
val CandyInk = Color(0xFF1F1747)
val CandyInkMuted = Color(0xFF5E5588)
val CandyPrimary = Color(0xFF6C4DFF)
val CandyOnPrimary = Color(0xFFFFFFFF)
val CandyPrimaryText = Color(0xFF5538E0)
val CandyAccent = Color(0xFFFF5C8A)
val CandyAccentText = Color(0xFFB9264F)
val CandySuccess = Color(0xFF0F9460)
val CandySuccessText = Color(0xFF0B6E4A)
val CandyDanger = Color(0xFFC42B42)
val CandyDangerText = Color(0xFFC42B42)
val CandyOnDanger = Color(0xFFFFFFFF)
val CandyHighlighter = Color(0xFFFFD84D)
val CandyShadowColor = Color(0xFF3B2A8C)
val CandyOutline = Color(0x991F1747)

// Candy Clay Brain State Colors
val CandyFresh = Color(0xFFFF8FB1)
val CandyTired = Color(0xFFFFC857)
val CandyFoggy = Color(0xFF93AEE8)
val CandyRotten = Color(0xFF6F9E1F)
val CandyZombie = Color(0xFFB5303A)

// Neon Night Palette
val NightBackground = Color(0xFF0E0A1F)
val NightCardPrimary = Color(0xFF1A1433)
val NightCardSecondary = Color(0xFF241C45)
val NightHairline = Color(0xFF2E2557)
val NightInk = Color(0xFFF4F0FF)
val NightInkMuted = Color(0xFFB3A9D6)
val NightPrimary = Color(0xFF3DE0FF)
val NightOnPrimary = Color(0xFF0E0A1F)
val NightPrimaryText = Color(0xFF3DE0FF)
val NightAccent = Color(0xFFFF4FA3)
val NightAccentText = Color(0xFFFF4FA3)
val NightSuccess = Color(0xFF4ADE9B)
val NightSuccessText = Color(0xFF4ADE9B)
val NightDanger = Color(0xFFFF5C7A)
val NightDangerText = Color(0xFFFF5C7A)
val NightOnDanger = Color(0xFF0E0A1F)
val NightHighlighter = Color(0xFFC6FF3D)
val NightShadowColor = Color(0xFF000000)

// Neon Night Brain State Colors
val NightFresh = Color(0xFFFF6FA5)
val NightTired = Color(0xFFFFC93D)
val NightFoggy = Color(0xFF7F9BFF)
val NightRotten = Color(0xFF9FB52B)
val NightZombie = Color(0xFFE0485E)

// Backward-compatible aliases inside ui/theme
val PaperBackground = CandyBackground
val ClayCardPrimary = CandyCardPrimary
val ClayCardSecondary = CandyCardSecondary
val InkText = CandyInk
val InkTextMuted = CandyInkMuted
val StampRed = CandyDanger
val StampRedText = CandyDangerText
val HighlighterYellow = CandyHighlighter
val ClayShadowColor = CandyShadowColor
val InkOutline = CandyOutline

val PaperLight = CandyBackground
val SurfaceLight = CandyCardPrimary
val SurfaceLightHover = CandyCardSecondary
val InkLight = CandyInk
val InkMutedLight = CandyInkMuted
val LineLight = CandyHairline
val TooltipYellowBackground = Color(0xFFFFF7D6)
val TooltipYellowBorder = Color(0xFFD6C262)

val ClayFresh = CandyFresh
val ClayTired = CandyTired
val TextTiredLight = Color(0xFF8A6200)
val ClayFoggy = CandyFoggy
val ClayRotten = CandyRotten
val ClayZombie = CandyZombie

val BrainFreshColor = CandyFresh
val BrainTiredColor = CandyTired
val BrainFoggyColor = CandyFoggy
val BrainRottenColor = CandyRotten
val BrainZombieColor = CandyZombie

val BackgroundNight = NightBackground
val ClayCardNightPrimary = NightCardPrimary
val ClayCardNightSecondary = NightCardSecondary
val SurfaceNight = NightCardPrimary
val SurfaceNightHover = NightCardSecondary
val TextNight = NightInk
val TextMutedNight = NightInkMuted
val LineNight = NightHairline

val BrainState.color: Color
    get() = when (this) {
        BrainState.FRESH -> CandyFresh
        BrainState.TIRED -> CandyTired
        BrainState.FOGGY -> CandyFoggy
        BrainState.ROTTEN -> CandyRotten
        BrainState.ZOMBIE -> CandyZombie
    }

fun ClayPalette.brainColor(state: BrainState): Color = when (state) {
    BrainState.FRESH -> fresh
    BrainState.TIRED -> tired
    BrainState.FOGGY -> foggy
    BrainState.ROTTEN -> rotten
    BrainState.ZOMBIE -> zombie
}

@Immutable
data class ClayPalette(
    val background: Color,
    val cardPrimary: Color,
    val cardSecondary: Color,
    val hairline: Color,
    val clayEdge: Color,
    val ink: Color,
    val inkMuted: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryText: Color,
    val accent: Color,
    val accentText: Color,
    val success: Color,
    val successText: Color,
    val danger: Color,
    val dangerText: Color,
    val onDanger: Color,
    val stampRed: Color,
    val stampRedText: Color,
    val highlighter: Color,
    val shadowColor: Color,
    val outline: Color,
    val isDark: Boolean,
    val fresh: Color = CandyFresh,
    val tired: Color = CandyTired,
    val foggy: Color = CandyFoggy,
    val rotten: Color = CandyRotten,
    val zombie: Color = CandyZombie,
)

val LightClayPalette = ClayPalette(
    background = CandyBackground,
    cardPrimary = CandyCardPrimary,
    cardSecondary = CandyCardSecondary,
    hairline = CandyHairline,
    clayEdge = CandyClayEdge,
    ink = CandyInk,
    inkMuted = CandyInkMuted,
    primary = CandyPrimary,
    onPrimary = CandyOnPrimary,
    primaryText = CandyPrimaryText,
    accent = CandyAccent,
    accentText = CandyAccentText,
    success = CandySuccess,
    successText = CandySuccessText,
    danger = CandyDanger,
    dangerText = CandyDangerText,
    onDanger = CandyOnDanger,
    stampRed = CandyDanger,
    stampRedText = CandyDangerText,
    highlighter = CandyHighlighter,
    shadowColor = CandyShadowColor,
    outline = CandyOutline,
    isDark = false,
    fresh = CandyFresh,
    tired = CandyTired,
    foggy = CandyFoggy,
    rotten = CandyRotten,
    zombie = CandyZombie
)

val DarkClayPalette = ClayPalette(
    background = NightBackground,
    cardPrimary = NightCardPrimary,
    cardSecondary = NightCardSecondary,
    hairline = NightHairline,
    clayEdge = NightHairline,
    ink = NightInk,
    inkMuted = NightInkMuted,
    primary = NightPrimary,
    onPrimary = NightOnPrimary,
    primaryText = NightPrimaryText,
    accent = NightAccent,
    accentText = NightAccentText,
    success = NightSuccess,
    successText = NightSuccessText,
    danger = NightDanger,
    dangerText = NightDangerText,
    onDanger = NightOnDanger,
    stampRed = NightDanger,
    stampRedText = NightDangerText,
    highlighter = NightHighlighter,
    shadowColor = NightShadowColor,
    outline = NightHairline,
    isDark = true,
    fresh = NightFresh,
    tired = NightTired,
    foggy = NightFoggy,
    rotten = NightRotten,
    zombie = NightZombie
)

val LocalClayPalette = staticCompositionLocalOf { LightClayPalette }
