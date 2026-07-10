package com.example.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CreamBg
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ScriptureQuoteStyle
import com.example.ui.theme.SoftBlue
import com.example.ui.theme.WarmGold
import com.example.ui.SelahVoiceInfo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioPlayerScreen(
    trackTitle: String,
    trackSubtitle: String,
    isPlaying: Boolean,
    progressSeconds: Int,
    durationSeconds: Int,
    durationLabel: String,
    devotionalContent: String,
    devotionalScripture: String,
    availableVoices: List<SelahVoiceInfo>,
    selectedVoiceName: String?,
    onVoiceSelected: (String) -> Unit,
    onBackClick: () -> Unit,
    onTogglePlayback: () -> Unit,
    onSeekForward: () -> Unit,
    onSeekBackward: () -> Unit,
    onNextTrack: () -> Unit,
    onPreviousTrack: () -> Unit
) {
    var showReadAlong by remember { mutableStateOf(false) }
    var showVoiceDialog by remember { mutableStateOf(false) }

    val progressMin = progressSeconds / 60
    val progressSec = progressSeconds % 60
    val formattedProgress = String.format("%02d:%02d", progressMin, progressSec)

    // Glassmorphic Night-to-Morning Background Brush
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        DeepNavy,
                        DeepNavy.copy(alpha = 0.9f),
                        SoftBlue.copy(alpha = 0.4f),
                        CreamBg
                    )
                )
            )
            .testTag("audio_player_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Dismiss",
                        tint = Color.White
                    )
                }

                Text(
                    text = "NOW PLAYING",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = WarmGold,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold
                    )
                )

                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Featured Album Art Concept (Still Waters Mirror Circle)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(240.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(2.dp, Color.White.copy(alpha = 0.2f), CircleShape)
            ) {
                // Outer glow
                Box(
                    modifier = Modifier
                        .size(210.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    SoftBlue.copy(alpha = 0.3f),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        )
                )

                // Beautiful Stylized Icon Ornament representing still waters
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FilterDrama,
                        contentDescription = null,
                        tint = WarmGold,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "❖",
                        color = WarmGold,
                        fontSize = 20.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Song Info / Metadata
            Text(
                text = trackTitle,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 26.sp
                ),
                textAlign = TextAlign.Center
            )

            Text(
                text = trackSubtitle,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = Color.White.copy(alpha = 0.7f)
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )

            // Voice Selector Trigger Button
            val currentVoiceDisplay = selectedVoiceName?.let { getCleanVoiceName(it) } ?: "Default Voice"
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .padding(bottom = 24.dp)
                    .clickable { showVoiceDialog = true }
                    .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .testTag("audio_voice_select_button")
            ) {
                Icon(
                    imageVector = Icons.Default.RecordVoiceOver,
                    contentDescription = null,
                    tint = WarmGold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Voice: $currentVoiceDisplay",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.size(16.dp)
                )
            }

            // Progress Slider
            Column(modifier = Modifier.fillMaxWidth()) {
                Slider(
                    value = progressSeconds.toFloat(),
                    onValueChange = {},
                    valueRange = 0f..durationSeconds.toFloat(),
                    colors = SliderDefaults.colors(
                        activeTrackColor = WarmGold,
                        inactiveTrackColor = Color.White.copy(alpha = 0.2f),
                        thumbColor = WarmGold
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formattedProgress,
                        color = Color.White.copy(alpha = 0.6f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = durationLabel,
                        color = Color.White.copy(alpha = 0.6f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Controls Panel
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Skip backward 15s
                IconButton(onClick = onSeekBackward) {
                    Icon(
                        imageVector = Icons.Default.Replay10,
                        contentDescription = "Back 10s",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Previous track
                IconButton(onClick = onPreviousTrack) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Prev",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.width(20.dp))

                // Play / Pause Circle (Oversized centered golden)
                FloatingActionButton(
                    onClick = onTogglePlayback,
                    shape = CircleShape,
                    containerColor = WarmGold,
                    contentColor = DeepNavy,
                    modifier = Modifier
                        .size(72.dp)
                        .testTag("audio_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.width(20.dp))

                // Next track
                IconButton(onClick = onNextTrack) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Skip forward 15s
                IconButton(onClick = onSeekForward) {
                    Icon(
                        imageVector = Icons.Default.Forward10,
                        contentDescription = "Forward 10s",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Expandable Read Along Button
            Button(
                onClick = { showReadAlong = !showReadAlong },
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White.copy(alpha = 0.1f),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = if (showReadAlong) Icons.Default.ExpandLess else Icons.Default.MenuBook,
                    contentDescription = "Read Along"
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = if (showReadAlong) "HIDE SCRIPTURE TEXT" else "READ ALONG AS YOU LISTEN")
            }

            // Expanding scripture/content panel
            AnimatedVisibility(
                visible = showReadAlong,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.95f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = devotionalScripture,
                            style = ScriptureQuoteStyle.copy(
                                color = DeepNavy,
                                fontSize = 16.sp,
                                lineHeight = 24.sp
                            ),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        Divider(color = DeepNavy.copy(alpha = 0.1f))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = devotionalContent,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = DeepNavy,
                                fontSize = 15.sp,
                                lineHeight = 24.sp
                            )
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(48.dp))
        }
    }

    if (showVoiceDialog) {
        AlertDialog(
            onDismissRequest = { showVoiceDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.RecordVoiceOver,
                        contentDescription = null,
                        tint = DeepNavy,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Select Narration Voice",
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy,
                        fontSize = 18.sp
                    )
                }
            },
            text = {
                if (availableVoices.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Loading available system voices...",
                            color = DeepNavy.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    androidx.compose.foundation.lazy.LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(availableVoices.size) { index ->
                            val voice = availableVoices[index]
                            val isSelected = voice.name == selectedVoiceName
                            val cleanName = getCleanVoiceName(voice.name)
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) SoftBlue.copy(alpha = 0.15f) else Color.Transparent
                                    )
                                    .border(
                                        1.dp,
                                        if (isSelected) WarmGold else SoftBlue.copy(alpha = 0.1f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        onVoiceSelected(voice.name)
                                        showVoiceDialog = false
                                    }
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = cleanName,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = DeepNavy,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "${voice.language} ${if (voice.country.isNotEmpty()) "- ${voice.country}" else ""}",
                                        color = DeepNavy.copy(alpha = 0.5f),
                                        fontSize = 11.sp
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = WarmGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showVoiceDialog = false }) {
                    Text("Close", color = DeepNavy)
                }
            },
            containerColor = Color.White
        )
    }
}

fun getCleanVoiceName(name: String): String {
    val lower = name.lowercase()
    val gender = when {
        lower.contains("female") || lower.contains("fem") -> "Female"
        lower.contains("male") || lower.contains("masc") -> "Male"
        else -> "Narrator"
    }
    
    val number = name.substringAfter("male_").substringAfter("female_").substringBefore("-").trim()
    val suffix = if (number.isNotEmpty() && number.all { it.isDigit() }) " $number" else ""
    
    val lang = when {
        lower.contains("en-us") -> "US"
        lower.contains("en-gb") -> "UK"
        lower.contains("en-in") -> "IN"
        lower.contains("en-au") -> "AU"
        else -> ""
    }
    
    val langBrackets = if (lang.isNotEmpty()) " ($lang)" else ""
    return "$gender$suffix$langBrackets"
}
