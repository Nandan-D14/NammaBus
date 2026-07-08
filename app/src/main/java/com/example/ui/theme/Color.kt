package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Exact requested palette colors from image:
val ThemePrimary = Color(0xFF000000)     // Black
val ThemeSecondary = Color(0xFF8BC34A)   // Light Green
val ThemeTertiary = Color(0xFF4CAF50)    // Green
val ThemeNeutral = Color(0xFFFFFFFF)     // White

// Map original variables to modern theme colors for system compatibility
val PrimaryTeal = ThemeSecondary         // Vibrant action blue
val PrimaryTealDark = ThemePrimary       // Premium slate navy
val BackgroundLight = ThemeNeutral       // Off-white background
val TextPrimary = ThemePrimary           // Deep slate body text
val TextSecondary = Color(0xFF555555)    // Modern slate secondary text

val CardBackgroundAI = Color(0xFFF1F8E9)  // Light blue for AI response highlight
val CardBorderAI = Color(0xFFDCEDC8)      // Border for AI responses
val InputBackground = Color(0xFFF5F5F5)   // Slate gray input background

val NavIndicator = Color(0xFFDCEDC8)      // Selected nav tab glow
val NavSelectedIcon = Color(0xFF33691E)   // Intense active tab blue

val BrandGradient = listOf(ThemeSecondary, ThemePrimary)
val GreenGradient = listOf(ThemeTertiary, Color(0xFF388E3C))

