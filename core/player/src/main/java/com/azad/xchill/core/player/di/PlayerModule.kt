package com.azad.xchill.core.player.di

import android.content.Context
import com.azad.xchill.core.player.PlaybackCache
import com.azad.xchill.core.player.VideoPlayerManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PlayerModule {

    @Provides
    @Singleton
    fun providePlaybackCache(
        @ApplicationContext context: Context
    ): PlaybackCache = PlaybackCache(context)

    @Provides
    @Singleton
    fun provideVideoPlayerManager(
        @ApplicationContext context: Context,
        playbackCache: PlaybackCache
    ): VideoPlayerManager = VideoPlayerManager(context, playbackCache)
}
