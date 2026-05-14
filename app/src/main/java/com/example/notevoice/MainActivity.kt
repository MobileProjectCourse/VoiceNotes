package com.example.notevoice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.notevoice.ui.screens.NotesScreen
import com.example.notevoice.ui.theme.NotevoiceTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NotevoiceTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    NotesScreen()
                }
            }
        }
    }
}