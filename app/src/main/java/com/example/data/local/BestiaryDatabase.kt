package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [MonsterEntity::class], version = 2, exportSchema = false)
abstract class BestiaryDatabase : RoomDatabase() {
    abstract fun monsterDao(): MonsterDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE monsters ADD COLUMN imageAsset TEXT")
                db.execSQL("ALTER TABLE monsters ADD COLUMN imageUri TEXT")
            }
        }

        @Volatile
        private var INSTANCE: BestiaryDatabase? = null

        fun getInstance(context: Context): BestiaryDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BestiaryDatabase::class.java,
                    "bestiario_dnd55.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
