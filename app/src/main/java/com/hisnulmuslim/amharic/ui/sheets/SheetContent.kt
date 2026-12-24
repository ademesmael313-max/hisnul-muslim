package com.hisnulmuslim.amharic.ui.sheets

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.hisnulmuslim.amharic.R
import com.hisnulmuslim.amharic.data.AppSettings
import com.hisnulmuslim.amharic.data.Dua
import com.hisnulmuslim.amharic.data.DuaBook
import com.hisnulmuslim.amharic.ui.components.DuaCard
import com.hisnulmuslim.amharic.ui.components.EmptyState
import com.hisnulmuslim.amharic.ui.components.SectionHeader
import com.hisnulmuslim.amharic.ui.screens.FavoritesList

/** Search results reorder on a damped spring instead of snapping. */
private val ResultsFade = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
)
private val ResultsPlacement = spring<IntOffset>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
)

/**
 * Search inside the sheet: the query is local to the sheet, so closing it puts
 * the reader back exactly as it was, and every result still carries its own
 * favourite, counter, copy and share actions.
 */
@Composable
fun SearchSheetBody(
    book: DuaBook,
    settings: AppSettings,
    onToggleFavorite: (Int) -> Unit,
    onCount: (Dua) -> Unit,
    onResetCount: (Int) -> Unit,
    modifier: Modifier = Modifier,
    // Preview seed: opens the sheet already showing results.
    initialQuery: String = "",
) {
    var query by rememberSaveable { mutableStateOf(initialQuery) }
    val results = remember(query) { book.search(query) }
    val focus = remember { FocusRequester() }

    // A search sheet that is not ready to type is a wasted gesture. Previews and
    // screenshot tests compose without a window to give focus to.
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }

    Column(modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .focusRequester(focus),
            placeholder = { Text(stringResource(R.string.search_hint)) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.clear_search),
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
            ),
        )

        if (query.isBlank()) {
            EmptyState(
                title = stringResource(R.string.search_prompt),
                hint = stringResource(R.string.search_scope_hint),
                icon = Icons.Filled.Search,
            )
            return@Column
        }

        SectionHeader(
            title = stringResource(R.string.search_results),
            trailing = stringResource(R.string.duas_count, results.size),
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 4.dp),
        )

        if (results.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.no_results),
                hint = stringResource(R.string.no_results_hint),
                icon = Icons.Filled.Search,
            )
            return@Column
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(items = results, key = { dua: Dua -> dua.id }) { dua ->
                DuaCard(
                    dua = dua,
                    settings = settings,
                    isFavorite = settings.favorites.contains(dua.id),
                    count = settings.counters[dua.id] ?: 0,
                    onToggleFavorite = { onToggleFavorite(dua.id) },
                    onCount = { onCount(dua) },
                    onResetCount = { onResetCount(dua.id) },
                    showChapter = true,
                    // Matching duas glide to their new place and fade in and out
                    // as the query narrows, instead of snapping between sets.
                    modifier = Modifier.animateItem(
                        fadeInSpec = ResultsFade,
                        placementSpec = ResultsPlacement,
                        fadeOutSpec = ResultsFade,
                    ),
                )
            }
        }
    }
}

/** The favourites, hosted in the sheet: same cards, same actions, one tap away. */
@Composable
fun FavoritesSheetBody(
    book: DuaBook,
    settings: AppSettings,
    onToggleFavorite: (Int) -> Unit,
    onCount: (Dua) -> Unit,
    onResetCount: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    FavoritesList(
        book = book,
        settings = settings,
        onToggleFavorite = onToggleFavorite,
        onCount = onCount,
        onResetCount = onResetCount,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
        modifier = modifier,
    )
}
