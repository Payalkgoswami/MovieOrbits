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
    object Idle : MovieUiState()
    data class Success(val movies: List<Movie>) : MovieUiState()
    data class Error(val message: String) : MovieUiState()
}

class MovieViewModel : ViewModel() {
    private val repository = MovieRepository()
    
    private val _uiState = MutableStateFlow<MovieUiState>(MovieUiState.Idle)
    val uiState: StateFlow<MovieUiState> = _uiState

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private var currentPage = 1
    private var isEndReached = false
    private var isFetching = false
    private var currentMovies = mutableListOf<Movie>()
    
    private var searchJob: Job? = null

    init {
        loadMovies()
    }

    fun loadMovies(reset: Boolean = false) {
        if (isFetching || (isEndReached && !reset)) return
        
        if (reset) {
            currentPage = 1
            isEndReached = false
            currentMovies.clear()
        }

        isFetching = true
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val newMovies = repository.getMovies(currentPage)
                if (newMovies.isEmpty()) {
                    isEndReached = true
                    if (currentPage == 1) {
                        _uiState.value = MovieUiState.Error("No movies found.")
                    }
                } else {
                    currentMovies.addAll(newMovies)
                    _uiState.value = MovieUiState.Success(currentMovies.toList())
                    currentPage++
                }
            } catch (e: Exception) {
                if (currentPage == 1) {
                    _uiState.value = MovieUiState.Error("Failed to load movies: ${e.message}")
                }
            } finally {
                isFetching = false
                _isLoading.value = false
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        
        searchJob = viewModelScope.launch {
            delay(300)
            // Reset pagination for new search
            currentPage = 1
            isEndReached = false
            currentMovies.clear()
            
            if (query.isBlank()) {
                loadMovies(reset = true)
            } else {
                fetchRemoteSearch(query, reset = true)
            }
        }
    }

    fun loadNextPage() {
        val query = _searchQuery.value
        if (query.isBlank()) {
            loadMovies()
        } else {
            viewModelScope.launch {
                fetchRemoteSearch(query, reset = false)
            }
        }
    }

    private suspend fun fetchRemoteSearch(query: String, reset: Boolean) {
        if (isFetching || (isEndReached && !reset)) return
        
        isFetching = true
        _isLoading.value = true
        try {
            val newMovies = repository.searchMovies(query, currentPage)
            if (newMovies.isEmpty()) {
                isEndReached = true
                if (currentPage == 1) {
                    _uiState.value = MovieUiState.Error("No movies found for '$query'")
                }
            } else {
                currentMovies.addAll(newMovies)
                _uiState.value = MovieUiState.Success(currentMovies.toList())
                currentPage++
            }
        } catch (e: Exception) {
            if (currentPage == 1) {
                _uiState.value = MovieUiState.Error("Search failed: ${e.message}")
            }
        } finally {
            isFetching = false
            _isLoading.value = false
        }
    }

    fun getMovieById(id: Int): Movie? {
        return currentMovies.find { it.id == id }
    }
}
