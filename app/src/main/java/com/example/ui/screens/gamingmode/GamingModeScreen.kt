package com.example.ui.screens.gamingmode

import android.text.format.DateFormat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ScreenLockRotation
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.GameEntity
import com.example.data.local.GameSessionEntity
import com.example.ui.components.AppIconImage
import com.example.ui.components.NeonCard
import com.example.ui.components.parseColorHex
import com.example.ui.viewmodel.GameSpaceViewModel
import java.util.Date

@Composable
fun GamingModeScreen(
    viewModel: GameSpaceViewModel
) {
    val games by viewModel.games.collectAsStateWithLifecycle()
    val sessions by viewModel.gameSessions.collectAsStateWithLifecycle()

    val blockNotifGlobal by viewModel.blockNotificationGlobal.collectAsStateWithLifecycle()
    val lockRotGlobal by viewModel.lockRotationGlobal.collectAsStateWithLifecycle()
    val keepAwakeGlobal by viewModel.keepAwakeGlobal.collectAsStateWithLifecycle()
    val timerGlobal by viewModel.gamingTimerGlobal.collectAsStateWithLifecycle()

    val activeGame by viewModel.activeSessionGame.collectAsStateWithLifecycle()
    val activeDurationSec by viewModel.activeSessionDurationSeconds.collectAsStateWithLifecycle()
    val isTimerActive by viewModel.isSessionTimerActive.collectAsStateWithLifecycle()

    val hasOverlayPerm by viewModel.hasOverlayPermission.collectAsStateWithLifecycle()
    val isOverlayRunning by viewModel.isOverlayServiceRunning.collectAsStateWithLifecycle()

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.checkOverlayPermission()
    }

    var selectedGameForProfile by remember(games) {
        mutableStateOf<GameEntity?>(games.firstOrNull())
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header Title
        item {
            Column {
                Text(
                    text = "GAMING ENGINE CONTROL",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "Gaming Mode & Profiles",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Active Session Floating Timer Banner
        if (isTimerActive && activeGame != null) {
            item {
                ActiveSessionTimerCard(
                    game = activeGame!!,
                    durationSeconds = activeDurationSec,
                    onStopSession = { viewModel.stopActiveGamingSession() }
                )
            }
        }

        // 1. GAMING MODE GLOBAL SETTINGS
        item {
            NeonCard(
                neonColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "GLOBAL GAMING MODE",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Block Notification Toggle
                    SettingToggleRow(
                        title = "Block Notification",
                        subtitle = "Mute popups & incoming calls",
                        icon = Icons.Default.NotificationsOff,
                        checked = blockNotifGlobal,
                        onCheckedChange = { viewModel.setBlockNotificationGlobal(it) },
                        accentColor = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Lock Rotation Toggle
                    SettingToggleRow(
                        title = "Lock Rotation",
                        subtitle = "Lock screen orientation during game",
                        icon = Icons.Default.ScreenLockRotation,
                        checked = lockRotGlobal,
                        onCheckedChange = { viewModel.setLockRotationGlobal(it) },
                        accentColor = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Keep Screen Awake Toggle
                    SettingToggleRow(
                        title = "Keep Screen Awake",
                        subtitle = "Prevent display timeout while playing",
                        icon = Icons.Default.Visibility,
                        checked = keepAwakeGlobal,
                        onCheckedChange = { viewModel.setKeepAwakeGlobal(it) },
                        accentColor = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Gaming Timer Toggle
                    SettingToggleRow(
                        title = "Gaming Timer",
                        subtitle = "Calculate & record play time automatically",
                        icon = Icons.Default.Timer,
                        checked = timerGlobal,
                        onCheckedChange = { viewModel.setGamingTimerGlobal(it) },
                        accentColor = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // FLOATING GAME OVERLAY SERVICE CARD (NONAME07)
        item {
            NeonCard(
                neonColor = Color(0xFF00F0FF),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🎮", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "FLOATING GAME OVERLAY",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFF00F0FF),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "NONAME07 Game Panel over active games",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.LightGray,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        // Status Pill
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (isOverlayRunning) Color(0xFF00FF66).copy(alpha = 0.2f)
                                    else if (hasOverlayPerm) Color(0xFF00F0FF).copy(alpha = 0.2f)
                                    else Color(0xFFFF0055).copy(alpha = 0.2f)
                                )
                                .border(
                                    1.dp,
                                    if (isOverlayRunning) Color(0xFF00FF66)
                                    else if (hasOverlayPerm) Color(0xFF00F0FF)
                                    else Color(0xFFFF0055),
                                    RoundedCornerShape(20.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (isOverlayRunning) "ACTIVE" else if (hasOverlayPerm) "READY" else "NEED PERM",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isOverlayRunning) Color(0xFF00FF66) else if (hasOverlayPerm) Color(0xFF00F0FF) else Color(0xFFFF0055),
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Overlay Features List
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF131926))
                            .border(1.dp, Color(0xFF00F0FF).copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "🛠 NONAME07 Game Tools Panel: 📸 Screenshot | 🎥 Screen Recorder | 🔊 Volume | ☀ Brightness | 🔔 DND",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF00F0FF),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "⚡ Telemetry: Real-time RAM, CPU, Battery %, Temp °C & Ping (ms)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "🎯 Floating draggable panel (🎮) over active game applications",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.LightGray,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!hasOverlayPerm) {
                            Button(
                                onClick = { viewModel.requestOverlayPermission() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFFF0055),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "GRANT PERMISSION",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        } else {
                            Button(
                                onClick = { viewModel.toggleOverlayService() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isOverlayRunning) Color(0xFFFF0055) else Color(0xFF00F0FF),
                                    contentColor = if (isOverlayRunning) Color.White else Color.Black
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = if (isOverlayRunning) "STOP OVERLAY" else "START FLOATING OVERLAY",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. PER-GAME PROFILE CONFIGURATION
        item {
            Text(
                text = "PER-GAME PROFILE CONFIGURATION",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Game Selector Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(games) { game ->
                    val isSelected = selectedGameForProfile?.id == game.id
                    val color = parseColorHex(game.bannerColorHex, MaterialTheme.colorScheme.primary)

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) color.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface)
                            .border(
                                1.5.dp,
                                if (isSelected) color else Color.White.copy(alpha = 0.1f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedGameForProfile = game }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AppIconImage(
                                packageName = game.packageName,
                                accentColor = color,
                                iconSize = 24.dp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = game.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) Color.White else Color.Gray,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Selected Game Profile Detail Card
            selectedGameForProfile?.let { game ->
                val gameColor = parseColorHex(game.bannerColorHex, MaterialTheme.colorScheme.primary)

                // Editable States for this game
                var modeActive by remember(game) { mutableStateOf(game.gamingModeEnabled) }
                var animActive by remember(game) { mutableStateOf(game.animationEnabled) }
                var timerActive by remember(game) { mutableStateOf(game.gamingTimerEnabled) }
                var notifBlockActive by remember(game) { mutableStateOf(game.blockNotification) }
                var rotLockActive by remember(game) { mutableStateOf(game.lockRotation) }
                var keepAwakeActive by remember(game) { mutableStateOf(game.keepScreenAwake) }

                NeonCard(
                    neonColor = gameColor,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AppIconImage(
                                    packageName = game.packageName,
                                    accentColor = gameColor,
                                    iconSize = 40.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = game.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Profile: ${game.performanceProfile} (${game.targetFps} FPS)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = gameColor,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    viewModel.launchGame(game)
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = gameColor,
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Play",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "TEST PLAY",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Individual Toggles
                        SettingToggleRow(
                            title = "Gaming Mode Active",
                            subtitle = "Enable dedicated profile when launching",
                            icon = Icons.Default.ElectricBolt,
                            checked = modeActive,
                            onCheckedChange = {
                                modeActive = it
                                viewModel.updateGameGamingProfile(
                                    game.id, modeActive, notifBlockActive, rotLockActive, keepAwakeActive, timerActive, animActive
                                )
                            },
                            accentColor = gameColor
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        SettingToggleRow(
                            title = "Hacker Launch Animation",
                            subtitle = "Show terminal boot typing animation",
                            icon = Icons.Default.Animation,
                            checked = animActive,
                            onCheckedChange = {
                                animActive = it
                                viewModel.updateGameGamingProfile(
                                    game.id, modeActive, notifBlockActive, rotLockActive, keepAwakeActive, timerActive, animActive
                                )
                            },
                            accentColor = gameColor
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        SettingToggleRow(
                            title = "Gaming Timer",
                            subtitle = "Start play duration timer upon opening",
                            icon = Icons.Default.Timer,
                            checked = timerActive,
                            onCheckedChange = {
                                timerActive = it
                                viewModel.updateGameGamingProfile(
                                    game.id, modeActive, notifBlockActive, rotLockActive, keepAwakeActive, timerActive, animActive
                                )
                            },
                            accentColor = gameColor
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        SettingToggleRow(
                            title = "Block Notifications",
                            subtitle = "Do Not Disturb during session",
                            icon = Icons.Default.NotificationsOff,
                            checked = notifBlockActive,
                            onCheckedChange = {
                                notifBlockActive = it
                                viewModel.updateGameGamingProfile(
                                    game.id, modeActive, notifBlockActive, rotLockActive, keepAwakeActive, timerActive, animActive
                                )
                            },
                            accentColor = gameColor
                        )
                    }
                }
            }
        }

        // 3. GAME HISTORY & SESSION STATS
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "GAME HISTORY & PLAY TIME",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )

                if (sessions.isNotEmpty()) {
                    Text(
                        text = "CLEAR ALL",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFFF0055),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.clickable { viewModel.clearGameHistory() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // History Statistics Summary
            val totalSeconds = sessions.sumOf { it.durationSeconds }
            val totalHours = totalSeconds / 3600f

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Text("TOTAL SESSIONS", style = MaterialTheme.typography.labelMedium, color = Color.Gray, fontSize = 9.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${sessions.size}", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Text("TOTAL PLAY TIME", style = MaterialTheme.typography.labelMedium, color = Color.Gray, fontSize = 9.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(String.format("%.1fh", totalHours), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // History Log Items
        if (sessions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No play history recorded yet. Launch a game to log session!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            items(sessions) { session ->
                GameHistorySessionCard(
                    session = session,
                    onDelete = { viewModel.deleteSession(session) }
                )
            }
        }
    }
}

@Composable
fun ActiveSessionTimerCard(
    game: GameEntity,
    durationSeconds: Long,
    onStopSession: () -> Unit
) {
    val color = parseColorHex(game.bannerColorHex, MaterialTheme.colorScheme.primary)

    val minutes = durationSeconds / 60
    val seconds = durationSeconds % 60
    val formattedTime = String.format("%02d:%02d", minutes, seconds)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0D1726))
            .border(2.dp, color, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIconImage(
                    packageName = game.packageName,
                    accentColor = color,
                    iconSize = 44.dp
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF00FF66))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "GAMING TIMER ACTIVE",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF00FF66),
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }

                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = FontFamily.Monospace,
                        color = color,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
            }

            Button(
                onClick = onStopSession,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF0055),
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Stop,
                    contentDescription = "Stop",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "STOP",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun SettingToggleRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accentColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accentColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    fontSize = 10.sp
                )
            }
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = accentColor,
                uncheckedThumbColor = Color.Gray,
                uncheckedTrackColor = Color.White.copy(alpha = 0.1f)
            )
        )
    }
}

@Composable
fun GameHistorySessionCard(
    session: GameSessionEntity,
    onDelete: () -> Unit
) {
    val color = parseColorHex(session.bannerColorHex, MaterialTheme.colorScheme.primary)
    val formattedDate = remember(session.startTimeMillis) {
        DateFormat.format("dd MMM yyyy, HH:mm", Date(session.startTimeMillis)).toString()
    }

    val minutes = session.durationSeconds / 60
    val seconds = session.durationSeconds % 60
    val durationText = if (minutes > 0) "${minutes}m ${seconds}s" else "${seconds}s"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                AppIconImage(
                    packageName = session.packageName,
                    accentColor = color,
                    iconSize = 38.dp
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = session.gameTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )

                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        fontSize = 10.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (session.blockNotificationUsed) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(color.copy(alpha = 0.2f))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text("NOTIF BLOCKED", style = MaterialTheme.typography.labelSmall, color = color, fontSize = 8.sp)
                            }
                        }

                        if (session.lockRotationUsed) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(color.copy(alpha = 0.2f))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text("ROTATION LOCKED", style = MaterialTheme.typography.labelSmall, color = color, fontSize = 8.sp)
                            }
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = durationText,
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = FontFamily.Monospace,
                        color = color,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Duration",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        fontSize = 9.sp
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color.Gray.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
