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
    primary = PrimaryTeal,
    secondary = PrimaryTealDark,
    tertiary = CardBackgroundAI,
    background = BackgroundLight,
    surface = Color.White,
    surfaceVariant = InputBackground,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = PrimaryTeal,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary
)

@Composable
fun BusLensTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme // Force Immersive Light Theme for now

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
