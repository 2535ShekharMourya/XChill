package com.azad.xchill.core.network.db

import com.azad.xchill.core.domain.model.Comment
import com.azad.xchill.core.domain.model.Episode
import com.azad.xchill.core.domain.model.Series
import com.azad.xchill.core.domain.model.User
import com.azad.xchill.core.domain.model.WatchHistory

interface RemoteDataSource {
    suspend fun fetchSeriesList(): List<Series>
    suspend fun fetchEpisodesForSeries(seriesId: String): List<Episode>
    suspend fun fetchUserProfile(userId: String): User?
    suspend fun saveUserProfile(user: User): Result<Unit>
    suspend fun updateUserCoins(userId: String, coins: Int): Result<Unit>
    suspend fun updateUserSubscription(userId: String, subscription: String): Result<Unit>
    suspend fun saveWatchHistory(history: WatchHistory): Result<Unit>
    suspend fun fetchWatchHistory(userId: String): List<WatchHistory>
    suspend fun saveBookmark(userId: String, seriesId: String, bookmarked: Boolean): Result<Unit>
    suspend fun fetchBookmarks(userId: String): List<String>
    suspend fun saveLike(userId: String, episodeId: String, liked: Boolean): Result<Unit>
    suspend fun fetchLikes(userId: String): List<String>
    suspend fun addComment(comment: Comment): Result<Unit>
    suspend fun fetchComments(episodeId: String): List<Comment>
    suspend fun saveSeries(series: Series): Result<Unit>
    suspend fun saveEpisode(episode: Episode): Result<Unit>
}
