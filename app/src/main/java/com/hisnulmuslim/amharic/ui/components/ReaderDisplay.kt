package com.hisnulmuslim.amharic.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hisnulmuslim.amharic.R

/** How long a chip takes to cross over to its new state. */
private const val TOGGLE_MILLIS = 220

/**
 * The reader's display bar: three chips that turn the transliteration, the
 * translation and the source caption on and off without leaving the page.
 *
 * The chips are their own animation — container, rim and label colours cross
 * over with [animateColorAsState], while the icon fades in and rotates upright
 * as the section appears — so the control reads as the cause of the layout
 * change rather than something that just happens to be there.
 */
@Composable
fun ReaderDisplayBar(
    showTransliteration: Boolean,
    showTranslation: Boolean,
    showSource: Boolean,
    onToggleTransliteration: () -> Unit,
    onToggleTranslation: () -> Unit,
    onToggleSource: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            // Horizontal spacing comes from the list's content padding, so the
            // chips line up with the cards above and below them.
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DisplayToggle(
            label = stringResource(R.string.transliteration),
            hint = stringResource(R.string.show_transliteration),
            icon = Icons.Filled.RecordVoiceOver,
            active = showTransliteration,
            onToggle = onToggleTransliteration,
        )
        DisplayToggle(
            label = stringResource(R.string.translation),
            hint = stringResource(R.string.show_translation),
            icon = Icons.Filled.Translate,
            active = showTranslation,
            onToggle = onToggleTranslation,
        )
        DisplayToggle(
            label = stringResource(R.string.source),
            hint = stringResource(R.string.source),
            icon = Icons.Filled.MenuBook,
            active = showSource,
            onToggle = onToggleSource,
        )
    }
}

@Composable
private fun DisplayToggle(
    label: String,
    hint: String,
    icon: ImageVector,
    active: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(12.dp)
    val container by animateColorAsState(
        targetValue = if (active) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
        },
        animationSpec = tween(TOGGLE_MILLIS, easing = FastOutSlowInEasing),
        label = "toggle-container",
    )
    val rim by animateColorAsState(
        targetValue = if (active) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        },
        animationSpec = tween(TOGGLE_MILLIS, easing = FastOutSlowInEasing),
        label = "toggle-rim",
    )
    val content by animateColorAsState(
        targetValue = if (active) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(TOGGLE_MILLIS, easing = FastOutSlowInEasing),
        label = "toggle-content",
    )
    val iconAlpha by animateFloatAsState(
        targetValue = if (active) 1f else 0.5f,
        animationSpec = tween(TOGGLE_MILLIS, easing = FastOutSlowInEasing),
        label = "toggle-icon-alpha",
    )
    // The icon stands up as the section appears, so the chip and the section
    // move together instead of one snapping after the other.
    val iconRotation by animateFloatAsState(
        targetValue = if (active) 0f else -90f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "toggle-icon-rotation",
    )
    val interaction = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .heightIn(min = 34.dp)
            .clip(shape)
            .background(container, shape)
            .border(1.dp, rim, shape)
            .pressable(interaction, scale = 0.96f)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClickLabel = hint,
                onClick = onToggle,
            )
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = content,
            modifier = Modifier
                .size(14.dp)
                .graphicsLayer {
                    alpha = iconAlpha
                    rotationZ = iconRotation
                    val scale = 0.82f + 0.18f * iconAlpha
                    scaleX = scale
                    scaleY = scale
                },
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = content,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
