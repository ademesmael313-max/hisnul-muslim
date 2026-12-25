package com.hisnulmuslim.amharic.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hisnulmuslim.amharic.R
import com.hisnulmuslim.amharic.data.AppSettings
import com.hisnulmuslim.amharic.data.Dua
import com.hisnulmuslim.amharic.data.DuaBook
import com.hisnulmuslim.amharic.ui.components.DuaCard
import com.hisnulmuslim.amharic.ui.components.EmptyState
import com.hisnulmuslim.amharic.ui.components.ScreenHeader
import com.hisnulmuslim.amharic.ui.components.SectionHeader
import com.hisnulmuslim.amharic.ui.components.contentSidePadding
import com.hisnulmuslim.amharic.ui.components.glassBackdrop

@Composable
fun FavoritesScreen(
    book: DuaBook,
    settings: AppSettings,
    onBack: () -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onCount: (Dua) -> Unit,
    onResetCount: (Int) -> Unit,
    // Preview seed: opens the screen part-way down so the frozen header shows.
    initialScrollIndex: Int = 0,
) {
    val sidePadding = contentSidePadding()
    val favorites = book.allDuas.filter { settings.favorites.contains(it.id) }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialScrollIndex)
    val scrolled by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 6 } }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ScreenHeader(
                title = stringResource(R.string.favorites),
                kicker = if (favorites.isEmpty()) {
                    null
                } else {
                    stringResource(R.string.duas_count, favorites.size)
                },
                onBack = onBack,
                frosted = scrolled,
            )
        },
    ) { innerPadding ->
        FavoritesList(
            book = book,
            settings = settings,
            onToggleFavorite = onToggleFavorite,
            onCount = onCount,
            onResetCount = onResetCount,
            contentPadding = PaddingValues(
                start = sidePadding,
                end = sidePadding,
                top = innerPadding.calculateTopPadding() + 4.dp,
                bottom = innerPadding.calculateBottomPadding() + 28.dp,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .glassBackdrop(),
            state = listState,
        )
    }
}

/**
 * The favourites list itself, shared by the full screen and the reader's sheet
 * so both show exactly the same sections, order and cards.
 */
@Composable
fun FavoritesList(
    book: DuaBook,
    settings: AppSettings,
    onToggleFavorite: (Int) -> Unit,
    onCount: (Dua) -> Unit,
    onResetCount: (Int) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
) {
    val favorites = book.allDuas.filter { settings.favorites.contains(it.id) }
    val byChapter = favorites.groupBy { it.chapterId }

    LazyColumn(
        modifier = modifier,
        state = state,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (favorites.isEmpty()) {
            item(key = "empty") {
                EmptyState(
                    title = stringResource(R.string.favorites_empty),
                    hint = stringResource(R.string.favorites_empty_hint),
                )
            }
        } else {
            byChapter.forEach { (chapterId, duas) ->
                item(key = "chapter-$chapterId") {
                    SectionHeader(
                        title = duas.first().chapterTitle,
                        trailing = stringResource(R.string.duas_count, duas.size),
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                items(items = duas, key = { dua: Dua -> dua.id }) { dua ->
                    DuaCard(
                        dua = dua,
                        settings = settings,
                        isFavorite = true,
                        count = settings.counters[dua.id] ?: 0,
                        onToggleFavorite = { onToggleFavorite(dua.id) },
                        onCount = { onCount(dua) },
                        onResetCount = { onResetCount(dua.id) },
                        // Un-favouriting a card glides the rest up rather than
                        // dropping them into place.
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }
}
