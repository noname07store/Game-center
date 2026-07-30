package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScreenshotFavoriteDao {
    @Query("SELECT uriPath FROM screenshot_favorites WHERE isFavorite = 1")
    fun getFavoriteUriPaths(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setFavorite(favorite: ScreenshotFavoriteEntity)

    @Query("DELETE FROM screenshot_favorites WHERE uriPath = :uriPath")
    suspend fun removeFavorite(uriPath: String)
}
