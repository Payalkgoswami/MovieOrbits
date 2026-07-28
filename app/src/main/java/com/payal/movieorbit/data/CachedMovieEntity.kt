package com.payal.movieorbit.data

import androidx.room.Entity
import com.payal.movieorbit.model.Movie

@Entity(tableName = "cached_movies", primaryKeys = ["query", "id"])
data class CachedMovieEntity(
    val query: String,
    val page: Int,
    val position: Int,
    val id: String,
    val title: String,
    val releaseDate: String?,
    val posterPath: String?,
    val type: String?,
    val overview: String?,
    val rating: String?,
    val popularity: String?,
    val genre: String?
)

fun Movie.toCachedEntity(query: String, page: Int, position: Int) = CachedMovieEntity(
    query = query,
    page = page,
    position = position,
    id = id,
    title = title,
    releaseDate = releaseDate,
    posterPath = posterPath,
    type = type,
    overview = overview,
    rating = rating,
    popularity = popularity,
    genre = genre
)

fun CachedMovieEntity.toMovie() = Movie(
    id = id,
    title = title,
    releaseDate = releaseDate,
    posterPath = posterPath,
    type = type,
    overview = overview,
    rating = rating,
    popularity = popularity,
    genre = genre
)
