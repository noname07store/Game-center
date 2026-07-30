package com.example.ui.screens.achievement

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AchievementEntity
import com.example.ui.components.NeonCard
import com.example.ui.viewmodel.GameSpaceViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementScreen(
    viewModel: GameSpaceViewModel
) {
    val achievements by viewModel.achievements.collectAsStateWithLifecycle()

    var showAddModal by remember { mutableStateOf(false) }
    var achievementToEdit by remember { mutableStateOf<AchievementEntity?>(null) }
    var achievementToDelete by remember { mutableStateOf<AchievementEntity?>(null) }
    var achievementHistoryView by remember { mutableStateOf<AchievementEntity?>(null) }

    val totalWins = remember(achievements) { achievements.sumOf { it.winCount } }
    val totalLosses = remember(achievements) { achievements.sumOf { it.loseCount } }
    val overallMatches = totalWins + totalLosses
    val overallWinRatePct = remember(totalWins, totalLosses) {
        if (overallMatches > 0) (totalWins.toFloat() / overallMatches * 100f) else 0f
    }

    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F1522))
            .padding(16.dp)
    ) {
        // HEADER TITLE & ADD BUTTON
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🏆", fontSize = 22.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ACHIEVEMENT TRACKER",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFF00F0FF),
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                Text(
                    text = "Manual Game Stats, Ranks & Win Rates",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray,
                    fontSize = 11.sp
                )
            }

            Button(
                onClick = { showAddModal = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00F0FF),
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "ADD GAME", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // OVERALL SUMMARY NEON CARD
        NeonCard(
            neonColor = Color(0xFFFFB800),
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
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFFFFB800),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "CAREER OVERVIEW",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(0xFFFFB800),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Text(
                        text = "${achievements.size} Games Tracked",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.LightGray,
                        fontSize = 10.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CareerStatBox(
                        label = "TOTAL WINS",
                        value = "$totalWins W",
                        color = Color(0xFF00FF66)
                    )
                    CareerStatBox(
                        label = "TOTAL LOSSES",
                        value = "$totalLosses L",
                        color = Color(0xFFFF0055)
                    )
                    CareerStatBox(
                        label = "WIN RATE",
                        value = String.format("%.1f%%", overallWinRatePct),
                        color = Color(0xFF00F0FF)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ACHIEVEMENTS LIST
        if (achievements.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF131926))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "🏆", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No Game Stats Recorded Yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tap 'ADD GAME' above to record Rank, Wins, and Losses!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(achievements, key = { it.id }) { item ->
                    AchievementItemCard(
                        item = item,
                        dateFormat = dateFormat,
                        onEdit = { achievementToEdit = item },
                        onDelete = { achievementToDelete = item },
                        onViewHistory = { achievementHistoryView = item }
                    )
                }
            }
        }
    }

    // ADD NEW / EDIT ACHIEVEMENT MODAL DIALOG
    if (showAddModal || achievementToEdit != null) {
        val isEditing = achievementToEdit != null
        val currentItem = achievementToEdit

        var gameNameText by remember { mutableStateOf(currentItem?.gameName ?: "") }
        var rankText by remember { mutableStateOf(currentItem?.rank ?: "") }
        var levelVal by remember { mutableIntStateOf(currentItem?.level ?: 1) }
        var winCountVal by remember { mutableIntStateOf(currentItem?.winCount ?: 0) }
        var loseCountVal by remember { mutableIntStateOf(currentItem?.loseCount ?: 0) }
        var notesText by remember { mutableStateOf(currentItem?.notes ?: "") }

        val calculatedTotal = winCountVal + loseCountVal
        val calculatedWinRate = if (calculatedTotal > 0) (winCountVal.toFloat() / calculatedTotal * 100f) else 0f

        Dialog(onDismissRequest = {
            showAddModal = false
            achievementToEdit = null
        }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF161D2B),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, Color(0xFF00F0FF), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "🏆", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isEditing) "EDIT GAME STATS" else "ADD GAME ACHIEVEMENT",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF00F0FF),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        IconButton(onClick = {
                            showAddModal = false
                            achievementToEdit = null
                        }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = Color.LightGray
                            )
                        }
                    }

                    // Game Name Input
                    OutlinedTextField(
                        value = gameNameText,
                        onValueChange = { gameNameText = it },
                        label = { Text("Game Name (e.g. Mobile Legends)", color = Color.Gray, fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF00F0FF),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Rank Input
                        OutlinedTextField(
                            value = rankText,
                            onValueChange = { rankText = it },
                            label = { Text("Rank (e.g. Mythic)", color = Color.Gray, fontSize = 11.sp) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFFFFB800),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                            ),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )

                        // Level Input
                        OutlinedTextField(
                            value = levelVal.toString(),
                            onValueChange = { levelVal = it.toIntOrNull()?.coerceAtLeast(1) ?: 1 },
                            label = { Text("Level", color = Color.Gray, fontSize = 11.sp) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF00F0FF),
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                            ),
                            singleLine = true,
                            modifier = Modifier.width(90.dp)
                        )
                    }

                    // Wins & Losses Steppers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatStepperBox(
                            title = "WINS (W)",
                            value = winCountVal,
                            color = Color(0xFF00FF66),
                            onIncrement = { winCountVal++ },
                            onDecrement = { if (winCountVal > 0) winCountVal-- },
                            modifier = Modifier.weight(1f)
                        )

                        StatStepperBox(
                            title = "LOSSES (L)",
                            value = loseCountVal,
                            color = Color(0xFFFF0055),
                            onIncrement = { loseCountVal++ },
                            onDecrement = { if (loseCountVal > 0) loseCountVal-- },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Live Calculated Win Rate Badge
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0F1522))
                            .border(1.dp, Color(0xFF00F0FF).copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Win Rate: ${String.format("%.1f%%", calculatedWinRate)}  •  Total Matches: $calculatedTotal",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF00F0FF),
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp
                        )
                    }

                    // Strategy Notes Input
                    OutlinedTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        label = { Text("Notes / Strategy / Hero Mains", color = Color.Gray, fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF00F0FF),
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                        ),
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Action Buttons
                    Button(
                        onClick = {
                            if (gameNameText.isNotBlank()) {
                                if (isEditing && currentItem != null) {
                                    viewModel.updateAchievement(
                                        currentItem.copy(
                                            gameName = gameNameText.trim(),
                                            rank = rankText.ifBlank { "Unranked" }.trim(),
                                            level = levelVal,
                                            winCount = winCountVal,
                                            loseCount = loseCountVal,
                                            notes = notesText.trim()
                                        )
                                    )
                                } else {
                                    viewModel.addAchievement(
                                        gameName = gameNameText,
                                        rank = rankText,
                                        level = levelVal,
                                        winCount = winCountVal,
                                        loseCount = loseCountVal,
                                        notes = notesText
                                    )
                                }
                                showAddModal = false
                                achievementToEdit = null
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00F0FF),
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isEditing) "UPDATE GAME STATS" else "SAVE ACHIEVEMENT",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }

    // HISTORY TIMELINE MODAL
    achievementHistoryView?.let { item ->
        Dialog(onDismissRequest = { achievementHistoryView = null }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF161D2B),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, Color(0xFFFFB800), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = Color(0xFFFFB800),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${item.gameName.uppercase()} HISTORY",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFFFB800),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }

                        IconButton(onClick = { achievementHistoryView = null }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF0F1522))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "📅 Updated: ${dateFormat.format(Date(item.timestamp))}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.LightGray,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "🏅 Rank Milestone: ${item.rank} (Level ${item.level})",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                            Text(
                                text = "📊 Match Record: ${item.winCount} Wins / ${item.loseCount} Losses (${String.format("%.1f%%", item.winRatePercent)} WR)",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF00FF66),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp
                            )
                            if (item.notes.isNotBlank()) {
                                Text(
                                    text = "📝 Note: ${item.notes}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.LightGray,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { achievementHistoryView = null },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB800), contentColor = Color.Black),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("CLOSE LOG", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // DELETE CONFIRMATION DIALOG
    achievementToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { achievementToDelete = null },
            containerColor = Color(0xFF161D2B),
            title = {
                Text(text = "Delete ${item.gameName} Stats?", color = Color.White, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(text = "Are you sure you want to remove this achievement entry?", color = Color.LightGray, fontSize = 12.sp)
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteAchievement(item)
                        achievementToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF0055))
                ) {
                    Text("DELETE", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { achievementToDelete = null }) {
                    Text("CANCEL", color = Color.White)
                }
            }
        )
    }
}

@Composable
fun AchievementItemCard(
    item: AchievementEntity,
    dateFormat: SimpleDateFormat,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onViewHistory: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161D2B)),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF00F0FF).copy(alpha = 0.3f), RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Title & Rank Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "🎮", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = item.gameName,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Updated: ${dateFormat.format(Date(item.timestamp))}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            fontSize = 9.sp
                        )
                    }
                }

                // Rank Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFFB800).copy(alpha = 0.15f))
                        .border(1.dp, Color(0xFFFFB800), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFB800),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${item.rank} (Lvl ${item.level})",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFB800),
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Match Stats Grid & Win Rate
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column {
                        Text(text = "WINS", style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontSize = 9.sp)
                        Text(text = "${item.winCount}", style = MaterialTheme.typography.titleMedium, color = Color(0xFF00FF66), fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text(text = "LOSSES", style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontSize = 9.sp)
                        Text(text = "${item.loseCount}", style = MaterialTheme.typography.titleMedium, color = Color(0xFFFF0055), fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text(text = "TOTAL", style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontSize = 9.sp)
                        Text(text = "${item.totalMatches}", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                // Win Rate Large Pill
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "WIN RATE", style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontSize = 9.sp)
                    Text(
                        text = String.format("%.1f%%", item.winRatePercent),
                        style = MaterialTheme.typography.headlineSmall,
                        color = if (item.winRatePercent >= 60f) Color(0xFF00FF66) else Color(0xFF00F0FF),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }

            // Win Rate Visual Progress Bar
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Color.White.copy(alpha = 0.1f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth( (item.winRatePercent / 100f).coerceIn(0f, 1f) )
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (item.winRatePercent >= 60f) Color(0xFF00FF66) else Color(0xFF00F0FF))
                )
            }

            if (item.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "📝 ${item.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray,
                    fontSize = 10.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Card Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onViewHistory, modifier = Modifier.size(28.dp)) {
                    Icon(imageVector = Icons.Default.History, contentDescription = "History", tint = Color(0xFFFFB800), modifier = Modifier.size(16.dp))
                }

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(onClick = onEdit, modifier = Modifier.size(28.dp)) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = Color(0xFF00F0FF), modifier = Modifier.size(16.dp))
                }

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFF0055), modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun CareerStatBox(
    label: String,
    value: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontFamily = FontFamily.Monospace, color = color, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable
fun StatStepperBox(
    title: String,
    value: Int,
    color: Color,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF0F1522))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = title, style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontSize = 9.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(onClick = onDecrement, modifier = Modifier.size(22.dp)) {
                Icon(imageVector = Icons.Default.Remove, contentDescription = "Minus", tint = Color.White, modifier = Modifier.size(14.dp))
            }

            Text(text = "$value", style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold, fontSize = 16.sp)

            IconButton(onClick = onIncrement, modifier = Modifier.size(22.dp)) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Plus", tint = Color.White, modifier = Modifier.size(14.dp))
            }
        }
    }
}
