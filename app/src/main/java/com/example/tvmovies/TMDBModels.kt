package com.example.tvmovies

import com.google.gson.annotations.SerializedName

data class TMDBResponse(
    @SerializedName("results")
    val results: List<TMDBMovieDto>
)

data class TMDBMovieDto(
    @SerializedName("id")
    val id: Long,
    @SerializedName("title")
    val title: String?,
    @SerializedName("overview")
    val overview: String?,
    @SerializedName("poster_path")
    val posterPath: String?,
    @SerializedName("backdrop_path")
    val backdropPath: String?
)

fun TMDBMovieDto.toMovie(): Movie {
    val baseUrl = "https://image.tmdb.org/t/p/w500"
    return Movie(
        id = this.id,
        title = this.title,
        description = this.overview,
        cardImageUrl = if (this.posterPath != null) baseUrl + this.posterPath else null,
        backgroundImageUrl = if (this.backdropPath != null) baseUrl + this.backdropPath else null
    )
}
