package com.example.data.repository

import com.example.data.database.UserStatsDao
import com.example.data.database.QuestDao
import com.example.data.database.InventoryDao
import com.example.data.database.ReflectionLogDao
import com.example.data.model.UserStats
import com.example.data.model.Quest
import com.example.data.model.InventoryItem
import com.example.data.model.ReflectionLog
import com.example.data.api.GeminiClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class EvolutionRepository(
    private val userStatsDao: UserStatsDao,
    private val questDao: QuestDao,
    private val inventoryDao: InventoryDao,
    private val reflectionLogDao: ReflectionLogDao
) {
    // Shared flow to broadcast level up events cleanly to the UI layer
    private val _levelUpEvent = MutableSharedFlow<UserStats>(extraBufferCapacity = 1)
    val levelUpEvent = _levelUpEvent.asSharedFlow()

    fun getUserStatsFlow(): Flow<UserStats?> = userStatsDao.getUserStats()
    fun getQuestsForDate(date: String): Flow<List<Quest>> = questDao.getQuestsForDate(date)
    fun getAllQuests(): Flow<List<Quest>> = questDao.getAllQuests()
    fun getInventoryItems(): Flow<List<InventoryItem>> = inventoryDao.getAllItems()
    fun getReflectionLogs(): Flow<List<ReflectionLog>> = reflectionLogDao.getAllLogs()

    suspend fun initializeOnboarding(
        playerName: String,
        answersSummary: String
    ): UserStats {
        val prompt = """
            Onboarding AI System Awakening initialized for player '$playerName'.
            Analyze following survey response:
            $answersSummary
            
            Recommend realistic starting RPG statistics. Starting ranks should feel earned, but not artificially weak (can start at Iron or Bronze, Class and primary title can reflect traits). 
            Generate a JSON object structured exactly:
            {
              "assignedRank": "Iron or Bronze",
              "assignedClass": "Class Name inspired by traits e.g. Catalyst, Scholar, Sentinel, Berserker",
              "assignedTitle": "e.g. Awakening sovereign",
              "strength": 12.0,
              "intelligence": 11.5,
              "focus": 10.0,
              "vitality": 11.0,
              "discipline": 10.0,
              "communication": 11.0,
              "creativity": 10.0,
              "emotionalControl": 10.0,
              "selfDependence": 10.0,
              "wealth": 10.0,
              "mind": 10.0,
              "socialGrowth": 10.0,
              "personalized_message": "Warm, profound AI system message analyzing their starting statistics."
            }
        """.trimIndent()

        val responseStr = GeminiClient.generateContent(
            prompt = prompt,
            systemInstruction = "You are the calm, intelligent, adaptive central operating system in a Solo Leveling style human RPG system.",
            responseJson = true
        )

        val stats = try {
            val json = JSONObject(responseStr)
            UserStats(
                id = 1,
                name = playerName,
                rank = json.optString("assignedRank", "Bronze"),
                customClass = json.optString("assignedClass", "Awakened Sovereign"),
                title = json.optString("assignedTitle", "Catalyst of Change"),
                level = 1,
                xp = 0,
                requiredXp = 100,
                abilityPoints = 5,
                energyStatus = "Optimal",
                strength = json.optDouble("strength", 10.0).toFloat(),
                intelligence = json.optDouble("intelligence", 10.0).toFloat(),
                focus = json.optDouble("focus", 10.0).toFloat(),
                vitality = json.optDouble("vitality", 10.0).toFloat(),
                discipline = json.optDouble("discipline", 10.0).toFloat(),
                communication = json.optDouble("communication", 10.0).toFloat(),
                creativity = json.optDouble("creativity", 10.0).toFloat(),
                emotionalControl = json.optDouble("emotionalControl", 10.0).toFloat(),
                selfDependence = json.optDouble("selfDependence", 10.0).toFloat(),
                wealth = json.optDouble("wealth", 10.0).toFloat(),
                mind = json.optDouble("mind", 10.0).toFloat(),
                socialGrowth = json.optDouble("socialGrowth", 10.0).toFloat(),
                lastActiveDate = getTodayDateString()
            )
        } catch (e: Exception) {
            // Default robust starting state
            UserStats(
                id = 1,
                name = playerName,
                rank = "Bronze",
                customClass = "Adaptive Sovereign",
                title = "Catalyst of Change",
                level = 1,
                xp = 0,
                requiredXp = 100,
                abilityPoints = 5,
                energyStatus = "Optimal",
                lastActiveDate = getTodayDateString()
            )
        }

        userStatsDao.insertOrUpdateUserStats(stats)
        
        // Setup initial starter quests
        setupPrimaryInitialQuests(stats.lastActiveDate)
        
        // Add starting badge/inventory card
        inventoryDao.insertItem(
            InventoryItem(
                name = "Sovereign Awakening Badge",
                description = "Recognizes starting status of ${stats.customClass}. Rank: ${stats.rank}.",
                category = "Milestone",
                rarity = "Rare",
                dateAcquired = stats.lastActiveDate
            )
        )
        
        return stats
    }

    suspend fun generateDailyQuestsIfNeeded(date: String) {
        val existingFlowObj = questDao.getQuestsForDate(date).firstOrNull() ?: emptyList()
        val hasDailies = existingFlowObj.any { it.category == "Daily" }
        if (!hasDailies) {
            val stats = userStatsDao.getUserStatsDirect() ?: UserStats()
            val isLowMood = stats.moodState.lowercase() == "stressed" || stats.moodState.lowercase() == "exhausted" || stats.moodState.lowercase() == "anxious" || stats.moodState.lowercase() == "low"
            
            // Spawn default high-polish daily quests calibrated for mood
            val dailyQuestsList = if (isLowMood) {
                listOf(
                    Quest(
                        title = "Somatic Recovery Calmer",
                        description = "Perform 10 minutes of gentle yoga stretching, quiet slow walking, or deliberate joint rotations to reduce stress hormones and muscle tension.",
                        category = "Daily",
                        statTarget = "Vitality",
                        statReward = 0.5f,
                        xpReward = 20,
                        dateCreated = date
                    ),
                    Quest(
                        title = "Attention Deceleration Break",
                        description = "Take 15 minutes of uninterrupted, device-free recovery (screen break, deep breathing, or simple stretching) to restore dopamine balance.",
                        category = "Daily",
                        statTarget = "Focus",
                        statReward = 0.5f,
                        xpReward = 20,
                        dateCreated = date
                    ),
                    Quest(
                        title = "Atmospheric Reflection & Unburdening",
                        description = "Take 5 minutes to dump active cluttering thoughts onto a physical scratchpad, releasing daily anxiety constraints directly.",
                        category = "Daily",
                        statTarget = "Emotional Control",
                        statReward = 0.5f,
                        xpReward = 20,
                        dateCreated = date
                    )
                )
            } else {
                listOf(
                    Quest(
                        title = "Vitality Calibration I",
                        description = "Execute physical movement (running, bodyweight training, yoga or gym work) focusing on slow deliberate recovery.",
                        category = "Daily",
                        statTarget = "Vitality",
                        statReward = 0.5f,
                        xpReward = 20,
                        dateCreated = date
                    ),
                    Quest(
                        title = "Cognitive Focus Calibration",
                        description = "Conduct 25 minutes of deep undistracted focus (Deep Work Trial) on your primary educational/career project.",
                        category = "Daily",
                        statTarget = "Focus",
                        statReward = 0.5f,
                        xpReward = 20,
                        dateCreated = date
                    ),
                    Quest(
                        title = "Emotional Reflection Protocol",
                        description = "Take 5 minutes in absolute silence to list 3 things you are actively avoiding or procrastinating on.",
                        category = "Daily",
                        statTarget = "Emotional Control",
                        statReward = 0.5f,
                        xpReward = 20,
                        dateCreated = date
                    )
                )
            }
            for (q in dailyQuestsList) {
                questDao.insertQuest(q)
            }
        }
    }

    private suspend fun setupPrimaryInitialQuests(date: String) {
        val designTrial = Quest(
            title = "Awakening Trial: Focus Dungeon",
            description = "Complete your first deep engagement task today. Avoid all social notification items for 25 minutes completely.",
            category = "Dungeon",
            statTarget = "Focus",
            statReward = 1.0f,
            xpReward = 45,
            dateCreated = date,
            timeLimitSeconds = 1500
        )
        val cleanTrial = Quest(
            title = "Field Quests: Chaos Cleanup",
            description = "Sort or clean up your physical desktop, work area, or sleeping area to restore organizational power.",
            category = "Daily",
            statTarget = "Discipline",
            statReward = 0.4f,
            xpReward = 15,
            dateCreated = date
        )
        questDao.insertQuest(designTrial)
        questDao.insertQuest(cleanTrial)
    }

    suspend fun insertQuest(quest: Quest) {
        questDao.insertQuest(quest)
    }

    suspend fun updateQuest(quest: Quest) {
        questDao.updateQuest(quest)
    }

    suspend fun deleteQuest(quest: Quest) {
        questDao.deleteQuest(quest)
    }

    suspend fun completeQuest(questId: Int) {
        val allQuests = questDao.getAllQuests().firstOrNull() ?: return
        val matchedQuest = allQuests.find { it.id == questId } ?: return
        if (matchedQuest.isCompleted) return

        // Update Quest state
        val updatedQuest = matchedQuest.copy(
            isCompleted = true,
            progress = matchedQuest.targetProgress
        )
        questDao.updateQuest(updatedQuest)

        // Read and increment User stats
        val currentStats = userStatsDao.getUserStatsDirect() ?: UserStats()
        
        // Update correct stat
        val newStats = applyStatIncrement(currentStats, matchedQuest.statTarget, matchedQuest.statReward)
        
        // Process XP Gain
        addXpAndSave(newStats, matchedQuest.xpReward)
    }

    suspend fun allocateAbilityPoint(statName: String) {
        val currentStats = userStatsDao.getUserStatsDirect() ?: return
        if (currentStats.abilityPoints <= 0) return

        val baseStats = currentStats.copy(abilityPoints = currentStats.abilityPoints - 1)
        val finalStats = applyStatIncrement(baseStats, statName, 1.0f)
        
        userStatsDao.insertOrUpdateUserStats(finalStats)
    }

    suspend fun submitReflection(
        energyLevel: Int,
        learned: String,
        drained: String,
        improved: String,
        meaningful: String,
        avoiding: String
    ): ReflectionResult {
        val today = getTodayDateString()
        
        val prompt = """
            User submitted daily reflection answers:
            1. What was learned: $learned
            2. What felt draining: $drained
            3. What improved: $improved
            4. What felt meaningful: $meaningful
            5. What was avoided: $avoiding
            
            Current user energy feels: $energyLevel (out of 5).
            
            Return supportive, insightful RPG system commentary evaluating mental stamina, advice to overcome hurdles in a friendly but highly focused system tone, plus bonus stat rewards. 
            Format exactly as JSON:
            {
              "commentary": "Systems-based psychological insight message...",
              "xpBonus": 30,
              "statBonusName": "Mind or Focus or Discipline or Emotional Control",
              "statBonusValue": 0.5
            }
        """.trimIndent()

        val responseStr = GeminiClient.generateContent(
            prompt = prompt,
            systemInstruction = "You are the wise, supportive, deep psychological central guide in the Solo Leveling human RPG evolution operating system.",
            responseJson = true
        )

        val result = try {
            val json = JSONObject(responseStr)
            val commentary = json.optString("commentary", "Reflections computed. Consistency is high. Real-life stat parameters verified.")
            val xpBonus = json.optInt("xpBonus", 30)
            val statName = json.optString("statBonusName", "Mind")
            val statValue = json.optDouble("statBonusValue", 0.4).toFloat()
            ReflectionResult(commentary, xpBonus, statName, statValue)
        } catch (e: Exception) {
            ReflectionResult(
                "Reflection processed successfully. Systems analysis shows consistent effort toward conscious self-improvement. Your Emotional Control state has calibrated.",
                30,
                "Emotional Control",
                0.3f
            )
        }

        // Save Reflection log
        val log = ReflectionLog(
            date = today,
            energyLevel = energyLevel,
            qWhatLearned = learned,
            qWhatDrained = drained,
            qWhatImproved = improved,
            qWhatMeaningful = meaningful,
            qWhatAvoiding = avoiding,
            aiCommentary = result.commentary,
            xpGained = result.xpBonus
        )
        reflectionLogDao.insertLog(log)

        // Increment stats
        val currentStats = userStatsDao.getUserStatsDirect() ?: UserStats()
        
        // Calibrate user energy state depending on reflection energy parameter
        val updatedEnergyStatus = when {
            energyLevel <= 2 -> "Low"
            energyLevel == 3 -> "Balanced"
            else -> "Optimal"
        }
        
        var nextStats = currentStats.copy(energyStatus = updatedEnergyStatus)
        // Adjust rank tier based on general levels
        val calculatedRank = calculateRankTier(nextStats.level)
        nextStats = nextStats.copy(rank = calculatedRank)
        
        nextStats = applyStatIncrement(nextStats, result.statName, result.statValue)
        addXpAndSave(nextStats, result.xpBonus)

        // Give a completion log milestone reward in inventory if reflection is done 
        inventoryDao.insertItem(
            InventoryItem(
                name = "Chamber Log: ${today}",
                description = "Archived emotional memory reflecting psychological clarity. Focus rewarded.",
                category = "Reflection Log",
                rarity = "Common",
                dateAcquired = today
            )
        )

        return result
    }

    suspend fun generateDynamicAIQuests(userContext: String) {
        val today = getTodayDateString()
        val currentStats = userStatsDao.getUserStatsDirect() ?: UserStats()
        
        val prompt = """
            Compose 2 highly immersive customized quests for today (${today}) based on player state:
            Rank: ${currentStats.rank}, Class: ${currentStats.customClass}, Level: ${currentStats.level}, Energy: ${currentStats.energyStatus}.
            User focus areas: $userContext
            
            Stat options: Strength, Intelligence, Focus, Vitality, Discipline, Communication, Creativity, Emotional Control, Self Dependence, Wealth, Mind, Social Growth.
            
            Format as JSON Array EXACTLY:
            [
              {
                "title": "Immersive quest title e.g. Social Fear Raid / Discipline trial",
                "description": "Specific real-world training description...",
                "category": "AI Dynamic",
                "statTarget": "Focus",
                "statReward": 0.5,
                "xpReward": 30,
                "difficulty": "Medium"
              },
              ...
            ]
        """.trimIndent()

        val responseStr = GeminiClient.generateContent(
            prompt = prompt,
            systemInstruction = "You are the central Quest Board system. Generate quests that enhance real lives. Keep titles highly RPG atmospheric and immersive.",
            responseJson = true
        )

        try {
            val jsonArray = JSONArray(responseStr)
            for (i in 0 until jsonArray.length()) {
                val item = jsonArray.getJSONObject(i)
                val quest = Quest(
                    title = item.optString("title", "AI Tactical Quest"),
                    description = item.optString("description", "A dynamic life-improvement quest assigned by system parameters."),
                    category = item.optString("category", "AI Dynamic"),
                    statTarget = item.optString("statTarget", "Focus"),
                    statReward = item.optDouble("statReward", 0.5).toFloat(),
                    xpReward = item.optInt("xpReward", 25),
                    dateCreated = today,
                    difficulty = item.optString("difficulty", "Medium")
                )
                questDao.insertQuest(quest)
            }
        } catch (e: Exception) {
            // Decouple fallbacks dynamically
            questDao.insertQuest(
                Quest(
                    title = "Quest Board: Focus Calibration",
                    description = "Isolate for 25 minutes of deep focus to build skill competence.",
                    category = "AI Dynamic",
                    statTarget = "Focus",
                    statReward = 0.5f,
                    xpReward = 25,
                    dateCreated = today
                )
            )
        }
    }

    suspend fun requestEntertainmentCheck(requestContent: String): EntertainmentCheckResult {
        val prompt = """
            Analyze player desire: "$requestContent".
            Player Energy: ${userStatsDao.getUserStatsDirect()?.energyStatus ?: "Balanced"}.
            Check overall balance parameters and provide a psychologically structured time allowance or focus recommendation.
            
            Format EXACTLY as JSON Object:
            {
              "decision": "APPROVED or CONDITIONAL or EXHAUSTED",
              "recommendedLimitMinutes": 15,
              "condition": "Action needed before or during or empty",
              "commentary": "Clear guidance message in Solo Leveling systems tone about dopamine balance."
            }
        """.trimIndent()

        val resultStr = GeminiClient.generateContent(
            prompt = prompt,
            systemInstruction = "You are the entertainment balance calibration system. Teach balance over restriction.",
            responseJson = true
        )

        return try {
            val json = JSONObject(resultStr)
            EntertainmentCheckResult(
                decision = json.optString("decision", "CONDITIONAL"),
                recommendedLimitMinutes = json.optInt("recommendedLimitMinutes", 20),
                condition = json.optString("condition", "No condition"),
                commentary = json.optString("commentary", "Balance calculated. Optimize dopamine pathways.")
            )
        } catch (e: Exception) {
            EntertainmentCheckResult(
                decision = "CONDITIONAL",
                recommendedLimitMinutes = 20,
                condition = "Perform 10 minute movement stretch first",
                commentary = "Recalibrating dopamine pathways. Moderation maintains system integrity."
            )
        }
    }

    suspend fun updateUserProfile(name: String, avatarId: String, avatarCustomUri: String?) {
        val stats = userStatsDao.getUserStatsDirect() ?: return
        val updated = stats.copy(
            name = name,
            avatarId = avatarId,
            avatarCustomUri = avatarCustomUri
        )
        userStatsDao.insertOrUpdateUserStats(updated)
    }

    suspend fun updateUserMood(mood: String) {
        val stats = userStatsDao.getUserStatsDirect() ?: return
        val updated = stats.copy(moodState = mood)
        userStatsDao.insertOrUpdateUserStats(updated)
    }

    suspend fun requestCustomQuestReview(title: String, desc: String, targetStat: String): QuestReviewResult {
        val prompt = """
            Player wishes to register a custom RPG quest:
            Title: "$title"
            Description: "$desc"
            Target Stat: "$targetStat"
            
            Evaluate if this is highly constructive physical, cognitive or emotional training. Suggest 2 highly relevant mental checkpoints or clarifying questions in immersive system style (e.g. if workout, suggest: "Have you calibrated safety metrics?" or "Ensure slow eccentric resistance"). 
            Format as JSON:
            {
              "isApproved": true,
              "questions": ["Checkpoint/Question 1", "Checkpoint/Question 2"],
              "advice": "Calibrated system support advice message about progress."
            }
        """.trimIndent()

        val response = GeminiClient.generateContent(
            prompt = prompt,
            systemInstruction = "You are the central system calibrating player-generated quests to ensure safety, biological sync and mental growth.",
            responseJson = true
        )

        return try {
            val json = JSONObject(response)
            val questionsArray = json.optJSONArray("questions")
            val questionsList = mutableListOf<String>()
            if (questionsArray != null) {
                for (i in 0 until questionsArray.length()) {
                    questionsList.add(questionsArray.getString(i))
                }
            }
            if (questionsList.isEmpty()) {
                questionsList.add("Are you fully hydrated for this exercise?")
                questionsList.add("What specific focus checkpoint will you maintain?")
            }
            QuestReviewResult(
                isApproved = json.optBoolean("isApproved", true),
                questions = questionsList,
                advice = json.optString("advice", "Quest parameters synchronized. System monitors mental stamina levels closely.")
            )
        } catch (e: Exception) {
            QuestReviewResult(
                isApproved = true,
                questions = listOf(
                    "Are you fully hydrated before engaging in this state?",
                    "Have you cleared distraction triggers from your active workspace?"
                ),
                advice = "System calibration complete. Execute task with maximum discipline to unlock ability XP."
            )
        }
    }

    private fun applyStatIncrement(stats: UserStats, target: String, amount: Float): UserStats {
        return when (target.lowercase().replace(" ", "")) {
            "strength" -> stats.copy(strength = stats.strength + amount)
            "intelligence" -> stats.copy(intelligence = stats.intelligence + amount)
            "focus" -> stats.copy(focus = stats.focus + amount)
            "vitality" -> stats.copy(vitality = stats.vitality + amount)
            "discipline" -> stats.copy(discipline = stats.discipline + amount)
            "communication" -> stats.copy(communication = stats.communication + amount)
            "creativity" -> stats.copy(creativity = stats.creativity + amount)
            "emotionalcontrol" -> stats.copy(emotionalControl = stats.emotionalControl + amount)
            "selfdependence" -> stats.copy(selfDependence = stats.selfDependence + amount)
            "wealth" -> stats.copy(wealth = stats.wealth + amount)
            "mind" -> stats.copy(mind = stats.mind + amount)
            "socialgrowth" -> stats.copy(socialGrowth = stats.socialGrowth + amount)
            else -> stats.copy(mind = stats.mind + amount) // fallback
        }
    }

    private suspend fun addXpAndSave(stats: UserStats, xpEarned: Int) {
        var currentXp = stats.xp + xpEarned
        var currentLevel = stats.level
        var currentRequiredXp = stats.requiredXp
        var extraAbilityPoints = stats.abilityPoints
        var leveledUp = false

        while (currentXp >= currentRequiredXp) {
            currentXp -= currentRequiredXp
            currentLevel += 1
            currentRequiredXp = (100 + (currentLevel - 1) * 50)
            extraAbilityPoints += 5
            leveledUp = true
        }

        val updatedStats = stats.copy(
            level = currentLevel,
            xp = currentXp,
            requiredXp = currentRequiredXp,
            abilityPoints = extraAbilityPoints,
            rank = calculateRankTier(currentLevel)
        )

        userStatsDao.insertOrUpdateUserStats(updatedStats)

        if (leveledUp) {
            // Trigger animation trigger state in ViewModel
            _levelUpEvent.emit(updatedStats)
            
            // Add custom level up emblem to inventory
            inventoryDao.insertItem(
                InventoryItem(
                    name = "Level ${updatedStats.level} Breakthrough",
                    description = "Reached level ${updatedStats.level}! Awakening ability limits expanded.",
                    category = "Milestone",
                    rarity = if (updatedStats.level >= 10) "Epic" else "Rare",
                    dateAcquired = getTodayDateString()
                )
            )
        }
    }

    private fun calculateRankTier(level: Int): String {
        return when {
            level <= 3 -> "Iron"
            level <= 6 -> "Bronze"
            level <= 10 -> "Silver"
            level <= 15 -> "Gold"
            level <= 20 -> "Elite"
            level <= 30 -> "Master"
            else -> "Monarch"
        }
    }

    fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    suspend fun bindUserAccount(email: String, password: String) {
        val stats = userStatsDao.getUserStatsDirect() ?: return
        val updated = stats.copy(
            email = email,
            password = password,
            isAccountBound = true
        )
        userStatsDao.insertOrUpdateUserStats(updated)
    }

    suspend fun signOutUserAccount() {
        val stats = userStatsDao.getUserStatsDirect() ?: return
        val updated = stats.copy(
            email = null,
            password = null,
            isAccountBound = false
        )
        userStatsDao.insertOrUpdateUserStats(updated)
    }

    suspend fun requestAIOracleConsultation(question: String): String {
        val stats = userStatsDao.getUserStatsDirect() ?: UserStats()
        // Load recent reflections to give AI highly accurate context about user growth
        val recentLogs = reflectionLogDao.getLogsDirect().takeLast(3)
        val logsSummary = if (recentLogs.isNotEmpty()) {
            recentLogs.joinToString("\n") { log ->
                "- Date: ${log.date}, Energy: ${log.energyLevel}/5\n  What learned: ${log.qWhatLearned}\n  Drained by: ${log.qWhatDrained}\n  Avoiding: ${log.qWhatAvoiding}"
            }
        } else {
            "No reflection log history submitted in the Chamber yet."
        }

        val prompt = """
            Player Stats Context:
            Name: "${stats.name}"
            Level: ${stats.level} | Rank: ${stats.rank} | Class: ${stats.customClass}
            Strength: ${stats.strength}, Intelligence: ${stats.intelligence}, Focus: ${stats.focus}, Vitality: ${stats.vitality}, Discipline: ${stats.discipline}, Mind: ${stats.mind}
            Mood Today: "${stats.moodState}"
            Active Energy Status: "${stats.energyStatus}"
            
            Player's Recent Daily Reflections & Clutter logs:
            $logsSummary
            
            Player's Live Inquest Query:
            "$question"
            
            Evaluate this query with deep evolutionary insight. Focus on realistic scientific improvements of focus, somatic recovering, stress relief or cognitive adaptation depending on what the user asks. Suggest 2 actionable mini-tasks or lifestyle rules in a disciplined and polite RPG System Tone. Break it into nicely structured short paragraphs. Keep it professional, objective, and reality-grounded. Do not make ungrounded spiritual claims.
        """.trimIndent()

        return try {
            GeminiClient.generateContent(
                prompt = prompt,
                systemInstruction = "You are the System Oracle of the Awakening Engine, a cold but deeply supportive guidance AI that analyzes human behavioral parameters to prescribe correct mental and somatic growth pathways."
            )
        } catch (e: Exception) {
            "System connection to Awakening Engine temporarily desynchronized. Your data remains secure locally. Standby advice: Ensure optimal hydration and conduct 25 minutes of high-priority undistracted task work representing your primary evolutionary pivot."
        }
    }
}

data class ReflectionResult(
    val commentary: String,
    val xpBonus: Int,
    val statName: String,
    val statValue: Float
)

data class EntertainmentCheckResult(
    val decision: String,
    val recommendedLimitMinutes: Int,
    val condition: String,
    val commentary: String
)

data class QuestReviewResult(
    val isApproved: Boolean,
    val questions: List<String>,
    val advice: String
)
