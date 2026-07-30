package com.example.data.repository

import com.example.data.local.GameProfileDao
import com.example.data.local.GameProfileEntity
import kotlinx.coroutines.flow.Flow

class GameProfileRepository(
    private val gameProfileDao: GameProfileDao
) {
    val allProfiles: Flow<List<GameProfileEntity>> = gameProfileDao.getAllProfiles()

    suspend fun getProfile(packageName: String): GameProfileEntity? {
        return gameProfileDao.getProfileByPackage(packageName)
    }

    suspend fun saveProfile(profile: GameProfileEntity) {
        gameProfileDao.insertOrUpdateProfile(profile)
    }

    suspend fun saveAllProfiles(profiles: List<GameProfileEntity>) {
        gameProfileDao.insertAll(profiles)
    }

    suspend fun deleteProfile(packageName: String) {
        gameProfileDao.deleteProfile(packageName)
    }

    suspend fun deleteAllProfiles() {
        gameProfileDao.deleteAll()
    }
}
