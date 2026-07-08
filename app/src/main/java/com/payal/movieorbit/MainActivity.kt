package com.payal.movieorbit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.payal.movieorbit.ui.MovieDetailsScreen
import com.payal.movieorbit.ui.MovieScreen
import com.payal.movieorbit.ui.theme.MovieOrbitTheme
import com.payal.movieorbit.viewmodel.MovieViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MovieOrbitTheme {
                val navController = rememberNavController()
                val movieViewModel: MovieViewModel = viewModel()

                NavHost(navController = navController, startDestination = "movieList") {
                    composable("movieList") {
                        MovieScreen(
                            viewModel = movieViewModel,
                            onMovieClick = { movieId ->
                                navController.navigate("movieDetails/$movieId")
                            }
                        )
                    }
                    composable(
                        route = "movieDetails/{movieId}",
                        arguments = listOf(navArgument("movieId") { type = NavType.IntType })
                    ) { backStackEntry ->
                        val movieId = backStackEntry.arguments?.getInt("movieId") ?: 0
                        MovieDetailsScreen(
                            movieId = movieId,
                            viewModel = movieViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
