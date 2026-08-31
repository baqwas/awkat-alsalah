package com.parkcircus.prayerapp

import android.os.Bundle
import android.os.Build
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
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
import java.util.Locale

/**
 * Lean, modern MainActivity entry point.
 * All UI screens, components, and dialogs are modularized into separate files.
 */
class MainActivity : ComponentActivity() {

    private val viewModel: PrayerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applySavedLocale()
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

    private fun applySavedLocale() {
        val tag = getSharedPreferences("awkat_alsalah_prefs", Context.MODE_PRIVATE)
            .getString("selected_language_tag", "")
            .orEmpty()
        if (tag.isBlank()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getSystemService(LocaleManager::class.java)?.applicationLocales =
                LocaleList.forLanguageTags(tag)
        } else {
            val locale = Locale.forLanguageTag(tag)
            Locale.setDefault(locale)
            val configuration = Configuration(resources.configuration)
            configuration.setLocale(locale)
            @Suppress("DEPRECATION")
            resources.updateConfiguration(configuration, resources.displayMetrics)
        }
    }
}
