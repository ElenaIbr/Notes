package com.example.notes.repository

import com.example.notes.model.Note

interface NoteRepository {
    fun notes(title: String = ""): List<Note>

    fun save(note: Note)

    fun delete(id: Int)
}
