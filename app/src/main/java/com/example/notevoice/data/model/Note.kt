package com.example.notevoice.data.model

data class Note(
    val id: Long = System.currentTimeMillis(),
    val category: String,
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class BackupData(
    val version: Int = 1,
    val exportDate: Long = System.currentTimeMillis(),
    val notes: List<Note>,
    val appName: String = "VoiceNotes"
)