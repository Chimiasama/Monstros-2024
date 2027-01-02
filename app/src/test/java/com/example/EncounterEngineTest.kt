package com.example

import com.example.data.model.CombatantState
import com.example.data.model.EncounterDifficulty
import com.example.data.model.EncounterEntry
import com.example.data.model.EncounterFormat
import com.example.data.model.EncounterGeneratorFilters
import com.example.data.model.Monster
import com.example.data.model.PartyConfig
import com.example.data.model.Srd52EncounterEngine
import com.example.data.model.TargetDifficulty
import com.example.data.model.WarningSeverity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class EncounterEngineTest {

    private fun monster(
        id: String,
        name: String,
        cr: String = "1",
        xp: Int = 200,
        lairXp: Int? = null,
        type: String = "Humanoide",
        source: String = "Manual dos Monstros 2024",
        habitat: String = "Floresta",
        hp: Int = 20,
        ac: Int = 13,
        isFavorite: Boolean = false,
        legendaryUses: Int = 0
    ): Monster = Monster(
        id = id,
        name = name,
        cr = cr,
        xp = xp,
        lairXp = lairXp,
        type = type,
        source = source,
        habitat = habitat,
        hp = hp,
        ac = ac,
        isFavorite = isFavorite,
        legendaryUses = legendaryUses
    )

    private val sampleCatalog = listOf(
        monster("goblin", "Goblin", cr = "1/4", xp = 50, hp = 10, ac = 13, habitat = "Floresta, Colina"),
        monster("orc", "Orc", cr = "1/2", xp = 100, hp = 15, ac = 13, habitat = "Montanha"),
        monster("ogre", "Ogro", cr = "2", xp = 450, hp = 59, ac = 11, type = "Gigante", habitat = "Colina"),
        monster("hobgoblin-capt", "Capitão Hobgoblin", cr = "3", xp = 700, hp = 58, ac = 17, isFavorite = true),
        monster("young-dragon", "Dragão Vermelho Jovem", cr = "10", xp = 5900, lairXp = 7200, type = "Dragão", hp = 178, ac = 18, legendaryUses = 3, isFavorite = true),
        monster("boss-lair", "Beholder", cr = "13", xp = 10000, lairXp = 11500, type = "Aberração", hp = 190, ac = 18, legendaryUses = 3),
        monster("zero-xp", "Criatura Sem XP", cr = "2", xp = 0, hp = 30, ac = 12)
    )

    @Test
    fun partyBudget_uniformAndMixed_matchesSrd52Table() {
        val lvl1 = Srd52EncounterEngine.partyBudget(PartyConfig.uniform(4, 1))
        assertEquals(200, lvl1.low)
        assertEquals(300, lvl1.moderate)
        assertEquals(400, lvl1.high)

        val lvl5 = Srd52EncounterEngine.partyBudget(PartyConfig.uniform(4, 5))
        assertEquals(2000, lvl5.low)
        assertEquals(3000, lvl5.moderate)
        assertEquals(4400, lvl5.high)

        val lvl10 = Srd52EncounterEngine.partyBudget(PartyConfig.uniform(4, 10))
        assertEquals(6400, lvl10.low)
        assertEquals(9200, lvl10.moderate)
        assertEquals(12400, lvl10.high)

        val lvl4 = Srd52EncounterEngine.partyBudget(PartyConfig.uniform(4, 4))
        assertEquals(1000, lvl4.low)
        assertEquals(1500, lvl4.moderate)
        assertEquals(2000, lvl4.high)

        val lvl20 = Srd52EncounterEngine.partyBudget(PartyConfig.uniform(4, 20))
        assertEquals(25600, lvl20.low)
        assertEquals(52800, lvl20.moderate)
        assertEquals(88000, lvl20.high)

        // Mixed party: levels 1, 5, 10, 20
        val mixed = Srd52EncounterEngine.partyBudget(PartyConfig(listOf(1, 5, 10, 20), mixedMode = true))
        assertEquals(50 + 500 + 1600 + 6400, mixed.low)
        assertEquals(75 + 750 + 2300 + 13200, mixed.moderate)
        assertEquals(100 + 1100 + 3100 + 22000, mixed.high)
    }

    @Test
    fun effectiveXp_handlesLairAndZeroXpFallback() {
        val dragon = sampleCatalog.first { it.id == "young-dragon" }
        assertEquals(5900, Srd52EncounterEngine.effectiveXp(dragon, inLair = false))
        assertEquals(7200, Srd52EncounterEngine.effectiveXp(dragon, inLair = true))

        val zeroXp = sampleCatalog.first { it.id == "zero-xp" }
        assertEquals(450, Srd52EncounterEngine.effectiveXp(zeroXp, inLair = false))
    }

    @Test
    fun evaluate_assignsTiersAndWarningsWithout2014Multiplier() {
        val byId = sampleCatalog.associateBy { it.id }
        val party5 = PartyConfig.uniform(4, 5) // 2000 / 3000 / 4400

        val trivial = Srd52EncounterEngine.evaluate(party5, listOf(EncounterEntry("goblin", 2)), byId, false)
        assertEquals(100, trivial.totalXp)
        assertEquals(EncounterDifficulty.TRIVIAL, trivial.difficulty)

        val low = Srd52EncounterEngine.evaluate(party5, listOf(EncounterEntry("ogre", 4)), byId, false)
        assertEquals(1800, low.totalXp)
        assertEquals(EncounterDifficulty.LOW, low.difficulty)

        val moderate = Srd52EncounterEngine.evaluate(party5, listOf(EncounterEntry("hobgoblin-capt", 4)), byId, false)
        assertEquals(2800, moderate.totalXp)
        assertEquals(EncounterDifficulty.MODERATE, moderate.difficulty)

        val high = Srd52EncounterEngine.evaluate(party5, listOf(EncounterEntry("ogre", 8)), byId, false)
        assertEquals(3600, high.totalXp)
        assertEquals(EncounterDifficulty.HIGH, high.difficulty)

        // Action economy warning (> 2x party size = > 8 for party of 4)
        val horde = Srd52EncounterEngine.evaluate(party5, listOf(EncounterEntry("goblin", 9)), byId, false)
        assertEquals(450, horde.totalXp) // NO 2014 multiplier applied!
        assertTrue(horde.warnings.any { it.severity == WarningSeverity.WARNING && it.message.contains("economia") })

        // Lethality warning for low-level party facing high-CR monster
        val party1 = PartyConfig.uniform(4, 1)
        val lethal = Srd52EncounterEngine.evaluate(party1, listOf(EncounterEntry("hobgoblin-capt", 1)), byId, false)
        assertEquals(EncounterDifficulty.EXTREME, lethal.difficulty)
        assertTrue(lethal.warnings.any { it.severity == WarningSeverity.WARNING && it.message.contains("ND") })
    }

    @Test
    fun generate_respectsAllFormatsFiltersAndLocks() {
        val party = PartyConfig.uniform(4, 5)
        val locked = listOf(EncounterEntry("goblin", quantity = 2, locked = true))
        val rng = Random(42)

        EncounterFormat.entries.forEach { format ->
            val result = Srd52EncounterEngine.generate(
                allMonsters = sampleCatalog,
                party = party,
                currentEntries = locked,
                inLair = false,
                filters = EncounterGeneratorFilters(
                    targetDifficulty = TargetDifficulty.MODERATE,
                    format = format
                ),
                random = rng
            )
            assertTrue("Expected success for $format", result.isSuccess)
            val entries = result.getOrThrow()
            val goblinEntry = entries.firstOrNull { it.monsterId == "goblin" }
            assertTrue("Locked goblin entry must be preserved for $format", goblinEntry != null && goblinEntry.locked && goblinEntry.quantity >= 2)
        }

        // Favorites-only filter
        val favOnly = Srd52EncounterEngine.generate(
            allMonsters = sampleCatalog,
            party = party,
            currentEntries = emptyList(),
            inLair = false,
            filters = EncounterGeneratorFilters(
                targetDifficulty = TargetDifficulty.LOW,
                format = EncounterFormat.SOLO_BOSS,
                favoritesOnly = true
            ),
            random = rng
        ).getOrThrow()
        assertEquals("hobgoblin-capt", favOnly.single().monsterId)
    }

    @Test
    fun buildCombatants_expandsQuantitiesSortsDescendingAndFlagsBloodied() {
        val byId = sampleCatalog.associateBy { it.id }
        val combatants = Srd52EncounterEngine.buildCombatants(
            entries = listOf(
                EncounterEntry("goblin", quantity = 2),
                EncounterEntry("ogre", quantity = 1)
            ),
            monstersById = byId,
            random = Random(7)
        )
        assertEquals(3, combatants.size)
        assertTrue(combatants.any { it.displayName == "Goblin #1" })
        assertTrue(combatants.any { it.displayName == "Goblin #2" })
        assertTrue(combatants.any { it.displayName == "Ogro" })
        for (i in 0 until combatants.lastIndex) {
            assertTrue(combatants[i].initiative >= combatants[i + 1].initiative)
        }

        val full = CombatantState(displayName = "Ogro", maxHp = 60, currentHp = 60)
        assertFalse(full.isBloodied)
        assertFalse(full.isDefeated)

        val bloodied = full.copy(currentHp = 30)
        assertTrue(bloodied.isBloodied)
        assertFalse(bloodied.isDefeated)

        val defeated = full.copy(currentHp = 0)
        assertFalse(defeated.isBloodied)
        assertTrue(defeated.isDefeated)
    }

    @Test
    fun bossAndMinions_for4xLvl4Humanoids_prefersMultipleWeakerMinions() {
        val humanoids = listOf(
            monster("bandit", "Bandido", cr = "1/8", xp = 25, hp = 11),
            monster("scout", "Batedor", cr = "1/2", xp = 100, hp = 16),
            monster("thug", "Rufião", cr = "1/2", xp = 100, hp = 32),
            monster("spy", "Espião", cr = "1", xp = 200, hp = 27),
            monster("pirate", "Pirata", cr = "1", xp = 200, hp = 33),
            monster("bandit-capt", "Capitão Bandido", cr = "2", xp = 450, hp = 52),
            monster("druid", "Druida", cr = "2", xp = 450, hp = 44),
            monster("knight", "Cavaleiro", cr = "3", xp = 700, hp = 52),
            monster("scout-capt", "Capitão Batedor", cr = "3", xp = 700, hp = 66),
            monster("guard-capt", "Capitão da Guarda", cr = "4", xp = 1100, hp = 75)
        )
        val byId = humanoids.associateBy { it.id }
        val party4 = PartyConfig.uniform(4, 4) // 1000 / 1500 / 2000
        val rng = Random(123)

        TargetDifficulty.entries.forEach { diff ->
            repeat(50) {
                val entries = Srd52EncounterEngine.generate(
                    allMonsters = humanoids,
                    party = party4,
                    currentEntries = emptyList(),
                    inLair = false,
                    filters = EncounterGeneratorFilters(
                        targetDifficulty = diff,
                        format = EncounterFormat.BOSS_AND_MINIONS,
                        typeFilter = "Humanoide"
                    ),
                    random = rng
                ).getOrThrow()

                assertEquals("Expected boss + 1 minion group for $diff", 2, entries.size)
                val boss = byId.getValue(entries[0].monsterId)
                val minion = byId.getValue(entries[1].monsterId)
                val minionQty = entries[1].quantity
                assertEquals(1, entries[0].quantity)
                assertTrue("Expected >= 2 minions for $diff, got $minionQty of ${minion.name} with boss ${boss.name}", minionQty >= 2)
                assertTrue(
                    "Expected minion (${minion.xp}) <= 70% of boss (${boss.xp}) for $diff",
                    minion.xp <= (boss.xp * 0.70).toInt()
                )
            }
        }
    }

    @Test
    fun generate_shufflesEqualXpCandidatesAcrossSources() {
        val equalCrMonsters = (1..20).map { i ->
            monster(
                id = "alpha-$i",
                name = "Alpha $i",
                cr = "4",
                xp = 1100,
                source = "Arcana Unleashed"
            )
        } + (1..20).map { i ->
            monster(
                id = "mm24-$i",
                name = "MM24 $i",
                cr = "4",
                xp = 1100,
                source = "Monster Manual 2024"
            )
        }
        val byId = equalCrMonsters.associateBy { it.id }
        val party4 = PartyConfig.uniform(4, 4)
        val rng = Random(99)
        var pickedMm24 = 0
        repeat(60) {
            val res = Srd52EncounterEngine.generate(
                allMonsters = equalCrMonsters,
                party = party4,
                currentEntries = emptyList(),
                inLair = false,
                filters = EncounterGeneratorFilters(
                    targetDifficulty = TargetDifficulty.MODERATE,
                    format = EncounterFormat.SOLO_BOSS
                ),
                random = rng
            ).getOrThrow()
            if (byId.getValue(res.single().monsterId).source == "Monster Manual 2024") {
                pickedMm24++
            }
        }
        assertTrue("Expected MM24 monsters to be sampled across ties, got $pickedMm24/60", pickedMm24 >= 10)
    }
}
