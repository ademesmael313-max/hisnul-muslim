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
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalInspectionMode
import com.hisnulmuslim.amharic.ui.theme.LocalReducedMotion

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
 * Remembers which entrance animations already ran on a screen.
 *
 * A `remember` inside a `LazyColumn` item dies with the item, so a plain
 * per-item animation would fade the content again every time it scrolls back
 * into view. One gate remembered at screen level keeps each entrance one-shot.
 */
@Stable
class EntranceGate {
    private val played = mutableSetOf<Any>()

    /** True the first time this key is seen on the screen, false afterwards. */
    internal fun claim(key: Any): Boolean = played.add(key)
}

/** Screen-level state for [Modifier.entrance]. */
@Composable
fun rememberEntranceGate(): EntranceGate = remember { EntranceGate() }

/**
 * One-shot entrance: fades and lifts the content into place the first time the
 * screen shows it. Deliberately finite (no infinite transition) so the UI test
 * clock can still settle.
 *
 * Pass the screen's [EntranceGate] and a stable [key] for content that lives in
 * a lazy list, so scrolling away and back does not replay the animation.
 *
 * In inspection mode (Android Studio previews) the content is returned settled,
 * because a static preview never advances the animation clock and would
 * otherwise show the screen blank.
 */
@Composable
fun Modifier.entrance(
    gate: EntranceGate,
    key: Any,
    delayMillis: Int = 0,
    durationMillis: Int = 420,
    distance: Float = 34f,
): Modifier {
    if (LocalInspectionMode.current || LocalReducedMotion.current) return this
    val animate = remember(key) { gate.claim(key) }
    val progress = remember(key) { Animatable(if (animate) 0f else 1f) }
    if (animate) {
        LaunchedEffect(key) {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = durationMillis,
                    delayMillis = delayMillis,
                    easing = FastOutSlowInEasing,
                ),
            )
        }
    }
    return graphicsLayer {
        alpha = progress.value
        translationY = (1f - progress.value) * distance
    }
}

/**
 * Entrance for content that never leaves the composition (a scrolling column,
 * a static panel). Content inside a lazy list should use the overload with an
 * [EntranceGate] instead.
 */
@Composable
fun Modifier.entrance(
    delayMillis: Int = 0,
    durationMillis: Int = 420,
    distance: Float = 34f,
): Modifier {
    if (LocalInspectionMode.current || LocalReducedMotion.current) return this
    val gate = rememberEntranceGate()
    return entrance(gate, Unit, delayMillis, durationMillis, distance)
}
