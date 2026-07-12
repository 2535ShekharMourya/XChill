package com.azad.xchill.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.azad.xchill.core.domain.model.WatchHistory

@Entity(tableName = "watch_history")
data class WatchHistoryEntity(
    @PrimaryKey val episodeId: String, // One entry per episode for the current user
    val userId: String,
    val seriesId: String,
    val watchedSeconds: Long,
    val completed: Boolean,
    val lastWatched: Long,
    val isSynced: Boolean = true // Flag to know if this watch progress needs syncing to Firebase
) {
    fun toDomain() = WatchHistory(
        userId = userId,
        episodeId = episodeId,
        seriesId = seriesId,
        watchedSeconds = watchedSeconds,
        completed = completed,
        lastWatched = lastWatched
    )
}

fun WatchHistory.toEntity(isSynced: Boolean = true) = WatchHistoryEntity(
    episodeId = episodeId,
    userId = userId,
    seriesId = seriesId,
    watchedSeconds = watchedSeconds,
    completed = completed,
    lastWatched = lastWatched,
    isSynced = isSynced
)
