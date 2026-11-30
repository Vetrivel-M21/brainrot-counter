package com.brainrotcounter.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

private val LightColorScheme = lightColorScheme(
    primary = LabGreen,
    onPrimary = PaperBackground,
    primaryContainer = ClayCardPrimary,
    onPrimaryContainer = InkText,
    secondary = StampRed,
    onSecondary = PaperBackground,
    background = PaperBackground,
    onBackground = InkText,
    surface = ClayCardPrimary,
    onSurface = InkText,
    surfaceVariant = ClayCardSecondary,
    onSurfaceVariant = InkTextMuted,
    outline = InkOutline
)

private val DarkColorScheme = darkColorScheme(
    primary = LabGreenLight,
    onPrimary = TextNight,
    primaryContainer = ClayCardNightPrimary,
    onPrimaryContainer = TextNight,
    secondary = StampRed,
    onSecondary = TextNight,
    background = BackgroundNight,
    onBackground = TextNight,
    surface = ClayCardNightPrimary,
    onSurface = TextNight,
    surfaceVariant = ClayCardNightSecondary,
    onSurfaceVariant = TextMutedNight,
    outline = LineNight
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

@Composable
fun BrainRotCounterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) = BrainRotTheme(darkTheme = darkTheme, content = content)

@Composable
fun BrainRotTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val clayPalette = if (darkTheme) DarkClayPalette else LightClayPalette
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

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
