package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Casino
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Dnd55Rules
import com.example.data.model.EncounterDifficulty
import com.example.data.model.EncounterEvaluation
import com.example.data.model.EncounterFormat
import com.example.data.model.EncounterGeneratorFilters
import com.example.data.model.PartyConfig
import com.example.data.model.TargetDifficulty
import com.example.data.model.WarningSeverity
import com.example.ui.theme.LocalBestiaryColors
import com.example.ui.theme.LocalStatMonoStyle

@Composable
fun DifficultyThermometerCard(
    evaluation: EncounterEvaluation,
    inLair: Boolean,
    onInLairChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val extra = LocalBestiaryColors.current
    val (badgeColor, badgeBg) = when (evaluation.difficulty) {
        EncounterDifficulty.TRIVIAL -> MaterialTheme.colorScheme.onSurfaceVariant to MaterialTheme.colorScheme.surfaceContainerHigh
        EncounterDifficulty.LOW -> extra.successAccent to extra.successAccent.copy(alpha = 0.16f)
        EncounterDifficulty.MODERATE -> extra.goldAccent to extra.goldAccent.copy(alpha = 0.18f)
        EncounterDifficulty.HIGH -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.primaryContainer
        EncounterDifficulty.EXTREME -> MaterialTheme.colorScheme.error to MaterialTheme.colorScheme.errorContainer
    }
    val progress by animateFloatAsState(
        targetValue = evaluation.progressFraction.coerceIn(0f, 1f),
        animationSpec = spring(),
        label = "xp_progress"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${Dnd55Rules.formatXp(evaluation.totalXp)} XP",
                        style = LocalStatMonoStyle.current.copy(
                            fontSize = MaterialTheme.typography.headlineSmall.fontSize,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Text(
                        text = "${evaluation.totalMonsters} criatura(s) • SRD 5.2 (sem multiplicador)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (evaluation.difficulty == EncounterDifficulty.EXTREME && evaluation.budget.high > 0) {
                        val overXp = evaluation.totalXp - evaluation.budget.high
                        val overPct = ((overXp.toFloat() / evaluation.budget.high.toFloat()) * 100f).toInt().coerceAtLeast(1)
                        Text(
                            text = "+${Dnd55Rules.formatXp(overXp)} XP (+$overPct%) acima do limite Alta",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = badgeBg
                ) {
                    Text(
                        text = evaluation.difficulty.label.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeColor)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                BudgetTick("Baixa", evaluation.budget.low, extra.successAccent)
                BudgetTick("Moderada", evaluation.budget.moderate, extra.goldAccent)
                BudgetTick("Alta", evaluation.budget.high, MaterialTheme.colorScheme.primary)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No Covil (usar lairXp)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = inLair,
                    onCheckedChange = onInLairChange,
                    modifier = Modifier.testTag("encounter_lair_switch")
                )
            }

            AnimatedVisibility(visible = evaluation.warnings.isNotEmpty()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    evaluation.warnings.forEach { w ->
                        val isWarn = w.severity == WarningSeverity.WARNING
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isWarn) {
                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                            }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isWarn) Icons.Outlined.WarningAmber else Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = if (isWarn) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = w.message,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isWarn) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BudgetTick(label: String, xp: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.SemiBold)
        Text(
            text = "${Dnd55Rules.formatXp(xp)} XP",
            style = LocalStatMonoStyle.current.copy(
                fontSize = MaterialTheme.typography.labelSmall.fontSize,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}

@Composable
fun PartyConfigCard(
    party: PartyConfig,
    onSetUniform: (Int, Int) -> Unit,
    onToggleMixed: (Boolean) -> Unit,
    onAddMember: () -> Unit,
    onRemoveMember: (Int) -> Unit,
    onSetMemberLevel: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Icon(
                    imageVector = Icons.Outlined.Groups,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Grupo de Heróis",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = party.mixedMode,
                    onClick = { onToggleMixed(!party.mixedMode) },
                    label = { Text("Níveis mistos") },
                    modifier = Modifier.testTag("party_mixed_chip")
                )
            }

            if (!party.mixedMode) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CompactStepper(
                        label = "Heróis",
                        value = party.size,
                        onDecrement = { onSetUniform((party.size - 1).coerceAtLeast(1), party.uniformLevel) },
                        onIncrement = { onSetUniform((party.size + 1).coerceAtMost(12), party.uniformLevel) },
                        tagPrefix = "party_count",
                        modifier = Modifier.weight(1f)
                    )
                    CompactStepper(
                        label = "Nível",
                        value = party.uniformLevel,
                        onDecrement = { onSetUniform(party.size, (party.uniformLevel - 1).coerceAtLeast(1)) },
                        onIncrement = { onSetUniform(party.size, (party.uniformLevel + 1).coerceAtMost(20)) },
                        tagPrefix = "party_level",
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(6.dp))
                party.memberLevels.forEachIndexed { idx, lvl ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Herói ${idx + 1}",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { onSetMemberLevel(idx, lvl - 1) }) {
                            Icon(Icons.Outlined.Remove, contentDescription = "Diminuir nível", modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = "Nv. $lvl",
                            style = LocalStatMonoStyle.current.copy(fontWeight = FontWeight.Bold)
                        )
                        IconButton(onClick = { onSetMemberLevel(idx, lvl + 1) }) {
                            Icon(Icons.Outlined.Add, contentDescription = "Aumentar nível", modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = { onRemoveMember(idx) },
                            enabled = party.memberLevels.size > 1
                        ) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remover herói", modifier = Modifier.size(18.dp))
                        }
                    }
                }
                OutlinedButton(
                    onClick = onAddMember,
                    enabled = party.memberLevels.size < 12,
                    modifier = Modifier.fillMaxWidth().testTag("party_add_member_button")
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Adicionar herói")
                }
            }
        }
    }
}

@Composable
private fun CompactStepper(
    label: String,
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
        ) {
            IconButton(
                onClick = onDecrement,
                modifier = Modifier.testTag("${tagPrefix}_dec")
            ) {
                Icon(Icons.Outlined.Remove, contentDescription = "Diminuir $label", modifier = Modifier.size(18.dp))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = value.toString(),
                    style = LocalStatMonoStyle.current.copy(
                        fontSize = MaterialTheme.typography.titleMedium.fontSize,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            IconButton(
                onClick = onIncrement,
                modifier = Modifier.testTag("${tagPrefix}_inc")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Aumentar $label", modifier = Modifier.size(18.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EncounterGeneratorCard(
    filters: EncounterGeneratorFilters,
    availableSources: List<String>,
    availableHabitats: List<String>,
    hasLockedEntries: Boolean,
    onTargetDifficulty: (TargetDifficulty) -> Unit,
    onFormat: (EncounterFormat) -> Unit,
    onType: (String?) -> Unit,
    onSource: (String?) -> Unit,
    onHabitat: (String?) -> Unit,
    onFavoritesOnly: (Boolean) -> Unit,
    onAllowLargeHorde: (Boolean) -> Unit,
    onGenerate: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Gerador Automático (SRD 5.2)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Text("Dificuldade alvo", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TargetDifficulty.entries.forEach { d ->
                    FilterChip(
                        selected = filters.targetDifficulty == d,
                        onClick = { onTargetDifficulty(d) },
                        label = { Text(d.label) },
                        modifier = Modifier.testTag("gen_diff_${d.name.lowercase()}")
                    )
                }
            }

            Text("Formato do encontro", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                EncounterFormat.entries.forEach { f ->
                    FilterChip(
                        selected = filters.format == f,
                        onClick = { onFormat(f) },
                        label = { Text(f.label) },
                        modifier = Modifier.testTag("gen_format_${f.name.lowercase()}")
                    )
                }
            }

            Text("Filtro por tipo (opcional)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                FilterChip(
                    selected = filters.typeFilter == null,
                    onClick = { onType(null) },
                    label = { Text("Todos") }
                )
                Dnd55Rules.TYPES.forEach { type ->
                    FilterChip(
                        selected = filters.typeFilter == type,
                        onClick = { onType(if (filters.typeFilter == type) null else type) },
                        label = { Text(type) }
                    )
                }
            }

            if (availableSources.isNotEmpty()) {
                Text("Livro / fonte (opcional)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = filters.sourceFilter == null,
                        onClick = { onSource(null) },
                        label = { Text("Todos") }
                    )
                    availableSources.take(8).forEach { src ->
                        val short = src.replace("Monster Manual 2024", "MM24")
                            .replace("Forgotten Realms: ", "FR: ")
                            .replace("Arcana Unleashed Compendium", "AU Comp.")
                            .replace("Arcana Unleashed: ", "AU: ")
                            .replace("World of Warcraft 2026", "WoW")
                        FilterChip(
                            selected = filters.sourceFilter == src,
                            onClick = { onSource(if (filters.sourceFilter == src) null else src) },
                            label = { Text(short) }
                        )
                    }
                }
            }

            if (availableHabitats.isNotEmpty()) {
                Text("Habitat (opcional — 96 fichas)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = filters.habitatFilter == null,
                        onClick = { onHabitat(null) },
                        label = { Text("Qualquer") }
                    )
                    availableHabitats.take(10).forEach { hab ->
                        FilterChip(
                            selected = filters.habitatFilter == hab,
                            onClick = { onHabitat(if (filters.habitatFilter == hab) null else hab) },
                            label = { Text(hab) }
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                FilterChip(
                    selected = filters.favoritesOnly,
                    onClick = { onFavoritesOnly(!filters.favoritesOnly) },
                    label = { Text("Só favoritos") }
                )
                Spacer(modifier = Modifier.width(8.dp))
                FilterChip(
                    selected = filters.allowLargeHorde,
                    onClick = { onAllowLargeHorde(!filters.allowLargeHorde) },
                    label = { Text("Permitir horda > 2×") }
                )
            }

            if (hasLockedEntries) {
                Text(
                    text = "Monstros com cadeado serão mantidos ao rerolar.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Button(
                onClick = onGenerate,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("generate_encounter_button")
            ) {
                Icon(Icons.Outlined.Casino, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (hasLockedEntries) "Rerolar mantendo travados" else "Gerar Encontro")
            }
        }
    }
}
