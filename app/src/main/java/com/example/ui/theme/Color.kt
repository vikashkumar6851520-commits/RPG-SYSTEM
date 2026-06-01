package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Premium HUD Palette
val DarkBg = Color(0xFF030712)       // Deep black-blue space background
val PanelBg = Color(0xFF0D1127)      // Cyan-blue framed dark panels
val PanelBgLighter = Color(0xFF161C3D) // Focus panels

val CyanGlow = Color(0xFF00E5FF)     // Level up indicator, primary accent
val PurpleEvolution = Color(0xFF9151FF) // Evolution status triggers
val SilverText = Color(0xFFB0C4DE)   // Clean sci-fi blueish text
val PureWhite = Color(0xFFFFFFFF)

// Secondary/Status tones
val VitalityTeal = Color(0xFF00F1C4)  // Calmer recovery days
val RedDebuff = Color(0xFFFF495F)     // Burnout/failure status
val AbilityPointGold = Color(0xFFFFD700) // Golden ability point allocation

fun getLevelThemeColor(level: Int): Color {
    return when {
        level <= 3 -> CyanGlow
        level <= 6 -> VitalityTeal
        level <= 9 -> AbilityPointGold
        else -> PurpleEvolution
    }
}

