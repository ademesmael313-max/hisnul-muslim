package com.hisnulmuslim.amharic.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.dp

/**
 * The frosted-glass look: a translucent film, a light-catching hairline border
 * and a sheen along the top edge, laid over the soft orbs painted by
 * [glassBackdrop]. Everything is plain gradients, so it reads the same on every
 * Android version (no RenderEffect needed) and costs one draw pass.
 */
@Immutable
data class GlassSpec(
    val fill: Brush,
    val edge: Brush,
    val sheen: Color,
)

fun glassSpec(light: Boolean): GlassSpec = GlassSpec(
    fill = Brush.linearGradient(glassFillColors(light)),
    edge = Brush.linearGradient(glassEdgeColors(light)),
    sheen = Color.White,
)

/**
 * The translucent film of a glass pane, most transparent at its middle and
 * edges so the backdrop orbs show through. Exposed to [GlassContrastTest],
 * which composites these over the theme background before checking text.
 */
internal fun glassFillColors(light: Boolean): List<Color> = if (light) {
    listOf(
        Color(0xD9FFFFFF),
        Color(0x99F4F9F5),
        Color(0xB8FFFFFF),
    )
} else {
    listOf(
        Color(0x24FFFFFF),
        Color(0x14EAF1EB),
        Color(0x1FFFFFFF),
    )
}

/**
 * Hairline rim of a glass card. The rim is the boundary of a tappable card, so
 * it has to clear WCAG AA non-text contrast (3:1) against the pane in both
 * themes. Translucent white cannot do that on a light pane, so the rim runs
 * emerald to bronze in light and cream to mint in dark; the separate sheen
 * drawn above still supplies the glass highlight.
 */
internal fun glassEdgeColors(light: Boolean): List<Color> = if (light) {
    listOf(
        Color(0xBF0C5A43),
        Color(0xBF0F6B4F),
        Color(0xBF8A5A00),
    )
} else {
    listOf(
        Color(0xBFEAF1EB),
        Color(0xBF8FD9BC),
        Color(0xBFE7C878),
    )
}

/**
 * Decorative white rim for the heroes, which paint their own dark panel and so
 * need a highlight rather than a boundary colour.
 */
private fun glassHighlightColors(light: Boolean): List<Color> = if (light) {
    listOf(
        Color(0xFFFFFFFF),
        Color(0x5CFFFFFF),
        Color(0x40C9A24A),
    )
} else {
    listOf(
        Color(0x4DFFFFFF),
        Color(0x14FFFFFF),
        Color(0x33E7C878),
    )
}

/**
 * Frosted surface for cards, rows and buttons. [glow] tints the top of the
 * glass so a category card still carries its accent colour.
 */
@Composable
fun Modifier.glass(
    shape: Shape,
    glow: Color? = null,
): Modifier {
    val light = isLightTheme()
    val spec = remember(light) { glassSpec(light) }
    val wash = remember(glow, light) {
        glow?.let {
            Brush.verticalGradient(
                listOf(
                    it.copy(alpha = if (light) 0.13f else 0.20f),
                    Color.Transparent,
                ),
            )
        }
    }
    return this
        .clip(shape)
        .background(spec.fill, shape)
        .then(if (wash != null) Modifier.background(wash, shape) else Modifier)
        .border(BorderStroke(1.dp, spec.edge), shape)
        .drawWithContent {
            drawContent()
            // Light catching the top edge of the pane.
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(
                        spec.sheen.copy(alpha = if (light) 0.26f else 0.08f),
                        Color.Transparent,
                    ),
                    startY = 0f,
                    endY = size.height * 0.30f,
                ),
            )
        }
}

/**
 * Just the glass edge and top sheen, for panels that already paint their own
 * colour underneath (the heroes).
 */
@Composable
fun Modifier.glassEdge(shape: Shape): Modifier {
    val light = isLightTheme()
    val spec = remember(light) { glassSpec(light) }
    val rim = remember(light) { Brush.linearGradient(glassHighlightColors(light)) }
    return this
        .clip(shape)
        .border(BorderStroke(1.dp, rim), shape)
        .drawWithContent {
            drawContent()
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(
                        spec.sheen.copy(alpha = if (light) 0.18f else 0.07f),
                        Color.Transparent,
                    ),
                    startY = 0f,
                    endY = size.height * 0.35f,
                ),
            )
        }
}

/**
 * A single highlight that sweeps once across a glass surface when it appears,
 * so the pane looks lit rather than flat. Finite on purpose: the UI test clock
 * can still settle.
 *
 * Skipped in inspection mode: Android Studio previews do not advance the
 * animation clock, so the sweep would never draw and there is nothing to see.
 */
@Composable
fun Modifier.sheenSweep(
    gate: EntranceGate,
    key: Any,
    delayMillis: Int = 280,
    durationMillis: Int = 900,
    color: Color = Color.White,
): Modifier {
    if (LocalInspectionMode.current) return this
    val animate = remember(key) { gate.claim(key) }
    if (!animate) return this
    val progress = remember(key) { Animatable(0f) }
    LaunchedEffect(key) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = durationMillis,
                delayMillis = delayMillis,
                easing = LinearEasing,
            ),
        )
    }
    return drawWithContent {
        drawContent()
        val p = progress.value
        if (p in 0f..0.999f) {
            val head = -size.width * 0.45f + p * (size.width + size.height * 0.5f)
            drawRect(
                brush = Brush.linearGradient(
                    listOf(
                        Color.Transparent,
                        color.copy(alpha = 0.18f),
                        Color.Transparent,
                    ),
                    start = Offset(head, 0f),
                    end = Offset(head + size.width * 0.45f, size.height),
                ),
            )
        }
    }
}

/**
 * Soft coloured orbs behind the content. The translucent glass fills sample
 * them, which is what makes the panes look like they sit on top of light.
 */
@Composable
fun Modifier.glassBackdrop(
    accent: Color = MaterialTheme.colorScheme.primary,
    glow: Color = MaterialTheme.colorScheme.tertiary,
): Modifier {
    val light = isLightTheme()
    val accentAlpha = if (light) 0.18f else 0.26f
    val glowAlpha = if (light) 0.24f else 0.16f
    return drawBehind {
        val wide = size.maxDimension

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = accentAlpha), Color.Transparent),
                center = Offset(size.width * 0.05f, -size.height * 0.04f),
                radius = wide * 0.62f,
            ),
            radius = wide * 0.62f,
            center = Offset(size.width * 0.05f, -size.height * 0.04f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glow.copy(alpha = glowAlpha), Color.Transparent),
                center = Offset(size.width * 1.04f, size.height * 0.28f),
                radius = wide * 0.55f,
            ),
            radius = wide * 0.55f,
            center = Offset(size.width * 1.04f, size.height * 0.28f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = accentAlpha * 0.65f), Color.Transparent),
                center = Offset(size.width * 0.5f, size.height * 1.06f),
                radius = wide * 0.72f,
            ),
            radius = wide * 0.72f,
            center = Offset(size.width * 0.5f, size.height * 1.06f),
        )
    }
}
