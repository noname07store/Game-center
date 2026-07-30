package com.example.data.model

data class AiDeviceAnalysis(
    val ramStatus: String, // "Normal" or "Tinggi"
    val isRamHigh: Boolean,
    val ramUsagePct: Int,

    val batteryStatus: String, // "Normal" or "Rendah"
    val isBatteryLow: Boolean,
    val batteryLevelPct: Int,

    val temperatureStatus: String, // "Normal" or "Panas"
    val isTempHigh: Boolean,
    val temperatureCelsius: Float,

    val storageStatus: String, // "Aman" or "Hampir penuh"
    val isStorageFull: Boolean,
    val freeStorageGb: Float
)

data class AiRecommendationResult(
    val score: Int, // 0 - 100
    val scoreRating: String, // "EXCELLENT", "GOOD", "WARNING", "CRITICAL"
    val recommendations: List<String>,
    val graphicalSettingRecommendation: String,
    val actionItems: List<String>
)
