package com.example.apppeliculasproyecto

import android.app.Application
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.apppeliculasproyecto.data.local.AppDatabase
import com.example.apppeliculasproyecto.data.local.FavoriteMovieEntity
import com.example.apppeliculasproyecto.data.remote.RetrofitInstance
import com.example.apppeliculasproyecto.data.remote.model.MovieDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

data class MoviesUiState(
    val isLoading: Boolean = false,
    val movies: List<MovieDto> = emptyList(),
    val error: String? = null,
    val favoriteIds: Set<Int> = emptySet()
)

class MoviesViewModel(application: Application) : AndroidViewModel(application) {

    private val db: AppDatabase by lazy {
        Room.databaseBuilder(
            application,
            AppDatabase::class.java,
            "movies-db"
        ).build()
    }

    private val favoriteDao = db.favoriteMovieDao()

    private val _uiState = mutableStateOf(MoviesUiState(isLoading = true))
    val uiState: State<MoviesUiState> = _uiState

    init {
        loadPopularMovies()
        loadFavorites()
    }

    private fun loadPopularMovies() {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)

                val response = RetrofitInstance.api.getPopularMovies(
                    apiKey = TmdbConfig.API_KEY
                )

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    movies = response.results,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    movies = emptyList(),
                    error = e.message ?: "Unknown error"
                )
            }
        }
    }

    private fun loadFavorites() {
        viewModelScope.launch(Dispatchers.IO) {
            val favorites = favoriteDao.getAll()
            val ids = favorites.map { it.id }.toSet()
            _uiState.value = _uiState.value.copy(favoriteIds = ids)
        }
    }

    fun toggleFavorite(movie: MovieDto) {
        viewModelScope.launch(Dispatchers.IO) {
            val currentState = _uiState.value
            val currentIds = currentState.favoriteIds
            val isFavorite = currentIds.contains(movie.id)

            if (isFavorite) {
                favoriteDao.deleteById(movie.id)
                val newIds = currentIds - movie.id
                _uiState.value = currentState.copy(favoriteIds = newIds)
            } else {
                favoriteDao.insert(
                    FavoriteMovieEntity(
                        id = movie.id,
                        title = movie.title,
                        overview = movie.overview,
                        posterPath = movie.poster_path,
                        voteAverage = movie.vote_average,
                        releaseDate = movie.release_date
                    )
                )
                val newIds = currentIds + movie.id
                _uiState.value = currentState.copy(favoriteIds = newIds)
            }
        }
    }
}
