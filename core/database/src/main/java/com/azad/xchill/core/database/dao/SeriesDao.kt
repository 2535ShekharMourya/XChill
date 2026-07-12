package com.azad.xchill.core.database.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.azad.xchill.core.database.entity.EpisodeEntity
import com.azad.xchill.core.database.entity.SeriesEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SeriesDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeries(series: List<SeriesEntity>)

    @Query("SELECT * FROM series")
    fun getSeriesList(): Flow<List<SeriesEntity>>

    @Query("SELECT * FROM series WHERE seriesId = :seriesId")
    fun getSeriesDetails(seriesId: String): Flow<SeriesEntity?>

    @Query("SELECT * FROM series WHERE title LIKE '%' || :query || '%'")
    fun getSeriesPagingSource(query: String): PagingSource<Int, SeriesEntity>

    // Episodes
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisodes(episodes: List<EpisodeEntity>)

    @Query("SELECT * FROM episodes WHERE seriesId = :seriesId ORDER BY episodeNumber ASC")
    fun getEpisodesForSeries(seriesId: String): Flow<List<EpisodeEntity>>

    @Query("SELECT * FROM episodes WHERE episodeId = :episodeId")
    fun getEpisode(episodeId: String): Flow<EpisodeEntity?>

    @Query("DELETE FROM series")
    suspend fun clearAllSeries()

    @Query("DELETE FROM episodes")
    suspend fun clearAllEpisodes()
}
