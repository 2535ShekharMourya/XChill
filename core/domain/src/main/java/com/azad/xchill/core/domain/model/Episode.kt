package com.azad.xchill.core.domain.model

data class Episode(
    val episodeId: String = "",
    val seriesId: String = "",
    val episodeNumber: Int = 0,
    val title: String = "",
    val description: String = "",
    val videoUrl: String = "",
    val thumbnailUrl: String = "",
    val duration: Long = 0, // duration in seconds
    val videoWidth: Int = 1080,
    val videoHeight: Int = 1920,
    val videoSize: Long = 0,
    val quality: List<String> = emptyList(),
    val views: Long = 0,
    val likes: Long = 0,
    val comments: Long = 0,
    val shares: Long = 0,
    val bookmarks: Long = 0,
    val watchTime: Long = 0,
    val completionRate: Double = 0.0,
    val isPremium: Boolean = false,
    val coinCost: Int = 0,
    val publishDate: Long = 0,
    val status: String = "PUBLISHED",
    val createdAt: Long = 0,
    val updatedAt: Long = 0
)
