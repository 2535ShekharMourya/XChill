package com.azad.xchill.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.azad.xchill.core.database.entity.BookmarkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE seriesId = :seriesId")
    suspend fun deleteBookmark(seriesId: String)

    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun getBookmarksList(): Flow<List<BookmarkEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE seriesId = :seriesId)")
    fun isBookmarked(seriesId: String): Flow<Boolean>

    @Query("SELECT * FROM bookmarks WHERE isSynced = 0")
    suspend fun getUnsyncedBookmarks(): List<BookmarkEntity>

    @Query("UPDATE bookmarks SET isSynced = 1 WHERE seriesId = :seriesId")
    suspend fun markSynced(seriesId: String)
}
