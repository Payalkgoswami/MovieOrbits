package com.payal.movieorbit.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlin.jvm.JvmOverloads
import com.payal.movieorbit.model.Movie
import com.payal.movieorbit.data.MovieDatabase
import com.payal.movieorbit.network.NetworkManager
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

enum class SortOrder(val displayName: String) {
    DEFAULT("Default"),
    RATING("Rating"),
    YEAR("Year"),
    POPULARITY("Popularity")
}

sealed interface MovieDetailsUiState {
    data object Loading : MovieDetailsUiState
    data class Success(val movie: Movie) : MovieDetailsUiState
    data class Error(val message: String) : MovieDetailsUiState
}

class MovieViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: MovieRepository = MovieRepository(
        cachedMovieDao = MovieDatabase.getInstance(application).cachedMovieDao()
    ),
    private val favoriteRepository: FavoriteMovieRepository = FavoriteMovieRepository(
        MovieDatabase.getInstance(application).favoriteMovieDao()
    ),
    private val networkManager: NetworkManager = NetworkManager(application)
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow<MovieUiState>(MovieUiState.Idle)
    val uiState: StateFlow<MovieUiState> = _uiState.asStateFlow()

    private val _detailsUiState = MutableStateFlow<MovieDetailsUiState>(MovieDetailsUiState.Loading)
    val detailsUiState: StateFlow<MovieDetailsUiState> = _detailsUiState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.DEFAULT)
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    private val _selectedGenre = MutableStateFlow<String?>(null)
    val selectedGenre: StateFlow<String?> = _selectedGenre.asStateFlow()

    val isOnline: StateFlow<Boolean> = networkManager.isConnected.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), true
    )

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
                is RepositoryResult.Success -> {
                    _detailsUiState.value = MovieDetailsUiState.Success(result.data)
                    // Update the movie in the current list with detailed info (like genre)
                    val index = currentMovies.indexOfFirst { it.id == id }
                    if (index != -1) {
                        currentMovies[index] = result.data
                        applySort()
                    }
                }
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

    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order
        applySort()
    }

    fun setGenreFilter(genre: String?) {
        _selectedGenre.value = genre
        queryGeneration++
        load(query = _searchQuery.value, reset = true)
    }

    private fun applySort() {
        var filtered = if (_selectedGenre.value != null) {
            val selected = _selectedGenre.value!!
            currentMovies.filter { movie ->
                // If genre is not yet loaded (empty), we include it because we searched for it.
                // If it IS loaded, we check if it contains the selected genre.
                movie.genre.isNullOrBlank() || movie.genre.contains(selected, ignoreCase = true)
            }
        } else {
            currentMovies.toList()
        }

        val sorted = when (_sortOrder.value) {
            SortOrder.DEFAULT -> filtered
            SortOrder.RATING -> filtered.sortedByDescending { it.rating?.toDoubleOrNull() ?: 0.0 }
            SortOrder.YEAR -> filtered.sortedByDescending { it.releaseDate }
            SortOrder.POPULARITY -> filtered.sortedByDescending { it.popularity?.toLongOrNull() ?: 0L }
        }
        _uiState.value = MovieUiState.Success(sorted)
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
            val genre = _selectedGenre.value
            val effectiveQuery = when {
                query.isBlank() && genre == null -> "Marvel"
                query.isBlank() -> genre!!
                genre == null -> query
                else -> "$query $genre"
            }

            val result = repository.searchMovies(effectiveQuery, currentPage)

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
                            applySort()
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
