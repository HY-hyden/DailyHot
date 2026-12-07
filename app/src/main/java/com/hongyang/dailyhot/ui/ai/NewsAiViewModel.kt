package com.hongyang.dailyhot.ui.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.domain.usecase.GenerateSummaryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class NewsAiUiState(
    val item: HotItemEntity? = null,
    val answer: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class NewsAiViewModel @Inject constructor(
    private val generateSummary: GenerateSummaryUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(NewsAiUiState())
    val state: StateFlow<NewsAiUiState> = _state

    fun summarize(item: HotItemEntity) {
        _state.value = NewsAiUiState(item = item, isLoading = true)
        viewModelScope.launch {
            generateSummary(item).fold(
                onSuccess = { answer -> _state.value = _state.value.copy(answer = answer, isLoading = false) },
                onFailure = { error -> _state.value = _state.value.copy(error = error.message, isLoading = false) }
            )
        }
    }

    fun dismiss() {
        _state.value = NewsAiUiState()
    }
}