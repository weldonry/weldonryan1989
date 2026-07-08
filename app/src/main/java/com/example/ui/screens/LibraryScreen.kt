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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SavedDevotional
import com.example.ui.theme.CreamBg
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ScriptureQuoteStyle
import com.example.ui.theme.SoftBlue
import com.example.ui.theme.WarmGold

@Composable
fun LibraryScreen(
    savedDevotionals: List<SavedDevotional>,
    onDevotionalClick: (String, String, String, String, String) -> Unit,
    onDeleteClick: (Int) -> Unit,
    isPremium: Boolean,
    onTriggerPaywall: (String) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Saved", "Favorites", "Recent")

    val libraryClickWrapper: (String, String, String, String, String) -> Unit = { title, scripture, content, prayer, question ->
        if (!isPremium) {
            onTriggerPaywall("LIBRARY_LOCKED")
        } else {
            onDevotionalClick(title, scripture, content, prayer, question)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBg)
            .testTag("library_screen")
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text(
                text = "My Sanctuary Library",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy,
                    fontSize = 28.sp
                )
            )
            Text(
                text = "Access your sacred archive and custom AI devotionals.",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = DeepNavy.copy(alpha = 0.6f)
                ),
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )

            // M3 Tab Row with WarmGold and DeepNavy styling
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = CreamBg,
                contentColor = DeepNavy,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = WarmGold
                    )
                },
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp)
                            )
                        },
                        selectedContentColor = DeepNavy,
                        unselectedContentColor = DeepNavy.copy(alpha = 0.5f)
                    )
                }
            }
        }

        // Tab Content
        when (selectedTab) {
            0 -> SavedTabContent(
                devotionals = savedDevotionals,
                onDevotionalClick = libraryClickWrapper,
                onDeleteClick = onDeleteClick
            )
            1 -> FavoritesTabContent(onDevotionalClick = libraryClickWrapper)
            2 -> RecentTabContent(onDevotionalClick = libraryClickWrapper)
        }
    }
}

@Composable
fun SavedTabContent(
    devotionals: List<SavedDevotional>,
    onDevotionalClick: (String, String, String, String, String) -> Unit,
    onDeleteClick: (Int) -> Unit
) {
    if (devotionals.isEmpty()) {
        EmptyLibraryState(
            title = "No Saved Devotionals",
            subtitle = "When you read a devotional or generate one using AI, tap the bookmark icon to save it permanently in your local sanctuary."
        )
    } else {
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(devotionals) { dev ->
                LibraryDevotionalCard(
                    title = dev.title,
                    scripture = dev.scripture,
                    content = dev.content,
                    dateText = DateFormat.format("MMMM dd, yyyy", dev.timestamp).toString(),
                    onRead = { onDevotionalClick(dev.title, dev.scripture, dev.content, dev.prayer, dev.question) },
                    onDelete = { onDeleteClick(dev.id) }
                )
            }
        }
    }
}

@Composable
fun FavoritesTabContent(
    onDevotionalClick: (String, String, String, String, String) -> Unit
) {
    // Elegant, static built-in favorite devotionals so it is never blank
    val favoriteDevotionals = listOf(
        SavedDevotional(
            title = "Resting Under His Sovereign Care",
            scripture = "Psalm 91:1-2 — 'Whoever dwells in the shelter of the Most High will rest in the shadow of the Almighty...'",
            content = "Dwelling in His shelter is not a temporary visit during times of crisis, but a permanent residence. In His shadow, the searing heat of worry and strivings are shielded. We can breathe deep and sink into absolute spiritual relaxation.",
            prayer = "Lord, thank You that Your shelter is open to me day and night. Guard my spirit as I rest in Your shadow.",
            question = "In what area of your life do you need to dwell in His shelter today?",
            id = -1
        ),
        SavedDevotional(
            title = "Abiding in the Vine of Life",
            scripture = "John 15:5 — 'I am the vine; you are the branches. If you remain in me and I in you, you will bear much fruit...'",
            content = "Branches do not strive to grow grapes; they simply stay connected to the vine. The life-giving sap flows naturally. Let go of spiritual strivings today and simply remain connected to Jesus through quiet prayer and stillness.",
            prayer = "Jesus, help me to abide in You today, letting go of my own efforts and letting Your love flow through me.",
            question = "How can you focus on abiding rather than striving today?",
            id = -2
        )
    )

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(favoriteDevotionals) { dev ->
            LibraryDevotionalCard(
                title = dev.title,
                scripture = dev.scripture,
                content = dev.content,
                dateText = "FAVORITE REFLECTION",
                onRead = { onDevotionalClick(dev.title, dev.scripture, dev.content, dev.prayer, dev.question) },
                onDelete = null // Can't delete default favorites
            )
        }
    }
}

@Composable
fun RecentTabContent(
    onDevotionalClick: (String, String, String, String, String) -> Unit
) {
    val recentDevotionals = listOf(
        SavedDevotional(
            title = "Finding Stillness in a Loud World",
            scripture = "Psalm 23:2 — 'He makes me lie down in green pastures, He leads me beside quiet waters...'",
            content = "Our souls are like water. When shaken by the winds of demands, anxieties, and distractions, they become cloudy and turbulent. We struggle to see clearly, to think calmly, or to hear the gentle whisper of our Creator.",
            prayer = "Lord, thank You for being my sanctuary. Teach me the sacred art of stillness. Quiet my restless heart today. Amen.",
            question = "What area of your schedule is the hardest to surrender to stillness today?",
            id = -3
        )
    )

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(recentDevotionals) { dev ->
            LibraryDevotionalCard(
                title = dev.title,
                scripture = dev.scripture,
                content = dev.content,
                dateText = "VIEWED TODAY",
                onRead = { onDevotionalClick(dev.title, dev.scripture, dev.content, dev.prayer, dev.question) },
                onDelete = null
            )
        }
    }
}

@Composable
fun EmptyLibraryState(
    title: String,
    subtitle: String
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.LibraryBooks,
                contentDescription = "Empty",
                tint = SoftBlue,
                modifier = Modifier.size(56.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = DeepNavy
                ),
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = DeepNavy.copy(alpha = 0.6f),
                    fontSize = 14.sp
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun LibraryDevotionalCard(
    title: String,
    scripture: String,
    content: String,
    dateText: String,
    onRead: () -> Unit,
    onDelete: (() -> Unit)?
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onRead() }
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateText.uppercase(),
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = WarmGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                )

                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete from library",
                            tint = Color.Red.copy(alpha = 0.5f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy,
                    fontSize = 18.sp
                )
            )

            Text(
                text = scripture,
                style = ScriptureQuoteStyle.copy(
                    color = DeepNavy.copy(alpha = 0.6f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
            )

            Text(
                text = content,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = DeepNavy.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                ),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onRead,
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepNavy,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        "READ REFLECTION",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}
