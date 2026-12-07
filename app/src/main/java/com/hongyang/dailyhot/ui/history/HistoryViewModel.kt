package com.hongyang.dailyhot.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.data.local.entity.SourceStatusEntity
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
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: HotlistRepository,
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {
    val dates: StateFlow<List<String>> = repository.observeDates().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    private val selectedDateState = MutableStateFlow<String?>(null)
    val selectedDate: StateFlow<String?> = selectedDateState
    private val selectedSource = MutableStateFlow<HotSource?>(null)

    val items: StateFlow<List<HotItemEntity>> = selectedDateState
        .flatMapLatest { date -> if (date == null) flowOf(emptyList()) else repository.observeItems(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val statuses: StateFlow<List<SourceStatusEntity>> = selectedDateState
        .flatMapLatest { date -> if (date == null) flowOf(emptyList()) else repository.observeStatuses(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val filteredItems: StateFlow<List<HotItemEntity>> = combine(items, selectedSource) { values, source ->
        val limitedItems = limitPerSource(values)
        if (source == null) {
            sortByNormalizedHeat(limitedItems, normalizedHeatScores(limitedItems))
        } else {
            limitedItems.filter { it.source == source.name }.sortedBy { it.rank }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val favoriteKeys: StateFlow<Set<Pair<String, String>>> = favoriteRepository.observeFavorites()
        .map { favorites -> favorites.map { it.source to it.normalizedTitle }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    init {
        viewModelScope.launch {
            repository.observeDates().collect { available ->
                if (selectedDateState.value == null && available.isNotEmpty()) {
                    selectedDateState.value = available.first()
                }
            }
        }
    }

    fun selectDate(date: String) {
        selectedDateState.value = date
    }

    fun selectSource(source: HotSource?) {
        selectedSource.value = source
    }

    fun toggleFavorite(item: HotItemEntity) {
        viewModelScope.launch { favoriteRepository.toggle(item) }
    }
}