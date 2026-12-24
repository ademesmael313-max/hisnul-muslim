package com.hisnulmuslim.amharic.ui.components

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hisnulmuslim.amharic.R
import com.hisnulmuslim.amharic.data.AppSettings
import com.hisnulmuslim.amharic.data.Category
import com.hisnulmuslim.amharic.data.Chapter
import com.hisnulmuslim.amharic.data.Dua
import com.hisnulmuslim.amharic.ui.theme.arabicTextStyle
import com.hisnulmuslim.amharic.ui.theme.categoryAccent

/** Maps the icon names stored in the JSON asset to Material icons. */
fun categoryIcon(name: String): ImageVector = when (name) {
    "WbSunny" -> Icons.Filled.WbSunny
    "Opacity" -> Icons.Filled.Opacity
    "Home" -> Icons.Filled.Home
    "AccessTime" -> Icons.Filled.AccessTime
    "Favorite" -> Icons.Filled.Favorite
    "Person" -> Icons.Filled.Person
    "MedicalServices" -> Icons.Filled.MedicalServices
    "WbCloudy" -> Icons.Filled.WbCloudy
    "Restaurant" -> Icons.Filled.Restaurant
    "People" -> Icons.Filled.People
    "Flight" -> Icons.Filled.Flight
    "Shield" -> Icons.Filled.Shield
    "AutoAwesome" -> Icons.Filled.AutoAwesome
    "Place" -> Icons.Filled.Place
    else -> Icons.Filled.Bookmark
}

fun shareText(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, null))
}

/** True when the active colour scheme is a light one. */
@Composable
fun isLightTheme(): Boolean = MaterialTheme.colorScheme.background.luminance() > 0.5f

/**
 * The shared screen header: transparent, with the page title set in the serif
 * face and a round back button. Keeping it transparent lets the content do the
 * colour work and keeps the status bar readable in both themes.
 */
@Composable
fun ScreenHeader(
    title: String,
    kicker: String? = null,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    /** Frosts the bar once the content underneath starts to scroll. */
    frosted: Boolean = false,
    /** Extra modifiers for the title itself (the shared-element key, in the reader). */
    titleModifier: Modifier = Modifier,
    /**
     * Optional leading medallion, shown before the title block. The dua reader
     * passes its chapter number here so the number can travel from the card.
     */
    badge: (@Composable () -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    // Fade the glass in with the scroll so the bar is invisible at the top.
    val frost by animateFloatAsState(
        targetValue = if (frosted) 1f else 0f,
        animationSpec = tween(240),
        label = "header-frost",
    )
    val light = isLightTheme()
    val spec = remember(light) { glassSpec(light) }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                if (frost > 0.01f) {
                    drawRect(spec.fill, alpha = frost)
                    drawRect(
                        brush = spec.edge,
                        topLeft = Offset(0f, size.height - 1f),
                        size = Size(size.width, 1f),
                        alpha = frost * 0.9f,
                    )
                }
            }
            .statusBarsPadding()
            .padding(start = if (onBack == null) 20.dp else 12.dp, end = 12.dp, top = 6.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(42.dp)
                    .glass(CircleShape),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
        }
        if (badge != null) {
            badge()
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            if (kicker != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(5.dp)
                            .background(MaterialTheme.colorScheme.tertiary, CircleShape),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = kicker,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(2.dp))
            }
            Text(
                text = title,
                modifier = titleModifier,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        actions()
    }
}

/** A soft circular icon button used in headers. */
@Composable
fun HeaderIcon(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .size(42.dp)
            .glass(CircleShape)
            .pressable(interaction)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
fun SectionHeader(title: String, trailing: String? = null, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics { heading() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(width = 4.dp, height = 20.dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.tertiary,
                            MaterialTheme.colorScheme.primary,
                        ),
                    ),
                ),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        if (trailing != null) {
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .glass(CircleShape)
                    .padding(horizontal = 10.dp, vertical = 3.dp),
            ) {
                Text(
                    text = trailing,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun CategoryCard(
    category: Category,
    chapterCount: Int,
    accentIndex: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val light = isLightTheme()
    val (accent, container) = categoryAccent(accentIndex, light)
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .glass(shape, glow = accent)
            .pressable(interaction)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick,
            ),
    ) {
        // A soft accent glow in the corner keeps the flat card from feeling dead.
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .offset(x = 26.dp, y = (-26).dp)
                .size(78.dp)
                .background(accent.copy(alpha = 0.10f), CircleShape),
        )
        Column(Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(accent.copy(alpha = 0.9f), accent.copy(alpha = 0.65f)),
                        ),
                        CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = categoryIcon(category.icon),
                    contentDescription = null,
                    tint = if (light) Color.White else Color(0xFF08150F),
                    modifier = Modifier.size(21.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = category.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.category_chapters_count, chapterCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(accent.copy(alpha = 0.14f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun ChapterRow(
    chapter: Chapter,
    categoryTitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color? = null,
    /**
     * When the row is shown inside navigation, this links it to the dua reader
     * so the row, its title and its medallion can morph into the reader header.
     * Previews and screenshot bodies leave it null and render the row as-is.
     */
    transition: ChapterTransition? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val tint = accent ?: MaterialTheme.colorScheme.primary
    Row(
        modifier = modifier
            .chapterCardBounds(transition, chapter.id)
            .fillMaxWidth()
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .pressable(interaction, scale = 0.99f)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ChapterBadge(
            chapterId = chapter.id,
            tint = tint,
            modifier = Modifier.chapterBadgeSharedElement(transition, chapter.id),
        )
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = chapter.title,
                modifier = Modifier.chapterTitleSharedElement(transition, chapter.id),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "$categoryTitle · " + stringResource(R.string.duas_count, chapter.duas.size),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.size(15.dp),
        )
    }
}

/**
 * The numbered medallion on a chapter card. Split out of [ChapterRow] so the
 * dua reader header can render the very same shape: the shared-element morph
 * only looks seamless when both ends are the same drawing.
 */
@Composable
fun ChapterBadge(
    chapterId: Int,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(42.dp)
            .background(
                Brush.linearGradient(
                    listOf(tint.copy(alpha = 0.16f), tint.copy(alpha = 0.08f)),
                ),
                RoundedCornerShape(14.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = chapterId.toString(),
            style = MaterialTheme.typography.labelLarge,
            color = tint,
        )
    }
}

@Composable
fun RepeatBadge(repeat: Int) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Text(
            text = "$repeat ×",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
        )
    }
}

/** A bookmark toggle that pops when its state changes. */
@Composable
fun BookmarkButton(
    isFavorite: Boolean,
    onToggle: () -> Unit,
) {
    val pop = remember { Animatable(1f) }
    // A ring that expands once when the dua is bookmarked.
    val burst = remember { Animatable(1f) }
    var initialised by remember { mutableStateOf(false) }
    val ringColor = MaterialTheme.colorScheme.primary
    LaunchedEffect(isFavorite) {
        if (initialised) {
            pop.snapTo(0.72f)
            pop.animateTo(1f, spring(dampingRatio = 0.4f, stiffness = Spring.StiffnessMedium))
            if (isFavorite) {
                burst.snapTo(0f)
                burst.animateTo(1f, tween(460))
            }
        }
        initialised = true
    }
    IconButton(onClick = onToggle) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .drawBehind {
                    val p = burst.value
                    if (p < 0.999f) {
                        drawCircle(
                            color = ringColor.copy(alpha = (1f - p) * 0.5f),
                            radius = size.minDimension * (0.16f + 0.34f * p),
                            style = Stroke(width = 1.5.dp.toPx()),
                        )
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                contentDescription = stringResource(
                    if (isFavorite) R.string.favorite_remove else R.string.favorite_add,
                ),
                tint = if (isFavorite) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer {
                        scaleX = pop.value
                        scaleY = pop.value
                    },
            )
        }
    }
}

@Composable
fun CounterChip(
    count: Int,
    target: Int,
    onCount: () -> Unit,
    onReset: () -> Unit,
) {
    val done = count >= target
    val container by animateColorAsState(
        targetValue = if (done) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        },
        animationSpec = tween(280),
        label = "counter-container",
    )
    val content = if (done) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSecondaryContainer
    }
    val progress = (count.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(container)
            .clickable(onClick = onCount)
            .padding(start = 10.dp, end = if (done) 4.dp else 12.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (done) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = content,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
        } else {
            CircularProgressIndicator(
                progress = { progress },
                modifier = Modifier.size(16.dp),
                color = content,
                trackColor = content.copy(alpha = 0.25f),
                strokeWidth = 2.dp,
            )
            Spacer(Modifier.width(7.dp))
        }
        Text(
            text = if (done) stringResource(R.string.counter_done) else "$count / $target",
            style = MaterialTheme.typography.labelMedium,
            color = content,
        )
        if (done) {
            IconButton(onClick = onReset, modifier = Modifier.size(28.dp)) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = stringResource(R.string.reset_counter),
                    tint = content,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
    }
}

@Composable
private fun ActionIcon(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f))
            .pressable(interaction)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.size(18.dp),
        )
    }
}

/**
 * A reader section opening or closing. The fade is shorter than the size
 * change on purpose: the text appears while the card is still growing, and
 * leaves sooner on the way out, so neither direction waits on the other.
 */
private val sectionEnter: EnterTransition =
    fadeIn(tween(220)) + expandVertically(tween(260, easing = FastOutSlowInEasing))

private val sectionExit: ExitTransition =
    fadeOut(tween(150)) + shrinkVertically(tween(220, easing = FastOutSlowInEasing))

@Composable
fun DuaCard(
    dua: Dua,
    settings: AppSettings,
    isFavorite: Boolean,
    count: Int,
    onToggleFavorite: () -> Unit,
    onCount: () -> Unit,
    onResetCount: () -> Unit,
    modifier: Modifier = Modifier,
    showChapter: Boolean = false,
    /** Shows the dua's source caption at the foot of the card. */
    showSource: Boolean = false,
    /** Text for that caption, e.g. "ምንጭ · ምድብ · ምዕራፍ". */
    source: String? = null,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val copied = stringResource(R.string.copied)

    Box(
        modifier = modifier
            .fillMaxWidth()
            // Surrounding cards glide instead of jumping when a section opens
            // or closes; the damped spring keeps the settle calm.
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
            .glass(RoundedCornerShape(26.dp)),
    ) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (dua.repeat > 1) {
                    RepeatBadge(dua.repeat)
                    Spacer(Modifier.width(8.dp))
                }
                if (showChapter) {
                    Text(
                        text = dua.chapterTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
                BookmarkButton(isFavorite = isFavorite, onToggle = onToggleFavorite)
            }

            AnimatedVisibility(
                visible = settings.showArabic && dua.arabic.isNotBlank(),
                enter = sectionEnter,
                exit = sectionExit,
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.32f),
                                    ),
                                ),
                            )
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.20f),
                                RoundedCornerShape(20.dp),
                            ),
                    ) {
                        Text(
                            text = dua.arabic,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            style = arabicTextStyle(settings.arabicSize),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                }
            }

            AnimatedVisibility(
                visible = settings.showTransliteration && dua.transliteration.isNotBlank(),
                enter = sectionEnter,
                exit = sectionExit,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.transliteration),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = dua.transliteration,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = (settings.amharicSize - 1f).coerceAtLeast(12f).sp,
                            lineHeight = ((settings.amharicSize - 1f).coerceAtLeast(12f) * 1.8f).sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Justify,
                    )
                    Spacer(Modifier.height(14.dp))
                }
            }

            AnimatedVisibility(
                visible = settings.showTranslation,
                enter = sectionEnter,
                exit = sectionExit,
            ) {
                Column {
                    Text(
                        text = dua.amharic,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = settings.amharicSize.sp,
                            lineHeight = (settings.amharicSize * 1.75f).sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(12.dp))
                }
            }

            // The source caption a printed page would carry as a footnote.
            AnimatedVisibility(
                visible = showSource && !source.isNullOrBlank(),
                enter = sectionEnter,
                exit = sectionExit,
            ) {
                Row(
                    modifier = Modifier.padding(bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.85f),
                        modifier = Modifier.size(12.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = source.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.9f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
            Spacer(Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (dua.repeat > 1) {
                    CounterChip(
                        count = count,
                        target = dua.repeat,
                        onCount = onCount,
                        onReset = onResetCount,
                    )
                }
                Spacer(Modifier.weight(1f))
                ActionIcon(
                    icon = Icons.Filled.ContentCopy,
                    label = stringResource(R.string.copy),
                    onClick = {
                        clipboard.setText(AnnotatedString(dua.shareText()))
                        Toast.makeText(context, copied, Toast.LENGTH_SHORT).show()
                    },
                )
                ActionIcon(
                    icon = Icons.Filled.Share,
                    label = stringResource(R.string.share),
                    onClick = { shareText(context, dua.shareText()) },
                )
            }
        }
    }
}

@Composable
fun EmptyState(
    title: String,
    hint: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Filled.BookmarkBorder,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 44.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(84.dp)
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.25f),
                        CircleShape,
                    ),
            )
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                            ),
                        ),
                        CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(27.dp),
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = hint,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/** Longest line length used on tablets and foldables. */
val ContentMaxWidth = 720.dp

/**
 * Horizontal padding that keeps running text readable on tablets and foldables:
 * content never grows wider than [ContentMaxWidth] and stays centred. On phones
 * the screen is already narrower, so this equals [base].
 */
@Composable
fun contentSidePadding(base: Dp = 18.dp): Dp {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val extra = ((screenWidth - ContentMaxWidth) / 2).coerceAtLeast(0.dp)
    return base + extra
}

@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            // Static on purpose: an indeterminate spinner keeps Compose's test clock
            // busy, and loading the bundled book only takes a few dozen milliseconds.
            Text(
                text = stringResource(R.string.loading),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Full-screen message with an optional action button. Used for the book load
 * error and for the "chapter not found" navigation fallback.
 */
@Composable
fun MessageScreen(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    icon: ImageVector = Icons.Filled.ErrorOutline,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(PaddingValues(horizontal = 32.dp, vertical = 48.dp)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(82.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f),
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                            ),
                        ),
                        CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(34.dp),
                )
            }
            Spacer(Modifier.height(22.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(26.dp))
                Button(onClick = onAction) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(actionLabel, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/** Shown when the bundled book cannot be read, instead of crashing. */
@Composable
fun ErrorScreen(onRetry: () -> Unit, modifier: Modifier = Modifier) {
    MessageScreen(
        title = stringResource(R.string.load_error_title),
        body = stringResource(R.string.load_error_body),
        actionLabel = stringResource(R.string.retry),
        onAction = onRetry,
        modifier = modifier,
    )
}
