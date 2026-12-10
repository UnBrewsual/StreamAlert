package com.streamalert.app.data

import com.streamalert.app.data.local.ProviderEntry
import com.streamalert.app.data.local.UserPreferencesRepository
import com.streamalert.app.data.local.WatchedMovieEntity
import com.streamalert.app.data.local.WatchlistDao
import com.streamalert.app.data.remote.TmdbApi
import com.streamalert.app.data.remote.TmdbMovieDetailResponse
import com.streamalert.app.data.remote.TmdbMovieSearchResult
import com.streamalert.app.data.remote.TmdbProviderDto
import com.streamalert.app.model.StreamingService
import kotlinx.coroutines.flow.Flow

data class RefreshMovieResult(
    val updatedMovie: WatchedMovieEntity,
    val newlyAvailableServices: List<String>,
    val newlyAvailableRentProviders: List<ProviderEntry>
)

class WatchlistRepository(
    private val dao: WatchlistDao,
    private val api: TmdbApi,
    private val prefs: UserPreferencesRepository
) {
    fun observeWatchlist(): Flow<List<WatchedMovieEntity>> = dao.observeAll()

    fun observeMovie(tmdbId: Int): Flow<WatchedMovieEntity?> = dao.observeById(tmdbId)

    suspend fun searchMovies(query: String): List<TmdbMovieSearchResult> {
        if (query.isBlank()) return emptyList()
        return api.searchMovies(query.trim()).results
    }

    suspend fun addMovieToWatchlist(tmdbId: Int): WatchedMovieEntity {
        val settings = prefs.getSettingsOnce()
        val detail = api.getMovieWithProviders(tmdbId)
        val now = System.currentTimeMillis()

        val (stream, rent, buy) = extractProviders(detail, settings.region)

        val initialMatchingServiceKeys = (stream + rent + buy).map { it.providerId.toString() }.toSet()

        val initialRentIds = rent.map { it.providerId }.toSet()

        val existing = dao.getByIdOnce(tmdbId)
        val entity = WatchedMovieEntity(
            tmdbId = detail.id,
            title = detail.title,
            releaseYear = detail.releaseDate?.take(4).orEmpty().ifBlank { "—" },
            overview = detail.overview,
            posterPath = detail.posterPath,
            imdbId = detail.imdbId,
            streamProviders = stream,
            rentProviders = rent,
            buyProviders = buy,
            notifiedServiceKeys = existing?.notifiedServiceKeys ?: initialMatchingServiceKeys,
            notifiedRentProviderIds = existing?.notifiedRentProviderIds ?: initialRentIds,
            lastCheckedEpochMs = now,
            addedAtEpochMs = existing?.addedAtEpochMs ?: now
        )
        dao.upsert(entity)
        return entity
    }

    suspend fun removeMovie(tmdbId: Int) {
        dao.deleteById(tmdbId)
    }

    suspend fun restoreMovie(movie: WatchedMovieEntity) {
        dao.upsert(movie)
    }

    suspend fun importMovies(movies: List<WatchedMovieEntity>) {
        movies.forEach { dao.upsert(it) }
    }

    suspend fun refreshSingleMovie(
        movie: WatchedMovieEntity,
        region: String,
        selectedServiceKeys: Set<String>
    ): RefreshMovieResult {
        val detail = api.getMovieWithProviders(movie.tmdbId)
        val now = System.currentTimeMillis()
        val (stream, rent, buy) = extractProviders(detail, region)

        val currentMatchingServices = (stream + rent + buy).distinctBy { it.providerId }

        val newlyAvailableServices = currentMatchingServices
            .filter { it.providerId.toString() !in movie.notifiedServiceKeys }
            .map { it.providerName }

        val currentRentIds = rent.map { it.providerId }.toSet()
        val newlyAvailableRentProviders = rent
            .filter { it.providerId !in movie.notifiedRentProviderIds }

        val updated = movie.copy(
            title = detail.title,
            releaseYear = detail.releaseDate?.take(4).orEmpty().ifBlank { movie.releaseYear },
            overview = detail.overview.ifBlank { movie.overview },
            posterPath = detail.posterPath ?: movie.posterPath,
            imdbId = detail.imdbId ?: movie.imdbId,
            streamProviders = stream,
            rentProviders = rent,
            buyProviders = buy,
            notifiedServiceKeys = currentMatchingServices.map { it.providerId.toString() }.toSet(),
            notifiedRentProviderIds = currentRentIds,
            lastCheckedEpochMs = now
        )
        dao.update(updated)

        return RefreshMovieResult(
            updatedMovie = updated,
            newlyAvailableServices = newlyAvailableServices,
            newlyAvailableRentProviders = newlyAvailableRentProviders
        )
    }

    suspend fun refreshAllWatchlist(): List<RefreshMovieResult> {
        val settings = prefs.getSettingsOnce()
        val movies = dao.getAllOnce()
        val results = mutableListOf<RefreshMovieResult>()

        for (movie in movies) {
            runCatching {
                refreshSingleMovie(
                    movie = movie,
                    region = settings.region,
                    selectedServiceKeys = settings.selectedServiceKeys
                )
            }.onSuccess { results.add(it) }
        }

        prefs.setLastGlobalCheck(System.currentTimeMillis())
        return results
    }

    private fun extractProviders(
        detail: TmdbMovieDetailResponse,
        region: String
    ): Triple<List<ProviderEntry>, List<ProviderEntry>, List<ProviderEntry>> {
        val regionData = detail.watchProviders?.results?.get(region)
            ?: return Triple(emptyList(), emptyList(), emptyList())

        fun List<TmdbProviderDto>.toUniqueEntries(): List<ProviderEntry> =
            filterNot { it.providerName.contains("Fandango", ignoreCase = true) }
                .sortedBy { it.displayPriority }
                .distinctBy { it.providerId }
                .map { ProviderEntry(it.providerId, it.providerName) }

        val includedStream = (regionData.flatrate + regionData.free + regionData.ads)
            .toUniqueEntries()
        val rent = regionData.rent.toUniqueEntries()
        val buy = regionData.buy.toUniqueEntries()

        return Triple(includedStream, rent, buy)
    }
}
