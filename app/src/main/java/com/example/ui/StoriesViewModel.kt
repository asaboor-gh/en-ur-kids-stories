package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.BilingualSpeechSegment
import com.example.audio.DailyGenResult
import com.example.audio.GeminiByoClient
import com.example.audio.GeminiErrorReason
import com.example.audio.GeminiKeyCheckResult
import com.example.audio.QaidaSoundEngine
import com.example.audio.SpeechSpeed
import com.example.audio.SpeechStatusInfo
import com.example.audio.StoryArtResult
import com.example.audio.StoryIllustrationGenerator
import com.example.audio.UnifiedSpeechPlayer
import com.example.audio.UrduPronunciationHelper
import com.example.data.ApiKeyConfig
import com.example.data.AppUpdateUiState
import com.example.data.BilingualStoriesData
import com.example.data.GitHubUpdateChecker
import com.example.data.PinChangeResult
import com.example.data.PinVerifyResult
import com.example.data.ProgressStore
import com.example.data.QaidaProgress
import com.example.data.SecureApiKeyStore
import com.example.data.StoryCategory
import com.example.data.StoryLesson
import com.example.data.StoryVocabWord
import com.example.ui.screens.storySceneSlot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Clean, stories-focused ViewModel managing bilingual English & Urdu stories,
 * saved vocabulary words, instant offline-first audio playback, Today's Story
 * generation using the parent's own Gemini API key, and parent settings.
 */
class StoriesViewModel(application: Application) : AndroidViewModel(application) {

    private val progressStore = ProgressStore(application)
    private val apiKeyStore = SecureApiKeyStore(application)
    private val geminiClient = GeminiByoClient()
    private val illustrationGenerator = StoryIllustrationGenerator(application)
    private val speechPlayer = UnifiedSpeechPlayer(application, geminiClient)
    private val soundEngine = QaidaSoundEngine(application, speechPlayer)

    val speechStatus: StateFlow<SpeechStatusInfo> = soundEngine.speechStatus
    val apiKeyConfig: StateFlow<ApiKeyConfig> = apiKeyStore.config

    val progress: StateFlow<QaidaProgress> = progressStore.progressFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = QaidaProgress()
        )

    private val _generatedStories = MutableStateFlow<List<StoryLesson>>(emptyList())
    val generatedStories: StateFlow<List<StoryLesson>> = _generatedStories.asStateFlow()

    private val _isGeneratingStory = MutableStateFlow(false)
    val isGeneratingStory: StateFlow<Boolean> = _isGeneratingStory.asStateFlow()

    private val _storyGenNotice = MutableStateFlow<String?>(null)
    val storyGenNotice: StateFlow<String?> = _storyGenNotice.asStateFlow()

    private val _storyGenNeedsKey = MutableStateFlow(false)
    val storyGenNeedsKey: StateFlow<Boolean> = _storyGenNeedsKey.asStateFlow()
    private var storyAlertDismissJob: Job? = null

    private val _activeStoryId = MutableStateFlow<String?>(null)
    val activeStoryId: StateFlow<String?> = _activeStoryId.asStateFlow()

    private val _activeStoryLineIndex = MutableStateFlow<Int?>(null)
    val activeStoryLineIndex: StateFlow<Int?> = _activeStoryLineIndex.asStateFlow()

    private val _isStoryPlaying = MutableStateFlow(false)
    val isStoryPlaying: StateFlow<Boolean> = _isStoryPlaying.asStateFlow()

    private val _isStoryPaused = MutableStateFlow(false)
    val isStoryPaused: StateFlow<Boolean> = _isStoryPaused.asStateFlow()

    private var activeStorySegments: List<BilingualSpeechSegment> = emptyList()
    private var activeStorySegmentIndex: Int = 0
    private var activeStoryAllowOnline: Boolean = false
    private var activeStoryLanguageMode: String = "both"

    private val _activeVocabSpeakingId = MutableStateFlow<String?>(null)
    val activeVocabSpeakingId: StateFlow<String?> = _activeVocabSpeakingId.asStateFlow()

    private val _storyQuestionAnswers = MutableStateFlow<Map<String, Int>>(emptyMap())
    val storyQuestionAnswers: StateFlow<Map<String, Int>> = _storyQuestionAnswers.asStateFlow()
    private val rewardedStoryQuestions = mutableSetOf<String>()

    private val _cachedAudioBytes = MutableStateFlow(0L)
    val cachedAudioBytes: StateFlow<Long> = _cachedAudioBytes.asStateFlow()

    private val _generatedStoryArt = MutableStateFlow<Map<String, Map<Int, String>>>(emptyMap())
    val generatedStoryArt: StateFlow<Map<String, Map<Int, String>>> = _generatedStoryArt.asStateFlow()

    private val _generatingArtSlots = MutableStateFlow<Set<String>>(emptySet())
    val generatingArtSlots: StateFlow<Set<String>> = _generatingArtSlots.asStateFlow()

    private val _artGenNotice = MutableStateFlow<String?>(null)
    val artGenNotice: StateFlow<String?> = _artGenNotice.asStateFlow()

    private val artVariationSeeds = mutableMapOf<String, Int>()
    private var artNoticeDismissJob: Job? = null

    private val _languageMode = MutableStateFlow("both")
    val languageMode: StateFlow<String> = _languageMode.asStateFlow()

    private val _appUpdateState = MutableStateFlow<AppUpdateUiState>(AppUpdateUiState.Idle)
    val appUpdateState: StateFlow<AppUpdateUiState> = _appUpdateState.asStateFlow()

    init {
        val keyProvider: () -> String? = { apiKeyStore.getApiKey() }
        val useTtsProvider: () -> Boolean = { apiKeyStore.config.value.useGeminiTts }
        speechPlayer.configureByoGemini(keyProvider, useTtsProvider)
        soundEngine.configureByoGemini(keyProvider, useTtsProvider)
        viewModelScope.launch {
            progress.collect { p ->
                soundEngine.setSoundEnabled(p.soundEnabled)
            }
        }
        refreshCachedAudioBytes()
    }

    private fun clearStoryPlaybackState() {
        _activeStoryId.value = null
        _activeStoryLineIndex.value = null
        _isStoryPlaying.value = false
        _isStoryPaused.value = false
        activeStorySegments = emptyList()
        activeStorySegmentIndex = 0
        activeStoryAllowOnline = false
    }

    fun pauseStoryPlayback() {
        if (!_isStoryPlaying.value || _activeStoryId.value == null) return
        soundEngine.stopAllSpeech(notifyInterrupted = false)
        _isStoryPlaying.value = false
        _isStoryPaused.value = true
    }

    fun stopStoryPlayback() {
        soundEngine.stopAllSpeech(notifyInterrupted = true)
        _activeVocabSpeakingId.value = null
        clearStoryPlaybackState()
    }

    fun clearStoryGenNotice() {
        storyAlertDismissJob?.cancel()
        storyAlertDismissJob = null
        _storyGenNotice.value = null
        _storyGenNeedsKey.value = false
    }

    fun toggleSound() {
        val next = !progress.value.soundEnabled
        if (!next) clearStoryPlaybackState()
        soundEngine.setSoundEnabled(next)
        viewModelScope.launch { progressStore.setSoundEnabled(next) }
        if (next) soundEngine.playMarimbaNote(4)
    }

    fun toggleAerab() {
        val next = !progress.value.showAerab
        viewModelScope.launch { progressStore.setShowAerab(next) }
        soundEngine.playMarimbaNote(if (next) 5 else 2)
    }

    fun setSpeechSpeed(speed: SpeechSpeed) {
        soundEngine.setSpeechSpeed(speed)
    }

    fun setLanguageMode(mode: String) {
        val normalized = when (mode) {
            "en", "ur", "both" -> mode
            else -> "both"
        }
        if (normalized != _languageMode.value && (_isStoryPlaying.value || _isStoryPaused.value)) {
            stopStoryPlayback()
        }
        _languageMode.value = normalized
    }

    fun generateTodaysStory(
        category: StoryCategory,
        topicHint: String = "",
        onCreated: (StoryLesson) -> Unit = {}
    ) {
        if (_isGeneratingStory.value) return
        val parentKey = apiKeyStore.getApiKey()?.trim().orEmpty()
        if (parentKey.isBlank()) {
            storyAlertDismissJob?.cancel()
            _storyGenNeedsKey.value = true
            _storyGenNotice.value = "Add your own Gemini API key in Parent Controls to create new stories."
            storyAlertDismissJob = viewModelScope.launch {
                delay(5_000L)
                _storyGenNeedsKey.value = false
                _storyGenNotice.value = null
            }
            return
        }
        storyAlertDismissJob?.cancel()
        _storyGenNeedsKey.value = false
        _isGeneratingStory.value = true
        _storyGenNotice.value = null
        viewModelScope.launch {
            val avoidTitles = (BilingualStoriesData.allStories + _generatedStories.value).map { it.englishTitle }
            when (val outcome = geminiClient.generateBilingualStory(parentKey, category, topicHint, avoidTitles)) {
                is DailyGenResult.Success -> {
                    val story = outcome.value
                    _generatedStories.update { current -> listOf(story) + current }
                    _isGeneratingStory.value = false
                    _storyGenNotice.value = null
                    _storyGenNeedsKey.value = false
                    onCreated(story)
                    if (apiKeyStore.config.value.useAiStoryArt) {
                        generateFullStoryIllustrationSet(story)
                    }
                }
                is DailyGenResult.Error -> {
                    _isGeneratingStory.value = false
                    _storyGenNotice.value = outcome.messageUrdu
                }
            }
        }
    }

    private fun generateFullStoryIllustrationSet(story: StoryLesson) {
        val parentKey = apiKeyStore.getApiKey()?.trim().orEmpty()
        if (parentKey.isBlank() || !story.isAiGenerated) return
        viewModelScope.launch {
            for (slot in 0..3) {
                if (!apiKeyStore.config.value.useAiStoryArt) break
                val outcome = paintStorySceneSlot(
                    story = story,
                    slot = slot,
                    incrementSeed = false,
                    silentErrors = true
                )
                if (outcome is StoryArtResult.InvalidKey ||
                    outcome is StoryArtResult.QuotaExhausted ||
                    outcome is StoryArtResult.NetworkError
                ) {
                    break
                }
            }
        }
    }

    fun shuffleStorySceneArt(story: StoryLesson, pageIndex: Int, isMoralPage: Boolean) {
        if (!story.isAiGenerated) return
        val parentKey = apiKeyStore.getApiKey()?.trim().orEmpty()
        if (parentKey.isBlank()) {
            showArtNotice("Add your Gemini API key in Parent Controls to paint custom drawings.")
            return
        }
        val slot = storySceneSlot(story, pageIndex, isMoralPage)
        val slotKey = "${story.id}:$slot"
        if (slotKey in _generatingArtSlots.value) return
        viewModelScope.launch {
            val alreadyHasArt = _generatedStoryArt.value[story.id]?.containsKey(slot) == true
            paintStorySceneSlot(
                story = story,
                slot = slot,
                incrementSeed = alreadyHasArt,
                silentErrors = false
            )
        }
    }

    private suspend fun paintStorySceneSlot(
        story: StoryLesson,
        slot: Int,
        incrementSeed: Boolean,
        silentErrors: Boolean = false
    ): StoryArtResult {
        val parentKey = apiKeyStore.getApiKey()?.trim().orEmpty()
        if (parentKey.isBlank()) return StoryArtResult.Unavailable("No Gemini API key saved.")

        val slotKey = "${story.id}:$slot"
        if (slotKey in _generatingArtSlots.value) return StoryArtResult.Unavailable("Already painting.")
        val seed = synchronized(artVariationSeeds) {
            val current = artVariationSeeds[slotKey] ?: 0
            val next = if (incrementSeed) current + 1 else current
            artVariationSeeds[slotKey] = next
            next
        }

        _generatingArtSlots.update { it + slotKey }
        return try {
            val result = illustrationGenerator.generateSceneIllustration(
                apiKey = parentKey,
                story = story,
                sceneSlot = slot,
                variationSeed = seed
            )
            when (result) {
                is StoryArtResult.Success -> {
                    _generatedStoryArt.update { current ->
                        val storyMap = current[story.id].orEmpty() + (slot to result.filePath)
                        current + (story.id to storyMap)
                    }
                    _artGenNotice.value = null
                    refreshCachedAudioBytes()
                }
                StoryArtResult.InvalidKey -> if (!silentErrors) {
                    showArtNotice("Your Gemini API key was rejected for image generation.")
                }
                StoryArtResult.QuotaExhausted -> if (!silentErrors) {
                    showArtNotice("Image generation quota is full on your key — showing scenic watercolors.")
                }
                StoryArtResult.NetworkError -> if (!silentErrors) {
                    showArtNotice("No internet connection — showing offline scenic watercolors.")
                }
                is StoryArtResult.Unavailable -> if (!silentErrors) {
                    showArtNotice(result.message)
                }
            }
            result
        } finally {
            _generatingArtSlots.update { it - slotKey }
        }
    }

    private fun showArtNotice(message: String) {
        artNoticeDismissJob?.cancel()
        _artGenNotice.value = message
        artNoticeDismissJob = viewModelScope.launch {
            delay(5_000L)
            _artGenNotice.value = null
        }
    }

    fun clearArtGenNotice() {
        artNoticeDismissJob?.cancel()
        artNoticeDismissJob = null
        _artGenNotice.value = null
    }

    fun refreshCachedAudioBytes() {
        viewModelScope.launch {
            val bytes = withContext(Dispatchers.IO) {
                speechPlayer.diskCacheBytes() + illustrationGenerator.cacheBytes()
            }
            _cachedAudioBytes.value = bytes
        }
    }

    fun clearCachedAudio(onDone: (Int) -> Unit = {}) {
        clearStoryPlaybackState()
        viewModelScope.launch {
            val deleted = withContext(Dispatchers.IO) {
                speechPlayer.clearAudioCache() + illustrationGenerator.clearAll()
            }
            _generatedStoryArt.value = emptyMap()
            _cachedAudioBytes.value = withContext(Dispatchers.IO) {
                speechPlayer.diskCacheBytes() + illustrationGenerator.cacheBytes()
            }
            onDone(deleted)
        }
    }

    fun toggleTaggedVocab(vocabKey: String) {
        viewModelScope.launch {
            progressStore.toggleTaggedVocab(vocabKey)
        }
    }

    fun speakBilingualText(
        text: String,
        languageCode: String,
        noteIndex: Int = 2,
        allowOnlineAudio: Boolean = false
    ) {
        clearStoryPlaybackState()
        _activeVocabSpeakingId.value = null
        soundEngine.speakLanguage(
            text = text,
            languageCode = languageCode,
            phoneticFallback = if (languageCode.startsWith("ur", true)) {
                UrduPronunciationHelper.romanFallbackForWord(text)
            } else {
                text
            },
            noteIndex = noteIndex,
            playChime = false,
            allowOnlineAudio = allowOnlineAudio
        )
    }

    fun speakBilingualPair(
        englishText: String,
        urduText: String,
        languageMode: String = "both",
        allowOnlineAudio: Boolean = false
    ) {
        clearStoryPlaybackState()
        _activeVocabSpeakingId.value = null
        val segments = buildList {
            if ((languageMode == "both" || languageMode == "en") && englishText.isNotBlank()) {
                add(BilingualSpeechSegment(englishText.trim(), "en-US", englishText.trim()))
            }
            if ((languageMode == "both" || languageMode == "ur") && urduText.isNotBlank()) {
                val cleanUr = urduText.trim()
                add(
                    BilingualSpeechSegment(
                        text = cleanUr,
                        languageCode = "ur-PK",
                        phoneticFallback = UrduPronunciationHelper.romanFallbackForWord(cleanUr)
                    )
                )
            }
        }
        if (segments.isEmpty()) return
        soundEngine.speakBilingualStorySequence(
            segments = segments,
            allowOnlineAudio = allowOnlineAudio,
            onSegmentStarted = {},
            onFinished = {}
        )
    }

    fun speakVocabWordPair(
        vocab: StoryVocabWord,
        languageMode: String = "both",
        allowOnlineAudio: Boolean = false
    ) {
        clearStoryPlaybackState()
        _activeVocabSpeakingId.value = vocab.id
        val segments = buildList {
            if (languageMode == "both" || languageMode == "en") {
                add(BilingualSpeechSegment(vocab.english, "en-US", vocab.english))
            }
            if (languageMode == "both" || languageMode == "ur") {
                add(BilingualSpeechSegment(vocab.ttsUrdu, "ur-PK", vocab.romanHint))
            }
        }
        soundEngine.speakBilingualStorySequence(
            segments = segments,
            allowOnlineAudio = allowOnlineAudio,
            onSegmentStarted = { _activeVocabSpeakingId.value = vocab.id },
            onFinished = {
                if (_activeVocabSpeakingId.value == vocab.id) {
                    _activeVocabSpeakingId.value = null
                }
            }
        )
    }

    fun speakAllStoryVocab(
        vocabList: List<StoryVocabWord>,
        languageMode: String = "both",
        allowOnlineAudio: Boolean = false
    ) {
        if (vocabList.isEmpty()) return
        clearStoryPlaybackState()
        val segments = buildList {
            vocabList.forEachIndexed { idx, vocab ->
                if (languageMode == "both" || languageMode == "en") {
                    add(BilingualSpeechSegment(vocab.english, "en-US", vocab.english, storyLineIndex = idx))
                }
                if (languageMode == "both" || languageMode == "ur") {
                    add(BilingualSpeechSegment(vocab.ttsUrdu, "ur-PK", vocab.romanHint, storyLineIndex = idx))
                }
            }
        }
        soundEngine.speakBilingualStorySequence(
            segments = segments,
            allowOnlineAudio = allowOnlineAudio,
            onSegmentStarted = { seg ->
                _activeVocabSpeakingId.value = vocabList.getOrNull(seg.storyLineIndex)?.id
            },
            onFinished = { _activeVocabSpeakingId.value = null }
        )
    }

    fun speakStoryBilingual(story: StoryLesson, languageMode: String = "both") {
        if (_isStoryPlaying.value && _activeStoryId.value == story.id) {
            pauseStoryPlayback()
            return
        }
        if (_isStoryPaused.value &&
            _activeStoryId.value == story.id &&
            activeStoryLanguageMode == languageMode &&
            activeStorySegments.isNotEmpty()
        ) {
            val resumeFrom = activeStorySegmentIndex.coerceIn(0, activeStorySegments.lastIndex)
            startStorySegmentsFrom(
                storyId = story.id,
                segments = activeStorySegments,
                startIndex = resumeFrom,
                allowOnline = activeStoryAllowOnline
            )
            return
        }
        _activeVocabSpeakingId.value = null
        val rawSegments = buildList {
            if (languageMode == "both" || languageMode == "en") {
                add(BilingualSpeechSegment(story.englishTitle, "en-US", story.englishTitle, storyLineIndex = -1))
            }
            if (languageMode == "both" || languageMode == "ur") {
                add(BilingualSpeechSegment(story.titleUrdu, "ur-PK", story.englishTitle, storyLineIndex = -1))
            }
            story.lines.forEachIndexed { idx, line ->
                if (languageMode == "both" || languageMode == "en") {
                    if (line.english.isNotBlank()) {
                        add(BilingualSpeechSegment(line.english, "en-US", line.english, storyLineIndex = idx))
                    }
                }
                if (languageMode == "both" || languageMode == "ur") {
                    add(BilingualSpeechSegment(line.ttsUrdu, "ur-PK", line.romanForTts, storyLineIndex = idx))
                }
            }
            if (languageMode == "both" || languageMode == "en") {
                if (story.englishMoral.isNotBlank()) {
                    add(BilingualSpeechSegment(story.englishMoral, "en-US", story.englishMoral, storyLineIndex = story.lines.size))
                }
            }
            if (languageMode == "both" || languageMode == "ur") {
                add(BilingualSpeechSegment(story.moralTtsUrdu, "ur-PK", story.moralRomanForTts, storyLineIndex = story.lines.size))
            }
        }
        val indexedSegments = rawSegments.mapIndexed { idx, seg -> seg.copy(sequenceIndex = idx) }
        if (indexedSegments.isEmpty()) return
        activeStorySegments = indexedSegments
        activeStorySegmentIndex = 0
        activeStoryAllowOnline = story.isAiGenerated
        activeStoryLanguageMode = languageMode
        _activeStoryId.value = story.id
        _activeStoryLineIndex.value = indexedSegments.first().storyLineIndex
        startStorySegmentsFrom(
            storyId = story.id,
            segments = indexedSegments,
            startIndex = 0,
            allowOnline = story.isAiGenerated
        )
    }

    private fun startStorySegmentsFrom(
        storyId: String,
        segments: List<BilingualSpeechSegment>,
        startIndex: Int,
        allowOnline: Boolean
    ) {
        val remaining = segments.drop(startIndex)
        if (remaining.isEmpty()) {
            clearStoryPlaybackState()
            return
        }
        _activeStoryId.value = storyId
        _isStoryPaused.value = false
        _isStoryPlaying.value = true
        soundEngine.speakBilingualStorySequence(
            segments = remaining,
            allowOnlineAudio = allowOnline,
            onSegmentStarted = { seg ->
                if (_activeStoryId.value == storyId) {
                    if (seg.sequenceIndex >= 0) {
                        activeStorySegmentIndex = seg.sequenceIndex
                    }
                    _activeStoryLineIndex.value = seg.storyLineIndex
                }
            },
            onFinished = {
                if (_activeStoryId.value == storyId && !_isStoryPaused.value) {
                    clearStoryPlaybackState()
                }
            }
        )
    }

    fun speakLetterFromVocab(letter: String, isUrdu: Boolean) {
        clearStoryPlaybackState()
        _activeVocabSpeakingId.value = null
        if (isUrdu) {
            val pair = URDU_LETTER_NAMES[letter]
            if (pair != null) {
                soundEngine.speakLanguage(pair.first, "ur-PK", pair.second, allowOnlineAudio = false)
            } else {
                soundEngine.speakLanguage(letter, "ur-PK", letter, allowOnlineAudio = false)
            }
        } else {
            soundEngine.speakLanguage(letter.uppercase(), "en-US", letter.uppercase(), allowOnlineAudio = false)
        }
    }

    fun markStoryRead(storyId: String) {
        clearStoryPlaybackState()
        soundEngine.speakShabash("بہت خوب!", "Great reading!", _languageMode.value)
        viewModelScope.launch { progressStore.markStoryRead(storyId) }
    }

    fun answerStoryQuestion(story: StoryLesson, selectedIndex: Int) {
        val question = story.question ?: return
        val isCorrect = selectedIndex == question.correctIndex
        _storyQuestionAnswers.update { it + (story.id to selectedIndex) }
        if (isCorrect) {
            clearStoryPlaybackState()
            soundEngine.speakShabash("بالکل درست جواب!", "Correct answer!", _languageMode.value)
            if (rewardedStoryQuestions.add(story.id)) {
                viewModelScope.launch { progressStore.addQuizStar(1) }
            }
        } else {
            soundEngine.playGentleTryAgain()
        }
    }

    // Parent Controls
    fun setParentPin(rawPin: String): Boolean = apiKeyStore.setParentPin(rawPin)
    fun verifyParentPin(rawPin: String): PinVerifyResult = apiKeyStore.verifyParentPin(rawPin)
    fun changeParentPin(currentPin: String, newPin: String): PinChangeResult =
        apiKeyStore.changeParentPin(currentPin, newPin)

    fun saveAndVerifyApiKey(rawKey: String, onResult: (Boolean, String) -> Unit) {
        val clean = SecureApiKeyStore.sanitizeApiKeyInput(rawKey)
        if (!SecureApiKeyStore.validateKeyFormat(clean)) {
            onResult(false, "Please paste a valid Gemini API key.")
            return
        }
        viewModelScope.launch {
            when (val res = geminiClient.validateApiKey(clean)) {
                is GeminiKeyCheckResult.Valid -> {
                    val saved = apiKeyStore.saveApiKey(clean)
                    if (saved) {
                        _storyGenNeedsKey.value = false
                        _storyGenNotice.value = null
                        speechPlayer.resetGeminiCooldown()
                        soundEngine.refreshSpeechStatus()
                        onResult(true, "Saved and verified (${res.modelUsed}).")
                    } else {
                        onResult(false, "Encrypted storage is unavailable on this device.")
                    }
                }
                is GeminiKeyCheckResult.Invalid -> {
                    val msg = when (res.reason) {
                        GeminiErrorReason.NO_KEY -> "Please enter your Gemini API key."
                        GeminiErrorReason.INVALID_KEY -> "Gemini rejected this API key."
                        GeminiErrorReason.QUOTA_EXCEEDED -> "This key's quota is currently exhausted."
                        GeminiErrorReason.NETWORK_ERROR -> "Could not reach Gemini. Check your connection."
                        GeminiErrorReason.SERVER_ERROR -> "Gemini verification failed."
                    }
                    onResult(false, msg)
                }
            }
        }
    }

    fun removeApiKey() {
        apiKeyStore.clearApiKey()
        speechPlayer.resetGeminiCooldown()
        soundEngine.refreshSpeechStatus()
    }

    fun setUseGeminiTts(enabled: Boolean) {
        soundEngine.stopAllSpeech()
        clearStoryPlaybackState()
        apiKeyStore.setUseGeminiTts(enabled)
        speechPlayer.resetGeminiCooldown()
        soundEngine.refreshSpeechStatus()
    }

    fun setUseAiStoryArt(enabled: Boolean) {
        apiKeyStore.setUseAiStoryArt(enabled)
    }

    fun clearTtsError() {
        speechPlayer.resetGeminiCooldown()
        soundEngine.refreshSpeechStatus()
    }

    fun checkForAppUpdate() {
        if (_appUpdateState.value is AppUpdateUiState.Checking) return
        viewModelScope.launch {
            _appUpdateState.value = AppUpdateUiState.Checking
            _appUpdateState.value = GitHubUpdateChecker.checkForUpdate()
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.shutdown()
        speechPlayer.shutdown()
    }

    companion object {
        val URDU_LETTER_NAMES: Map<String, Pair<String, String>> = mapOf(
            "ا" to ("اَلِف" to "alif"),
            "آ" to ("اَلِف مَد آ" to "alif mad aa"),
            "ب" to ("بے" to "bay"),
            "پ" to ("پے" to "pay"),
            "ت" to ("تے" to "tay"),
            "ٹ" to ("ٹے" to "ttay"),
            "ث" to ("ثے" to "say"),
            "ج" to ("جِیم" to "jeem"),
            "چ" to ("چے" to "chay"),
            "ح" to ("حے" to "hay"),
            "خ" to ("خے" to "khay"),
            "د" to ("دال" to "daal"),
            "ڈ" to ("ڈال" to "ddaal"),
            "ذ" to ("ذال" to "zaal"),
            "ر" to ("رے" to "ray"),
            "ڑ" to ("ڑے" to "rray"),
            "ز" to ("زے" to "zay"),
            "ژ" to ("ژے" to "zhay"),
            "س" to ("سِین" to "seen"),
            "ش" to ("شِین" to "sheen"),
            "ص" to ("صاد" to "suad"),
            "ض" to ("ضاد" to "zuad"),
            "ط" to ("طوئے" to "toy"),
            "ظ" to ("ظوئے" to "zoy"),
            "ع" to ("عَین" to "ain"),
            "غ" to ("غَین" to "ghain"),
            "ف" to ("فے" to "fay"),
            "ق" to ("قاف" to "qaaf"),
            "ک" to ("کاف" to "kaaf"),
            "گ" to ("گاف" to "gaaf"),
            "ل" to ("لام" to "laam"),
            "م" to ("مِیم" to "meem"),
            "ن" to ("نُون" to "noon"),
            "ں" to ("نُون غُنّہ" to "noon ghunna"),
            "و" to ("واؤ" to "waw"),
            "ہ" to ("ہے" to "hay"),
            "ھ" to ("دو چشمی ہے" to "do chashmi hay"),
            "ء" to ("ہَمزَہ" to "hamza"),
            "ی" to ("چھوٹی یے" to "choti yay"),
            "ے" to ("بڑی یے" to "bari yay")
        )
    }
}
