package com.payal.movieorbit.repository

import com.payal.movieorbit.data.FavoriteMovieDao
import com.payal.movieorbit.data.toFavoriteEntity
import com.payal.movieorbit.data.toMovie
import com.payal.movieorbit.model.Movie
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoriteMovieRepository(private val dao: FavoriteMovieDao) {
    val favorites: Flow<List<Movie>> = dao.observeAll().map { movies -> movies.map { it.toMovie() } }
    val favoriteIds: Flow<Set<String>> = dao.observeIds().map { it.toSet() }

    suspend fun getFavorite(id: String): Movie? = dao.getById(id)?.toMovie()

    suspend fun toggle(movie: Movie) {
        val existing = dao.getById(movie.id)
        if (existing == null) dao.insert(movie.toFavoriteEntity()) else dao.delete(existing)
    }
}
