package com.videofetcher.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val AppTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.48).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum"
    )
)

private val DarkColorPalette = darkColorScheme(
    primary = Color(0xFFFEFEFE), // Slightly off-white to bypass OS Force-Dark inversion
    onPrimary = Color(0xFF010101), // Slightly off-black
    background = Color.Black,
    surface = Color(0xFF121212),
    onSurface = Color(0xFFFEFEFE),
    surfaceVariant = Color(0xFF18181B),
    onSurfaceVariant = Color(0xFFA1A1AA),
    outline = Color(0xFF27272A),
    outlineVariant = Color(0xFF3F3F46),
    secondaryContainer = Color(0xFF121212),
    onSecondaryContainer = Color(0xFFFEFEFE),
    errorContainer = Color(0xFF121212), // Fixes the pink error card
    onErrorContainer = Color(0xFFFEFEFE),
    error = Color.Red,
    onError = Color(0xFFFEFEFE),
    tertiary = Color(0xFF00C853), // Green for success/completion
    surfaceTint = Color.Transparent // Disables the default purple elevation glow entirely!
)

private val LightColorPalette = lightColorScheme(
    background = Color(0xFFFEFEFE), // Slightly off-white to bypass OS Force-Dark inversion
    surface = Color(0xFFFEFEFE),
    onSurface = Color(0xFF010101), // Slightly off-black
    primary = Color(0xFF010101),
    onPrimary = Color(0xFFFEFEFE),
    surfaceVariant = Color(0xFFF9FAFB),
    onSurfaceVariant = Color(0xFF4B5563),
    outline = Color(0xFFE5E7EB),
    outlineVariant = Color(0xFFD1D5DB),
    secondaryContainer = Color(0xFFF9FAFB),
    onSecondaryContainer = Color(0xFF010101),
    errorContainer = Color(0xFFFEFEFE),
    onErrorContainer = Color(0xFF010101),
    error = Color.Red,
    onError = Color(0xFFFEFEFE),
    tertiary = Color(0xFF00C853),
    surfaceTint = Color.Transparent
)

@Composable
fun VideoFetcherTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorPalette else LightColorPalette

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}