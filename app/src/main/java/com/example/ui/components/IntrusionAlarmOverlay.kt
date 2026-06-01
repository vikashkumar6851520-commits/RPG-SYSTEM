package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.*

@Composable
fun IntrusionAlarmOverlay(
    title: String,
    secondsLeft: Int,
    onDismiss: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Dialog(
        onDismissRequest = {
            if (secondsLeft <= 0) onDismiss()
        },
        properties = DialogProperties(
            dismissOnBackPress = secondsLeft <= 0,
            dismissOnClickOutside = secondsLeft <= 0
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(CutCornerShape(8.dp))
                .background(Color(0xFF0D0305))
                .border(1.5.dp, RedDebuff.copy(alpha = glowAlpha), CutCornerShape(8.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Warning Emblem
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(RedDebuff.copy(alpha = 0.15f))
                        .border(1.dp, RedDebuff, RoundedCornerShape(32.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "🚨",
                        fontSize = 32.sp,
                        modifier = Modifier.alpha(glowAlpha)
                    )
                }

                Text(
                    text = "CRITICAL COGNITIVE CALIBRATION",
                    color = RedDebuff,
                    fontSize = 11.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "SYSTEM ACTIVE LOCKOUT",
                    color = PureWhite,
                    fontSize = 20.sp,
                    letterSpacing = 0.5.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Objective completed: \"$title\". To secure permanent somatic adaptation and dopamine alignment, you MUST conduct deep breathing for the remaining focus window. Do not close this terminal.",
                    color = SilverText,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center
                )

                // Calibration Progress/Seconds Lock indicator
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .background(Color(0xFF1E0A0E))
                        .border(0.5.dp, RedDebuff, RoundedCornerShape(4.dp))
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (secondsLeft > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                progress = { secondsLeft.toFloat() / 15f },
                                modifier = Modifier.size(20.dp),
                                color = RedDebuff,
                                strokeWidth = 2.dp,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "STABILIZING NEURAL FREQUENCY: ${secondsLeft}s",
                                color = RedDebuff,
                                fontSize = 11.sp,
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Text(
                            text = "✅ SYSTEM ALIGNMENT COMPLETED. SAFE TO DE-ENGAGE",
                            color = VitalityTeal,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Unlock Button
                Button(
                    onClick = onDismiss,
                    enabled = secondsLeft <= 0,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (secondsLeft <= 0) RedDebuff else Color(0xFF1E1012),
                        disabledContainerColor = Color(0xFF150A0C),
                        disabledContentColor = Color.Gray
                    ),
                    shape = CutCornerShape(4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("dismiss_intrusion")
                ) {
                    Text(
                        text = if (secondsLeft > 0) "ARMED FOCUS CONSTRAINT [LOCKED]" else "DISMISS SYSTEM ALARM",
                        color = if (secondsLeft <= 0) Color.White else Color.Gray,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
