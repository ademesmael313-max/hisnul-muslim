package com.hisnulmuslim.amharic.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * The app's palette. Two neutrals (a warm paper and a deep charcoal), one
 * restrained emerald accent, one warm brass marker. Everything else is derived
 * from these by alpha, so there is a single place to tune the app.
 */

// --- Light: warm paper ------------------------------------------------------
val PaperBackground = Color(0xFFFAF8F5)
val PaperSurface = Color(0xFFFFFFFF)
val PaperRecessed = Color(0xFFF4F1EB)
val PaperInk = Color(0xFF141413)
val PaperInkSoft = Color(0xFF5C5A55)
val PaperEmerald = Color(0xFF1B5E4A)
val PaperBrass = Color(0xFFA87F32)

// --- Dark: deep charcoal ----------------------------------------------------
val CharcoalBackground = Color(0xFF0E0F0E)
val CharcoalSurface = Color(0xFF161817)
val CharcoalRecessed = Color(0xFF1E211F)
val CharcoalInk = Color(0xFFF3F1EC)
val CharcoalInkSoft = Color(0xFFA8A59E)
val CharcoalEmerald = Color(0xFF4EC49B)
val CharcoalBrass = Color(0xFFD6B26B)

/** Hairlines: ink at a tenth, which is structure without a shadow. */
val HairlineLight = Color(0x1A141413)
val HairlineDark = Color(0x1FF3F1EC)

/**
 * The accent a category is allowed to use. One colour, applied to its icon and
 * its number only — no tinted card, no two-tone clipart.
 */
fun categoryAccent(index: Int, light: Boolean): Color = when (index.mod(4)) {
    0 -> if (light) PaperEmerald else CharcoalEmerald
    1 -> if (light) PaperBrass else CharcoalBrass
    2 -> if (light) Color(0xFF3E5C6B) else Color(0xFF9FBECD)
    else -> if (light) Color(0xFF6B5350) else Color(0xFFD3B3AC)
}

/**
 * The one tonal panel the app allows itself: the resume card and the tasbih
 * disc. A solid ink-or-emerald field, not a gradient.
 */
fun heroPanel(light: Boolean): Color = if (light) Color(0xFF15352B) else Color(0xFF1B2B25)

/** Text drawn on [heroPanel]. */
fun heroContent(light: Boolean): Color = if (light) Color(0xFFF6F4EE) else Color(0xFFE8E5DC)

/** Muted variant of [heroContent], for the second line of the panel. */
fun heroContentMuted(light: Boolean): Color =
    if (light) Color(0xFFB9C6BE) else Color(0xFFA9B5AC)

/** Historical name, kept for the tasbih dial's brass ring. */
val GoldBright = CharcoalBrass
