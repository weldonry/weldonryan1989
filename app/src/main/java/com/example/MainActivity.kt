package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.ui.SelahMornViewModel
import com.example.ui.SelahMornViewModelFactory
import com.example.ui.screens.*
import com.example.ui.theme.SelahMornTheme
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.WarmGold

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
                // Initialize local Room database and repository
        val database = AppDatabase.getDatabase(this)
        val repository = AppRepository(
            devotionalDao = database.devotionalDao(),
            journalDao = database.journalDao(),
            profileDao = database.profileDao()
        )
        
        // Build ViewModel via Factory
        val viewModelFactory = SelahMornViewModelFactory(application, repository)
        val viewModel = ViewModelProvider(this, viewModelFactory)[SelahMornViewModel::class.java]

        setContent {
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
            SelahMornTheme(darkTheme = isDarkTheme) {
                SelahMornApp(viewModel = viewModel)
            }
        }
    }
}

// Top Level Routes
object Routes {
    const val WELCOME = "welcome"
    const val DASHBOARD = "dashboard"
    const val PRAYER_PAUSE = "prayer_pause"
    const val LIBRARY = "library"
    const val PROFILE = "profile"
    
    // Sub-screens
    const val DEVOTIONAL_READING = "devotional_reading"
    const val AUDIO_PLAYER = "audio_player"
    const val JOURNAL = "journal"
    const val SLEEP = "sleep"
    const val AI_GENERATOR = "ai_generator"
    const val SUBSCRIPTION = "subscription"
    const val PRAYER_COMPANION = "prayer_companion"
    const val ADMIN_PANEL = "admin_panel"
}

@Composable
fun SelahMornApp(viewModel: SelahMornViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Retrieve active state flows from ViewModel
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val userStreak by viewModel.userStreak.collectAsStateWithLifecycle()
    val isPremium by viewModel.isPremium.collectAsStateWithLifecycle()
    val savedDevotionals by viewModel.savedDevotionals.collectAsStateWithLifecycle()
    val journalEntries by viewModel.journalEntries.collectAsStateWithLifecycle()
    val prayersSavedCount by viewModel.prayersSavedCount.collectAsStateWithLifecycle()

    // Timer States
    val timerDurationMinutes by viewModel.timerDurationMinutes.collectAsStateWithLifecycle()
    val timerSecondsRemaining by viewModel.timerSecondsRemaining.collectAsStateWithLifecycle()
    val timerIsRunning by viewModel.timerIsRunning.collectAsStateWithLifecycle()
    val timerIsCompleted by viewModel.timerIsCompleted.collectAsStateWithLifecycle()
    val breathingPhase by viewModel.breathingPhase.collectAsStateWithLifecycle()

    // Audio states
    val currentTrack by viewModel.currentTrack.collectAsStateWithLifecycle()
    val audioIsPlaying by viewModel.audioIsPlaying.collectAsStateWithLifecycle()
    val audioProgressSeconds by viewModel.audioProgressSeconds.collectAsStateWithLifecycle()
    val activeSleepSound by viewModel.activeSleepSound.collectAsStateWithLifecycle()
    val availableVoices by viewModel.availableVoices.collectAsStateWithLifecycle()
    val selectedVoiceName by viewModel.selectedVoiceName.collectAsStateWithLifecycle()

    // Journal states
    val journalText by viewModel.journalText.collectAsStateWithLifecycle()
    val journalFeeling by viewModel.journalFeeling.collectAsStateWithLifecycle()

    // AI states
    val aiMood by viewModel.aiMood.collectAsStateWithLifecycle()
    val aiTopic by viewModel.aiTopic.collectAsStateWithLifecycle()
    val aiLength by viewModel.aiLength.collectAsStateWithLifecycle()
    val aiTone by viewModel.aiTone.collectAsStateWithLifecycle()
    val aiGenerating by viewModel.aiGenerating.collectAsStateWithLifecycle()
    val aiResult by viewModel.aiResult.collectAsStateWithLifecycle()
    val aiError by viewModel.aiError.collectAsStateWithLifecycle()

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val showPaywallPrompt by viewModel.showPaywallPrompt.collectAsStateWithLifecycle()

    // Retrieve daily devotional and theme states
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()
    val dailyVerse by viewModel.dailyVerse.collectAsStateWithLifecycle()
    val dailyDevotionalTitle by viewModel.dailyDevotionalTitle.collectAsStateWithLifecycle()
    val dailyDevotionalScripture by viewModel.dailyDevotionalScripture.collectAsStateWithLifecycle()
    val dailyDevotionalContent by viewModel.dailyDevotionalContent.collectAsStateWithLifecycle()
    val dailyDevotionalPrayer by viewModel.dailyDevotionalPrayer.collectAsStateWithLifecycle()
    val dailyDevotionalQuestion by viewModel.dailyDevotionalQuestion.collectAsStateWithLifecycle()
    val dailyDevotionalGenerating by viewModel.dailyDevotionalGenerating.collectAsStateWithLifecycle()

    // Sleep reflections
    val sleepGratitudeInput by viewModel.sleepGratitudeInput.collectAsStateWithLifecycle()
    val sleepReflectionGenerating by viewModel.sleepReflectionGenerating.collectAsStateWithLifecycle()
    val sleepReflectionResult by viewModel.sleepReflectionResult.collectAsStateWithLifecycle()

    // Dynamic states for clicked library item view
    var activeReadTitle by remember { mutableStateOf("") }
    var activeReadScripture by remember { mutableStateOf("") }
    var activeReadContent by remember { mutableStateOf("") }
    var activeReadPrayer by remember { mutableStateOf("") }
    var activeReadQuestion by remember { mutableStateOf("") }

    // Navigation structure
    val bottomTabRoutes = listOf(
        Routes.DASHBOARD,
        Routes.PRAYER_PAUSE,
        Routes.LIBRARY,
        Routes.PROFILE
    )

    if (showPaywallPrompt != null) {
        val reason = showPaywallPrompt
        val explanationText = when (reason) {
            "AI_LIMIT" -> "You have used your scripture-guided reflection for this week. Upgrading to SelahMorn Plus supports keeping our sanctuary online and unlocks up to 5 gentle AI-guided reflections every day."
            "SLEEP_CH_LOCKED" -> "Deepen your nightly rest with our 'Sleep in Christ' nightly reflections. Support our mission and unlock complete access to our full restful sleep library."
            "PRAYER_PAUSE_LIMIT" -> "Our daily sanctuary provides one guided prayer pause free every day. Upgrading to SelahMorn Plus unlocks unlimited moments of quiet surrender, breathing guides, and reflection."
            "AUDIO_LOCKED" -> "Unlock complete audio readings of our devotional library. Your support keeps the sanctuary peaceful and free of commercial advertisements."
            "SAVE_LIMIT" -> "You've saved 3 devotionals to your local library. Upgrade to SelahMorn Plus to save unlimited scriptures, prayers, and meditations."
            "BACKUP_LOCKED" -> "Secure your spiritual journey with cloud journal backup. Upgrade to SelahMorn Plus to automatically back up your prayers and entries safely."
            "LIBRARY_LOCKED" -> "Access our full past archive of prewritten devotionals. Plus members enjoy complete access to every devotion, prayer pause, and Scripture Sanctuary we've ever published."
            else -> "Step into a deeper quiet time with SelahMorn Plus. Your support helps us provide daily scripture, prayer pauses, and peaceful encouragement to seekers around the world."
        }

        AlertDialog(
            onDismissRequest = { viewModel.triggerPaywall(null) },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.Star,
                        contentDescription = null,
                        tint = WarmGold,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Deepen Your Quiet Time",
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                        fontSize = 18.sp
                    )
                }
            },
            text = {
                Text(
                    text = explanationText,
                    color = DeepNavy.copy(alpha = 0.8f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.triggerPaywall(null)
                        navController.navigate(Routes.SUBSCRIPTION)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepNavy),
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Text("Unlock SelahMorn Plus", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.triggerPaywall(null) }) {
                    Text("Continue Free", color = DeepNavy.copy(alpha = 0.6f))
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(24.dp)
        )
    }

    Scaffold(
        bottomBar = {
            // Hide bottom navigation on Welcome and sub-reading/listening/subscription screens
            if (currentRoute in bottomTabRoutes) {
                NavigationBar(
                    containerColor = Color.White,
                    contentColor = DeepNavy
                ) {
                    NavigationBarItem(
                        selected = currentRoute == Routes.DASHBOARD,
                        onClick = {
                            navController.navigate(Routes.DASHBOARD) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(imageVector = if (currentRoute == Routes.DASHBOARD) Icons.Filled.Home else Icons.Outlined.Home, contentDescription = "Home") },
                        label = { Text("Home") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = DeepNavy,
                            selectedTextColor = DeepNavy,
                            unselectedIconColor = DeepNavy.copy(alpha = 0.4f),
                            unselectedTextColor = DeepNavy.copy(alpha = 0.4f),
                            indicatorColor = WarmGold.copy(alpha = 0.2f)
                        )
                    )

                    NavigationBarItem(
                        selected = currentRoute == Routes.PRAYER_PAUSE,
                        onClick = {
                            navController.navigate(Routes.PRAYER_PAUSE) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(imageVector = if (currentRoute == Routes.PRAYER_PAUSE) Icons.Filled.Air else Icons.Outlined.Air, contentDescription = "Pause") },
                        label = { Text("Pause") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = DeepNavy,
                            selectedTextColor = DeepNavy,
                            unselectedIconColor = DeepNavy.copy(alpha = 0.4f),
                            unselectedTextColor = DeepNavy.copy(alpha = 0.4f),
                            indicatorColor = WarmGold.copy(alpha = 0.2f)
                        )
                    )

                    NavigationBarItem(
                        selected = currentRoute == Routes.LIBRARY,
                        onClick = {
                            navController.navigate(Routes.LIBRARY) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(imageVector = if (currentRoute == Routes.LIBRARY) Icons.Filled.LibraryBooks else Icons.Outlined.LibraryBooks, contentDescription = "Library") },
                        label = { Text("Library") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = DeepNavy,
                            selectedTextColor = DeepNavy,
                            unselectedIconColor = DeepNavy.copy(alpha = 0.4f),
                            unselectedTextColor = DeepNavy.copy(alpha = 0.4f),
                            indicatorColor = WarmGold.copy(alpha = 0.2f)
                        )
                    )

                    NavigationBarItem(
                        selected = currentRoute == Routes.PROFILE,
                        onClick = {
                            navController.navigate(Routes.PROFILE) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(imageVector = if (currentRoute == Routes.PROFILE) Icons.Filled.Person else Icons.Outlined.Person, contentDescription = "Profile") },
                        label = { Text("Profile") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = DeepNavy,
                            selectedTextColor = DeepNavy,
                            unselectedIconColor = DeepNavy.copy(alpha = 0.4f),
                            unselectedTextColor = DeepNavy.copy(alpha = 0.4f),
                            indicatorColor = WarmGold.copy(alpha = 0.2f)
                        )
                    )
                }
            }
        },
        contentWindowInsets = WindowInsets.navigationBars
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.WELCOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Screen 1: Welcome Screen
            composable(Routes.WELCOME) {
                WelcomeScreen(
                    dailyVerse = dailyVerse,
                    onEnterClick = {
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.WELCOME) { inclusive = true }
                        }
                    }
                )
            }

            // Screen 2: Dashboard (Home) Screen
            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    userName = userName,
                    streakCount = userStreak,
                    dailyVerse = dailyVerse,
                    devotionalTitle = dailyDevotionalTitle,
                    isGeneratingDailyDevotional = dailyDevotionalGenerating,
                    onGenerateDailyDevotionalClick = { viewModel.generateDailyDevotionalWithAi() },
                    onReadClick = {
                        activeReadTitle = dailyDevotionalTitle
                        activeReadScripture = dailyDevotionalScripture
                        activeReadContent = dailyDevotionalContent
                        activeReadPrayer = dailyDevotionalPrayer
                        activeReadQuestion = dailyDevotionalQuestion
                        navController.navigate(Routes.DEVOTIONAL_READING)
                    },
                    onListenClick = {
                        navController.navigate(Routes.AUDIO_PLAYER)
                    },
                    onPauseTimerClick = {
                        navController.navigate(Routes.PRAYER_PAUSE)
                    },
                    onAiGeneratorClick = {
                        navController.navigate(Routes.AI_GENERATOR)
                    },
                    onSleepClick = {
                        navController.navigate(Routes.SLEEP)
                    },
                    onJournalClick = {
                        navController.navigate(Routes.JOURNAL)
                    },
                    onPrayerCompanionClick = {
                        navController.navigate(Routes.PRAYER_COMPANION)
                    },
                    isDarkTheme = isDarkTheme,
                    onToggleThemeClick = { viewModel.toggleDarkTheme() }
                )
            }

            // Screen 3: Prayer Pause Selector Screen
            composable(Routes.PRAYER_PAUSE) {
                PrayerPauseScreen(
                    durationMinutes = timerDurationMinutes,
                    secondsRemaining = timerSecondsRemaining,
                    isRunning = timerIsRunning,
                    isCompleted = timerIsCompleted,
                    breathingPhase = breathingPhase,
                    onDurationSelect = { viewModel.selectPauseDuration(it) },
                    onStartTimer = { viewModel.startTimer() },
                    onPauseTimer = { viewModel.pauseTimer() },
                    onResetTimer = { viewModel.resetTimer() },
                    onReadDevotionalClick = {
                        activeReadTitle = dailyDevotionalTitle
                        activeReadScripture = dailyDevotionalScripture
                        activeReadContent = dailyDevotionalContent
                        activeReadPrayer = dailyDevotionalPrayer
                        activeReadQuestion = dailyDevotionalQuestion
                        navController.navigate(Routes.DEVOTIONAL_READING)
                    },
                    onWriteReflectionClick = {
                        navController.navigate(Routes.JOURNAL)
                    },
                    isPremium = isPremium,
                    onTriggerPaywall = { viewModel.triggerPaywall(it) }
                )
            }

            // Screen 4: Devotional Reading Screen
            composable(Routes.DEVOTIONAL_READING) {
                // Determine if this active devotional is already bookmarked/saved
                val isSaved = savedDevotionals.any { it.title == activeReadTitle }
                DevotionalReadingScreen(
                    title = activeReadTitle,
                    scripture = activeReadScripture,
                    content = activeReadContent,
                    prayer = activeReadPrayer,
                    question = activeReadQuestion,
                    isSaved = isSaved,
                    onBackClick = { navController.popBackStack() },
                    onSaveClick = {
                        if (isSaved) {
                            // Delete
                            val existing = savedDevotionals.find { it.title == activeReadTitle }
                            if (existing != null) viewModel.deleteDevotional(existing.id)
                        } else {
                            // Save
                            viewModel.saveDevotional(
                                title = activeReadTitle,
                                scripture = activeReadScripture,
                                content = activeReadContent,
                                prayer = activeReadPrayer,
                                question = activeReadQuestion
                            )
                        }
                    },
                    onJournalClick = {
                        navController.navigate(Routes.JOURNAL)
                    }
                )
            }

            // Screen 5: Audio Player Screen
            composable(Routes.AUDIO_PLAYER) {
                AudioPlayerScreen(
                    trackTitle = currentTrack.title,
                    trackSubtitle = currentTrack.subtitle,
                    isPlaying = audioIsPlaying,
                    progressSeconds = audioProgressSeconds,
                    durationSeconds = currentTrack.durationSeconds,
                    durationLabel = currentTrack.duration,
                    devotionalContent = dailyDevotionalContent,
                    devotionalScripture = dailyDevotionalScripture,
                    availableVoices = availableVoices,
                    selectedVoiceName = selectedVoiceName,
                    onVoiceSelected = { viewModel.selectVoice(it) },
                    onBackClick = { navController.popBackStack() },
                    onTogglePlayback = { viewModel.toggleAudioPlayback() },
                    onSeekForward = { viewModel.seekAudioForward() },
                    onSeekBackward = { viewModel.seekAudioBackward() },
                    onNextTrack = {
                        val index = viewModel.audioTracks.indexOf(currentTrack)
                        val nextIndex = (index + 1) % viewModel.audioTracks.size
                        viewModel.selectTrack(viewModel.audioTracks[nextIndex])
                    },
                    onPreviousTrack = {
                        val index = viewModel.audioTracks.indexOf(currentTrack)
                        var prevIndex = index - 1
                        if (prevIndex < 0) prevIndex = viewModel.audioTracks.size - 1
                        viewModel.selectTrack(viewModel.audioTracks[prevIndex])
                    }
                )
            }

            // Screen 6: Journal Screen
            composable(Routes.JOURNAL) {
                JournalScreen(
                    journalText = journalText,
                    selectedFeeling = journalFeeling,
                    savedEntries = journalEntries,
                    onTextChange = { viewModel.updateJournalText(it) },
                    onFeelingChange = { viewModel.updateJournalFeeling(it) },
                    onSaveClick = { viewModel.saveJournalEntry() },
                    onDeleteClick = { viewModel.deleteJournalEntry(it) }
                )
            }

            // Screen 7: Sleep Screen
            composable(Routes.SLEEP) {
                SleepScreen(
                    onStoryClick = { title, scripture ->
                        activeReadTitle = title
                        activeReadScripture = scripture
                        activeReadContent = "As night falls, let your thoughts settle upon His promise. This sleep reflection has been prepared to lead you into absolute rest. Take a slow, peaceful breath. Focus on the words: Peace, Be Still... He who watches over you does not slumber. Sleep safely in Christ."
                        activeReadPrayer = "Lord, thank You for being my eternal guard. Quiet my mind, relax my body, and receive my spirit into restful sleep tonight. Amen."
                        activeReadQuestion = "What worries do you need to place under His guard tonight as you close your eyes?"
                        navController.navigate(Routes.DEVOTIONAL_READING)
                    },
                    isPremium = isPremium,
                    onTriggerPaywall = { viewModel.triggerPaywall(it) },
                    gratitudeInput = sleepGratitudeInput,
                    onGratitudeInputChange = { viewModel.updateSleepGratitudeInput(it) },
                    isGeneratingReflection = sleepReflectionGenerating,
                    reflectionResult = sleepReflectionResult,
                    onGenerateReflectionClick = { viewModel.generateSleepReflectionWithAi() },
                    onClearReflectionClick = { viewModel.clearSleepReflection() },
                    activeSound = activeSleepSound,
                    onActiveSoundChange = { viewModel.playSleepSound(it) }
                )
            }

            // Screen 12: AI Prayer Companion Screen
            composable(Routes.PRAYER_COMPANION) {
                val prayerRequest by viewModel.prayerRequestInput.collectAsStateWithLifecycle()
                val isGeneratingPrayer by viewModel.prayerCompanionGenerating.collectAsStateWithLifecycle()
                val prayerResult by viewModel.prayerCompanionResult.collectAsStateWithLifecycle()

                PrayerCompanionScreen(
                    onBackClick = { navController.popBackStack() },
                    prayerRequest = prayerRequest,
                    onPrayerRequestChange = { viewModel.updatePrayerRequestInput(it) },
                    isGenerating = isGeneratingPrayer,
                    prayerResult = prayerResult,
                    onGeneratePrayerClick = { viewModel.generatePrayerResponseWithAi() },
                    onClearPrayerClick = { viewModel.clearPrayerCompanion() },
                    isPremium = isPremium,
                    onTriggerPaywall = { viewModel.triggerPaywall(it) }
                )
            }

            // Screen 8: Saved Devotionals Library Screen
            composable(Routes.LIBRARY) {
                LibraryScreen(
                    savedDevotionals = savedDevotionals,
                    onDevotionalClick = { title, scripture, content, prayer, question ->
                        activeReadTitle = title
                        activeReadScripture = scripture
                        activeReadContent = content
                        activeReadPrayer = prayer
                        activeReadQuestion = question
                        navController.navigate(Routes.DEVOTIONAL_READING)
                    },
                    onDeleteClick = { viewModel.deleteDevotional(it) },
                    isPremium = isPremium,
                    onTriggerPaywall = { viewModel.triggerPaywall(it) }
                )
            }

            // Screen 9: AI Devotional Generator Screen
            composable(Routes.AI_GENERATOR) {
                AiDevotionalScreen(
                    mood = aiMood,
                    topic = aiTopic,
                    length = aiLength,
                    tone = aiTone,
                    isGenerating = aiGenerating,
                    error = aiError,
                    result = aiResult,
                    onMoodChange = { viewModel.updateAiMood(it) },
                    onTopicChange = { viewModel.updateAiTopic(it) },
                    onLengthChange = { viewModel.updateAiLength(it) },
                    onToneChange = { viewModel.updateAiTone(it) },
                    onGenerate = { viewModel.generateAiDevotional() },
                    onSaveToLibrary = { title, scripture, content, prayer, question ->
                        viewModel.saveDevotional(title, scripture, content, prayer, question)
                    },
                    onWriteReflection = {
                        navController.navigate(Routes.JOURNAL)
                    },
                    onClearResult = { viewModel.clearAiResult() }
                )
            }

            // Screen 10: Profile and Settings Screen
            composable(Routes.PROFILE) {
                ProfileScreen(
                    userName = userName,
                    userStreak = userStreak,
                    prayersSaved = prayersSavedCount + savedDevotionals.size,
                    isPremium = isPremium,
                    journalBackupEnabled = profileState.journalBackupEnabled,
                    availableVoices = availableVoices,
                    selectedVoiceName = selectedVoiceName,
                    onVoiceSelected = { viewModel.selectVoice(it) },
                    onToggleBackup = { viewModel.toggleJournalBackup(it) },
                    onUserNameChange = { viewModel.setUserName(it) },
                    onSubscriptionClick = { navController.navigate(Routes.SUBSCRIPTION) },
                    onTriggerPaywall = { viewModel.triggerPaywall(it) },
                    onAdminClick = { navController.navigate(Routes.ADMIN_PANEL) }
                )
            }

            // Screen 11: Subscription Screen
            composable(Routes.SUBSCRIPTION) {
                SubscriptionScreen(
                    isPremium = isPremium,
                    onBackClick = { navController.popBackStack() },
                    onSubscribeSuccess = { plan -> viewModel.purchasePlan(plan) }
                )
            }

            // Screen 13: Admin/Influencer Panel Screen
            composable(Routes.ADMIN_PANEL) {
                AdminPanelScreen(
                    onBackClick = { navController.popBackStack() },
                    isPremium = isPremium,
                    onTogglePremium = { viewModel.setPremiumStatus(it) },
                    userStreak = userStreak,
                    onSetStreak = { viewModel.setStreak(it) },
                    dailyVerse = dailyVerse,
                    onSetVerse = { text, ref -> viewModel.updateDailyVerse(text, ref) },
                    onSimulateTimerCompletion = { viewModel.simulateTimerCompletion() },
                    onClearAllData = { viewModel.clearAllUserData() },
                    onSeedMockData = { viewModel.seedInfluencerTestData() },
                    onTriggerPaywall = { viewModel.triggerPaywall(it) }
                )
            }
        }
    }
}
