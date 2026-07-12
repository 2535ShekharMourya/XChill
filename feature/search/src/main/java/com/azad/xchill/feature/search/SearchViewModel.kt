package com.azad.xchill.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.azad.xchill.core.database.dao.RecentSearchDao
import com.azad.xchill.core.database.entity.RecentSearchEntity
import com.azad.xchill.core.domain.model.Series
import com.azad.xchill.core.domain.repository.SeriesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val seriesRepository: SeriesRepository,
    private val recentSearchDao: RecentSearchDao
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    // 500ms Debounce search input
    val searchResults: Flow<PagingData<Series>> = _query
        .debounce(500)
        .distinctUntilChanged()
        .flatMapLatest { q ->
            if (q.isBlank()) {
                flowOf(PagingData.empty())
            } else {
                seriesRepository.getSeriesPagingData(null, q)
            }
        }
        .cachedIn(viewModelScope)

    val recentSearches: StateFlow<List<RecentSearchEntity>> = recentSearchDao.getRecentSearches()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onQueryChanged(newQuery: String) {
        _query.value = newQuery
    }

    fun onSearchTriggered(searchQuery: String) {
        _query.value = searchQuery
        if (searchQuery.isNotBlank()) {
            viewModelScope.launch {
                recentSearchDao.insertSearch(
                    RecentSearchEntity(
                        query = searchQuery,
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    fun deleteRecentSearch(searchQuery: String) {
        viewModelScope.launch {
            recentSearchDao.deleteSearch(searchQuery)
        }
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            recentSearchDao.clearHistory()
        }
    }
}
