package com.example.ui.screens.profile

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.GameProfileEntity
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceBorder
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.NeonCyanPrimary
import com.example.ui.viewmodel.GameSpaceViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameProfileScreen(
    viewModel: GameSpaceViewModel,
    onNavigateBack: () -> Unit
) {
    val profiles by viewModel.gameProfiles.collectAsState()
    val games by viewModel.games.collectAsState()
    val selectedRgbTheme by viewModel.selectedRgbTheme.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showEditDialog by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<GameProfileEntity?>(null) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var exportedJsonText by remember { mutableStateOf("") }
    var importJsonInput by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "GAME PROFILE SYSTEM",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = selectedRgbTheme.primaryColor,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Per-Game Settings & Offline JSON Backup",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            scope.launch {
                                exportedJsonText = viewModel.exportOfflineBackup()
                                showBackupDialog = true
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Save,
                            contentDescription = "Backup JSON",
                            tint = selectedRgbTheme.primaryColor
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkBackground
                )
            )
        },
        containerColor = DarkBackground
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(DarkBackground)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Action Banner
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, selectedRgbTheme.primaryColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(
                            containerColor = selectedRgbTheme.cardBackground
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Gamepad,
                                        contentDescription = null,
                                        tint = selectedRgbTheme.primaryColor,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Game Profiles (${profiles.size})",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Customize individual gaming experience per game",
                                            fontSize = 12.sp,
                                            color = Color.LightGray
                                        )
                                    }
                                }

                                Button(
                                    onClick = {
                                        editingProfile = GameProfileEntity(
                                            packageName = "com.new.game",
                                            gameTitle = "New Custom Game",
                                            gamingModeEnabled = true,
                                            overlayEnabled = true,
                                            timerEnabled = true,
                                            notificationBlockEnabled = true,
                                            overlayTheme = selectedRgbTheme.name,
                                            overlaySize = "Medium"
                                        )
                                        showEditDialog = true
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = selectedRgbTheme.primaryColor,
                                        contentColor = Color.Black
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("New", fontWeight = FontWeight.Bold)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Offline Backup & Import Quick Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                        containerColor = DarkSurfaceElevated,
                                        contentColor = selectedRgbTheme.primaryColor
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, selectedRgbTheme.primaryColor.copy(alpha = 0.4f))
                                ) {
                                    Icon(imageVector = Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Export JSON", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        showBackupDialog = true
                                    },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DarkSurfaceElevated,
                                        contentColor = NeonCyanPrimary
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, NeonCyanPrimary.copy(alpha = 0.4f))
                                ) {
                                    Icon(imageVector = Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Import JSON", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Profiles List
                items(profiles) { profile ->
                    GameProfileCard(
                        profile = profile,
                        primaryColor = selectedRgbTheme.primaryColor,
                        onToggleGamingMode = { enabled ->
                            viewModel.saveGameProfile(profile.copy(gamingModeEnabled = enabled))
                        },
                        onToggleOverlay = { enabled ->
                            viewModel.saveGameProfile(profile.copy(overlayEnabled = enabled))
                        },
                        onToggleTimer = { enabled ->
                            viewModel.saveGameProfile(profile.copy(timerEnabled = enabled))
                        },
                        onToggleNotif = { enabled ->
                            viewModel.saveGameProfile(profile.copy(notificationBlockEnabled = enabled))
                        },
                        onEdit = {
                            editingProfile = profile
                            showEditDialog = true
                        },
                        onDelete = {
                            viewModel.deleteGameProfile(profile.packageName)
                        }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }

    // Edit Profile Modal Dialog
    if (showEditDialog && editingProfile != null) {
        var title by remember { mutableStateOf(editingProfile!!.gameTitle) }
        var pkgName by remember { mutableStateOf(editingProfile!!.packageName) }
        var gamingMode by remember { mutableStateOf(editingProfile!!.gamingModeEnabled) }
        var overlay by remember { mutableStateOf(editingProfile!!.overlayEnabled) }
        var timer by remember { mutableStateOf(editingProfile!!.timerEnabled) }
        var notifBlock by remember { mutableStateOf(editingProfile!!.notificationBlockEnabled) }
        var themeName by remember { mutableStateOf(editingProfile!!.overlayTheme) }
        var overlaySize by remember { mutableStateOf(editingProfile!!.overlaySize) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = {
                Text(
                    text = "Edit Game Profile",
                    fontWeight = FontWeight.Bold,
                    color = selectedRgbTheme.primaryColor
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Nama Game") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = selectedRgbTheme.primaryColor,
                            unfocusedBorderColor = DarkSurfaceBorder
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = pkgName,
                        onValueChange = { pkgName = it },
                        label = { Text("Package Name") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = selectedRgbTheme.primaryColor,
                            unfocusedBorderColor = DarkSurfaceBorder
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Gaming Mode:", fontSize = 14.sp, color = Color.White)
                        Switch(
                            checked = gamingMode,
                            onCheckedChange = { gamingMode = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = selectedRgbTheme.primaryColor)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Overlay Panel:", fontSize = 14.sp, color = Color.White)
                        Switch(
                            checked = overlay,
                            onCheckedChange = { overlay = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = selectedRgbTheme.primaryColor)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Game Timer:", fontSize = 14.sp, color = Color.White)
                        Switch(
                            checked = timer,
                            onCheckedChange = { timer = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = selectedRgbTheme.primaryColor)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Notification Block:", fontSize = 14.sp, color = Color.White)
                        Switch(
                            checked = notifBlock,
                            onCheckedChange = { notifBlock = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = selectedRgbTheme.primaryColor)
                        )
                    }

                    Text("Tema Overlay:", fontSize = 13.sp, color = Color.LightGray)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Cyber Blue", "Neon Green", "Purple Gaming", "Red Warrior").forEach { t ->
                            val isSel = themeName.equals(t, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSel) selectedRgbTheme.primaryColor else DarkSurfaceElevated)
                                    .clickable { themeName = t }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = t.split(" ")[0],
                                    fontSize = 11.sp,
                                    color = if (isSel) Color.Black else Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Text("Ukuran Overlay:", fontSize = 13.sp, color = Color.LightGray)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Small", "Medium", "Large").forEach { s ->
                            val isSel = overlaySize.equals(s, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSel) selectedRgbTheme.primaryColor else DarkSurfaceElevated)
                                    .clickable { overlaySize = s }
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = s,
                                    fontSize = 11.sp,
                                    color = if (isSel) Color.Black else Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank() && pkgName.isNotBlank()) {
                            viewModel.saveGameProfile(
                                GameProfileEntity(
                                    packageName = pkgName.trim(),
                                    gameTitle = title.trim(),
                                    gamingModeEnabled = gamingMode,
                                    overlayEnabled = overlay,
                                    timerEnabled = timer,
                                    notificationBlockEnabled = notifBlock,
                                    overlayTheme = themeName,
                                    overlaySize = overlaySize
                                )
                            )
                            showEditDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = selectedRgbTheme.primaryColor, contentColor = Color.Black)
                ) {
                    Text("Save Profile", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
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
                    text = "BACKUP SETTING OFFLINE",
                    fontWeight = FontWeight.Bold,
                    color = selectedRgbTheme.primaryColor,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "File output saved locally as 'noname07_backup.json'. Copy or paste JSON content below to export or import settings:",
                        fontSize = 12.sp,
                        color = Color.LightGray
                    )

                    OutlinedTextField(
                        value = if (importJsonInput.isNotBlank()) importJsonInput else exportedJsonText,
                        onValueChange = { importJsonInput = it },
                        label = { Text("Backup JSON Data") },
                        maxLines = 10,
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
                                viewModel.importOfflineBackup(importJsonInput)
                                showBackupDialog = false
                                importJsonInput = ""
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = selectedRgbTheme.primaryColor, contentColor = Color.Black)
                        ) {
                            Text("Apply Import", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = {
                                Toast.makeText(context, "Export saved to noname07_backup.json", Toast.LENGTH_SHORT).show()
                                showBackupDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = selectedRgbTheme.primaryColor, contentColor = Color.Black)
                        ) {
                            Text("Done", fontWeight = FontWeight.Bold)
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
fun GameProfileCard(
    profile: GameProfileEntity,
    primaryColor: Color,
    onToggleGamingMode: (Boolean) -> Unit,
    onToggleOverlay: (Boolean) -> Unit,
    onToggleTimer: (Boolean) -> Unit,
    onToggleNotif: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, DarkSurfaceBorder, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.gameTitle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = profile.packageName,
                        fontSize = 11.sp,
                        color = Color.Gray,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = primaryColor, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Settings Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ProfileTogglePill(
                    icon = Icons.Default.Speed,
                    label = "Gaming Mode",
                    enabled = profile.gamingModeEnabled,
                    primaryColor = primaryColor,
                    onToggle = onToggleGamingMode
                )

                ProfileTogglePill(
                    icon = Icons.Default.Security,
                    label = "Overlay",
                    enabled = profile.overlayEnabled,
                    primaryColor = primaryColor,
                    onToggle = onToggleOverlay
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ProfileTogglePill(
                    icon = Icons.Default.Timer,
                    label = "Timer",
                    enabled = profile.timerEnabled,
                    primaryColor = primaryColor,
                    onToggle = onToggleTimer
                )

                ProfileTogglePill(
                    icon = Icons.Default.NotificationsOff,
                    label = "Notification",
                    enabled = profile.notificationBlockEnabled,
                    primaryColor = primaryColor,
                    onToggle = onToggleNotif
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurfaceElevated, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Palette, contentDescription = null, tint = primaryColor, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Theme: ${profile.overlayTheme}", fontSize = 11.sp, color = Color.LightGray)
                }

                Text("Size: ${profile.overlaySize}", fontSize = 11.sp, color = primaryColor, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ProfileTogglePill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean,
    primaryColor: Color,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (enabled) primaryColor.copy(alpha = 0.15f) else DarkSurfaceElevated)
            .border(1.dp, if (enabled) primaryColor.copy(alpha = 0.5f) else Color.Transparent, RoundedCornerShape(8.dp))
            .clickable { onToggle(!enabled) }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) primaryColor else Color.Gray,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "$label: ",
            fontSize = 11.sp,
            color = Color.LightGray
        )
        Text(
            text = if (enabled) "ON" else "BLOCK",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (enabled) primaryColor else Color.Gray
        )
    }
}
