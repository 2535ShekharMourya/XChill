package com.azad.xchill.core.data.repository

import com.azad.xchill.core.database.dao.PendingSyncDao
import com.azad.xchill.core.database.dao.WatchHistoryDao
import com.azad.xchill.core.database.entity.PendingSyncEntity
import com.azad.xchill.core.database.entity.toEntity
import com.azad.xchill.core.domain.model.WatchHistory
import com.azad.xchill.core.domain.repository.PlaybackRepository
import com.azad.xchill.core.network.auth.AuthSource
import com.azad.xchill.core.network.db.RemoteDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaybackRepositoryImpl @Inject constructor(
    private val watchHistoryDao: WatchHistoryDao,
    private val pendingSyncDao: PendingSyncDao,
    private val remoteDataSource: RemoteDataSource,
    private val authSource: AuthSource
) : PlaybackRepository {

    override fun getWatchHistory(): Flow<List<WatchHistory>> = flow {
        val cached = watchHistoryDao.getWatchHistoryList().first()
        if (cached.isNotEmpty()) {
            emit(cached.map { it.toDomain() })
        }

        val userId = authSource.currentUserId
        if (userId != null) {
            try {
                val remote = remoteDataSource.fetchWatchHistory(userId)
                if (remote.isNotEmpty()) {
                    remote.forEach {
                        watchHistoryDao.insertWatchHistory(it.toEntity(isSynced = true))
                    }
                    emit(remote)
                }
            } catch (e: Exception) {
                // Fail silently
            }
        }
    }

    override fun getContinueWatching(): Flow<List<WatchHistory>> {
        return watchHistoryDao.getContinueWatchingList().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getEpisodeProgress(episodeId: String): Flow<WatchHistory?> {
        return watchHistoryDao.getEpisodeProgress(episodeId).map { it?.toDomain() }
    }

    override suspend fun savePlaybackProgress(
        episodeId: String,
        seriesId: String,
        watchedSeconds: Long,
        totalDuration: Long
    ) {
        val userId = authSource.currentUserId ?: return
        val completed = watchedSeconds >= (totalDuration * 0.95) // mark complete if 95% watched
        val history = WatchHistory(
            userId = userId,
            episodeId = episodeId,
            seriesId = seriesId,
            watchedSeconds = watchedSeconds,
            completed = completed,
            lastWatched = System.currentTimeMillis()
        )

        // Save locally first
        watchHistoryDao.insertWatchHistory(history.toEntity(isSynced = false))

        // Save remote
        try {
            remoteDataSource.saveWatchHistory(history).getOrThrow()
            watchHistoryDao.markSynced(episodeId)
        } catch (e: Exception) {
            // Keep offline
        }
    }

    override suspend fun likeEpisode(episodeId: String, liked: Boolean): Result<Unit> {
        val userId = authSource.currentUserId ?: return Result.failure(Exception("Not logged in"))
        
        return try {
            remoteDataSource.saveLike(userId, episodeId, liked).getOrThrow()
            Result.success(Unit)
        } catch (e: Exception) {
            // Queue offline sync
            val pending = PendingSyncEntity(
                actionType = "LIKE",
                referenceId = episodeId,
                payload = liked.toString(),
                timestamp = System.currentTimeMillis()
            )
            pendingSyncDao.insertPendingSync(pending)
            Result.success(Unit)
        }
    }

    override suspend fun syncPendingPlaybackAndLikes() {
        val userId = authSource.currentUserId ?: return
        
        // 1. Sync Playback Progress
        val unsyncedProgress = watchHistoryDao.getUnsyncedWatchHistory()
        for (item in unsyncedProgress) {
            try {
                remoteDataSource.saveWatchHistory(item.toDomain()).getOrThrow()
                watchHistoryDao.markSynced(item.episodeId)
            } catch (e: Exception) {
                break
            }
        }

        // 2. Sync Likes
        val pendingLikes = pendingSyncDao.getAllPendingSyncs().filter { it.actionType == "LIKE" }
        for (item in pendingLikes) {
            try {
                val liked = item.payload.toBoolean()
                remoteDataSource.saveLike(userId, item.referenceId, liked).getOrThrow()
                pendingSyncDao.deletePendingSync(item.id)
            } catch (e: Exception) {
                break
            }
        }
    }
}
