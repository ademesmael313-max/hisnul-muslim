package com.hisnulmuslim.amharic.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
        categoryAccent(accentIndex, isLightTheme()).first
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

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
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
                // Search and favourites come up as sheets over the page, so the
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
        },
        bottomBar = {
            Surface(
                color = Color.Transparent,
                modifier = Modifier.glass(
                    RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    FilledTonalButton(
                        onClick = { previous?.let { onOpenChapter(it.id) } },
                        enabled = previous != null,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = "‹ " + (previous?.title ?: stringResource(R.string.previous_chapter)),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                    FilledTonalButton(
                        onClick = { next?.let { onOpenChapter(it.id) } },
                        enabled = next != null,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = (next?.title ?: stringResource(R.string.next_chapter)) + " ›",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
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
                bottom = innerPadding.calculateBottomPadding() + 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // First item rather than a fixed bar: the reader keeps its habit of
            // scrolling under the frosted header, and the chips sit where the
            // eye starts a chapter.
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
                    Spacer(Modifier.height(4.dp))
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
