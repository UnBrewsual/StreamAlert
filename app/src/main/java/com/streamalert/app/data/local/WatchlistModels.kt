package com.streamalert.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class ProviderEntry(
    val providerId: Int,
    val providerName: String
)

@Entity(tableName = "watchlist_movies")
data class WatchedMovieEntity(
    @PrimaryKey val tmdbId: Int,
    val title: String,
    val releaseYear: String,
    val releaseDate: String = "",
    val overview: String,
    val posterPath: String?,
    val imdbId: String?,
    val streamProviders: List<ProviderEntry> = emptyList(),
    val rentProviders: List<ProviderEntry> = emptyList(),
    val buyProviders: List<ProviderEntry> = emptyList(),
    val notifiedServiceKeys: Set<String> = emptySet(),
    val notifiedRentProviderIds: Set<Int> = emptySet(),
    val lastCheckedEpochMs: Long,
    val addedAtEpochMs: Long
)

class WatchlistConverters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromProviderList(list: List<ProviderEntry>): String = json.encodeToString(list)

    @TypeConverter
    fun toProviderList(raw: String): List<ProviderEntry> =
        if (raw.isBlank()) emptyList() else json.decodeFromString(raw)

    @TypeConverter
    fun fromStringSet(set: Set<String>): String = json.encodeToString(set)

    @TypeConverter
    fun toStringSet(raw: String): Set<String> =
        if (raw.isBlank()) emptySet() else json.decodeFromString(raw)

    @TypeConverter
    fun fromIntSet(set: Set<Int>): String = json.encodeToString(set)

    @TypeConverter
    fun toIntSet(raw: String): Set<Int> =
        if (raw.isBlank()) emptySet() else json.decodeFromString(raw)
}
