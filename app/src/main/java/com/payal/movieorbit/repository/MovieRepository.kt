package com.payal.movieorbit.repository

import com.payal.movieorbit.model.Movie
import com.payal.movieorbit.network.RetrofitInstance

class MovieRepository {

    suspend fun getMovies(): List<Movie> {
        return try {
            val response = RetrofitInstance.api.getPopularMovies()
            response.results
        } catch (e: Exception) {
            // Fallback to dummy data if call fails (e.g. no API key provided)
            getDummyMovies()
        }
    }

    private fun getDummyMovies(): List<Movie> {
        return listOf(
            Movie(
                1,
                "API Configuration Needed",
                "The TMDB API requires an API key. Please add it to your network requests to see live data.",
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
