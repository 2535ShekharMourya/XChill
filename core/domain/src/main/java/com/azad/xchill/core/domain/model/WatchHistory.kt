package com.azad.xchill.core.domain.model

data class WatchHistory(
    val userId: String = "",
    val episodeId: String = "",
    val seriesId: String = "",
    val watchedSeconds: Long = 0,
    val completed: Boolean = false,
    val lastWatched: Long = 0
)
