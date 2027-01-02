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

        val lvl20 = Srd52EncounterEngine.partyBudget(PartyConfig.uniform(4, 20))
        assertEquals(24000, lvl20.low)
        assertEquals(52000, lvl20.moderate)
        assertEquals(88000, lvl20.high)

        // Mixed party: levels 1, 5, 10, 20
        val mixed = Srd52EncounterEngine.partyBudget(PartyConfig(listOf(1, 5, 10, 20), mixedMode = true))
        assertEquals(50 + 500 + 1600 + 6000, mixed.low)
        assertEquals(75 + 750 + 2300 + 13000, mixed.moderate)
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
}
