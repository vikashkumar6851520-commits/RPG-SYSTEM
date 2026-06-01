package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.launch
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserStats
import com.example.ui.theme.*

/**
 * Premium cybermatic framed panel inspired by Solo Leveling HUD style.
 */
@Composable
fun TacticalPanel(
    modifier: Modifier = Modifier,
    title: String? = null,
    glowColor: Color = CyanGlow,
    borderColor: Color = PanelBgLighter,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .clip(CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp))
            .background(PanelBg)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(listOf(borderColor, glowColor.copy(alpha = 0.3f))),
                shape = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp)
            )
            .padding(16.dp)
    ) {
        Column {
            if (title != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    // Small neon indicator box
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(glowColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title.uppercase(),
                        color = PureWhite,
                        fontSize = 12.sp,
                        letterSpacing = 2.sp,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
            content()
        }
    }
}

/**
 * A beautiful glowing linear stat bar for individual real-life parameters.
 */
@Composable
fun GlowStatProgress(
    statName: String,
    value: Float,
    maxValue: Float = 100f,
    modifier: Modifier = Modifier,
    accentColor: Color = CyanGlow,
    onPointAllocate: (() -> Unit)? = null
) {
    val progress = (value / maxValue).coerceIn(0f, 1f)
    
    // Smooth width animation for HUD feel
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow),
        label = "statWidth"
    )

    Column(modifier = modifier.padding(vertical = 6.dp)) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    text = statName.uppercase(),
                    color = SilverText,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )
                Text(
                    text = String.format("%.2f", value),
                    color = PureWhite,
                    fontSize = 15.sp,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            
            if (onPointAllocate != null) {
                // Tactical allocation point button (+ icon)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CutCornerShape(4.dp))
                        .background(accentColor.copy(alpha = 0.15f))
                        .border(1.dp, accentColor, CutCornerShape(4.dp))
                        .clickable { onPointAllocate() }
                        .testTag("allocate_${statName.lowercase().replace(" ", "")}")
                ) {
                    Text(
                        text = "+",
                        color = accentColor,
                        fontSize = 18.sp,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(6.dp))
        
        // Custom animated status slider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(Color(0xFF070A1A))
                .border(0.5.dp, Color(0xFF1B2347))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.4f),
                                accentColor
                            )
                        )
                    )
                    .drawBehind {
                        // Cyan highlight overlay glow
                        drawRect(
                            color = accentColor.copy(alpha = 0.2f),
                            size = size
                        )
                    }
            )
        }
    }
}

/**
 * Immersive Rank Symbol emblem widget.
 */
@Composable
fun TacticalRankEmblem(
    rank: String,
    modifier: Modifier = Modifier
) {
    val (rankColor, rankLetter) = when (rank.lowercase()) {
        "iron" -> Pair(Color(0xFF8C96AC), "E")
        "bronze" -> Pair(Color(0xFFCD7F32), "D")
        "silver" -> Pair(Color(0xFFC0C0C0), "C")
        "gold" -> Pair(Color(0xFFFFD700), "B")
        "elite" -> Pair(Color(0xFF1E90FF), "A")
        "master" -> Pair(PurpleEvolution, "S")
        "monarch" -> Pair(CyanGlow, "X")
        else -> Pair(Color(0xFF8C96AC), "F")
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val borderGlowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 1800
                0.2f at 0
                0.7f at 900
                0.2f at 1800
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "borderGlow"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(72.dp)
            .drawBehind {
                val path = Path().apply {
                    // Draw futuristic double octagonal diamond
                    moveTo(size.width / 2f, 0f)
                    lineTo(size.width, size.height / 3f)
                    lineTo(size.width, 2f * size.height / 3f)
                    lineTo(size.width / 2f, size.height)
                    lineTo(0f, 2f * size.height / 3f)
                    lineTo(0f, size.height / 3f)
                    close()
                }
                drawPath(
                    path = path,
                    color = rankColor.copy(alpha = 0.12f)
                )
                drawPath(
                    path = path,
                    color = rankColor.copy(alpha = borderGlowAlpha),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = rankLetter,
                color = PureWhite,
                fontSize = 28.sp,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.alpha(0.9f)
            )
            Text(
                text = rank.uppercase(),
                color = rankColor,
                fontSize = 8.sp,
                letterSpacing = 1.sp,
                modifier = Modifier.alpha(0.81f)
            )
        }
    }
}

/**
 * Level Up visual overlay card complete with floating particles.
 */
@Composable
fun LevelUpOverlay(
    stats: UserStats,
    onDismiss: () -> Unit
) {
    val themeColor = getLevelThemeColor(stats.level)
    
    // Animate scale and rotation for jaw-dropping game feel excitation!
    val scaleAnim = remember { Animatable(0.6f) }
    val rotateAnim = remember { Animatable(-15f) }
    val alphaAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            rotateAnim.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
        launch {
            alphaAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(500)
            )
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.92f))
            .clickable { onDismiss() } // tap to dismiss
            .alpha(alphaAnim.value)
            .padding(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .widthIn(max = 480.dp)
                .graphicsLayer {
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                    rotationZ = rotateAnim.value
                }
                .background(PanelBg, CutCornerShape(16.dp))
                .border(2.dp, themeColor, CutCornerShape(16.dp))
                .padding(32.dp)
        ) {
            Text(
                text = "LEVEL UP",
                color = themeColor,
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
                style = MaterialTheme.typography.headlineLarge
            )
            
            Text(
                text = "AWAKENING THRESHOLD SURPASSED",
                color = SilverText,
                fontSize = 11.sp,
                letterSpacing = 2.sp,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )

            // Animated Diamond Rank representation
            TacticalRankEmblem(rank = stats.rank, modifier = Modifier.size(100.dp))
            
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "LEVEL ${stats.level}",
                color = PureWhite,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = "Ability Limits Expanded. Available Ability Points +5. Accessing stronger quest dimensions.",
                color = SilverText,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 16.dp, bottom = 24.dp),
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(CutCornerShape(8.dp))
                    .background(themeColor)
                    .clickable { onDismiss() }
                    .testTag("dismiss_level_up"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "CONFIRM AWAKENING",
                    color = Color.Black,
                    fontSize = 14.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
