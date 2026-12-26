package com.example.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StoryLesson
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Controls how the watercolor illustration smoothly dissolves into the warm cotton book paper
 * across all four borders and especially where it meets the story text.
 */
enum class BookArtFade {
    TOP_SOFT,    // Text sits above the illustration on open paper
    BOTTOM_SOFT, // Illustration sits above the text, dissolving down into open paper
    ALL_AROUND   // Moral finale page vignette floating inside warm paper
}

/**
 * Seamless watercolor picture-book illustration that fades softly across all four borders
 * into the warm paper page so zero harsh seams or rectangular edges appear.
 * Supports per-page scene artwork with gentle Crossfade transitions and joyful tap sparkles.
 */
@Composable
fun StoryBookPageArtwork(
    story: StoryLesson,
    pageIndex: Int,
    fadeStyle: BookArtFade,
    paperColor: Color,
    isMoralPage: Boolean,
    onTapPicture: () -> Unit,
    modifier: Modifier = Modifier
) {
    val artworkRes = storyPageArtworkRes(story, pageIndex, isMoralPage)
    val scope = rememberCoroutineScope()
    val bounceScale = remember { Animatable(1f) }
    val sparkleBurst = remember { Animatable(0f) }

    val transition = rememberInfiniteTransition(label = "storybook_sparkle")
    val twinkle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkle"
    )

    // Subtle per-page focal pan (only shifts framing cleanly for single-image custom AI stories)
    val isMultiScene = hasMultiSceneArtwork(story)
    val focalAlignment = when {
        isMoralPage || isMultiScene -> Alignment.Center
        pageIndex % 4 == 0 -> Alignment.Center
        pageIndex % 4 == 1 -> Alignment.CenterStart
        pageIndex % 4 == 2 -> Alignment.CenterEnd
        else -> Alignment.TopCenter
    }

    val zoom = if (isMoralPage || isMultiScene) 1.0f else when (pageIndex % 3) {
        0 -> 1.0f
        1 -> 1.05f
        else -> 1.03f
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = bounceScale.value
                scaleY = bounceScale.value
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                onTapPicture()
                scope.launch {
                    bounceScale.snapTo(0.985f)
                    bounceScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
                scope.launch {
                    sparkleBurst.snapTo(0f)
                    sparkleBurst.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
                    )
                    sparkleBurst.snapTo(0f)
                }
            }
    ) {
        // Core watercolor painting with gentle crossfade when switching story scenes
        Crossfade(
            targetState = artworkRes,
            animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing),
            label = "scene_artwork"
        ) { targetRes ->
            StoryIllustrationImage(
                drawableRes = targetRes,
                contentDescription = story.englishTitle,
                contentScale = ContentScale.Crop,
                alignment = focalAlignment,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                    }
            )
        }

        // Ultra-smooth multi-stop vertical watercolor feather into the warm paper
        val verticalBrush = when (fadeStyle) {
            BookArtFade.TOP_SOFT -> Brush.verticalGradient(
                0.00f to paperColor,
                0.07f to paperColor.copy(alpha = 0.90f),
                0.18f to paperColor.copy(alpha = 0.54f),
                0.31f to paperColor.copy(alpha = 0.18f),
                0.42f to Color.Transparent,
                0.73f to Color.Transparent,
                0.86f to paperColor.copy(alpha = 0.36f),
                0.95f to paperColor.copy(alpha = 0.84f),
                1.00f to paperColor
            )
            BookArtFade.BOTTOM_SOFT -> Brush.verticalGradient(
                0.00f to paperColor,
                0.05f to paperColor.copy(alpha = 0.84f),
                0.14f to paperColor.copy(alpha = 0.36f),
                0.27f to Color.Transparent,
                0.58f to Color.Transparent,
                0.69f to paperColor.copy(alpha = 0.18f),
                0.82f to paperColor.copy(alpha = 0.54f),
                0.93f to paperColor.copy(alpha = 0.90f),
                1.00f to paperColor
            )
            BookArtFade.ALL_AROUND -> Brush.verticalGradient(
                0.00f to paperColor,
                0.08f to paperColor.copy(alpha = 0.86f),
                0.20f to paperColor.copy(alpha = 0.32f),
                0.32f to Color.Transparent,
                0.68f to Color.Transparent,
                0.80f to paperColor.copy(alpha = 0.32f),
                0.92f to paperColor.copy(alpha = 0.86f),
                1.00f to paperColor
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(verticalBrush)
        )

        // Ultra-smooth multi-stop horizontal feather across BOTH side borders
        val outerStop = if (fadeStyle == BookArtFade.ALL_AROUND) 0.24f else 0.19f
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0.00f to paperColor,
                        (outerStop * 0.28f) to paperColor.copy(alpha = 0.82f),
                        (outerStop * 0.62f) to paperColor.copy(alpha = 0.32f),
                        outerStop to Color.Transparent,
                        (1f - outerStop) to Color.Transparent,
                        (1f - outerStop * 0.62f) to paperColor.copy(alpha = 0.32f),
                        (1f - outerStop * 0.28f) to paperColor.copy(alpha = 0.82f),
                        1.00f to paperColor
                    )
                )
        )

        // Delicate radial corner mist so rounded/outer corners dissolve organically into cotton paper
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.radialGradient(
                    0.00f to Color.Transparent,
                    0.62f to Color.Transparent,
                    0.86f to paperColor.copy(alpha = 0.35f),
                    1.00f to paperColor.copy(alpha = 0.88f),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = maxOf(w, h) * 0.62f
                ),
                size = size
            )

            // Gentle twinkling dust motes inside the painted area
            val starCount = if (isMoralPage) 8 else 3
            for (i in 0 until starCount) {
                val x = w * (((i * 31 + pageIndex * 17) % 66 + 17) / 100f)
                val y = h * (((i * 23 + pageIndex * 11) % 52 + 24) / 100f)
                val alpha = 0.20f + 0.45f * (0.5f + 0.5f * sin(twinkle * 2f * PI.toFloat() + i * 1.4f))
                drawCircle(
                    color = Color(0xFFFFFBEB).copy(alpha = alpha),
                    radius = 3.0f + (i % 2) * 1.5f,
                    center = Offset(x, y)
                )
            }

            // Joyful burst of golden sparkles when the child taps the picture!
            val burst = sparkleBurst.value
            if (burst > 0f && burst < 1f) {
                val center = Offset(w * 0.5f, h * 0.5f)
                val maxR = minOf(w, h) * 0.42f * burst
                val alpha = (1f - burst).coerceIn(0f, 1f)
                repeat(10) { i ->
                    val angle = (i * 36f) * (PI / 180f).toFloat()
                    val pos = Offset(
                        x = center.x + cos(angle) * maxR,
                        y = center.y + sin(angle) * maxR
                    )
                    drawCircle(
                        color = (if (i % 2 == 0) Color(0xFFF59E0B) else Color(0xFFFFFBEB)).copy(alpha = alpha),
                        radius = (9f * (1f - burst * 0.5f)),
                        center = pos
                    )
                }
            }
        }
    }
}

@Composable
fun StoryOrnamentDivider(
    accent: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 36.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, accent.copy(alpha = 0.35f))
                    )
                )
        )
        Text(
            text = "✦",
            fontSize = 11.sp,
            color = accent.copy(alpha = 0.65f)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(accent.copy(alpha = 0.35f), Color.Transparent)
                    )
                )
        )
    }
}
