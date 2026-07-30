package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM games ORDER BY lastPlayedTimestamp DESC")
    fun getAllGames(): Flow<List<GameEntity>>

    @Query("SELECT * FROM games WHERE isFavorite = 1 ORDER BY lastPlayedTimestamp DESC")
    fun getFavoriteGames(): Flow<List<GameEntity>>

    @Query("SELECT * FROM games WHERE id = :id")
    suspend fun getGameById(id: Int): GameEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGame(game: GameEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGames(games: List<GameEntity>)

    @Update
    suspend fun updateGame(game: GameEntity)

    @Delete
    suspend fun deleteGame(game: GameEntity)

    @Query("UPDATE games SET playTimeMinutes = playTimeMinutes + :addedMinutes, lastPlayedTimestamp = :timestamp WHERE id = :gameId")
    suspend fun recordPlaySession(gameId: Int, addedMinutes: Long, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE games SET performanceProfile = :profile, targetFps = :targetFps WHERE id = :gameId")
    suspend fun updatePerformanceProfile(gameId: Int, profile: String, targetFps: Int)

    @Query("UPDATE games SET isFavorite = :isFavorite WHERE id = :gameId")
    suspend fun toggleFavorite(gameId: Int, isFavorite: Boolean)

    @Query("UPDATE games SET gamingModeEnabled = :gamingMode, blockNotification = :blockNotif, lockRotation = :lockRot, keepScreenAwake = :keepAwake, gamingTimerEnabled = :timerEnabled, animationEnabled = :animEnabled WHERE id = :gameId")
    suspend fun updateGameGamingProfile(
        gameId: Int,
        gamingMode: Boolean,
        blockNotif: Boolean,
        lockRot: Boolean,
        keepAwake: Boolean,
        timerEnabled: Boolean,
        animEnabled: Boolean
    )

    @Query("SELECT COUNT(*) FROM games")
    suspend fun getGameCount(): Int
}
