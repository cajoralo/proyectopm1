package com.example.apppeliculasproyecto.data.remote

import com.example.apppeliculasproyecto.data.remote.model.MoviesResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface TmdbApiService {

    @GET("movie/popular")
    suspend fun getPopularMovies(
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "es-ES", // puedes cambiar a "es-ES"
        @Query("page") page: Int = 1
    ): MoviesResponse
}
