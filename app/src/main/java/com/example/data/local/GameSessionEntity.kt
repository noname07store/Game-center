package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_sessions")
data class GameSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val gameId: Int,
    val gameTitle: String,
    val packageName: String,
    val bannerColorHex: String = "#00F0FF",
    val startTimeMillis: Long = System.currentTimeMillis(),
    val durationSeconds: Long = 0,
    val blockNotificationUsed: Boolean = true,
    val lockRotationUsed: Boolean = true,
    val keepAwakeUsed: Boolean = true
)
