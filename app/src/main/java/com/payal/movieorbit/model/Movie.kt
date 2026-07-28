package com.payal.movieorbit.model

import com.google.gson.annotations.SerializedName

data class Movie(
    @SerializedName("imdbID")
    val id: String,
    @SerializedName("Title")
    val title: String,
    @SerializedName("Year")
    val releaseDate: String?,
    @SerializedName("Poster")
    val posterPath: String?,
    @SerializedName("Type")
    val type: String?,
    val overview: String? = "No description available in search results.",
    val rating: String? = "N/A",
    val popularity: String? = "0",
    val genre: String? = ""
)
