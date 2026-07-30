package com.example.data.model

data class GamerBadge(
    val id: String,
    val title: String,
    val description: String,
    val iconName: String,
    val isUnlocked: Boolean,
    val progressPercent: Float,
    val progressLabel: String
)

data class DailyQuest(
    val id: String,
    val title: String,
    val rewardExp: Int,
    val currentProgress: Long,
    val maxProgress: Long,
    val isCompleted: Boolean,
    val unit: String
)

data class UserGamerLevel(
    val level: Int,
    val currentExp: Long,
    val nextLevelExp: Long,
    val rankTitle: String,
    val progressRatio: Float
)

data class GameStatItem(
    val gameId: Int,
    val title: String,
    val packageName: String,
    val bannerColorHex: String,
    val totalPlayMinutes: Long,
    val totalLaunches: Int,
    val avgSessionMinutes: Long,
    val lastPlayedTimestamp: Long
)

data class PlaytimeChartPoint(
    val label: String,
    val minutes: Long,
    val isHighlight: Boolean = false
)

data class DashboardAnalyticsData(
    val gamingScore: Int = 885,
    val performanceLevel: String = "GODLIKE",
    val batteryHealthStatus: String = "Good (98%)",
    val batteryLevel: Int = 85,
    val batteryTempCelsius: Float = 34.5f,
    val ramUsagePercent: Int = 58,
    val usedRamGb: Float = 4.6f,
    val totalRamGb: Float = 8.0f,
    val storageUsagePercent: Int = 62,
    val freeStorageGb: Float = 48.6f,
    val totalStorageGb: Float = 128.0f,
    val cpuTempCelsius: Float = 38.2f,
    val todayGamingTimeMinutes: Long = 105,
    val weeklyGamingTimeMinutes: Long = 720,
    val monthlyGamingTimeMinutes: Long = 2880,
    val avgSessionMinutes: Long = 32,
    val longestSessionMinutes: Long = 145,
    val favoriteGameTitle: String = "Mobile Legends",
    val mostPlayedGameTitle: String = "Mobile Legends",
    val mostPlayedMinutes: Long = 1450,
    val leastPlayedGameTitle: String = "Minecraft",
    val totalGameLaunches: Long = 64,
    val lastPlayedGameTitle: String = "Mobile Legends",
    val lastPlayedTimestamp: Long = System.currentTimeMillis(),
    val dailyChart: List<PlaytimeChartPoint> = emptyList(),
    val weeklyChart: List<PlaytimeChartPoint> = emptyList(),
    val monthlyChart: List<PlaytimeChartPoint> = emptyList(),
    val topGames: List<GameStatItem> = emptyList(),
    val userLevel: UserGamerLevel = UserGamerLevel(
        level = 12,
        currentExp = 1450,
        nextLevelExp = 2000,
        rankTitle = "Cyber Knight",
        progressRatio = 0.725f
    ),
    val badges: List<GamerBadge> = emptyList(),
    val quests: List<DailyQuest> = emptyList()
)
