package com.example.audio

import com.example.data.StoryCategory
import com.example.data.StoryLesson
import com.example.data.StoryLine
import com.example.data.StoryQuestion
import com.example.data.StoryVocabWord
import org.json.JSONArray
import org.json.JSONObject

sealed class DailyGenResult<out T> {
    data class Success<T>(val value: T) : DailyGenResult<T>()
    data class Error(val messageUrdu: String) : DailyGenResult<Nothing>()
}

/**
 * Pure-Kotlin prompt builder and JSON parser for optional parent-key "Today's New Story"
 * generation via [GeminiByoClient].
 */
object BilingualStoryParser {

    fun buildBilingualStoryPrompt(
        category: StoryCategory,
        topicHint: String = "",
        avoidTitles: List<String> = emptyList()
    ): String {
        val avoidText = avoidTitles.takeLast(12).joinToString(", ")
        return buildString {
            append("Write ONE delightful, heartwarming, strictly child-safe short story for a 6-year-old child learning to read BOTH English and Urdu. ")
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
            append("Use pure, authentic, Faseeh (فصیح) yet simple standard Pakistani/literary Urdu suitable for young children — avoid regional/Dakhni/Hyderabadi colloquialisms, Hindi/Sanskrit-leaning words, and awkward literal English translations (for example, write نظر آیا instead of دِکھا, واپس کر دیا instead of لوٹا دیا, مجھ سے پیار کرتی ہیں instead of مجھے پیار کرتی ہیں, کہا instead of casual بولا, آہستہ instead of دھیرے, خوشبو instead of سگندھ, انتظار instead of پرتیکشا, شکریہ instead of دھنیہ واد, مدد instead of سہایتا, خوبصورت instead of سندر, وقت instead of سمے; always maintain proper Urdu ergative نے and gender agreement). ")
            append("Include 4 to 5 useful new vocabulary words that actually appear in the story (single concrete words great for a 6-year-old to learn letters and sounds). ")
            append("Include one simple bilingual comprehension question with 3 options and `correctIndex` (0, 1, or 2). ")
            append("Also include `scenePrompts`: an array of 4 short, modest, kid-safe English watercolor illustration descriptions (beginning, middle 1, middle 2, moral/ending) matching the story. ")
            append("CRITICAL ILLUSTRATION RULE: `scenePrompts` must NEVER depict God/Allah, any Prophet, Messenger, Companion, or Angel in any form—for Islamic or prophetic stories, describe ONLY peaceful symbolic scenery, nature, architecture, animals, or everyday objects—and every scene must be 100% modest, wholesome, and decent for young kids.")
        }
    }

    fun parseBilingualStoryJson(raw: String, category: StoryCategory): StoryLesson? {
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

            val scenePromptsArr = obj.optJSONArray("scenePrompts") ?: JSONArray()
            val scenePrompts = buildList {
                for (i in 0 until scenePromptsArr.length()) {
                    val rawPrompt = GeminiByoClient.sanitizeReplyText(scenePromptsArr.optString(i))
                    if (rawPrompt.isNotBlank() &&
                        GeminiByoClient.checkLocalOutputSafety(rawPrompt) is SafetyCheckResult.Safe
                    ) {
                        add(rawPrompt.take(220))
                    }
                }
            }.take(4)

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
                isAiGenerated = true,
                scenePrompts = scenePrompts
            )
        }.getOrNull()
    }
}
