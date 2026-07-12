package com.azad.xchill.core.domain.model

data class Comment(
    val commentId: String = "",
    val episodeId: String = "",
    val userId: String = "",
    val comment: String = "",
    val likes: Int = 0,
    val replyCount: Int = 0,
    val createdAt: Long = 0
)
