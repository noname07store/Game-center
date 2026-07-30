package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameSessionDao {
    @Query("SELECT * FROM game_sessions ORDER BY startTimeMillis DESC")
    fun getAllSessions(): Flow<List<GameSessionEntity>>

    @Query("SELECT * FROM game_sessions WHERE gameId = :gameId ORDER BY startTimeMillis DESC")
    fun getSessionsForGame(gameId: Int): Flow<List<GameSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: GameSessionEntity): Long

    @Delete
    suspend fun deleteSession(session: GameSessionEntity)

    @Query("DELETE FROM game_sessions")
    suspend fun clearAllSessions()
}
