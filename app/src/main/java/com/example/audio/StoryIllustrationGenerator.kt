package com.example.audio

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.util.Log
import com.example.data.StoryCategory
import com.example.data.StoryLesson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

private const val ART_TAG = "StoryArtGen"
private const val ART_CACHE_DIR_NAME = "ai_story_art_v1"
private const val MAX_ART_CACHE_BYTES = 40L * 1024L * 1024L // 40 MB LRU cache
private const val MAX_IMAGE_DIMENSION = 1024

sealed class StoryArtResult {
    data class Success(val filePath: String, val modelUsed: String) : StoryArtResult()
    data object InvalidKey : StoryArtResult()
    data object QuotaExhausted : StoryArtResult()
    data object NetworkError : StoryArtResult()
    data class Unavailable(val message: String) : StoryArtResult()
}

/**
 * Generates and caches modest, kid-safe watercolor storybook illustrations for
 * parent-key "Today's New Story" tales via Gemini native image generation.
 *
 * Strict Sacred-Respect & Kid-Safety Guarantees:
 * - NEVER depicts God/Allah, any Prophet, Messenger, Companion, or Angel in any form.
 * - Automatically sanitizes any prophetic/sacred references into symbolic, reverent scenery/nature.
 * - Enforces BLOCK_LOW_AND_ABOVE safety thresholds and modest, G-rated children's book art.
 * - Passes the parent's API key ONLY in the `x-goog-api-key` HTTP header.
 */
class StoryIllustrationGenerator(context: Context) {

    private val cacheDir = File(context.applicationContext.cacheDir, ART_CACHE_DIR_NAME).apply {
        runCatching { mkdirs() }
    }
    private val diskLock = Any()

    @Volatile
    private var preferredModel: String? = null

    private fun activeModels(): List<String> {
        val preferred = preferredModel
        return if (preferred != null && preferred in IMAGE_MODELS) {
            listOf(preferred) + IMAGE_MODELS.filter { it != preferred }
        } else {
            IMAGE_MODELS
        }
    }

    fun cacheBytes(): Long = synchronized(diskLock) {
        val files = cacheDir.listFiles { f -> f.isFile && f.name.endsWith(".jpg") } ?: return@synchronized 0L
        files.sumOf { it.length() }
    }

    fun clearAll(): Int = synchronized(diskLock) {
        val files = cacheDir.listFiles { f -> f.isFile && (f.name.endsWith(".jpg") || f.name.endsWith(".tmp")) }
            ?: return@synchronized 0
        var deleted = 0
        for (f in files) {
            if (runCatching { f.delete() }.getOrDefault(false)) deleted++
        }
        deleted
    }

    suspend fun generateSceneIllustration(
        apiKey: String,
        story: StoryLesson,
        sceneSlot: Int,
        variationSeed: Int = 0
    ): StoryArtResult = withContext(Dispatchers.IO) {
        val cleanKey = apiKey.trim()
        if (cleanKey.isBlank()) {
            return@withContext StoryArtResult.Unavailable(
                "Add your Gemini API key in Parent Controls to paint custom story drawings."
            )
        }

        val prompt = buildSafeIllustrationPrompt(
            story = story,
            sceneSlot = sceneSlot,
            variationSeed = variationSeed
        )
        val body = buildImageRequestBody(prompt)

        var sawQuota = false
        var sawNetwork = false
        var lastDetail = "Could not paint a new drawing right now."

        for (model in activeModels()) {
            when (val res = executePost(model, cleanKey, body)) {
                is ImageHttpResult.Ok -> {
                    val rawBytes = extractImageBytes(res.body)
                    if (rawBytes != null && rawBytes.isNotEmpty()) {
                        val saved = saveCompressedJpeg(story.id, sceneSlot, variationSeed, rawBytes)
                        if (saved != null) {
                            preferredModel = model
                            return@withContext StoryArtResult.Success(saved.absolutePath, model)
                        }
                    }
                    lastDetail = "Gemini did not return an image for this scene."
                }
                is ImageHttpResult.Err -> {
                    Log.w(ART_TAG, "Image model $model failed: code=${res.httpCode} reason=${res.reason} detail=${res.detail}")
                    lastDetail = res.detail.ifBlank { lastDetail }
                    when (res.reason) {
                        GeminiErrorReason.INVALID_KEY -> return@withContext StoryArtResult.InvalidKey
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

        when {
            sawQuota -> StoryArtResult.QuotaExhausted
            sawNetwork -> StoryArtResult.NetworkError
            else -> StoryArtResult.Unavailable(lastDetail)
        }
    }

    private fun saveCompressedJpeg(
        storyId: String,
        sceneSlot: Int,
        variationSeed: Int,
        rawBytes: ByteArray
    ): File? = synchronized(diskLock) {
        runCatching {
            if (!cacheDir.exists()) cacheDir.mkdirs()
            val safeId = storyId.replace(Regex("[^A-Za-z0-9_\\-]"), "_").take(40)
            // Delete any older shuffled variation for this exact story+slot so disk stays tidy.
            val prefix = "${safeId}_s${sceneSlot}_v"
            cacheDir.listFiles { f -> f.isFile && f.name.startsWith(prefix) }?.forEach { old ->
                runCatching { old.delete() }
            }

            val dest = File(cacheDir, "${prefix}${variationSeed}.jpg")
            val temp = File(cacheDir, "${dest.name}.tmp")

            val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
            if (decoded != null) {
                val scaled = scaleDownIfNeeded(decoded, MAX_IMAGE_DIMENSION)
                FileOutputStream(temp).use { out ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, 86, out)
                    out.flush()
                }
                if (scaled !== decoded) scaled.recycle()
                decoded.recycle()
            } else {
                FileOutputStream(temp).use { out ->
                    out.write(rawBytes)
                    out.flush()
                }
            }

            if (dest.exists()) dest.delete()
            if (!temp.renameTo(dest)) {
                temp.copyTo(dest, overwrite = true)
                temp.delete()
            }
            dest.setLastModified(System.currentTimeMillis())
            evictIfNeeded()
            dest
        }.onFailure { e ->
            Log.w(ART_TAG, "Failed saving AI story illustration: ${e.message}")
        }.getOrNull()
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val largest = maxOf(w, h)
        if (largest <= maxDim || w <= 0 || h <= 0) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val newW = (w * ratio).toInt().coerceAtLeast(1)
        val newH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }

    private fun evictIfNeeded() {
        val files = cacheDir.listFiles { f -> f.isFile && f.name.endsWith(".jpg") } ?: return
        var total = files.sumOf { it.length() }
        if (total <= MAX_ART_CACHE_BYTES) return
        for (file in files.sortedBy { it.lastModified() }) {
            if (total <= MAX_ART_CACHE_BYTES) break
            val len = file.length()
            if (runCatching { file.delete() }.getOrDefault(false)) {
                total -= len
            }
        }
    }

    private fun executePost(
        model: String,
        apiKey: String,
        body: JSONObject
    ): ImageHttpResult {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent")
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 10_000
                readTimeout = 35_000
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
                ImageHttpResult.Ok(text)
            } else {
                val reason = when (code) {
                    401, 403 -> if (text.contains("API_KEY", ignoreCase = true) || text.contains("permission", ignoreCase = true)) {
                        GeminiErrorReason.INVALID_KEY
                    } else {
                        GeminiErrorReason.SERVER_ERROR
                    }
                    429 -> GeminiErrorReason.QUOTA_EXCEEDED
                    else -> GeminiErrorReason.SERVER_ERROR
                }
                val detail = extractErrorMessage(text, apiKey)
                ImageHttpResult.Err(reason, code, detail)
            }
        } catch (e: Exception) {
            ImageHttpResult.Err(
                GeminiErrorReason.NETWORK_ERROR,
                0,
                e.localizedMessage?.take(120).orEmpty()
            )
        } finally {
            conn?.disconnect()
        }
    }

    private sealed class ImageHttpResult {
        data class Ok(val body: String) : ImageHttpResult()
        data class Err(val reason: GeminiErrorReason, val httpCode: Int, val detail: String) : ImageHttpResult()
    }

    companion object {
        val IMAGE_MODELS = listOf(
            "gemini-2.5-flash-image",
            "gemini-3.1-flash-image-preview",
            "gemini-2.0-flash-exp-image-generation"
        )

        private val SACRED_FIGURE_REGEX = Regex(
            pattern = "\\b(allah|god|lord|almighty|creator|prophet|prophets|nabi|rasool|rasul|messenger|muhammad|mohammad|mohammed|nuh|noah|yunus|jonah|ibrahim|abraham|musa|moses|isa|jesus|yusuf|joseph|adam|ismail|ishmael|sulaiman|solomon|dawud|david|ayyub|job|yaqub|jacob|angel|angels|jibreel|gabriel|mikail|sahaba|companion|companions)\\b|" +
                "(اللہ|خدا|رب|نبی|رسول|پیغمبر|محمد|نوح|یونس|ابراہیم|موسیٰ|عیسیٰ|یوسف|آدم|اسماعیل|فرشتہ|فرشتے|صحابہ)",
            option = RegexOption.IGNORE_CASE
        )

        private val VARIATION_MOODS = listOf(
            "warm golden morning sunlight, inviting wide storybook framing",
            "soft glowing afternoon light, gentle close-up picture-book composition",
            "dreamy pastel watercolor sky, airy panoramic children's book angle",
            "cozy warm lantern-lit twilight glow, charming storybook perspective",
            "fresh dewy spring palette, joyful bright children's watercolor vista"
        )

        /**
         * Returns true if text references God/Allah, any Prophet, Messenger, Companion, or Angel
         * so the illustration prompt is strictly restricted to symbolic, character-free scenery.
         */
        fun containsSacredFigureReference(text: String): Boolean {
            return SACRED_FIGURE_REGEX.containsMatchIn(text)
        }

        /**
         * Builds a strictly modest, kid-safe watercolor prompt for a story scene card.
         * Enforces zero depictions of God/Allah, Prophets, Companions, or Angels.
         */
        fun buildSafeIllustrationPrompt(
            story: StoryLesson,
            sceneSlot: Int,
            variationSeed: Int = 0
        ): String {
            val rawScene = sceneDescriptionForSlot(story, sceneSlot)
            val fullStoryText = buildString {
                append(story.englishTitle).append(' ')
                append(story.titleUrdu).append(' ')
                append(story.englishMoral).append(' ')
                append(rawScene)
            }
            val involvesSacredFigure = containsSacredFigureReference(fullStoryText)
            val sanitizedScene = sanitizeSceneText(rawScene, involvesSacredFigure, story.category)
            val mood = VARIATION_MOODS[Math.floorMod(variationSeed + sceneSlot, VARIATION_MOODS.size)]

            return buildString {
                append("Create a gentle, heartwarming children's picture-book watercolor illustration for ages 4 to 8. ")
                append("Scene to illustrate: $sanitizedScene. ")
                append("Lighting & composition: $mood. ")
                append("MANDATORY RESPECT & DECENCY RULES: ")
                append("1) NEVER depict God/Allah, any Prophet, Messenger, Companion, or Angel in any form—no human figure, face, hand, silhouette, glowing person, or divine figure whatsoever. ")
                if (involvesSacredFigure || story.category == StoryCategory.ISLAMIC) {
                    append("2) For this Islamic or sacred theme, illustrate ONLY peaceful symbolic scenery, nature, architecture, friendly animals, lanterns, crescent moon, water, flowers, or everyday modest household items—do NOT draw any sacred figures or human faces for religious scenes. ")
                } else {
                    append("2) Keep all characters (animals or modestly dressed children) cheerful, wholesome, and completely modest and decent. ")
                }
                append("3) Strictly G-rated and child-friendly: NO scary elements, NO violence, NO weapons, NO immodest clothing, NO romance, NO alcohol, NO text, NO letters, NO captions, and NO watermarks. ")
                append("4) Visual style: soft hand-painted watercolor on warm cream cotton paper, delicate pastel palette, gentle soft edges that blend cleanly into warm paper, 4:3 horizontal storybook illustration.")
            }
        }

        internal fun sceneDescriptionForSlot(story: StoryLesson, sceneSlot: Int): String {
            val fromPrompts = story.scenePrompts.getOrNull(sceneSlot)?.trim().orEmpty()
            if (fromPrompts.isNotBlank()) return fromPrompts

            val lines = story.lines
            if (lines.isEmpty()) return story.englishTitle
            return when (sceneSlot.coerceIn(0, 3)) {
                0 -> "${story.englishTitle}. ${lines.first().english}"
                1 -> lines[(lines.size / 3).coerceIn(0, lines.lastIndex)].english
                2 -> lines[((lines.size * 2) / 3).coerceIn(0, lines.lastIndex)].english
                else -> story.englishMoral.ifBlank { lines.last().english }
            }
        }

        internal fun sanitizeSceneText(
            rawScene: String,
            involvesSacredFigure: Boolean,
            category: StoryCategory
        ): String {
            val cleaned = GeminiByoClient.sanitizeReplyText(rawScene)
                .replace(SACRED_FIGURE_REGEX, "")
                .replace(Regex("\\s+"), " ")
                .trim()
                .take(260)

            return when {
                involvesSacredFigure -> {
                    val scenicHint = cleaned.ifBlank { "a peaceful sunlit valley with flowing water, palm trees, and gentle birds" }
                    "Peaceful symbolic nature landscape inspired by the setting (pure scenery with NO people or figures): $scenicHint"
                }
                cleaned.isBlank() && category == StoryCategory.ISLAMIC ->
                    "A peaceful lantern-lit courtyard garden with blooming roses, crescent moon, date palms, and warm hospitality"
                cleaned.isBlank() ->
                    "A cheerful sunlit meadow with gentle animals, wildflowers, and warm pastel clouds"
                else -> cleaned
            }
        }

        internal fun buildImageRequestBody(prompt: String): JSONObject {
            val safetySettings = JSONArray()
            GeminiByoClient.SAFETY_CATEGORIES.forEach { cat ->
                safetySettings.put(
                    JSONObject()
                        .put("category", cat)
                        .put("threshold", "BLOCK_LOW_AND_ABOVE")
                )
            }
            return JSONObject()
                .put(
                    "contents",
                    JSONArray().put(
                        JSONObject()
                            .put("role", "user")
                            .put("parts", JSONArray().put(JSONObject().put("text", prompt)))
                    )
                )
                .put("safetySettings", safetySettings)
                .put(
                    "generationConfig",
                    JSONObject()
                        .put("responseModalities", JSONArray().put("TEXT").put("IMAGE"))
                )
        }

        internal fun extractImageBytes(responseJson: String): ByteArray? {
            return runCatching {
                val root = JSONObject(responseJson)
                val candidates = root.optJSONArray("candidates") ?: return@runCatching null
                for (c in 0 until candidates.length()) {
                    val content = candidates.optJSONObject(c)?.optJSONObject("content") ?: continue
                    val parts = content.optJSONArray("parts") ?: continue
                    for (p in 0 until parts.length()) {
                        val part = parts.optJSONObject(p) ?: continue
                        val inline = part.optJSONObject("inlineData") ?: part.optJSONObject("inline_data") ?: continue
                        val mime = inline.optString("mimeType", inline.optString("mime_type", ""))
                        val b64 = inline.optString("data", "")
                        if (b64.isNotBlank() && (mime.isBlank() || mime.startsWith("image/", ignoreCase = true))) {
                            val bytes = Base64.decode(b64, Base64.DEFAULT)
                            if (bytes.isNotEmpty()) return@runCatching bytes
                        }
                    }
                }
                null
            }.getOrNull()
        }

        private fun extractErrorMessage(body: String, apiKey: String): String {
            val raw = runCatching {
                JSONObject(body).optJSONObject("error")?.optString("message").orEmpty()
            }.getOrDefault("")
            val safe = if (apiKey.isNotBlank()) raw.replace(apiKey, "[redacted]") else raw
            return safe.trim().take(160)
        }
    }
}
