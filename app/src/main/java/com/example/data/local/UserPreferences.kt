package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "bestiary_prefs")

enum class ThemeMode(val label: String) {
    SYSTEM("Sistema"),
    LIGHT("Pergaminho"),
    DARK("Obsidiana")
}

class UserPreferences(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_mode")
    private val compactKey = booleanPreferencesKey("compact_cards")

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        val raw = prefs[themeKey] ?: ThemeMode.SYSTEM.name
        ThemeMode.entries.firstOrNull { it.name == raw } ?: ThemeMode.SYSTEM
    }

    val compactCards: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[compactKey] ?: false
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[themeKey] = mode.name }
    }

    suspend fun setCompactCards(compact: Boolean) {
        context.dataStore.edit { it[compactKey] = compact }
    }
}
