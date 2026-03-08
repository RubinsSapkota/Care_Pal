package com.example.carepal.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// =============================================================================
// I keep all my app colours here. Each colour is written in hex: 0xFF then red, green, blue (e.g. 0xFFRRGGBB).
// =============================================================================

// These are for the default dark theme (purples and pinks).
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)
val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

// I use these soft colours for the light theme so the app feels friendly and easy on the eyes.
val SoftBlue = Color(0xFF5B9BD5)
val SoftGreen = Color(0xFF6BCB77)
val SoftCoral = Color(0xFFE88B8B)
val SoftLavender = Color(0xFFB8A9C9)
val SoftMint = Color(0xFF7DD3C0)
val SoftAmber = Color(0xFFE8C547)
val SoftPeach = Color(0xFFF5C6AA)
val SoftSlate = Color(0xFF8E9AAF)

// Background and card colours for the light theme – light grey and white.
val SurfaceLight = Color(0xFFF8F9FC)
val CardLight = Color(0xFFFFFFFF)
val OutlineLight = Color(0xFFE8EAEF)

// When the user turns on “High contrast” in Settings, I use these: strong black and white and clear borders
// so people with low vision can see everything clearly.
private val HighContrastLightBg = Color(0xFFFFFFFF)
private val HighContrastLightSurface = Color(0xFFF5F5F5)
private val HighContrastLightOn = Color(0xFF000000)
private val HighContrastLightOutline = Color(0xFF000000)
private val HighContrastDarkBg = Color(0xFF000000)
private val HighContrastDarkSurface = Color(0xFF1A1A1A)
private val HighContrastDarkOn = Color(0xFFFFFFFF)
private val HighContrastDarkOutline = Color(0xFFFFFFFF)

// The full light and dark schemes for high-contrast mode. Theme.kt switches to these when the user enables it.
val HighContrastLightColorScheme = lightColorScheme(
    primary = Color(0xFF0066CC),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCE0FF),
    onPrimaryContainer = HighContrastLightOn,
    secondary = Color(0xFF006D32),
    onSecondary = Color.White,
    tertiary = Color(0xFFB71C1C),
    onTertiary = Color.White,
    background = HighContrastLightBg,
    onBackground = HighContrastLightOn,
    surface = HighContrastLightSurface,
    onSurface = HighContrastLightOn,
    surfaceVariant = HighContrastLightSurface,
    onSurfaceVariant = HighContrastLightOn,
    outline = HighContrastLightOutline,
    error = Color(0xFFB71C1C),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = HighContrastLightOn
)

val HighContrastDarkColorScheme = darkColorScheme(
    primary = Color(0xFF99CCFF),
    onPrimary = HighContrastDarkOn,
    primaryContainer = Color(0xFF004A77),
    onPrimaryContainer = Color(0xFFE3F2FF),
    secondary = Color(0xFF7DD99E),
    onSecondary = HighContrastDarkOn,
    tertiary = Color(0xFFFFB4AB),
    onTertiary = HighContrastDarkOn,
    background = HighContrastDarkBg,
    onBackground = HighContrastDarkOn,
    surface = HighContrastDarkSurface,
    onSurface = HighContrastDarkOn,
    surfaceVariant = HighContrastDarkSurface,
    onSurfaceVariant = HighContrastDarkOn,
    outline = HighContrastDarkOutline,
    error = Color(0xFFFFB4AB),
    onError = HighContrastDarkOn,
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)
