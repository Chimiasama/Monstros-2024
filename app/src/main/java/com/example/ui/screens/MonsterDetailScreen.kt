package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Dnd55Rules
import com.example.data.model.Monster
import com.example.data.model.MonsterFeature
import com.example.ui.components.AcShieldBadge
import com.example.ui.components.CrMedallion
import com.example.ui.components.CreatureArtView
import com.example.ui.components.MiniBadge
import com.example.ui.components.OriginBadge
import com.example.ui.components.PlayerArtLightbox
import com.example.ui.components.SectionHeader
import com.example.ui.components.SourceBookBadge
import com.example.ui.theme.LocalBestiaryColors
import com.example.ui.theme.LocalStatMonoStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MonsterDetailScreen(
    monster: Monster?,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onToggleFavorite: (Monster) -> Unit,
    onDuplicate: (Monster) -> Unit,
    onDelete: (Monster) -> Unit,
    onCopyJson: (Monster) -> Unit,
    onExportJsonFile: (Monster) -> Unit,
    onExportPdf: (Monster) -> Unit,
    onAddToEncounter: (Monster) -> Unit = {},
    showPlayerArtName: Boolean,
    onShowPlayerArtNameChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showLightbox by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = monster?.source?.ifBlank { "Ficha 5.5" } ?: "Ficha",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                actions = {
                    if (monster != null) {
                        IconButton(
                            onClick = { onToggleFavorite(monster) },
                            modifier = Modifier.testTag("detail_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (monster.isFavorite) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = stringResource(R.string.cd_favorite),
                                tint = if (monster.isFavorite) LocalBestiaryColors.current.goldAccent else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = { onEdit(monster.id) },
                            modifier = Modifier.testTag("detail_edit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = stringResource(R.string.cd_edit)
                            )
                        }
                        Box {
                            IconButton(
                                onClick = { showMenu = true },
                                modifier = Modifier.testTag("detail_more_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MoreVert,
                                    contentDescription = "Mais opções"
                                )
                            }
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.action_add_to_encounter)) },
                                    leadingIcon = { Icon(Icons.Outlined.Shield, null) },
                                    onClick = {
                                        showMenu = false
                                        onAddToEncounter(monster)
                                    },
                                    modifier = Modifier.testTag("detail_add_to_encounter_item")
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.action_export_pdf)) },
                                    leadingIcon = { Icon(Icons.Outlined.PictureAsPdf, null) },
                                    onClick = {
                                        showMenu = false
                                        onExportPdf(monster)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Duplicar ficha") },
                                    leadingIcon = { Icon(Icons.Outlined.ContentCopy, null) },
                                    onClick = {
                                        showMenu = false
                                        onDuplicate(monster)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Copiar JSON") },
                                    leadingIcon = { Icon(Icons.Outlined.Share, null) },
                                    onClick = {
                                        showMenu = false
                                        onCopyJson(monster)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Salvar arquivo .json") },
                                    leadingIcon = { Icon(Icons.Outlined.Download, null) },
                                    onClick = {
                                        showMenu = false
                                        onExportJsonFile(monster)
                                    }
                                )
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "Excluir ficha",
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Outlined.DeleteOutline,
                                            null,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    onClick = {
                                        showMenu = false
                                        showDeleteDialog = true
                                    }
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = Color.Transparent,
        modifier = modifier
    ) { innerPadding ->
        if (monster == null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Text(
                    text = "Ficha não encontrada.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            return@Scaffold
        }

        val bestiaryColors = LocalBestiaryColors.current
        var currentHp by remember(monster.id, monster.hp) { mutableIntStateOf(monster.hp) }
        var showHpTracker by remember { mutableStateOf(false) }
        var spentLegendary by remember(monster.id) { mutableIntStateOf(0) }

        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 820.dp)
                    .align(Alignment.TopCenter)
                    .testTag("monster_detail_scroll")
            ) {
                // Artwork hero banner with "Mostrar aos Jogadores" lightbox action
                item(key = "artwork") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(18.dp))
                    ) {
                        CreatureArtView(
                            monster = monster,
                            showTypeCaption = true,
                            onClick = { showLightbox = true },
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("detail_artwork_banner")
                        )
                        Surface(
                            shape = CircleShape,
                            color = Color(0xB80E0E12),
                            border = BorderStroke(1.dp, Color(0x55FFFFFF)),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp)
                                .clip(CircleShape)
                                .clickable { showLightbox = true }
                                .testTag("show_players_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Fullscreen,
                                    contentDescription = null,
                                    tint = Color(0xFFF6F1E9),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.action_show_players),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFF6F1E9)
                                )
                            }
                        }
                    }
                }

                // Header card framed like 2024 Monster Manual stat block
                item(key = "header") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.5.dp, bestiaryColors.statRule.copy(alpha = 0.45f)),
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = monster.name,
                                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                                        color = bestiaryColors.statHeaderText
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = monster.typeHeader,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OriginBadge(origin = monster.origin)
                                        SourceBookBadge(
                                            source = monster.source,
                                            showFullLabel = true
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                CrMedallion(cr = monster.cr, size = 54.dp)
                            }

                            HorizontalDivider(
                                thickness = 2.dp,
                                color = bestiaryColors.statRule
                            )

                            // Core 2024 Combat Strip with heraldic AC shield
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AcShieldBadge(
                                    ac = monster.ac,
                                    acNote = monster.acNote.ifBlank { null },
                                    modifier = Modifier.weight(0.95f)
                                )
                                CoreStatBox(
                                    label = "Iniciativa",
                                    value = Dnd55Rules.formatSigned(monster.initiativeBonus),
                                    sub = "(${monster.initiativePassive})",
                                    modifier = Modifier.weight(1f)
                                )
                                CoreStatBox(
                                    label = "PV",
                                    value = "$currentHp",
                                    sub = monster.hitDice.ifBlank { "Máx ${monster.hp}" },
                                    highlight = currentHp < monster.hp,
                                    onClick = { showHpTracker = !showHpTracker },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Collapsible Quick HP Tracker for live combat sessions
                            AnimatedVisibility(visible = showHpTracker) {
                                QuickHpTracker(
                                    currentHp = currentHp,
                                    maxHp = monster.hp,
                                    onAdjust = { delta -> currentHp = (currentHp + delta).coerceAtLeast(0) },
                                    onReset = { currentHp = monster.hp }
                                )
                            }

                            // Speed line
                            InlineStatLine(label = "Deslocamento", value = monster.speed)
                            if (monster.habitat.isNotBlank() || monster.treasure.isNotBlank()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    if (monster.habitat.isNotBlank()) {
                                        Box(modifier = Modifier.weight(1f)) {
                                            InlineStatLine(label = "Habitat", value = monster.habitat)
                                        }
                                    }
                                    if (monster.treasure.isNotBlank()) {
                                        Box(modifier = Modifier.weight(1f)) {
                                            InlineStatLine(label = "Tesouro", value = monster.treasure)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Signature D&D 5.5 (2024) 6-Ability Table with Mod & Save side-by-side
                item(key = "abilities") {
                    AbilityScoreTable2024(monster = monster)
                }

                // Secondary Attributes Card
                item(key = "secondary") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (monster.skills.isNotBlank()) {
                                InlineStatLine("Perícias", monster.skills)
                            }
                            if (monster.vulnerabilities.isNotBlank()) {
                                InlineStatLine("Vulnerabilidades", monster.vulnerabilities)
                            }
                            if (monster.resistances.isNotBlank()) {
                                InlineStatLine("Resistências", monster.resistances)
                            }
                            if (monster.damageImmunities.isNotBlank()) {
                                InlineStatLine("Imunidades a Dano", monster.damageImmunities)
                            }
                            if (monster.conditionImmunities.isNotBlank()) {
                                InlineStatLine("Imunidades a Condição", monster.conditionImmunities)
                            }
                            InlineStatLine("Sentidos", monster.senses)
                            InlineStatLine("Idiomas", monster.languages)

                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 4.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )

                            val xpText = buildString {
                                append(monster.cr)
                                append(" (XP ")
                                append(Dnd55Rules.formatXp(monster.xp))
                                monster.lairXp?.let {
                                    append(", ou ")
                                    append(Dnd55Rules.formatXp(it))
                                    append(" no covil")
                                }
                                append("; BP +")
                                append(monster.proficiencyBonus)
                                append(")")
                            }
                            InlineStatLine("ND", xpText)
                        }
                    }
                }

                // Traits
                if (monster.traits.isNotEmpty()) {
                    item(key = "traits") {
                        FeatureSectionBlock(
                            title = "Características",
                            features = monster.traits
                        )
                    }
                }

                // Actions
                if (monster.actions.isNotEmpty()) {
                    item(key = "actions") {
                        FeatureSectionBlock(
                            title = "Ações",
                            features = monster.actions
                        )
                    }
                }

                // Bonus Actions
                if (monster.bonusActions.isNotEmpty()) {
                    item(key = "bonus_actions") {
                        FeatureSectionBlock(
                            title = "Ações Bônus",
                            features = monster.bonusActions
                        )
                    }
                }

                // Reactions
                if (monster.reactions.isNotEmpty()) {
                    item(key = "reactions") {
                        FeatureSectionBlock(
                            title = "Reações",
                            features = monster.reactions
                        )
                    }
                }

                // Legendary Actions with live table pip tracker
                if (monster.legendaryUses > 0 || monster.legendaryActions.isNotEmpty()) {
                    item(key = "legendary") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, bestiaryColors.goldAccent.copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SectionHeader(
                                    title = "Ações Lendárias",
                                    subtitle = monster.legendaryNote.ifBlank { null }
                                )
                                if (monster.legendaryUses > 0) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Usos:",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        repeat(monster.legendaryUses) { index ->
                                            val isSpent = index < spentLegendary
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isSpent) MaterialTheme.colorScheme.surfaceContainerHighest
                                                        else bestiaryColors.goldAccent
                                                    )
                                                    .clickable {
                                                        spentLegendary = if (index < spentLegendary) index else index + 1
                                                    }
                                            ) {
                                                Icon(
                                                    imageVector = if (isSpent) Icons.Outlined.Circle else Icons.Rounded.AutoAwesome,
                                                    contentDescription = if (isSpent) "Uso lendário gasto" else "Uso lendário disponível",
                                                    tint = if (isSpent) MaterialTheme.colorScheme.onSurfaceVariant
                                                    else MaterialTheme.colorScheme.onSecondary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.weight(1f))
                                        TextButton(onClick = { spentLegendary = 0 }) {
                                            Text("Resetar")
                                        }
                                    }
                                }
                                monster.legendaryActions.forEach { feature ->
                                    FeatureItemRow(feature)
                                }
                            }
                        }
                    }
                }

                // Lore / GM Notes / Tags
                if (monster.lore.isNotBlank() || monster.tags.isNotEmpty()) {
                    item(key = "lore") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SectionHeader(title = "Notas e Ecologia")
                                if (monster.lore.isNotBlank()) {
                                    Text(
                                        text = monster.lore,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (monster.tags.isNotEmpty()) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        monster.tags.forEach { tag ->
                                            MiniBadge(
                                                text = "#$tag",
                                                bg = MaterialTheme.colorScheme.surfaceContainerHighest,
                                                fg = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }

    if (showDeleteDialog && monster != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Excluir ${monster.name}?") },
            text = { Text("Esta ficha será removida do banco local do aplicativo.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete(monster)
                    }
                ) {
                    Text("Excluir", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (showLightbox && monster != null) {
        PlayerArtLightbox(
            monster = monster,
            initialShowName = showPlayerArtName,
            onShowNameChange = onShowPlayerArtNameChange,
            onDismiss = { showLightbox = false }
        )
    }
}

@Composable
private fun CoreStatBox(
    label: String,
    value: String,
    sub: String?,
    highlight: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (highlight) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        else MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = LocalStatMonoStyle.current.copy(
                    fontSize = MaterialTheme.typography.headlineSmall.fontSize,
                    fontWeight = FontWeight.Bold
                ),
                color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
            if (!sub.isNullOrBlank()) {
                Text(
                    text = sub,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun QuickHpTracker(
    currentHp: Int,
    maxHp: Int,
    onAdjust: (Int) -> Unit,
    onReset: () -> Unit
) {
    val progress = if (maxHp > 0) (currentHp.toFloat() / maxHp.toFloat()).coerceIn(0f, 1f) else 0f
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Controle rápido de PV: $currentHp / $maxHp",
                    style = MaterialTheme.typography.labelLarge
                )
                IconButton(onClick = onReset) {
                    Icon(Icons.Outlined.RestartAlt, contentDescription = "Restaurar PV")
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                strokeCap = StrokeCap.Round,
                color = if (progress > 0.35f) LocalBestiaryColors.current.successAccent else MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(-10, -5, -1, 1, 5).forEach { delta ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (delta < 0) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                        else MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onAdjust(delta) }
                    ) {
                        Text(
                            text = if (delta > 0) "+$delta" else delta.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center,
                            color = if (delta < 0) MaterialTheme.colorScheme.onErrorContainer
                            else MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AbilityScoreTable2024(monster: Monster) {
    val scores = monster.abilities
    val saves = monster.saves
    val colors = LocalBestiaryColors.current

    data class AbRow(val label: String, val score: Int, val mod: Int, val save: Int?)

    val left = listOf(
        AbRow("FOR", scores.str, scores.strMod, saves.str),
        AbRow("DES", scores.dex, scores.dexMod, saves.dex),
        AbRow("CON", scores.con, scores.conMod, saves.con)
    )
    val right = listOf(
        AbRow("INT", scores.int, scores.intMod, saves.int),
        AbRow("SAB", scores.wis, scores.wisMod, saves.wis),
        AbRow("CAR", scores.cha, scores.chaMod, saves.cha)
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(left, right).forEach { column ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.weight(1f)
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.abilityHeaderBg)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("ATR", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1.2f))
                        Text("VAL", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                        Text("MOD", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                        Text("TESTE", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, modifier = Modifier.weight(1.2f))
                    }
                    column.forEachIndexed { idx, row ->
                        val saveValue = row.save ?: row.mod
                        val hasProf = row.save != null && row.save != row.mod
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (idx % 2 == 1) colors.abilityCellAlt
                                    else MaterialTheme.colorScheme.surfaceContainerLowest
                                )
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = row.label,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.statHeaderText,
                                modifier = Modifier.weight(1.2f)
                            )
                            Text(
                                text = row.score.toString(),
                                style = LocalStatMonoStyle.current.copy(
                                    fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                                    fontWeight = FontWeight.Normal
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = Dnd55Rules.formatSigned(row.mod),
                                style = LocalStatMonoStyle.current.copy(
                                    fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = Dnd55Rules.formatSigned(saveValue),
                                style = LocalStatMonoStyle.current.copy(
                                    fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                                    fontWeight = if (hasProf) FontWeight.Bold else FontWeight.Normal
                                ),
                                color = if (hasProf) colors.statHeaderText else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1.2f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineStatLine(label: String, value: String) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = LocalBestiaryColors.current.statHeaderText)) {
                append("$label ")
            }
            append(value)
        },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun FeatureSectionBlock(
    title: String,
    features: List<MonsterFeature>
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionHeader(title = title)
            features.forEach { feature ->
                FeatureItemRow(feature)
            }
        }
    }
}

@Composable
private fun FeatureItemRow(feature: MonsterFeature) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic)) {
                append(feature.name.ifBlank { "Habilidade" })
                if (feature.recharge.isNotBlank()) {
                    append(" (${feature.recharge})")
                }
                append(". ")
            }
            append(feature.description)
        },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface
    )
}
