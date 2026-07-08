package com.payal.movieorbit.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.payal.movieorbit.model.Movie
import com.payal.movieorbit.repository.MovieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class MovieUiState {
    object Loading : MovieUiState()
    data class Success(val movies: List<Movie>) : MovieUiState()
    data class Error(val message: String) : MovieUiState()
}

class MovieViewModel : ViewModel() {
    private val repository = MovieRepository()
    
    private val _uiState = MutableStateFlow<MovieUiState>(MovieUiState.Loading)
    val uiState: StateFlow<MovieUiState> = _uiState

    init {
        loadMovies()
    }

    fun loadMovies() {
        _uiState.value = MovieUiState.Loading
        viewModelScope.launch {
            try {
                val movies = repository.getMovies()
                if (movies.isEmpty()) {
                    _uiState.value = MovieUiState.Error("No movies found. Please check your API key and Internet.")
                } else {
                    _uiState.value = MovieUiState.Success(movies)
                }
            } catch (e: Exception) {
                _uiState.value = MovieUiState.Error("Failed to load movies: ${e.message}")
            }
        }
    }

    fun getMovieById(id: Int): Movie? {
        val currentState = _uiState.value
        return if (currentState is MovieUiState.Success) {
            currentState.movies.find { it.id == id }
        } else {
            null
        }
    }
}
