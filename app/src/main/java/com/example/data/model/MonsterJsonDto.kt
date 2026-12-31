package com.example.data.model

import com.squareup.moshi.JsonClass
import java.util.UUID

@JsonClass(generateAdapter = true)
data class MonsterCompendiumDto(
    val source: String? = null,
    val edition: String? = null,
    val version: Int? = null,
    val monsters: List<MonsterDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AbilityScoresDto(
    val str: Int = 10,
    val dex: Int = 10,
    val con: Int = 10,
    val int: Int = 10,
    val wis: Int = 10,
    val cha: Int = 10
)

@JsonClass(generateAdapter = true)
data class AbilitySavesDto(
    val str: Int? = null,
    val dex: Int? = null,
    val con: Int? = null,
    val int: Int? = null,
    val wis: Int? = null,
    val cha: Int? = null
)

@JsonClass(generateAdapter = true)
data class MonsterFeatureDto(
    val name: String = "",
    val description: String = "",
    val recharge: String? = null
)

@JsonClass(generateAdapter = true)
data class MonsterDto(
    val id: String? = null,
    val name: String,
    val size: String? = null,
    val type: String? = null,
    val subtype: String? = null,
    val alignment: String? = null,
    val habitat: String? = null,
    val treasure: String? = null,
    val source: String? = null,
    val ac: Int? = null,
    val acNote: String? = null,
    val initiativeBonus: Int? = null,
    val hp: Int? = null,
    val hitDice: String? = null,
    val speed: String? = null,
    val abilities: AbilityScoresDto? = null,
    val saves: AbilitySavesDto? = null,
    val skills: String? = null,
    val vulnerabilities: String? = null,
    val resistances: String? = null,
    val damageImmunities: String? = null,
    val conditionImmunities: String? = null,
    val senses: String? = null,
    val languages: String? = null,
    val cr: String? = null,
    val xp: Int? = null,
    val lairXp: Int? = null,
    val proficiencyBonus: Int? = null,
    val traits: List<MonsterFeatureDto>? = null,
    val actions: List<MonsterFeatureDto>? = null,
    val bonusActions: List<MonsterFeatureDto>? = null,
    val reactions: List<MonsterFeatureDto>? = null,
    val legendaryUses: Int? = null,
    val legendaryNote: String? = null,
    val legendaryActions: List<MonsterFeatureDto>? = null,
    val lore: String? = null,
    val tags: List<String>? = null,
    val imageAsset: String? = null,
    val imageUri: String? = null
)

fun MonsterDto.toDomain(
    fallbackSource: String = "Importado",
    origin: MonsterOrigin = MonsterOrigin.IMPORTED
): Monster {
    val cleanName = name.trim()
    val cleanCr = cr?.trim().takeUnless { it.isNullOrBlank() } ?: "1"
    val cleanSource = source?.trim().takeUnless { it.isNullOrBlank() } ?: fallbackSource
    val scores = AbilityScores(
        str = abilities?.str ?: 10,
        dex = abilities?.dex ?: 10,
        con = abilities?.con ?: 10,
        int = abilities?.int ?: 10,
        wis = abilities?.wis ?: 10,
        cha = abilities?.cha ?: 10
    )
    val resolvedId = id?.trim().takeUnless { it.isNullOrBlank() }
        ?: if (origin == MonsterOrigin.COMPENDIUM) {
            "comp-${Dnd55Rules.slugify(cleanName)}"
        } else {
            "imp-${Dnd55Rules.slugify(cleanName)}-${UUID.randomUUID().toString().take(6)}"
        }

    return Monster(
        id = resolvedId,
        name = cleanName,
        size = size?.trim().takeUnless { it.isNullOrBlank() } ?: "Médio",
        type = type?.trim().takeUnless { it.isNullOrBlank() } ?: "Monstruosidade",
        subtype = subtype?.trim().orEmpty(),
        alignment = alignment?.trim().takeUnless { it.isNullOrBlank() } ?: "Neutro",
        habitat = habitat?.trim().orEmpty(),
        treasure = treasure?.trim().orEmpty(),
        source = cleanSource,
        ac = ac ?: 10 + scores.dexMod,
        acNote = acNote?.trim().orEmpty(),
        initiativeBonus = initiativeBonus ?: scores.dexMod,
        hp = hp ?: 10,
        hitDice = hitDice?.trim().orEmpty(),
        speed = speed?.trim().takeUnless { it.isNullOrBlank() } ?: "9 m",
        abilities = scores,
        saves = AbilitySaves(
            str = saves?.str,
            dex = saves?.dex,
            con = saves?.con,
            int = saves?.int,
            wis = saves?.wis,
            cha = saves?.cha
        ),
        skills = skills?.trim().orEmpty(),
        vulnerabilities = vulnerabilities?.trim().orEmpty(),
        resistances = resistances?.trim().orEmpty(),
        damageImmunities = damageImmunities?.trim().orEmpty(),
        conditionImmunities = conditionImmunities?.trim().orEmpty(),
        senses = senses?.trim().takeUnless { it.isNullOrBlank() } ?: "Percepção Passiva ${10 + scores.wisMod}",
        languages = languages?.trim().takeUnless { it.isNullOrBlank() } ?: "—",
        cr = cleanCr,
        xp = xp ?: Dnd55Rules.xpForCr(cleanCr),
        lairXp = lairXp,
        proficiencyBonus = proficiencyBonus ?: Dnd55Rules.proficiencyForCr(cleanCr),
        traits = traits.orEmpty().map { it.toDomain() }.filter { it.name.isNotBlank() || it.description.isNotBlank() },
        actions = actions.orEmpty().map { it.toDomain() }.filter { it.name.isNotBlank() || it.description.isNotBlank() },
        bonusActions = bonusActions.orEmpty().map { it.toDomain() }.filter { it.name.isNotBlank() || it.description.isNotBlank() },
        reactions = reactions.orEmpty().map { it.toDomain() }.filter { it.name.isNotBlank() || it.description.isNotBlank() },
        legendaryUses = legendaryUses ?: 0,
        legendaryNote = legendaryNote?.trim().orEmpty(),
        legendaryActions = legendaryActions.orEmpty().map { it.toDomain() }.filter { it.name.isNotBlank() || it.description.isNotBlank() },
        lore = lore?.trim().orEmpty(),
        tags = tags.orEmpty().map { it.trim() }.filter { it.isNotBlank() }.distinct(),
        imageAsset = imageAsset?.trim()?.takeIf { it.isNotBlank() },
        imageUri = imageUri?.trim()?.takeIf { it.isNotBlank() },
        origin = origin,
        isFavorite = false,
        isModified = false,
        updatedAt = System.currentTimeMillis()
    )
}

fun MonsterFeatureDto.toDomain(): MonsterFeature = MonsterFeature(
    id = UUID.randomUUID().toString(),
    name = name.trim(),
    description = description.trim(),
    recharge = recharge?.trim().orEmpty()
)

fun Monster.toDto(): MonsterDto = MonsterDto(
    id = id,
    name = name,
    size = size,
    type = type,
    subtype = subtype,
    alignment = alignment,
    habitat = habitat,
    treasure = treasure,
    source = source,
    ac = ac,
    acNote = acNote,
    initiativeBonus = initiativeBonus,
    hp = hp,
    hitDice = hitDice,
    speed = speed,
    abilities = AbilityScoresDto(
        str = abilities.str,
        dex = abilities.dex,
        con = abilities.con,
        int = abilities.int,
        wis = abilities.wis,
        cha = abilities.cha
    ),
    saves = AbilitySavesDto(
        str = saves.str,
        dex = saves.dex,
        con = saves.con,
        int = saves.int,
        wis = saves.wis,
        cha = saves.cha
    ),
    skills = skills,
    vulnerabilities = vulnerabilities,
    resistances = resistances,
    damageImmunities = damageImmunities,
    conditionImmunities = conditionImmunities,
    senses = senses,
    languages = languages,
    cr = cr,
    xp = xp,
    lairXp = lairXp,
    proficiencyBonus = proficiencyBonus,
    traits = traits.map { it.toDto() },
    actions = actions.map { it.toDto() },
    bonusActions = bonusActions.map { it.toDto() },
    reactions = reactions.map { it.toDto() },
    legendaryUses = legendaryUses,
    legendaryNote = legendaryNote,
    legendaryActions = legendaryActions.map { it.toDto() },
    lore = lore,
    tags = tags,
    imageAsset = imageAsset,
    imageUri = imageUri
)

fun MonsterFeature.toDto(): MonsterFeatureDto = MonsterFeatureDto(
    name = name,
    description = description,
    recharge = recharge
)
