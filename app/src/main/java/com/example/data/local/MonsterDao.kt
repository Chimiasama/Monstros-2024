package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MonsterDao {
    @Query("SELECT * FROM monsters ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<MonsterEntity>>

    @Query("SELECT * FROM monsters WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<MonsterEntity?>

    @Query("SELECT * FROM monsters WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): MonsterEntity?

    @Query("SELECT * FROM monsters ORDER BY name COLLATE NOCASE ASC")
    suspend fun getAll(): List<MonsterEntity>

    @Query("SELECT id FROM monsters")
    suspend fun getAllIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(monster: MonsterEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(monsters: List<MonsterEntity>)

    @Query("UPDATE monsters SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: String, isFavorite: Boolean)

    @Query("DELETE FROM monsters WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM monsters")
    suspend fun count(): Int
}
