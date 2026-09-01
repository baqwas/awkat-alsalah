package com.parkcircus.prayerapp.data

import android.content.Context
import com.parkcircus.prayerapp.ui.theme.AppThemeOption

/**
 * Locale-independent app storage for appearance preferences.
 *
 * Android's SharedPreferences is the localStorage equivalent here. The file and
 * key deliberately do not include a language or configuration qualifier, so a
 * locale switch cannot create a second theme value.
 */
object ThemePreferences {
    private const val PREFERENCES_FILE = "awkat_alsalah_prefs"
    private const val THEME_KEY = "app_theme"

    private fun preferences(context: Context) =
        context.applicationContext.getSharedPreferences(PREFERENCES_FILE, Context.MODE_PRIVATE)

    fun read(context: Context): AppThemeOption =
        AppThemeOption.fromStorageKey(preferences(context).getString(THEME_KEY, null))

    fun write(context: Context, theme: AppThemeOption) {
        preferences(context).edit().putString(THEME_KEY, theme.storageKey).apply()
    }
}
