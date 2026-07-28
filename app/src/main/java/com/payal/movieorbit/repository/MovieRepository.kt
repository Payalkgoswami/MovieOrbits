package com.payal.movieorbit.repository

import com.payal.movieorbit.model.Movie
import com.payal.movieorbit.BuildConfig
import com.payal.movieorbit.data.CachedMovieDao
import com.payal.movieorbit.data.toCachedEntity
import com.payal.movieorbit.data.toMovie
import com.payal.movieorbit.network.MovieApiService
import com.payal.movieorbit.network.RetrofitInstance

sealed interface RepositoryResult<out T> {
    data class Success<T>(val data: T) : RepositoryResult<T>
    data class Failure(val message: String) : RepositoryResult<Nothing>
}

class MovieRepository(
    private val api: MovieApiService = RetrofitInstance.api,
    private val cachedMovieDao: CachedMovieDao,
    private val apiKey: String = BuildConfig.OMDB_API_KEY
) {

    suspend fun getMovies(page: Int): RepositoryResult<List<Movie>> {
        return searchMovies("Marvel", page)
    }

    suspend fun searchMovies(query: String, page: Int): RepositoryResult<List<Movie>> {
        if (apiKey.isBlank()) return RepositoryResult.Failure("OMDb API key is not configured.")
        return try {
            val response = api.searchMovies(apiKey, query, page)
            if (response.response == "True") {
                val movies = response.search.orEmpty()
                
                // Cache the movies for the current page
                val entities = movies.mapIndexed { index, movie ->
                    movie.toCachedEntity(query, page, index)
                }
                if (page == 1) {
                    cachedMovieDao.clearMoviesByQuery(query)
                }
                cachedMovieDao.insertMovies(entities)
                
                RepositoryResult.Success(movies)
            } else if (response.error == "Movie not found!") {
                RepositoryResult.Success(emptyList())
            } else {
                RepositoryResult.Failure(response.error ?: "No movies found.")
            }
        } catch (e: Exception) {
            // Fallback to cache
            val cachedForQuery = cachedMovieDao.getMoviesByQuery(query).map { it.toMovie() }
            if (cachedForQuery.isNotEmpty()) {
                RepositoryResult.Success(cachedForQuery)
            } else {
                // If specific query is not found, return all available cached movies
                val allCached = cachedMovieDao.getAllCachedMovies()
                    .distinctBy { it.id }
                    .map { it.toMovie() }
                
                if (allCached.isNotEmpty()) {
                    RepositoryResult.Success(allCached)
                } else {
                    RepositoryResult.Failure("Unable to reach OMDb. Check your connection and try again.")
                }
            }
        }
    }

    suspend fun getMovieDetails(id: String): RepositoryResult<Movie> {
        if (apiKey.isBlank()) return RepositoryResult.Failure("OMDb API key is not configured.")
        return try {
            val response = api.getMovieDetails(apiKey, id)
            if (response.response == "True") {
                val movie = response.toMovie()
                // Update cache with full details
                cachedMovieDao.updateMovieDetails(
                    id = movie.id,
                    genre = movie.genre,
                    rating = movie.rating,
                    popularity = movie.popularity,
                    overview = movie.overview
                )
                RepositoryResult.Success(movie)
            } else {
                RepositoryResult.Failure(response.error ?: "Movie details are unavailable.")
            }
        } catch (e: Exception) {
            // Fallback to cache for details
            val cached = cachedMovieDao.getMovieById(id)
            if (cached != null) {
                RepositoryResult.Success(cached.toMovie())
            } else {
                RepositoryResult.Failure("Unable to load movie details. Check your connection and try again.")
            }
        }
    }
}
