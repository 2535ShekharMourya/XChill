package com.azad.xchill.core.domain.repository

import com.azad.xchill.core.domain.model.WatchHistory
import kotlinx.coroutines.flow.Flow

interface PlaybackRepository {
    fun getWatchHistory(): Flow<List<WatchHistory>>
    fun getContinueWatching(): Flow<List<WatchHistory>>
    fun getEpisodeProgress(episodeId: String): Flow<WatchHistory?>
    suspend fun savePlaybackProgress(episodeId: String, seriesId: String, watchedSeconds: Long, totalDuration: Long)
    suspend fun likeEpisode(episodeId: String, liked: Boolean): Result<Unit>
    suspend fun syncPendingPlaybackAndLikes()
}
