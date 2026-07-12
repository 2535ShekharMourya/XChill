package com.azad.xchill.core.domain.repository

import com.azad.xchill.core.domain.model.Comment
import kotlinx.coroutines.flow.Flow

interface CommentRepository {
    fun getComments(episodeId: String): Flow<List<Comment>>
    suspend fun addComment(episodeId: String, content: String): Result<Comment>
    suspend fun likeComment(commentId: String): Result<Unit>
    suspend fun syncPendingComments()
}
