package com.example.notevoice.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteDialog(
    initialCategory: String,
    initialTitle: String,
    initialContent: String,
    categories: List<String>,
    isEditing: Boolean,
    onDismiss: () -> Unit,
    onSave: (category: String, title: String, content: String) -> Unit,
    onVoiceInput: () -> Unit
) {
    var category by remember { mutableStateOf(initialCategory) }
    var title by remember { mutableStateOf(initialTitle) }
    var content by remember { mutableStateOf(initialContent) }
    var showCategoryMenu by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEditing) "✏️ Редактировать заметку" else "➕ Новая заметка") },
        text = {
            Column {
                // Выбор категории
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Категория") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { showCategoryMenu = true }) {
                            Icon(Icons.Default.Mic, contentDescription = "Выбрать категорию")
                        }
                    }
                )

                // Меню выбора категории
                DropdownMenu(
                    expanded = showCategoryMenu,
                    onDismissRequest = { showCategoryMenu = false }
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                category = cat
                                showCategoryMenu = false
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("➕ Новая категория", color = MaterialTheme.colorScheme.primary) },
                        onClick = { showCategoryMenu = false }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Заголовок
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Заголовок") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Содержание с голосовым вводом
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom
                ) {
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text("Содержание") },
                        modifier = Modifier.weight(1f),
                        minLines = 3,
                        maxLines = 5
                    )

                    IconButton(onClick = onVoiceInput) {
                        Icon(Icons.Default.Mic, contentDescription = "Голосовой ввод")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (category.isNotBlank() && title.isNotBlank() && content.isNotBlank()) {
                        onSave(category, title, content)
                    }
                }
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}