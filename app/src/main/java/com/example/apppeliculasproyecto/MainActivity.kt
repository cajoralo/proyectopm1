package com.example.apppeliculasproyecto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.apppeliculasproyecto.ui.theme.AppPeliculasProyectoTheme

class MainActivity : ComponentActivity() {

    private val moviesViewModel: MoviesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppPeliculasProyectoTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "movies"
                ) {
                    composable("movies") {
                        MoviesScreen(
                            viewModel = moviesViewModel,
                            onMovieClick = { movie ->
                                navController.navigate("movieDetail/${movie.id}")
                            }
                        )
                    }

                    composable(
                        route = "movieDetail/{movieId}",
                        arguments = listOf(
                            navArgument("movieId") { type = NavType.IntType }
                        )
                    ) { backStackEntry ->
                        val movieId = backStackEntry.arguments?.getInt("movieId")
                        val state = moviesViewModel.uiState.value
                        val movie = state.movies.firstOrNull { it.id == movieId }
                        val isFavorite = state.favoriteIds.contains(movieId)

                        MovieDetailScreen(
                            movie = movie,
                            isFavorite = isFavorite,
                            onToggleFavorite = { m -> moviesViewModel.toggleFavorite(m) },
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}



