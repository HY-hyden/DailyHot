package com.hongyang.dailyhot.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hongyang.dailyhot.data.local.entity.FavoriteEntity
import com.hongyang.dailyhot.domain.model.HotSource
import com.hongyang.dailyhot.domain.repository.FavoriteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val favorites: List<FavoriteEntity> = emptyList(),
    val query: String = "",
    val selectedSource: HotSource? = null
)

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val repository: FavoriteRepository
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val selectedSource = MutableStateFlow<HotSource?>(null)

    val state: StateFlow<FavoritesUiState> = combine(
        repository.observeFavorites(),
        query,
        selectedSource
    ) { favorites, text, source ->
        val filtered = favorites.filter { favorite ->
            val matchesSource = source == null || favorite.source == source.name
            val matchesQuery = text.isBlank() ||
                favorite.title.contains(text, ignoreCase = true) ||
                favorite.note.contains(text, ignoreCase = true)
            matchesSource && matchesQuery
        }
        FavoritesUiState(filtered, text, source)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavoritesUiState())

    fun setQuery(value: String) {
        query.value = value
    }

    fun selectSource(source: HotSource?) {
        selectedSource.value = source
    }

    fun setNote(id: Long, note: String) {
        viewModelScope.launch { repository.setNote(id, note) }
    }

    fun remove(id: Long) {
        viewModelScope.launch { repository.remove(id) }
    }
}