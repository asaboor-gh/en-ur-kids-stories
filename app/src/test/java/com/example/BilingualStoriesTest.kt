package com.example

import com.example.audio.GeminiTtsCache
import com.example.data.BilingualStoriesData
import com.example.data.StoryCategory
import com.example.data.StoryWordOrigins
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BilingualStoriesTest {

    private val devanagariRegex = Regex("[\\u0900-\\u097F]")

    @Test
    fun allBuiltInBilingualStoriesAreCompleteAndClean() {
        val stories = BilingualStoriesData.allStories
        assertEquals("Expected 19 bilingual stories", 19, stories.size)

        val generalCount = stories.count { it.category == StoryCategory.GENERAL }
        val islamicCount = stories.count { it.category == StoryCategory.ISLAMIC }
        assertEquals("Expected 10 General stories", 10, generalCount)
        assertEquals("Expected 9 Islamic stories", 9, islamicCount)

        stories.forEach { story ->
            assertTrue("Story ${story.id} missing English title", story.englishTitle.isNotBlank())
            assertTrue("Story ${story.id} missing Urdu title", story.titleUrdu.isNotBlank())
            assertTrue("Story ${story.id} missing English moral", story.englishMoral.isNotBlank())
            assertTrue("Story ${story.id} should have 8 lines", story.lines.size == 8)
            assertEquals("Story ${story.id} should have 5 vocab words", 5, story.vocabulary.size)

            assertFalse("Devanagari in title ${story.id}", devanagariRegex.containsMatchIn(story.titleUrdu))
            assertFalse("Devanagari in moral ${story.id}", devanagariRegex.containsMatchIn(story.moralUrdu))
            assertFalse("Sukun in moralTtsUrdu ${story.id}", story.moralTtsUrdu.contains('\u0652'))

            story.lines.forEach { line ->
                assertTrue("Line in ${story.id} missing English", line.english.isNotBlank())
                assertTrue("Line in ${story.id} missing Urdu", line.urdu.isNotBlank())
                assertFalse("Devanagari in line of ${story.id}", devanagariRegex.containsMatchIn(line.urdu))
                assertFalse("Devanagari in ttsUrdu of ${story.id}", devanagariRegex.containsMatchIn(line.ttsUrdu))
                assertFalse("Sukun in ttsUrdu of ${story.id}", line.ttsUrdu.contains('\u0652'))
            }

            story.vocabulary.forEach { vocab ->
                assertTrue("Vocab ${vocab.id} missing English letters", vocab.englishLetters.isNotEmpty())
                assertTrue("Vocab ${vocab.id} missing Urdu letters", vocab.urduLetters.isNotEmpty())
                assertFalse("Devanagari in vocab ${vocab.id}", devanagariRegex.containsMatchIn(vocab.urdu))
                assertFalse("Sukun in vocab ttsUrdu ${vocab.id}", vocab.ttsUrdu.contains('\u0652'))
                val guide = StoryWordOrigins.guideFor(vocab)
                assertTrue("Vocab ${vocab.id} missing meaningEnglish", guide.meaningEnglish.isNotBlank())
                assertTrue("Vocab ${vocab.id} missing meaningUrdu", guide.meaningUrdu.isNotBlank())
                assertTrue("Vocab ${vocab.id} missing originEnglish", guide.originEnglish.isNotBlank())
                assertTrue("Vocab ${vocab.id} missing originUrdu", guide.originUrdu.isNotBlank())
            }

            val q = story.question
            assertTrue("Story ${story.id} missing quiz question", q != null)
            if (q != null) {
                assertTrue("Quiz promptEnglish blank in ${story.id}", q.promptEnglish.isNotBlank())
                assertTrue("Quiz optionsEnglish size mismatch in ${story.id}", q.optionsEnglish.size == q.optionsUrdu.size)
                assertTrue("Quiz correctIndex out of range in ${story.id}", q.correctIndex in q.optionsUrdu.indices)
            }
        }
    }

    @Test
    fun ttsCacheKeysAreIsolatedByLanguage() {
        val urKey = GeminiTtsCache.normalizeKey("Crow", "ur-PK")
        val enKey = GeminiTtsCache.normalizeKey("Crow", "en-US")
        assertNotEquals("Urdu and English cache keys must not collide", urKey, enKey)
        assertTrue(enKey.startsWith("en_v1_en-US:"))
    }
}
