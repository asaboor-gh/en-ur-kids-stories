package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StoryVocabWord
import com.example.data.StoryWordOrigins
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
import kotlinx.coroutines.delay
import kotlin.random.Random

// =============================================================================
// 1. LISTEN & CATCH (Audio Pick Mini-Game)
// =============================================================================

@Composable
fun ListenAndCatchGame(
    hubKey: String,
    vocabulary: List<StoryVocabWord>,
    languageMode: String,
    showAerab: Boolean,
    accent: Color,
    isDark: Boolean,
    onSpeakText: (String, String) -> Unit,
    onSolvedChange: (Boolean) -> Unit
) {
    if (vocabulary.size < 3) return

    val isUrduOnly = languageMode == "ur"
    val isEnglishOnly = languageMode == "en"
    val isBoth = !isUrduOnly && !isEnglishOnly

    var roundSeed by rememberSaveable(hubKey) { mutableIntStateOf(0) }
    var listenInUrduPref by rememberSaveable(hubKey) { mutableStateOf(true) }
    val listenInUrdu = when {
        isUrduOnly -> true
        isEnglishOnly -> false
        else -> listenInUrduPref
    }

    val roundWords = remember(hubKey, vocabulary, roundSeed) {
        vocabulary.shuffled(Random(hubKey.hashCode() + roundSeed * 43 + 11)).take(5)
    }

    var currentIndex by remember(hubKey, roundSeed) { mutableIntStateOf(0) }
    var completedRound by remember(hubKey, roundSeed) { mutableStateOf(false) }
    var caughtWordId by remember(hubKey, roundSeed, currentIndex) { mutableStateOf<String?>(null) }
    var wrongWordId by remember(hubKey, roundSeed, currentIndex) { mutableStateOf<String?>(null) }
    var wrongCount by remember(hubKey, roundSeed, currentIndex) { mutableIntStateOf(0) }
    val shakeX = remember(hubKey) { Animatable(0f) }

    val targetWord = roundWords.getOrNull(currentIndex.coerceIn(0, (roundWords.size - 1).coerceAtLeast(0)))
        ?: return

    val choices = remember(hubKey, vocabulary, roundSeed, currentIndex, targetWord.id) {
        val rng = Random(hubKey.hashCode() + roundSeed * 19 + currentIndex * 97 + 3)
        val distractors = vocabulary.filter { it.id != targetWord.id }.shuffled(rng).take(3)
        (listOf(targetWord) + distractors).shuffled(rng)
    }

    fun speakTarget() {
        if (listenInUrdu) {
            onSpeakText(targetWord.ttsUrdu, "ur-PK")
        } else {
            onSpeakText(targetWord.english, "en-US")
        }
    }

    // Play the target word once when a new question opens
    LaunchedEffect(hubKey, roundSeed, currentIndex, listenInUrdu, completedRound) {
        if (!completedRound) {
            delay(220)
            speakTarget()
        }
    }

    // Gentle shake on wrong pick
    LaunchedEffect(wrongCount) {
        if (wrongCount > 0) {
            for (offset in listOf(-10f, 10f, -7f, 7f, -3f, 0f)) {
                shakeX.animateTo(offset, animationSpec = tween(40))
            }
        }
    }

    // Smooth auto-advance after catching the right word
    LaunchedEffect(caughtWordId) {
        if (caughtWordId != null && !completedRound) {
            delay(1050)
            if (currentIndex + 1 < roundWords.size) {
                currentIndex++
            } else {
                completedRound = true
                onSolvedChange(true)
            }
        }
    }

    val successColor = qaidaSuccessAccent(isDark)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("listen_catch_game"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Sub-header: instructions + optional language toggle + reset
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isUrduOnly) {
                UrduNastaliqText(
                    text = "آواز سنیں اور درست لفظ کو چھوئیں!",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Right,
                    lineHeightMultiplier = 1.42f,
                    modifier = Modifier.weight(1f)
                )
            } else {
                Text(
                    text = "Listen closely and tap the word you hear!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }

            if (isBoth) {
                LanguageSwitchMiniPill(
                    isUrduSelected = listenInUrdu,
                    accent = accent,
                    onToggle = { listenInUrduPref = it },
                    tagPrefix = "listen_lang"
                )
            }

            IconButton(
                onClick = {
                    roundSeed++
                    onSolvedChange(false)
                },
                modifier = Modifier.testTag("listen_catch_reset_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "Play Listen & Catch again",
                    tint = accent
                )
            }
        }

        // Progress dots
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                roundWords.indices.forEach { idx ->
                    val done = completedRound || idx < currentIndex || (idx == currentIndex && caughtWordId != null)
                    val active = !completedRound && idx == currentIndex
                    Surface(
                        shape = CircleShape,
                        color = when {
                            done -> successColor
                            active -> accent
                            else -> MaterialTheme.colorScheme.outlineVariant
                        },
                        modifier = Modifier.size(if (active) 11.dp else 8.dp)
                    ) {}
                }
            }
            Text(
                text = if (completedRound) {
                    "${roundWords.size} / ${roundWords.size}"
                } else {
                    "${currentIndex + 1} / ${roundWords.size}"
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (completedRound) successColor else accent
            )
        }

        GameCelebrationBanner(
            visible = completedRound,
            titleEn = "Super Listener! You caught every word!",
            titleUr = "شاباش! آپ نے تمام الفاظ سن کر بالکل درست پہچان لیے۔",
            languageMode = languageMode,
            isDark = isDark
        )

        if (!completedRound) {
            // Big Playful Listen Button
            Button(
                onClick = { speakTarget() },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("listen_catch_play_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                if (isUrduOnly) {
                    UrduNastaliqText(
                        text = "دوبارہ سنیں",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        lineHeightMultiplier = 1.42f,
                        maxLines = 1
                    )
                } else {
                    Text(
                        text = if (listenInUrdu && isBoth) "Hear Urdu Word Again" else "Listen Again",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }

            // Gentle feedback pill
            AnimatedVisibility(visible = wrongWordId != null) {
                val tappedWord = choices.firstOrNull { it.id == wrongWordId }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = qaidaErrorContainer(isDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isUrduOnly) {
                        UrduNastaliqText(
                            text = if (tappedWord != null) {
                                "یہ \"${tappedWord.urdu.withAerab(showAerab)}\" تھا، دوبارہ سن کر کوشش کریں!"
                            } else {
                                "دوبارہ سن کر ایک اور لفظ چنیں!"
                            },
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
                            text = if (tappedWord != null) {
                                "That was \"${tappedWord.english}\" — listen again and try another!"
                            } else {
                                "Almost! Listen again and pick another word."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = qaidaErrorAccent(isDark),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // 2x2 Choice Grid
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.graphicsLayer { translationX = shakeX.value }
            ) {
                choices.chunked(2).forEach { rowChoices ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowChoices.forEach { choice ->
                            val isRightPicked = caughtWordId == choice.id
                            val isWrongPicked = wrongWordId == choice.id
                            val bg by animateColorAsState(
                                targetValue = when {
                                    isRightPicked -> qaidaSuccessContainer(isDark)
                                    isWrongPicked -> qaidaErrorContainer(isDark)
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                },
                                animationSpec = tween(180),
                                label = "listen_choice_bg_${choice.id}"
                            )
                            val border by animateColorAsState(
                                targetValue = when {
                                    isRightPicked -> successColor
                                    isWrongPicked -> qaidaErrorAccent(isDark)
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                },
                                animationSpec = tween(180),
                                label = "listen_choice_border_${choice.id}"
                            )
                            Surface(
                                onClick = {
                                    if (caughtWordId != null) return@Surface
                                    if (choice.id == targetWord.id) {
                                        wrongWordId = null
                                        caughtWordId = choice.id
                                        // Reinforce the matching sound
                                        if (listenInUrdu) {
                                            onSpeakText(choice.ttsUrdu, "ur-PK")
                                        } else {
                                            onSpeakText(choice.english, "en-US")
                                        }
                                    } else {
                                        wrongWordId = choice.id
                                        wrongCount++
                                        if (listenInUrdu) {
                                            onSpeakText(choice.ttsUrdu, "ur-PK")
                                        } else {
                                            onSpeakText(choice.english, "en-US")
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = bg,
                                border = BorderStroke(if (isRightPicked || isWrongPicked) 2.dp else 1.dp, border),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .heightIn(min = 74.dp)
                                    .testTag("listen_choice_${choice.id}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(text = choice.emoji, fontSize = 22.sp)
                                        if (isRightPicked) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = successColor,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    if (!isEnglishOnly) {
                                        UrduNastaliqText(
                                            text = choice.urdu.withAerab(showAerab),
                                            fontSize = if (isUrduOnly) 20.sp else 17.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isRightPicked) qaidaSuccessOnContainer(isDark) else MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                            lineHeightMultiplier = 1.42f,
                                            maxLines = 1
                                        )
                                    }
                                    if (!isUrduOnly) {
                                        Text(
                                            text = choice.english,
                                            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                                            fontWeight = FontWeight.Bold,
                                            color = if (isRightPicked) qaidaSuccessOnContainer(isDark) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                        if (rowChoices.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// 2. WORD BUILDER (Letter Scramble Mini-Game)
// =============================================================================

private data class BuilderLetterTile(
    val tileId: Int,
    val letter: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordBuilderGame(
    hubKey: String,
    vocabulary: List<StoryVocabWord>,
    languageMode: String,
    showAerab: Boolean,
    accent: Color,
    isDark: Boolean,
    onSpeakText: (String, String) -> Unit,
    onSpeakLetter: (String, Boolean) -> Unit,
    onSolvedChange: (Boolean) -> Unit
) {
    if (vocabulary.size < 3) return

    val isUrduOnly = languageMode == "ur"
    val isEnglishOnly = languageMode == "en"
    val isBoth = !isUrduOnly && !isEnglishOnly

    var roundSeed by rememberSaveable(hubKey) { mutableIntStateOf(0) }
    var buildUrduPref by rememberSaveable(hubKey) { mutableStateOf(true) }
    val buildInUrdu = when {
        isUrduOnly -> true
        isEnglishOnly -> false
        else -> buildUrduPref
    }

    val buildableWords = remember(hubKey, vocabulary, roundSeed, buildInUrdu) {
        val eligible = vocabulary.filter { vocab ->
            val letters = if (buildInUrdu) vocab.urduLetters else vocab.englishLetters
            letters.size in 2..10
        }.ifEmpty {
            vocabulary.filter { vocab ->
                val letters = if (buildInUrdu) vocab.urduLetters else vocab.englishLetters
                letters.size >= 2
            }
        }
        eligible.shuffled(Random(hubKey.hashCode() + roundSeed * 53 + if (buildInUrdu) 1 else 2)).take(4)
    }

    if (buildableWords.isEmpty()) return

    var currentIndex by remember(hubKey, roundSeed, buildInUrdu) { mutableIntStateOf(0) }
    var completedRound by remember(hubKey, roundSeed, buildInUrdu) { mutableStateOf(false) }

    val targetWord = buildableWords[currentIndex.coerceIn(0, buildableWords.lastIndex)]
    val expectedLetters = remember(targetWord.id, buildInUrdu) {
        if (buildInUrdu) targetWord.urduLetters else targetWord.englishLetters
    }

    val scrambledTiles = remember(targetWord.id, buildInUrdu, roundSeed) {
        val rng = Random(targetWord.id.hashCode() + roundSeed * 37 + if (buildInUrdu) 5 else 9)
        val raw = expectedLetters.mapIndexed { idx, ch -> BuilderLetterTile(idx, ch) }
        val shuffled = raw.shuffled(rng)
        if (shuffled.map { it.letter } == expectedLetters && shuffled.size > 1) {
            shuffled.drop(1) + shuffled.first()
        } else {
            shuffled
        }
    }

    var placedTileIds by remember(hubKey, roundSeed, currentIndex, buildInUrdu) { mutableStateOf(emptyList<Int>()) }
    var wrongTileId by remember(hubKey, roundSeed, currentIndex, buildInUrdu) { mutableStateOf<Int?>(null) }
    var wrongCount by remember(hubKey, roundSeed, currentIndex, buildInUrdu) { mutableIntStateOf(0) }
    var wordBuilt by remember(hubKey, roundSeed, currentIndex, buildInUrdu) { mutableStateOf(false) }
    val shakeX = remember(hubKey) { Animatable(0f) }

    LaunchedEffect(wrongCount) {
        if (wrongCount > 0) {
            for (offset in listOf(-10f, 10f, -6f, 6f, -3f, 0f)) {
                shakeX.animateTo(offset, animationSpec = tween(40))
            }
            delay(500)
            wrongTileId = null
        }
    }

    // Celebrate & advance after completing a word
    LaunchedEffect(wordBuilt) {
        if (wordBuilt && !completedRound) {
            delay(320)
            if (buildInUrdu) {
                onSpeakText(targetWord.ttsUrdu, "ur-PK")
            } else {
                onSpeakText(targetWord.english, "en-US")
            }
            delay(1350)
            if (currentIndex + 1 < buildableWords.size) {
                currentIndex++
            } else {
                completedRound = true
                onSolvedChange(true)
            }
        }
    }

    val successColor = qaidaSuccessAccent(isDark)
    val guide = remember(targetWord.id) { StoryWordOrigins.guideFor(targetWord) }

    fun placeCorrectTile(tile: BuilderLetterTile) {
        wrongTileId = null
        val updated = placedTileIds + tile.tileId
        placedTileIds = updated
        if (updated.size == expectedLetters.size) {
            wordBuilt = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("word_builder_game"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Sub-header: instructions + Urdu/ABC toggle + reset
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isUrduOnly) {
                UrduNastaliqText(
                    text = "حروف کو ترتیب سے چھو کر لفظ بنائیں!",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Right,
                    lineHeightMultiplier = 1.42f,
                    modifier = Modifier.weight(1f)
                )
            } else {
                Text(
                    text = "Tap the letters in order to build the word!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }

            if (isBoth) {
                LanguageSwitchMiniPill(
                    isUrduSelected = buildInUrdu,
                    accent = accent,
                    onToggle = { buildUrduPref = it },
                    tagPrefix = "builder_lang"
                )
            }

            IconButton(
                onClick = {
                    roundSeed++
                    onSolvedChange(false)
                },
                modifier = Modifier.testTag("word_builder_reset_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "Play Word Builder again",
                    tint = accent
                )
            }
        }

        // Progress dots
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                buildableWords.indices.forEach { idx ->
                    val done = completedRound || idx < currentIndex || (idx == currentIndex && wordBuilt)
                    val active = !completedRound && idx == currentIndex
                    Surface(
                        shape = CircleShape,
                        color = when {
                            done -> successColor
                            active -> accent
                            else -> MaterialTheme.colorScheme.outlineVariant
                        },
                        modifier = Modifier.size(if (active) 11.dp else 8.dp)
                    ) {}
                }
            }
            Text(
                text = if (completedRound) {
                    "${buildableWords.size} / ${buildableWords.size}"
                } else {
                    "${currentIndex + 1} / ${buildableWords.size}"
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (completedRound) successColor else accent
            )
        }

        GameCelebrationBanner(
            visible = completedRound,
            titleEn = "Master Word Builder! You spelled them all!",
            titleUr = "شاباش! آپ نے تمام الفاظ بالکل درست جوڑ کر بنا لیے۔",
            languageMode = languageMode,
            isDark = isDark
        )

        if (!completedRound) {
            // Clue Card (Emoji + Opposite-language/Meaning clue + Audio button)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = qaidaAmberContainer(isDark),
                border = BorderStroke(1.dp, qaidaAmberBorder(isDark).copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(text = targetWord.emoji, fontSize = 30.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        when {
                            buildInUrdu && isBoth -> {
                                Text(
                                    text = targetWord.english,
                                    style = MaterialTheme.typography.titleMedium.copy(textDirection = TextDirection.Ltr),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = qaidaAmberTitle(isDark)
                                )
                                Text(
                                    text = "Spell it in Urdu",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            !buildInUrdu && isBoth -> {
                                UrduNastaliqText(
                                    text = targetWord.urdu.withAerab(showAerab),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = qaidaAmberTitle(isDark),
                                    textAlign = TextAlign.Right,
                                    lineHeightMultiplier = 1.42f,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "Spell it in English",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            buildInUrdu -> {
                                UrduNastaliqText(
                                    text = guide.meaningUrdu,
                                    fontSize = 15.sp,
                                    color = qaidaAmberTitle(isDark),
                                    textAlign = TextAlign.Right,
                                    lineHeightMultiplier = 1.45f,
                                    maxLines = 2,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            else -> {
                                Text(
                                    text = guide.meaningEnglish,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = qaidaAmberTitle(isDark),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = {
                            if (buildInUrdu) {
                                onSpeakText(targetWord.ttsUrdu, "ur-PK")
                            } else {
                                onSpeakText(targetWord.english, "en-US")
                            }
                        },
                        modifier = Modifier.testTag("word_builder_speak_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Hear word",
                            tint = qaidaAmberTitle(isDark)
                        )
                    }
                }
            }

            // Answer Letter Slots (RTL for Urdu, LTR for English!)
            CompositionLocalProvider(
                LocalLayoutDirection provides if (buildInUrdu) LayoutDirection.Rtl else LayoutDirection.Ltr
            ) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { translationX = shakeX.value },
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    expectedLetters.indices.forEach { slotIdx ->
                        val tileId = placedTileIds.getOrNull(slotIdx)
                        val placedLetter = tileId?.let { id -> scrambledTiles.firstOrNull { it.tileId == id }?.letter }
                        val isNextSlot = slotIdx == placedTileIds.size && !wordBuilt

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                wordBuilt -> qaidaSuccessContainer(isDark)
                                placedLetter != null -> accent.copy(alpha = if (isDark) 0.25f else 0.14f)
                                isNextSlot -> accent.copy(alpha = 0.08f)
                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                            },
                            border = BorderStroke(
                                width = if (isNextSlot || wordBuilt) 2.dp else 1.2.dp,
                                color = when {
                                    wordBuilt -> successColor
                                    isNextSlot -> accent
                                    placedLetter != null -> accent.copy(alpha = 0.65f)
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                }
                            ),
                            modifier = Modifier
                                .widthIn(min = 42.dp)
                                .heightIn(min = 48.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                if (placedLetter != null) {
                                    if (buildInUrdu) {
                                        UrduNastaliqText(
                                            text = placedLetter,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (wordBuilt) qaidaSuccessOnContainer(isDark) else MaterialTheme.colorScheme.onSurface,
                                            lineHeightMultiplier = 1.42f,
                                            maxLines = 1
                                        )
                                    } else {
                                        Text(
                                            text = placedLetter,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (wordBuilt) qaidaSuccessOnContainer(isDark) else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "•",
                                        color = MaterialTheme.colorScheme.outlineVariant,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Joined Word Reveal Celebration when solved!
            AnimatedVisibility(visible = wordBuilt) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = qaidaSuccessContainer(isDark),
                    border = BorderStroke(1.2.dp, successColor),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = successColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        if (buildInUrdu) {
                            UrduNastaliqText(
                                text = targetWord.urdu.withAerab(showAerab),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = qaidaSuccessOnContainer(isDark),
                                lineHeightMultiplier = 1.45f
                            )
                        } else {
                            Text(
                                text = targetWord.english,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = qaidaSuccessOnContainer(isDark)
                            )
                        }
                    }
                }
            }

            // Scrambled Letter Tiles Pool
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                scrambledTiles.forEach { tile ->
                    val isUsed = tile.tileId in placedTileIds
                    val isWrong = wrongTileId == tile.tileId
                    val tileBg by animateColorAsState(
                        targetValue = when {
                            isUsed -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.22f)
                            isWrong -> qaidaErrorContainer(isDark)
                            else -> MaterialTheme.colorScheme.surface
                        },
                        animationSpec = tween(160),
                        label = "builder_tile_bg_${tile.tileId}"
                    )
                    Surface(
                        onClick = {
                            if (isUsed || wordBuilt) return@Surface
                            onSpeakLetter(tile.letter, buildInUrdu)
                            val expectedNext = expectedLetters.getOrNull(placedTileIds.size)
                            if (tile.letter == expectedNext) {
                                placeCorrectTile(tile)
                            } else {
                                wrongTileId = tile.tileId
                                wrongCount++
                            }
                        },
                        enabled = !isUsed && !wordBuilt,
                        shape = RoundedCornerShape(14.dp),
                        color = tileBg,
                        border = BorderStroke(
                            width = if (isWrong) 1.8.dp else 1.2.dp,
                            color = when {
                                isUsed -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                isWrong -> qaidaErrorAccent(isDark)
                                else -> accent.copy(alpha = 0.65f)
                            }
                        ),
                        shadowElevation = if (isUsed) 0.dp else 2.dp,
                        modifier = Modifier
                            .widthIn(min = 48.dp)
                            .heightIn(min = 48.dp)
                            .testTag("word_builder_tile_${tile.tileId}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            val letterAlpha = if (isUsed) 0.25f else 1f
                            if (buildInUrdu) {
                                UrduNastaliqText(
                                    text = tile.letter,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = letterAlpha),
                                    lineHeightMultiplier = 1.42f,
                                    maxLines = 1
                                )
                            } else {
                                Text(
                                    text = tile.letter,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = letterAlpha)
                                )
                            }
                        }
                    }
                }
            }

            // Helper Controls: Undo + Hint
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = {
                        if (placedTileIds.isNotEmpty() && !wordBuilt) {
                            placedTileIds = placedTileIds.dropLast(1)
                        }
                    },
                    enabled = placedTileIds.isNotEmpty() && !wordBuilt,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("word_builder_undo_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                            contentDescription = "Undo letter",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        if (isUrduOnly) {
                            UrduNastaliqText(
                                text = "واپس",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeightMultiplier = 1.42f,
                                maxLines = 1
                            )
                        } else {
                            Text(
                                text = "Undo",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Surface(
                    onClick = {
                        if (wordBuilt) return@Surface
                        val nextLetter = expectedLetters.getOrNull(placedTileIds.size) ?: return@Surface
                        val matchingTile = scrambledTiles.firstOrNull {
                            it.tileId !in placedTileIds && it.letter == nextLetter
                        } ?: return@Surface
                        onSpeakLetter(matchingTile.letter, buildInUrdu)
                        placeCorrectTile(matchingTile)
                    },
                    enabled = !wordBuilt,
                    shape = RoundedCornerShape(50),
                    color = qaidaAmberContainer(isDark),
                    border = BorderStroke(1.dp, qaidaAmberBorder(isDark).copy(alpha = 0.6f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("word_builder_hint_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = "Show next letter hint",
                            tint = qaidaAmberTitle(isDark),
                            modifier = Modifier.size(17.dp)
                        )
                        if (isUrduOnly) {
                            UrduNastaliqText(
                                text = "اشارہ",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = qaidaAmberTitle(isDark),
                                lineHeightMultiplier = 1.42f,
                                maxLines = 1
                            )
                        } else {
                            Text(
                                text = "Hint",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = qaidaAmberTitle(isDark)
                            )
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// 3. MEMORY FLIP CARDS (Bilingual 3D Flip Pairs Mini-Game)
// =============================================================================

private data class MemoryFlipCardItem(
    val cardId: String,
    val vocab: StoryVocabWord,
    val isPrimaryFace: Boolean // true = Urdu (or English in en-only), false = English+Emoji (or Emoji+clue in single-lang)
)

@Composable
fun MemoryFlipGame(
    hubKey: String,
    vocabulary: List<StoryVocabWord>,
    languageMode: String,
    showAerab: Boolean,
    accent: Color,
    isDark: Boolean,
    onSpeakText: (String, String) -> Unit,
    onSolvedChange: (Boolean) -> Unit
) {
    if (vocabulary.size < 3) return

    val isUrduOnly = languageMode == "ur"
    val isEnglishOnly = languageMode == "en"

    var roundSeed by rememberSaveable(hubKey) { mutableIntStateOf(0) }

    val deck = remember(hubKey, vocabulary, roundSeed) {
        val rng = Random(hubKey.hashCode() + roundSeed * 67 + 23)
        val pairCount = vocabulary.size.coerceAtMost(4)
        val chosen = vocabulary.shuffled(rng).take(pairCount)
        val cards = chosen.flatMap { word ->
            listOf(
                MemoryFlipCardItem(cardId = "${word.id}_a", vocab = word, isPrimaryFace = true),
                MemoryFlipCardItem(cardId = "${word.id}_b", vocab = word, isPrimaryFace = false)
            )
        }
        cards.shuffled(rng)
    }
    val totalPairs = deck.size / 2

    var matchedVocabIds by remember(hubKey, roundSeed) { mutableStateOf(emptySet<String>()) }
    var flippedCardIds by remember(hubKey, roundSeed) { mutableStateOf(emptyList<String>()) }
    var movesCount by remember(hubKey, roundSeed) { mutableIntStateOf(0) }
    var isCheckingMismatch by remember(hubKey, roundSeed) { mutableStateOf(false) }

    val allMatched = matchedVocabIds.size == totalPairs && totalPairs > 0
    val successColor = qaidaSuccessAccent(isDark)

    // Flip mismatched cards back down after a friendly viewing beat
    LaunchedEffect(flippedCardIds) {
        if (flippedCardIds.size == 2) {
            val first = deck.firstOrNull { it.cardId == flippedCardIds[0] }
            val second = deck.firstOrNull { it.cardId == flippedCardIds[1] }
            if (first != null && second != null) {
                if (first.vocab.id == second.vocab.id) {
                    val updated = matchedVocabIds + first.vocab.id
                    matchedVocabIds = updated
                    flippedCardIds = emptyList()
                    if (updated.size == totalPairs) {
                        onSolvedChange(true)
                    }
                } else {
                    isCheckingMismatch = true
                    delay(950)
                    flippedCardIds = emptyList()
                    isCheckingMismatch = false
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("memory_flip_game"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Sub-header: instructions + stats + reset
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isUrduOnly) {
                UrduNastaliqText(
                    text = "دو کارڈ الٹ کر یکساں جوڑے تلاش کریں!",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Right,
                    lineHeightMultiplier = 1.42f,
                    modifier = Modifier.weight(1f)
                )
            } else {
                Text(
                    text = "Flip two cards to find each matching pair!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = accent.copy(alpha = 0.12f)
            ) {
                Text(
                    text = if (isUrduOnly) "$movesCount :چالیں" else "Moves: $movesCount",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            IconButton(
                onClick = {
                    roundSeed++
                    onSolvedChange(false)
                },
                modifier = Modifier.testTag("memory_flip_reset_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "Shuffle memory cards",
                    tint = accent
                )
            }
        }

        GameCelebrationBanner(
            visible = allMatched,
            titleEn = "Sharp Memory! All pairs found in $movesCount moves!",
            titleUr = "زبردست یادداشت! آپ نے تمام جوڑے ڈھونڈ لیے۔",
            languageMode = languageMode,
            isDark = isDark
        )

        // 2-Column 3D Flip Grid (spacious cards for crisp Nastaliq + English text)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            deck.chunked(2).forEach { rowCards ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowCards.forEach { card ->
                        val isMatched = card.vocab.id in matchedVocabIds
                        val isFlipped = card.cardId in flippedCardIds
                        val isFaceUp = isMatched || isFlipped

                        MemoryFlipCardTile(
                            card = card,
                            isFaceUp = isFaceUp,
                            isMatched = isMatched,
                            languageMode = languageMode,
                            showAerab = showAerab,
                            accent = accent,
                            isDark = isDark,
                            onClick = {
                                if (isFaceUp || isCheckingMismatch || flippedCardIds.size >= 2) return@MemoryFlipCardTile
                                // Speak the word aloud on flip
                                when {
                                    isUrduOnly -> onSpeakText(card.vocab.ttsUrdu, "ur-PK")
                                    isEnglishOnly -> onSpeakText(card.vocab.english, "en-US")
                                    card.isPrimaryFace -> onSpeakText(card.vocab.ttsUrdu, "ur-PK")
                                    else -> onSpeakText(card.vocab.english, "en-US")
                                }
                                val nextFlipped = flippedCardIds + card.cardId
                                flippedCardIds = nextFlipped
                                if (nextFlipped.size == 2) {
                                    movesCount++
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("memory_card_${card.cardId}")
                        )
                    }
                    if (rowCards.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun MemoryFlipCardTile(
    card: MemoryFlipCardItem,
    isFaceUp: Boolean,
    isMatched: Boolean,
    languageMode: String,
    showAerab: Boolean,
    accent: Color,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current.density
    val rotation by animateFloatAsState(
        targetValue = if (isFaceUp) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "memory_card_flip_${card.cardId}"
    )
    val showFront = rotation > 90f
    val successColor = qaidaSuccessAccent(isDark)
    val isUrduOnly = languageMode == "ur"
    val isEnglishOnly = languageMode == "en"

    Surface(
        onClick = onClick,
        enabled = !isMatched,
        shape = RoundedCornerShape(16.dp),
        color = when {
            !showFront -> accent.copy(alpha = if (isDark) 0.24f else 0.14f)
            isMatched -> qaidaSuccessContainer(isDark)
            else -> MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isMatched || showFront) 1.8.dp else 1.2.dp,
            color = when {
                !showFront -> accent.copy(alpha = 0.5f)
                isMatched -> successColor
                else -> accent
            }
        ),
        modifier = modifier
            .heightIn(min = 78.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            if (!showFront) {
                // Back face of card
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Hidden memory card",
                        tint = QaidaGoldStar,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "?",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = accent
                    )
                }
            } else {
                // Front face mirrored cleanly back to 0°
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { rotationY = 180f }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        when {
                            isUrduOnly && card.isPrimaryFace -> {
                                UrduNastaliqText(
                                    text = card.vocab.urdu.withAerab(showAerab),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isMatched) qaidaSuccessOnContainer(isDark) else MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    lineHeightMultiplier = 1.42f,
                                    maxLines = 1
                                )
                            }

                            isUrduOnly -> {
                                Text(text = card.vocab.emoji, fontSize = 28.sp)
                            }

                            isEnglishOnly && card.isPrimaryFace -> {
                                Text(
                                    text = card.vocab.english,
                                    style = MaterialTheme.typography.titleSmall.copy(textDirection = TextDirection.Ltr),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isMatched) qaidaSuccessOnContainer(isDark) else MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            isEnglishOnly -> {
                                Text(text = card.vocab.emoji, fontSize = 28.sp)
                            }

                            // Both languages mode: Card A = Urdu, Card B = Emoji + English
                            card.isPrimaryFace -> {
                                UrduNastaliqText(
                                    text = card.vocab.urdu.withAerab(showAerab),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isMatched) qaidaSuccessOnContainer(isDark) else MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    lineHeightMultiplier = 1.42f,
                                    maxLines = 1
                                )
                            }

                            else -> {
                                Text(text = card.vocab.emoji, fontSize = 20.sp)
                                Text(
                                    text = card.vocab.english,
                                    style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isMatched) qaidaSuccessOnContainer(isDark) else MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (isMatched) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Matched",
                            tint = successColor,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

// =============================================================================
// Shared Compact Urdu / English Mode Pill (for Both-language mode)
// =============================================================================

@Composable
private fun LanguageSwitchMiniPill(
    isUrduSelected: Boolean,
    accent: Color,
    onToggle: (Boolean) -> Unit,
    tagPrefix: String
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = { onToggle(true) },
                shape = RoundedCornerShape(50),
                color = if (isUrduSelected) accent else Color.Transparent,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("${tagPrefix}_ur")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 10.dp)
                ) {
                    UrduNastaliqText(
                        text = "اُردو",
                        fontSize = 13.sp,
                        fontWeight = if (isUrduSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isUrduSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeightMultiplier = 1.42f,
                        maxLines = 1
                    )
                }
            }
            Surface(
                onClick = { onToggle(false) },
                shape = RoundedCornerShape(50),
                color = if (!isUrduSelected) accent else Color.Transparent,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("${tagPrefix}_en")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 10.dp)
                ) {
                    Text(
                        text = "EN",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (!isUrduSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
