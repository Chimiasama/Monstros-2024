package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [MonsterEntity::class], version = 1, exportSchema = false)
abstract class BestiaryDatabase : RoomDatabase() {
    abstract fun monsterDao(): MonsterDao

    companion object {
        @Volatile
        private var INSTANCE: BestiaryDatabase? = null

        fun getInstance(context: Context): BestiaryDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BestiaryDatabase::class.java,
                    "bestiario_dnd55.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
