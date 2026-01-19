package com.example.notesapp.model

data class Note(
    var id: String = "",
    val title: String = "",
    val content: String = "",
    val color: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)
