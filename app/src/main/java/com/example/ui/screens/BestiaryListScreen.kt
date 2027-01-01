package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SortByAlpha
import androidx.compose.material.icons.outlined.UnfoldLess
import androidx.compose.material.icons.outlined.UnfoldMore
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.ViewStream
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.Dnd55Rules
import com.example.data.model.Monster
import com.example.data.model.MonsterOrigin
import com.example.ui.components.BestiarySearchBar
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MonsterCard
import androidx.compose.material.icons.outlined.AutoStories
import com.example.ui.theme.HeroOverlayScrimEnd
import com.example.ui.theme.HeroOverlayScrimMid
import com.example.ui.theme.HeroOverlayScrimStart
import com.example.ui.theme.LocalBestiaryColors
import com.example.ui.theme.LocalSourceBookPalette
import com.example.ui.viewmodel.CrTierFilter
import com.example.ui.viewmodel.LibraryStats
import com.example.ui.viewmodel.MonsterFilterState
import com.example.ui.viewmodel.SortOrder
import java.text.Normalizer

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun BestiaryListScreen(
    monsters: List<Monster>,
    stats: LibraryStats,
    filters: MonsterFilterState,
    availableSources: List<String>,
    sourceCounts: List<Pair<String, Int>>,
    compactCards: Boolean,
    onQueryChange: (String) -> Unit,
    onTypeSelected: (String?) -> Unit,
    onSizeSelected: (String?) -> Unit,
    onSourceSelected: (String?) -> Unit,
    onOriginSelected: (MonsterOrigin?) -> Unit,
    onCrTierSelected: (CrTierFilter) -> Unit,
    onSortOrderSelected: (SortOrder) -> Unit,
    onCompactCardsChange: (Boolean) -> Unit,
    onClearFilters: () -> Unit,
    onMonsterClick: (String) -> Unit,
    onToggleFavorite: (Monster) -> Unit,
    onCreateMonster: () -> Unit,
    onOpenThemePicker: () -> Unit,
    onOpenGallery: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showFilterSheet by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }

    val useLetterGrouping = filters.sortOrder == SortOrder.NAME_ASC
    val groupedByLetter = remember(monsters) {
        monsters.groupBy { monsterInitialLetter(it.name) }
            .toSortedMap(compareBy({ it == "#" }, { it }))
    }
    val stringSetSaver = remember {
        listSaver<Set<String>, String>(
            save = { it.toList() },
            restore = { it.toSet() }
        )
    }
    var expandedLetters by rememberSaveable(stateSaver = stringSetSaver) {
        mutableStateOf(emptySet())
    }
    val forceExpandAll = filters.query.isNotBlank()
    val allExpanded = groupedByLetter.isNotEmpty() &&
        groupedByLetter.keys.all { it in expandedLetters }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
                .align(Alignment.TopCenter)
                .testTag("bestiary_list")
        ) {
            // Atmospheric Editorial Hero Banner
            item(key = "hero") {
                BestiaryHeroHeader(
                    totalCount = stats.total,
                    customCount = stats.custom,
                    favoriteCount = stats.favorites,
                    onOpenThemePicker = onOpenThemePicker,
                    onOpenGallery = onOpenGallery
                )
            }

            // Pinned quick search bar so it remains reachable while scrolling long catalogs
            stickyHeader(key = "sticky_search") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background.copy(alpha = 0.88f))
                        .padding(top = 4.dp, bottom = 6.dp)
                ) {
                    BestiarySearchBar(
                        query = filters.query,
                        onQueryChange = onQueryChange,
                        trailingContent = {
                            IconButton(
                                onClick = { showFilterSheet = true },
                                modifier = Modifier.testTag("open_filters_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (filters.activeFilterCount > 0) {
                                            Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                                Text(filters.activeFilterCount.toString())
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.FilterList,
                                        contentDescription = stringResource(R.string.cd_filters),
                                        tint = if (filters.activeFilterCount > 0) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                        }
                    )
                }
            }

            // Prominent Source-Book separation chips with live counts
            if (sourceCounts.isNotEmpty()) {
                item(key = "quick_source_chips") {
                    val bookPalette = LocalSourceBookPalette.current
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("source_chips_row")
                    ) {
                        item(key = "source_all") {
                            val allSelected = filters.selectedSource == null
                            FilterChip(
                                selected = allSelected,
                                onClick = {
                                    filters.selectedSource?.let { onSourceSelected(it) }
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.AutoStories,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = "Todos (${stats.total})",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("source_chip_all")
                            )
                        }
                        items(sourceCounts, key = { it.first }) { (sourceName, count) ->
                            val selected = filters.selectedSource == sourceName
                            val bookStyle = bookPalette.styleFor(sourceName)
                            FilterChip(
                                selected = selected,
                                onClick = { onSourceSelected(sourceName) },
                                label = {
                                    Text(
                                        text = "${bookStyle.chipLabel} ($count)",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = bookStyle.bg.copy(alpha = 0.55f),
                                    labelColor = bookStyle.fg,
                                    selectedContainerColor = bookStyle.bg,
                                    selectedLabelColor = bookStyle.fg
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = bookStyle.fg.copy(alpha = 0.2f),
                                    selectedBorderColor = bookStyle.fg.copy(alpha = 0.75f),
                                    selectedBorderWidth = 1.5.dp
                                ),
                                modifier = Modifier.testTag("source_chip_${Dnd55Rules.slugify(sourceName)}")
                            )
                        }
                    }
                }
            }

            // Quick CR tier chips row
            item(key = "quick_cr_chips") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(CrTierFilter.entries) { tier ->
                        val selected = filters.crTier == tier
                        FilterChip(
                            selected = selected,
                            onClick = { onCrTierSelected(tier) },
                            label = {
                                Text(
                                    text = tier.label,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("cr_chip_${tier.name}")
                        )
                    }
                }
            }

            // Active removable pills from bottom sheet filters
            if (filters.selectedType != null ||
                filters.selectedSize != null ||
                filters.selectedOrigin != null ||
                filters.selectedSource != null
            ) {
                item(key = "active_filter_pills") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        filters.selectedType?.let { type ->
                            item(key = "pill_type") {
                                ActiveFilterPill(label = type, onRemove = { onTypeSelected(type) })
                            }
                        }
                        filters.selectedSize?.let { size ->
                            item(key = "pill_size") {
                                ActiveFilterPill(label = size, onRemove = { onSizeSelected(size) })
                            }
                        }
                        filters.selectedOrigin?.let { origin ->
                            item(key = "pill_origin") {
                                ActiveFilterPill(label = origin.label, onRemove = { onOriginSelected(origin) })
                            }
                        }
                        filters.selectedSource?.let { source ->
                            item(key = "pill_source") {
                                ActiveFilterPill(label = source, onRemove = { onSourceSelected(source) })
                            }
                        }
                    }
                }
            }

            // Result count + quick sort menu + density toggle + clear
            item(key = "result_bar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${monsters.size} ${if (monsters.size == 1) "criatura" else "criaturas"}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AnimatedVisibility(visible = filters.activeFilterCount > 0 || filters.query.isNotBlank()) {
                            TextButton(
                                onClick = onClearFilters,
                                modifier = Modifier.testTag("clear_filters_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Limpar")
                            }
                        }
                        Box {
                            TextButton(
                                onClick = { showSortMenu = true },
                                modifier = Modifier.testTag("quick_sort_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.SortByAlpha,
                                    contentDescription = "Ordenar",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = when (filters.sortOrder) {
                                        SortOrder.NAME_ASC -> "A–Z"
                                        SortOrder.CR_ASC -> "ND ↑"
                                        SortOrder.CR_DESC -> "ND ↓"
                                        SortOrder.RECENT -> "Recentes"
                                    }
                                )
                            }
                            DropdownMenu(
                                expanded = showSortMenu,
                                onDismissRequest = { showSortMenu = false }
                            ) {
                                SortOrder.entries.forEach { order ->
                                    DropdownMenuItem(
                                        text = { Text(order.label) },
                                        onClick = {
                                            onSortOrderSelected(order)
                                            showSortMenu = false
                                        }
                                    )
                                }
                            }
                        }
                        if (useLetterGrouping && groupedByLetter.isNotEmpty() && !forceExpandAll) {
                            IconButton(
                                onClick = {
                                    expandedLetters = if (allExpanded) {
                                        emptySet()
                                    } else {
                                        groupedByLetter.keys.toSet()
                                    }
                                },
                                modifier = Modifier.testTag("toggle_expand_all_button")
                            ) {
                                Icon(
                                    imageVector = if (allExpanded) Icons.Outlined.UnfoldLess else Icons.Outlined.UnfoldMore,
                                    contentDescription = if (allExpanded) "Recolher todas as letras" else "Expandir todas as letras",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(
                            onClick = { onCompactCardsChange(!compactCards) },
                            modifier = Modifier.testTag("toggle_compact_catalog_button")
                        ) {
                            Icon(
                                imageVector = if (compactCards) Icons.Outlined.ViewAgenda else Icons.Outlined.ViewStream,
                                contentDescription = if (compactCards) "Modo detalhado" else "Modo compacto",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (monsters.isEmpty()) {
                item(key = "empty") {
                    val hasSearchOrFilter = filters.query.isNotBlank() || filters.activeFilterCount > 0
                    EmptyStatePanel(
                        title = if (hasSearchOrFilter) "Nenhum resultado para a busca"
                        else stringResource(R.string.empty_bestiary_title),
                        hint = if (hasSearchOrFilter) {
                            "Tente outro termo (nome, tipo, ND ou habitat) ou limpe os filtros ativos."
                        } else {
                            stringResource(R.string.empty_bestiary_hint)
                        },
                        actionLabel = if (hasSearchOrFilter) "Limpar filtros"
                        else stringResource(R.string.action_create_monster),
                        onAction = if (hasSearchOrFilter) onClearFilters else onCreateMonster
                    )
                }
            } else if (useLetterGrouping) {
                groupedByLetter.forEach { (letter, groupMonsters) ->
                    val isExpanded = forceExpandAll || letter in expandedLetters
                    item(key = "letter_header_$letter") {
                        LetterAccordionHeader(
                            letter = letter,
                            count = groupMonsters.size,
                            expanded = isExpanded,
                            onClick = {
                                expandedLetters = if (letter in expandedLetters) {
                                    expandedLetters - letter
                                } else {
                                    expandedLetters + letter
                                }
                            },
                            modifier = Modifier.animateItem()
                        )
                    }
                    if (isExpanded) {
                        items(groupMonsters, key = { it.id }) { monster ->
                            MonsterCard(
                                monster = monster,
                                compact = compactCards,
                                onClick = { onMonsterClick(monster.id) },
                                onToggleFavorite = { onToggleFavorite(monster) },
                                modifier = Modifier
                                    .padding(start = 10.dp)
                                    .animateItem()
                            )
                        }
                    }
                }
            } else {
                items(monsters, key = { it.id }) { monster ->
                    MonsterCard(
                        monster = monster,
                        compact = compactCards,
                        onClick = { onMonsterClick(monster.id) },
                        onToggleFavorite = { onToggleFavorite(monster) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }

        // Primary Creation FAB
        FloatingActionButton(
            onClick = onCreateMonster,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("fab_create_monster")
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = stringResource(R.string.action_create_monster)
            )
        }
    }

    if (showFilterSheet) {
        FilterBottomSheet(
            filters = filters,
            availableSources = availableSources,
            sourceCounts = sourceCounts,
            onTypeSelected = onTypeSelected,
            onSizeSelected = onSizeSelected,
            onSourceSelected = onSourceSelected,
            onOriginSelected = onOriginSelected,
            onCrTierSelected = onCrTierSelected,
            onSortOrderSelected = onSortOrderSelected,
            onClearAll = {
                onClearFilters()
                showFilterSheet = false
            },
            onDismiss = { showFilterSheet = false }
        )
    }
}

@Composable
private fun BestiaryHeroHeader(
    totalCount: Int,
    customCount: Int,
    favoriteCount: Int,
    onOpenThemePicker: () -> Unit,
    onOpenGallery: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_compendium_hero_1798394370385)
    } else null

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(RoundedCornerShape(22.dp))
    ) {
        AsyncImage(
            model = R.drawable.img_compendium_hero_1798394370385,
            contentDescription = stringResource(R.string.cd_hero_banner),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to HeroOverlayScrimStart,
                        0.55f to HeroOverlayScrimMid,
                        1f to HeroOverlayScrimEnd
                    )
                )
        )
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xCC3D1815),
                    border = BorderStroke(1.dp, Color(0x80E0B166))
                ) {
                    Text(
                        text = "D&D 5.5 • Edição 2024 • Offline",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF6DFB5),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                IconButton(
                    onClick = onOpenThemePicker,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0x66000000))
                        .testTag("hero_theme_picker_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = stringResource(R.string.cd_open_themes),
                        tint = Color(0xFFF6DFB5)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bestiário 5.5",
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFFFBF6EE)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$totalCount fichas • $customCount criadas • $favoriteCount favoritas",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE7DAC6)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    onClick = onOpenGallery,
                    shape = CircleShape,
                    color = Color(0xCC3D1815),
                    border = BorderStroke(1.dp, Color(0xB3E0B166)),
                    modifier = Modifier.testTag("hero_gallery_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoLibrary,
                            contentDescription = stringResource(R.string.cd_open_gallery),
                            tint = Color(0xFFF6DFB5),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.action_open_gallery),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(0xFFF6DFB5)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FilterBottomSheet(
    filters: MonsterFilterState,
    availableSources: List<String>,
    sourceCounts: List<Pair<String, Int>>,
    onTypeSelected: (String?) -> Unit,
    onSizeSelected: (String?) -> Unit,
    onSourceSelected: (String?) -> Unit,
    onOriginSelected: (MonsterOrigin?) -> Unit,
    onCrTierSelected: (CrTierFilter) -> Unit,
    onSortOrderSelected: (SortOrder) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SortByAlpha,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Filtrar e Ordenar",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
                TextButton(onClick = onClearAll) {
                    Text("Limpar tudo")
                }
            }

            FilterGroupTitle("Ordenação")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SortOrder.entries.forEach { order ->
                    FilterChip(
                        selected = filters.sortOrder == order,
                        onClick = { onSortOrderSelected(order) },
                        label = { Text(order.label) }
                    )
                }
            }

            HorizontalDivider()
            FilterGroupTitle("Nível de Desafio (ND)")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CrTierFilter.entries.forEach { tier ->
                    FilterChip(
                        selected = filters.crTier == tier,
                        onClick = { onCrTierSelected(tier) },
                        label = { Text(tier.label) }
                    )
                }
            }

            HorizontalDivider()
            FilterGroupTitle("Origem")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MonsterOrigin.entries.forEach { origin ->
                    FilterChip(
                        selected = filters.selectedOrigin == origin,
                        onClick = { onOriginSelected(origin) },
                        label = { Text(origin.label) }
                    )
                }
            }

            HorizontalDivider()
            FilterGroupTitle("Tipo de Criatura")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Dnd55Rules.TYPES.forEach { type ->
                    FilterChip(
                        selected = filters.selectedType == type,
                        onClick = { onTypeSelected(type) },
                        label = { Text(type) }
                    )
                }
            }

            HorizontalDivider()
            FilterGroupTitle("Tamanho")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Dnd55Rules.SIZES.forEach { size ->
                    FilterChip(
                        selected = filters.selectedSize == size,
                        onClick = { onSizeSelected(size) },
                        label = { Text(size) }
                    )
                }
            }

            if (availableSources.isNotEmpty()) {
                HorizontalDivider()
                FilterGroupTitle("Livro / Fonte")
                val bookPalette = LocalSourceBookPalette.current
                val countLookup = remember(sourceCounts) { sourceCounts.toMap() }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableSources.forEach { source ->
                        val bookStyle = bookPalette.styleFor(source)
                        val count = countLookup[source]
                        val selected = filters.selectedSource == source
                        FilterChip(
                            selected = selected,
                            onClick = { onSourceSelected(source) },
                            label = {
                                Text(
                                    text = if (count != null) "${bookStyle.chipLabel} ($count)" else source
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = bookStyle.bg,
                                selectedLabelColor = bookStyle.fg
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = bookStyle.fg.copy(alpha = 0.25f),
                                selectedBorderColor = bookStyle.fg.copy(alpha = 0.75f),
                                selectedBorderWidth = 1.5.dp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("apply_filters_button")
            ) {
                Text("Ver resultados")
            }
        }
    }
}

@Composable
private fun FilterGroupTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface
    )
}

@Composable
private fun ActiveFilterPill(
    label: String,
    onRemove: () -> Unit
) {
    InputChip(
        selected = true,
        onClick = onRemove,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        trailingIcon = {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "Remover filtro $label",
                modifier = Modifier.size(15.dp)
            )
        }
    )
}

@Composable
private fun LetterAccordionHeader(
    letter: String,
    count: Int,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bestiaryColors = LocalBestiaryColors.current
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "letter_chevron_rotation"
    )
    val countLabel = if (count == 1) "1 criatura" else "$count criaturas"

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (expanded) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = if (expanded) 1.25.dp else 1.dp,
            color = if (expanded) {
                bestiaryColors.statRule.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("letter_group_$letter")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (expanded) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.primaryContainer
                    )
            ) {
                Text(
                    text = letter,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (expanded) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (letter == "#") "Outros" else "Letra $letter",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = countLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.Outlined.ExpandMore,
                contentDescription = if (expanded) "Recolher letra $letter" else "Expandir letra $letter",
                tint = if (expanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(24.dp)
                    .rotate(rotation)
            )
        }
    }
}

private val DIACRITICS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")

private fun monsterInitialLetter(name: String): String {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return "#"
    val normalized = Normalizer.normalize(trimmed.substring(0, 1), Normalizer.Form.NFD)
        .replace(DIACRITICS_REGEX, "")
        .uppercase()
    val ch = normalized.firstOrNull() ?: '#'
    return if (ch in 'A'..'Z') ch.toString() else "#"
}

