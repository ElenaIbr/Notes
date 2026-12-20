package com.example.notes.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

internal class DbHelper(context: Context, name: String? = DbClass.DATABASE_NAME) :
    SQLiteOpenHelper(context, name, null, DbClass.DATABASE_VERSION) {
    override fun onCreate(db: SQLiteDatabase?) {
        db?.execSQL(DbClass.SQL_CREATE_TABLE)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL(DbClass.SQL_DELETE_TABLE)
        onCreate(db)
    }
}
