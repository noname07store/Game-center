package com.example.data.repository

import com.example.data.local.AchievementDao
import com.example.data.local.AchievementEntity
import kotlinx.coroutines.flow.Flow

class AchievementRepository(private val achievementDao: AchievementDao) {

    val allAchievements: Flow<List<AchievementEntity>> = achievementDao.getAllAchievements()

    fun getAchievementsByGame(gameName: String): Flow<List<AchievementEntity>> {
        return achievementDao.getAchievementsByGame(gameName)
    }

    suspend fun insert(achievement: AchievementEntity): Long {
        return achievementDao.insertAchievement(achievement)
    }

    suspend fun update(achievement: AchievementEntity) {
        achievementDao.updateAchievement(achievement)
    }

    suspend fun delete(achievement: AchievementEntity) {
        achievementDao.deleteAchievement(achievement)
    }

    suspend fun deleteById(id: Long) {
        achievementDao.deleteAchievementById(id)
    }

    suspend fun seedSampleAchievementsIfEmpty() {
        // Achievements are initially empty. Data originates strictly from user inputs or real game activity.
    }
}
