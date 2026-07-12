package com.azad.xchill.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.azad.xchill.core.domain.model.Episode

@Entity(tableName = "episodes")
data class EpisodeEntity(
    @PrimaryKey val episodeId: String,
    val seriesId: String,
    val episodeNumber: Int,
    val title: String,
    val description: String,
    val videoUrl: String,
    val thumbnailUrl: String,
    val duration: Long,
    val videoWidth: Int,
    val videoHeight: Int,
    val videoSize: Long,
    val qualities: String, // comma-separated
    val views: Long,
    val likes: Long,
    val comments: Long,
    val shares: Long,
    val bookmarks: Long,
    val watchTime: Long,
    val completionRate: Double,
    val isPremium: Boolean,
    val coinCost: Int,
    val publishDate: Long,
    val status: String,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain() = Episode(
        episodeId = episodeId,
        seriesId = seriesId,
        episodeNumber = episodeNumber,
        title = title,
        description = description,
        videoUrl = videoUrl,
        thumbnailUrl = thumbnailUrl,
        duration = duration,
        videoWidth = videoWidth,
        videoHeight = videoHeight,
        videoSize = videoSize,
        quality = qualities.split(",").map { it.trim() }.filter { it.isNotEmpty() },
        views = views,
        likes = likes,
        comments = comments,
        shares = shares,
        bookmarks = bookmarks,
        watchTime = watchTime,
        completionRate = completionRate,
        isPremium = isPremium,
        coinCost = coinCost,
        publishDate = publishDate,
        status = status,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

fun Episode.toEntity() = EpisodeEntity(
    episodeId = episodeId,
    seriesId = seriesId,
    episodeNumber = episodeNumber,
    title = title,
    description = description,
    videoUrl = videoUrl,
    thumbnailUrl = thumbnailUrl,
    duration = duration,
    videoWidth = videoWidth,
    videoHeight = videoHeight,
    videoSize = videoSize,
    qualities = quality.joinToString(","),
    views = views,
    likes = likes,
    comments = comments,
    shares = shares,
    bookmarks = bookmarks,
    watchTime = watchTime,
    completionRate = completionRate,
    isPremium = isPremium,
    coinCost = coinCost,
    publishDate = publishDate,
    status = status,
    createdAt = createdAt,
    updatedAt = updatedAt
)
