package com.hongyang.dailyhot.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.data.settings.FollowKeywordRepository
import com.hongyang.dailyhot.domain.model.HistoryDateSummary
import com.hongyang.dailyhot.domain.model.HistorySearchResult
import com.hongyang.dailyhot.domain.model.HotSource
import com.hongyang.dailyhot.domain.repository.FavoriteRepository
import com.hongyang.dailyhot.domain.repository.HotlistRepository
import com.hongyang.dailyhot.domain.usecase.aggregateHistorySearchResults
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HistoryUiState(
    val dates: List<HistoryDateSummary> = emptyList(),
    val query: String = "",
    val selectedSource: HotSource? = null,
    val searchResults: List<HistorySearchResult> = emptyList(),
    val favoriteKeys: Set<Pair<String, String>> = emptySet(),
    val followedKeywords: List<String> = emptyList()
) {
    val isSearching: Boolean get() = query.isNotBlank()
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: HotlistRepository,
    private val favoriteRepository: FavoriteRepository,
    followKeywordRepository: FollowKeywordRepository
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val selectedSource = MutableStateFlow<HotSource?>(null)

    private val dates = repository.observeHistoryDates().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    private val results = query
        .debounce { if (it.isBlank()) 0L else 300L }
        .distinctUntilChanged()
        .flatMapLatest { text ->
            if (text.isBlank()) flowOf(emptyList()) else repository.searchItems(text)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val favoriteKeys = favoriteRepository.observeFavorites()
        .map { favorites -> favorites.map { it.source to it.normalizedTitle }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    private val followedKeywords = followKeywordRepository.keywords.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    private val userState = combine(favoriteKeys, followedKeywords) { favorites, keywords ->
        favorites to keywords
    }

    val state: StateFlow<HistoryUiState> = combine(
        dates,
        query,
        results,
        selectedSource,
        userState
    ) { dates, text, results, source, user ->
        val aggregated = aggregateHistorySearchResults(results)
        HistoryUiState(
            dates = dates,
            query = text,
            selectedSource = source,
            searchResults = if (source == null) aggregated else aggregated.filter { it.source == source.name },
            favoriteKeys = user.first,
            followedKeywords = user.second
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun setQuery(value: String) {
        query.value = value
    }

    fun clearSearch() {
        query.value = ""
        selectedSource.value = null
    }

    fun selectSource(source: HotSource?) {
        selectedSource.value = source
    }

    fun toggleFavorite(item: HotItemEntity) {
        viewModelScope.launch { favoriteRepository.toggle(item) }
    }
}