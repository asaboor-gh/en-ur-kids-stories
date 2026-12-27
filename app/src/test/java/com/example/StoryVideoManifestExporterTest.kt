package com.example

import com.example.audio.GeminiTtsCache
import com.example.audio.UrduPronunciationHelper
import com.example.data.BilingualStoriesData
import com.example.ui.StoriesViewModel
import com.example.ui.screens.storyArtworkRes
import com.example.ui.screens.storyPageArtworkRes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Exports all 19 built-in stories into `scripts/story_video_manifest.json` with exact
 * drawable filenames, per-page watercolor scenes, bundled Gemini audio hashes (title,
 * story lines, moral, vocabulary words, Urdu letter sounds, example sentences, quiz
 * prompt, and praise) so `scripts/generate_story_videos.py` can render 1080p YouTube
 * videos and 1280x720 thumbnails with zero drift from the Android app.
 */
class StoryVideoManifestExporterTest {

    @Test
    fun exportStoryVideoManifest() {
        val drawableNameById: Map<Int, String> = R.drawable::class.java.fields
            .mapNotNull { field ->
                runCatching { field.getInt(null) to field.name }.getOrNull()
            }
            .toMap()

        val drawableDir = listOf(
            File("src/main/res/drawable"),
            File("app/src/main/res/drawable")
        ).firstOrNull { it.isDirectory }
            ?: error("Could not locate app/src/main/res/drawable")

        val assetsDir = listOf(
            File("src/main/assets/qaida_audio"),
            File("app/src/main/assets/qaida_audio")
        ).firstOrNull { it.isDirectory }

        fun resolveDrawableFile(resId: Int): String {
            val baseName = drawableNameById[resId]
                ?: error("Unknown drawable resource ID: $resId")
            for (ext in listOf("jpg", "jpeg", "png", "webp")) {
                val candidate = File(drawableDir, "$baseName.$ext")
                if (candidate.isFile) return candidate.name
            }
            error("Drawable file not found for $baseName in ${drawableDir.absolutePath}")
        }

        fun hashFor(text: String, lang: String): String {
            val clean = text.trim()
            if (clean.isBlank()) return ""
            return GeminiTtsCache.hashForNormalizedKey(GeminiTtsCache.normalizeKey(clean, lang))
        }

        val shabashUrHash = hashFor("شاباش! بالکل درست جواب!", "ur-PK")
        val shabashSimpleUrHash = hashFor("شاباش!", "ur-PK")
        val greatReadingUrHash = hashFor("شاباش! بہت خوب!", "ur-PK")
        val correctEnHash = hashFor("Correct answer!", "en-US")
        val greatReadingEnHash = hashFor("Great reading!", "en-US")

        val missingAudioHashes = linkedSetOf<String>()
        fun checkHash(h: String) {
            if (h.isBlank() || assetsDir == null) return
            val f = File(assetsDir, "$h.m4a")
            if (!f.isFile || f.length() <= 128L) {
                missingAudioHashes.add(h)
            }
        }

        listOf(
            shabashUrHash,
            shabashSimpleUrHash,
            greatReadingUrHash,
            correctEnHash,
            greatReadingEnHash
        ).forEach(::checkHash)

        val stories = BilingualStoriesData.allStories
        val json = buildString {
            appendLine("{")
            appendLine("  \"version\": 1,")
            appendLine("  \"storyCount\": ${stories.size},")
            appendLine("  \"praiseAudio\": {")
            appendLine("    \"shabashCorrectUr\": ${jsonEscape(shabashUrHash)},")
            appendLine("    \"shabashUr\": ${jsonEscape(shabashSimpleUrHash)},")
            appendLine("    \"greatReadingUr\": ${jsonEscape(greatReadingUrHash)},")
            appendLine("    \"correctEn\": ${jsonEscape(correctEnHash)},")
            appendLine("    \"greatReadingEn\": ${jsonEscape(greatReadingEnHash)}")
            appendLine("  },")
            appendLine("  \"stories\": [")

            stories.forEachIndexed { storyIdx, story ->
                val coverFile = resolveDrawableFile(storyArtworkRes(story))
                val titleUrHash = hashFor(story.titleUrdu, "ur-PK")
                val titleEnHash = hashFor(story.englishTitle, "en-US")
                val moralUrHash = hashFor(story.moralTtsUrdu, "ur-PK")
                val moralEnHash = hashFor(story.englishMoral, "en-US")
                val moralScene = resolveDrawableFile(
                    storyPageArtworkRes(story, story.lines.size, isMoralPage = true)
                )
                listOf(titleUrHash, titleEnHash, moralUrHash, moralEnHash).forEach(::checkHash)

                val hexColor = String.format("#%06X", (story.colorHex and 0xFFFFFFL).toInt())

                appendLine("    {")
                appendLine("      \"index\": ${storyIdx + 1},")
                appendLine("      \"id\": ${jsonEscape(story.id)},")
                appendLine("      \"category\": ${jsonEscape(story.category.name)},")
                appendLine("      \"categoryUrdu\": ${jsonEscape(story.category.labelUrdu)},")
                appendLine("      \"categoryEnglish\": ${jsonEscape(story.category.labelEnglish)},")
                appendLine("      \"accentHex\": ${jsonEscape(hexColor)},")
                appendLine("      \"coverImage\": ${jsonEscape(coverFile)},")
                appendLine("      \"titleUrdu\": ${jsonEscape(story.titleUrdu)},")
                appendLine("      \"titleUrduAerab\": ${jsonEscape(UrduPronunciationHelper.displayWithAerab(story.titleUrdu, true))},")
                appendLine("      \"subtitleUrdu\": ${jsonEscape(story.subtitleUrdu)},")
                appendLine("      \"titleEnglish\": ${jsonEscape(story.englishTitle)},")
                appendLine("      \"subtitleEnglish\": ${jsonEscape(story.englishSubtitle)},")
                appendLine("      \"titleAudioUr\": ${jsonEscape(titleUrHash)},")
                appendLine("      \"titleAudioEn\": ${jsonEscape(titleEnHash)},")

                // Story lines
                appendLine("      \"lines\": [")
                story.lines.forEachIndexed { lineIdx, line ->
                    val sceneFile = resolveDrawableFile(
                        storyPageArtworkRes(story, lineIdx, isMoralPage = false)
                    )
                    val lineUrHash = hashFor(line.ttsUrdu, "ur-PK")
                    val lineEnHash = hashFor(line.english, "en-US")
                    checkHash(lineUrHash)
                    checkHash(lineEnHash)
                    val comma = if (lineIdx < story.lines.lastIndex) "," else ""
                    appendLine("        {")
                    appendLine("          \"page\": ${lineIdx + 1},")
                    appendLine("          \"sceneImage\": ${jsonEscape(sceneFile)},")
                    appendLine("          \"urdu\": ${jsonEscape(line.urdu)},")
                    appendLine("          \"urduAerab\": ${jsonEscape(UrduPronunciationHelper.displayWithAerab(line.urdu, true))},")
                    appendLine("          \"english\": ${jsonEscape(line.english)},")
                    appendLine("          \"audioUr\": ${jsonEscape(lineUrHash)},")
                    appendLine("          \"audioEn\": ${jsonEscape(lineEnHash)}")
                    appendLine("        }$comma")
                }
                appendLine("      ],")

                // Moral
                appendLine("      \"moral\": {")
                appendLine("        \"sceneImage\": ${jsonEscape(moralScene)},")
                appendLine("        \"urdu\": ${jsonEscape(story.moralUrdu)},")
                appendLine("        \"urduAerab\": ${jsonEscape(UrduPronunciationHelper.displayWithAerab(story.moralUrdu, true))},")
                appendLine("        \"english\": ${jsonEscape(story.englishMoral)},")
                appendLine("        \"audioUr\": ${jsonEscape(moralUrHash)},")
                appendLine("        \"audioEn\": ${jsonEscape(moralEnHash)}")
                appendLine("      },")

                // Vocabulary with per-letter Urdu breakdown + letter audio hashes!
                appendLine("      \"vocabulary\": [")
                story.vocabulary.forEachIndexed { vIdx, vocab ->
                    val wordUrHash = hashFor(vocab.ttsUrdu, "ur-PK")
                    val wordEnHash = hashFor(vocab.english, "en-US")
                    val exUrHash = hashFor(vocab.exampleTtsUrdu, "ur-PK")
                    val exEnHash = hashFor(vocab.exampleEnglish, "en-US")
                    listOf(wordUrHash, wordEnHash, exUrHash, exEnHash).forEach(::checkHash)
                    val vComma = if (vIdx < story.vocabulary.lastIndex) "," else ""

                    appendLine("        {")
                    appendLine("          \"id\": ${jsonEscape(vocab.id)},")
                    appendLine("          \"urdu\": ${jsonEscape(vocab.urdu)},")
                    appendLine("          \"urduAerab\": ${jsonEscape(UrduPronunciationHelper.displayWithAerab(vocab.urdu, true))},")
                    appendLine("          \"english\": ${jsonEscape(vocab.english)},")
                    appendLine("          \"romanHint\": ${jsonEscape(vocab.romanHint)},")
                    appendLine("          \"exampleUrdu\": ${jsonEscape(vocab.exampleUrdu)},")
                    appendLine("          \"exampleEnglish\": ${jsonEscape(vocab.exampleEnglish)},")
                    appendLine("          \"audioUr\": ${jsonEscape(wordUrHash)},")
                    appendLine("          \"audioEn\": ${jsonEscape(wordEnHash)},")
                    appendLine("          \"exampleAudioUr\": ${jsonEscape(exUrHash)},")
                    appendLine("          \"exampleAudioEn\": ${jsonEscape(exEnHash)},")
                    appendLine("          \"urduLetters\": [")
                    vocab.urduLetters.forEachIndexed { lIdx, letter ->
                        val spokenName = StoriesViewModel.URDU_LETTER_NAMES[letter]?.first ?: letter
                        val letterHash = hashFor(spokenName, "ur-PK")
                        checkHash(letterHash)
                        val lComma = if (lIdx < vocab.urduLetters.lastIndex) "," else ""
                        appendLine(
                            "            {\"letter\": ${jsonEscape(letter)}, " +
                                "\"spokenName\": ${jsonEscape(spokenName)}, " +
                                "\"audioUr\": ${jsonEscape(letterHash)}}$lComma"
                        )
                    }
                    appendLine("          ]")
                    appendLine("        }$vComma")
                }
                appendLine("      ],")

                // Comprehension quiz
                val q = story.question
                if (q != null) {
                    val qUrHash = hashFor(q.promptUrdu, "ur-PK")
                    val qEnHash = hashFor(q.promptEnglish, "en-US")
                    checkHash(qUrHash)
                    checkHash(qEnHash)
                    appendLine("      \"quiz\": {")
                    appendLine("        \"promptUrdu\": ${jsonEscape(q.promptUrdu)},")
                    appendLine("        \"promptEnglish\": ${jsonEscape(q.promptEnglish)},")
                    appendLine("        \"optionsUrdu\": [${q.optionsUrdu.joinToString(", ") { jsonEscape(it) }}],")
                    appendLine("        \"optionsEnglish\": [${q.optionsEnglish.joinToString(", ") { jsonEscape(it) }}],")
                    appendLine("        \"correctIndex\": ${q.correctIndex},")
                    appendLine("        \"promptAudioUr\": ${jsonEscape(qUrHash)},")
                    appendLine("        \"promptAudioEn\": ${jsonEscape(qEnHash)}")
                    appendLine("      }")
                } else {
                    appendLine("      \"quiz\": null")
                }

                val sComma = if (storyIdx < stories.lastIndex) "," else ""
                appendLine("    }$sComma")
            }

            appendLine("  ]")
            appendLine("}")
        }

        val outFile = listOf(
            File("../scripts/story_video_manifest.json"),
            File("scripts/story_video_manifest.json")
        ).firstOrNull { it.parentFile?.exists() == true }
            ?: File("../scripts/story_video_manifest.json").also { it.parentFile?.mkdirs() }

        outFile.writeText(json, Charsets.UTF_8)
        println("VIDEO_MANIFEST_EXPORTED: stories=${stories.size}, file=${outFile.path}, missingAudio=${missingAudioHashes.size}")
        assertEquals("All 19 built-in stories should be exported", 19, stories.size)
        assertTrue(
            "Every video manifest audio hash should exist in bundled qaida_audio (missing: $missingAudioHashes)",
            missingAudioHashes.isEmpty()
        )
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
