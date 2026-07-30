package com.example.data.repository

import com.example.data.local.GameDao
import com.example.data.local.GameEntity
import com.example.data.local.GameSessionDao
import com.example.data.local.GameSessionEntity
import kotlinx.coroutines.flow.Flow

class GameRepository(
    private val gameDao: GameDao,
    private val sessionDao: GameSessionDao
) {
    val allGames: Flow<List<GameEntity>> = gameDao.getAllGames()
    val favoriteGames: Flow<List<GameEntity>> = gameDao.getFavoriteGames()
    val allSessions: Flow<List<GameSessionEntity>> = sessionDao.getAllSessions()

    suspend fun insert(game: GameEntity): Long = gameDao.insertGame(game)

    suspend fun update(game: GameEntity) = gameDao.updateGame(game)

    suspend fun delete(game: GameEntity) = gameDao.deleteGame(game)

    suspend fun recordPlaySession(gameId: Int, addedMinutes: Long) {
        gameDao.recordPlaySession(gameId, addedMinutes)
    }

    suspend fun updatePerformanceProfile(gameId: Int, profile: String, targetFps: Int) {
        gameDao.updatePerformanceProfile(gameId, profile, targetFps)
    }

    suspend fun toggleFavorite(gameId: Int, isFavorite: Boolean) {
        gameDao.toggleFavorite(gameId, isFavorite)
    }

    suspend fun updateGameGamingProfile(
        gameId: Int,
        gamingMode: Boolean,
        blockNotif: Boolean,
        lockRot: Boolean,
        keepAwake: Boolean,
        timerEnabled: Boolean,
        animEnabled: Boolean
    ) {
        gameDao.updateGameGamingProfile(
            gameId = gameId,
            gamingMode = gamingMode,
            blockNotif = blockNotif,
            lockRot = lockRot,
            keepAwake = keepAwake,
            timerEnabled = timerEnabled,
            animEnabled = animEnabled
        )
    }

    suspend fun insertSession(session: GameSessionEntity): Long = sessionDao.insertSession(session)

    suspend fun deleteSession(session: GameSessionEntity) = sessionDao.deleteSession(session)

    suspend fun clearAllSessions() = sessionDao.clearAllSessions()

    suspend fun seedInitialGamesIfEmpty() {
        // Do not seed fake games or fake sessions. Real installed games are scanned via InstalledAppScanner.
    }
}
