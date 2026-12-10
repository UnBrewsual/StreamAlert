package com.streamalert.app.data.remote

import com.streamalert.app.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

object TmdbKeyStore {
    @Volatile var apiKey: String = ""
}

interface TmdbApi {

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("include_adult") includeAdult: Boolean = false,
        @Query("language") language: String = "en-US",
        @Query("page") page: Int = 1
    ): TmdbSearchResponse

    @GET("movie/{movie_id}")
    suspend fun getMovieWithProviders(
        @Path("movie_id") movieId: Int,
        @Query("append_to_response") appendToResponse: String = "watch/providers",
        @Query("language") language: String = "en-US"
    ): TmdbMovieDetailResponse

    companion object {
        private const val BASE_URL = "https://api.themoviedb.org/3/"

        fun create(): TmdbApi {
            val client = OkHttpClient.Builder()
                .addInterceptor { chain ->
                    val original = chain.request()
                    val url = original.url.newBuilder()
                        .addQueryParameter("api_key", TmdbKeyStore.apiKey.ifBlank { BuildConfig.TMDB_API_KEY })
                        .build()
                    chain.proceed(original.newBuilder().url(url).build())
                }
                .build()

            val json = Json { ignoreUnknownKeys = true }

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(TmdbApi::class.java)
        }
    }
}
