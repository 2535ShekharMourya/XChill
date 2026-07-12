package com.azad.xchill.core.data.di

import com.azad.xchill.core.common.DefaultDispatcherProvider
import com.azad.xchill.core.common.DispatcherProvider
import com.azad.xchill.core.data.repository.CommentRepositoryImpl
import com.azad.xchill.core.data.repository.PlaybackRepositoryImpl
import com.azad.xchill.core.data.repository.SeriesRepositoryImpl
import com.azad.xchill.core.data.repository.UserRepositoryImpl
import com.azad.xchill.core.domain.repository.CommentRepository
import com.azad.xchill.core.domain.repository.PlaybackRepository
import com.azad.xchill.core.domain.repository.SeriesRepository
import com.azad.xchill.core.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindSeriesRepository(
        impl: SeriesRepositoryImpl
    ): SeriesRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        impl: UserRepositoryImpl
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindCommentRepository(
        impl: CommentRepositoryImpl
    ): CommentRepository

    @Binds
    @Singleton
    abstract fun bindPlaybackRepository(
        impl: PlaybackRepositoryImpl
    ): PlaybackRepository
}

@Module
@InstallIn(SingletonComponent::class)
object DispatcherModule {
    @Provides
    @Singleton
    fun provideDispatcherProvider(): DispatcherProvider {
        return DefaultDispatcherProvider()
    }
}

