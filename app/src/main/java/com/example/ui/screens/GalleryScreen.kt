package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.UnfoldLess
import androidx.compose.material.icons.outlined.UnfoldMore
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Dnd55Rules
import com.example.data.model.Monster
import com.example.ui.components.CreatureArtRegistry
import com.example.ui.components.CreatureArtView
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PlayerArtLightbox
import com.example.ui.theme.LocalBestiaryColors
import com.example.ui.theme.LocalSourceBookPalette

private data class GalleryBookSection(
    val source: String,
    val totalCount: Int,
    val illustratedCount: Int,
    val monsters: List<Monster>
)

@Composable
fun GalleryScreen(
    allMonsters: List<Monster>,
    showPlayerArtName: Boolean,
    onShowPlayerArtNameChange: (Boolean) -> Unit,
    onBack: () -> Unit,
    onOpenMonsterSheet: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bookPalette = LocalSourceBookPalette.current

    var onlyIllustrated by rememberSaveable { mutableStateOf(true) }
    var selectedBook by rememberSaveable { mutableStateOf<String?>(null) }
    var lightboxIndex by remember { mutableStateOf<Int?>(null) }

    val stringSetSaver = remember {
        listSaver<Set<String>, String>(
            save = { it.toList() },
            restore = { it.toSet() }
        )
    }
    var collapsedBooks by rememberSaveable(stateSaver = stringSetSaver) {
        mutableStateOf(emptySet())
    }

    // Pre-compute artwork availability map once per monster list update
    val artStatus = remember(allMonsters) {
        allMonsters.associate { m ->
            val hasReal = CreatureArtRegistry.hasRealArtwork(context, m)
            val isVector = !hasReal && CreatureArtRegistry.hasVectorOrSafeSpider(context, m)
            m.id to (hasReal to isVector)
        }
    }

    val totalIllustrated = remember(artStatus) {
        artStatus.values.count { it.first || it.second }
    }

    val bookOrder = remember(allMonsters) {
        allMonsters
            .map { it.source.ifBlank { "Personalizado" } }
            .distinct()
            .sortedWith(
                compareBy(
                    { !it.equals("Monster Manual 2024", ignoreCase = true) },
                    { it.lowercase() }
                )
            )
    }

    val sections = remember(allMonsters, artStatus, onlyIllustrated, selectedBook, bookOrder) {
        val grouped = allMonsters.groupBy { it.source.ifBlank { "Personalizado" } }
        bookOrder.mapNotNull { source ->
            if (selectedBook != null && selectedBook != source) return@mapNotNull null
            val allInBook = grouped[source].orEmpty().sortedBy { it.name.lowercase() }
            val illustratedCount = allInBook.count { m ->
                val pair = artStatus[m.id]
                pair?.first == true || pair?.second == true
            }
            val visible = if (onlyIllustrated) {
                allInBook.filter { m ->
                    val pair = artStatus[m.id]
                    pair?.first == true || pair?.second == true
                }
            } else {
                allInBook
            }
            if (visible.isEmpty() && onlyIllustrated) return@mapNotNull null
            GalleryBookSection(
                source = source,
                totalCount = allInBook.size,
                illustratedCount = illustratedCount,
                monsters = visible
            )
        }
    }

    // Ordered flat list matching visible expanded books for lightbox prev/next navigation
    val flatVisibleMonsters = remember(sections, collapsedBooks) {
        sections.flatMap { section ->
            if (section.source in collapsedBooks) emptyList() else section.monsters
        }
    }

    val allCollapsed = sections.isNotEmpty() && sections.all { it.source in collapsedBooks }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        // Top header bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("gallery_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.gallery_title),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$totalIllustrated de ${allMonsters.size} criaturas ilustradas",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (sections.isNotEmpty()) {
                IconButton(
                    onClick = {
                        collapsedBooks = if (allCollapsed) emptySet()
                        else sections.map { it.source }.toSet()
                    },
                    modifier = Modifier.testTag("gallery_toggle_expand_all")
                ) {
                    Icon(
                        imageVector = if (allCollapsed) Icons.Outlined.UnfoldMore else Icons.Outlined.UnfoldLess,
                        contentDescription = if (allCollapsed) "Expandir todos os livros" else "Recolher todos os livros",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Filter chips: Only Illustrated toggle + Book selector
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            item(key = "toggle_only_art") {
                FilterChip(
                    selected = onlyIllustrated,
                    onClick = { onlyIllustrated = !onlyIllustrated },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = if (onlyIllustrated) stringResource(R.string.gallery_filter_with_art)
                            else stringResource(R.string.gallery_filter_all),
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.testTag("gallery_only_art_chip")
                )
            }

            item(key = "book_all") {
                FilterChip(
                    selected = selectedBook == null,
                    onClick = { selectedBook = null },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.AutoStories,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Todos os livros",
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("gallery_book_all")
                )
            }

            items(bookOrder, key = { "chip_$it" }) { source ->
                val bookStyle = bookPalette.styleFor(source)
                val countIllustrated = remember(allMonsters, artStatus, source) {
                    allMonsters.count {
                        it.source.ifBlank { "Personalizado" } == source &&
                            (artStatus[it.id]?.first == true || artStatus[it.id]?.second == true)
                    }
                }
                val selected = selectedBook == source
                FilterChip(
                    selected = selected,
                    onClick = { selectedBook = if (selected) null else source },
                    label = {
                        Text(
                            text = "${bookStyle.chipLabel} ($countIllustrated)",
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
                        selectedBorderColor = bookStyle.fg.copy(alpha = 0.8f),
                        selectedBorderWidth = 1.5.dp
                    ),
                    modifier = Modifier.testTag("gallery_book_${Dnd55Rules.slugify(source)}")
                )
            }
        }

        // Responsive book-grouped art gallery grid
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            val columns = when {
                maxWidth >= 960.dp -> 4
                maxWidth >= 600.dp -> 3
                else -> 2
            }

            if (sections.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    EmptyStatePanel(
                        title = "Nenhuma arte pronta neste livro ainda",
                        hint = "Você pode exibir todas as fichas para ver os emblemas ou voltar ao filtro de todos os livros.",
                        actionLabel = stringResource(R.string.gallery_filter_all),
                        onAction = { onlyIllustrated = false }
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = 32.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 1120.dp)
                        .align(Alignment.TopCenter)
                        .testTag("gallery_list")
                ) {
                    sections.forEach { section ->
                        val isExpanded = section.source !in collapsedBooks
                        val bookStyle = bookPalette.styleFor(section.source)

                        item(key = "book_header_${section.source}") {
                            GalleryBookHeader(
                                source = section.source,
                                illustratedCount = section.illustratedCount,
                                totalCount = section.totalCount,
                                accentBg = bookStyle.bg,
                                accentFg = bookStyle.fg,
                                expanded = isExpanded,
                                onClick = {
                                    collapsedBooks = if (isExpanded) {
                                        collapsedBooks + section.source
                                    } else {
                                        collapsedBooks - section.source
                                    }
                                },
                                modifier = Modifier.animateItem()
                            )
                        }

                        if (isExpanded) {
                            val rows = section.monsters.chunked(columns)
                            items(
                                items = rows.withIndex().toList(),
                                key = { (rowIdx, _) -> "row_${section.source}_$rowIdx" }
                            ) { (_, rowMonsters) ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .animateItem()
                                ) {
                                    rowMonsters.forEach { monster ->
                                        val isVector = artStatus[monster.id]?.second == true
                                        GalleryShowcaseCard(
                                            monster = monster,
                                            accentColor = bookStyle.fg,
                                            isVector = isVector,
                                            onClick = {
                                                val idx = flatVisibleMonsters.indexOfFirst { it.id == monster.id }
                                                if (idx >= 0) lightboxIndex = idx
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(columns - rowMonsters.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val activeIdx = lightboxIndex
    if (activeIdx != null && activeIdx in flatVisibleMonsters.indices) {
        val activeMonster = flatVisibleMonsters[activeIdx]
        PlayerArtLightbox(
            monster = activeMonster,
            initialShowName = showPlayerArtName,
            onShowNameChange = onShowPlayerArtNameChange,
            counterLabel = "${activeIdx + 1} / ${flatVisibleMonsters.size}",
            onPrevious = if (flatVisibleMonsters.size > 1) {
                {
                    lightboxIndex = if (activeIdx > 0) activeIdx - 1 else flatVisibleMonsters.lastIndex
                }
            } else null,
            onNext = if (flatVisibleMonsters.size > 1) {
                {
                    lightboxIndex = if (activeIdx < flatVisibleMonsters.lastIndex) activeIdx + 1 else 0
                }
            } else null,
            onOpenSheet = {
                lightboxIndex = null
                onOpenMonsterSheet(activeMonster.id)
            },
            onDismiss = { lightboxIndex = null }
        )
    }
}

@Composable
private fun GalleryBookHeader(
    source: String,
    illustratedCount: Int,
    totalCount: Int,
    accentBg: Color,
    accentFg: Color,
    expanded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "gallery_book_chevron"
    )
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = accentBg.copy(alpha = if (expanded) 0.85f else 0.55f),
        border = BorderStroke(
            width = if (expanded) 1.25.dp else 1.dp,
            color = accentFg.copy(alpha = if (expanded) 0.45f else 0.22f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("gallery_section_${Dnd55Rules.slugify(source)}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.AutoStories,
                contentDescription = null,
                tint = accentFg,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = source,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = accentFg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$illustratedCount de $totalCount com arte",
                    style = MaterialTheme.typography.labelMedium,
                    color = accentFg.copy(alpha = 0.85f)
                )
            }
            Icon(
                imageVector = Icons.Outlined.ExpandMore,
                contentDescription = if (expanded) "Recolher $source" else "Expandir $source",
                tint = accentFg,
                modifier = Modifier
                    .size(24.dp)
                    .rotate(rotation)
            )
        }
    }
}

@Composable
private fun GalleryShowcaseCard(
    monster: Monster,
    accentColor: Color,
    isVector: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bestiaryColors = LocalBestiaryColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 2.dp,
        border = BorderStroke(
            width = 1.dp,
            color = bestiaryColors.statRule.copy(alpha = 0.28f)
        ),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("gallery_card_${monster.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.45f)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            ) {
                CreatureArtView(
                    monster = monster,
                    showTypeCaption = false,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (isVector) {
                    Surface(
                        shape = CircleShape,
                        color = accentColor.copy(alpha = 0.88f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Brush,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = stringResource(R.string.gallery_vector_badge),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = monster.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
