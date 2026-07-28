package com.payal.movieorbit.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CachedMovieDao {
    @Query("SELECT * FROM cached_movies WHERE `query` = :query ORDER BY page ASC, position ASC")
    suspend fun getMoviesByQuery(query: String): List<CachedMovieEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovies(movies: List<CachedMovieEntity>)

    @Query("DELETE FROM cached_movies WHERE `query` = :query")
    suspend fun clearMoviesByQuery(query: String)

    @Query("SELECT * FROM cached_movies WHERE id = :id LIMIT 1")
    suspend fun getMovieById(id: String): CachedMovieEntity?

    @Query("SELECT * FROM cached_movies ORDER BY page ASC, position ASC")
    suspend fun getAllCachedMovies(): List<CachedMovieEntity>

    @Query("UPDATE cached_movies SET genre = :genre, rating = :rating, popularity = :popularity, overview = :overview WHERE id = :id")
    suspend fun updateMovieDetails(id: String, genre: String?, rating: String?, popularity: String?, overview: String?)
}
