package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppContainer
import com.example.data.local.ThemeMode
import com.example.data.local.UserPreferences
import com.example.data.model.Monster
import com.example.data.model.MonsterOrigin
import com.example.ui.theme.BestiaryPalettes
import com.example.ui.theme.BestiaryThemePalette
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.Normalizer

enum class CrTierFilter(val label: String, val min: Double, val max: Double) {
    ALL("Todos ND", 0.0, 999.0),
    LOW("ND 0–1", 0.0, 1.0),
    TIER1("ND 2–4", 1.01, 4.0),
    TIER2("ND 5–10", 4.01, 10.0),
    TIER3("ND 11–16", 10.01, 16.0),
    EPIC("ND 17+", 16.01, 999.0)
}

enum class SortOrder(val label: String) {
    NAME_ASC("Nome (A–Z)"),
    CR_ASC("ND (Menor → Maior)"),
    CR_DESC("ND (Maior → Menor)"),
    RECENT("Mais recentes")
}

data class MonsterFilterState(
    val query: String = "",
    val selectedType: String? = null,
    val selectedSize: String? = null,
    val selectedSource: String? = null,
    val selectedOrigin: MonsterOrigin? = null,
    val crTier: CrTierFilter = CrTierFilter.ALL,
    val sortOrder: SortOrder = SortOrder.NAME_ASC
) {
    val activeFilterCount: Int
        get() = listOfNotNull(
            selectedType,
            selectedSize,
            selectedSource,
            selectedOrigin,
            crTier.takeIf { it != CrTierFilter.ALL }
        ).size
}

data class LibraryStats(
    val total: Int = 0,
    val compendium: Int = 0,
    val imported: Int = 0,
    val custom: Int = 0,
    val favorites: Int = 0
)

class BestiaryViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val repository = container.monsterRepository
    private val preferences = container.userPreferences

    private val _filters = MutableStateFlow(MonsterFilterState())
    val filters: StateFlow<MonsterFilterState> = _filters.asStateFlow()

    private val _favoriteQuery = MutableStateFlow("")
    val favoriteQuery: StateFlow<String> = _favoriteQuery.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _bundledFiles = MutableStateFlow<List<String>>(emptyList())
    val bundledFiles: StateFlow<List<String>> = _bundledFiles.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val themeMode: StateFlow<ThemeMode> = preferences.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.SYSTEM)

    val paletteId: StateFlow<String> = preferences.paletteId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences.DEFAULT_PALETTE_ID)

    val themePalette: StateFlow<BestiaryThemePalette> = paletteId
        .map { BestiaryPalettes.findById(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BestiaryPalettes.TOMO_CLASSICO)

    val pdfThemeId: StateFlow<String?> = preferences.pdfThemeId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val showPlayerArtName: StateFlow<Boolean> = preferences.showPlayerArtName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val compactCards: StateFlow<Boolean> = preferences.compactCards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val allMonsters: StateFlow<List<Monster>> = repository.allMonsters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredMonsters: StateFlow<List<Monster>> = combine(allMonsters, _filters) { list, filter ->
        applyFilters(list, filter)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteMonsters: StateFlow<List<Monster>> = combine(allMonsters, _favoriteQuery) { list, q ->
        val favs = list.filter { it.isFavorite }
        if (q.isBlank()) favs
        else favs.filter { matchesQuery(it, q.trim()) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableSources: StateFlow<List<String>> = allMonsters
        .map { list ->
            list.map { it.source }.filter { it.isNotBlank() }.distinct()
                .sortedWith(compareBy({ !it.equals("Monster Manual 2024", ignoreCase = true) }, { it.lowercase() }))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val availableSourcesWithCounts: StateFlow<List<Pair<String, Int>>> = allMonsters
        .map { list ->
            list.filter { it.source.isNotBlank() }
                .groupingBy { it.source }
                .eachCount()
                .entries
                .sortedWith(
                    compareBy(
                        { !it.key.equals("Monster Manual 2024", ignoreCase = true) },
                        { it.key.lowercase() }
                    )
                )
                .map { it.key to it.value }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stats: StateFlow<LibraryStats> = allMonsters
        .map { list ->
            LibraryStats(
                total = list.size,
                compendium = list.count { it.origin == MonsterOrigin.COMPENDIUM },
                imported = list.count { it.origin == MonsterOrigin.IMPORTED },
                custom = list.count { it.origin == MonsterOrigin.CUSTOM },
                favorites = list.count { it.isFavorite }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LibraryStats())

    init {
        viewModelScope.launch {
            _bundledFiles.value = repository.listBundledAssetFiles()
            // Auto-sync bundled assets so newly added GitHub JSON books appear automatically offline
            repository.syncBundledAssets(overwriteModified = false)
        }
    }

    fun observeMonster(id: String) = repository.observeMonster(id)

    fun updateSearchQuery(query: String) {
        _filters.update { it.copy(query = query) }
    }

    fun updateFavoriteQuery(query: String) {
        _favoriteQuery.value = query
    }

    fun setTypeFilter(type: String?) {
        _filters.update { it.copy(selectedType = if (it.selectedType == type) null else type) }
    }

    fun setSizeFilter(size: String?) {
        _filters.update { it.copy(selectedSize = if (it.selectedSize == size) null else size) }
    }

    fun setSourceFilter(source: String?) {
        _filters.update { it.copy(selectedSource = if (it.selectedSource == source) null else source) }
    }

    fun setOriginFilter(origin: MonsterOrigin?) {
        _filters.update { it.copy(selectedOrigin = if (it.selectedOrigin == origin) null else origin) }
    }

    fun setCrTierFilter(tier: CrTierFilter) {
        _filters.update { it.copy(crTier = tier) }
    }

    fun setSortOrder(order: SortOrder) {
        _filters.update { it.copy(sortOrder = order) }
    }

    fun clearFilters() {
        _filters.update { MonsterFilterState(query = "", sortOrder = it.sortOrder) }
    }

    fun toggleFavorite(monster: Monster) {
        viewModelScope.launch {
            repository.toggleFavorite(monster.id, !monster.isFavorite)
            val msg = if (!monster.isFavorite) "${monster.name} adicionado aos favoritos"
            else "${monster.name} removido dos favoritos"
            _messages.tryEmit(msg)
        }
    }

    fun saveMonster(monster: Monster, onSaved: (String) -> Unit = {}) {
        viewModelScope.launch {
            repository.saveMonster(monster)
            _messages.tryEmit("Ficha salva: ${monster.name}")
            onSaved(monster.id)
        }
    }

    fun deleteMonster(monster: Monster, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteMonster(monster.id)
            _messages.tryEmit("${monster.name} excluído")
            onDeleted()
        }
    }

    fun duplicateMonster(monster: Monster, onDuplicated: (String) -> Unit = {}) {
        viewModelScope.launch {
            val copy = repository.duplicateMonster(monster)
            _messages.tryEmit("Cópia criada: ${copy.name}")
            onDuplicated(copy.id)
        }
    }

    fun syncBundledAssets(overwriteModified: Boolean) {
        viewModelScope.launch {
            _isBusy.value = true
            _bundledFiles.value = repository.listBundledAssetFiles()
            val result = repository.syncBundledAssets(overwriteModified)
            _isBusy.value = false
            result.onSuccess { summary ->
                val msg = buildString {
                    append("Leitura concluída (${summary.fileName}): ")
                    append("${summary.added} novo(s), ${summary.updated} atualizado(s)")
                    if (summary.skippedModified > 0) {
                        append(", ${summary.skippedModified} editado(s) mantido(s)")
                    }
                    append(".")
                }
                _messages.tryEmit(msg)
            }.onFailure { err ->
                _messages.tryEmit("Erro ao ler JSON da pasta do app: ${err.message}")
            }
        }
    }

    fun importJson(rawJson: String, fileName: String = "Arquivo JSON", overwriteExisting: Boolean = true) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.importFromJson(rawJson, fileName, overwriteExisting)
            _isBusy.value = false
            result.onSuccess { summary ->
                _messages.tryEmit(
                    "Importado: ${summary.added} novo(s) e ${summary.updated} atualizado(s) de ${summary.fileName}."
                )
            }.onFailure { err ->
                _messages.tryEmit("Falha ao importar JSON: ${err.message ?: "formato inválido"}")
            }
        }
    }

    suspend fun getExportAllJson(): String = repository.exportAllAsJson()

    fun getExportSingleJson(monster: Monster): String = repository.exportSingleAsJson(monster)

    suspend fun getSampleSchemaJson(): String = repository.readSampleSchemaFromAssets()

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferences.setThemeMode(mode) }
    }

    fun setPaletteId(id: String) {
        viewModelScope.launch { preferences.setPaletteId(id) }
    }

    fun setPdfThemeId(id: String?) {
        viewModelScope.launch { preferences.setPdfThemeId(id) }
    }

    fun setShowPlayerArtName(show: Boolean) {
        viewModelScope.launch { preferences.setShowPlayerArtName(show) }
    }

    fun setCompactCards(compact: Boolean) {
        viewModelScope.launch { preferences.setCompactCards(compact) }
    }

    fun emitMessage(text: String) {
        _messages.tryEmit(text)
    }

    private fun applyFilters(list: List<Monster>, filter: MonsterFilterState): List<Monster> {
        val query = filter.query.trim()
        val filtered = list.filter { monster ->
            (query.isBlank() || matchesQuery(monster, query)) &&
                (filter.selectedType == null || monster.type.equals(filter.selectedType, ignoreCase = true)) &&
                (filter.selectedSize == null || monster.size.equals(filter.selectedSize, ignoreCase = true)) &&
                (filter.selectedSource == null || monster.source.equals(filter.selectedSource, ignoreCase = true)) &&
                (filter.selectedOrigin == null || monster.origin == filter.selectedOrigin) &&
                (monster.crSortValue >= filter.crTier.min && monster.crSortValue <= filter.crTier.max)
        }

        return when (filter.sortOrder) {
            SortOrder.NAME_ASC -> filtered.sortedBy { it.name.lowercase() }
            SortOrder.CR_ASC -> filtered.sortedWith(compareBy({ it.crSortValue }, { it.name.lowercase() }))
            SortOrder.CR_DESC -> filtered.sortedWith(compareByDescending<Monster> { it.crSortValue }.thenBy { it.name.lowercase() })
            SortOrder.RECENT -> filtered.sortedByDescending { it.updatedAt }
        }
    }

    private fun matchesQuery(monster: Monster, rawQuery: String): Boolean {
        val q = normalizeText(rawQuery)
        if (q.isBlank()) return true

        val crQuery = q.removePrefix("nd").removePrefix("cr").trim()
        if (crQuery.isNotBlank() && normalizeText(monster.cr) == crQuery) return true

        val searchableFields = sequenceOf(
            monster.name,
            monster.type,
            monster.subtype,
            monster.size,
            monster.alignment,
            monster.habitat,
            monster.source,
            monster.skills,
            monster.resistances,
            monster.damageImmunities,
            monster.languages
        )
        if (searchableFields.any { normalizeText(it).contains(q) }) return true
        if (monster.tags.any { normalizeText(it).contains(q) }) return true
        if (monster.traits.any { normalizeText(it.name).contains(q) || normalizeText(it.description).contains(q) }) return true
        if (monster.actions.any { normalizeText(it.name).contains(q) }) return true
        if (monster.bonusActions.any { normalizeText(it.name).contains(q) }) return true
        if (monster.reactions.any { normalizeText(it.name).contains(q) }) return true
        if (monster.legendaryActions.any { normalizeText(it.name).contains(q) }) return true
        return false
    }

    private fun normalizeText(input: String): String {
        if (input.isBlank()) return ""
        return Normalizer.normalize(input, Normalizer.Form.NFD)
            .replace(DIACRITICS_REGEX, "")
            .lowercase()
            .replace('-', ' ')
            .trim()
    }

    companion object {
        private val DIACRITICS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BestiaryViewModel(container) as T
        }
    }
}
