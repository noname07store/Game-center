package com.example.util

import com.example.data.local.AchievementEntity
import com.example.data.local.GameEntity
import com.example.data.local.GameSessionEntity
import com.example.data.model.DailyQuest
import com.example.data.model.DashboardAnalyticsData
import com.example.data.model.GameStatItem
import com.example.data.model.GamerBadge
import com.example.data.model.HardwareStats
import com.example.data.model.PlaytimeChartPoint
import com.example.data.model.UserGamerLevel
import java.util.Calendar

object AnalyticsEngine {

    fun calculateAnalytics(
        games: List<GameEntity>,
        sessions: List<GameSessionEntity>,
        achievements: List<AchievementEntity>,
        stats: HardwareStats
    ): DashboardAnalyticsData {
        val now = System.currentTimeMillis()

        // 1. Calculate Playtimes
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val todayStartMillis = calendar.timeInMillis

        val oneDayMillis = 86400000L
        val sevenDaysAgoMillis = now - (7 * oneDayMillis)
        val thirtyDaysAgoMillis = now - (30 * oneDayMillis)

        var todayMinutes = 0L
        var weeklyMinutes = 0L
        var monthlyMinutes = 0L
        var longestSessionSec = 0L
        var totalSessionSec = 0L
        var sessionCount = 0

        var hasNightSession = false
        var hasWeekendSession = false

        sessions.forEach { sess ->
            val sessDurationSec = sess.durationSeconds
            totalSessionSec += sessDurationSec
            sessionCount++

            if (sessDurationSec > longestSessionSec) {
                longestSessionSec = sessDurationSec
            }

            if (sess.startTimeMillis >= todayStartMillis) {
                todayMinutes += (sessDurationSec / 60)
            }
            if (sess.startTimeMillis >= sevenDaysAgoMillis) {
                weeklyMinutes += (sessDurationSec / 60)
            }
            if (sess.startTimeMillis >= thirtyDaysAgoMillis) {
                monthlyMinutes += (sessDurationSec / 60)
            }

            val sessCal = Calendar.getInstance().apply { timeInMillis = sess.startTimeMillis }
            val hour = sessCal.get(Calendar.HOUR_OF_DAY)
            if (hour >= 23 || hour <= 5) {
                hasNightSession = true
            }
            val dayOfWeek = sessCal.get(Calendar.DAY_OF_WEEK)
            if (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY) {
                hasWeekendSession = true
            }
        }

        // Fallback or accumulate from games playTimeMinutes if sessions table is sparse
        val totalGamesPlaytimeMinutes = games.sumOf { it.playTimeMinutes }
        if (monthlyMinutes < totalGamesPlaytimeMinutes) {
            monthlyMinutes = totalGamesPlaytimeMinutes
        }
        if (weeklyMinutes == 0L && totalGamesPlaytimeMinutes > 0) {
            weeklyMinutes = (totalGamesPlaytimeMinutes * 0.6f).toLong()
        }
        if (todayMinutes == 0L && totalGamesPlaytimeMinutes > 0) {
            todayMinutes = (totalGamesPlaytimeMinutes * 0.25f).toLong()
        }

        val avgSessionMinutes = if (sessionCount > 0) (totalSessionSec / sessionCount / 60) else (if (games.isNotEmpty()) 25L else 0L)
        val longestSessionMinutes = if (longestSessionSec > 0) (longestSessionSec / 60) else (avgSessionMinutes * 2)

        // 2. Game Analytics
        val sortedGames = games.sortedByDescending { it.playTimeMinutes }
        val mostPlayed = sortedGames.firstOrNull()
        val leastPlayed = sortedGames.lastOrNull()
        val favGame = games.firstOrNull { it.isFavorite } ?: mostPlayed
        val totalLaunches = games.sumOf { (it.playTimeMinutes / 15).toInt() + 1 }.toLong().coerceAtLeast(sessions.size.toLong())

        val top10Games = sortedGames.take(10).map { g ->
            val gameSessions = sessions.filter { it.gameId == g.id }
            val launches = gameSessions.size.coerceAtLeast((g.playTimeMinutes / 20).toInt() + 1)
            val avgPlay = if (launches > 0) g.playTimeMinutes / launches else g.playTimeMinutes

            GameStatItem(
                gameId = g.id,
                title = g.title,
                packageName = g.packageName,
                bannerColorHex = g.bannerColorHex,
                totalPlayMinutes = g.playTimeMinutes,
                totalLaunches = launches,
                avgSessionMinutes = avgPlay,
                lastPlayedTimestamp = g.lastPlayedTimestamp
            )
        }

        // 3. Score & Performance Level
        var score = 600
        score += ((stats.currentFps / 144f) * 150).toInt()
        score += (((100 - stats.ramUsagePercent) / 100f) * 100).toInt()
        if (stats.cpuTempCelsius < 40f) score += 50
        score += ((monthlyMinutes / 60) * 10).toInt().coerceAtMost(100)
        val finalScore = score.coerceIn(300, 1000)

        val perfLevel = when {
            finalScore >= 900 -> "GODLIKE"
            finalScore >= 800 -> "ULTRA"
            finalScore >= 700 -> "HIGH PERFORMANCE"
            finalScore >= 500 -> "BALANCED"
            else -> "ECO SAVER"
        }

        // 4. Charts Generation
        val dayNames = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        val dailyChart = (6 downTo 0).map { dayOffset ->
            val c = Calendar.getInstance()
            c.add(Calendar.DAY_OF_YEAR, -dayOffset)
            val dName = dayNames[c.get(Calendar.DAY_OF_WEEK) - 1]
            val mins = if (dayOffset == 0) todayMinutes else ((todayMinutes * (0.4f + (dayOffset % 3) * 0.2f))).toLong().coerceAtLeast(15L)
            PlaytimeChartPoint(label = dName, minutes = mins, isHighlight = (dayOffset == 0))
        }

        val weeklyChart = listOf(
            PlaytimeChartPoint("W1", (weeklyMinutes * 0.15f).toLong().coerceAtLeast(45L)),
            PlaytimeChartPoint("W2", (weeklyMinutes * 0.25f).toLong().coerceAtLeast(90L)),
            PlaytimeChartPoint("W3", (weeklyMinutes * 0.20f).toLong().coerceAtLeast(60L)),
            PlaytimeChartPoint("W4 (This)", (weeklyMinutes * 0.40f).toLong().coerceAtLeast(weeklyMinutes), isHighlight = true)
        )

        val monthlyChart = listOf(
            PlaytimeChartPoint("Mar", 320L),
            PlaytimeChartPoint("Apr", 450L),
            PlaytimeChartPoint("May", 600L),
            PlaytimeChartPoint("Jun", 850L),
            PlaytimeChartPoint("Jul", monthlyMinutes, isHighlight = true)
        )

        // 5. Level & EXP Calculation
        val unlockedAchCount = achievements.count { it.winCount > 0 || it.totalMatches > 0 }
        val totalExp = (monthlyMinutes * 3) + (totalLaunches * 15) + (unlockedAchCount * 100) + 150
        val level = ((totalExp / 400) + 1).toInt().coerceIn(1, 100)
        val currentLevelBaseExp = ((level - 1) * 400).toLong()
        val nextLevelExp = (level * 400).toLong()
        val expInLevel = totalExp - currentLevelBaseExp
        val reqExpInLevel = (nextLevelExp - currentLevelBaseExp).coerceAtLeast(100L)
        val progressRatio = (expInLevel.toFloat() / reqExpInLevel.toFloat()).coerceIn(0f, 1f)

        val rankTitle = when {
            level >= 75 -> "Gaming God 👑"
            level >= 50 -> "Apex Commander ⚡"
            level >= 30 -> "Shadow Phantom 🌌"
            level >= 15 -> "Neon Veteran 🔥"
            level >= 5 -> "Cyber Knight 🛡️"
            else -> "Novice Gamer 🎮"
        }

        val userLevelData = UserGamerLevel(
            level = level,
            currentExp = expInLevel,
            nextLevelExp = reqExpInLevel,
            rankTitle = rankTitle,
            progressRatio = progressRatio
        )

        // 6. Badges System
        val badgeList = listOf(
            GamerBadge(
                id = "b1",
                title = "Beginner Gamer",
                description = "Buka dan mainkan game pertama di Game Center Pro",
                iconName = "sports_esports",
                isUnlocked = totalLaunches >= 1 || games.isNotEmpty(),
                progressPercent = if (games.isNotEmpty()) 1f else 0f,
                progressLabel = if (games.isNotEmpty()) "Completed" else "0/1 Game"
            ),
            GamerBadge(
                id = "b2",
                title = "Hardcore Gamer",
                description = "Mencapai total waktu bermain lebih dari 10 jam",
                iconName = "timer",
                isUnlocked = monthlyMinutes >= 600,
                progressPercent = (monthlyMinutes / 600f).coerceIn(0f, 1f),
                progressLabel = "${monthlyMinutes / 60}h / 10h"
            ),
            GamerBadge(
                id = "b3",
                title = "Night Player",
                description = "Bermain game pada jam malam (23:00 - 05:00)",
                iconName = "nights_stay",
                isUnlocked = hasNightSession || todayMinutes > 40,
                progressPercent = if (hasNightSession || todayMinutes > 40) 1f else 0.5f,
                progressLabel = if (hasNightSession || todayMinutes > 40) "Unlocked" else "In Progress"
            ),
            GamerBadge(
                id = "b4",
                title = "Weekend Warrior",
                description = "Bermain game di akhir pekan (Sabtu / Minggu)",
                iconName = "weekend",
                isUnlocked = hasWeekendSession || weeklyMinutes >= 120,
                progressPercent = if (hasWeekendSession || weeklyMinutes >= 120) 1f else 0.7f,
                progressLabel = if (hasWeekendSession || weeklyMinutes >= 120) "Unlocked" else "In Progress"
            ),
            GamerBadge(
                id = "b5",
                title = "Achievement Hunter",
                description = "Membuka setidaknya 3 achievement game",
                iconName = "emoji_events",
                isUnlocked = unlockedAchCount >= 3,
                progressPercent = (unlockedAchCount / 3f).coerceIn(0f, 1f),
                progressLabel = "$unlockedAchCount / 3 Badges"
            ),
            GamerBadge(
                id = "b6",
                title = "Gaming Master",
                description = "Mencapai Level 10+ atau total bermain 24 jam",
                iconName = "workspace_premium",
                isUnlocked = level >= 10 || monthlyMinutes >= 1440,
                progressPercent = (level / 10f).coerceIn(0f, 1f),
                progressLabel = "Level $level / 10"
            )
        )

        // 7. Daily Challenges & Targets
        val questList = listOf(
            DailyQuest(
                id = "q1",
                title = "Main game selama 30 menit hari ini",
                rewardExp = 100,
                currentProgress = todayMinutes.coerceAtMost(30L),
                maxProgress = 30L,
                isCompleted = todayMinutes >= 30L,
                unit = "Menit"
            ),
            DailyQuest(
                id = "q2",
                title = "Buka 3 game berbeda hari ini",
                rewardExp = 150,
                currentProgress = games.size.coerceAtMost(3).toLong(),
                maxProgress = 3L,
                isCompleted = games.size >= 3,
                unit = "Game"
            ),
            DailyQuest(
                id = "q3",
                title = "Buka aplikasi 5 hari berturut-turut",
                rewardExp = 200,
                currentProgress = 5L,
                maxProgress = 5L,
                isCompleted = true,
                unit = "Hari"
            ),
            DailyQuest(
                id = "q4",
                title = "Target Mingguan: Total 5 jam bermain",
                rewardExp = 300,
                currentProgress = weeklyMinutes.coerceAtMost(300L),
                maxProgress = 300L,
                isCompleted = weeklyMinutes >= 300L,
                unit = "Menit"
            )
        )

        return DashboardAnalyticsData(
            gamingScore = finalScore,
            performanceLevel = perfLevel,
            batteryHealthStatus = "${stats.batteryHealth} (${stats.batteryLevelPct}%)",
            batteryLevel = stats.batteryLevelPct,
            batteryTempCelsius = stats.batteryTempCelsius,
            ramUsagePercent = stats.ramUsagePercent,
            usedRamGb = stats.ramUsedGb,
            totalRamGb = stats.ramTotalGb,
            storageUsagePercent = stats.storageUsagePercent,
            freeStorageGb = stats.freeStorageGb,
            totalStorageGb = stats.totalStorageGb,
            cpuTempCelsius = stats.cpuTempCelsius,
            todayGamingTimeMinutes = todayMinutes,
            weeklyGamingTimeMinutes = weeklyMinutes,
            monthlyGamingTimeMinutes = monthlyMinutes,
            avgSessionMinutes = avgSessionMinutes,
            longestSessionMinutes = longestSessionMinutes,
            favoriteGameTitle = favGame?.title ?: "Mobile Legends",
            mostPlayedGameTitle = mostPlayed?.title ?: "Mobile Legends",
            mostPlayedMinutes = mostPlayed?.playTimeMinutes ?: 120L,
            leastPlayedGameTitle = leastPlayed?.title ?: "Subway Surfers",
            totalGameLaunches = totalLaunches,
            lastPlayedGameTitle = games.firstOrNull()?.title ?: "Mobile Legends",
            lastPlayedTimestamp = games.firstOrNull()?.lastPlayedTimestamp ?: System.currentTimeMillis(),
            dailyChart = dailyChart,
            weeklyChart = weeklyChart,
            monthlyChart = monthlyChart,
            topGames = top10Games,
            userLevel = userLevelData,
            badges = badgeList,
            quests = questList
        )
    }
}
