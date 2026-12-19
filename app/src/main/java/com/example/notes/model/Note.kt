package com.example.notes.model

data class Note(
    val title: String,
    val dec: String,
    val time: String,
    val uri: String,
    val id: Int? = null,
    val dog: Int = 0,
)
