package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerCompanionScreen(
    onBackClick: () -> Unit,
    prayerRequest: String,
    onPrayerRequestChange: (String) -> Unit,
    isGenerating: Boolean,
    prayerResult: com.example.data.PrayerCompanionResponse?,
    onGeneratePrayerClick: () -> Unit,
    onClearPrayerClick: () -> Unit,
    isPremium: Boolean,
    onTriggerPaywall: (String) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBackClick, modifier = Modifier.testTag("prayer_companion_back")) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = DeepNavy)
                    }
                },
                title = {
                    Text(
                        text = "AI Prayer Companion",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = DeepNavy,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Serif
                        )
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CreamBg
                )
            )
        },
        containerColor = CreamBg,
        modifier = Modifier.testTag("prayer_companion_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            if (prayerResult == null) {
                // Intro Header
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(WarmGold.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Prayer Companion",
                        tint = WarmGold,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "A Space for Prayer & Grace",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy
                    ),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Share the concerns, hopes, or praises on your heart today. Receive a comforting, biblically-grounded, supportive response and a custom-written prayer.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = DeepNavy.copy(alpha = 0.65f),
                        lineHeight = 22.sp
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
                )

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "What is on your heart today?",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DeepNavy
                            ),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        TextField(
                            value = prayerRequest,
                            onValueChange = onPrayerRequestChange,
                            placeholder = { Text("e.g. My friend going through surgery, strength in my career, peace during anxious moments...", color = DeepNavy.copy(alpha = 0.4f)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .testTag("prayer_request_input"),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = CreamBg,
                                unfocusedContainerColor = CreamBg,
                                focusedTextColor = DeepNavy,
                                unfocusedTextColor = DeepNavy,
                                cursorColor = WarmGold,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        if (isGenerating) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = WarmGold)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "Writing a supportive prayer...",
                                    style = MaterialTheme.typography.bodySmall.copy(color = DeepNavy.copy(alpha = 0.6f))
                                )
                            }
                        } else {
                            Button(
                                onClick = {
                                    if (!isPremium) {
                                        onTriggerPaywall("PRAYER_COMPANION")
                                    } else {
                                        onGeneratePrayerClick()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DeepNavy,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth().testTag("generate_prayer_button")
                            ) {
                                Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "AI", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Pray Together", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                // Results Screen
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                        .testTag("prayer_companion_result")
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Prayer Partner",
                                    tint = WarmGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Prayer Partner Encouragement",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = DeepNavy
                                    )
                                )
                            }

                            IconButton(onClick = onClearPrayerClick, modifier = Modifier.testTag("clear_prayer_button")) {
                                Icon(imageVector = Icons.Default.Refresh, contentDescription = "Pray Again", tint = DeepNavy.copy(alpha = 0.6f))
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Encouraging Response text
                        Text(
                            text = prayerResult.response,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = DeepNavy.copy(alpha = 0.85f),
                                lineHeight = 24.sp
                            )
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Comforting Scripture Card
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = WarmGold.copy(alpha = 0.1f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "COMFORTING SCRIPTURE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = WarmGold,
                                        letterSpacing = 1.sp
                                    ),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                                Text(
                                    text = prayerResult.scripture,
                                    style = ScriptureQuoteStyle.copy(
                                        fontSize = 14.sp,
                                        lineHeight = 22.sp,
                                        color = DeepNavy
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Written Prayer of Faith
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = DeepNavy),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(
                                    text = "A WRITTEN PRAYER FOR YOU",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = WarmGold,
                                        letterSpacing = 1.sp
                                    ),
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                Text(
                                    text = prayerResult.customPrayer,
                                    style = ScriptureQuoteStyle.copy(
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        lineHeight = 24.sp
                                    )
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onClearPrayerClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepNavy.copy(alpha = 0.1f),
                        contentColor = DeepNavy
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp)
                ) {
                    Text("Share Another Prayer Need", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
