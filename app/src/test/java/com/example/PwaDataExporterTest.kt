package com.example

import com.example.audio.GeminiTtsCache
import com.example.data.BilingualStoriesData
import com.example.data.StorySparks
import com.example.data.StoryWordOrigins
import com.example.ui.StoriesViewModel
import com.example.ui.components.withAerab
import com.example.ui.screens.storyArtworkRes
import com.example.ui.screens.storyPageArtworkRes
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Single-source-of-truth exporter for the Progressive Web App (`pwa/data/stories.json`).
 *
 * Reads all built-in stories, per-page watercolor filenames, Urdu Aerab vocalization,
 * vocabulary words, letter names, Word Origin mini-guides, comprehension quizzes,
 * Talk Together sparks, and exact bundled `.m4a` audio hashes directly from Kotlin
 * so any update to the Android app automatically flows into the PWA on build/deploy.
 */
class PwaDataExporterTest {

    @Test
    fun exportPwaDataJson() {
        val resDir = listOf(
            File("src/main/res"),
            File("app/src/main/res")
        ).first { it.isDirectory }

        val audioDir = listOf(
            File("src/main/assets/qaida_audio"),
            File("app/src/main/assets/qaida_audio")
        ).first { it.isDirectory }

        val drawableFilesByBase = resDir.listFiles()
            ?.filter { it.isDirectory && it.name.startsWith("drawable") }
            ?.flatMap { dir -> dir.listFiles()?.filter { it.isFile }.orEmpty() }
            ?.associateBy { it.nameWithoutExtension }
            .orEmpty()

        val drawableIdToName = R.drawable::class.java.fields
            .mapNotNull { field ->
                runCatching { (field.get(null) as? Int)?.let { it to field.name } }.getOrNull()
            }
            .toMap()

        val bundledAudio = audioDir.listFiles()
            ?.filter { it.isFile && it.length() > 128L }
            ?.map { it.nameWithoutExtension.lowercase() }
            ?.toSet()
            .orEmpty()

        val missingAudio = mutableListOf<String>()
        val missingImages = mutableListOf<String>()

        fun resolveImage(drawableRes: Int): String {
            val base = drawableIdToName[drawableRes]
            val file = base?.let { drawableFilesByBase[it] }
            if (file == null) {
                missingImages.add("res=$drawableRes(base=$base)")
                return ""
            }
            return file.name
        }

        fun resolveAudio(raw: String, lang: String): String {
            val clean = raw.trim()
            if (clean.isBlank()) return ""
            val key = GeminiTtsCache.normalizeKey(clean, lang)
            if (key.isBlank()) return ""
            val hash = GeminiTtsCache.hashForNormalizedKey(key).lowercase()
            if (hash !in bundledAudio) {
                missingAudio.add("$lang:$clean($hash)")
                return ""
            }
            return hash
        }

        val heroImage = resolveImage(R.drawable.img_qaida_hero_1797532212397)

        val praiseMap = linkedMapOf(
            "shabashUr" to resolveAudio("شاباش!", "ur-PK"),
            "bahutKhoobUr" to resolveAudio("بہت خوب!", "ur-PK"),
            "correctUr" to resolveAudio("بالکل درست جواب!", "ur-PK"),
            "shabashGreatUr" to resolveAudio("شاباش! بہت خوب!", "ur-PK"),
            "shabashCorrectUr" to resolveAudio("شاباش! بالکل درست جواب!", "ur-PK"),
            "greatJobEn" to resolveAudio("Great job!", "en-US"),
            "greatReadingEn" to resolveAudio("Great reading!", "en-US"),
            "correctEn" to resolveAudio("Correct answer!", "en-US")
        )

        val englishLettersMap = linkedMapOf<String, String>()
        for (ch in 'A'..'Z') {
            englishLettersMap[ch.toString()] = resolveAudio(ch.toString(), "en-US")
        }

        val urduLettersList = StoriesViewModel.URDU_LETTER_NAMES.map { (glyph, pair) ->
            mapOf(
                "glyph" to glyph,
                "spokenName" to pair.first,
                "romanName" to pair.second,
                "audio" to resolveAudio(pair.first, "ur-PK")
            )
        }

        val stories = BilingualStoriesData.allStories.mapIndexed { idx, story ->
            val accentHex = String.format("#%06X", (story.colorHex and 0xFFFFFFL).toInt())
            val coverImg = resolveImage(storyArtworkRes(story))
            val moralImg = resolveImage(storyPageArtworkRes(story, story.lines.size, isMoralPage = true))

            val lines = story.lines.mapIndexed { pageIdx, line ->
                mapOf(
                    "index" to pageIdx,
                    "english" to line.english,
                    "urdu" to line.urdu,
                    "urduAerab" to line.urdu.withAerab(true),
                    "image" to resolveImage(storyPageArtworkRes(story, pageIdx, isMoralPage = false)),
                    "audioEn" to resolveAudio(line.english, "en-US"),
                    "audioUr" to resolveAudio(line.ttsUrdu, "ur-PK")
                )
            }

            val vocab = story.vocabulary.map { v ->
                val guide = StoryWordOrigins.guideFor(v)
                val originSpokenEn = "${v.english}. ${guide.meaningEnglish} ${guide.originEnglish}"
                val originSpokenUr = "${guide.meaningUrdu} ${guide.originUrdu}".trim()
                mapOf(
                    "id" to v.id,
                    "emoji" to v.emoji,
                    "english" to v.english,
                    "urdu" to v.urdu,
                    "urduAerab" to v.urdu.withAerab(true),
                    "romanHint" to v.romanHint,
                    "audioEn" to resolveAudio(v.english, "en-US"),
                    "audioUr" to resolveAudio(v.ttsUrdu, "ur-PK"),
                    "urduLetters" to v.urduLetters,
                    "englishLetters" to v.englishLetters,
                    "exampleEnglish" to v.exampleEnglish,
                    "exampleUrdu" to v.exampleUrdu,
                    "exampleUrduAerab" to v.exampleUrdu.withAerab(true),
                    "exampleAudioEn" to resolveAudio(v.exampleEnglish, "en-US"),
                    "exampleAudioUr" to resolveAudio(v.exampleTtsUrdu, "ur-PK"),
                    "meaningEnglish" to guide.meaningEnglish,
                    "meaningUrdu" to guide.meaningUrdu,
                    "originEnglish" to guide.originEnglish,
                    "originUrdu" to guide.originUrdu,
                    "originAudioEn" to resolveAudio(originSpokenEn, "en-US"),
                    "originAudioUr" to resolveAudio(originSpokenUr, "ur-PK")
                )
            }

            val quiz = story.question?.let { q ->
                mapOf(
                    "promptEnglish" to q.promptEnglish,
                    "promptUrdu" to q.promptUrdu,
                    "promptUrduAerab" to q.promptUrdu.withAerab(true),
                    "promptAudioEn" to resolveAudio(q.promptEnglish, "en-US"),
                    "promptAudioUr" to resolveAudio(q.promptUrdu, "ur-PK"),
                    "optionsEnglish" to q.optionsEnglish,
                    "optionsUrdu" to q.optionsUrdu,
                    "optionsUrduAerab" to q.optionsUrdu.map { it.withAerab(true) },
                    "correctIndex" to q.correctIndex
                )
            }

            val spark = StorySparks.sparkFor(story)
            val sparkMap = mapOf(
                "questionEn" to spark.questionEn,
                "questionUr" to spark.questionUr,
                "questionUrAerab" to spark.questionUr.withAerab(true),
                "questionAudioEn" to resolveAudio(spark.questionEn, "en-US"),
                "questionAudioUr" to resolveAudio(spark.questionUr, "ur-PK"),
                "choices" to spark.choices.map { ch ->
                    mapOf(
                        "emoji" to ch.emoji,
                        "labelEn" to ch.labelEn,
                        "labelUr" to ch.labelUr,
                        "labelUrAerab" to ch.labelUr.withAerab(true),
                        "reactionEn" to ch.reactionEn,
                        "reactionUr" to ch.reactionUr,
                        "reactionUrAerab" to ch.reactionUr.withAerab(true),
                        "reactionAudioEn" to resolveAudio(ch.reactionEn, "en-US"),
                        "reactionAudioUr" to resolveAudio(ch.reactionUr, "ur-PK")
                    )
                }
            )

            mapOf(
                "index" to (idx + 1),
                "id" to story.id,
                "category" to story.category.name,
                "categoryEn" to story.category.labelEnglish,
                "categoryUr" to story.category.labelUrdu,
                "emoji" to story.emoji,
                "accentHex" to accentHex,
                "coverImage" to coverImg,
                "titleEnglish" to story.englishTitle,
                "subtitleEnglish" to story.englishSubtitle,
                "titleUrdu" to story.titleUrdu,
                "titleUrduAerab" to story.titleUrdu.withAerab(true),
                "subtitleUrdu" to story.subtitleUrdu,
                "titleAudioEn" to resolveAudio(story.englishTitle, "en-US"),
                "titleAudioUr" to resolveAudio(story.titleUrdu, "ur-PK"),
                "lines" to lines,
                "moral" to mapOf(
                    "english" to story.englishMoral,
                    "urdu" to story.moralUrdu,
                    "urduAerab" to story.moralUrdu.withAerab(true),
                    "image" to moralImg,
                    "audioEn" to resolveAudio(story.englishMoral, "en-US"),
                    "audioUr" to resolveAudio(story.moralTtsUrdu, "ur-PK")
                ),
                "vocabulary" to vocab,
                "quiz" to quiz,
                "spark" to sparkMap
            )
        }

        val payload = linkedMapOf(
            "version" to 1,
            "appName" to "English Urdu Stories for Kids",
            "heroImage" to heroImage,
            "praise" to praiseMap,
            "englishLetters" to englishLettersMap,
            "urduLetters" to urduLettersList,
            "stories" to stories
        )

        val outFile = listOf(
            File("../pwa/data/stories.json"),
            File("pwa/data/stories.json")
        ).firstOrNull { it.parentFile?.parentFile?.exists() == true }
            ?: File("../pwa/data/stories.json")
        outFile.parentFile?.mkdirs()
        outFile.writeText(toJson(payload), Charsets.UTF_8)

        println(
            "PWA_DATA_EXPORTED: stories=${stories.size}, file=${outFile.path}, " +
                "missingAudio=${missingAudio.size}, missingImages=${missingImages.size}"
        )
        assertTrue("Missing audio clips for PWA: $missingAudio", missingAudio.isEmpty())
        assertTrue("Missing images for PWA: $missingImages", missingImages.isEmpty())
        assertTrue("Expected all 19 stories in PWA data", stories.size == 19)
    }

    private fun toJson(value: Any?, indent: Int = 0): String {
        val pad = "  ".repeat(indent)
        val childPad = "  ".repeat(indent + 1)
        return when (value) {
            null -> "null"
            is Boolean, is Number -> value.toString()
            is String -> jsonEscape(value)
            is Map<*, *> -> {
                if (value.isEmpty()) "{}"
                else value.entries.joinToString(
                    separator = ",\n",
                    prefix = "{\n",
                    postfix = "\n$pad}"
                ) { (k, v) -> "$childPad${jsonEscape(k.toString())}: ${toJson(v, indent + 1)}" }
            }
            is Iterable<*> -> {
                val list = value.toList()
                if (list.isEmpty()) "[]"
                else list.joinToString(
                    separator = ",\n",
                    prefix = "[\n",
                    postfix = "\n$pad]"
                ) { item -> "$childPad${toJson(item, indent + 1)}" }
            }
            else -> jsonEscape(value.toString())
        }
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
