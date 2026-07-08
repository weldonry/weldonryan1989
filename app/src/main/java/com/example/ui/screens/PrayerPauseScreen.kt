package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CreamBg
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.SoftBlue
import com.example.ui.theme.WarmGold

@Composable
fun PrayerPauseScreen(
    durationMinutes: Int,
    secondsRemaining: Long,
    isRunning: Boolean,
    isCompleted: Boolean,
    breathingPhase: String,
    onDurationSelect: (Int) -> Unit,
    onStartTimer: () -> Unit,
    onPauseTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onReadDevotionalClick: () -> Unit,
    onWriteReflectionClick: () -> Unit,
    isPremium: Boolean,
    onTriggerPaywall: (String) -> Unit
) {
    var timerActiveMode by remember { mutableStateOf(false) }
    var freePauseCompletedThisSession by remember { mutableStateOf(false) }

    // List of calming, procedural gradients
    val calmingGradients = listOf(
        // Midnight Peace
        listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364)),
        // Sunset Calm
        listOf(Color(0xFFFE8C00), Color(0xFFF83600)),
        // Quiet Waters
        listOf(Color(0xFF00C9FF), Color(0xFF92FE9D)),
        // Morning Grace
        listOf(Color(0xFFFFF9E6), Color(0xFFD4ECFC), Color(0xFF90CAF9))
    )
    var selectedGradientIndex by remember { mutableStateOf(0) }

    val isLightGradient = selectedGradientIndex == 3
    val activeTextColor = if (isLightGradient) DeepNavy else Color.White

    // Synchronize timerActiveMode if the timer starts
    LaunchedEffect(isRunning, isCompleted) {
        if (isRunning || isCompleted) {
            timerActiveMode = true
        }
        if (isCompleted && durationMinutes == 1) {
            freePauseCompletedThisSession = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (timerActiveMode) {
                    Brush.verticalGradient(colors = calmingGradients[selectedGradientIndex])
                } else {
                    Brush.verticalGradient(colors = listOf(CreamBg, CreamBg))
                }
            )
            .testTag("prayer_pause_screen")
    ) {
        if (!timerActiveMode) {
            // --- DURATION SELECTOR MODE ---
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = "SPIRITUAL SANCTUARY",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = WarmGold,
                        letterSpacing = 2.sp
                    ),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Take a Moment to Pause",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy,
                        fontSize = 28.sp
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
                )

                Text(
                    text = "Select a duration that resonates with your current state of spirit. Every second spent in reflection is a step toward peace.",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = DeepNavy.copy(alpha = 0.7f)
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 28.dp)
                )

                // 1 Minute Card
                PauseOptionCard(
                    title = "The Breath",
                    durationLabel = "1 MINUTE",
                    quote = "\"Be still, and know...\"",
                    icon = Icons.Outlined.Air,
                    isSelected = durationMinutes == 1,
                    isLocked = !isPremium && freePauseCompletedThisSession,
                    onClick = {
                        if (!isPremium && freePauseCompletedThisSession) {
                            onTriggerPaywall("PRAYER_PAUSE_LIMIT")
                        } else {
                            onDurationSelect(1)
                            timerActiveMode = true
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 3 Minute Card
                PauseOptionCard(
                    title = "The Word",
                    durationLabel = "3 MINUTES",
                    quote = "\"Your word is a lamp...\"",
                    icon = Icons.Outlined.MenuBook,
                    isSelected = durationMinutes == 3,
                    isLocked = !isPremium,
                    onClick = {
                        if (!isPremium) {
                            onTriggerPaywall("PRAYER_PAUSE_LIMIT")
                        } else {
                            onDurationSelect(3)
                            timerActiveMode = true
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 5 Minute Card
                PauseOptionCard(
                    title = "The Prayer",
                    durationLabel = "5 MINUTES",
                    quote = "\"Ask and it will be given...\"",
                    icon = Icons.Outlined.Spa,
                    isSelected = durationMinutes == 5,
                    isLocked = !isPremium,
                    onClick = {
                        if (!isPremium) {
                            onTriggerPaywall("PRAYER_PAUSE_LIMIT")
                        } else {
                            onDurationSelect(5)
                            timerActiveMode = true
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 10 Minute Card
                PauseOptionCard(
                    title = "The Presence",
                    durationLabel = "10 MINUTES",
                    quote = "\"In Him we move and have...\"",
                    icon = Icons.Outlined.AllInclusive,
                    isSelected = durationMinutes == 10,
                    isLocked = !isPremium,
                    onClick = {
                        if (!isPremium) {
                            onTriggerPaywall("PRAYER_PAUSE_LIMIT")
                        } else {
                            onDurationSelect(10)
                            timerActiveMode = true
                        }
                    }
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Recommendation Footer Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = WarmGold.copy(alpha = 0.08f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(DeepNavy, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lightbulb,
                                contentDescription = "Recommendation",
                                tint = WarmGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(
                                text = "Unsure where to start?",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepNavy
                                )
                            )
                            Text(
                                text = "We recommend The Word (3 min) based on your morning's daily verse reflection.",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 13.sp,
                                    color = DeepNavy.copy(alpha = 0.7f)
                                )
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(48.dp))
            }
        } else {
            // --- ACTIVE BREATHING & TIMER OVERLAY MODE ---
            val minutesLeft = secondsRemaining / 60
            val secondsLeft = secondsRemaining % 60
            val formattedTime = String.format("%02d:%02d", minutesLeft, secondsLeft)

            // Dynamic scale animation for the breathing circle
            val infiniteTransition = rememberInfiniteTransition(label = "breathing")
            val breathingScale by if (isRunning) {
                infiniteTransition.animateFloat(
                    initialValue = 1f,
                    targetValue = if (breathingPhase == "Inhale") 1.25f else 1.02f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 4000, easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "scale"
                )
            } else {
                remember { mutableStateOf(1.1f) }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Header with back button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            onPauseTimer()
                            timerActiveMode = false
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Exit Pause",
                            tint = activeTextColor
                        )
                    }

                    Text(
                        text = when (durationMinutes) {
                            1 -> "The Breath"
                            3 -> "The Word"
                            5 -> "The Prayer"
                            else -> "The Presence"
                        } + " Pause",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = activeTextColor
                        )
                    )

                    // Palette selection button to cycle gradients
                    IconButton(
                        onClick = {
                            selectedGradientIndex = (selectedGradientIndex + 1) % calmingGradients.size
                        },
                        modifier = Modifier.testTag("toggle_scene_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = "Toggle Calming Scene",
                            tint = activeTextColor
                        )
                    }
                }

                if (!isCompleted) {
                    // Breathing Core UI
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.weight(1f)
                    ) {
                        // Breathing Circle Graphic
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(240.dp)
                                .scale(breathingScale)
                                .border(2.dp, WarmGold.copy(alpha = 0.5f), CircleShape)
                                .padding(16.dp)
                                .background(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            SoftBlue.copy(alpha = 0.3f),
                                            Color.Transparent
                                        )
                                    ),
                                    shape = CircleShape
                                )
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(160.dp)
                                    .background(if (isLightGradient) DeepNavy else Color.White.copy(alpha = 0.15f), CircleShape)
                                    .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = if (isRunning) breathingPhase.uppercase() else "READY",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = WarmGold,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 2.sp
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = formattedTime,
                                        style = MaterialTheme.typography.displayLarge.copy(
                                            color = Color.White,
                                            fontSize = 32.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.testTag("countdown_timer")
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        // Prompt Text
                        Text(
                            text = if (isRunning) {
                                when (breathingPhase) {
                                    "Inhale" -> "Inhale His love and peaceful grace."
                                    "Hold" -> "Rest silently in His secure presence."
                                    else -> "Exhale your fears, release your tensions."
                                }
                            } else {
                                "Tap Play to begin your quiet moment with Christ."
                            },
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = activeTextColor,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }

                    // Active Controls Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 32.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onResetTimer,
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color.White.copy(alpha = 0.15f), CircleShape)
                                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset Timer",
                                tint = activeTextColor
                            )
                        }

                        Spacer(modifier = Modifier.width(24.dp))

                        FloatingActionButton(
                            onClick = {
                                if (isRunning) onPauseTimer() else onStartTimer()
                            },
                            shape = CircleShape,
                            containerColor = WarmGold,
                            contentColor = DeepNavy,
                            modifier = Modifier
                                .size(72.dp)
                                .testTag("timer_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (isRunning) "Pause" else "Start",
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(24.dp))

                        IconButton(
                            onClick = {
                                onPauseTimer()
                                timerActiveMode = false
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color.White.copy(alpha = 0.15f), CircleShape)
                                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = "Stop Timer",
                                tint = activeTextColor
                            )
                        }
                    }
                } else {
                    // --- TIMER COMPLETED SCREEN ---
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(88.dp)
                                .background(WarmGold.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Completed",
                                tint = WarmGold,
                                modifier = Modifier.size(48.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = "Peace Be With You",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = activeTextColor,
                                fontSize = 24.sp
                            )
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "You have completed your $durationMinutes minute quiet pause. Your streak is now active!",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = activeTextColor.copy(alpha = 0.8f)
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // Action options to continue the flow
                        Button(
                            onClick = onReadDevotionalClick,
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isLightGradient) DeepNavy else Color.White,
                                contentColor = if (isLightGradient) Color.White else DeepNavy
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("READ TODAY'S DEVOTIONAL", fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = onWriteReflectionClick,
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = activeTextColor
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .border(1.dp, activeTextColor.copy(alpha = 0.5f), RoundedCornerShape(50.dp))
                        ) {
                            Text("WRITE JOURNAL REFLECTION", fontWeight = FontWeight.Bold)
                        }
                    }

                    Button(
                        onClick = { timerActiveMode = false },
                        shape = RoundedCornerShape(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = activeTextColor.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.padding(bottom = 24.dp)
                    ) {
                        Text("Return to Selector")
                    }
                }
            }
        }
    }
}

@Composable
fun PauseOptionCard(
    title: String,
    durationLabel: String,
    quote: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    isLocked: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) DeepNavy else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) WarmGold else Color.Transparent,
                shape = RoundedCornerShape(24.dp)
            )
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = if (isSelected) WarmGold.copy(alpha = 0.2f) else SoftBlue.copy(alpha = 0.15f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isSelected) WarmGold else DeepNavy,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(20.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = durationLabel,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = if (isSelected) WarmGold else DeepNavy.copy(alpha = 0.5f),
                        letterSpacing = 1.sp
                    )
                )

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else DeepNavy
                    )
                )

                Text(
                    text = quote,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = if (isSelected) Color.White.copy(alpha = 0.7f) else DeepNavy.copy(alpha = 0.6f),
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                )
            }

            Icon(
                imageVector = if (isLocked) Icons.Default.Lock else Icons.Default.ChevronRight,
                contentDescription = if (isLocked) "Locked" else "Select",
                tint = if (isLocked) WarmGold else if (isSelected) WarmGold else DeepNavy.copy(alpha = 0.3f)
            )
        }
    }
}
