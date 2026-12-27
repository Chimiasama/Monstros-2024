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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SortByAlpha
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.ui.theme.HeroOverlayScrimEnd
import com.example.ui.theme.HeroOverlayScrimMid
import com.example.ui.theme.HeroOverlayScrimStart
import com.example.ui.viewmodel.CrTierFilter
import com.example.ui.viewmodel.LibraryStats
import com.example.ui.viewmodel.MonsterFilterState
import com.example.ui.viewmodel.SortOrder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BestiaryListScreen(
    monsters: List<Monster>,
    stats: LibraryStats,
    filters: MonsterFilterState,
    availableSources: List<String>,
    compactCards: Boolean,
    onQueryChange: (String) -> Unit,
    onTypeSelected: (String?) -> Unit,
    onSizeSelected: (String?) -> Unit,
    onSourceSelected: (String?) -> Unit,
    onOriginSelected: (MonsterOrigin?) -> Unit,
    onCrTierSelected: (CrTierFilter) -> Unit,
    onSortOrderSelected: (SortOrder) -> Unit,
    onClearFilters: () -> Unit,
    onMonsterClick: (String) -> Unit,
    onToggleFavorite: (Monster) -> Unit,
    onCreateMonster: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showFilterSheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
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
                    favoriteCount = stats.favorites
                )
            }

            // Search Bar + Filter Trigger
            item(key = "search") {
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

            // Result count + active clear + sort indicator
            item(key = "result_bar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${monsters.size} ${if (monsters.size == 1) "criatura" else "criaturas"} • ${filters.sortOrder.label}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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
                }
            }

            if (monsters.isEmpty()) {
                item(key = "empty") {
                    EmptyStatePanel(
                        title = stringResource(R.string.empty_bestiary_title),
                        hint = stringResource(R.string.empty_bestiary_hint),
                        actionLabel = stringResource(R.string.action_create_monster),
                        onAction = onCreateMonster
                    )
                }
            } else {
                items(monsters, key = { it.id }) { monster ->
                    MonsterCard(
                        monster = monster,
                        compact = compactCards,
                        onClick = { onMonsterClick(monster.id) },
                        onToggleFavorite = { onToggleFavorite(monster) }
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
    favoriteCount: Int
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
                .padding(horizontal = 20.dp, vertical = 16.dp)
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
            Column {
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
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FilterBottomSheet(
    filters: MonsterFilterState,
    availableSources: List<String>,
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
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableSources.forEach { source ->
                        FilterChip(
                            selected = filters.selectedSource == source,
                            onClick = { onSourceSelected(source) },
                            label = { Text(source) }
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
