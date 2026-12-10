package com.streamalert.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchlistDao {
    @Query("SELECT * FROM watchlist_movies ORDER BY addedAtEpochMs DESC")
    fun observeAll(): Flow<List<WatchedMovieEntity>>

    @Query("SELECT * FROM watchlist_movies")
    suspend fun getAllOnce(): List<WatchedMovieEntity>

    @Query("SELECT * FROM watchlist_movies WHERE tmdbId = :tmdbId")
    fun observeById(tmdbId: Int): Flow<WatchedMovieEntity?>

    @Query("SELECT * FROM watchlist_movies WHERE tmdbId = :tmdbId")
    suspend fun getByIdOnce(tmdbId: Int): WatchedMovieEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(movie: WatchedMovieEntity)

    @Update
    suspend fun update(movie: WatchedMovieEntity)

    @Query("DELETE FROM watchlist_movies WHERE tmdbId = :tmdbId")
    suspend fun deleteById(tmdbId: Int)
}
