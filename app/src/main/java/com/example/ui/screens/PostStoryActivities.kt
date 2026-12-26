package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StoryLesson
import com.example.data.StorySparks
import com.example.data.StoryVocabWord
import com.example.ui.components.UrduNastaliqText
import com.example.ui.components.withAerab
import com.example.ui.theme.QaidaGoldStar
import com.example.ui.theme.qaidaAmberBorder
import com.example.ui.theme.qaidaAmberContainer
import com.example.ui.theme.qaidaAmberTitle
import com.example.ui.theme.qaidaErrorAccent
import com.example.ui.theme.qaidaErrorContainer
import com.example.ui.theme.qaidaSuccessAccent
import com.example.ui.theme.qaidaSuccessContainer
import com.example.ui.theme.qaidaSuccessOnContainer
import kotlin.random.Random

/**
 * Interactive bilingual tap-to-match mini-game using the story's vocabulary words.
 * Reinforces English–Urdu association with instant audio feedback and zero network calls.
 */
@Composable
fun WordMatchMiniGameCard(
    storyId: String,
    vocabulary: List<StoryVocabWord>,
    showAerab: Boolean,
    accent: Color,
    isDark: Boolean,
    onSpeakText: (String, String) -> Unit,
    onAllMatchedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    languageMode: String = "both",
    embedded: Boolean = false
) {
    if (vocabulary.size < 3) return
    val isUrduOnly = languageMode == "ur"
    val showEn = languageMode != "ur"
    val showUr = languageMode != "en"

    var roundSeed by rememberSaveable(storyId) { mutableIntStateOf(0) }
    var matchedIds by remember(storyId, roundSeed) { mutableStateOf(emptySet<String>()) }
    var selectedUrduId by remember(storyId, roundSeed) { mutableStateOf<String?>(null) }
    var selectedEnglishId by remember(storyId, roundSeed) { mutableStateOf<String?>(null) }
    var wrongPair by remember(storyId, roundSeed) { mutableStateOf<Pair<String, String>?>(null) }
    var wrongAttemptCount by remember(storyId, roundSeed) { mutableIntStateOf(0) }
    val shakeX = remember(storyId) { Animatable(0f) }

    LaunchedEffect(wrongAttemptCount) {
        if (wrongAttemptCount > 0) {
            for (target in listOf(-12f, 12f, -8f, 8f, -4f, 0f)) {
                shakeX.animateTo(target, animationSpec = tween(42))
            }
        }
    }

    val roundVocab = remember(storyId, vocabulary, roundSeed) {
        if (vocabulary.size <= 5) {
            vocabulary
        } else {
            vocabulary.shuffled(Random(storyId.hashCode() + roundSeed * 17 + 3)).take(5)
        }
    }

    val shuffledEnglish = remember(storyId, roundVocab, roundSeed) {
        val rng = Random(storyId.hashCode() + roundSeed * 31 + 7)
        val list = roundVocab.shuffled(rng)
        // Avoid identical ordering to left column so matching feels playful
        if (list.map { it.id } == roundVocab.map { it.id } && list.size > 1) {
            list.drop(1) + list.first()
        } else {
            list
        }
    }

    val allMatched = matchedIds.size == roundVocab.size
    val successColor = qaidaSuccessAccent(isDark)

    fun evaluatePair(urId: String?, enId: String?) {
        if (urId == null || enId == null) return
        if (urId == enId) {
            val updated = matchedIds + urId
            matchedIds = updated
            selectedUrduId = null
            selectedEnglishId = null
            wrongPair = null
            if (updated.size == roundVocab.size) {
                onAllMatchedChange(true)
            }
        } else {
            wrongPair = urId to enId
            wrongAttemptCount++
            selectedUrduId = null
            selectedEnglishId = null
        }
    }

    val cardContent: @Composable () -> Unit = {
        Column(
            modifier = if (embedded) Modifier.fillMaxWidth().testTag("story_word_match_card") else Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!embedded) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Extension,
                        contentDescription = null,
                        tint = if (allMatched) successColor else accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (allMatched) "All Matched! 🎉" else "Word Match Game",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (allMatched) successColor else accent
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = (if (allMatched) successColor else accent).copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "${matchedIds.size} / ${roundVocab.size}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (allMatched) successColor else accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isUrduOnly) {
                    UrduNastaliqText(
                        text = "اُردو لفظ کو چھوئیں، پھر اس کا انگریزی لفظ ملائیں!",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Right,
                        lineHeightMultiplier = 1.42f,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Text(
                        text = "Tap an Urdu word, then match its English word!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (embedded) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = (if (allMatched) successColor else accent).copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "${matchedIds.size} / ${roundVocab.size}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (allMatched) successColor else accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                if (allMatched || matchedIds.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            roundSeed++
                            onAllMatchedChange(false)
                        },
                        modifier = Modifier.testTag("word_match_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Play word match again",
                            tint = accent
                        )
                    }
                }
            }

            AnimatedVisibility(visible = wrongPair != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = qaidaErrorContainer(isDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isUrduOnly) {
                        UrduNastaliqText(
                            text = "قریب تھے! الفاظ سنیں اور دوسرا جوڑا ملائیں۔",
                            fontSize = 14.sp,
                            color = qaidaErrorAccent(isDark),
                            textAlign = TextAlign.Right,
                            lineHeightMultiplier = 1.42f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    } else {
                        Text(
                            text = "Almost! Listen to the words and try another pair.",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = qaidaErrorAccent(isDark),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = allMatched,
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
                                    text = "Wonderful matching!",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = qaidaSuccessOnContainer(isDark)
                                )
                            }
                            if (showUr) {
                                UrduNastaliqText(
                                    text = "شاباش! آپ نے تمام الفاظ بالکل درست ملا دیے۔",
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

            // Two balanced columns: Urdu/Emoji on left, shuffled English on right
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.graphicsLayer { translationX = shakeX.value }
            ) {
                roundVocab.indices.forEach { idx ->
                    val urVocab = roundVocab[idx]
                    val enVocab = shuffledEnglish[idx]

                    val urMatched = urVocab.id in matchedIds
                    val enMatched = enVocab.id in matchedIds
                    val urSelected = selectedUrduId == urVocab.id
                    val enSelected = selectedEnglishId == enVocab.id
                    val urWrong = wrongPair?.first == urVocab.id
                    val enWrong = wrongPair?.second == enVocab.id

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MatchChip(
                            isMatched = urMatched,
                            isSelected = urSelected,
                            isWrong = urWrong,
                            accent = accent,
                            isDark = isDark,
                            onClick = {
                                if (urMatched) return@MatchChip
                                onSpeakText(urVocab.ttsUrdu, "ur-PK")
                                wrongPair = null
                                selectedUrduId = if (urSelected) null else urVocab.id
                                evaluatePair(selectedUrduId, selectedEnglishId)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("word_match_ur_${urVocab.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = urVocab.emoji, fontSize = 18.sp)
                                UrduNastaliqText(
                                    text = urVocab.urdu.withAerab(showAerab),
                                    fontSize = 17.sp,
                                    color = if (urMatched) successColor else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    lineHeightMultiplier = 1.4f
                                )
                            }
                        }

                        MatchChip(
                            isMatched = enMatched,
                            isSelected = enSelected,
                            isWrong = enWrong,
                            accent = accent,
                            isDark = isDark,
                            onClick = {
                                if (enMatched) return@MatchChip
                                onSpeakText(enVocab.english, "en-US")
                                wrongPair = null
                                selectedEnglishId = if (enSelected) null else enVocab.id
                                evaluatePair(selectedUrduId, selectedEnglishId)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("word_match_en_${enVocab.id}")
                        ) {
                            Text(
                                text = enVocab.english,
                                style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                                fontWeight = FontWeight.Bold,
                                color = if (enMatched) successColor else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }

    if (embedded) {
        cardContent()
    } else {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                width = 1.5.dp,
                color = if (allMatched) successColor else accent.copy(alpha = 0.45f)
            ),
            modifier = modifier
                .fillMaxWidth()
                .testTag("story_word_match_card")
        ) {
            cardContent()
        }
    }
}

@Composable
private fun MatchChip(
    isMatched: Boolean,
    isSelected: Boolean,
    isWrong: Boolean,
    accent: Color,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val successColor = qaidaSuccessAccent(isDark)
    val targetBg = when {
        isMatched -> qaidaSuccessContainer(isDark)
        isWrong -> qaidaErrorContainer(isDark)
        isSelected -> accent.copy(alpha = if (isDark) 0.25f else 0.14f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    }
    val targetBorder = when {
        isMatched -> successColor
        isWrong -> qaidaErrorAccent(isDark)
        isSelected -> accent
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val bg by animateColorAsState(targetValue = targetBg, animationSpec = tween(200), label = "match_chip_bg")
    val border by animateColorAsState(targetValue = targetBorder, animationSpec = tween(200), label = "match_chip_border")
    val scale by animateFloatAsState(
        targetValue = when {
            isSelected -> 1.04f
            isMatched -> 1.0f
            else -> 1.0f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "match_chip_scale"
    )

    Surface(
        onClick = onClick,
        enabled = !isMatched,
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(if (isSelected || isMatched || isWrong) 1.8.dp else 1.dp, border),
        modifier = modifier
            .heightIn(min = 52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            content()
        }
    }
}

/**
 * Interactive story-specific "What Would You Pick?" adventure card.
 * Replaces generic discussion bullets with playful, no-wrong-answer choices tailored
 * to each story and a warm bilingual reaction that sparks real parent-child conversation.
 */
@Composable
fun TalkTogetherCard(
    story: StoryLesson,
    showEnglish: Boolean,
    showUrdu: Boolean,
    showAerab: Boolean,
    languageMode: String = "both",
    isDark: Boolean,
    onSpeakBilingualPair: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val spark = remember(story.id, story.englishTitle, story.titleUrdu, story.category) {
        StorySparks.sparkFor(story)
    }
    var selectedChoiceIdx by rememberSaveable(story.id) { mutableIntStateOf(-1) }
    val selectedChoice = spark.choices.getOrNull(selectedChoiceIdx)

    val amberBorder = qaidaAmberBorder(isDark)
    val amberTitle = qaidaAmberTitle(isDark)
    val successColor = qaidaSuccessAccent(isDark)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = qaidaAmberContainer(isDark),
        border = BorderStroke(
            width = 1.4.dp,
            color = if (selectedChoice != null) amberBorder else amberBorder.copy(alpha = 0.55f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .testTag("story_talk_together_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = amberTitle,
                    modifier = Modifier.size(20.dp)
                )
                if (showEnglish) {
                    Text(
                        text = "What Would You Pick?",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = amberTitle
                    )
                    Spacer(modifier = Modifier.weight(1f))
                }
                if (showUrdu) {
                    UrduNastaliqText(
                        text = "آپ کیا چُنیں گے؟",
                        fontSize = if (showEnglish) 15.sp else 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = amberTitle,
                        textAlign = TextAlign.Right,
                        lineHeightMultiplier = 1.42f,
                        maxLines = 1,
                        modifier = if (showEnglish) Modifier else Modifier.weight(1f)
                    )
                }
                IconButton(
                    onClick = {
                        onSpeakBilingualPair(spark.questionEn, spark.questionUr, languageMode)
                    },
                    modifier = Modifier.testTag("talk_together_speak_0")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Read question aloud",
                        tint = amberTitle,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Story-specific prompt text
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                if (showEnglish) {
                    Text(
                        text = spark.questionEn,
                        style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (showUrdu) {
                    UrduNastaliqText(
                        text = spark.questionUr.withAerab(showAerab),
                        fontSize = if (showEnglish) 16.sp else 18.sp,
                        fontWeight = if (showEnglish) FontWeight.Normal else FontWeight.Bold,
                        color = if (showEnglish) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Right,
                        lineHeightMultiplier = 1.48f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 3 Playful Tap-to-Pick Choices
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                spark.choices.forEachIndexed { idx, choice ->
                    val isSelected = selectedChoiceIdx == idx
                    val choiceBg by animateColorAsState(
                        targetValue = if (isSelected) {
                            qaidaSuccessContainer(isDark)
                        } else {
                            MaterialTheme.colorScheme.surface.copy(alpha = if (isDark) 0.62f else 0.90f)
                        },
                        animationSpec = tween(180),
                        label = "spark_choice_bg_$idx"
                    )
                    val choiceBorder by animateColorAsState(
                        targetValue = if (isSelected) {
                            successColor
                        } else {
                            amberBorder.copy(alpha = 0.32f)
                        },
                        animationSpec = tween(180),
                        label = "spark_choice_border_$idx"
                    )
                    Surface(
                        onClick = {
                            selectedChoiceIdx = idx
                            onSpeakBilingualPair(choice.reactionEn, choice.reactionUr, languageMode)
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = choiceBg,
                        border = BorderStroke(if (isSelected) 1.8.dp else 1.dp, choiceBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("talk_together_choice_$idx")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(text = choice.emoji, fontSize = 24.sp)
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                if (showEnglish) {
                                    Text(
                                        text = choice.labelEn,
                                        style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        color = if (isSelected) qaidaSuccessOnContainer(isDark) else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (showUrdu) {
                                    UrduNastaliqText(
                                        text = choice.labelUr.withAerab(showAerab),
                                        fontSize = if (showEnglish) 15.sp else 17.sp,
                                        fontWeight = if (isSelected || !showEnglish) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) qaidaSuccessOnContainer(isDark) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Right,
                                        lineHeightMultiplier = 1.45f,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Selected pick",
                                    tint = successColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Tailored joyful reaction card
            AnimatedVisibility(
                visible = selectedChoice != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically()
            ) {
                if (selectedChoice != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.2.dp, successColor.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("talk_together_reaction_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = "💬", fontSize = 22.sp)
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                if (showEnglish) {
                                    Text(
                                        text = selectedChoice.reactionEn,
                                        style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (showUrdu) {
                                    UrduNastaliqText(
                                        text = selectedChoice.reactionUr.withAerab(showAerab),
                                        fontSize = if (showEnglish) 15.sp else 17.sp,
                                        color = if (showEnglish) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Right,
                                        lineHeightMultiplier = 1.45f,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    onSpeakBilingualPair(
                                        selectedChoice.reactionEn,
                                        selectedChoice.reactionUr,
                                        languageMode
                                    )
                                },
                                modifier = Modifier.testTag("talk_together_speak_reaction")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Read response aloud",
                                    tint = successColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Rich Story Completion card with a compact activity checklist, star reward button,
 * and next-story / read-again shortcuts once finished.
 */
@Composable
fun StoryCompletionCard(
    story: StoryLesson,
    isRead: Boolean,
    showEnglish: Boolean = true,
    showUrdu: Boolean = true,
    pagesVisited: Int,
    totalPages: Int,
    quizSolved: Boolean,
    wordMatchSolved: Boolean,
    gamesSolvedCount: Int = if (wordMatchSolved) 1 else 0,
    nextStoryTitle: String?,
    isDark: Boolean,
    onMarkRead: () -> Unit,
    onReadNext: (() -> Unit)?,
    onReadAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    val successColor = qaidaSuccessAccent(isDark)
    val allPagesVisited = pagesVisited >= totalPages && totalPages > 0
    var showBurst by remember(story.id) { mutableStateOf(false) }
    val burstProgress = remember(story.id) { Animatable(0f) }

    LaunchedEffect(showBurst) {
        if (showBurst) {
            burstProgress.snapTo(0f)
            burstProgress.animateTo(1f, animationSpec = tween(durationMillis = 1600, easing = FastOutLinearInEasing))
            showBurst = false
        }
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (isRead) qaidaSuccessContainer(isDark) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.5.dp,
            color = if (isRead) successColor else MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("story_completion_card")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val isUrduOnlyCompletion = !showEnglish && showUrdu
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MiniCheckPill(
                        label = if (isUrduOnlyCompletion) "صفحات $pagesVisited/$totalPages" else "Pages $pagesVisited/$totalPages",
                        done = allPagesVisited,
                        successColor = successColor
                    )
                    if (story.question != null) {
                        MiniCheckPill(
                            label = if (isUrduOnlyCompletion) "سوال" else "Quiz",
                            done = quizSolved,
                            successColor = successColor
                        )
                    }
                    if (story.vocabulary.size >= 3) {
                        val gamePillLabel = when {
                            isUrduOnlyCompletion && gamesSolvedCount > 0 -> "کھیل $gamesSolvedCount/4"
                            isUrduOnlyCompletion -> "کھیل"
                            gamesSolvedCount > 0 -> "Games $gamesSolvedCount/4"
                            else -> "Games"
                        }
                        MiniCheckPill(
                            label = gamePillLabel,
                            done = gamesSolvedCount > 0 || wordMatchSolved,
                            successColor = successColor
                        )
                    }
                }

                if (!isRead) {
                    Button(
                        onClick = {
                            showBurst = true
                            onMarkRead()
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("story_mark_read_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = QaidaGoldStar,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        if (isUrduOnlyCompletion) {
                            UrduNastaliqText(
                                text = "میں نے یہ کہانی پڑھ لی! (+1 ستارہ)",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                lineHeightMultiplier = 1.42f,
                                maxLines = 1
                            )
                        } else {
                            Text(
                                text = "I Read This Story! (+1 Star)",
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (showEnglish) {
                            Text(
                                text = "Story Complete! Great Job! ⭐",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = qaidaSuccessOnContainer(isDark)
                            )
                        }
                        if (showUrdu) {
                            UrduNastaliqText(
                                text = "شاباش! آپ نے پوری کہانی مکمل کر لی۔",
                                fontSize = if (showEnglish) 15.sp else 18.sp,
                                fontWeight = if (showEnglish) FontWeight.Normal else FontWeight.Bold,
                                color = qaidaSuccessOnContainer(isDark),
                                lineHeightMultiplier = 1.45f
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onReadAgain,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("story_read_again_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Replay,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            if (isUrduOnlyCompletion) {
                                UrduNastaliqText(
                                    text = "دوبارہ پڑھیں",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    lineHeightMultiplier = 1.42f,
                                    maxLines = 1
                                )
                            } else {
                                Text(
                                    text = "Read Again",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (onReadNext != null && !nextStoryTitle.isNullOrBlank()) {
                            Button(
                                onClick = onReadNext,
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = successColor),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .heightIn(min = 48.dp)
                                    .testTag("story_read_next_button")
                            ) {
                                if (isUrduOnlyCompletion) {
                                    UrduNastaliqText(
                                        text = "اگلی کہانی",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        lineHeightMultiplier = 1.42f,
                                        maxLines = 1
                                    )
                                } else {
                                    Text(
                                        text = "Next Story",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (showBurst) {
                ConfettiBurstOverlay(
                    progress = burstProgress.value,
                    modifier = Modifier.matchParentSize()
                )
            }
        }
    }
}

@Composable
private fun ConfettiBurstOverlay(
    progress: Float,
    modifier: Modifier = Modifier
) {
    val palette = remember {
        listOf(
            Color(0xFFF59E0B),
            Color(0xFF10B981),
            Color(0xFF0EA5E9),
            Color(0xFFEC4899),
            Color(0xFF8B5CF6),
            Color(0xFFF97316)
        )
    }
    Canvas(modifier = modifier) {
        val alpha = (1f - progress).coerceIn(0f, 1f)
        val count = 20
        val centerX = size.width * 0.5f
        val startY = size.height * 0.55f
        for (i in 0 until count) {
            val angle = (i.toFloat() / count) * 6.283185f
            val speed = 0.25f + (i % 4) * 0.14f
            val dx = kotlin.math.cos(angle) * size.width * speed * progress
            val dy = kotlin.math.sin(angle) * size.height * speed * progress - (progress * 40f) + (progress * progress * 90f)
            val radius = (5.dp.toPx() * (1f - progress * 0.45f)).coerceAtLeast(1.5f)
            drawCircle(
                color = palette[i % palette.size].copy(alpha = alpha),
                radius = radius,
                center = Offset(centerX + dx, startY + dy)
            )
        }
    }
}

@Composable
private fun MiniCheckPill(
    label: String,
    done: Boolean,
    successColor: Color
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (done) successColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        border = BorderStroke(1.dp, if (done) successColor.copy(alpha = 0.6f) else Color.Transparent)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Icon(
                imageVector = if (done) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (done) successColor else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (done) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = if (done) successColor else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
