package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val packageName: String,
    val category: String,
    val playTimeMinutes: Long = 0,
    val lastPlayedTimestamp: Long = System.currentTimeMillis(),
    val performanceProfile: String = "BEAST", // BEAST, BALANCED, ECO
    val targetFps: Int = 120,
    val isFavorite: Boolean = false,
    val bannerColorHex: String = "#00F0FF",
    val iconSymbol: String = "gamepad",
    val gamingModeEnabled: Boolean = true,
    val blockNotification: Boolean = true,
    val lockRotation: Boolean = true,
    val keepScreenAwake: Boolean = true,
    val gamingTimerEnabled: Boolean = true,
    val animationEnabled: Boolean = true
)
