package com.hisnulmuslim.amharic.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val Emerald = Color(0xFF0C5A43)
val EmeraldDeep = Color(0xFF063C2D)
val EmeraldGlow = Color(0xFF16A277)
val EmeraldSoft = Color(0xFFDDEFE6)
val Gold = Color(0xFFC9A24A)
val GoldBright = Color(0xFFE7C878)
val GoldSoft = Color(0xFFF8ECCB)
val Sand = Color(0xFFF8F4EC)
val SandSurface = Color(0xFFFFFCF6)
val Ink = Color(0xFF14201B)
val InkSoft = Color(0xFF56635C)

val NightBackground = Color(0xFF0B1310)
val NightSurface = Color(0xFF14201B)
val NightSurfaceHigh = Color(0xFF1D2C25)
val Mint = Color(0xFF8FD9BC)
val MintDeep = Color(0xFF00382A)
val Cream = Color(0xFFEAF1EB)
val CreamSoft = Color(0xFFA9B8AF)

/** The deep gradient behind the dua of the day and other accent panels. */
fun heroGradient(light: Boolean): List<Color> = if (light) {
    listOf(Color(0xFF0A4A38), Color(0xFF0F6B4F), Color(0xFF0A3B2C))
} else {
    listOf(Color(0xFF0D3B2D), Color(0xFF14533F), Color(0xFF0A2A21))
}

/** Text drawn on top of [heroGradient]. */
fun heroContent(light: Boolean): Color =
    if (light) Color(0xFFF4FBF6) else Color(0xFFE9F4ED)

/** A soft gold wash used for hairlines and highlights on dark green. */
val GoldHairline = Color(0x59E7C878)

/**
 * Soft two-colour accents (icon tint, card container) used to tell the
 * categories apart. Cycled by index so adding a category needs no new code.
 */
private val AccentsLight = listOf(
    Color(0xFF0C5A43) to Color(0xFFDFF1E8),
    Color(0xFF8A5A00) to Color(0xFFFCEDC9),
    Color(0xFF1F5B8F) to Color(0xFFDFEDF9),
    Color(0xFF7A3E8F) to Color(0xFFF2E4F7),
    Color(0xFFA63B2E) to Color(0xFFFBE4DF),
    Color(0xFF3C6E47) to Color(0xFFE5F2E6),
    Color(0xFF6B5B00) to Color(0xFFF5F1D4),
)

private val AccentsDark = listOf(
    Color(0xFF9FE3C6) to Color(0xFF11362A),
    Color(0xFFF1CE86) to Color(0xFF352B12),
    Color(0xFFA9CDF0) to Color(0xFF152A3E),
    Color(0xFFDDB6EC) to Color(0xFF2E2136),
    Color(0xFFF3B5AA) to Color(0xFF3F231E),
    Color(0xFFB2DCBA) to Color(0xFF1B3220),
    Color(0xFFE3D68F) to Color(0xFF322D13),
)

fun categoryAccent(index: Int, light: Boolean): Pair<Color, Color> {
    val palette = if (light) AccentsLight else AccentsDark
    return palette[index.mod(palette.size)]
}

/** A gentle vertical wash for the category hero card. */
fun cardWash(container: Color, light: Boolean): Brush = Brush.verticalGradient(
    listOf(
        container,
        if (light) container.copy(alpha = 0.72f) else container.copy(alpha = 0.85f),
    ),
)
