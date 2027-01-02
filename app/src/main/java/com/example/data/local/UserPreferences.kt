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
    private val paletteKey = stringPreferencesKey("theme_palette_id")
    private val pdfThemeKey = stringPreferencesKey("pdf_theme_palette_id")
    private val compactKey = booleanPreferencesKey("compact_cards")
    private val showPlayerArtNameKey = booleanPreferencesKey("show_player_art_name")
    private val activeEncounterKey = stringPreferencesKey("active_encounter_json")
    private val savedEncountersKey = stringPreferencesKey("saved_encounters_json")

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        val raw = prefs[themeKey] ?: ThemeMode.SYSTEM.name
        ThemeMode.entries.firstOrNull { it.name == raw } ?: ThemeMode.SYSTEM
    }

    val paletteId: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[paletteKey] ?: DEFAULT_PALETTE_ID
    }

    val pdfThemeId: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[pdfThemeKey]?.takeIf { it.isNotBlank() }
    }

    val compactCards: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[compactKey] ?: false
    }

    val showPlayerArtName: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[showPlayerArtNameKey] ?: true
    }

    val activeEncounterJson: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[activeEncounterKey].orEmpty()
    }

    val savedEncountersJson: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[savedEncountersKey].orEmpty()
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[themeKey] = mode.name }
    }

    suspend fun setPaletteId(id: String) {
        context.dataStore.edit { it[paletteKey] = id }
    }

    suspend fun setPdfThemeId(id: String?) {
        context.dataStore.edit { prefs ->
            if (id.isNullOrBlank()) prefs.remove(pdfThemeKey) else prefs[pdfThemeKey] = id
        }
    }

    suspend fun setCompactCards(compact: Boolean) {
        context.dataStore.edit { it[compactKey] = compact }
    }

    suspend fun setShowPlayerArtName(show: Boolean) {
        context.dataStore.edit { it[showPlayerArtNameKey] = show }
    }

    suspend fun setActiveEncounterJson(json: String) {
        context.dataStore.edit { it[activeEncounterKey] = json }
    }

    suspend fun setSavedEncountersJson(json: String) {
        context.dataStore.edit { it[savedEncountersKey] = json }
    }

    companion object {
        const val DEFAULT_PALETTE_ID = "tomo_classico"
    }
}
