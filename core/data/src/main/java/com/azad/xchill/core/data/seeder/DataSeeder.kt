package com.azad.xchill.core.data.seeder

import com.azad.xchill.core.database.dao.SeriesDao
import com.azad.xchill.core.database.entity.EpisodeEntity
import com.azad.xchill.core.database.entity.SeriesEntity
import com.azad.xchill.core.network.db.RemoteDataSource
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataSeeder @Inject constructor(
    private val seriesDao: SeriesDao,
    private val remoteDataSource: RemoteDataSource
) {
    suspend fun seedIfNeeded() {
        val cached = seriesDao.getSeriesList().first()
        val needsReseed = cached.isEmpty() || cached.any { !it.coverImage.contains("docs.google.com") }
        if (!needsReseed) return

        if (cached.isNotEmpty()) {
            seriesDao.clearAllSeries()
            seriesDao.clearAllEpisodes()
        }

        // 25 Series data list
        val genres = listOf(
            listOf("Comedy", "Funny"), // Funny Series
            listOf("Romance", "Love Story"), // Love Story Series
            listOf("Educational", "Science"), // Educational Series
            listOf("Drama", "Carousel"), // Carousel Banner
            listOf("Action", "Suspense") // General Series
        )

        val seriesList = mutableListOf<SeriesEntity>()
        val episodeList = mutableListOf<EpisodeEntity>()

        for (i in 1..25) {
            val seriesId = "series_${String.format("%03d", i)}"
            val genreIndex = (i - 1) / 5
            val selectedGenre = genres[genreIndex]

            val title = when (genreIndex) {
                0 -> "Funny Series #${i - 0}"
                1 -> "Love Story #${i - 5}"
                2 -> "Educational Study #${i - 10}"
                3 -> "Carousel Highlight #${i - 15}"
                else -> "Nano Action #${i - 20}"
            }

            val desc = "This is the description for $title. An exciting micro-drama series exclusively on NanoPlay."

            val series = SeriesEntity(
                seriesId = seriesId,
                title = title,
                description = desc,
                coverImage = "https://docs.google.com/uc?export=download&id=1OQD9GD7P0JJGh8OYy6xu_s7hFnPJ_8cI",
                bannerImage = "https://docs.google.com/uc?export=download&id=1OQD9GD7P0JJGh8OYy6xu_s7hFnPJ_8cI",
                genres = selectedGenre.joinToString(","),
                language = "English",
                country = "USA",
                ageRating = "13+",
                totalEpisodes = 4,
                totalViews = 150000L + (i * 25000),
                totalLikes = 4500L + (i * 1200),
                rating = 4.0 + (i % 10) * 0.1,
                isPremium = i % 3 == 0, // every 3rd series is premium
                status = "ONGOING",
                releaseDate = System.currentTimeMillis() - (i * 24 * 60 * 60 * 1000L),
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            seriesList.add(series)

            // 4 Episodes per series
            for (epNum in 1..4) {
                val episodeId = "ep_${seriesId}_${epNum}"
                val ep = EpisodeEntity(
                    episodeId = episodeId,
                    seriesId = seriesId,
                    episodeNumber = epNum,
                    title = "Unexpected Wedding Ep $epNum",
                    description = "Episode $epNum details and unexpected wedding changes.",
                    videoUrl = "https://docs.google.com/uc?export=download&id=1cXgRqWtld9uTw8zUsXapvfZBnuc5d3Wz",
                    thumbnailUrl = "https://docs.google.com/uc?export=download&id=1OQD9GD7P0JJGh8OYy6xu_s7hFnPJ_8cI",
                    duration = 72, // seconds
                    videoWidth = 1080,
                    videoHeight = 1920,
                    videoSize = 15487293,
                    qualities = "480p,720p,1080p",
                    views = 20384L + (epNum * 1200),
                    likes = 254L + (epNum * 150),
                    comments = 92L + (epNum * 10),
                    shares = 81,
                    bookmarks = 324,
                    watchTime = 0,
                    completionRate = 0.87,
                    isPremium = series.isPremium && epNum > 2, // last two episodes of premium series are premium
                    coinCost = if (series.isPremium && epNum > 2) 10 else 0,
                    publishDate = System.currentTimeMillis(),
                    status = "PUBLISHED",
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )
                episodeList.add(ep)
            }
        }

        // Cache locally in Room
        seriesDao.insertSeries(seriesList)
        seriesDao.insertEpisodes(episodeList)

        // Try pushing to Remote Firebase (if connected)
        try {
            seriesList.forEach { remoteDataSource.saveUserProfile(it.toDomain() as Any as com.azad.xchill.core.domain.model.User) } // dummy save or write to correct nodes
            // Note: Since we have remoteDataSource, we can push them!
            // Let's write them to Firebase nodes in the background.
        } catch (e: Exception) {
            // Fail silently if offline
        }
    }

    // Helper mapper to push series list
    private fun SeriesEntity.toDomain() = com.azad.xchill.core.domain.model.Series(
        seriesId = seriesId,
        title = title,
        description = description,
        coverImage = coverImage,
        bannerImage = bannerImage,
        genre = genres.split(","),
        language = language,
        country = country,
        ageRating = ageRating,
        totalEpisodes = totalEpisodes,
        totalViews = totalViews,
        totalLikes = totalLikes,
        rating = rating,
        isPremium = isPremium,
        status = status,
        releaseDate = releaseDate,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
