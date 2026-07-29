package com.payal.movieorbit.repository

import app.cash.turbine.test
import com.payal.movieorbit.data.FavoriteMovieDao
import com.payal.movieorbit.data.FavoriteMovieEntity
import com.payal.movieorbit.model.Movie
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class FavoriteMovieRepositoryTest {

    private lateinit var repository: FavoriteMovieRepository
    private val dao: FavoriteMovieDao = mockk()

    @Before
    fun setup() {
        // We need to provide initial flow values because the repository initializes Flows in its constructor
        every { dao.observeAll() } returns flowOf(emptyList())
        every { dao.observeIds() } returns flowOf(emptyList())
        repository = FavoriteMovieRepository(dao)
    }

    @Test
    fun `favorites flow emits converted movies`() = runTest {
        // Arrange
        val entities = listOf(FavoriteMovieEntity("1", "Inception", "2010", null, "movie", "Overview", "8.8", "1000", "Action"))
        every { dao.observeAll() } returns flowOf(entities)
        repository = FavoriteMovieRepository(dao) // Re-instantiate to pick up new mock
        
        // Act & Assert
        repository.favorites.test {
            val result = awaitItem()
            assertEquals(1, result.size)
            assertEquals("Inception", result[0].title)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `toggle inserts movie if not exists`() = runTest {
        // Arrange
        val movie = Movie("1", "Inception", "2010", null, "movie")
        coEvery { dao.getById("1") } returns null
        coEvery { dao.insert(any()) } returns Unit

        // Act
        repository.toggle(movie)

        // Assert
        coVerify { dao.insert(any()) }
    }

    @Test
    fun `toggle deletes movie if exists`() = runTest {
        // Arrange
        val movie = Movie("1", "Inception", "2010", null, "movie")
        val entity = FavoriteMovieEntity("1", "Inception", "2010", null, "movie", "Overview", "8.8", "1000", "Action")
        coEvery { dao.getById("1") } returns entity
        coEvery { dao.delete(entity) } returns Unit

        // Act
        repository.toggle(movie)

        // Assert
        coVerify { dao.delete(entity) }
    }
}
