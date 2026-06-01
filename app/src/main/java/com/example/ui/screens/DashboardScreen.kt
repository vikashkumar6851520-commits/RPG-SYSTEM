package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.UserStats
import com.example.ui.components.GlowStatProgress
import com.example.ui.components.TacticalPanel
import com.example.ui.components.TacticalRankEmblem
import com.example.ui.theme.*

@Composable
fun DashboardScreen(
    stats: UserStats,
    logsList: List<com.example.data.model.ReflectionLog> = emptyList(),
    selectedMusicTheme: String,
    onMusicThemeChanged: (String) -> Unit,
    onPointAllocated: (String) -> Unit,
    onOpenEntertainmentCalibrator: () -> Unit,
    onUpdateProfile: (name: String, avatarId: String, avatarCustomUri: String?) -> Unit = { _, _, _ -> },
    onUpdateMood: (String) -> Unit = {},
    isOracleConsulting: Boolean = false,
    oracleResponse: String? = null,
    onConsultOracle: (String) -> Unit = {},
    onClearOracle: () -> Unit = {},
    onBindAccount: (String, String) -> Unit = { _, _ -> },
    onSignOutAccount: () -> Unit = {}
) {
    val scrollState = rememberScrollState()

    // Dialog trigger states
    var isProfileCalibratorOpen by remember { mutableStateOf(false) }
    var isGuideHandbookOpen by remember { mutableStateOf(false) }
    var activeStatsTab by remember { mutableStateOf("Matrix") } // "Matrix" or "Analytics Web"

    // Energy Status Tint Color
    val (energyColor, energyWord) = when (stats.energyStatus.lowercase()) {
        "low" -> Pair(RedDebuff, "DEBUFF: ACTIVE FATIGUE")
        "exhausted" -> Pair(RedDebuff, "CRITICAL EXHAUSTION")
        "balanced" -> Pair(AbilityPointGold, "BALANCED MIND")
        else -> Pair(VitalityTeal, "OPTIMAL STATE")
    }

    // Gentle Aura effect if high streak
    val transition = rememberInfiniteTransition(label = "streakGlow")
    val auraAlpha by transition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        DarkBg,
                        if (stats.energyStatus.lowercase() == "low" || stats.energyStatus.lowercase() == "exhausted") {
                            Color(0xFF14070A) // Reddish tint if exhausted
                        } else {
                            Color(0xFF040C1A) // Blueish tint
                        }
                    )
                )
            )
            .padding(horizontal = 16.dp)
            .verticalScroll(scrollState)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Main HUD Headers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "SYSTEM OS COCKPIT",
                    fontSize = 10.sp,
                    letterSpacing = 2.sp,
                    color = SilverText,
                    style = MaterialTheme.typography.labelSmall
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stats.name.uppercase(),
                        fontSize = 24.sp,
                        letterSpacing = 1.sp,
                        color = PureWhite,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "[EDIT ID]",
                        color = getLevelThemeColor(stats.level),
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp,
                        modifier = Modifier
                            .clickable { isProfileCalibratorOpen = true }
                            .padding(4.dp)
                    )
                }
            }
            
            // Manual Guide Trigger
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF0C1021))
                    .border(0.5.dp, getLevelThemeColor(stats.level), RoundedCornerShape(4.dp))
                    .clickable { isGuideHandbookOpen = true }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "OS GUIDE 📖",
                    color = getLevelThemeColor(stats.level),
                    fontSize = 10.sp,
                    letterSpacing = 0.5.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Character Status Card (Sovereign Leveling HUD Style)
        TacticalPanel(
            modifier = Modifier.fillMaxWidth(),
            borderColor = Color(0xFF161F42)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Customized avatar with selected choice portrayal
                Box(
                    modifier = Modifier.clickable { isProfileCalibratorOpen = true }
                ) {
                    RenderAvatar(
                        avatarId = stats.avatarId,
                        customUri = stats.avatarCustomUri,
                        modifier = Modifier.size(76.dp),
                        glowColor = getLevelThemeColor(stats.level)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "CLASS: ${stats.customClass.uppercase()}",
                        color = getLevelThemeColor(stats.level),
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "TITLE: ${stats.title.uppercase()}",
                        color = PureWhite,
                        fontSize = 14.sp,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(energyColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = energyWord.uppercase(),
                            color = energyColor,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                TacticalRankEmblem(rank = stats.rank, modifier = Modifier.size(68.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Level Progress and XP scale
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LEVEL ${stats.level}",
                    color = PureWhite,
                    fontSize = 14.sp,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${stats.xp} / ${stats.requiredXp} XP",
                    color = SilverText,
                    fontSize = 11.sp
                )
            }
            
            Spacer(modifier = Modifier.height(6.dp))

            // Glowing XP Progress bar
            val xpProgress = (stats.xp.toFloat() / stats.requiredXp).coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(Color(0xFF06091A))
                    .border(width = 0.5.dp, color = Color(0xFF1E2849))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(xpProgress)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(PurpleEvolution, CyanGlow)
                            )
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Mood State Synchronizer Control
        TacticalPanel(
            title = "Biological Sync: Personal Mood Balance",
            glowColor = VitalityTeal,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "CALIBRATE TODAY'S COGNITIVE ENERGY RESILIENCE",
                color = SilverText,
                fontSize = 9.sp,
                letterSpacing = 0.5.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            val moods = listOf(
                Pair("Balanced", "😐 Balanced"),
                Pair("Optimal", "😄 Optimal"),
                Pair("Stressed", "😰 Stressed"),
                Pair("Exhausted", "😴 Exhausted")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                moods.forEach { (moodId, label) ->
                    val isSelected = stats.moodState == moodId
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isSelected) PurpleEvolution else Color(0xFF0B1026))
                            .border(
                                width = 1.dp,
                                color = if (isSelected) CyanGlow else Color(0xFF1E2849),
                                shape = RoundedCornerShape(4.dp)
                            )
                            .clickable { onUpdateMood(moodId) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) PureWhite else SilverText,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            if (stats.moodState == "Stressed" || stats.moodState == "Exhausted") {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(RedDebuff.copy(alpha = 0.1f))
                        .border(0.5.dp, RedDebuff, RoundedCornerShape(4.dp))
                        .padding(8.dp)
                ) {
                    Text(
                        text = "⚠️ RESTORATION ACTIVE: System has automatically scaled down workouts & focus targets to somatic recovery pacing. Complete daily stretch/sleep tasks to protect consistency loops safely.",
                        color = RedDebuff,
                        fontSize = 9.5.sp,
                        lineHeight = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Available Ability Points banner if present
        if (stats.abilityPoints > 0) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clip(CutCornerShape(4.dp))
                    .background(AbilityPointGold.copy(alpha = 0.15f))
                    .border(1.dp, AbilityPointGold, CutCornerShape(4.dp))
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "UNASSIGNED ABILITY POINTS DETECTED: +${stats.abilityPoints}",
                        color = AbilityPointGold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "ALLOCATE BELOW",
                        color = AbilityPointGold,
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Stats Controls: Matrix lists vs Interactive Evolution Wave/Radar Graph
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (activeStatsTab == "Matrix") PanelBgLighter else Color(0xFF0B1026))
                    .border(
                        0.5.dp,
                        if (activeStatsTab == "Matrix") CyanGlow else Color(0xFF1E2849),
                        RoundedCornerShape(4.dp)
                    )
                    .clickable { activeStatsTab = "Matrix" },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "📜 RPG STAT VALUES",
                    color = if (activeStatsTab == "Matrix") PureWhite else SilverText,
                    fontSize = 11.sp,
                    letterSpacing = 0.5.sp
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (activeStatsTab == "Analytics Web") PanelBgLighter else Color(0xFF0B1026))
                    .border(
                        0.5.dp,
                        if (activeStatsTab == "Analytics Web") CyanGlow else Color(0xFF1E2849),
                        RoundedCornerShape(4.dp)
                    )
                    .clickable { activeStatsTab = "Analytics Web" },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "📊 EVOLUTION GRAPH 🕸️",
                    color = if (activeStatsTab == "Analytics Web") PureWhite else SilverText,
                    fontSize = 11.sp,
                    letterSpacing = 0.5.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (activeStatsTab == "Matrix") {
            // Stats Matrix layout
            TacticalPanel(
                title = "Awakened Stats Matrix",
                modifier = Modifier.fillMaxWidth()
            ) {
                val statsList = listOf(
                    Triple("Strength", stats.strength, CyanGlow),
                    Triple("Intelligence", stats.intelligence, PurpleEvolution),
                    Triple("Focus", stats.focus, CyanGlow),
                    Triple("Vitality", stats.vitality, VitalityTeal),
                    Triple("Discipline", stats.discipline, AbilityPointGold),
                    Triple("Communication", stats.communication, CyanGlow),
                    Triple("Creativity", stats.creativity, PurpleEvolution),
                    Triple("Emotional Control", stats.emotionalControl, VitalityTeal),
                    Triple("Self Dependence", stats.selfDependence, AbilityPointGold),
                    Triple("Wealth", stats.wealth, CyanGlow),
                    Triple("Mind", stats.mind, PurpleEvolution),
                    Triple("Social Growth", stats.socialGrowth, VitalityTeal)
                )

                statsList.forEach { (name, value, color) ->
                    GlowStatProgress(
                        statName = name,
                        value = value,
                        accentColor = color,
                        onPointAllocate = if (stats.abilityPoints > 0) {
                            { onPointAllocated(name) }
                        } else null
                    )
                }
            }
        } else {
            // Rendering our custom 12-axis radar canvas
            TacticalPanel(
                title = "Cybernet Evolutionary Analytics",
                modifier = Modifier.fillMaxWidth()
            ) {
                EvolutionRadarGraph(
                    stats = stats,
                    logsList = logsList,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Ambient System Controller card (Music Selection)
        TacticalPanel(
            title = "Aural Core System",
            glowColor = PurpleEvolution,
            borderColor = Color(0xFF1E1C38),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "CALIBRATE COGNITIVE EMISSION THEME",
                color = SilverText,
                fontSize = 10.sp,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Horizontal grid of audio options (Focus, Workout, Recovery, Reflection walk)
            val tracks = listOf("Focus", "Workout", "Reflection", "Night Walk", "Recovery")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tracks.take(3).forEach { track ->
                    AudioThemeItem(
                        title = track,
                        isSelected = (selectedMusicTheme == track),
                        onClick = { onMusicThemeChanged(track) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tracks.drop(3).forEach { track ->
                    AudioThemeItem(
                        title = track,
                        isSelected = (selectedMusicTheme == track),
                        onClick = { onMusicThemeChanged(track) },
                        modifier = Modifier.weight(1f)
                    )
                }
                // Custom Entertainment Balance button
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFFFB6C1).copy(alpha = 0.1f))
                        .border(0.5.dp, Color(0xFFFFB6C1), RoundedCornerShape(4.dp))
                        .clickable { onOpenEntertainmentCalibrator() }
                        .testTag("entertainment_trigger"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "BALANCE CHECK",
                        color = Color(0xFFFFB6C1),
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            // Animated status of song playing
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF070A1A))
                    .padding(12.dp)
            ) {
                // Waveforms
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier.width(36.dp)
                ) {
                    repeat(4) { index ->
                        val infiniteTransition = rememberInfiniteTransition(label = "wave")
                        val heightMultiplier by infiniteTransition.animateFloat(
                            initialValue = 0.2f,
                            targetValue = 1f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = 300 + index * 100, easing = LinearEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "waveMultiplier"
                        )
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height((18 * heightMultiplier).dp)
                                .background(CyanGlow)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "SYSTEM ACTIVE THEME",
                        color = Color.Gray,
                        fontSize = 8.sp,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "$selectedMusicTheme Ambient Protocol.wav",
                        color = CyanGlow,
                        fontSize = 12.sp,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
            }
        }

        // ----------------- SYSTEM CLOUD PROFILE BINDING -----------------
        Spacer(modifier = Modifier.height(16.dp))
        val themeGlow = getLevelThemeColor(stats.level)
        TacticalPanel(
            title = "System Identity Synchronization",
            glowColor = themeGlow,
            borderColor = Color(0xFF1B223D),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "VIRTUAL EVOLUTION LINK SERVER",
                    color = SilverText,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp
                )

                if (stats.isAccountBound) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(VitalityTeal.copy(alpha = 0.1f))
                            .border(0.5.dp, VitalityTeal, RoundedCornerShape(4.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(VitalityTeal))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "SECURED BINDING LINK",
                                    color = VitalityTeal,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "EMAIL SOURCE: ${stats.email}",
                                color = PureWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "All growth, stat points, and daily checklist items are safely bound. Re-calibration can carry over this identity across any local sandbox.",
                                color = SilverText,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    Button(
                        onClick = onSignOutAccount,
                        colors = ButtonDefaults.buttonColors(containerColor = RedDebuff),
                        shape = CutCornerShape(4.dp),
                        modifier = Modifier.fillMaxWidth().testTag("sign_out_account")
                    ) {
                        Text("DISENGAGE PORTAL LINK", color = Color.White, fontSize = 11.sp, letterSpacing = 1.sp)
                    }
                } else {
                    var emailInput by remember { mutableStateOf("") }
                    var passwordInput by remember { mutableStateOf("") }
                    var isSyncSuccessMessageOpen by remember { mutableStateOf(false) }

                    Text(
                        text = "Initialize an encrypted account synchronization point. This secures your stats and eliminates the need to restart onboarding upon clean bootups.",
                        color = SilverText,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )

                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("Gmail or Email Address", color = SilverText) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = themeGlow,
                            unfocusedBorderColor = Color(0xFF1E2849),
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("email_sync_input"),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("Secure Access Pin / Password", color = SilverText) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = themeGlow,
                            unfocusedBorderColor = Color(0xFF1E2849),
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("password_sync_input"),
                        singleLine = true
                    )

                    Button(
                        onClick = {
                            if (emailInput.trim().isNotEmpty() && passwordInput.trim().isNotEmpty()) {
                                onBindAccount(emailInput.trim(), passwordInput.trim())
                                isSyncSuccessMessageOpen = true
                            }
                        },
                        enabled = emailInput.trim().isNotEmpty() && passwordInput.trim().isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = themeGlow),
                        shape = CutCornerShape(4.dp),
                        modifier = Modifier.fillMaxWidth().testTag("bind_account_button")
                    ) {
                        Text(
                            text = "ESTABLISH CLOUD PROFILE BINDING",
                            color = Color.Black,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }

                    if (isSyncSuccessMessageOpen) {
                        Text(
                            text = "⚡ SECURE TUNNEL ESTABLISHED! STATS LOCKED TO GMAIL PROFILE.",
                            color = VitalityTeal,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }

        // ----------------- SYSTEM ORACLE CHAMBER -----------------
        Spacer(modifier = Modifier.height(16.dp))
        TacticalPanel(
            title = "SYSTEM ORACLE ADVISE CHAMBER",
            glowColor = PurpleEvolution,
            borderColor = Color(0xFF24163E),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "AWAKENED CORE STRATEGY ASSISTANT",
                    color = SilverText,
                    fontSize = 10.sp,
                    letterSpacing = 1.sp
                )

                Text(
                    text = "Speak directly to the System Control. Ask for cognitive optimization, focus recovery advice, somatic fitness pathways, or research-based analysis. The System knows your live metrics and recent chamber reflections.",
                    color = SilverText,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )

                var oracleQuery by remember { mutableStateOf("") }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = oracleQuery,
                        onValueChange = { oracleQuery = it },
                        placeholder = { Text("Consult the System Oracle...", color = Color.Gray, fontSize = 12.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("oracle_consult_input"),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF070B1F),
                            unfocusedContainerColor = Color(0xFF070B1F),
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            focusedIndicatorColor = themeGlow,
                            unfocusedIndicatorColor = Color.Transparent
                        )
                    )

                    Button(
                        onClick = {
                            if (oracleQuery.trim().isNotEmpty()) {
                                onConsultOracle(oracleQuery.trim())
                                oracleQuery = ""
                            }
                        },
                        enabled = oracleQuery.trim().isNotEmpty() && !isOracleConsulting,
                        colors = ButtonDefaults.buttonColors(containerColor = themeGlow),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text("QUERY", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (isOracleConsulting) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(color = themeGlow, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "SYSTEM TRANSLATING NEURAL WAVEFORMS...",
                            color = themeGlow,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                if (oracleResponse != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF09040D))
                            .border(0.5.dp, PurpleEvolution, RoundedCornerShape(4.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "SYSTEM ADVISE RESULT",
                                color = PurpleEvolution,
                                fontSize = 9.sp,
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = oracleResponse,
                                color = PureWhite,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = onClearOracle) {
                                    Text("CLEAR REPORT", color = SilverText, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp)) // Padding for bottom bar
    }

    // Modal profile customizer dialog
    ProfileCalibrationDialog(
        isOpen = isProfileCalibratorOpen,
        onDismiss = { isProfileCalibratorOpen = false },
        currentName = stats.name,
        currentAvatarId = stats.avatarId,
        currentCustomUri = stats.avatarCustomUri,
        onSave = onUpdateProfile
    )

    // Manual/Guide handbook dialog
    GuideHandbookDialog(
        isOpen = isGuideHandbookOpen,
        onDismiss = { isGuideHandbookOpen = false }
    )
}

@Composable
fun RenderAvatar(
    avatarId: String,
    customUri: String?,
    modifier: Modifier = Modifier,
    glowColor: Color = CyanGlow
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFF0A0F24))
            .border(1.5.dp, glowColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (avatarId == "avatar_custom" && !customUri.isNullOrEmpty()) {
            AsyncImage(
                model = customUri,
                contentDescription = "Custom User Avatar",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            val (bgColor, drawIconSymbol) = when (avatarId) {
                "avatar_shadow_monarch" -> Pair(Color(0xFF2E0854), "⚔️")
                "avatar_mage" -> Pair(Color(0xFF5A450C), "🔮")
                "avatar_berserker" -> Pair(Color(0xFF5A0C19), "🔥")
                "avatar_sentinel" -> Pair(Color(0xFF094C5A), "🛡️")
                "avatar_scout" -> Pair(Color(0xFF0D5A32), "⚡")
                else -> Pair(Color(0xFF0F1C3F), "👑") // avatar_sovereign
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(bgColor.copy(alpha = 0.9f), Color(0xFF030712))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = drawIconSymbol,
                    fontSize = 28.sp
                )
            }
        }
    }
}

@Composable
fun ProfileCalibrationDialog(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    currentName: String,
    currentAvatarId: String,
    currentCustomUri: String?,
    onSave: (String, String, String?) -> Unit
) {
    if (!isOpen) return
    var tempName by remember { mutableStateOf(currentName) }
    var tempAvatarId by remember { mutableStateOf(currentAvatarId) }
    var tempCustomUri by remember { mutableStateOf(currentCustomUri ?: "") }

    val avatarPresets = listOf(
        Pair("avatar_sovereign", "Sovereign 👑"),
        Pair("avatar_shadow_monarch", "Monarch ⚔️"),
        Pair("avatar_mage", "Catalyst 🔮"),
        Pair("avatar_berserker", "Berserker 🔥"),
        Pair("avatar_sentinel", "Sentinel 🛡️"),
        Pair("avatar_scout", "Scout ⚡")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "AWAKENED CORE ID CALIBRATION",
                color = CyanGlow,
                fontSize = 14.sp,
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "RECALIBRATE YOUR USERNAME & AVATAR EMBLEM",
                    color = SilverText,
                    fontSize = 11.sp
                )

                OutlinedTextField(
                    value = tempName,
                    onValueChange = { tempName = it },
                    label = { Text("Player Name") },
                    textStyle = TextStyle(color = Color.White),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color(0xFF0C1021),
                        unfocusedContainerColor = Color(0xFF090D1C),
                        focusedBorderColor = CyanGlow,
                        unfocusedBorderColor = Color(0xFF1E293B)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "SELECT CHASSIS AVATAR PRESET",
                    color = CyanGlow,
                    fontSize = 11.sp
                )

                // Grid of Avatar Presets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    avatarPresets.take(3).forEach { (id, label) ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (tempAvatarId == id) PurpleEvolution else Color(0xFF0F172A))
                                .border(
                                    width = 1.dp,
                                    color = if (tempAvatarId == id) CyanGlow else Color(0xFF1E2849),
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .clickable { tempAvatarId = id },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = PureWhite,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    avatarPresets.drop(3).forEach { (id, label) ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (tempAvatarId == id) PurpleEvolution else Color(0xFF0F172A))
                                .border(
                                    width = 1.dp,
                                    color = if (tempAvatarId == id) CyanGlow else Color(0xFF1E2849),
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .clickable { tempAvatarId = id },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = PureWhite,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (tempAvatarId == "avatar_custom") PurpleEvolution else Color(0xFF0D122B))
                        .border(
                            width = 0.5.dp,
                            color = if (tempAvatarId == "avatar_custom") CyanGlow else Color(0xFF1E293B),
                            shape = RoundedCornerShape(4.dp)
                        )
                        .clickable { tempAvatarId = "avatar_custom" },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "ATTACH CUSTOM PICTURE URL 🔗",
                        color = Color.White,
                        fontSize = 11.sp
                    )
                }

                if (tempAvatarId == "avatar_custom") {
                    OutlinedTextField(
                        value = tempCustomUri,
                        onValueChange = { tempCustomUri = it },
                        label = { Text("Profile Photo URL (https://...)") },
                        textStyle = TextStyle(color = Color.White),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedContainerColor = Color(0xFF0C1021),
                            unfocusedContainerColor = Color(0xFF090D1C),
                            focusedBorderColor = CyanGlow,
                            unfocusedBorderColor = Color(0xFF1E293B)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(tempName, tempAvatarId, if (tempCustomUri.isEmpty()) null else tempCustomUri)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyanGlow)
            ) {
                Text("APPLY COGNITIVE SYNC", color = Color.Black)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("DISMISS", color = SilverText)
            }
        },
        containerColor = PanelBg,
        textContentColor = PureWhite
    )
}

@Composable
fun GuideHandbookDialog(isOpen: Boolean, onDismiss: () -> Unit) {
    if (!isOpen) return
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "SYSTEM ENGINE AWAKENING GUIDE",
                color = CyanGlow,
                fontSize = 14.sp,
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Welcome to the Human Evolution RPG Operating System. This engine translates your actual physical efforts, cognitive deepwork blocks, and emotional transparency into RPG stats and level breakthroughs under the hood.",
                    color = PureWhite,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
                
                Text(
                    text = "🔑 CORE INTEGRITY DEFINITIONS",
                    color = AbilityPointGold,
                    fontSize = 11.sp,
                    style = MaterialTheme.typography.titleSmall
                )
                
                Text(
                    text = "• STRENGTH & VITALITY: Triggered by movement, fitness routines, running, hydration, and positive sleep hygiene.\n" +
                           "• FOCUS & DISCIPLINE: Calibrated after completing dedicated focus counts in the Quest deck under static timer blocks.\n" +
                           "• COGNITIVE MIND: Heightened when writing sincere daily reflection updates to the Night Chamber.\n" +
                           "• EMOTIONAL CONTROL & SOCIAL GROWTH: Built by addressing procrastination points and emotional unburdening.",
                    color = SilverText,
                    fontSize = 11.sp,
                    lineHeight = 17.sp
                )

                Text(
                    text = "📈 THE EVOLUTION RADAR WEB",
                    color = CyanGlow,
                    fontSize = 11.sp,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "Visualizes your 12 behaviors as a balanced mesh structure. The larger and more proportional your grid is filled, the higher your Rank tier breakthrough reaches! Points are awarded on level-ups to build tailormade stats focus paths.",
                    color = SilverText,
                    fontSize = 11.sp,
                    lineHeight = 17.sp
                )

                Text(
                    text = "🧘 BIOLOGICAL SYNC SYSTEM",
                    color = VitalityTeal,
                    fontSize = 11.sp,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "Stressed or exhausted? Set your Today's Mood calibrator. The operator automatically updates Daily lists to soft, relaxing somatic somatic stretch and deceleration recovery protocols to ensure you stay consistent without burning out.",
                    color = SilverText,
                    fontSize = 11.sp,
                    lineHeight = 17.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CyanGlow)
            ) {
                Text("COGNITIVE SYNC COMPLETE", color = Color.Black)
            }
        },
        containerColor = PanelBg,
        textContentColor = PureWhite
    )
}

@Composable
fun EvolutionRadarGraph(
    stats: UserStats,
    logsList: List<com.example.data.model.ReflectionLog> = emptyList(),
    modifier: Modifier = Modifier
) {
    var graphType by remember { mutableStateOf("Radar Net") } // "Radar Net" vs "Energy Trend"

    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(28.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (graphType == "Radar Net") PurpleEvolution else Color(0xFF0F172A))
                    .border(
                        width = 0.5.dp,
                        color = if (graphType == "Radar Net") CyanGlow else Color(0xFF1E2849),
                        shape = RoundedCornerShape(4.dp)
                    )
                    .clickable { graphType = "Radar Net" },
                contentAlignment = Alignment.Center
            ) {
                Text("TACTICAL CORE NET", color = Color.White, fontSize = 9.sp, letterSpacing = 0.5.sp)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(28.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (graphType == "Energy Trend") PurpleEvolution else Color(0xFF0F172A))
                    .border(
                        width = 0.5.dp,
                        color = if (graphType == "Energy Trend") CyanGlow else Color(0xFF1E2849),
                        shape = RoundedCornerShape(4.dp)
                    )
                    .clickable { graphType = "Energy Trend" },
                contentAlignment = Alignment.Center
            ) {
                Text("MENTAL ENERGY TIMELINE", color = Color.White, fontSize = 9.sp, letterSpacing = 0.5.sp)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (graphType == "Radar Net") {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(Color(0xFF040714))
                    .border(0.5.dp, Color(0xFF1E2849), RoundedCornerShape(8.dp))
            ) {
                val center = center
                val maxRadius = size.minDimension / 2.3f

                val statsKeys = listOf(
                    "STR", "INT", "FOC", "VIT", "DIS", "COM", 
                    "CRE", "EMO", "IND", "WTH", "MND", "SOC"
                )
                val statsValues = listOf(
                    stats.strength, stats.intelligence, stats.focus, stats.vitality,
                    stats.discipline, stats.communication, stats.creativity, stats.emotionalControl,
                    stats.selfDependence, stats.wealth, stats.mind, stats.socialGrowth
                )

                // 1. Concentric Grid Dodecagons
                val gridLevels = 4
                for (lvl in 1..gridLevels) {
                    val r = maxRadius * (lvl.toFloat() / gridLevels)
                    val pathGrid = androidx.compose.ui.graphics.Path()
                    for (i in 0..12) {
                        val angleRad = Math.toRadians((i * 30).toDouble())
                        val x = center.x + r * Math.cos(angleRad).toFloat()
                        val y = center.y + r * Math.sin(angleRad).toFloat()
                        if (i == 0) {
                            pathGrid.moveTo(x, y)
                        } else {
                            pathGrid.lineTo(x, y)
                        }
                    }
                    pathGrid.close()
                    drawPath(
                        path = pathGrid,
                        color = Color(0xFF131D3A).copy(alpha = 0.7f),
                        style = Stroke(width = 1f)
                    )
                }

                // 2. Connector Spokes
                for (i in 0 until 12) {
                    val angleRad = Math.toRadians((i * 30).toDouble())
                    val x = center.x + maxRadius * Math.cos(angleRad).toFloat()
                    val y = center.y + maxRadius * Math.sin(angleRad).toFloat()
                    drawLine(
                        color = Color(0xFF131D3A).copy(alpha = 0.6f),
                        start = center,
                        end = androidx.compose.ui.geometry.Offset(x, y),
                        strokeWidth = 1f
                    )
                }

                // 3. User Stats Filled Polygon Mesh
                val pathStats = androidx.compose.ui.graphics.Path()
                val vertices = mutableListOf<androidx.compose.ui.geometry.Offset>()
                for (i in 0 until 12) {
                    val angleRad = Math.toRadians((i * 30).toDouble())
                    val scaleFactor = (statsValues[i] / 30f).coerceIn(0.15f, 1.0f)
                    val r = maxRadius * scaleFactor
                    val x = center.x + r * Math.cos(angleRad).toFloat()
                    val y = center.y + r * Math.sin(angleRad).toFloat()
                    vertices.add(androidx.compose.ui.geometry.Offset(x, y))
                    if (i == 0) {
                        pathStats.moveTo(x, y)
                    } else {
                        pathStats.lineTo(x, y)
                    }
                }
                pathStats.close()

                drawPath(path = pathStats, color = CyanGlow.copy(alpha = 0.22f))
                drawPath(path = pathStats, color = CyanGlow, style = Stroke(width = 2.dp.toPx()))

                vertices.forEach { offset ->
                    drawCircle(color = PurpleEvolution, radius = 3.dp.toPx(), center = offset)
                    drawCircle(color = CyanGlow, radius = 1.5.dp.toPx(), center = offset)
                }

                // Shorthand code drawing
                val textPaint = android.graphics.Paint().apply {
                    color = android.graphics.Color.parseColor("#B0C4DE")
                    textSize = 20f
                    isAntiAlias = true
                    textAlign = android.graphics.Paint.Align.CENTER
                }
                for (i in 0 until 12) {
                    val angleRad = Math.toRadians((i * 30).toDouble())
                    val offsetLabel = 28f
                    val x = center.x + (maxRadius + offsetLabel) * Math.cos(angleRad).toFloat()
                    val y = center.y + (maxRadius + offsetLabel) * Math.sin(angleRad).toFloat() + 8f
                    drawContext.canvas.nativeCanvas.drawText(
                        statsKeys[i],
                        x,
                        y,
                        textPaint
                    )
                }
            }
        } else {
            // Draw Wave Timeline
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(Color(0xFF040714))
                    .border(0.5.dp, Color(0xFF1E2849), RoundedCornerShape(8.dp))
            ) {
                val padLeft = 40f
                val padRight = 40f
                val padTop = 30f
                val padBottom = 30f
                val w = size.width - padLeft - padRight
                val h = size.height - padTop - padBottom

                drawLine(Color(0xFF1E2849), androidx.compose.ui.geometry.Offset(padLeft, padTop), androidx.compose.ui.geometry.Offset(padLeft, h + padTop), strokeWidth = 1.5f)
                drawLine(Color(0xFF1E2849), androidx.compose.ui.geometry.Offset(padLeft, h + padTop), androidx.compose.ui.geometry.Offset(w + padLeft, h + padTop), strokeWidth = 1.5f)

                val energyEntries = if (logsList.isNotEmpty()) {
                    logsList.takeLast(7).map { it.energyLevel.toFloat() }
                } else {
                    listOf(4f, 3f, 4f, 2f, 5f, 4f, 5f)
                }

                val stepX = w / (energyEntries.size - 1).coerceAtLeast(1)
                val maxVal = 5f

                val pathWave = androidx.compose.ui.graphics.Path()
                val points = mutableListOf<androidx.compose.ui.geometry.Offset>()

                for (idx in energyEntries.indices) {
                    val x = padLeft + idx * stepX
                    val yFraction = energyEntries[idx] / maxVal
                    val y = padTop + h * (1f - yFraction)
                    points.add(androidx.compose.ui.geometry.Offset(x, y))
                }

                if (points.isNotEmpty()) {
                    pathWave.moveTo(points[0].x, points[0].y)
                    for (i in 1 until points.size) {
                        val prev = points[i - 1]
                        val curr = points[i]
                        val controlX1 = prev.x + (curr.x - prev.x) / 2
                        val controlY1 = prev.y
                        val controlX2 = prev.x + (curr.x - prev.x) / 2
                        val controlY2 = curr.y

                        pathWave.cubicTo(
                            controlX1, controlY1,
                            controlX2, controlY2,
                            curr.x, curr.y
                        )
                    }

                    drawPath(
                        path = pathWave,
                        color = VitalityTeal,
                        style = Stroke(width = 2.5.dp.toPx())
                    )

                    points.forEach { pt ->
                        drawCircle(color = CyanGlow, radius = 4.dp.toPx(), center = pt)
                        drawCircle(color = Color.Black, radius = 2.dp.toPx(), center = pt)
                    }
                }

                drawContext.canvas.nativeCanvas.drawText("5: OPTIMAL", padLeft + 10f, padTop + 20f, android.graphics.Paint().apply {
                    color = android.graphics.Color.parseColor("#00F1C4")
                    textSize = 18f
                })
                drawContext.canvas.nativeCanvas.drawText("1: MINIMAL", padLeft + 10f, h + padTop - 10f, android.graphics.Paint().apply {
                    color = android.graphics.Color.parseColor("#FF495F")
                    textSize = 18f
                })
            }
        }
    }
}

@Composable
fun AudioThemeItem(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (isSelected) PurpleEvolution else Color(0xFF0B0F24))
            .border(
                width = 0.5.dp,
                color = if (isSelected) CyanGlow else Color(0xFF1E2849),
                shape = RoundedCornerShape(4.dp)
            )
            .clickable { onClick() }
            .testTag("audio_${title.lowercase().replace(" ", "")}")
    ) {
        Text(
            text = title.uppercase(),
            color = if (isSelected) PureWhite else SilverText,
            fontSize = 10.sp,
            letterSpacing = 0.5.sp
        )
    }
}
