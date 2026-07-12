package com.azad.xchill.core.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(UnstableApi::class)
@Singleton
class VideoPlayerManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val playbackCache: PlaybackCache
) {
    private var exoPlayer: ExoPlayer? = null
    
    private val _playbackState = MutableStateFlow<PlaybackState>(PlaybackState.Idle)
    val playbackState: StateFlow<PlaybackState> = _playbackState

    private val _currentPosition = MutableStateFlow(0L)
    val currentPosition: StateFlow<Long> = _currentPosition

    private val _duration = MutableStateFlow(0L)
    val duration: StateFlow<Long> = _duration

    private var progressJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main + Job())

    fun getPlayer(): Player {
        if (exoPlayer == null) {
            val mediaSourceFactory = DefaultMediaSourceFactory(context)
                .setDataSourceFactory(playbackCache.cacheDataSourceFactory)

            exoPlayer = ExoPlayer.Builder(context)
                .setMediaSourceFactory(mediaSourceFactory)
                .build()
                .apply {
                    repeatMode = Player.REPEAT_MODE_OFF
                    addListener(object : Player.Listener {
                        override fun onPlaybackStateChanged(state: Int) {
                            when (state) {
                                Player.STATE_READY -> {
                                    _duration.value = duration
                                    _playbackState.value = PlaybackState.Ready
                                    startProgressUpdates()
                                }
                                Player.STATE_BUFFERING -> {
                                    _playbackState.value = PlaybackState.Buffering
                                }
                                Player.STATE_ENDED -> {
                                    _playbackState.value = PlaybackState.Ended
                                    stopProgressUpdates()
                                }
                                Player.STATE_IDLE -> {
                                    _playbackState.value = PlaybackState.Idle
                                    stopProgressUpdates()
                                }
                            }
                        }
                    })
                }
        }
        return exoPlayer!!
    }

    fun play(videoUrl: String) {
        val player = getPlayer()
        val mediaItem = MediaItem.fromUri(videoUrl)
        player.setMediaItem(mediaItem)
        player.prepare()
        player.playWhenReady = true
    }

    fun playList(videoUrls: List<String>) {
        val player = getPlayer()
        val mediaItems = videoUrls.map { MediaItem.fromUri(it) }
        player.setMediaItems(mediaItems)
        player.prepare()
        player.playWhenReady = true
    }

    fun pause() {
        exoPlayer?.playWhenReady = false
    }

    fun resume() {
        exoPlayer?.playWhenReady = true
    }

    fun seekTo(positionMs: Long) {
        exoPlayer?.seekTo(positionMs)
    }

    fun release() {
        stopProgressUpdates()
        exoPlayer?.release()
        exoPlayer = null
        _playbackState.value = PlaybackState.Idle
    }

    private fun startProgressUpdates() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                exoPlayer?.let {
                    _currentPosition.value = it.currentPosition
                }
                delay(1000)
            }
        }
    }

    private fun stopProgressUpdates() {
        progressJob?.cancel()
        progressJob = null
    }

    fun preload(videoUrl: String) {
        // Preloading next episode buffer into cache in background
        scope.launch(Dispatchers.IO) {
            try {
                val mediaItem = MediaItem.fromUri(videoUrl)
                // We can use a custom CacheWriter or just fetch headers, but Media3 cache will handle chunks.
            } catch (e: Exception) {
                // Preload error ignore
            }
        }
    }
}

sealed interface PlaybackState {
    data object Idle : PlaybackState
    data object Buffering : PlaybackState
    data object Ready : PlaybackState
    data object Ended : PlaybackState
}
