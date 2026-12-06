package com.hisnulmuslim.amharic.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hisnulmuslim.amharic.BookUiState
import com.hisnulmuslim.amharic.BookViewModel
import com.hisnulmuslim.amharic.R
import com.hisnulmuslim.amharic.data.AppSettings
import com.hisnulmuslim.amharic.data.DuaBook
import com.hisnulmuslim.amharic.ui.components.ErrorScreen
import com.hisnulmuslim.amharic.ui.components.LoadingScreen
import com.hisnulmuslim.amharic.ui.components.MessageScreen
import com.hisnulmuslim.amharic.ui.screens.AboutScreen
import com.hisnulmuslim.amharic.ui.screens.CategoryScreen
import com.hisnulmuslim.amharic.ui.screens.ChapterScreen
import com.hisnulmuslim.amharic.ui.screens.FavoritesScreen
import com.hisnulmuslim.amharic.ui.screens.HomeScreen
import com.hisnulmuslim.amharic.ui.screens.SettingsScreen
import com.hisnulmuslim.amharic.ui.screens.TasbihScreen
import com.hisnulmuslim.amharic.ui.theme.HisnulMuslimTheme

private object Routes {
    const val HOME = "home"
    const val CATEGORY = "category/{categoryId}"
    const val CHAPTER = "chapter/{chapterId}"
    const val FAVORITES = "favorites"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
    const val TASBIH = "tasbih"

    fun category(id: String) = "category/$id"

    fun chapter(id: Int) = "chapter/$id"
}

@Composable
fun HisnulApp(
    appVersion: String,
    viewModel: BookViewModel = viewModel(),
) {
    val settings by viewModel.settings.collectAsState()
    val bookState by viewModel.bookState.collectAsState()

    val darkTheme = when (settings.themeMode) {
        AppSettings.THEME_LIGHT -> false
        AppSettings.THEME_DARK -> true
        else -> isSystemInDarkTheme()
    }

    HisnulMuslimTheme(darkTheme = darkTheme) {
        when (val state = bookState) {
            is BookUiState.Loading -> LoadingScreen()
            is BookUiState.Failed -> ErrorScreen(onRetry = viewModel::loadBook)
            is BookUiState.Ready -> AppNavigation(
                book = state.book,
                settings = settings,
                appVersion = appVersion,
                viewModel = viewModel,
            )
        }
    }
}

@Composable
private fun AppNavigation(
    book: DuaBook,
    settings: AppSettings,
    appVersion: String,
    viewModel: BookViewModel,
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        enterTransition = {
            slideInHorizontally(
                animationSpec = tween(320, easing = FastOutSlowInEasing),
            ) { width -> width / 10 } + fadeIn(tween(240))
        },
        exitTransition = { fadeOut(tween(160)) },
        popEnterTransition = { fadeIn(tween(220)) },
        popExitTransition = {
            slideOutHorizontally(
                animationSpec = tween(280, easing = FastOutSlowInEasing),
            ) { width -> width / 10 } + fadeOut(tween(200))
        },
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                book = book,
                settings = settings,
                duaOfTheDay = book.allDuas.firstOrNull { it.id == viewModel.duaOfTheDayId },
                onOpenChapter = { navController.navigate(Routes.chapter(it)) },
                onOpenCategory = { navController.navigate(Routes.category(it)) },
                onToggleFavorite = viewModel::toggleFavorite,
                onCount = { viewModel.incrementCounter(it.id, it.repeat) },
                onResetCount = viewModel::resetCounter,
                onOpenFavorites = { navController.navigate(Routes.FAVORITES) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenTasbih = { navController.navigate(Routes.TASBIH) },
            )
        }

        composable(
            route = Routes.CATEGORY,
            arguments = listOf(navArgument("categoryId") { type = NavType.StringType }),
        ) { entry ->
            val categoryId = entry.arguments?.getString("categoryId").orEmpty()
            val category = book.category(categoryId)
            if (category == null) {
                MessageScreen(
                    title = stringResource(R.string.category_not_found),
                    body = stringResource(R.string.category_not_found_body),
                    actionLabel = stringResource(R.string.back),
                    onAction = { navController.popBackStack() },
                )
            } else {
                CategoryScreen(
                    book = book,
                    category = category,
                    onBack = { navController.popBackStack() },
                    onOpenChapter = { navController.navigate(Routes.chapter(it)) },
                )
            }
        }

        composable(
            route = Routes.CHAPTER,
            arguments = listOf(navArgument("chapterId") { type = NavType.IntType }),
        ) { entry ->
            val chapterId = entry.arguments?.getInt("chapterId") ?: 0
            val chapter = book.chapter(chapterId)
            if (chapter == null) {
                MessageScreen(
                    title = stringResource(R.string.chapter_not_found),
                    body = stringResource(R.string.chapter_not_found_body),
                    actionLabel = stringResource(R.string.back),
                    onAction = { navController.popBackStack() },
                )
            } else {
                ChapterScreen(
                    book = book,
                    chapter = chapter,
                    settings = settings,
                    onBack = { navController.popBackStack() },
                    onOpenChapter = { navController.navigate(Routes.chapter(it)) },
                    onToggleFavorite = viewModel::toggleFavorite,
                    onCount = { viewModel.incrementCounter(it.id, it.repeat) },
                    onResetCount = viewModel::resetCounter,
                )
            }
        }

        composable(Routes.FAVORITES) {
            FavoritesScreen(
                book = book,
                settings = settings,
                onBack = { navController.popBackStack() },
                onToggleFavorite = viewModel::toggleFavorite,
                onCount = { viewModel.incrementCounter(it.id, it.repeat) },
                onResetCount = viewModel::resetCounter,
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                settings = settings,
                versionName = appVersion,
                onBack = { navController.popBackStack() },
                onThemeMode = viewModel::setThemeMode,
                onArabicSize = viewModel::setArabicSize,
                onAmharicSize = viewModel::setAmharicSize,
                onShowArabic = viewModel::setShowArabic,
                onShowTranslation = viewModel::setShowTranslation,
                onShowTransliteration = viewModel::setShowTransliteration,
                onResetCounters = viewModel::resetAllCounters,
                onClearFavorites = viewModel::clearFavorites,
                onOpenAbout = { navController.navigate(Routes.ABOUT) },
            )
        }

        composable(Routes.ABOUT) {
            AboutScreen(
                appVersion = appVersion,
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.TASBIH) {
            TasbihScreen(
                count = settings.tasbihCount,
                onCount = { target ->
                    val next = (settings.tasbihCount + 1).coerceAtMost(target)
                    viewModel.setTasbihCount(next)
                },
                onReset = { viewModel.setTasbihCount(0) },
                onBack = { navController.popBackStack() },
            )
        }
    }
}
