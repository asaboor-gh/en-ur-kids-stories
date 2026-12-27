package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BilingualStoriesData
import com.example.data.StoryCategory
import com.example.data.StoryLesson
import com.example.data.StoryVocabWord
import com.example.ui.components.BouncyQaidaCard
import com.example.ui.components.UrduNastaliqText
import com.example.ui.components.withAerab
import com.example.ui.theme.QaidaGoldStar
import com.example.ui.theme.adaptiveAccent
import com.example.ui.theme.qaidaAmberBody
import com.example.ui.theme.qaidaAmberBorder
import com.example.ui.theme.qaidaAmberContainer
import com.example.ui.theme.qaidaAmberTitle
import com.example.ui.theme.qaidaSuccessAccent

private enum class StoryShelfFilter(val labelEn: String, val labelUr: String = "") {
    ALL("All", "سب"),
    ISLAMIC("Islamic", "اسلامی"),
    GENERAL("General", "سبق آموز"),
    SAVED_WORDS("Saved Words", "محفوظ")
}

private data class SavedVocabItem(
    val key: String,
    val vocab: StoryVocabWord,
    val allowOnlineAudio: Boolean
)

@Composable
fun BilingualStoriesScreen(
    generatedStories: List<StoryLesson>,
    isGeneratingStory: Boolean,
    storyGenNotice: String?,
    storyGenNeedsKey: Boolean = false,
    hasParentKey: Boolean = false,
    onOpenParentApiKey: () -> Unit = {},
    onGenerateTodaysStory: (StoryCategory, String, (StoryLesson) -> Unit) -> Unit,
    onDismissStoryGenNotice: () -> Unit,
    readStoryIds: Set<String>,
    starsCount: Int = 0,
    taggedVocabIds: Set<String>,
    onToggleTaggedVocab: (String) -> Unit,
    storyQuestionAnswers: Map<String, Int>,
    onAnswerStoryQuestion: (StoryLesson, Int) -> Unit,
    onMarkStoryRead: (String) -> Unit,
    showAerab: Boolean,
    languageMode: String = "both",
    activeStoryId: String?,
    activeStoryLineIndex: Int?,
    isStoryPlaying: Boolean,
    isStoryPaused: Boolean = false,
    onPlayStoryBilingual: (StoryLesson, String) -> Unit,
    onPauseStory: () -> Unit = {},
    onStopStory: () -> Unit,
    onSpeakText: (String, String, Boolean) -> Unit,
    onSpeakBilingualPair: (String, String, String, Boolean) -> Unit,
    onSpeakVocabPair: (StoryVocabWord, String, Boolean) -> Unit,
    onSpeakAllVocab: (List<StoryVocabWord>, String, Boolean) -> Unit,
    onSpeakLetter: (String, Boolean) -> Unit,
    activeVocabSpeakingId: String?,
    generatedStoryArt: Map<String, Map<Int, String>> = emptyMap(),
    generatingArtSlots: Set<String> = emptySet(),
    artGenNotice: String? = null,
    onShuffleSceneArt: (StoryLesson, Int, Boolean) -> Unit = { _, _, _ -> },
    onDismissArtNotice: () -> Unit = {},
    modifier: Modifier = Modifier,
    savedWordsOnly: Boolean = false
) {
    DisposableEffect(Unit) {
        onDispose { onStopStory() }
    }

    val allStories = remember(generatedStories) {
        generatedStories + BilingualStoriesData.allStories
    }
    var selectedFilter by rememberSaveable(savedWordsOnly) {
        mutableStateOf(if (savedWordsOnly) StoryShelfFilter.SAVED_WORDS else StoryShelfFilter.ALL)
    }
    var selectedStoryId by rememberSaveable { mutableStateOf(allStories.firstOrNull()?.id.orEmpty()) }
    var isReadingDetail by rememberSaveable(savedWordsOnly) { mutableStateOf(false) }

    val selectedStory = remember(allStories, selectedStoryId) {
        allStories.firstOrNull { it.id == selectedStoryId } ?: allStories.firstOrNull()
    }

    val savedVocabEntries = remember(allStories, taggedVocabIds) {
        allStories.flatMap { story ->
            story.vocabulary.mapNotNull { vocab ->
                val key = "${story.id}:${vocab.id}"
                if (key in taggedVocabIds) SavedVocabItem(key, vocab, story.isAiGenerated) else null
            }
        }
    }

    val visibleStories = remember(allStories, selectedFilter) {
        when (selectedFilter) {
            StoryShelfFilter.ALL -> allStories
            StoryShelfFilter.ISLAMIC -> allStories.filter { it.category == StoryCategory.ISLAMIC }
            StoryShelfFilter.GENERAL -> allStories.filter { it.category == StoryCategory.GENERAL }
            StoryShelfFilter.SAVED_WORDS -> emptyList()
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWide = maxWidth >= 840.dp

        AnimatedContent(
            targetState = isReadingDetail && selectedStory != null && !savedWordsOnly,
            transitionSpec = {
                if (targetState) {
                    (slideInHorizontally(tween(280)) { it / 5 } + fadeIn(tween(240)))
                        .togetherWith(slideOutHorizontally(tween(220)) { -it / 8 } + fadeOut(tween(180)))
                } else {
                    (slideInHorizontally(tween(260)) { -it / 6 } + fadeIn(tween(220)))
                        .togetherWith(slideOutHorizontally(tween(240)) { it / 5 } + fadeOut(tween(180)))
                }
            },
            label = "shelf_reader_transition",
            modifier = Modifier.fillMaxSize()
        ) { showReader ->
            if (showReader && selectedStory != null) {
                AnimatedContent(
                    targetState = selectedStory,
                    contentKey = { it.id },
                    transitionSpec = {
                        (slideInHorizontally(tween(260)) { it / 6 } + fadeIn(tween(220)))
                            .togetherWith(slideOutHorizontally(tween(200)) { -it / 8 } + fadeOut(tween(160)))
                    },
                    label = "story_switch_transition",
                    modifier = Modifier.fillMaxSize()
                ) { activeStory ->
                    val nextStory = remember(allStories, activeStory.id, readStoryIds) {
                        val curIdx = allStories.indexOfFirst { it.id == activeStory.id }
                        val afterCurrent = if (curIdx >= 0) allStories.drop(curIdx + 1) else emptyList()
                        afterCurrent.firstOrNull { it.id !in readStoryIds }
                            ?: allStories.firstOrNull { it.id != activeStory.id && it.id !in readStoryIds }
                            ?: afterCurrent.firstOrNull()
                            ?: allStories.firstOrNull { it.id != activeStory.id }
                    }
                    BilingualStoryReader(
                        story = activeStory,
                        showBackButton = true,
                        onBack = { isReadingDetail = false },
                        isRead = activeStory.id in readStoryIds,
                        showAerab = showAerab,
                        languageMode = languageMode,
                        activeStoryId = activeStoryId,
                        activeStoryLineIndex = activeStoryLineIndex,
                        isStoryPlaying = isStoryPlaying,
                        isStoryPaused = isStoryPaused,
                        onPlayStoryBilingual = onPlayStoryBilingual,
                        onPauseStory = onPauseStory,
                        onStopStory = onStopStory,
                        onSpeakText = { text, lang ->
                            onSpeakText(text, lang, activeStory.isAiGenerated)
                        },
                        onSpeakBilingualPair = { enText, urText, mode ->
                            onSpeakBilingualPair(enText, urText, mode, activeStory.isAiGenerated)
                        },
                        onSpeakVocabPair = { vocab, mode ->
                            onSpeakVocabPair(vocab, mode, activeStory.isAiGenerated)
                        },
                        onSpeakAllVocab = { list, mode ->
                            onSpeakAllVocab(list, mode, activeStory.isAiGenerated)
                        },
                        onSpeakLetter = onSpeakLetter,
                        activeVocabSpeakingId = activeVocabSpeakingId,
                        taggedVocabIds = taggedVocabIds,
                        onToggleTaggedVocab = onToggleTaggedVocab,
                        selectedQuizAnswer = storyQuestionAnswers[activeStory.id],
                        onAnswerQuiz = onAnswerStoryQuestion,
                        onMarkStoryRead = onMarkStoryRead,
                        nextStoryTitle = nextStory?.englishTitle,
                        onReadNextStory = nextStory?.let { target ->
                            {
                                onStopStory()
                                selectedStoryId = target.id
                            }
                        },
                        generatedStoryArt = generatedStoryArt[activeStory.id].orEmpty(),
                        generatingArtSlots = generatingArtSlots,
                        artGenNotice = artGenNotice,
                        hasParentKey = hasParentKey,
                        onShuffleSceneArt = { pageIdx, isMoral ->
                            onShuffleSceneArt(activeStory, pageIdx, isMoral)
                        },
                        onDismissArtNotice = onDismissArtNotice,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    StoryShelfPane(
                        selectedFilter = selectedFilter,
                        onSelectFilter = { selectedFilter = it },
                        allStoriesCount = allStories.size,
                        islamicCount = allStories.count { it.category == StoryCategory.ISLAMIC },
                        generalCount = allStories.count { it.category == StoryCategory.GENERAL },
                        nextUnreadStory = allStories.firstOrNull { it.id !in readStoryIds } ?: allStories.firstOrNull(),
                        savedWordsOnly = savedWordsOnly,
                        isWide = isWide,
                        stories = visibleStories,
                        readStoryIds = readStoryIds,
                        starsCount = starsCount,
                        savedVocabEntries = savedVocabEntries,
                        taggedVocabIds = taggedVocabIds,
                        activeVocabSpeakingId = activeVocabSpeakingId,
                        showAerab = showAerab,
                        languageMode = languageMode,
                        isGeneratingStory = isGeneratingStory,
                        storyGenNotice = storyGenNotice,
                        storyGenNeedsKey = storyGenNeedsKey,
                        hasParentKey = hasParentKey,
                        onOpenParentApiKey = onOpenParentApiKey,
                        onGenerateTodaysStory = { category, topic ->
                            onGenerateTodaysStory(category, topic) { created ->
                                selectedStoryId = created.id
                                selectedFilter = StoryShelfFilter.ALL
                                isReadingDetail = true
                            }
                        },
                        onDismissStoryGenNotice = onDismissStoryGenNotice,
                        onOpenStory = { story ->
                            selectedStoryId = story.id
                            isReadingDetail = true
                        },
                        onToggleTaggedVocab = onToggleTaggedVocab,
                        onSpeakVocabPair = onSpeakVocabPair,
                        onSpeakAllVocab = onSpeakAllVocab,
                        onSpeakText = onSpeakText,
                        onSpeakLetter = onSpeakLetter,
                        generatedStoryArt = generatedStoryArt,
                        modifier = Modifier
                            .widthIn(max = 1040.dp)
                            .fillMaxSize()
                            .align(Alignment.TopCenter)
                    )
                }
            }
        }
    }
}

@Composable
private fun StoryShelfPane(
    selectedFilter: StoryShelfFilter,
    onSelectFilter: (StoryShelfFilter) -> Unit,
    allStoriesCount: Int,
    islamicCount: Int,
    generalCount: Int,
    nextUnreadStory: StoryLesson?,
    savedWordsOnly: Boolean,
    isWide: Boolean,
    stories: List<StoryLesson>,
    readStoryIds: Set<String>,
    starsCount: Int,
    savedVocabEntries: List<SavedVocabItem>,
    taggedVocabIds: Set<String>,
    activeVocabSpeakingId: String?,
    showAerab: Boolean,
    languageMode: String,
    isGeneratingStory: Boolean,
    storyGenNotice: String?,
    storyGenNeedsKey: Boolean,
    hasParentKey: Boolean,
    onOpenParentApiKey: () -> Unit,
    onGenerateTodaysStory: (StoryCategory, String) -> Unit,
    onDismissStoryGenNotice: () -> Unit,
    onOpenStory: (StoryLesson) -> Unit,
    onToggleTaggedVocab: (String) -> Unit,
    onSpeakVocabPair: (StoryVocabWord, String, Boolean) -> Unit,
    onSpeakAllVocab: (List<StoryVocabWord>, String, Boolean) -> Unit,
    onSpeakText: (String, String, Boolean) -> Unit,
    onSpeakLetter: (String, Boolean) -> Unit,
    generatedStoryArt: Map<String, Map<Int, String>> = emptyMap(),
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()

    LazyColumn(
        modifier = modifier.testTag("bilingual_stories_shelf"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!savedWordsOnly) {
            // Illustrated Bilingual Storybook Hero Banner
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stories_hero_banner")
                ) {
                    val showEn = languageMode == "both" || languageMode == "en"
                    val showUr = languageMode == "both" || languageMode == "ur"
                    val isUrduOnly = !showEn && showUr
                    val readCount = readStoryIds.size.coerceAtMost(allStoriesCount)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 176.dp)
                    ) {
                        StoryIllustrationImage(
                            drawableRes = R.drawable.img_qaida_hero_1797532212397,
                            contentDescription = "English Urdu Stories for Kids",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0x2E0B3B36),
                                            Color(0x8808312D),
                                            Color(0xEC072C29)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xA6072C29),
                                    border = BorderStroke(1.dp, QaidaGoldStar.copy(alpha = 0.65f)),
                                    modifier = Modifier.testTag("hero_stars_badge")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Star,
                                            contentDescription = "Total stars earned",
                                            tint = QaidaGoldStar,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "$starsCount",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(if (showEn && showUr) 16.dp else 26.dp))

                            // Full-width header block so titles never compete horizontally with the Start button
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                if (showEn) {
                                    Text(
                                        text = if (showUr) "English & Urdu Stories" else "English Stories for Kids",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            textDirection = TextDirection.Ltr
                                        ),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                if (showUr) {
                                    UrduNastaliqText(
                                        text = if (showEn) {
                                            "انگریزی اور اُردو کی سبق آموز و اسلامی کہانیاں"
                                        } else {
                                            "اُردو کی سبق آموز اور اسلامی کہانیاں"
                                        },
                                        fontSize = if (showEn) 15.sp else 20.sp,
                                        fontWeight = if (showEn) FontWeight.Normal else FontWeight.Bold,
                                        color = Color.White.copy(alpha = if (showEn) 0.94f else 1f),
                                        textAlign = TextAlign.Right,
                                        maxLines = 2,
                                        lineHeightMultiplier = 1.48f,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Dedicated bottom row for reading progress + Start/Read action button
                            CompositionLocalProvider(
                                LocalLayoutDirection provides if (isUrduOnly) {
                                    LayoutDirection.Rtl
                                } else {
                                    LayoutDirection.Ltr
                                }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (allStoriesCount > 0) {
                                            val animatedProgress by animateFloatAsState(
                                                targetValue = readCount.toFloat() / allStoriesCount.toFloat(),
                                                animationSpec = tween(durationMillis = 550),
                                                label = "hero_reading_progress"
                                            )
                                            androidx.compose.material3.LinearProgressIndicator(
                                                progress = { animatedProgress },
                                                color = Color(0xFF4ADE80),
                                                trackColor = Color.White.copy(alpha = 0.28f),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(50))
                                            )
                                            if (isUrduOnly) {
                                                UrduNastaliqText(
                                                    text = if (readCount == 0) {
                                                        "آج اپنی پہلی کہانی پڑھیں!"
                                                    } else {
                                                        "$allStoriesCount میں سے $readCount کہانیاں مکمل"
                                                    },
                                                    fontSize = 13.sp,
                                                    color = Color.White.copy(alpha = 0.90f),
                                                    textAlign = TextAlign.Right,
                                                    lineHeightMultiplier = 1.42f,
                                                    maxLines = 1,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            } else {
                                                Text(
                                                    text = if (readCount == 0) {
                                                        "Start your first story today!"
                                                    } else {
                                                        "$readCount of $allStoriesCount stories read"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White.copy(alpha = 0.90f),
                                                    fontSize = 11.5.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                    if (nextUnreadStory != null) {
                                        Surface(
                                            onClick = { onOpenStory(nextUnreadStory) },
                                            shape = RoundedCornerShape(50),
                                            color = Color(0xFFF59E0B),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("stories_hero_read_now_button")
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.PlayArrow,
                                                    contentDescription = null,
                                                    tint = Color(0xFF1E293B),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                if (isUrduOnly) {
                                                    UrduNastaliqText(
                                                        text = "پڑھیں",
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF1E293B),
                                                        lineHeightMultiplier = 1.42f,
                                                        maxLines = 1
                                                    )
                                                } else {
                                                    Text(
                                                        text = "Read",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color(0xFF1E293B)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Filter Chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(StoryShelfFilter.entries) { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { onSelectFilter(filter) },
                            leadingIcon = if (filter == StoryShelfFilter.SAVED_WORDS) {
                                {
                                    Icon(
                                        imageVector = Icons.Filled.Bookmark,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            label = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    val showEnChip = languageMode != "ur"
                                    val showUrChip = languageMode != "en" && filter.labelUr.isNotEmpty()
                                    if (showEnChip) {
                                        Text(
                                            text = if (filter == StoryShelfFilter.SAVED_WORDS) {
                                                "Saved (${savedVocabEntries.size})"
                                            } else {
                                                filter.labelEn
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (showUrChip) {
                                        val urLabel = if (filter == StoryShelfFilter.SAVED_WORDS) {
                                            "${filter.labelUr} (${savedVocabEntries.size})"
                                        } else {
                                            filter.labelUr
                                        }
                                        UrduNastaliqText(
                                            text = urLabel,
                                            fontSize = if (showEnChip) 13.sp else 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            lineHeightMultiplier = 1.42f,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("story_filter_${filter.name.lowercase()}")
                        )
                    }
                }
            }
        }

        if (selectedFilter == StoryShelfFilter.SAVED_WORDS) {
            item {
                val showEnSaved = languageMode != "ur"
                val showUrSaved = languageMode != "en"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        if (showEnSaved) {
                            Text(
                                text = "My Saved Words",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (showUrSaved) {
                            UrduNastaliqText(
                                text = "میرے محفوظ الفاظ",
                                fontSize = if (showEnSaved) 15.sp else 19.sp,
                                fontWeight = if (showEnSaved) FontWeight.Normal else FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Right,
                                lineHeightMultiplier = 1.42f,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (showEnSaved) {
                            Text(
                                text = "Tap any word to hear it, spell its letters, or read its story.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            UrduNastaliqText(
                                text = "لفظ سننے یا اس کے حروف اور مثال دیکھنے کے لیے کسی بھی لفظ کو چھوئیں۔",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Right,
                                lineHeightMultiplier = 1.42f,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    if (savedVocabEntries.isNotEmpty()) {
                        Button(
                            onClick = {
                                onSpeakAllVocab(
                                    savedVocabEntries.map { it.vocab },
                                    languageMode,
                                    savedVocabEntries.any { it.allowOnlineAudio }
                                )
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("saved_words_read_all_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            if (!showEnSaved) {
                                UrduNastaliqText(
                                    text = "سب سنیں",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    lineHeightMultiplier = 1.42f,
                                    maxLines = 1
                                )
                            } else {
                                Text(text = "Read All", maxLines = 1)
                            }
                        }
                    }
                }
            }

            if (savedVocabEntries.isEmpty()) {
                item {
                    val isUrduOnlySaved = languageMode == "ur"
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = "🔖", fontSize = 36.sp)
                            if (isUrduOnlySaved) {
                                UrduNastaliqText(
                                    text = "ابھی کوئی لفظ محفوظ نہیں!",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    lineHeightMultiplier = 1.45f
                                )
                                UrduNastaliqText(
                                    text = "کسی بھی کہانی کے نیچے نئے الفاظ پر بُک مارک کو چھو کر انہیں یہاں محفوظ کریں۔",
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    lineHeightMultiplier = 1.5f
                                )
                            } else {
                                Text(
                                    text = "No saved words yet!",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Open any story and tap the bookmark icon on new words below the story to save them here.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                if (savedVocabEntries.size >= 3) {
                    item(key = "saved_words_games_hub") {
                        val savedVocabList = remember(savedVocabEntries) {
                            savedVocabEntries.map { it.vocab }
                        }
                        val allowOnlineForSaved = remember(savedVocabEntries) {
                            savedVocabEntries.any { it.allowOnlineAudio }
                        }
                        VocabGamesHubCard(
                            hubKey = "saved_words_${savedVocabList.size}",
                            vocabulary = savedVocabList,
                            languageMode = languageMode,
                            showAerab = showAerab,
                            accent = MaterialTheme.colorScheme.primary,
                            isDark = isDark,
                            onSpeakText = { text, lang -> onSpeakText(text, lang, allowOnlineForSaved) },
                            onSpeakLetter = onSpeakLetter
                        )
                    }
                }
                items(savedVocabEntries, key = { it.key }) { item ->
                    ExpandableStoryVocabCard(
                        vocab = item.vocab,
                        isTagged = item.key in taggedVocabIds,
                        isSpeaking = activeVocabSpeakingId == item.vocab.id,
                        showAerab = showAerab,
                        languageMode = languageMode,
                        onToggleTag = { onToggleTaggedVocab(item.key) },
                        onSpeakPair = { onSpeakVocabPair(item.vocab, languageMode, item.allowOnlineAudio) },
                        onSpeakText = { text, lang -> onSpeakText(text, lang, item.allowOnlineAudio) },
                        onSpeakLetter = onSpeakLetter
                    )
                }
            }
        } else {
            // Today's Story Fetch Card (Parent BYO Gemini API key only)
            item {
                TodaysStoryCard(
                    defaultCategory = if (selectedFilter == StoryShelfFilter.ISLAMIC) StoryCategory.ISLAMIC else StoryCategory.GENERAL,
                    languageMode = languageMode,
                    isGenerating = isGeneratingStory,
                    notice = storyGenNotice,
                    needsParentKey = storyGenNeedsKey,
                    hasParentKey = hasParentKey,
                    isDark = isDark,
                    onOpenParentApiKey = onOpenParentApiKey,
                    onGenerate = onGenerateTodaysStory,
                    onDismissNotice = onDismissStoryGenNotice
                )
            }

            // Story Cards: 2-column grid on phones/tablets (3 columns on very wide screens) for shorter, easier browsing
            val columns = if (isWide) 3 else 2
            val storyRows = stories.chunked(columns)
            items(storyRows, key = { row -> row.joinToString("_") { it.id } }) { rowStories ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowStories.forEach { story ->
                        StoryShelfCard(
                            story = story,
                            isRead = story.id in readStoryIds,
                            showAerab = showAerab,
                            languageMode = languageMode,
                            isDark = isDark,
                            coverImagePath = generatedStoryArt[story.id]?.get(0),
                            onClick = { onOpenStory(story) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                    repeat(columns - rowStories.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun StoryShelfCard(
    story: StoryLesson,
    isRead: Boolean,
    showAerab: Boolean,
    languageMode: String,
    isDark: Boolean,
    coverImagePath: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(story.colorHex).adaptiveAccent(isDark)
    val artworkRes = storyArtworkRes(story)
    BouncyQaidaCard(
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = accent.copy(alpha = 0.35f),
        modifier = modifier.testTag("story_card_${story.id}")
    ) {
        // Compact watercolor picture-book cover illustration
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
        ) {
            StoryIllustrationImage(
                drawableRes = artworkRes,
                imageFilePath = coverImagePath,
                contentDescription = story.englishTitle,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x280F172A),
                                Color(0x00000000),
                                Color(0x450F172A)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryBadge(
                    category = story.category,
                    isAiGenerated = story.isAiGenerated,
                    languageMode = languageMode
                )
                if (isRead) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = qaidaSuccessAccent(isDark)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Story completed",
                            tint = Color.White,
                            modifier = Modifier
                                .padding(3.dp)
                                .size(14.dp)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                val showEn = languageMode == "both" || languageMode == "en"
                val showUr = languageMode == "both" || languageMode == "ur"
                if (showEn) {
                    Text(
                        text = story.englishTitle,
                        style = MaterialTheme.typography.titleSmall.copy(
                            textDirection = TextDirection.Ltr
                        ),
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        minLines = 2,
                        maxLines = 2,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
                if (showUr) {
                    UrduNastaliqText(
                        text = story.titleUrdu.withAerab(showAerab),
                        fontSize = if (showEn) 17.sp else 20.sp,
                        color = if (showEn) accent else MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Right,
                        lineHeightMultiplier = 1.42f,
                        minLines = if (showEn) 1 else 2,
                        maxLines = if (showEn) 1 else 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${story.lines.size} pages",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Open story",
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun TodaysStoryCard(
    defaultCategory: StoryCategory,
    languageMode: String,
    isGenerating: Boolean,
    notice: String?,
    needsParentKey: Boolean,
    hasParentKey: Boolean,
    isDark: Boolean,
    onOpenParentApiKey: () -> Unit,
    onGenerate: (StoryCategory, String) -> Unit,
    onDismissNotice: () -> Unit
) {
    var category by rememberSaveable(defaultCategory) { mutableStateOf(defaultCategory) }
    var topicHint by rememberSaveable { mutableStateOf("") }
    var expanded by rememberSaveable { mutableStateOf(false) }
    val isOpen = expanded || isGenerating || needsParentKey || !notice.isNullOrBlank()

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = qaidaAmberContainer(isDark),
        border = BorderStroke(1.dp, qaidaAmberBorder(isDark).copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("todays_story_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clickable(enabled = !isGenerating) { expanded = !isOpen }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("todays_story_toggle_header"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = qaidaAmberTitle(isDark),
                    modifier = Modifier.size(19.dp)
                )
                val showEnToday = languageMode != "ur"
                val showUrToday = languageMode != "en"
                Column(modifier = Modifier.weight(1f)) {
                    if (showEnToday) {
                        Text(
                            text = if (isGenerating) "Creating Today's Story..." else "Today's New Story",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = qaidaAmberTitle(isDark),
                            maxLines = 1
                        )
                        if (!isOpen) {
                            Text(
                                text = "Tap to create a fresh story with drawings",
                                style = MaterialTheme.typography.labelSmall,
                                color = qaidaAmberBody(isDark).copy(alpha = 0.85f),
                                maxLines = 1
                            )
                        }
                    } else if (showUrToday) {
                        UrduNastaliqText(
                            text = if (isGenerating) "آج کی کہانی تیار ہو رہی ہے..." else "آج کی نئی کہانی",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = qaidaAmberTitle(isDark),
                            textAlign = TextAlign.Right,
                            lineHeightMultiplier = 1.42f,
                            maxLines = 1,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (!isOpen) {
                            UrduNastaliqText(
                                text = "نئی کہانی اور تصویریں بنانے کے لیے چھوئیں",
                                fontSize = 12.sp,
                                color = qaidaAmberBody(isDark).copy(alpha = 0.85f),
                                textAlign = TextAlign.Right,
                                lineHeightMultiplier = 1.4f,
                                maxLines = 1,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
                if (showEnToday && showUrToday) {
                    UrduNastaliqText(
                        text = "آج کی کہانی",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = qaidaAmberTitle(isDark),
                        lineHeightMultiplier = 1.42f,
                        maxLines = 1
                    )
                }
                Icon(
                    imageVector = if (isOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (isOpen) "Collapse new story creator" else "Expand new story creator",
                    tint = qaidaAmberTitle(isDark),
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(
                visible = isOpen,
                enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(120))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StoryCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text("${cat.emoji} ${if (cat == StoryCategory.ISLAMIC) "Islamic" else "General"}") },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("todays_story_cat_${cat.name.lowercase()}")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = topicHint,
                        onValueChange = { if (it.length <= 40) topicHint = it },
                        placeholder = { Text("Optional topic (e.g. cats, sharing)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("todays_story_topic_input")
                    )

                    Button(
                        onClick = { onGenerate(category, topicHint.trim()) },
                        enabled = !isGenerating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("todays_story_generate_button")
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Creating Today's Story...")
                        } else {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Get Today's Story",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = needsParentKey && !hasParentKey,
                        enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                        exit = shrinkVertically(tween(200)) + fadeOut(tween(160))
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("todays_story_missing_key_alert")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Key,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Add your Gemini key in Parent Controls.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Surface(
                                    onClick = {
                                        onDismissNotice()
                                        onOpenParentApiKey()
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("todays_story_add_key_button")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp)
                                    ) {
                                        Text(
                                            text = "Add Key",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = onDismissNotice,
                                    modifier = Modifier.testTag("todays_story_dismiss_key_alert")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Dismiss alert",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (!notice.isNullOrBlank() && !needsParentKey) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (notice.any { it in '\u0600'..'\u06FF' }) {
                                    UrduNastaliqText(
                                        text = notice,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.weight(1f)
                                    )
                                } else {
                                    Text(
                                        text = notice,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                IconButton(
                                    onClick = onDismissNotice,
                                    modifier = Modifier.testTag("todays_story_dismiss_notice")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Dismiss message",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
