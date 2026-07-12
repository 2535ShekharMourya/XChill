package com.azad.xchill.core.domain.repository

import androidx.paging.PagingData
import com.azad.xchill.core.domain.model.Episode
import com.azad.xchill.core.domain.model.Series
import kotlinx.coroutines.flow.Flow

interface SeriesRepository {
    fun getSeriesList(): Flow<List<Series>>
    fun getSeriesPagingData(genres: List<String>?, query: String?): Flow<PagingData<Series>>
    fun getSeriesDetails(seriesId: String): Flow<Series?>
    fun getEpisodesForSeries(seriesId: String): Flow<List<Episode>>
    fun getEpisode(episodeId: String): Flow<Episode?>
    suspend fun toggleBookmark(seriesId: String, bookmarked: Boolean)
    fun getBookmarks(): Flow<List<Series>>
    suspend fun syncBookmarks()
}
