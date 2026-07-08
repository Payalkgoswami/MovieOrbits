package com.payal.movieorbit.repository

import com.payal.movieorbit.model.Movie
import com.payal.movieorbit.network.RetrofitInstance

class MovieRepository {

    suspend fun getMovies(page: Int): List<Movie> {
        return try {
            val response = RetrofitInstance.api.getPopularMovies(RetrofitInstance.API_KEY, page)
            response.results
        } catch (e: Exception) {
            if (page == 1) getDummyMovies() else emptyList()
        }
    }

    suspend fun searchMovies(query: String, page: Int): List<Movie> {
        val remoteMovies = try {
            val response = RetrofitInstance.api.searchMovies(RetrofitInstance.API_KEY, query, page)
            response.results
        } catch (e: Exception) {
            emptyList()
        }

        val localMovies = if (page == 1) {
            getDummyMovies().filter {
                it.title.contains(query, ignoreCase = true) || it.overview.contains(query, ignoreCase = true)
            }
        } else {
            emptyList()
        }

        // Combine and remove duplicates by ID if any
        return (remoteMovies + localMovies).distinctBy { it.id }
    }

    private fun getDummyMovies(): List<Movie> {
        return listOf(
            Movie(
                1,
                "API Configuration Needed",
                "The TMDB API requires an API key. Please add it to RetrofitInstance.kt to see live data.",
                null,
                "2024",
                0.0
            ),
            Movie(
                2,
                "The Shawshank Redemption",
                "Two imprisoned men bond over a number of years...",
                null,
                "1994",
                9.3
            ),
            Movie(
                3,
                "The Godfather",
                "The aging patriarch of an organized crime dynasty transfers control...",
                null,
                "1972",
                9.2
            )
        )
    }
}
