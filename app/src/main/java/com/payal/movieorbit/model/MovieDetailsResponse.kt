package com.payal.movieorbit.model

import com.google.gson.annotations.SerializedName

data class MovieDetailsResponse(
    @SerializedName("Response") val response: String = "False",
    @SerializedName("Error") val error: String? = null,
    @SerializedName("imdbID") val id: String = "",
    @SerializedName("Title") val title: String = "",
    @SerializedName("Year") val releaseDate: String? = null,
    @SerializedName("Poster") val posterPath: String? = null,
    @SerializedName("Type") val type: String? = null,
    @SerializedName("Plot") val overview: String? = null,
    @SerializedName("imdbRating") val rating: String? = null,
    @SerializedName("imdbVotes") val votes: String? = null,
    @SerializedName("Genre") val genre: String? = null
) {
    fun toMovie() = Movie(
        id = id,
        title = title,
        releaseDate = releaseDate,
        posterPath = posterPath,
        type = type,
        overview = overview ?: "No description available.",
        rating = rating?.takeUnless { it == "N/A" } ?: "N/A",
        popularity = votes?.replace(",", "") ?: "0",
        genre = genre ?: ""
    )
}
