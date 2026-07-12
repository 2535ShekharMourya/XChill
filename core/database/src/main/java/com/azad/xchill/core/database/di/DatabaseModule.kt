package com.azad.xchill.core.database.di

import android.content.Context
import androidx.room.Room
import com.azad.xchill.core.database.NanoPlayDatabase
import com.azad.xchill.core.database.dao.BookmarkDao
import com.azad.xchill.core.database.dao.PendingSyncDao
import com.azad.xchill.core.database.dao.RecentSearchDao
import com.azad.xchill.core.database.dao.SeriesDao
import com.azad.xchill.core.database.dao.WatchHistoryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): NanoPlayDatabase {
        return Room.databaseBuilder(
            context,
            NanoPlayDatabase::class.java,
            "nanoplay_db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideSeriesDao(db: NanoPlayDatabase): SeriesDao = db.seriesDao()

    @Provides
    fun provideWatchHistoryDao(db: NanoPlayDatabase): WatchHistoryDao = db.watchHistoryDao()

    @Provides
    fun provideBookmarkDao(db: NanoPlayDatabase): BookmarkDao = db.bookmarkDao()

    @Provides
    fun provideRecentSearchDao(db: NanoPlayDatabase): RecentSearchDao = db.recentSearchDao()

    @Provides
    fun providePendingSyncDao(db: NanoPlayDatabase): PendingSyncDao = db.pendingSyncDao()
}
