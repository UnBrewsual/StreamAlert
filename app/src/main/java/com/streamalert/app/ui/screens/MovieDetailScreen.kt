package com.streamalert.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.streamalert.app.data.local.ProviderEntry
import com.streamalert.app.data.local.WatchedMovieEntity
import com.streamalert.app.isOnline
import com.streamalert.app.model.StreamingService
import com.streamalert.app.ui.formatCheckedDate
import com.streamalert.app.ui.tmdbPosterUrl

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MovieDetailScreen(
    movie: WatchedMovieEntity?,
    selectedServiceKeys: Set<String>,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onRemove: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Movie Details", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = onRefresh,
                        enabled = !isRefreshing && context.isOnline(),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        if (movie == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (isRefreshing) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                AsyncImage(
                    model = tmdbPosterUrl(movie.posterPath, "w342"),
                    contentDescription = movie.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(120.dp)
                        .height(180.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = movie.title,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = movie.releaseYear,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Last checked:\n${formatCheckedDate(movie.lastCheckedEpochMs)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (movie.overview.isNotBlank()) {
                Spacer(Modifier.height(20.dp))
                Text("Overview", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = movie.overview,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(24.dp))
            ProviderGroupSection(
                title = "Stream (included)",
                providers = movie.streamProviders.filterNot { it.providerName.contains("Fandango", ignoreCase = true) },
                selectedServiceKeys = selectedServiceKeys,
                highlightOwned = true
            )

            Spacer(Modifier.height(16.dp))
            ProviderGroupSection(
                title = "Rent",
                providers = movie.rentProviders.filterNot { it.providerName.contains("Fandango", ignoreCase = true) },
                selectedServiceKeys = selectedServiceKeys,
                highlightOwned = false
            )

            Spacer(Modifier.height(16.dp))
            ProviderGroupSection(
                title = "Buy",
                providers = movie.buyProviders.filterNot { it.providerName.contains("Fandango", ignoreCase = true) },
                selectedServiceKeys = selectedServiceKeys,
                highlightOwned = false
            )

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Streaming data provided by TMDB / JustWatch.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(24.dp))
            OutlinedButton(
                onClick = {
                    val imdbId = movie.imdbId
                    val url = if (!imdbId.isNullOrBlank()) {
                        "https://www.imdb.com/title/$imdbId/"
                    } else {
                        "https://www.themoviedb.org/movie/${movie.tmdbId}"
                    }
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (!movie.imdbId.isNullOrBlank()) "Open on IMDb" else "Open on TMDB",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onRemove,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(Icons.Default.Delete, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Remove from watchlist", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProviderGroupSection(
    title: String,
    providers: List<ProviderEntry>,
    selectedServiceKeys: Set<String>,
    highlightOwned: Boolean
) {
    Text(text = title, style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(8.dp))

    if (providers.isEmpty()) {
        Text(
            text = "Not available",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        return
    }

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        providers.forEach { provider ->
            val owned = highlightOwned &&
                StreamingService.fromTmdbProviderId(provider.providerId)?.key in selectedServiceKeys

            Surface(
                shape = MaterialTheme.shapes.small,
                color = if (owned) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
            ) {
                Text(
                    text = if (owned) "${provider.providerName} ✓" else provider.providerName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (owned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
    }
}
