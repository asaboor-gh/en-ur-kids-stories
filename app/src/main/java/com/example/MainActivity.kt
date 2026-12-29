package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BilingualStoriesData
import com.example.ui.StoriesViewModel
import com.example.ui.components.LocalSpeechStatus
import com.example.ui.components.ParentReadingStats
import com.example.ui.components.QaidaTopBar
import com.example.ui.screens.BilingualStoriesScreen
import com.example.ui.theme.UrduQaidaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UrduQaidaTheme {
                BilingualStoriesApp()
            }
        }
    }
}

@Composable
fun BilingualStoriesApp(
    viewModel: StoriesViewModel = viewModel()
) {
    var showParentDialog by remember { mutableStateOf(false) }
    var expandParentApiKey by remember { mutableStateOf(false) }

    val speechStatus by viewModel.speechStatus.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val apiKeyConfig by viewModel.apiKeyConfig.collectAsStateWithLifecycle()
    val generatedStories by viewModel.generatedStories.collectAsStateWithLifecycle()
    val isGeneratingStory by viewModel.isGeneratingStory.collectAsStateWithLifecycle()
    val storyGenNotice by viewModel.storyGenNotice.collectAsStateWithLifecycle()
    val storyGenNeedsKey by viewModel.storyGenNeedsKey.collectAsStateWithLifecycle()
    val activeStoryId by viewModel.activeStoryId.collectAsStateWithLifecycle()
    val activeStoryLineIndex by viewModel.activeStoryLineIndex.collectAsStateWithLifecycle()
    val isStoryPlaying by viewModel.isStoryPlaying.collectAsStateWithLifecycle()
    val isStoryPaused by viewModel.isStoryPaused.collectAsStateWithLifecycle()
    val activeVocabSpeakingId by viewModel.activeVocabSpeakingId.collectAsStateWithLifecycle()
    val storyQuestionAnswers by viewModel.storyQuestionAnswers.collectAsStateWithLifecycle()
    val cachedAudioBytes by viewModel.cachedAudioBytes.collectAsStateWithLifecycle()
    val generatedStoryArt by viewModel.generatedStoryArt.collectAsStateWithLifecycle()
    val generatingArtSlots by viewModel.generatingArtSlots.collectAsStateWithLifecycle()
    val artGenNotice by viewModel.artGenNotice.collectAsStateWithLifecycle()
    val languageMode by viewModel.languageMode.collectAsStateWithLifecycle()
    val appUpdateState by viewModel.appUpdateState.collectAsStateWithLifecycle()

    val totalStoriesCount = BilingualStoriesData.allStories.size + generatedStories.size
    val readingStats = remember(progress, totalStoriesCount, cachedAudioBytes) {
        ParentReadingStats(
            storiesRead = progress.readStories.size,
            totalStories = totalStoriesCount,
            starsEarned = progress.totalStars,
            savedWords = progress.taggedVocabIds.size,
            offlineStoriesCount = BilingualStoriesData.allStories.size,
            cachedAudioBytes = cachedAudioBytes
        )
    }

    CompositionLocalProvider(LocalSpeechStatus provides speechStatus) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isCompactHeight = maxHeight < 500.dp

            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    QaidaTopBar(
                        urduTitle = "Kids Stories",
                        starsCount = progress.totalStars,
                        soundEnabled = progress.soundEnabled,
                        onToggleSound = viewModel::toggleSound,
                        compact = isCompactHeight,
                        speechStatus = speechStatus,
                        apiKeyConfig = apiKeyConfig,
                        onSelectSpeechSpeed = viewModel::setSpeechSpeed,
                        onSaveAndVerifyKey = viewModel::saveAndVerifyApiKey,
                        onRemoveKey = viewModel::removeApiKey,
                        onToggleGeminiTts = viewModel::setUseGeminiTts,
                        onToggleAiStoryArt = viewModel::setUseAiStoryArt,
                        onSetParentPin = viewModel::setParentPin,
                        onVerifyParentPin = viewModel::verifyParentPin,
                        onChangeParentPin = viewModel::changeParentPin,
                        readingStats = readingStats,
                        onRefreshCacheStats = viewModel::refreshCachedAudioBytes,
                        onClearCachedAudio = viewModel::clearCachedAudio,
                        showAerab = progress.showAerab,
                        onToggleAerab = viewModel::toggleAerab,
                        languageMode = languageMode,
                        onSelectLanguageMode = viewModel::setLanguageMode,
                        onDismissTtsError = viewModel::clearTtsError,
                        appUpdateState = appUpdateState,
                        onCheckForUpdates = viewModel::checkForAppUpdate,
                        showStatusDialogExternal = showParentDialog,
                        expandApiKeyInitially = expandParentApiKey,
                        onDismissExternalDialog = {
                            showParentDialog = false
                            expandParentApiKey = false
                        }
                    )
                }
            ) { innerPadding ->
                BilingualStoriesScreen(
                    generatedStories = generatedStories,
                    isGeneratingStory = isGeneratingStory,
                    storyGenNotice = storyGenNotice,
                    storyGenNeedsKey = storyGenNeedsKey,
                    hasParentKey = apiKeyConfig.hasKey,
                    onOpenParentApiKey = {
                        expandParentApiKey = true
                        showParentDialog = true
                    },
                    onGenerateTodaysStory = viewModel::generateTodaysStory,
                    onDismissStoryGenNotice = viewModel::clearStoryGenNotice,
                    readStoryIds = progress.readStories,
                    starsCount = progress.totalStars,
                    taggedVocabIds = progress.taggedVocabIds,
                    onToggleTaggedVocab = viewModel::toggleTaggedVocab,
                    storyQuestionAnswers = storyQuestionAnswers,
                    onAnswerStoryQuestion = viewModel::answerStoryQuestion,
                    onMarkStoryRead = viewModel::markStoryRead,
                    showAerab = progress.showAerab,
                    languageMode = languageMode,
                    activeStoryId = activeStoryId,
                    activeStoryLineIndex = activeStoryLineIndex,
                    isStoryPlaying = isStoryPlaying,
                    isStoryPaused = isStoryPaused,
                    onPlayStoryBilingual = viewModel::speakStoryBilingual,
                    onPauseStory = viewModel::pauseStoryPlayback,
                    onStopStory = viewModel::stopStoryPlayback,
                    onSpeakText = { text, lang, allowOnline ->
                        viewModel.speakBilingualText(text, lang, allowOnlineAudio = allowOnline)
                    },
                    onSpeakBilingualPair = { enText, urText, mode, allowOnline ->
                        viewModel.speakBilingualPair(enText, urText, mode, allowOnlineAudio = allowOnline)
                    },
                    onSpeakVocabPair = { vocab, mode, allowOnline ->
                        viewModel.speakVocabWordPair(vocab, mode, allowOnlineAudio = allowOnline)
                    },
                    onSpeakAllVocab = { list, mode, allowOnline ->
                        viewModel.speakAllStoryVocab(list, mode, allowOnlineAudio = allowOnline)
                    },
                    onSpeakLetter = viewModel::speakLetterFromVocab,
                    activeVocabSpeakingId = activeVocabSpeakingId,
                    generatedStoryArt = generatedStoryArt,
                    generatingArtSlots = generatingArtSlots,
                    artGenNotice = artGenNotice,
                    onShuffleSceneArt = viewModel::shuffleStorySceneArt,
                    onDismissArtNotice = viewModel::clearArtGenNotice,
                    savedWordsOnly = false,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .navigationBarsPadding()
                        .imePadding()
                )
            }
        }
    }
}
