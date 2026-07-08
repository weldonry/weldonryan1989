package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GeneratedDevotional
import com.example.ui.theme.CreamBg
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ScriptureQuoteStyle
import com.example.ui.theme.SoftBlue
import com.example.ui.theme.WarmGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiDevotionalScreen(
    mood: String,
    topic: String,
    length: String,
    tone: String,
    isGenerating: Boolean,
    error: String?,
    result: GeneratedDevotional?,
    onMoodChange: (String) -> Unit,
    onTopicChange: (String) -> Unit,
    onLengthChange: (String) -> Unit,
    onToneChange: (String) -> Unit,
    onGenerate: () -> Unit,
    onSaveToLibrary: (String, String, String, String, String) -> Unit,
    onWriteReflection: () -> Unit,
    onClearResult: () -> Unit
) {
    val moods = listOf("Restless", "Weary", "Peaceful", "Anxious", "Grateful")
    val topics = listOf("Inner Peace", "God's Grace", "Trust & Faith", "Divine Purpose", "Rest & Sleep")
    val lengths = listOf("Short", "Medium", "Deep")
    val tones = listOf("Gentle", "Reverent", "Encouraging")

    var isBookmarked by remember { mutableStateOf(false) }

    // Reset bookmark state when a new result is generated
    LaunchedEffect(result) {
        isBookmarked = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBg)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .testTag("ai_devotional_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (result == null) {
            // --- GENERATION FORM MODE ---
            Spacer(modifier = Modifier.height(12.dp))

            Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = "AI",
                tint = WarmGold,
                modifier = Modifier.size(48.dp)
            )

            Text(
                text = "AI Devotional Sanctuary",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy,
                    fontSize = 28.sp
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )

            Text(
                text = "Co-create a personalized moment of spiritual encouragement tailored to your exact heart-state.",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = DeepNavy.copy(alpha = 0.6f)
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 28.dp)
            )

            if (isGenerating) {
                // --- PULSING THEMED LOADING STATE ---
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp)
                ) {
                    CircularProgressIndicator(
                        color = WarmGold,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Tuning into stillness...",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = DeepNavy
                        )
                    )
                    Text(
                        text = "Searching His living Word for your heart...",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = DeepNavy.copy(alpha = 0.6f)
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            } else {
                // --- CUSTOM FORMS GRID ---
                
                // Form Section 1: Mood
                FormSectionTitle(text = "HOW IS YOUR HEART TODAY?")
                FlowChipGrid(
                    items = moods,
                    selectedItem = mood,
                    onSelected = onMoodChange
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Form Section 2: Topic
                FormSectionTitle(text = "CHOOSE A SPIRITUAL TOPIC")
                FlowChipGrid(
                    items = topics,
                    selectedItem = topic,
                    onSelected = onTopicChange
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Form Section 3: Length & Tone side-by-side
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        FormSectionTitle(text = "REFLECTION DEPTH")
                        FlowChipGrid(
                            items = lengths,
                            selectedItem = length,
                            onSelected = onLengthChange
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1.5f)) {
                        FormSectionTitle(text = "DEVOTIONAL TONE")
                        FlowChipGrid(
                            items = tones,
                            selectedItem = tone,
                            onSelected = onToneChange
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                if (error != null) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

                // Generate Button
                Button(
                    onClick = onGenerate,
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepNavy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("generate_devotional_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Generate",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "GENERATE DEVOTIONAL",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = WarmGold.copy(alpha = 0.05f)),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "❖ SANCTUARY DISCLAIMERS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = WarmGold,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Text(
                            text = "• Scripture-inspired devotional encouragement, not prophecy, diagnosis, therapy, or a claim that God has directly spoken through this app.\n\n• SelahMorn provides Christian devotional encouragement and reflection. It is not medical, mental health, emergency, financial, legal, or professional counseling advice. If you are in crisis or danger, contact emergency services or a qualified professional.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = DeepNavy.copy(alpha = 0.6f),
                                fontSize = 10.sp,
                                lineHeight = 14.sp
                            )
                        )
                    }
                }
            }
        } else {
            // --- GENERATED RESULT DISPLAY MODE ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClearResult) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Form",
                        tint = DeepNavy
                    )
                }

                Text(
                    text = "AI Sanctuary Devotional",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                        color = DeepNavy
                    )
                )

                IconButton(
                    onClick = {
                        isBookmarked = !isBookmarked
                        onSaveToLibrary(result.title, result.scripture, result.content, result.prayer, result.question)
                    }
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark",
                        tint = if (isBookmarked) WarmGold else DeepNavy
                    )
                }
            }

            // Clean Editorial Presentation
            Text(
                text = result.title,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy,
                    fontSize = 24.sp,
                    lineHeight = 32.sp
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Ornamental Divider
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(1.dp)
                        .background(WarmGold)
                )
                Text(
                    text = " ❖ ",
                    color = WarmGold,
                    fontSize = 12.sp
                )
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(1.dp)
                        .background(WarmGold)
                )
            }

            // Scripture Quote
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(72.dp)
                        .background(WarmGold)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = result.scripture,
                    style = ScriptureQuoteStyle.copy(
                        color = DeepNavy,
                        fontSize = 15.sp,
                        lineHeight = 24.sp
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Content text
            Text(
                text = result.content,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = DeepNavy,
                    fontSize = 15.sp,
                    lineHeight = 25.sp
                ),
                textAlign = TextAlign.Start,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Prayer Card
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
                    Text(
                        text = "CLOSING PRAYER",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = WarmGold,
                            letterSpacing = 2.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Text(
                        text = result.prayer,
                        style = ScriptureQuoteStyle.copy(
                            fontSize = 15.sp,
                            lineHeight = 24.sp,
                            color = DeepNavy
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Reflective Question Card with actions
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = WarmGold.copy(alpha = 0.08f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "JOURNAL REFLECTION",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = DeepNavy.copy(alpha = 0.5f),
                            letterSpacing = 1.sp
                        ),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Text(
                        text = result.question,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = DeepNavy
                        ),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = {
                                isBookmarked = true
                                onSaveToLibrary(result.title, result.scripture, result.content, result.prayer, result.question)
                            },
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isBookmarked) SoftBlue else DeepNavy,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Default.Check else Icons.Default.Bookmark,
                                contentDescription = "Save",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isBookmarked) "SAVED!" else "SAVE DEVOTIONAL", fontSize = 11.sp)
                        }

                        OutlinedButton(
                            onClick = onWriteReflection,
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = DeepNavy
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Write",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("JOURNAL IT", fontSize = 11.sp)
                        }
                    }
                }
            }

            Button(
                onClick = onClearResult,
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = DeepNavy.copy(alpha = 0.6f)
                )
            ) {
                Text("Generate Another Devotional")
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp))
    }
}

@Composable
fun FormSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(
            color = DeepNavy.copy(alpha = 0.5f),
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            fontSize = 11.sp
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp, top = 8.dp),
        textAlign = TextAlign.Start
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowChipGrid(
    items: List<String>,
    selectedItem: String,
    onSelected: (String) -> Unit
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { item ->
            val isSelected = item.lowercase() == selectedItem.lowercase()
            Box(
                modifier = Modifier
                    .background(
                        color = if (isSelected) DeepNavy else Color.White,
                        shape = RoundedCornerShape(50.dp)
                    )
                    .clickable { onSelected(item) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
                    .animateContentSize()
            ) {
                Text(
                    text = item,
                    color = if (isSelected) Color.White else DeepNavy,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 13.sp
                    )
                )
            }
        }
    }
}
