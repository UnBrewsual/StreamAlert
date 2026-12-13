package com.streamalert.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.streamalert.app.data.local.UserSettings
import com.streamalert.app.data.local.WatchedMovieEntity
import com.streamalert.app.isOnline
import com.streamalert.app.ui.formatCheckedDate
import com.streamalert.app.ui.formatReleaseDate
import com.streamalert.app.ui.tmdbPosterUrl
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    movies: List<WatchedMovieEntity>,
    settings: UserSettings,
    isRefreshing: Boolean,
    onRefreshClick: () -> Unit,
    onAddMovieClick: () -> Unit,
    onMovieClick: (Int) -> Unit,
    onDeleteMovie: (WatchedMovieEntity) -> Unit,
    onSettingsClick: () -> Unit
) {
    val context = LocalContext.current
    val online = remember(movies, isRefreshing) { context.isOnline() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "StreamAlert",
                        style = MaterialTheme.typography.headlineMedium
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                actions = {
                    IconButton(
                        onClick = onRefreshClick,
                        enabled = !isRefreshing && online,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Check now")
                    }
                    IconButton(
                        onClick = onSettingsClick,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                Button(
                    onClick = onAddMovieClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(58.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Add Movie", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (isRefreshing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = buildString {
                        if (!online) append("Offline — showing saved availability • ")
                        append("Last checked: ")
                        val latestMovieCheck = movies.maxOfOrNull { it.lastCheckedEpochMs } ?: 0L
                        append(formatCheckedDate(maxOf(settings.lastGlobalCheckEpochMs, latestMovieCheck)))
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            if (movies.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Your watchlist is empty.\nTap \"Add Movie\" below to start tracking.",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(movies, key = { it.tmdbId }) { movie ->
                        HoldToDeleteMovieRow(
                            onDelete = { onDeleteMovie(movie) }
                        ) {
                            WatchlistMovieCard(
                                movie = movie,
                                selectedServiceKeys = settings.selectedServiceKeys,
                                onClick = { onMovieClick(movie.tmdbId) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HoldToDeleteMovieRow(
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val density = LocalDensity.current
    val revealWidth = 132.dp
    val armThreshold = 84.dp
    val maxRevealPx = remember(density) { with(density) { revealWidth.toPx() } }
    val armPx = remember(density) { with(density) { armThreshold.toPx() } }

    var offsetX by remember { mutableFloatStateOf(0f) }
    var isArmed by remember { mutableStateOf(false) }
    var isHolding by remember { mutableStateOf(false) }

    LaunchedEffect(isArmed, isHolding) {
        if (isArmed && isHolding) {
            delay(1_000L)
            onDelete()
            offsetX = 0f
            isArmed = false
            isHolding = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(MaterialTheme.shapes.medium)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(if (isArmed) Color(0xFFB3261E) else MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 16.dp)
                .pointerInput(isArmed) {
                    detectTapGestures(
                        onPress = {
                            if (isArmed) {
                                isHolding = true
                                try {
                                    awaitRelease()
                                } finally {
                                    isHolding = false
                                }
                            }
                        }
                    )
                },
            contentAlignment = Alignment.CenterEnd
        ) {
            if (isArmed) {
                Text(
                    text = if (isHolding) "Keep holding..." else "Hold to delete",
                    color = Color.White,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.roundToInt(), 0) }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (abs(offsetX) >= armPx) {
                                offsetX = -maxRevealPx
                                isArmed = true
                            } else {
                                offsetX = 0f
                                isArmed = false
                                isHolding = false
                            }
                        },
                        onDragCancel = {
                            offsetX = 0f
                            isArmed = false
                            isHolding = false
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            val next = (offsetX + dragAmount).coerceIn(-maxRevealPx, 0f)
                            offsetX = next
                            if (abs(next) < armPx) {
                                isArmed = false
                                isHolding = false
                            }
                        }
                    )
                },
            content = content
        )
    }
}

@Composable
private fun WatchlistMovieCard(
    movie: WatchedMovieEntity,
    selectedServiceKeys: Set<String>,
    onClick: () -> Unit
) {
    val availableOnUserServices = remember(movie.streamProviders) {
        movie.streamProviders.map { it.providerName }.distinct()
    }

    val rentBuyNames = remember(movie.rentProviders, movie.buyProviders) {
        (movie.rentProviders + movie.buyProviders).map { it.providerName }.distinct()
    }
    val isAvailable = availableOnUserServices.isNotEmpty() || rentBuyNames.isNotEmpty()

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = tmdbPosterUrl(movie.posterPath, "w185"),
                contentDescription = movie.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(72.dp)
                    .height(108.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = formatReleaseDate(
                        movie.releaseDate,
                        fallback = movie.releaseYear.ifBlank { "—" }
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))

                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = if (isAvailable) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Text(
                        text = when {
                            availableOnUserServices.isNotEmpty() -> "Streaming on ${availableOnUserServices.joinToString(", ")}"
                            rentBuyNames.isNotEmpty() -> "Available to rent/buy on ${rentBuyNames.joinToString(", ")}"
                            else -> "Not streaming yet"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isAvailable) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}