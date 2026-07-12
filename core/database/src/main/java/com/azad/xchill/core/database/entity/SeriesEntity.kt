package com.azad.xchill.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.azad.xchill.core.domain.model.Series

@Entity(tableName = "series")
data class SeriesEntity(
    @PrimaryKey val seriesId: String,
    val title: String,
    val description: String,
    val coverImage: String,
    val bannerImage: String,
    val genres: String, // comma-separated
    val language: String,
    val country: String,
    val ageRating: String,
    val totalEpisodes: Int,
    val totalViews: Long,
    val totalLikes: Long,
    val rating: Double,
    val isPremium: Boolean,
    val status: String,
    val releaseDate: Long,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain() = Series(
        seriesId = seriesId,
        title = title,
        description = description,
        coverImage = coverImage,
        bannerImage = bannerImage,
        genre = genres.split(",").map { it.trim() }.filter { it.isNotEmpty() },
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

fun Series.toEntity() = SeriesEntity(
    seriesId = seriesId,
    title = title,
    description = description,
    coverImage = coverImage,
    bannerImage = bannerImage,
    genres = genre.joinToString(","),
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
