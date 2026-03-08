package com.example.carepal.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** I multiply a font size by the user’s scale (e.g. 1.2 for “Large”) and return it in sp. I never go below 1 so text stays readable. */
private fun scaleSp(value: Float, scale: Float) = (value * scale).toInt().coerceAtLeast(1).sp

/**
 * I build the full set of text styles (title, body, label, etc.) with every size scaled by [fontScale].
 * So when the user picks “Large” in Settings, all text in the app gets bigger. CarePalTheme calls this
 * and passes the user’s font scale from AccessibilityPreferences.
 */
fun scaledTypography(fontScale: Float): Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = scaleSp(16f, fontScale),
        lineHeight = scaleSp(26f, fontScale),
        letterSpacing = scaleSp(0.5f, fontScale)
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = scaleSp(14f, fontScale),
        lineHeight = scaleSp(22f, fontScale),
        letterSpacing = scaleSp(0.25f, fontScale)
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = scaleSp(22f, fontScale),
        lineHeight = scaleSp(28f, fontScale),
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = scaleSp(16f, fontScale),
        lineHeight = scaleSp(24f, fontScale),
        letterSpacing = 0.15.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = scaleSp(14f, fontScale),
        lineHeight = scaleSp(20f, fontScale),
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = scaleSp(12f, fontScale),
        lineHeight = scaleSp(16f, fontScale),
        letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = scaleSp(11f, fontScale),
        lineHeight = scaleSp(16f, fontScale),
        letterSpacing = 0.5.sp
    )
)

// If no scale is set, I use 100% (1f).
val Typography = scaledTypography(1f)