package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_profiles")
data class GameProfileEntity(
    @PrimaryKey
    val packageName: String,
    val gameTitle: String,
    val gamingModeEnabled: Boolean = true,
    val overlayEnabled: Boolean = true,
    val timerEnabled: Boolean = true,
    val notificationBlockEnabled: Boolean = true,
    val overlayTheme: String = "Cyber Blue", // Neon Green, Cyber Blue, Purple Gaming, Red Warrior
    val overlaySize: String = "Medium" // Small, Medium, Large
)
