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
import com.example.ui.theme.SoftBlue
import com.example.ui.theme.WarmGold
import com.example.ui.SelahVoiceInfo

@Composable
fun ProfileScreen(
    userName: String,
    userStreak: Int,
    prayersSaved: Int,
    isPremium: Boolean,
    journalBackupEnabled: Boolean,
    availableVoices: List<SelahVoiceInfo>,
    selectedVoiceName: String?,
    onVoiceSelected: (String) -> Unit,
    onToggleBackup: (Boolean) -> Unit,
    onUserNameChange: (String) -> Unit,
    onSubscriptionClick: () -> Unit,
    onTriggerPaywall: (String) -> Unit,
    onAdminClick: () -> Unit
) {
    var showEditNameDialog by remember { mutableStateOf(false) }
    var tempNameInput by remember { mutableStateOf(userName) }
    var showDisclaimerDialog by remember { mutableStateOf(false) }
    var showVoiceDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBg)
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
            .testTag("profile_screen"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Avatar Image
        Box(
            modifier = Modifier
                .size(96.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            WarmGold.copy(alpha = 0.2f),
                            Color.Transparent
                        )
                    ),
                    shape = CircleShape
                )
                .border(2.dp, WarmGold, CircleShape)
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            // Elegant placeholder avatar with initial
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DeepNavy, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = userName.take(1).uppercase(),
                    color = Color.White,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Name & Edit Icon
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.clickable {
                tempNameInput = userName
                showEditNameDialog = true
            }
        ) {
            Text(
                text = userName,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy,
                    fontSize = 22.sp
                )
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Edit name",
                tint = WarmGold,
                modifier = Modifier.size(16.dp)
            )
        }

        // Subscription Badge
        Box(
            modifier = Modifier
                .padding(top = 8.dp)
                .background(
                    color = if (isPremium) WarmGold else SoftBlue.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isPremium) Icons.Default.Verified else Icons.Default.Info,
                    contentDescription = null,
                    tint = if (isPremium) DeepNavy else DeepNavy.copy(alpha = 0.6f),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isPremium) "PREMIUM SUBSCRIBER ❖" else "FREE TIER",
                    color = DeepNavy,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Stat Highlights Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StatCard(
                title = "Current Streak",
                value = "$userStreak Days",
                icon = Icons.Default.LocalFireDepartment,
                iconColor = WarmGold,
                modifier = Modifier.weight(1f)
            )

            StatCard(
                title = "Prayers Saved",
                value = "$prayersSaved",
                icon = Icons.Default.Bookmark,
                iconColor = DeepNavy,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Menu Items List
        Text(
            text = "PREFERENCES & SUPPORT",
            style = MaterialTheme.typography.labelLarge.copy(
                color = DeepNavy.copy(alpha = 0.5f),
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            textAlign = TextAlign.Start
        )

        ProfileMenuCard {
            // Subscription Upgrade option if free
            if (!isPremium) {
                ProfileMenuItem(
                    title = "Upgrade to Premium",
                    subtitle = "Unlock unlimited custom AI Devotionals",
                    icon = Icons.Outlined.WorkspacePremium,
                    iconColor = WarmGold,
                    onClick = onSubscriptionClick
                )
                Divider(color = DeepNavy.copy(alpha = 0.05f))
            } else {
                ProfileMenuItem(
                    title = "Manage Subscription",
                    subtitle = "Active via Google Play",
                    icon = Icons.Outlined.Verified,
                    iconColor = WarmGold,
                    onClick = onSubscriptionClick
                )
                Divider(color = DeepNavy.copy(alpha = 0.05f))
            }

            ProfileMenuItem(
                title = "Change Profile Name",
                subtitle = "Customize how the app greets you",
                icon = Icons.Outlined.Person,
                iconColor = DeepNavy,
                onClick = {
                    tempNameInput = userName
                    showEditNameDialog = true
                }
            )
            
            Divider(color = DeepNavy.copy(alpha = 0.05f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (!isPremium) {
                            onTriggerPaywall("BACKUP_LOCKED")
                        } else {
                            onToggleBackup(!journalBackupEnabled)
                        }
                    }
                    .padding(vertical = 14.dp, horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.CloudUpload,
                    contentDescription = null,
                    tint = DeepNavy,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Cloud Journal Backup",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepNavy
                        )
                    )
                    Text(
                        text = if (isPremium) "Your prayers are securely backed up" else "Lock your journal reflections in the cloud",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.sp,
                            color = DeepNavy.copy(alpha = 0.6f)
                        )
                    )
                }
                Switch(
                    checked = journalBackupEnabled,
                    onCheckedChange = { checked ->
                        if (!isPremium) {
                            onTriggerPaywall("BACKUP_LOCKED")
                        } else {
                            onToggleBackup(checked)
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = WarmGold,
                        uncheckedThumbColor = DeepNavy.copy(alpha = 0.4f),
                        uncheckedTrackColor = Color.White
                    )
                )
            }

            Divider(color = DeepNavy.copy(alpha = 0.05f))

            ProfileMenuItem(
                title = "AI Theological Disclaimer",
                subtitle = "Learn how we handle generated content",
                icon = Icons.Outlined.Shield,
                iconColor = DeepNavy,
                onClick = { showDisclaimerDialog = true }
            )

            Divider(color = DeepNavy.copy(alpha = 0.05f))

            ProfileMenuItem(
                title = "Narration Voice",
                subtitle = selectedVoiceName?.let { getCleanVoiceName(it) } ?: "Default Voice",
                icon = Icons.Outlined.RecordVoiceOver,
                iconColor = DeepNavy,
                onClick = { showVoiceDialog = true }
            )

            Divider(color = DeepNavy.copy(alpha = 0.05f))

            ProfileMenuItem(
                title = "Help & Sanctuary Support",
                subtitle = "Contact SelahMorn guides",
                icon = Icons.Outlined.SupportAgent,
                iconColor = DeepNavy,
                onClick = {}
            )

            Divider(color = DeepNavy.copy(alpha = 0.05f))

            ProfileMenuItem(
                title = "Influencer & Admin Portal",
                subtitle = "App testing controls, simulation tools, & configs",
                icon = Icons.Outlined.Settings,
                iconColor = WarmGold,
                onClick = onAdminClick,
                modifier = Modifier.testTag("admin_portal_menu_item")
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        // --- DIALOGS ---

        // Edit Profile Name Dialog
        if (showEditNameDialog) {
            AlertDialog(
                onDismissRequest = { showEditNameDialog = false },
                title = { Text("Edit Profile Name", fontWeight = FontWeight.Bold, color = DeepNavy) },
                text = {
                    Column {
                        Text(
                            "Enter the name you'd like the sanctuary to greet you with:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DeepNavy.copy(alpha = 0.7f),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        OutlinedTextField(
                            value = tempNameInput,
                            onValueChange = { tempNameInput = it },
                            placeholder = { Text("Your Name") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = WarmGold,
                                unfocusedBorderColor = SoftBlue.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (tempNameInput.isNotBlank()) {
                                onUserNameChange(tempNameInput)
                            }
                            showEditNameDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
                    ) {
                        Text("Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditNameDialog = false }) {
                        Text("Cancel", color = DeepNavy)
                    }
                },
                containerColor = Color.White
            )
        }

        // AI Theological Disclaimer Dialog (MANDATORY THEOLOGICAL DISCLAIMER)
        if (showDisclaimerDialog) {
            AlertDialog(
                onDismissRequest = { showDisclaimerDialog = false },
                title = { Text("Safety & Theological Disclaimer", fontWeight = FontWeight.Bold, color = DeepNavy) },
                text = {
                    Text(
                        text = "Important Note: SelahMorn provides AI-guided content powered by Gemini. This content is offered purely as scripture-inspired Christian devotional encouragement, comfort, and personal spiritual reflection. It is not prophecy, diagnosis, therapy, or a claim that God has directly spoken through the app.\n\nSafety Disclaimer: SelahMorn provides Christian devotional encouragement and reflection. It is not medical, mental health, emergency, financial, legal, or professional counseling advice. If you are in crisis or danger, contact emergency services or a qualified professional.",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 14.sp,
                            lineHeight = 22.sp,
                            color = DeepNavy.copy(alpha = 0.8f)
                        )
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { showDisclaimerDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepNavy)
                    ) {
                        Text("Understood")
                    }
                },
                containerColor = Color.White
            )
        }

        // Voice Selection Dialog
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
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconColor,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy,
                    fontSize = 18.sp
                )
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = DeepNavy.copy(alpha = 0.5f),
                    fontSize = 11.sp
                )
            )
        }
    }
}

@Composable
fun ProfileMenuCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth(),
        content = content
    )
}

@Composable
fun ProfileMenuItem(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(iconColor.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconColor,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy
                )
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = DeepNavy.copy(alpha = 0.5f),
                    fontSize = 12.sp
                )
            )
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Go",
            tint = DeepNavy.copy(alpha = 0.3f)
        )
    }
}
