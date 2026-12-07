package com.hongyang.dailyhot.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hongyang.dailyhot.data.local.entity.HotItemEntity
import com.hongyang.dailyhot.data.local.entity.NewsNoteEntity
import com.hongyang.dailyhot.domain.model.HotSource
import com.hongyang.dailyhot.domain.repository.NewsNoteRepository
import com.hongyang.dailyhot.domain.util.parseNoteTags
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
    val selectedSource: HotSource? = null,
    val selectedTag: String? = null,
    val availableTags: List<String> = emptyList()
)

@HiltViewModel
class NotesViewModel @Inject constructor(
    private val repository: NewsNoteRepository
) : ViewModel() {
    private val query = MutableStateFlow("")
    private val selectedSource = MutableStateFlow<HotSource?>(null)
    private val selectedTag = MutableStateFlow<String?>(null)

    val state: StateFlow<NotesUiState> = combine(
        repository.observeAll(),
        query,
        selectedSource,
        selectedTag
    ) { allNotes, text, source, tag ->
        val filtered = allNotes.filter { note ->
            val noteTags = parseNoteTags(note.tags)
            val matchesSource = source == null || note.source == source.name
            val matchesTag = tag == null || tag in noteTags
            val matchesText = text.isBlank() ||
                note.title.contains(text, ignoreCase = true) ||
                note.content.contains(text, ignoreCase = true) ||
                note.tags.contains(text, ignoreCase = true)
            matchesSource && matchesTag && matchesText
        }
        NotesUiState(
            allNotes = allNotes,
            notes = filtered,
            query = text,
            selectedSource = source,
            selectedTag = tag,
            availableTags = allNotes.flatMap { parseNoteTags(it.tags) }.distinct().sorted()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NotesUiState())

    fun setQuery(value: String) {
        query.value = value
    }

    fun selectSource(source: HotSource?) {
        selectedSource.value = source
    }

    fun selectTag(tag: String?) {
        selectedTag.value = tag
    }

    fun saveThought(item: HotItemEntity, content: String) {
        viewModelScope.launch { repository.save(item, content) }
    }

    fun updateNote(note: NewsNoteEntity, content: String, tags: List<String>) {
        viewModelScope.launch { repository.update(note, content, tags) }
    }

    fun remove(note: NewsNoteEntity) {
        viewModelScope.launch { repository.remove(note) }
    }
}