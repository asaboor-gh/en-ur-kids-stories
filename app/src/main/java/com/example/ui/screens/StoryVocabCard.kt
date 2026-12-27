package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StoryCategory
import com.example.data.StoryVocabWord
import com.example.data.StoryWordOrigins
import com.example.ui.components.UrduNastaliqText
import com.example.ui.components.withAerab
import com.example.ui.theme.qaidaAmberBorder
import com.example.ui.theme.qaidaMintContainer
import com.example.ui.theme.qaidaMintTitle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun ExpandableStoryVocabCard(
    vocab: StoryVocabWord,
    isTagged: Boolean,
    isSpeaking: Boolean,
    showAerab: Boolean,
    languageMode: String,
    onToggleTag: () -> Unit,
    onSpeakPair: () -> Unit,
    onSpeakText: (String, String) -> Unit,
    onSpeakLetter: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    expandedOverride: Boolean? = null,
    onToggleExpandOverride: (() -> Unit)? = null
) {
    val isDark = isSystemInDarkTheme()
    var internalExpanded by rememberSaveable(vocab.id) { mutableStateOf(false) }
    val expanded = expandedOverride ?: internalExpanded
    val toggleExpanded: () -> Unit = {
        if (onToggleExpandOverride != null) onToggleExpandOverride()
        else internalExpanded = !internalExpanded
    }

    val guide = StoryWordOrigins.guideFor(vocab)
    val accent = MaterialTheme.colorScheme.primary
    val showEnglish = languageMode == "both" || languageMode == "en"
    val showUrdu = languageMode == "both" || languageMode == "ur"
    val borderColor = when {
        isSpeaking -> accent
        isTagged -> qaidaAmberBorder(isDark)
        expanded -> accent.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    val selfBringIntoView = remember { BringIntoViewRequester() }
    LaunchedEffect(expanded) {
        if (expanded && expandedOverride == null) {
            delay(160L)
            selfBringIntoView.bringIntoView()
            delay(240L)
            selfBringIntoView.bringIntoView()
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isSpeaking) qaidaMintContainer(isDark) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (isSpeaking || isTagged || expanded) 1.5.dp else 1.dp, borderColor),
        tonalElevation = if (expanded) 2.dp else 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .bringIntoViewRequester(selfBringIntoView)
            .testTag("vocab_card_${vocab.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Summary Row: Emoji + Bilingual Word + Speaker + Bookmark + Expand
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = accent.copy(alpha = 0.12f),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = vocab.emoji, fontSize = 24.sp)
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    if (showEnglish) {
                        Text(
                            text = vocab.english,
                            style = MaterialTheme.typography.titleMedium.copy(
                                textDirection = TextDirection.Ltr
                            ),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (showUrdu) {
                        UrduNastaliqText(
                            text = vocab.urdu.withAerab(showAerab),
                            fontSize = 18.sp,
                            color = accent,
                            textAlign = TextAlign.Right,
                            lineHeightMultiplier = 1.45f,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                IconButton(
                    onClick = onSpeakPair,
                    modifier = Modifier.testTag("vocab_speak_${vocab.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Read word ${vocab.english}",
                        tint = if (isSpeaking) qaidaMintTitle(isDark) else accent
                    )
                }
                IconButton(
                    onClick = onToggleTag,
                    modifier = Modifier.testTag("vocab_tag_${vocab.id}")
                ) {
                    Icon(
                        imageVector = if (isTagged) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (isTagged) "Remove saved word" else "Save word",
                        tint = if (isTagged) qaidaAmberBorder(isDark) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = toggleExpanded,
                    modifier = Modifier.testTag("vocab_expand_${vocab.id}")
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (expanded) "Hide word story" else "Open word story",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Collapsible 3-page Mini Pager (Origin | Letters | Example)
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                val pagerState = rememberPagerState(pageCount = { 3 })
                val scope = rememberCoroutineScope()
                val pageTitles = if (!showEnglish && showUrdu) {
                    listOf("اصل", "حروف", "مثال")
                } else {
                    listOf("Origin", "Letters", "Example")
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pageTitles.forEachIndexed { pageIdx, title ->
                            val selected = pagerState.currentPage == pageIdx
                            Surface(
                                onClick = { scope.launch { pagerState.animateScrollToPage(pageIdx) } },
                                shape = RoundedCornerShape(50),
                                color = if (selected) accent else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) accent else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (!showEnglish && showUrdu) {
                                        UrduNastaliqText(
                                            text = title,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                            lineHeightMultiplier = 1.35f,
                                            maxLines = 1
                                        )
                                    } else {
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HorizontalPager(
                        state = pagerState,
                        verticalAlignment = Alignment.Top,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 120.dp)
                    ) { page ->
                        when (page) {
                            0 -> WordOriginPage(
                                vocab = vocab,
                                meaningEn = guide.meaningEnglish,
                                meaningUr = guide.meaningUrdu,
                                originEn = guide.originEnglish,
                                originUr = guide.originUrdu,
                                showEnglish = showEnglish,
                                showUrdu = showUrdu,
                                showAerab = showAerab,
                                accent = accent,
                                onSpeakText = onSpeakText
                            )
                            1 -> WordLettersPage(
                                vocab = vocab,
                                showEnglish = showEnglish,
                                showUrdu = showUrdu,
                                accent = accent,
                                onSpeakLetter = onSpeakLetter
                            )
                            else -> WordExamplePage(
                                vocab = vocab,
                                showEnglish = showEnglish,
                                showUrdu = showUrdu,
                                showAerab = showAerab,
                                accent = accent,
                                onSpeakText = onSpeakText
                            )
                        }
                    }

                    // Page indicator dots
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        repeat(3) { dotIdx ->
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 4.dp)
                                    .size(if (pagerState.currentPage == dotIdx) 8.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (pagerState.currentPage == dotIdx) accent
                                        else MaterialTheme.colorScheme.outlineVariant
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WordOriginPage(
    vocab: StoryVocabWord,
    meaningEn: String,
    meaningUr: String,
    originEn: String,
    originUr: String,
    showEnglish: Boolean,
    showUrdu: Boolean,
    showAerab: Boolean,
    accent: Color,
    onSpeakText: (String, String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (showEnglish) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Meaning: $meaningEn",
                    style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Ltr),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { onSpeakText("${vocab.english}. $meaningEn $originEn", "en-US") }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Read word origin in English",
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Text(
                text = "Word Story: $originEn",
                style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (showEnglish && showUrdu) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        }
        if (showUrdu) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    UrduNastaliqText(
                        text = meaningUr.withAerab(showAerab),
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { onSpeakText("$meaningUr $originUr", "ur-PK") }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Read word origin in Urdu",
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            UrduNastaliqText(
                text = originUr.withAerab(showAerab),
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordLettersPage(
    vocab: StoryVocabWord,
    showEnglish: Boolean,
    showUrdu: Boolean,
    accent: Color,
    onSpeakLetter: (String, Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (showEnglish) {
            Text(
                text = "Tap a letter to hear it!",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else if (showUrdu) {
            UrduNastaliqText(
                text = "حرف سننے کے لیے چھوئیں!",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Right,
                lineHeightMultiplier = 1.4f,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (showEnglish) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                vocab.englishLetters.forEach { letter ->
                    Surface(
                        onClick = { onSpeakLetter(letter, false) },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .widthIn(min = 48.dp)
                            .heightIn(min = 48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = accent
                            )
                        }
                    }
                }
            }
        }
        if (showUrdu) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    vocab.urduLetters.forEach { letter ->
                        Surface(
                            onClick = { onSpeakLetter(letter, true) },
                            shape = RoundedCornerShape(12.dp),
                            color = accent.copy(alpha = 0.12f),
                            border = BorderStroke(1.2.dp, accent.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .widthIn(min = 48.dp)
                                .heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                UrduNastaliqText(
                                    text = letter,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WordExamplePage(
    vocab: StoryVocabWord,
    showEnglish: Boolean,
    showUrdu: Boolean,
    showAerab: Boolean,
    accent: Color,
    onSpeakText: (String, String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (showEnglish && vocab.exampleEnglish.isNotBlank()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = vocab.exampleEnglish,
                    style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Ltr),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { onSpeakText(vocab.exampleEnglish, "en-US") }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Read English example",
                        tint = accent
                    )
                }
            }
        }
        if (showUrdu && vocab.exampleUrdu.isNotBlank()) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    UrduNastaliqText(
                        text = vocab.exampleUrdu.withAerab(showAerab),
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { onSpeakText(vocab.exampleTtsUrdu, "ur-PK") }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Read Urdu example",
                            tint = accent
                        )
                    }
                }
            }
        }
        if (showEnglish && showUrdu && vocab.romanHint.isNotBlank()) {
            Text(
                text = "Pronunciation: ${vocab.romanHint}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun CategoryBadge(
    category: StoryCategory,
    isAiGenerated: Boolean = false,
    languageMode: String = "both",
    modifier: Modifier = Modifier
) {
    val badgeBg = if (category == StoryCategory.ISLAMIC) {
        Color(0xE60F766E)
    } else {
        Color(0xE6B45309)
    }
    val urduOnly = languageMode == "ur"
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = badgeBg,
            shadowElevation = 2.dp
        ) {
            if (urduOnly) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(text = category.emoji, fontSize = 11.sp)
                    UrduNastaliqText(
                        text = if (category == StoryCategory.ISLAMIC) "اسلامی" else "سبق آموز",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        lineHeightMultiplier = 1.35f,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            } else {
                Text(
                    text = "${category.emoji} ${if (category == StoryCategory.ISLAMIC) "Islamic" else "General"}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
        if (isAiGenerated) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xE66D28D9),
                shadowElevation = 2.dp
            ) {
                Text(
                    text = if (urduOnly) "✨ آج" else "✨ Today",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }
    }
}
