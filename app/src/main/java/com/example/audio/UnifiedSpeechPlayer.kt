package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.resume

private const val TAG = "UnifiedSpeechPlayer"

data class BilingualSpeechSegment(
    val text: String,
    val languageCode: String = "ur-PK",
    val phoneticFallback: String = "",
    val storyLineIndex: Int = -1,
    val sequenceIndex: Int = -1
)

data class SpeechPlayerState(
    val isReady: Boolean = false,
    val initFailed: Boolean = false,
    val hasUrduVoice: Boolean = false,
    val isSpeaking: Boolean = false,
    val isSynthesizing: Boolean = false,
    val activeSpeechText: String? = null,
    val speed: SpeechSpeed = SpeechSpeed.NORMAL,
    val lastErrorUrdu: String? = null
)

/**
 * Single app-wide speech owner shared by lessons, stories, quizzes, AND GupShup chat.
 *
 * Why this eliminates Gemini vs. device TTS overlap:
 * - Exactly ONE [TextToSpeech] instance, ONE active [AudioTrack] slot, ONE [speechJob],
 *   and ONE monotonic [speechGeneration] counter govern the entire app.
 * - Cancelling an active request immediately aborts the in-flight HTTP socket and stops
 *   the active AudioTrack/TTS utterance before the new request begins.
 * - Device TTS is NEVER launched speculatively alongside Gemini TTS, and cancellation
 *   never falls back to device TTS.
 * - Synthesized Gemini PCM clips are stored in a two-tier [GeminiTtsCache] (24 MB memory +
 *   80 MB persistent disk) so repeated letters, words, "شاباش!" praise, and stories play
 *   instantly across app restarts with zero extra API tokens.
 */
class UnifiedSpeechPlayer(
    context: Context,
    private val geminiClient: GeminiByoClient = GeminiByoClient()
) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var tts: TextToSpeech? = TextToSpeech(appContext, this)

    private val trackLock = Any()
    @Volatile
    private var activePcmTrack: AudioTrack? = null
    private var speechJob: Job? = null
    private var prefetchJob: Job? = null
    private val speechGeneration = AtomicLong(0L)
    @Volatile
    private var activeUtteranceId: String? = null
    @Volatile
    private var activeSequenceOnInterrupted: (() -> Unit)? = null
    private val utteranceWaiters = ConcurrentHashMap<String, () -> Unit>()

    @Volatile
    private var apiKeyProvider: () -> String? = { null }
    @Volatile
    private var useGeminiTtsProvider: () -> Boolean = { false }
    @Volatile
    private var currentSpeed: SpeechSpeed = SpeechSpeed.NORMAL

    private val cache = GeminiTtsCache(appContext)
    private val bundledAudio = BundledQaidaAudioPlayer(appContext)

    private val _state = MutableStateFlow(SpeechPlayerState())
    val state: StateFlow<SpeechPlayerState> = _state.asStateFlow()

    val isReady: Boolean get() = _state.value.isReady
    val initFailed: Boolean get() = _state.value.initFailed
    val hasUrduVoice: Boolean get() = _state.value.hasUrduVoice
    val speed: SpeechSpeed get() = currentSpeed

    fun configureByoGemini(
        keyProvider: () -> String?,
        useTtsProvider: () -> Boolean
    ) {
        apiKeyProvider = keyProvider
        useGeminiTtsProvider = useTtsProvider
    }

    fun resetGeminiCooldown() {
        _state.update { it.copy(lastErrorUrdu = null) }
    }

    val bundledClipCount: Int get() = bundledAudio.bundledCount

    fun isBundled(text: String, languageCode: String = "ur-PK"): Boolean = bundledAudio.has(text, languageCode)

    fun isCached(text: String, languageCode: String = "ur-PK"): Boolean {
        val clean = text.trim()
        if (clean.isBlank()) return false
        return bundledAudio.has(clean, languageCode) || cache.has(cache.normalizeKey(clean, languageCode))
    }

    /**
     * Checks how many segments in a list are already available instantly offline
     * (either pre-bundled inside assets or already saved in persistent disk cache).
     */
    fun countOfflineReady(segments: List<Pair<String, String>>): Int {
        return segments.count { (text, lang) -> isCached(text, lang) }
    }

    fun diskCacheBytes(): Long = cache.diskCacheBytes()

    fun clearAudioCache(): Int {
        stop()
        return cache.clearAll()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val engine = tts ?: return
            val urPk = Locale.forLanguageTag("ur-PK")
            val urGeneric = Locale.forLanguageTag("ur")
            val urIn = Locale.forLanguageTag("ur-IN")
            val pkSupport = engine.isLanguageAvailable(urPk)
            val urSupport = engine.isLanguageAvailable(urGeneric)
            val urInSupport = engine.isLanguageAvailable(urIn)

            val hasUrdu = when {
                pkSupport >= TextToSpeech.LANG_AVAILABLE -> {
                    engine.language = urPk
                    true
                }
                urSupport >= TextToSpeech.LANG_AVAILABLE -> {
                    engine.language = urGeneric
                    true
                }
                urInSupport >= TextToSpeech.LANG_AVAILABLE -> {
                    engine.language = urIn
                    true
                }
                else -> {
                    applyEnglishLocale(engine)
                    false
                }
            }
            engine.setSpeechRate(currentSpeed.rate)
            engine.setPitch(1.04f)
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    if (utteranceId != null && utteranceId == activeUtteranceId) {
                        _state.update { it.copy(isSpeaking = true, isSynthesizing = false) }
                    }
                }

                override fun onDone(utteranceId: String?) {
                    utteranceId?.let { utteranceWaiters.remove(it)?.invoke() }
                    if (utteranceId != null && utteranceId == activeUtteranceId) {
                        activeUtteranceId = null
                        _state.update { it.copy(isSpeaking = false, isSynthesizing = false, activeSpeechText = null) }
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    utteranceId?.let { utteranceWaiters.remove(it)?.invoke() }
                    if (utteranceId != null && utteranceId == activeUtteranceId) {
                        activeUtteranceId = null
                        _state.update { it.copy(isSpeaking = false, isSynthesizing = false, activeSpeechText = null) }
                    }
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    utteranceId?.let { utteranceWaiters.remove(it)?.invoke() }
                    if (utteranceId != null && utteranceId == activeUtteranceId) {
                        activeUtteranceId = null
                        _state.update { it.copy(isSpeaking = false, isSynthesizing = false, activeSpeechText = null) }
                    }
                }
            })

            _state.update {
                it.copy(
                    isReady = true,
                    initFailed = false,
                    hasUrduVoice = hasUrdu,
                    speed = currentSpeed
                )
            }
            Log.i(TAG, "Unified speech player initialized. Local Urdu voice: $hasUrdu")
        } else {
            _state.update { it.copy(isReady = false, initFailed = true) }
        }
    }

    fun setSpeed(speed: SpeechSpeed) {
        currentSpeed = speed
        tts?.setSpeechRate(speed.rate)
        _state.update { it.copy(speed = speed) }
    }

    /**
     * Immediately stops any active Gemini request, PCM audio playback, or device TTS utterance.
     * Pass [notifyInterrupted] = false when pausing a sequence so callers can resume from the
     * current segment without clearing playback state.
     */
    fun stop(notifyInterrupted: Boolean = true) {
        speechGeneration.incrementAndGet()
        val interrupted = activeSequenceOnInterrupted
        activeSequenceOnInterrupted = null
        activeUtteranceId = null
        prefetchJob?.cancel()
        prefetchJob = null
        speechJob?.cancel()
        speechJob = null
        bundledAudio.stop()
        stopActivePcmTrack()
        utteranceWaiters.clear()
        runCatching { tts?.stop() }
        _state.update { it.copy(isSpeaking = false, isSynthesizing = false, activeSpeechText = null) }
        if (notifyInterrupted) {
            interrupted?.invoke()
        }
    }

    private fun isGeminiVoiceSelected(): Boolean {
        val key = apiKeyProvider()?.takeIf { it.isNotBlank() } ?: return false
        return key.isNotBlank() && useGeminiTtsProvider()
    }

    /**
     * Speaks a single Urdu or English phrase offline-first:
     * 1. Pre-bundled `.m4a` asset (Gemini voice shipped in APK — 0 ms, offline)
     * 2. Persistent disk/memory cache (0 ms, offline)
     * 3. Online parent BYOK Gemini TTS (ONLY when [allowGeminiTts] is true for newly
     *    generated AI stories and parent has a Gemini API key enabled — cached to disk)
     * 4. Instant on-device Android TextToSpeech fallback (offline, zero dead air)
     */
    fun speak(
        urduText: String,
        phoneticFallback: String = "",
        initialDelayMs: Long = 0L,
        allowGeminiTts: Boolean = false,
        languageCode: String = "ur-PK",
        onFinished: (() -> Unit)? = null
    ) {
        val clean = urduText.trim()
        if (clean.isBlank()) {
            onFinished?.invoke()
            return
        }
        val myGen = prepareNewUtterance()
        val useByoGemini = allowGeminiTts && isGeminiVoiceSelected()
        speechJob = scope.launch {
            try {
                if (initialDelayMs > 0L) {
                    delay(initialDelayMs)
                }
                if (!isActive || speechGeneration.get() != myGen) return@launch

                // 1. Pre-bundled offline Gemini clip (0 ms)
                if (bundledAudio.has(clean, languageCode)) {
                    _state.update {
                        it.copy(
                            isSpeaking = true,
                            isSynthesizing = false,
                            activeSpeechText = clean,
                            lastErrorUrdu = null
                        )
                    }
                    val playedBundled = bundledAudio.play(
                        urduText = clean,
                        speedRate = currentSpeed.bundledRate,
                        languageCode = languageCode,
                        isStillCurrent = { speechGeneration.get() == myGen }
                    )
                    if (!isActive || speechGeneration.get() != myGen) return@launch
                    if (playedBundled) {
                        _state.update { it.copy(isSpeaking = false, isSynthesizing = false, activeSpeechText = null) }
                        onFinished?.invoke()
                        return@launch
                    }
                }

                // 2. Persistent disk/memory Gemini cache (0 ms)
                val cacheKey = cache.normalizeKey(clean, languageCode)
                val cached = cache.get(cacheKey)
                if (cached != null) {
                    _state.update {
                        it.copy(
                            isSpeaking = true,
                            isSynthesizing = false,
                            activeSpeechText = clean,
                            lastErrorUrdu = null
                        )
                    }
                    val played = playPcm16Mono(cached.pcmBytes, cached.sampleRateHz, myGen)
                    if (!isActive || speechGeneration.get() != myGen) return@launch
                    if (played) {
                        _state.update { it.copy(isSpeaking = false, isSynthesizing = false, activeSpeechText = null) }
                        onFinished?.invoke()
                        return@launch
                    }
                }

                // 3. Online parent BYOK Gemini TTS (only for newly generated AI stories)
                if (useByoGemini) {
                    val playedOnline = playGeminiClipStrict(
                        text = clean,
                        languageCode = languageCode,
                        expectedGen = myGen,
                        surfaceErrors = false
                    )
                    if (!isActive || speechGeneration.get() != myGen) return@launch
                    if (playedOnline) {
                        _state.update { it.copy(isSpeaking = false, isSynthesizing = false, activeSpeechText = null) }
                        onFinished?.invoke()
                        return@launch
                    }
                }

                // 4. Instant on-device TTS fallback (offline, never silent)
                _state.update { it.copy(isSynthesizing = false, activeSpeechText = clean, lastErrorUrdu = null) }
                speakLocalImmediate(
                    text = clean,
                    phoneticFallback = phoneticFallback,
                    languageCode = languageCode,
                    expectedGen = myGen,
                    onFinished = onFinished
                )
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    /**
     * Reads a bilingual sequence of story segments (English, Urdu, or alternating Both).
     * Built-in stories run 100% offline (`allowOnlineByoGemini = false`); newly generated AI
     * stories can stream & cache audio using the parent's own Gemini API key with graceful
     * fallback to on-device TTS.
     */
    fun speakBilingualSequence(
        segments: List<BilingualSpeechSegment>,
        allowOnlineByoGemini: Boolean = false,
        onSegmentStarted: (BilingualSpeechSegment) -> Unit,
        onFinished: () -> Unit
    ) {
        if (segments.isEmpty()) {
            onFinished()
            return
        }
        val myGen = prepareNewUtterance()
        activeSequenceOnInterrupted = onFinished
        val useOnlineForSequence = allowOnlineByoGemini && isGeminiVoiceSelected()
        speechJob = scope.launch {
            try {
                segments.forEachIndexed { index, seg ->
                    val text = seg.text.trim()
                    if (!isActive || speechGeneration.get() != myGen) return@launch
                    if (text.isBlank()) return@forEachIndexed

                    onSegmentStarted(seg)
                    val nextSeg = segments.drop(index + 1).firstOrNull { it.text.isNotBlank() }

                    var played = false
                    // 1. Pre-bundled offline asset
                    if (bundledAudio.has(text, seg.languageCode)) {
                        _state.update {
                            it.copy(
                                isSpeaking = true,
                                isSynthesizing = false,
                                activeSpeechText = text,
                                lastErrorUrdu = null
                            )
                        }
                        if (useOnlineForSequence && nextSeg != null) {
                            scheduleNextLinePrefetch(nextSeg.text.trim(), myGen, nextSeg.languageCode)
                        }
                        played = bundledAudio.play(
                            urduText = text,
                            speedRate = currentSpeed.bundledRate,
                            languageCode = seg.languageCode,
                            isStillCurrent = { speechGeneration.get() == myGen }
                        )
                        if (!isActive || speechGeneration.get() != myGen) return@launch
                    }

                    // 2. Persistent disk/memory cache
                    if (!played) {
                        val cacheKey = cache.normalizeKey(text, seg.languageCode)
                        val cached = cache.get(cacheKey)
                        if (cached != null) {
                            _state.update {
                                it.copy(
                                    isSpeaking = true,
                                    isSynthesizing = false,
                                    activeSpeechText = text,
                                    lastErrorUrdu = null
                                )
                            }
                            if (useOnlineForSequence && nextSeg != null) {
                                scheduleNextLinePrefetch(nextSeg.text.trim(), myGen, nextSeg.languageCode)
                            }
                            played = playPcm16Mono(cached.pcmBytes, cached.sampleRateHz, myGen)
                            if (!isActive || speechGeneration.get() != myGen) return@launch
                        }
                    }

                    // 3. Online parent BYOK Gemini TTS (only for newly generated AI stories)
                    if (!played && useOnlineForSequence) {
                        played = playGeminiClipStrict(
                            text = text,
                            languageCode = seg.languageCode,
                            expectedGen = myGen,
                            surfaceErrors = false,
                            onPlaybackStarted = {
                                if (nextSeg != null) {
                                    scheduleNextLinePrefetch(nextSeg.text.trim(), myGen, nextSeg.languageCode)
                                }
                            }
                        )
                        if (!isActive || speechGeneration.get() != myGen) return@launch
                    }

                    // 4. Instant local TTS fallback
                    if (!played) {
                        _state.update {
                            it.copy(
                                isSpeaking = true,
                                isSynthesizing = false,
                                activeSpeechText = text,
                                lastErrorUrdu = null
                            )
                        }
                        val isUrdu = seg.languageCode.startsWith("ur", ignoreCase = true)
                        val utteranceText = if (isUrdu) {
                            formatForLocalTts(text, seg.phoneticFallback)
                        } else {
                            text
                        }
                        speakLocalAndAwait(utteranceText, myGen, seg.languageCode)
                    }

                    if (index < segments.lastIndex && isActive && speechGeneration.get() == myGen) {
                        delay(220L)
                    }
                }
            } finally {
                if (speechGeneration.get() == myGen) {
                    prefetchJob?.cancel()
                    prefetchJob = null
                    activeSequenceOnInterrupted = null
                    _state.update { it.copy(isSpeaking = false, isSynthesizing = false, activeSpeechText = null) }
                    onFinished()
                }
            }
        }
    }

    /**
     * Reads a multi-segment story sequentially using ONLY the selected voice engine.
     */
    fun speakSequence(
        urduSegments: List<String>,
        romanFallbacks: List<String>,
        onSegmentStarted: (Int) -> Unit,
        onFinished: () -> Unit
    ) {
        if (urduSegments.isEmpty()) {
            onFinished()
            return
        }
        val myGen = prepareNewUtterance()
        activeSequenceOnInterrupted = onFinished
        val useGeminiOnly = isGeminiVoiceSelected()
        speechJob = scope.launch {
            try {
                urduSegments.forEachIndexed { index, rawText ->
                    val text = rawText.trim()
                    if (!isActive || speechGeneration.get() != myGen) return@launch
                    if (text.isBlank()) return@forEachIndexed

                    onSegmentStarted(index)
                    val nextSegment = urduSegments.drop(index + 1).firstOrNull { it.isNotBlank() }?.trim()
                    var playedBundled = false
                    if (bundledAudio.has(text)) {
                        _state.update {
                            it.copy(
                                isSpeaking = true,
                                isSynthesizing = false,
                                activeSpeechText = text,
                                lastErrorUrdu = null
                            )
                        }
                        if (useGeminiOnly && !nextSegment.isNullOrBlank()) {
                            scheduleNextLinePrefetch(nextSegment, myGen)
                        }
                        playedBundled = bundledAudio.play(
                            urduText = text,
                            speedRate = currentSpeed.bundledRate,
                            isStillCurrent = { speechGeneration.get() == myGen }
                        )
                        if (!isActive || speechGeneration.get() != myGen) return@launch
                    }

                    if (!playedBundled) {
                        if (useGeminiOnly) {
                            val played = playGeminiClipStrict(
                                text = text,
                                languageCode = "ur-PK",
                                expectedGen = myGen,
                                onPlaybackStarted = {
                                    if (!nextSegment.isNullOrBlank()) {
                                        scheduleNextLinePrefetch(nextSegment, myGen, "ur-PK")
                                    }
                                }
                            )
                            if (!isActive || speechGeneration.get() != myGen) return@launch
                            if (!played) {
                                // Stop story cleanly on Gemini error instead of switching to device TTS.
                                return@launch
                            }
                        } else {
                            _state.update { it.copy(isSynthesizing = false, activeSpeechText = text, lastErrorUrdu = null) }
                            val fallbackText = formatForLocalTts(
                                urduText = text,
                                phoneticFallback = romanFallbacks.getOrNull(index).orEmpty()
                            )
                            speakLocalAndAwait(fallbackText, myGen)
                        }
                    }

                    if (index < urduSegments.lastIndex) {
                        delay(180L)
                    }
                }
            } finally {
                if (speechGeneration.get() == myGen) {
                    prefetchJob?.cancel()
                    prefetchJob = null
                    activeSequenceOnInterrupted = null
                    _state.update { it.copy(isSpeaking = false, isSynthesizing = false, activeSpeechText = null) }
                    onFinished()
                }
            }
        }
    }

    private fun scheduleNextLinePrefetch(
        nextText: String,
        expectedGen: Long,
        languageCode: String = "ur-PK"
    ) {
        val key = apiKeyProvider()?.takeIf { it.isNotBlank() } ?: return
        if (bundledAudio.has(nextText, languageCode)) return
        val cacheKey = cache.normalizeKey(nextText, languageCode)
        if (cache.has(cacheKey)) return
        prefetchJob?.cancel()
        prefetchJob = scope.launch {
            if (!isActive || speechGeneration.get() != expectedGen) return@launch
            val prefetched = geminiClient.prefetchUrduTts(key, nextText, languageCode) ?: return@launch
            if (isActive && speechGeneration.get() == expectedGen) {
                cache.put(cacheKey, prefetched)
            }
        }
    }

    private fun prepareNewUtterance(): Long {
        val myGen = speechGeneration.incrementAndGet()
        val interrupted = activeSequenceOnInterrupted
        activeSequenceOnInterrupted = null
        activeUtteranceId = null
        prefetchJob?.cancel()
        prefetchJob = null
        speechJob?.cancel()
        speechJob = null
        bundledAudio.stop()
        stopActivePcmTrack()
        utteranceWaiters.clear()
        runCatching { tts?.stop() }
        interrupted?.invoke()
        return myGen
    }

    private suspend fun playGeminiClipStrict(
        text: String,
        languageCode: String = "ur-PK",
        expectedGen: Long,
        surfaceErrors: Boolean = true,
        onPlaybackStarted: (() -> Unit)? = null
    ): Boolean {
        if (bundledAudio.has(text, languageCode)) {
            _state.update {
                it.copy(
                    isSpeaking = true,
                    isSynthesizing = false,
                    activeSpeechText = text,
                    lastErrorUrdu = null
                )
            }
            onPlaybackStarted?.invoke()
            val playedBundled = bundledAudio.play(
                urduText = text,
                speedRate = currentSpeed.bundledRate,
                languageCode = languageCode,
                isStillCurrent = { speechGeneration.get() == expectedGen }
            )
            if (playedBundled) return true
            if (speechGeneration.get() != expectedGen) return false
        }

        val key = apiKeyProvider()?.takeIf { it.isNotBlank() } ?: run {
            if (surfaceErrors) {
                _state.update {
                    it.copy(
                        isSpeaking = false,
                        isSynthesizing = false,
                        activeSpeechText = null,
                        lastErrorUrdu = "Gemini چابی موجود نہیں۔ والدین سیٹنگز میں چابی شامل کریں یا Device TTS منتخب کریں۔"
                    )
                }
            }
            return false
        }

        val cacheKey = cache.normalizeKey(text, languageCode)
        val cached = cache.get(cacheKey)
        if (cached != null) {
            _state.update {
                it.copy(
                    isSpeaking = true,
                    isSynthesizing = false,
                    activeSpeechText = text,
                    lastErrorUrdu = null
                )
            }
            onPlaybackStarted?.invoke()
            return playPcm16Mono(cached.pcmBytes, cached.sampleRateHz, expectedGen)
        }

        _state.update {
            it.copy(
                isSpeaking = true,
                isSynthesizing = true,
                activeSpeechText = text,
                lastErrorUrdu = null
            )
        }

        var streamTrack: AudioTrack? = null
        var streamRateHz = 24_000
        var totalBytesWritten = 0L
        var streamFailed = false
        val prebuffer = java.io.ByteArrayOutputStream()

        fun cleanupStreamTrack() {
            val track = streamTrack ?: return
            streamTrack = null
            synchronized(trackLock) {
                if (activePcmTrack === track) {
                    activePcmTrack = null
                }
            }
            runCatching { track.stop() }
            runCatching { track.release() }
        }

        val result = try {
            geminiClient.synthesizeUrduTtsStream(key, text, languageCode) { chunk, sampleRateHz ->
                if (!currentCoroutineContext().isActive || speechGeneration.get() != expectedGen) {
                    throw CancellationException("Stream playback superseded")
                }
                if (streamFailed) return@synthesizeUrduTtsStream

                val bytesToWrite: ByteArray
                if (streamTrack == null) {
                    streamRateHz = sampleRateHz
                    prebuffer.write(chunk)
                    val prebufferTargetBytes = ((sampleRateHz * 0.12).toInt() * 2).coerceAtLeast(2048)
                    if (prebuffer.size() < prebufferTargetBytes) {
                        return@synthesizeUrduTtsStream
                    }
                    bytesToWrite = prebuffer.toByteArray()
                    prebuffer.reset()

                    val minBuffer = AudioTrack.getMinBufferSize(
                        sampleRateHz,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT
                    ).coerceAtLeast(sampleRateHz) // ~0.5s buffer prevents underrun glitches
                    val created = AudioTrack.Builder()
                        .setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                .build()
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sampleRateHz)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build()
                        )
                        .setBufferSizeInBytes(maxOf(minBuffer * 3, bytesToWrite.size * 2))
                        .setTransferMode(AudioTrack.MODE_STREAM)
                        .build()

                    val registered = synchronized(trackLock) {
                        if (speechGeneration.get() == expectedGen) {
                            activePcmTrack = created
                            true
                        } else {
                            false
                        }
                    }
                    if (!registered) {
                        runCatching { created.release() }
                        throw CancellationException("Stream track registration superseded")
                    }
                    streamTrack = created
                    created.play()
                    _state.update {
                        it.copy(
                            isSpeaking = true,
                            isSynthesizing = false,
                            activeSpeechText = text,
                            lastErrorUrdu = null
                        )
                    }
                    onPlaybackStarted?.invoke()
                } else {
                    bytesToWrite = chunk
                }

                val track = streamTrack ?: return@synthesizeUrduTtsStream
                var offset = 0
                while (offset < bytesToWrite.size && currentCoroutineContext().isActive && speechGeneration.get() == expectedGen) {
                    val written = track.write(bytesToWrite, offset, bytesToWrite.size - offset, AudioTrack.WRITE_BLOCKING)
                    if (written <= 0) {
                        streamFailed = true
                        break
                    }
                    offset += written
                    totalBytesWritten += written
                }
            }
        } catch (e: CancellationException) {
            cleanupStreamTrack()
            throw e
        }

        return when (result) {
            is GeminiTtsResult.Success -> {
                if (!currentCoroutineContext().isActive || speechGeneration.get() != expectedGen) {
                    cleanupStreamTrack()
                    return false
                }
                cache.put(cacheKey, result.audio)
                val activeTrack = streamTrack
                if (activeTrack != null && !streamFailed && totalBytesWritten > 0L) {
                    try {
                        val totalFrames = totalBytesWritten / 2L
                        val expectedMs = (totalFrames * 1000L / streamRateHz).coerceIn(120L, 60_000L)
                        val maxEndDeadlineMs = System.currentTimeMillis() + expectedMs + 2_500L
                        var lastHead = -1L
                        var stalledSinceMs = System.currentTimeMillis()
                        while (currentCoroutineContext().isActive && speechGeneration.get() == expectedGen) {
                            val head = activeTrack.playbackHeadPosition.toLong() and 0xFFFFFFFFL
                            if (head >= totalFrames) break
                            val now = System.currentTimeMillis()
                            if (now >= maxEndDeadlineMs) break
                            if (head != lastHead) {
                                lastHead = head
                                stalledSinceMs = now
                            } else if (head > 0L && now - stalledSinceMs > 1_200L) {
                                break
                            }
                            delay(25L)
                        }
                        if (currentCoroutineContext().isActive && speechGeneration.get() == expectedGen) {
                            delay(80L)
                        }
                        true
                    } finally {
                        cleanupStreamTrack()
                    }
                } else {
                    cleanupStreamTrack()
                    _state.update {
                        it.copy(
                            isSpeaking = true,
                            isSynthesizing = false,
                            activeSpeechText = text,
                            lastErrorUrdu = null
                        )
                    }
                    onPlaybackStarted?.invoke()
                    val played = playPcm16Mono(result.audio.pcmBytes, result.audio.sampleRateHz, expectedGen)
                    if (!played && surfaceErrors && currentCoroutineContext().isActive && speechGeneration.get() == expectedGen) {
                        _state.update {
                            it.copy(
                                isSpeaking = false,
                                isSynthesizing = false,
                                activeSpeechText = null,
                                lastErrorUrdu = "Gemini آواز چلانے میں مسئلہ ہوا۔ دوبارہ کوشش کریں یا Device TTS منتخب کریں۔"
                            )
                        }
                    }
                    played
                }
            }
            GeminiTtsResult.QuotaExhausted -> {
                cleanupStreamTrack()
                Log.w(TAG, "Gemini TTS rate limit/busy (surfaceErrors=$surfaceErrors)")
                if (surfaceErrors) {
                    _state.update {
                        it.copy(
                            isSpeaking = false,
                            isSynthesizing = false,
                            activeSpeechText = null,
                            lastErrorUrdu = "Gemini آواز ابھی مصروف ہے — ایک لمحے بعد دوبارہ دبائیں یا Device TTS پر سوئچ کریں۔"
                        )
                    }
                }
                false
            }
            GeminiTtsResult.InvalidKey -> {
                cleanupStreamTrack()
                Log.w(TAG, "Gemini TTS invalid key (surfaceErrors=$surfaceErrors)")
                if (surfaceErrors) {
                    _state.update {
                        it.copy(
                            isSpeaking = false,
                            isSynthesizing = false,
                            activeSpeechText = null,
                            lastErrorUrdu = "Gemini چابی قبول نہیں ہوئی۔ والدین سیٹنگز میں چابی چیک کریں یا Device TTS پر سوئچ کریں۔"
                        )
                    }
                }
                false
            }
            GeminiTtsResult.NetworkError -> {
                cleanupStreamTrack()
                Log.w(TAG, "Gemini TTS network/timeout error (surfaceErrors=$surfaceErrors)")
                if (surfaceErrors) {
                    _state.update {
                        it.copy(
                            isSpeaking = false,
                            isSynthesizing = false,
                            activeSpeechText = null,
                            lastErrorUrdu = "Gemini آواز تک رسائی نہیں ہو سکی (انٹرنیٹ یا تاخیر)۔ دوبارہ دبائیں یا Device TTS پر سوئچ کریں۔"
                        )
                    }
                }
                false
            }
            GeminiTtsResult.Unavailable -> {
                cleanupStreamTrack()
                Log.w(TAG, "Gemini TTS unavailable (surfaceErrors=$surfaceErrors)")
                if (surfaceErrors) {
                    _state.update {
                        it.copy(
                            isSpeaking = false,
                            isSynthesizing = false,
                            activeSpeechText = null,
                            lastErrorUrdu = "Gemini آواز ابھی دستیاب نہیں۔ دوبارہ کوشش کریں یا Device TTS پر سوئچ کریں۔"
                        )
                    }
                }
                false
            }
        }
    }

    private fun formatForLocalTts(urduText: String, phoneticFallback: String): String {
        return if (_state.value.hasUrduVoice) {
            UrduPronunciationHelper.vocalizeForTts(urduText)
        } else {
            phoneticFallback.ifBlank { UrduPronunciationHelper.romanFallbackForWord(urduText) }
        }
    }

    private fun applyEnglishLocale(engine: TextToSpeech) {
        when {
            engine.isLanguageAvailable(Locale.US) >= TextToSpeech.LANG_AVAILABLE -> engine.language = Locale.US
            engine.isLanguageAvailable(Locale.UK) >= TextToSpeech.LANG_AVAILABLE -> engine.language = Locale.UK
            engine.isLanguageAvailable(Locale.ENGLISH) >= TextToSpeech.LANG_AVAILABLE -> engine.language = Locale.ENGLISH
            else -> engine.language = Locale.US
        }
    }

    private fun applyLocalTtsLanguage(engine: TextToSpeech, languageCode: String) {
        val isUrdu = languageCode.startsWith("ur", ignoreCase = true)
        if (isUrdu) {
            val urPk = Locale.forLanguageTag("ur-PK")
            val urGeneric = Locale.forLanguageTag("ur")
            val urIn = Locale.forLanguageTag("ur-IN")
            when {
                engine.isLanguageAvailable(urPk) >= TextToSpeech.LANG_AVAILABLE -> engine.language = urPk
                engine.isLanguageAvailable(urGeneric) >= TextToSpeech.LANG_AVAILABLE -> engine.language = urGeneric
                engine.isLanguageAvailable(urIn) >= TextToSpeech.LANG_AVAILABLE -> engine.language = urIn
                else -> applyEnglishLocale(engine)
            }
        } else {
            applyEnglishLocale(engine)
        }
    }

    private fun speakLocalImmediate(
        text: String,
        phoneticFallback: String,
        languageCode: String = "ur-PK",
        expectedGen: Long,
        onFinished: (() -> Unit)? = null
    ) {
        if (speechGeneration.get() != expectedGen) return
        val engine = tts
        if (engine == null || !_state.value.isReady || text.isBlank()) {
            if (speechGeneration.get() == expectedGen) {
                _state.update { it.copy(isSpeaking = false, isSynthesizing = false) }
            }
            onFinished?.invoke()
            return
        }
        applyLocalTtsLanguage(engine, languageCode)
        engine.setSpeechRate(currentSpeed.rate)
        val utteranceId = "usp_${System.nanoTime()}"
        if (onFinished != null) {
            utteranceWaiters[utteranceId] = onFinished
        }
        val isUrdu = languageCode.startsWith("ur", ignoreCase = true)
        val utteranceText = if (isUrdu) formatForLocalTts(text, phoneticFallback) else text
        if (speechGeneration.get() != expectedGen) {
            utteranceWaiters.remove(utteranceId)
            return
        }
        activeUtteranceId = utteranceId
        val rc = engine.speak(utteranceText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        if (rc != TextToSpeech.SUCCESS) {
            utteranceWaiters.remove(utteranceId)
            if (activeUtteranceId == utteranceId) {
                activeUtteranceId = null
            }
            if (speechGeneration.get() == expectedGen) {
                _state.update { it.copy(isSpeaking = false, isSynthesizing = false) }
            }
            onFinished?.invoke()
        }
    }

    private suspend fun speakLocalAndAwait(
        text: String,
        expectedGen: Long,
        languageCode: String = "ur-PK"
    ) {
        val engine = tts ?: return
        if (!_state.value.isReady || text.isBlank() || speechGeneration.get() != expectedGen) {
            return
        }
        applyLocalTtsLanguage(engine, languageCode)
        engine.setSpeechRate(currentSpeed.rate)
        val utteranceId = "seq_${System.nanoTime()}"
        val speedRate = currentSpeed.rate.coerceAtLeast(0.65f)
        val maxWaitMs = ((text.length * 165L) / speedRate).toLong().coerceIn(2500L, 20_000L)
        withTimeoutOrNull(maxWaitMs) {
            suspendCancellableCoroutine<Unit> { continuation ->
                utteranceWaiters[utteranceId] = {
                    if (continuation.isActive) {
                        continuation.resume(Unit)
                    }
                }
                continuation.invokeOnCancellation {
                    utteranceWaiters.remove(utteranceId)
                    if (speechGeneration.get() == expectedGen) {
                        activeUtteranceId = null
                        runCatching { engine.stop() }
                    }
                }
                if (speechGeneration.get() != expectedGen) {
                    utteranceWaiters.remove(utteranceId)
                    if (continuation.isActive) {
                        continuation.resume(Unit)
                    }
                    return@suspendCancellableCoroutine
                }
                activeUtteranceId = utteranceId
                val rc = engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
                if (rc != TextToSpeech.SUCCESS) {
                    utteranceWaiters.remove(utteranceId)
                    if (activeUtteranceId == utteranceId) {
                        activeUtteranceId = null
                    }
                    if (continuation.isActive) {
                        continuation.resume(Unit)
                    }
                }
            }
        }
    }

    private suspend fun playPcm16Mono(
        pcmBytes: ByteArray,
        sampleRateHz: Int,
        expectedGen: Long
    ): Boolean {
        if (pcmBytes.size < 2 ||
            !currentCoroutineContext().isActive ||
            speechGeneration.get() != expectedGen
        ) {
            return false
        }
        return try {
            val minBuffer = AudioTrack.getMinBufferSize(
                sampleRateHz,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val bufferSize = maxOf(minBuffer, pcmBytes.size)
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRateHz)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            val registered = synchronized(trackLock) {
                if (speechGeneration.get() == expectedGen) {
                    activePcmTrack = track
                    true
                } else {
                    false
                }
            }
            if (!registered || !currentCoroutineContext().isActive) {
                synchronized(trackLock) {
                    if (activePcmTrack === track) {
                        activePcmTrack = null
                    }
                }
                runCatching { track.release() }
                return false
            }

            try {
                track.write(pcmBytes, 0, pcmBytes.size)
                if (!currentCoroutineContext().isActive || speechGeneration.get() != expectedGen) {
                    return false
                }
                track.play()
                val clampedSpeed = currentSpeed.bundledRate.coerceIn(0.75f, 1.25f)
                if (kotlin.math.abs(clampedSpeed - 1.0f) >= 0.02f) {
                    runCatching {
                        track.playbackParams = android.media.PlaybackParams().setSpeed(clampedSpeed).setPitch(1.0f)
                    }
                }
                val totalFrames = pcmBytes.size / 2L
                val durationMs = ((totalFrames * 1000L / sampleRateHz) / clampedSpeed).toLong().coerceIn(250L, 25_000L)
                delay(durationMs)
                val extraDeadline = System.currentTimeMillis() + 800L
                while (currentCoroutineContext().isActive &&
                    speechGeneration.get() == expectedGen &&
                    System.currentTimeMillis() < extraDeadline
                ) {
                    val head = track.playbackHeadPosition.toLong() and 0xFFFFFFFFL
                    if (head >= totalFrames) break
                    delay(25L)
                }
                if (currentCoroutineContext().isActive && speechGeneration.get() == expectedGen) {
                    delay(80L)
                }
                true
            } finally {
                synchronized(trackLock) {
                    if (activePcmTrack === track) {
                        activePcmTrack = null
                    }
                }
                runCatching { track.stop() }
                runCatching { track.release() }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "AudioTrack playback failed: ${e.javaClass.simpleName}: ${e.message}")
            false
        }
    }

    private fun stopActivePcmTrack() {
        val track = synchronized(trackLock) {
            val current = activePcmTrack
            activePcmTrack = null
            current
        }
        track?.let {
            runCatching { it.stop() }
            runCatching { it.release() }
        }
    }

    fun shutdown() {
        stop()
        runCatching { tts?.shutdown() }
        tts = null
        // Keep persistent disk cache across app restarts to minimize API usage.
        cache.clearMemory()
    }
}
