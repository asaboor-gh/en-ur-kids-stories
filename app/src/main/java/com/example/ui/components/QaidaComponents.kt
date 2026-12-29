package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.SpeechEngineStatus
import com.example.audio.SpeechSpeed
import com.example.audio.SpeechStatusInfo
import com.example.audio.UrduPronunciationHelper
import com.example.data.ApiKeyConfig
import com.example.data.AppUpdateUiState
import com.example.data.PinChangeResult
import com.example.data.PinVerifyResult
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.QaidaGoldStar
import com.example.ui.theme.adaptiveAccent
import com.example.ui.theme.qaidaSuccessAccent
import androidx.compose.foundation.isSystemInDarkTheme

private val URDU_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

fun Int.toUrduDigits(): String = toString().toUrduDigits()

fun String.toUrduDigits(): String = buildString(length) {
    for (ch in this@toUrduDigits) {
        if (ch in '0'..'9') {
            append(URDU_DIGITS[ch - '0'])
        } else {
            append(ch)
        }
    }
}

fun String.withAerab(showAerab: Boolean): String =
    UrduPronunciationHelper.displayWithAerab(this, showAerab)

private val ASCII_LATIN_RUN_REGEX = Regex("[A-Za-z0-9]+(?:[._:/'\\-+][A-Za-z0-9]+)*")

/**
 * Applies [NunitoFontFamily] to embedded English words and ASCII numbers inside Nastaliq strings
 * so Latin text remains crisp rather than using Mehr Nastaliq's built-in Latin glyphs.
 */
internal fun buildMixedUrduAnnotatedText(text: String): AnnotatedString = buildAnnotatedString {
    append(text)
    if (text.any { it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9' }) {
        ASCII_LATIN_RUN_REGEX.findAll(text).forEach { match ->
            addStyle(
                style = SpanStyle(fontFamily = NunitoFontFamily),
                start = match.range.first,
                end = match.range.last + 1
            )
        }
    }
}

@Composable
fun UrduNastaliqText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 24.sp,
    color: Color = MaterialTheme.colorScheme.onSurface,
    fontWeight: FontWeight = FontWeight.Normal,
    textAlign: TextAlign = TextAlign.Center,
    lineHeightMultiplier: Float = 1.65f,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    softWrap: Boolean = true,
    shadow: Shadow? = null
) {
    val effectiveLineHeightMultiplier = lineHeightMultiplier.coerceAtLeast(1.42f)
    val textStyle = TextStyle(
        fontFamily = NastaliqFontFamily,
        fontWeight = fontWeight,
        fontSize = fontSize,
        lineHeight = fontSize * effectiveLineHeightMultiplier,
        localeList = LocaleList("ur-PK"),
        textDirection = TextDirection.Rtl,
        platformStyle = PlatformTextStyle(includeFontPadding = false),
        shadow = shadow
    )
    val hasAsciiAlnum = remember(text) {
        text.any { it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9' }
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        if (hasAsciiAlnum) {
            val annotated = remember(text) { buildMixedUrduAnnotatedText(text) }
            Text(
                text = annotated,
                modifier = modifier,
                color = color,
                textAlign = textAlign,
                maxLines = maxLines,
                minLines = minLines,
                softWrap = softWrap,
                overflow = TextOverflow.Ellipsis,
                style = textStyle
            )
        } else {
            Text(
                text = text,
                modifier = modifier,
                color = color,
                textAlign = textAlign,
                maxLines = maxLines,
                minLines = minLines,
                softWrap = softWrap,
                overflow = TextOverflow.Ellipsis,
                style = textStyle
            )
        }
    }
}

@Composable
fun UrduNumberText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 14.sp,
    color: Color = MaterialTheme.colorScheme.onSurface,
    fontWeight: FontWeight = FontWeight.Bold,
    textAlign: TextAlign = TextAlign.Center,
    lineHeightMultiplier: Float = 1.48f,
    maxLines: Int = 1,
    softWrap: Boolean = false
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        textAlign = textAlign,
        maxLines = maxLines,
        softWrap = softWrap,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(
            fontFamily = NastaliqFontFamily,
            fontWeight = fontWeight,
            fontSize = fontSize,
            lineHeight = fontSize * lineHeightMultiplier,
            localeList = LocaleList("ur-PK"),
            textDirection = TextDirection.Ltr,
            platformStyle = PlatformTextStyle(includeFontPadding = false)
        )
    )
}

@Composable
fun QaidaTopBar(
    urduTitle: String,
    starsCount: Int,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    speechStatus: SpeechStatusInfo = SpeechStatusInfo(),
    apiKeyConfig: ApiKeyConfig = ApiKeyConfig(),
    onSelectSpeechSpeed: (SpeechSpeed) -> Unit = {},
    onSaveAndVerifyKey: (String, (Boolean, String) -> Unit) -> Unit = { _, cb -> cb(false, "") },
    onRemoveKey: () -> Unit = {},
    onToggleGeminiTts: (Boolean) -> Unit = {},
    onToggleAiStoryArt: (Boolean) -> Unit = {},
    onSetParentPin: (String) -> Boolean = { false },
    onVerifyParentPin: (String) -> PinVerifyResult = { PinVerifyResult.Invalid(0) },
    onChangeParentPin: (String, String) -> PinChangeResult = { _, _ -> PinChangeResult.Error("Unavailable") },
    readingStats: ParentReadingStats = ParentReadingStats(),
    onRefreshCacheStats: () -> Unit = {},
    onClearCachedAudio: ((Int) -> Unit) -> Unit = { it(0) },
    showAerab: Boolean = true,
    onToggleAerab: () -> Unit = {},
    languageMode: String = "both",
    onSelectLanguageMode: (String) -> Unit = {},
    onDismissTtsError: () -> Unit = {},
    appUpdateState: AppUpdateUiState = AppUpdateUiState.Idle,
    onCheckForUpdates: () -> Unit = {},
    showStatusDialogExternal: Boolean = false,
    expandApiKeyInitially: Boolean = false,
    onDismissExternalDialog: () -> Unit = {}
) {
    var showStatusDialog by remember { mutableStateOf(false) }
    val dialogVisible = showStatusDialog || showStatusDialogExternal

    val statusIcon = when (speechStatus.status) {
        SpeechEngineStatus.GEMINI_FIREBASE_ACTIVE -> Icons.Filled.Cloud
        SpeechEngineStatus.GEMINI_BYO_ACTIVE -> Icons.Filled.Cloud
        SpeechEngineStatus.DEVICE_URDU_LOCAL -> Icons.Filled.VerifiedUser
        SpeechEngineStatus.DEVICE_PHONETIC_FALLBACK -> Icons.Filled.OfflinePin
        SpeechEngineStatus.INITIALIZING -> Icons.Filled.Sync
    }
    val isDark = isSystemInDarkTheme()
    val statusTint = when (speechStatus.status) {
        SpeechEngineStatus.GEMINI_FIREBASE_ACTIVE -> MaterialTheme.colorScheme.primary
        SpeechEngineStatus.GEMINI_BYO_ACTIVE -> MaterialTheme.colorScheme.primary
        SpeechEngineStatus.DEVICE_URDU_LOCAL -> qaidaSuccessAccent(isDark)
        SpeechEngineStatus.DEVICE_PHONETIC_FALLBACK -> Color(0xFFD97706).adaptiveAccent(isDark)
        SpeechEngineStatus.INITIALIZING -> MaterialTheme.colorScheme.secondary
    }
    val statusHeading = when {
        speechStatus.status == SpeechEngineStatus.GEMINI_BYO_ACTIVE -> "Offline Stories + Parent Gemini Voice"
        speechStatus.hasApiKey && !speechStatus.useGeminiTts -> "Offline Stories + Device Voice"
        speechStatus.status == SpeechEngineStatus.DEVICE_URDU_LOCAL -> "Offline Stories Ready"
        speechStatus.status == SpeechEngineStatus.DEVICE_PHONETIC_FALLBACK -> "Offline Stories Ready"
        else -> "Preparing Offline Voice"
    }

    if (dialogVisible) {
        ParentApiKeyDialog(
            speechStatus = speechStatus,
            apiKeyConfig = apiKeyConfig,
            readingStats = readingStats,
            onRefreshCacheStats = onRefreshCacheStats,
            onClearCachedAudio = onClearCachedAudio,
            onSaveAndVerifyKey = onSaveAndVerifyKey,
            onRemoveKey = onRemoveKey,
            onToggleGeminiTts = onToggleGeminiTts,
            onToggleAiStoryArt = onToggleAiStoryArt,
            onSetParentPin = onSetParentPin,
            onVerifyParentPin = onVerifyParentPin,
            onChangeParentPin = onChangeParentPin,
            appUpdateState = appUpdateState,
            onCheckForUpdates = onCheckForUpdates,
            expandApiKeyInitially = expandApiKeyInitially,
            onDismiss = {
                showStatusDialog = false
                onDismissExternalDialog()
            }
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(modifier = Modifier.fillMaxWidth()) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                ) {
                    val showStarsInTopBar = maxWidth >= 520.dp
                    val isNarrowPhone = maxWidth < 400.dp
                    val displayTitle = urduTitle
                    val aerabBg by animateColorAsState(
                        targetValue = if (showAerab) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        animationSpec = tween(180),
                        label = "aerab_bg"
                    )
                    val aerabBorder by animateColorAsState(
                        targetValue = if (showAerab) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                        },
                        animationSpec = tween(180),
                        label = "aerab_border"
                    )
                    val langShortCode = when (languageMode) {
                        "ur" -> "اُردو"
                        "en" -> "EN"
                        else -> "EN•اُ"
                    }
                    val nextLanguageMode = when (languageMode) {
                        "both" -> "ur"
                        "ur" -> "en"
                        else -> "both"
                    }
                    val langContentDesc = when (languageMode) {
                        "ur" -> "Language: Urdu only. Tap for English only."
                        "en" -> "Language: English only. Tap for English and Urdu."
                        else -> "Language: English and Urdu together. Tap for Urdu only."
                    }
                    val langPillBg by animateColorAsState(
                        targetValue = when (languageMode) {
                            "ur" -> MaterialTheme.colorScheme.tertiaryContainer
                            "en" -> MaterialTheme.colorScheme.secondaryContainer
                            else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f)
                        },
                        animationSpec = tween(180),
                        label = "lang_pill_bg"
                    )
                    val langPillFg = when (languageMode) {
                        "ur" -> MaterialTheme.colorScheme.onTertiaryContainer
                        "en" -> MaterialTheme.colorScheme.onSecondaryContainer
                        else -> MaterialTheme.colorScheme.primary
                    }
                    val speedEmoji = when (speechStatus.speed) {
                        SpeechSpeed.SLOW -> "🐢"
                        SpeechSpeed.NORMAL -> "🙂"
                        SpeechSpeed.FAST -> "🐇"
                    }
                    val speedTint = when (speechStatus.speed) {
                        SpeechSpeed.SLOW -> Color(0xFFD97706).adaptiveAccent(isDark)
                        SpeechSpeed.NORMAL -> MaterialTheme.colorScheme.primary
                        SpeechSpeed.FAST -> qaidaSuccessAccent(isDark)
                    }
                    val speedContentDesc = "Reading speed: ${speechStatus.speed.labelEnglish}. Tap to change."

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 2.dp, top = if (compact) 2.dp else 4.dp, bottom = if (compact) 2.dp else 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = displayTitle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = NunitoFontFamily,
                                textDirection = TextDirection.Ltr
                            ),
                            fontSize = if (compact || isNarrowPhone) 15.sp else 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 4.dp)
                                .testTag("topbar_title")
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Aerab toggle pill (only shown when Urdu is visible)
                            AnimatedVisibility(
                                visible = languageMode != "en",
                                enter = expandHorizontally(tween(180)) + fadeIn(tween(160)),
                                exit = shrinkHorizontally(tween(160)) + fadeOut(tween(120))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .semantics {
                                            role = Role.Button
                                            contentDescription = if (showAerab) {
                                                "Urdu aerab marks on. Tap to hide."
                                            } else {
                                                "Urdu aerab marks off. Tap to show."
                                            }
                                        }
                                        .clickable(onClick = onToggleAerab)
                                        .testTag("aerab_toggle_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = aerabBg,
                                        border = BorderStroke(1.dp, aerabBorder)
                                    ) {
                                        UrduNastaliqText(
                                            text = "اِعراب",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (showAerab) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            maxLines = 1,
                                            softWrap = false,
                                            lineHeightMultiplier = 1.28f,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }

                            // Language cycle button (Both -> Urdu -> English -> Both)
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .semantics {
                                        role = Role.Button
                                        contentDescription = langContentDesc
                                    }
                                    .clickable { onSelectLanguageMode(nextLanguageMode) }
                                    .testTag("topbar_lang_toggle_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = langPillBg,
                                    border = BorderStroke(1.dp, langPillFg.copy(alpha = 0.35f))
                                ) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                        AnimatedContent(
                                            targetState = languageMode to langShortCode,
                                            contentAlignment = Alignment.Center,
                                            transitionSpec = {
                                                (scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(tween(120)))
                                                    .togetherWith(scaleOut(tween(100)) + fadeOut(tween(90)))
                                            },
                                            label = "topbar_lang_morph",
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                        ) { (mode, label) ->
                                            if (mode == "ur") {
                                                UrduNastaliqText(
                                                    text = label,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = langPillFg,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    lineHeightMultiplier = 1.28f
                                                )
                                            } else {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = langPillFg,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Speed cycle icon button (Slow -> Normal -> Fast -> Slow)
                            IconButton(
                                onClick = {
                                    val entries = SpeechSpeed.entries
                                    val next = entries[(entries.indexOf(speechStatus.speed) + 1) % entries.size]
                                    onSelectSpeechSpeed(next)
                                },
                                modifier = Modifier
                                    .semantics {
                                        contentDescription = speedContentDesc
                                    }
                                    .testTag("topbar_speed_toggle_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(speedTint.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AnimatedContent(
                                        targetState = speedEmoji,
                                        transitionSpec = {
                                            (scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(tween(120)))
                                                .togetherWith(scaleOut(tween(90)) + fadeOut(tween(90)))
                                        },
                                        label = "topbar_speed_morph"
                                    ) { emoji ->
                                        Text(
                                            text = emoji,
                                            fontSize = 16.sp
                                        )
                                    }
                                }
                            }

                            // Parent Controls / Voice Status button
                            IconButton(
                                onClick = { showStatusDialog = true },
                                modifier = Modifier.testTag("speech_status_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(statusTint.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = statusIcon,
                                        contentDescription = "$statusHeading — Parent Controls",
                                        tint = statusTint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            // Sound toggle button
                            IconButton(
                                onClick = onToggleSound,
                                modifier = Modifier.testTag("sound_toggle_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    QaidaAnimatedSpeakerIcon(
                                        isLoading = soundEnabled && speechStatus.isSynthesizing,
                                        isSpeaking = soundEnabled && speechStatus.isSpeaking && !speechStatus.isSynthesizing,
                                        tint = MaterialTheme.colorScheme.primary,
                                        ringColor = MaterialTheme.colorScheme.primary,
                                        iconSize = 18.dp,
                                        ringSize = 33.dp,
                                        imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                        contentDescription = stringResource(if (soundEnabled) R.string.sound_on else R.string.sound_off)
                                    )
                                }
                            }

                            if (showStarsInTopBar) {
                                Spacer(modifier = Modifier.width(2.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = QaidaGoldStar.copy(alpha = 0.16f).compositeOver(MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, QaidaGoldStar.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Star,
                                            contentDescription = "ستارے",
                                            tint = QaidaGoldStar,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        UrduNumberText(
                                            text = starsCount.toUrduDigits(),
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                )
                if (soundEnabled && speechStatus.isSynthesizing) {
                    LinearProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .testTag("topbar_speech_loading_bar")
                    )
                }
                val ttsError = speechStatus.lastErrorUrdu
                if (speechStatus.useGeminiTts && !ttsError.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("topbar_gemini_tts_error_strip")
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                            UrduNastaliqText(
                                text = ttsError,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                textAlign = TextAlign.Right,
                                maxLines = 2,
                                lineHeightMultiplier = 1.3f,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        onToggleGeminiTts(false)
                                    }
                                    .testTag("topbar_switch_local_tts_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    UrduNastaliqText(
                                        text = "مقامی آواز",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        softWrap = false,
                                        lineHeightMultiplier = 1.25f,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = onDismissTtsError,
                                modifier = Modifier.testTag("topbar_dismiss_tts_error_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "بند کریں",
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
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
}

@Composable
fun BouncyQaidaCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "card_bounce"
    )
    // Always composite onto opaque surface so shadowElevation never bleeds dark gray through pastel cards
    val opaqueContainer = if (containerColor.alpha < 1f) {
        containerColor.compositeOver(MaterialTheme.colorScheme.surface)
    } else {
        containerColor
    }

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            ),
        shape = RoundedCornerShape(22.dp),
        color = opaqueContainer,
        border = BorderStroke(1.5.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 2.dp
    ) {
        Column(content = content)
    }
}

val LocalSpeechStatus = compositionLocalOf { SpeechStatusInfo() }

/**
 * Reusable speaker icon with a cheerful animated halo while waiting for Gemini TTS
 * and a calm pulsing ring while audio is actively playing. Allocates zero infinite
 * animations when idle.
 */
@Composable
fun QaidaAnimatedSpeakerIcon(
    isLoading: Boolean,
    isSpeaking: Boolean = false,
    tint: Color = MaterialTheme.colorScheme.primary,
    ringColor: Color = tint,
    iconSize: Dp = 18.dp,
    ringSize: Dp = iconSize + 14.dp,
    imageVector: ImageVector = Icons.AutoMirrored.Filled.VolumeUp,
    contentDescription: String? = "سنیں",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(if (isLoading || isSpeaking) ringSize else iconSize),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            val transition = rememberInfiniteTransition(label = "speaker_loading")
            val spin by transition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 900, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "speaker_spin"
            )
            val pulse by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 820, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "speaker_pulse"
            )
            Canvas(modifier = Modifier.size(ringSize)) {
                val strokePx = 2.4.dp.toPx()
                val inset = strokePx / 2f + 1.dp.toPx()
                val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                val topLeft = Offset(inset, inset)
                val center = Offset(size.width / 2f, size.height / 2f)

                // Soft breathing halo behind the spinner
                drawCircle(
                    color = ringColor.copy(alpha = 0.08f + 0.14f * pulse),
                    radius = (size.minDimension / 2f) * (0.76f + 0.22f * pulse),
                    center = center
                )
                // Faint circular track
                drawArc(
                    color = ringColor.copy(alpha = 0.24f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
                // Main spinning arc
                drawArc(
                    color = ringColor.copy(alpha = 0.95f),
                    startAngle = spin,
                    sweepAngle = 115f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
                // Trailing accent arc for playful motion
                drawArc(
                    color = ringColor.copy(alpha = 0.55f),
                    startAngle = spin + 185f,
                    sweepAngle = 42f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
            Icon(
                imageVector = imageVector,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier
                    .size(iconSize)
                    .graphicsLayer {
                        val s = 0.92f + 0.12f * pulse
                        scaleX = s
                        scaleY = s
                    }
            )
        } else if (isSpeaking) {
            val transition = rememberInfiniteTransition(label = "speaker_playing")
            val wave by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "speaker_wave"
            )
            Canvas(modifier = Modifier.size(ringSize)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxR = size.minDimension / 2f
                drawCircle(
                    color = ringColor.copy(alpha = 0.12f + 0.18f * wave),
                    radius = maxR * (0.72f + 0.24f * wave),
                    center = center
                )
                drawCircle(
                    color = ringColor.copy(alpha = 0.25f + 0.35f * wave),
                    radius = maxR * (0.80f + 0.15f * wave),
                    center = center,
                    style = Stroke(width = 1.6.dp.toPx())
                )
            }
            Icon(
                imageVector = imageVector,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier
                    .size(iconSize)
                    .graphicsLayer {
                        val s = 1f + 0.08f * wave
                        scaleX = s
                        scaleY = s
                    }
            )
        } else {
            Icon(
                imageVector = imageVector,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

