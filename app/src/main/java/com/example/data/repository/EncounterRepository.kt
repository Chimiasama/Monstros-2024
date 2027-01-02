package com.example.data.repository

import com.example.data.local.UserPreferences
import com.example.data.model.ActiveEncounterDraft
import com.example.data.model.SavedEncounter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class EncounterRepository(
    private val preferences: UserPreferences
) {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val draftAdapter = moshi.adapter(ActiveEncounterDraft::class.java)
    private val savedListType = Types.newParameterizedType(List::class.java, SavedEncounter::class.java)
    private val savedListAdapter = moshi.adapter<List<SavedEncounter>>(savedListType)

    val activeDraft: Flow<ActiveEncounterDraft> = preferences.activeEncounterJson.map { raw ->
        if (raw.isBlank()) ActiveEncounterDraft()
        else runCatching { draftAdapter.fromJson(raw) }.getOrNull() ?: ActiveEncounterDraft()
    }

    val savedEncounters: Flow<List<SavedEncounter>> = preferences.savedEncountersJson.map { raw ->
        if (raw.isBlank()) emptyList()
        else runCatching { savedListAdapter.fromJson(raw) }.getOrNull().orEmpty()
    }

    suspend fun saveDraft(draft: ActiveEncounterDraft) {
        preferences.setActiveEncounterJson(draftAdapter.toJson(draft))
    }

    suspend fun saveEncountersList(encounters: List<SavedEncounter>) {
        preferences.setSavedEncountersJson(savedListAdapter.toJson(encounters))
    }
}
