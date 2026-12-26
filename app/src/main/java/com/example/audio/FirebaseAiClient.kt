package com.example.audio

import android.util.Log
import com.example.data.StoryCategory
import com.example.data.StoryLesson
import com.example.data.StoryLine
import com.example.data.StoryQuestion
import com.example.data.StoryVocabWord
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.HarmBlockThreshold
import com.google.firebase.ai.type.HarmCategory
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.SafetySetting
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.SpeechConfig
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Voice
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "FirebaseAiClient"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TTS_MODEL = "gemini-3.1-flash-tts-preview"
private const val FALLBACK_TTS_MODEL = "gemini-3.8-flash-lite-tts"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val TTS_TIMEOUT_MS = 25_000L
private const val MAX_HISTORY_MESSAGES = 8
private const val MAX_INLINE_AUDIO_BYTES = 20 * 1024 * 1024
private val TTS_RATE_REGEX = Regex("rate=(\\d+)")

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

sealed class DailyGenResult<out T> {
    data class Success<T>(val value: T) : DailyGenResult<T>()
    data class Error(val messageUrdu: String) : DailyGenResult<Nothing>()
}

/**
 * Gemini client backed by Firebase AI Logic (`Firebase.ai`) with App Check attestation.
 * Requires no client-side API key.
 *
 * Uses `gemini-4-hydrogen` (ThinkingLevel.LOW) by default with automatic split-timeout
 * failover to `gemini-3.5-flash-lite` (ThinkingLevel.MINIMAL) on transient errors.
 */
class FirebaseAiClient {

    private val kidSafeSettings = listOf(
        SafetySetting(HarmCategory.HARASSMENT, HarmBlockThreshold.LOW_AND_ABOVE),
        SafetySetting(HarmCategory.HATE_SPEECH, HarmBlockThreshold.LOW_AND_ABOVE),
        SafetySetting(HarmCategory.SEXUALLY_EXPLICIT, HarmBlockThreshold.LOW_AND_ABOVE),
        SafetySetting(HarmCategory.DANGEROUS_CONTENT, HarmBlockThreshold.LOW_AND_ABOVE),
    )

    private val kidSafeSystemInstruction: Content by lazy {
        content { text(GeminiByoClient.KID_SAFE_SYSTEM_INSTRUCTION) }
    }

    private val dailyWordSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "letter" to Schema.string(description = "Single first Urdu letter of the word"),
                "word" to Schema.string(description = "Clean Urdu word without diacritics"),
                "ttsUrdu" to Schema.string(
                    description = "Exact same Urdu word with short-vowel diacritics (zabar, zer, pesh, tashdeed) for clear speech, no sukun"
                ),
                "english" to Schema.string(description = "1-2 word English meaning"),
                "roman" to Schema.string(description = "Simple Roman Urdu transliteration"),
                "emoji" to Schema.string(description = "Single exact matching Unicode emoji"),
            )
        )
    }

    private val dailySentenceSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "urdu" to Schema.string(description = "Short clean Urdu sentence ending with ۔"),
                "ttsUrdu" to Schema.string(
                    description = "Exact same Urdu sentence with short-vowel diacritics (zabar, zer, pesh, tashdeed) for clear speech, no sukun"
                ),
                "english" to Schema.string(description = "Simple English translation"),
                "roman" to Schema.string(description = "Simple Roman Urdu transliteration"),
                "emoji" to Schema.string(description = "Single accurate matching Unicode emoji"),
            )
        )
    }

    private val voiceChatSchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "transcript" to Schema.string(description = "Urdu Nastaliq transcript of what the child spoke"),
                "reply" to Schema.string(description = "Short warm kid-safe Urdu Nastaliq reply (2 sentences max)"),
            )
        )
    }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
                maxOutputTokens = 1024
            },
            safetySettings = kidSafeSettings,
            systemInstruction = kidSafeSystemInstruction,
        )

    private fun createJsonModel(
        modelName: String,
        level: ThinkingLevel,
        schema: Schema,
        includeSystemInstruction: Boolean = false,
    ): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            safetySettings = kidSafeSettings,
            systemInstruction = if (includeSystemInstruction) kidSafeSystemInstruction else null,
        )

    private val primaryChatModel by lazy { createChatModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackChatModel by lazy { createChatModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    private val primaryWordModel by lazy { createJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, dailyWordSchema) }
    private val fallbackWordModel by lazy { createJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, dailyWordSchema) }

    private val primarySentenceModel by lazy { createJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, dailySentenceSchema) }
    private val fallbackSentenceModel by lazy { createJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, dailySentenceSchema) }

    private val bilingualStorySchema: Schema by lazy {
        Schema.obj(
            properties = mapOf(
                "titleUrdu" to Schema.string(description = "Short warm Urdu title (2-4 words)"),
                "englishTitle" to Schema.string(description = "Short warm English title (2-5 words)"),
                "subtitleUrdu" to Schema.string(description = "Short Urdu theme label"),
                "englishSubtitle" to Schema.string(description = "Short English theme label"),
                "emoji" to Schema.string(description = "Single Unicode emoji matching the story"),
                "lines" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "urdu" to Schema.string(description = "One simple Urdu sentence ending with ۔ for a 6-year-old"),
                            "ttsUrdu" to Schema.string(description = "Exact same Urdu sentence with zabar/zer/pesh/tashdeed diacritics for clear speech, no sukun"),
                            "roman" to Schema.string(description = "Simple Roman Urdu transliteration"),
                            "english" to Schema.string(description = "Natural matching English sentence for a 6-year-old")
                        )
                    ),
                    description = "5 to 6 short bilingual story lines"
                ),
                "moralUrdu" to Schema.string(description = "One warm Urdu moral sentence ending with ۔"),
                "moralTtsUrdu" to Schema.string(description = "Exact same Urdu moral with short-vowel diacritics, no sukun"),
                "moralRoman" to Schema.string(description = "Simple Roman Urdu transliteration of moral"),
                "englishMoral" to Schema.string(description = "One warm English moral sentence"),
                "vocabulary" to Schema.array(
                    items = Schema.obj(
                        properties = mapOf(
                            "urdu" to Schema.string(description = "Single key Urdu word from the story"),
                            "ttsUrdu" to Schema.string(description = "Same Urdu word with short-vowel diacritics for pronunciation, no sukun"),
                            "english" to Schema.string(description = "Matching 1-word English word"),
                            "roman" to Schema.string(description = "Simple Roman Urdu pronunciation hint"),
                            "exampleUrdu" to Schema.string(description = "Very short Urdu example sentence using the word"),
                            "exampleEnglish" to Schema.string(description = "Short English example sentence using the word"),
                            "meaningEnglish" to Schema.string(description = "Simple 1-sentence meaning for a 6-year-old"),
                            "meaningUrdu" to Schema.string(description = "Simple 1-sentence Urdu meaning for a 6-year-old"),
                            "originEnglish" to Schema.string(description = "Simple kid-friendly word origin/etymology fact in 1 short sentence"),
                            "originUrdu" to Schema.string(description = "Simple kid-friendly Urdu word origin fact in 1 short sentence"),
                            "emoji" to Schema.string(description = "Single exact matching emoji")
                        )
                    ),
                    description = "4 to 5 new vocabulary words from the story"
                ),
                "question" to Schema.obj(
                    properties = mapOf(
                        "promptUrdu" to Schema.string(description = "Simple Urdu comprehension question ending with ؟"),
                        "promptEnglish" to Schema.string(description = "Matching English comprehension question"),
                        "optionsUrdu" to Schema.array(items = Schema.string(), description = "3 short Urdu answer choices"),
                        "optionsEnglish" to Schema.array(items = Schema.string(), description = "3 matching short English answer choices"),
                        "correctIndex" to Schema.integer(description = "0, 1, or 2 index of the correct answer")
                    )
                )
            )
        )
    }

    @OptIn(PublicPreviewAPI::class)
    private fun createTtsModel(modelName: String, voiceName: String): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.AUDIO)
                speechConfig = SpeechConfig(voice = Voice(voiceName))
            },
            safetySettings = kidSafeSettings,
        )

    private fun createStoryModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = bilingualStorySchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            safetySettings = kidSafeSettings,
            systemInstruction = kidSafeSystemInstruction,
        )

    private val primaryVoiceModel by lazy {
        createJsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, voiceChatSchema, includeSystemInstruction = true)
    }
    private val fallbackVoiceModel by lazy {
        createJsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, voiceChatSchema, includeSystemInstruction = true)
    }

    private val primaryStoryModel by lazy { createStoryModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackStoryModel by lazy { createStoryModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    private val primaryUrduTtsModel by lazy { createTtsModel(PRIMARY_TTS_MODEL, "Aoede") }
    private val fallbackUrduTtsModel by lazy { createTtsModel(FALLBACK_TTS_MODEL, "Aoede") }

    private val primaryEnglishTtsModel by lazy { createTtsModel(PRIMARY_TTS_MODEL, "Kore") }
    private val fallbackEnglishTtsModel by lazy { createTtsModel(FALLBACK_TTS_MODEL, "Kore") }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun buildHistory(history: List<ChatMessage>): List<Content> =
        history
            .filter { !it.isSafetyNotice && it.senderUrdu.isNotBlank() }
            .takeLast(MAX_HISTORY_MESSAGES)
            .map { msg ->
                content(if (msg.isUser) "user" else "model") {
                    text(msg.senderUrdu)
                }
            }

    private fun mapErrorMessage(e: Exception): String {
        val msg = e.localizedMessage?.trim().orEmpty()
        return when {
            e is TimeoutCancellationException ->
                "جواب آنے میں زیادہ وقت لگ گیا۔ براہِ کرم دوبارہ کوشش کریں۔"
            msg.isNotBlank() ->
                "Gemini سے جواب نہیں مل سکا: $msg"
            else ->
                "Gemini سے رابطہ نہیں ہو سکا۔ براہِ کرم دوبارہ کوشش کریں۔"
        }
    }

    suspend fun sendKidSafeChat(
        userPrompt: String,
        history: List<ChatMessage>
    ): GeminiChatResult {
        when (val check = GeminiByoClient.checkLocalInputSafety(userPrompt)) {
            is SafetyCheckResult.Blocked -> return GeminiChatResult.SafetyBlocked(check.gentleReplyUrdu)
            SafetyCheckResult.Safe -> Unit
        }

        val chatHistory = buildHistory(history)
        return try {
            val replyText = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
                val chat = model.startChat(history = chatHistory)
                val accumulated = StringBuilder()
                chat.sendMessageStream(userPrompt.trim()).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                    }
                }
                accumulated.toString()
            }.trim()

            if (replyText.isBlank()) {
                return GeminiChatResult.Failure(
                    GeminiErrorReason.SERVER_ERROR,
                    "Gemini سے خالی جواب ملا۔ براہِ کرم دوبارہ کوشش کریں۔"
                )
            }

            when (val checked = GeminiByoClient.checkLocalOutputSafety(replyText)) {
                is SafetyCheckResult.Blocked -> GeminiChatResult.SafetyBlocked(checked.gentleReplyUrdu)
                SafetyCheckResult.Safe -> GeminiChatResult.Success(
                    replyUrdu = GeminiByoClient.sanitizeReplyText(replyText),
                    modelUsed = PRIMARY_MODEL
                )
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Firebase AI chat timed out after fallback", e)
            GeminiChatResult.Failure(GeminiErrorReason.NETWORK_ERROR, mapErrorMessage(e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI chat failed", e)
            GeminiChatResult.Failure(GeminiErrorReason.SERVER_ERROR, mapErrorMessage(e))
        }
    }

    suspend fun sendKidSafeAudioChat(
        audioBytes: ByteArray,
        mimeType: String,
        history: List<ChatMessage>,
        isEchoMode: Boolean = false
    ): GeminiVoiceChatResult {
        if (audioBytes.isEmpty()) {
            return GeminiVoiceChatResult.Failure(
                GeminiErrorReason.SERVER_ERROR,
                "آواز ریکارڈ نہیں ہو سکی۔ براہِ کرم تھوڑا صاف اور قریب سے بولیں۔"
            )
        }
        if (audioBytes.size > MAX_INLINE_AUDIO_BYTES) {
            return GeminiVoiceChatResult.Failure(
                GeminiErrorReason.SERVER_ERROR,
                "آواز کی فائل بہت بڑی ہے۔ براہِ کرم چھوٹا پیغام بولیں۔"
            )
        }

        val recentContext = history
            .filter { !it.isSafetyNotice && it.senderUrdu.isNotBlank() }
            .takeLast(4)
            .joinToString("\n") { msg ->
                val role = if (msg.isUser) "Child" else "Mithu"
                "$role: ${msg.senderUrdu}"
            }

        val instructionText = buildString {
            append("Listen to this child speaking Urdu. ")
            if (isEchoMode) {
                append("Transcribe what the child spoke cleanly in Urdu Nastaliq script into 'transcript', and set 'reply' to an empty string.")
            } else {
                append("Transcribe what the child spoke cleanly in Urdu Nastaliq script into 'transcript', and write a warm, short, kid-safe Urdu Nastaliq reply (1-2 sentences) into 'reply'.")
            }
            if (recentContext.isNotBlank()) {
                append("\nRecent context:\n$recentContext")
            }
        }

        val prompt = content {
            inlineData(audioBytes, mimeType)
            text(instructionText)
        }

        return try {
            val jsonString = runWithFallback(primaryVoiceModel, fallbackVoiceModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }.trim()

            if (jsonString.isBlank()) {
                return GeminiVoiceChatResult.Failure(
                    GeminiErrorReason.SERVER_ERROR,
                    "آواز واضح سنائی نہیں دی۔ براہِ کرم دوبارہ کوشش کریں۔"
                )
            }

            val obj = JSONObject(jsonString)
            val rawTranscript = GeminiByoClient.sanitizeTranscriptText(obj.optString("transcript"))
            val rawReply = GeminiByoClient.sanitizeTranscriptText(obj.optString("reply"))
            if (rawTranscript.isBlank() || (!isEchoMode && rawReply.isBlank())) {
                return GeminiVoiceChatResult.Failure(
                    GeminiErrorReason.SERVER_ERROR,
                    "آواز واضح سنائی نہیں دی — دوبارہ بولیں یا نیچے لکھیں۔"
                )
            }

            val transcriptCheck = GeminiByoClient.checkLocalInputSafety(rawTranscript)
            if (transcriptCheck is SafetyCheckResult.Blocked) {
                return GeminiVoiceChatResult.SafetyBlocked(
                    transcriptUrdu = GeminiByoClient.SAFE_HIDDEN_TRANSCRIPT,
                    gentleReplyUrdu = transcriptCheck.gentleReplyUrdu
                )
            }
            if (rawTranscript.any { it in '\u0900'..'\u097F' }) {
                return GeminiVoiceChatResult.SafetyBlocked(
                    transcriptUrdu = GeminiByoClient.SAFE_HIDDEN_TRANSCRIPT,
                    gentleReplyUrdu = GeminiByoClient.SAFE_REDIRECT_REPLY
                )
            }
            if (isEchoMode) {
                return GeminiVoiceChatResult.Success(
                    transcriptUrdu = rawTranscript,
                    replyUrdu = "",
                    modelUsed = PRIMARY_MODEL
                )
            }
            when (val replyCheck = GeminiByoClient.checkLocalOutputSafety(rawReply)) {
                is SafetyCheckResult.Blocked -> GeminiVoiceChatResult.SafetyBlocked(
                    transcriptUrdu = rawTranscript,
                    gentleReplyUrdu = replyCheck.gentleReplyUrdu
                )
                SafetyCheckResult.Safe -> GeminiVoiceChatResult.Success(
                    transcriptUrdu = rawTranscript,
                    replyUrdu = GeminiByoClient.sanitizeReplyText(rawReply),
                    modelUsed = PRIMARY_MODEL
                )
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Firebase AI voice chat timed out after fallback", e)
            GeminiVoiceChatResult.Failure(GeminiErrorReason.NETWORK_ERROR, mapErrorMessage(e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI voice chat failed", e)
            GeminiVoiceChatResult.Failure(GeminiErrorReason.SERVER_ERROR, mapErrorMessage(e))
        }
    }

    suspend fun generateDailyWord(
        avoidWords: List<String> = emptyList()
    ): DailyGenResult<GeneratedDailyWord> {
        val avoidHint = avoidWords.takeLast(12).joinToString("، ")
        val prompt = buildString {
            append("Generate ONE fresh, cheerful, child-safe Urdu Qaida vocabulary word (common noun/object/animal/fruit/nature with an exact matching Unicode emoji — avoid abstract words, person names, ambiguous spellings, or pomegranate/انار) for kids ages 4 to 10. ")
            if (avoidHint.isNotBlank()) {
                append("Avoid these words: $avoidHint. ")
            }
            append("Never use Devanagari script.")
        }

        return try {
            val jsonString = runWithFallback(primaryWordModel, fallbackWordModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }.trim()

            if (jsonString.isBlank()) {
                return DailyGenResult.Error("Gemini سے خالی جواب ملا۔")
            }

            val obj = JSONObject(jsonString)
            val word = GeminiByoClient.sanitizeReplyText(obj.optString("word"))
            val english = GeminiByoClient.sanitizeReplyText(obj.optString("english"))
            val roman = GeminiByoClient.sanitizeReplyText(obj.optString("roman"))
            val letterRaw = obj.optString("letter").trim()
            val letter = if (letterRaw.isNotEmpty()) letterRaw.take(1) else word.take(1)
            val ttsRaw = obj.optString("ttsUrdu").trim()
            val emoji = obj.optString("emoji").trim().take(4).ifBlank { "✨" }

            if (word.isBlank() || english.isBlank() || letter.isBlank()) {
                return DailyGenResult.Error("لفظ صحیح طور پر نہیں بن سکا۔ دوبارہ کوشش کریں۔")
            }
            if (GeminiByoClient.checkLocalOutputSafety(word) !is SafetyCheckResult.Safe ||
                GeminiByoClient.checkLocalOutputSafety(english) !is SafetyCheckResult.Safe
            ) {
                return DailyGenResult.Error("محفوظ لفظ نہیں بن سکا۔ دوبارہ کوشش کریں۔")
            }

            DailyGenResult.Success(
                GeneratedDailyWord(
                    letterChar = letter,
                    wordUrdu = word,
                    english = english,
                    roman = roman.ifBlank { UrduPronunciationHelper.romanFallbackForWord(word) },
                    emoji = if (word.contains("انار") || english.contains("pomegranate", ignoreCase = true)) "" else emoji,
                    ttsUrdu = ttsRaw.ifBlank { word }
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Daily word generation timed out after fallback", e)
            DailyGenResult.Error(mapErrorMessage(e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Daily word generation failed", e)
            DailyGenResult.Error(mapErrorMessage(e))
        }
    }

    suspend fun generateDailySentence(
        avoidSentences: List<String> = emptyList()
    ): DailyGenResult<GeneratedDailySentence> {
        val avoidHint = avoidSentences.takeLast(8).joinToString(" | ")
        val prompt = buildString {
            append("Generate ONE short, cheerful, child-safe Urdu sentence (4 to 7 easy everyday words) for kids learning Urdu Qaida ages 4 to 10. ")
            append("Use ONLY familiar Pakistani/Urdu names (e.g., علی، بلال، عمر، سعد، عائشہ، سارہ، حنا، زینب، مریم، آمنہ) and enforce correct Urdu gender agreement. ")
            append("Prefer topics with a matching Unicode emoji (e.g., آم 🥭, سیب 🍎, کیلا 🍌, تتلی 🦋, طوطا 🦜, بلی 🐱, کتاب 📖, پھول 🌸, چاند 🌙). ")
            if (avoidHint.isNotBlank()) {
                append("Avoid repeating: $avoidHint. ")
            }
            append("Never use Devanagari script.")
        }

        return try {
            val jsonString = runWithFallback(primarySentenceModel, fallbackSentenceModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }.trim()

            if (jsonString.isBlank()) {
                return DailyGenResult.Error("Gemini سے خالی جواب ملا۔")
            }

            val obj = JSONObject(jsonString)
            val urdu = GeminiByoClient.sanitizeReplyText(obj.optString("urdu"))
            val english = GeminiByoClient.sanitizeReplyText(obj.optString("english"))
            val roman = GeminiByoClient.sanitizeReplyText(obj.optString("roman"))
            val ttsRaw = obj.optString("ttsUrdu").trim()
            val emoji = obj.optString("emoji").trim().take(4).ifBlank { "✨" }

            if (urdu.isBlank() || english.isBlank()) {
                return DailyGenResult.Error("جملہ صحیح طور پر نہیں بن سکا۔ دوبارہ کوشش کریں۔")
            }
            if (GeminiByoClient.checkLocalOutputSafety(urdu) !is SafetyCheckResult.Safe ||
                GeminiByoClient.checkLocalOutputSafety(english) !is SafetyCheckResult.Safe
            ) {
                return DailyGenResult.Error("محفوظ جملہ نہیں بن سکا۔ دوبارہ کوشش کریں۔")
            }

            DailyGenResult.Success(
                GeneratedDailySentence(
                    sentenceUrdu = urdu,
                    english = english,
                    roman = roman.ifBlank { UrduPronunciationHelper.romanFallbackForWord(urdu) },
                    emoji = if (urdu.contains("انار") || english.contains("pomegranate", ignoreCase = true)) "" else emoji,
                    ttsUrdu = ttsRaw.ifBlank { urdu }
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Daily sentence generation timed out after fallback", e)
            DailyGenResult.Error(mapErrorMessage(e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Daily sentence generation failed", e)
            DailyGenResult.Error(mapErrorMessage(e))
        }
    }

    /**
     * Synthesizes natural pronunciation for both English (`en-US`) and Urdu (`ur-PK`)
     * using Gemini TTS via Firebase AI Logic (no client-side API key needed).
     */
    suspend fun synthesizeSpeech(
        text: String,
        languageCode: String = "ur-PK"
    ): GeminiTtsResult {
        val clean = text.trim()
        if (clean.isBlank()) return GeminiTtsResult.Unavailable
        val isUrdu = languageCode.startsWith("ur", ignoreCase = true)
        // Gemini TTS reads every word in `contents` aloud, so pass ONLY the target text with no instruction prefix.
        val ttsInput = if (isUrdu) {
            UrduPronunciationHelper.vocalizeForTts(clean)
        } else {
            clean
        }

        val primary = if (isUrdu) primaryUrduTtsModel else primaryEnglishTtsModel
        val fallback = if (isUrdu) fallbackUrduTtsModel else fallbackEnglishTtsModel

        suspend fun callModel(model: GenerativeModel): GeminiAudioResult? {
            val response = withTimeout(TTS_TIMEOUT_MS) {
                model.generateContent(ttsInput)
            }
            val audioPart = response.candidates
                .asSequence()
                .flatMap { it.content.parts.asSequence() }
                .filterIsInstance<InlineDataPart>()
                .firstOrNull { it.inlineData.isNotEmpty() && it.mimeType.startsWith("audio/", ignoreCase = true) }
                ?: return null
            val rate = TTS_RATE_REGEX.find(audioPart.mimeType)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 24_000
            val cleaned = GeminiByoClient.cleanTtsPcm(audioPart.inlineData, rate)
            return if (cleaned.isNotEmpty()) GeminiAudioResult(pcmBytes = cleaned, sampleRateHz = rate) else null
        }

        return try {
            val audio = try {
                callModel(primary)
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "Primary Gemini TTS timed out; trying fallback TTS model", e)
                callModel(fallback)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!isTransientAiFailure(e)) throw e
                Log.w(TAG, "Primary Gemini TTS transient error; trying fallback TTS model", e)
                callModel(fallback)
            }
            if (audio != null) GeminiTtsResult.Success(audio) else GeminiTtsResult.Unavailable
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Gemini TTS timed out", e)
            GeminiTtsResult.NetworkError
        } catch (e: CancellationException) {
            throw e
        } catch (e: QuotaExceededException) {
            Log.e(TAG, "Gemini TTS quota exceeded", e)
            GeminiTtsResult.QuotaExhausted
        } catch (e: Exception) {
            Log.e(TAG, "Gemini TTS failed (${e.javaClass.simpleName}): ${e.message}", e)
            val msg = e.message.orEmpty().lowercase()
            when {
                "429" in msg || "quota" in msg || "resource_exhausted" in msg -> GeminiTtsResult.QuotaExhausted
                "401" in msg || "403" in msg || "app check" in msg -> GeminiTtsResult.InvalidKey
                "network" in msg || "timeout" in msg || "unable to resolve" in msg -> GeminiTtsResult.NetworkError
                else -> GeminiTtsResult.Unavailable
            }
        }
    }

    /**
     * Generates a fresh, child-safe bilingual English & Urdu short story (General or Islamic)
     * with vocabulary words and a comprehension quiz via Firebase AI Logic.
     */
    suspend fun generateBilingualStory(
        category: StoryCategory,
        topicHint: String = "",
        avoidTitles: List<String> = emptyList()
    ): DailyGenResult<StoryLesson> {
        val prompt = buildBilingualStoryPrompt(category, topicHint, avoidTitles)

        return try {
            val jsonString = runWithFallback(primaryStoryModel, fallbackStoryModel) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }.trim()

            if (jsonString.isBlank()) {
                return DailyGenResult.Error("Could not create a story right now. Please try again.")
            }

            val story = parseBilingualStoryJson(jsonString, category)
                ?: return DailyGenResult.Error("The generated story was incomplete. Please try again.")
            DailyGenResult.Success(story)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Bilingual story generation timed out", e)
            DailyGenResult.Error("Story generation timed out. Please try again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Bilingual story generation failed", e)
            DailyGenResult.Error(e.localizedMessage ?: "Could not create a story right now. Please try again.")
        }
    }

    companion object {
        internal fun buildBilingualStoryPrompt(
            category: StoryCategory,
            topicHint: String = "",
            avoidTitles: List<String> = emptyList()
        ): String {
            val avoidText = avoidTitles.takeLast(12).joinToString(", ")
            return buildString {
                append("Write ONE delightful, heartwarming, strictly child-safe short story for a 6-year-old boy learning to read BOTH English and Urdu. ")
                if (category == StoryCategory.ISLAMIC) {
                    append("Category: ISLAMIC STORY (teach Islamic manners/values like Bismillah, Alhamdulillah, kindness to animals, honesty, sharing/sadaqah, respecting parents, helping others, or a gentle kid-friendly lesson from Islamic tradition). Be deeply respectful and accurate. ")
                } else {
                    append("Category: GENERAL MORAL STORY (everyday kindness, curiosity, friendship, sharing, nature, animals, or teamwork). ")
                }
                if (topicHint.isNotBlank()) {
                    append("Topic idea: ${topicHint.trim()}. ")
                }
                if (avoidText.isNotBlank()) {
                    append("Avoid repeating these titles: $avoidText. ")
                }
                append("Write 5 to 6 very short, easy-to-read sentences (6 to 10 words per line) in BOTH natural English and simple Urdu Nastaliq. ")
                append("For every Urdu line, provide exact `ttsUrdu` with short-vowel diacritics (zabar, zer, pesh, tashdeed; NO sukun) matching the plain Urdu words exactly. ")
                append("Use ONLY familiar Pakistani/Muslim names (e.g., Ali, Bilal, Umar, Saad, Zain, Yusuf, Ayesha, Sara, Hina, Maryam). Never use Devanagari script. ")
                append("Choose natural, authentic everyday Pakistani Urdu vocabulary and avoid Hindi/Sanskrit-leaning words (for example, prefer آہستہ instead of دھیرے, خوشبو instead of سگندھ, انتظار instead of پرتیکشا, شکریہ instead of دھنیہ واد, مدد instead of سہایتا, خوبصورت instead of سندر, وقت instead of سمے). ")
                append("Include 4 to 5 useful new vocabulary words that actually appear in the story (single concrete words great for a 6-year-old to learn letters and sounds). ")
                append("Include one simple bilingual comprehension question with 3 options and `correctIndex` (0, 1, or 2).")
            }
        }

        internal fun parseBilingualStoryJson(raw: String, category: StoryCategory): StoryLesson? {
        return runCatching {
            val obj = JSONObject(raw)
            val titleUrdu = GeminiByoClient.sanitizeReplyText(obj.optString("titleUrdu"))
            val englishTitle = GeminiByoClient.sanitizeReplyText(obj.optString("englishTitle"))
            val subtitleUrdu = GeminiByoClient.sanitizeReplyText(obj.optString("subtitleUrdu"))
                .ifBlank { category.labelUrdu }
            val englishSubtitle = GeminiByoClient.sanitizeReplyText(obj.optString("englishSubtitle"))
                .ifBlank { category.labelEnglish }
            val emoji = obj.optString("emoji").trim().take(4).ifBlank { category.emoji }
            val moralUrdu = GeminiByoClient.sanitizeReplyText(obj.optString("moralUrdu"))
            val moralTts = obj.optString("moralTtsUrdu").trim().ifBlank { moralUrdu }
            val moralRoman = obj.optString("moralRoman").trim()
            val englishMoral = GeminiByoClient.sanitizeReplyText(obj.optString("englishMoral"))

            if (titleUrdu.isBlank() || englishTitle.isBlank() || moralUrdu.isBlank()) return@runCatching null
            if (GeminiByoClient.checkLocalOutputSafety(titleUrdu) !is SafetyCheckResult.Safe ||
                GeminiByoClient.checkLocalOutputSafety(englishTitle) !is SafetyCheckResult.Safe
            ) return@runCatching null

            val linesArray = obj.optJSONArray("lines") ?: JSONArray()
            val lines = buildList {
                for (i in 0 until linesArray.length()) {
                    val lObj = linesArray.optJSONObject(i) ?: continue
                    val u = GeminiByoClient.sanitizeReplyText(lObj.optString("urdu"))
                    val e = GeminiByoClient.sanitizeReplyText(lObj.optString("english"))
                    val t = lObj.optString("ttsUrdu").trim().ifBlank { u }
                    val r = lObj.optString("roman").trim()
                    if (u.isNotBlank() && e.isNotBlank() &&
                        GeminiByoClient.checkLocalOutputSafety(u) is SafetyCheckResult.Safe &&
                        GeminiByoClient.checkLocalOutputSafety(e) is SafetyCheckResult.Safe
                    ) {
                        add(StoryLine(urdu = u, ttsUrdu = t, romanForTts = r, english = e))
                    }
                }
            }
            if (lines.size < 3) return@runCatching null

            val storyId = "ai_story_${System.currentTimeMillis()}"
            val vocabArray = obj.optJSONArray("vocabulary") ?: JSONArray()
            val vocab = buildList {
                for (i in 0 until vocabArray.length()) {
                    val vObj = vocabArray.optJSONObject(i) ?: continue
                    val vu = GeminiByoClient.sanitizeReplyText(vObj.optString("urdu"))
                    val ve = GeminiByoClient.sanitizeReplyText(vObj.optString("english"))
                    if (vu.isBlank() || ve.isBlank()) continue
                    if (GeminiByoClient.checkLocalOutputSafety(vu) !is SafetyCheckResult.Safe ||
                        GeminiByoClient.checkLocalOutputSafety(ve) !is SafetyCheckResult.Safe
                    ) continue
                    add(
                        StoryVocabWord(
                            id = "${storyId}_v$i",
                            urdu = vu,
                            ttsUrdu = vObj.optString("ttsUrdu").trim().ifBlank { vu },
                            english = ve,
                            romanHint = vObj.optString("roman").trim(),
                            exampleUrdu = GeminiByoClient.sanitizeReplyText(vObj.optString("exampleUrdu")),
                            exampleEnglish = GeminiByoClient.sanitizeReplyText(vObj.optString("exampleEnglish")),
                            emoji = vObj.optString("emoji").trim().take(4).ifBlank { "✨" },
                            meaningEnglish = GeminiByoClient.sanitizeReplyText(vObj.optString("meaningEnglish")),
                            meaningUrdu = GeminiByoClient.sanitizeReplyText(vObj.optString("meaningUrdu")),
                            originEnglish = GeminiByoClient.sanitizeReplyText(vObj.optString("originEnglish")),
                            originUrdu = GeminiByoClient.sanitizeReplyText(vObj.optString("originUrdu"))
                        )
                    )
                }
            }

            val qObj = obj.optJSONObject("question")
            val question = if (qObj != null) {
                val promptU = GeminiByoClient.sanitizeReplyText(qObj.optString("promptUrdu"))
                val promptE = GeminiByoClient.sanitizeReplyText(qObj.optString("promptEnglish"))
                val optUArr = qObj.optJSONArray("optionsUrdu") ?: JSONArray()
                val optEArr = qObj.optJSONArray("optionsEnglish") ?: JSONArray()
                val optsU = (0 until optUArr.length()).map { optUArr.optString(it).trim() }.filter { it.isNotBlank() }
                val optsE = (0 until optEArr.length()).map { optEArr.optString(it).trim() }.filter { it.isNotBlank() }
                val correct = qObj.optInt("correctIndex", 0).coerceIn(0, (optsU.size - 1).coerceAtLeast(0))
                if (promptU.isNotBlank() && optsU.size >= 2) {
                    StoryQuestion(
                        promptUrdu = promptU,
                        optionsUrdu = optsU,
                        correctIndex = correct,
                        promptEnglish = promptE,
                        optionsEnglish = optsE
                    )
                } else null
            } else null

            StoryLesson(
                id = storyId,
                titleUrdu = titleUrdu,
                subtitleUrdu = subtitleUrdu,
                englishTitle = englishTitle,
                emoji = emoji,
                colorHex = if (category == StoryCategory.ISLAMIC) 0xFF0F766E else 0xFF2563EB,
                lines = lines,
                moralUrdu = moralUrdu,
                moralTtsUrdu = moralTts,
                moralRomanForTts = moralRoman,
                question = question,
                category = category,
                englishSubtitle = englishSubtitle,
                englishMoral = englishMoral,
                vocabulary = vocab,
                isAiGenerated = true
            )
        }.getOrNull()
        }
    }
}
