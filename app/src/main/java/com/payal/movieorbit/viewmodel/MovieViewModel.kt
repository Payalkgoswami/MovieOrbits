package com.payal.movieorbit.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.payal.movieorbit.model.Movie
import com.payal.movieorbit.repository.MovieRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private var searchJob: Job? = null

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

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(500) // Debounce search
            if (query.isBlank()) {
                loadMovies()
            } else {
                searchMovies(query)
            }
        }
    }

    private suspend fun searchMovies(query: String) {
        _uiState.value = MovieUiState.Loading
        try {
            val movies = repository.searchMovies(query)
            if (movies.isEmpty()) {
                _uiState.value = MovieUiState.Error("No movies found for '$query'")
            } else {
                _uiState.value = MovieUiState.Success(movies)
            }
        } catch (e: Exception) {
            _uiState.value = MovieUiState.Error("Search failed: ${e.message}")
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
