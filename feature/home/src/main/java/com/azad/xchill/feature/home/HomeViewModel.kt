package com.azad.xchill.feature.home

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

data class HomeData(
    val carouselItems: List<Series> = emptyList(),
    val funnySeries: List<Series> = emptyList(),
    val loveStorySeries: List<Series> = emptyList(),
    val educationalSeries: List<Series> = emptyList(),
    val trendingSeries: List<Series> = emptyList(),
    val popularSeries: List<Series> = emptyList()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val seriesRepository: SeriesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<HomeData>>(UiState.Loading)
    val uiState: StateFlow<UiState<HomeData>> = _uiState.asStateFlow()

    init {
        loadHomeData()
    }

    fun loadHomeData() {
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            seriesRepository.getSeriesList()
                .catch { error ->
                    _uiState.value = UiState.Error(error.message ?: "Failed to load home data")
                }
                .collect { list ->
                    if (list.isEmpty()) {
                        _uiState.value = UiState.Empty
                    } else {
                        val carousel = list.take(5)
                        val funny = list.filter { it.genre.contains("Comedy") || it.genre.contains("Funny") }
                        val love = list.filter { it.genre.contains("Romance") || it.genre.contains("Love Story") }
                        val edu = list.filter { it.genre.contains("Educational") || it.genre.contains("Science") }
                        val trending = list.sortedByDescending { it.totalViews }.take(6)
                        val popular = list.sortedByDescending { it.rating }.take(6)

                        _uiState.value = UiState.Success(
                            HomeData(
                                carouselItems = carousel,
                                funnySeries = funny,
                                loveStorySeries = love,
                                educationalSeries = edu,
                                trendingSeries = trending,
                                popularSeries = popular
                            )
                        )
                    }
                }
        }
    }
}
