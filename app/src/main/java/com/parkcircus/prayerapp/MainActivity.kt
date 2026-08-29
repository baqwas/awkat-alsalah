package com.parkcircus.prayerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.parkcircus.prayerapp.ui.screens.MainPrayerAppScreen

/**
 * Lean, modern MainActivity entry point.
 * All UI screens, components, and dialogs are modularized into separate files.
 */
class MainActivity : ComponentActivity() {

    private val viewModel: PrayerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF34D399),       // Emerald accent
                    background = Color(0xFF0F172A),    // Charcoal slate
                    surface = Color(0xFF1E293B)        // Deep card slate
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainPrayerAppScreen(viewModel = viewModel)
                }
            }
        }
    }
}
