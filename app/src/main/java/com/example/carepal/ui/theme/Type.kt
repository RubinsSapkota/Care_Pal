package com.example.carepal.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private fun scaleSp(value: Float, scale: Float) = (value * scale).toInt().coerceAtLeast(1).sp

/** Typography with [fontScale] for accessibility (Small / Medium / Large / Extra large). */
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

// Default typography at scale 1f
val Typography = scaledTypography(1f)