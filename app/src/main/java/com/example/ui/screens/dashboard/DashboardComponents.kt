package com.example.ui.screens.dashboard

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SdCard
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DailyQuest
import com.example.data.model.DashboardAnalyticsData
import com.example.data.model.GameStatItem
import com.example.data.model.GamerBadge
import com.example.data.model.PlaytimeChartPoint
import com.example.ui.components.AppIconImage
import com.example.ui.components.NeonCard
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceBorder
import com.example.ui.theme.RgbThemeOption

// =====================================
// FITUR 5: LEVEL SYSTEM CARD
// =====================================
@Composable
fun GamerLevelCard(
    analytics: DashboardAnalyticsData,
    rgbTheme: RgbThemeOption,
    modifier: Modifier = Modifier
) {
    val levelData = analytics.userLevel
    val animProgress by animateFloatAsState(
        targetValue = levelData.progressRatio,
        animationSpec = tween(1000, easing = FastOutSlowInEasing),
        label = "expProgress"
    )

    NeonCard(
        neonColor = rgbTheme.primaryColor,
        isGlowing = true,
        modifier = modifier
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(rgbTheme.primaryColor, rgbTheme.secondaryColor)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "LVL\n${levelData.level}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                            textAlign = TextAlign.Center,
                            fontSize = 11.sp,
                            lineHeight = 12.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = levelData.rankTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "EXP: ${levelData.currentExp} / ${levelData.nextLevelExp} XP",
                            fontSize = 12.sp,
                            color = rgbTheme.primaryColor,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(rgbTheme.primaryColor.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "LEVEL ${levelData.level}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = rgbTheme.primaryColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Animated EXP Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(DarkSurfaceBorder)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(animProgress)
                        .clip(RoundedCornerShape(5.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(rgbTheme.primaryColor, rgbTheme.secondaryColor)
                            )
                        )
                )
            }
        }
    }
}

// =====================================
// FITUR 1: PERFORMANCE DASHBOARD & GAMING SCORE
// =====================================
@Composable
fun PerformanceScoreCard(
    analytics: DashboardAnalyticsData,
    rgbTheme: RgbThemeOption,
    modifier: Modifier = Modifier
) {
    val animatedScore by animateIntAsState(
        targetValue = analytics.gamingScore,
        animationSpec = tween(1200),
        label = "scoreCounter"
    )

    NeonCard(
        neonColor = rgbTheme.primaryColor,
        isGlowing = false,
        modifier = modifier
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = null,
                        tint = rgbTheme.primaryColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "PERFORMANCE & GAMING SCORE",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            when (analytics.performanceLevel) {
                                "GODLIKE" -> Color(0xFFFF0055).copy(alpha = 0.25f)
                                "ULTRA" -> rgbTheme.primaryColor.copy(alpha = 0.25f)
                                else -> Color(0xFF00FF66).copy(alpha = 0.25f)
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = analytics.performanceLevel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (analytics.performanceLevel) {
                            "GODLIKE" -> Color(0xFFFF0055)
                            "ULTRA" -> rgbTheme.primaryColor
                            else -> Color(0xFF00FF66)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circular Gaming Score Meter
                Box(
                    modifier = Modifier.size(90.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val scoreSweep = (animatedScore / 1000f) * 280f
                    Canvas(modifier = Modifier.size(80.dp)) {
                        drawArc(
                            color = DarkSurfaceBorder,
                            startAngle = 130f,
                            sweepAngle = 280f,
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(rgbTheme.primaryColor, rgbTheme.glowColor, rgbTheme.secondaryColor)
                            ),
                            startAngle = 130f,
                            sweepAngle = scoreSweep,
                            useCenter = false,
                            style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$animatedScore",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "SCORE",
                            fontSize = 9.sp,
                            color = rgbTheme.primaryColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Stats Metrics Grid
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricSmallTile(
                            icon = Icons.Default.BatteryChargingFull,
                            label = "Battery",
                            value = "${analytics.batteryLevel}%",
                            color = Color(0xFF00FF66)
                        )
                        MetricSmallTile(
                            icon = Icons.Default.Thermostat,
                            label = "CPU Temp",
                            value = "${analytics.cpuTempCelsius}°C",
                            color = if (analytics.cpuTempCelsius > 42f) Color(0xFFFF0055) else rgbTheme.primaryColor
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricSmallTile(
                            icon = Icons.Default.Memory,
                            label = "RAM Used",
                            value = "${String.format("%.1f", analytics.usedRamGb)}/${String.format("%.1f", analytics.totalRamGb)} GB",
                            color = Color(0xFFB026FF)
                        )
                        MetricSmallTile(
                            icon = Icons.Default.SdCard,
                            label = "Storage",
                            value = "${String.format("%.0f", analytics.freeStorageGb)} GB Free",
                            color = Color(0xFFFFB800)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricSmallTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    color: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Column {
            Text(text = label, fontSize = 10.sp, color = Color.Gray)
            Text(text = value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

// =====================================
// FITUR 2: STATISTICS & CHARTS
// =====================================
@Composable
fun InteractivePlaytimeChartCard(
    analytics: DashboardAnalyticsData,
    rgbTheme: RgbThemeOption,
    modifier: Modifier = Modifier
) {
    var selectedPeriod by remember { mutableStateOf("Daily") } // Daily, Weekly, Monthly

    val currentChartData = when (selectedPeriod) {
        "Weekly" -> analytics.weeklyChart
        "Monthly" -> analytics.monthlyChart
        else -> analytics.dailyChart
    }

    val maxVal = currentChartData.maxOfOrNull { it.minutes }?.coerceAtLeast(60L) ?: 60L

    NeonCard(
        neonColor = rgbTheme.primaryColor,
        isGlowing = false,
        modifier = modifier
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = rgbTheme.primaryColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "GAMING TIME CHARTS",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }

                // Period Switch Tabs
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkSurfaceBorder)
                        .padding(2.dp)
                ) {
                    listOf("Daily", "Weekly", "Monthly").forEach { period ->
                        val isSel = selectedPeriod == period
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSel) rgbTheme.primaryColor else Color.Transparent)
                                .clickable { selectedPeriod = period }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = period,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) Color.Black else Color.Gray
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Bar Chart Canvas / Layout
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                currentChartData.forEach { pt ->
                    val ratio = (pt.minutes.toFloat() / maxVal.toFloat()).coerceIn(0.1f, 1f)
                    val barHeightAnim by animateFloatAsState(
                        targetValue = ratio,
                        animationSpec = tween(800),
                        label = "barHeight"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "${pt.minutes}m",
                            fontSize = 9.sp,
                            color = if (pt.isHighlight) rgbTheme.primaryColor else Color.Gray,
                            fontWeight = if (pt.isHighlight) FontWeight.Bold else FontWeight.Normal
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Box(
                            modifier = Modifier
                                .width(18.dp)
                                .fillMaxHeight(barHeightAnim * 0.75f)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(
                                    if (pt.isHighlight) {
                                        Brush.verticalGradient(
                                            colors = listOf(rgbTheme.primaryColor, rgbTheme.secondaryColor)
                                        )
                                    } else {
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Gray.copy(alpha = 0.5f), Color.DarkGray)
                                        )
                                    }
                                )
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = pt.label,
                            fontSize = 10.sp,
                            color = if (pt.isHighlight) Color.White else Color.Gray,
                            fontWeight = if (pt.isHighlight) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Stat Summary Cards Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkSurface)
                        .padding(8.dp)
                ) {
                    Column {
                        Text("AVG SESSION", fontSize = 9.sp, color = Color.Gray)
                        Text("${analytics.avgSessionMinutes} min", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = rgbTheme.primaryColor)
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkSurface)
                        .padding(8.dp)
                ) {
                    Column {
                        Text("LONGEST SESSION", fontSize = 9.sp, color = Color.Gray)
                        Text("${analytics.longestSessionMinutes} min", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF0055))
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkSurface)
                        .padding(8.dp)
                ) {
                    Column {
                        Text("FAVORITE GAME", fontSize = 9.sp, color = Color.Gray)
                        Text(analytics.favoriteGameTitle, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00FF66), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

// =====================================
// FITUR 3: GAME ANALYTICS & TOP 10 GAMES
// =====================================
@Composable
fun TopGamesAnalyticsList(
    topGames: List<GameStatItem>,
    rgbTheme: RgbThemeOption,
    onLaunchGame: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    NeonCard(
        neonColor = rgbTheme.primaryColor,
        isGlowing = false,
        modifier = modifier
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = null,
                        tint = rgbTheme.primaryColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "TOP 10 GAME ANALYTICS",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }

                Text(
                    text = "${topGames.size} GAMES",
                    fontSize = 11.sp,
                    color = rgbTheme.primaryColor,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            topGames.take(10).forEachIndexed { index, item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkSurface)
                        .border(1.dp, DarkSurfaceBorder, RoundedCornerShape(10.dp))
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "#${index + 1}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (index < 3) rgbTheme.primaryColor else Color.Gray,
                            modifier = Modifier.width(28.dp)
                        )

                        AppIconImage(
                            packageName = item.packageName,
                            accentColor = rgbTheme.primaryColor,
                            iconSize = 38.dp
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${item.totalPlayMinutes} Min",
                                    fontSize = 11.sp,
                                    color = rgbTheme.primaryColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "• ${item.totalLaunches} Launch",
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = "• Avg ${item.avgSessionMinutes}m",
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Button(
                            onClick = { onLaunchGame(item.gameId) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = rgbTheme.primaryColor,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("PLAY", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// =====================================
// FITUR 4: BADGE SYSTEM
// =====================================
@Composable
fun BadgeSystemGrid(
    badges: List<GamerBadge>,
    rgbTheme: RgbThemeOption,
    modifier: Modifier = Modifier
) {
    NeonCard(
        neonColor = rgbTheme.primaryColor,
        isGlowing = false,
        modifier = modifier
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = null,
                    tint = rgbTheme.primaryColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "GAMER BADGE SYSTEM",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                badges.forEach { badge ->
                    val iconVector = when (badge.iconName) {
                        "timer" -> Icons.Default.Timer
                        "nights_stay" -> Icons.Default.NightsStay
                        "weekend" -> Icons.Default.Weekend
                        "emoji_events" -> Icons.Default.EmojiEvents
                        "workspace_premium" -> Icons.Default.WorkspacePremium
                        else -> Icons.Default.SportsEsports
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (badge.isUnlocked) rgbTheme.primaryColor.copy(alpha = 0.12f) else DarkSurface)
                            .border(
                                width = 1.dp,
                                color = if (badge.isUnlocked) rgbTheme.primaryColor else DarkSurfaceBorder,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (badge.isUnlocked) rgbTheme.primaryColor else Color.Gray.copy(alpha = 0.3f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = iconVector,
                                    contentDescription = null,
                                    tint = if (badge.isUnlocked) Color.Black else Color.Gray,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = badge.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (badge.isUnlocked) Color.White else Color.Gray,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        text = badge.progressLabel,
                                        fontSize = 10.sp,
                                        color = if (badge.isUnlocked) rgbTheme.primaryColor else Color.Gray,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Text(
                                    text = badge.description,
                                    fontSize = 11.sp,
                                    color = Color.LightGray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                LinearProgressIndicator(
                                    progress = { badge.progressPercent },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(2.dp)),
                                    color = if (badge.isUnlocked) rgbTheme.primaryColor else Color.Gray,
                                    trackColor = DarkSurfaceBorder
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// =====================================
// FITUR 6: DAILY CHALLENGES & TARGETS
// =====================================
@Composable
fun DailyChallengesCard(
    quests: List<DailyQuest>,
    rgbTheme: RgbThemeOption,
    modifier: Modifier = Modifier
) {
    NeonCard(
        neonColor = rgbTheme.primaryColor,
        isGlowing = false,
        modifier = modifier
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.FlashOn,
                    contentDescription = null,
                    tint = rgbTheme.primaryColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "DAILY CHALLENGES & TARGETS",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                quests.forEach { q ->
                    val ratio = (q.currentProgress.toFloat() / q.maxProgress.toFloat()).coerceIn(0f, 1f)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(DarkSurface)
                            .border(1.dp, DarkSurfaceBorder, RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (q.isCompleted) Icons.Default.CheckCircle else Icons.Default.Star,
                                contentDescription = null,
                                tint = if (q.isCompleted) Color(0xFF00FF66) else rgbTheme.primaryColor,
                                modifier = Modifier.size(22.dp)
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = q.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        text = "+${q.rewardExp} EXP",
                                        fontSize = 10.sp,
                                        color = Color(0xFFFFB800),
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    LinearProgressIndicator(
                                        progress = { ratio },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = if (q.isCompleted) Color(0xFF00FF66) else rgbTheme.primaryColor,
                                        trackColor = DarkSurfaceBorder
                                    )

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Text(
                                        text = "${q.currentProgress}/${q.maxProgress} ${q.unit}",
                                        fontSize = 10.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
