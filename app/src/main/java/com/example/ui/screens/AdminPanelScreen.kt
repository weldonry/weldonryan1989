package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CreamBg
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.SoftBlue
import com.example.ui.theme.WarmGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    onBackClick: () -> Unit,
    isPremium: Boolean,
    onTogglePremium: (Boolean) -> Unit,
    userStreak: Int,
    onSetStreak: (Int) -> Unit,
    dailyVerse: String,
    onSetVerse: (String, String) -> Unit,
    onSimulateTimerCompletion: () -> Unit,
    onClearAllData: () -> Unit,
    onSeedMockData: () -> Unit,
    onTriggerPaywall: (String) -> Unit
) {
    val scrollState = rememberScrollState()

    // Form inputs for Daily Verse override
    var tempVerseText by remember { mutableStateOf("") }
    var tempVerseRef by remember { mutableStateOf("") }
    
    // Parse current dailyVerse reference and text if possible to fill as default
    LaunchedEffect(dailyVerse) {
        if (tempVerseText.isEmpty()) {
            val parts = dailyVerse.split(" — ")
            if (parts.size >= 2) {
                tempVerseRef = parts[0].trim()
                tempVerseText = parts[1].trim().removeSurrounding("'")
            } else {
                tempVerseText = dailyVerse
                tempVerseRef = "Custom Scripture"
            }
        }
    }

    var showClearConfirmation by remember { mutableStateOf(false) }
    var snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Influencer & Admin Portal",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = DeepNavy,
                            fontSize = 20.sp
                        )
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("admin_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Go back",
                            tint = DeepNavy
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CreamBg)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = CreamBg
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(24.dp)
                .testTag("admin_panel_screen"),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            
            // Hero info section
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DeepNavy)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Welcome to the SelahMorn Partner Suite",
                        color = WarmGold,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "This admin and influencer dashboard provides immediate tools to customize content, test premium features, override state, and demonstrate the sanctuary app live with zero delay.",
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp)
                    )
                }
            }

            // Section 1: User State & Premium Override
            AdminSectionHeader(title = "USER STATE OVERRIDES", icon = Icons.Outlined.Person)
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Premium switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Premium Membership Status",
                                fontWeight = FontWeight.Bold,
                                color = DeepNavy,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Instantly unlock the entire app, dynamic ambient sound mixers, and high-frequency AI generation.",
                                color = DeepNavy.copy(alpha = 0.6f),
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                        Switch(
                            checked = isPremium,
                            onCheckedChange = { onTogglePremium(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = WarmGold,
                                uncheckedThumbColor = DeepNavy.copy(alpha = 0.4f),
                                uncheckedTrackColor = Color.White
                            ),
                            modifier = Modifier.testTag("admin_premium_switch")
                        )
                    }

                    Divider(modifier = Modifier.padding(vertical = 16.dp), color = DeepNavy.copy(alpha = 0.05f))

                    // Streak count control
                    Text(
                        text = "Adjust Activity Streak",
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Showcase different user streaks or test milestone achievement graphics.",
                        color = DeepNavy.copy(alpha = 0.6f),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { if (userStreak > 0) onSetStreak(userStreak - 1) },
                            colors = ButtonDefaults.buttonColors(containerColor = SoftBlue.copy(alpha = 0.2f)),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Text("-", color = DeepNavy, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .background(CreamBg, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$userStreak Days Active",
                                color = DeepNavy,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }

                        Button(
                            onClick = { onSetStreak(userStreak + 1) },
                            colors = ButtonDefaults.buttonColors(containerColor = SoftBlue.copy(alpha = 0.2f)),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Text("+", color = DeepNavy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                    }
                }
            }

            // Section 2: Editor Tools (Daily Verse override)
            AdminSectionHeader(title = "DAILY CONTENT EDITOR", icon = Icons.Outlined.EditNote)
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Customize Daily Scripture",
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Edit the scripture verse and coordinate of the day to evaluate home page aesthetics.",
                        color = DeepNavy.copy(alpha = 0.6f),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = tempVerseRef,
                        onValueChange = { tempVerseRef = it },
                        label = { Text("Scripture Reference") },
                        placeholder = { Text("e.g., Psalm 23:1") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = WarmGold,
                            unfocusedBorderColor = SoftBlue.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    )

                    OutlinedTextField(
                        value = tempVerseText,
                        onValueChange = { tempVerseText = it },
                        label = { Text("Scripture Text") },
                        placeholder = { Text("e.g., The Lord is my shepherd...") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = WarmGold,
                            unfocusedBorderColor = SoftBlue.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            if (tempVerseRef.isNotBlank() && tempVerseText.isNotBlank()) {
                                onSetVerse(tempVerseText, tempVerseRef)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Apply Scripture Coordinates", color = Color.White)
                    }
                }
            }

            // Section 3: Active Simulations
            AdminSectionHeader(title = "DEMO & TESTING SIMULATORS", icon = Icons.Outlined.Speed)
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    
                    // Instant timer complete
                    Text(
                        text = "Sanctuary Pause Simulator",
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Instantly complete the active breathing & prayer countdown to evaluate streak animations and state without waiting.",
                        color = DeepNavy.copy(alpha = 0.6f),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    
                    Button(
                        onClick = onSimulateTimerCompletion,
                        colors = ButtonDefaults.buttonColors(containerColor = WarmGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.FastForward, contentDescription = null, tint = DeepNavy)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Complete Prayer Pause Now", color = DeepNavy, fontWeight = FontWeight.Bold)
                    }

                    Divider(modifier = Modifier.padding(vertical = 16.dp), color = DeepNavy.copy(alpha = 0.05f))

                    // Paywall triggers
                    Text(
                        text = "Test Subscription Prompts",
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Manually trigger modal paywalls for different premium entry points.",
                        color = DeepNavy.copy(alpha = 0.6f),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onTriggerPaywall("AI_LIMIT") },
                            colors = ButtonDefaults.buttonColors(containerColor = SoftBlue.copy(alpha = 0.15f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("AI limit", color = DeepNavy, fontSize = 12.sp)
                        }
                        Button(
                            onClick = { onTriggerPaywall("SLEEP_CH_LOCKED") },
                            colors = ButtonDefaults.buttonColors(containerColor = SoftBlue.copy(alpha = 0.15f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Sleep Lock", color = DeepNavy, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Section 4: System Reset & Seeding
            AdminSectionHeader(title = "SYSTEM DATA CONTROLS", icon = Icons.Outlined.Layers)
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Seed & Reset Database",
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Quickly prep the database for live demonstration by seeding rich premium test content or clearing local records completely.",
                        color = DeepNavy.copy(alpha = 0.6f),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Button(
                        onClick = onSeedMockData,
                        colors = ButtonDefaults.buttonColors(containerColor = SoftBlue.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.AddHome, contentDescription = null, tint = DeepNavy)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Seed Premium Test Records", color = DeepNavy)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { showClearConfirmation = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE57373)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Wipe All Local App Records", color = Color.White)
                    }
                }
            }
        }
    }

    // Clear Confirmation Dialog
    if (showClearConfirmation) {
        AlertDialog(
            onDismissRequest = { showClearConfirmation = false },
            title = { Text("Confirm Hard System Reset", fontWeight = FontWeight.Bold, color = DeepNavy) },
            text = {
                Text(
                    "This will clear all saved devotionals, wipe the journal, and reset the user profile streak to the baseline state. This action is irreversible.",
                    color = DeepNavy.copy(alpha = 0.7f)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllData()
                        showClearConfirmation = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F))
                ) {
                    Text("Wipe Everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirmation = false }) {
                    Text("Cancel", color = DeepNavy)
                }
            },
            containerColor = Color.White
        )
    }
}

@Composable
fun AdminSectionHeader(
    title: String,
    icon: ImageVector
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = DeepNavy.copy(alpha = 0.5f),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge.copy(
                color = DeepNavy.copy(alpha = 0.5f),
                letterSpacing = 1.5.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}
