package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val gameName: String,
    val rank: String,
    val level: Int,
    val winCount: Int,
    val loseCount: Int,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis()
) {
    val totalMatches: Int
        get() = winCount + loseCount

    val winRatePercent: Float
        get() = if (totalMatches > 0) (winCount.toFloat() / totalMatches * 100f) else 0f
}
