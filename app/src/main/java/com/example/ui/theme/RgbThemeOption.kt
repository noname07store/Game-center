package com.example.ui.theme

import androidx.compose.ui.graphics.Color

data class RgbThemeOption(
    val id: String,
    val name: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val glowColor: Color,
    val cardBackground: Color,
    val gamingThemeMode: GamingThemeMode
) {
    companion object {
        val NEON_GREEN = RgbThemeOption(
            id = "neon_green",
            name = "Neon Green",
            primaryColor = Color(0xFF00FF66),
            secondaryColor = Color(0xFF00E5FF),
            glowColor = Color(0xFF00FF66),
            cardBackground = Color(0xFF0A1F14),
            gamingThemeMode = GamingThemeMode.EMERALD_GREEN
        )

        val CYBER_BLUE = RgbThemeOption(
            id = "cyber_blue",
            name = "Cyber Blue",
            primaryColor = Color(0xFF00F0FF),
            secondaryColor = Color(0xFF7000FF),
            glowColor = Color(0xFF00F0FF),
            cardBackground = Color(0xFF0D172A),
            gamingThemeMode = GamingThemeMode.CYBER_CYAN
        )

        val PURPLE_GAMING = RgbThemeOption(
            id = "purple_gaming",
            name = "Purple Gaming",
            primaryColor = Color(0xFFB026FF),
            secondaryColor = Color(0xFFFF007A),
            glowColor = Color(0xFFB026FF),
            cardBackground = Color(0xFF1B0D2A),
            gamingThemeMode = GamingThemeMode.NEON_VIOLET
        )

        val RED_WARRIOR = RgbThemeOption(
            id = "red_warrior",
            name = "Red Warrior",
            primaryColor = Color(0xFFFF2A4D),
            secondaryColor = Color(0xFFFF8800),
            glowColor = Color(0xFFFF2A4D),
            cardBackground = Color(0xFF210A10),
            gamingThemeMode = GamingThemeMode.CRIMSON_RED
        )

        val ALL_THEMES = listOf(NEON_GREEN, CYBER_BLUE, PURPLE_GAMING, RED_WARRIOR)

        fun fromName(name: String): RgbThemeOption {
            return ALL_THEMES.find { it.name.equals(name, ignoreCase = true) || it.id.equals(name, ignoreCase = true) }
                ?: CYBER_BLUE
        }
    }
}

enum class OverlayStyleOption(val title: String, val description: String) {
    STYLE_1_FULL_HUD("Style 1: Full HUD", "FPS, RAM, TEMP, CPU, BAT & Ping Telemetry"),
    STYLE_2_MINIMAL("Style 2: Minimal Mode", "Compact Pill Badge with FPS & RAM"),
    STYLE_3_GAMING_HUD("Style 3: Gaming HUD", "Pro Gaming Header Bar with RGB Status Rings")
}
