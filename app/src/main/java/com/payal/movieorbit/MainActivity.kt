package com.payal.movieorbit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.payal.movieorbit.ui.MovieScreen
import com.payal.movieorbit.ui.theme.MovieOrbitTheme
import com.payal.movieorbit.viewmodel.MovieViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MovieOrbitTheme {
                val movieViewModel: MovieViewModel = viewModel()
                MovieScreen(viewModel = movieViewModel)
            }
        }
    }
}
