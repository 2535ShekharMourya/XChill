package com.azad.xchill.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.azad.xchill.core.database.entity.WatchHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WatchHistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWatchHistory(watchHistory: WatchHistoryEntity)

    @Query("SELECT * FROM watch_history ORDER BY lastWatched DESC")
    fun getWatchHistoryList(): Flow<List<WatchHistoryEntity>>

    @Query("SELECT * FROM watch_history WHERE completed = 0 ORDER BY lastWatched DESC")
    fun getContinueWatchingList(): Flow<List<WatchHistoryEntity>>

    @Query("SELECT * FROM watch_history WHERE episodeId = :episodeId")
    fun getEpisodeProgress(episodeId: String): Flow<WatchHistoryEntity?>

    @Query("SELECT * FROM watch_history WHERE isSynced = 0")
    suspend fun getUnsyncedWatchHistory(): List<WatchHistoryEntity>

    @Query("UPDATE watch_history SET isSynced = 1 WHERE episodeId = :episodeId")
    suspend fun markSynced(episodeId: String)
}
