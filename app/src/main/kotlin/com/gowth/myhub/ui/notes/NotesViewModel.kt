package com.gowth.myhub.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.gowth.myhub.data.model.Note
import com.gowth.myhub.data.repository.NoteRepository
import com.gowth.myhub.data.repository.TaskRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NotesUiState(
    val notes: List<Note> = emptyList(),
    val pinnedNotes: List<Note> = emptyList(),
    val otherNotes: List<Note> = emptyList(),
    val totalCount: Int = 0,
    val searchQuery: String = "",
    val selectedColorTag: Int? = null,
    val isLoading: Boolean = false,
    val lastDeletedNote: Note? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModel(
    private val noteRepository: NoteRepository,
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedColorTag = MutableStateFlow<Int?>(null)
    private val _lastDeletedNote = MutableStateFlow<Note?>(null)

    val uiState: StateFlow<NotesUiState> = combine(
        _searchQuery.flatMapLatest { query ->
            noteRepository.searchNotes(query)
        },
        _searchQuery,
        _selectedColorTag,
        _lastDeletedNote
    ) { allNotes, query, colorTag, lastDeleted ->
        val filtered = if (colorTag != null) {
            allNotes.filter { it.colorTag == colorTag }
        } else {
            allNotes
        }

        val pinned = filtered.filter { it.isPinned }
        val other = filtered.filter { !it.isPinned }

        NotesUiState(
            notes = filtered,
            pinnedNotes = pinned,
            otherNotes = other,
            totalCount = allNotes.size,
            searchQuery = query,
            selectedColorTag = colorTag,
            isLoading = false,
            lastDeletedNote = lastDeleted
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NotesUiState(isLoading = true)
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setColorTag(colorTag: Int?) {
        _selectedColorTag.value = colorTag
    }

    fun addNote(title: String, body: String, colorTag: Int, isPinned: Boolean) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            noteRepository.insertNote(
                Note(
                    title = title.trim(),
                    body = body.trim(),
                    colorTag = colorTag,
                    isPinned = isPinned,
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
    }

    fun updateNote(note: Note) {
        viewModelScope.launch {
            noteRepository.updateNote(note.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    fun togglePin(note: Note) {
        viewModelScope.launch {
            noteRepository.togglePin(note)
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            _lastDeletedNote.value = note
            noteRepository.deleteNote(note)
        }
    }

    fun undoDelete() {
        val note = _lastDeletedNote.value ?: return
        viewModelScope.launch {
            noteRepository.insertNote(note)
            _lastDeletedNote.value = null
        }
    }

    fun clearUndo() {
        _lastDeletedNote.value = null
    }

    fun convertNoteToTask(note: Note, dueTime: Long? = null) {
        viewModelScope.launch {
            taskRepository.addTask(
                title = note.title.ifBlank { note.body.take(30) },
                notes = note.body,
                dueTime = dueTime
            )
        }
    }

    companion object {
        fun provideFactory(
            noteRepository: NoteRepository,
            taskRepository: TaskRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return NotesViewModel(noteRepository, taskRepository) as T
            }
        }
    }
}
