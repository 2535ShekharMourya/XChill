package com.azad.xchill.core.domain.model

data class Series(
    val seriesId: String = "",
    val title: String = "",
    val description: String = "",
    val coverImage: String = "",
    val bannerImage: String = "",
    val genre: List<String> = emptyList(),
    val language: String = "",
    val country: String = "",
    val ageRating: String = "",
    val totalEpisodes: Int = 0,
    val totalViews: Long = 0,
    val totalLikes: Long = 0,
    val rating: Double = 0.0,
    val isPremium: Boolean = false,
    val status: String = "ONGOING",
    val releaseDate: Long = 0,
    val createdAt: Long = 0,
    val updatedAt: Long = 0
)
