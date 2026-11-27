package com.brainrotcounter.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.brainrotcounter.app.R

// Google Font Provider for Clay Lab Typography
private val fontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

// Fredoka (OFL, rounded) for headings & big numbers
private val fredokaFont = GoogleFont("Fredoka")
val FredokaFamily = FontFamily(
    Font(googleFont = fredokaFont, fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = fredokaFont, fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = fredokaFont, fontProvider = fontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = fredokaFont, fontProvider = fontProvider, weight = FontWeight.Bold)
)

// Work Sans for body
private val workSansFont = GoogleFont("Work Sans")
val WorkSansFamily = FontFamily(
    Font(googleFont = workSansFont, fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = workSansFont, fontProvider = fontProvider, weight = FontWeight.Medium),
    Font(googleFont = workSansFont, fontProvider = fontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = workSansFont, fontProvider = fontProvider, weight = FontWeight.Bold)
)

// Caveat for margin notes & stamp accents
private val caveatFont = GoogleFont("Caveat")
val CaveatFamily = FontFamily(
    Font(googleFont = caveatFont, fontProvider = fontProvider, weight = FontWeight.Normal),
    Font(googleFont = caveatFont, fontProvider = fontProvider, weight = FontWeight.Bold)
)

// Convenient aliases
val FredokaFontFamily = FredokaFamily
val WorkSansFontFamily = WorkSansFamily
val CaveatFontFamily = CaveatFamily

// Clay Lab Typography: Headings in Fredoka, Body in Work Sans (>= 16sp, line height >= 1.4)
val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = FredokaFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 38.sp,
        lineHeight = 48.sp,
        letterSpacing = (-0.5).sp
    ),
    displayMedium = TextStyle(
        fontFamily = FredokaFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 40.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FredokaFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 34.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FredokaFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FredokaFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 18.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = WorkSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    // Body >= 16sp with line height >= 1.4 (~23-24sp)
    bodyLarge = TextStyle(
        fontFamily = WorkSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 25.sp,
        letterSpacing = 0.15.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = WorkSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.25.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FredokaFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
        fontFamily = WorkSansFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.5.sp
    )
)

// Margin note style with Caveat
val MarginNoteStyle = TextStyle(
    fontFamily = CaveatFamily,
    fontWeight = FontWeight.Bold,
    fontSize = 18.sp,
    lineHeight = 24.sp,
    letterSpacing = 0.5.sp
)
