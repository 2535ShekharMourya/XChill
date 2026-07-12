package com.azad.xchill.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.azad.xchill.core.database.dao.BookmarkDao
import com.azad.xchill.core.database.dao.PendingSyncDao
import com.azad.xchill.core.database.dao.RecentSearchDao
import com.azad.xchill.core.database.dao.SeriesDao
import com.azad.xchill.core.database.dao.WatchHistoryDao
import com.azad.xchill.core.database.entity.BookmarkEntity
import com.azad.xchill.core.database.entity.EpisodeEntity
import com.azad.xchill.core.database.entity.PendingSyncEntity
import com.azad.xchill.core.database.entity.RecentSearchEntity
import com.azad.xchill.core.database.entity.SeriesEntity
import com.azad.xchill.core.database.entity.WatchHistoryEntity


@Database(
    entities = [
        SeriesEntity::class,
        EpisodeEntity::class,
        WatchHistoryEntity::class,
        BookmarkEntity::class,
        RecentSearchEntity::class,
        PendingSyncEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class NanoPlayDatabase : RoomDatabase() {
    abstract fun seriesDao(): SeriesDao
    abstract fun watchHistoryDao(): WatchHistoryDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun recentSearchDao(): RecentSearchDao
    abstract fun pendingSyncDao(): PendingSyncDao
}
