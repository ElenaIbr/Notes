package com.example.notes.repository

import com.example.notes.model.Note

interface NoteRepository {
    fun notes(title: String = ""): List<Note>

    /** Returns the persisted row ID for both inserts and updates. */
    fun save(note: Note): Int

    fun delete(id: Int)
}
