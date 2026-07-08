package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.ui.theme.CreamBg
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ScriptureQuoteStyle
import com.example.ui.theme.SoftBlue
import com.example.ui.theme.WarmGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    userName: String,
    streakCount: Int,
    dailyVerse: String,
    devotionalTitle: String,
    isGeneratingDailyDevotional: Boolean,
    onGenerateDailyDevotionalClick: () -> Unit,
    onReadClick: () -> Unit,
    onListenClick: () -> Unit,
    onPauseTimerClick: () -> Unit,
    onAiGeneratorClick: () -> Unit,
    onSleepClick: () -> Unit,
    onJournalClick: () -> Unit,
    onPrayerCompanionClick: () -> Unit,
    isDarkTheme: Boolean,
    onToggleThemeClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    Image(
                        painter = painterResource(id = R.drawable.ic_logo),
                        contentDescription = "SelahMorn Logo",
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .size(36.dp)
                    )
                },
                title = {
                    Text(
                        text = "SelahMorn",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                            color = DeepNavy
                        )
                    )
                },
                actions = {
                    // Light/Dark theme toggle button
                    IconButton(
                        onClick = onToggleThemeClick,
                        modifier = Modifier.padding(end = 4.dp).testTag("theme_toggle")
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.WbSunny else Icons.Default.NightsStay,
                            contentDescription = "Toggle Theme",
                            tint = WarmGold
                        )
                    }

                    // Streak Badge Indicator (with fire icon!)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .background(
                                color = WarmGold.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("streak_badge")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = "Streak",
                            tint = WarmGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$streakCount Days",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = DeepNavy
                            )
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CreamBg
                )
            )
        },
        containerColor = CreamBg,
        modifier = Modifier.testTag("dashboard_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Greeting Section
            Text(
                text = "Welcome Back,",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = DeepNavy.copy(alpha = 0.6f)
                )
            )
            Text(
                text = "$userName",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy,
                    fontSize = 28.sp,
                    lineHeight = 34.sp
                ),
                modifier = Modifier.padding(bottom = 20.dp)
            )

            // Daily Scripture Card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = "Daily Verse",
                            tint = WarmGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "TODAY'S VERSE REFLECTION",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = DeepNavy.copy(alpha = 0.6f),
                                letterSpacing = 1.sp
                            )
                        )
                    }

                    if (isGeneratingDailyDevotional) {
                        Column(
                            modifier = Modifier.padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = WarmGold, modifier = Modifier.size(32.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Tuning scriptures...",
                                style = MaterialTheme.typography.bodyMedium.copy(color = DeepNavy.copy(alpha = 0.6f))
                            )
                        }
                    } else {
                        Text(
                            text = dailyVerse,
                            style = ScriptureQuoteStyle.copy(
                                fontSize = 18.sp,
                                lineHeight = 26.sp,
                                color = DeepNavy
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = onGenerateDailyDevotionalClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SoftBlue.copy(alpha = 0.15f),
                                contentColor = DeepNavy
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("regenerate_daily_verse")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = "Refresh",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Generate Daily Scripture Devo with AI", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Featured Daily Devotional Card (Glassmorphic look)
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = DeepNavy
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .testTag("daily_devotional_card")
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    DeepNavy,
                                    DeepNavy.copy(alpha = 0.85f)
                                )
                            )
                        )
                        .padding(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = WarmGold.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "TODAY'S DEVOTIONAL",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = WarmGold,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = devotionalTitle,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        ),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Text(
                        text = "Take a moment to step away from the noise and sink into His gentle quiet waters.",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = Color.White.copy(alpha = 0.8f)
                        ),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(bottom = 20.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onReadClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WarmGold,
                                contentColor = DeepNavy
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = "Read",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Read", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = onListenClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.15f),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = "Listen",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Listen", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Sacred Steps shortcut grid section
            Text(
                text = "SACRED STEPS",
                style = MaterialTheme.typography.labelLarge.copy(
                    color = DeepNavy.copy(alpha = 0.5f),
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Prayer Pause Timer
                DashboardShortcutCard(
                    title = "Prayer Pause",
                    subtitle = "1, 3, 5, or 10 min",
                    icon = Icons.Outlined.Timer,
                    iconBg = WarmGold.copy(alpha = 0.12f),
                    iconColor = WarmGold,
                    modifier = Modifier.weight(1f),
                    onClick = onPauseTimerClick
                )

                // 2. AI Devotional Generator
                DashboardShortcutCard(
                    title = "AI Devotional",
                    subtitle = "Custom scripture generator",
                    icon = Icons.Outlined.AutoAwesome,
                    iconBg = SoftBlue.copy(alpha = 0.15f),
                    iconColor = DeepNavy,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_generator_shortcut"),
                    onClick = onAiGeneratorClick
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 3. Sleep in Christ
                DashboardShortcutCard(
                    title = "Sleep Sanctuary",
                    subtitle = "Scripture reflections",
                    icon = Icons.Outlined.NightsStay,
                    iconBg = DeepNavy.copy(alpha = 0.08f),
                    iconColor = DeepNavy,
                    modifier = Modifier.weight(1f),
                    onClick = onSleepClick
                )

                // 4. Prayer Journal
                DashboardShortcutCard(
                    title = "Prayer Journal",
                    subtitle = "Write your reflections",
                    icon = Icons.Outlined.MenuBook,
                    iconBg = SoftBlue.copy(alpha = 0.15f),
                    iconColor = DeepNavy,
                    modifier = Modifier.weight(1f),
                    onClick = onJournalClick
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 5. AI Prayer Companion
                DashboardShortcutCard(
                    title = "AI Prayer Companion",
                    subtitle = "Supported prayer partner",
                    icon = Icons.Outlined.SupportAgent,
                    iconBg = WarmGold.copy(alpha = 0.15f),
                    iconColor = DeepNavy,
                    modifier = Modifier.weight(1f).testTag("prayer_companion_shortcut"),
                    onClick = onPrayerCompanionClick
                )
            }
        }
    }
}

@Composable
fun DashboardShortcutCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBg: Color,
    iconColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(iconBg, CircleShape)
                    .clip(CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy
                )
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 12.sp,
                    color = DeepNavy.copy(alpha = 0.6f)
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
