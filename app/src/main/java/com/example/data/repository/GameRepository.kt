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
        if (gameDao.getGameCount() == 0) {
            val defaultGames = listOf(
                GameEntity(
                    title = "Mobile Legends: Bang Bang",
                    packageName = "com.mobile.legends",
                    category = "MOBA",
                    playTimeMinutes = 420,
                    performanceProfile = "BEAST",
                    targetFps = 120,
                    isFavorite = true,
                    bannerColorHex = "#00F0FF",
                    iconSymbol = "moba",
                    gamingModeEnabled = true,
                    blockNotification = true,
                    lockRotation = true,
                    keepScreenAwake = true,
                    gamingTimerEnabled = true,
                    animationEnabled = true
                ),
                GameEntity(
                    title = "PUBG Mobile",
                    packageName = "com.tencent.ig",
                    category = "Battle Royale",
                    playTimeMinutes = 380,
                    performanceProfile = "BEAST",
                    targetFps = 90,
                    isFavorite = true,
                    bannerColorHex = "#00FF66",
                    iconSymbol = "shooter",
                    gamingModeEnabled = true,
                    blockNotification = true,
                    lockRotation = true,
                    keepScreenAwake = true,
                    gamingTimerEnabled = true,
                    animationEnabled = true
                ),
                GameEntity(
                    title = "Genshin Impact",
                    packageName = "com.miHoYo.GenshinImpact",
                    category = "Action RPG",
                    playTimeMinutes = 540,
                    performanceProfile = "BEAST",
                    targetFps = 60,
                    isFavorite = true,
                    bannerColorHex = "#B026FF",
                    iconSymbol = "rpg",
                    gamingModeEnabled = true,
                    blockNotification = true,
                    lockRotation = true,
                    keepScreenAwake = true,
                    gamingTimerEnabled = true,
                    animationEnabled = true
                ),
                GameEntity(
                    title = "Free Fire MAX",
                    packageName = "com.dts.freefiremax",
                    category = "Battle Royale",
                    playTimeMinutes = 210,
                    performanceProfile = "BALANCED",
                    targetFps = 90,
                    isFavorite = false,
                    bannerColorHex = "#FF0055",
                    iconSymbol = "shooter",
                    gamingModeEnabled = true,
                    blockNotification = true,
                    lockRotation = false,
                    keepScreenAwake = true,
                    gamingTimerEnabled = true,
                    animationEnabled = true
                ),
                GameEntity(
                    title = "Call of Duty: Mobile",
                    packageName = "com.activision.callofduty.shooter",
                    category = "FPS",
                    playTimeMinutes = 290,
                    performanceProfile = "BEAST",
                    targetFps = 120,
                    isFavorite = false,
                    bannerColorHex = "#FFB800",
                    iconSymbol = "shooter",
                    gamingModeEnabled = true,
                    blockNotification = true,
                    lockRotation = true,
                    keepScreenAwake = true,
                    gamingTimerEnabled = true,
                    animationEnabled = true
                ),
                GameEntity(
                    title = "Honor of Kings",
                    packageName = "com.levelinfinite.sgameGlobal",
                    category = "MOBA",
                    playTimeMinutes = 150,
                    performanceProfile = "BALANCED",
                    targetFps = 120,
                    isFavorite = false,
                    bannerColorHex = "#00A8FF",
                    iconSymbol = "moba",
                    gamingModeEnabled = true,
                    blockNotification = true,
                    lockRotation = true,
                    keepScreenAwake = true,
                    gamingTimerEnabled = true,
                    animationEnabled = true
                ),
                GameEntity(
                    title = "Roblox",
                    packageName = "com.roblox.client",
                    category = "Sandbox",
                    playTimeMinutes = 180,
                    performanceProfile = "ECO",
                    targetFps = 60,
                    isFavorite = false,
                    bannerColorHex = "#00FFCC",
                    iconSymbol = "sandbox",
                    gamingModeEnabled = true,
                    blockNotification = false,
                    lockRotation = false,
                    keepScreenAwake = true,
                    gamingTimerEnabled = true,
                    animationEnabled = true
                ),
                GameEntity(
                    title = "CarX Drift Racing 2",
                    packageName = "com.CarXTech.carxdr2",
                    category = "Racing",
                    playTimeMinutes = 115,
                    performanceProfile = "BEAST",
                    targetFps = 120,
                    isFavorite = false,
                    bannerColorHex = "#FF5500",
                    iconSymbol = "racing",
                    gamingModeEnabled = true,
                    blockNotification = true,
                    lockRotation = true,
                    keepScreenAwake = true,
                    gamingTimerEnabled = true,
                    animationEnabled = true
                )
            )
            gameDao.insertGames(defaultGames)

            // Seed initial history sessions
            val now = System.currentTimeMillis()
            val initialSessions = listOf(
                GameSessionEntity(
                    gameId = 1,
                    gameTitle = "Mobile Legends: Bang Bang",
                    packageName = "com.mobile.legends",
                    bannerColorHex = "#00F0FF",
                    startTimeMillis = now - (3600 * 1000 * 2), // 2 hours ago
                    durationSeconds = 2700, // 45 minutes
                    blockNotificationUsed = true,
                    lockRotationUsed = true,
                    keepAwakeUsed = true
                ),
                GameSessionEntity(
                    gameId = 2,
                    gameTitle = "PUBG Mobile",
                    packageName = "com.tencent.ig",
                    bannerColorHex = "#00FF66",
                    startTimeMillis = now - (3600 * 1000 * 5), // 5 hours ago
                    durationSeconds = 3600, // 60 minutes
                    blockNotificationUsed = true,
                    lockRotationUsed = true,
                    keepAwakeUsed = true
                ),
                GameSessionEntity(
                    gameId = 3,
                    gameTitle = "Genshin Impact",
                    packageName = "com.miHoYo.GenshinImpact",
                    bannerColorHex = "#B026FF",
                    startTimeMillis = now - (3600 * 1000 * 24), // 1 day ago
                    durationSeconds = 4800, // 80 minutes
                    blockNotificationUsed = true,
                    lockRotationUsed = true,
                    keepAwakeUsed = true
                )
            )
            initialSessions.forEach { sessionDao.insertSession(it) }
        }
    }
}
