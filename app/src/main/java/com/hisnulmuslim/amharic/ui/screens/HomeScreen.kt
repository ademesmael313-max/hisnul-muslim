package com.hisnulmuslim.amharic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hisnulmuslim.amharic.R
import com.hisnulmuslim.amharic.data.AppSettings
import com.hisnulmuslim.amharic.data.Category
import com.hisnulmuslim.amharic.data.Chapter
import com.hisnulmuslim.amharic.data.Dua
import com.hisnulmuslim.amharic.data.DuaBook
import com.hisnulmuslim.amharic.ui.components.CategoryCard
import com.hisnulmuslim.amharic.ui.components.ChapterRow
import com.hisnulmuslim.amharic.ui.components.DuaCard
import com.hisnulmuslim.amharic.ui.components.EmptyState
import com.hisnulmuslim.amharic.ui.components.SectionHeader
import com.hisnulmuslim.amharic.ui.components.contentSidePadding

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    book: DuaBook,
    settings: AppSettings,
    duaOfTheDay: Dua?,
    onOpenChapter: (Int) -> Unit,
    onOpenCategory: (String) -> Unit,
    onToggleFavorite: (Int) -> Unit,
    onCount: (Dua) -> Unit,
    onResetCount: (Int) -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenTasbih: () -> Unit,
) {
    val sidePadding = contentSidePadding()
    var query by rememberSaveable { mutableStateOf("") }

    val results = remember(query) { book.search(query) }
    val grouped = remember(book) {
        book.categories
            .map { category -> category to book.chaptersOf(category.id) }
            .filter { (_, chapters) -> chapters.isNotEmpty() }
    }
    val accentIndex = remember(book) {
        book.categories.mapIndexed { index, category -> category.id to index }.toMap()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.home_title),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = stringResource(R.string.home_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenFavorites) {
                        Icon(
                            imageVector = Icons.Filled.BookmarkBorder,
                            contentDescription = stringResource(R.string.favorites),
                        )
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = stringResource(R.string.settings),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onOpenTasbih,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                icon = { Icon(Icons.Filled.Timer, contentDescription = null) },
                text = { Text(stringResource(R.string.tasbih)) },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(
                start = sidePadding,
                end = sidePadding,
                top = innerPadding.calculateTopPadding() + 12.dp,
                bottom = innerPadding.calculateBottomPadding() + 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "search") {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.search_hint)) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(
                                    Icons.Filled.Clear,
                                    contentDescription = stringResource(R.string.clear_search),
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                )
            }

            if (query.isBlank()) {
                if (duaOfTheDay != null) {
                    item(key = "daily") {
                        DuaOfTheDayCard(
                            dua = duaOfTheDay,
                            book = book,
                            isFavorite = settings.favorites.contains(duaOfTheDay.id),
                            onClick = { onOpenChapter(duaOfTheDay.chapterId) },
                            onToggleFavorite = { onToggleFavorite(duaOfTheDay.id) },
                        )
                    }
                }

                item(key = "categories-title") {
                    SectionHeader(
                        title = stringResource(R.string.categories),
                        trailing = stringResource(R.string.categories_count, book.categories.size),
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }

                items(
                    items = book.categories.chunked(2),
                    key = { row -> row.joinToString("-") { it.id } },
                ) { row ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        row.forEach { category ->
                            CategoryCard(
                                category = category,
                                chapterCount = book.chaptersOf(category.id).size,
                                accentIndex = accentIndex[category.id] ?: 0,
                                onClick = { onOpenCategory(category.id) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }

                item(key = "chapters-title") {
                    SectionHeader(
                        title = stringResource(R.string.all_chapters),
                        trailing = stringResource(
                            R.string.chapters_count,
                            book.chapters.size,
                            book.allDuas.size,
                        ),
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }

                grouped.forEach { (category, chapters) ->
                    item(key = "group-${category.id}") {
                        ChapterGroup(category = category, chapters = chapters, onOpenChapter = onOpenChapter)
                    }
                }
            } else {
                item(key = "results-title") {
                    SectionHeader(
                        title = stringResource(R.string.search_results),
                        trailing = stringResource(R.string.duas_count, results.size),
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                if (results.isEmpty()) {
                    item(key = "no-results") {
                        EmptyState(
                            title = stringResource(R.string.no_results),
                            hint = stringResource(R.string.no_results_hint),
                            icon = Icons.Filled.Search,
                        )
                    }
                } else {
                    items(items = results, key = { dua: Dua -> "result-${dua.id}" }) { dua ->
                        DuaCard(
                            dua = dua,
                            settings = settings,
                            isFavorite = settings.favorites.contains(dua.id),
                            count = settings.counters[dua.id] ?: 0,
                            onToggleFavorite = { onToggleFavorite(dua.id) },
                            onCount = { onCount(dua) },
                            onResetCount = { onResetCount(dua.id) },
                            showChapter = true,
                        )
                    }
                }
            }
        }
    }
}

/** A category heading followed by one card holding all of its chapters. */
@Composable
private fun ChapterGroup(
    category: Category,
    chapters: List<Chapter>,
    onOpenChapter: (Int) -> Unit,
) {
    Column {
        SectionHeader(
            title = category.title,
            trailing = stringResource(R.string.chapters_count, chapters.size, chapters.sumOf { it.duas.size }),
            modifier = Modifier.padding(top = 10.dp, bottom = 8.dp),
        )
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column {
                chapters.forEachIndexed { index, chapter ->
                    ChapterRow(
                        chapter = chapter,
                        categoryTitle = category.title,
                        onClick = { onOpenChapter(chapter.id) },
                    )
                    if (index != chapters.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 70.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DuaOfTheDayCard(
    dua: Dua,
    book: DuaBook,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(MaterialTheme.colorScheme.primary)
            .clickable(onClick = onClick),
    ) {
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.14f), Color.Transparent),
                    ),
                ),
        )
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = onPrimary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.dua_of_the_day),
                    style = MaterialTheme.typography.labelLarge,
                    color = onPrimary.copy(alpha = 0.9f),
                )
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onToggleFavorite, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = stringResource(
                            if (isFavorite) R.string.favorite_remove else R.string.favorite_add
                        ),
                        tint = onPrimary.copy(alpha = if (isFavorite) 1f else 0.75f),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = dua.chapterTitle,
                style = MaterialTheme.typography.titleMedium,
                color = onPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = dua.amharic,
                style = MaterialTheme.typography.bodyMedium,
                color = onPrimary.copy(alpha = 0.92f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatPill("${book.chapters.size} ምዕራፍ")
                StatPill("${book.allDuas.size} ዱዓ")
                StatPill("${book.categories.size} ምድብ")
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = "ንበብ →",
                style = MaterialTheme.typography.labelLarge,
                color = onPrimary,
            )
        }
    }
}

@Composable
private fun StatPill(text: String) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
        contentColor = MaterialTheme.colorScheme.onPrimary,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}
