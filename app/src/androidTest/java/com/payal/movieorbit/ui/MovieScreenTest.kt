package com.payal.movieorbit.ui

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.payal.movieorbit.model.Movie
import com.payal.movieorbit.network.NetworkManager
import com.payal.movieorbit.repository.FavoriteMovieRepository
import com.payal.movieorbit.repository.MovieRepository
import com.payal.movieorbit.repository.RepositoryResult
import com.payal.movieorbit.viewmodel.MovieViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class MovieScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val repository: MovieRepository = mockk()
    private val favoriteRepository: FavoriteMovieRepository = mockk()
    private val networkManager: NetworkManager = mockk()
    private lateinit var viewModel: MovieViewModel

    @Before
    fun setup() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        
        every { favoriteRepository.favorites } returns flowOf(emptyList())
        every { favoriteRepository.favoriteIds } returns flowOf(emptySet())
        every { networkManager.isConnected } returns flowOf(true)
        
        coEvery { repository.searchMovies(any(), any()) } returns RepositoryResult.Success(
            listOf(Movie("1", "Inception", "2010", null, "movie"))
        )

        viewModel = MovieViewModel(app, repository, favoriteRepository, networkManager)
    }

    @Test
    fun movieTitleIsDisplayed() {
        composeTestRule.setContent {
            com.payal.movieorbit.ui.theme.MovieOrbitTheme {
                MovieScreen(
                    viewModel = viewModel,
                    onMovieClick = {},
                    onFavoritesClick = {}
                )
            }
        }

        // The mock returns "Inception" movie
        composeTestRule.onNodeWithText("Inception").assertIsDisplayed()
    }

    @Test
    fun searchBarIsDisplayed() {
        composeTestRule.setContent {
            com.payal.movieorbit.ui.theme.MovieOrbitTheme {
                MovieScreen(
                    viewModel = viewModel,
                    onMovieClick = {},
                    onFavoritesClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Search for movies...").assertIsDisplayed()
    }
}
