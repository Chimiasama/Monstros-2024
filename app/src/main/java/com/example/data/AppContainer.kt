package com.example.data

import android.content.Context
import com.example.data.local.BestiaryDatabase
import com.example.data.local.UserPreferences
import com.example.data.model.MonsterJsonCodec
import com.example.data.repository.EncounterRepository
import com.example.data.repository.MonsterRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val jsonCodec = MonsterJsonCodec()
    private val database = BestiaryDatabase.getInstance(appContext)
    val userPreferences = UserPreferences(appContext)
    val encounterRepository = EncounterRepository(userPreferences)
    val monsterRepository = MonsterRepository(
        context = appContext,
        dao = database.monsterDao(),
        jsonCodec = jsonCodec
    )
}
