package com.hisnulmuslim.amharic.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.RectangleShape

/**
 * The pair of scopes a chapter card and the dua reader header need in order to
 * morph into each other.
 *
 * `SharedTransitionLayout` (in `HisnulApp`) hands the [SharedTransitionScope] to
 * the whole navigation graph; every destination is rendered inside its own
 * [AnimatedVisibilityScope] provided by `NavHost`. Both are needed by
 * `Modifier.sharedBounds` / `Modifier.sharedElement`, so they travel together.
 *
 * Screens that are rendered outside navigation — previews and the Roborazzi
 * screenshot bodies — pass `null` instead and keep rendering exactly as before.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Stable
class ChapterTransition(
    val shared: SharedTransitionScope,
    val animated: AnimatedVisibilityScope,
) {
    /** The card container ⇄ the reader header surface. */
    fun cardKey(chapterId: Int): String = "card-$chapterId"

    /** The chapter title on the card ⇄ the headline in the reader header. */
    fun titleKey(chapterId: Int): String = "title-$chapterId"

    /** The numbered medallion on the card ⇄ the badge in the reader header. */
    fun badgeKey(chapterId: Int): String = "badge-$chapterId"
}

/** Alpha is eased, not sprung: fades read as a cross-dissolve either way. */
private const val FADE_MILLIS = 280

/**
 * Calm, damped travel for the container bounds.
 *
 * `DampingRatioNoBouncy` keeps the card from overshooting into the header (an
 * editorial transition, not a playful one) and `StiffnessMediumLow` gives it
 * enough time to read as movement rather than a jump cut. No bounce means the
 * text inside never has to re-layout twice, which is what keeps the Arabic
 * ligatures stable while the container moves.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
private val ChapterBounds = BoundsTransform { _, _ ->
    spring<Rect>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )
}

/**
 * The card container: `sharedBounds` morphs the row's own bounds into the
 * reader header's bounds. Only the container and its alpha animate — the
 * contents ride along as a snapshot, so nothing inside is measured at a new
 * font size mid-flight.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.chapterCardBounds(
    transition: ChapterTransition?,
    chapterId: Int,
): Modifier {
    if (transition == null) return this
    return with(transition.shared) {
        this@chapterCardBounds.sharedBounds(
            rememberSharedContentState(key = transition.cardKey(chapterId)),
            transition.animated,
            enter = fadeIn(tween(FADE_MILLIS, easing = FastOutSlowInEasing)),
            exit = fadeOut(tween(FADE_MILLIS, easing = FastOutSlowInEasing)),
            boundsTransform = ChapterBounds,
            // Scale the snapshot instead of re-measuring it: this is the bit
            // that keeps the text from being re-laid out at the target size.
            resizeMode = SharedTransitionScope.ResizeMode.ScaleToBounds(),
            // The card lives inside the clip of its glass group; while it flies
            // to the header it must not be cut off by that clip.
            clipInOverlayDuringTransition = OverlayClip(RectangleShape),
        )
    }
}

/** The chapter title, matched on both screens by [ChapterTransition.titleKey]. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.chapterTitleSharedElement(
    transition: ChapterTransition?,
    chapterId: Int,
): Modifier {
    if (transition == null) return this
    return with(transition.shared) {
        this@chapterTitleSharedElement.sharedElement(
            rememberSharedContentState(key = transition.titleKey(chapterId)),
            transition.animated,
            boundsTransform = ChapterBounds,
            clipInOverlayDuringTransition = OverlayClip(RectangleShape),
        )
    }
}

/** The numbered medallion, matched on both screens by [ChapterTransition.badgeKey]. */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.chapterBadgeSharedElement(
    transition: ChapterTransition?,
    chapterId: Int,
): Modifier {
    if (transition == null) return this
    return with(transition.shared) {
        this@chapterBadgeSharedElement.sharedElement(
            rememberSharedContentState(key = transition.badgeKey(chapterId)),
            transition.animated,
            boundsTransform = ChapterBounds,
            clipInOverlayDuringTransition = OverlayClip(RectangleShape),
        )
    }
}
