package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.audio.ChatMessage
import com.example.audio.GeminiByoClient
import com.example.audio.GeminiErrorReason
import com.example.audio.SafetyCheckResult
import com.example.data.PinChangeResult
import com.example.data.PinVerifyResult
import com.example.data.SecureApiKeyStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GeminiByoClientTest {

    @Test
    fun `api key format validation rejects short or malformed keys`() {
        assertFalse(SecureApiKeyStore.validateKeyFormat(""))
        assertFalse(SecureApiKeyStore.validateKeyFormat("short"))
        assertFalse(SecureApiKeyStore.validateKeyFormat("has spaces inside key 12345678"))
        assertFalse(SecureApiKeyStore.validateKeyFormat("bad\nnewline123456789012345"))
        assertTrue(SecureApiKeyStore.validateKeyFormat("AIzaSyDummyKeyForFormatCheck_12345"))
        assertTrue(SecureApiKeyStore.validateKeyFormat("AQ.Ab8RN6DummyKeyForFormatCheck_1234567890"))
        assertTrue(SecureApiKeyStore.validateKeyFormat("\u200E\"AIzaSyDummyKeyForFormatCheck_12345\"\u200F\n"))
        assertEquals(
            "AQ.Ab8RN6TestKey_12345",
            SecureApiKeyStore.sanitizeApiKeyInput("\u200F 'AQ.\u200BAb8RN6TestKey_12345' \n")
        )
    }

    @Test
    fun `parent PIN hashes securely enforces lockout and supports change`() {
        val store = SecureApiKeyStore(ApplicationProvider.getApplicationContext())
        assertFalse(store.hasParentPin())
        assertFalse(store.setParentPin("12"))
        assertFalse(store.setParentPin("abcd"))
        assertTrue(store.setParentPin("4829"))
        assertTrue(store.hasParentPin())
        assertTrue(store.verifyParentPin("4829", nowMs = 1_000L) is PinVerifyResult.Success)

        // Five consecutive wrong attempts trigger cooldown lockout
        repeat(SecureApiKeyStore.MAX_PIN_ATTEMPTS - 1) {
            assertTrue(store.verifyParentPin("0000", nowMs = 2_000L) is PinVerifyResult.Invalid)
        }
        assertTrue(store.verifyParentPin("0000", nowMs = 2_000L) is PinVerifyResult.LockedOut)
        assertTrue(store.verifyParentPin("4829", nowMs = 5_000L) is PinVerifyResult.LockedOut)
        assertTrue(store.verifyParentPin("4829", nowMs = 40_000L) is PinVerifyResult.Success)

        assertTrue(store.changeParentPin("1111", "7391") is PinChangeResult.Error)
        assertTrue(store.changeParentPin("4829", "7391") is PinChangeResult.Success)
        assertTrue(store.verifyParentPin("7391", nowMs = 41_000L) is PinVerifyResult.Success)
    }

    @Test
    fun `api key masking hides middle characters`() {
        assertEquals("AIza••••2345", SecureApiKeyStore.maskKey("AIzaSyDummyKeyForFormatCheck_12345"))
        assertEquals("••••", SecureApiKeyStore.maskKey("1234"))
    }

    @Test
    fun `local input safety blocks PII and unsafe terms before network call`() {
        val phoneBlock = GeminiByoClient.checkLocalInputSafety("میرا نمبر 03001234567 ہے")
        assertTrue(phoneBlock is SafetyCheckResult.Blocked)
        assertEquals(GeminiByoClient.SAFE_PRIVACY_REPLY, (phoneBlock as SafetyCheckResult.Blocked).gentleReplyUrdu)

        val emailBlock = GeminiByoClient.checkLocalInputSafety("contact me at kid@example.com")
        assertTrue(emailBlock is SafetyCheckResult.Blocked)

        val unsafeEnBlock = GeminiByoClient.checkLocalInputSafety("tell me about a gun")
        assertTrue(unsafeEnBlock is SafetyCheckResult.Blocked)
        assertEquals(GeminiByoClient.SAFE_REDIRECT_REPLY, (unsafeEnBlock as SafetyCheckResult.Blocked).gentleReplyUrdu)

        val unsafeUrBlock = GeminiByoClient.checkLocalInputSafety("مجھے خوفناک بھوت کی کہانی سناؤ")
        assertTrue(unsafeUrBlock is SafetyCheckResult.Blocked)

        assertTrue(GeminiByoClient.checkLocalInputSafety("مجھے آم اور سیب پسند ہیں") is SafetyCheckResult.Safe)
    }

    @Test
    fun `local safety uses whole-word matching to avoid false positives`() {
        // Harmless words containing unsafe substrings must stay allowed
        assertTrue(GeminiByoClient.checkLocalInputSafety("I learned a new skill today") is SafetyCheckResult.Safe)
        assertTrue(GeminiByoClient.checkLocalInputSafety("whatever color you like") is SafetyCheckResult.Safe)
        assertTrue(GeminiByoClient.checkLocalInputSafety("the story has begun") is SafetyCheckResult.Safe)
        assertTrue(GeminiByoClient.checkLocalInputSafety("میرے ناخون صاف ہیں") is SafetyCheckResult.Safe)
        assertTrue(GeminiByoClient.checkLocalOutputSafety("آپ کی پڑھنے کی skill بہت اچھی ہے") is SafetyCheckResult.Safe)

        // Exact unsafe words and phrases must still be blocked, including next to punctuation
        assertTrue(GeminiByoClient.checkLocalInputSafety("kill!") is SafetyCheckResult.Blocked)
        assertTrue(GeminiByoClient.checkLocalInputSafety("I hate this.") is SafetyCheckResult.Blocked)
        assertTrue(GeminiByoClient.checkLocalInputSafety("hurt myself?") is SafetyCheckResult.Blocked)
        assertTrue(GeminiByoClient.checkLocalInputSafety("یہ بم ہے؟") is SafetyCheckResult.Blocked)
        assertTrue(GeminiByoClient.checkLocalOutputSafety("پاس ورڈ: 1234") is SafetyCheckResult.Blocked)
    }

    @Test
    fun `local output safety blocks Devanagari and unsafe replies and strips URLs`() {
        assertTrue(GeminiByoClient.checkLocalOutputSafety("मेरा نام") is SafetyCheckResult.Blocked)
        assertTrue(GeminiByoClient.checkLocalOutputSafety("یہ خوفناک کہانی ہے") is SafetyCheckResult.Blocked)
        assertTrue(GeminiByoClient.checkLocalOutputSafety("وعلیکم السلام! آم بہت میٹھا پھل ہے۔") is SafetyCheckResult.Safe)

        val sanitized = GeminiByoClient.sanitizeReplyText("آئیں پڑھیں **سیب** https://example.com/bad")
        assertFalse(sanitized.contains("https://"))
        assertFalse(sanitized.contains("*"))
        assertTrue(sanitized.contains("سیب"))
    }

    @Test
    fun `chat request JSON includes kid-safe system instruction and BLOCK_LOW_AND_ABOVE settings`() {
        val body = GeminiByoClient.buildChatRequestBody(
            userPrompt = "آم کے بارے میں بتاؤ",
            history = listOf(
                ChatMessage(id = "welcome", senderUrdu = "سلام", isUser = false),
                ChatMessage(id = "u1", senderUrdu = "السلام علیکم", isUser = true),
                ChatMessage(id = "m1", senderUrdu = "وعلیکم السلام!", isUser = false)
            )
        )

        val sysText = body.getJSONObject("system_instruction")
            .getJSONArray("parts")
            .getJSONObject(0)
            .getString("text")
        assertTrue(sysText.contains("child-safe"))
        assertTrue(sysText.contains("Devanagari"))

        val safetySettings = body.getJSONArray("safetySettings")
        assertEquals(GeminiByoClient.SAFETY_CATEGORIES.size, safetySettings.length())
        for (i in 0 until safetySettings.length()) {
            assertEquals("BLOCK_LOW_AND_ABOVE", safetySettings.getJSONObject(i).getString("threshold"))
        }

        // Welcome message should be omitted from history, leaving u1, m1, and current prompt
        assertEquals(3, body.getJSONArray("contents").length())
    }

    @Test
    fun `http error mapping translates invalid key and quota errors to clear Urdu messages`() {
        val invalidKey = GeminiByoClient.mapHttpError(400, """{"error":{"message":"API_KEY_INVALID"}}""")
        assertEquals(GeminiErrorReason.INVALID_KEY, invalidKey.first)
        assertTrue(invalidKey.second.contains("چابی"))

        val quota = GeminiByoClient.mapHttpError(429, """{"error":{"message":"quota exceeded"}}""")
        assertEquals(GeminiErrorReason.QUOTA_EXCEEDED, quota.first)
        assertTrue(quota.second.contains("آف لائن"))
    }

    @Test
    fun `daily word and sentence JSON parsers accept safe Urdu and reject Devanagari or unsafe text`() {
        val validWord = GeminiByoClient.parseDailyWordJson(
            """```json
            {"letter":"ب","word":"بادل","english":"Cloud","roman":"Baadal","emoji":"☁️"}
            ```"""
        )
        assertEquals("ب", validWord?.letterChar)
        assertEquals("بادل", validWord?.wordUrdu)
        assertEquals("Cloud", validWord?.english)

        val devanagariWord = GeminiByoClient.parseDailyWordJson(
            """{"letter":"ب","word":"बादल","english":"Cloud","roman":"Baadal"}"""
        )
        assertEquals(null, devanagariWord)

        val validSentence = GeminiByoClient.parseDailySentenceJson(
            """{"urdu":"آسمان پر پیارے بادل ہیں۔","english":"Lovely clouds are in the sky.","roman":"Aasmaan par pyaare baadal hain.","emoji":"☁️"}"""
        )
        assertEquals("آسمان پر پیارے بادل ہیں۔", validSentence?.sentenceUrdu)

        val unsafeSentence = GeminiByoClient.parseDailySentenceJson(
            """{"urdu":"یہ خوفناک بھوت کی کہانی ہے۔","english":"Scary ghost story.","roman":"Scary"}"""
        )
        assertEquals(null, unsafeSentence)
    }

    @Test
    fun `available model discovery prefers newest flash-lite and excludes non-chat models`() {
        val raw = """
            {"models":[
                {"name":"models/gemini-2.5-flash-preview-tts","supportedGenerationMethods":["generateContent"]},
                {"name":"models/gemini-embedding-001","supportedGenerationMethods":["embedContent"]},
                {"name":"models/gemini-2.5-flash","supportedGenerationMethods":["generateContent"]},
                {"name":"models/gemini-3.8-flash","supportedGenerationMethods":["generateContent"]},
                {"name":"models/gemini-3.5-flash-lite","supportedGenerationMethods":["generateContent"]},
                {"name":"models/gemini-3.5-pro-preview","supportedGenerationMethods":["generateContent"]}
            ]}
        """.trimIndent()
        val picked = GeminiByoClient.parseAvailableChatModels(raw)
        assertEquals(
            listOf(
                "gemini-3.5-flash-lite",
                "gemini-3.8-flash",
                "gemini-2.5-flash",
                "gemini-3.5-pro-preview"
            ),
            picked
        )
    }

    @Test
    fun `error message extraction pulls server message and redacts api key`() {
        val msg = GeminiByoClient.extractApiErrorMessage(
            """{"error":{"code":404,"message":"models/old-model is not found for key AQ.SecretKey123"}}""",
            apiKeyToRedact = "AQ.SecretKey123"
        )
        assertFalse(msg.contains("AQ.SecretKey123"))
        assertTrue(msg.contains("[KEY]"))
        assertTrue(msg.contains("not found"))
    }

    @Test
    fun `voice chat JSON parser extracts transcript and reply and handles echo and silent clips`() {
        val parsed = GeminiByoClient.parseVoiceChatJson(
            """```json
            {"transcript":"السلام علیکم مٹھو، مجھے آم پسند ہے","reply":"وعلیکم السلام! آم پھلوں کا بادشاہ ہے اور بہت میٹھا ہوتا ہے۔"}
            ```"""
        )
        assertEquals("السلام علیکم مٹھو، مجھے آم پسند ہے", parsed?.first)
        assertTrue(parsed?.second?.contains("بادشاہ") == true)

        val echo = GeminiByoClient.parseVoiceChatJson(
            """{"transcript":"یہ میرا بستہ ہے","reply":""}""",
            isEchoMode = true
        )
        assertEquals("یہ میرا بستہ ہے", echo?.first)
        assertEquals("", echo?.second)

        val missingReplyInNormal = GeminiByoClient.parseVoiceChatJson(
            """{"transcript":"سلام","reply":""}""",
            isEchoMode = false
        )
        assertEquals(null, missingReplyInNormal)

        val silent = GeminiByoClient.parseVoiceChatJson("""{"transcript":"","reply":"دوبارہ بولیں"}""")
        assertEquals(null, silent)
    }

    @Test
    fun `audio chat request body embeds inlineData audio and kid-safe guardrails`() {
        val body = GeminiByoClient.buildAudioChatRequestBody(
            audioBase64 = "AAAA",
            mimeType = "audio/mp4",
            history = listOf(
                ChatMessage(id = "welcome", senderUrdu = "سلام", isUser = false),
                ChatMessage(id = "u1", senderUrdu = "میرا نمبر", isUser = true),
                ChatMessage(id = "h1", senderUrdu = GeminiByoClient.SAFE_HIDDEN_TRANSCRIPT, isUser = true)
            ),
            isEchoMode = false
        )

        val contents = body.getJSONArray("contents")
        // Welcome and hidden transcript should be skipped; only u1 + current audio remain
        assertEquals(2, contents.length())
        val audioPart = contents.getJSONObject(1)
            .getJSONArray("parts")
            .getJSONObject(0)
            .getJSONObject("inlineData")
        assertEquals("audio/mp4", audioPart.getString("mimeType"))
        assertEquals("AAAA", audioPart.getString("data"))
        assertEquals("application/json", body.getJSONObject("generationConfig").getString("responseMimeType"))
        assertEquals(GeminiByoClient.SAFETY_CATEGORIES.size, body.getJSONArray("safetySettings").length())
    }

    @Test
    fun `tts request body keeps Urdu strictly verbatim and puts style in speechMetadata for Gemini 3`() {
        val body = GeminiByoClient.buildTtsRequestBody("پانی صاف پینا چاہیے۔")
        val part = body.getJSONArray("contents")
            .getJSONObject(0)
            .getJSONArray("parts")
            .getJSONObject(0)
        val text = part.getString("text")
        val style = part.getJSONObject("speechMetadata").getString("style")
        val voiceName = body.getJSONObject("generationConfig")
            .getJSONObject("speechConfig")
            .getJSONObject("voiceConfig")
            .getJSONObject("prebuiltVoiceConfig")
            .getString("voiceName")
        assertEquals("Sulafat", voiceName)
        assertEquals("پانی صاف پینا چاہیے۔", text)
        assertTrue(style.contains("Pakistani Urdu", ignoreCase = true))
        assertTrue(style.contains("unaspirated", ignoreCase = true))

        // Legacy Gemini 2.5 fallback omits speechMetadata and still keeps text strictly verbatim
        val legacyBody = GeminiByoClient.buildTtsRequestBody(
            "پانی صاف پینا چاہیے۔",
            modelName = "gemini-2.5-flash-preview-tts"
        )
        val legacyPart = legacyBody.getJSONArray("contents")
            .getJSONObject(0)
            .getJSONArray("parts")
            .getJSONObject(0)
        assertEquals("پانی صاف پینا چاہیے۔", legacyPart.getString("text"))
        assertFalse(legacyPart.has("speechMetadata"))
    }

    @Test
    fun `tts request body keeps English strictly verbatim and puts storyteller style in speechMetadata`() {
        val body = GeminiByoClient.buildTtsRequestBody("The Thirsty Crow", languageCode = "en-US")
        val part = body.getJSONArray("contents")
            .getJSONObject(0)
            .getJSONArray("parts")
            .getJSONObject(0)
        val text = part.getString("text")
        val style = part.getJSONObject("speechMetadata").getString("style")
        val voiceName = body.getJSONObject("generationConfig")
            .getJSONObject("speechConfig")
            .getJSONObject("voiceConfig")
            .getJSONObject("prebuiltVoiceConfig")
            .getString("voiceName")
        assertEquals("Sulafat", voiceName)
        assertFalse(text.startsWith("en_v1_"))
        assertEquals("The Thirsty Crow", text)
        assertTrue(style.contains("storyteller", ignoreCase = true))
    }

    @Test
    fun `cleanTtsPcm trims trailing clipped static burst and preserves clean speech`() {
        val sr = 24000
        // 1.0s clean sine wave (~400 Hz, peak 8000) + 0.05s quiet gap + 0.18s full-scale static burst
        val cleanSamples = sr
        val quietSamples = (sr * 0.05).toInt()
        val burstSamples = (sr * 0.18).toInt()
        val total = cleanSamples + quietSamples + burstSamples
        val pcm = ByteArray(total * 2)

        fun writeSample(idx: Int, value: Int) {
            val v = value.coerceIn(-32768, 32767)
            pcm[idx * 2] = (v and 0xFF).toByte()
            pcm[idx * 2 + 1] = ((v ushr 8) and 0xFF).toByte()
        }

        for (i in 0 until cleanSamples) {
            val s = (kotlin.math.sin(2.0 * Math.PI * 400.0 * i / sr) * 8000.0).toInt()
            writeSample(i, s)
        }
        for (i in cleanSamples until cleanSamples + quietSamples) {
            writeSample(i, 50)
        }
        for (i in cleanSamples + quietSamples until total) {
            // Alternating rail-to-rail clipping burst like neural TTS EOS noise
            val s = if ((i / 2) % 2 == 0) 32767 else -32768
            writeSample(i, s)
        }

        val cleaned = GeminiByoClient.cleanTtsPcm(pcm, sr)
        val cleanedSamples = cleaned.size / 2
        // Should trim the trailing burst right around the quiet valley (~1.00s..1.05s)
        assertTrue("Expected burst trimmed, got $cleanedSamples samples", cleanedSamples <= cleanSamples + quietSamples)
        assertTrue("Expected clean speech preserved, got $cleanedSamples samples", cleanedSamples >= (cleanSamples * 0.95).toInt())

        // Verify zero rail-clipped samples remain
        var remainingClipped = 0
        for (i in 0 until cleanedSamples) {
            val lo = cleaned[i * 2].toInt() and 0xFF
            val hi = cleaned[i * 2 + 1].toInt()
            val sample = (hi shl 8) or lo
            if (sample >= 30000 || sample <= -30000) remainingClipped++
        }
        assertEquals(0, remainingClipped)
    }

    @Test
    fun `cleanTtsPcm preserves stressed vowels and trailing fricative consonants`() {
        val sr = 24000
        // Simulate a short stressed syllable ("bahs"): 0.25s bright vowel (~30200 peak, low ZCR)
        // followed by 0.16s soft fricative /s/ (low RMS ~1800, high ZCR ~0.36).
        val vowelSamples = (sr * 0.25).toInt()
        val fricSamples = (sr * 0.16).toInt()
        val total = vowelSamples + fricSamples
        val pcm = ByteArray(total * 2)

        fun writeSample(idx: Int, value: Int) {
            val v = value.coerceIn(-32768, 32767)
            pcm[idx * 2] = (v and 0xFF).toByte()
            pcm[idx * 2 + 1] = ((v ushr 8) and 0xFF).toByte()
        }

        for (i in 0 until vowelSamples) {
            val s = (kotlin.math.sin(2.0 * Math.PI * 280.0 * i / sr) * 30500.0).toInt()
            writeSample(i, s)
        }
        var rng = 12345
        for (i in vowelSamples until total) {
            rng = (rng * 1103515245 + 12345) and 0x7FFFFFFF
            val sign = if (i % 2 == 0) 1 else -1
            val s = sign * (1200 + (rng % 1000))
            writeSample(i, s)
        }

        val cleaned = GeminiByoClient.cleanTtsPcm(pcm, sr)
        assertEquals("Fricative tail must not be trimmed", total, cleaned.size / 2)
    }

    @Test
    fun `urdu vocalizer applies overrides before punctuation and preserves display text`() {
        val u = com.example.audio.UrduPronunciationHelper
        // Sentence-final Urdu full stop (۔) must not block vocalization lookup
        assertEquals("میں نے تازہ دودھ پِیا۔", u.vocalizeForTts("میں نے تازہ دودھ پیا۔"))
        assertEquals("میں روزانہ کِتاب پَڑھتا ہُوں۔", u.vocalizeForTts("میں روزانہ کتاب پڑھتا ہوں۔"))
        assertEquals("گَرمی میں ٹھَنڈا پانی پِیو۔", u.vocalizeForTts("گرمی میں ٹھنڈا پانی پیو۔"))
        // Short-phrase overrides fix isolated/2-word misreads while preserving natural sentence orthography
        assertEquals("سَیب، اَنار", u.vocalizeForTts("سیب، انار"))
        assertEquals("سیب لال اَور میٹھا ہے۔", u.vocalizeForTts("سیب لال اور میٹھا ہے۔"))
        assertEquals("شیر جَنگَل کا بادشاہ ہے۔", u.vocalizeForTts("شیر جنگل کا بادشاہ ہے۔"))
        assertEquals("کیلا، کیلے", u.vocalizeForTts("کیلا، کیلے"))
        assertEquals("کیلے", u.vocalizeForTts("کیلے"))
        // TTS-only overrides keep display orthography pure
        assertEquals("اَللّٰہ", u.vocalizeForTts("اللہ"))
        assertEquals("اللہ", u.displayWithAerab("اللہ", true))
        assertEquals("سَیب", u.vocalizeForTts("سیب"))
        assertEquals("سیب", u.displayWithAerab("سیب", true))
        assertEquals("شَیر", u.vocalizeForTts("شیر"))
        assertEquals("شیر", u.displayWithAerab("شیر", true))
        assertEquals("شَیرنی", u.vocalizeForTts("شیرنی"))
        assertEquals("شیرنی", u.displayWithAerab("شیرنی", true))
        assertEquals("حَوز", u.vocalizeForTts("حوض"))
        assertEquals("حوض", u.displayWithAerab("حوض", true))
        assertEquals("زِلَع", u.vocalizeForTts("ضلع"))
        assertEquals("ضِلَع", u.displayWithAerab("ضلع", true))
        assertEquals("تَیل", u.vocalizeForTts("تیل"))
        assertEquals("بَیر", u.vocalizeForTts("بیر"))
        assertEquals("پَودا", u.vocalizeForTts("پودا"))
        assertEquals("سَفَید", u.vocalizeForTts("سفید"))
        assertEquals("سَفید، سَفید دودھ", u.vocalizeForTts("سفید، سفید دودھ"))
        assertEquals("تیل، کھیل، بیر، پودا، رَبَڑ، خَطرہ", u.vocalizeForTts("تیل، کھیل، بیر، پودا، ربڑ، خطرہ"))
        assertEquals("مُوں", u.vocalizeForTts("مُوں"))
        assertEquals("مُنہ", u.displayWithAerab("مُوں", true))
        // Long-vowel 'واؤ نو' must stay 'نو' (no) rather than numeral 'نَو' (nau)
        assertEquals("نون واؤ نو، نوٹ", u.vocalizeForTts("نون واؤ نو، نوٹ"))
        assertEquals("نَو", u.vocalizeForTts("نو"))
        // Contextual کیا -> کِیا in verb phrases while keeping آپ کا نام کیا ہے؟ as kya
        assertEquals("اَمّی جان نے مُجھے پیار کِیا۔", u.vocalizeForTts("امی جان نے مجھے پیار کیا۔"))
        assertEquals("آپ کا نام کیا ہے؟", u.vocalizeForTts("آپ کا نام کیا ہے؟"))
        // Silent-waw خوش must not get pesh (خُوش), and ہوا only gets zabar in wind context
        assertEquals("خوش", u.vocalizeForTts("خوش"))
        assertEquals("وہ خوش ہوا", u.vocalizeForTts("وہ خوش ہوا"))
        assertEquals("لال غُبارہ ہَوا میں اُونچا اُڑ گَیا۔", u.vocalizeForTts("لال غبارہ ہوا میں اونچا اڑ گیا۔"))
        // Prevent confusing homograph misreads on AI-generated & chat words and normalize Arabic Kaf/Yeh
        assertEquals("بَبلی طوطا", u.vocalizeForTts("ببلی طوطا"))
        assertEquals("بُلبُل", u.vocalizeForTts("بلبل"))
        assertEquals("کِتاب", u.vocalizeForTts("كتاب"))
    }

    @Test
    fun `daily word and sentence JSON parsers preserve valid ttsUrdu and strip sukun`() {
        val word = GeminiByoClient.parseDailyWordJson(
            """{"letter":"ب","word":"ببلی","ttsUrdu":"بَبْلی","english":"Babli","roman":"Babli","emoji":"🦜"}"""
        )
        assertEquals("ببلی", word?.wordUrdu)
        assertEquals("بَبلی", word?.ttsUrdu)

        val mismatchedWord = GeminiByoClient.parseDailyWordJson(
            """{"letter":"ب","word":"ببلی","ttsUrdu":"مختلف لفظ","english":"Babli","roman":"Babli"}"""
        )
        assertEquals("ببلی", mismatchedWord?.ttsUrdu)

        val sentence = GeminiByoClient.parseDailySentenceJson(
            """{"urdu":"ببلی طوطا میٹھا آم کھاتا ہے۔","ttsUrdu":"بَبْلی طوطا میٹھا آم کھاتا ہے۔","english":"Babli parrot eats sweet mango.","roman":"Babli tota meetha aam khaata hai."}"""
        )
        assertEquals("ببلی طوطا میٹھا آم کھاتا ہے۔", sentence?.sentenceUrdu)
        assertEquals("بَبلی طوطا میٹھا آم کھاتا ہے۔", sentence?.ttsUrdu)

        val foreignNameSentence = GeminiByoClient.parseDailySentenceJson(
            """{"urdu":"آنا انار کھاتا ہے۔","english":"Aana eats a pomegranate.","roman":"Aana anaar khaata hai.","emoji":"🍎"}"""
        )
        assertEquals(null, foreignNameSentence)

        val pomegranateAppleEmoji = GeminiByoClient.parseDailySentenceJson(
            """{"urdu":"عائشہ انار کھاتی ہے۔","english":"Ayesha eats a pomegranate.","roman":"Ayesha anaar khaati hai.","emoji":"🍎"}"""
        )
        assertEquals("عائشہ انار کھاتی ہے۔", pomegranateAppleEmoji?.sentenceUrdu)
        assertEquals("", pomegranateAppleEmoji?.emoji)
    }

    @Test
    fun `vocative normalizer converts addressed plurals to bacho and logo while preserving oblique plurals`() {
        val u = com.example.audio.UrduPronunciationHelper
        assertEquals("پیارے بچو! آج ہم پڑھیں گے۔", GeminiByoClient.sanitizeReplyText("پیارے بچوں! آج ہم پڑھیں گے۔"))
        assertEquals("بچو، آؤ کتاب کھولیں۔", u.normalizeVocatives("بچوں، آؤ کتاب کھولیں۔"))
        assertEquals("ارے لوگو سنو!", u.normalizeVocatives("ارے لوگوں سنو!"))
        assertEquals("سلام دوستو!", u.normalizeVocatives("سلام دوستوں!"))
        assertEquals("بَچّو، آؤ پڑھیں", u.vocalizeForTts("بچوں، آؤ پڑھیں"))
        // Oblique case followed by postpositions or conjunctions must stay with noon ghunna
        assertEquals("یہ کہانی بچوں کے لیے ہے۔", GeminiByoClient.sanitizeReplyText("یہ کہانی بچوں کے لیے ہے۔"))
        assertEquals("لوگوں نے اچھی بات کہی۔", u.normalizeVocatives("لوگوں نے اچھی بات کہی۔"))
        assertEquals("دوستوں اور بہنوں کو سلام۔", u.normalizeVocatives("دوستوں اور بہنوں کو سلام۔"))
    }

    @Test
    fun `bilingual story parser rejects Hindi Devanagari characters in quiz options and lines`() {
        assertTrue(com.example.audio.BilingualStoryParser.containsForeignIndicScript("مٹھाई"))
        assertTrue(com.example.audio.BilingualStoryParser.containsForeignIndicScript("पत्थर"))
        assertFalse(com.example.audio.BilingualStoryParser.containsForeignIndicScript("مٹھائی اور پتھر"))

        val pollutedJson = """
            {
              "titleUrdu": "ننھا پودا",
              "englishTitle": "The Little Plant",
              "subtitleUrdu": "صبر کی کہانی",
              "englishSubtitle": "A story of patience",
              "emoji": "🌱",
              "lines": [
                {"urdu": "مریم نے گملے میں بیج ڈالا۔", "ttsUrdu": "مریم نے گملے میں بیج ڈالا۔", "roman": "Maryam ne gamla mein beej dala.", "english": "Maryam placed a seed in the pot."},
                {"urdu": "اس نے روز پانی دیا۔", "ttsUrdu": "اس نے روز پانی دیا۔", "roman": "Us ne roz paani diya.", "english": "She watered it every day."},
                {"urdu": "سورج کی دھوپ ملی۔", "ttsUrdu": "سورج کی دھوپ ملی۔", "roman": "Sooraj ki dhoop mili.", "english": "Sunlight shone on it."},
                {"urdu": "ننھا پودا باہر نکل آیا۔", "ttsUrdu": "ننھا پودا باہر نکل آیا۔", "roman": "Nanha pauda bahar nikal aaya.", "english": "A tiny plant sprouted out."}
              ],
              "moralUrdu": "صبر کا پھل میٹھا ہوتا ہے۔",
              "moralTtsUrdu": "صبر کا پھل میٹھا ہوتا ہے۔",
              "moralRoman": "Sabr ka phal meetha hota hai.",
              "englishMoral": "Patience brings sweet rewards.",
              "vocabulary": [
                {"urdu": "بیج", "ttsUrdu": "بیج", "english": "Seed", "roman": "Beej", "emoji": "🌱"},
                {"urdu": "پانی", "ttsUrdu": "پانی", "english": "Water", "roman": "Paani", "emoji": "💧"},
                {"urdu": "سورج", "ttsUrdu": "سورج", "english": "Sun", "roman": "Sooraj", "emoji": "☀️"}
              ],
              "question": {
                "promptUrdu": "مریم نے گملے میں کیا ڈالا تھا؟",
                "promptEnglish": "What did Maryam put in the pot?",
                "optionsUrdu": ["بیج", "پتھر", "مٹھाई", "पत्थर"],
                "optionsEnglish": ["Seed", "Stone", "Sweets", "Rock"],
                "correctIndex": 0
              }
            }
        """.trimIndent()

        val parsed = com.example.audio.BilingualStoryParser.parseBilingualStoryJson(
            raw = pollutedJson,
            category = com.example.data.StoryCategory.GENERAL
        )
        assertEquals(null, parsed)
    }
}
