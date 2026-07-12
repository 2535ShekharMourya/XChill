package com.azad.xchill.core.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.azad.xchill.core.domain.repository.CommentRepository
import com.azad.xchill.core.domain.repository.PlaybackRepository
import com.azad.xchill.core.domain.repository.SeriesRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val seriesRepository: SeriesRepository,
    private val commentRepository: CommentRepository,
    private val playbackRepository: PlaybackRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            // Trigger sync for bookmarks, comments, history/likes
            seriesRepository.syncBookmarks()
            commentRepository.syncPendingComments()
            playbackRepository.syncPendingPlaybackAndLikes()
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
