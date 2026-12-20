package com.example.notes.ui.notelist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notes.model.Note
import com.example.notes.repository.NoteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal data class NoteListState(
    val query: String = "",
    val notes: List<Note> = emptyList(),
    val pendingDelete: Int? = null,
    val deleted: Boolean = false,
)

internal class NoteListViewModel(private val repository: NoteRepository) : ViewModel() {
    private val current = MutableStateFlow(NoteListState())
    val state = current.asStateFlow()
    private var load: Job? = null

    fun search(query: String) {
        current.value = current.value.copy(query = query)
        load?.cancel()
        load =
            viewModelScope.launch {
                val notes = withContext(Dispatchers.IO) { repository.notes(query) }
                current.value = current.value.copy(notes = notes)
            }
    }

    fun requestDelete(id: Int?) {
        current.value = current.value.copy(pendingDelete = id)
    }

    fun confirmDelete() {
        val id = current.value.pendingDelete ?: return
        requestDelete(null)
        viewModelScope.launch {
            withContext(Dispatchers.IO) { repository.delete(id) }
            search(current.value.query)
            current.value = current.value.copy(deleted = true)
        }
    }

    fun messageShown() {
        current.value = current.value.copy(deleted = false)
    }
}
