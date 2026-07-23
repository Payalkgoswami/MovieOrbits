package com.payal.movieorbit.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.payal.movieorbit.model.Movie
import com.payal.movieorbit.data.MovieDatabase
import com.payal.movieorbit.repository.FavoriteMovieRepository
import com.payal.movieorbit.repository.MovieRepository
import com.payal.movieorbit.repository.RepositoryResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface MovieUiState {
    data object Idle : MovieUiState
    data class Success(val movies: List<Movie>) : MovieUiState
    data class Error(val message: String) : MovieUiState
}

sealed interface MovieDetailsUiState {
    data object Loading : MovieDetailsUiState
    data class Success(val movie: Movie) : MovieDetailsUiState
    data class Error(val message: String) : MovieDetailsUiState
}

class MovieViewModel(application: Application) : AndroidViewModel(application) {
    private val database = MovieDatabase.getInstance(application)
    private val repository = MovieRepository(cachedMovieDao = database.cachedMovieDao())
    private val favoriteRepository = FavoriteMovieRepository(database.favoriteMovieDao())

    private val _uiState = MutableStateFlow<MovieUiState>(MovieUiState.Idle)
    val uiState: StateFlow<MovieUiState> = _uiState.asStateFlow()

    private val _detailsUiState = MutableStateFlow<MovieDetailsUiState>(MovieDetailsUiState.Loading)
    val detailsUiState: StateFlow<MovieDetailsUiState> = _detailsUiState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val favoriteMovies: StateFlow<List<Movie>> = favoriteRepository.favorites.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList()
    )
    val favoriteIds: StateFlow<Set<String>> = favoriteRepository.favoriteIds.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet()
    )

    private var currentPage = 1
    private var isEndReached = false
    private var isFetching = false
    private val currentMovies = mutableListOf<Movie>()
    private var searchJob: Job? = null
    private var loadJob: Job? = null
    private var detailsJob: Job? = null
    private var queryGeneration = 0

    init {
        loadMovies()
    }

    fun loadMovies(reset: Boolean = false) = load(query = "", reset = reset)

    fun loadNextPage() = load(query = _searchQuery.value, reset = false)

    fun retry() {
        loadJob?.cancel()
        queryGeneration++
        isFetching = false
        load(query = _searchQuery.value, reset = true)
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        queryGeneration++
        searchJob?.cancel()
        loadJob?.cancel()
        isFetching = false
        _isLoading.value = false
        currentPage = 1
        isEndReached = false
        currentMovies.clear()
        _uiState.value = MovieUiState.Idle

        if (query.isBlank()) {
            loadMovies(reset = true)
        } else {
            val generation = queryGeneration
            searchJob = viewModelScope.launch {
                delay(500)
                if (generation == queryGeneration && _searchQuery.value == query) {
                    load(query, reset = true)
                }
            }
        }
    }

    fun loadMovieDetails(id: String) {
        detailsJob?.cancel()
        _detailsUiState.value = MovieDetailsUiState.Loading
        detailsJob = viewModelScope.launch {
            when (val result = repository.getMovieDetails(id)) {
                is RepositoryResult.Success -> _detailsUiState.value = MovieDetailsUiState.Success(result.data)
                is RepositoryResult.Failure -> {
                    val savedMovie = favoriteRepository.getFavorite(id)
                    _detailsUiState.value = if (savedMovie != null) {
                        MovieDetailsUiState.Success(savedMovie)
                    } else {
                        MovieDetailsUiState.Error(result.message)
                    }
                }
            }
        }
    }

    fun toggleFavorite(movie: Movie) {
        viewModelScope.launch { favoriteRepository.toggle(movie) }
    }

    private fun load(query: String, reset: Boolean) {
        if (isFetching || (isEndReached && !reset)) return
        if (reset) {
            currentPage = 1
            isEndReached = false
            currentMovies.clear()
        }

        val generation = queryGeneration
        isFetching = true
        _isLoading.value = true
        loadJob = viewModelScope.launch {
            val result = if (query.isBlank()) {
                repository.getMovies(currentPage)
            } else {
                repository.searchMovies(query, currentPage)
            }

            if (generation != queryGeneration) return@launch
            when (result) {
                is RepositoryResult.Success -> {
                    if (result.data.isEmpty()) {
                        isEndReached = true
                        if (currentPage == 1) _uiState.value = MovieUiState.Error("No movies found.")
                    } else {
                        val newMovies = result.data.filter { newMovie ->
                            currentMovies.none { it.id == newMovie.id }
                        }
                        
                        if (newMovies.isEmpty() && currentPage > 1) {
                            isEndReached = true
                        } else {
                            currentMovies.addAll(newMovies)
                            _uiState.value = MovieUiState.Success(currentMovies.toList())
                            currentPage++
                        }
                    }
                }
                is RepositoryResult.Failure -> {
                    isEndReached = true
                    if (currentPage == 1) _uiState.value = MovieUiState.Error(result.message)
                }
            }
            isFetching = false
            _isLoading.value = false
        }
    }
}
