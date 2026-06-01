package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Quest
import com.example.ui.components.TacticalPanel
import com.example.ui.theme.*

@Composable
fun QuestsScreen(
    questsList: List<Quest>,
    activeTimerSeconds: Int,
    isTimerRunning: Boolean,
    timerQuestId: Int?,
    onCompleteQuest: (Int) -> Unit,
    onDeleteQuest: (Quest) -> Unit,
    onStartFocusTimer: (Int, Int) -> Unit, // (questId, durationSeconds)
    onPauseFocusTimer: () -> Unit,
    onStopFocusTimer: () -> Unit,
    onInsertUserQuest: (title: String, desc: String, cat: String, stat: String, diff: String, targetProg: Int, timeLimit: Int) -> Unit,
    onSpawnAIQuests: (contextStr: String) -> Unit,
    isQuestReviewing: Boolean = false,
    questReviewResult: com.example.data.repository.QuestReviewResult? = null,
    onReviewQuest: (title: String, desc: String, targetStat: String) -> Unit = { _, _, _ -> },
    onClearReviewResult: () -> Unit = {}
) {
    var filterCategory by remember { mutableStateOf("All") }
    var showCustomCreator by remember { mutableStateOf(false) }
    var showAICreator by remember { mutableStateOf(false) }

    // Custom Quest Creator fields
    var customTitle by remember { mutableStateOf("") }
    var customDesc by remember { mutableStateOf("") }
    var customCat by remember { mutableStateOf("Workout") }
    var customStat by remember { mutableStateOf("Strength") }
    var customDiff by remember { mutableStateOf("Medium") }
    var customTimeLimit by remember { mutableStateOf(0) } // 0 means no timer

    // AI Calibrator field
    var aiContextStr by remember { mutableStateOf("") }
    var isAISpawning by remember { mutableStateOf(false) }

    val categories = listOf("All", "Daily", "AI Dynamic", "Dungeon", "Workout", "Recovery")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Screen title
        Text(
            text = "QUEST DECK",
            color = PureWhite,
            fontSize = 24.sp,
            letterSpacing = 2.sp,
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = "COMPLETE CHALLENGES TO EVOLVE INDEPENDENT STATS",
            color = SilverText,
            fontSize = 10.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Quick Actions Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(CutCornerShape(4.dp))
                    .background(CyanGlow.copy(alpha = 0.15f))
                    .border(1.dp, CyanGlow, CutCornerShape(4.dp))
                    .clickable {
                        showCustomCreator = !showCustomCreator
                        showAICreator = false
                    }
                    .testTag("custom_creator_toggle"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "CALIBRATE WORKOUT/LOG",
                    color = CyanGlow,
                    fontSize = 11.sp,
                    letterSpacing = 0.5.sp,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(CutCornerShape(4.dp))
                    .background(PurpleEvolution.copy(alpha = 0.15f))
                    .border(1.dp, PurpleEvolution, CutCornerShape(4.dp))
                    .clickable {
                        showAICreator = !showAICreator
                        showCustomCreator = false
                    }
                    .testTag("ai_creator_toggle"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "AI QUEST SYNTHESIS",
                    color = PurpleEvolution,
                    fontSize = 11.sp,
                    letterSpacing = 0.5.sp,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        // Animated Fields for Custom Quest Form
        AnimatedVisibility(visible = showCustomCreator) {
            Spacer(modifier = Modifier.height(12.dp))
            TacticalPanel(
                title = "Quest Calibration parameters",
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = customTitle,
                    onValueChange = { customTitle = it },
                    label = { Text("Quest Title (e.g. Bodybuilding Routine)") },
                    textStyle = LocalTextStyle.current.copy(color = Color.White),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        focusedContainerColor = Color(0xFF0C1021),
                        unfocusedContainerColor = Color(0xFF090D1C),
                        focusedBorderColor = CyanGlow
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_quest_title_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = customDesc,
                    onValueChange = { customDesc = it },
                    label = { Text("Actionable description (e.g. 3 sets of pullups)") },
                    textStyle = LocalTextStyle.current.copy(color = Color.White),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        focusedContainerColor = Color(0xFF0C1021),
                        unfocusedContainerColor = Color(0xFF090D1C),
                        focusedBorderColor = CyanGlow
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_quest_desc_input")
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Stat category selector drop down simulated
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("TARGET STAT", color = SilverText, fontSize = 9.sp)
                        StatSpinnerSimulator(selected = customStat, onSelected = { customStat = it })
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("DIFFICULTY", color = SilverText, fontSize = 9.sp)
                        DifficultySpinnerSimulator(selected = customDiff, onSelected = { customDiff = it })
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("DIMENSION/CATEGORY", color = SilverText, fontSize = 9.sp)
                        QuestCategorySpinnerSimulator(selected = customCat, onSelected = { customCat = it })
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Dungeon focus timer (Min)", color = SilverText, fontSize = 9.sp)
                        TimeLimitSpinnerSimulator(selected = customTimeLimit, onSelected = { customTimeLimit = it })
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(CutCornerShape(8.dp))
                        .background(CyanGlow)
                        .clickable {
                            if (customTitle.trim().isNotEmpty()) {
                                onReviewQuest(customTitle, customDesc, customStat)
                            }
                        }
                        .testTag("submit_custom_quest"),
                    contentAlignment = Alignment.Center
                ) {
                    Text("CONVERT TO QUEST SYSTEM REVIEW", color = DarkBg, fontSize = 12.sp, letterSpacing = 1.sp)
                }
            }
        }

        // Animated Fields for AI Dialog Calibrator
        AnimatedVisibility(visible = showAICreator) {
            Spacer(modifier = Modifier.height(12.dp))
            TacticalPanel(
                title = "AI Quest Calibrator Matrix",
                glowColor = PurpleEvolution,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "DESCRIBE CONTEXT (e.g. 'Struggling with focus today', 'Feeling strong, need muscle routines')",
                    color = SilverText,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = aiContextStr,
                    onValueChange = { aiContextStr = it },
                    placeholder = { Text("Enter current physical or focal state...", color = Color.Gray) },
                    textStyle = LocalTextStyle.current.copy(color = Color.White),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        focusedContainerColor = Color(0xFF0C1021),
                        unfocusedContainerColor = Color(0xFF090D1C),
                        focusedBorderColor = PurpleEvolution
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .testTag("ai_quest_input")
                )
                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(CutCornerShape(8.dp))
                        .background(PurpleEvolution)
                        .clickable {
                            if (aiContextStr.trim().isNotEmpty()) {
                                isAISpawning = true
                                onSpawnAIQuests(aiContextStr)
                                aiContextStr = ""
                                showAICreator = false
                                isAISpawning = false
                            }
                        }
                        .testTag("submit_ai_synthesis"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isAISpawning) "CALIBRE SYSTEM DIRECTING..." else "SYNTHESIZE AI QUEST DECK",
                        color = PureWhite,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Category Filter list
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categories.take(4).forEach { cat ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (filterCategory == cat) PanelBgLighter else Color(0x33101530))
                        .border(
                            0.5.dp,
                            if (filterCategory == cat) CyanGlow else Color(0xFF1E293B),
                            RoundedCornerShape(4.dp)
                        )
                        .clickable { filterCategory = cat }
                        .testTag("filter_${cat.lowercase().replace(" ", "")}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = cat,
                        color = if (filterCategory == cat) PureWhite else SilverText,
                        fontSize = 10.sp
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categories.drop(4).forEach { cat ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (filterCategory == cat) PanelBgLighter else Color(0x33101530))
                        .border(
                            0.5.dp,
                            if (filterCategory == cat) CyanGlow else Color(0xFF1E293B),
                            RoundedCornerShape(4.dp)
                        )
                        .clickable { filterCategory = cat }
                        .testTag("filter_${cat.lowercase().replace(" ", "")}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = cat,
                        color = if (filterCategory == cat) PureWhite else SilverText,
                        fontSize = 10.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Quests Lists
        val filteredList = questsList.filter {
            filterCategory == "All" || it.category.lowercase().contains(filterCategory.lowercase())
        }

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "NO ACTIVE QUEST REVELATIONS",
                        color = Color.Gray,
                        fontSize = 14.sp,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Configure custom workout routines or trigger AI Quest synthesis above.",
                        color = Color.DarkGray,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 90.dp)
            ) {
                items(filteredList, key = { it.id }) { quest ->
                    QuestCardItem(
                        quest = quest,
                        activeTimerSeconds = activeTimerSeconds,
                        isTimerRunning = isTimerRunning,
                        timerQuestId = timerQuestId,
                        onComplete = { onCompleteQuest(quest.id) },
                        onDelete = { onDeleteQuest(quest) },
                        onStartTimer = { onStartFocusTimer(quest.id, quest.timeLimitSeconds) },
                        onPauseTimer = onPauseFocusTimer,
                        onStopTimer = onStopFocusTimer
                    )
                }
            }
        }
    }

    if (isQuestReviewing) {
        AlertDialog(
            onDismissRequest = {},
            title = null,
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                ) {
                    CircularProgressIndicator(color = CyanGlow)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "TRANSMITTING BIOMASS TO SYSTEM PORTAL...",
                        color = Color.White,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            },
            confirmButton = {},
            containerColor = PanelBg
        )
    }

    if (questReviewResult != null) {
        AlertDialog(
            onDismissRequest = onClearReviewResult,
            title = {
                Text(
                    text = "SYSTEM QUEST CALIBRATION APPROVED",
                    color = CyanGlow,
                    fontSize = 14.sp,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "The Solo Leveling system has analyzed your custom parameters. To secure evolutionary alignment, answer or focus on the following core queries during action execution:",
                        color = PureWhite,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )

                    questReviewResult.questions.forEach { question ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF0F172A))
                                .border(0.5.dp, PurpleEvolution, RoundedCornerShape(4.dp))
                                .padding(8.dp)
                        ) {
                            Text(
                                text = "⚔️ $question",
                                color = PureWhite,
                                fontSize = 11.sp,
                                lineHeight = 15.sp,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(AbilityPointGold.copy(alpha = 0.1f))
                            .border(0.5.dp, AbilityPointGold, RoundedCornerShape(4.dp))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = "SYSTEM VOICE: ${questReviewResult.advice}",
                            color = AbilityPointGold,
                            fontSize = 10.sp,
                            lineHeight = 15.sp
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onInsertUserQuest(
                            customTitle,
                            customDesc,
                            customCat,
                            customStat,
                            customDiff,
                            1,
                            customTimeLimit
                        )
                        customTitle = ""
                        customDesc = ""
                        onClearReviewResult()
                        showCustomCreator = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CyanGlow)
                ) {
                    Text("ACCEPT & BIND TO SOUL", color = Color.Black, fontSize = 11.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = onClearReviewResult) {
                    Text("RE-CALIBRATE", color = SilverText)
                }
            },
            containerColor = PanelBg,
            textContentColor = PureWhite
        )
    }
}

@Composable
fun QuestCardItem(
    quest: Quest,
    activeTimerSeconds: Int,
    isTimerRunning: Boolean,
    timerQuestId: Int?,
    onComplete: () -> Unit,
    onDelete: () -> Unit,
    onStartTimer: () -> Unit,
    onPauseTimer: () -> Unit,
    onStopTimer: () -> Unit
) {
    val (diffColor, catGlow) = when (quest.difficulty.lowercase()) {
        "sovereign" -> Pair(PurpleEvolution, PurpleEvolution)
        "hard" -> Pair(RedDebuff, RedDebuff)
        "light" -> Pair(VitalityTeal, VitalityTeal)
        else -> Pair(CyanGlow, CyanGlow)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CutCornerShape(8.dp))
            .background(if (quest.isCompleted) Color(0xFF040B13) else PanelBg)
            .border(
                width = 1.dp,
                color = if (quest.isCompleted) Color(0xFF1E2837) else if (timerQuestId == quest.id) CyanGlow else Color(0xFF15193B),
                shape = CutCornerShape(8.dp)
            )
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(catGlow)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${quest.category.uppercase()} // DIFFICULTY [${quest.difficulty.uppercase()}]",
                            color = diffColor,
                            fontSize = 9.sp,
                            letterSpacing = 1.sp,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    
                    Text(
                        text = quest.title,
                        color = if (quest.isCompleted) Color.Gray else PureWhite,
                        fontSize = 16.sp,
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                if (!quest.isCompleted) {
                    Checkbox(
                        checked = quest.isCompleted,
                        onCheckedChange = { onComplete() },
                        colors = CheckboxDefaults.colors(
                            checkedColor = CyanGlow,
                            uncheckedColor = Color(0xFF475569)
                        ),
                        modifier = Modifier.testTag("complete_checkbox_${quest.id}")
                    )
                } else {
                    IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Quest",
                            tint = Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = quest.description,
                color = Color.LightGray.copy(alpha = 0.8f),
                fontSize = 12.sp,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Focus points rewarded indicators
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF0F172A))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .border(0.5.dp, Color(0xFF334155))
                    ) {
                        Text(
                            text = "${quest.statTarget.uppercase()} +${quest.statReward}",
                            color = Color.Yellow,
                            fontSize = 9.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF0F172A))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .border(0.5.dp, Color(0xFF334155))
                    ) {
                        Text(
                            text = "+${quest.xpReward} XP",
                            color = CyanGlow,
                            fontSize = 9.sp
                        )
                    }
                }

                // If timer exists on active quest
                if (quest.timeLimitSeconds > 0 && !quest.isCompleted) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (timerQuestId == quest.id) {
                            val minutes = activeTimerSeconds / 60
                            val seconds = activeTimerSeconds % 60
                            Text(
                                text = String.format("%02d:%02d", minutes, seconds),
                                color = CyanGlow,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(end = 8.dp),
                                style = MaterialTheme.typography.labelLarge
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isTimerRunning) RedDebuff else CyanGlow)
                                    .clickable {
                                        if (isTimerRunning) onPauseTimer() else onStartTimer()
                                    }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (isTimerRunning) "PAUSE" else "RESUME",
                                    color = DarkBg,
                                    fontSize = 10.sp
                                )
                            }
                        } else {
                            // Show initial focus duration
                            Text(
                                text = "${quest.timeLimitSeconds / 60}:00",
                                color = SilverText,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(CyanGlow)
                                    .clickable { onStartTimer() }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                    .testTag("start_timer_${quest.id}")
                            ) {
                                Text(
                                    text = "ENTER DUNGEON",
                                    color = DarkBg,
                                    fontSize = 10.sp,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Simulators for Quest Form Drops
@Composable
fun StatSpinnerSimulator(selected: String, onSelected: (String) -> Unit) {
    val stats = listOf("Strength", "Intelligence", "Focus", "Vitality", "Discipline", "Communication", "Creativity", "Emotional Control", "Self Dependence", "Wealth", "Mind", "Social Growth")
    var expanded by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFF0F172A))
            .border(0.5.dp, Color(0xFF1E293B), RoundedCornerShape(4.dp))
            .clickable { expanded = !expanded }
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(text = selected, color = PureWhite, fontSize = 12.sp)
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.background(PanelBg)) {
            stats.forEach { stat ->
                DropdownMenuItem(
                    text = { Text(stat, color = PureWhite) },
                    onClick = {
                        onSelected(stat)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun DifficultySpinnerSimulator(selected: String, onSelected: (String) -> Unit) {
    val diffs = listOf("Light", "Medium", "Hard", "Sovereign")
    var expanded by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFF0F172A))
            .border(0.5.dp, Color(0xFF1E293B), RoundedCornerShape(4.dp))
            .clickable { expanded = !expanded }
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(text = selected, color = PureWhite, fontSize = 12.sp)
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.background(PanelBg)) {
            diffs.forEach { diff ->
                DropdownMenuItem(
                    text = { Text(diff, color = PureWhite) },
                    onClick = {
                        onSelected(diff)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun QuestCategorySpinnerSimulator(selected: String, onSelected: (String) -> Unit) {
    val cats = listOf("Workout", "Recovery", "Daily", "Dungeon", "Secret")
    var expanded by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFF0F172A))
            .border(0.5.dp, Color(0xFF1E293B), RoundedCornerShape(4.dp))
            .clickable { expanded = !expanded }
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(text = selected, color = PureWhite, fontSize = 12.sp)
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.background(PanelBg)) {
            cats.forEach { cat ->
                DropdownMenuItem(
                    text = { Text(cat, color = PureWhite) },
                    onClick = {
                        onSelected(cat)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun TimeLimitSpinnerSimulator(selected: Int, onSelected: (Int) -> Unit) {
    val times = listOf(0, 15, 25, 45, 60)
    var expanded by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFF0F172A))
            .border(0.5.dp, Color(0xFF1E293B), RoundedCornerShape(4.dp))
            .clickable { expanded = !expanded }
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(text = if (selected == 0) "No Focus Timer" else "$selected Minutes", color = PureWhite, fontSize = 12.sp)
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.background(PanelBg)) {
            times.forEach { t ->
                DropdownMenuItem(
                    text = { Text(if (t == 0) "No Focus Timer" else "$t Minutes", color = PureWhite) },
                    onClick = {
                        onSelected(t)
                        expanded = false
                    }
                )
            }
        }
    }
}
