package com.azad.xchill.feature.favorite

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azad.xchill.core.common.UiState
import com.azad.xchill.core.domain.model.Series
import com.azad.xchill.core.domain.repository.SeriesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoriteViewModel @Inject constructor(
    private val seriesRepository: SeriesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Series>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Series>>> = _uiState.asStateFlow()

    init {
        loadBookmarks()
    }

    fun loadBookmarks() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            seriesRepository.getBookmarks()
                .catch { error ->
                    _uiState.value = UiState.Error(error.message ?: "Failed to load bookmarks")
                }
                .collect { list ->
                    if (list.isEmpty()) {
                        _uiState.value = UiState.Empty
                    } else {
                        _uiState.value = UiState.Success(list)
                    }
                }
        }
    }

    fun syncBookmarks() {
        viewModelScope.launch {
            seriesRepository.syncBookmarks()
            loadBookmarks()
        }
    }
}
