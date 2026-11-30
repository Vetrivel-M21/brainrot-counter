package com.brainrotcounter.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = CandyPrimary,
    onPrimary = CandyOnPrimary,
    primaryContainer = CandyCardSecondary,
    onPrimaryContainer = CandyInk,
    secondary = CandyAccent,
    onSecondary = CandyOnPrimary,
    secondaryContainer = CandyCardSecondary,
    onSecondaryContainer = CandyInk,
    tertiary = CandySuccess,
    onTertiary = CandyOnPrimary,
    tertiaryContainer = CandyCardSecondary,
    onTertiaryContainer = CandyInk,
    background = CandyBackground,
    onBackground = CandyInk,
    surface = CandyCardPrimary,
    onSurface = CandyInk,
    surfaceVariant = CandyCardSecondary,
    onSurfaceVariant = CandyInkMuted,
    surfaceTint = CandyPrimary,
    inverseSurface = NightCardPrimary,
    inverseOnSurface = NightInk,
    inversePrimary = NightPrimary,
    error = CandyDanger,
    onError = CandyOnDanger,
    errorContainer = CandyCardSecondary,
    onErrorContainer = CandyDangerText,
    outline = CandyOutline,
    outlineVariant = CandyHairline,
    scrim = CandyInk.copy(alpha = 0.32f),
    surfaceDim = CandyCardSecondary,
    surfaceBright = CandyCardPrimary,
    surfaceContainerLowest = CandyCardPrimary,
    surfaceContainerLow = CandyCardPrimary,
    surfaceContainer = CandyCardSecondary,
    surfaceContainerHigh = CandyCardSecondary,
    surfaceContainerHighest = CandyHairline
)

private val DarkColorScheme = darkColorScheme(
    primary = NightPrimary,
    onPrimary = NightOnPrimary,
    primaryContainer = NightCardSecondary,
    onPrimaryContainer = NightInk,
    secondary = NightAccent,
    onSecondary = NightOnPrimary,
    secondaryContainer = NightCardSecondary,
    onSecondaryContainer = NightInk,
    tertiary = NightSuccess,
    onTertiary = NightOnPrimary,
    tertiaryContainer = NightCardSecondary,
    onTertiaryContainer = NightInk,
    background = NightBackground,
    onBackground = NightInk,
    surface = NightCardPrimary,
    onSurface = NightInk,
    surfaceVariant = NightCardSecondary,
    onSurfaceVariant = NightInkMuted,
    surfaceTint = NightPrimary,
    inverseSurface = CandyCardPrimary,
    inverseOnSurface = CandyInk,
    inversePrimary = CandyPrimary,
    error = NightDanger,
    onError = NightOnDanger,
    errorContainer = NightCardSecondary,
    onErrorContainer = NightDangerText,
    outline = NightHairline,
    outlineVariant = NightHairline,
    scrim = NightShadowColor.copy(alpha = 0.60f),
    surfaceDim = NightBackground,
    surfaceBright = NightCardSecondary,
    surfaceContainerLowest = NightBackground,
    surfaceContainerLow = NightCardPrimary,
    surfaceContainer = NightCardPrimary,
    surfaceContainerHigh = NightCardSecondary,
    surfaceContainerHighest = NightHairline
)

object ClayTheme {
    val colors: ClayPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalClayPalette.current

    val typography: ClayTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalClayTypography.current
}

val MaterialTheme.clayPalette: ClayPalette
    @Composable
    @ReadOnlyComposable
    get() = LocalClayPalette.current

/**
 * Maps a persisted theme mode string ("LIGHT", "NIGHT", or legacy "SYSTEM")
 * to whether dark theme ("Neon Night") should be active.
 * Fresh installs and legacy "SYSTEM" default to Light ("Candy Clay").
 */
fun isNightThemeMode(mode: String?): Boolean {
    return mode.equals("NIGHT", ignoreCase = true)
}

@Composable
fun BrainRotCounterTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) = BrainRotTheme(darkTheme = darkTheme, content = content)

@Suppress("DEPRECATION")
@Composable
fun BrainRotTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val clayPalette = if (darkTheme) DarkClayPalette else LightClayPalette
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = clayPalette.background.toArgb()
                window.navigationBarColor = clayPalette.background.toArgb()
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalClayPalette provides clayPalette,
        LocalClayTypography provides ClayTypography()
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}
