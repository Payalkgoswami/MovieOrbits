package com.payal.movieorbit.viewmodel

import androidx.lifecycle.ViewModel
import com.payal.movieorbit.model.Movie
import com.payal.movieorbit.repository.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MovieViewModel : ViewModel() {
    private val repository = MovieRepository()
    
    private val _movies = MutableStateFlow<List<Movie>>(emptyList())
    val movies: StateFlow<List<Movie>> = _movies

    init {
        loadMovies()
    }

    private fun loadMovies() {
        _movies.value = repository.getMovies()
    }
}
