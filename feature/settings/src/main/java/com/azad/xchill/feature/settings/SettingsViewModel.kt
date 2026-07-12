package com.azad.xchill.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azad.xchill.core.player.PlaybackCache
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val playbackCache: PlaybackCache
) : ViewModel() {

    private val _eventFlow = MutableSharedFlow<SettingsEvent>()
    val eventFlow: SharedFlow<SettingsEvent> = _eventFlow.asSharedFlow()

    fun clearVideoCache() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Media3 SimpleCache clearing
                val keys = playbackCache.simpleCache.keys
                for (key in keys) {
                    playbackCache.simpleCache.removeResource(key)
                }
                _eventFlow.emit(SettingsEvent.ShowSnackbar("Video cache cleared successfully!"))
            } catch (e: Exception) {
                _eventFlow.emit(SettingsEvent.ShowSnackbar("Failed to clear cache: ${e.message}"))
            }
        }
    }
}

sealed interface SettingsEvent {
    data class ShowSnackbar(val message: String) : SettingsEvent
}
