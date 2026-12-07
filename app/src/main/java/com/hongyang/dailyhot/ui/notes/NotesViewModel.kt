package com.hongyang.dailyhot.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.data.local.entity.NewsNoteEntity
import com.hongyang.dailyhot.domain.model.HotSource
import com.hongyang.dailyhot.domain.repository.NewsNoteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NotesUiState(
    val allNotes: List<NewsNoteEntity> = emptyList(),
    val notes: List<NewsNoteEntity> = emptyList(),
    val query: String = "",
    val selectedSource: HotSource? = null
)

@HiltViewModel
class NotesViewModel @Inject constructor(
    private val repository: NewsNoteRepository
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val selectedSource = MutableStateFlow<HotSource?>(null)

    val state: StateFlow<NotesUiState> = combine(
        repository.observeAll(),
        query,
        selectedSource
    ) { allNotes, text, source ->
        val filtered = allNotes.filter { note ->
            val matchesSource = source == null || note.source == source.name
            val matchesText = text.isBlank() ||
                note.title.contains(text, ignoreCase = true) ||
                note.content.contains(text, ignoreCase = true)
            matchesSource && matchesText
        }
        NotesUiState(
            allNotes = allNotes,
            notes = filtered,
            query = text,
            selectedSource = source
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NotesUiState())

    fun setQuery(value: String) {
        query.value = value
    }

    fun selectSource(source: HotSource?) {
        selectedSource.value = source
    }

    fun saveThought(item: HotItemEntity, content: String) {
        viewModelScope.launch { repository.save(item, content) }
    }

    fun updateNote(note: NewsNoteEntity, content: String) {
        viewModelScope.launch { repository.update(note, content) }
    }

    fun remove(note: NewsNoteEntity) {
        viewModelScope.launch { repository.remove(note) }
    }
}