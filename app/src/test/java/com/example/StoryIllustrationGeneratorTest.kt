package com.example

import android.util.Base64
import androidx.test.core.app.ApplicationProvider
import com.example.audio.BilingualStoryParser
import com.example.audio.GeminiByoClient
import com.example.audio.StoryIllustrationGenerator
import com.example.data.SecureApiKeyStore
import com.example.data.StoryCategory
import com.example.data.StoryLesson
import com.example.data.StoryLine
import com.example.ui.screens.storySceneSlot
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StoryIllustrationGeneratorTest {

    private fun sampleStory(
        category: StoryCategory = StoryCategory.GENERAL,
        title: String = "The Kind Little Sparrow",
        titleUrdu: String = "ننھی مہربان چڑیا",
        scenePrompts: List<String> = listOf(
            "A cheerful brown sparrow perched on a sunny garden fence",
            "Two friendly birds sharing seeds under a mango tree",
            "A cozy woven nest resting among green leaves",
            "A peaceful golden sunrise over a blooming meadow"
        )
    ): StoryLesson = StoryLesson(
        id = "ai_story_test_1",
        category = category,
        titleUrdu = titleUrdu,
        subtitleUrdu = "بچوں کی کہانی",
        englishTitle = title,
        emoji = "🐦",
        colorHex = 0xFF0E7490L,
        lines = listOf(
            StoryLine("ننھی چڑیا ایک باغ میں رہتی تھی۔", "Nanhi chiriya ek baagh mein rehti thi.", "A little sparrow lived in a bright garden."),
            StoryLine("اس نے اپنے دانے بانٹے۔", "Us ne apne daane baante.", "She shared her seeds with a hungry friend."),
            StoryLine("دونوں پرندے خوشی سے گانے لگے۔", "Donon parinde khushi se gaane lage.", "Both birds sang happily together."),
            StoryLine("باغ بہت پرسکون لگ رہا تھا۔", "Baagh bahut pursukoon lag raha tha.", "The garden felt warm and peaceful."),
            StoryLine("مہربانی سب کو خوشی دیتی ہے۔", "Meherbani sab ko khushi deti hai.", "Kindness brings joy to everyone.")
        ),
        moralUrdu = "بانٹنے سے خوشی بڑھتی ہے۔",
        moralRomanForTts = "Baantne se khushi barhti hai.",
        englishMoral = "Sharing brings joy to everyone.",
        scenePrompts = scenePrompts,
        isAiGenerated = true
    )

    @Test
    fun `sacred figure detector catches English and Urdu references and avoids normal words`() {
        assertTrue(StoryIllustrationGenerator.containsSacredFigureReference("Prophet Yunus in the calm sea"))
        assertTrue(StoryIllustrationGenerator.containsSacredFigureReference("Remembering Allah with gratitude"))
        assertTrue(StoryIllustrationGenerator.containsSacredFigureReference("God created the bright stars"))
        assertTrue(StoryIllustrationGenerator.containsSacredFigureReference("Angel Jibreel brought glad tidings"))
        assertTrue(StoryIllustrationGenerator.containsSacredFigureReference("نبی کریم کی مہربانی"))
        assertTrue(StoryIllustrationGenerator.containsSacredFigureReference("اللہ کا شکر ادا کرو"))

        assertFalse(StoryIllustrationGenerator.containsSacredFigureReference("A cheerful rabbit sharing fresh carrots in a garden"))
        assertFalse(StoryIllustrationGenerator.containsSacredFigureReference("A quiet lantern glowing beside date palms at sunset"))
    }

    @Test
    fun `safe illustration prompt forbids Prophets and God and strips sacred figure names`() {
        val sacredStory = sampleStory(
            category = StoryCategory.ISLAMIC,
            title = "Prophet Nuh and the Peaceful Rain",
            titleUrdu = "حضرت نوح اور بارش",
            scenePrompts = listOf(
                "Prophet Nuh standing beside a large wooden ship thanking Allah",
                "Gentle rain falling over calm ocean waves with a dove",
                "Sunlight breaking through clouds over green hills",
                "A rainbow arching over a peaceful valley"
            )
        )

        val prompt = StoryIllustrationGenerator.buildSafeIllustrationPrompt(
            story = sacredStory,
            sceneSlot = 0,
            variationSeed = 0
        )

        assertTrue(prompt.contains("NEVER depict God/Allah, any Prophet, Messenger, Companion, or Angel"))
        assertTrue(prompt.contains("Strictly G-rated and child-friendly"))
        assertTrue(prompt.contains("pure scenery with NO people or figures"))
        assertFalse("Prompt scene should strip Prophet name", prompt.contains("Prophet Nuh"))
        assertFalse("Prompt scene should strip Allah from scene description", prompt.contains("thanking Allah"))
    }

    @Test
    fun `variationSeed produces distinct shuffled lighting moods for card redraws`() {
        val story = sampleStory()
        val p0 = StoryIllustrationGenerator.buildSafeIllustrationPrompt(story, sceneSlot = 1, variationSeed = 0)
        val p1 = StoryIllustrationGenerator.buildSafeIllustrationPrompt(story, sceneSlot = 1, variationSeed = 1)
        val p2 = StoryIllustrationGenerator.buildSafeIllustrationPrompt(story, sceneSlot = 1, variationSeed = 2)

        assertNotEquals(p0, p1)
        assertNotEquals(p1, p2)
    }

    @Test
    fun `image request JSON requests TEXT and IMAGE modalities with strict safety thresholds`() {
        val body = StoryIllustrationGenerator.buildImageRequestBody("A sunny meadow with wildflowers")
        val modalities = body.getJSONObject("generationConfig").getJSONArray("responseModalities")
        assertEquals(2, modalities.length())
        assertEquals("TEXT", modalities.getString(0))
        assertEquals("IMAGE", modalities.getString(1))

        val safetySettings = body.getJSONArray("safetySettings")
        assertEquals(GeminiByoClient.SAFETY_CATEGORIES.size, safetySettings.length())
        for (i in 0 until safetySettings.length()) {
            assertEquals("BLOCK_LOW_AND_ABOVE", safetySettings.getJSONObject(i).getString("threshold"))
        }
    }

    @Test
    fun `extractImageBytes decodes inlineData image payloads`() {
        val raw = byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x01, 0x02, 0x03)
        val b64 = Base64.encodeToString(raw, Base64.NO_WRAP)
        val json = """
            {
              "candidates": [
                {
                  "content": {
                    "parts": [
                      { "text": "Here is your watercolor scene." },
                      { "inlineData": { "mimeType": "image/png", "data": "$b64" } }
                    ]
                  }
                }
              ]
            }
        """.trimIndent()

        val extracted = StoryIllustrationGenerator.extractImageBytes(json)
        assertNotNull(extracted)
        assertArrayEquals(raw, extracted)
    }

    @Test
    fun `bilingual story parser preserves modest scenePrompts`() {
        val rawJson = """
            {
              "englishTitle": "The Helpful Squirrel",
              "titleUrdu": "مددگار گلہری",
              "emoji": "🐿️",
              "scenePrompts": [
                "A cheerful squirrel holding acorns on a sunny oak branch",
                "A small bird and squirrel sharing food by a garden stream",
                "Warm autumn leaves glowing softly around a cozy tree hollow",
                "A peaceful forest clearing bathed in gentle golden morning light"
              ],
              "lines": [
                {"english": "A little squirrel found sweet acorns.", "urdu": "ننھی گلہری کو میٹھے دانے ملے۔"},
                {"english": "She saw a hungry robin nearby.", "urdu": "اس نے پاس ایک بھوکا پرندہ دیکھا۔"},
                {"english": "She happily shared her basket.", "urdu": "اس نے خوشی سے اپنی ٹوکری بانٹی۔"},
                {"english": "Both friends smiled in the sunshine.", "urdu": "دونوں دوست دھوپ میں مسکرا دیے۔"}
              ],
              "englishMoral": "Helping others fills our hearts with joy.",
              "moralUrdu": "دوسروں کی مدد دل کو خوش کرتی ہے۔"
            }
        """.trimIndent()

        val parsed = BilingualStoryParser.parseBilingualStoryJson(rawJson, StoryCategory.GENERAL)
        assertNotNull(parsed)
        assertEquals(4, parsed!!.scenePrompts.size)
        assertTrue(parsed.scenePrompts[0].contains("squirrel"))
    }

    @Test
    fun `storySceneSlot maps pages across 4 slots and moral page to final slot`() {
        val story = sampleStory()
        assertEquals(0, storySceneSlot(story, pageIndex = 0, isMoralPage = false))
        assertEquals(3, storySceneSlot(story, pageIndex = 5, isMoralPage = true))
        for (page in story.lines.indices) {
            val slot = storySceneSlot(story, pageIndex = page, isMoralPage = false)
            assertTrue("Slot $slot out of bounds", slot in 0..3)
        }
    }

    @Test
    fun `secure store keeps AI story drawings disabled when no parent key is saved`() {
        val store = SecureApiKeyStore(ApplicationProvider.getApplicationContext())
        store.clearApiKey()
        assertFalse(store.config.value.hasKey)
        assertFalse(store.config.value.useAiStoryArt)

        // Enabling AI drawings without a parent key must remain gated off
        store.setUseAiStoryArt(true)
        assertFalse(store.config.value.useAiStoryArt)

        store.setUseAiStoryArt(false)
        assertFalse(store.config.value.useAiStoryArt)
    }
}
