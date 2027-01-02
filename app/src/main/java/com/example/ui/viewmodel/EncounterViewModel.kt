package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppContainer
import com.example.data.model.ActiveEncounterDraft
import com.example.data.model.CombatantState
import com.example.data.model.EncounterEntry
import com.example.data.model.EncounterFormat
import com.example.data.model.EncounterGeneratorFilters
import com.example.data.model.Monster
import com.example.data.model.PartyConfig
import com.example.data.model.SavedEncounter
import com.example.data.model.Srd52EncounterEngine
import com.example.data.model.TargetDifficulty
import com.example.data.repository.EncounterRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

data class CombatUiState(
    val isActive: Boolean = false,
    val encounterTitle: String = "Combate",
    val round: Int = 1,
    val activeTurnIndex: Int = 0,
    val combatants: List<CombatantState> = emptyList()
)

class EncounterViewModel(
    private val repository: EncounterRepository
) : ViewModel() {

    private val _draft = MutableStateFlow(ActiveEncounterDraft())
    val draft: StateFlow<ActiveEncounterDraft> = _draft.asStateFlow()

    private val _savedEncounters = MutableStateFlow<List<SavedEncounter>>(emptyList())
    val savedEncounters: StateFlow<List<SavedEncounter>> = _savedEncounters.asStateFlow()

    private val _generatorFilters = MutableStateFlow(EncounterGeneratorFilters())
    val generatorFilters: StateFlow<EncounterGeneratorFilters> = _generatorFilters.asStateFlow()

    private val _combatState = MutableStateFlow(CombatUiState())
    val combatState: StateFlow<CombatUiState> = _combatState.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        viewModelScope.launch {
            val loadedDraft = repository.activeDraft.first()
            _draft.value = loadedDraft
            repository.savedEncounters.collect { list ->
                _savedEncounters.value = list.sortedByDescending { it.updatedAt }
            }
        }
    }

    private fun updateDraft(transform: (ActiveEncounterDraft) -> ActiveEncounterDraft) {
        _draft.update(transform)
        val snapshot = _draft.value
        viewModelScope.launch {
            repository.saveDraft(snapshot)
        }
    }

    fun setTitle(title: String) = updateDraft { it.copy(title = title) }
    fun setNotes(notes: String) = updateDraft { it.copy(notes = notes) }
    fun setInLair(inLair: Boolean) = updateDraft { it.copy(inLair = inLair) }

    fun setUniformParty(count: Int, level: Int) = updateDraft {
        it.copy(party = PartyConfig.uniform(count, level))
    }

    fun toggleMixedParty(mixed: Boolean) = updateDraft { draft ->
        val p = draft.party
        if (mixed == p.mixedMode) return@updateDraft draft
        if (mixed) {
            draft.copy(party = p.copy(mixedMode = true))
        } else {
            val avgLvl = p.averageLevel.toInt().coerceIn(1, 20)
            draft.copy(party = PartyConfig.uniform(p.size, avgLvl))
        }
    }

    fun addPartyMember() = updateDraft { draft ->
        if (draft.party.memberLevels.size >= 12) return@updateDraft draft
        val lastLvl = draft.party.memberLevels.lastOrNull() ?: 5
        draft.copy(party = draft.party.copy(memberLevels = draft.party.memberLevels + lastLvl, mixedMode = true))
    }

    fun removePartyMember(index: Int) = updateDraft { draft ->
        val list = draft.party.memberLevels
        if (list.size <= 1 || index !in list.indices) return@updateDraft draft
        draft.copy(party = draft.party.copy(memberLevels = list.toMutableList().apply { removeAt(index) }))
    }

    fun setPartyMemberLevel(index: Int, level: Int) = updateDraft { draft ->
        val list = draft.party.memberLevels
        if (index !in list.indices) return@updateDraft draft
        val next = list.toMutableList().apply { this[index] = level.coerceIn(1, 20) }
        draft.copy(party = draft.party.copy(memberLevels = next))
    }

    fun addMonster(monster: Monster) {
        updateDraft { draft ->
            val existing = draft.entries.firstOrNull { it.monsterId == monster.id }
            val updatedEntries = if (existing == null) {
                draft.entries + EncounterEntry(monsterId = monster.id, quantity = 1)
            } else {
                draft.entries.map {
                    if (it.monsterId == monster.id) it.copy(quantity = (it.quantity + 1).coerceAtMost(30)) else it
                }
            }
            draft.copy(entries = updatedEntries)
        }
        _messages.tryEmit("${monster.name} adicionado ao encontro!")
    }

    fun updateQuantity(monsterId: String, delta: Int) = updateDraft { draft ->
        val next = draft.entries.mapNotNull { entry ->
            if (entry.monsterId != monsterId) entry
            else {
                val q = entry.quantity + delta
                if (q <= 0) null else entry.copy(quantity = q.coerceAtMost(30))
            }
        }
        draft.copy(entries = next)
    }

    fun toggleLock(monsterId: String) = updateDraft { draft ->
        draft.copy(
            entries = draft.entries.map {
                if (it.monsterId == monsterId) it.copy(locked = !it.locked) else it
            }
        )
    }

    fun removeMonster(monsterId: String) = updateDraft { draft ->
        draft.copy(entries = draft.entries.filterNot { it.monsterId == monsterId })
    }

    fun clearDraft() = updateDraft {
        ActiveEncounterDraft(
            title = "Novo Encontro",
            notes = "",
            inLair = false,
            party = it.party,
            entries = emptyList()
        )
    }

    // Generator filters
    fun setTargetDifficulty(diff: TargetDifficulty) = _generatorFilters.update { it.copy(targetDifficulty = diff) }
    fun setFormat(format: EncounterFormat) = _generatorFilters.update { it.copy(format = format) }
    fun setTypeFilter(type: String?) = _generatorFilters.update { it.copy(typeFilter = type) }
    fun setSourceFilter(source: String?) = _generatorFilters.update { it.copy(sourceFilter = source) }
    fun setHabitatFilter(habitat: String?) = _generatorFilters.update { it.copy(habitatFilter = habitat) }
    fun setFavoritesOnly(favOnly: Boolean) = _generatorFilters.update { it.copy(favoritesOnly = favOnly) }
    fun setAllowLargeHorde(allow: Boolean) = _generatorFilters.update { it.copy(allowLargeHorde = allow) }

    fun generateEncounter(allMonsters: List<Monster>, onSuccess: () -> Unit = {}) {
        val current = _draft.value
        val result = Srd52EncounterEngine.generate(
            allMonsters = allMonsters,
            party = current.party,
            currentEntries = current.entries,
            inLair = current.inLair,
            filters = _generatorFilters.value
        )
        result.onSuccess { generatedEntries ->
            updateDraft { it.copy(entries = generatedEntries) }
            val label = _generatorFilters.value.format.label
            _messages.tryEmit("Encontro gerado ($label)!")
            onSuccess()
        }.onFailure { err ->
            _messages.tryEmit(err.message ?: "Não foi possível gerar um encontro com esses filtros.")
        }
    }

    fun saveCurrentEncounter(customTitle: String? = null) {
        val current = _draft.value
        if (current.entries.isEmpty()) {
            _messages.tryEmit("Adicione pelo menos um monstro antes de salvar.")
            return
        }
        val title = (customTitle ?: current.title).trim().ifBlank { "Encontro sem nome" }
        val targetId = current.id ?: UUID.randomUUID().toString()
        val saved = SavedEncounter(
            id = targetId,
            title = title,
            notes = current.notes.trim(),
            inLair = current.inLair,
            party = current.party,
            entries = current.entries,
            updatedAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            val next = _savedEncounters.value
                .filterNot { it.id == targetId }
                .let { listOf(saved) + it }
            repository.saveEncountersList(next)
            updateDraft { it.copy(id = targetId, title = title) }
            _messages.tryEmit("Encontro \"$title\" salvo!")
        }
    }

    fun loadEncounter(encounter: SavedEncounter) {
        updateDraft {
            ActiveEncounterDraft(
                id = encounter.id,
                title = encounter.title,
                notes = encounter.notes,
                inLair = encounter.inLair,
                party = encounter.party,
                entries = encounter.entries
            )
        }
        _messages.tryEmit("\"${encounter.title}\" carregado!")
    }

    fun duplicateEncounter(encounter: SavedEncounter) {
        val copy = encounter.copy(
            id = UUID.randomUUID().toString(),
            title = "${encounter.title} (Cópia)",
            updatedAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.saveEncountersList(listOf(copy) + _savedEncounters.value)
            _messages.tryEmit("Encontro duplicado!")
        }
    }

    fun deleteEncounter(encounterId: String) {
        viewModelScope.launch {
            val next = _savedEncounters.value.filterNot { it.id == encounterId }
            repository.saveEncountersList(next)
            if (_draft.value.id == encounterId) {
                updateDraft { it.copy(id = null) }
            }
            _messages.tryEmit("Encontro excluído.")
        }
    }

    // Combat Tracker
    fun startCombat(allMonsters: List<Monster>, savedEncounter: SavedEncounter? = null) {
        val entries = savedEncounter?.entries ?: _draft.value.entries
        val title = savedEncounter?.title ?: _draft.value.title.ifBlank { "Combate" }
        val monstersById = allMonsters.associateBy { it.id }
        val list = Srd52EncounterEngine.buildCombatants(entries, monstersById)
        if (list.isEmpty()) {
            _messages.tryEmit("Adicione monstros antes de iniciar o combate.")
            return
        }
        _combatState.value = CombatUiState(
            isActive = true,
            encounterTitle = title,
            round = 1,
            activeTurnIndex = 0,
            combatants = list
        )
    }

    fun endCombat() {
        _combatState.value = CombatUiState()
    }

    fun nextTurn() {
        _combatState.update { state ->
            if (state.combatants.isEmpty()) return@update state
            val nextIdx = (state.activeTurnIndex + 1) % state.combatants.size
            val nextRound = if (nextIdx == 0) state.round + 1 else state.round
            state.copy(activeTurnIndex = nextIdx, round = nextRound)
        }
    }

    fun prevTurn() {
        _combatState.update { state ->
            if (state.combatants.isEmpty()) return@update state
            val prevIdx = if (state.activeTurnIndex == 0) state.combatants.lastIndex else state.activeTurnIndex - 1
            val prevRound = if (state.activeTurnIndex == 0) (state.round - 1).coerceAtLeast(1) else state.round
            state.copy(activeTurnIndex = prevIdx, round = prevRound)
        }
    }

    fun rerollInitiatives() {
        _combatState.update { state ->
            val currentId = state.combatants.getOrNull(state.activeTurnIndex)?.id
            val updated = state.combatants.map { c ->
                if (c.isHero) c else c.copy(initiative = Random.nextInt(1, 21) + c.initiativeBonus)
            }.sortedWith(compareByDescending<CombatantState> { it.initiative }.thenByDescending { it.initiativeBonus }.thenBy { it.displayName })
            val newIndex = currentId?.let { id -> updated.indexOfFirst { it.id == id }.takeIf { it >= 0 } } ?: 0
            state.copy(combatants = updated, activeTurnIndex = newIndex)
        }
    }

    fun adjustCombatantHp(combatantId: String, delta: Int) {
        _combatState.update { state ->
            state.copy(
                combatants = state.combatants.map { c ->
                    if (c.id != combatantId) c
                    else c.copy(currentHp = (c.currentHp + delta).coerceIn(0, c.maxHp * 2))
                }
            )
        }
    }

    fun setCombatantInitiative(combatantId: String, newInit: Int) {
        _combatState.update { state ->
            val currentId = state.combatants.getOrNull(state.activeTurnIndex)?.id
            val updated = state.combatants.map { c ->
                if (c.id != combatantId) c else c.copy(initiative = newInit)
            }.sortedWith(compareByDescending<CombatantState> { it.initiative }.thenByDescending { it.initiativeBonus }.thenBy { it.displayName })
            val newIndex = currentId?.let { id -> updated.indexOfFirst { it.id == id }.takeIf { it >= 0 } } ?: 0
            state.copy(combatants = updated, activeTurnIndex = newIndex)
        }
    }

    fun toggleCondition(combatantId: String, condition: String) {
        _combatState.update { state ->
            state.copy(
                combatants = state.combatants.map { c ->
                    if (c.id != combatantId) c
                    else {
                        val next = if (condition in c.conditions) c.conditions - condition else c.conditions + condition
                        c.copy(conditions = next)
                    }
                }
            )
        }
    }

    fun addHeroToCombat(name: String, initiative: Int, ac: Int, maxHp: Int) {
        val cleanName = name.trim().ifBlank { "Herói" }
        _combatState.update { state ->
            val hero = CombatantState(
                displayName = cleanName,
                isHero = true,
                initiative = initiative,
                maxHp = maxHp.coerceAtLeast(1),
                currentHp = maxHp.coerceAtLeast(1),
                ac = ac.coerceAtLeast(1)
            )
            val updated = (state.combatants + hero)
                .sortedWith(compareByDescending<CombatantState> { it.initiative }.thenBy { it.displayName })
            state.copy(combatants = updated)
        }
    }

    fun removeCombatant(combatantId: String) {
        _combatState.update { state ->
            val updated = state.combatants.filterNot { it.id == combatantId }
            val idx = if (updated.isEmpty()) 0 else state.activeTurnIndex.coerceIn(0, updated.lastIndex)
            state.copy(combatants = updated, activeTurnIndex = idx)
        }
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return EncounterViewModel(container.encounterRepository) as T
        }
    }
}
