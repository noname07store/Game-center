package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "screenshot_favorites")
data class ScreenshotFavoriteEntity(
    @PrimaryKey val uriPath: String,
    val isFavorite: Boolean = true,
    val timestamp: Long = System.currentTimeMillis()
)
