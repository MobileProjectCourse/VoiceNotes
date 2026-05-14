package com.example.notevoice.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.notevoice.data.model.Note
import com.example.notevoice.data.repository.NotesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NotesViewModel(private val repository: NotesRepository) : ViewModel() {

    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    val notes: StateFlow<List<Note>> = _notes.asStateFlow()

    private val _categories = MutableStateFlow<List<String>>(emptyList())
    val categories: StateFlow<List<String>> = _categories.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    private val _filteredNotes = MutableStateFlow<List<Note>>(emptyList())
    val filteredNotes: StateFlow<List<Note>> = _filteredNotes.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _statusMessage = MutableStateFlow("")
    val statusMessage: StateFlow<String> = _statusMessage.asStateFlow()

    init {
        loadNotes()
    }

    fun loadNotes() {
        viewModelScope.launch {
            _isLoading.value = true
            _notes.value = repository.loadNotes()
            _categories.value = repository.getAllCategories()
            filterNotes()
            _isLoading.value = false
        }
    }

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
        filterNotes()
    }

    private fun filterNotes() {
        _filteredNotes.value = if (_selectedCategory.value == null) {
            _notes.value
        } else {
            _notes.value.filter { it.category == _selectedCategory.value }
        }
    }

    fun addNote(category: String, title: String, content: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val note = Note(category = category, title = title, content = content)
            _notes.value = repository.addNote(note)
            _categories.value = repository.getAllCategories()
            filterNotes()
            _statusMessage.value = "✅ Заметка добавлена в категорию '$category'"
            _isLoading.value = false
        }
    }

    fun updateNote(note: Note) {
        viewModelScope.launch {
            _isLoading.value = true
            _notes.value = repository.updateNote(note)
            _categories.value = repository.getAllCategories()
            filterNotes()
            _statusMessage.value = "✏️ Заметка обновлена"
            _isLoading.value = false
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            _isLoading.value = true
            _notes.value = repository.deleteNote(note.id)
            _categories.value = repository.getAllCategories()
            filterNotes()
            _statusMessage.value = "🗑️ Заметка удалена"
            _isLoading.value = false
        }
    }

    fun exportNotes(context: android.content.Context): String {
        val json = repository.exportToJson()
        val fileName = "notes_backup_${System.currentTimeMillis()}.json"
        val file = java.io.File(context.getExternalFilesDir(null), fileName)
        file.writeText(json)
        _statusMessage.value = "📤 Экспорт: ${file.absolutePath}"
        return file.absolutePath
    }

    fun importNotes(jsonString: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _notes.value = repository.importFromJson(jsonString)
            _categories.value = repository.getAllCategories()
            filterNotes()
            _statusMessage.value = "📥 Импортировано ${_notes.value.size} заметок"
            _isLoading.value = false
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = ""
    }
}