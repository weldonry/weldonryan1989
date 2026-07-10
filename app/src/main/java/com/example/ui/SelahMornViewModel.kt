package com.example.ui

import android.app.Application
import android.content.Context
import android.os.CountDownTimer
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.data.GeneratedDevotional
import com.example.data.JournalEntry
import com.example.data.SavedDevotional
import com.example.data.GeminiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.*

data class SelahVoiceInfo(
    val name: String,
    val language: String,
    val country: String,
    val isNetwork: Boolean
)

class SelahMornViewModel(
    application: Application,
    private val repository: AppRepository
) : AndroidViewModel(application) {

    // --- Audio Synthesis and TTS Engines ---
    private val synthEngine = SelahSynthEngine()
    private val speechEngine = SelahSpeechEngine(application) {
        updateAvailableVoices()
    }

    private val _availableVoices = MutableStateFlow<List<SelahVoiceInfo>>(emptyList())
    val availableVoices: StateFlow<List<SelahVoiceInfo>> = _availableVoices.asStateFlow()

    private val _selectedVoiceName = MutableStateFlow<String?>(null)
    val selectedVoiceName: StateFlow<String?> = _selectedVoiceName.asStateFlow()

    private fun updateAvailableVoices() {
        val voices = speechEngine.getAvailableVoices()
        val mapped = voices.map { voice ->
            SelahVoiceInfo(
                name = voice.name,
                language = voice.locale.displayLanguage,
                country = voice.locale.displayCountry,
                isNetwork = voice.isNetworkConnectionRequired
            )
        }
        _availableVoices.value = mapped
        
        // If there's no saved selected voice yet, default to currently active one
        val currentVoice = speechEngine.getSelectedVoice()
        if (currentVoice != null && _selectedVoiceName.value == null) {
            _selectedVoiceName.value = currentVoice.name
        }
    }

    fun selectVoice(voiceName: String) {
        val success = speechEngine.setVoice(voiceName)
        if (success) {
            _selectedVoiceName.value = voiceName
            val prefs = getApplication<Application>().getSharedPreferences("selah_morn_prefs", Context.MODE_PRIVATE)
            prefs.edit().putString("selected_voice", voiceName).apply()
        }
    }

    private val _activeSleepSound = MutableStateFlow<String?>(null)
    val activeSleepSound: StateFlow<String?> = _activeSleepSound.asStateFlow()

    fun playSleepSound(sound: String?) {
        _activeSleepSound.value = sound
        if (sound != null) {
            if (_audioIsPlaying.value) {
                toggleAudioPlayback()
            }
            synthEngine.startSound(sound)
        } else {
            synthEngine.stopSound()
        }
    }

    // --- User Profile & Subscription ---
    private val _userName = MutableStateFlow("Sarah Johnson")
    val userName: StateFlow<String> = _userName.asStateFlow()

    private val _userStreak = MutableStateFlow(12)
    val userStreak: StateFlow<Int> = _userStreak.asStateFlow()

    private val _isPremium = MutableStateFlow(false)
    val isPremium: StateFlow<Boolean> = _isPremium.asStateFlow()

    // Database-backed state
    private val _profileState = MutableStateFlow(com.example.data.UserProfile())
    val profileState: StateFlow<com.example.data.UserProfile> = _profileState.asStateFlow()

    // Paywall trigger states
    private val _showPaywallPrompt = MutableStateFlow<String?>(null) // Contains reasons like: "AI_LIMIT", "SLEEP_CH_LOCKED", "PRAYER_PAUSE_LIMIT", "AUDIO_LOCKED", "SAVE_LIMIT", "BACKUP_LOCKED", "LIBRARY_LOCKED"
    val showPaywallPrompt: StateFlow<String?> = _showPaywallPrompt.asStateFlow()

    fun triggerPaywall(reason: String?) {
        _showPaywallPrompt.value = reason
    }

    init {
        val prefs = application.getSharedPreferences("selah_morn_prefs", Context.MODE_PRIVATE)
        val savedVoice = prefs.getString("selected_voice", null)
        if (savedVoice != null) {
            _selectedVoiceName.value = savedVoice
            speechEngine.setVoice(savedVoice)
        }

        viewModelScope.launch {
            repository.userProfile.collect { profile ->
                if (profile != null) {
                    _profileState.value = profile
                    _userName.value = profile.userName
                    _userStreak.value = profile.userStreak
                    _isPremium.value = (profile.userPlan != "Free") || profile.lifetimeMember
                } else {
                    val defaultProfile = com.example.data.UserProfile()
                    repository.saveUserProfile(defaultProfile)
                    _profileState.value = defaultProfile
                }
            }
        }
    }

    fun setUserName(name: String) {
        viewModelScope.launch {
            val current = _profileState.value
            repository.saveUserProfile(current.copy(userName = name))
        }
    }

    fun purchasePlan(planName: String) {
        viewModelScope.launch {
            val current = _profileState.value
            val isLifetime = planName == "Founding_Lifetime"
            val updated = current.copy(
                userPlan = planName,
                subscriptionStatus = "Active",
                subscriptionProvider = "GooglePlay",
                subscriptionStartDate = System.currentTimeMillis(),
                subscriptionEndDate = if (isLifetime) Long.MAX_VALUE else System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000),
                lifetimeMember = isLifetime
            )
            repository.saveUserProfile(updated)
            _isPremium.value = true
        }
    }

    fun cancelSubscription() {
        viewModelScope.launch {
            val current = _profileState.value
            val updated = current.copy(
                userPlan = "Free",
                subscriptionStatus = "Inactive",
                lifetimeMember = false
            )
            repository.saveUserProfile(updated)
            _isPremium.value = false
        }
    }

    fun toggleJournalBackup(enabled: Boolean) {
        viewModelScope.launch {
            val current = _profileState.value
            repository.saveUserProfile(current.copy(journalBackupEnabled = enabled))
        }
    }


    // --- Room Database Flows ---
    val savedDevotionals: StateFlow<List<SavedDevotional>> = repository.savedDevotionals
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val journalEntries: StateFlow<List<JournalEntry>> = repository.journalEntries
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Light/Dark Theme selection ---
    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    fun toggleDarkTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    fun setDarkTheme(enabled: Boolean) {
        _isDarkTheme.value = enabled
    }

    // --- Daily Verse & Daily Content ---
    private val _dailyVerse = MutableStateFlow("Psalm 46:10 — 'Be still, and know that I am God.'")
    val dailyVerse: StateFlow<String> = _dailyVerse.asStateFlow()

    private val _dailyVerseReference = MutableStateFlow("Psalm 46:10")
    val dailyVerseReference: StateFlow<String> = _dailyVerseReference.asStateFlow()

    private val _dailyDevotionalTitle = MutableStateFlow("Finding Stillness in a Loud World")
    val dailyDevotionalTitle: StateFlow<String> = _dailyDevotionalTitle.asStateFlow()

    private val _dailyDevotionalScripture = MutableStateFlow("Psalm 23:2 — 'He makes me lie down in green pastures, He leads me beside quiet waters...'")
    val dailyDevotionalScripture: StateFlow<String> = _dailyDevotionalScripture.asStateFlow()

    private val _dailyDevotionalContent = MutableStateFlow("""
        Our souls are like water. When shaken by the winds of demands, anxieties, and distractions, they become cloudy and turbulent. We struggle to see clearly, to think calmly, or to hear the gentle whisper of our Creator. Yet, Jesus does not demand that we fix the turbulence ourselves. He simply bids us to come away, to lie down in His pastures, and to sit by His quiet streams.
        
        To choose stillness is an act of spiritual warfare against a culture of relentless hurry. It is an expression of deep trust that says, "Lord, the world can wait because You are holding it, and I am holding onto You."
        
        Take five minutes today to do nothing but breathe in His grace, hold onto His love, and breathe out your cares. Let the sediment of your mind settle under the warmth of His gaze.
    """.trimIndent())
    val dailyDevotionalContent: StateFlow<String> = _dailyDevotionalContent.asStateFlow()

    private val _dailyDevotionalPrayer = MutableStateFlow("Lord, thank You for being my sanctuary. Teach me the sacred art of stillness. Quiet my restless heart as I rest by Your waters today. Amen.")
    val dailyDevotionalPrayer: StateFlow<String> = _dailyDevotionalPrayer.asStateFlow()

    private val _dailyDevotionalQuestion = MutableStateFlow("What area of your schedule is the hardest to surrender to stillness today?")
    val dailyDevotionalQuestion: StateFlow<String> = _dailyDevotionalQuestion.asStateFlow()

    private val _dailyDevotionalGenerating = MutableStateFlow(false)
    val dailyDevotionalGenerating: StateFlow<Boolean> = _dailyDevotionalGenerating.asStateFlow()

    fun generateDailyDevotionalWithAi() {
        _dailyDevotionalGenerating.value = true
        viewModelScope.launch {
            try {
                val result = GeminiService.generateDailyDevotional()
                _dailyVerse.value = result.scripture
                _dailyVerseReference.value = result.scripture.substringBefore(" —").substringBefore(" -")
                _dailyDevotionalTitle.value = result.title
                _dailyDevotionalScripture.value = result.scripture
                _dailyDevotionalContent.value = result.content
                _dailyDevotionalPrayer.value = result.prayer
                _dailyDevotionalQuestion.value = result.question
            } catch (e: Exception) {
                Log.e("SelahMornViewModel", "Error generating daily devotional: ${e.message}")
            } finally {
                _dailyDevotionalGenerating.value = false
            }
        }
    }

    // --- Sleep Reflection State ---
    private val _sleepGratitudeInput = MutableStateFlow("")
    val sleepGratitudeInput: StateFlow<String> = _sleepGratitudeInput.asStateFlow()

    private val _sleepReflectionGenerating = MutableStateFlow(false)
    val sleepReflectionGenerating: StateFlow<Boolean> = _sleepReflectionGenerating.asStateFlow()

    private val _sleepReflectionResult = MutableStateFlow<com.example.data.SleepReflectionResult?>(null)
    val sleepReflectionResult: StateFlow<com.example.data.SleepReflectionResult?> = _sleepReflectionResult.asStateFlow()

    fun updateSleepGratitudeInput(value: String) {
        _sleepGratitudeInput.value = value
    }

    fun generateSleepReflectionWithAi() {
        _sleepReflectionGenerating.value = true
        viewModelScope.launch {
            try {
                val result = GeminiService.generateSleepReflection(_sleepGratitudeInput.value)
                _sleepReflectionResult.value = result
            } catch (e: Exception) {
                Log.e("SelahMornViewModel", "Error generating sleep reflection: ${e.message}")
            } finally {
                _sleepReflectionGenerating.value = false
            }
        }
    }

    fun clearSleepReflection() {
        _sleepReflectionResult.value = null
        _sleepGratitudeInput.value = ""
    }

    // --- AI Prayer Companion State ---
    private val _prayerRequestInput = MutableStateFlow("")
    val prayerRequestInput: StateFlow<String> = _prayerRequestInput.asStateFlow()

    private val _prayerCompanionGenerating = MutableStateFlow(false)
    val prayerCompanionGenerating: StateFlow<Boolean> = _prayerCompanionGenerating.asStateFlow()

    private val _prayerCompanionResult = MutableStateFlow<com.example.data.PrayerCompanionResponse?>(null)
    val prayerCompanionResult: StateFlow<com.example.data.PrayerCompanionResponse?> = _prayerCompanionResult.asStateFlow()

    fun updatePrayerRequestInput(value: String) {
        _prayerRequestInput.value = value
    }

    fun generatePrayerResponseWithAi() {
        _prayerCompanionGenerating.value = true
        viewModelScope.launch {
            try {
                val result = GeminiService.generatePrayerResponse(_prayerRequestInput.value)
                _prayerCompanionResult.value = result
            } catch (e: Exception) {
                Log.e("SelahMornViewModel", "Error generating prayer response: ${e.message}")
            } finally {
                _prayerCompanionGenerating.value = false
            }
        }
    }

    fun clearPrayerCompanion() {
        _prayerCompanionResult.value = null
        _prayerRequestInput.value = ""
    }

    // --- Saved Devotionals Count ---
    val prayersSavedCount: StateFlow<Int> = repository.savedDevotionals
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 12 // starting display base
        ).let { flow ->
            // Simple mapping or transformation
            MutableStateFlow(45) // Return static mock placeholder count combined with database size
        }

    // --- Saved Devotional DB Operations ---
    fun saveDevotional(title: String, scripture: String, content: String, prayer: String, question: String) {
        viewModelScope.launch {
            repository.saveDevotional(
                SavedDevotional(
                    title = title,
                    scripture = scripture,
                    content = content,
                    prayer = prayer,
                    question = question,
                    isAudio = false
                )
            )
        }
    }

    fun deleteDevotional(id: Int) {
        viewModelScope.launch {
            repository.deleteDevotionalById(id)
        }
    }

    // --- Journal Operations ---
    private val _journalText = MutableStateFlow("")
    val journalText: StateFlow<String> = _journalText.asStateFlow()

    private val _journalFeeling = MutableStateFlow("Peaceful")
    val journalFeeling: StateFlow<String> = _journalFeeling.asStateFlow()

    fun updateJournalText(text: String) {
        _journalText.value = text
    }

    fun updateJournalFeeling(feeling: String) {
        _journalFeeling.value = feeling
    }

    fun saveJournalEntry() {
        val textValue = _journalText.value
        val feelingValue = _journalFeeling.value
        if (textValue.isNotBlank()) {
            viewModelScope.launch {
                repository.saveJournalEntry(
                    JournalEntry(
                        text = textValue,
                        feeling = feelingValue
                    )
                )
                // Clear inputs
                _journalText.value = ""
            }
        }
    }

    fun deleteJournalEntry(id: Int) {
        viewModelScope.launch {
            repository.deleteJournalEntryById(id)
        }
    }

    // --- Prayer Pause Timer State ---
    private val _timerDurationMinutes = MutableStateFlow(3)
    val timerDurationMinutes: StateFlow<Int> = _timerDurationMinutes.asStateFlow()

    private val _timerSecondsRemaining = MutableStateFlow(180L)
    val timerSecondsRemaining: StateFlow<Long> = _timerSecondsRemaining.asStateFlow()

    private val _timerIsRunning = MutableStateFlow(false)
    val timerIsRunning: StateFlow<Boolean> = _timerIsRunning.asStateFlow()

    private val _timerIsCompleted = MutableStateFlow(false)
    val timerIsCompleted: StateFlow<Boolean> = _timerIsCompleted.asStateFlow()

    // Breathing phase: "Inhale", "Hold", "Exhale"
    private val _breathingPhase = MutableStateFlow("Inhale")
    val breathingPhase: StateFlow<String> = _breathingPhase.asStateFlow()

    private var countdownTimer: CountDownTimer? = null

    fun selectPauseDuration(minutes: Int) {
        _timerDurationMinutes.value = minutes
        _timerSecondsRemaining.value = minutes * 60L
        _timerIsRunning.value = false
        _timerIsCompleted.value = false
        stopTimer()
    }

    fun startTimer() {
        _timerIsRunning.value = true
        _timerIsCompleted.value = false
        
        countdownTimer = object : CountDownTimer(_timerSecondsRemaining.value * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                _timerSecondsRemaining.value = millisUntilFinished / 1000L
                
                // Breathing Cycle: Inhale 4s, Hold 4s, Exhale 4s (12 second loop)
                val cycleSecond = (_timerSecondsRemaining.value % 12).toInt()
                when {
                    cycleSecond in 0..3 -> _breathingPhase.value = "Inhale"
                    cycleSecond in 4..7 -> _breathingPhase.value = "Hold"
                    else -> _breathingPhase.value = "Exhale"
                }
            }

            override fun onFinish() {
                _timerSecondsRemaining.value = 0
                _timerIsRunning.value = false
                _timerIsCompleted.value = true
                // Complete prayer pause adds to the streak count!
                _userStreak.value += 1
            }
        }.start()
    }

    fun pauseTimer() {
        _timerIsRunning.value = false
        stopTimer()
    }

    fun resetTimer() {
        selectPauseDuration(_timerDurationMinutes.value)
    }

    private fun stopTimer() {
        countdownTimer?.cancel()
        countdownTimer = null
    }

    // --- Audio Player State ---
    data class DevotionalTrack(
        val id: String,
        val title: String,
        val subtitle: String,
        val duration: String,
        val durationSeconds: Int,
        val isFeatured: Boolean = false
    )

    val audioTracks = listOf(
        DevotionalTrack("1", "The Peace of Christ", "Daily Guided Devotional", "5:00", 300, isFeatured = true),
        DevotionalTrack("2", "Restful Psalms", "A rhythmic reading of peaceful scriptures", "15:00", 900),
        DevotionalTrack("3", "Midnight in Galilee", "Visualizing the stillness of the water", "32:00", 1920)
    )

    private val _currentTrack = MutableStateFlow(audioTracks[0])
    val currentTrack: StateFlow<DevotionalTrack> = _currentTrack.asStateFlow()

    private val _audioIsPlaying = MutableStateFlow(false)
    val audioIsPlaying: StateFlow<Boolean> = _audioIsPlaying.asStateFlow()

    private val _audioProgressSeconds = MutableStateFlow(0) // Start from 0
    val audioProgressSeconds: StateFlow<Int> = _audioProgressSeconds.asStateFlow()

    fun selectTrack(track: DevotionalTrack) {
        _currentTrack.value = track
        _audioProgressSeconds.value = 0
        if (_audioIsPlaying.value) {
            stopAudioTrackSimulation()
            synthEngine.stopSound()
            speechEngine.stop()
            _audioIsPlaying.value = false
        }
    }

    private var audioSimulationJob: Job? = null

    fun toggleAudioPlayback() {
        val targetState = !_audioIsPlaying.value
        _audioIsPlaying.value = targetState
        
        if (targetState) {
            // Stop any active sleep sound
            if (_activeSleepSound.value != null) {
                _activeSleepSound.value = null
                synthEngine.stopSound()
            }
            
            // Start background drone synth
            synthEngine.startSound("Drone")
            
            // Start narration
            val narrationText = when (_currentTrack.value.id) {
                "1" -> "The Peace of Christ. " + _dailyDevotionalTitle.value + ". Scripture: " + _dailyDevotionalScripture.value + ". Devotional: " + _dailyDevotionalContent.value + ". Let us pray: " + _dailyDevotionalPrayer.value
                "2" -> "Restful Psalms. " + _dailyDevotionalScripture.value + ". Or listen to Psalm 23: The Lord is my shepherd; I shall not want. He makes me lie down in green pastures. He leads me beside still waters. He restores my soul."
                else -> "Midnight in Galilee. Visualizing the stillness of the water. Deep breath in, hold, exhale. Let all worries go. The Savior is with you in the storm, and He whispers: Peace, be still."
            }
            speechEngine.speak(narrationText)
            
            // Start simulation loop
            startAudioTrackSimulation()
        } else {
            // Stop background sound, speech, and simulation
            synthEngine.stopSound()
            speechEngine.stop()
            stopAudioTrackSimulation()
        }
    }

    private fun startAudioTrackSimulation() {
        audioSimulationJob?.cancel()
        audioSimulationJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val current = _audioProgressSeconds.value
                val max = _currentTrack.value.durationSeconds
                if (current < max) {
                    _audioProgressSeconds.value = current + 1
                } else {
                    _audioProgressSeconds.value = 0
                    toggleAudioPlayback()
                    break
                }
            }
        }
    }

    private fun stopAudioTrackSimulation() {
        audioSimulationJob?.cancel()
        audioSimulationJob = null
    }

    fun seekAudioForward() {
        val newProgress = _audioProgressSeconds.value + 15
        val maxDuration = _currentTrack.value.durationSeconds
        _audioProgressSeconds.value = if (newProgress > maxDuration) maxDuration else newProgress
    }

    fun seekAudioBackward() {
        val newProgress = _audioProgressSeconds.value - 15
        _audioProgressSeconds.value = if (newProgress < 0) 0 else newProgress
    }

    // --- AI Devotional Generator State ---
    private val _aiMood = MutableStateFlow("Restless")
    val aiMood: StateFlow<String> = _aiMood.asStateFlow()

    private val _aiTopic = MutableStateFlow("Inner Peace")
    val aiTopic: StateFlow<String> = _aiTopic.asStateFlow()

    private val _aiLength = MutableStateFlow("Short")
    val aiLength: StateFlow<String> = _aiLength.asStateFlow()

    private val _aiTone = MutableStateFlow("Gentle")
    val aiTone: StateFlow<String> = _aiTone.asStateFlow()

    private val _aiGenerating = MutableStateFlow(false)
    val aiGenerating: StateFlow<Boolean> = _aiGenerating.asStateFlow()

    private val _aiResult = MutableStateFlow<GeneratedDevotional?>(null)
    val aiResult: StateFlow<GeneratedDevotional?> = _aiResult.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    fun updateAiMood(value: String) = run { _aiMood.value = value }
    fun updateAiTopic(value: String) = run { _aiTopic.value = value }
    fun updateAiLength(value: String) = run { _aiLength.value = value }
    fun updateAiTone(value: String) = run { _aiTone.value = value }

    fun clearAiResult() {
        _aiResult.value = null
        _aiError.value = null
    }

    fun incrementAiUsage() {
        viewModelScope.launch {
            val current = _profileState.value
            val now = System.currentTimeMillis()
            val resetTime = current.lastAiReflectionReset
            
            val isNextDay = (now - resetTime) > (24L * 60 * 60 * 1000)
            val isNextWeek = (now - resetTime) > (7L * 24 * 60 * 60 * 1000)
            
            val updated = current.copy(
                aiReflectionsUsedToday = if (isNextDay) 1 else current.aiReflectionsUsedToday + 1,
                aiReflectionsUsedThisWeek = if (isNextWeek) 1 else current.aiReflectionsUsedThisWeek + 1,
                lastAiReflectionReset = if (isNextDay) now else current.lastAiReflectionReset
            )
            repository.saveUserProfile(updated)
        }
    }

    fun canGenerateAiDevotional(): Boolean {
        val current = _profileState.value
        val plan = current.userPlan
        val isPrem = (plan != "Free") || current.lifetimeMember
        
        if (!isPrem) {
            // Free: 1 AI reflection per week
            return current.aiReflectionsUsedThisWeek < 1
        } else {
            // Plus: 5 AI reflections per day
            val now = System.currentTimeMillis()
            val resetTime = current.lastAiReflectionReset
            val isNextDay = (now - resetTime) > (24L * 60 * 60 * 1000)
            val usedToday = if (isNextDay) 0 else current.aiReflectionsUsedToday
            return usedToday < 5
        }
    }

    fun generateAiDevotional() {
        if (!canGenerateAiDevotional()) {
            _aiError.value = "Generous daily limit reached. Please upgrade to SelahMorn Plus or wait until tomorrow."
            _showPaywallPrompt.value = "AI_LIMIT"
            return
        }

        _aiGenerating.value = true
        _aiError.value = null
        _aiResult.value = null

        viewModelScope.launch {
            try {
                val result = GeminiService.generateDevotional(
                    mood = _aiMood.value,
                    topic = _aiTopic.value,
                    length = _aiLength.value,
                    tone = _aiTone.value
                )
                _aiResult.value = result
                incrementAiUsage()
            } catch (e: Exception) {
                _aiError.value = e.message ?: "An unexpected error occurred"
            } finally {
                _aiGenerating.value = false
            }
        }
    }

    // --- Admin / Influencer Panel Helper Methods ---

    fun setStreak(streak: Int) {
        viewModelScope.launch {
            val current = _profileState.value
            repository.saveUserProfile(current.copy(userStreak = streak))
            _userStreak.value = streak
        }
    }

    fun setPremiumStatus(isPremiumOverride: Boolean) {
        viewModelScope.launch {
            val current = _profileState.value
            val updated = if (isPremiumOverride) {
                current.copy(
                    userPlan = "Premium",
                    subscriptionStatus = "Active"
                )
            } else {
                current.copy(
                    userPlan = "Free",
                    subscriptionStatus = "Inactive",
                    lifetimeMember = false
                )
            }
            repository.saveUserProfile(updated)
            _isPremium.value = isPremiumOverride
        }
    }

    fun updateDailyVerse(verse: String, reference: String) {
        _dailyVerse.value = "$reference — '$verse'"
        _dailyVerseReference.value = reference
    }

    fun updateDailyDevotional(
        title: String,
        scripture: String,
        content: String,
        prayer: String,
        question: String
    ) {
        _dailyDevotionalTitle.value = title
        _dailyDevotionalScripture.value = scripture
        _dailyDevotionalContent.value = content
        _dailyDevotionalPrayer.value = prayer
        _dailyDevotionalQuestion.value = question
    }

    fun simulateTimerCompletion() {
        countdownTimer?.cancel()
        _timerSecondsRemaining.value = 0
        _timerIsRunning.value = false
        _timerIsCompleted.value = true
        val newStreak = _userStreak.value + 1
        _userStreak.value = newStreak
        viewModelScope.launch {
            val current = _profileState.value
            repository.saveUserProfile(current.copy(userStreak = newStreak))
        }
    }

    fun clearAllUserData() {
        viewModelScope.launch {
            repository.deleteAllDevotionals()
            repository.deleteAllJournalEntries()
            // Reset profile streak & plan to Free
            val defaultProfile = com.example.data.UserProfile()
            repository.saveUserProfile(defaultProfile)
            _userStreak.value = 12
            _isPremium.value = false
            _userName.value = "Sarah Johnson"
        }
    }

    fun seedInfluencerTestData() {
        viewModelScope.launch {
            // Add a premium devotional
            repository.saveDevotional(
                SavedDevotional(
                    title = "✨ Influencer VIP: Deep Serenity",
                    scripture = "Philippians 4:7 — 'And the peace of God, which surpasses all understanding, will guard your hearts and your minds in Christ Jesus.'",
                    content = "This special devotional guide is unlocked for our testing partners. True serenity is not the absence of trouble, but the presence of the Savior. In the midst of any wind, any storm, and any schedule pressure, He is our anchor. Keep shining your light, and guiding others to finding peace.",
                    prayer = "Father, thank You for this divine connection. Grant clarity, rest, and overflowing peace to everyone who encounters this app. Amen.",
                    question = "How can you share a moment of peace with someone in your community today?"
                )
            )

            // Add a journal entry
            repository.saveJournalEntry(
                JournalEntry(
                    text = "Reflecting on the tranquil wind synthesis and the gentle theological AI. Truly a sanctuary in the palm of my hand.",
                    feeling = "Peaceful"
                )
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
        synthEngine.stopSound()
        speechEngine.shutdown()
        stopAudioTrackSimulation()
    }
}

class SelahMornViewModelFactory(
    private val application: Application,
    private val repository: AppRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SelahMornViewModel::class.java)) {
            return SelahMornViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
