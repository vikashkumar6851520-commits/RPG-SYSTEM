package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ReflectionLog
import com.example.ui.components.TacticalPanel
import com.example.ui.theme.*

@Composable
fun ReflectionScreen(
    logsList: List<ReflectionLog>,
    isSubmitting: Boolean,
    onReflectionSubmitted: (
        energyLevel: Int,
        learned: String,
        drained: String,
        improved: String,
        meaningful: String,
        avoiding: String
    ) -> Unit
) {
    val scrollState = rememberScrollState()

    // Form states
    var subjectiveEnergy by remember { mutableFloatStateOf(3f) }
    var qLearned by remember { mutableStateOf("") }
    var qDrained by remember { mutableStateOf("") }
    var qImproved by remember { mutableStateOf("") }
    var qMeaningful by remember { mutableStateOf("") }
    var qAvoiding by remember { mutableStateOf("") }

    var selectedTab by remember { mutableStateOf("New Reflection") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Titles
        Text(
            text = "REFLECTION CHAMBER",
            color = PureWhite,
            fontSize = 24.sp,
            letterSpacing = 2.sp,
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = "NIGHT RECALIBRATION & CONSCIOUSNESS HARMONIZATION",
            color = SilverText,
            fontSize = 10.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )

        // Tab Selector (New Reflection vs Historic logs)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(32.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (selectedTab == "New Reflection") PanelBgLighter else Color(0x33101530))
                    .border(
                        0.5.dp,
                        if (selectedTab == "New Reflection") CyanGlow else Color(0xFF1E293B),
                        RoundedCornerShape(4.dp)
                    )
                    .clickable { selectedTab = "New Reflection" }
                    .testTag("reflection_new_tab"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "AWAKEN RECALIBRATION",
                    color = if (selectedTab == "New Reflection") PureWhite else SilverText,
                    fontSize = 10.sp,
                    letterSpacing = 0.5.sp
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(32.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (selectedTab == "Historic Logs") PanelBgLighter else Color(0x33101530))
                    .border(
                        0.5.dp,
                        if (selectedTab == "Historic Logs") CyanGlow else Color(0xFF1E293B),
                        RoundedCornerShape(4.dp)
                    )
                    .clickable { selectedTab = "Historic Logs" }
                    .testTag("reflection_history_tab"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "HISTORIC VAULTS (${logsList.size})",
                    color = if (selectedTab == "Historic Logs") PureWhite else SilverText,
                    fontSize = 11.sp,
                    letterSpacing = 0.5.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (selectedTab == "New Reflection") {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    TacticalPanel(
                        title = "Energy Capacity metrics",
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "SUBJECTIVE COGNITIVE ENERGY STATS",
                            fontSize = 11.sp,
                            color = SilverText
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Exhausted (debuffed)", color = RedDebuff, fontSize = 10.sp)
                            Text(
                                text = subjectiveEnergy.toInt().toString(),
                                color = CyanGlow,
                                fontSize = 24.sp,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(text = "Unstoppable (Optimal)", color = VitalityTeal, fontSize = 10.sp)
                        }
                        Slider(
                            value = subjectiveEnergy,
                            onValueChange = { subjectiveEnergy = it },
                            valueRange = 1f..5f,
                            steps = 3,
                            colors = SliderDefaults.colors(
                                thumbColor = CyanGlow,
                                activeTrackColor = CyanGlow,
                                inactiveTrackColor = Color(0xFF1E293B)
                            )
                        )
                    }

                    TacticalPanel(
                        title = "Cognitive Assessment questions",
                        glowColor = PurpleEvolution,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Q1: What did you learn?
                        OutlinedTextField(
                            value = qLearned,
                            onValueChange = { qLearned = it },
                            label = { Text("What did you read, practice or learn today?") },
                            textStyle = LocalTextStyle.current.copy(color = Color.White),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                focusedContainerColor = Color(0xFF0C1021),
                                unfocusedContainerColor = Color(0xFF090D1C),
                                focusedBorderColor = CyanGlow
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reflection_q1")
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Q2: What was draining?
                        OutlinedTextField(
                            value = qDrained,
                            onValueChange = { qDrained = it },
                            label = { Text("What event or action drained your concentration?") },
                            textStyle = LocalTextStyle.current.copy(color = Color.White),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                focusedContainerColor = Color(0xFF0C1021),
                                unfocusedContainerColor = Color(0xFF090D1C),
                                focusedBorderColor = CyanGlow
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reflection_q2")
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Q3: What improved?
                        OutlinedTextField(
                            value = qImproved,
                            onValueChange = { qImproved = it },
                            label = { Text("What did you perform better than yesterday?") },
                            textStyle = LocalTextStyle.current.copy(color = Color.White),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                focusedContainerColor = Color(0xFF0C1021),
                                unfocusedContainerColor = Color(0xFF090D1C),
                                focusedBorderColor = CyanGlow
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reflection_q3")
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Q4: Meaningful
                        OutlinedTextField(
                            value = qMeaningful,
                            onValueChange = { qMeaningful = it },
                            label = { Text("What activity felt most deep & positive today?") },
                            textStyle = LocalTextStyle.current.copy(color = Color.White),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                focusedContainerColor = Color(0xFF0C1021),
                                unfocusedContainerColor = Color(0xFF090D1C),
                                focusedBorderColor = CyanGlow
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reflection_q4")
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Q5: Self avoiding
                        OutlinedTextField(
                            value = qAvoiding,
                            onValueChange = { qAvoiding = it },
                            label = { Text("What challenging action are you actively avoiding?") },
                            textStyle = LocalTextStyle.current.copy(color = Color.White),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                focusedContainerColor = Color(0xFF0C1021),
                                unfocusedContainerColor = Color(0xFF090D1C),
                                focusedBorderColor = CyanGlow
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reflection_q5")
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(CutCornerShape(8.dp))
                            .background(if (isSubmitting) Color.Gray else CyanGlow)
                            .clickable(enabled = !isSubmitting && qLearned.isNotEmpty()) {
                                onReflectionSubmitted(
                                    subjectiveEnergy.toInt(),
                                    qLearned,
                                    qDrained,
                                    qImproved,
                                    qMeaningful,
                                    qAvoiding
                                )
                                // clear
                                qLearned = ""
                                qDrained = ""
                                qImproved = ""
                                qMeaningful = ""
                                qAvoiding = ""
                            }
                            .testTag("submit_reflection"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isSubmitting) "COMMUNING WITH MATRIX..." else "IGNITE CONSCIOUSNESS BALANCE",
                            color = DarkBg,
                            fontSize = 12.sp,
                            letterSpacing = 1.sp,
                            style = MaterialTheme.typography.titleSmall
                        )
                    }

                    Spacer(modifier = Modifier.height(90.dp))
                }
            }
        } else {
            // Historic list logs
            if (logsList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "HISTORIC MEMORY VAULTS EMPTY",
                        color = Color.Gray,
                        fontSize = 14.sp,
                        letterSpacing = 1.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    items(logsList) { log ->
                        HistoricLogCard(log = log)
                    }
                }
            }
        }
    }
}

@Composable
fun HistoricLogCard(log: ReflectionLog) {
    TacticalPanel(
        title = "Chamber entry: ${log.date}",
        glowColor = PurpleEvolution,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "SYSTEM MIND COMMENTARY:",
                fontSize = 10.sp,
                color = CyanGlow,
                letterSpacing = 1.sp
            )
            Text(
                text = log.aiCommentary,
                color = PureWhite,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                style = MaterialTheme.typography.bodyMedium
            )
            
            Spacer(modifier = Modifier.height(6.dp))
            Divider(color = Color(0xFF1E2849))
            Spacer(modifier = Modifier.height(4.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "INITIAL ENERGY STATE: [${log.energyLevel}/5]",
                    color = SilverText,
                    fontSize = 11.sp
                )
                Text(
                    text = "RECALIBRATION XP: +${log.xpGained}",
                    color = Color.Yellow,
                    fontSize = 11.sp
                )
            }
        }
    }
}
