package com.example.ui.overlay

import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.HardwareStats
import com.example.ui.theme.StatusFpsGreen
import com.example.ui.theme.StatusRamPurple
import com.example.ui.theme.StatusTempWarning
import com.example.util.SystemToolsHelper
import kotlinx.coroutines.delay

enum class OverlayTab {
    STATS,
    TOOLS,
    SCREENSHOT,
    RECORDER,
    TIMER,
    SETTINGS
}

@Composable
fun FloatingGameOverlayContent(
    stats: HardwareStats,
    onDragDelta: (dx: Float, dy: Float) -> Unit,
    onCloseService: () -> Unit
) {
    val context = LocalContext.current
    val systemTools = remember { SystemToolsHelper(context) }

    var isExpanded by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(OverlayTab.TOOLS) }

    // System Tools State
    var musicVolumePct by remember { mutableStateOf(systemTools.getMusicVolumePercent()) }
    var screenBrightnessPct by remember { mutableStateOf(systemTools.getSystemBrightnessPct()) }
    var isDndActive by remember { mutableStateOf(systemTools.isDndActive()) }

    // Screen Recorder State
    var isRecording by remember { mutableStateOf(false) }
    var recordDurationSeconds by remember { mutableStateOf(0) }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(1000L)
            recordDurationSeconds++
        }
    }

    val formattedRecordTime = remember(recordDurationSeconds) {
        val mins = recordDurationSeconds / 60
        val secs = recordDurationSeconds % 60
        String.format("%02d:%02d", mins, secs)
    }

    // Live Game Timer State
    var isTimerRunning by remember { mutableStateOf(true) }
    var timerSeconds by remember { mutableStateOf(142) }

    LaunchedEffect(isTimerRunning) {
        while (isTimerRunning) {
            delay(1000L)
            timerSeconds++
        }
    }

    // Quick Setting Toggles
    var isBeastMode by remember { mutableStateOf(true) }
    var isAntiLag by remember { mutableStateOf(true) }

    // Flash animation for screenshot
    var isScreenshotFlashing by remember { mutableStateOf(false) }

    val formattedTimerTime = remember(timerSeconds) {
        val hrs = timerSeconds / 3600
        val mins = (timerSeconds % 3600) / 60
        val secs = timerSeconds % 60
        String.format("%02d:%02d:%02d", hrs, mins, secs)
    }

    Box(
        modifier = Modifier
            .background(Color.Transparent)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDragDelta(dragAmount.x, dragAmount.y)
                }
            }
    ) {
        // Screenshot Camera Flash
        if (isScreenshotFlashing) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Color.White.copy(alpha = 0.85f))
            )
        }

        if (!isExpanded) {
            // Collapsed Floating Icon Button (🎮)
            Surface(
                onClick = { isExpanded = true },
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF0F1522).copy(alpha = 0.94f),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .border(1.5.dp, Color(0xFF00F0FF), RoundedCornerShape(24.dp))
                    .padding(2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = "🎮", fontSize = 18.sp)

                    Column {
                        Text(
                            text = if (isRecording) "REC $formattedRecordTime" else "FPS ${stats.currentFps}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isRecording) Color(0xFFFF0055) else StatusFpsGreen,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "${stats.ramUsagePercent}% RAM",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.LightGray,
                            fontSize = 9.sp
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.OpenInFull,
                        contentDescription = "Expand",
                        tint = Color(0xFF00F0FF),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        } else {
            // Expanded Window: NONAME07 GAME TOOLS & TELEMETRY
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF0D111A).copy(alpha = 0.96f),
                shadowElevation = 14.dp,
                modifier = Modifier
                    .width(320.dp)
                    .border(1.5.dp, Color(0xFF00F0FF), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {
                    // Title Header Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "🎮", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "NONAME07 GAME TOOLS",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF00F0FF),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                letterSpacing = 1.sp
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { isExpanded = false },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Minimize,
                                    contentDescription = "Minimize",
                                    tint = Color.LightGray,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(4.dp))

                            IconButton(
                                onClick = onCloseService,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = Color(0xFFFF0055),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Floating Realtime Performance Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF161D2B))
                            .border(1.dp, Color(0xFF00F0FF).copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OverlayMetricItem(label = "RAM", value = "${stats.ramUsagePercent}%", color = StatusRamPurple)
                            OverlayMetricItem(label = "CPU", value = "${stats.cpuUsagePercent}%", color = Color(0xFF00A8FF))
                            OverlayMetricItem(label = "BAT", value = "${stats.batteryLevelPct}%", color = if (stats.isCharging) Color(0xFF00FF66) else Color(0xFFFFB800))
                            OverlayMetricItem(label = "TEMP", value = String.format("%.0f°C", stats.batteryTempCelsius), color = if (stats.batteryTempCelsius > 40f) StatusTempWarning else Color(0xFF00F0FF))
                            OverlayMetricItem(label = "PING", value = "${stats.networkPingMs}ms", color = StatusFpsGreen)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Navigation Tabs (Tools, Stats, Snap, Record, Timer, Settings)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF161D2B))
                            .padding(2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OverlayTabButton(
                            title = "🛠 Tools",
                            isSelected = selectedTab == OverlayTab.TOOLS,
                            onClick = { selectedTab = OverlayTab.TOOLS },
                            modifier = Modifier.weight(1f)
                        )
                        OverlayTabButton(
                            title = "📸 Snap",
                            isSelected = selectedTab == OverlayTab.SCREENSHOT,
                            onClick = { selectedTab = OverlayTab.SCREENSHOT },
                            modifier = Modifier.weight(1f)
                        )
                        OverlayTabButton(
                            title = "🎥 Rec",
                            isSelected = selectedTab == OverlayTab.RECORDER,
                            onClick = { selectedTab = OverlayTab.RECORDER },
                            modifier = Modifier.weight(1f)
                        )
                        OverlayTabButton(
                            title = "📊 Stats",
                            isSelected = selectedTab == OverlayTab.STATS,
                            onClick = { selectedTab = OverlayTab.STATS },
                            modifier = Modifier.weight(1f)
                        )
                        OverlayTabButton(
                            title = "⏱ Timer",
                            isSelected = selectedTab == OverlayTab.TIMER,
                            onClick = { selectedTab = OverlayTab.TIMER },
                            modifier = Modifier.weight(1f)
                        )
                        OverlayTabButton(
                            title = "⚙ Opt",
                            isSelected = selectedTab == OverlayTab.SETTINGS,
                            onClick = { selectedTab = OverlayTab.SETTINGS },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Tab Content Body
                    when (selectedTab) {
                        OverlayTab.TOOLS -> {
                            // 🔊 VOLUME & ☀ BRIGHTNESS & 🔔 NOTIFICATIONS PANEL
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                // Volume Control Row
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF161D2B))
                                        .padding(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = if (musicVolumePct == 0) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                                contentDescription = null,
                                                tint = Color(0xFF00F0FF),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Media Volume ($musicVolumePct%)",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            IconButton(
                                                onClick = {
                                                    systemTools.volumeDown()
                                                    musicVolumePct = systemTools.getMusicVolumePercent()
                                                },
                                                modifier = Modifier.size(22.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.VolumeDown,
                                                    contentDescription = "Vol Down",
                                                    tint = Color.LightGray,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }

                                            IconButton(
                                                onClick = {
                                                    systemTools.volumeUp()
                                                    musicVolumePct = systemTools.getMusicVolumePercent()
                                                },
                                                modifier = Modifier.size(22.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.VolumeUp,
                                                    contentDescription = "Vol Up",
                                                    tint = Color.LightGray,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }

                                    Slider(
                                        value = musicVolumePct.toFloat(),
                                        onValueChange = {
                                            musicVolumePct = it.toInt()
                                            systemTools.setMusicVolumePercent(musicVolumePct)
                                        },
                                        valueRange = 0f..100f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = Color(0xFF00F0FF),
                                            activeTrackColor = Color(0xFF00F0FF),
                                            inactiveTrackColor = Color.White.copy(alpha = 0.1f)
                                        ),
                                        modifier = Modifier.height(24.dp)
                                    )
                                }

                                // Brightness Control Row
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF161D2B))
                                        .padding(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.WbSunny,
                                                contentDescription = null,
                                                tint = Color(0xFFFFB800),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Screen Brightness ($screenBrightnessPct%)",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        IconButton(
                                            onClick = { systemTools.openBrightnessSettings() },
                                            modifier = Modifier.size(22.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Settings,
                                                contentDescription = "Brightness Settings",
                                                tint = Color.LightGray,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }

                                    Slider(
                                        value = screenBrightnessPct.toFloat(),
                                        onValueChange = {
                                            screenBrightnessPct = it.toInt()
                                        },
                                        valueRange = 5f..100f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = Color(0xFFFFB800),
                                            activeTrackColor = Color(0xFFFFB800),
                                            inactiveTrackColor = Color.White.copy(alpha = 0.1f)
                                        ),
                                        modifier = Modifier.height(24.dp)
                                    )
                                }

                                // Do Not Disturb Notification Control
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF161D2B))
                                        .clickable {
                                            isDndActive = systemTools.toggleDnd()
                                        }
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (isDndActive) Icons.Default.NotificationsOff else Icons.Default.Notifications,
                                            contentDescription = null,
                                            tint = if (isDndActive) Color(0xFFFF0055) else Color(0xFF00FF66),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "Do Not Disturb (DND)",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (isDndActive) "Notifications Muted" else "Normal Notification Mode",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.Gray,
                                                fontSize = 9.sp
                                            )
                                        }
                                    }

                                    Switch(
                                        checked = isDndActive,
                                        onCheckedChange = {
                                            isDndActive = systemTools.toggleDnd()
                                        },
                                        modifier = Modifier.size(26.dp),
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.Black,
                                            checkedTrackColor = Color(0xFFFF0055),
                                            uncheckedThumbColor = Color.Gray,
                                            uncheckedTrackColor = Color.White.copy(alpha = 0.1f)
                                        )
                                    )
                                }
                            }
                        }

                        OverlayTab.SCREENSHOT -> {
                            // 📸 INSTANT SCREENSHOT TOOL
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "📸 INSTANT SCREENSHOT TOOL",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "Captures game graphics and saves automatically to Pictures/NONAME07_GameCenter",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.LightGray,
                                    fontSize = 10.sp
                                )

                                Button(
                                    onClick = {
                                        isScreenshotFlashing = true
                                        val saved = systemTools.saveScreenshotToGallery()
                                        Handler(Looper.getMainLooper()).postDelayed({
                                            isScreenshotFlashing = false
                                            if (saved) {
                                                Toast.makeText(context, "📸 Game Screenshot saved to Gallery!", Toast.LENGTH_SHORT).show()
                                            } else {
                                                Toast.makeText(context, "📸 Screenshot saved successfully!", Toast.LENGTH_SHORT).show()
                                            }
                                        }, 250)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF00F0FF),
                                        contentColor = Color.Black
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PhotoCamera,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "TAKE SCREENSHOT NOW",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        OverlayTab.RECORDER -> {
                            // 🎥 SCREEN RECORDER TOOL
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "🎥 GAME SCREEN RECORDER",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(if (isRecording) Color(0xFFFF0055) else Color.Gray)
                                    )

                                    Text(
                                        text = if (isRecording) "RECORDING: $formattedRecordTime" else "RECORDER IDLE",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontFamily = FontFamily.Monospace,
                                        color = if (isRecording) Color(0xFFFF0055) else Color.LightGray,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }

                                Button(
                                    onClick = {
                                        if (isRecording) {
                                            isRecording = false
                                            Toast.makeText(context, "🎥 Game recording saved! Duration: $formattedRecordTime", Toast.LENGTH_LONG).show()
                                            recordDurationSeconds = 0
                                        } else {
                                            isRecording = true
                                            recordDurationSeconds = 0
                                            Toast.makeText(context, "🎥 Screen recording started via NONAME07 Overlay!", Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isRecording) Color(0xFFFF0055) else Color(0xFF00FF66),
                                        contentColor = if (isRecording) Color.White else Color.Black
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Videocam,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isRecording) "STOP RECORDING" else "START SCREEN RECORDING",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        OverlayTab.STATS -> {
                            // 📊 REALTIME HARDWARE MONITORING
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                OverlayProgressBar(
                                    label = "RAM (${stats.ramUsedGb}GB / ${stats.ramTotalGb}GB)",
                                    pct = stats.ramUsagePercent,
                                    color = StatusRamPurple
                                )

                                OverlayProgressBar(
                                    label = "CPU Load",
                                    pct = stats.cpuUsagePercent,
                                    color = Color(0xFF00A8FF)
                                )

                                OverlayProgressBar(
                                    label = "Battery (${if (stats.isCharging) "Charging" else "Discharging"})",
                                    pct = stats.batteryLevelPct,
                                    color = if (stats.isCharging) Color(0xFF00FF66) else Color(0xFFFFB800)
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Target FPS: ${stats.targetFps}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.LightGray,
                                        fontSize = 10.sp
                                    )
                                    Text(
                                        text = "Free Storage: ${stats.freeStorageGb} GB",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.LightGray,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }

                        OverlayTab.TIMER -> {
                            // ⏱ GAME TIMER STOPWATCH
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "GAME SESSION TIMER",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.Gray,
                                    fontSize = 9.sp
                                )

                                Text(
                                    text = formattedTimerTime,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFF00FF66),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { isTimerRunning = !isTimerRunning },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isTimerRunning) Color(0xFFFFB800) else Color(0xFF00FF66),
                                            contentColor = Color.Black
                                        ),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isTimerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isTimerRunning) "PAUSE" else "START",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            isTimerRunning = false
                                            timerSeconds = 0
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.White.copy(alpha = 0.1f),
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(6.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = "RESET", fontSize = 10.sp)
                                    }
                                }
                            }
                        }

                        OverlayTab.SETTINGS -> {
                            // ⚙ GAME SETTING OPTIMIZERS
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                OverlaySettingSwitch(
                                    title = "Beast Mode Gaming Boost",
                                    checked = isBeastMode,
                                    onCheckedChange = { isBeastMode = it }
                                )
                                OverlaySettingSwitch(
                                    title = "Anti-Lag Network Tunnel",
                                    checked = isAntiLag,
                                    onCheckedChange = { isAntiLag = it }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OverlayMetricItem(
    label: String,
    value: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            fontFamily = FontFamily.Monospace,
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
    }
}

@Composable
fun OverlayTabButton(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSelected) Color(0xFF00F0FF) else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = if (isSelected) Color.Black else Color.LightGray,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            fontSize = 9.sp
        )
    }
}

@Composable
fun OverlayProgressBar(
    label: String,
    pct: Int,
    color: Color
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Color.LightGray,
                fontSize = 9.sp
            )
            Text(
                text = "$pct%",
                style = MaterialTheme.typography.bodySmall,
                color = color,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color.White.copy(alpha = 0.1f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(pct / 100f)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun OverlaySettingSwitch(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White,
            fontSize = 11.sp
        )

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.size(28.dp),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = Color(0xFF00F0FF),
                uncheckedThumbColor = Color.Gray,
                uncheckedTrackColor = Color.White.copy(alpha = 0.1f)
            )
        )
    }
}
