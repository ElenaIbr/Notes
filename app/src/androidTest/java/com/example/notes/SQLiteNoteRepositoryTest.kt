package com.example.notes

import androidx.test.platform.app.InstrumentationRegistry
import com.example.notes.database.DbHelper
import com.example.notes.model.Note
import com.example.notes.repository.SQLiteNoteRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class SQLiteNoteRepositoryTest {
    @Test
    fun editAndDeletePreserveAttachmentsAndOtherRows() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        DbHelper(context, name = null).use { helper ->
            val repository = SQLiteNoteRepository(helper)
            helper.writableDatabase.execSQL(
                "INSERT INTO my_table (_id, title, content, time, uri, dog) VALUES (?, ?, ?, ?, ?, ?)",
                arrayOf(42, "Sam's trip", "old", "yesterday", "content://photos/1", 7),
            )
            val original = Note("Sam's trip", "old", "yesterday", "content://photos/1", 42, 7)
            val other = Note("Other", "trip", "today", "null")
            repository.save(other)
            assertEquals(listOf("Other", "Sam's trip"), repository.notes().map { it.title })
            assertEquals(listOf(original), repository.notes("M'S"))
            val edited = original.copy(dec = "updated", time = "today")
            repository.save(edited)
            assertEquals(listOf(edited), repository.notes("trip"))
            repository.delete(42)
            assertEquals(other.copy(id = 43), repository.notes().single())
        }
    }
}
