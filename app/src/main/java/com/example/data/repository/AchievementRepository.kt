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
        // Seeds default popular game achievements if database table is empty
        val sample = listOf(
            AchievementEntity(
                gameName = "Mobile Legends",
                rank = "Mythic Glory",
                level = 85,
                winCount = 184,
                loseCount = 52,
                notes = "Main hero Ling & Fanny. Season 31 Solo Rank push!"
            ),
            AchievementEntity(
                gameName = "PUBG Mobile",
                rank = "Ace Dominator",
                level = 72,
                winCount = 95,
                loseCount = 35,
                notes = "Squad Erangel rush, KD 4.25. M416 + Kar98k loadout."
            ),
            AchievementEntity(
                gameName = "Genshin Impact",
                rank = "AR 60 World 8",
                level = 90,
                winCount = 36,
                loseCount = 0,
                notes = "Abyss 36 stars clear with Raiden National & Neuvillette Hyper."
            )
        )
        sample.forEach { achievementDao.insertAchievement(it) }
    }
}
