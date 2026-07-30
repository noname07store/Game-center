package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.LaunchingGameState
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun LaunchingOverlay(
    state: LaunchingGameState,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = state.isLaunching,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(300))
    ) {
        val gameColor = if (state.game != null) {
            parseColorHex(state.game.bannerColorHex, MaterialTheme.colorScheme.primary)
        } else MaterialTheme.colorScheme.primary

        // Terminal Typing States
        val typedLines = remember { mutableStateListOf<String>() }
        var currentTypingLine by remember { mutableStateOf("") }
        var progress by remember { mutableFloatStateOf(0f) }
        var isCompleted by remember { mutableStateOf(false) }

        // Glitch state
        var glitchOffsetX by remember { mutableFloatStateOf(0f) }
        var glitchOffsetY by remember { mutableFloatStateOf(0f) }
        var glitchColorShift by remember { mutableStateOf(false) }

        // Trigger glitch jitter animation loop
        val infiniteTransition = rememberInfiniteTransition(label = "Glitch")
        val glitchFlicker by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(120, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "Flicker"
        )

        // Typing Coroutine Logic
        LaunchedEffect(state.isLaunching, state.game?.id) {
            if (state.isLaunching) {
                typedLines.clear()
                currentTypingLine = ""
                progress = 0f
                isCompleted = false

                val sequence = listOf(
                    "> SYSTEM CHECKING...",
                    "> RAM CHECK OK",
                    "> BATTERY CHECK OK",
                    "> GAMING MODE READY"
                )

                for (i in sequence.indices) {
                    val fullLine = sequence[i]
                    currentTypingLine = ""

                    // Type character by character
                    for (charIndex in fullLine.indices) {
                        currentTypingLine += fullLine[charIndex]

                        // Random subtle glitch offset during typing
                        if (Random.nextInt(10) > 7) {
                            glitchOffsetX = Random.nextFloat() * 6f - 3f
                            glitchOffsetY = Random.nextFloat() * 4f - 2f
                            glitchColorShift = true
                        } else {
                            glitchOffsetX = 0f
                            glitchOffsetY = 0f
                            glitchColorShift = false
                        }

                        delay(20L) // Typing speed
                    }

                    // Add completed line to list
                    typedLines.add(currentTypingLine)
                    currentTypingLine = ""

                    // Update progress
                    progress = (i + 1) / sequence.size.toFloat()

                    delay(200L) // Pause between lines
                }

                // Final glitch burst effect
                glitchOffsetX = 8f
                glitchOffsetY = -4f
                glitchColorShift = true
                delay(100L)
                glitchOffsetX = -6f
                glitchOffsetY = 3f
                delay(100L)
                glitchOffsetX = 0f
                glitchOffsetY = 0f
                glitchColorShift = false

                isCompleted = true
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF070B12).copy(alpha = 0.96f))
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            // Main Terminal Window
            val shape = RoundedCornerShape(16.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(Color(0xFF0D131E))
                    .border(1.5.dp, if (glitchColorShift) Color(0xFFFF0055) else gameColor, shape)
                    .shadow(20.dp, spotColor = gameColor)
                    .padding(18.dp)
            ) {
                Column {
                    // Terminal Header Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Terminal,
                                contentDescription = null,
                                tint = gameColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "TERMINAL BOOT ENGINE v2.6",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = FontFamily.Monospace,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }

                        // Window Control Dots
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFFF5F56)))
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFFFBD2E)))
                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF27C93F)))
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(gameColor.copy(alpha = 0.3f))
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Target Game Header with App Icon & Glitch Title
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        state.game?.let { game ->
                            AppIconImage(
                                packageName = game.packageName,
                                accentColor = gameColor,
                                iconSize = 48.dp
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                        }

                        Column {
                            GlitchText(
                                text = state.game?.title?.uppercase() ?: "LAUNCHING GAME",
                                color = Color.White,
                                offsetX = glitchOffsetX,
                                offsetY = glitchOffsetY,
                                isGlitched = glitchColorShift
                            )

                            Text(
                                text = "PKG: ${state.game?.packageName ?: "com.game.space"}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontFamily = FontFamily.Monospace,
                                color = Color.Gray,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Terminal Console Screen Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF05080E))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                            .padding(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Typed lines
                            typedLines.forEach { line ->
                                TerminalLineRow(line = line)
                            }

                            // Currently typing line with blinking cursor
                            if (currentTypingLine.isNotEmpty() || !isCompleted) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = currentTypingLine,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontFamily = FontFamily.Monospace,
                                        color = if (currentTypingLine.contains("READY")) Color(0xFF00FF66) else gameColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )

                                    // Blinking cursor
                                    if ((glitchFlicker * 10).toInt() % 2 == 0) {
                                        Text(
                                            text = " █",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontFamily = FontFamily.Monospace,
                                            color = gameColor,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Terminal Progress Bar & Percent Indicator
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "BOOT SEQUENCE STATUS",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = FontFamily.Monospace,
                                color = Color.Gray,
                                fontSize = 10.sp
                            )

                            Text(
                                text = "${(progress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = FontFamily.Monospace,
                                color = gameColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (isCompleted) Color(0xFF00FF66) else gameColor,
                            trackColor = Color.White.copy(alpha = 0.1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TerminalLineRow(line: String) {
    val isOkLine = line.contains("OK") || line.contains("READY")
    val lineColor = when {
        line.contains("READY") -> Color(0xFF00FF66)
        line.contains("OK") -> Color(0xFF00F0FF)
        else -> Color.White
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = line,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = FontFamily.Monospace,
            color = lineColor,
            fontWeight = if (isOkLine) FontWeight.Bold else FontWeight.Normal,
            fontSize = 13.sp
        )
    }
}

@Composable
fun GlitchText(
    text: String,
    color: Color,
    offsetX: Float,
    offsetY: Float,
    isGlitched: Boolean
) {
    Box {
        if (isGlitched) {
            // Red Shadow Glitch Layer
            Text(
                text = text,
                style = MaterialTheme.typography.titleLarge,
                fontFamily = FontFamily.Monospace,
                color = Color(0xFFFF0055).copy(alpha = 0.7f),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.offset(x = (offsetX + 2).dp, y = (offsetY - 1).dp)
            )

            // Cyan Shadow Glitch Layer
            Text(
                text = text,
                style = MaterialTheme.typography.titleLarge,
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF00F0FF).copy(alpha = 0.7f),
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.offset(x = (offsetX - 2).dp, y = (offsetY + 1).dp)
            )
        }

        // Main Base Text
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge,
            fontFamily = FontFamily.Monospace,
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
    }
}
