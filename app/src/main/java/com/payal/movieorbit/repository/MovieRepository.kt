package com.payal.movieorbit.repository

import com.payal.movieorbit.model.Movie

class MovieRepository {
    fun getMovies(): List<Movie> {
        return listOf(
            Movie(1, "The Shawshank Redemption", "Two imprisoned men bond over a number of years...", "", "1994", 9.3),
            Movie(2, "The Godfather", "The aging patriarch of an organized crime dynasty transfers control...", "", "1972", 9.2),
            Movie(3, "The Dark Knight", "When the menace known as the Joker wreaks havoc and chaos on the people of Gotham...", "", "2008", 9.0),
            Movie(4, "Inception", "A thief who steals corporate secrets through the use of dream-sharing technology...", "", "2010", 8.8),
            Movie(5, "Pulp Fiction", "The lives of two mob hitmen, a boxer, a gangster and his wife...", "", "1994", 8.9)
        )
    }
}
