package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = ThemePrimary,
    secondary = ThemeSecondary,
    tertiary = ThemeTertiary,
    background = ThemeNeutral,
    surface = Color.White,
    surfaceVariant = InputBackground,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF94A3B8), // Lighter Navy
    secondary = ThemeSecondary, // Blue
    tertiary = ThemeTertiary, // Emerald
    background = ThemePrimary, // Dark Navy Background
    surface = Color(0xFF1E293B), // Card background
    surfaceVariant = Color(0xFF334155), // Card border / input
    onPrimary = ThemePrimary,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = ThemeNeutral, // Off-White Text
    onSurface = ThemeNeutral,
    onSurfaceVariant = Color(0xFF94A3B8) // Slate text
)

@Composable
fun BusLensTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
