package com.example.data

enum class StoryCategory(
    val labelEnglish: String,
    val labelUrdu: String,
    val emoji: String
) {
    GENERAL("General Stories", "سبق آموز کہانیاں", "📖"),
    ISLAMIC("Islamic Stories", "اسلامی کہانیاں", "🌙")
}

data class StoryVocabWord(
    val id: String,
    val urdu: String,
    val ttsUrdu: String = urdu,
    val english: String,
    val romanHint: String = "",
    val exampleUrdu: String = "",
    val exampleTtsUrdu: String = exampleUrdu,
    val exampleEnglish: String = "",
    val emoji: String = "✨",
    val meaningEnglish: String = "",
    val meaningUrdu: String = "",
    val originEnglish: String = "",
    val originUrdu: String = ""
) {
    /** Individual Urdu base letters for teaching kids how the word is spelled. */
    val urduLetters: List<String>
        get() = urdu
            .replace(Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u200C\\u200D۔،؟!.,\\s]"), "")
            .map { it.toString() }

    /** Individual English uppercase letters for teaching kids how the word is spelled. */
    val englishLetters: List<String>
        get() = english
            .filter { it in 'a'..'z' || it in 'A'..'Z' }
            .uppercase()
            .map { it.toString() }
}

data class StoryLine(
    val urdu: String,
    val ttsUrdu: String = urdu,
    val romanForTts: String,
    val english: String = ""
)

data class StoryQuestion(
    val promptUrdu: String,
    val optionsUrdu: List<String>,
    val correctIndex: Int,
    val promptEnglish: String = "",
    val optionsEnglish: List<String> = emptyList()
)

data class StoryLesson(
    val id: String,
    val titleUrdu: String,
    val subtitleUrdu: String,
    val englishTitle: String,
    val emoji: String,
    val colorHex: Long,
    val lines: List<StoryLine>,
    val moralUrdu: String,
    val moralTtsUrdu: String = moralUrdu,
    val moralRomanForTts: String,
    val question: StoryQuestion? = null,
    val category: StoryCategory = StoryCategory.GENERAL,
    val englishSubtitle: String = "",
    val englishMoral: String = "",
    val vocabulary: List<StoryVocabWord> = emptyList(),
    val isAiGenerated: Boolean = false,
    val scenePrompts: List<String> = emptyList()
)
