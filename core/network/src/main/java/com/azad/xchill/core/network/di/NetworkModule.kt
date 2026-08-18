package com.azad.xchill.core.network.di

import com.azad.xchill.core.network.LiveNetworkMonitor
import com.azad.xchill.core.network.NetworkMonitor
import com.azad.xchill.core.network.auth.AuthSource
import com.azad.xchill.core.network.auth.FirebaseAuthSource
import com.azad.xchill.core.network.db.FirebaseDataSource
import com.azad.xchill.core.network.db.RemoteDataSource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.azad.xchill.core.network.api.AuthApiService
import com.azad.xchill.core.network.api.MockInterceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkProviderModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseDatabase(): FirebaseDatabase {
        // Enable persistence for offline caching support in Realtime Database!
        val db = FirebaseDatabase.getInstance()
        try {
            db.setPersistenceEnabled(true)
        } catch (e: Exception) {
            // Already initialized or not supported
        }
        return db
    }

    @Provides
    @Singleton
    fun provideFirebaseRemoteConfig(): FirebaseRemoteConfig {
        val config = FirebaseRemoteConfig.getInstance()
        // Standard config settings
        config.setDefaultsAsync(mapOf(
            "rewardedEnabled" to true,
            "interstitialEnabled" to true,
            "bannerEnabled" to false,
            "rewardCoins" to 20L
        ))
        return config
    }

//    @Provides
//    @Singleton
//    fun provideMockInterceptor(): MockInterceptor = MockInterceptor()

    /*@Provides
    @Singleton
    fun provideOkHttpClient(mockInterceptor: MockInterceptor): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(mockInterceptor)
            .build()
    }*/

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("http://192.168.1.46:8081/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService {
        return retrofit.create(AuthApiService::class.java)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkBindingModule {

    @Binds
    @Singleton
    abstract fun bindNetworkMonitor(
        impl: LiveNetworkMonitor
    ): NetworkMonitor

    @Binds
    @Singleton
    abstract fun bindAuthSource(
        impl: FirebaseAuthSource
    ): AuthSource

    @Binds
    @Singleton
    abstract fun bindRemoteDataSource(
        impl: FirebaseDataSource
    ): RemoteDataSource
}
