package com.example

import com.example.audio.GeminiTtsCache
import com.example.data.BilingualStoriesData
import com.example.data.StoryCategory
import com.example.data.StoryWordOrigins
import com.example.ui.StoriesViewModel
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Exports every spoken English & Urdu phrase from all 19 built-in bilingual stories
 * (titles, lines, morals, vocabulary words, example sentences, word origin summaries,
 * quiz prompts, Talk Together prompts, Urdu letter names, English A-Z letters, and praise)
 * into `scripts/qaida_audio_manifest.json` using the exact runtime cache hash function.
 *
 * Also audits bundled `.m4a` coverage in `app/src/main/assets/qaida_audio/`.
 */
class QaidaAudioManifestExporterTest {

    private data class Entry(
        val category: String,
        val raw: String,
        val vocalized: String,
        val ttsText: String,
        val hash: String,
        val languageCode: String = "ur-PK"
    )

    @Test
    fun exportBundledAudioManifest() {
        val byHash = LinkedHashMap<String, Entry>()

        fun add(category: String, raw: String, languageCode: String = "ur-PK") {
            val clean = raw.trim()
            if (clean.isBlank()) return
            val cacheKey = GeminiTtsCache.normalizeKey(clean, languageCode)
            if (cacheKey.isBlank()) return
            val hash = GeminiTtsCache.hashForNormalizedKey(cacheKey)
            val ttsText = if (languageCode.startsWith("ur", ignoreCase = true)) cacheKey else clean
            byHash.putIfAbsent(hash, Entry(category, clean, cacheKey, ttsText, hash, languageCode))
        }

        // 1. Praise phrases
        add("praise", "شاباش!", "ur-PK")
        add("praise", "بہت خوب!", "ur-PK")
        add("praise", "بالکل درست جواب!", "ur-PK")
        add("praise", "شاباش! بہت خوب!", "ur-PK")
        add("praise", "شاباش! بالکل درست جواب!", "ur-PK")
        add("praise_en", "Great job!", "en-US")
        add("praise_en", "Great reading!", "en-US")
        add("praise_en", "Correct answer!", "en-US")

        // 2. English A-Z letters for vocab letter tiles
        for (ch in 'A'..'Z') {
            add("english_letters", ch.toString(), "en-US")
        }

        // 3. Urdu letter names (exact strings spoken by StoriesViewModel.speakLetterFromVocab)
        for ((_, namePair) in StoriesViewModel.URDU_LETTER_NAMES) {
            add("urdu_letters", namePair.first, "ur-PK")
        }

        // 4. All 19 built-in bilingual stories (every tappable / narrated phrase)
        val unmappedUrduLetters = linkedSetOf<String>()
        for (story in BilingualStoriesData.allStories) {
            add("story_titles_ur", story.titleUrdu, "ur-PK")
            add("story_titles_en", story.englishTitle, "en-US")
            add("story_morals_ur", story.moralTtsUrdu, "ur-PK")
            if (story.englishMoral.isNotBlank()) {
                add("story_morals_en", story.englishMoral, "en-US")
            }

            for (line in story.lines) {
                add("story_lines_ur", line.ttsUrdu, "ur-PK")
                if (line.english.isNotBlank()) {
                    add("story_lines_en", line.english, "en-US")
                }
            }

            for (vocab in story.vocabulary) {
                add("vocab_ur", vocab.ttsUrdu, "ur-PK")
                add("vocab_en", vocab.english, "en-US")
                if (vocab.exampleTtsUrdu.isNotBlank()) {
                    add("vocab_examples_ur", vocab.exampleTtsUrdu, "ur-PK")
                }
                if (vocab.exampleEnglish.isNotBlank()) {
                    add("vocab_examples_en", vocab.exampleEnglish, "en-US")
                }

                // Word Origin spoken summaries (exact strings from StoryVocabCard.kt)
                val guide = StoryWordOrigins.guideFor(vocab)
                val originSpokenEn = "${vocab.english}. ${guide.meaningEnglish} ${guide.originEnglish}"
                add("vocab_origins_en", originSpokenEn, "en-US")
                val originSpokenUr = "${guide.meaningUrdu} ${guide.originUrdu}".trim()
                if (originSpokenUr.isNotBlank()) {
                    add("vocab_origins_ur", originSpokenUr, "ur-PK")
                }

                for (letter in vocab.urduLetters) {
                    if (letter !in StoriesViewModel.URDU_LETTER_NAMES) {
                        unmappedUrduLetters.add(letter)
                    }
                }
            }

            // Story comprehension quiz prompts
            story.question?.let { q ->
                add("story_quiz_ur", q.promptUrdu, "ur-PK")
                add("story_quiz_en", q.promptEnglish, "en-US")
            }

            // Talk Together reflection prompts (exact strings from PostStoryActivities.kt)
            add(
                "talk_together_en",
                "What is your favorite part of \"${story.englishTitle}\" and why?",
                "en-US"
            )
            add(
                "talk_together_ur",
                "آپ کو \"${story.titleUrdu}\" کا سب سے اچھا حصہ کون سا لگا اور کیوں؟",
                "ur-PK"
            )
            if (story.category == StoryCategory.ISLAMIC) {
                add(
                    "talk_together_en",
                    "How can we remember this good habit or dua in our day today?",
                    "en-US"
                )
                add(
                    "talk_together_ur",
                    "ہم آج اپنے دن میں اس اچھی عادت یا دعا کو کیسے یاد رکھ سکتے ہیں؟",
                    "ur-PK"
                )
            } else {
                add(
                    "talk_together_en",
                    "What would you do if you were in this story? Share one kind or smart idea!",
                    "en-US"
                )
                add(
                    "talk_together_ur",
                    "اگر آپ اس کہانی میں ہوتے تو کیا کرتے؟ ایک اچھی یا سمجھداری کی بات بتائیں!",
                    "ur-PK"
                )
            }
        }

        for (letter in unmappedUrduLetters) {
            add("urdu_letters", letter, "ur-PK")
        }

        val json = buildString {
            appendLine("{")
            appendLine("  \"version\": 4,")
            appendLine("  \"clipCount\": ${byHash.size},")
            appendLine("  \"entries\": [")
            val entries = byHash.values.toList()
            entries.forEachIndexed { idx, e ->
                val comma = if (idx < entries.lastIndex) "," else ""
                appendLine(
                    "    {\"hash\": \"${e.hash}\", \"lang\": \"${e.languageCode}\", " +
                        "\"category\": \"${e.category}\", \"raw\": ${jsonEscape(e.raw)}, " +
                        "\"vocalized\": ${jsonEscape(e.vocalized)}, " +
                        "\"ttsText\": ${jsonEscape(e.ttsText)}}$comma"
                )
            }
            appendLine("  ]")
            appendLine("}")
        }

        val outFile = listOf(
            File("../scripts/qaida_audio_manifest.json"),
            File("scripts/qaida_audio_manifest.json")
        ).firstOrNull { it.parentFile?.exists() == true }
            ?: File("../scripts/qaida_audio_manifest.json").also { it.parentFile?.mkdirs() }

        outFile.writeText(json, Charsets.UTF_8)

        // Audit bundled asset coverage against app/src/main/assets/qaida_audio/
        val assetsDir = listOf(
            File("src/main/assets/qaida_audio"),
            File("app/src/main/assets/qaida_audio")
        ).firstOrNull { it.isDirectory }
        if (assetsDir != null) {
            val bundledHashes = assetsDir.listFiles()
                ?.filter { it.isFile && it.length() > 128L }
                ?.map { it.nameWithoutExtension.lowercase() }
                ?.toSet()
                .orEmpty()
            val matched = byHash.values.count { it.hash.lowercase() in bundledHashes }
            val missing = byHash.values.filter { it.hash.lowercase() !in bundledHashes }
            val orphanCount = bundledHashes.count { it !in byHash.keys.mapTo(HashSet()) { h -> h.lowercase() } }
            val missingByCategory = missing.groupingBy { "${it.category}(${it.languageCode})" }.eachCount()
            println(
                "AUDIO_AUDIT: manifest=${byHash.size}, bundled_files=${bundledHashes.size}, " +
                    "matched=$matched, missing=${missing.size}, orphan_legacy=$orphanCount, " +
                    "missing_by_category=$missingByCategory"
            )
        }

        assertTrue("Manifest should contain all 19 bilingual story entries", byHash.size > 400)
    }

    private fun jsonEscape(value: String): String = buildString(value.length + 2) {
        append('"')
        for (ch in value) {
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(ch)
            }
        }
        append('"')
    }
}
