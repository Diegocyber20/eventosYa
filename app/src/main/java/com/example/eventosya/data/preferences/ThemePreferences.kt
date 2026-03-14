package com.example.eventosya.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "theme_prefs")

class ThemePreferences(private val context: Context) {

    companion object {
        val DYNAMIC_COLOR_KEY = booleanPreferencesKey("dynamic_color_enabled")
        val HIGH_CONTRAST_KEY = booleanPreferencesKey("high_contrast_enabled")
        val DARK_MODE_KEY = booleanPreferencesKey("dark_mode_enabled")
    }

    val dynamicColorEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[DYNAMIC_COLOR_KEY] ?: false
    }

    val highContrastEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[HIGH_CONTRAST_KEY] ?: false
    }

    val darkModeEnabled: Flow<Boolean?> = context.dataStore.data.map { prefs ->
        prefs[DARK_MODE_KEY]
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[DYNAMIC_COLOR_KEY] = enabled }
    }

    suspend fun setHighContrastEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[HIGH_CONTRAST_KEY] = enabled }
    }

    suspend fun setDarkModeEnabled(enabled: Boolean?) {
        context.dataStore.edit { prefs ->
            if (enabled == null) prefs.remove(DARK_MODE_KEY)
            else prefs[DARK_MODE_KEY] = enabled
        }
    }
}
