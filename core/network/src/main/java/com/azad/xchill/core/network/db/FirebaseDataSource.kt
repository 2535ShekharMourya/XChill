package com.azad.xchill.core.network.db

import com.azad.xchill.core.domain.model.Comment
import com.azad.xchill.core.domain.model.Episode
import com.azad.xchill.core.domain.model.Series
import com.azad.xchill.core.domain.model.User
import com.azad.xchill.core.domain.model.WatchHistory
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseDataSource @Inject constructor(
    private val database: FirebaseDatabase
) : RemoteDataSource {

    override suspend fun fetchSeriesList(): List<Series> {
        return try {
            val snapshot = database.getReference("series").get().await()
            val list = mutableListOf<Series>()
            for (child in snapshot.children) {
                child.getValue(Series::class.java)?.let { list.add(it) }
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun fetchEpisodesForSeries(seriesId: String): List<Episode> {
        return try {
            val snapshot = database.getReference("episodesBySeries").child(seriesId).get().await()
            val list = mutableListOf<Episode>()
            for (child in snapshot.children) {
                child.getValue(Episode::class.java)?.let { list.add(it) }
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun fetchUserProfile(userId: String): User? {
        return try {
            val snapshot = database.getReference("users").child(userId).get().await()
            snapshot.getValue(User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun saveUserProfile(user: User): Result<Unit> {
        return try {
            database.getReference("users").child(user.userId).setValue(user).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateUserCoins(userId: String, coins: Int): Result<Unit> {
        return try {
            database.getReference("users").child(userId).child("coins").setValue(coins).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateUserSubscription(userId: String, subscription: String): Result<Unit> {
        return try {
            database.getReference("users").child(userId).child("subscription").setValue(subscription).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveWatchHistory(history: WatchHistory): Result<Unit> {
        return try {
            database.getReference("watchHistory")
                .child(history.userId)
                .child(history.episodeId)
                .setValue(history)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun fetchWatchHistory(userId: String): List<WatchHistory> {
        return try {
            val snapshot = database.getReference("watchHistory").child(userId).get().await()
            val list = mutableListOf<WatchHistory>()
            for (child in snapshot.children) {
                child.getValue(WatchHistory::class.java)?.let { list.add(it) }
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun saveBookmark(userId: String, seriesId: String, bookmarked: Boolean): Result<Unit> {
        return try {
            val ref = database.getReference("userBookmarks").child(userId).child(seriesId)
            if (bookmarked) {
                ref.setValue(System.currentTimeMillis()).await()
            } else {
                ref.removeValue().await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun fetchBookmarks(userId: String): List<String> {
        return try {
            val snapshot = database.getReference("userBookmarks").child(userId).get().await()
            val list = mutableListOf<String>()
            for (child in snapshot.children) {
                child.key?.let { list.add(it) }
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun saveLike(userId: String, episodeId: String, liked: Boolean): Result<Unit> {
        return try {
            val ref = database.getReference("userLikes").child(userId).child(episodeId)
            if (liked) {
                ref.setValue(System.currentTimeMillis()).await()
            } else {
                ref.removeValue().await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun fetchLikes(userId: String): List<String> {
        return try {
            val snapshot = database.getReference("userLikes").child(userId).get().await()
            val list = mutableListOf<String>()
            for (child in snapshot.children) {
                child.key?.let { list.add(it) }
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun addComment(comment: Comment): Result<Unit> {
        return try {
            database.getReference("commentsByEpisode")
                .child(comment.episodeId)
                .child(comment.commentId)
                .setValue(comment)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun fetchComments(episodeId: String): List<Comment> {
        return try {
            val snapshot = database.getReference("commentsByEpisode").child(episodeId).get().await()
            val list = mutableListOf<Comment>()
            for (child in snapshot.children) {
                child.getValue(Comment::class.java)?.let { list.add(it) }
            }
            list
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun saveSeries(series: Series): Result<Unit> {
        return try {
            database.getReference("series").child(series.seriesId).setValue(series).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveEpisode(episode: Episode): Result<Unit> {
        return try {
            database.getReference("episodesBySeries")
                .child(episode.seriesId)
                .child(episode.episodeId)
                .setValue(episode)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
