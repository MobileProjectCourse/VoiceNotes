package com.example.notevoice.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.notevoice.data.model.Note
import com.example.notevoice.data.repository.NotesRepository
import com.example.notevoice.ui.components.NoteCard
import com.example.notevoice.ui.components.NoteDialog
import com.example.notevoice.viewmodel.NotesViewModel
import kotlinx.coroutines.delay
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen() {
    val context = LocalContext.current

    val repository = remember { NotesRepository(context) }
    val viewModel: NotesViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return NotesViewModel(repository) as T
            }
        }
    )

    val filteredNotes by viewModel.filteredNotes.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()

    var showNoteDialog by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<Note?>(null) }
    var voiceText by remember { mutableStateOf("") }
    var showStatus by remember { mutableStateOf(false) }
    var showImportPicker by remember { mutableStateOf(false) }

    // Запрос разрешения на микрофон
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            showStatus = true
        }
    }

    // Голосовой ввод
    val voiceInputLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val data = result.data
            val text = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.get(0)
            if (!text.isNullOrEmpty()) {
                voiceText = text
                showNoteDialog = true
            }
        }
    }

    // Выбор файла для импорта
    val importFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            result.data?.data?.let { uri ->
                val jsonString = context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText()
                if (!jsonString.isNullOrEmpty()) {
                    viewModel.importNotes(jsonString)
                }
            }
        }
    }

    // Показываем статус
    LaunchedEffect(statusMessage) {
        if (statusMessage.isNotEmpty()) {
            showStatus = true
            delay(3000)
            showStatus = false
            viewModel.clearStatusMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🎤 Голосовые заметки") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                actions = {
                    // Экспорт
                    IconButton(onClick = {
                        val path = viewModel.exportNotes(context)
                        android.widget.Toast.makeText(context, "✅ Экспорт: $path", android.widget.Toast.LENGTH_LONG).show()
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Экспорт")
                    }
                    // Импорт
                    IconButton(onClick = {
                        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                            addCategory(Intent.CATEGORY_OPENABLE)
                            type = "application/json"
                        }
                        importFileLauncher.launch(intent)
                    }) {
                        Icon(Icons.Default.FileUpload, contentDescription = "Импорт")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingNote = null
                    voiceText = ""
                    showNoteDialog = true
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Добавить")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Фильтр по категориям
            if (categories.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { viewModel.selectCategory(null) },
                        label = { Text("Все") },
                        modifier = Modifier.wrapContentSize()
                    )
                    categories.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { viewModel.selectCategory(category) },
                            label = { Text(category) },
                            modifier = Modifier.wrapContentSize()
                        )
                    }
                }
            }

            // Список заметок
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                } else if (filteredNotes.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Нет заметок",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                        Text(
                            text = if (selectedCategory != null) "Нет заметок в категории '${selectedCategory}'"
                            else "Нажмите + для создания заметки\nили используйте голосовой ввод",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredNotes) { note ->
                            NoteCard(
                                note = note,
                                onEdit = {
                                    editingNote = note
                                    voiceText = note.content
                                    showNoteDialog = true
                                },
                                onDelete = {
                                    viewModel.deleteNote(note)
                                }
                            )
                        }
                    }
                }

                // Snackbar для статуса
                if (showStatus && statusMessage.isNotEmpty()) {
                    Snackbar(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp)
                    ) {
                        Text(statusMessage.take(200))
                    }
                }
            }
        }
    }

    // Диалог заметки
    if (showNoteDialog) {
        NoteDialog(
            initialCategory = editingNote?.category ?: "",
            initialTitle = editingNote?.title ?: "",
            initialContent = voiceText.ifEmpty { editingNote?.content ?: "" },
            categories = categories,
            isEditing = editingNote != null,
            onDismiss = {
                showNoteDialog = false
                editingNote = null
                voiceText = ""
            },
            onSave = { category, title, content ->
                if (editingNote != null) {
                    viewModel.updateNote(editingNote!!.copy(category = category, title = title, content = content))
                } else {
                    viewModel.addNote(category, title, content)
                }
                showNoteDialog = false
                editingNote = null
                voiceText = ""
            },
            onVoiceInput = {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ru-RU")
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Скажите текст заметки...")
                    }
                    voiceInputLauncher.launch(intent)
                } else {
                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            }
        )
    }
}