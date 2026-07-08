package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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

@Composable
fun WelcomeScreen(
    dailyVerse: String,
    onEnterClick: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        DeepNavy,
                        SoftBlue.copy(alpha = 0.5f),
                        CreamBg
                    )
                )
            )
            .padding(24.dp)
            .testTag("welcome_screen"),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn() + slideInVertically(initialOffsetY = { 50 })
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxHeight()
            ) {
                Spacer(modifier = Modifier.height(48.dp))

                // App Brand Name & Logo Placeholder
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Official SelahMorn Vector Logo
                    Image(
                        painter = painterResource(id = R.drawable.ic_logo),
                        contentDescription = "SelahMorn Logo",
                        modifier = Modifier
                            .size(100.dp)
                            .padding(bottom = 12.dp)
                    )
                    Text(
                        text = "SelahMorn",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        ),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "DAILY",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = WarmGold,
                            letterSpacing = 4.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                }

                // Daily Verse Card (Scripture Sanctuary)
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.85f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "TODAY'S VERSE",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = DeepNavy,
                                letterSpacing = 2.sp
                            ),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        
                        Text(
                            text = dailyVerse,
                            style = ScriptureQuoteStyle.copy(
                                color = DeepNavy,
                                fontSize = 18.sp,
                                lineHeight = 28.sp
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                }

                // Call to Action Buttons
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = 48.dp)
                ) {
                    Button(
                        onClick = onEnterClick,
                        shape = RoundedCornerShape(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepNavy,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("enter_sanctuary_button"),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Text(
                            text = "ENTER THE SANCTUARY",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "A digital sanctuary of morning reflection.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = DeepNavy.copy(alpha = 0.7f)
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
