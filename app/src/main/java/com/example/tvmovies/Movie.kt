package com.example.tvmovies

import java.io.Serializable
import java.net.URI
import java.net.URISyntaxException

data class Movie(
    var id: Long = 0,
    var title: String? = null,
    var description: String? = null,
    var studio: String? = null,
    var cardImageUrl: String? = null,
    var backgroundImageUrl: String? = null, // Thêm trường này
    var videoUrl: String? = null            // Thêm trường này
) : Serializable {

    fun getCardImageURI(): URI? {
        return try {
            URI(cardImageUrl)
        } catch (e: URISyntaxException) {
            null
        }
    }
}