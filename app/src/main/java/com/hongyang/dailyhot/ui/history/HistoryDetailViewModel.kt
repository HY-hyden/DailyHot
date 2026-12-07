package com.hongyang.dailyhot.ui.history

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.domain.model.HotSource
import com.hongyang.dailyhot.domain.repository.FavoriteRepository
import com.hongyang.dailyhot.domain.repository.HotlistRepository
import com.hongyang.dailyhot.ui.ranking.limitPerSource
import com.hongyang.dailyhot.ui.ranking.normalizedHeatScores
import com.hongyang.dailyhot.ui.ranking.sortByNormalizedHeat
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class HistoryDetailViewModel @Inject constructor(
    private val repository: HotlistRepository,
    private val favoriteRepository: FavoriteRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    val date: String = savedStateHandle.get<String>("date").orEmpty()
    private val selectedSource = MutableStateFlow<HotSource?>(null)

    val items: StateFlow<List<HotItemEntity>> = repository.observeItems(date)
        .map(::limitPerSource)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val filteredItems: StateFlow<List<HotItemEntity>> = combine(items, selectedSource) { values, source ->
        if (source == null) {
            sortByNormalizedHeat(values, normalizedHeatScores(values))
        } else {
            values.filter { it.source == source.name }.sortedBy { it.rank }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val favoriteKeys: StateFlow<Set<Pair<String, String>>> = favoriteRepository.observeFavorites()
        .map { favorites -> favorites.map { it.source to it.normalizedTitle }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    fun selectSource(source: HotSource?) {
        selectedSource.value = source
    }

    fun toggleFavorite(item: HotItemEntity) {
        viewModelScope.launch { favoriteRepository.toggle(item) }
    }
}