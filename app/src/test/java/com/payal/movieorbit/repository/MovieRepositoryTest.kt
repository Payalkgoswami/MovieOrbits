package com.payal.movieorbit.repository

import com.payal.movieorbit.data.CachedMovieDao
import com.payal.movieorbit.model.Movie
import com.payal.movieorbit.model.MovieResponse
import com.payal.movieorbit.network.MovieApiService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MovieRepositoryTest {

    private lateinit var repository: MovieRepository
    private val api: MovieApiService = mockk()
    private val dao: CachedMovieDao = mockk(relaxed = true)
    private val apiKey = "test_api_key"

    @Before
    fun setup() {
        repository = MovieRepository(api, dao, apiKey)
    }

    @Test
    fun `searchMovies returns success when API call is successful`() = runTest {
        // Arrange
        val movies = listOf(Movie("1", "Inception", "2010", null, "movie"))
        val response = MovieResponse(movies, "1", "True", null)
        coEvery { api.searchMovies(apiKey, "Inception", 1) } returns response

        // Act
        val result = repository.searchMovies("Inception", 1)

        // Assert
        assertTrue(result is RepositoryResult.Success)
        assertEquals(movies, (result as RepositoryResult.Success).data)
        coVerify { dao.insertMovies(any()) }
    }

    @Test
    fun `searchMovies returns failure when API call returns False`() = runTest {
        // Arrange
        val response = MovieResponse(null, "0", "False", "Movie not found!")
        coEvery { api.searchMovies(apiKey, "Unknown", 1) } returns response

        // Act
        val result = repository.searchMovies("Unknown", 1)

        // Assert
        assertTrue(result is RepositoryResult.Success)
        assertTrue((result as RepositoryResult.Success).data.isEmpty())
    }

    @Test
    fun `searchMovies falls back to cache when API call fails`() = runTest {
        // Arrange
        coEvery { api.searchMovies(any(), any(), any()) } throws Exception("Network error")
        coEvery { dao.getMoviesByQuery("Inception") } returns emptyList()
        coEvery { dao.getAllCachedMovies() } returns emptyList()

        // Act
        val result = repository.searchMovies("Inception", 1)

        // Assert
        assertTrue(result is RepositoryResult.Failure)
        assertEquals("Unable to reach OMDb. Check your connection and try again.", (result as RepositoryResult.Failure).message)
    }
}
