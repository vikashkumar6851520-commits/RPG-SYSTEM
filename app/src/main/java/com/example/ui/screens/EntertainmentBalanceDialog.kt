package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.EntertainmentCheckResult
import com.example.ui.components.TacticalPanel
import com.example.ui.theme.*

@Composable
fun EntertainmentBalanceDialog(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    isChecking: Boolean,
    result: EntertainmentCheckResult?,
    onCheck: (String) -> Unit
) {
    var queryStr by remember { mutableStateOf("") }

    if (!isOpen) return

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.8f))
            .clickable { onDismiss() }
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .background(PanelBg, CutCornerShape(12.dp))
                .border(2.dp, PurpleEvolution, CutCornerShape(12.dp))
                .clickable(enabled = false) { } // prevent bubble click
                .padding(24.dp)
        ) {
            Text(
                text = "DOPAMINE CALIBRATION PROTOCOL",
                color = PurpleEvolution,
                fontSize = 16.sp,
                letterSpacing = 1.sp,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "CALIBRATE RECREATIONAL INTAKE WITH COGNITIVE METRICS",
                color = SilverText,
                fontSize = 9.sp,
                letterSpacing = 0.5.sp,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (result == null) {
                Text(
                    text = "ENTER PLANNED ENTERTAINMENT (e.g. 'I want to watch YouTube Reels for 30 minutes')",
                    color = SilverText,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                OutlinedTextField(
                    value = queryStr,
                    onValueChange = { queryStr = it },
                    placeholder = { Text("What recreational tool are you requesting?", color = Color.Gray) },
                    textStyle = LocalTextStyle.current.copy(color = Color.White),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        focusedContainerColor = Color(0xFF0C1021),
                        unfocusedContainerColor = Color(0xFF090D1C),
                        focusedBorderColor = PurpleEvolution
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .testTag("dopamine_request_input")
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("ABORT", color = SilverText)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1.5f)
                            .height(40.dp)
                            .clip(CutCornerShape(4.dp))
                            .background(if (queryStr.trim().isEmpty() || isChecking) Color.Gray else PurpleEvolution)
                            .clickable(enabled = queryStr.trim().isNotEmpty() && !isChecking) {
                                onCheck(queryStr)
                            }
                            .testTag("dopamine_request_submit"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isChecking) "CALIBRATING QUANTUMS..." else "COMPUTE BALANCE",
                            color = PureWhite,
                            fontSize = 11.sp,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            } else {
                // Show dynamic recommendation results
                val decisionColor = when (result.decision.uppercase()) {
                    "APPROVED" -> VitalityTeal
                    "CRITICAL", "EXHAUSTED" -> RedDebuff
                    else -> AbilityPointGold
                }

                Text(
                    text = "DOPAMINE RESOLUTION: ${result.decision}",
                    color = decisionColor,
                    fontSize = 14.sp,
                    style = MaterialTheme.typography.titleMedium
                )
                
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "RECOMMENDED MAXIMUM TIME: ${result.recommendedLimitMinutes} MINUTES",
                    color = PureWhite,
                    fontSize = 12.sp,
                    style = MaterialTheme.typography.bodyLarge
                )

                Spacer(modifier = Modifier.height(6.dp))

                if (result.condition.isNotEmpty() && result.condition != "empty") {
                    Text(
                        text = "ACTIVE REQUIREMENT: ${result.condition.uppercase()}",
                        color = AbilityPointGold,
                        fontSize = 11.sp,
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "SYSTEM ADVICE:\n${result.commentary}",
                    color = SilverText,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    modifier = Modifier
                        .background(Color(0xFF070A1A))
                        .padding(12.dp)
                        .fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(CutCornerShape(4.dp))
                        .background(CyanGlow)
                        .clickable { onDismiss() }
                        .testTag("dopamine_dismiss"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "ACKNOWLEDGE CALIBRATION",
                        color = DarkBg,
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
