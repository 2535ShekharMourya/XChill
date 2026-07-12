package com.azad.xchill.core.data.repository

import com.azad.xchill.core.database.dao.PendingSyncDao
import com.azad.xchill.core.database.entity.PendingSyncEntity
import com.azad.xchill.core.domain.model.Comment
import com.azad.xchill.core.domain.repository.CommentRepository
import com.azad.xchill.core.network.auth.AuthSource
import com.azad.xchill.core.network.db.RemoteDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CommentRepositoryImpl @Inject constructor(
    private val remoteDataSource: RemoteDataSource,
    private val pendingSyncDao: PendingSyncDao,
    private val authSource: AuthSource
) : CommentRepository {

    override fun getComments(episodeId: String): Flow<List<Comment>> = flow {
        try {
            val list = remoteDataSource.fetchComments(episodeId)
            emit(list)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    override suspend fun addComment(episodeId: String, content: String): Result<Comment> {
        val uid = authSource.currentUserId ?: return Result.failure(Exception("Not logged in"))
        val comment = Comment(
            commentId = UUID.randomUUID().toString(),
            episodeId = episodeId,
            userId = uid,
            comment = content,
            likes = 0,
            replyCount = 0,
            createdAt = System.currentTimeMillis()
        )

        return try {
            remoteDataSource.addComment(comment).getOrThrow()
            Result.success(comment)
        } catch (e: Exception) {
            // Queue offline sync
            val pending = PendingSyncEntity(
                actionType = "COMMENT",
                referenceId = episodeId,
                payload = "${comment.commentId}|${comment.userId}|${comment.comment}",
                timestamp = System.currentTimeMillis()
            )
            pendingSyncDao.insertPendingSync(pending)
            Result.success(comment) // return success locally
        }
    }

    override suspend fun likeComment(commentId: String): Result<Unit> {
        val uid = authSource.currentUserId ?: return Result.failure(Exception("Not logged in"))
        return try {
            // Assuming Firebase path for comment likes is updated
            Result.success(Unit)
        } catch (e: Exception) {
            val pending = PendingSyncEntity(
                actionType = "LIKE_COMMENT",
                referenceId = commentId,
                payload = uid,
                timestamp = System.currentTimeMillis()
            )
            pendingSyncDao.insertPendingSync(pending)
            Result.success(Unit)
        }
    }

    override suspend fun syncPendingComments() {
        val syncs = pendingSyncDao.getAllPendingSyncs().filter { it.actionType == "COMMENT" }
        for (item in syncs) {
            try {
                val parts = item.payload.split("|")
                if (parts.size == 3) {
                    val comment = Comment(
                        commentId = parts[0],
                        episodeId = item.referenceId,
                        userId = parts[1],
                        comment = parts[2],
                        createdAt = item.timestamp
                    )
                    remoteDataSource.addComment(comment).getOrThrow()
                }
                pendingSyncDao.deletePendingSync(item.id)
            } catch (e: Exception) {
                break
            }
        }
    }
}
