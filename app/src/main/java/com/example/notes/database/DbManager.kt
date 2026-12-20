package com.example.notes.database

import android.content.ContentValues
import android.provider.BaseColumns
import com.example.notes.model.Note

internal class DbManager(private val helper: DbHelper) {
    private val byId = "${BaseColumns._ID} = ?"

    fun insert(note: Note): Int =
        helper.writableDatabase.insertOrThrow(DbClass.TABLE_NAME, null, note.values()).toInt()

    fun update(id: Int, note: Note) {
        helper.writableDatabase.update(
            DbClass.TABLE_NAME,
            note.values(),
            byId,
            arrayOf(id.toString()),
        )
    }

    fun delete(id: Int) {
        helper.writableDatabase.delete(DbClass.TABLE_NAME, byId, arrayOf(id.toString()))
    }

    private fun Note.values() =
        ContentValues().apply {
            put(DbClass.COLUMN_NAME_TITLE, title)
            put(DbClass.COLUMN_NAME_CONTENT, dec)
            put(DbClass.COLUMN_TIME, time)
            put(DbClass.COLUMN_URI, uri)
        }

    fun query(title: String): List<Note> {
        return helper.readableDatabase
            .query(
                DbClass.TABLE_NAME,
                null,
                "${DbClass.COLUMN_NAME_TITLE} LIKE ?",
                arrayOf("%$title%"),
                null,
                null,
                null,
            )
            .use { cursor ->
                val idIndex = cursor.getColumnIndexOrThrow(BaseColumns._ID)
                val titleIndex = cursor.getColumnIndexOrThrow(DbClass.COLUMN_NAME_TITLE)
                val contentIndex = cursor.getColumnIndexOrThrow(DbClass.COLUMN_NAME_CONTENT)
                val timeIndex = cursor.getColumnIndexOrThrow(DbClass.COLUMN_TIME)
                val uriIndex = cursor.getColumnIndexOrThrow(DbClass.COLUMN_URI)
                val dogIndex = cursor.getColumnIndexOrThrow(DbClass.COLUMN_DOG_RES)
                buildList {
                    while (cursor.moveToNext()) {
                        add(
                            Note(
                                id = cursor.getInt(idIndex),
                                title = cursor.getString(titleIndex),
                                dec = cursor.getString(contentIndex).toString(),
                                time = cursor.getString(timeIndex).orEmpty(),
                                uri = cursor.getString(uriIndex) ?: "null",
                                dog = cursor.getInt(dogIndex),
                            )
                        )
                    }
                }
            }
    }
}
