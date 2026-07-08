package com.payal.movieorbit.repository

import com.payal.movieorbit.model.Movie
import com.payal.movieorbit.network.RetrofitInstance

class MovieRepository {

    suspend fun getMovies(): List<Movie> {
        return try {
            val response = RetrofitInstance.api.getPopularMovies(RetrofitInstance.API_KEY)
            response.results
        } catch (e: Exception) {
            getDummyMovies()
        }
    }

    suspend fun searchMovies(query: String): List<Movie> {
        return try {
            val response = RetrofitInstance.api.searchMovies(RetrofitInstance.API_KEY, query)
            response.results
        } catch (e: Exception) {
            emptyList()
        }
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
