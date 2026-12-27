package com.example.data.repository

import android.content.Context
import com.example.data.local.MonsterDao
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.data.model.Monster
import com.example.data.model.MonsterJsonCodec
import com.example.data.model.MonsterOrigin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

data class ImportSummary(
    val fileName: String,
    val added: Int,
    val updated: Int,
    val skippedModified: Int,
    val totalInPayload: Int
)

class MonsterRepository(
    private val context: Context,
    private val dao: MonsterDao,
    val jsonCodec: MonsterJsonCodec
) {
    val allMonsters: Flow<List<Monster>> = dao.observeAll()
        .map { entities -> entities.map { it.toDomain(jsonCodec) } }

    fun observeMonster(id: String): Flow<Monster?> = dao.observeById(id)
        .map { it?.toDomain(jsonCodec) }

    suspend fun getMonster(id: String): Monster? = withContext(Dispatchers.IO) {
        dao.getById(id)?.toDomain(jsonCodec)
    }

    suspend fun saveMonster(monster: Monster) = withContext(Dispatchers.IO) {
        dao.upsert(monster.copy(updatedAt = System.currentTimeMillis()).toEntity(jsonCodec))
    }

    suspend fun toggleFavorite(id: String, isFavorite: Boolean) = withContext(Dispatchers.IO) {
        dao.setFavorite(id, isFavorite)
    }

    suspend fun deleteMonster(id: String) = withContext(Dispatchers.IO) {
        dao.deleteById(id)
    }

    suspend fun duplicateMonster(source: Monster): Monster = withContext(Dispatchers.IO) {
        val copy = source.copy(
            id = UUID.randomUUID().toString(),
            name = "${source.name} (Cópia)",
            origin = MonsterOrigin.CUSTOM,
            isFavorite = false,
            isModified = false,
            source = if (source.source.isBlank()) "Homebrew" else "${source.source} • Homebrew",
            updatedAt = System.currentTimeMillis()
        )
        dao.upsert(copy.toEntity(jsonCodec))
        copy
    }

    suspend fun listBundledAssetFiles(): List<String> = withContext(Dispatchers.IO) {
        runCatching {
            context.assets.list("monsters")
                ?.filter { it.endsWith(".json", ignoreCase = true) }
                ?.sorted()
                .orEmpty()
        }.getOrDefault(emptyList())
    }

    /**
     * Automatically loads any new monsters from every .json file in app/src/main/assets/monsters/.
     * User-edited compendium monsters (isModified = true) are preserved unless overwriteModified is true.
     */
    suspend fun syncBundledAssets(overwriteModified: Boolean = false): Result<ImportSummary> =
        withContext(Dispatchers.IO) {
            runCatching {
                val files = listBundledAssetFiles()
                var added = 0
                var updated = 0
                var skipped = 0
                var total = 0

                val existingMap = dao.getAll().associateBy { it.id }
                val activeAssetIds = mutableSetOf<String>()

                files.forEach { fileName ->
                    val raw = context.assets.open("monsters/$fileName")
                        .bufferedReader(Charsets.UTF_8)
                        .use { it.readText() }
                    val parsed = jsonCodec.parseMonsters(
                        rawJson = raw,
                        origin = MonsterOrigin.COMPENDIUM,
                        defaultSource = fileName.removeSuffix(".json").replace('_', ' ')
                    ).getOrThrow()

                    total += parsed.size
                    val toUpsert = parsed.mapNotNull { monster ->
                        activeAssetIds.add(monster.id)
                        val existing = existingMap[monster.id]
                        when {
                            existing == null -> {
                                added++
                                monster.toEntity(jsonCodec)
                            }
                            existing.isModified && !overwriteModified -> {
                                skipped++
                                null
                            }
                            else -> {
                                updated++
                                monster.copy(
                                    isFavorite = existing.isFavorite,
                                    isModified = false
                                ).toEntity(jsonCodec)
                            }
                        }
                    }
                    if (toUpsert.isNotEmpty()) {
                        dao.upsertAll(toUpsert)
                    }
                }

                // Remove old unmodified compendium monsters that were removed from assets/monsters/
                existingMap.values
                    .filter { it.origin == MonsterOrigin.COMPENDIUM.name && !it.isModified && it.id !in activeAssetIds }
                    .forEach { dao.deleteById(it.id) }

                ImportSummary(
                    fileName = if (files.size == 1) files.first() else "${files.size} arquivos",
                    added = added,
                    updated = updated,
                    skippedModified = skipped,
                    totalInPayload = total
                )
            }
        }

    suspend fun importFromJson(
        rawJson: String,
        fileName: String = "JSON colado",
        overwriteExisting: Boolean = true
    ): Result<ImportSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val parsed = jsonCodec.parseMonsters(
                rawJson = rawJson,
                origin = MonsterOrigin.IMPORTED,
                defaultSource = fileName.removeSuffix(".json").ifBlank { "Importado" }
            ).getOrThrow()

            val existingMap = dao.getAll().associateBy { it.id }
            var added = 0
            var updated = 0
            var skipped = 0

            val toUpsert = parsed.mapNotNull { monster ->
                val existing = existingMap[monster.id]
                when {
                    existing == null -> {
                        added++
                        monster.toEntity(jsonCodec)
                    }
                    overwriteExisting -> {
                        updated++
                        monster.copy(
                            isFavorite = existing.isFavorite,
                            isModified = false
                        ).toEntity(jsonCodec)
                    }
                    else -> {
                        skipped++
                        null
                    }
                }
            }

            if (toUpsert.isNotEmpty()) {
                dao.upsertAll(toUpsert)
            }

            ImportSummary(
                fileName = fileName,
                added = added,
                updated = updated,
                skippedModified = skipped,
                totalInPayload = parsed.size
            )
        }
    }

    suspend fun exportAllAsJson(): String = withContext(Dispatchers.IO) {
        val all = dao.getAll().map { it.toDomain(jsonCodec) }
        jsonCodec.exportCompendium(all, source = "Bestiário 5.5 — Backup Completo")
    }

    fun exportSingleAsJson(monster: Monster): String = jsonCodec.exportSingle(monster)

    suspend fun readSampleSchemaFromAssets(): String = withContext(Dispatchers.IO) {
        """
        {
          "source": "Meu Livro 2024",
          "edition": "D&D 5.5 (2024)",
          "monsters": [
            {
              "id": "exemplo-lobo-sombrio",
              "name": "Lobo Sombrio",
              "size": "Grande",
              "type": "Monstruosidade",
              "alignment": "Neutro e Mau",
              "ac": 15,
              "initiativeBonus": 3,
              "hp": 45,
              "hitDice": "6d10 + 12",
              "speed": "15 m",
              "abilities": { "str": 16, "dex": 16, "con": 14, "int": 6, "wis": 12, "cha": 8 },
              "cr": "2",
              "actions": [
                {
                  "name": "Mordida",
                  "description": "Ataque Corpo a Corpo: +5, alcance 1,5 m. Acerto: 10 (2d6 + 3) de dano Perfurante."
                }
              ]
            }
          ]
        }
        """.trimIndent()
    }
}
