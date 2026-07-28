package com.payal.movieorbit.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.payal.movieorbit.model.Movie

@Entity(tableName = "favorite_movies")
data class FavoriteMovieEntity(
    @PrimaryKey val id: String,
    val title: String,
    val releaseDate: String?,
    val posterPath: String?,
    val type: String?,
    val overview: String?,
    val rating: String?,
    val popularity: String?,
    val genre: String?
)

fun Movie.toFavoriteEntity() = FavoriteMovieEntity(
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

fun FavoriteMovieEntity.toMovie() = Movie(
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
