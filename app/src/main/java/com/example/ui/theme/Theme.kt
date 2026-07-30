package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class GamingThemeMode {
    CYBER_CYAN,
    NEON_VIOLET,
    EMERALD_GREEN,
    CRIMSON_RED,
    GOLD_VIPER
}

fun getGamingColorScheme(themeMode: GamingThemeMode, isDark: Boolean = true) = when (themeMode) {
    GamingThemeMode.CYBER_CYAN -> darkColorScheme(
        primary = NeonCyanPrimary,
        onPrimary = Color.Black,
        primaryContainer = Color(0xFF003840),
        onPrimaryContainer = NeonCyanPrimary,
        secondary = NeonCyanSecondary,
        onSecondary = Color.Black,
        background = DarkBackground,
        onBackground = Color.White,
        surface = DarkSurface,
        onSurface = Color.White,
        surfaceVariant = DarkSurfaceElevated,
        onSurfaceVariant = Color(0xFFA0AEC0),
        outline = DarkSurfaceBorder
    )
    GamingThemeMode.NEON_VIOLET -> darkColorScheme(
        primary = CyberVioletPrimary,
        onPrimary = Color.White,
        primaryContainer = Color(0xFF320A4E),
        onPrimaryContainer = CyberVioletPrimary,
        secondary = CyberVioletSecondary,
        onSecondary = Color.White,
        background = DarkBackground,
        onBackground = Color.White,
        surface = DarkSurface,
        onSurface = Color.White,
        surfaceVariant = DarkSurfaceElevated,
        onSurfaceVariant = Color(0xFFA0AEC0),
        outline = DarkSurfaceBorder
    )
    GamingThemeMode.EMERALD_GREEN -> darkColorScheme(
        primary = EmeraldGreenPrimary,
        onPrimary = Color.Black,
        primaryContainer = Color(0xFF003B17),
        onPrimaryContainer = EmeraldGreenPrimary,
        secondary = EmeraldGreenSecondary,
        onSecondary = Color.Black,
        background = DarkBackground,
        onBackground = Color.White,
        surface = DarkSurface,
        onSurface = Color.White,
        surfaceVariant = DarkSurfaceElevated,
        onSurfaceVariant = Color(0xFFA0AEC0),
        outline = DarkSurfaceBorder
    )
    GamingThemeMode.CRIMSON_RED -> darkColorScheme(
        primary = CrimsonRedPrimary,
        onPrimary = Color.White,
        primaryContainer = Color(0xFF4A0019),
        onPrimaryContainer = CrimsonRedPrimary,
        secondary = CrimsonRedSecondary,
        onSecondary = Color.White,
        background = DarkBackground,
        onBackground = Color.White,
        surface = DarkSurface,
        onSurface = Color.White,
        surfaceVariant = DarkSurfaceElevated,
        onSurfaceVariant = Color(0xFFA0AEC0),
        outline = DarkSurfaceBorder
    )
    GamingThemeMode.GOLD_VIPER -> darkColorScheme(
        primary = GoldViperPrimary,
        onPrimary = Color.Black,
        primaryContainer = Color(0xFF4A3500),
        onPrimaryContainer = GoldViperPrimary,
        secondary = GoldViperSecondary,
        onSecondary = Color.Black,
        background = DarkBackground,
        onBackground = Color.White,
        surface = DarkSurface,
        onSurface = Color.White,
        surfaceVariant = DarkSurfaceElevated,
        onSurfaceVariant = Color(0xFFA0AEC0),
        outline = DarkSurfaceBorder
    )
}

@Composable
fun Noname07GameCenterTheme(
    gamingThemeMode: GamingThemeMode = GamingThemeMode.CYBER_CYAN,
    darkTheme: Boolean = true, // Default to true for gaming space vibe
    content: @Composable () -> Unit
) {
    val colorScheme = getGamingColorScheme(gamingThemeMode, darkTheme)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity
                ?: (view.context as? android.content.ContextWrapper)?.baseContext as? Activity
            if (activity != null) {
                val window = activity.window
                window.statusBarColor = DarkBackground.toArgb()
                window.navigationBarColor = DarkBackground.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
