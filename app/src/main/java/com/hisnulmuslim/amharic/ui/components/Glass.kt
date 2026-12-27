package com.hisnulmuslim.amharic.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.hisnulmuslim.amharic.ui.theme.HairlineDark
import com.hisnulmuslim.amharic.ui.theme.HairlineLight
import com.hisnulmuslim.amharic.ui.theme.PaperRecessed
import com.hisnulmuslim.amharic.ui.theme.PaperSurface
import com.hisnulmuslim.amharic.ui.theme.CharcoalRecessed
import com.hisnulmuslim.amharic.ui.theme.CharcoalSurface

/**
 * Surfaces in this app are flat: a tonal fill and a 1 dp hairline. No blur, no
 * gradient, no drop shadow — a shadow would fight the paper and look dated on
 * the charcoal. The names [glass], [glassEdge] and [glassBackdrop] are kept from
 * the previous design so every screen moved to the new surface at once.
 */
@Immutable
data class SurfaceSpec(
    val fill: Color,
    val edge: Color,
)

fun surfaceSpec(light: Boolean): SurfaceSpec = SurfaceSpec(
    fill = if (light) PaperSurface else CharcoalSurface,
    edge = if (light) HairlineLight else HairlineDark,
)

/** Kept for the contrast test, which composites the fill over the background. */
internal fun glassFillColors(light: Boolean): List<Color> {
    val fill = if (light) PaperSurface else CharcoalSurface
    return listOf(fill, fill, fill)
}

/** The hairline rim: ink at a tenth, never a darker stroke. */
internal fun glassEdgeColors(light: Boolean): List<Color> =
    listOf(if (light) HairlineLight else HairlineDark)

/**
 * A flat surface with a hairline. [glow] is accepted and ignored: the accent now
 * belongs to the category's icon and number, not to a tinted card.
 */
@Composable
fun Modifier.glass(
    shape: Shape,
    glow: Color? = null,
): Modifier {
    val fill = MaterialTheme.colorScheme.surface
    val edge = MaterialTheme.colorScheme.outlineVariant
    return this
        .clip(shape)
        .background(fill, shape)
        .border(BorderStroke(1.dp, edge), shape)
}

/** Recessed variant, for grouped areas inside a surface. */
@Composable
fun Modifier.recessed(
    shape: Shape,
): Modifier {
    val fill = MaterialTheme.colorScheme.surfaceContainerLow
    val edge = MaterialTheme.colorScheme.outlineVariant
    return this
        .clip(shape)
        .background(fill, shape)
        .border(BorderStroke(1.dp, edge.copy(alpha = 0.7f)), shape)
}

/** Hairline only, for panels that already paint their own field (the heroes). */
@Composable
fun Modifier.glassEdge(shape: Shape): Modifier {
    val edge = MaterialTheme.colorScheme.outlineVariant
    return this
        .clip(shape)
        .border(BorderStroke(1.dp, edge), shape)
}

/**
 * Formerly the sheen sweep. Kept as a no-op so the screens that asked for a
 * glint simply do not draw one any more.
 */
@Composable
fun Modifier.sheenSweep(
    gate: EntranceGate,
    key: Any,
    delayMillis: Int = 280,
    durationMillis: Int = 900,
    color: Color = Color.White,
): Modifier = this

/**
 * Formerly the coloured orbs behind the content. The paper and the charcoal are
 * now plain fields, so there is nothing to paint.
 */
@Composable
fun Modifier.glassBackdrop(
    accent: Color = MaterialTheme.colorScheme.primary,
    glow: Color = MaterialTheme.colorScheme.tertiary,
): Modifier = this

/** Recessed surface colours, exposed for previews that build their own pane. */
@Composable
fun recessedSurfaceColor(): Color = MaterialTheme.colorScheme.surfaceContainerLow

/** The light/dark constant pair for the two recessed fills. */
internal fun recessedFill(light: Boolean): Color = if (light) PaperRecessed else CharcoalRecessed
