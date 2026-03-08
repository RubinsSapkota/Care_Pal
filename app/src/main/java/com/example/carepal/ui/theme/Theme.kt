package com.example.carepal.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// When the user has dark mode on and high contrast is off, I use these colours (purples/pinks).
private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80,
    background = Color(0xFF1C1B1F),
    surface = Color(0xFF2D2B30)
)

// When the user has light mode on, I use these soft colours (blue, green, coral) so the app feels calm and clear.
private val LightColorScheme = lightColorScheme(
    primary = SoftBlue,
    secondary = SoftGreen,
    tertiary = SoftCoral,
    primaryContainer = SoftBlue.copy(alpha = 0.15f),
    secondaryContainer = SoftGreen.copy(alpha = 0.15f),
    tertiaryContainer = SoftCoral.copy(alpha = 0.15f),
    background = SurfaceLight,
    surface = CardLight,
    surfaceVariant = Color(0xFFF0F1F5),
    outline = OutlineLight,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onPrimaryContainer = Color(0xFF1E3A5F),
    onSecondaryContainer = Color(0xFF1B3D1F),
    onTertiaryContainer = Color(0xFF5C2C2C)
)

/**
 * This is my main theme. I wrap the whole app in it so every screen uses the same colours and text sizes.
 * I pick the colour scheme in this order: (1) if the user turned on high contrast, use those colours;
 * (2) if the device is Android 12+ and we’re using dynamic colours, use the system ones (from the wallpaper);
 * (3) if it’s dark mode, use my dark palette; (4) otherwise use my light palette. I also scale all text
 * with the user’s font size setting (from Accessibility) so nothing is too small to read.
 */
@Composable
fun CarePalTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    highContrast: Boolean = false,
    fontScale: Float = 1f,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        highContrast && darkTheme -> HighContrastDarkColorScheme
        highContrast && !darkTheme -> HighContrastLightColorScheme
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            // Android 12+ can use the system’s dynamic colours (from the wallpaper).
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = scaledTypography(fontScale),
        content = content
    )
}