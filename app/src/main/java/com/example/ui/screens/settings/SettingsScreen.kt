package com.example.ui.screens.settings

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SettingsSystemDaydream
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.ui.components.NeonCard
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceBorder
import com.example.ui.theme.GamingThemeMode
import com.example.ui.theme.OverlayStyleOption
import com.example.ui.theme.RgbThemeOption
import com.example.ui.viewmodel.GameSpaceViewModel
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    viewModel: GameSpaceViewModel,
    onNavigateToAbout: () -> Unit = {},
    onNavigateToDebug: () -> Unit = {},
    onNavigateToDeveloper: () -> Unit = {},
    onNavigateToSocial: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val selectedRgbTheme by viewModel.selectedRgbTheme.collectAsStateWithLifecycle()
    val selectedOverlayStyle by viewModel.selectedOverlayStyle.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    val isAppLockEnabled by viewModel.isAppLockEnabled.collectAsStateWithLifecycle()
    val appPinCode by viewModel.appPinCode.collectAsStateWithLifecycle()
    val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsStateWithLifecycle()
    val isAntiScreenshotEnabled by viewModel.isAntiScreenshotEnabled.collectAsStateWithLifecycle()
    val isEncryptedBackupEnabled by viewModel.isEncryptedBackupEnabled.collectAsStateWithLifecycle()
    val isAutoLockOnCloseEnabled by viewModel.isAutoLockOnCloseEnabled.collectAsStateWithLifecycle()

    var showPinDialog by remember { mutableStateOf(false) }
    var pinInputValue by remember { mutableStateOf(appPinCode) }

    var showFpsOverlay by remember { mutableStateOf(true) }
    var autoBoostDnd by remember { mutableStateOf(true) }
    var hapticFeedback by remember { mutableStateOf(true) }
    var networkPriority by remember { mutableStateOf(true) }

    var showBackupDialog by remember { mutableStateOf(false) }
    var backupPassphrase by remember { mutableStateOf("NONAME07") }
    var exportedJsonText by remember { mutableStateOf("") }
    var importJsonInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        // Title
        item {
            Text(
                text = "GAME CENTER CONTROL",
                style = MaterialTheme.typography.labelMedium,
                color = selectedRgbTheme.primaryColor,
                letterSpacing = 2.sp
            )
            Text(
                text = "Settings, RGB Themes & Overlay",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(20.dp))
        }

        // RGB Gaming Theme Selector (FITUR 3: RGB GAMING THEME)
        item {
            NeonCard(neonColor = selectedRgbTheme.primaryColor) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = null,
                            tint = selectedRgbTheme.primaryColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "RGB GAMING THEME SYSTEM",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    RgbThemeOption.ALL_THEMES.forEach { themeOpt ->
                        val isSelected = selectedRgbTheme.id == themeOpt.id

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) themeOpt.primaryColor.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.03f))
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) themeOpt.primaryColor else MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { viewModel.selectRgbTheme(themeOpt) }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(themeOpt.primaryColor)
                                            .border(1.dp, Color.White, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = themeOpt.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                        Text(
                                            text = "Glow Accent: ${themeOpt.name}",
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }

                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = themeOpt.primaryColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Custom Overlay Style Selector (FITUR 4: CUSTOM OVERLAY STYLE)
        item {
            NeonCard(neonColor = selectedRgbTheme.primaryColor, isGlowing = false) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ViewModule,
                            contentDescription = null,
                            tint = selectedRgbTheme.primaryColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CUSTOM OVERLAY STYLE",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OverlayStyleOption.entries.forEach { styleOpt ->
                        val isSelected = selectedOverlayStyle == styleOpt

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) selectedRgbTheme.primaryColor.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.03f))
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) selectedRgbTheme.primaryColor else MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { viewModel.selectOverlayStyle(styleOpt) }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = styleOpt.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isSelected) selectedRgbTheme.primaryColor else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = styleOpt.description,
                                        fontSize = 11.sp,
                                        color = Color.Gray
                                    )
                                }

                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = selectedRgbTheme.primaryColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // SECURITY & PRIVACY CONTROL
        item {
            NeonCard(neonColor = selectedRgbTheme.primaryColor) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = selectedRgbTheme.primaryColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SECURITY & PRIVACY CONTROL",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    SettingToggleRow(
                        title = "App Lock (4-Digit PIN)",
                        subtitle = "Require PIN code ($appPinCode) to access Game Center Pro",
                        checked = isAppLockEnabled,
                        onCheckedChange = {
                            if (it) {
                                showPinDialog = true
                            } else {
                                viewModel.toggleAppLock(false)
                            }
                        }
                    )

                    if (isAppLockEnabled) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = { showPinDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = selectedRgbTheme.primaryColor
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("🔑 Change 4-Digit PIN (Current: $appPinCode)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    SettingToggleRow(
                        title = "Fingerprint / Biometric Login",
                        subtitle = "Allow Android biometric hardware scan for fast unlock",
                        checked = isBiometricEnabled,
                        onCheckedChange = { viewModel.toggleBiometric(it) }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SettingToggleRow(
                        title = "Anti-Screenshot (FLAG_SECURE)",
                        subtitle = "Block screen recording and screenshots on app screens",
                        checked = isAntiScreenshotEnabled,
                        onCheckedChange = { viewModel.toggleAntiScreenshot(it) }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SettingToggleRow(
                        title = "AES Encrypted Database Backup",
                        subtitle = "Encrypt backup JSON files with passphrase before exporting",
                        checked = isEncryptedBackupEnabled,
                        onCheckedChange = { viewModel.toggleEncryptedBackup(it) }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SettingToggleRow(
                        title = "Auto-Lock on App Exit",
                        subtitle = "Automatically lock app session when app is minimized",
                        checked = isAutoLockOnCloseEnabled,
                        onCheckedChange = { viewModel.toggleAutoLockOnClose(it) }
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { viewModel.lockSession() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF0055),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🔒 LOCK SESSION NOW", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Offline Settings Backup (FITUR 2: BACKUP SETTING OFFLINE)
        item {
            NeonCard(neonColor = selectedRgbTheme.primaryColor, isGlowing = false) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = null,
                            tint = selectedRgbTheme.primaryColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "BACKUP SETTING OFFLINE",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Export/Import all Game Profiles, Achievements, and Overlay Preferences locally without server/internet.",
                        fontSize = 12.sp,
                        color = Color.LightGray
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                scope.launch {
                                    exportedJsonText = viewModel.exportOfflineBackup()
                                    showBackupDialog = true
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = selectedRgbTheme.primaryColor,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export JSON", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                showBackupDialog = true
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = selectedRgbTheme.primaryColor
                            ),
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, selectedRgbTheme.primaryColor.copy(alpha = 0.5f))
                        ) {
                            Icon(imageVector = Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Import JSON", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // Game Space Overlay Preferences
        item {
            NeonCard(neonColor = selectedRgbTheme.primaryColor, isGlowing = false) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = null,
                            tint = selectedRgbTheme.primaryColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SYSTEM OVERLAY & TWEAKS",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val isOverlayRunning by viewModel.isOverlayServiceRunning.collectAsStateWithLifecycle()
                    val hasOverlayPerm by viewModel.hasOverlayPermission.collectAsStateWithLifecycle()

                    SettingToggleRow(
                        title = "NONAME07 Floating Game Panel Overlay",
                        subtitle = if (hasOverlayPerm) "Show real-time RAM, CPU, Battery, Temp & Ping overlay over games" else "Requires 'Display over other apps' permission",
                        checked = isOverlayRunning,
                        onCheckedChange = {
                            viewModel.toggleOverlayService()
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SettingToggleRow(
                        title = "In-Game FPS Counter Overlay",
                        subtitle = "Display live frame rate meter on top of game windows",
                        checked = showFpsOverlay,
                        onCheckedChange = {
                            showFpsOverlay = it
                            viewModel.showToast("FPS Overlay ${if (it) "Enabled" else "Disabled"}")
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SettingToggleRow(
                        title = "Auto DND on Launch",
                        subtitle = "Automatically block incoming calls and notifications while gaming",
                        checked = autoBoostDnd,
                        onCheckedChange = {
                            autoBoostDnd = it
                            viewModel.showToast("Auto DND ${if (it) "Enabled" else "Disabled"}")
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SettingToggleRow(
                        title = "Haptic Vibration Feedback",
                        subtitle = "Provide tactile feedback when switching performance modes",
                        checked = hapticFeedback,
                        onCheckedChange = {
                            hapticFeedback = it
                            viewModel.showToast("Haptic Engine ${if (it) "Active" else "Disabled"}")
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SettingToggleRow(
                        title = "Anti-Lag Network Tunnel",
                        subtitle = "Prioritize gaming packets over background downloads",
                        checked = networkPriority,
                        onCheckedChange = {
                            networkPriority = it
                            viewModel.showToast("Anti-Lag ${if (it) "Enabled" else "Disabled"}")
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        // About Application Card
        item {
            NeonCard(neonColor = Color.Gray, isGlowing = false) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = selectedRgbTheme.primaryColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "APPLICATION INFORMATION",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "NONAME07 Game Center Pro",
                        style = MaterialTheme.typography.labelLarge,
                        color = selectedRgbTheme.primaryColor,
                        fontSize = 15.sp
                    )

                    Text(
                        text = "Version 1.0.0 (Build 2026.07)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Android Native Game Launcher & Hardware Performance Optimization Space powered by Room Database & Jetpack Compose.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.LightGray,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onNavigateToDeveloper,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = selectedRgbTheme.primaryColor,
                                    contentColor = Color.Black
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("DEVELOPER", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }

                            Button(
                                onClick = onNavigateToSocial,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = selectedRgbTheme.primaryColor
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("FOLLOW US", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onNavigateToAbout,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("ABOUT PAGE", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }

                            Button(
                                onClick = onNavigateToDebug,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = Color.LightGray
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("DEBUG MODE", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    // Change PIN Dialog
    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = {
                Text(
                    text = "SET APP LOCK 4-DIGIT PIN",
                    fontWeight = FontWeight.Bold,
                    color = selectedRgbTheme.primaryColor,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 15.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter a 4-digit numeric PIN code to protect access to Game Center Pro:",
                        fontSize = 12.sp,
                        color = Color.LightGray
                    )

                    OutlinedTextField(
                        value = pinInputValue,
                        onValueChange = { if (it.length <= 4 && it.all { char -> char.isDigit() }) pinInputValue = it },
                        label = { Text("4-Digit PIN") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = selectedRgbTheme.primaryColor,
                            unfocusedBorderColor = DarkSurfaceBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pinInputValue.length == 4) {
                            viewModel.toggleAppLock(true, pinInputValue)
                            showPinDialog = false
                        } else {
                            viewModel.showToast("PIN must be 4 digits!")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = selectedRgbTheme.primaryColor, contentColor = Color.Black)
                ) {
                    Text("Save PIN", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            },
            containerColor = DarkSurface
        )
    }

    // Backup Export / Import Dialog
    if (showBackupDialog) {
        AlertDialog(
            onDismissRequest = { showBackupDialog = false },
            title = {
                Text(
                    text = if (isEncryptedBackupEnabled) "AES ENCRYPTED BACKUP" else "BACKUP SETTING OFFLINE",
                    fontWeight = FontWeight.Bold,
                    color = selectedRgbTheme.primaryColor,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isEncryptedBackupEnabled) "Encrypted JSON backup format using AES Passphrase protection." else "Data backup format: noname07_backup.json.",
                        fontSize = 12.sp,
                        color = Color.LightGray
                    )

                    if (isEncryptedBackupEnabled) {
                        OutlinedTextField(
                            value = backupPassphrase,
                            onValueChange = { backupPassphrase = it },
                            label = { Text("AES Passphrase / Key") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = selectedRgbTheme.primaryColor,
                                unfocusedBorderColor = DarkSurfaceBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    OutlinedTextField(
                        value = if (importJsonInput.isNotBlank()) importJsonInput else exportedJsonText,
                        onValueChange = { importJsonInput = it },
                        label = { Text("Backup JSON Data") },
                        maxLines = 8,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = selectedRgbTheme.primaryColor,
                            unfocusedBorderColor = DarkSurfaceBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (importJsonInput.isNotBlank()) {
                        Button(
                            onClick = {
                                scope.launch {
                                    if (isEncryptedBackupEnabled) {
                                        viewModel.importEncryptedBackupWithPassphrase(importJsonInput, backupPassphrase)
                                    } else {
                                        viewModel.importOfflineBackup(importJsonInput)
                                    }
                                    showBackupDialog = false
                                    importJsonInput = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = selectedRgbTheme.primaryColor, contentColor = Color.Black)
                        ) {
                            Text("Apply Import", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = {
                                scope.launch {
                                    if (isEncryptedBackupEnabled) {
                                        exportedJsonText = viewModel.exportEncryptedBackupWithPassphrase(backupPassphrase)
                                    } else {
                                        exportedJsonText = viewModel.exportOfflineBackup()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = selectedRgbTheme.primaryColor, contentColor = Color.Black)
                        ) {
                            Text("Generate JSON", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showBackupDialog = false }) {
                    Text("Close", color = Color.Gray)
                }
            },
            containerColor = DarkSurface
        )
    }
}

@Composable
fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontSize = 14.sp
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = Color.Gray,
                uncheckedTrackColor = Color.White.copy(alpha = 0.1f)
            )
        )
    }
}
