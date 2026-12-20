package com.example.notes.repository

import android.content.Context
import com.example.notes.database.DbHelper
import com.example.notes.database.DbManager
import com.example.notes.model.Note

internal class SQLiteNoteRepository(helper: DbHelper) : NoteRepository {
    constructor(context: Context) : this(DbHelper(context.applicationContext))

    private val source = DbManager(helper)

    override fun notes(title: String): List<Note> = source.query(title).asReversed()

    override fun save(note: Note): Int {
        val id = note.id ?: return source.insert(note)
        source.update(id, note)
        return id
    }

    override fun delete(id: Int) = source.delete(id)
}
