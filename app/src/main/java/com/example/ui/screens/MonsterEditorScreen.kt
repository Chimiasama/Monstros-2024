package com.example.ui.screens

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AbilitySaves
import com.example.data.model.AbilityScores
import com.example.data.model.Dnd55Rules
import com.example.data.model.Monster
import com.example.data.model.MonsterFeature
import com.example.data.model.MonsterOrigin
import com.example.ui.components.CreatureArtView
import com.example.ui.components.SectionHeader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

private data class MonsterFormState(
    val name: String = "",
    val size: String = "Médio",
    val type: String = "Monstruosidade",
    val subtype: String = "",
    val alignment: String = "Neutro",
    val source: String = "Homebrew",
    val habitat: String = "",
    val treasure: String = "",
    val tagsText: String = "",
    val acText: String = "13",
    val acNote: String = "",
    val initText: String = "0",
    val hpText: String = "22",
    val hitDice: String = "4d8 + 4",
    val speed: String = "9 m",
    val cr: String = "1",
    val xpText: String = "200",
    val lairXpText: String = "",
    val profText: String = "2",
    val str: Int = 10,
    val dex: Int = 10,
    val con: Int = 10,
    val intel: Int = 10,
    val wis: Int = 10,
    val cha: Int = 10,
    val saveStr: String = "",
    val saveDex: String = "",
    val saveCon: String = "",
    val saveInt: String = "",
    val saveWis: String = "",
    val saveCha: String = "",
    val skills: String = "",
    val vulnerabilities: String = "",
    val resistances: String = "",
    val damageImmunities: String = "",
    val conditionImmunities: String = "",
    val senses: String = "Percepção Passiva 10",
    val languages: String = "—",
    val traits: List<MonsterFeature> = emptyList(),
    val actions: List<MonsterFeature> = listOf(
        MonsterFeature(
            name = "Ataque Básico",
            description = "Ataque Corpo a Corpo: +4, alcance 1,5 m. Acerto: 6 (1d8 + 2) de dano."
        )
    ),
    val bonusActions: List<MonsterFeature> = emptyList(),
    val reactions: List<MonsterFeature> = emptyList(),
    val legendaryUsesText: String = "0",
    val legendaryNote: String = "",
    val legendaryActions: List<MonsterFeature> = emptyList(),
    val lore: String = "",
    val imageAsset: String? = null,
    val imageUri: String? = null
) {
    fun toMonster(existing: Monster?): Monster {
        val scores = AbilityScores(str = str, dex = dex, con = con, int = intel, wis = wis, cha = cha)
        return Monster(
            id = existing?.id ?: UUID.randomUUID().toString(),
            name = name.trim(),
            size = size,
            type = type,
            subtype = subtype.trim(),
            alignment = alignment.trim(),
            habitat = habitat.trim(),
            treasure = treasure.trim(),
            source = source.trim().ifBlank { "Homebrew" },
            ac = acText.toIntOrNull() ?: 10,
            acNote = acNote.trim(),
            initiativeBonus = initText.toIntOrNull() ?: scores.dexMod,
            hp = (hpText.toIntOrNull() ?: 10).coerceAtLeast(1),
            hitDice = hitDice.trim(),
            speed = speed.trim().ifBlank { "9 m" },
            abilities = scores,
            saves = AbilitySaves(
                str = saveStr.trim().toIntOrNull(),
                dex = saveDex.trim().toIntOrNull(),
                con = saveCon.trim().toIntOrNull(),
                int = saveInt.trim().toIntOrNull(),
                wis = saveWis.trim().toIntOrNull(),
                cha = saveCha.trim().toIntOrNull()
            ),
            skills = skills.trim(),
            vulnerabilities = vulnerabilities.trim(),
            resistances = resistances.trim(),
            damageImmunities = damageImmunities.trim(),
            conditionImmunities = conditionImmunities.trim(),
            senses = senses.trim().ifBlank { "Percepção Passiva ${10 + scores.wisMod}" },
            languages = languages.trim().ifBlank { "—" },
            cr = cr,
            xp = xpText.toIntOrNull() ?: Dnd55Rules.xpForCr(cr),
            lairXp = lairXpText.trim().toIntOrNull(),
            proficiencyBonus = profText.toIntOrNull() ?: Dnd55Rules.proficiencyForCr(cr),
            traits = traits.filter { it.name.isNotBlank() || it.description.isNotBlank() },
            actions = actions.filter { it.name.isNotBlank() || it.description.isNotBlank() },
            bonusActions = bonusActions.filter { it.name.isNotBlank() || it.description.isNotBlank() },
            reactions = reactions.filter { it.name.isNotBlank() || it.description.isNotBlank() },
            legendaryUses = legendaryUsesText.toIntOrNull()?.coerceAtLeast(0) ?: 0,
            legendaryNote = legendaryNote.trim(),
            legendaryActions = legendaryActions.filter { it.name.isNotBlank() || it.description.isNotBlank() },
            lore = lore.trim(),
            tags = tagsText.split(",").map { it.trim().removePrefix("#") }.filter { it.isNotBlank() }.distinct(),
            imageAsset = imageAsset,
            imageUri = imageUri,
            origin = existing?.origin ?: MonsterOrigin.CUSTOM,
            isFavorite = existing?.isFavorite ?: false,
            isModified = existing?.origin == MonsterOrigin.COMPENDIUM || existing?.isModified == true,
            updatedAt = System.currentTimeMillis()
        )
    }

    companion object {
        fun from(m: Monster?): MonsterFormState {
            if (m == null) return MonsterFormState()
            return MonsterFormState(
                name = m.name,
                size = m.size,
                type = m.type,
                subtype = m.subtype,
                alignment = m.alignment,
                source = m.source,
                habitat = m.habitat,
                treasure = m.treasure,
                tagsText = m.tags.joinToString(", "),
                acText = m.ac.toString(),
                acNote = m.acNote,
                initText = m.initiativeBonus.toString(),
                hpText = m.hp.toString(),
                hitDice = m.hitDice,
                speed = m.speed,
                cr = m.cr,
                xpText = m.xp.toString(),
                lairXpText = m.lairXp?.toString().orEmpty(),
                profText = m.proficiencyBonus.toString(),
                str = m.abilities.str,
                dex = m.abilities.dex,
                con = m.abilities.con,
                intel = m.abilities.int,
                wis = m.abilities.wis,
                cha = m.abilities.cha,
                saveStr = m.saves.str?.toString().orEmpty(),
                saveDex = m.saves.dex?.toString().orEmpty(),
                saveCon = m.saves.con?.toString().orEmpty(),
                saveInt = m.saves.int?.toString().orEmpty(),
                saveWis = m.saves.wis?.toString().orEmpty(),
                saveCha = m.saves.cha?.toString().orEmpty(),
                skills = m.skills,
                vulnerabilities = m.vulnerabilities,
                resistances = m.resistances,
                damageImmunities = m.damageImmunities,
                conditionImmunities = m.conditionImmunities,
                senses = m.senses,
                languages = m.languages,
                traits = m.traits,
                actions = m.actions,
                bonusActions = m.bonusActions,
                reactions = m.reactions,
                legendaryUsesText = m.legendaryUses.toString(),
                legendaryNote = m.legendaryNote,
                legendaryActions = m.legendaryActions,
                lore = m.lore,
                imageAsset = m.imageAsset,
                imageUri = m.imageUri
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonsterEditorScreen(
    existingMonster: Monster?,
    onBack: () -> Unit,
    onSave: (Monster) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEditing = existingMonster != null
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var form by remember(existingMonster?.id) { mutableStateOf(MonsterFormState.from(existingMonster)) }
    var nameError by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val localPath = withContext(Dispatchers.IO) {
                    copyPortraitToAppStorage(context, uri, existingMonster?.id ?: UUID.randomUUID().toString())
                }
                if (localPath != null) {
                    form = form.copy(imageUri = localPath)
                }
            }
        }
    }

    fun submitSave() {
        if (form.name.isBlank()) {
            nameError = true
            return
        }
        onSave(form.toMonster(existingMonster))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditing) "Editar Ficha" else "Novo Monstro 5.5",
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("editor_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = ::submitSave,
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .testTag("editor_save_top_button")
                    ) {
                        Icon(Icons.Outlined.Check, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Salvar")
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
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 820.dp)
                    .align(Alignment.TopCenter)
            ) {
                item(key = "sec_portrait") {
                    val previewMonster = remember(form.name, form.type, form.imageAsset, form.imageUri) {
                        Monster(
                            id = existingMonster?.id ?: "preview",
                            name = form.name.ifBlank { "Nova Criatura" },
                            type = form.type,
                            imageAsset = form.imageAsset,
                            imageUri = form.imageUri
                        )
                    }
                    EditorCard(title = "Retrato da Criatura (Offline)") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CreatureArtView(
                                monster = previewMonster,
                                showTypeCaption = false,
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("pick_portrait_button")
                                ) {
                                    Icon(Icons.Outlined.AddPhotoAlternate, null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.action_pick_portrait))
                                }
                                if (!form.imageUri.isNullOrBlank()) {
                                    TextButton(
                                        onClick = { form = form.copy(imageUri = null) },
                                        modifier = Modifier.align(Alignment.End)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.action_remove_portrait),
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                item(key = "sec_identity") {
                    IdentitySection(
                        form = form,
                        nameError = nameError,
                        onUpdate = {
                            form = it
                            if (nameError && it.name.isNotBlank()) nameError = false
                        }
                    )
                }
                item(key = "sec_combat") {
                    CombatSection(form = form, onUpdate = { form = it })
                }
                item(key = "sec_abilities") {
                    AbilitiesSection(form = form, onUpdate = { form = it })
                }
                item(key = "sec_defenses") {
                    DefensesSection(form = form, onUpdate = { form = it })
                }
                item(key = "sec_traits") {
                    FeatureEditorCard(
                        title = "Características",
                        addLabel = "Adicionar característica",
                        items = form.traits,
                        onItemsChange = { form = form.copy(traits = it) }
                    )
                }
                item(key = "sec_actions") {
                    FeatureEditorCard(
                        title = "Ações",
                        addLabel = "Adicionar ação",
                        items = form.actions,
                        showRecharge = true,
                        onItemsChange = { form = form.copy(actions = it) }
                    )
                }
                item(key = "sec_bonus") {
                    FeatureEditorCard(
                        title = "Ações Bônus",
                        addLabel = "Adicionar ação bônus",
                        items = form.bonusActions,
                        showRecharge = true,
                        onItemsChange = { form = form.copy(bonusActions = it) }
                    )
                }
                item(key = "sec_reactions") {
                    FeatureEditorCard(
                        title = "Reações",
                        addLabel = "Adicionar reação",
                        items = form.reactions,
                        onItemsChange = { form = form.copy(reactions = it) }
                    )
                }
                item(key = "sec_legendary") {
                    LegendarySection(form = form, onUpdate = { form = it })
                }
                item(key = "sec_lore") {
                    LoreSection(form = form, onUpdate = { form = it })
                }
                item(key = "save_bottom") {
                    Button(
                        onClick = ::submitSave,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("editor_save_bottom_button")
                    ) {
                        Text(if (isEditing) "Salvar alterações" else "Criar monstro no bestiário")
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun IdentitySection(
    form: MonsterFormState,
    nameError: Boolean,
    onUpdate: (MonsterFormState) -> Unit
) {
    EditorCard(title = "Identidade") {
        OutlinedTextField(
            value = form.name,
            onValueChange = { onUpdate(form.copy(name = it)) },
            label = { Text("Nome do monstro *") },
            isError = nameError,
            supportingText = if (nameError) { { Text("Digite o nome da criatura") } } else null,
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("editor_name_input")
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SimpleDropdownField(
                label = "Tamanho",
                selected = form.size,
                options = Dnd55Rules.SIZES,
                onSelect = { onUpdate(form.copy(size = it)) },
                modifier = Modifier.weight(1f)
            )
            SimpleDropdownField(
                label = "Tipo",
                selected = form.type,
                options = Dnd55Rules.TYPES,
                onSelect = { onUpdate(form.copy(type = it)) },
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = form.subtype,
                onValueChange = { onUpdate(form.copy(subtype = it)) },
                label = { Text("Subtipo (opcional)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            SimpleDropdownField(
                label = "Tendência",
                selected = form.alignment,
                options = Dnd55Rules.ALIGNMENTS,
                onSelect = { onUpdate(form.copy(alignment = it)) },
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = form.source,
                onValueChange = { onUpdate(form.copy(source = it)) },
                label = { Text("Livro / Fonte") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = form.habitat,
                onValueChange = { onUpdate(form.copy(habitat = it)) },
                label = { Text("Habitat") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = form.treasure,
            onValueChange = { onUpdate(form.copy(treasure = it)) },
            label = { Text("Tesouro") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun CombatSection(
    form: MonsterFormState,
    onUpdate: (MonsterFormState) -> Unit
) {
    val dexMod = AbilityScores(dex = form.dex).dexMod
    EditorCard(title = "Combate e Nível de Desafio") {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = form.acText,
                onValueChange = { v -> onUpdate(form.copy(acText = v.filter { it.isDigit() })) },
                label = { Text("CA") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(0.7f)
            )
            OutlinedTextField(
                value = form.acNote,
                onValueChange = { onUpdate(form.copy(acNote = it)) },
                label = { Text("Nota de CA") },
                placeholder = { Text("ex: Armadura natural") },
                singleLine = true,
                modifier = Modifier.weight(1.3f)
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = form.initText,
                onValueChange = { v -> onUpdate(form.copy(initText = v.filter { it.isDigit() || it == '-' })) },
                label = { Text("Bônus Iniciativa") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { onUpdate(form.copy(initText = dexMod.toString())) }) {
                Text("Usar DES (${Dnd55Rules.formatSigned(dexMod)})")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = form.hpText,
                onValueChange = { v -> onUpdate(form.copy(hpText = v.filter { it.isDigit() })) },
                label = { Text("PV Médios") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(0.8f)
            )
            OutlinedTextField(
                value = form.hitDice,
                onValueChange = { onUpdate(form.copy(hitDice = it)) },
                label = { Text("Dados de Vida") },
                placeholder = { Text("ex: 5d8 + 10") },
                singleLine = true,
                modifier = Modifier.weight(1.2f)
            )
        }
        OutlinedTextField(
            value = form.speed,
            onValueChange = { onUpdate(form.copy(speed = it)) },
            label = { Text("Deslocamento") },
            placeholder = { Text("ex: 9 m, Voo 18 m") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SimpleDropdownField(
                label = "ND",
                selected = form.cr,
                options = Dnd55Rules.CRS,
                onSelect = { newCr ->
                    onUpdate(
                        form.copy(
                            cr = newCr,
                            xpText = Dnd55Rules.xpForCr(newCr).toString(),
                            profText = Dnd55Rules.proficiencyForCr(newCr).toString()
                        )
                    )
                },
                modifier = Modifier.weight(0.8f)
            )
            OutlinedTextField(
                value = form.xpText,
                onValueChange = { v -> onUpdate(form.copy(xpText = v.filter { it.isDigit() })) },
                label = { Text("XP") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = form.profText,
                onValueChange = { v -> onUpdate(form.copy(profText = v.filter { it.isDigit() })) },
                label = { Text("BP (+)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(0.7f)
            )
        }
        OutlinedTextField(
            value = form.lairXpText,
            onValueChange = { v -> onUpdate(form.copy(lairXpText = v.filter { it.isDigit() })) },
            label = { Text("XP no Covil (opcional)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AbilitiesSection(
    form: MonsterFormState,
    onUpdate: (MonsterFormState) -> Unit
) {
    EditorCard(title = "Atributos e Testes de Resistência") {
        Text(
            text = "Deixe o campo Teste em branco para usar automaticamente o modificador do atributo.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        AbilityStepperRow("FOR", form.str, { onUpdate(form.copy(str = it)) }, form.saveStr, { onUpdate(form.copy(saveStr = it)) })
        AbilityStepperRow("DES", form.dex, { onUpdate(form.copy(dex = it)) }, form.saveDex, { onUpdate(form.copy(saveDex = it)) })
        AbilityStepperRow("CON", form.con, { onUpdate(form.copy(con = it)) }, form.saveCon, { onUpdate(form.copy(saveCon = it)) })
        AbilityStepperRow("INT", form.intel, { onUpdate(form.copy(intel = it)) }, form.saveInt, { onUpdate(form.copy(saveInt = it)) })
        AbilityStepperRow("SAB", form.wis, { onUpdate(form.copy(wis = it)) }, form.saveWis, { onUpdate(form.copy(saveWis = it)) })
        AbilityStepperRow("CAR", form.cha, { onUpdate(form.copy(cha = it)) }, form.saveCha, { onUpdate(form.copy(saveCha = it)) })
    }
}

@Composable
private fun DefensesSection(
    form: MonsterFormState,
    onUpdate: (MonsterFormState) -> Unit
) {
    EditorCard(title = "Perícias, Defesas e Sentidos") {
        OutlinedTextField(
            value = form.skills,
            onValueChange = { onUpdate(form.copy(skills = it)) },
            label = { Text("Perícias") },
            placeholder = { Text("ex: Percepção +5, Furtividade +4") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = form.vulnerabilities,
            onValueChange = { onUpdate(form.copy(vulnerabilities = it)) },
            label = { Text("Vulnerabilidades") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = form.resistances,
            onValueChange = { onUpdate(form.copy(resistances = it)) },
            label = { Text("Resistências") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = form.damageImmunities,
            onValueChange = { onUpdate(form.copy(damageImmunities = it)) },
            label = { Text("Imunidades a Dano") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = form.conditionImmunities,
            onValueChange = { onUpdate(form.copy(conditionImmunities = it)) },
            label = { Text("Imunidades a Condição") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = form.senses,
            onValueChange = { onUpdate(form.copy(senses = it)) },
            label = { Text("Sentidos") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = form.languages,
            onValueChange = { onUpdate(form.copy(languages = it)) },
            label = { Text("Idiomas") },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun LegendarySection(
    form: MonsterFormState,
    onUpdate: (MonsterFormState) -> Unit
) {
    EditorCard(title = "Ações Lendárias") {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = form.legendaryUsesText,
                onValueChange = { v -> onUpdate(form.copy(legendaryUsesText = v.filter { it.isDigit() })) },
                label = { Text("Usos / Rodada") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(0.7f)
            )
            OutlinedTextField(
                value = form.legendaryNote,
                onValueChange = { onUpdate(form.copy(legendaryNote = it)) },
                label = { Text("Regra / Covil") },
                singleLine = true,
                modifier = Modifier.weight(1.3f)
            )
        }
        form.legendaryActions.forEachIndexed { idx, item ->
            EditableFeatureRow(
                item = item,
                showRecharge = true,
                rechargeLabel = "Custo (ex: 1 uso)",
                onChange = { updated ->
                    onUpdate(form.copy(legendaryActions = form.legendaryActions.toMutableList().also { it[idx] = updated }))
                },
                onRemove = {
                    onUpdate(form.copy(legendaryActions = form.legendaryActions.filterIndexed { i, _ -> i != idx }))
                }
            )
        }
        OutlinedButton(
            onClick = { onUpdate(form.copy(legendaryActions = form.legendaryActions + MonsterFeature(recharge = "1 uso"))) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Outlined.Add, null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Adicionar ação lendária")
        }
    }
}

@Composable
private fun LoreSection(
    form: MonsterFormState,
    onUpdate: (MonsterFormState) -> Unit
) {
    EditorCard(title = "Notas, Táticas e Tags") {
        OutlinedTextField(
            value = form.lore,
            onValueChange = { onUpdate(form.copy(lore = it)) },
            label = { Text("Descrição / Notas do Mestre") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = form.tagsText,
            onValueChange = { onUpdate(form.copy(tagsText = it)) },
            label = { Text("Tags (separadas por vírgula)") },
            placeholder = { Text("ex: chefe, masmorra, fogo") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun EditorCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionHeader(title = title)
            content()
        }
    }
}

@Composable
private fun AbilityStepperRow(
    label: String,
    score: Int,
    onScoreChange: (Int) -> Unit,
    saveText: String,
    onSaveTextChange: (String) -> Unit
) {
    val mod = AbilityScores().mod(score)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.width(38.dp)
        )
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onScoreChange((score - 1).coerceAtLeast(1)) }) {
                    Icon(Icons.Outlined.Remove, contentDescription = "Diminuir $label", modifier = Modifier.size(18.dp))
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(44.dp)
                ) {
                    Text(
                        text = score.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = Dnd55Rules.formatSigned(mod),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { onScoreChange((score + 1).coerceAtMost(30)) }) {
                    Icon(Icons.Outlined.Add, contentDescription = "Aumentar $label", modifier = Modifier.size(18.dp))
                }
            }
        }
        OutlinedTextField(
            value = saveText,
            onValueChange = { v -> onSaveTextChange(v.filter { it.isDigit() || it == '-' }) },
            label = { Text("Teste") },
            placeholder = { Text(Dnd55Rules.formatSigned(mod)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun FeatureEditorCard(
    title: String,
    addLabel: String,
    items: List<MonsterFeature>,
    showRecharge: Boolean = false,
    onItemsChange: (List<MonsterFeature>) -> Unit
) {
    EditorCard(title = title) {
        items.forEachIndexed { idx, item ->
            EditableFeatureRow(
                item = item,
                showRecharge = showRecharge,
                onChange = { updated ->
                    onItemsChange(items.toMutableList().also { it[idx] = updated })
                },
                onRemove = {
                    onItemsChange(items.filterIndexed { i, _ -> i != idx })
                }
            )
        }
        OutlinedButton(
            onClick = { onItemsChange(items + MonsterFeature()) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Outlined.Add, null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(addLabel)
        }
    }
}

@Composable
private fun EditableFeatureRow(
    item: MonsterFeature,
    showRecharge: Boolean,
    rechargeLabel: String = "Recarga (opcional)",
    onChange: (MonsterFeature) -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = item.name,
                    onValueChange = { onChange(item.copy(name = it)) },
                    label = { Text("Nome") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
            if (showRecharge) {
                OutlinedTextField(
                    value = item.recharge,
                    onValueChange = { onChange(item.copy(recharge = it)) },
                    label = { Text(rechargeLabel) },
                    placeholder = { Text("ex: Recarrega 5–6 ou 1/Dia") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            OutlinedTextField(
                value = item.description,
                onValueChange = { onChange(item.copy(description = it)) },
                label = { Text("Descrição") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimpleDropdownField(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

private fun copyPortraitToAppStorage(context: Context, sourceUri: Uri, creatureKey: String): String? =
    runCatching {
        val dir = File(context.filesDir, "art_packs/creatures").apply { mkdirs() }
        val safeKey = Dnd55Rules.slugify(creatureKey)
        val outFile = File(dir, "${safeKey}_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            outFile.outputStream().use { output -> input.copyTo(output) }
        } ?: return null
        Uri.fromFile(outFile).toString()
    }.getOrNull()
