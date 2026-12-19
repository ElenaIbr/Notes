package com.example.notes.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notes.model.Note
import com.example.notes.repository.NoteRepository
import com.example.notes.utilits.IntentConstants
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal enum class SaveResult {
    CREATED,
    UPDATED,
    FAILED,
}

internal data class NoteState(
    val title: String = "",
    val body: String = "",
    val image: String? = null,
    val editing: Boolean = true,
    val saving: Boolean = false,
    val result: SaveResult? = null,
)

internal class NoteViewModel(
    private val repository: NoteRepository,
    private val saved: SavedStateHandle,
) : ViewModel() {
    // Activity extras seed the handle once. Subsequent recreations restore the draft.
    private val id: Int? = saved[IntentConstants.ID_KEY]
    private val current =
        MutableStateFlow(
            NoteState(
                title = saved[IntentConstants.TITLE_KEY] ?: "",
                body = saved[IntentConstants.DES_KEY] ?: "",
                image = saved.get<String>(IntentConstants.URI_KEY)?.takeUnless { it == "null" },
                editing = saved["editing"] ?: (id == null),
            )
        )
    val state = current.asStateFlow()

    fun edit() {
        saved["editing"] = true
        current.value = current.value.copy(editing = true)
    }

    fun changeTitle(input: String) {
        val title =
            input.replace("\n", "").replace("\r", "").take(20).dropLastWhile {
                it.isHighSurrogate()
            }
        if (input.length > 20 && current.value.title.length == 20) return
        saved[IntentConstants.TITLE_KEY] = title
        current.value = current.value.copy(title = title)
    }

    fun changeBody(body: String) {
        saved[IntentConstants.DES_KEY] = body
        current.value = current.value.copy(body = body)
    }

    fun changeImage(uri: String?) {
        saved[IntentConstants.URI_KEY] = uri
        current.value = current.value.copy(image = uri)
    }

    fun save() {
        val draft = current.value
        if (!draft.editing || draft.saving) return
        current.value = draft.copy(saving = true)
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.save(
                        Note(
                            id = id,
                            title = draft.title,
                            dec = draft.body,
                            time =
                                SimpleDateFormat("dd/MM kk:mm", Locale.getDefault()).format(Date()),
                            uri = draft.image ?: "null",
                        )
                    )
                }
                saved["editing"] = false
                current.value =
                    draft.copy(
                        editing = false,
                        result = if (id == null) SaveResult.CREATED else SaveResult.UPDATED,
                    )
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                current.value = draft.copy(result = SaveResult.FAILED)
            }
        }
    }

    fun resultShown() {
        current.value = current.value.copy(result = null)
    }
}
