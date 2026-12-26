package com.hisnulmuslim.amharic.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.derivedStateOf
import com.hisnulmuslim.amharic.ui.components.rememberEntranceGate
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hisnulmuslim.amharic.R
import com.hisnulmuslim.amharic.data.AppSettings
import com.hisnulmuslim.amharic.data.Chapter
import com.hisnulmuslim.amharic.data.Dua
import com.hisnulmuslim.amharic.ui.components.EntranceGate
import com.hisnulmuslim.amharic.ui.components.RepeatBadge
import com.hisnulmuslim.amharic.ui.components.ScreenHeader
import com.hisnulmuslim.amharic.ui.components.contentSidePadding
import com.hisnulmuslim.amharic.ui.components.entrance
import com.hisnulmuslim.amharic.ui.components.glass
import com.hisnulmuslim.amharic.ui.components.glassBackdrop
import com.hisnulmuslim.amharic.ui.theme.arabicTextStyle

/** How many times a dua is said: the book's repeat, or once when it says nothing. */
fun azkarTarget(dua: Dua): Int = dua.repeat.coerceAtLeast(1)

/**
 * One chapter's adhkar as a session you can work through: a tick per dua, a cap
 * at the dua's own repeat count, and a progress line over the whole chapter.
 * The ticks live in settings and belong to the day they were made, so the
 * session starts clean every morning without a background job.
 */
@Composable
fun AzkarScreen(
    chapter: Chapter,
    settings: AppSettings,
    onIncrement: (Int, Int) -> Unit,
    onResetDua: (Int) -> Unit,
    onResetSession: () -> Unit,
    onBack: () -> Unit,
    // Preview seed: opens part-way down so the frozen header can be seen.
    initialScrollIndex: Int = 0,
) {
    val sidePadding = contentSidePadding()
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialScrollIndex)
    val scrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 6
        }
    }
    val done = chapter.duas.count { (settings.azkarCounts[it.id] ?: 0) >= azkarTarget(it) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ScreenHeader(
                title = chapter.title,
                kicker = stringResource(R.string.duas_count, chapter.duas.size),
                onBack = onBack,
                frosted = scrolled,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .glassBackdrop(),
            state = listState,
            contentPadding = PaddingValues(
                start = sidePadding,
                end = sidePadding,
                top = innerPadding.calculateTopPadding() + 4.dp,
                bottom = innerPadding.calculateBottomPadding() + 28.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "azkar-hero") {
                AzkarHero(
                    done = done,
                    total = chapter.duas.size,
                    onReset = onResetSession,
                )
            }
            items(items = chapter.duas, key = { dua: Dua -> "azkar-${dua.id}" }) { dua ->
                AzkarCard(
                    dua = dua,
                    count = settings.azkarCounts[dua.id] ?: 0,
                    arabicSize = settings.arabicSize,
                    amharicSize = settings.amharicSize,
                    // The session follows the same reading toggles as the reader,
                    // so someone who reads Arabic only is not shown the rest.
                    showTransliteration = settings.showTransliteration,
                    showTranslation = settings.showTranslation,
                    onIncrement = { onIncrement(dua.id, azkarTarget(dua)) },
                    onReset = { onResetDua(dua.id) },
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}

/** The session's own progress: how much of today is done, and a way to start over. */
@Composable
private fun AzkarHero(done: Int, total: Int, onReset: () -> Unit) {
    val fraction = if (total == 0) 0f else done.toFloat() / total
    val animated by animateFloatAsState(
        targetValue = fraction,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 380f),
        label = "azkar-progress",
    )
    Box(Modifier.fillMaxWidth().glass(RoundedCornerShape(26.dp))) {
        Column(Modifier.padding(start = 18.dp, end = 8.dp, top = 14.dp, bottom = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f),
                            CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.WbSunny,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.azkar_today),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Text(
                        text = stringResource(R.string.azkar_progress, done, total),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 10.dp)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.14f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animated.coerceIn(0f, 1f))
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.tertiary,
                                    MaterialTheme.colorScheme.primary,
                                ),
                            ),
                        ),
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.duas_count, total),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onReset, modifier = Modifier.padding(0.dp)) {
                    Text(
                        text = stringResource(R.string.azkar_reset),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

/**
 * One dua of the session: the Arabic as printed, its pronunciation and wording,
 * and a bar you tap once per repetition. Long-press a bar to clear that dua.
 */
@Composable
private fun AzkarCard(
    dua: Dua,
    count: Int,
    arabicSize: Float,
    amharicSize: Float,
    showTransliteration: Boolean,
    showTranslation: Boolean,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val target = azkarTarget(dua)
    val done = count >= target
    val shape = RoundedCornerShape(26.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .glass(shape),
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (dua.repeat > 1) {
                    RepeatBadge(dua.repeat)
                    Spacer(Modifier.width(8.dp))
                }
                Spacer(Modifier.weight(1f))
                if (done) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = stringResource(R.string.azkar_done),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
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
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    style = arabicTextStyle(arabicSize),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            if (showTransliteration && dua.transliteration.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.transliteration),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = dua.transliteration,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = (amharicSize - 1f).coerceAtLeast(12f).sp,
                        lineHeight = ((amharicSize - 1f).coerceAtLeast(12f) * 1.8f).sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Justify,
                )
            }

            if (showTranslation) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = dua.amharic,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = amharicSize.sp,
                        lineHeight = (amharicSize * 1.75f).sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Spacer(Modifier.height(12.dp))
            AzkarTapBar(
                count = count,
                target = target,
                done = done,
                onIncrement = onIncrement,
                onReset = onReset,
            )
        }
    }
}

/**
 * The tick target of a single dua. Fills from the left as you tap, turns into a
 * check when the count is reached, and clears on long-press.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AzkarTapBar(
    count: Int,
    target: Int,
    done: Boolean,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
) {
    val fraction = if (target == 0) 0f else (count.toFloat() / target)
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 500f),
        label = "azkar-tick",
    )
    val shape = RoundedCornerShape(16.dp)
    val track = if (done) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.34f)
    }
    val fill = if (done) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
    } else {
        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.20f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(shape)
            .background(track)
            .combinedClickable(onClick = onIncrement, onLongClick = onReset),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animated)
                .height(46.dp)
                .background(fill),
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (done) {
                    stringResource(R.string.azkar_done)
                } else {
                    stringResource(R.string.azkar_count, count, target)
                },
                style = MaterialTheme.typography.labelLarge,
                color = if (done) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            Spacer(Modifier.weight(1f))
            if (done) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            } else {
                Text(
                    text = "+1",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }
}

/** A quiet row on the home screen: the adhkar chapter and today's progress. */
@Composable
internal fun AzkarEntryCard(
    chapter: Chapter,
    done: Int,
    total: Int,
    onClick: () -> Unit,
    entranceGate: EntranceGate = rememberEntranceGate(),
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .entrance(gate = entranceGate, key = "azkar", delayMillis = 140, distance = 26f)
            .glass(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.14f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.WbSunny,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = chapter.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.azkar_progress, done, total),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}
