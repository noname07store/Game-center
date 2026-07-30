package com.example.ui.screens.assistant

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CrimsonRedPrimary
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.EmeraldGreenPrimary
import com.example.ui.theme.NeonCyanPrimary
import com.example.ui.viewmodel.GameSpaceViewModel

@Composable
fun AiAssistantScreen(
    viewModel: GameSpaceViewModel
) {
    val aiState by viewModel.aiAssistantState.collectAsState()
    val hardwareStats by viewModel.hardwareStats.collectAsState()

    val analysis = aiState?.first
    val recommendation = aiState?.second

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DarkBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Screen Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(NeonCyanPrimary.copy(alpha = 0.3f), CrimsonRedPrimary.copy(alpha = 0.3f))
                                )
                            )
                            .border(1.dp, NeonCyanPrimary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI Assistant",
                            tint = NeonCyanPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "AI Game Assistant",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontFamily = FontFamily.Monospace
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CloudDone,
                                contentDescription = "Offline Mode",
                                tint = EmeraldGreenPrimary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "100% Offline Rule Engine",
                                fontSize = 12.sp,
                                color = EmeraldGreenPrimary
                            )
                        }
                    }
                }

                // Scan Device Button
                Button(
                    onClick = { viewModel.rescanDeviceAssistant() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyanPrimary.copy(alpha = 0.2f),
                        contentColor = NeonCyanPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.border(1.dp, NeonCyanPrimary, RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Scan Device",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Scan Device",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 1. Performance Score Card
            if (recommendation != null) {
                PerformanceScoreCard(
                    score = recommendation.score,
                    rating = recommendation.scoreRating
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // 2. Device Analysis Grid
            if (analysis != null) {
                Text(
                    text = "DEVICE ANALYSIS",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeonCyanPrimary,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // RAM Item
                        AnalysisTile(
                            modifier = Modifier.weight(1f),
                            title = "RAM",
                            status = analysis.ramStatus,
                            isWarning = analysis.isRamHigh,
                            valueDetail = "${hardwareStats.ramUsedGb}GB / ${hardwareStats.ramTotalGb}GB (${analysis.ramUsagePct}%)",
                            icon = Icons.Default.Memory,
                            badgeColor = if (analysis.isRamHigh) CrimsonRedPrimary else EmeraldGreenPrimary
                        )

                        // Battery Item
                        AnalysisTile(
                            modifier = Modifier.weight(1f),
                            title = "Battery",
                            status = analysis.batteryStatus,
                            isWarning = analysis.isBatteryLow,
                            valueDetail = "${analysis.batteryLevelPct}% ${if (hardwareStats.isCharging) "(Charging)" else ""}",
                            icon = if (analysis.isBatteryLow) Icons.Default.BatteryAlert else Icons.Default.BatteryChargingFull,
                            badgeColor = if (analysis.isBatteryLow) CrimsonRedPrimary else EmeraldGreenPrimary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Temperature Item
                        AnalysisTile(
                            modifier = Modifier.weight(1f),
                            title = "Temperature",
                            status = analysis.temperatureStatus,
                            isWarning = analysis.isTempHigh,
                            valueDetail = "${analysis.temperatureCelsius}°C",
                            icon = Icons.Default.Thermostat,
                            badgeColor = if (analysis.isTempHigh) CrimsonRedPrimary else EmeraldGreenPrimary
                        )

                        // Storage Item
                        AnalysisTile(
                            modifier = Modifier.weight(1f),
                            title = "Storage",
                            status = analysis.storageStatus,
                            isWarning = analysis.isStorageFull,
                            valueDetail = "${analysis.freeStorageGb} GB Free",
                            icon = Icons.Default.SdStorage,
                            badgeColor = if (analysis.isStorageFull) CrimsonRedPrimary else EmeraldGreenPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }

            // 3. AI System Advice / Recommendation Rules Output
            if (recommendation != null) {
                Text(
                    text = "AI ADVICE & DIAGNOSTICS",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeonCyanPrimary,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        recommendation.recommendations.forEach { ruleMessage ->
                            val isWarning = ruleMessage.contains("hampir penuh") ||
                                    ruleMessage.contains("tinggi") ||
                                    ruleMessage.contains("rendah")

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isWarning) Icons.Default.Warning else Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = if (isWarning) CrimsonRedPrimary else EmeraldGreenPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = ruleMessage,
                                    fontSize = 13.sp,
                                    color = Color.White,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 4. Gaming Recommendation Card
                Text(
                    text = "GAMING RECOMMENDATION",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeonCyanPrimary,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, NeonCyanPrimary.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = null,
                                tint = NeonCyanPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Rekomendasi:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonCyanPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = recommendation.graphicalSettingRecommendation,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        recommendation.actionItems.forEach { action ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = action,
                                    fontSize = 13.sp,
                                    color = Color(0xFFCBD5E1),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

@Composable
fun PerformanceScoreCard(
    score: Int,
    rating: String
) {
    val progressAnimated by animateFloatAsState(
        targetValue = score / 100f,
        animationSpec = tween(durationMillis = 800),
        label = "ScoreProgress"
    )

    val color = when {
        score >= 85 -> EmeraldGreenPrimary
        score >= 70 -> NeonCyanPrimary
        score >= 50 -> Color(0xFFFFB800)
        else -> CrimsonRedPrimary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131B2E)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "GAMING PERFORMANCE SCORE",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                fontFamily = FontFamily.Monospace
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "$score",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = color,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = "/100",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.LightGray,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Score Badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(color.copy(alpha = 0.2f))
                    .border(1.dp, color, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = rating,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = color,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = { progressAnimated },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = color,
                trackColor = Color(0xFF1E293B)
            )
        }
    }
}

@Composable
fun AnalysisTile(
    modifier: Modifier = Modifier,
    title: String,
    status: String,
    isWarning: Boolean,
    valueDetail: String,
    icon: ImageVector,
    badgeColor: Color
) {
    Card(
        modifier = modifier
            .border(
                1.dp,
                if (isWarning) CrimsonRedPrimary.copy(alpha = 0.5f) else Color(0xFF1E293B),
                RoundedCornerShape(14.dp)
            ),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (isWarning) CrimsonRedPrimary else NeonCyanPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                // Status Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeColor.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = status,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = valueDetail,
                fontSize = 12.sp,
                color = Color.Gray,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}
