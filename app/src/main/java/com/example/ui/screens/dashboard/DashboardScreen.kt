package com.example.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.AppIconImage
import com.example.ui.components.FeaturedGameHeroCard
import com.example.ui.components.GameItemTile
import com.example.ui.components.NeonCard
import com.example.ui.components.QuickSettingChip
import com.example.ui.components.StatGaugeArc
import com.example.ui.components.parseColorHex
import com.example.ui.theme.StatusFpsGreen
import com.example.ui.theme.StatusRamPurple
import com.example.ui.theme.StatusTempWarning
import com.example.ui.viewmodel.GameSpaceViewModel

@Composable
fun DashboardScreen(
    viewModel: GameSpaceViewModel,
    onNavigateToLibrary: () -> Unit,
    onNavigateToSpecs: () -> Unit,
    modifier: Modifier = Modifier
) {
    val games by viewModel.games.collectAsStateWithLifecycle()
    val selectedGame by viewModel.selectedGame.collectAsStateWithLifecycle()
    val stats by viewModel.hardwareStats.collectAsStateWithLifecycle()
    val analytics by viewModel.dashboardAnalytics.collectAsStateWithLifecycle()
    val rgbTheme by viewModel.selectedRgbTheme.collectAsStateWithLifecycle()

    val isDnd by viewModel.isDoNotDisturb.collectAsStateWithLifecycle()
    val isGpuTurbo by viewModel.isGpuTurbo.collectAsStateWithLifecycle()
    val isBeastMode by viewModel.isBeastMode.collectAsStateWithLifecycle()
    val isTouchOpt by viewModel.isTouchOptimization.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        // App Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "NONAME07",
                        style = MaterialTheme.typography.labelMedium,
                        color = rgbTheme.primaryColor,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "ADVANCED DASHBOARD",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                // RAM Boost Quick Button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(rgbTheme.primaryColor.copy(alpha = 0.2f))
                        .clickable { viewModel.clearRamMemory() }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CleaningServices,
                            contentDescription = "Boost RAM",
                            tint = rgbTheme.primaryColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "BOOST RAM",
                            style = MaterialTheme.typography.labelMedium,
                            color = rgbTheme.primaryColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // FITUR 5: LEVEL SYSTEM & EXP CARD
        item {
            GamerLevelCard(
                analytics = analytics,
                rgbTheme = rgbTheme,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        // FITUR 1: PERFORMANCE DASHBOARD & GAMING SCORE
        item {
            PerformanceScoreCard(
                analytics = analytics,
                rgbTheme = rgbTheme,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        // FITUR 2: STATISTICS & PLAYTIME CHARTS
        item {
            InteractivePlaytimeChartCard(
                analytics = analytics,
                rgbTheme = rgbTheme,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        // FITUR 6: DAILY CHALLENGES & TARGETS
        item {
            DailyChallengesCard(
                quests = analytics.quests,
                rgbTheme = rgbTheme,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        // FITUR 4: GAMER BADGE SYSTEM
        item {
            BadgeSystemGrid(
                badges = analytics.badges,
                rgbTheme = rgbTheme,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        // FITUR 3: TOP 10 GAME ANALYTICS
        item {
            TopGamesAnalyticsList(
                topGames = analytics.topGames,
                rgbTheme = rgbTheme,
                onLaunchGame = { gameId ->
                    val foundGame = games.find { it.id == gameId }
                    if (foundGame != null) {
                        viewModel.launchGame(foundGame)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Live Hardware Telemetry HUD Bar
        item {
            NeonCard(
                neonColor = rgbTheme.primaryColor,
                isGlowing = isBeastMode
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
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(StatusFpsGreen)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "SYSTEM ENGINE LIVE",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = if (isBeastMode) "MODE: BEAST (120 FPS)" else "MODE: BALANCED",
                            style = MaterialTheme.typography.labelMedium,
                            color = rgbTheme.primaryColor,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        StatGaugeArc(
                            valueText = "${stats.currentFps} FPS",
                            labelText = "FRAME RATE",
                            progress = stats.currentFps / 144f,
                            gaugeColor = StatusFpsGreen,
                            icon = Icons.Default.Speed,
                            modifier = Modifier.clickable { onNavigateToSpecs() }
                        )

                        StatGaugeArc(
                            valueText = "${stats.cpuTempCelsius}°C",
                            labelText = "CPU TEMP",
                            progress = stats.cpuTempCelsius / 80f,
                            gaugeColor = if (stats.cpuTempCelsius > 42f) StatusTempWarning else rgbTheme.primaryColor,
                            icon = Icons.Default.Thermostat,
                            modifier = Modifier.clickable { onNavigateToSpecs() }
                        )

                        StatGaugeArc(
                            valueText = "${stats.ramUsagePercent}%",
                            labelText = "RAM USED",
                            progress = stats.ramUsagePercent / 100f,
                            gaugeColor = StatusRamPurple,
                            icon = Icons.Default.Memory,
                            modifier = Modifier.clickable { onNavigateToSpecs() }
                        )

                        StatGaugeArc(
                            valueText = "${stats.networkPingMs}ms",
                            labelText = "PING",
                            progress = (100 - stats.networkPingMs).coerceIn(10, 100) / 100f,
                            gaugeColor = if (stats.networkPingMs < 25) StatusFpsGreen else StatusTempWarning,
                            icon = Icons.Default.Wifi,
                            modifier = Modifier.clickable { onNavigateToSpecs() }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Active Featured Game Hero
        item {
            val activeGame = selectedGame ?: games.firstOrNull()
            if (activeGame != null) {
                Text(
                    text = "FEATURED GAME SPACE",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                FeaturedGameHeroCard(
                    game = activeGame,
                    onLaunch = { viewModel.launchGame(activeGame) },
                    onToggleFavorite = { viewModel.toggleFavorite(activeGame) }
                )
            } else {
                NeonCard(neonColor = rgbTheme.primaryColor) {
                    Text(
                        text = "No games installed. Add games from Library!",
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Recently Played History Row
        item {
            val recentlyPlayedGames = remember(games) {
                games.sortedByDescending { it.lastPlayedTimestamp }.take(6)
            }

            if (recentlyPlayedGames.isNotEmpty()) {
                Text(
                    text = "RIWAYAT TERAKHIR DIBUKA (RECENT HISTORY)",
                    style = MaterialTheme.typography.labelMedium,
                    color = rgbTheme.primaryColor,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(recentlyPlayedGames) { game ->
                        val color = parseColorHex(game.bannerColorHex, rgbTheme.primaryColor)
                        Box(
                            modifier = Modifier
                                .width(130.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                .clickable { viewModel.selectGame(game) }
                                .padding(10.dp)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                AppIconImage(
                                    packageName = game.packageName,
                                    accentColor = color,
                                    iconSize = 42.dp
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = game.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Button(
                                    onClick = { viewModel.launchGame(game) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = color,
                                        contentColor = Color.Black
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Play",
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = "PLAY",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Quick Mode Toggles
        item {
            Text(
                text = "GAME BOOST TOOLS",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickSettingChip(
                    title = "DND Mode",
                    subtitle = if (isDnd) "Block Notifications" else "Off",
                    icon = Icons.Default.DoNotDisturbOn,
                    isActive = isDnd,
                    activeColor = rgbTheme.primaryColor,
                    onToggle = { viewModel.toggleDnd() },
                    modifier = Modifier.weight(1f)
                )

                QuickSettingChip(
                    title = "GPU Turbo",
                    subtitle = if (isGpuTurbo) "Max Clock 850Mhz" else "Standard",
                    icon = Icons.Default.ElectricBolt,
                    isActive = isGpuTurbo,
                    activeColor = rgbTheme.primaryColor,
                    onToggle = { viewModel.toggleGpuTurbo() },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickSettingChip(
                    title = "Beast Mode",
                    subtitle = if (isBeastMode) "120 FPS Target" else "Balanced",
                    icon = Icons.Default.Speed,
                    isActive = isBeastMode,
                    activeColor = Color(0xFFFF0055),
                    onToggle = { viewModel.toggleBeastMode() },
                    modifier = Modifier.weight(1f)
                )

                QuickSettingChip(
                    title = "Touch 480Hz",
                    subtitle = if (isTouchOpt) "Instant Response" else "240Hz",
                    icon = Icons.Default.TouchApp,
                    isActive = isTouchOpt,
                    activeColor = Color(0xFF00FF66),
                    onToggle = { viewModel.toggleTouchOptimization() },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            val isOverlayRunning by viewModel.isOverlayServiceRunning.collectAsStateWithLifecycle()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickSettingChip(
                    title = "Game Overlay 🎮",
                    subtitle = if (isOverlayRunning) "Floating Panel Active" else "Tap to Enable Overlay",
                    icon = Icons.Default.ElectricBolt,
                    isActive = isOverlayRunning,
                    activeColor = rgbTheme.primaryColor,
                    onToggle = { viewModel.toggleOverlayService() },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Installed Games Library List Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MY GAME LIBRARY (${games.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(rgbTheme.primaryColor.copy(alpha = 0.2f))
                            .clickable { viewModel.scanInstalledGames() }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Scan Apps",
                                tint = rgbTheme.primaryColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "SCAN APPS",
                                style = MaterialTheme.typography.labelMedium,
                                color = rgbTheme.primaryColor,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = "VIEW ALL",
                        style = MaterialTheme.typography.labelMedium,
                        color = rgbTheme.primaryColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onNavigateToLibrary() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }

        items(games) { game ->
            GameItemTile(
                game = game,
                isSelected = selectedGame?.id == game.id,
                onSelect = { viewModel.selectGame(game) },
                onLaunch = { viewModel.launchGame(game) },
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
    }
}
