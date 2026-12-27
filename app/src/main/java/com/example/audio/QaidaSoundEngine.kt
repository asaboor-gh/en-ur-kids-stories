package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lesson sound effects & speech facade backed by the app-wide [UnifiedSpeechPlayer].
 *
 * All speech — including letters, words, stories, and "شاباش!" praise — goes through the
 * single shared [speechPlayer] so Gemini voice and on-device TextToSpeech can never race or
 * overlap across screens.
 */
class QaidaSoundEngine(
    context: Context,
    private val speechPlayer: UnifiedSpeechPlayer
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var soundEnabled = true
    private var currentSpeed = SpeechSpeed.NORMAL
    private var toneJob: Job? = null

    @Volatile
    private var apiKeyProvider: () -> String? = { null }
    @Volatile
    private var useGeminiTtsProvider: () -> Boolean = { false }

    private val _speechStatus = MutableStateFlow(buildStatusInfo(speechPlayer.state.value))
    val speechStatus: StateFlow<SpeechStatusInfo> = _speechStatus.asStateFlow()

    private val marimbaScaleHz = doubleArrayOf(
        523.25, // C5
        587.33, // D5
        659.25, // E5
        698.46, // F5
        783.99, // G5
        880.00, // A5
        987.77, // B5
        1046.50 // C6
    )

    init {
        scope.launch {
            speechPlayer.state.collect { playerState ->
                currentSpeed = playerState.speed
                _speechStatus.value = buildStatusInfo(playerState)
            }
        }
    }

    fun configureByoGemini(
        keyProvider: () -> String?,
        useTtsProvider: () -> Boolean
    ) {
        apiKeyProvider = keyProvider
        useGeminiTtsProvider = useTtsProvider
        speechPlayer.configureByoGemini(keyProvider, useTtsProvider)
        refreshSpeechStatus()
    }

    fun refreshSpeechStatus() {
        _speechStatus.value = buildStatusInfo(speechPlayer.state.value)
    }

    fun resetGeminiCooldown() {
        speechPlayer.resetGeminiCooldown()
    }

    private fun buildStatusInfo(playerState: SpeechPlayerState): SpeechStatusInfo {
        val hasKey = !apiKeyProvider().isNullOrBlank()
        val useGeminiTts = hasKey && useGeminiTtsProvider()
        val bundledCount = speechPlayer.bundledClipCount
        return when {
            hasKey && useGeminiTts -> SpeechStatusInfo(
                status = SpeechEngineStatus.GEMINI_BYO_ACTIVE,
                detailUrdu = "کہانیوں کے لیے Gemini آواز فعال ہے۔ محفوظ کردہ آڈیو کلپس بغیر انٹرنیٹ چلتے ہیں۔",
                hasUrduVoice = playerState.hasUrduVoice,
                speed = currentSpeed,
                hasApiKey = true,
                useGeminiTts = true,
                isSynthesizing = playerState.isSynthesizing,
                isSpeaking = playerState.isSpeaking,
                activeSpeechText = playerState.activeSpeechText,
                bundledClipCount = bundledCount,
                lastErrorUrdu = playerState.lastErrorUrdu
            )
            hasKey -> SpeechStatusInfo(
                status = SpeechEngineStatus.DEVICE_URDU_LOCAL,
                detailUrdu = "محفوظ کہانی کلپس اور فون کی تیز مقامی آواز فعال ہے۔",
                hasUrduVoice = playerState.hasUrduVoice,
                speed = currentSpeed,
                hasApiKey = true,
                useGeminiTts = false,
                isSynthesizing = false,
                isSpeaking = playerState.isSpeaking,
                activeSpeechText = playerState.activeSpeechText,
                bundledClipCount = bundledCount,
                lastErrorUrdu = null
            )
            playerState.initFailed -> SpeechStatusInfo(
                status = SpeechEngineStatus.DEVICE_PHONETIC_FALLBACK,
                detailUrdu = "فون پر اُردو آواز دستیاب نہیں، لیکن کہانیاں اور محفوظ کلپس چلتے ہیں۔",
                hasUrduVoice = false,
                speed = currentSpeed,
                hasApiKey = false,
                useGeminiTts = false,
                isSynthesizing = false,
                isSpeaking = false,
                activeSpeechText = null,
                bundledClipCount = bundledCount,
                lastErrorUrdu = null
            )
            !playerState.isReady && bundledCount > 0 -> SpeechStatusInfo(
                status = SpeechEngineStatus.DEVICE_URDU_LOCAL,
                detailUrdu = "کہانیوں کے لیے محفوظ اُردو آواز تیار ہے۔",
                hasUrduVoice = true,
                speed = currentSpeed,
                hasApiKey = false,
                useGeminiTts = false,
                isSynthesizing = false,
                isSpeaking = playerState.isSpeaking,
                activeSpeechText = playerState.activeSpeechText,
                bundledClipCount = bundledCount,
                lastErrorUrdu = null
            )
            !playerState.isReady -> SpeechStatusInfo(
                status = SpeechEngineStatus.INITIALIZING,
                detailUrdu = "مقامی اُردو آواز تیار ہو رہی ہے…",
                hasUrduVoice = false,
                speed = currentSpeed,
                hasApiKey = false,
                useGeminiTts = false,
                isSynthesizing = false,
                isSpeaking = false,
                activeSpeechText = null,
                bundledClipCount = bundledCount,
                lastErrorUrdu = null
            )
            playerState.hasUrduVoice -> SpeechStatusInfo(
                status = SpeechEngineStatus.DEVICE_URDU_LOCAL,
                detailUrdu = "محفوظ Gemini کلپس اور فون کی مقامی اُردو آواز فعال ہے — بچوں کے لیے محفوظ۔",
                hasUrduVoice = true,
                speed = currentSpeed,
                hasApiKey = false,
                useGeminiTts = false,
                isSynthesizing = false,
                isSpeaking = playerState.isSpeaking,
                activeSpeechText = playerState.activeSpeechText,
                bundledClipCount = bundledCount,
                lastErrorUrdu = null
            )
            else -> SpeechStatusInfo(
                status = SpeechEngineStatus.DEVICE_PHONETIC_FALLBACK,
                detailUrdu = "محفوظ کہانی کلپس آف لائن چلتے ہیں اور نئی کہانی کے لیے والدین کی Gemini چابی استعمال ہوتی ہے۔",
                hasUrduVoice = false,
                speed = currentSpeed,
                hasApiKey = false,
                useGeminiTts = false,
                isSynthesizing = false,
                isSpeaking = playerState.isSpeaking,
                activeSpeechText = playerState.activeSpeechText,
                bundledClipCount = bundledCount,
                lastErrorUrdu = null
            )
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        soundEnabled = enabled
        if (!enabled) {
            stopAllSpeech()
        }
    }

    fun setSpeechSpeed(speed: SpeechSpeed) {
        currentSpeed = speed
        speechPlayer.setSpeed(speed)
        _speechStatus.update { it.copy(speed = speed) }
    }

    fun stopAllSpeech(notifyInterrupted: Boolean = true) {
        toneJob?.cancel()
        toneJob = null
        speechPlayer.stop(notifyInterrupted = notifyInterrupted)
    }

    fun speakQaida(
        urduText: String,
        phoneticFallback: String,
        noteIndex: Int = 0,
        playChime: Boolean = true,
        isLongForm: Boolean = false
    ) {
        if (!soundEnabled || urduText.isBlank()) return
        if (playChime && !isLongForm) {
            playMarimbaNote(noteIndex)
        }
        speechPlayer.speak(
            urduText = urduText,
            phoneticFallback = phoneticFallback,
            allowGeminiTts = true
        )
    }

    fun speakLanguage(
        text: String,
        languageCode: String,
        phoneticFallback: String = "",
        noteIndex: Int = 0,
        playChime: Boolean = false,
        allowOnlineAudio: Boolean = false
    ) {
        if (!soundEnabled || text.isBlank()) return
        if (playChime) {
            playMarimbaNote(noteIndex)
        }
        speechPlayer.speak(
            urduText = text,
            phoneticFallback = phoneticFallback,
            allowGeminiTts = allowOnlineAudio,
            languageCode = languageCode
        )
    }

    /**
     * Reads a multi-line story sequentially via the shared [UnifiedSpeechPlayer].
     */
    fun speakStorySequence(
        urduSegments: List<String>,
        romanFallbacks: List<String>,
        onSegmentStarted: (Int) -> Unit,
        onFinished: () -> Unit
    ) {
        if (!soundEnabled || urduSegments.isEmpty()) {
            onFinished()
            return
        }
        speechPlayer.speakSequence(
            urduSegments = urduSegments,
            romanFallbacks = romanFallbacks,
            onSegmentStarted = onSegmentStarted,
            onFinished = onFinished
        )
    }

    fun speakBilingualStorySequence(
        segments: List<BilingualSpeechSegment>,
        allowOnlineAudio: Boolean = false,
        onSegmentStarted: (BilingualSpeechSegment) -> Unit,
        onFinished: () -> Unit
    ) {
        if (!soundEnabled || segments.isEmpty()) {
            onFinished()
            return
        }
        speechPlayer.speakBilingualSequence(
            segments = segments,
            allowOnlineByoGemini = allowOnlineAudio,
            onSegmentStarted = onSegmentStarted,
            onFinished = onFinished
        )
    }

    fun speakShabash(
        extraUrdu: String = "",
        extraEnglish: String = "",
        languageMode: String = "both"
    ) {
        if (!soundEnabled) return
        playSuccessFanfare()
        if (languageMode == "en") {
            val englishPraise = extraEnglish.ifBlank { "Great job!" }
            speechPlayer.speak(
                urduText = englishPraise,
                phoneticFallback = englishPraise,
                initialDelayMs = 360L,
                allowGeminiTts = false,
                languageCode = "en-US"
            )
            return
        }
        val combinedUrdu = if (extraUrdu.isNotBlank()) "شاباش! $extraUrdu" else "شاباش!"
        val urdu = when {
            speechPlayer.isBundled(combinedUrdu, "ur-PK") -> combinedUrdu
            speechPlayer.isBundled("شاباش!", "ur-PK") -> "شاباش!"
            else -> combinedUrdu
        }
        val phonetic = if (extraEnglish.isNotBlank()) "Shabash! $extraEnglish" else "Shabash!"
        speechPlayer.speak(
            urduText = urdu,
            phoneticFallback = phonetic,
            initialDelayMs = 360L,
            allowGeminiTts = false,
            languageCode = "ur-PK"
        )
    }

    fun playMarimbaNote(index: Int = 0) {
        if (!soundEnabled) return
        val freq = marimbaScaleHz[Math.floorMod(index, marimbaScaleHz.size)]
        playToneSequence(listOf(freq to 80))
    }

    fun playSuccessFanfare() {
        if (!soundEnabled) return
        playToneSequence(
            listOf(
                523.25 to 75,
                659.25 to 75,
                783.99 to 80,
                1046.50 to 120
            )
        )
    }

    fun playGentleTryAgain() {
        if (!soundEnabled) return
        playToneSequence(
            listOf(
                349.23 to 110,
                293.66 to 150
            )
        )
    }

    private fun playToneSequence(notes: List<Pair<Double, Int>>) {
        toneJob?.cancel()
        toneJob = scope.launch {
            runCatching {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
                val buffer = ShortArray(totalSamples)
                var offset = 0
                for ((freq, durationMs) in notes) {
                    val count = (sampleRate * durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val progress = i.toDouble() / count
                        val attack = if (progress < 0.08) progress / 0.08 else 1.0
                        val decay = exp(-4.2 * progress)
                        val wave = (sin(2.0 * PI * freq * t) + 0.20 * sin(4.0 * PI * freq * t))
                        val sample = (wave * attack * decay * 0.16 * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        buffer[offset + i] = sample.toShort()
                    }
                    offset += count
                }

                val minBuffer = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(minBuffer, buffer.size * 2))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                try {
                    track.write(buffer, 0, buffer.size)
                    track.play()
                    val totalMs = notes.sumOf { it.second } + 60L
                    delay(totalMs)
                } finally {
                    runCatching { track.stop() }
                    runCatching { track.release() }
                }
            }
        }
    }

    fun shutdown() {
        toneJob?.cancel()
        toneJob = null
    }
}
