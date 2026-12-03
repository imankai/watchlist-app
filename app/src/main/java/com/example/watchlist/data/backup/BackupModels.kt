package com.example.watchlist.data.backup

import com.example.watchlist.data.Movie

// Фильм в том виде, как он записывается в JSON-файл. Все поля nullable,
// чтобы сломанный или чужой файл не мог уронить приложение.
data class BackupMovie(
    val id: Int? = null,
    val title: String? = null,
    val year: Int? = null,
    val genre: String? = null,
    val description: String? = null,
    val rating: Double? = null,
    val isWatched: Boolean? = null,
    val isFavorite: Boolean? = null,
    val posterUrl: String? = null
) {
    fun toMovieOrNull(): Movie? {
        val movieId = id ?: return null
        val movieTitle = title ?: return null
        return Movie(
            id = movieId,
            title = movieTitle,
            year = year ?: 0,
            genre = genre ?: "",
            description = description ?: "",
            rating = rating ?: 0.0,
            isWatched = isWatched ?: false,
            isFavorite = isFavorite ?: false,
            posterUrl = posterUrl
        )
    }
}

fun Movie.toBackup() = BackupMovie(
    id = id,
    title = title,
    year = year,
    genre = genre,
    description = description,
    rating = rating,
    isWatched = isWatched,
    isFavorite = isFavorite,
    posterUrl = posterUrl
)

// Весь JSON-файл целиком
data class BackupFile(
    val version: Int = 1,
    val movies: List<BackupMovie> = emptyList()
)