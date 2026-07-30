package com.example.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.Grid3x3
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.ui.graphics.vector.ImageVector

import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Share

sealed class NavRoute(val route: String, val title: String, val icon: ImageVector) {
    object Splash : NavRoute("splash", "Splash", Icons.Default.RocketLaunch)
    object Dashboard : NavRoute("dashboard", "Dashboard", Icons.Default.SportsEsports)
    object GamingMode : NavRoute("gaming_mode", "Gaming Mode", Icons.Default.ElectricBolt)
    object AiAssistant : NavRoute("ai_assistant", "AI Assistant", Icons.Default.AutoAwesome)
    object Performance : NavRoute("performance", "Monitor", Icons.Default.DeveloperBoard)
    object Gallery : NavRoute("gallery", "Gallery", Icons.Default.PhotoCamera)
    object Achievements : NavRoute("achievements", "Tracker", Icons.Default.EmojiEvents)
    object GameProfile : NavRoute("game_profile", "Game Profile", Icons.Default.Gamepad)
    object Library : NavRoute("library", "Collection", Icons.Default.Grid3x3)
    object Settings : NavRoute("settings", "Control", Icons.Default.Settings)
    object About : NavRoute("about", "About", Icons.Default.Info)
    object DebugMode : NavRoute("debug_mode", "Debug Mode", Icons.Default.BugReport)
    object SocialMedia : NavRoute("social_media", "Follow NONAME07", Icons.Default.Share)
    object DeveloperCenter : NavRoute("developer_center", "Developer Center", Icons.Default.Code)
}

val bottomNavItems = listOf(
    NavRoute.Dashboard,
    NavRoute.GameProfile,
    NavRoute.AiAssistant,
    NavRoute.GamingMode,
    NavRoute.Gallery,
    NavRoute.Achievements,
    NavRoute.Settings
)
