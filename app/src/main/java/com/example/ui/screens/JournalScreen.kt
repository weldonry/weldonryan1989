package com.example.ui.screens

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Save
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
import com.example.data.JournalEntry
import com.example.ui.theme.CreamBg
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ScriptureQuoteStyle
import com.example.ui.theme.SoftBlue
import com.example.ui.theme.WarmGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JournalScreen(
    journalText: String,
    selectedFeeling: String,
    savedEntries: List<JournalEntry>,
    onTextChange: (String) -> Unit,
    onFeelingChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onDeleteClick: (Int) -> Unit
) {
    val feelings = listOf("Peaceful", "Seeking Strength", "Joyful", "Anxious", "Restless")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBg)
            .testTag("journal_screen")
    ) {
        // We use a LazyColumn so that both the input area and the list scroll cleanly together!
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 32.dp, top = 16.dp)
        ) {
            item {
                Text(
                    text = "My Journal",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy,
                        fontSize = 28.sp
                    ),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = "A sacred space for your private reflections.",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = DeepNavy.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }

            // Reflection Editor Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "\"What is the Lord speaking to your heart today?\"",
                            style = ScriptureQuoteStyle.copy(
                                color = DeepNavy,
                                fontSize = 18.sp,
                                lineHeight = 26.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            textAlign = TextAlign.Start,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Mood selector subtitle
                        Text(
                            text = "HOW ARE YOU FEELING?",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = DeepNavy.copy(alpha = 0.5f),
                                fontSize = 11.sp,
                                letterSpacing = 1.sp
                            ),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        // Scrollable feelings chips row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            feelings.forEach { feeling ->
                                val isSelected = feeling == selectedFeeling
                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = if (isSelected) DeepNavy else SoftBlue.copy(alpha = 0.15f),
                                            shape = RoundedCornerShape(50.dp)
                                        )
                                        .clickable { onFeelingChange(feeling) }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = feeling,
                                        color = if (isSelected) Color.White else DeepNavy,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    )
                                }
                            }
                        }

                        // Input field
                        OutlinedTextField(
                            value = journalText,
                            onValueChange = onTextChange,
                            placeholder = {
                                Text(
                                    text = "Begin writing your prayer or reflection here...",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = DeepNavy.copy(alpha = 0.4f)
                                    )
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = WarmGold,
                                unfocusedBorderColor = SoftBlue.copy(alpha = 0.3f),
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .testTag("journal_input_field"),
                            shape = RoundedCornerShape(16.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Save Entry Button
                        Button(
                            onClick = onSaveClick,
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DeepNavy,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_journal_button"),
                            enabled = journalText.isNotBlank()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = "Save",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("SAVE ENTRY")
                        }
                    }
                }
            }

            // Previous Reflections Header
            item {
                Text(
                    text = "Previous Reflections",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy,
                        fontSize = 20.sp
                    ),
                    modifier = Modifier.padding(top = 12.dp)
                )
            }

            // Empty state illustration
            if (savedEntries.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = "No Entries",
                                tint = SoftBlue,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Your journal is empty",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = DeepNavy
                                )
                            )
                            Text(
                                text = "Use this space to pen your prayers, daily learnings, or answers to devotional questions.",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = DeepNavy.copy(alpha = 0.6f)
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            } else {
                // List of saved Reflections
                items(savedEntries) { entry ->
                    JournalReflectionCard(
                        entry = entry,
                        onDelete = { onDeleteClick(entry.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun JournalReflectionCard(
    entry: JournalEntry,
    onDelete: () -> Unit
) {
    val dateString = DateFormat.format("MMMM dd, yyyy · hh:mm a", entry.timestamp).toString()

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Date & Feeling Badge
                Column {
                    Text(
                        text = dateString.uppercase(),
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = DeepNavy.copy(alpha = 0.5f),
                            fontSize = 11.sp,
                            letterSpacing = 0.5.sp
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Box(
                        modifier = Modifier
                            .background(
                                color = WarmGold.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "FEELING: ${entry.feeling.uppercase()}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = WarmGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                // Delete Button
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete entry",
                        tint = Color.Red.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = entry.text,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = DeepNavy,
                    fontSize = 15.sp,
                    lineHeight = 22.sp
                )
            )
        }
    }
}
