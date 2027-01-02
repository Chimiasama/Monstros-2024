package com.example.data.model

import java.util.UUID
import kotlin.math.abs
import kotlin.math.max
import kotlin.random.Random

enum class EncounterDifficulty(val label: String) {
    TRIVIAL("Trivial"),
    LOW("Baixa"),
    MODERATE("Moderada"),
    HIGH("Alta"),
    EXTREME("Extrema")
}

enum class TargetDifficulty(val label: String) {
    LOW("Baixa"),
    MODERATE("Moderada"),
    HIGH("Alta")
}

enum class EncounterFormat(val label: String, val subtitle: String) {
    SOLO_BOSS("Chefe Solo", "1 criatura imponente"),
    BOSS_AND_MINIONS("Chefe + Lacaios", "1 líder e escolta"),
    BALANCED_SQUAD("Esquadrão", "2 a 4 monstros variados"),
    HORDE("Horda", "Grupo numeroso")
}

enum class TacticalRole(val label: String) {
    LENDARIO("Lendário"),
    CONJURADOR("Conjurador"),
    ATIRADOR("Distância"),
    BRUTO("Corpo a Corpo"),
    LACAIO("Lacaio")
}

data class PartyConfig(
    val memberLevels: List<Int> = listOf(5, 5, 5, 5),
    val mixedMode: Boolean = false
) {
    val size: Int get() = memberLevels.size.coerceAtLeast(1)
    val averageLevel: Double get() = if (memberLevels.isEmpty()) 1.0 else memberLevels.average()
    val uniformLevel: Int get() = memberLevels.firstOrNull()?.coerceIn(1, 20) ?: 1

    companion object {
        fun uniform(count: Int, level: Int): PartyConfig {
            val safeCount = count.coerceIn(1, 12)
            val safeLevel = level.coerceIn(1, 20)
            return PartyConfig(memberLevels = List(safeCount) { safeLevel }, mixedMode = false)
        }
    }
}

data class EncounterEntry(
    val monsterId: String,
    val quantity: Int = 1,
    val locked: Boolean = false
)

data class SavedEncounter(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Novo Encontro",
    val notes: String = "",
    val inLair: Boolean = false,
    val party: PartyConfig = PartyConfig(),
    val entries: List<EncounterEntry> = emptyList(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class ActiveEncounterDraft(
    val id: String? = null,
    val title: String = "Novo Encontro",
    val notes: String = "",
    val inLair: Boolean = false,
    val party: PartyConfig = PartyConfig(),
    val entries: List<EncounterEntry> = emptyList()
)

data class EncounterGeneratorFilters(
    val targetDifficulty: TargetDifficulty = TargetDifficulty.MODERATE,
    val format: EncounterFormat = EncounterFormat.BALANCED_SQUAD,
    val typeFilter: String? = null,
    val sourceFilter: String? = null,
    val habitatFilter: String? = null,
    val favoritesOnly: Boolean = false,
    val allowLargeHorde: Boolean = false
)

enum class WarningSeverity { INFO, WARNING }

data class EncounterWarning(
    val severity: WarningSeverity,
    val message: String
)

data class EncounterBudget(
    val low: Int,
    val moderate: Int,
    val high: Int
) {
    fun forTarget(target: TargetDifficulty): Int = when (target) {
        TargetDifficulty.LOW -> low
        TargetDifficulty.MODERATE -> moderate
        TargetDifficulty.HIGH -> high
    }
}

data class EncounterEvaluation(
    val totalXp: Int,
    val budget: EncounterBudget,
    val difficulty: EncounterDifficulty,
    val totalMonsters: Int,
    val hasLairBonusApplied: Boolean,
    val warnings: List<EncounterWarning>
) {
    val progressFraction: Float
        get() = if (budget.high <= 0) 0f else (totalXp.toFloat() / budget.high.toFloat()).coerceIn(0f, 1.35f)
}

data class CombatantState(
    val id: String = UUID.randomUUID().toString(),
    val monsterId: String? = null,
    val displayName: String,
    val isHero: Boolean = false,
    val initiative: Int = 10,
    val initiativeBonus: Int = 0,
    val maxHp: Int = 10,
    val currentHp: Int = 10,
    val ac: Int = 10,
    val conditions: Set<String> = emptySet()
) {
    val isDefeated: Boolean get() = currentHp <= 0
    val isBloodied: Boolean get() = !isHero && currentHp > 0 && maxHp > 1 && currentHp <= maxHp / 2
}

object Srd52EncounterEngine {

    /**
     * Official D&D 5.5 (2024 DMG / SRD 5.2) XP Budget per Character by level (1..20).
     * Multi-monster XP multipliers from 2014 were removed in 2024.
     */
    val XP_BUDGET_PER_CHARACTER: Map<Int, EncounterBudget> = mapOf(
        1 to EncounterBudget(50, 75, 100),
        2 to EncounterBudget(100, 150, 200),
        3 to EncounterBudget(150, 225, 400),
        4 to EncounterBudget(250, 375, 500),
        5 to EncounterBudget(500, 750, 1100),
        6 to EncounterBudget(600, 1000, 1400),
        7 to EncounterBudget(750, 1300, 1700),
        8 to EncounterBudget(1000, 1700, 2100),
        9 to EncounterBudget(1300, 2000, 2600),
        10 to EncounterBudget(1600, 2300, 3100),
        11 to EncounterBudget(1900, 2900, 4100),
        12 to EncounterBudget(2200, 3700, 4700),
        13 to EncounterBudget(2600, 4200, 5400),
        14 to EncounterBudget(2900, 4900, 6200),
        15 to EncounterBudget(3300, 5400, 7800),
        16 to EncounterBudget(3800, 6100, 9800),
        17 to EncounterBudget(4500, 7200, 11700),
        18 to EncounterBudget(5000, 8700, 14200),
        19 to EncounterBudget(5500, 10700, 17200),
        20 to EncounterBudget(6400, 13200, 22000)
    )

    val CONDITIONS_55 = listOf(
        "Agarrado",
        "Amedrontado",
        "Atordoado",
        "Caído",
        "Cego",
        "Concentração",
        "Contido",
        "Enfeitiçado",
        "Envenenado",
        "Exaustão",
        "Incapacitado",
        "Inconsciente",
        "Invisível",
        "Paralisado",
        "Petrificado",
        "Surdo"
    )

    fun partyBudget(party: PartyConfig): EncounterBudget {
        var low = 0
        var moderate = 0
        var high = 0
        val levels = if (party.memberLevels.isEmpty()) listOf(1) else party.memberLevels
        for (rawLvl in levels) {
            val lvl = rawLvl.coerceIn(1, 20)
            val b = XP_BUDGET_PER_CHARACTER[lvl] ?: EncounterBudget(50, 75, 100)
            low += b.low
            moderate += b.moderate
            high += b.high
        }
        return EncounterBudget(low = low, moderate = moderate, high = high)
    }

    fun effectiveXp(monster: Monster, inLair: Boolean): Int {
        if (inLair && monster.lairXp != null && monster.lairXp > 0) {
            return monster.lairXp
        }
        if (monster.xp > 0) return monster.xp
        return Dnd55Rules.xpForCr(monster.cr)
    }

    fun inferTacticalRole(monster: Monster): TacticalRole {
        if (monster.legendaryUses > 0 || monster.legendaryActions.isNotEmpty()) {
            return TacticalRole.LENDARIO
        }
        val allText = buildString {
            monster.actions.forEach { append(it.name).append(' ').append(it.description).append(' ') }
            monster.traits.forEach { append(it.name).append(' ').append(it.description).append(' ') }
        }.lowercase()
        if (allText.contains("conjuração") || allText.contains("truque") || allText.contains("à vontade:")) {
            return TacticalRole.CONJURADOR
        }
        if (allText.contains("à distância") || allText.contains("arco") || allText.contains("besta") || allText.contains("raio")) {
            return TacticalRole.ATIRADOR
        }
        if (monster.crSortValue <= 0.5 && monster.hp <= 22) {
            return TacticalRole.LACAIO
        }
        return TacticalRole.BRUTO
    }

    fun evaluate(
        party: PartyConfig,
        entries: List<EncounterEntry>,
        monstersById: Map<String, Monster>,
        inLair: Boolean
    ): EncounterEvaluation {
        val budget = partyBudget(party)
        var totalXp = 0
        var totalMonsters = 0
        var lairApplied = false
        var maxCr = 0.0
        var maxCrMonsterName: String? = null

        for (entry in entries) {
            if (entry.quantity <= 0) continue
            val m = monstersById[entry.monsterId] ?: continue
            val xp = effectiveXp(m, inLair)
            if (inLair && m.lairXp != null && m.lairXp > 0) {
                lairApplied = true
            }
            totalXp += xp * entry.quantity
            totalMonsters += entry.quantity
            if (m.crSortValue > maxCr) {
                maxCr = m.crSortValue
                maxCrMonsterName = m.name
            }
        }

        val difficulty = when {
            totalMonsters == 0 || totalXp == 0 -> EncounterDifficulty.TRIVIAL
            totalXp < (budget.low * 0.75) -> EncounterDifficulty.TRIVIAL
            totalXp <= budget.low -> EncounterDifficulty.LOW
            totalXp <= budget.moderate -> EncounterDifficulty.MODERATE
            totalXp <= budget.high -> EncounterDifficulty.HIGH
            else -> EncounterDifficulty.EXTREME
        }

        val warnings = mutableListOf<EncounterWarning>()
        if (totalMonsters > party.size * 2) {
            warnings += EncounterWarning(
                severity = WarningSeverity.WARNING,
                message = "Atenção à economia de ações: $totalMonsters monstros (> 2 por herói) pode deixar o combate muito mais letal que o XP sugere."
            )
        }
        val avgLvl = party.averageLevel
        if (maxCrMonsterName != null && (
                (avgLvl <= 4.0 && maxCr >= avgLvl + 2.0) ||
                (avgLvl > 4.0 && maxCr >= avgLvl + 5.0)
            )
        ) {
            warnings += EncounterWarning(
                severity = WarningSeverity.WARNING,
                message = "$maxCrMonsterName tem ND bem acima do nível médio do grupo (${String.format("%.1f", avgLvl)}) — risco de abater um herói em um golpe."
            )
        }
        if (totalMonsters > 0 && inLair && !lairApplied) {
            warnings += EncounterWarning(
                severity = WarningSeverity.INFO,
                message = "Nenhuma criatura deste encontro possui bônus de XP de covil (lairXp)."
            )
        }

        return EncounterEvaluation(
            totalXp = totalXp,
            budget = budget,
            difficulty = difficulty,
            totalMonsters = totalMonsters,
            hasLairBonusApplied = lairApplied,
            warnings = warnings
        )
    }

    /**
     * Generates a balanced encounter matching the requested SRD 5.2 XP budget and format,
     * preserving any locked entries already present in the draft.
     */
    fun generate(
        allMonsters: List<Monster>,
        party: PartyConfig,
        currentEntries: List<EncounterEntry>,
        inLair: Boolean,
        filters: EncounterGeneratorFilters,
        random: Random = Random.Default
    ): Result<List<EncounterEntry>> {
        val monstersById = allMonsters.associateBy { it.id }
        val lockedEntries = currentEntries.filter { it.locked && it.quantity > 0 && monstersById.containsKey(it.monsterId) }
        val lockedXp = lockedEntries.sumOf { entry ->
            val m = monstersById.getValue(entry.monsterId)
            effectiveXp(m, inLair) * entry.quantity
        }
        val lockedCount = lockedEntries.sumOf { it.quantity }

        val targetXp = partyBudget(party).forTarget(filters.targetDifficulty)
        val remainingXp = targetXp - lockedXp
        if (remainingXp <= 0) {
            return if (lockedEntries.isNotEmpty()) {
                Result.success(lockedEntries)
            } else {
                Result.failure(IllegalStateException("Orçamento de XP insuficiente."))
            }
        }

        val candidates = allMonsters.filter { m ->
            val xp = effectiveXp(m, inLair)
            if (xp <= 0 || xp > remainingXp * 1.15) return@filter false
            if (filters.favoritesOnly && !m.isFavorite) return@filter false
            if (!filters.typeFilter.isNullOrBlank() && !m.type.equals(filters.typeFilter, ignoreCase = true)) return@filter false
            if (!filters.sourceFilter.isNullOrBlank() && !m.source.equals(filters.sourceFilter, ignoreCase = true)) return@filter false
            if (!filters.habitatFilter.isNullOrBlank()) {
                val hab = m.habitat.lowercase()
                if (!hab.contains(filters.habitatFilter.lowercase())) return@filter false
            }
            true
        }

        if (candidates.isEmpty()) {
            return Result.failure(
                IllegalStateException("Nenhum monstro compatível com esses filtros e orçamento (${Dnd55Rules.formatXp(remainingXp)} XP). Tente afrouxar um filtro.")
            )
        }

        val maxTotalMonsters = if (filters.allowLargeHorde) {
            max(12, party.size * 4)
        } else {
            max(2, party.size * 2)
        }
        val maxAdditional = (maxTotalMonsters - lockedCount).coerceAtLeast(1)

        val generated = when (filters.format) {
            EncounterFormat.SOLO_BOSS -> pickSolo(candidates, remainingXp, inLair, random)
            EncounterFormat.BOSS_AND_MINIONS -> pickBossAndMinions(candidates, remainingXp, maxAdditional, inLair, random)
            EncounterFormat.BALANCED_SQUAD -> pickSquad(candidates, remainingXp, maxAdditional, inLair, random)
            EncounterFormat.HORDE -> pickHorde(candidates, remainingXp, maxAdditional, inLair, random)
        }

        val merged = mergeEntries(lockedEntries + generated)
        return Result.success(merged)
    }

    private fun pickSolo(
        candidates: List<Monster>,
        budget: Int,
        inLair: Boolean,
        random: Random
    ): List<EncounterEntry> {
        val sorted = candidates.shuffled(random).sortedBy { abs(effectiveXp(it, inLair) - budget) }
        val pool = sorted.take(6)
        val pick = pool[random.nextInt(pool.size)]
        return listOf(EncounterEntry(monsterId = pick.id, quantity = 1))
    }

    private fun pickBossAndMinions(
        candidates: List<Monster>,
        budget: Int,
        maxAdditional: Int,
        inLair: Boolean,
        random: Random
    ): List<EncounterEntry> {
        if (maxAdditional <= 1) return pickSolo(candidates, budget, inLair, random)
        val bossMin = (budget * 0.35).toInt()
        val bossMax = (budget * 0.72).toInt()
        val maxMinions = (maxAdditional - 1).coerceAtMost(6).coerceAtLeast(1)

        fun trueMinionsFor(boss: Monster): List<Monster> {
            val bossXp = effectiveXp(boss, inLair)
            val minionBudget = budget - bossXp
            val maxEachForTwo = minionBudget / 2
            val maxEachRelative = (bossXp * 0.70).toInt()
            return candidates.filter {
                val mxp = effectiveXp(it, inLair)
                it.id != boss.id && mxp <= maxEachForTwo && mxp <= maxEachRelative
            }
        }

        val shuffled = candidates.shuffled(random)
        val rawBossPool = shuffled
            .filter { effectiveXp(it, inLair) in bossMin..bossMax }
            .sortedByDescending { if (it.legendaryUses > 0) 1 else 0 }
            .ifEmpty { shuffled.filter { effectiveXp(it, inLair) <= budget } }
        if (rawBossPool.isEmpty()) return pickSolo(candidates, budget, inLair, random)

        // Prefer bosses that leave room for at least 2 strictly weaker minions
        val bossPoolWithTrueMinions = if (maxMinions >= 2) {
            rawBossPool.filter { trueMinionsFor(it).isNotEmpty() }
        } else {
            emptyList()
        }
        val bossPool = bossPoolWithTrueMinions.ifEmpty { rawBossPool }
        val boss = bossPool[random.nextInt(bossPool.size.coerceAtMost(12))]
        val bossXp = effectiveXp(boss, inLair)
        val minionBudget = budget - bossXp

        // Tier 1: >= 2 minions strictly weaker (<= 70% of boss XP)
        val strictMinionPool = if (maxMinions >= 2) trueMinionsFor(boss) else emptyList()
        // Tier 2: any creature <= bossXp and <= minionBudget (used only for tiny filtered pools)
        val fallbackMinionPool = candidates.filter {
            it.id != boss.id &&
                effectiveXp(it, inLair) <= minionBudget &&
                effectiveXp(it, inLair) <= bossXp
        }
        val minionPool = strictMinionPool.ifEmpty { fallbackMinionPool }
        if (minionPool.isEmpty()) {
            return listOf(EncounterEntry(monsterId = boss.id, quantity = 1))
        }

        // Choose a minion whose quantity fits neatly inside minionBudget and maxMinions
        val scoredAll = minionPool.shuffled(random).mapNotNull { m ->
            val mxp = effectiveXp(m, inLair)
            val qty = (minionBudget / mxp).coerceIn(1, maxMinions)
            val diff = abs(minionBudget - mxp * qty)
            if (qty <= 0) null else Triple(m, qty, diff)
        }
        val scoredMulti = scoredAll.filter { it.second >= 2 }
        val scored = scoredMulti.ifEmpty { scoredAll }.sortedBy { it.third }

        if (scored.isEmpty()) return listOf(EncounterEntry(monsterId = boss.id, quantity = 1))
        val top = scored.take(10)
        val (minion, qty, _) = top[random.nextInt(top.size)]
        return listOf(
            EncounterEntry(monsterId = boss.id, quantity = 1),
            EncounterEntry(monsterId = minion.id, quantity = qty)
        )
    }

    private fun pickSquad(
        candidates: List<Monster>,
        budget: Int,
        maxAdditional: Int,
        inLair: Boolean,
        random: Random
    ): List<EncounterEntry> {
        val result = mutableListOf<EncounterEntry>()
        var remaining = budget
        var countLeft = maxAdditional.coerceAtLeast(1)
        val chosenRoles = mutableSetOf<TacticalRole>()
        val usedIds = mutableSetOf<String>()
        val targetSlots = 3.coerceAtMost(countLeft)

        var step = 0
        while (step < targetSlots && countLeft > 0 && remaining > 0) {
            val slotTarget = remaining / (targetSlots - step).coerceAtLeast(1)
            val pool = candidates.filter {
                val xp = effectiveXp(it, inLair)
                xp <= remaining && xp >= (slotTarget * 0.35).toInt().coerceAtLeast(10) && it.id !in usedIds
            }.ifEmpty {
                candidates.filter { effectiveXp(it, inLair) <= remaining && it.id !in usedIds }
            }
            if (pool.isEmpty()) break

            val rolePreferred = pool.filter { inferTacticalRole(it) !in chosenRoles }.ifEmpty { pool }
            val closest = rolePreferred.shuffled(random).sortedBy { abs(effectiveXp(it, inLair) - slotTarget) }.take(10)
            val pick = closest[random.nextInt(closest.size)]
            val pickXp = effectiveXp(pick, inLair)
            result += EncounterEntry(monsterId = pick.id, quantity = 1)
            usedIds += pick.id
            chosenRoles += inferTacticalRole(pick)
            remaining -= pickXp
            countLeft -= 1
            step++
        }

        // Top off slightly with 1 extra copy of cheapest picked monster if budget remains
        if (result.isNotEmpty() && countLeft > 0 && remaining > 0) {
            val byId = candidates.associateBy { it.id }
            val extra = result
                .mapNotNull { entry -> byId[entry.monsterId]?.let { entry to effectiveXp(it, inLair) } }
                .filter { it.second <= remaining * 1.1 }
                .minByOrNull { abs(remaining - it.second) }
            if (extra != null) {
                val qtyCanAdd = (remaining / extra.second).coerceIn(1, countLeft)
                result += EncounterEntry(monsterId = extra.first.monsterId, quantity = qtyCanAdd)
            }
        }

        return if (result.isEmpty()) pickSolo(candidates, budget, inLair, random) else mergeEntries(result)
    }

    private fun pickHorde(
        candidates: List<Monster>,
        budget: Int,
        maxAdditional: Int,
        inLair: Boolean,
        random: Random
    ): List<EncounterEntry> {
        val targetMaxEach = (budget / 3).coerceAtLeast(25)
        val swarmPool = candidates
            .filter { effectiveXp(it, inLair) <= targetMaxEach }
            .ifEmpty { candidates }
        val scored = swarmPool.shuffled(random).map { m ->
            val mxp = effectiveXp(m, inLair)
            val qty = (budget / mxp).coerceIn(1, maxAdditional.coerceAtLeast(2))
            Triple(m, qty, abs(budget - mxp * qty))
        }.filter { it.second >= 2 }.sortedBy { it.third }

        if (scored.isEmpty()) return pickSquad(candidates, budget, maxAdditional, inLair, random)
        val top = scored.take(10)
        val (pick, qty, _) = top[random.nextInt(top.size)]
        return listOf(EncounterEntry(monsterId = pick.id, quantity = qty))
    }

    private fun mergeEntries(raw: List<EncounterEntry>): List<EncounterEntry> {
        val map = LinkedHashMap<String, EncounterEntry>()
        for (entry in raw) {
            if (entry.quantity <= 0) continue
            val existing = map[entry.monsterId]
            map[entry.monsterId] = if (existing == null) {
                entry
            } else {
                existing.copy(
                    quantity = existing.quantity + entry.quantity,
                    locked = existing.locked || entry.locked
                )
            }
        }
        return map.values.toList()
    }

    fun buildCombatants(
        entries: List<EncounterEntry>,
        monstersById: Map<String, Monster>,
        random: Random = Random.Default
    ): List<CombatantState> {
        val list = mutableListOf<CombatantState>()
        for (entry in entries) {
            val m = monstersById[entry.monsterId] ?: continue
            val qty = entry.quantity.coerceAtLeast(1)
            for (i in 1..qty) {
                val initRoll = random.nextInt(1, 21) + m.initiativeBonus
                list += CombatantState(
                    monsterId = m.id,
                    displayName = if (qty > 1) "${m.name} #$i" else m.name,
                    isHero = false,
                    initiative = initRoll,
                    initiativeBonus = m.initiativeBonus,
                    maxHp = m.hp.coerceAtLeast(1),
                    currentHp = m.hp.coerceAtLeast(1),
                    ac = m.ac
                )
            }
        }
        return list.sortedWith(compareByDescending<CombatantState> { it.initiative }.thenByDescending { it.initiativeBonus }.thenBy { it.displayName })
    }
}
