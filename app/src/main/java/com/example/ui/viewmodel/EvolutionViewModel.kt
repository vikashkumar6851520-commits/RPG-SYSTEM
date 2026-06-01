package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.UserStats
import com.example.data.model.Quest
import com.example.data.model.InventoryItem
import com.example.data.model.ReflectionLog
import com.example.data.repository.EvolutionRepository
import com.example.data.repository.EntertainmentCheckResult
import com.example.data.repository.ReflectionResult
import com.example.data.repository.QuestReviewResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class EvolutionViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = EvolutionRepository(
        database.userStatsDao(),
        database.questDao(),
        database.inventoryDao(),
        database.reflectionLogDao()
    )

    // Reactive StateFlows
    val userStats: StateFlow<UserStats?> = repository.getUserStatsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val quests: StateFlow<List<Quest>> = repository.getAllQuests()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val inventory: StateFlow<List<InventoryItem>> = repository.getInventoryItems()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val logs: StateFlow<List<ReflectionLog>> = repository.getReflectionLogs()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // UI Interactive States
    var showLevelUpAnimation by mutableStateOf(false)
        private set
    var levelUpStats by mutableStateOf<UserStats?>(null)
        private set

    // Focus Timer State (for Focus Dungeon countdown)
    var activeTimerSeconds by mutableStateOf(0)
    var isTimerRunning by mutableStateOf(false)
    var timerQuestId by mutableStateOf<Int?>(null)
    private var timerJob: Job? = null

    // AI Dialogue states
    var isReflectionSubmitting by mutableStateOf(false)
    var reflectionResult by mutableStateOf<ReflectionResult?>(null)
    var isEntertainmentChecking by mutableStateOf(false)
    var entertainmentCheckResult by mutableStateOf<EntertainmentCheckResult?>(null)

    // Selected HUD Background Track Category
    var selectedAudioTheme by mutableStateOf("Focus") // Focus, Workout, Reflection, Night Walk, Recovery

    init {
        // Collect Level Up events to trigger overlay animation
        viewModelScope.launch {
            repository.levelUpEvent.collect { stats ->
                levelUpStats = stats
                showLevelUpAnimation = true
            }
        }

        // Initialize default quests for today if player is loaded
        viewModelScope.launch {
            userStats.collect { stats ->
                if (stats != null) {
                    repository.generateDailyQuestsIfNeeded(repository.getTodayDateString())
                }
            }
        }
    }

    fun dismissLevelUpAnimation() {
        showLevelUpAnimation = false
        levelUpStats = null
    }

    // Onboarding Core Initializer
    fun executeOnboarding(
        playerName: String,
        fitnessLevel: String,
        consistencyRating: String,
        studyFocus: String,
        stressManagement: String,
        communicationSkill: String,
        lifestyleHabit: String,
        independenceIndex: String
    ) {
        viewModelScope.launch {
            val answersSummary = """
                Player Name: $playerName
                Fitness & Calisthenics Level: $fitnessLevel
                Personal consistency rating: $consistencyRating
                Study & deepwork focus index: $studyFocus
                Stress resilience: $stressManagement
                Social & team communication skill: $communicationSkill
                Core active lifestyle habits: $lifestyleHabit
                Self-reliance/cooking/Independence rating: $independenceIndex
            """.trimIndent()
            repository.initializeOnboarding(playerName, answersSummary)
        }
    }

    // Quest mechanics
    fun completeQuest(questId: Int) {
        viewModelScope.launch {
            repository.completeQuest(questId)
            if (questId == timerQuestId) {
                stopTimer()
            }
        }
    }

    fun addUserQuest(
        title: String,
        description: String,
        category: String,
        statTarget: String,
        difficulty: String,
        targetProgress: Int,
        timeLimitMinutes: Int
    ) {
        viewModelScope.launch {
            val q = Quest(
                title = title,
                description = description,
                category = category,
                statTarget = statTarget,
                xpReward = when (difficulty) {
                    "Light" -> 15
                    "Medium" -> 25
                    "Hard" -> 40
                    else -> 50
                },
                statReward = when (difficulty) {
                    "Light" -> 0.3f
                    "Medium" -> 0.5f
                    "Hard" -> 0.8f
                    else -> 1.2f
                },
                targetProgress = targetProgress,
                dateCreated = repository.getTodayDateString(),
                timeLimitSeconds = timeLimitMinutes * 60,
                difficulty = difficulty
            )
            repository.insertQuest(q)
        }
    }

    fun deleteQuest(quest: Quest) {
        viewModelScope.launch {
            repository.deleteQuest(quest)
        }
    }

    fun triggerAIDynamicQuests(context: String) {
        viewModelScope.launch {
            repository.generateDynamicAIQuests(context)
        }
    }

    // Focus countdown system (Focus Dungeon)
    fun startTimer(questId: Int, durationSeconds: Int) {
        if (timerQuestId == questId && isTimerRunning) return
        
        timerJob?.cancel()
        timerQuestId = questId
        activeTimerSeconds = durationSeconds
        isTimerRunning = true

        timerJob = viewModelScope.launch {
            while (activeTimerSeconds > 0 && isTimerRunning) {
                delay(1000)
                activeTimerSeconds -= 1
            }
            if (activeTimerSeconds == 0) {
                val qTitle = quests.value.find { it.id == questId }?.title ?: "Focused Training Block"
                // Place focus complete unskippable notification block!
                triggerIntrusionAlarm(qTitle)
                completeQuest(questId)
                isTimerRunning = false
                timerQuestId = null
            }
        }
    }

    fun pauseTimer() {
        isTimerRunning = false
        timerJob?.cancel()
    }

    fun stopTimer() {
        isTimerRunning = false
        timerJob?.cancel()
        activeTimerSeconds = 0
        timerQuestId = null
    }

    // Reflection submissions
    fun submitDailyReflection(
        energyLevel: Int,
        learned: String,
        drained: String,
        improved: String,
        meaningful: String,
        avoiding: String
    ) {
        viewModelScope.launch {
            isReflectionSubmitting = true
            reflectionResult = null
            val result = repository.submitReflection(
                energyLevel, learned, drained, improved, meaningful, avoiding
            )
            reflectionResult = result
            isReflectionSubmitting = false
        }
    }

    fun clearReflectionResult() {
        reflectionResult = null
    }

    // Entertainment calibrate check
    fun checkEntertainmentAllowance(query: String) {
        viewModelScope.launch {
            isEntertainmentChecking = true
            entertainmentCheckResult = null
            val result = repository.requestEntertainmentCheck(query)
            entertainmentCheckResult = result
            isEntertainmentChecking = false
        }
    }

    fun clearEntertainmentResult() {
        entertainmentCheckResult = null
    }

    // Custom Profile customization / calibration
    fun updateUserProfile(name: String, avatarId: String, avatarCustomUri: String?) {
        viewModelScope.launch {
            repository.updateUserProfile(name, avatarId, avatarCustomUri)
        }
    }

    // Dynamic Mood management system
    fun updateUserMood(mood: String) {
        viewModelScope.launch {
            repository.updateUserMood(mood)
        }
    }

    // Account Sync Core
    fun bindUserAccount(email: String, password: String) {
        viewModelScope.launch {
            repository.bindUserAccount(email, password)
        }
    }

    fun signOutUserAccount() {
        viewModelScope.launch {
            repository.signOutUserAccount()
        }
    }

    // Live AI Oracle Consulting console
    var isOracleConsulting by mutableStateOf(false)
        private set
    var oracleResponse by mutableStateOf<String?>(null)
        private set

    fun consultAIOracle(question: String) {
        viewModelScope.launch {
            isOracleConsulting = true
            oracleResponse = null
            val response = repository.requestAIOracleConsultation(question)
            oracleResponse = response
            isOracleConsulting = false
        }
    }

    fun clearOracleResponse() {
        oracleResponse = null
    }

    // Intrusion Alarm system (Unskippable notification / focus armor)
    var showIntrusionAlarm by mutableStateOf(false)
    var intrusionAlarmSecondsLeft by mutableStateOf(0)
    var activeIntrusionTitle by mutableStateOf("")

    fun triggerIntrusionAlarm(questTitle: String) {
        activeIntrusionTitle = questTitle
        intrusionAlarmSecondsLeft = 15 // 15 seconds of unskippable recovery focus sequence
        showIntrusionAlarm = true
        viewModelScope.launch {
            while (intrusionAlarmSecondsLeft > 0 && showIntrusionAlarm) {
                delay(1000)
                intrusionAlarmSecondsLeft -= 1
            }
        }
    }

    fun dismissIntrusionAlarm() {
        if (intrusionAlarmSecondsLeft <= 0) {
            showIntrusionAlarm = false
        }
    }

    // Quest Review calibration
    var isQuestReviewing by mutableStateOf(false)
    var questReviewResult by mutableStateOf<QuestReviewResult?>(null)

    fun reviewCustomQuest(title: String, desc: String, targetStat: String) {
        viewModelScope.launch {
            isQuestReviewing = true
            questReviewResult = null
            val result = repository.requestCustomQuestReview(title, desc, targetStat)
            questReviewResult = result
            isQuestReviewing = false
        }
    }

    fun clearQuestReviewResult() {
        questReviewResult = null
    }

    // Allocate Stat points
    fun allocateAbilityPoint(statName: String) {
        viewModelScope.launch {
            repository.allocateAbilityPoint(statName)
        }
    }
}
