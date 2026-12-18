package com.fittrackpro.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object FitColors {
    val Background = Color(0xFF0B0B0D)      // Matte black
    val Surface = Color(0xFF141417)         // Deep charcoal card
    val SurfaceElevated = Color(0xFF1C1C21) // Elevated input/sheet surface
    val Border = Color(0xFF26262D)          // Subtle hairline border
    val NeonGreen = Color(0xFF39E75F)       // Primary neon green accent
    val NeonGreenDim = Color(0xFF132A19)    // Subtle tinted badge surface
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFB4B4BC)
    val TextMuted = Color(0xFF7D7D87)
    val CarbsCyan = Color(0xFF38BDF8)
    val FatAmber = Color(0xFFFBBF24)
    val WaterBlue = Color(0xFF60A5FA)
    val DangerRed = Color(0xFFFF5A5F)
}

private val FitDarkColorScheme = darkColorScheme(
    primary = FitColors.NeonGreen,
    onPrimary = Color(0xFF08140B),
    secondary = FitColors.CarbsCyan,
    tertiary = FitColors.FatAmber,
    background = FitColors.Background,
    onBackground = FitColors.TextPrimary,
    surface = FitColors.Surface,
    onSurface = FitColors.TextPrimary,
    surfaceVariant = FitColors.SurfaceElevated,
    onSurfaceVariant = FitColors.TextSecondary,
    outline = FitColors.Border,
    error = FitColors.DangerRed
)

val FitTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        letterSpacing = (-0.5).sp,
        color = FitColors.TextPrimary
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        letterSpacing = (-0.2).sp,
        color = FitColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        color = FitColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = FitColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        color = FitColors.TextMuted
    )
)

@Composable
fun FitTrackProTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FitDarkColorScheme,
        typography = FitTypography,
        content = content
    )
}
