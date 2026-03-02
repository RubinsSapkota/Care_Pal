package com.example.carepal.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Base palette
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)
val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

// Apple-inspired soft accents (minimalist but warm)
val SoftBlue = Color(0xFF5B9BD5)
val SoftGreen = Color(0xFF6BCB77)
val SoftCoral = Color(0xFFE88B8B)
val SoftLavender = Color(0xFFB8A9C9)
val SoftMint = Color(0xFF7DD3C0)
val SoftAmber = Color(0xFFE8C547)
val SoftPeach = Color(0xFFF5C6AA)
val SoftSlate = Color(0xFF8E9AAF)

// Surfaces (clean, minimal)
val SurfaceLight = Color(0xFFF8F9FC)
val CardLight = Color(0xFFFFFFFF)
val OutlineLight = Color(0xFFE8EAEF)

// High contrast (accessibility)
private val HighContrastLightBg = Color(0xFFFFFFFF)
private val HighContrastLightSurface = Color(0xFFF5F5F5)
private val HighContrastLightOn = Color(0xFF000000)
private val HighContrastLightOutline = Color(0xFF000000)
private val HighContrastDarkBg = Color(0xFF000000)
private val HighContrastDarkSurface = Color(0xFF1A1A1A)
private val HighContrastDarkOn = Color(0xFFFFFFFF)
private val HighContrastDarkOutline = Color(0xFFFFFFFF)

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
