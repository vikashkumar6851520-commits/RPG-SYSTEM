package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.data.model.UserStats
import com.example.ui.viewmodel.EvolutionViewModel
import com.example.ui.components.LevelUpOverlay
import com.example.ui.screens.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: EvolutionViewModel = viewModel()
                val statsState by viewModel.userStats.collectAsState()
                val questsList by viewModel.quests.collectAsState()
                val inventoryList by viewModel.inventory.collectAsState()
                val reflectionLogs by viewModel.logs.collectAsState()

                var currentTab by remember { mutableStateOf("Status") }
                var isDopamineCalibratorOpen by remember { mutableStateOf(false) }

                Box(modifier = Modifier.fillMaxSize()) {
                    val stats = statsState

                    if (stats == null) {
                        // Display diagnostic and calibration onboarding if profile doesn't exist
                        OnboardingScreen(
                            onOnboardingSubmitted = { name, fitness, consistency, study, stress, comm, lifestyle, indep ->
                                viewModel.executeOnboarding(
                                    playerName = name,
                                    fitnessLevel = fitness,
                                    consistencyRating = consistency,
                                    studyFocus = study,
                                    stressManagement = stress,
                                    communicationSkill = comm,
                                    lifestyleHabit = lifestyle,
                                    independenceIndex = indep
                                )
                            }
                        )
                    } else {
                        // Character awakening system loaded successfully: display HUD
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            contentWindowInsets = WindowInsets.safeDrawing,
                            bottomBar = {
                                // Customized double cut-corner bottom HUD bar 
                                Column(
                                    modifier = Modifier
                                        .background(Color.Transparent)
                                        .windowInsetsPadding(WindowInsets.navigationBars)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(64.dp)
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))
                                                )
                                            )
                                            .border(
                                                width = 0.5.dp,
                                                color = Color(0xFF1E2849),
                                                shape = CutCornerShape(topStart = 12.dp, topEnd = 12.dp)
                                            )
                                            .background(PanelBg)
                                            .padding(horizontal = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceAround,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        BottomTabItem(
                                            label = "STATUS",
                                            isSelected = (currentTab == "Status"),
                                            onClick = { currentTab = "Status" },
                                            modifier = Modifier.weight(1f)
                                        )

                                        BottomTabItem(
                                            label = "QUESTS",
                                            isSelected = (currentTab == "Quests"),
                                            onClick = { currentTab = "Quests" },
                                            modifier = Modifier.weight(1f)
                                        )

                                        BottomTabItem(
                                            label = "CHAMBER",
                                            isSelected = (currentTab == "Chamber"),
                                            onClick = { currentTab = "Chamber" },
                                            modifier = Modifier.weight(1f)
                                        )

                                        BottomTabItem(
                                            label = "VAULT",
                                            isSelected = (currentTab == "Vault"),
                                            onClick = { currentTab = "Vault" },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        ) { innerPadding ->
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(DarkBg)
                                    .padding(innerPadding)
                            ) {
                                when (currentTab) {
                                    "Status" -> DashboardScreen(
                                        stats = stats,
                                        logsList = reflectionLogs,
                                        selectedMusicTheme = viewModel.selectedAudioTheme,
                                        onMusicThemeChanged = { viewModel.selectedAudioTheme = it },
                                        onPointAllocated = { viewModel.allocateAbilityPoint(it) },
                                        onOpenEntertainmentCalibrator = {
                                            viewModel.clearEntertainmentResult()
                                            isDopamineCalibratorOpen = true
                                        },
                                        onUpdateProfile = { name, avatarId, avatarUri ->
                                            viewModel.updateUserProfile(name, avatarId, avatarUri)
                                        },
                                        onUpdateMood = { mood ->
                                            viewModel.updateUserMood(mood)
                                        },
                                        isOracleConsulting = viewModel.isOracleConsulting,
                                        oracleResponse = viewModel.oracleResponse,
                                        onConsultOracle = { viewModel.consultAIOracle(it) },
                                        onClearOracle = { viewModel.clearOracleResponse() },
                                        onBindAccount = { email, pass -> viewModel.bindUserAccount(email, pass) },
                                        onSignOutAccount = { viewModel.signOutUserAccount() }
                                    )

                                    "Quests" -> QuestsScreen(
                                        questsList = questsList,
                                        activeTimerSeconds = viewModel.activeTimerSeconds,
                                        isTimerRunning = viewModel.isTimerRunning,
                                        timerQuestId = viewModel.timerQuestId,
                                        onCompleteQuest = { viewModel.completeQuest(it) },
                                        onDeleteQuest = { viewModel.deleteQuest(it) },
                                        onStartFocusTimer = { qId, secs -> viewModel.startTimer(qId, secs) },
                                        onPauseFocusTimer = { viewModel.pauseTimer() },
                                        onStopFocusTimer = { viewModel.stopTimer() },
                                        onInsertUserQuest = { title, desc, cat, stat, diff, prog, timer ->
                                            viewModel.addUserQuest(title, desc, cat, stat, diff, prog, timer)
                                        },
                                        onSpawnAIQuests = { viewModel.triggerAIDynamicQuests(it) },
                                        isQuestReviewing = viewModel.isQuestReviewing,
                                        questReviewResult = viewModel.questReviewResult,
                                        onReviewQuest = { title, desc, stat ->
                                            viewModel.reviewCustomQuest(title, desc, stat)
                                        },
                                        onClearReviewResult = { viewModel.clearQuestReviewResult() }
                                    )

                                    "Chamber" -> ReflectionScreen(
                                        logsList = reflectionLogs,
                                        isSubmitting = viewModel.isReflectionSubmitting,
                                        onReflectionSubmitted = { energy, learned, drained, improved, meaningful, avoiding ->
                                            viewModel.submitDailyReflection(energy, learned, drained, improved, meaningful, avoiding)
                                        }
                                    )

                                    "Vault" -> InventoryScreen(
                                        itemsList = inventoryList
                                    )
                                }
                            }
                        }

                        // Overlay Dialogs: Dopamine checker
                        EntertainmentBalanceDialog(
                            isOpen = isDopamineCalibratorOpen,
                            onDismiss = { isDopamineCalibratorOpen = false },
                            isChecking = viewModel.isEntertainmentChecking,
                            result = viewModel.entertainmentCheckResult,
                            onCheck = { viewModel.checkEntertainmentAllowance(it) }
                        )

                        // Level Up Cinematic Overlay
                        if (viewModel.showLevelUpAnimation && viewModel.levelUpStats != null) {
                            LevelUpOverlay(
                                stats = viewModel.levelUpStats!!,
                                onDismiss = { viewModel.dismissLevelUpAnimation() }
                            )
                        }

                        // Intrusion Alarm Overlay (Unskippable Constraint Alert)
                        if (viewModel.showIntrusionAlarm) {
                            com.example.ui.components.IntrusionAlarmOverlay(
                                title = viewModel.activeIntrusionTitle,
                                secondsLeft = viewModel.intrusionAlarmSecondsLeft,
                                onDismiss = { viewModel.dismissIntrusionAlarm() }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BottomTabItem(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeColor = CyanGlow
    val inactiveColor = Color(0xFF475569)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxHeight()
            .clickable { onClick() }
            .testTag("tab_${label.lowercase()}")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            Text(
                text = label,
                color = if (isSelected) activeColor else inactiveColor,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(modifier = Modifier.height(4.dp))
            // Active neon indicator line
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(2.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(if (isSelected) activeColor else Color.Transparent)
            )
        }
    }
}
