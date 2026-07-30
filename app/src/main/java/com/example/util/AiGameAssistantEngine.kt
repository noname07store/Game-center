package com.example.util

import com.example.data.model.AiDeviceAnalysis
import com.example.data.model.AiRecommendationResult
import com.example.data.model.HardwareStats

object AiGameAssistantEngine {

    fun analyzeDevice(stats: HardwareStats): Pair<AiDeviceAnalysis, AiRecommendationResult> {
        val ramHigh = stats.ramUsagePercent > 80
        val tempHigh = stats.cpuTempCelsius > 40.0f || stats.batteryTempCelsius > 40.0f
        val batteryLow = stats.batteryLevelPct < 20
        val storageLow = stats.freeStorageGb < 10.0f

        val ramStatus = if (ramHigh) "Tinggi" else "Normal"
        val batteryStatus = if (batteryLow) "Rendah" else "Normal"
        val maxTemp = maxOf(stats.cpuTempCelsius, stats.batteryTempCelsius)
        val tempStatus = if (tempHigh) "Panas" else "Normal"
        val storageStatus = if (storageLow) "Hampir penuh" else "Aman"

        val deviceAnalysis = AiDeviceAnalysis(
            ramStatus = ramStatus,
            isRamHigh = ramHigh,
            ramUsagePct = stats.ramUsagePercent,
            batteryStatus = batteryStatus,
            isBatteryLow = batteryLow,
            batteryLevelPct = stats.batteryLevelPct,
            temperatureStatus = tempStatus,
            isTempHigh = tempHigh,
            temperatureCelsius = maxTemp,
            storageStatus = storageStatus,
            isStorageFull = storageLow,
            freeStorageGb = stats.freeStorageGb
        )

        // Calculate score out of 100
        var baseScore = 100
        if (ramHigh) baseScore -= 20
        if (tempHigh) baseScore -= 25
        if (batteryLow) baseScore -= 20
        if (storageLow) baseScore -= 15
        val finalScore = baseScore.coerceIn(0, 100)

        val scoreRating = when {
            finalScore >= 85 -> "EXCELLENT"
            finalScore >= 70 -> "GOOD"
            finalScore >= 50 -> "WARNING"
            else -> "CRITICAL"
        }

        // Rule-based advice list
        val recList = mutableListOf<String>()

        if (ramHigh) {
            recList.add("RAM hampir penuh. Tutup aplikasi background sebelum bermain.")
        }
        if (tempHigh) {
            recList.add("Suhu perangkat tinggi. Kurangi durasi bermain atau turunkan setting grafik.")
        }
        if (batteryLow) {
            recList.add("Baterai rendah. Aktifkan mode hemat baterai.")
        }
        if (storageLow) {
            recList.add("Penyimpanan hampir penuh. Bersihkan file yang tidak diperlukan.")
        }

        if (!ramHigh && !tempHigh && !batteryLow && !storageLow) {
            recList.add("Perangkat siap bermain. Gaming performance optimal.")
        }

        // Graphical setting recommendation
        val gfxRec = when {
            tempHigh || (ramHigh && batteryLow) -> "Gunakan grafik Low / 30-60 FPS untuk menurunkan suhu"
            ramHigh || storageLow -> "Gunakan grafik Medium / 60 FPS"
            else -> "Gunakan grafik High / Ultra / 120 FPS"
        }

        // Action checklist
        val actions = listOf(
            "✓ Tutup aplikasi background",
            "✓ Gunakan koneksi stabil",
            "✓ Aktifkan Noname07 Game Turbo Mode"
        )

        val recommendationResult = AiRecommendationResult(
            score = finalScore,
            scoreRating = scoreRating,
            recommendations = recList,
            graphicalSettingRecommendation = gfxRec,
            actionItems = actions
        )

        return Pair(deviceAnalysis, recommendationResult)
    }
}
