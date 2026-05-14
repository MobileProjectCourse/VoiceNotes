package com.example.notevoice.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.notevoice.data.model.BackupData
import com.example.notevoice.data.model.Note
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken

class NotesRepository(private val context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("notes_prefs", Context.MODE_PRIVATE)
    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    // Загрузить все заметки
    fun loadNotes(): List<Note> {
        return try {
            val json = prefs.getString("notes", "[]") ?: "[]"
            val type = object : TypeToken<List<Note>>() {}.type
            gson.fromJson(json, type)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // Сохранить все заметки
    private fun saveNotes(notes: List<Note>) {
        val json = gson.toJson(notes)
        prefs.edit().putString("notes", json).apply()
    }

    // Добавить заметку
    fun addNote(note: Note): List<Note> {
        val current = loadNotes().toMutableList()
        current.add(0, note)
        saveNotes(current)
        return current
    }

    // Обновить заметку
    fun updateNote(note: Note): List<Note> {
        val current = loadNotes().toMutableList()
        val index = current.indexOfFirst { it.id == note.id }
        if (index != -1) {
            current[index] = note
            saveNotes(current)
        }
        return current
    }

    // Удалить заметку
    fun deleteNote(noteId: Long): List<Note> {
        val current = loadNotes().toMutableList()
        current.removeAll { it.id == noteId }
        saveNotes(current)
        return current
    }

    // Экспорт в JSON (с метаданными)
    fun exportToJson(): String {
        val backupData = BackupData(
            notes = loadNotes(),
            exportDate = System.currentTimeMillis()
        )
        return gson.toJson(backupData)
    }

    // Экспорт только заметок (простой формат)
    fun exportNotesOnly(): String {
        return gson.toJson(loadNotes())
    }

    // Импорт из JSON (полный бэкап)
    fun importFromJson(jsonString: String): List<Note> {
        return try {
            // Пробуем импортировать с метаданными
            val backupData = gson.fromJson(jsonString, BackupData::class.java)
            backupData.notes
        } catch (e: Exception) {
            // Если не получилось, пробуем импортировать просто список заметок
            try {
                val type = object : TypeToken<List<Note>>() {}.type
                gson.fromJson(jsonString, type)
            } catch (e2: Exception) {
                emptyList()
            }
        }.also { notes ->
            if (notes.isNotEmpty()) {
                saveNotes(notes)
            }
        }
    }

    // Получить все категории
    fun getAllCategories(): List<String> {
        return loadNotes().map { it.category }.distinct().sorted()
    }

    // Получить заметки по категории
    fun getNotesByCategory(category: String): List<Note> {
        return loadNotes().filter { it.category == category }
    }
}