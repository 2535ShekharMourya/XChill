package com.azad.xchill.feature.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azad.xchill.core.common.UiState
import com.azad.xchill.core.domain.model.Episode
import com.azad.xchill.core.domain.repository.PlaybackRepository
import com.azad.xchill.core.domain.repository.SeriesRepository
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
    val playerManager: VideoPlayerManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Episode>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Episode>>> = _uiState.asStateFlow()

    private val _currentEpisode = MutableStateFlow<Episode?>(null)
    val currentEpisode: StateFlow<Episode?> = _currentEpisode.asStateFlow()

    fun loadEpisodes(seriesId: String) {
        _uiState.value = UiState.Loading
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
                        // Start playing first episode by default
                        playEpisode(list.first())
                    }
                }
        }
    }

    fun playEpisode(episode: Episode) {
        _currentEpisode.value = episode
        playerManager.play(episode.videoUrl)
        
        // Cache next episode in background
        viewModelScope.launch {
            // Preload next episode if exists
            val episodes = (uiState.value as? UiState.Success)?.data ?: return@launch
            val currentIndex = episodes.indexOf(episode)
            if (currentIndex != -1 && currentIndex + 1 < episodes.size) {
                playerManager.preload(episodes[currentIndex + 1].videoUrl)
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
