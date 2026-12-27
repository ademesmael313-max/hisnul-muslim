package com.hisnulmuslim.amharic.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalContext
import com.hisnulmuslim.amharic.ui.components.shareText
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hisnulmuslim.amharic.R
import com.hisnulmuslim.amharic.data.AppSettings
import com.hisnulmuslim.amharic.data.Chapter
import com.hisnulmuslim.amharic.data.Dua
import com.hisnulmuslim.amharic.data.DuaBook
import com.hisnulmuslim.amharic.ui.components.ChapterBadge
import com.hisnulmuslim.amharic.ui.components.ChapterTransition
import com.hisnulmuslim.amharic.ui.components.DuaSheet
import com.hisnulmuslim.amharic.ui.components.HeaderIcon
import com.hisnulmuslim.amharic.ui.components.LocalDuaSheetController
import com.hisnulmuslim.amharic.ui.components.DuaCard
import com.hisnulmuslim.amharic.ui.components.ReaderDisplayBar
import com.hisnulmuslim.amharic.ui.components.ScreenHeader
import com.hisnulmuslim.amharic.ui.components.chapterBadgeSharedElement
import com.hisnulmuslim.amharic.ui.components.chapterCardBounds
import com.hisnulmuslim.amharic.ui.components.chapterTitleSharedElement
import com.hisnulmuslim.amharic.ui.components.contentSidePadding
import com.hisnulmuslim.amharic.ui.components.glass
import com.hisnulmuslim.amharic.ui.components.glassBackdrop
import com.hisnulmuslim.amharic.ui.components.isLightTheme
import com.hisnulmuslim.amharic.ui.theme.categoryAccent

@Composable
fun ChapterScreen(
    book: DuaBook,
    chapter: Chapter,
    settings: AppSettings,
    onBack: () -> Unit,
    onOpenChapter: (Int) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onCount: (Dua) -> Unit,
    onResetCount: (Int) -> Unit,
    // Preview seed: opens the screen part-way down so the frozen header shows.
    initialScrollIndex: Int = 0,
    /** Links this header to the chapter card that opened it. Null outside navigation. */
    transition: ChapterTransition? = null,
    /** Reports the dua index on screen, so home can offer to resume here. */
    onReadingProgress: (Int, Int) -> Unit = { _, _ -> },
) {
    val index = book.chapters.indexOfFirst { it.id == chapter.id }
    val previous = book.chapters.getOrNull(index - 1)
    val next = book.chapters.getOrNull(index + 1)
    val sheets = LocalDuaSheetController.current
    val sidePadding = contentSidePadding()
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialScrollIndex)
    val scrolled by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 6 } }
    // The medallion has to arrive in the same colour it left the card in.
    val badgeTint = if (transition == null) {
        MaterialTheme.colorScheme.primary
    } else {
        val accentIndex = book.categories.indexOfFirst { it.id == chapter.categoryId }.coerceAtLeast(0)
        categoryAccent(accentIndex, isLightTheme())
    }

    // Reader-local display toggles: seeded from the reading settings so the
    // page opens the way Settings says, then left alone — flipping them here
    // does not rewrite the app-wide defaults.
    var showTransliteration by rememberSaveable { mutableStateOf(settings.showTransliteration) }
    var showTranslation by rememberSaveable { mutableStateOf(settings.showTranslation) }
    var showSource by rememberSaveable { mutableStateOf(false) }
    val cardSettings = remember(showTransliteration, showTranslation, settings) {
        settings.copy(
            showTransliteration = showTransliteration,
            showTranslation = showTranslation,
        )
    }
    val sourceLabel = remember(book, chapter) {
        buildString {
            append(book.category(chapter.categoryId)?.title.orEmpty())
            if (isNotEmpty()) append(" · ")
            append(chapter.title)
        }
    }

    // Scroll anchor: remember where the reader was before a toggle changes the
    // height of the cards around it, and re-pin that line once the new sizes
    // are laid out. Cards are keyed on dua id, so the list keeps its identity
    // and only the offset needs a nudge.
    var anchorRequest by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    LaunchedEffect(anchorRequest) {
        val request = anchorRequest ?: return@LaunchedEffect
        listState.requestScrollToItem(request.first, request.second)
        anchorRequest = null
    }
    fun onDisplayToggle(change: () -> Unit) {
        anchorRequest = listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        change()
    }

    // Where the reader is, as a fraction of the chapter: the hairline that sits
    // under the header, and the position home will offer to resume from.
    val readingProgress by remember {
        derivedStateOf {
            val total = chapter.duas.size
            if (total == 0) 0f else (listState.firstVisibleItemIndex.toFloat() / total)
                .coerceIn(0f, 1f)
        }
    }
    LaunchedEffect(chapter.id) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { index -> onReadingProgress(chapter.id, index) }
    }

    val context = LocalContext.current
    val chapterShareText = remember(book, chapter) {
        buildString {
            append(chapter.title)
            append("\n\n")
            append(chapter.duas.joinToString("\n\n") { it.shareText() })
            append("\n\n— ሂስኑል ሙስሊም")
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                ScreenHeader(
                    title = chapter.title,
                    kicker = (book.category(chapter.categoryId)?.title ?: "") + " · " +
                        stringResource(R.string.duas_count, chapter.duas.size),
                    onBack = onBack,
                    frosted = scrolled,
                    modifier = Modifier.chapterCardBounds(transition, chapter.id),
                    titleModifier = Modifier.chapterTitleSharedElement(transition, chapter.id),
                    // The medallion is what makes the header the far end of the
                    // card: without it the title would land next to nothing.
                    badge = if (transition == null) {
                        null
                    } else {
                        {
                            ChapterBadge(
                                chapterId = chapter.id,
                                tint = badgeTint,
                                modifier = Modifier.chapterBadgeSharedElement(transition, chapter.id),
                            )
                        }
                    },
                    // Search and favourites are sheets over the page, so the
                    // reader keeps its place while you look something up.
                    actions = {
                        HeaderIcon(
                            icon = Icons.Filled.Search,
                            label = stringResource(R.string.search),
                            onClick = { sheets?.open(DuaSheet.SEARCH) },
                        )
                        Spacer(Modifier.width(6.dp))
                        HeaderIcon(
                            icon = Icons.Filled.BookmarkBorder,
                            label = stringResource(R.string.favorites),
                            onClick = { sheets?.open(DuaSheet.FAVORITES) },
                        )
                    },
                )
                ReadingProgressHairline(progress = readingProgress)
            }
        },
        bottomBar = {
            ReaderActionStrip(
                canGoPrevious = previous != null,
                canGoNext = next != null,
                onPrevious = { previous?.let { onOpenChapter(it.id) } },
                onNext = { next?.let { onOpenChapter(it.id) } },
                onDisplay = { sheets?.open(DuaSheet.DISPLAY) },
                onShare = { shareText(context, chapterShareText) },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            state = listState,
            // A reading column, not a list that fills the screen: the text is
            // what the eye should track, so it keeps a generous margin.
            contentPadding = PaddingValues(
                start = 22.dp,
                end = 22.dp,
                top = innerPadding.calculateTopPadding() + 6.dp,
                bottom = innerPadding.calculateBottomPadding() + 20.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // First item rather than a fixed bar: the reader keeps its habit of
            // scrolling under the header, and the chips sit where the eye starts.
            item(key = "display-bar") {
                ReaderDisplayBar(
                    showTransliteration = showTransliteration,
                    showTranslation = showTranslation,
                    showSource = showSource,
                    onToggleTransliteration = {
                        onDisplayToggle { showTransliteration = !showTransliteration }
                    },
                    onToggleTranslation = {
                        onDisplayToggle { showTranslation = !showTranslation }
                    },
                    onToggleSource = {
                        onDisplayToggle { showSource = !showSource }
                    },
                )
            }
            items(items = chapter.duas, key = { dua: Dua -> dua.id }) { dua ->
                DuaCard(
                    dua = dua,
                    settings = cardSettings,
                    isFavorite = settings.favorites.contains(dua.id),
                    count = settings.counters[dua.id] ?: 0,
                    onToggleFavorite = { onToggleFavorite(dua.id) },
                    onCount = { onCount(dua) },
                    onResetCount = { onResetCount(dua.id) },
                    showSource = showSource,
                    source = sourceLabel,
                )
            }
            item(key = "footer") {
                Column(Modifier.padding(vertical = 14.dp)) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "ሂስኑል ሙስሊም · ${book.chapters.size} ምዕራፍ",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/**
 * The reading progress, as a hairline under the header: two stops, brass over a
 * neutral track, tied straight to scroll position.
 */
@Composable
private fun ReadingProgressHairline(progress: Float) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing),
        label = "reading-progress",
    )
    Box(
        Modifier
            .fillMaxWidth()
            .height(2.dp)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
    ) {
        Box(
            Modifier
                .fillMaxWidth(animated)
                .height(2.dp)
                .background(MaterialTheme.colorScheme.secondary),
        )
    }
}

/**
 * The reader's controls, docked as one floating strip: chapter navigation at the
 * ends, the reading settings and share in the middle. The app has no audio
 * player, so no audio button is pretended.
 */
@Composable
private fun ReaderActionStrip(
    canGoPrevious: Boolean,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onDisplay: () -> Unit,
    onShare: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .glass(RoundedCornerShape(22.dp))
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onPrevious, enabled = canGoPrevious) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.previous_chapter),
                tint = MaterialTheme.colorScheme.onSurface.copy(
                    alpha = if (canGoPrevious) 1f else 0.3f,
                ),
            )
        }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onDisplay) {
            Icon(
                imageVector = Icons.Filled.Tune,
                contentDescription = stringResource(R.string.display_settings),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        IconButton(onClick = onShare) {
            Icon(
                imageVector = Icons.Filled.Share,
                contentDescription = stringResource(R.string.share),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onNext, enabled = canGoNext) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = stringResource(R.string.next_chapter),
                tint = MaterialTheme.colorScheme.onSurface.copy(
                    alpha = if (canGoNext) 1f else 0.3f,
                ),
            )
        }
    }
}
