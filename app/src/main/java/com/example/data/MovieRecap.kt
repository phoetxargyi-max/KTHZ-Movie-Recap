package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movie_recaps")
data class MovieRecap(
    @PrimaryKey val id: String,
    val title: String, // Myanmar Title
    val originalTitle: String, // English/Original Title
    val year: String,
    val rating: Double, // Rating (e.g. 8.4)
    val genre: String, // Action, Sci-Fi, Drama etc.
    val duration: String, // e.g. "15 mins"
    val thumbnailUrl: String,
    val videoUrl: String, // Simulated or YouTube URL
    val summary: String, // About movie in Myanmar
    val fullRecap: String, // Full plot breakdown in Myanmar
    val isFavorite: Boolean = false,
    val isInWatchlist: Boolean = false,
    val userRating: Float = 0f,
    val userNote: String = ""
)
