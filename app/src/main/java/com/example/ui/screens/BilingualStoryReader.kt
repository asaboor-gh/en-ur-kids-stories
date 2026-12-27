package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StoryLesson
import com.example.data.StoryVocabWord
import com.example.ui.components.LocalSpeechStatus
import com.example.ui.components.QaidaAnimatedSpeakerIcon
import com.example.ui.components.UrduNastaliqText
import com.example.ui.components.withAerab
import com.example.ui.theme.adaptiveAccent
import com.example.ui.theme.qaidaAmberBorder
import com.example.ui.theme.qaidaErrorAccent
import com.example.ui.theme.qaidaErrorContainer
import com.example.ui.theme.qaidaErrorOnContainer
import com.example.ui.theme.qaidaMintContainer
import com.example.ui.theme.qaidaSuccessAccent
import com.example.ui.theme.qaidaSuccessContainer
import com.example.ui.theme.qaidaSuccessOnContainer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.random.Random

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BilingualStoryReader(
    story: StoryLesson,
    showBackButton: Boolean,
    onBack: () -> Unit,
    isRead: Boolean,
    showAerab: Boolean,
    languageMode: String = "both",
    activeStoryId: String?,
    activeStoryLineIndex: Int?,
    isStoryPlaying: Boolean,
    isStoryPaused: Boolean = false,
    onPlayStoryBilingual: (StoryLesson, String) -> Unit,
    onPauseStory: () -> Unit = {},
    onStopStory: () -> Unit,
    onSpeakText: (String, String) -> Unit,
    onSpeakBilingualPair: (String, String, String) -> Unit,
    onSpeakVocabPair: (StoryVocabWord, String) -> Unit,
    onSpeakAllVocab: (List<StoryVocabWord>, String) -> Unit,
    onSpeakLetter: (String, Boolean) -> Unit,
    activeVocabSpeakingId: String?,
    taggedVocabIds: Set<String>,
    onToggleTaggedVocab: (String) -> Unit,
    selectedQuizAnswer: Int?,
    onAnswerQuiz: (StoryLesson, Int) -> Unit,
    onMarkStoryRead: (String) -> Unit,
    nextStoryTitle: String? = null,
    onReadNextStory: (() -> Unit)? = null,
    generatedStoryArt: Map<Int, String> = emptyMap(),
    generatingArtSlots: Set<String> = emptySet(),
    artGenNotice: String? = null,
    hasParentKey: Boolean = false,
    onShuffleSceneArt: (Int, Boolean) -> Unit = { _, _ -> },
    onDismissArtNotice: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (showBackButton) {
        BackHandler {
            onStopStory()
            onBack()
        }
    }

    val isDark = isSystemInDarkTheme()
    val accent = Color(story.colorHex).adaptiveAccent(isDark)
    var selectedVocabId by rememberSaveable(story.id) { mutableStateOf<String?>(null) }
    var visitedPages by remember(story.id) { mutableStateOf(setOf(0)) }
    var wordMatchSolved by rememberSaveable(story.id) { mutableStateOf(false) }
    var gamesSolvedCount by rememberSaveable(story.id) { mutableIntStateOf(0) }
    val showEnglish = languageMode == "both" || languageMode == "en"
    val showUrdu = languageMode == "both" || languageMode == "ur"
    val isThisStoryPlaying = isStoryPlaying && activeStoryId == story.id
    val isThisStoryPaused = isStoryPaused && activeStoryId == story.id
    val speechStatus = LocalSpeechStatus.current

    // Keep the screen awake silently while reading a story (zero permission required)
    val hostView = LocalView.current
    DisposableEffect(hostView) {
        hostView.keepScreenOn = true
        onDispose {
            hostView.keepScreenOn = false
        }
    }

    // Total book pages = story sentence pages + final golden Lesson page
    val totalStoryPages = story.lines.size
    val totalBookPages = (totalStoryPages + 1).coerceAtLeast(1)
    val bookPagerState = rememberPagerState(initialPage = 0, pageCount = { totalBookPages })
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Stop active full-story narration if user changes language mode mid-story
    var lastLanguageMode by remember(story.id) { mutableStateOf(languageMode) }
    LaunchedEffect(languageMode) {
        if (lastLanguageMode != languageMode) {
            lastLanguageMode = languageMode
            if (isThisStoryPlaying || isThisStoryPaused) {
                onStopStory()
            }
        }
    }

    // Mark each flipped page as visited so its numbered circle lights up warmly!
    LaunchedEffect(bookPagerState.currentPage) {
        visitedPages = visitedPages + bookPagerState.currentPage
    }

    // Auto-flip book pages smoothly while "Read to Me" narrates the story!
    LaunchedEffect(isThisStoryPlaying, activeStoryLineIndex, totalBookPages) {
        if (isThisStoryPlaying && activeStoryLineIndex != null && activeStoryLineIndex >= 0) {
            val target = activeStoryLineIndex.coerceIn(0, totalBookPages - 1)
            if (bookPagerState.currentPage != target) {
                bookPagerState.animateScrollToPage(
                    page = target,
                    animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("bilingual_story_reader")
    ) {
        val isSideBySide = maxWidth >= 600.dp && showEnglish && showUrdu
        val horizontalPad = if (maxWidth >= 600.dp) 22.dp else 14.dp

        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 1040.dp)
                .fillMaxSize()
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = horizontalPad, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Sleek Storybook Header Bar
            item {
                StoryHeaderBar(
                    story = story,
                    showBackButton = showBackButton,
                    onBack = {
                        onStopStory()
                        onBack()
                    },
                    isRead = isRead,
                    showEnglish = showEnglish,
                    showUrdu = showUrdu,
                    showAerab = showAerab,
                    isThisStoryPlaying = isThisStoryPlaying,
                    isThisStoryPaused = isThisStoryPaused,
                    onPlayPauseToggle = {
                        if (isThisStoryPlaying) onPauseStory()
                        else onPlayStoryBilingual(story, languageMode)
                    },
                    onStop = onStopStory,
                    accent = accent,
                    isDark = isDark
                )
            }

            // 2. Classic Printed Children's Picture Book (warm paper + feathered watercolor art + alternating top/bottom ink text!)
            item {
                val paperColor = if (isDark) Color(0xFF1D222B) else Color(0xFFFCF9F0)
                val paperBorderColor = if (isDark) accent.copy(alpha = 0.25f) else Color(0xFFEBE3D0)
                val dividerColor = if (isDark) Color(0xFF343B48) else Color(0xFFE8DFC9)
                val inkColor = if (isDark) Color(0xFFF3EFE4) else Color(0xFF231F1A)
                val activeInkColor = if (isDark) Color(0xFFFCD34D) else accent

                val density = LocalDensity.current
                val pageHeights = remember(story.id) { mutableStateMapOf<Int, Int>() }
                LaunchedEffect(story.id, languageMode, showAerab, isSideBySide) {
                    // Retain the current page's height so language/aerab toggles glide smoothly from it
                    val current = bookPagerState.currentPage
                    pageHeights.keys.retainAll(setOf(current))
                }
                val targetPagerHeightPx by remember(story.id, totalBookPages) {
                    derivedStateOf {
                        val exactPos = (bookPagerState.currentPage + bookPagerState.currentPageOffsetFraction)
                            .coerceIn(0f, (totalBookPages - 1).toFloat())
                        val leftIdx = floor(exactPos).toInt()
                        val rightIdx = ceil(exactPos).toInt()
                        val fraction = exactPos - leftIdx
                        val leftH = pageHeights[leftIdx]
                        val rightH = pageHeights[rightIdx]
                        when {
                            leftH != null && rightH != null -> (leftH + (rightH - leftH) * fraction).roundToInt()
                            leftH != null -> leftH
                            rightH != null -> rightH
                            else -> pageHeights[bookPagerState.currentPage]
                        }
                    }
                }
                var hasInitializedHeight by remember(story.id) { mutableStateOf(false) }
                val measuredTargetPx = targetPagerHeightPx
                val animatedPagerHeightPx by animateFloatAsState(
                    targetValue = (measuredTargetPx ?: 0).toFloat(),
                    animationSpec = if (hasInitializedHeight) {
                        spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    } else {
                        snap()
                    },
                    label = "story_pager_height"
                )
                SideEffect {
                    if (!hasInitializedHeight && measuredTargetPx != null && measuredTargetPx > 0) {
                        hasInitializedHeight = true
                    }
                }
                val resolvedPagerHeightDp = if (measuredTargetPx != null && animatedPagerHeightPx > 0f) {
                    with(density) { animatedPagerHeightPx.toDp() }
                } else {
                    null
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = paperColor,
                    border = BorderStroke(0.75.dp, paperBorderColor),
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalPager(
                            state = bookPagerState,
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (resolvedPagerHeightDp != null) {
                                        Modifier.height(resolvedPagerHeightDp)
                                    } else {
                                        Modifier
                                    }
                                )
                        ) { pageIdx ->
                            val isMoralPage = pageIdx >= story.lines.size
                            val line = if (!isMoralPage) story.lines[pageIdx] else null
                            val isPageActive = isThisStoryPlaying && activeStoryLineIndex == pageIdx
                            val pageEn = if (isMoralPage) story.englishMoral else line?.english.orEmpty()
                            val pageUrDisplay = if (isMoralPage) story.moralUrdu else line?.urdu.orEmpty()
                            val pageUrTts = if (isMoralPage) story.moralTtsUrdu else line?.ttsUrdu.orEmpty()
                            val isSpeakingEn = pageEn.isNotBlank() && speechStatus.isSpeakingText(pageEn)
                            val isSpeakingUr = pageUrTts.isNotBlank() && speechStatus.isSpeakingText(pageUrTts)
                            val sceneSlot = storySceneSlot(story, pageIdx, isMoralPage)
                            val customArtPath = generatedStoryArt[sceneSlot]

                            fun readCurrentPage() {
                                onSpeakBilingualPair(pageEn, pageUrTts, languageMode)
                            }

                            // Alternate top/bottom just like a real two-page printed picture book spread!
                            val textAtTop = !isMoralPage && pageIdx % 2 == 0
                            val artFade = when {
                                isMoralPage -> BookArtFade.ALL_AROUND
                                textAtTop -> BookArtFade.TOP_SOFT
                                else -> BookArtFade.BOTTOM_SOFT
                            }
                            val textBlockHorizontalAlign = when {
                                isMoralPage -> Alignment.CenterHorizontally
                                pageIdx % 4 == 0 -> Alignment.Start
                                pageIdx % 4 == 1 -> Alignment.CenterHorizontally
                                pageIdx % 4 == 2 -> Alignment.End
                                else -> Alignment.Start
                            }
                            val useCenteredCaption = isMoralPage || (pageIdx % 4 == 1 && !isSideBySide)
                            val textBlockWidthFraction = if (isSideBySide && !isMoralPage) 0.96f else 1f

                            val storyTextBlock: @Composable () -> Unit = {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth(textBlockWidthFraction)
                                        .padding(
                                            start = 18.dp,
                                            end = 18.dp,
                                            top = if (textAtTop) 20.dp else 6.dp,
                                            bottom = if (textAtTop) 4.dp else 18.dp
                                        ),
                                    horizontalAlignment = textBlockHorizontalAlign,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (isSideBySide && !isMoralPage) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(IntrinsicSize.Min),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            BookEnglishSentence(
                                                text = pageEn,
                                                isMoral = false,
                                                isCentered = false,
                                                isActive = isPageActive,
                                                isSpeaking = isSpeakingEn,
                                                inkColor = inkColor,
                                                activeInkColor = activeInkColor,
                                                onClick = { onSpeakText(pageEn, "en-US") },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("story_line_speak_en_$pageIdx")
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .width(1.dp)
                                                    .fillMaxHeight()
                                                    .padding(vertical = 8.dp)
                                                    .background(dividerColor)
                                            )
                                            BookUrduSentence(
                                                displayUrdu = pageUrDisplay,
                                                isMoral = false,
                                                isCentered = false,
                                                showAerab = showAerab,
                                                isActive = isPageActive,
                                                isSpeaking = isSpeakingUr,
                                                inkColor = inkColor,
                                                activeInkColor = activeInkColor,
                                                onClick = { onSpeakText(pageUrTts, "ur-PK") },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("story_line_speak_ur_$pageIdx")
                                            )
                                        }
                                    } else {
                                        if (showEnglish && pageEn.isNotBlank()) {
                                            BookEnglishSentence(
                                                text = if (isMoralPage) "Lesson: $pageEn" else pageEn,
                                                isMoral = isMoralPage,
                                                isCentered = useCenteredCaption,
                                                isActive = isPageActive,
                                                isSpeaking = isSpeakingEn,
                                                inkColor = inkColor,
                                                activeInkColor = activeInkColor,
                                                onClick = { onSpeakText(pageEn, "en-US") },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag(if (isMoralPage) "story_moral_speak_en" else "story_line_speak_en_$pageIdx")
                                            )
                                        }
                                        if (showEnglish && showUrdu && pageEn.isNotBlank()) {
                                            StoryOrnamentDivider(accent = accent)
                                        }
                                        if (showUrdu) {
                                            BookUrduSentence(
                                                displayUrdu = if (isMoralPage) "سبق: $pageUrDisplay" else pageUrDisplay,
                                                isMoral = isMoralPage,
                                                isCentered = useCenteredCaption,
                                                showAerab = showAerab,
                                                isActive = isPageActive,
                                                isSpeaking = isSpeakingUr,
                                                inkColor = inkColor,
                                                activeInkColor = activeInkColor,
                                                onClick = { onSpeakText(pageUrTts, "ur-PK") },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag(if (isMoralPage) "story_moral_speak_ur" else "story_line_speak_ur_$pageIdx")
                                            )
                                        }
                                    }
                                }
                            }

                            val isRtlLayout = LocalLayoutDirection.current == LayoutDirection.Rtl

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(
                                        if (resolvedPagerHeightDp != null) {
                                            Modifier.heightIn(min = resolvedPagerHeightDp)
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .bookPageFlipTransition(
                                        offsetProvider = {
                                            (bookPagerState.currentPage - pageIdx) + bookPagerState.currentPageOffsetFraction
                                        },
                                        pageIndex = pageIdx,
                                        totalPages = totalBookPages,
                                        isRtl = isRtlLayout,
                                        isDark = isDark
                                    )
                                    .background(paperColor)
                                    .testTag(if (isMoralPage) "story_page_moral" else "story_line_card_$pageIdx")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .wrapContentHeight(align = Alignment.Top, unbounded = true)
                                        .heightIn(min = if (isSideBySide) 365.dp else 390.dp)
                                        .onSizeChanged { measuredSize ->
                                            if (measuredSize.height > 0) {
                                                pageHeights[pageIdx] = measuredSize.height
                                            }
                                        },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    if (isMoralPage) {
                                        // Warm golden star badge centered on open cream paper above the vignette
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 14.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = if (isDark) Color(0xFF2D2719) else Color(0xFFFFF8E1),
                                                border = BorderStroke(2.dp, Color(0xFFF59E0B)),
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(text = "🌟", fontSize = 24.sp)
                                                }
                                            }
                                        }
                                        val isCurrentBookPage = bookPagerState.currentPage == pageIdx
                                        StoryBookPageArtwork(
                                            story = story,
                                            pageIndex = pageIdx,
                                            fadeStyle = artFade,
                                            paperColor = paperColor,
                                            isMoralPage = true,
                                            isCurrentPage = isCurrentBookPage,
                                            customImagePath = customArtPath,
                                            onTapPicture = { readCurrentPage() },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(if (isSideBySide) 290.dp else 225.dp)
                                        )
                                        storyTextBlock()
                                    } else if (textAtTop) {
                                        // Odd-spread left page look: story ink printed at TOP, feathered watercolor melting below!
                                        storyTextBlock()
                                        StoryBookPageArtwork(
                                            story = story,
                                            pageIndex = pageIdx,
                                            fadeStyle = artFade,
                                            paperColor = paperColor,
                                            isMoralPage = false,
                                            isCurrentPage = bookPagerState.currentPage == pageIdx,
                                            customImagePath = customArtPath,
                                            onTapPicture = { readCurrentPage() },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(if (isSideBySide) 320.dp else 250.dp)
                                        )
                                    } else {
                                        // Even-spread right page look: feathered watercolor on TOP, story ink printed smoothly below!
                                        StoryBookPageArtwork(
                                            story = story,
                                            pageIndex = pageIdx,
                                            fadeStyle = artFade,
                                            paperColor = paperColor,
                                            isMoralPage = false,
                                            isCurrentPage = bookPagerState.currentPage == pageIdx,
                                            customImagePath = customArtPath,
                                            onTapPicture = { readCurrentPage() },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(if (isSideBySide) 320.dp else 250.dp)
                                        )
                                        storyTextBlock()
                                    }
                                }

                                // Whisper-soft printed book gutter shading along the left binding edge
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                0.00f to Color.Black.copy(alpha = if (isDark) 0.22f else 0.055f),
                                                0.035f to Color.Transparent
                                            )
                                        )
                                )
                            }
                        }

                        // Subtle hairline separating the open book page from the bottom page-number bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(1.dp)
                                .background(dividerColor.copy(alpha = 0.7f))
                        )

                        // Calm Storybook Page Controls: <   ••••••  Page 1 of 6   >
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = {
                                    if (bookPagerState.currentPage > 0) {
                                        scope.launch {
                                            bookPagerState.animateScrollToPage(
                                                page = bookPagerState.currentPage - 1,
                                                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
                                            )
                                        }
                                    }
                                },
                                enabled = bookPagerState.currentPage > 0,
                                modifier = Modifier.testTag("story_page_prev_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (bookPagerState.currentPage > 0) {
                                                accent.copy(alpha = if (isDark) 0.22f else 0.12f)
                                            } else {
                                                Color.Transparent
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        contentDescription = "Previous page",
                                        tint = if (bookPagerState.currentPage > 0) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    repeat(totalBookPages) { idx ->
                                        val isCurrent = bookPagerState.currentPage == idx
                                        val isMoral = idx >= story.lines.size
                                        val isVisited = idx in visitedPages
                                        val dotColor by animateColorAsState(
                                            targetValue = when {
                                                isCurrent -> accent
                                                isMoral -> Color(0xFFF59E0B).copy(alpha = 0.85f)
                                                isVisited -> accent.copy(alpha = 0.42f)
                                                else -> MaterialTheme.colorScheme.outlineVariant
                                            },
                                            animationSpec = tween(220),
                                            label = "story_dot_color"
                                        )
                                        val dotWidth by animateFloatAsState(
                                            targetValue = if (isCurrent) 22f else 8f,
                                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                            label = "story_dot_width"
                                        )
                                        Box(
                                            modifier = Modifier
                                                .height(8.dp)
                                                .width(dotWidth.dp)
                                                .clip(CircleShape)
                                                .background(dotColor)
                                                .testTag("story_page_num_${idx + 1}")
                                        )
                                    }
                                }
                                Text(
                                    text = if (bookPagerState.currentPage >= story.lines.size) {
                                        "Lesson"
                                    } else {
                                        "Page ${bookPagerState.currentPage + 1} of $totalBookPages"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            IconButton(
                                onClick = {
                                    if (bookPagerState.currentPage < totalBookPages - 1) {
                                        scope.launch {
                                            bookPagerState.animateScrollToPage(
                                                page = bookPagerState.currentPage + 1,
                                                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
                                            )
                                        }
                                    }
                                },
                                enabled = bookPagerState.currentPage < totalBookPages - 1,
                                modifier = Modifier.testTag("story_page_next_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (bookPagerState.currentPage < totalBookPages - 1) {
                                                accent
                                            } else {
                                                Color.Transparent
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "Next page",
                                        tint = if (bookPagerState.currentPage < totalBookPages - 1) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. New Picture Words BELOW the Story (Detail card expands RIGHT BELOW its own row!)
            if (story.vocabulary.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (showEnglish) {
                                    Text(
                                        text = "New Words",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                if (showUrdu) {
                                    UrduNastaliqText(
                                        text = "نئے الفاظ",
                                        fontSize = 15.sp,
                                        color = if (showEnglish) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.Right,
                                        lineHeightMultiplier = 1.42f,
                                        maxLines = 1,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Surface(
                                onClick = { onSpeakAllVocab(story.vocabulary, languageMode) },
                                shape = RoundedCornerShape(50),
                                color = accent.copy(alpha = if (isDark) 0.22f else 0.12f),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("story_read_all_vocab_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    if (!showEnglish && showUrdu) {
                                        UrduNastaliqText(
                                            text = "سب سنیں",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = accent,
                                            lineHeightMultiplier = 1.35f,
                                            maxLines = 1
                                        )
                                    } else {
                                        Text(
                                            text = "Read All",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = accent,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        val columns = if (isSideBySide) 3 else 2
                        val vocabRows = story.vocabulary.chunked(columns)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            vocabRows.forEach { rowItems ->
                                val rowSelectedVocab = rowItems.firstOrNull { it.id == selectedVocabId }

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(IntrinsicSize.Max),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowItems.forEach { vocab ->
                                            val vocabKey = "${story.id}:${vocab.id}"
                                            PictureWordTile(
                                                vocab = vocab,
                                                isSelected = selectedVocabId == vocab.id,
                                                isSpeaking = activeVocabSpeakingId == vocab.id,
                                                isTagged = vocabKey in taggedVocabIds,
                                                showEnglish = showEnglish,
                                                showUrdu = showUrdu,
                                                showAerab = showAerab,
                                                accent = accent,
                                                isDark = isDark,
                                                onClick = {
                                                    onSpeakVocabPair(vocab, languageMode)
                                                    selectedVocabId = if (selectedVocabId == vocab.id) null else vocab.id
                                                },
                                                onToggleTag = { onToggleTaggedVocab(vocabKey) },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                            )
                                        }
                                        repeat(columns - rowItems.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }

                                    // Opens RIGHT BELOW the clicked card's row and glides smoothly into view!
                                    val cardBringIntoView = remember { BringIntoViewRequester() }
                                    LaunchedEffect(rowSelectedVocab?.id) {
                                        if (rowSelectedVocab != null) {
                                            delay(160L)
                                            cardBringIntoView.bringIntoView()
                                            delay(240L)
                                            cardBringIntoView.bringIntoView()
                                        }
                                    }
                                    AnimatedVisibility(
                                        visible = rowSelectedVocab != null,
                                        enter = expandVertically() + fadeIn(),
                                        exit = shrinkVertically() + fadeOut()
                                    ) {
                                        if (rowSelectedVocab != null) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .bringIntoViewRequester(cardBringIntoView)
                                                    .padding(bottom = 12.dp)
                                            ) {
                                                key(rowSelectedVocab.id) {
                                                    val vocabKey = "${story.id}:${rowSelectedVocab.id}"
                                                    ExpandableStoryVocabCard(
                                                        vocab = rowSelectedVocab,
                                                        isTagged = vocabKey in taggedVocabIds,
                                                        isSpeaking = activeVocabSpeakingId == rowSelectedVocab.id,
                                                        showAerab = showAerab,
                                                        languageMode = languageMode,
                                                        expandedOverride = true,
                                                        onToggleExpandOverride = { selectedVocabId = null },
                                                        onToggleTag = { onToggleTaggedVocab(vocabKey) },
                                                        onSpeakPair = { onSpeakVocabPair(rowSelectedVocab, languageMode) },
                                                        onSpeakText = onSpeakText,
                                                        onSpeakLetter = onSpeakLetter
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

            // 5. Interactive Play & Learn Vocabulary Games Hub (Match, Listen, Build, Memory Flip)
            if (story.vocabulary.size >= 3) {
                item {
                    VocabGamesHubCard(
                        hubKey = story.id,
                        vocabulary = story.vocabulary,
                        languageMode = languageMode,
                        showAerab = showAerab,
                        accent = accent,
                        isDark = isDark,
                        onSpeakText = onSpeakText,
                        onSpeakLetter = onSpeakLetter,
                        onSolvedCountChange = { count ->
                            gamesSolvedCount = count
                            wordMatchSolved = count > 0
                        }
                    )
                }
            }

            // 6. Bilingual Quick Quiz (balanced option order + moral explanation)
            if (story.question != null) {
                item {
                    BilingualStoryQuizCard(
                        story = story,
                        selectedIndex = selectedQuizAnswer,
                        showEnglish = showEnglish,
                        showUrdu = showUrdu,
                        isSideBySide = isSideBySide,
                        showAerab = showAerab,
                        languageMode = languageMode,
                        isDark = isDark,
                        onSpeakBilingualPair = onSpeakBilingualPair,
                        onAnswer = { idx -> onAnswerQuiz(story, idx) }
                    )
                }
            }

            // 7. Parent–Child Reflection ("Talk Together")
            item {
                TalkTogetherCard(
                    story = story,
                    showEnglish = showEnglish,
                    showUrdu = showUrdu,
                    showAerab = showAerab,
                    languageMode = languageMode,
                    isDark = isDark,
                    onSpeakBilingualPair = onSpeakBilingualPair
                )
            }

            // 8. Rich Story Completion & Next Story Card
            item {
                val quizSolved = story.question != null && selectedQuizAnswer == story.question.correctIndex
                StoryCompletionCard(
                    story = story,
                    isRead = isRead,
                    showEnglish = showEnglish,
                    showUrdu = showUrdu,
                    pagesVisited = visitedPages.size,
                    totalPages = totalBookPages,
                    quizSolved = quizSolved,
                    wordMatchSolved = wordMatchSolved,
                    gamesSolvedCount = gamesSolvedCount,
                    nextStoryTitle = nextStoryTitle,
                    isDark = isDark,
                    onMarkRead = { onMarkStoryRead(story.id) },
                    onReadNext = onReadNextStory,
                    onReadAgain = {
                        scope.launch {
                            listState.animateScrollToItem(0)
                            bookPagerState.animateScrollToPage(
                                page = 0,
                                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
                            )
                        }
                    }
                )
            }

            // 9. Quiet Parent Artwork Tools (far below the child's story area for AI stories only)
            if (story.isAiGenerated && hasParentKey) {
                item {
                    val currentPageIdx = bookPagerState.currentPage
                    val currentIsMoral = currentPageIdx >= story.lines.size
                    val currentSlot = storySceneSlot(story, currentPageIdx, currentIsMoral)
                    val isPaintingCurrent = "${story.id}:$currentSlot" in generatingArtSlots
                    ParentStoryArtworkFooter(
                        pageNumber = currentPageIdx + 1,
                        isMoralPage = currentIsMoral,
                        isPainting = isPaintingCurrent,
                        artGenNotice = artGenNotice,
                        onShuffleCurrentScene = {
                            onShuffleSceneArt(currentPageIdx, currentIsMoral)
                            scope.launch { listState.animateScrollToItem(0) }
                        },
                        onDismissNotice = onDismissArtNotice
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun ParentStoryArtworkFooter(
    pageNumber: Int,
    isMoralPage: Boolean,
    isPainting: Boolean,
    artGenNotice: String?,
    onShuffleCurrentScene: () -> Unit,
    onDismissNotice: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("parent_story_artwork_footer")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Parent Artwork Tools",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = onShuffleCurrentScene,
                enabled = !isPainting,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("story_shuffle_art_button")
            ) {
                if (isPainting) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Painting New Drawing…",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Shuffle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isMoralPage) {
                            "New Drawing for Lesson Page"
                        } else {
                            "New Drawing for Page $pageNumber"
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = "Modest, kid-safe watercolors only (never depicts Prophets or God).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            AnimatedVisibility(
                visible = !artGenNotice.isNullOrBlank(),
                enter = expandVertically(tween(180)) + fadeIn(tween(160)),
                exit = shrinkVertically(tween(160)) + fadeOut(tween(120))
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("story_art_notice_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = artGenNotice.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onDismissNotice,
                            modifier = Modifier.testTag("story_art_notice_dismiss")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Dismiss artwork notice",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoryHeaderBar(
    story: StoryLesson,
    showBackButton: Boolean,
    onBack: () -> Unit,
    isRead: Boolean,
    showEnglish: Boolean,
    showUrdu: Boolean,
    showAerab: Boolean,
    isThisStoryPlaying: Boolean,
    isThisStoryPaused: Boolean,
    onPlayPauseToggle: () -> Unit,
    onStop: () -> Unit,
    accent: Color,
    isDark: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (showBackButton) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("story_reader_back_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to stories",
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            if (showEnglish) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = story.englishTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            textDirection = TextDirection.Ltr
                        ),
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isRead) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Story completed",
                            tint = qaidaSuccessAccent(isDark),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            if (showUrdu) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End)
                ) {
                    if (!showEnglish && isRead) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Story completed",
                            tint = qaidaSuccessAccent(isDark),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    UrduNastaliqText(
                        text = story.titleUrdu.withAerab(showAerab),
                        fontSize = if (showEnglish) 18.sp else 21.sp,
                        color = if (showEnglish) accent else MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Right,
                        lineHeightMultiplier = 1.42f,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AnimatedVisibility(
                visible = isThisStoryPlaying || isThisStoryPaused,
                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(tween(160)),
                exit = scaleOut(tween(140)) + fadeOut(tween(120))
            ) {
                Surface(
                    onClick = onStop,
                    shape = CircleShape,
                    color = qaidaErrorContainer(isDark),
                    border = BorderStroke(1.dp, qaidaErrorAccent(isDark).copy(alpha = 0.45f)),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("story_stop_bilingual_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Stop,
                            contentDescription = "Stop and restart story",
                            tint = qaidaErrorAccent(isDark),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            val playBg by animateColorAsState(
                targetValue = when {
                    isThisStoryPlaying -> accent
                    isThisStoryPaused -> qaidaSuccessAccent(isDark)
                    else -> Color(0xFFF59E0B)
                },
                animationSpec = tween(220),
                label = "play_button_bg"
            )
            val playIconTint = if (isThisStoryPlaying || isThisStoryPaused) Color.White else Color(0xFF1E293B)
            Surface(
                onClick = onPlayPauseToggle,
                shape = CircleShape,
                color = playBg,
                shadowElevation = 3.dp,
                modifier = Modifier
                    .size(52.dp)
                    .testTag("story_play_bilingual_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    AnimatedContent(
                        targetState = isThisStoryPlaying,
                        transitionSpec = {
                            (scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(tween(140)))
                                .togetherWith(scaleOut(tween(120)) + fadeOut(tween(100)))
                        },
                        label = "play_pause_morph"
                    ) { playing ->
                        Icon(
                            imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = when {
                                playing -> "Pause reading"
                                isThisStoryPaused -> "Resume reading"
                                else -> "Read story to me"
                            },
                            tint = playIconTint,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BookEnglishSentence(
    text: String,
    isMoral: Boolean,
    isCentered: Boolean,
    isActive: Boolean,
    isSpeaking: Boolean,
    inkColor: Color,
    activeInkColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor = if (isActive || isSpeaking || isMoral) activeInkColor else inkColor
    val fontSize = if (isMoral) 19.sp else 21.sp
    val lineHeight = if (isMoral) 28.sp else 30.sp
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = FontFamily.Serif,
                fontSize = fontSize,
                lineHeight = lineHeight,
                textDirection = TextDirection.Ltr
            ),
            textAlign = if (isCentered) TextAlign.Center else TextAlign.Start,
            fontWeight = if (isActive || isSpeaking || isMoral) FontWeight.Bold else FontWeight.Medium,
            color = textColor,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier.size(28.dp),
            contentAlignment = Alignment.Center
        ) {
            QaidaAnimatedSpeakerIcon(
                isLoading = false,
                isSpeaking = isSpeaking,
                tint = if (isSpeaking || isActive) activeInkColor else activeInkColor.copy(alpha = 0.65f),
                ringColor = activeInkColor,
                iconSize = 17.dp,
                ringSize = 26.dp,
                contentDescription = "Tap to read English sentence"
            )
        }
    }
}

@Composable
private fun BookUrduSentence(
    displayUrdu: String,
    isMoral: Boolean,
    isCentered: Boolean,
    showAerab: Boolean,
    isActive: Boolean,
    isSpeaking: Boolean,
    inkColor: Color,
    activeInkColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor = if (isActive || isSpeaking || isMoral) activeInkColor else inkColor
    val fontSize = if (isMoral) 24.sp else 27.sp
    val rendered = displayUrdu.withAerab(showAerab)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier = modifier
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onClick)
                .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            UrduNastaliqText(
                text = rendered,
                fontSize = fontSize,
                fontWeight = if (isActive || isSpeaking || isMoral) FontWeight.Bold else FontWeight.Normal,
                color = textColor,
                textAlign = if (isCentered) TextAlign.Center else TextAlign.Right,
                lineHeightMultiplier = 1.78f,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier.size(28.dp),
                contentAlignment = Alignment.Center
            ) {
                QaidaAnimatedSpeakerIcon(
                    isLoading = false,
                    isSpeaking = isSpeaking,
                    tint = if (isSpeaking || isActive) activeInkColor else activeInkColor.copy(alpha = 0.65f),
                    ringColor = activeInkColor,
                    iconSize = 17.dp,
                    ringSize = 26.dp,
                    contentDescription = "اُردو جملہ سننے کے لیے چھوئیں"
                )
            }
        }
    }
}

@Composable
private fun PictureWordTile(
    vocab: StoryVocabWord,
    isSelected: Boolean,
    isSpeaking: Boolean,
    isTagged: Boolean,
    showEnglish: Boolean,
    showUrdu: Boolean,
    showAerab: Boolean,
    accent: Color,
    isDark: Boolean,
    onClick: () -> Unit,
    onToggleTag: () -> Unit,
    modifier: Modifier = Modifier
) {
    val targetBgColor = when {
        isSpeaking -> qaidaMintContainer(isDark)
        isSelected -> accent.copy(alpha = if (isDark) 0.24f else 0.14f)
            .compositeOver(MaterialTheme.colorScheme.surface)
        else -> MaterialTheme.colorScheme.surface
    }
    val bgColor by animateColorAsState(targetValue = targetBgColor, animationSpec = tween(220), label = "vocab_tile_bg")
    val targetBorderColor = when {
        isSelected || isSpeaking -> accent
        isTagged -> qaidaAmberBorder(isDark)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)
    }
    val borderColor by animateColorAsState(targetValue = targetBorderColor, animationSpec = tween(220), label = "vocab_tile_border")
    val tileScale by animateFloatAsState(
        targetValue = if (isSpeaking) 1.03f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "vocab_tile_scale"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(if (isSelected || isSpeaking || isTagged) 1.75.dp else 1.dp, borderColor),
        tonalElevation = if (isSelected) 2.dp else 1.dp,
        modifier = modifier
            .graphicsLayer {
                scaleX = tileScale
                scaleY = tileScale
            }
            .testTag("vocab_tile_${vocab.id}")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = "Tap to hear ${vocab.english}",
                tint = accent.copy(alpha = if (isSpeaking || isSelected) 1f else 0.5f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 9.dp, top = 9.dp)
                    .size(14.dp)
            )
            IconButton(
                onClick = onToggleTag,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .testTag("vocab_tile_tag_${vocab.id}")
            ) {
                Icon(
                    imageVector = if (isTagged) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = if (isTagged) "Remove saved word" else "Save word",
                    tint = if (isTagged) qaidaAmberBorder(isDark) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.size(17.dp)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = accent.copy(alpha = 0.12f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = vocab.emoji, fontSize = 22.sp)
                    }
                }
                if (showEnglish) {
                    Text(
                        text = vocab.english,
                        style = MaterialTheme.typography.labelLarge.copy(textDirection = TextDirection.Ltr),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (showUrdu) {
                    UrduNastaliqText(
                        text = vocab.urdu.withAerab(showAerab),
                        fontSize = 16.sp,
                        color = accent,
                        textAlign = TextAlign.Center,
                        lineHeightMultiplier = 1.32f,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun BilingualStoryQuizCard(
    story: StoryLesson,
    selectedIndex: Int?,
    showEnglish: Boolean,
    showUrdu: Boolean,
    isSideBySide: Boolean,
    showAerab: Boolean,
    languageMode: String,
    isDark: Boolean,
    onSpeakBilingualPair: (String, String, String) -> Unit,
    onAnswer: (Int) -> Unit
) {
    val question = story.question ?: return
    val isRightAnswer = selectedIndex != null && selectedIndex == question.correctIndex
    val isWrongAnswer = selectedIndex != null && selectedIndex != question.correctIndex

    // Deterministically shuffle display order per story so the correct answer isn't always first!
    val displayOrder = remember(story.id, question.optionsUrdu.size) {
        question.optionsUrdu.indices.toList().shuffled(Random(story.id.hashCode() + 99))
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.5.dp,
            color = when {
                isRightAnswer -> qaidaSuccessAccent(isDark)
                isWrongAnswer -> qaidaErrorAccent(isDark).copy(alpha = 0.7f)
                else -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("story_quiz_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Quiz,
                    contentDescription = null,
                    tint = if (isRightAnswer) qaidaSuccessAccent(isDark) else MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
                if (showEnglish) {
                    Text(
                        text = if (isRightAnswer) "Awesome! ⭐" else "Quick Quiz",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isRightAnswer) qaidaSuccessAccent(isDark) else MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.weight(1f))
                }
                if (showUrdu) {
                    UrduNastaliqText(
                        text = if (isRightAnswer) "شاباش!" else "چھوٹا سوال",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isRightAnswer) qaidaSuccessAccent(isDark) else MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Right,
                        lineHeightMultiplier = 1.42f,
                        maxLines = 1,
                        modifier = if (showEnglish) Modifier else Modifier.weight(1f)
                    )
                }
                IconButton(
                    onClick = {
                        onSpeakBilingualPair(question.promptEnglish, question.promptUrdu, languageMode)
                    },
                    modifier = Modifier.testTag("story_quiz_speak_prompt")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Read quiz question aloud",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (isSideBySide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = question.promptEnglish,
                        style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    UrduNastaliqText(
                        text = question.promptUrdu.withAerab(showAerab),
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                if (showEnglish && question.promptEnglish.isNotBlank()) {
                    Text(
                        text = question.promptEnglish,
                        style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (showUrdu) {
                    UrduNastaliqText(
                        text = question.promptUrdu.withAerab(showAerab),
                        fontSize = 19.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            displayOrder.forEach { originalIdx ->
                val urduOpt = question.optionsUrdu[originalIdx]
                val enOpt = question.optionsEnglish.getOrNull(originalIdx).orEmpty()
                val answered = selectedIndex != null
                val isSelected = selectedIndex == originalIdx
                val isCorrect = originalIdx == question.correctIndex
                val targetBg = when {
                    answered && isCorrect -> qaidaSuccessContainer(isDark)
                    answered && isSelected && !isCorrect -> qaidaErrorContainer(isDark)
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                }
                val targetBorder = when {
                    answered && isCorrect -> qaidaSuccessAccent(isDark)
                    answered && isSelected && !isCorrect -> qaidaErrorAccent(isDark)
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                val targetTextColor = when {
                    answered && isCorrect -> qaidaSuccessOnContainer(isDark)
                    answered && isSelected && !isCorrect -> qaidaErrorOnContainer(isDark)
                    else -> MaterialTheme.colorScheme.onSurface
                }
                val bg by animateColorAsState(targetValue = targetBg, animationSpec = tween(220), label = "quiz_opt_bg")
                val border by animateColorAsState(targetValue = targetBorder, animationSpec = tween(220), label = "quiz_opt_border")
                val textColor by animateColorAsState(targetValue = targetTextColor, animationSpec = tween(220), label = "quiz_opt_text")

                Surface(
                    onClick = { onAnswer(originalIdx) },
                    shape = RoundedCornerShape(14.dp),
                    color = bg,
                    border = BorderStroke(1.2.dp, border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("story_quiz_opt_$originalIdx")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (showEnglish && enOpt.isNotBlank()) {
                            Text(
                                text = enOpt,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = textColor,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (showUrdu) {
                            UrduNastaliqText(
                                text = urduOpt.withAerab(showAerab),
                                fontSize = 18.sp,
                                color = textColor,
                                textAlign = TextAlign.Right,
                                modifier = if (showEnglish && enOpt.isNotBlank()) {
                                    Modifier.padding(start = 12.dp)
                                } else {
                                    Modifier.fillMaxWidth()
                                }
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = isRightAnswer) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = qaidaSuccessContainer(isDark),
                    border = BorderStroke(1.dp, qaidaSuccessAccent(isDark).copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (showEnglish && story.englishMoral.isNotBlank()) {
                            Text(
                                text = "You remembered the lesson! ${story.englishMoral}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = qaidaSuccessOnContainer(isDark)
                            )
                        }
                        if (showUrdu) {
                            UrduNastaliqText(
                                text = "بہت خوب! ${story.moralUrdu.withAerab(showAerab)}",
                                fontSize = 14.sp,
                                color = qaidaSuccessOnContainer(isDark),
                                textAlign = TextAlign.Right,
                                lineHeightMultiplier = 1.4f,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = isWrongAnswer) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = qaidaErrorContainer(isDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (showEnglish) {
                            Text(
                                text = "Good try! Look at the green answer and remember what happened in the story.",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = qaidaErrorOnContainer(isDark)
                            )
                        }
                        if (showUrdu) {
                            UrduNastaliqText(
                                text = "شاباش، اچھی کوشش! سبز جواب دیکھیے اور کہانی کا سبق یاد کیجیے۔",
                                fontSize = 14.sp,
                                color = qaidaErrorOnContainer(isDark),
                                textAlign = TextAlign.Right,
                                lineHeightMultiplier = 1.4f,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
