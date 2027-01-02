package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CombatantState
import com.example.data.model.Srd52EncounterEngine
import com.example.ui.theme.LocalBestiaryColors
import com.example.ui.theme.LocalStatMonoStyle
import com.example.ui.viewmodel.CombatUiState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CombatTrackerScreen(
    state: CombatUiState,
    onBack: () -> Unit,
    onNextTurn: () -> Unit,
    onPrevTurn: () -> Unit,
    onRerollInitiatives: () -> Unit,
    onAdjustHp: (String, Int) -> Unit,
    onSetInitiative: (String, Int) -> Unit,
    onToggleCondition: (String, String) -> Unit,
    onAddHero: (String, Int, Int, Int) -> Unit,
    onRemoveCombatant: (String) -> Unit,
    onEndCombat: () -> Unit,
    onOpenMonsterSheet: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var showAddHero by remember { mutableStateOf(false) }
    var conditionTarget by remember { mutableStateOf<CombatantState?>(null) }
    var initEditTarget by remember { mutableStateOf<CombatantState?>(null) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = {
                    Column {
                        Text(state.encounterTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Rodada ${state.round} • ${state.combatants.size} combatentes",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("combat_back_button")) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                actions = {
                    IconButton(onClick = { showAddHero = true }, modifier = Modifier.testTag("combat_add_hero_button")) {
                        Icon(Icons.Outlined.PersonAdd, contentDescription = "Adicionar herói")
                    }
                    IconButton(onClick = onRerollInitiatives, modifier = Modifier.testTag("combat_reroll_init_button")) {
                        Icon(Icons.Outlined.Casino, contentDescription = "Rerolar iniciativa")
                    }
                }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    OutlinedButton(
                        onClick = onPrevTurn,
                        modifier = Modifier.height(48.dp).testTag("combat_prev_turn_button")
                    ) {
                        Icon(Icons.Outlined.SkipPrevious, contentDescription = "Turno anterior")
                    }
                    Button(
                        onClick = onNextTurn,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("combat_next_turn_button")
                    ) {
                        Text("Próximo Turno")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Outlined.SkipNext, contentDescription = null)
                    }
                    TextButton(
                        onClick = {
                            onEndCombat()
                            onBack()
                        },
                        modifier = Modifier.height(48.dp).testTag("combat_end_button")
                    ) {
                        Text("Encerrar", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(state.combatants, key = { _, c -> c.id }) { idx, c ->
                val isCurrent = idx == state.activeTurnIndex
                CombatantCard(
                    combatant = c,
                    isActiveTurn = isCurrent,
                    onAdjustHp = { delta -> onAdjustHp(c.id, delta) },
                    onEditInit = { initEditTarget = c },
                    onOpenConditions = { conditionTarget = c },
                    onToggleCondition = { cond -> onToggleCondition(c.id, cond) },
                    onOpenSheet = { c.monsterId?.let(onOpenMonsterSheet) },
                    onRemove = { onRemoveCombatant(c.id) }
                )
            }
        }
    }

    if (showAddHero) {
        var name by remember { mutableStateOf("") }
        var init by remember { mutableStateOf("12") }
        var ac by remember { mutableStateOf("16") }
        var hp by remember { mutableStateOf("35") }
        AlertDialog(
            onDismissRequest = { showAddHero = false },
            title = { Text("Adicionar Herói") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nome") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = init,
                            onValueChange = { init = it.filter { ch -> ch.isDigit() || ch == '-' } },
                            label = { Text("Inic.") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = ac,
                            onValueChange = { ac = it.filter(Char::isDigit) },
                            label = { Text("CA") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = hp,
                            onValueChange = { hp = it.filter(Char::isDigit) },
                            label = { Text("PV") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAddHero(name, init.toIntOrNull() ?: 10, ac.toIntOrNull() ?: 10, hp.toIntOrNull() ?: 10)
                    showAddHero = false
                }) { Text("Adicionar") }
            },
            dismissButton = { TextButton(onClick = { showAddHero = false }) { Text("Cancelar") } }
        )
    }

    conditionTarget?.let { target ->
        val live = state.combatants.firstOrNull { it.id == target.id } ?: target
        AlertDialog(
            onDismissRequest = { conditionTarget = null },
            title = { Text("Condições — ${live.displayName}") },
            text = {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Srd52EncounterEngine.CONDITIONS_55.forEach { cond ->
                        FilterChip(
                            selected = cond in live.conditions,
                            onClick = { onToggleCondition(live.id, cond) },
                            label = { Text(cond) }
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { conditionTarget = null }) { Text("Fechar") } }
        )
    }

    initEditTarget?.let { target ->
        var raw by remember(target.id) { mutableStateOf(target.initiative.toString()) }
        AlertDialog(
            onDismissRequest = { initEditTarget = null },
            title = { Text("Iniciativa — ${target.displayName}") },
            text = {
                OutlinedTextField(
                    value = raw,
                    onValueChange = { raw = it.filter { ch -> ch.isDigit() || ch == '-' } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    raw.toIntOrNull()?.let { onSetInitiative(target.id, it) }
                    initEditTarget = null
                }) { Text("Aplicar") }
            },
            dismissButton = { TextButton(onClick = { initEditTarget = null }) { Text("Cancelar") } }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CombatantCard(
    combatant: CombatantState,
    isActiveTurn: Boolean,
    onAdjustHp: (Int) -> Unit,
    onEditInit: () -> Unit,
    onOpenConditions: () -> Unit,
    onToggleCondition: (String) -> Unit,
    onOpenSheet: () -> Unit,
    onRemove: () -> Unit
) {
    val extra = LocalBestiaryColors.current
    val hpFraction = (combatant.currentHp.toFloat() / combatant.maxHp.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val barColor = when {
        combatant.isDefeated -> MaterialTheme.colorScheme.outline
        combatant.isBloodied -> MaterialTheme.colorScheme.error
        else -> extra.successAccent
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        tonalElevation = if (isActiveTurn) 4.dp else 1.dp,
        border = BorderStroke(
            width = if (isActiveTurn) 2.dp else 1.dp,
            color = if (isActiveTurn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (combatant.isHero) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onEditInit)
                ) {
                    Text(
                        text = combatant.initiative.toString(),
                        style = LocalStatMonoStyle.current.copy(
                            fontSize = MaterialTheme.typography.titleMedium.fontSize,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = combatant.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            textDecoration = if (combatant.isDefeated) TextDecoration.LineThrough else TextDecoration.None
                        )
                        if (combatant.isBloodied) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.errorContainer) {
                                Text(
                                    text = "Ensanguentado",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "CA ${combatant.ac} • PV ${combatant.currentHp}/${combatant.maxHp}",
                        style = LocalStatMonoStyle.current.copy(
                            fontSize = MaterialTheme.typography.labelMedium.fontSize,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
                if (combatant.monsterId != null) {
                    IconButton(onClick = onOpenSheet) {
                        Icon(Icons.Outlined.Description, contentDescription = "Abrir ficha", modifier = Modifier.size(20.dp))
                    }
                }
                IconButton(onClick = onRemove) {
                    Icon(Icons.Outlined.Close, contentDescription = "Remover", modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { hpFraction },
                color = barColor,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                strokeCap = StrokeCap.Round,
                modifier = Modifier.fillMaxWidth().height(6.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                HpChip("-5") { onAdjustHp(-5) }
                HpChip("-1") { onAdjustHp(-1) }
                HpChip("+1") { onAdjustHp(1) }
                HpChip("+5") { onAdjustHp(5) }
                Spacer(modifier = Modifier.weight(1f))
                OutlinedButton(onClick = onOpenConditions, modifier = Modifier.height(48.dp)) {
                    Text("Condições")
                }
            }
            AnimatedVisibility(visible = combatant.conditions.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    combatant.conditions.forEach { cond ->
                        FilterChip(
                            selected = true,
                            onClick = { onToggleCondition(cond) },
                            label = { Text(cond) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HpChip(label: String, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.height(48.dp).clickable(onClick = onClick)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp)) {
            Text(
                text = label,
                style = LocalStatMonoStyle.current.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}
