package com.payal.movieorbit.viewmodel

import android.app.Application
import app.cash.turbine.test
import com.payal.movieorbit.MainDispatcherRule
import com.payal.movieorbit.model.Movie
import com.payal.movieorbit.network.NetworkManager
import com.payal.movieorbit.repository.FavoriteMovieRepository
import com.payal.movieorbit.repository.MovieRepository
import com.payal.movieorbit.repository.RepositoryResult
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class MovieViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var viewModel: MovieViewModel
    private val application: Application = mockk(relaxed = true)
    private val repository: MovieRepository = mockk()
    private val favoriteRepository: FavoriteMovieRepository = mockk()
    private val networkManager: NetworkManager = mockk()

    @Before
    fun setup() {
        every { favoriteRepository.favorites } returns flowOf(emptyList())
        every { favoriteRepository.favoriteIds } returns flowOf(emptySet())
        every { networkManager.isConnected } returns flowOf(true)
        
        // Mock default behavior for loadMovies in init
        coEvery { repository.searchMovies(any(), any()) } returns RepositoryResult.Success(emptyList())
        
        viewModel = MovieViewModel(application, repository, favoriteRepository, networkManager)
    }

    @Test
    fun `loadMovies updates uiState to Success when repository returns data`() = runTest {
        // Arrange
        val movies = listOf(Movie("1", "Inception", "2010", null, "movie"))
        coEvery { repository.searchMovies("Marvel", 1) } returns RepositoryResult.Success(movies)

        // Act
        viewModel.loadMovies(reset = true)

        // Assert
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state is MovieUiState.Success)
            assertEquals(movies, (state as MovieUiState.Success).movies)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `onSearchQueryChange triggers new load`() = runTest {
        // Arrange
        val movies = listOf(Movie("2", "Batman", "2022", null, "movie"))
        coEvery { repository.searchMovies("Batman", 1) } returns RepositoryResult.Success(movies)

        // Act
        viewModel.onSearchQueryChange("Batman")
        
        // Need to wait for the delay(500) in onSearchQueryChange
        testScheduler.advanceTimeBy(600)

        // Assert
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state is MovieUiState.Success)
            assertEquals(movies, (state as MovieUiState.Success).movies)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
