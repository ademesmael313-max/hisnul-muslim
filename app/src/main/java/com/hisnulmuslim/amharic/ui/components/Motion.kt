package com.hisnulmuslim.amharic.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Springy press feedback: the surface dips a little under the finger and
 * springs back on release. Pair it with a `clickable` that shares [source].
 */
fun Modifier.pressable(
    source: MutableInteractionSource,
    scale: Float = 0.965f,
): Modifier = composed {
    val pressed by source.collectIsPressedAsState()
    val pressedScale by animateFloatAsState(
        targetValue = if (pressed) scale else 1f,
        animationSpec = spring(
            dampingRatio = 0.5f,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "press-scale",
    )
    graphicsLayer {
        scaleX = pressedScale
        scaleY = pressedScale
    }
}

/**
 * One-shot entrance: fades and lifts the content into place. Deliberately
 * finite (no infinite transition) so the UI test clock can still settle.
 */
@Composable
fun Modifier.entrance(
    delayMillis: Int = 0,
    durationMillis: Int = 420,
    distance: Float = 34f,
): Modifier {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = durationMillis,
                delayMillis = delayMillis,
                easing = FastOutSlowInEasing,
            ),
        )
    }
    return graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * distance
    }
}
