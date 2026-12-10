package com.streamalert.app.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.streamalert.app.AppContainer
import com.streamalert.app.data.local.UserSettings
import com.streamalert.app.notifications.NotificationHelper
import com.streamalert.app.ui.screens.*
import com.streamalert.app.worker.WorkScheduler
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import com.streamalert.app.data.local.WatchedMovieEntity

private object Routes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val ADD_MOVIE = "add_movie"
    const val MOVIE_DETAIL = "movie_detail/{movieId}"
    const val SETTINGS = "settings"

    fun movieDetail(movieId: Int) = "movie_detail/$movieId"
}

@Composable
fun StreamAlertApp(
    container: AppContainer,
    initialDeepLinkMovieId: Int?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val navController = rememberNavController()

    val settingsState by container.preferencesRepository.settingsFlow
        .collectAsStateWithLifecycle(initialValue = null)
    val watchlist by container.watchlistRepository.observeWatchlist()
        .collectAsStateWithLifecycle(initialValue = emptyList())

    var isRefreshing by remember { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        scope.launch {
            container.preferencesRepository.setAlertsEnabled(granted)
            WorkScheduler.syncSchedule(context, granted)
        }
    }

    val settings: UserSettings = settingsState ?: return

    val startDestination = Routes.HOME

    LaunchedEffect(initialDeepLinkMovieId, settings.onboardingCompleted) {
        if (initialDeepLinkMovieId != null) {
            navController.navigate(Routes.movieDetail(initialDeepLinkMovieId))
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificationHelper.hasPermission(context)
        ) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            WorkScheduler.syncSchedule(context, settings.alertsEnabled)
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                movies = watchlist,
                settings = settings,
                isRefreshing = isRefreshing,
                onRefreshClick = {
                    if (isRefreshing) return@HomeScreen
                    scope.launch {
                        isRefreshing = true
                        container.watchlistRepository.refreshAllWatchlist()
                        isRefreshing = false
                    }
                },
                onAddMovieClick = { navController.navigate(Routes.ADD_MOVIE) },
                onMovieClick = { id -> navController.navigate(Routes.movieDetail(id)) },
                onDeleteMovie = { movie ->
                    scope.launch { container.watchlistRepository.removeMovie(movie.tmdbId) }
                },
                onRestoreMovie = { movie ->
                    scope.launch { container.watchlistRepository.restoreMovie(movie) }
                },
                onSettingsClick = { navController.navigate(Routes.SETTINGS) }
            )
        }

        composable(Routes.ADD_MOVIE) {
            AddMovieScreen(
                repository = container.watchlistRepository,
                existingIds = watchlist.map { it.tmdbId }.toSet(),
                onBack = { navController.popBackStack() },
                onMovieAdded = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.MOVIE_DETAIL,
            arguments = listOf(navArgument("movieId") { type = NavType.IntType })
        ) { entry ->
            val movieId = entry.arguments?.getInt("movieId") ?: return@composable
            val movie by container.watchlistRepository.observeMovie(movieId)
                .collectAsStateWithLifecycle(initialValue = null)

            MovieDetailScreen(
                movie = movie,
                selectedServiceKeys = settings.selectedServiceKeys,
                isRefreshing = isRefreshing,
                onRefresh = {
                    val current = movie ?: return@MovieDetailScreen
                    scope.launch {
                        isRefreshing = true
                        runCatching {
                            container.watchlistRepository.refreshSingleMovie(
                                movie = current,
                                region = settings.region,
                                selectedServiceKeys = settings.selectedServiceKeys
                            )
                        }
                        isRefreshing = false
                    }
                },
                onRemove = {
                    scope.launch {
                        container.watchlistRepository.removeMovie(movieId)
                        navController.popBackStack()
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                settings = settings,
                onToggleService = { key ->
                    scope.launch {
                        val updated = if (key in settings.selectedServiceKeys) {
                            settings.selectedServiceKeys - key
                        } else {
                            settings.selectedServiceKeys + key
                        }
                        container.preferencesRepository.setSelectedServices(updated)
                    }
                },
                onSelectRegion = { region ->
                    scope.launch {
                        container.preferencesRepository.setRegion(region)
                        isRefreshing = true
                        container.watchlistRepository.refreshAllWatchlist()
                        isRefreshing = false
                    }
                },
                onToggleAlerts = { enabled ->
                    scope.launch {
                        container.preferencesRepository.setAlertsEnabled(enabled)
                        WorkScheduler.syncSchedule(context, enabled)
                    }
                },
                onToggleRentAlerts = { enabled ->
                    scope.launch {
                        container.preferencesRepository.setRentAlertsEnabled(enabled)
                    }
                },
                onSaveTmdbApiKey = { key ->
                    scope.launch {
                        container.preferencesRepository.setTmdbApiKey(key)
                    }
                },
                movies = watchlist,
                onImportJson = { json ->
                    scope.launch {
                        runCatching {
                            val imported = Json { ignoreUnknownKeys = true }
                                .decodeFromString<List<WatchedMovieEntity>>(json)
                            container.watchlistRepository.importMovies(imported)
                        }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
