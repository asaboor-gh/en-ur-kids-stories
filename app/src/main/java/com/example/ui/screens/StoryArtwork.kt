package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.data.StoryCategory
import com.example.data.StoryLesson
import java.io.File

/**
 * Every built-in story (all 19: 10 General + 9 Islamic) maps 1-to-1 to its own unique
 * watercolor storybook cover illustration so zero duplicate drawings appear on the bookshelf.
 */
@DrawableRes
fun storyArtworkRes(story: StoryLesson): Int {
    return when (story.id) {
        // 10 General Stories
        "story_three_homes" -> R.drawable.img_story_three_homes
        "story_thirsty_crow" -> R.drawable.img_story_thirsty_crow
        "story_greedy_dog" -> R.drawable.img_story_greedy_dog
        "story_unity_strength" -> R.drawable.img_story_unity_strength
        "story_tortoise_hare" -> R.drawable.img_story_meadow_friends
        "story_lion_mouse" -> R.drawable.img_story_lion_mouse
        "story_truthful_boy" -> R.drawable.img_story_truthful_boy
        "story_ant_dove" -> R.drawable.img_story_ant_dove
        "story_honest_woodcutter" -> R.drawable.img_story_honest_woodcutter
        "story_beach_starfish" -> R.drawable.img_story_beach_starfish

        // 9 Islamic Stories
        "islamic_bismillah" -> R.drawable.img_story_bismillah
        "islamic_kindness_animal" -> R.drawable.img_story_desert_oasis
        "islamic_prophet_yunus" -> R.drawable.img_story_ocean_whale
        "islamic_prophet_nuh" -> R.drawable.img_story_prophet_nuh
        "islamic_sharing_dates" -> R.drawable.img_story_garden_courtyard
        "islamic_alhamdulillah" -> R.drawable.img_story_alhamdulillah
        "islamic_cave_spider" -> R.drawable.img_story_cave_protection
        "islamic_respect_parents" -> R.drawable.img_story_helping_parents
        "islamic_zamzam_well" -> R.drawable.img_story_zamzam_spring

        else -> customStoryScenicPalette(story).first()
    }
}

/**
 * Selects a curated sequence of 4 pure scenic, character-free watercolor paintings for
 * AI-generated "Today's Story" tales so they never show wrong/mismatched fable characters
 * (such as the tortoise & hare) and still transition smoothly across pages.
 */
private fun customStoryScenicPalette(story: StoryLesson): List<Int> {
    val text = buildString {
        append(story.englishTitle).append(' ')
        append(story.englishMoral).append(' ')
        story.lines.forEach { append(it.english).append(' ') }
    }.lowercase()

    return when {
        listOf("night", "moon", "star", "bedtime", "sleep", "dream", "firefly", "lantern").any { it in text } -> listOf(
            R.drawable.img_generic_starry_night,
            R.drawable.img_generic_meadow_morning,
            R.drawable.img_generic_rainbow_clouds,
            R.drawable.img_generic_starry_night
        )
        listOf("beach", "sea", "ocean", "shore", "wave", "sandcastle", "island").any { it in text } -> listOf(
            R.drawable.img_yunus_scene_shore,
            R.drawable.img_generic_rainbow_clouds,
            R.drawable.img_zamzam_scene_birds,
            R.drawable.img_generic_starry_night
        )
        listOf("desert", "oasis", "palm", "camel", "dune", "valley", "makkah", "madinah").any { it in text } -> listOf(
            R.drawable.img_cave_scene_madinah,
            R.drawable.img_zamzam_scene_hills,
            R.drawable.img_zamzam_scene_valley,
            R.drawable.img_zamzam_scene_birds
        )
        listOf("rain", "rainbow", "cloud", "storm", "umbrella", "puddle", "sky").any { it in text } -> listOf(
            R.drawable.img_generic_rainbow_clouds,
            R.drawable.img_generic_meadow_morning,
            R.drawable.img_zamzam_scene_birds,
            R.drawable.img_generic_starry_night
        )
        listOf("courtyard", "garden", "rose", "flower", "picnic", "date", "tea", "share", "neighbor").any { it in text } -> listOf(
            R.drawable.img_story_garden_courtyard,
            R.drawable.img_story_alhamdulillah,
            R.drawable.img_generic_meadow_morning,
            R.drawable.img_generic_rainbow_clouds
        )
        listOf("spring", "stream", "river", "water", "brook", "hill", "mountain").any { it in text } -> listOf(
            R.drawable.img_zamzam_scene_birds,
            R.drawable.img_generic_meadow_morning,
            R.drawable.img_generic_rainbow_clouds,
            R.drawable.img_generic_starry_night
        )
        story.category == StoryCategory.ISLAMIC -> listOf(
            R.drawable.img_story_garden_courtyard,
            R.drawable.img_cave_scene_madinah,
            R.drawable.img_generic_rainbow_clouds,
            R.drawable.img_generic_starry_night
        )
        else -> {
            // Rotate starting backdrop across timeless neutral nature paintings so each new story feels fresh
            val neutralPool = listOf(
                listOf(
                    R.drawable.img_generic_meadow_morning,
                    R.drawable.img_generic_rainbow_clouds,
                    R.drawable.img_story_alhamdulillah,
                    R.drawable.img_generic_starry_night
                ),
                listOf(
                    R.drawable.img_generic_rainbow_clouds,
                    R.drawable.img_generic_meadow_morning,
                    R.drawable.img_zamzam_scene_birds,
                    R.drawable.img_generic_starry_night
                ),
                listOf(
                    R.drawable.img_story_alhamdulillah,
                    R.drawable.img_generic_meadow_morning,
                    R.drawable.img_generic_rainbow_clouds,
                    R.drawable.img_story_garden_courtyard
                )
            )
            val idx = (story.id.hashCode() and Int.MAX_VALUE) % neutralPool.size
            neutralPool[idx]
        }
    }
}

fun hasMultiSceneArtwork(story: StoryLesson): Boolean = true

/**
 * Maps any page of an AI-generated story to one of 4 distinct scene card slots (0..3):
 * 0 = Opening/Cover, 1 = Middle Scene 1, 2 = Middle Scene 2, 3 = Moral/Ending.
 */
fun storySceneSlot(story: StoryLesson, pageIndex: Int, isMoralPage: Boolean): Int {
    if (isMoralPage) return 3
    val totalLines = story.lines.size.coerceAtLeast(1)
    return ((pageIndex * 4) / totalLines).coerceIn(0, 3)
}

/**
 * Resolves the exact scene watercolor illustration matching the current story page narrative.
 * Every built-in story (all 19: 10 General + 9 Islamic) transitions through 4–5 distinct watercolor
 * scenes as the tale unfolds, and AI-generated "Today's Story" tales cycle through neutral,
 * character-free scenic watercolors so no mismatched characters ever appear.
 */
@DrawableRes
fun storyPageArtworkRes(story: StoryLesson, pageIndex: Int, isMoralPage: Boolean): Int {
    return when (story.id) {
        // 10 General Stories
        "story_three_homes" -> when {
            isMoralPage -> R.drawable.img_homes_scene_moral
            pageIndex == 0 -> R.drawable.img_homes_scene_morning
            pageIndex == 1 -> R.drawable.img_story_three_homes
            pageIndex == 2 -> R.drawable.img_homes_scene_kashmir
            pageIndex == 3 -> R.drawable.img_homes_scene_pakistan
            pageIndex == 4 -> R.drawable.img_homes_scene_map
            pageIndex == 5 -> R.drawable.img_homes_scene_heart
            pageIndex == 6 -> R.drawable.img_homes_scene_family
            else -> R.drawable.img_homes_scene_tree
        }
        "story_thirsty_crow" -> when {
            isMoralPage || pageIndex >= 7 -> R.drawable.img_crow_scene_drink
            pageIndex <= 1 -> R.drawable.img_crow_scene_fly
            pageIndex in 2..4 -> R.drawable.img_story_thirsty_crow
            else -> R.drawable.img_crow_scene_pebble
        }
        "story_greedy_dog" -> when {
            isMoralPage || pageIndex >= 7 -> R.drawable.img_dog_scene_home
            pageIndex <= 1 -> R.drawable.img_dog_scene_bone
            pageIndex == 2 -> R.drawable.img_story_greedy_dog
            pageIndex in 3..4 -> R.drawable.img_dog_scene_reflection
            else -> R.drawable.img_dog_scene_splash
        }
        "story_unity_strength" -> when {
            isMoralPage || pageIndex >= 7 -> R.drawable.img_unity_scene_together
            pageIndex <= 2 -> R.drawable.img_unity_scene_argue
            pageIndex in 3..5 -> R.drawable.img_unity_scene_bundle
            else -> R.drawable.img_story_unity_strength
        }
        "story_tortoise_hare" -> when {
            isMoralPage || pageIndex >= 6 -> R.drawable.img_race_scene_finish
            pageIndex <= 1 -> R.drawable.img_story_meadow_friends
            pageIndex in 2..3 -> R.drawable.img_race_scene_start
            else -> R.drawable.img_race_scene_nap
        }
        "story_lion_mouse" -> when {
            isMoralPage || pageIndex >= 7 -> R.drawable.img_lion_scene_friends
            pageIndex <= 1 -> R.drawable.img_lion_scene_sleep
            pageIndex in 2..4 -> R.drawable.img_story_lion_mouse
            else -> R.drawable.img_lion_scene_net
        }
        "story_truthful_boy" -> when {
            isMoralPage || pageIndex >= 6 -> R.drawable.img_truth_scene_hug
            pageIndex <= 1 -> R.drawable.img_story_truthful_boy
            pageIndex in 2..3 -> R.drawable.img_truth_scene_glass
            else -> R.drawable.img_truth_scene_tell
        }
        "story_ant_dove" -> when {
            isMoralPage || pageIndex >= 7 -> R.drawable.img_story_ant_dove
            pageIndex <= 1 -> R.drawable.img_ant_scene_slip
            pageIndex in 2..4 -> R.drawable.img_ant_scene_float
            else -> R.drawable.img_ant_scene_save
        }
        "story_honest_woodcutter" -> when {
            isMoralPage || pageIndex >= 7 -> R.drawable.img_wood_scene_three
            pageIndex <= 2 -> R.drawable.img_story_honest_woodcutter
            pageIndex in 3..4 -> R.drawable.img_wood_scene_gold
            else -> R.drawable.img_wood_scene_silver
        }
        "story_beach_starfish" -> when {
            isMoralPage || pageIndex >= 6 -> R.drawable.img_beach_scene_team
            pageIndex <= 2 -> R.drawable.img_beach_scene_walk
            pageIndex == 3 -> R.drawable.img_story_beach_starfish
            else -> R.drawable.img_beach_scene_talk
        }

        // 9 Islamic Stories (respectful symbolic & everyday family scenes; no Prophets or God depicted)
        "islamic_bismillah" -> when {
            isMoralPage || pageIndex >= 5 -> R.drawable.img_bismillah_scene_school
            pageIndex <= 2 -> R.drawable.img_bismillah_scene_table
            pageIndex == 3 -> R.drawable.img_bismillah_scene_wash
            else -> R.drawable.img_story_bismillah
        }
        "islamic_kindness_animal" -> when {
            isMoralPage || pageIndex >= 6 -> R.drawable.img_kind_scene_drink
            pageIndex <= 1 -> R.drawable.img_kind_scene_desert
            pageIndex in 2..3 -> R.drawable.img_story_desert_oasis
            else -> R.drawable.img_kind_scene_shoe
        }
        "islamic_prophet_yunus" -> when {
            isMoralPage || pageIndex >= 7 -> R.drawable.img_yunus_scene_shore
            pageIndex <= 1 -> R.drawable.img_story_ocean_whale
            pageIndex in 2..3 -> R.drawable.img_yunus_scene_storm
            else -> R.drawable.img_yunus_scene_whale
        }
        "islamic_prophet_nuh" -> when {
            isMoralPage || pageIndex >= 7 -> R.drawable.img_nuh_scene_land
            pageIndex <= 2 -> R.drawable.img_nuh_scene_build
            pageIndex in 3..5 -> R.drawable.img_nuh_scene_rain
            else -> R.drawable.img_story_prophet_nuh
        }
        "islamic_sharing_dates" -> when {
            isMoralPage || pageIndex >= 5 -> R.drawable.img_dates_scene_friends
            pageIndex <= 1 -> R.drawable.img_dates_scene_basket
            pageIndex in 2..3 -> R.drawable.img_story_garden_courtyard
            else -> R.drawable.img_dates_scene_neighbor
        }
        "islamic_alhamdulillah" -> when {
            isMoralPage || pageIndex >= 5 -> R.drawable.img_alham_scene_dua
            pageIndex <= 1 -> R.drawable.img_alham_scene_window
            pageIndex == 2 -> R.drawable.img_story_alhamdulillah
            else -> R.drawable.img_alham_scene_breakfast
        }
        "islamic_cave_spider" -> when {
            isMoralPage || pageIndex >= 7 -> R.drawable.img_cave_scene_madinah
            pageIndex <= 2 -> R.drawable.img_cave_scene_hills
            pageIndex in 3..4 -> R.drawable.img_cave_scene_web
            else -> R.drawable.img_story_cave_protection
        }
        "islamic_respect_parents" -> when {
            isMoralPage || pageIndex >= 6 -> R.drawable.img_parents_scene_hug
            pageIndex <= 1 -> R.drawable.img_parents_scene_tired
            pageIndex == 2 -> R.drawable.img_story_helping_parents
            else -> R.drawable.img_parents_scene_water
        }
        "islamic_zamzam_well" -> when {
            isMoralPage || pageIndex >= 6 -> R.drawable.img_zamzam_scene_birds
            pageIndex <= 2 -> R.drawable.img_zamzam_scene_valley
            pageIndex == 3 -> R.drawable.img_zamzam_scene_hills
            else -> R.drawable.img_story_zamzam_spring
        }

        else -> {
            val palette = customStoryScenicPalette(story)
            val totalLines = story.lines.size.coerceAtLeast(1)
            val idx = when {
                isMoralPage -> palette.lastIndex
                else -> (pageIndex * palette.size) / totalLines
            }.coerceIn(0, palette.lastIndex)
            palette[idx]
        }
    }
}

@Composable
fun StoryIllustrationImage(
    @DrawableRes drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment = Alignment.Center,
    imageFilePath: String? = null
) {
    val fallbackPainter = painterResource(id = drawableRes)
    val previewPainter = if (LocalInspectionMode.current) fallbackPainter else null
    val model: Any = if (!imageFilePath.isNullOrBlank() && !LocalInspectionMode.current) {
        File(imageFilePath)
    } else {
        drawableRes
    }
    AsyncImage(
        model = model,
        contentDescription = contentDescription,
        placeholder = if (!imageFilePath.isNullOrBlank()) fallbackPainter else previewPainter,
        error = fallbackPainter,
        contentScale = contentScale,
        alignment = alignment,
        modifier = modifier
    )
}
