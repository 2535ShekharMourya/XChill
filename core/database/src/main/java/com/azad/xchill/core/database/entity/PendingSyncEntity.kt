package com.azad.xchill.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pending_syncs")
data class PendingSyncEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val actionType: String, // "LIKE", "COMMENT", "WATCH_HISTORY", "BOOKMARK"
    val referenceId: String, // episodeId or seriesId
    val payload: String, // JSON or metadata
    val timestamp: Long
)
