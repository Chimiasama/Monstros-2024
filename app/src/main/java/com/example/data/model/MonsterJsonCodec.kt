package com.example.data.model

import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class MonsterJsonCodec {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val compendiumAdapter = moshi.adapter(MonsterCompendiumDto::class.java).indent("  ")
    private val monsterAdapter = moshi.adapter(MonsterDto::class.java).indent("  ")
    private val listType = Types.newParameterizedType(List::class.java, MonsterDto::class.java)
    private val listAdapter = moshi.adapter<List<MonsterDto>>(listType).indent("  ")
    private val featureListType = Types.newParameterizedType(List::class.java, MonsterFeatureDto::class.java)
    private val featureListAdapter = moshi.adapter<List<MonsterFeatureDto>>(featureListType)
    private val stringListType = Types.newParameterizedType(List::class.java, String::class.java)
    private val stringListAdapter = moshi.adapter<List<String>>(stringListType)

    fun parseMonsters(
        rawJson: String,
        origin: MonsterOrigin,
        defaultSource: String = "Importado"
    ): Result<List<Monster>> = runCatching {
        val trimmed = rawJson.trim().removePrefix("\uFEFF")
        require(trimmed.isNotBlank()) { "O arquivo JSON está vazio." }

        val monsters: List<Monster> = when {
            trimmed.startsWith("[") -> {
                val parsed = listAdapter.fromJson(trimmed)
                    ?: error("Não foi possível ler a lista de monstros.")
                parsed.map { it.toDomain(fallbackSource = defaultSource, origin = origin) }
            }
            trimmed.startsWith("{") -> {
                val asCompendium = runCatching { compendiumAdapter.fromJson(trimmed) }.getOrNull()
                if (asCompendium != null && asCompendium.monsters.isNotEmpty()) {
                    val bookSource = asCompendium.source?.takeIf { it.isNotBlank() } ?: defaultSource
                    asCompendium.monsters.map {
                        it.toDomain(fallbackSource = bookSource, origin = origin)
                    }
                } else {
                    val single = monsterAdapter.fromJson(trimmed)
                        ?: error("Formato JSON inválido. Confira doc/schema_monstros_dnd55.json.")
                    listOf(single.toDomain(fallbackSource = defaultSource, origin = origin))
                }
            }
            else -> error("O conteúdo precisa começar com '{' ou '['.")
        }

        require(monsters.isNotEmpty()) { "Nenhum monstro encontrado no JSON." }
        monsters.filter { it.name.isNotBlank() }
    }

    fun exportCompendium(
        monsters: List<Monster>,
        source: String = "Bestiário 5.5 — Exportação"
    ): String {
        val payload = MonsterCompendiumDto(
            source = source,
            edition = "D&D 5.5 (2024)",
            version = 1,
            monsters = monsters.map { it.toDto() }
        )
        return compendiumAdapter.toJson(payload)
    }

    fun exportSingle(monster: Monster): String = monsterAdapter.toJson(monster.toDto())

    fun encodeFeatures(features: List<MonsterFeature>): String =
        featureListAdapter.toJson(features.map { it.toDto() })

    fun decodeFeatures(json: String): List<MonsterFeature> =
        if (json.isBlank()) emptyList()
        else runCatching {
            featureListAdapter.fromJson(json).orEmpty().map { it.toDomain() }
        }.getOrDefault(emptyList())

    fun encodeTags(tags: List<String>): String = stringListAdapter.toJson(tags)

    fun decodeTags(json: String): List<String> =
        if (json.isBlank()) emptyList()
        else runCatching {
            stringListAdapter.fromJson(json).orEmpty()
        }.getOrDefault(emptyList())
}
