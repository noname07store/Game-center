package com.example.data.model

data class HardwareStats(
    val cpuTempCelsius: Float = 38.5f,
    val cpuUsagePercent: Int = 48,
    val ramUsagePercent: Int = 54,
    val ramTotalGb: Float = 12f,
    val ramUsedGb: Float = 6.48f,
    val ramAvailGb: Float = 5.52f,
    val currentFps: Int = 118,
    val targetFps: Int = 120,
    val networkPingMs: Int = 18,
    val batteryLevelPct: Int = 88,
    val isCharging: Boolean = false,
    val batteryHealth: String = "Good",
    val batteryTempCelsius: Float = 34.2f,
    val totalStorageGb: Float = 128f,
    val usedStorageGb: Float = 68f,
    val freeStorageGb: Float = 60f,
    val storageUsagePercent: Int = 53,
    val gpuClockMhz: Int = 850
)
