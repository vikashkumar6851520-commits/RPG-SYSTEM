package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.ui.components.TacticalPanel
import com.example.ui.theme.*

@Composable
fun OnboardingScreen(
    onOnboardingSubmitted: (
        name: String,
        fitness: String,
        consistency: String,
        study: String,
        stress: String,
        comm: String,
        lifestyle: String,
        independence: String
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var step by remember { mutableIntStateOf(1) }

    // Onboarding answers
    var fitness by remember { mutableStateOf("Intermediate (Calisthenics, run twice a week)") }
    var consistency by remember { mutableStateOf("Moderate (Can maintain for a few weeks, struggles with habits)") }
    var studyFocus by remember { mutableStateOf("Medium (Can stay focused for 30 mins with effort)") }
    var stressResilience by remember { mutableStateOf("Balanced (Manage mild stress, occasionally burns out)") }
    var communicationState by remember { mutableStateOf("Capable (Comfortable speaking, rarely leads)") }
    var lifestyleState by remember { mutableStateOf("Active but irregular sleep schedules") }
    var independenceIndex by remember { mutableStateOf("Self-reliant (Can cook healthy meals, manages daily needs)") }

    var isAwakening by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(16.dp)
            .verticalScroll(scrollState),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 500.dp)
        ) {
            Text(
                text = "EVOLUTION SYSTEM",
                fontSize = 28.sp,
                letterSpacing = 4.sp,
                color = CyanGlow,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "HUMAN AWAKENING PROTOCOL",
                fontSize = 11.sp,
                letterSpacing = 2.sp,
                color = SilverText,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )

            if (isAwakening) {
                // Awakening evaluation phase
                TacticalPanel(
                    title = "Central Calibration",
                    glowColor = PurpleEvolution,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "CALIBRATING STATS MATRIX...",
                        color = PureWhite,
                        fontSize = 16.sp,
                        letterSpacing = 1.sp,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    LinearProgressIndicator(
                        color = CyanGlow,
                        trackColor = Color(0xFF0F172A),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CutCornerShape(2.dp))
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "AI System analyzing physical profile, cognitive focusing capacity, emotional control vectors, and life resilience limits. Starting stats and awakening tier are being generated ethically...",
                        color = SilverText,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            } else {
                when (step) {
                    1 -> {
                        TacticalPanel(
                            title = "User Registration",
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "IDENTIFY YOUR COGNITIVE FREQUENCY",
                                color = PureWhite,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Player Name (e.g. Vikash)") },
                                textStyle = LocalTextStyle.current.copy(color = Color.White),
                                keyboardActions = androidx.compose.foundation.text.KeyboardActions.Default,
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedContainerColor = Color(0xFF0C1021),
                                    unfocusedContainerColor = Color(0xFF090D1C),
                                    focusedBorderColor = CyanGlow,
                                    unfocusedBorderColor = Color(0xFF1E293B)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("name_input")
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(CutCornerShape(8.dp))
                                    .background(if (name.trim().isEmpty()) Color.Gray else CyanGlow)
                                    .clickable(enabled = name.trim().isNotEmpty()) { step = 2 }
                                    .testTag("onboarding_next_1"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "INITIALIZE STATS PROBING",
                                    color = if (name.trim().isEmpty()) Color.DarkGray else DarkBg,
                                    fontSize = 12.sp,
                                    letterSpacing = 1.sp,
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                        }
                    }

                    2 -> {
                        TacticalPanel(
                            title = "Physical & Consistency calibration",
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "CALIBRATE VITALITY LEVELS",
                                color = PureWhite,
                                fontSize = 13.sp,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            
                            // Question A: Fitness
                            OnboardingRadioGroup(
                                options = listOf(
                                    "Novice (Little to no structured physical exercise)",
                                    "Intermediate (Calisthenics, run twice a week)",
                                    "Advanced Warrior (High stamina, bodybuilding, hybrid workouts)"
                                ),
                                selectedOption = fitness,
                                onSelectionChanged = { fitness = it }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "CALIBRATE CONSISTENCY ENGINE",
                                color = PureWhite,
                                fontSize = 13.sp,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            
                            // Question B: Consistency
                            OnboardingRadioGroup(
                                options = listOf(
                                    "Struggling (I start programs but drop them within days)",
                                    "Moderate (Can maintain for a few weeks, struggles with habits)",
                                    "Disciplined (High personal task management capabilities)"
                                ),
                                selectedOption = consistency,
                                onSelectionChanged = { consistency = it }
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                TextButton(onClick = { step = 1 }) { Text("BACK", color = SilverText) }
                                Box(
                                    modifier = Modifier
                                        .width(180.dp)
                                        .height(44.dp)
                                        .clip(CutCornerShape(8.dp))
                                        .background(CyanGlow)
                                        .clickable { step = 3 }
                                        .testTag("onboarding_next_2"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("PROCEED", color = DarkBg, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    3 -> {
                        TacticalPanel(
                            title = "Intelligence & Mental Calibrator",
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "CALIBRATE COGNITIVE FOCUS LIMITS",
                                color = PureWhite,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            OnboardingRadioGroup(
                                options = listOf(
                                    "Low (Easily distracted within 5-10 minutes)",
                                    "Medium (Can stay focused for 30 mins with effort)",
                                    "Deep Scholar (Can isolate for 1-2 hours of Deep Work trials)"
                                ),
                                selectedOption = studyFocus,
                                onSelectionChanged = { studyFocus = it }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "CALIBRATE EMOTIONAL CONTROL & STRESS RESILIENCE",
                                color = PureWhite,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            OnboardingRadioGroup(
                                options = listOf(
                                    "Vulnerable (Anxious under pressure, easy burnout)",
                                    "Balanced (Manage mild stress, occasionally gets overwhelmed)",
                                    "Zen Archon (Extreme clarity under chaos, rarely panic)"
                                ),
                                selectedOption = stressResilience,
                                onSelectionChanged = { stressResilience = it }
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                TextButton(onClick = { step = 2 }) { Text("BACK", color = SilverText) }
                                Box(
                                    modifier = Modifier
                                        .width(180.dp)
                                        .height(44.dp)
                                        .clip(CutCornerShape(8.dp))
                                        .background(CyanGlow)
                                        .clickable { step = 4 }
                                        .testTag("onboarding_next_3"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("PROCEED", color = DarkBg, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    4 -> {
                        TacticalPanel(
                            title = "Survival Skills & Independence Probing",
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "CALIBRATE SOCIAL & COMMUNICATION MATRIX",
                                color = PureWhite,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            OnboardingRadioGroup(
                                options = listOf(
                                    "Reserved (Struggles with fear of rejection, anxious in groups)",
                                    "Capable (Comfortable speaking, rarely leads)",
                                    "Guild Leader (Assertive communicator, natural commander)"
                                ),
                                selectedOption = communicationState,
                                onSelectionChanged = { communicationState = it }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "CALIBRATE INDEPENDENCE INDEX",
                                color = PureWhite,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            OnboardingRadioGroup(
                                options = listOf(
                                    "Dependent (Rely mostly on deliveries, others clean space)",
                                    "Self-reliant (Can cook healthy meals, manages daily needs)",
                                    "Self-dependent Sovereign (100% self-sustained survival skill)"
                                ),
                                selectedOption = independenceIndex,
                                onSelectionChanged = { independenceIndex = it }
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                TextButton(onClick = { step = 3 }) { Text("BACK", color = SilverText) }
                                Box(
                                    modifier = Modifier
                                        .width(180.dp)
                                        .height(44.dp)
                                        .clip(CutCornerShape(8.dp))
                                        .background(PurpleEvolution)
                                        .clickable {
                                            isAwakening = true
                                            onOnboardingSubmitted(
                                                name,
                                                fitness,
                                                consistency,
                                                studyFocus,
                                                stressResilience,
                                                communicationState,
                                                lifestyleState,
                                                independenceIndex
                                            )
                                        }
                                        .testTag("onboarding_finish"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("AWAKEN SYSTEM", color = PureWhite, fontSize = 12.sp, letterSpacing = 1.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingRadioGroup(
    options: List<String>,
    selectedOption: String,
    onSelectionChanged: (String) -> Unit
) {
    Column {
        options.forEach { option ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(
                        width = 1.dp,
                        color = if (selectedOption == option) CyanGlow else Color(0xFF1E293B),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .background(if (selectedOption == option) Color(0xFF0A1E2F) else Color(0x221E293B))
                    .clickable { onSelectionChanged(option) }
                    .padding(12.dp)
            ) {
                RadioButton(
                    selected = (selectedOption == option),
                    onClick = { onSelectionChanged(option) },
                    colors = RadioButtonDefaults.colors(
                        selectedColor = CyanGlow,
                        unselectedColor = Color(0xFF475569)
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = option,
                    color = if (selectedOption == option) PureWhite else SilverText,
                    fontSize = 12.sp
                )
            }
        }
    }
}
