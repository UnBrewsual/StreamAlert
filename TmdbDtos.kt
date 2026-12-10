package com.streamalert.app.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TmdbSearchResponse(
    val results: List<TmdbMovieSearchResult> = emptyList()
)

@Serializable
data class TmdbMovieSearchResult(
    val id: Int,
    val title: String,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    val overview: String = ""
)

@Serializable
data class TmdbMovieDetailResponse(
    val id: Int,
    val title: String,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    val overview: String = "",
    @SerialName("imdb_id") val imdbId: String? = null,
    @SerialName("watch/providers") val watchProviders: TmdbWatchProvidersContainer? = null
)

@Serializable
data class TmdbWatchProvidersContainer(
    val results: Map<String, TmdbRegionProviders> = emptyMap()
)

@Serializable
data class TmdbRegionProviders(
    val link: String? = null,
    val flatrate: List<TmdbProviderDto> = emptyList(),
    val free: List<TmdbProviderDto> = emptyList(),
    val ads: List<TmdbProviderDto> = emptyList(),
    val rent: List<TmdbProviderDto> = emptyList(),
    val buy: List<TmdbProviderDto> = emptyList()
)

@Serializable
data class TmdbProviderDto(
    @SerialName("provider_id") val providerId: Int,
    @SerialName("provider_name") val providerName: String,
    @SerialName("display_priority") val displayPriority: Int = 999
)
