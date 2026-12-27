package com.hisnulmuslim.amharic.ui.components

import androidx.compose.ui.graphics.Color
import com.hisnulmuslim.amharic.ui.theme.appColorScheme
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

/**
 * WCAG 2.x contrast checks for the frosted-glass card.
 *
 * Surfaces are flat now — a tonal fill and a hairline — so each check composites
 * the fill over the theme background first (an opaque fill is its own worst
 * case), then measures text against the pane and the hairline against itself.
 */
class GlassContrastTest {

    /** WCAG AA for normal-size text. */
    private val textThreshold = 4.5

    private enum class Theme(val light: Boolean) {
        LIGHT(true),
        DARK(false),
    }

    @Test
    fun `glass card text meets WCAG AA in both themes`() {
        for (theme in Theme.values()) {
            val scheme = appColorScheme(dark = !theme.light)
            val panes = glassPanes(theme)
            val textColors = listOf(
                "onSurface" to scheme.onSurface,
                "onSurfaceVariant" to scheme.onSurfaceVariant,
                "primary" to scheme.primary,
            )
            for ((name, color) in textColors) {
                val worst = panes.minOf { contrast(color, it) }
                assertTrue(
                    "${theme.name.lowercase()} $name on glass is ${"%.2f".format(worst)}:1, " +
                        "below $textThreshold:1",
                    worst >= textThreshold,
                )
            }
        }
    }

    /**
     * The hairline is deliberately quiet: the redesign separates surfaces with
     * tone (a white card on a paper page) and this 1 dp ink-at-a-tenth stroke,
     * not with a high-contrast border or a drop shadow. What matters is that it
     * is *visible* and still *quiet*, so this guard checks both ends instead of
     * the old 3:1 boundary ratio, which a 10–12% hairline can never reach by design.
     * The ceiling is 1.5:1: cream at 12% over the charcoal sits near 1.38:1, which is
     * quiet on screen but would fail a tighter bound.
     */
    @Test
    fun `card hairline is visible but stays quiet in both themes`() {
        for (theme in Theme.values()) {
            val panes = glassPanes(theme)
            for (rimStop in glassEdgeColors(theme.light)) {
                for (pane in panes) {
                    val ratio = contrast(composite(rimStop, pane), pane)
                    assertTrue(
                        "${theme.name.lowercase()} hairline is ${"%.2f".format(ratio)}:1 " +
                            "against the pane, below the 1.02:1 needed to be visible",
                        ratio >= 1.02,
                    )
                    assertTrue(
                        "${theme.name.lowercase()} hairline is ${"%.2f".format(ratio)}:1 " +
                            "against the pane, above 1.5:1 — that is a border, not a hairline",
                        ratio <= 1.5,
                    )
                }
            }
        }
    }

    /** The glass film at every gradient stop, composited over the page. */
    private fun glassPanes(theme: Theme): List<Color> {
        val background = appColorScheme(dark = !theme.light).background
        return glassFillColors(theme.light).map { composite(it, background) }
    }

    private fun composite(top: Color, bottom: Color): Color {
        val alpha = top.alpha
        return Color(
            red = top.red * alpha + bottom.red * (1f - alpha),
            green = top.green * alpha + bottom.green * (1f - alpha),
            blue = top.blue * alpha + bottom.blue * (1f - alpha),
            alpha = 1f,
        )
    }

    private fun contrast(a: Color, b: Color): Double {
        val luminanceA = luminance(a)
        val luminanceB = luminance(b)
        return (maxOf(luminanceA, luminanceB) + 0.05) / (minOf(luminanceA, luminanceB) + 0.05)
    }

    private fun luminance(color: Color): Double {
        fun linear(channel: Float): Double {
            val value = channel.toDouble()
            return if (value <= 0.03928) value / 12.92 else ((value + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * linear(color.red) +
            0.7152 * linear(color.green) +
            0.0722 * linear(color.blue)
    }
}
