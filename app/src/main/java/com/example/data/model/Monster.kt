package com.example.data.model

import java.util.UUID
import kotlin.math.floor

enum class MonsterOrigin(val label: String) {
    COMPENDIUM("Compêndio"),
    IMPORTED("Importado"),
    CUSTOM("Criado")
}

data class AbilityScores(
    val str: Int = 10,
    val dex: Int = 10,
    val con: Int = 10,
    val int: Int = 10,
    val wis: Int = 10,
    val cha: Int = 10
) {
    fun mod(score: Int): Int = floor((score - 10) / 2.0).toInt()
    val strMod: Int get() = mod(str)
    val dexMod: Int get() = mod(dex)
    val conMod: Int get() = mod(con)
    val intMod: Int get() = mod(int)
    val wisMod: Int get() = mod(wis)
    val chaMod: Int get() = mod(cha)
}

data class AbilitySaves(
    val str: Int? = null,
    val dex: Int? = null,
    val con: Int? = null,
    val int: Int? = null,
    val wis: Int? = null,
    val cha: Int? = null
)

data class MonsterFeature(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val description: String = "",
    val recharge: String = ""
)

data class Monster(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val size: String = "Médio",
    val type: String = "Monstruosidade",
    val subtype: String = "",
    val alignment: String = "Neutro",
    val habitat: String = "",
    val treasure: String = "",
    val source: String = "Homebrew",
    val ac: Int = 12,
    val acNote: String = "",
    val initiativeBonus: Int = 0,
    val hp: Int = 10,
    val hitDice: String = "2d8 + 2",
    val speed: String = "9 m",
    val abilities: AbilityScores = AbilityScores(),
    val saves: AbilitySaves = AbilitySaves(),
    val skills: String = "",
    val vulnerabilities: String = "",
    val resistances: String = "",
    val damageImmunities: String = "",
    val conditionImmunities: String = "",
    val senses: String = "Percepção Passiva 10",
    val languages: String = "—",
    val cr: String = "1",
    val xp: Int = 200,
    val lairXp: Int? = null,
    val proficiencyBonus: Int = 2,
    val traits: List<MonsterFeature> = emptyList(),
    val actions: List<MonsterFeature> = emptyList(),
    val bonusActions: List<MonsterFeature> = emptyList(),
    val reactions: List<MonsterFeature> = emptyList(),
    val legendaryUses: Int = 0,
    val legendaryNote: String = "",
    val legendaryActions: List<MonsterFeature> = emptyList(),
    val lore: String = "",
    val tags: List<String> = emptyList(),
    val imageAsset: String? = null,
    val imageUri: String? = null,
    val origin: MonsterOrigin = MonsterOrigin.CUSTOM,
    val isFavorite: Boolean = false,
    val isModified: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val initiativePassive: Int get() = 10 + initiativeBonus
    val crSortValue: Double get() = Dnd55Rules.crToSortValue(cr)

    val typeHeader: String
        get() = buildString {
            append(size)
            append(" ")
            append(type)
            if (subtype.isNotBlank()) {
                append(" (")
                append(subtype.trim())
                append(")")
            }
            if (alignment.isNotBlank()) {
                append(", ")
                append(alignment.trim())
            }
        }
}

object Dnd55Rules {
    val SIZES = listOf("Miúdo", "Pequeno", "Médio", "Grande", "Enorme", "Imenso")

    val TYPES = listOf(
        "Aberração",
        "Besta",
        "Celestial",
        "Constructo",
        "Corruptor",
        "Dragão",
        "Elemental",
        "Fada",
        "Gigante",
        "Gosma",
        "Humanoide",
        "Monstruosidade",
        "Morto-vivo",
        "Planta"
    )

    val ALIGNMENTS = listOf(
        "Leal e Bom",
        "Neutro e Bom",
        "Caótico e Bom",
        "Leal e Neutro",
        "Neutro",
        "Caótico e Neutro",
        "Leal e Mau",
        "Neutro e Mau",
        "Caótico e Mau",
        "Sem Tendência"
    )

    val CRS = listOf(
        "0", "1/8", "1/4", "1/2",
        "1", "2", "3", "4", "5", "6", "7", "8", "9", "10",
        "11", "12", "13", "14", "15", "16", "17", "18", "19", "20",
        "21", "22", "23", "24", "25", "26", "27", "28", "29", "30"
    )

    val CR_XP_MAP = mapOf(
        "0" to 10, "1/8" to 25, "1/4" to 50, "1/2" to 100,
        "1" to 200, "2" to 450, "3" to 700, "4" to 1100, "5" to 1800,
        "6" to 2300, "7" to 2900, "8" to 3900, "9" to 5000, "10" to 5900,
        "11" to 7200, "12" to 8400, "13" to 10000, "14" to 11500, "15" to 13000,
        "16" to 15000, "17" to 18000, "18" to 20000, "19" to 22000, "20" to 25000,
        "21" to 33000, "22" to 41000, "23" to 50000, "24" to 62000, "25" to 75000,
        "26" to 90000, "27" to 105000, "28" to 120000, "29" to 135000, "30" to 155000
    )

    fun crToSortValue(cr: String): Double {
        return when (cr.trim()) {
            "0" -> 0.0
            "1/8" -> 0.125
            "1/4" -> 0.25
            "1/2" -> 0.5
            else -> cr.trim().toDoubleOrNull() ?: 0.0
        }
    }

    fun xpForCr(cr: String): Int = CR_XP_MAP[cr.trim()] ?: 0

    fun proficiencyForCr(cr: String): Int {
        val value = crToSortValue(cr)
        return when {
            value < 5.0 -> 2
            value < 9.0 -> 3
            value < 13.0 -> 4
            value < 17.0 -> 5
            value < 21.0 -> 6
            value < 25.0 -> 7
            value < 29.0 -> 8
            else -> 9
        }
    }

    fun formatSigned(value: Int): String = if (value >= 0) "+$value" else value.toString()

    fun formatXp(xp: Int): String {
        val digits = xp.toString()
        val sb = StringBuilder()
        var count = 0
        for (i in digits.length - 1 downTo 0) {
            if (count > 0 && count % 3 == 0) sb.append('.')
            sb.append(digits[i])
            count++
        }
        return sb.reverse().toString()
    }

    fun slugify(name: String): String {
        val normalized = name.lowercase()
            .replace(Regex("[áàãâä]"), "a")
            .replace(Regex("[éèêë]"), "e")
            .replace(Regex("[íìîï]"), "i")
            .replace(Regex("[óòõôö]"), "o")
            .replace(Regex("[úùûü]"), "u")
            .replace("ç", "c")
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
        return normalized.ifBlank { UUID.randomUUID().toString() }
    }
}
