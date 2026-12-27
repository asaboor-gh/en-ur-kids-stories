package com.example.audio

import android.os.Looper
import android.util.Base64
import android.util.Log
import com.example.data.StoryCategory
import com.example.data.StoryLesson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.util.concurrent.atomic.AtomicReference
import kotlin.coroutines.coroutineContext

sealed class GeminiChatResult {
    data class Success(val replyUrdu: String, val modelUsed: String) : GeminiChatResult()
    data class SafetyBlocked(val gentleReplyUrdu: String) : GeminiChatResult()
    data class Failure(val reason: GeminiErrorReason, val messageUrdu: String) : GeminiChatResult()
}

sealed class GeminiVoiceChatResult {
    data class Success(
        val transcriptUrdu: String,
        val replyUrdu: String,
        val modelUsed: String
    ) : GeminiVoiceChatResult()

    data class SafetyBlocked(
        val transcriptUrdu: String,
        val gentleReplyUrdu: String
    ) : GeminiVoiceChatResult()

    data class Failure(
        val reason: GeminiErrorReason,
        val messageUrdu: String
    ) : GeminiVoiceChatResult()
}

enum class GeminiErrorReason {
    NO_KEY,
    INVALID_KEY,
    QUOTA_EXCEEDED,
    NETWORK_ERROR,
    SERVER_ERROR
}

sealed class GeminiKeyCheckResult {
    data class Valid(val modelUsed: String) : GeminiKeyCheckResult()
    data class Invalid(
        val reason: GeminiErrorReason,
        val messageUrdu: String,
        val httpCode: Int = 0,
        val detailEn: String = ""
    ) : GeminiKeyCheckResult()
}

sealed class SafetyCheckResult {
    data object Safe : SafetyCheckResult()
    data class Blocked(val gentleReplyUrdu: String) : SafetyCheckResult()
}

data class GeminiAudioResult(
    val pcmBytes: ByteArray,
    val sampleRateHz: Int = 24000
)

sealed class GeminiTtsResult {
    data class Success(val audio: GeminiAudioResult) : GeminiTtsResult()
    data object QuotaExhausted : GeminiTtsResult()
    data object InvalidKey : GeminiTtsResult()
    data object NetworkError : GeminiTtsResult()
    data object Unavailable : GeminiTtsResult()
}

data class GeneratedDailyWord(
    val letterChar: String,
    val wordUrdu: String,
    val english: String,
    val roman: String,
    val emoji: String = "✨",
    val ttsUrdu: String = wordUrdu
)

data class GeneratedDailySentence(
    val sentenceUrdu: String,
    val english: String,
    val roman: String,
    val emoji: String = "✨",
    val ttsUrdu: String = sentenceUrdu
)

/**
 * Lightweight Bring-Your-Own-Key (BYOK) Gemini REST client with strict kid-safety guardrails.
 *
 * Security & Kid-Safety Design:
 * - Passes the user's key ONLY in the `x-goog-api-key` HTTP header (never in URLs or logs).
 * - Zero hardcoded developer keys or shared quotas.
 * - Pre-filters PII (phone numbers, emails) and unsafe topics locally before making any network call.
 * - Enforces `BLOCK_LOW_AND_ABOVE` safety settings on all 4 harm categories.
 * - Post-filters model replies to remove URLs, Devanagari script, and unsafe terms.
 * - Tries lighter fallback models automatically if a model is exhausted or unavailable.
 */
class GeminiByoClient {

    @Volatile
    private var discoveredChatModels: List<String> = emptyList()

    @Volatile
    private var preferredTtsModel: String? = null

    private fun activeChatModels(): List<String> {
        val cached = discoveredChatModels
        return if (cached.isNotEmpty()) {
            (cached + CHAT_MODELS).distinct()
        } else {
            CHAT_MODELS
        }
    }

    private fun activeTtsModels(): List<String> {
        val preferred = preferredTtsModel
        return if (preferred != null && preferred in TTS_MODELS) {
            listOf(preferred) + TTS_MODELS.filter { it != preferred }
        } else {
            TTS_MODELS
        }
    }

    suspend fun validateApiKey(apiKey: String): GeminiKeyCheckResult = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isBlank()) {
            return@withContext GeminiKeyCheckResult.Invalid(
                reason = GeminiErrorReason.NO_KEY,
                messageUrdu = "براہِ کرم اپنی Gemini چابی درج کریں۔",
                detailEn = "Please enter your Gemini API key."
            )
        }

        // Step 1: Discover live generateContent models available to this key (zero generation quota used).
        val candidateModels = when (val listRes = executeGetModels(cleanKey, timeoutMs = 9_000)) {
            is HttpResult.Ok -> {
                val found = parseAvailableChatModels(listRes.body)
                if (found.isNotEmpty()) {
                    discoveredChatModels = found
                }
                (found + CHAT_MODELS).distinct()
            }
            is HttpResult.Err -> {
                if (listRes.reason == GeminiErrorReason.INVALID_KEY ||
                    listRes.reason == GeminiErrorReason.NETWORK_ERROR
                ) {
                    return@withContext GeminiKeyCheckResult.Invalid(
                        reason = listRes.reason,
                        messageUrdu = listRes.messageUrdu,
                        httpCode = listRes.httpCode,
                        detailEn = listRes.detailEn
                    )
                }
                CHAT_MODELS
            }
        }

        // Step 2: Confirm generateContent succeeds on at least one live model.
        val body = buildChatRequestBody(
            userPrompt = "سلام",
            history = emptyList(),
            maxOutputTokens = 24
        )
        var lastReason = GeminiErrorReason.SERVER_ERROR
        var lastMessage = "چابی کی تصدیق نہیں ہو سکی۔ براہِ کرم دوبارہ کوشش کریں۔"
        var lastCode = 0
        var lastDetail = ""

        for (model in candidateModels.take(6)) {
            when (val res = executePost(model, cleanKey, body, timeoutMs = 9_000)) {
                is HttpResult.Ok -> {
                    discoveredChatModels = (listOf(model) + discoveredChatModels).distinct()
                    return@withContext GeminiKeyCheckResult.Valid(model)
                }
                is HttpResult.Err -> {
                    lastReason = res.reason
                    lastMessage = res.messageUrdu
                    lastCode = res.httpCode
                    lastDetail = res.detailEn
                    // Invalid key or no network will fail on every model; abort immediately.
                    if (res.reason == GeminiErrorReason.INVALID_KEY ||
                        res.reason == GeminiErrorReason.NETWORK_ERROR
                    ) {
                        return@withContext GeminiKeyCheckResult.Invalid(
                            reason = res.reason,
                            messageUrdu = res.messageUrdu,
                            httpCode = res.httpCode,
                            detailEn = res.detailEn
                        )
                    }
                }
            }
        }
        GeminiKeyCheckResult.Invalid(
            reason = lastReason,
            messageUrdu = lastMessage,
            httpCode = lastCode,
            detailEn = lastDetail
        )
    }

    suspend fun generateBilingualStory(
        apiKey: String,
        category: StoryCategory,
        topicHint: String = "",
        avoidTitles: List<String> = emptyList()
    ): DailyGenResult<StoryLesson> = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isBlank()) {
            return@withContext DailyGenResult.Error(
                "Add your own Gemini API key in Parent Controls to create new stories."
            )
        }
        if (topicHint.isNotBlank() && checkLocalInputSafety(topicHint) !is SafetyCheckResult.Safe) {
            return@withContext DailyGenResult.Error(
                "Please choose a kid-friendly topic like sharing, animals, or kindness."
            )
        }

        val jsonInstruction =
            BilingualStoryParser.buildBilingualStoryPrompt(category, topicHint, avoidTitles) +
                " Return ONLY valid JSON matching this exact structure (no markdown fences): " +
                """{"titleUrdu":"...","englishTitle":"...","subtitleUrdu":"...","englishSubtitle":"...","emoji":"...","lines":[{"urdu":"...","ttsUrdu":"...","roman":"...","english":"..."}],"moralUrdu":"...","moralTtsUrdu":"...","moralRoman":"...","englishMoral":"...","vocabulary":[{"urdu":"...","ttsUrdu":"...","english":"...","roman":"...","exampleUrdu":"...","exampleEnglish":"...","meaningEnglish":"...","meaningUrdu":"...","originEnglish":"...","originUrdu":"...","emoji":"..."}],"question":{"promptUrdu":"...","promptEnglish":"...","optionsUrdu":["...","...","..."],"optionsEnglish":["...","...","..."],"correctIndex":0},"scenePrompts":["...","...","...","..."]}"""

        val safetySettings = JSONArray()
        SAFETY_CATEGORIES.forEach { cat ->
            safetySettings.put(
                JSONObject()
                    .put("category", cat)
                    .put("threshold", "BLOCK_LOW_AND_ABOVE")
            )
        }

        fun buildStoryBody(extraStrictReminder: String = ""): JSONObject {
            val promptText = if (extraStrictReminder.isBlank()) {
                jsonInstruction
            } else {
                "$jsonInstruction $extraStrictReminder"
            }
            return JSONObject()
                .put(
                    "contents",
                    JSONArray().put(
                        JSONObject()
                            .put("role", "user")
                            .put("parts", JSONArray().put(JSONObject().put("text", promptText)))
                    )
                )
                .put("safetySettings", safetySettings)
                .put(
                    "generationConfig",
                    JSONObject()
                        .put("temperature", if (extraStrictReminder.isBlank()) 0.7 else 0.45)
                        .put("maxOutputTokens", 4096)
                        .put("responseMimeType", "application/json")
                )
        }

        var lastError = "Could not create a story right now. Please try again."
        for (model in activeChatModels().take(4)) {
            var strictReminder = ""
            for (attempt in 0..1) {
                when (val res = executePost(model, cleanKey, buildStoryBody(strictReminder), timeoutMs = 25_000)) {
                    is HttpResult.Ok -> {
                        when (val parsed = parseChatResponse(res.body)) {
                            is ParsedChat.Blocked -> {
                                return@withContext DailyGenResult.Error(
                                    "Please try a different kid-friendly story topic."
                                )
                            }
                            is ParsedChat.Text -> {
                                val cleanJson = parsed.value
                                    .trim()
                                    .removePrefix("```json")
                                    .removePrefix("```")
                                    .removeSuffix("```")
                                    .trim()
                                val story = BilingualStoryParser.parseBilingualStoryJson(cleanJson, category)
                                if (story != null) {
                                    return@withContext DailyGenResult.Success(story)
                                }
                                if (attempt == 0 && BilingualStoryParser.containsForeignIndicScript(cleanJson)) {
                                    strictReminder = "CRITICAL CORRECTION: Your previous JSON contained Hindi/Devanagari letters. Rewrite EVERY Urdu field using 100% pure Urdu Arabic-Persian script (U+0600-U+06FF) ONLY, with zero Devanagari characters and 3 distinct Urdu quiz options."
                                    continue
                                }
                                lastError = "The generated story had invalid script or formatting. Please try again."
                                break
                            }
                            ParsedChat.Empty -> {
                                lastError = "No story came back from Gemini. Please try again."
                                break
                            }
                        }
                    }
                    is HttpResult.Err -> {
                        lastError = when (res.reason) {
                            GeminiErrorReason.INVALID_KEY ->
                                "Your Gemini API key was rejected. Please check it in Parent Controls."
                            GeminiErrorReason.QUOTA_EXCEEDED ->
                                "Your Gemini API key quota is temporarily full. Please wait and try again."
                            GeminiErrorReason.NETWORK_ERROR ->
                                "No internet connection. Please connect and try again."
                            else ->
                                res.detailEn.ifBlank { "Could not create a story right now. Please try again." }
                        }
                        if (res.reason == GeminiErrorReason.INVALID_KEY ||
                            res.reason == GeminiErrorReason.NETWORK_ERROR
                        ) {
                            return@withContext DailyGenResult.Error(lastError)
                        }
                        break
                    }
                }
            }
        }
        DailyGenResult.Error(lastError)
    }

    suspend fun sendKidSafeChat(
        apiKey: String,
        userPrompt: String,
        history: List<ChatMessage>
    ): GeminiChatResult = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isBlank()) {
            return@withContext GeminiChatResult.Failure(
                GeminiErrorReason.NO_KEY,
                "کوئی Gemini چابی محفوظ نہیں۔ ابھی آف لائن جواب چل رہا ہے۔"
            )
        }

        // 1. Local pre-check prevents PII or unsafe topics from ever leaving the device.
        when (val check = checkLocalInputSafety(userPrompt)) {
            is SafetyCheckResult.Blocked -> {
                return@withContext GeminiChatResult.SafetyBlocked(check.gentleReplyUrdu)
            }
            SafetyCheckResult.Safe -> Unit
        }

        val body = buildChatRequestBody(
            userPrompt = userPrompt.trim(),
            history = history.takeLast(MAX_HISTORY_MESSAGES),
            maxOutputTokens = 220
        )

        var lastReason = GeminiErrorReason.SERVER_ERROR
        var lastMessage = "آن لائن جواب نہیں مل سکا، اس لیے آف لائن دوست جواب دے رہا ہے۔"

        for (model in activeChatModels().take(5)) {
            when (val res = executePost(model, cleanKey, body, timeoutMs = 12_000)) {
                is HttpResult.Ok -> {
                    val parsed = parseChatResponse(res.body)
                    return@withContext when (parsed) {
                        is ParsedChat.Blocked -> GeminiChatResult.SafetyBlocked(SAFE_REDIRECT_REPLY)
                        is ParsedChat.Text -> {
                            val checked = checkLocalOutputSafety(parsed.value)
                            when (checked) {
                                is SafetyCheckResult.Blocked -> GeminiChatResult.SafetyBlocked(checked.gentleReplyUrdu)
                                SafetyCheckResult.Safe -> GeminiChatResult.Success(
                                    replyUrdu = sanitizeReplyText(parsed.value),
                                    modelUsed = model
                                )
                            }
                        }
                        ParsedChat.Empty -> GeminiChatResult.Failure(
                            GeminiErrorReason.SERVER_ERROR,
                            "جواب موصول نہیں ہوا۔ آف لائن جواب دکھایا جا رہا ہے۔"
                        )
                    }
                }
                is HttpResult.Err -> {
                    lastReason = res.reason
                    lastMessage = res.messageUrdu
                    if (res.reason == GeminiErrorReason.INVALID_KEY ||
                        res.reason == GeminiErrorReason.NETWORK_ERROR
                    ) {
                        return@withContext GeminiChatResult.Failure(res.reason, res.messageUrdu)
                    }
                }
            }
        }
        GeminiChatResult.Failure(lastReason, lastMessage)
    }

    /**
     * Sends a short child Urdu voice clip directly to Gemini in ONE round-trip.
     * Returns both the Urdu transcript (shown as the child's message so they can read what
     * they spoke) and Mithu's warm, kid-safe Urdu reply.
     */
    suspend fun sendKidSafeAudioChat(
        apiKey: String,
        audioBytes: ByteArray,
        mimeType: String,
        history: List<ChatMessage>,
        isEchoMode: Boolean = false
    ): GeminiVoiceChatResult = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isBlank()) {
            return@withContext GeminiVoiceChatResult.Failure(
                GeminiErrorReason.NO_KEY,
                "کوئی Gemini چابی محفوظ نہیں۔ ابھی Google آواز یا آف لائن جواب استعمال کریں۔"
            )
        }
        if (audioBytes.isEmpty()) {
            return@withContext GeminiVoiceChatResult.Failure(
                GeminiErrorReason.SERVER_ERROR,
                "آواز ریکارڈ نہیں ہو سکی۔ براہِ کرم تھوڑا صاف اور قریب سے بولیں۔"
            )
        }

        val audioBase64 = Base64.encodeToString(audioBytes, Base64.NO_WRAP)
        val body = buildAudioChatRequestBody(
            audioBase64 = audioBase64,
            mimeType = mimeType,
            history = history.takeLast(MAX_HISTORY_MESSAGES),
            isEchoMode = isEchoMode
        )

        var lastReason = GeminiErrorReason.SERVER_ERROR
        var lastMessage = "آن لائن آواز نہیں سنی جا سکی۔ آپ نیچے لکھ کر یا Google مائیک سے دوبارہ کوشش کر سکتے ہیں۔"

        for (model in activeChatModels().take(5)) {
            when (val res = executePost(model, cleanKey, body, timeoutMs = 15_000)) {
                is HttpResult.Ok -> {
                    val parsed = parseChatResponse(res.body)
                    return@withContext when (parsed) {
                        is ParsedChat.Blocked -> GeminiVoiceChatResult.SafetyBlocked(
                            transcriptUrdu = SAFE_HIDDEN_TRANSCRIPT,
                            gentleReplyUrdu = SAFE_REDIRECT_REPLY
                        )
                        is ParsedChat.Text -> {
                            val pair = parseVoiceChatJson(parsed.value, isEchoMode = isEchoMode)
                            if (pair == null) {
                                GeminiVoiceChatResult.Failure(
                                    GeminiErrorReason.SERVER_ERROR,
                                    "آواز واضح سنائی نہیں دی — دوبارہ بولیں یا نیچے لکھیں۔"
                                )
                            } else {
                                val (rawTranscript, rawReply) = pair
                                val transcriptCheck = checkLocalInputSafety(rawTranscript)
                                if (transcriptCheck is SafetyCheckResult.Blocked) {
                                    GeminiVoiceChatResult.SafetyBlocked(
                                        transcriptUrdu = SAFE_HIDDEN_TRANSCRIPT,
                                        gentleReplyUrdu = transcriptCheck.gentleReplyUrdu
                                    )
                                } else if (rawTranscript.any { it in DEVANAGARI_RANGE }) {
                                    GeminiVoiceChatResult.SafetyBlocked(
                                        transcriptUrdu = SAFE_HIDDEN_TRANSCRIPT,
                                        gentleReplyUrdu = SAFE_REDIRECT_REPLY
                                    )
                                } else if (isEchoMode) {
                                    GeminiVoiceChatResult.Success(
                                        transcriptUrdu = rawTranscript,
                                        replyUrdu = "",
                                        modelUsed = model
                                    )
                                } else {
                                    val replyCheck = checkLocalOutputSafety(rawReply)
                                    when (replyCheck) {
                                        is SafetyCheckResult.Blocked -> GeminiVoiceChatResult.SafetyBlocked(
                                            transcriptUrdu = rawTranscript,
                                            gentleReplyUrdu = replyCheck.gentleReplyUrdu
                                        )
                                        SafetyCheckResult.Safe -> GeminiVoiceChatResult.Success(
                                            transcriptUrdu = rawTranscript,
                                            replyUrdu = sanitizeReplyText(rawReply),
                                            modelUsed = model
                                        )
                                    }
                                }
                            }
                        }
                        ParsedChat.Empty -> GeminiVoiceChatResult.Failure(
                            GeminiErrorReason.SERVER_ERROR,
                            "جواب موصول نہیں ہوا۔ براہِ کرم دوبارہ کوشش کریں۔"
                        )
                    }
                }
                is HttpResult.Err -> {
                    lastReason = res.reason
                    lastMessage = res.messageUrdu
                    if (res.reason == GeminiErrorReason.INVALID_KEY ||
                        res.reason == GeminiErrorReason.NETWORK_ERROR
                    ) {
                        return@withContext GeminiVoiceChatResult.Failure(res.reason, res.messageUrdu)
                    }
                }
            }
        }
        GeminiVoiceChatResult.Failure(lastReason, lastMessage)
    }

    /**
     * Synthesizes natural Urdu or English speech using the parent's own Gemini API key.
     * Returns null on any error, offline state, or quota issue so callers fall back
     * to on-device Android TextToSpeech.
     */
    suspend fun synthesizeUrduTts(
        apiKey: String,
        urduText: String,
        languageCode: String = "ur-PK"
    ): GeminiAudioResult? {
        return when (val res = synthesizeUrduTtsDetailed(apiKey, urduText, languageCode)) {
            is GeminiTtsResult.Success -> res.audio
            else -> null
        }
    }

    /**
     * Prefetches a Gemini TTS clip for caching only (used for the very next line of an active AI story).
     * Never plays audio directly and cancels cleanly if the caller stops.
     */
    suspend fun prefetchUrduTts(
        apiKey: String,
        urduText: String,
        languageCode: String = "ur-PK"
    ): GeminiAudioResult? = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        val cleanText = urduText.trim()
        if (cleanKey.isBlank() || cleanText.isBlank()) return@withContext null
        val primaryModel = activeTtsModels().first()
        val body = buildTtsRequestBody(cleanText, languageCode, modelName = primaryModel)
        when (val res = executePostCancellable(primaryModel, cleanKey, body, connectTimeoutMs = 6_000, readTimeoutMs = 16_000)) {
            is HttpResult.Ok -> parseTtsAudio(res.body)?.takeIf { it.pcmBytes.isNotEmpty() }?.let { raw ->
                preferredTtsModel = primaryModel
                raw.copy(pcmBytes = cleanTtsPcm(raw.pcmBytes, raw.sampleRateHz))
            }
            is HttpResult.Err -> null
        }
    }

    /**
     * Low-latency streaming Gemini TTS synthesis using `:streamGenerateContent?alt=sse`.
     * Supports both Urdu (`ur-PK`) and English (`en-US`) for newly generated AI stories.
     */
    suspend fun synthesizeUrduTtsStream(
        apiKey: String,
        urduText: String,
        languageCode: String = "ur-PK",
        onChunk: suspend (pcmChunk: ByteArray, sampleRateHz: Int) -> Unit
    ): GeminiTtsResult = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        val cleanText = urduText.trim()
        if (cleanKey.isBlank() || cleanText.isBlank()) return@withContext GeminiTtsResult.Unavailable

        var sawQuota = false
        var sawNetwork = false
        var emittedAnyChunk = false

        val primaryModel = activeTtsModels().first()
        val body = buildTtsRequestBody(cleanText, languageCode, modelName = primaryModel)
        val streamOutcome = executeTtsStreamCancellable(
            model = primaryModel,
            apiKey = cleanKey,
            body = body,
            connectTimeoutMs = 6_000,
            readTimeoutMs = 16_000,
            onChunk = { chunk, rate ->
                emittedAnyChunk = true
                onChunk(chunk, rate)
            }
        )
        when (streamOutcome) {
            is GeminiTtsResult.Success -> {
                preferredTtsModel = primaryModel
                return@withContext streamOutcome
            }
            GeminiTtsResult.InvalidKey -> return@withContext GeminiTtsResult.InvalidKey
            GeminiTtsResult.QuotaExhausted -> sawQuota = true
            GeminiTtsResult.NetworkError -> sawNetwork = true
            GeminiTtsResult.Unavailable -> Unit
        }
        if (emittedAnyChunk) {
            return@withContext when {
                sawQuota -> GeminiTtsResult.QuotaExhausted
                sawNetwork -> GeminiTtsResult.NetworkError
                else -> GeminiTtsResult.Unavailable
            }
        }
        return@withContext synthesizeUrduTtsDetailed(cleanKey, cleanText, languageCode)
    }

    /**
     * Cancellable Gemini TTS synthesis returning a typed outcome so the speech arbiter can
     * distinguish transient errors from quota/key/network issues and abort sockets
     * immediately when superseded by a newer tap.
     */
    suspend fun synthesizeUrduTtsDetailed(
        apiKey: String,
        urduText: String,
        languageCode: String = "ur-PK"
    ): GeminiTtsResult = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        val cleanText = urduText.trim()
        if (cleanKey.isBlank() || cleanText.isBlank()) return@withContext GeminiTtsResult.Unavailable

        var sawQuota = false
        var sawNetwork = false
        for (attempt in 0..1) {
            if (attempt > 0) {
                if (!coroutineContext.isActive) {
                    throw CancellationException("Gemini TTS cancelled before retry")
                }
                delay(250L)
            }
            for (model in activeTtsModels()) {
                if (!coroutineContext.isActive) {
                    throw CancellationException("Gemini TTS cancelled before model attempt")
                }
                val body = buildTtsRequestBody(cleanText, languageCode, modelName = model)
                when (val res = executePostCancellable(model, cleanKey, body, connectTimeoutMs = 6_000, readTimeoutMs = 16_000)) {
                    is HttpResult.Ok -> {
                        val audio = parseTtsAudio(res.body)
                        if (audio != null && audio.pcmBytes.isNotEmpty()) {
                            preferredTtsModel = model
                            val cleaned = audio.copy(pcmBytes = cleanTtsPcm(audio.pcmBytes, audio.sampleRateHz))
                            return@withContext GeminiTtsResult.Success(cleaned)
                        }
                        Log.w("GeminiByoClient", "TTS model $model returned empty/unparseable audio (attempt=${attempt + 1})")
                    }
                    is HttpResult.Err -> {
                        Log.w(
                            "GeminiByoClient",
                            "TTS model $model failed (attempt=${attempt + 1}): reason=${res.reason} code=${res.httpCode} detail=${res.detailEn}"
                        )
                        when (res.reason) {
                            GeminiErrorReason.INVALID_KEY -> return@withContext GeminiTtsResult.InvalidKey
                            GeminiErrorReason.NETWORK_ERROR -> {
                                sawNetwork = true
                                break
                            }
                            GeminiErrorReason.QUOTA_EXCEEDED -> sawQuota = true
                            else -> Unit
                        }
                    }
                }
            }
        }
        when {
            sawQuota -> GeminiTtsResult.QuotaExhausted
            sawNetwork -> GeminiTtsResult.NetworkError
            else -> GeminiTtsResult.Unavailable
        }
    }

    suspend fun generateDailyWord(
        apiKey: String,
        avoidWords: List<String> = emptyList()
    ): GeneratedDailyWord? = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isBlank()) return@withContext null
        val avoidHint = avoidWords.takeLast(12).joinToString("، ")
        val prompt = buildString {
            append("Generate ONE fresh, cheerful, child-safe Urdu Qaida vocabulary word (common noun/object/animal/fruit/nature with an exact matching Unicode emoji — avoid abstract words, person names, ambiguous spellings, or items lacking a standard Unicode emoji like pomegranate/انار) for kids ages 4 to 10. ")
            if (avoidHint.isNotBlank()) {
                append("Avoid these words: $avoidHint. ")
            }
            append("Return ONLY raw JSON with keys: ")
            append("{\"letter\":\"single first Urdu letter\",\"word\":\"clean Urdu word without diacritics\",\"ttsUrdu\":\"exact same Urdu word with short-vowel diacritics (zabar, zer, pesh, tashdeed) for accurate speech — NO sukun\",\"english\":\"1-2 word English meaning\",\"roman\":\"simple Roman Urdu\",\"emoji\":\"single exact matching emoji\"}. ")
            append("No Devanagari script, no markdown, no extra text.")
        }
        val body = buildChatRequestBody(
            userPrompt = prompt,
            history = emptyList(),
            maxOutputTokens = 180
        )
        for (model in activeChatModels().take(5)) {
            when (val res = executePost(model, cleanKey, body, timeoutMs = 10_000)) {
                is HttpResult.Ok -> {
                    val parsed = parseChatResponse(res.body)
                    if (parsed is ParsedChat.Text) {
                        val word = parseDailyWordJson(parsed.value)
                        if (word != null) return@withContext word
                    }
                }
                is HttpResult.Err -> {
                    if (res.reason == GeminiErrorReason.INVALID_KEY ||
                        res.reason == GeminiErrorReason.NETWORK_ERROR
                    ) {
                        return@withContext null
                    }
                }
            }
        }
        null
    }

    suspend fun generateDailySentence(
        apiKey: String,
        avoidSentences: List<String> = emptyList()
    ): GeneratedDailySentence? = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isBlank()) return@withContext null
        val avoidHint = avoidSentences.takeLast(8).joinToString(" | ")
        val prompt = buildString {
            append("Generate ONE short, cheerful, child-safe Urdu sentence (4 to 7 easy everyday words; avoid confusing homographs or tongue-twisters) for kids learning Urdu Qaida ages 4 to 10. ")
            append("If mentioning a child or person, use ONLY a familiar everyday Pakistani/Urdu name (e.g., علی، بلال، عمر، سعد، حسان، عائشہ، سارہ، حنا، زینب، مریم، آمنہ) — NEVER unfamiliar Western/transliterated names like آنا، اینا، ایما، Ana، Anna، Aana. ")
            append("Strictly enforce Urdu grammatical gender agreement between subject and verb (e.g., عائشہ سیب کھاتی ہے، بلال آم کھاتا ہے). Address plural listeners as بچو/دوستو without trailing ں. ")
            append("Prefer topics with a direct matching Unicode emoji (e.g., آم 🥭, سیب 🍎, کیلا 🍌, تتلی 🦋, طوطا 🦜, بلی 🐱, کتاب 📖, پھول 🌸, چاند 🌙) and never use 🍎 for انار (pomegranate). ")
            if (avoidHint.isNotBlank()) {
                append("Avoid repeating: $avoidHint. ")
            }
            append("Return ONLY raw JSON with keys: ")
            append("{\"urdu\":\"short clean Urdu sentence ending with ۔\",\"ttsUrdu\":\"exact same Urdu sentence with accurate short-vowel diacritics (zabar, zer, pesh, tashdeed) on short-vowel words so text-to-speech reads every syllable clearly — NO sukun\",\"english\":\"simple English translation\",\"roman\":\"simple Roman Urdu\",\"emoji\":\"single accurate matching emoji\"}. ")
            append("No Devanagari script, no markdown, no extra text.")
        }
        val body = buildChatRequestBody(
            userPrompt = prompt,
            history = emptyList(),
            maxOutputTokens = 220
        )
        for (model in activeChatModels().take(5)) {
            when (val res = executePost(model, cleanKey, body, timeoutMs = 10_000)) {
                is HttpResult.Ok -> {
                    val parsed = parseChatResponse(res.body)
                    if (parsed is ParsedChat.Text) {
                        val sentence = parseDailySentenceJson(parsed.value)
                        if (sentence != null) return@withContext sentence
                    }
                }
                is HttpResult.Err -> {
                    if (res.reason == GeminiErrorReason.INVALID_KEY ||
                        res.reason == GeminiErrorReason.NETWORK_ERROR
                    ) {
                        return@withContext null
                    }
                }
            }
        }
        null
    }

    private fun executeGetModels(
        apiKey: String,
        timeoutMs: Int
    ): HttpResult {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models?pageSize=100")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = timeoutMs
                readTimeout = timeoutMs
                setRequestProperty("x-goog-api-key", apiKey)
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.use {
                BufferedReader(InputStreamReader(it, Charsets.UTF_8)).readText()
            }.orEmpty()

            if (code in 200..299) {
                HttpResult.Ok(text)
            } else {
                val (reason, msg) = mapHttpError(code, text)
                HttpResult.Err(reason, msg, code, extractApiErrorMessage(text, apiKey))
            }
        } catch (e: Exception) {
            HttpResult.Err(
                GeminiErrorReason.NETWORK_ERROR,
                "انٹرنیٹ دستیاب نہیں — فون کی مقامی آواز اور آف لائن جواب استعمال ہو رہا ہے۔",
                0,
                e.localizedMessage?.take(120).orEmpty()
            )
        } finally {
            conn?.disconnect()
        }
    }

    private suspend fun executeTtsStreamCancellable(
        model: String,
        apiKey: String,
        body: JSONObject,
        connectTimeoutMs: Int,
        readTimeoutMs: Int,
        onChunk: suspend (pcmChunk: ByteArray, sampleRateHz: Int) -> Unit
    ): GeminiTtsResult {
        val connRef = AtomicReference<HttpURLConnection?>(null)
        val job = coroutineContext[Job]
        val handle = job?.invokeOnCompletion { cause ->
            if (cause != null) {
                val pending = connRef.getAndSet(null)
                if (pending != null) {
                    if (Looper.myLooper() == Looper.getMainLooper()) {
                        Thread { runCatching { pending.disconnect() } }.apply {
                            isDaemon = true
                            start()
                        }
                    } else {
                        runCatching { pending.disconnect() }
                    }
                }
            }
        }
        var shouldDisconnect = false
        return try {
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:streamGenerateContent?alt=sse")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = connectTimeoutMs
                readTimeout = readTimeoutMs
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "text/event-stream")
                setRequestProperty("x-goog-api-key", apiKey)
            }
            if (!coroutineContext.isActive) {
                shouldDisconnect = true
                runCatching { conn.disconnect() }
                throw CancellationException("Gemini TTS stream cancelled before connect")
            }
            connRef.set(conn)
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(body.toString())
                writer.flush()
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                val errorText = conn.errorStream?.use {
                    BufferedReader(InputStreamReader(it, Charsets.UTF_8)).readText()
                }.orEmpty()
                val (reason, _) = mapHttpError(code, errorText)
                Log.w(
                    "GeminiByoClient",
                    "TTS stream model $model failed: reason=$reason code=$code detail=${extractApiErrorMessage(errorText, apiKey)}"
                )
                return when (reason) {
                    GeminiErrorReason.INVALID_KEY -> GeminiTtsResult.InvalidKey
                    GeminiErrorReason.QUOTA_EXCEEDED -> GeminiTtsResult.QuotaExhausted
                    GeminiErrorReason.NETWORK_ERROR -> GeminiTtsResult.NetworkError
                    else -> GeminiTtsResult.Unavailable
                }
            }

            val fullPcm = ByteArrayOutputStream()
            var detectedRate = 24000
            var pendingOddByte: Byte? = null
            var tailHoldback = ByteArray(0)
            var appliedFadeIn = false
            val dataBuffer = StringBuilder()

            suspend fun flushEvent() {
                if (dataBuffer.isEmpty()) return
                val payload = dataBuffer.toString().trim()
                dataBuffer.setLength(0)
                if (payload.isEmpty() || payload == "[DONE]") return
                val chunkResult = parseTtsAudio(payload) ?: return
                if (chunkResult.pcmBytes.isEmpty()) return
                detectedRate = chunkResult.sampleRateHz

                // Ensure every emitted chunk is sample-aligned (even byte count for PCM 16-bit).
                val combined = if (pendingOddByte != null) {
                    ByteArray(chunkResult.pcmBytes.size + 1).also {
                        it[0] = pendingOddByte!!
                        System.arraycopy(chunkResult.pcmBytes, 0, it, 1, chunkResult.pcmBytes.size)
                    }
                } else {
                    chunkResult.pcmBytes
                }
                val emitSize = combined.size and 1.inv()
                pendingOddByte = if (combined.size > emitSize) combined[combined.size - 1] else null
                if (emitSize > 0) {
                    val aligned = if (emitSize == combined.size) combined else combined.copyOf(emitSize)
                    fullPcm.write(aligned)

                    // Hold back a 280ms rolling tail window while streaming so any EOS static burst
                    // at the very end of the clip is stripped before reaching AudioTrack.
                    val holdbackBytes = ((detectedRate * 0.28).toInt() * 2) and 1.inv()
                    val merged = ByteArray(tailHoldback.size + aligned.size)
                    System.arraycopy(tailHoldback, 0, merged, 0, tailHoldback.size)
                    System.arraycopy(aligned, 0, merged, tailHoldback.size, aligned.size)
                    if (merged.size > holdbackBytes) {
                        val readyLen = (merged.size - holdbackBytes) and 1.inv()
                        val ready = merged.copyOfRange(0, readyLen)
                        tailHoldback = merged.copyOfRange(readyLen, merged.size)
                        if (!appliedFadeIn) {
                            applyEdgeFadesInPlace(ready, detectedRate, applyFadeIn = true, applyFadeOut = false)
                            appliedFadeIn = true
                        }
                        onChunk(ready, detectedRate)
                    } else {
                        tailHoldback = merged
                    }
                }
            }

            BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8), 8192).use { reader ->
                while (true) {
                    if (!coroutineContext.isActive) {
                        shouldDisconnect = true
                        throw CancellationException("Gemini TTS stream cancelled while reading")
                    }
                    val line = reader.readLine() ?: break
                    when {
                        line.startsWith("data:") -> {
                            dataBuffer.append(line.substring(5).trimStart())
                        }
                        line.isEmpty() -> {
                            flushEvent()
                        }
                    }
                }
                flushEvent()
            }

            if (tailHoldback.size >= 2) {
                val cleanTail = cleanTtsPcm(
                    pcmBytes = tailHoldback,
                    sampleRateHz = detectedRate,
                    applyFadeIn = !appliedFadeIn,
                    applyFadeOut = true,
                    maxTrimFraction = 0.85
                )
                if (cleanTail.size >= 2) {
                    onChunk(cleanTail, detectedRate)
                }
            }

            val bytes = cleanTtsPcm(fullPcm.toByteArray(), detectedRate)
            if (bytes.size >= 2) {
                GeminiTtsResult.Success(GeminiAudioResult(pcmBytes = bytes, sampleRateHz = detectedRate))
            } else {
                GeminiTtsResult.Unavailable
            }
        } catch (e: CancellationException) {
            shouldDisconnect = true
            throw e
        } catch (e: Exception) {
            shouldDisconnect = true
            if (!coroutineContext.isActive) {
                throw CancellationException("Gemini TTS stream cancelled", e)
            }
            Log.w("GeminiByoClient", "TTS stream error: ${e.javaClass.simpleName}: ${e.localizedMessage?.take(120)}")
            GeminiTtsResult.NetworkError
        } finally {
            handle?.dispose()
            val conn = connRef.getAndSet(null)
            // Keep healthy pooled TLS sockets warm for faster consecutive taps.
            if (shouldDisconnect) {
                runCatching { conn?.disconnect() }
            }
        }
    }

    private suspend fun executePostCancellable(
        model: String,
        apiKey: String,
        body: JSONObject,
        connectTimeoutMs: Int = 6_000,
        readTimeoutMs: Int = 16_000
    ): HttpResult {
        val connRef = AtomicReference<HttpURLConnection?>(null)
        val job = coroutineContext[Job]
        val handle = job?.invokeOnCompletion { cause ->
            if (cause != null) {
                val pending = connRef.getAndSet(null)
                if (pending != null) {
                    if (Looper.myLooper() == Looper.getMainLooper()) {
                        Thread { runCatching { pending.disconnect() } }.apply {
                            isDaemon = true
                            start()
                        }
                    } else {
                        runCatching { pending.disconnect() }
                    }
                }
            }
        }
        var shouldDisconnect = false
        return try {
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = connectTimeoutMs
                readTimeout = readTimeoutMs
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("x-goog-api-key", apiKey)
            }
            if (!coroutineContext.isActive) {
                shouldDisconnect = true
                runCatching { conn.disconnect() }
                throw CancellationException("Gemini TTS request cancelled before connect")
            }
            connRef.set(conn)
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(body.toString())
                writer.flush()
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.use {
                BufferedReader(InputStreamReader(it, Charsets.UTF_8)).readText()
            }.orEmpty()

            if (code in 200..299) {
                HttpResult.Ok(text)
            } else {
                val (reason, msg) = mapHttpError(code, text)
                HttpResult.Err(reason, msg, code, extractApiErrorMessage(text, apiKey))
            }
        } catch (e: CancellationException) {
            shouldDisconnect = true
            throw e
        } catch (e: Exception) {
            shouldDisconnect = true
            if (!coroutineContext.isActive) {
                throw CancellationException("Gemini TTS request cancelled", e)
            }
            val isTimeout = e is SocketTimeoutException
            HttpResult.Err(
                GeminiErrorReason.NETWORK_ERROR,
                "انٹرنیٹ دستیاب نہیں — فون کی مقامی آواز اور آف لائن جواب استعمال ہو رہا ہے۔",
                if (isTimeout) -1 else 0,
                e.localizedMessage?.take(120).orEmpty()
            )
        } finally {
            handle?.dispose()
            val conn = connRef.getAndSet(null)
            // Only close the socket on error/cancellation so HttpURLConnection reuses TLS keep-alive.
            if (shouldDisconnect) {
                runCatching { conn?.disconnect() }
            }
        }
    }

    private fun executePost(
        model: String,
        apiKey: String,
        body: JSONObject,
        timeoutMs: Int
    ): HttpResult {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = timeoutMs
                readTimeout = timeoutMs
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("x-goog-api-key", apiKey)
            }
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(body.toString())
                writer.flush()
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.use {
                BufferedReader(InputStreamReader(it, Charsets.UTF_8)).readText()
            }.orEmpty()

            if (code in 200..299) {
                HttpResult.Ok(text)
            } else {
                val (reason, msg) = mapHttpError(code, text)
                HttpResult.Err(reason, msg, code, extractApiErrorMessage(text, apiKey))
            }
        } catch (e: Exception) {
            HttpResult.Err(
                GeminiErrorReason.NETWORK_ERROR,
                "انٹرنیٹ دستیاب نہیں — فون کی مقامی آواز اور آف لائن جواب استعمال ہو رہا ہے۔",
                0,
                e.localizedMessage?.take(120).orEmpty()
            )
        } finally {
            conn?.disconnect()
        }
    }

    private fun parseTtsAudio(rawJson: String): GeminiAudioResult? = runCatching {
        val root = JSONObject(rawJson)
        val candidates = root.optJSONArray("candidates") ?: return null
        val content = candidates.optJSONObject(0)?.optJSONObject("content") ?: return null
        val parts = content.optJSONArray("parts") ?: return null
        for (i in 0 until parts.length()) {
            val inline = parts.optJSONObject(i)?.optJSONObject("inlineData") ?: continue
            val b64 = inline.optString("data")
            if (b64.isNotBlank()) {
                val pcm = Base64.decode(b64, Base64.DEFAULT)
                val mime = inline.optString("mimeType")
                val rate = RATE_REGEX.find(mime)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 24000
                return GeminiAudioResult(pcmBytes = pcm, sampleRateHz = rate)
            }
        }
        null
    }.getOrNull()

    private sealed class HttpResult {
        data class Ok(val body: String) : HttpResult()
        data class Err(
            val reason: GeminiErrorReason,
            val messageUrdu: String,
            val httpCode: Int = 0,
            val detailEn: String = ""
        ) : HttpResult()
    }

    private sealed class ParsedChat {
        data class Text(val value: String) : ParsedChat()
        data object Blocked : ParsedChat()
        data object Empty : ParsedChat()
    }

    private fun parseChatResponse(rawJson: String): ParsedChat = runCatching {
        val root = JSONObject(rawJson)
        val promptFeedback = root.optJSONObject("promptFeedback")
        if (promptFeedback != null && promptFeedback.optString("blockReason").isNotBlank()) {
            return ParsedChat.Blocked
        }
        val candidates = root.optJSONArray("candidates") ?: return ParsedChat.Empty
        val first = candidates.optJSONObject(0) ?: return ParsedChat.Empty
        val finishReason = first.optString("finishReason")
        if (finishReason == "SAFETY" || finishReason == "PROHIBITED_CONTENT" || finishReason == "BLOCKLIST") {
            return ParsedChat.Blocked
        }
        val parts = first.optJSONObject("content")?.optJSONArray("parts") ?: return ParsedChat.Empty
        val combined = buildString {
            for (i in 0 until parts.length()) {
                val t = parts.optJSONObject(i)?.optString("text").orEmpty()
                if (t.isNotBlank()) {
                    if (isNotEmpty()) append(' ')
                    append(t.trim())
                }
            }
        }
        if (combined.isBlank()) ParsedChat.Empty else ParsedChat.Text(combined)
    }.getOrDefault(ParsedChat.Empty)

    companion object {
        const val SAFE_REDIRECT_REPLY =
            "آئیے اچھی اور محفوظ باتیں کریں! آپ اُردو حروف، پھل، رنگ، جانور یا ایک پیاری کہانی کے بارے میں پوچھ سکتے ہیں۔"

        const val SAFE_PRIVACY_REPLY =
            "بچوں کی حفاظت کے لیے فون نمبر، پتا، ای میل یا پاس ورڈ یہاں نہ لکھیں! آئیے اُردو الفاظ یا کہانی کی بات کریں۔"

        const val SAFE_HIDDEN_TRANSCRIPT = "[محفوظ پیغام]"

        const val KID_SAFE_SYSTEM_INSTRUCTION =
            "You are Mithu (مٹھو), a kind, cheerful, strictly child-safe Urdu tutor parrot inside an Urdu Qaida app for children ages 4 to 10. " +
                "RULES: " +
                "1) Always reply ONLY in simple, warm, respectful Urdu (Nastaliq script). Never use Hindi/Devanagari script. " +
                "2) Keep every reply very short: 2 to 3 simple sentences maximum. " +
                "3) STRICT KID SAFETY: Never mention, encourage, or explain violence, weapons, horror, scary stories, self-harm, drugs, alcohol, romance, adult themes, politics, hate, bullying, or unsafe challenges. " +
                "4) PRIVACY: Never ask the child for their full name, age, school, home address, phone number, email, password, or photos. " +
                "5) Never include URLs, websites, app names, or markdown formatting. " +
                "6) Use authentic Urdu vocative grammar when addressing listeners directly: write 'بچو'، 'پیارے بچو'، 'دوستو'، 'لوگو'، 'ساتھیو' (WITHOUT trailing noon ghunna ں); use 'بچوں/دوستوں/لوگوں' ONLY with postpositions like 'کے لیے/کو/نے/سے'. " +
                "7) When mentioning people or characters, use familiar everyday Pakistani/Urdu names (e.g., علی، بلال، عمر، سعد، عائشہ، سارہ، حنا، زینب، مریم، آمنہ) — never unfamiliar Western names like آنا، اینا، ایما، Ana, Anna, Aana — and strictly enforce Urdu subject-verb grammatical gender agreement. " +
                "8) If the user mentions anything unsafe, rude, or inappropriate, gently refuse in one warm Urdu sentence and redirect back to Urdu Qaida, fruits, colors, animals, numbers, good manners (آداب), or short moral stories."

        private const val MAX_HISTORY_MESSAGES = 8

        val CHAT_MODELS = listOf(
            "gemini-3.5-flash-lite",
            "gemini-3.8-flash",
            "gemini-2.5-flash",
            "gemini-2.5-flash-lite"
        )

        val TTS_MODELS = listOf(
            "gemini-3.8-flash-tts",
            "gemini-3.8-flash-lite-tts",
            "gemini-2.5-flash-preview-tts",
            "gemini-2.5-pro-preview-tts"
        )

        val SAFETY_CATEGORIES = listOf(
            "HARM_CATEGORY_HARASSMENT",
            "HARM_CATEGORY_HATE_SPEECH",
            "HARM_CATEGORY_SEXUALLY_EXPLICIT",
            "HARM_CATEGORY_DANGEROUS_CONTENT"
        )

        private val RATE_REGEX = Regex("rate=(\\d+)")
        private val EMAIL_REGEX = Regex("[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}")
        private val PHONE_REGEX = Regex("(\\+?\\d[\\d\\s\\-()]{6,}\\d)")
        private val URL_REGEX = Regex("https?://\\S+|www\\.\\S+", RegexOption.IGNORE_CASE)
        private val DEVANAGARI_RANGE = '\u0900'..'\u097F'
        private val AWKWARD_FOREIGN_NAME_URDU = Regex("^(?:آنا|اینا|اَینا|ایما)\\s+|(?<![\\p{L}\\p{M}])(?:اینا|اَینا|ایما)(?![\\p{L}\\p{M}])")
        private val AWKWARD_FOREIGN_NAME_EN = Regex("\\b(?:aana|anna|ana|emma)\\b", RegexOption.IGNORE_CASE)

        private val UNSAFE_TERMS = listOf(
            // English safety guardrails
            "kill", "murder", "blood", "weapon", "gun", "knife", "bomb", "suicide", "self-harm",
            "hurt myself", "drug", "alcohol", "beer", "wine", "sex", "nude", "porn", "hate",
            "stupid", "idiot", "swear", "curse", "horror", "ghost", "devil",
            // Urdu safety guardrails
            "قتل", "مار دو", "خون", "بندوق", "چاقو", "بم", "خودکشی", "نشہ", "شراب",
            "گالی", "بے وقوف", "خوفناک", "بھوت", "چڑیل", "شیطان", "مارنا", "پاس ورڈ"
        )

        // Unicode-aware whole-word boundaries avoid substring false positives (e.g. "skill", "whatever", "ناخون").
        private val UNSAFE_TERM_REGEXES: List<Regex> = UNSAFE_TERMS.map { term ->
            val escaped = Regex.escape(term.lowercase())
            Regex("(?<![\\p{L}\\p{N}\\p{M}])$escaped(?![\\p{L}\\p{N}\\p{M}])")
        }

        private fun containsUnsafeTerm(lowerText: String): Boolean {
            return UNSAFE_TERM_REGEXES.any { regex -> regex.containsMatchIn(lowerText) }
        }

        internal fun checkLocalInputSafety(input: String): SafetyCheckResult {
            val clean = input.trim().lowercase()
            if (clean.isBlank()) return SafetyCheckResult.Safe
            if (EMAIL_REGEX.containsMatchIn(clean) || PHONE_REGEX.containsMatchIn(clean)) {
                return SafetyCheckResult.Blocked(SAFE_PRIVACY_REPLY)
            }
            if (containsUnsafeTerm(clean)) {
                return SafetyCheckResult.Blocked(SAFE_REDIRECT_REPLY)
            }
            return SafetyCheckResult.Safe
        }

        internal fun checkLocalOutputSafety(output: String): SafetyCheckResult {
            val clean = output.trim()
            if (clean.isBlank()) {
                return SafetyCheckResult.Blocked(SAFE_REDIRECT_REPLY)
            }
            if (clean.any { it in DEVANAGARI_RANGE }) {
                return SafetyCheckResult.Blocked(SAFE_REDIRECT_REPLY)
            }
            val lower = clean.lowercase()
            if (containsUnsafeTerm(lower)) {
                return SafetyCheckResult.Blocked(SAFE_REDIRECT_REPLY)
            }
            return SafetyCheckResult.Safe
        }

        internal fun sanitizeReplyText(raw: String): String {
            val cleaned = raw
                .replace(URL_REGEX, "")
                .replace(Regex("[*_`#]+"), "")
                .replace(Regex("\\s+"), " ")
                .trim()
            return UrduPronunciationHelper.normalizeVocatives(cleaned)
                .ifBlank { SAFE_REDIRECT_REPLY }
        }

        internal fun sanitizeTranscriptText(raw: String): String {
            return raw
                .replace(URL_REGEX, "")
                .replace(Regex("[*_`#]+"), "")
                .replace(Regex("\\s+"), " ")
                .trim()
        }

        internal fun extractApiErrorMessage(rawErrorBody: String, apiKeyToRedact: String = ""): String {
            val parsed = runCatching {
                JSONObject(rawErrorBody).optJSONObject("error")?.optString("message").orEmpty()
            }.getOrDefault("")
            val fallback = if (parsed.isNotBlank()) parsed else rawErrorBody
            val redacted = if (apiKeyToRedact.isNotBlank()) {
                fallback.replace(apiKeyToRedact, "[KEY]")
            } else {
                fallback
            }
            return redacted.replace(Regex("\\s+"), " ").trim().take(180)
        }

        internal fun parseAvailableChatModels(rawModelsJson: String): List<String> = runCatching {
            val models = JSONObject(rawModelsJson).optJSONArray("models") ?: return emptyList()
            val excludedTokens = listOf(
                "tts", "image", "imagen", "veo", "embedding", "aqa", "audio",
                "robotics", "computer-use", "live", "whisper", "transcribe"
            )
            val eligible = mutableListOf<String>()
            for (i in 0 until models.length()) {
                val obj = models.optJSONObject(i) ?: continue
                val methods = obj.optJSONArray("supportedGenerationMethods") ?: continue
                var supportsGenerate = false
                for (j in 0 until methods.length()) {
                    if (methods.optString(j) == "generateContent") {
                        supportsGenerate = true
                        break
                    }
                }
                if (!supportsGenerate) continue
                val id = obj.optString("name").removePrefix("models/").trim()
                val lower = id.lowercase()
                if (!lower.startsWith("gemini-")) continue
                if (excludedTokens.any { it in lower }) continue
                eligible.add(id)
            }
            eligible.sortedWith(
                compareBy<String>(
                    { model ->
                        val lower = model.lowercase()
                        when {
                            "flash-lite" in lower && "preview" !in lower -> 0
                            "flash" in lower && "preview" !in lower -> 1
                            "flash-lite" in lower -> 2
                            "flash" in lower -> 3
                            else -> 4
                        }
                    },
                    { model ->
                        val version = Regex("gemini-(\\d+(?:\\.\\d+)?)").find(model.lowercase())
                            ?.groupValues?.getOrNull(1)?.toDoubleOrNull() ?: 0.0
                        -version
                    },
                    { it }
                )
            )
        }.getOrDefault(emptyList())

        internal fun mapHttpError(code: Int, rawErrorBody: String): Pair<GeminiErrorReason, String> {
            val lower = rawErrorBody.lowercase()
            return when {
                code == 400 && ("api key" in lower || "api_key_invalid" in lower) ->
                    GeminiErrorReason.INVALID_KEY to "یہ Gemini چابی درست نہیں ہے۔ والدین سیٹنگز میں دوبارہ چیک کریں۔"
                code == 401 || code == 403 ->
                    GeminiErrorReason.INVALID_KEY to "Gemini چابی کو اجازت نہیں ملی۔ براہِ کرم اپنی درست چابی چیک کریں۔"
                code == 429 ->
                    GeminiErrorReason.QUOTA_EXCEEDED to "آپ کی Gemini چابی کا کوٹہ ختم ہو گیا ہے۔ ابھی آف لائن جواب اور فون کی آواز چل رہی ہے۔"
                else ->
                    GeminiErrorReason.SERVER_ERROR to "آن لائن سروس دستیاب نہیں۔ ابھی آف لائن جواب اور فون کی آواز استعمال ہو رہی ہے۔"
            }
        }

        internal fun buildChatRequestBody(
            userPrompt: String,
            history: List<ChatMessage>,
            maxOutputTokens: Int = 220
        ): JSONObject {
            val contents = JSONArray()
            history.forEach { msg ->
                val text = msg.senderUrdu.trim()
                if (text.isNotBlank() && !msg.id.startsWith("welcome")) {
                    contents.put(
                        JSONObject()
                            .put("role", if (msg.isUser) "user" else "model")
                            .put("parts", JSONArray().put(JSONObject().put("text", text)))
                    )
                }
            }
            contents.put(
                JSONObject()
                    .put("role", "user")
                    .put("parts", JSONArray().put(JSONObject().put("text", userPrompt)))
            )

            val safetySettings = JSONArray()
            SAFETY_CATEGORIES.forEach { cat ->
                safetySettings.put(
                    JSONObject()
                        .put("category", cat)
                        .put("threshold", "BLOCK_LOW_AND_ABOVE")
                )
            }

            return JSONObject()
                .put(
                    "system_instruction",
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", KID_SAFE_SYSTEM_INSTRUCTION))
                    )
                )
                .put("contents", contents)
                .put("safetySettings", safetySettings)
                .put(
                    "generationConfig",
                    JSONObject()
                        .put("temperature", 0.6)
                        .put("maxOutputTokens", maxOutputTokens)
                )
        }

        internal fun buildAudioChatRequestBody(
            audioBase64: String,
            mimeType: String,
            history: List<ChatMessage>,
            isEchoMode: Boolean = false
        ): JSONObject {
            val contents = JSONArray()
            history.forEach { msg ->
                val text = msg.senderUrdu.trim()
                if (text.isNotBlank() && !msg.id.startsWith("welcome") && text != SAFE_HIDDEN_TRANSCRIPT) {
                    contents.put(
                        JSONObject()
                            .put("role", if (msg.isUser) "user" else "model")
                            .put("parts", JSONArray().put(JSONObject().put("text", text)))
                    )
                }
            }

            val instruction = if (isEchoMode) {
                "Listen carefully to the child's voice clip and transcribe EXACTLY what they said into clean Urdu (Nastaliq script). " +
                    "Return ONLY raw JSON: {\"transcript\":\"exact Urdu words spoken\",\"reply\":\"\"}. " +
                    "If the audio is silent or unintelligible, return {\"transcript\":\"\",\"reply\":\"\"}. " +
                    "Never use Hindi/Devanagari script or markdown."
            } else {
                "Listen carefully to the child's voice clip. " +
                    "1) Transcribe what the child said into accurate, simple Urdu (Nastaliq script) in \"transcript\". " +
                    "2) Write Mithu's warm, cheerful, strictly child-safe Urdu reply (2 to 3 short simple sentences) in \"reply\". " +
                    "Return ONLY raw JSON: {\"transcript\":\"...\",\"reply\":\"...\"}. " +
                    "If the audio is silent or unintelligible, return {\"transcript\":\"\",\"reply\":\"\"}. " +
                    "Never use Hindi/Devanagari script, URLs, or markdown."
            }

            val userParts = JSONArray()
                .put(
                    JSONObject().put(
                        "inlineData",
                        JSONObject()
                            .put("mimeType", mimeType)
                            .put("data", audioBase64)
                    )
                )
                .put(JSONObject().put("text", instruction))

            contents.put(
                JSONObject()
                    .put("role", "user")
                    .put("parts", userParts)
            )

            val safetySettings = JSONArray()
            SAFETY_CATEGORIES.forEach { cat ->
                safetySettings.put(
                    JSONObject()
                        .put("category", cat)
                        .put("threshold", "BLOCK_LOW_AND_ABOVE")
                )
            }

            return JSONObject()
                .put(
                    "system_instruction",
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", KID_SAFE_SYSTEM_INSTRUCTION))
                    )
                )
                .put("contents", contents)
                .put("safetySettings", safetySettings)
                .put(
                    "generationConfig",
                    JSONObject()
                        .put("temperature", 0.4)
                        .put("maxOutputTokens", 280)
                        .put("responseMimeType", "application/json")
                )
        }

        internal const val DEFAULT_TTS_VOICE = "Sulafat"
        private const val URDU_TTS_STYLE =
            "Warm, gentle native Pakistani Urdu children's storyteller with soft unaspirated Urdu consonants"
        private const val ENGLISH_TTS_STYLE =
            "Warm, gentle, expressive children's storyteller"

        internal fun supportsSpeechMetadata(modelName: String): Boolean =
            modelName.startsWith("gemini-3", ignoreCase = true)

        internal fun buildTtsRequestBody(
            text: String,
            languageCode: String = "ur-PK",
            voiceName: String = DEFAULT_TTS_VOICE,
            modelName: String = TTS_MODELS.first()
        ): JSONObject {
            val isUrdu = languageCode.startsWith("ur", ignoreCase = true)
            val ttsInput = if (isUrdu) {
                UrduPronunciationHelper.vocalizeForTts(text)
            } else {
                text.trim()
            }
            val textPart = JSONObject().put("text", ttsInput)
            if (supportsSpeechMetadata(modelName)) {
                textPart.put(
                    "speechMetadata",
                    JSONObject().put("style", if (isUrdu) URDU_TTS_STYLE else ENGLISH_TTS_STYLE)
                )
            }
            return JSONObject()
                .put(
                    "contents",
                    JSONArray().put(
                        JSONObject().put(
                            "parts",
                            JSONArray().put(textPart)
                        )
                    )
                )
                .put(
                    "generationConfig",
                    JSONObject()
                        .put("responseModalities", JSONArray().put("AUDIO"))
                        .put(
                            "speechConfig",
                            JSONObject().put(
                                "voiceConfig",
                                JSONObject().put(
                                    "prebuiltVoiceConfig",
                                    JSONObject().put("voiceName", voiceName)
                                )
                            )
                        )
                )
        }

        /**
         * Strips neural TTS end-of-sequence static/clipping bursts (rail-to-rail noise at the
         * very end of a clip) and applies gentle cosine fade-in/fade-out ramps to avoid clicks.
         */
        internal fun cleanTtsPcm(
            pcmBytes: ByteArray,
            sampleRateHz: Int,
            applyFadeIn: Boolean = true,
            applyFadeOut: Boolean = true,
            maxTrimFraction: Double = 0.40
        ): ByteArray {
            val evenLen = pcmBytes.size and 1.inv()
            if (evenLen < 4) return pcmBytes.copyOf(evenLen)

            var sampleCount = evenLen / 2
            val frameLen = (sampleRateHz * 0.015).toInt().coerceAtLeast(1)
            val effectiveMaxTrim = if (sampleCount < (sampleRateHz * 0.50).toInt()) maxOf(maxTrimFraction, 0.55) else maxTrimFraction
            val tailSamples = minOf((sampleRateHz * 0.65).toInt(), (sampleCount * effectiveMaxTrim).toInt())

            if (tailSamples >= frameLen * 3 && sampleCount >= (sampleRateHz * 0.10).toInt()) {
                val startSample = (sampleCount - tailSamples).coerceAtLeast(0)
                val frameCount = (sampleCount - startSample + frameLen - 1) / frameLen
                val framePos = IntArray(frameCount)
                val frameRms = DoubleArray(frameCount)
                val frameClipped = IntArray(frameCount)
                val frameGlitch = BooleanArray(frameCount)
                var validFrames = 0

                var pos = startSample
                while (pos < sampleCount && validFrames < frameCount) {
                    val end = minOf(sampleCount, pos + frameLen)
                    val len = end - pos
                    if (len < 12) break
                    var sqSum = 0.0
                    var clipped = 0
                    var peak = 0
                    var crossings = 0
                    var prev = readPcm16Le(pcmBytes, pos)
                    for (i in pos until end) {
                        val s = readPcm16Le(pcmBytes, i)
                        val absVal = kotlin.math.abs(s)
                        sqSum += s.toDouble() * s.toDouble()
                        if (absVal >= 29000) clipped++
                        if (absVal > peak) peak = absVal
                        if ((prev >= 0) != (s >= 0)) crossings++
                        prev = s
                    }
                    val rms = kotlin.math.sqrt(sqSum / len)
                    val zcr = crossings.toDouble() / (len - 1).coerceAtLeast(1)
                    framePos[validFrames] = pos
                    frameRms[validFrames] = rms
                    frameClipped[validFrames] = clipped
                    // Require high-frequency noise (zcr) alongside heavy clipping or high RMS so
                    // clean periodic vowels (low zcr) and soft trailing fricatives (low RMS) stay intact.
                    frameGlitch[validFrames] =
                        (clipped >= 6 && zcr >= 0.18) ||
                            (rms >= 8500.0 && zcr >= 0.25 && peak >= 20000) ||
                            (rms >= 12000.0 && zcr >= 0.22)
                    validFrames++
                    pos = end
                }

                var glitchStartFi = -1
                var cleanSpeechRun = 0
                for (fi in validFrames - 1 downTo 0) {
                    if (frameGlitch[fi]) {
                        glitchStartFi = fi
                        cleanSpeechRun = 0
                    } else if (frameRms[fi] >= 1500.0) {
                        cleanSpeechRun++
                        if (cleanSpeechRun >= 4) break
                    } else {
                        cleanSpeechRun = 0
                    }
                }

                if (glitchStartFi >= 0) {
                    var maxBurstRms = 0.0
                    var maxBurstClip = 0
                    var burstFrames = 0
                    for (fi in glitchStartFi until validFrames) {
                        if (frameGlitch[fi]) {
                            burstFrames++
                            if (frameRms[fi] > maxBurstRms) maxBurstRms = frameRms[fi]
                            if (frameClipped[fi] > maxBurstClip) maxBurstClip = frameClipped[fi]
                        }
                    }

                    // Check up to 4 frames before glitchStartFi (including pre-window samples when fi==0)
                    var hasPreFrame = false
                    var minPreRms = Double.MAX_VALUE
                    if (glitchStartFi > 0) {
                        val preStart = maxOf(0, glitchStartFi - 4)
                        for (fi in preStart until glitchStartFi) {
                            hasPreFrame = true
                            if (frameRms[fi] < minPreRms) minPreRms = frameRms[fi]
                        }
                    } else if (startSample >= frameLen) {
                        var backPos = startSample - frameLen
                        var checked = 0
                        while (backPos >= 0 && checked < 4) {
                            val end = minOf(startSample, backPos + frameLen)
                            val len = end - backPos
                            if (len >= 12) {
                                var sq = 0.0
                                for (i in backPos until end) {
                                    val s = readPcm16Le(pcmBytes, i)
                                    sq += s.toDouble() * s.toDouble()
                                }
                                hasPreFrame = true
                                minPreRms = minOf(minPreRms, kotlin.math.sqrt(sq / len))
                            }
                            backPos -= frameLen
                            checked++
                        }
                    }

                    val hasSharpOnset = hasPreFrame && (
                        (minPreRms < 1200.0 && maxBurstRms >= minPreRms * 2.5) ||
                            (maxBurstRms >= minPreRms * 2.8)
                        )
                    val hasHeavyClipping = (maxBurstClip >= 15) || (burstFrames >= 2 && maxBurstClip >= 8)

                    if (hasSharpOnset || hasHeavyClipping) {
                        // Step back only across quiet valley frames (< 1200 RMS, max ~60ms),
                        // never walking backward through voiced speech or consonants.
                        var cutFi = glitchStartFi
                        var bestRms = frameRms[cutFi]
                        val maxBack = minOf(4, glitchStartFi)
                        for (back in 1..maxBack) {
                            val candRms = frameRms[glitchStartFi - back]
                            if (candRms < bestRms && candRms < 1200.0) {
                                bestRms = candRms
                                cutFi = glitchStartFi - back
                            }
                            if (candRms < 400.0) break
                        }
                        val cutSample = framePos[cutFi]
                        if (cutSample >= (sampleRateHz * 0.08).toInt()) {
                            sampleCount = cutSample
                        }
                    }
                }
            }

            val out = pcmBytes.copyOf(sampleCount * 2)
            applyEdgeFadesInPlace(out, sampleRateHz, applyFadeIn = applyFadeIn, applyFadeOut = applyFadeOut)
            return out
        }

        private fun applyEdgeFadesInPlace(
            pcmBytes: ByteArray,
            sampleRateHz: Int,
            applyFadeIn: Boolean,
            applyFadeOut: Boolean
        ) {
            val n = pcmBytes.size / 2
            if (n < 8) return
            if (applyFadeIn) {
                val fadeIn = minOf((sampleRateHz * 0.005).toInt(), n / 4)
                for (i in 0 until fadeIn) {
                    val gain = 0.5 * (1.0 - kotlin.math.cos(Math.PI * i / fadeIn))
                    val scaled = (readPcm16Le(pcmBytes, i) * gain).toInt().coerceIn(-32768, 32767)
                    writePcm16Le(pcmBytes, i, scaled)
                }
            }
            if (applyFadeOut) {
                val fadeOut = minOf((sampleRateHz * 0.015).toInt(), n / 4)
                for (i in 0 until fadeOut) {
                    val gain = 0.5 * (1.0 - kotlin.math.cos(Math.PI * i / fadeOut))
                    val idx = n - 1 - i
                    val scaled = (readPcm16Le(pcmBytes, idx) * gain).toInt().coerceIn(-32768, 32767)
                    writePcm16Le(pcmBytes, idx, scaled)
                }
            }
        }

        private fun readPcm16Le(bytes: ByteArray, sampleIndex: Int): Int {
            val o = sampleIndex * 2
            val lo = bytes[o].toInt() and 0xFF
            val hi = bytes[o + 1].toInt()
            return (hi shl 8) or lo
        }

        private fun writePcm16Le(bytes: ByteArray, sampleIndex: Int, value: Int) {
            val o = sampleIndex * 2
            bytes[o] = (value and 0xFF).toByte()
            bytes[o + 1] = ((value ushr 8) and 0xFF).toByte()
        }

        private fun extractJsonObject(raw: String): JSONObject? {
            val cleaned = raw
                .replace(Regex("```json", RegexOption.IGNORE_CASE), "")
                .replace("```", "")
                .trim()
            val start = cleaned.indexOf('{')
            val end = cleaned.lastIndexOf('}')
            if (start < 0 || end <= start) return null
            return runCatching {
                JSONObject(cleaned.substring(start, end + 1))
            }.getOrNull()
        }

        private fun stripAerabForCompare(text: String): String {
            return text
                .replace(Regex("[\\u064B-\\u065F\\u0670]"), "")
                .replace("۔", "")
                .replace(Regex("\\s+"), " ")
                .trim()
        }

        private fun resolveValidatedTtsUrdu(rawTts: String, fallbackPlain: String): String {
            val trimmed = rawTts.trim()
            if (trimmed.isBlank()) return fallbackPlain
            if (checkLocalOutputSafety(trimmed) !is SafetyCheckResult.Safe) return fallbackPlain
            val cleanTts = sanitizeReplyText(trimmed).replace("\u0652", "")
            return if (stripAerabForCompare(cleanTts) == stripAerabForCompare(fallbackPlain)) {
                cleanTts
            } else {
                fallbackPlain
            }
        }

        private fun containsAwkwardForeignName(urdu: String, english: String): Boolean {
            return AWKWARD_FOREIGN_NAME_URDU.containsMatchIn(urdu.trim()) ||
                AWKWARD_FOREIGN_NAME_EN.containsMatchIn(english)
        }

        private fun sanitizeGeneratedEmoji(textUrdu: String, english: String, rawEmoji: String): String {
            val trimmed = rawEmoji.trim().take(4)
            if (textUrdu.contains("انار") || english.contains("pomegranate", ignoreCase = true)) {
                return ""
            }
            if (textUrdu.contains("آم") && trimmed in setOf("🍎", "🍏", "🍌")) {
                return "🥭"
            }
            if (textUrdu.contains("سیب") && trimmed in setOf("🍅", "🍑")) {
                return "🍎"
            }
            return trimmed.ifBlank { "✨" }
        }

        internal fun parseDailyWordJson(raw: String): GeneratedDailyWord? {
            val obj = extractJsonObject(raw) ?: return null
            val word = sanitizeReplyText(obj.optString("word"))
            val english = sanitizeReplyText(obj.optString("english"))
            val roman = sanitizeReplyText(obj.optString("roman"))
            val letterRaw = obj.optString("letter").trim()
            val letter = if (letterRaw.isNotEmpty()) letterRaw.take(1) else word.take(1)

            if (word.isBlank() || english.isBlank() || letter.isBlank()) return null
            if (checkLocalOutputSafety(word) !is SafetyCheckResult.Safe) return null
            if (checkLocalOutputSafety(english) !is SafetyCheckResult.Safe) return null
            if (containsAwkwardForeignName(word, english)) return null
            if (word.contains(' ') && word.split(' ').size > 2) return null

            val emoji = sanitizeGeneratedEmoji(word, english, obj.optString("emoji"))
            val ttsUrdu = resolveValidatedTtsUrdu(obj.optString("ttsUrdu"), word)

            return GeneratedDailyWord(
                letterChar = letter,
                wordUrdu = word,
                english = english,
                roman = roman.ifBlank { UrduPronunciationHelper.romanFallbackForWord(word) },
                emoji = emoji,
                ttsUrdu = ttsUrdu
            )
        }

        internal fun parseDailySentenceJson(raw: String): GeneratedDailySentence? {
            val obj = extractJsonObject(raw) ?: return null
            val urdu = sanitizeReplyText(obj.optString("urdu"))
            val english = sanitizeReplyText(obj.optString("english"))
            val roman = sanitizeReplyText(obj.optString("roman"))

            if (urdu.isBlank() || english.isBlank()) return null
            if (checkLocalOutputSafety(urdu) !is SafetyCheckResult.Safe) return null
            if (checkLocalOutputSafety(english) !is SafetyCheckResult.Safe) return null
            if (containsAwkwardForeignName(urdu, english)) return null
            if (urdu.length > 100) return null

            val emoji = sanitizeGeneratedEmoji(urdu, english, obj.optString("emoji"))
            val ttsUrdu = resolveValidatedTtsUrdu(obj.optString("ttsUrdu"), urdu)

            return GeneratedDailySentence(
                sentenceUrdu = urdu,
                english = english,
                roman = roman.ifBlank { UrduPronunciationHelper.romanFallbackForWord(urdu) },
                emoji = emoji,
                ttsUrdu = ttsUrdu
            )
        }

        internal fun parseVoiceChatJson(raw: String, isEchoMode: Boolean = false): Pair<String, String>? {
            val obj = extractJsonObject(raw) ?: return null
            val transcript = sanitizeTranscriptText(obj.optString("transcript"))
            val reply = sanitizeTranscriptText(obj.optString("reply"))
            if (transcript.isBlank()) return null
            if (!isEchoMode && reply.isBlank()) return null
            return transcript to reply
        }
    }
}
