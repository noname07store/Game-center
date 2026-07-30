package com.example.ui.screens.performance

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.HardwareStats
import com.example.ui.components.NeonCard
import com.example.ui.components.StatBarRow
import com.example.ui.theme.StatusFpsGreen
import com.example.ui.theme.StatusRamPurple
import com.example.ui.theme.StatusTempWarning
import com.example.ui.viewmodel.GameSpaceViewModel

@Composable
fun PerformanceScreen(
    viewModel: GameSpaceViewModel,
    modifier: Modifier = Modifier
) {
    val stats by viewModel.hardwareStats.collectAsStateWithLifecycle()
    val isBeastMode by viewModel.isBeastMode.collectAsStateWithLifecycle()
    val isNetworkProtection by viewModel.isNetworkProtection.collectAsStateWithLifecycle()

    // Smooth animated metrics
    val animatedRamPct by animateIntAsState(targetValue = stats.ramUsagePercent, animationSpec = tween(500), label = "ram")
    val animatedBatteryPct by animateIntAsState(targetValue = stats.batteryLevelPct, animationSpec = tween(500), label = "battery")
    val animatedTempCelsius by animateFloatAsState(targetValue = stats.batteryTempCelsius, animationSpec = tween(500), label = "temp")
    val animatedStoragePct by animateIntAsState(targetValue = stats.storageUsagePercent, animationSpec = tween(500), label = "storage")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Title Header
        item {
            Column {
                Text(
                    text = "PERFORMANCE MONITOR",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "Hardware Telemetry",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Real-time system diagnostics & hardware metrics",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Summary Neon Quick Cards Grid (As showcased in prompt specification)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "PERFORMANCE SUMMARY",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.sp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickMetricCard(
                        title = "RAM",
                        primaryValue = "$animatedRamPct%",
                        subtitle = "${stats.ramUsedGb} GB / ${stats.ramTotalGb} GB",
                        accentColor = StatusRamPurple,
                        icon = Icons.Default.Memory,
                        modifier = Modifier.weight(1f)
                    )

                    QuickMetricCard(
                        title = "BATTERY",
                        primaryValue = "$animatedBatteryPct%",
                        subtitle = "Charging: ${if (stats.isCharging) "Yes" else "No"}",
                        accentColor = if (stats.isCharging) Color(0xFF00FF66) else Color(0xFFFFB800),
                        icon = if (stats.isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickMetricCard(
                        title = "TEMP",
                        primaryValue = String.format("%.1f°C", animatedTempCelsius),
                        subtitle = "Health: ${stats.batteryHealth}",
                        accentColor = if (animatedTempCelsius > 40f) StatusTempWarning else MaterialTheme.colorScheme.primary,
                        icon = Icons.Default.Thermostat,
                        modifier = Modifier.weight(1f)
                    )

                    QuickMetricCard(
                        title = "STORAGE",
                        primaryValue = "${stats.freeStorageGb}GB FREE",
                        subtitle = "${stats.usedStorageGb}GB / ${stats.totalStorageGb}GB",
                        accentColor = Color(0xFF00A8FF),
                        icon = Icons.Default.SdStorage,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 1. RAM MONITOR
        item {
            NeonCard(
                neonColor = StatusRamPurple,
                isGlowing = false,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Memory,
                                contentDescription = "RAM",
                                tint = StatusRamPurple,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "1. RAM MONITOR",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "$animatedRamPct%",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FontFamily.Monospace,
                            color = StatusRamPurple,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    StatBarRow(
                        title = "RAM Usage (${stats.ramUsedGb} GB / ${stats.ramTotalGb} GB)",
                        valueStr = "${stats.ramAvailGb} GB Avail",
                        progress = stats.ramUsagePercent / 100f,
                        barColor = StatusRamPurple,
                        icon = Icons.Default.Memory
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricDetailItem("Total RAM", "${stats.ramTotalGb} GB")
                        MetricDetailItem("Used RAM", "${stats.ramUsedGb} GB")
                        MetricDetailItem("Available RAM", "${stats.ramAvailGb} GB")
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { viewModel.clearRamMemory() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StatusRamPurple,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CleaningServices,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "RAM BOOST & FLUSH PROCESSES",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 2. BATTERY MONITOR
        item {
            val batteryColor = if (stats.isCharging) Color(0xFF00FF66) else Color(0xFFFFB800)

            NeonCard(
                neonColor = batteryColor,
                isGlowing = false,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (stats.isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd,
                                contentDescription = "Battery",
                                tint = batteryColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "2. BATTERY MONITOR",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "$animatedBatteryPct%",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FontFamily.Monospace,
                            color = batteryColor,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    StatBarRow(
                        title = "Battery Charge Level",
                        valueStr = if (stats.isCharging) "Charging" else "Discharging",
                        progress = stats.batteryLevelPct / 100f,
                        barColor = batteryColor,
                        icon = Icons.Default.BatteryChargingFull
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricDetailItem("Percentage", "$animatedBatteryPct%")
                        MetricDetailItem("Charging", if (stats.isCharging) "Yes" else "No")
                        MetricDetailItem("Health Status", stats.batteryHealth)
                    }
                }
            }
        }

        // 3. TEMPERATURE MONITOR
        item {
            val tempColor = if (animatedTempCelsius > 42f) StatusTempWarning else MaterialTheme.colorScheme.primary

            NeonCard(
                neonColor = tempColor,
                isGlowing = false,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Thermostat,
                                contentDescription = "Temp",
                                tint = tempColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "3. TEMPERATURE MONITOR",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = String.format("%.1f°C", animatedTempCelsius),
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FontFamily.Monospace,
                            color = tempColor,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    StatBarRow(
                        title = "Thermal Reading (Celsius)",
                        valueStr = if (animatedTempCelsius > 42f) "HOT" else "NORMAL",
                        progress = (animatedTempCelsius / 70f).coerceIn(0f, 1f),
                        barColor = tempColor,
                        icon = Icons.Default.Thermostat
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricDetailItem("Battery Sensor", String.format("%.1f°C", animatedTempCelsius))
                        MetricDetailItem("CPU Cores", "${stats.cpuTempCelsius}°C")
                        MetricDetailItem("Thermal Zone", if (animatedTempCelsius > 42f) "Warning" else "Optimal")
                    }
                }
            }
        }

        // 4. STORAGE MONITOR
        item {
            val storageColor = Color(0xFF00A8FF)

            NeonCard(
                neonColor = storageColor,
                isGlowing = false,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.SdStorage,
                                contentDescription = "Storage",
                                tint = storageColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "4. STORAGE MONITOR",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "${stats.freeStorageGb}GB FREE",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FontFamily.Monospace,
                            color = storageColor,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    StatBarRow(
                        title = "Internal Storage (${stats.usedStorageGb} GB / ${stats.totalStorageGb} GB)",
                        valueStr = "$animatedStoragePct% Used",
                        progress = stats.storageUsagePercent / 100f,
                        barColor = storageColor,
                        icon = Icons.Default.SdStorage
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        MetricDetailItem("Total Storage", "${stats.totalStorageGb} GB")
                        MetricDetailItem("Used Storage", "${stats.usedStorageGb} GB")
                        MetricDetailItem("Available Storage", "${stats.freeStorageGb} GB")
                    }
                }
            }
        }

        // 5. SOC PROCESSOR & NETWORK ENGINE
        item {
            NeonCard(
                neonColor = MaterialTheme.colorScheme.primary,
                isGlowing = isBeastMode,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.DeveloperBoard,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "5. SOC & NETWORK ENGINE",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (isBeastMode) "BEAST MODE" else "BALANCED",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    StatBarRow(
                        title = "GPU Engine Clock",
                        valueStr = "${stats.gpuClockMhz} MHz",
                        progress = stats.gpuClockMhz / 1000f,
                        barColor = MaterialTheme.colorScheme.secondary,
                        icon = Icons.Default.Speed
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    StatBarRow(
                        title = "Network Latency Ping",
                        valueStr = "${stats.networkPingMs} ms",
                        progress = (100 - stats.networkPingMs).coerceIn(10, 100) / 100f,
                        barColor = StatusFpsGreen,
                        icon = Icons.Default.Wifi
                    )
                }
            }
        }
    }
}

@Composable
fun QuickMetricCard(
    title: String,
    primaryValue: String,
    subtitle: String,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.Gray,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )

                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = primaryValue,
                style = MaterialTheme.typography.titleLarge,
                fontFamily = FontFamily.Monospace,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = accentColor,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun MetricDetailItem(
    label: String,
    value: String
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray,
            fontSize = 10.sp
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )
    }
}
