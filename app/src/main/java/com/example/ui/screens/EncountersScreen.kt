package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ActiveEncounterDraft
import com.example.data.model.Dnd55Rules
import com.example.data.model.EncounterEntry
import com.example.data.model.EncounterFormat
import com.example.data.model.EncounterGeneratorFilters
import com.example.data.model.Monster
import com.example.data.model.SavedEncounter
import com.example.data.model.Srd52EncounterEngine
import com.example.data.model.TargetDifficulty
import com.example.ui.components.CreatureArtView
import com.example.ui.components.DifficultyThermometerCard
import com.example.ui.components.EncounterGeneratorCard
import com.example.ui.components.EncounterMonsterPickerSheet
import com.example.ui.components.PartyConfigCard
import com.example.ui.export.EncounterPdfContext
import com.example.ui.theme.LocalStatMonoStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EncountersScreen(
    allMonsters: List<Monster>,
    availableSources: List<String>,
    draft: ActiveEncounterDraft,
    savedEncounters: List<SavedEncounter>,
    generatorFilters: EncounterGeneratorFilters,
    isCombatActive: Boolean,
    onSetTitle: (String) -> Unit,
    onSetNotes: (String) -> Unit,
    onSetInLair: (Boolean) -> Unit,
    onSetUniformParty: (Int, Int) -> Unit,
    onToggleMixedParty: (Boolean) -> Unit,
    onAddPartyMember: () -> Unit,
    onRemovePartyMember: (Int) -> Unit,
    onSetPartyMemberLevel: (Int, Int) -> Unit,
    onAddMonster: (Monster) -> Unit,
    onUpdateQuantity: (String, Int) -> Unit,
    onToggleLock: (String) -> Unit,
    onRemoveMonster: (String) -> Unit,
    onClearDraft: () -> Unit,
    onSaveEncounter: (String?) -> Unit,
    onLoadEncounter: (SavedEncounter) -> Unit,
    onDuplicateEncounter: (SavedEncounter) -> Unit,
    onDeleteEncounter: (String) -> Unit,
    onTargetDifficulty: (TargetDifficulty) -> Unit,
    onFormat: (EncounterFormat) -> Unit,
    onTypeFilter: (String?) -> Unit,
    onSourceFilter: (String?) -> Unit,
    onHabitatFilter: (String?) -> Unit,
    onFavoritesOnly: (Boolean) -> Unit,
    onAllowLargeHorde: (Boolean) -> Unit,
    onGenerate: () -> Unit,
    onStartCombat: (SavedEncounter?) -> Unit,
    onResumeCombat: () -> Unit,
    onExportPdf: (String, List<Monster>, EncounterPdfContext) -> Unit,
    onOpenMonsterDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val monstersById = remember(allMonsters) { allMonsters.associateBy { it.id } }
    val evaluation = remember(draft.party, draft.entries, monstersById, draft.inLair) {
        Srd52EncounterEngine.evaluate(draft.party, draft.entries, monstersById, draft.inLair)
    }
    val availableHabitats = remember(allMonsters) {
        allMonsters.asSequence()
            .flatMap { it.habitat.split(",").asSequence() }
            .map { it.substringBefore("(").trim() }
            .filter { it.isNotBlank() && !it.equals("Qualquer", ignoreCase = true) }
            .distinct()
            .sorted()
            .toList()
    }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Montar, 1 = Gerar, 2 = Salvos
    var showPicker by remember { mutableStateOf(false) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var saveTitleInput by remember(draft.title) { mutableStateOf(draft.title) }

    fun exportDraftPdf() {
        val qtyMap = LinkedHashMap<String, Int>()
        val uniqueMonsters = mutableListOf<Monster>()
        draft.entries.forEach { entry ->
            val m = monstersById[entry.monsterId] ?: return@forEach
            if (!qtyMap.containsKey(m.id)) uniqueMonsters += m
            qtyMap[m.id] = (qtyMap[m.id] ?: 0) + entry.quantity.coerceAtLeast(1)
        }
        if (uniqueMonsters.isEmpty()) return
        val ctx = EncounterPdfContext(
            title = draft.title,
            notes = draft.notes,
            party = draft.party,
            evaluation = evaluation,
            inLair = draft.inLair,
            quantitiesByMonsterId = qtyMap
        )
        onExportPdf(draft.title, uniqueMonsters, ctx)
    }

    fun exportSavedPdf(saved: SavedEncounter) {
        val qtyMap = LinkedHashMap<String, Int>()
        val uniqueMonsters = mutableListOf<Monster>()
        saved.entries.forEach { entry ->
            val m = monstersById[entry.monsterId] ?: return@forEach
            if (!qtyMap.containsKey(m.id)) uniqueMonsters += m
            qtyMap[m.id] = (qtyMap[m.id] ?: 0) + entry.quantity.coerceAtLeast(1)
        }
        if (uniqueMonsters.isEmpty()) return
        val savedEval = Srd52EncounterEngine.evaluate(saved.party, saved.entries, monstersById, saved.inLair)
        val ctx = EncounterPdfContext(
            title = saved.title,
            notes = saved.notes,
            party = saved.party,
            evaluation = savedEval,
            inLair = saved.inLair,
            quantitiesByMonsterId = qtyMap
        )
        onExportPdf(saved.title, uniqueMonsters, ctx)
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 840.dp

        if (isWide) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    modifier = Modifier.weight(0.46f)
                ) {
                    item {
                        Text(
                            text = stringResource(R.string.encounters_title),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    item {
                        PartyConfigCard(
                            party = draft.party,
                            onSetUniform = onSetUniformParty,
                            onToggleMixed = onToggleMixedParty,
                            onAddMember = onAddPartyMember,
                            onRemoveMember = onRemovePartyMember,
                            onSetMemberLevel = onSetPartyMemberLevel
                        )
                    }
                    item {
                        EncounterGeneratorCard(
                            filters = generatorFilters,
                            availableSources = availableSources,
                            availableHabitats = availableHabitats,
                            hasLockedEntries = draft.entries.any { it.locked },
                            onTargetDifficulty = onTargetDifficulty,
                            onFormat = onFormat,
                            onType = onTypeFilter,
                            onSource = onSourceFilter,
                            onHabitat = onHabitatFilter,
                            onFavoritesOnly = onFavoritesOnly,
                            onAllowLargeHorde = onAllowLargeHorde,
                            onGenerate = onGenerate
                        )
                    }
                }
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    modifier = Modifier.weight(0.54f)
                ) {
                    item {
                        DifficultyThermometerCard(
                            evaluation = evaluation,
                            inLair = draft.inLair,
                            onInLairChange = onSetInLair
                        )
                    }
                    item {
                        EncounterActionsRow(
                            hasEntries = draft.entries.isNotEmpty(),
                            isCombatActive = isCombatActive,
                            onAddClick = { showPicker = true },
                            onSaveClick = {
                                saveTitleInput = draft.title
                                showSaveDialog = true
                            },
                            onStartCombat = { onStartCombat(null) },
                            onResumeCombat = onResumeCombat,
                            onExportPdf = { exportDraftPdf() },
                            onClear = onClearDraft
                        )
                    }
                    if (draft.entries.isEmpty()) {
                        item {
                            EmptyEncounterCard(
                                onAddClick = { showPicker = true },
                                onGenerateClick = onGenerate
                            )
                        }
                    } else {
                        items(draft.entries, key = { it.monsterId }) { entry ->
                            val monster = monstersById[entry.monsterId]
                            if (monster != null) {
                                EncounterEntryRow(
                                    entry = entry,
                                    monster = monster,
                                    inLair = draft.inLair,
                                    onOpenDetail = { onOpenMonsterDetail(monster.id) },
                                    onDecrement = { onUpdateQuantity(entry.monsterId, -1) },
                                    onIncrement = { onUpdateQuantity(entry.monsterId, 1) },
                                    onToggleLock = { onToggleLock(entry.monsterId) },
                                    onRemove = { onRemoveMonster(entry.monsterId) }
                                )
                            }
                        }
                    }
                    if (savedEncounters.isNotEmpty()) {
                        item {
                            Text(
                                text = "Encontros Salvos (${savedEncounters.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                        items(savedEncounters, key = { it.id }) { saved ->
                            SavedEncounterCard(
                                encounter = saved,
                                monstersById = monstersById,
                                onLoad = { onLoadEncounter(saved) },
                                onStartCombat = { onStartCombat(saved) },
                                onDuplicate = { onDuplicateEncounter(saved) },
                                onExportPdf = { exportSavedPdf(saved) },
                                onDelete = { onDeleteEncounter(saved.id) }
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.encounters_title),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        if (isCombatActive) {
                            FilledTonalButton(
                                onClick = onResumeCombat,
                                modifier = Modifier.testTag("resume_combat_button")
                            ) {
                                Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Combate")
                            }
                        }
                    }
                }

                item {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        val labels = listOf("Montar", "Gerar", "Salvos (${savedEncounters.size})")
                        labels.forEachIndexed { idx, label ->
                            SegmentedButton(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                shape = SegmentedButtonDefaults.itemShape(index = idx, count = labels.size),
                                modifier = Modifier.testTag("encounter_tab_$idx")
                            ) {
                                Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }

                if (selectedTab != 2) {
                    item {
                        DifficultyThermometerCard(
                            evaluation = evaluation,
                            inLair = draft.inLair,
                            onInLairChange = onSetInLair
                        )
                    }
                }

                when (selectedTab) {
                    0 -> {
                        item {
                            PartyConfigCard(
                                party = draft.party,
                                onSetUniform = onSetUniformParty,
                                onToggleMixed = onToggleMixedParty,
                                onAddMember = onAddPartyMember,
                                onRemoveMember = onRemovePartyMember,
                                onSetMemberLevel = onSetPartyMemberLevel
                            )
                        }
                        item {
                            EncounterActionsRow(
                                hasEntries = draft.entries.isNotEmpty(),
                                isCombatActive = isCombatActive,
                                onAddClick = { showPicker = true },
                                onSaveClick = {
                                    saveTitleInput = draft.title
                                    showSaveDialog = true
                                },
                                onStartCombat = { onStartCombat(null) },
                                onResumeCombat = onResumeCombat,
                                onExportPdf = { exportDraftPdf() },
                                onClear = onClearDraft
                            )
                        }
                        if (draft.entries.isEmpty()) {
                            item {
                                EmptyEncounterCard(
                                    onAddClick = { showPicker = true },
                                    onGenerateClick = { selectedTab = 1 }
                                )
                            }
                        } else {
                            items(draft.entries, key = { it.monsterId }) { entry ->
                                val monster = monstersById[entry.monsterId]
                                if (monster != null) {
                                    EncounterEntryRow(
                                        entry = entry,
                                        monster = monster,
                                        inLair = draft.inLair,
                                        onOpenDetail = { onOpenMonsterDetail(monster.id) },
                                        onDecrement = { onUpdateQuantity(entry.monsterId, -1) },
                                        onIncrement = { onUpdateQuantity(entry.monsterId, 1) },
                                        onToggleLock = { onToggleLock(entry.monsterId) },
                                        onRemove = { onRemoveMonster(entry.monsterId) }
                                    )
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }

                    1 -> {
                        item {
                            EncounterGeneratorCard(
                                filters = generatorFilters,
                                availableSources = availableSources,
                                availableHabitats = availableHabitats,
                                hasLockedEntries = draft.entries.any { it.locked },
                                onTargetDifficulty = onTargetDifficulty,
                                onFormat = onFormat,
                                onType = onTypeFilter,
                                onSource = onSourceFilter,
                                onHabitat = onHabitatFilter,
                                onFavoritesOnly = onFavoritesOnly,
                                onAllowLargeHorde = onAllowLargeHorde,
                                onGenerate = {
                                    onGenerate()
                                    selectedTab = 0
                                }
                            )
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }

                    2 -> {
                        if (savedEncounters.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    tonalElevation = 1.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.BookmarkBorder,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(40.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = stringResource(R.string.empty_saved_encounters_title),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = stringResource(R.string.empty_saved_encounters_hint),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            items(savedEncounters, key = { it.id }) { saved ->
                                SavedEncounterCard(
                                    encounter = saved,
                                    monstersById = monstersById,
                                    onLoad = {
                                        onLoadEncounter(saved)
                                        selectedTab = 0
                                    },
                                    onStartCombat = { onStartCombat(saved) },
                                    onDuplicate = { onDuplicateEncounter(saved) },
                                    onExportPdf = { exportSavedPdf(saved) },
                                    onDelete = { onDeleteEncounter(saved.id) }
                                )
                            }
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }

    if (showPicker) {
        EncounterMonsterPickerSheet(
            allMonsters = allMonsters,
            inLair = draft.inLair,
            partyBudgetHigh = evaluation.budget.high,
            onAddMonster = onAddMonster,
            onDismiss = { showPicker = false }
        )
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Salvar Encontro") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = saveTitleInput,
                        onValueChange = { saveTitleInput = it },
                        label = { Text("Nome do encontro") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("save_encounter_title_input")
                    )
                    OutlinedTextField(
                        value = draft.notes,
                        onValueChange = onSetNotes,
                        label = { Text("Notas (sala, tesouro, armadilhas)") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSetTitle(saveTitleInput)
                        onSaveEncounter(saveTitleInput)
                        showSaveDialog = false
                    },
                    modifier = Modifier.testTag("save_encounter_confirm_button")
                ) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun EncounterActionsRow(
    hasEntries: Boolean,
    isCombatActive: Boolean,
    onAddClick: () -> Unit,
    onSaveClick: () -> Unit,
    onStartCombat: () -> Unit,
    onResumeCombat: () -> Unit,
    onExportPdf: () -> Unit,
    onClear: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onAddClick,
                modifier = Modifier.weight(1f).height(48.dp).testTag("encounter_add_monster_button")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Monstro")
            }
            if (hasEntries) {
                FilledTonalButton(
                    onClick = onStartCombat,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("start_combat_button")
                ) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Combate")
                }
            } else if (isCombatActive) {
                FilledTonalButton(
                    onClick = onResumeCombat,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Retomar")
                }
            }
        }
        if (hasEntries) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onSaveClick,
                    modifier = Modifier.weight(1f).testTag("encounter_save_button")
                ) {
                    Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Salvar", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onExportPdf,
                    modifier = Modifier.weight(1f).testTag("encounter_export_pdf_button")
                ) {
                    Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PDF", maxLines = 1)
                }
                IconButton(
                    onClick = onClear,
                    modifier = Modifier.testTag("encounter_clear_button")
                ) {
                    Icon(Icons.Outlined.RestartAlt, contentDescription = "Limpar encontro")
                }
            }
        }
    }
}

@Composable
private fun EmptyEncounterCard(
    onAddClick: () -> Unit,
    onGenerateClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Shield,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.empty_encounter_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.empty_encounter_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onAddClick) { Text("Escolher") }
                Button(onClick = onGenerateClick) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Sugerir")
                }
            }
        }
    }
}

@Composable
private fun EncounterEntryRow(
    entry: EncounterEntry,
    monster: Monster,
    inLair: Boolean,
    onOpenDetail: () -> Unit,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onToggleLock: () -> Unit,
    onRemove: () -> Unit
) {
    val unitXp = Srd52EncounterEngine.effectiveXp(monster, inLair)
    val role = remember(monster.id) { Srd52EncounterEngine.inferTacticalRole(monster) }
    Surface(
        shape = RoundedCornerShape(14.dp),
        tonalElevation = 1.dp,
        border = BorderStroke(
            width = 1.dp,
            color = if (entry.locked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onOpenDetail)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CreatureArtView(
                    monster = monster,
                    modifier = Modifier.size(46.dp).clip(RoundedCornerShape(10.dp))
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = monster.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "ND ${monster.cr} • ${role.label} • CA ${monster.ac} • PV ${monster.hp}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${entry.quantity}× ${Dnd55Rules.formatXp(unitXp)} = ${Dnd55Rules.formatXp(unitXp * entry.quantity)} XP",
                        style = LocalStatMonoStyle.current.copy(
                            fontSize = MaterialTheme.typography.labelMedium.fontSize,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
                IconButton(onClick = onToggleLock) {
                    Icon(
                        imageVector = if (entry.locked) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                        contentDescription = if (entry.locked) "Destravar monstro" else "Travar ao rerolar",
                        tint = if (entry.locked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDecrement) {
                        Icon(Icons.Outlined.Remove, contentDescription = "Menos 1", modifier = Modifier.size(18.dp))
                    }
                    Text(
                        text = "${entry.quantity}×",
                        style = LocalStatMonoStyle.current.copy(fontWeight = FontWeight.Bold)
                    )
                    IconButton(onClick = onIncrement) {
                        Icon(Icons.Outlined.Add, contentDescription = "Mais 1", modifier = Modifier.size(18.dp))
                    }
                }
                IconButton(onClick = onRemove) {
                    Icon(
                        Icons.Outlined.DeleteOutline,
                        contentDescription = "Remover ${monster.name}",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedEncounterCard(
    encounter: SavedEncounter,
    monstersById: Map<String, Monster>,
    onLoad: () -> Unit,
    onStartCombat: () -> Unit,
    onDuplicate: () -> Unit,
    onExportPdf: () -> Unit,
    onDelete: () -> Unit
) {
    val eval = remember(encounter, monstersById) {
        Srd52EncounterEngine.evaluate(encounter.party, encounter.entries, monstersById, encounter.inLair)
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onLoad)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.BookmarkAdded, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(encounter.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${encounter.party.size} heróis • ${eval.totalMonsters} monstros • ${Dnd55Rules.formatXp(eval.totalXp)} XP (${eval.difficulty.label})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (encounter.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = encounter.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onLoad) { Text("Editar") }
                TextButton(onClick = onStartCombat) { Text("Combate") }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onDuplicate) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = "Duplicar", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onExportPdf) {
                    Icon(Icons.Outlined.PictureAsPdf, contentDescription = "Exportar PDF", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Excluir", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
