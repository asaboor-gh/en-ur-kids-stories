package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StoryVocabWord
import com.example.ui.components.UrduNastaliqText
import com.example.ui.theme.qaidaSuccessAccent
import com.example.ui.theme.qaidaSuccessContainer
import com.example.ui.theme.qaidaSuccessOnContainer

enum class VocabGameMode(
    val labelEn: String,
    val labelUr: String,
    val icon: ImageVector,
    val tagSuffix: String
) {
    MATCH("Match", "ملائیں", Icons.Filled.Extension, "match"),
    LISTEN("Listen", "سنیں", Icons.Filled.Hearing, "listen"),
    BUILD("Build", "بنائیں", Icons.Filled.Spellcheck, "build"),
    MEMORY("Flip", "کارڈز", Icons.Filled.Style, "memory")
}

/**
 * Unified "Play & Learn" interactive vocabulary hub combining four kid-friendly offline games:
 * Word Match, Listen & Catch, Word Builder, and Memory Flip Cards.
 */
@Composable
fun VocabGamesHubCard(
    hubKey: String,
    vocabulary: List<StoryVocabWord>,
    languageMode: String,
    showAerab: Boolean,
    accent: Color,
    isDark: Boolean,
    onSpeakText: (String, String) -> Unit,
    onSpeakLetter: (String, Boolean) -> Unit,
    onSolvedCountChange: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (vocabulary.size < 3) return

    var selectedGameName by rememberSaveable(hubKey) { mutableStateOf(VocabGameMode.MATCH.name) }
    val selectedGame = rememberGameMode(selectedGameName)

    var matchSolved by rememberSaveable(hubKey) { mutableStateOf(false) }
    var listenSolved by rememberSaveable(hubKey) { mutableStateOf(false) }
    var buildSolved by rememberSaveable(hubKey) { mutableStateOf(false) }
    var memorySolved by rememberSaveable(hubKey) { mutableStateOf(false) }

    val solvedSet = buildSet {
        if (matchSolved) add(VocabGameMode.MATCH)
        if (listenSolved) add(VocabGameMode.LISTEN)
        if (buildSolved) add(VocabGameMode.BUILD)
        if (memorySolved) add(VocabGameMode.MEMORY)
    }
    val solvedCount = solvedSet.size
    val allGamesSolved = solvedCount == VocabGameMode.entries.size
    val successColor = qaidaSuccessAccent(isDark)
    val isUrduOnly = languageMode == "ur"

    fun reportProgress(
        match: Boolean = matchSolved,
        listen: Boolean = listenSolved,
        build: Boolean = buildSolved,
        memory: Boolean = memorySolved
    ) {
        val total = listOf(match, listen, build, memory).count { it }
        onSolvedCountChange(total)
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.5.dp,
            color = if (allGamesSolved) successColor else accent.copy(alpha = 0.45f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .testTag("vocab_games_hub_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hub Header
            CompositionLocalProvider(
                LocalLayoutDirection provides if (isUrduOnly) LayoutDirection.Rtl else LayoutDirection.Ltr
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.SportsEsports,
                        contentDescription = null,
                        tint = if (allGamesSolved) successColor else accent,
                        modifier = Modifier.size(22.dp)
                    )
                    if (isUrduOnly) {
                        UrduNastaliqText(
                            text = if (allGamesSolved) "تمام کھیل مکمل! 🎉" else "کھیلیں اور سیکھیں",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (allGamesSolved) successColor else accent,
                            textAlign = TextAlign.Right,
                            lineHeightMultiplier = 1.42f,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Text(
                            text = if (allGamesSolved) "All Games Complete! 🎉" else "Play & Learn",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (allGamesSolved) successColor else accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = (if (solvedCount > 0) successColor else accent).copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "$solvedCount / ${VocabGameMode.entries.size} ⭐",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (solvedCount > 0) successColor else accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // 4-Game Tactile Selector Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VocabGameMode.entries.forEach { mode ->
                    val isSelected = selectedGame == mode
                    val isDone = mode in solvedSet
                    val tabBg by animateColorAsState(
                        targetValue = when {
                            isSelected -> accent
                            isDone -> qaidaSuccessContainer(isDark)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        },
                        animationSpec = tween(180),
                        label = "game_tab_bg_${mode.tagSuffix}"
                    )
                    val tabContentColor = when {
                        isSelected -> Color.White
                        isDone -> qaidaSuccessOnContainer(isDark)
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Surface(
                        onClick = { selectedGameName = mode.name },
                        shape = RoundedCornerShape(14.dp),
                        color = tabBg,
                        border = BorderStroke(
                            width = if (isSelected || isDone) 1.3.dp else 1.dp,
                            color = when {
                                isSelected -> accent
                                isDone -> successColor.copy(alpha = 0.65f)
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .testTag("vocab_game_tab_${mode.tagSuffix}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = if (isDone && !isSelected) Icons.Filled.CheckCircle else mode.icon,
                                    contentDescription = mode.labelEn,
                                    tint = tabContentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                                if (isUrduOnly) {
                                    UrduNastaliqText(
                                        text = mode.labelUr,
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = tabContentColor,
                                        lineHeightMultiplier = 1.42f,
                                        maxLines = 1
                                    )
                                } else {
                                    Text(
                                        text = mode.labelEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                        color = tabContentColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (isDone && isSelected) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(14.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = successColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Active Game Surface with smooth crossfade
            AnimatedContent(
                targetState = selectedGame,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
                },
                label = "vocab_game_mode_switch"
            ) { mode ->
                when (mode) {
                    VocabGameMode.MATCH -> WordMatchMiniGameCard(
                        storyId = hubKey,
                        vocabulary = vocabulary,
                        showAerab = showAerab,
                        accent = accent,
                        isDark = isDark,
                        onSpeakText = onSpeakText,
                        onAllMatchedChange = { solved ->
                            matchSolved = solved
                            reportProgress(match = solved)
                        },
                        languageMode = languageMode,
                        embedded = true
                    )

                    VocabGameMode.LISTEN -> ListenAndCatchGame(
                        hubKey = hubKey,
                        vocabulary = vocabulary,
                        languageMode = languageMode,
                        showAerab = showAerab,
                        accent = accent,
                        isDark = isDark,
                        onSpeakText = onSpeakText,
                        onSolvedChange = { solved ->
                            listenSolved = solved
                            reportProgress(listen = solved)
                        }
                    )

                    VocabGameMode.BUILD -> WordBuilderGame(
                        hubKey = hubKey,
                        vocabulary = vocabulary,
                        languageMode = languageMode,
                        showAerab = showAerab,
                        accent = accent,
                        isDark = isDark,
                        onSpeakText = onSpeakText,
                        onSpeakLetter = onSpeakLetter,
                        onSolvedChange = { solved ->
                            buildSolved = solved
                            reportProgress(build = solved)
                        }
                    )

                    VocabGameMode.MEMORY -> MemoryFlipGame(
                        hubKey = hubKey,
                        vocabulary = vocabulary,
                        languageMode = languageMode,
                        showAerab = showAerab,
                        accent = accent,
                        isDark = isDark,
                        onSpeakText = onSpeakText,
                        onSolvedChange = { solved ->
                            memorySolved = solved
                            reportProgress(memory = solved)
                        }
                    )
                }
            }
        }
    }
}

private fun rememberGameMode(name: String): VocabGameMode =
    VocabGameMode.entries.firstOrNull { it.name == name } ?: VocabGameMode.MATCH

@Composable
internal fun GameCelebrationBanner(
    visible: Boolean,
    titleEn: String,
    titleUr: String,
    languageMode: String,
    isDark: Boolean
) {
    val successColor = qaidaSuccessAccent(isDark)
    val showEn = languageMode != "ur"
    val showUr = languageMode != "en"

    AnimatedVisibility(
        visible = visible,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically()
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = qaidaSuccessContainer(isDark),
            border = BorderStroke(1.dp, successColor.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "🌟", fontSize = 22.sp)
                Column(modifier = Modifier.weight(1f)) {
                    if (showEn) {
                        Text(
                            text = titleEn,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = qaidaSuccessOnContainer(isDark)
                        )
                    }
                    if (showUr) {
                        UrduNastaliqText(
                            text = titleUr,
                            fontSize = if (showEn) 14.sp else 16.sp,
                            fontWeight = if (showEn) FontWeight.Normal else FontWeight.Bold,
                            color = qaidaSuccessOnContainer(isDark),
                            textAlign = TextAlign.Right,
                            lineHeightMultiplier = 1.42f,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
