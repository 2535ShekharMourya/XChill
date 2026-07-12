package com.azad.xchill.core.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.azad.xchill.core.data.mediator.SeriesRemoteMediator
import com.azad.xchill.core.database.NanoPlayDatabase
import com.azad.xchill.core.database.dao.BookmarkDao
import com.azad.xchill.core.database.dao.SeriesDao
import com.azad.xchill.core.database.entity.BookmarkEntity
import com.azad.xchill.core.database.entity.toEntity
import com.azad.xchill.core.domain.model.Bookmark
import com.azad.xchill.core.domain.model.Episode
import com.azad.xchill.core.domain.model.Series
import com.azad.xchill.core.domain.repository.SeriesRepository
import com.azad.xchill.core.network.auth.AuthSource
import com.azad.xchill.core.network.db.RemoteDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SeriesRepositoryImpl @Inject constructor(
    private val database: NanoPlayDatabase,
    private val seriesDao: SeriesDao,
    private val bookmarkDao: BookmarkDao,
    private val remoteDataSource: RemoteDataSource,
    private val authSource: AuthSource
) : SeriesRepository {

    override fun getSeriesList(): Flow<List<Series>> = flow {
        // Initial load from cache
        val cache = seriesDao.getSeriesList().first()
        if (cache.isNotEmpty()) {
            emit(cache.map { it.toDomain() })
        }
        
        // Sync from network
        try {
            val remote = remoteDataSource.fetchSeriesList()
            if (remote.isNotEmpty()) {
                seriesDao.insertSeries(remote.map { it.toEntity() })
                emit(remote)
            }
        } catch (e: Exception) {
            // Network failure fallback
        }
    }

    @OptIn(ExperimentalPagingApi::class)
    override fun getSeriesPagingData(
        genres: List<String>?,
        query: String?
    ): Flow<PagingData<Series>> {
        return Pager(
            config = PagingConfig(
                pageSize = 10,
                enablePlaceholders = false
            ),
            remoteMediator = SeriesRemoteMediator(database, remoteDataSource),
            pagingSourceFactory = { seriesDao.getSeriesPagingSource(query ?: "") }
        ).flow.map { pagingData ->
            pagingData.map { it.toDomain() }
        }
    }

    override fun getSeriesDetails(seriesId: String): Flow<Series?> {
        return seriesDao.getSeriesDetails(seriesId).map { it?.toDomain() }
    }

    override fun getEpisodesForSeries(seriesId: String): Flow<List<Episode>> = flow {
        // Load cache
        val cachedEpisodes = seriesDao.getEpisodesForSeries(seriesId).first()
        if (cachedEpisodes.isNotEmpty()) {
            emit(cachedEpisodes.map { it.toDomain() })
        }
        
        // Sync from network
        try {
            val remoteEpisodes = remoteDataSource.fetchEpisodesForSeries(seriesId)
            if (remoteEpisodes.isNotEmpty()) {
                seriesDao.insertEpisodes(remoteEpisodes.map { it.toEntity() })
                emit(remoteEpisodes)
            }
        } catch (e: Exception) {
            // Fail silently
        }
    }

    override fun getEpisode(episodeId: String): Flow<Episode?> {
        return seriesDao.getEpisode(episodeId).map { it?.toDomain() }
    }

    override suspend fun toggleBookmark(seriesId: String, bookmarked: Boolean) {
        val userId = authSource.currentUserId ?: return
        
        if (bookmarked) {
            val bookmark = Bookmark(userId = userId, seriesId = seriesId, createdAt = System.currentTimeMillis())
            bookmarkDao.insertBookmark(bookmark.toEntity(isSynced = false))
            
            // Try network
            try {
                remoteDataSource.saveBookmark(userId, seriesId, true).getOrThrow()
                bookmarkDao.markSynced(seriesId)
            } catch (e: Exception) {
                // Keep unsynced
            }
        } else {
            bookmarkDao.deleteBookmark(seriesId)
            try {
                remoteDataSource.saveBookmark(userId, seriesId, false).getOrThrow()
            } catch (e: Exception) {
                // Fail silently
            }
        }
    }

    override fun getBookmarks(): Flow<List<Series>> {
        return bookmarkDao.getBookmarksList().map { list ->
            list.mapNotNull { bookmarkEntity ->
                // Map bookmarks to Series details
                seriesDao.getSeriesDetails(bookmarkEntity.seriesId).first()?.toDomain()
            }
        }
    }

    override suspend fun syncBookmarks() {
        val userId = authSource.currentUserId ?: return
        val unsynced = bookmarkDao.getUnsyncedBookmarks()
        for (item in unsynced) {
            try {
                remoteDataSource.saveBookmark(userId, item.seriesId, true).getOrThrow()
                bookmarkDao.markSynced(item.seriesId)
            } catch (e: Exception) {
                break // No connection or error
            }
        }
    }
}
