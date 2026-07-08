package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Water
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.WindPower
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
import com.example.ui.theme.DarkNavy
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ScriptureQuoteStyle
import com.example.ui.theme.SleepBg
import com.example.ui.theme.SoftBlue
import com.example.ui.theme.WarmGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepScreen(
    onStoryClick: (String, String) -> Unit,
    isPremium: Boolean,
    onTriggerPaywall: (String) -> Unit,
    gratitudeInput: String,
    onGratitudeInputChange: (String) -> Unit,
    isGeneratingReflection: Boolean,
    reflectionResult: com.example.data.SleepReflectionResult?,
    onGenerateReflectionClick: () -> Unit,
    onClearReflectionClick: () -> Unit,
    activeSound: String?,
    onActiveSoundChange: (String?) -> Unit
) {
    val sleepStories = listOf(
        SleepStory("1", "The Wind and the Waves", "Mark 4:39 — 'Peace, be still...'", "12 Min"),
        SleepStory("2", "Dwelling in Safety", "Psalm 4:8 — 'In peace I will lie down...'", "18 Min"),
        SleepStory("3", "He Restores My Soul", "Psalm 23:2 — 'He makes me lie down in green pastures...'", "24 Min"),
        SleepStory("4", "The Guardian of Israel", "Psalm 121:4 — 'He who watches over Israel will neither slumber nor sleep...'", "15 Min")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        SleepBg,
                        DarkNavy,
                        DeepNavy
                    )
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .testTag("sleep_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Screen Title
        Text(
            text = "Sleep in Christ",
            style = MaterialTheme.typography.displayLarge.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 28.sp
            ),
            textAlign = TextAlign.Center
        )

        Text(
            text = "Enter a peaceful rest guided by His promises.",
            style = MaterialTheme.typography.bodyLarge.copy(
                color = SoftBlue
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
        )

        // Moonlight Still Waters Hero Graphic
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = DarkNavy.copy(alpha = 0.5f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
                .border(1.dp, SoftBlue.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Moonlight Vector-Style Icon
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    WarmGold.copy(alpha = 0.25f),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.NightsStay,
                        contentDescription = "Moonlight",
                        tint = WarmGold,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Peace, Be Still",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 18.sp
                    ),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "\"In peace I will lie down and sleep, for you alone, Lord, make me dwell in safety.\" — Psalm 4:8",
                    style = ScriptureQuoteStyle.copy(
                        color = SoftBlue,
                        fontSize = 14.sp,
                        lineHeight = 22.sp
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        // Nightly Sleep Reflection Card
        Text(
            text = "EVENING SLEEP REFLECTION",
            style = MaterialTheme.typography.labelLarge.copy(
                color = WarmGold,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.05f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 28.dp)
                .border(1.dp, SoftBlue.copy(alpha = 0.15f), RoundedCornerShape(24.dp))
                .testTag("sleep_reflection_card")
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (reflectionResult == null) {
                    Text(
                        text = "What are you grateful to God for tonight?",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    TextField(
                        value = gratitudeInput,
                        onValueChange = onGratitudeInputChange,
                        placeholder = { Text("e.g. A peaceful walk, family laugher, His constant grace...", color = SoftBlue.copy(alpha = 0.5f)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .testTag("gratitude_input"),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White.copy(alpha = 0.08f),
                            unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = WarmGold,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isGeneratingReflection) {
                        CircularProgressIndicator(color = WarmGold, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Weaving a peaceful reflection...",
                            style = MaterialTheme.typography.bodySmall.copy(color = SoftBlue)
                        )
                    } else {
                        Button(
                            onClick = {
                                if (!isPremium) {
                                    onTriggerPaywall("SLEEP_CH_LOCKED")
                                } else {
                                    onGenerateReflectionClick()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WarmGold,
                                contentColor = DeepNavy
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth().testTag("generate_sleep_reflection")
                        ) {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "AI", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate AI Sleep Reflection", fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Reflecting",
                                tint = WarmGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Your Sleep Reflection",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        IconButton(onClick = onClearReflectionClick, modifier = Modifier.testTag("clear_sleep_reflection")) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset", tint = SoftBlue)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = reflectionResult.reflection,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.White.copy(alpha = 0.85f),
                            lineHeight = 22.sp
                        ),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(16.dp))
                            .border(1.dp, SoftBlue.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Column {
                            Text(
                                text = "BEDTIME PRAYER OF SURRENDER",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = WarmGold,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            Text(
                                text = reflectionResult.prayer,
                                style = ScriptureQuoteStyle.copy(
                                    color = SoftBlue,
                                    fontSize = 13.sp,
                                    lineHeight = 20.sp
                                )
                            )
                        }
                    }
                }
            }
        }

        // Ambient Sounds Soundboard Row
        Text(
            text = "AMBIENT SOUNDSCAPES",
            style = MaterialTheme.typography.labelLarge.copy(
                color = WarmGold,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )

        // Sound Chip Board Row (Wrap-like scroll)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SoundChip(
                label = "Rain",
                icon = Icons.Outlined.Water,
                isActive = activeSound == "Rain",
                onClick = {
                    if (!isPremium) {
                        onTriggerPaywall("SLEEP_CH_LOCKED")
                    } else {
                        onActiveSoundChange(if (activeSound == "Rain") null else "Rain")
                    }
                }
            )
            SoundChip(
                label = "Ocean",
                icon = Icons.Outlined.Waves,
                isActive = activeSound == "Ocean",
                onClick = {
                    if (!isPremium) {
                        onTriggerPaywall("SLEEP_CH_LOCKED")
                    } else {
                        onActiveSoundChange(if (activeSound == "Ocean") null else "Ocean")
                    }
                }
            )
            SoundChip(
                label = "Breeze",
                icon = Icons.Outlined.Air,
                isActive = activeSound == "Breeze",
                onClick = {
                    if (!isPremium) {
                        onTriggerPaywall("SLEEP_CH_LOCKED")
                    } else {
                        onActiveSoundChange(if (activeSound == "Breeze") null else "Breeze")
                    }
                }
            )
        }

        // Bedtime Reflections List Header
        Text(
            text = "BEDTIME REFLECTIONS",
            style = MaterialTheme.typography.labelLarge.copy(
                color = SoftBlue,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )

        // Stories cards
        sleepStories.forEach { story ->
            SleepStoryCard(
                story = story,
                onClick = {
                    if (!isPremium) {
                        onTriggerPaywall("SLEEP_CH_LOCKED")
                    } else {
                        onStoryClick(story.title, story.scripture)
                    }
                }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        Spacer(modifier = Modifier.height(48.dp))
    }
}

data class SleepStory(
    val id: String,
    val title: String,
    val scripture: String,
    val duration: String
)

@Composable
fun SoundChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .background(
                color = if (isActive) WarmGold else Color.White.copy(alpha = 0.08f),
                shape = RoundedCornerShape(50.dp)
            )
            .clickable { onClick() }
            .border(
                width = 1.dp,
                color = if (isActive) WarmGold else SoftBlue.copy(alpha = 0.2f),
                shape = RoundedCornerShape(50.dp)
            )
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isActive) DarkNavy else Color.White,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = if (isActive) DarkNavy else Color.White,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            )
            if (isActive) {
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Playing",
                    tint = DarkNavy,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun SleepStoryCard(
    story: SleepStory,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.06f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(1.dp, SoftBlue.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(SoftBlue.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Listen",
                    tint = WarmGold,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = story.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = story.scripture,
                    style = ScriptureQuoteStyle.copy(
                        color = SoftBlue,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                )
            }

            Text(
                text = story.duration,
                color = WarmGold,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 11.sp
                ),
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}
