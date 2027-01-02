package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DataObject
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.model.Dnd55Rules
import com.example.data.model.Monster
import com.example.ui.components.ThemePickerSheet
import com.example.ui.export.EncounterPdfContext
import com.example.ui.export.PdfExportRequest
import com.example.ui.export.PdfExportRunner
import com.example.ui.export.PdfExportSheet
import com.example.ui.screens.BestiaryListScreen
import com.example.ui.screens.CombatTrackerScreen
import com.example.ui.screens.EncountersScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.LibraryJsonScreen
import com.example.ui.screens.MonsterDetailScreen
import com.example.ui.screens.MonsterEditorScreen
import com.example.ui.theme.BestiaryTheme
import com.example.ui.theme.ThemeBackdrop
import com.example.ui.viewmodel.BestiaryViewModel
import com.example.ui.viewmodel.EncounterViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

const val ROUTE_BESTIARY = "bestiary"
const val ROUTE_ENCOUNTERS = "encounters"
const val ROUTE_COMBAT = "combat"
const val ROUTE_FAVORITES = "favorites"
const val ROUTE_LIBRARY = "library"
const val ROUTE_GALLERY = "gallery"
const val ROUTE_DETAIL = "detail/{monsterId}"
const val ROUTE_EDITOR = "editor?monsterId={monsterId}"

private data class TopDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TopDestinations = listOf(
    TopDestination(
        route = ROUTE_BESTIARY,
        labelRes = R.string.nav_bestiary,
        selectedIcon = Icons.Filled.AutoStories,
        unselectedIcon = Icons.Outlined.AutoStories,
        testTag = "nav_bestiary"
    ),
    TopDestination(
        route = ROUTE_ENCOUNTERS,
        labelRes = R.string.nav_encounters,
        selectedIcon = Icons.Filled.Shield,
        unselectedIcon = Icons.Outlined.Shield,
        testTag = "nav_encounters"
    ),
    TopDestination(
        route = ROUTE_FAVORITES,
        labelRes = R.string.nav_favorites,
        selectedIcon = Icons.Filled.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
        testTag = "nav_favorites"
    ),
    TopDestination(
        route = ROUTE_LIBRARY,
        labelRes = R.string.nav_library,
        selectedIcon = Icons.Filled.DataObject,
        unselectedIcon = Icons.Outlined.DataObject,
        testTag = "nav_library"
    )
)

private data class PdfDialogTarget(
    val title: String,
    val baseName: String,
    val monsters: List<Monster>,
    val encounterContext: EncounterPdfContext? = null
)

@Composable
fun BestiaryApp(
    viewModel: BestiaryViewModel,
    encounterViewModel: EncounterViewModel
) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val themePalette by viewModel.themePalette.collectAsStateWithLifecycle()
    val pdfThemeId by viewModel.pdfThemeId.collectAsStateWithLifecycle()
    val showPlayerArtName by viewModel.showPlayerArtName.collectAsStateWithLifecycle()
    val compactCards by viewModel.compactCards.collectAsStateWithLifecycle()
    val allMonsters by viewModel.allMonsters.collectAsStateWithLifecycle()
    val filteredMonsters by viewModel.filteredMonsters.collectAsStateWithLifecycle()
    val favoriteMonsters by viewModel.favoriteMonsters.collectAsStateWithLifecycle()
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val favoriteQuery by viewModel.favoriteQuery.collectAsStateWithLifecycle()
    val availableSources by viewModel.availableSources.collectAsStateWithLifecycle()
    val sourceCounts by viewModel.availableSourcesWithCounts.collectAsStateWithLifecycle()
    val stats by viewModel.stats.collectAsStateWithLifecycle()
    val bundledFiles by viewModel.bundledFiles.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    val encounterDraft by encounterViewModel.draft.collectAsStateWithLifecycle()
    val savedEncounters by encounterViewModel.savedEncounters.collectAsStateWithLifecycle()
    val generatorFilters by encounterViewModel.generatorFilters.collectAsStateWithLifecycle()
    val combatState by encounterViewModel.combatState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    var pendingExportJson by remember { mutableStateOf<String?>(null) }
    var pendingPdfRequest by remember { mutableStateOf<PdfExportRequest?>(null) }
    var showThemePicker by remember { mutableStateOf(false) }
    var pdfDialogTarget by remember { mutableStateOf<PdfDialogTarget?>(null) }

    val importFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        val name = resolveDisplayName(context, uri) ?: "importado.json"
                        val content = context.contentResolver.openInputStream(uri)
                            ?.bufferedReader(Charsets.UTF_8)
                            ?.use { it.readText() }
                            ?: error("Não foi possível abrir o arquivo selecionado.")
                        name to content
                    }
                }
                result.onSuccess { (name, content) ->
                    viewModel.importJson(content, fileName = name)
                }.onFailure { err ->
                    viewModel.emitMessage("Erro ao ler arquivo: ${err.message}")
                }
            }
        }
    }

    val exportFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        val json = pendingExportJson
        pendingExportJson = null
        if (uri != null && json != null) {
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)
                            ?.bufferedWriter(Charsets.UTF_8)
                            ?.use { it.write(json) }
                            ?: error("Não foi possível gravar o arquivo.")
                    }
                }
                result.onSuccess {
                    viewModel.emitMessage("Arquivo JSON salvo com sucesso!")
                }.onFailure { err ->
                    viewModel.emitMessage("Erro ao salvar JSON: ${err.message}")
                }
            }
        }
    }

    val exportPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        val req = pendingPdfRequest
        pendingPdfRequest = null
        if (uri != null && req != null) {
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            PdfExportRunner.writeToStream(context, req, out)
                        } ?: error("Não foi possível criar o PDF.")
                    }
                }
                result.onSuccess {
                    viewModel.emitMessage("PDF salvo com sucesso!")
                }.onFailure { err ->
                    viewModel.emitMessage("Erro ao gerar PDF: ${err.message}")
                }
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(encounterViewModel) {
        encounterViewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val showTopLevelNav = currentRoute in setOf(
        ROUTE_BESTIARY,
        ROUTE_ENCOUNTERS,
        ROUTE_FAVORITES,
        ROUTE_LIBRARY
    )

    fun navigateTop(route: String) {
        navController.navigate(route) {
            popUpTo(ROUTE_BESTIARY) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BestiaryTheme(themeMode = themeMode, palette = themePalette) {
        ThemeBackdrop(showCorners = showTopLevelNav) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = showTopLevelNav && maxWidth >= 840.dp

                Row(modifier = Modifier.fillMaxSize()) {
                if (useRail) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        TopDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTop(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Scaffold(
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (showTopLevelNav && !useRail) {
                            NavigationBar {
                                TopDestinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTop(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = stringResource(dest.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(dest.labelRes)) },
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }
                    },
                    contentWindowInsets = WindowInsets.safeDrawing,
                    modifier = Modifier.weight(1f)
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_BESTIARY,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        composable(ROUTE_BESTIARY) {
                            BestiaryListScreen(
                                monsters = filteredMonsters,
                                stats = stats,
                                filters = filters,
                                availableSources = availableSources,
                                sourceCounts = sourceCounts,
                                compactCards = compactCards,
                                onQueryChange = viewModel::updateSearchQuery,
                                onTypeSelected = viewModel::setTypeFilter,
                                onSizeSelected = viewModel::setSizeFilter,
                                onSourceSelected = viewModel::setSourceFilter,
                                onOriginSelected = viewModel::setOriginFilter,
                                onCrTierSelected = viewModel::setCrTierFilter,
                                onSortOrderSelected = viewModel::setSortOrder,
                                onCompactCardsChange = viewModel::setCompactCards,
                                onClearFilters = viewModel::clearFilters,
                                onMonsterClick = { id -> navController.navigate("detail/$id") },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onCreateMonster = { navController.navigate("editor") },
                                onOpenThemePicker = { showThemePicker = true },
                                onOpenGallery = { navController.navigate(ROUTE_GALLERY) }
                            )
                        }

                        composable(ROUTE_ENCOUNTERS) {
                            EncountersScreen(
                                allMonsters = allMonsters,
                                availableSources = availableSources,
                                draft = encounterDraft,
                                savedEncounters = savedEncounters,
                                generatorFilters = generatorFilters,
                                isCombatActive = combatState.isActive,
                                onSetTitle = encounterViewModel::setTitle,
                                onSetNotes = encounterViewModel::setNotes,
                                onSetInLair = encounterViewModel::setInLair,
                                onSetUniformParty = encounterViewModel::setUniformParty,
                                onToggleMixedParty = encounterViewModel::toggleMixedParty,
                                onAddPartyMember = encounterViewModel::addPartyMember,
                                onRemovePartyMember = encounterViewModel::removePartyMember,
                                onSetPartyMemberLevel = encounterViewModel::setPartyMemberLevel,
                                onAddMonster = encounterViewModel::addMonster,
                                onUpdateQuantity = encounterViewModel::updateQuantity,
                                onToggleLock = encounterViewModel::toggleLock,
                                onRemoveMonster = encounterViewModel::removeMonster,
                                onClearDraft = encounterViewModel::clearDraft,
                                onSaveEncounter = encounterViewModel::saveCurrentEncounter,
                                onLoadEncounter = encounterViewModel::loadEncounter,
                                onDuplicateEncounter = encounterViewModel::duplicateEncounter,
                                onDeleteEncounter = encounterViewModel::deleteEncounter,
                                onTargetDifficulty = encounterViewModel::setTargetDifficulty,
                                onFormat = encounterViewModel::setFormat,
                                onTypeFilter = encounterViewModel::setTypeFilter,
                                onSourceFilter = encounterViewModel::setSourceFilter,
                                onHabitatFilter = encounterViewModel::setHabitatFilter,
                                onFavoritesOnly = encounterViewModel::setFavoritesOnly,
                                onAllowLargeHorde = encounterViewModel::setAllowLargeHorde,
                                onGenerate = { encounterViewModel.generateEncounter(allMonsters) },
                                onStartCombat = { saved ->
                                    encounterViewModel.startCombat(allMonsters, saved)
                                    if (encounterViewModel.combatState.value.isActive) {
                                        navController.navigate(ROUTE_COMBAT)
                                    }
                                },
                                onResumeCombat = {
                                    if (combatState.isActive) {
                                        navController.navigate(ROUTE_COMBAT)
                                    }
                                },
                                onExportPdf = { title, monsters, encounterCtx ->
                                    if (monsters.isNotEmpty()) {
                                        pdfDialogTarget = PdfDialogTarget(
                                            title = title,
                                            baseName = Dnd55Rules.slugify(title),
                                            monsters = monsters,
                                            encounterContext = encounterCtx
                                        )
                                    }
                                },
                                onOpenMonsterDetail = { id -> navController.navigate("detail/$id") }
                            )
                        }

                        composable(ROUTE_COMBAT) {
                            CombatTrackerScreen(
                                state = combatState,
                                onBack = { navController.popBackStack() },
                                onNextTurn = encounterViewModel::nextTurn,
                                onPrevTurn = encounterViewModel::prevTurn,
                                onRerollInitiatives = encounterViewModel::rerollInitiatives,
                                onAdjustHp = encounterViewModel::adjustCombatantHp,
                                onSetInitiative = encounterViewModel::setCombatantInitiative,
                                onToggleCondition = encounterViewModel::toggleCondition,
                                onAddHero = encounterViewModel::addHeroToCombat,
                                onRemoveCombatant = encounterViewModel::removeCombatant,
                                onEndCombat = {
                                    encounterViewModel.endCombat()
                                    navController.popBackStack()
                                },
                                onOpenMonsterSheet = { id -> navController.navigate("detail/$id") }
                            )
                        }

                        composable(ROUTE_GALLERY) {
                            GalleryScreen(
                                allMonsters = allMonsters,
                                showPlayerArtName = showPlayerArtName,
                                onShowPlayerArtNameChange = viewModel::setShowPlayerArtName,
                                onBack = { navController.popBackStack() },
                                onOpenMonsterSheet = { id -> navController.navigate("detail/$id") }
                            )
                        }

                        composable(ROUTE_FAVORITES) {
                            FavoritesScreen(
                                favorites = favoriteMonsters,
                                query = favoriteQuery,
                                compactCards = compactCards,
                                onQueryChange = viewModel::updateFavoriteQuery,
                                onMonsterClick = { id -> navController.navigate("detail/$id") },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onGoToBestiary = { navigateTop(ROUTE_BESTIARY) },
                                onExportSessionPdf = {
                                    if (favoriteMonsters.isNotEmpty()) {
                                        pdfDialogTarget = PdfDialogTarget(
                                            title = "Pacote da Sessão",
                                            baseName = "sessao_favoritos",
                                            monsters = favoriteMonsters
                                        )
                                    }
                                }
                            )
                        }

                        composable(ROUTE_LIBRARY) {
                            LibraryJsonScreen(
                                stats = stats,
                                bundledFiles = bundledFiles,
                                isBusy = isBusy,
                                themeMode = themeMode,
                                activePalette = themePalette,
                                compactCards = compactCards,
                                onPickJsonFile = {
                                    importFileLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                },
                                onPasteJson = { raw ->
                                    viewModel.importJson(raw, fileName = "JSON colado")
                                },
                                onExportAllJson = {
                                    scope.launch {
                                        pendingExportJson = viewModel.getExportAllJson()
                                        exportFileLauncher.launch("bestiario_dnd55_backup.json")
                                    }
                                },
                                onCopySchemaExample = {
                                    scope.launch {
                                        val sample = viewModel.getSampleSchemaJson()
                                        copyToClipboard(context, "Modelo JSON D&D 5.5", sample)
                                        viewModel.emitMessage("Modelo JSON copiado para a área de transferência!")
                                    }
                                },
                                onSyncAssets = { overwrite ->
                                    viewModel.syncBundledAssets(overwrite)
                                },
                                onThemeModeChange = viewModel::setThemeMode,
                                onOpenThemePicker = { showThemePicker = true },
                                onCompactCardsChange = viewModel::setCompactCards
                            )
                        }

                        composable(
                            route = ROUTE_DETAIL,
                            arguments = listOf(navArgument("monsterId") { type = NavType.StringType })
                        ) { entry ->
                            val monsterId = entry.arguments?.getString("monsterId").orEmpty()
                            val monster by viewModel.observeMonster(monsterId)
                                .collectAsStateWithLifecycle(initialValue = null)

                            MonsterDetailScreen(
                                monster = monster,
                                onBack = { navController.popBackStack() },
                                onEdit = { id -> navController.navigate("editor?monsterId=$id") },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onDuplicate = { target ->
                                    viewModel.duplicateMonster(target) { newId ->
                                        navController.navigate("detail/$newId") {
                                            popUpTo(ROUTE_BESTIARY)
                                        }
                                    }
                                },
                                onDelete = { target ->
                                    viewModel.deleteMonster(target) {
                                        navController.popBackStack()
                                    }
                                },
                                onCopyJson = { target ->
                                    val json = viewModel.getExportSingleJson(target)
                                    copyToClipboard(context, target.name, json)
                                    viewModel.emitMessage("JSON de ${target.name} copiado!")
                                },
                                onExportJsonFile = { target ->
                                    pendingExportJson = viewModel.getExportSingleJson(target)
                                    val fileName = "${Dnd55Rules.slugify(target.name)}.json"
                                    exportFileLauncher.launch(fileName)
                                },
                                onExportPdf = { target ->
                                    pdfDialogTarget = PdfDialogTarget(
                                        title = target.name,
                                        baseName = Dnd55Rules.slugify(target.name),
                                        monsters = listOf(target)
                                    )
                                },
                                onAddToEncounter = { target ->
                                    encounterViewModel.addMonster(target)
                                },
                                showPlayerArtName = showPlayerArtName,
                                onShowPlayerArtNameChange = viewModel::setShowPlayerArtName
                            )
                        }

                        composable(
                            route = ROUTE_EDITOR,
                            arguments = listOf(
                                navArgument("monsterId") {
                                    type = NavType.StringType
                                    nullable = true
                                    defaultValue = null
                                }
                            )
                        ) { entry ->
                            val monsterId = entry.arguments?.getString("monsterId")
                            val existing by if (!monsterId.isNullOrBlank()) {
                                viewModel.observeMonster(monsterId).collectAsStateWithLifecycle(initialValue = null)
                            } else {
                                remember { mutableStateOf(null) }
                            }

                            MonsterEditorScreen(
                                existingMonster = existing,
                                onBack = { navController.popBackStack() },
                                onSave = { saved ->
                                    viewModel.saveMonster(saved) { id ->
                                        navController.navigate("detail/$id") {
                                            popUpTo(ROUTE_BESTIARY)
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
                }
            }
        }

        if (showThemePicker) {
            ThemePickerSheet(
                selectedPaletteId = themePalette.id,
                onSelect = { selected -> viewModel.setPaletteId(selected.id) },
                onDismiss = { showThemePicker = false }
            )
        }

        pdfDialogTarget?.let { target ->
            PdfExportSheet(
                title = target.title,
                monsters = target.monsters,
                suggestedBaseName = target.baseName,
                activeAppPaletteId = themePalette.id,
                savedPdfThemeId = pdfThemeId,
                encounterContext = target.encounterContext,
                onSavePdfThemeId = viewModel::setPdfThemeId,
                onSaveToDevice = { req ->
                    pendingPdfRequest = req
                    exportPdfLauncher.launch(req.suggestedFileName)
                },
                onSharePdf = { req ->
                    scope.launch {
                        val result = withContext(Dispatchers.IO) {
                            runCatching { PdfExportRunner.writeCacheFile(context, req) }
                        }
                        result.onSuccess { file ->
                            PdfExportRunner.sharePdfFile(context, file, req.title)
                        }.onFailure { err ->
                            viewModel.emitMessage("Erro ao compartilhar PDF: ${err.message}")
                        }
                    }
                },
                onPrintPdf = { req ->
                    scope.launch {
                        val result = withContext(Dispatchers.IO) {
                            runCatching { PdfExportRunner.writeCacheFile(context, req) }
                        }
                        result.onSuccess { file ->
                            PdfExportRunner.printPdfFile(context, file, req.title)
                        }.onFailure { err ->
                            viewModel.emitMessage("Erro ao imprimir PDF: ${err.message}")
                        }
                    }
                },
                onDismiss = { pdfDialogTarget = null }
            )
        }
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun resolveDisplayName(context: Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0 && cursor.moveToFirst()) cursor.getString(nameIndex) else null
        }
    }.getOrNull()
}
