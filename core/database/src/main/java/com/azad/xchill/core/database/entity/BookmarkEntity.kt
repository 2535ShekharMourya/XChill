package com.azad.xchill.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.azad.xchill.core.domain.model.Bookmark

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val seriesId: String, // bookmarked series
    val userId: String,
    val createdAt: Long,
    val isSynced: Boolean = true
) {
    fun toDomain() = Bookmark(
        userId = userId,
        seriesId = seriesId,
        createdAt = createdAt
    )
}

fun Bookmark.toEntity(isSynced: Boolean = true) = BookmarkEntity(
    seriesId = seriesId,
    userId = userId,
    createdAt = createdAt,
    isSynced = isSynced
)
