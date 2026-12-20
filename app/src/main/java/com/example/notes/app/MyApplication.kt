package com.example.notes.app

import android.app.Application
import com.example.notes.repository.NoteRepository
import com.example.notes.repository.SQLiteNoteRepository

class MyApplication : Application() {
    internal val noteSaves = NoteSaveQueue()
    val noteRepository: NoteRepository by lazy { SQLiteNoteRepository(this) }
}
