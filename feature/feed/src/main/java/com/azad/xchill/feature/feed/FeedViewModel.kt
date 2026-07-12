package com.azad.xchill.feature.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azad.xchill.core.common.UiState
import com.azad.xchill.core.domain.model.Comment
import com.azad.xchill.core.domain.model.Episode
import com.azad.xchill.core.domain.repository.CommentRepository
import com.azad.xchill.core.domain.repository.PlaybackRepository
import com.azad.xchill.core.domain.repository.SeriesRepository
import com.azad.xchill.core.network.auth.AuthSource
import com.azad.xchill.core.network.db.RemoteDataSource
import com.azad.xchill.core.player.VideoPlayerManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val seriesRepository: SeriesRepository,
    private val playbackRepository: PlaybackRepository,
    private val commentRepository: CommentRepository,
    private val authSource: AuthSource,
    private val remoteDataSource: RemoteDataSource,
    val playerManager: VideoPlayerManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Episode>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Episode>>> = _uiState.asStateFlow()

    private val _currentEpisode = MutableStateFlow<Episode?>(null)
    val currentEpisode: StateFlow<Episode?> = _currentEpisode.asStateFlow()

    // Comments State
    private val _comments = MutableStateFlow<List<Comment>>(emptyList())
    val comments: StateFlow<List<Comment>> = _comments.asStateFlow()

    // Like & Bookmark States
    private val _likedEpisodes = MutableStateFlow<Set<String>>(emptySet())
    val likedEpisodes: StateFlow<Set<String>> = _likedEpisodes.asStateFlow()

    private val _isBookmarked = MutableStateFlow(false)
    val isBookmarked: StateFlow<Boolean> = _isBookmarked.asStateFlow()

    // Dynamic Counts
    private val _likeCounts = MutableStateFlow<Map<String, Long>>(emptyMap())
    val likeCounts: StateFlow<Map<String, Long>> = _likeCounts.asStateFlow()

    private val _commentCounts = MutableStateFlow<Map<String, Long>>(emptyMap())
    val commentCounts: StateFlow<Map<String, Long>> = _commentCounts.asStateFlow()

    fun loadEpisodes(seriesId: String) {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            // Load user liked episodes
            authSource.currentUserId?.let { uid ->
                try {
                    val remoteLikes = remoteDataSource.fetchLikes(uid)
                    _likedEpisodes.value = remoteLikes.toSet()
                } catch (e: Exception) {
                    // Fallback
                }
            }

            // Load bookmark status for the series
            seriesRepository.getBookmarks().collect { bookmarks ->
                _isBookmarked.value = bookmarks.any { it.seriesId == seriesId }
            }
        }

        viewModelScope.launch {
            seriesRepository.getEpisodesForSeries(seriesId)
                .catch { error ->
                    _uiState.value = UiState.Error(error.message ?: "Failed to load episodes")
                }
                .collect { list ->
                    if (list.isEmpty()) {
                        _uiState.value = UiState.Empty
                    } else {
                        _uiState.value = UiState.Success(list)
                        // Prepopulate default counts
                        val initialLikes = list.associate { it.episodeId to it.likes }
                        val initialComments = list.associate { it.episodeId to it.comments }
                        _likeCounts.value = initialLikes
                        _commentCounts.value = initialComments

                        // Play first episode by default
                        playEpisode(list.first())
                    }
                }
        }
    }

    fun playEpisode(episode: Episode) {
        _currentEpisode.value = episode
        playerManager.play(episode.videoUrl)
        
        // Fetch comments for this episode
        loadComments(episode.episodeId)

        // Cache next episode in background
        viewModelScope.launch {
            val episodes = (uiState.value as? UiState.Success)?.data ?: return@launch
            val currentIndex = episodes.indexOf(episode)
            if (currentIndex != -1 && currentIndex + 1 < episodes.size) {
                playerManager.preload(episodes[currentIndex + 1].videoUrl)
            }
        }
    }

    fun toggleLike(episode: Episode) {
        val episodeId = episode.episodeId
        val isLiked = _likedEpisodes.value.contains(episodeId)
        val newLikedState = !isLiked

        // Update liked status set
        val currentSet = _likedEpisodes.value.toMutableSet()
        if (newLikedState) currentSet.add(episodeId) else currentSet.remove(episodeId)
        _likedEpisodes.value = currentSet

        // Update counts map
        val currentCount = _likeCounts.value[episodeId] ?: episode.likes
        val newCount = if (newLikedState) currentCount + 1 else maxOf(0, currentCount - 1)
        _likeCounts.value = _likeCounts.value.toMutableMap().apply { put(episodeId, newCount) }

        viewModelScope.launch {
            playbackRepository.likeEpisode(episodeId, newLikedState)
        }
    }

    fun toggleBookmark(seriesId: String) {
        val newBookmarked = !_isBookmarked.value
        _isBookmarked.value = newBookmarked
        viewModelScope.launch {
            seriesRepository.toggleBookmark(seriesId, newBookmarked)
        }
    }

    fun loadComments(episodeId: String) {
        viewModelScope.launch {
            commentRepository.getComments(episodeId)
                .catch { _comments.value = emptyList() }
                .collect { list ->
                    _comments.value = list
                    _commentCounts.value = _commentCounts.value.toMutableMap().apply {
                        put(episodeId, list.size.toLong())
                    }
                }
        }
    }

    fun addComment(episodeId: String, content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            val result = commentRepository.addComment(episodeId, content)
            if (result.isSuccess) {
                // Reload comment list
                loadComments(episodeId)
            }
        }
    }

    fun saveProgress(watchedSeconds: Long, totalDuration: Long) {
        val episode = _currentEpisode.value ?: return
        viewModelScope.launch {
            playbackRepository.savePlaybackProgress(
                episodeId = episode.episodeId,
                seriesId = episode.seriesId,
                watchedSeconds = watchedSeconds,
                totalDuration = totalDuration
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        playerManager.release()
    }
}
