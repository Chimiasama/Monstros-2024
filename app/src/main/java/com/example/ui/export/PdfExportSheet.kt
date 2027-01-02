package com.example.ui.export

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.data.model.Monster
import com.example.ui.components.ThemePickerSheet
import com.example.ui.theme.BestiaryPalettes
import com.example.ui.theme.BestiaryThemePalette
import com.example.ui.theme.BestiaryThemeSkinRegistry
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

enum class PdfExportFormat(val label: String) {
    A4_SHEET("Folha A4"),
    CARD_MTG("Cartão MTG"),
    CARD_TARO("Cartão Tarô")
}

enum class PdfContentMode(val label: String, val subtitle: String) {
    FULL_ILLUSTRATED(
        label = "Completo com Artes",
        subtitle = "Fichas sequenciais bonitas, com retrato e tema"
    ),
    COMPACT_COMBAT(
        label = "Simplificado (Combate)",
        subtitle = "Sem arte, fundo branco, econômico e com PV"
    )
}

data class PdfExportRequest(
    val monsters: List<Monster>,
    val title: String,
    val suggestedFileName: String,
    val format: PdfExportFormat,
    val contentMode: PdfContentMode = PdfContentMode.FULL_ILLUSTRATED,
    val palette: BestiaryThemePalette,
    val includeArt: Boolean,
    val includeLore: Boolean,
    val includeEncounterCover: Boolean = true,
    val includeHpBoxes: Boolean = true,
    val encounterContext: EncounterPdfContext? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfExportSheet(
    title: String,
    monsters: List<Monster>,
    suggestedBaseName: String,
    activeAppPaletteId: String,
    savedPdfThemeId: String?,
    encounterContext: EncounterPdfContext? = null,
    onSavePdfThemeId: (String?) -> Unit,
    onSaveToDevice: (PdfExportRequest) -> Unit,
    onSharePdf: (PdfExportRequest) -> Unit,
    onPrintPdf: (PdfExportRequest) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedFormat by remember { mutableStateOf(PdfExportFormat.A4_SHEET) }
    var contentMode by remember { mutableStateOf(PdfContentMode.FULL_ILLUSTRATED) }
    var includeArt by remember { mutableStateOf(true) }
    var includeLore by remember { mutableStateOf(true) }
    var includeEncounterCover by remember { mutableStateOf(true) }
    var includeHpBoxes by remember { mutableStateOf(true) }
    var useCustomTheme by remember(savedPdfThemeId) { mutableStateOf(savedPdfThemeId != null) }
    var customThemeId by remember(savedPdfThemeId, activeAppPaletteId) {
        mutableStateOf(savedPdfThemeId ?: activeAppPaletteId)
    }
    var showPdfThemePicker by remember { mutableStateOf(false) }

    val effectivePalette = remember(useCustomTheme, customThemeId, activeAppPaletteId) {
        BestiaryPalettes.findById(if (useCustomTheme) customThemeId else activeAppPaletteId)
    }
    val isCompactA4 = selectedFormat == PdfExportFormat.A4_SHEET && contentMode == PdfContentMode.COMPACT_COMBAT

    fun buildRequest(): PdfExportRequest {
        val suffix = when {
            isCompactA4 -> "combate_simplificado"
            selectedFormat == PdfExportFormat.A4_SHEET -> "ficha_a4"
            selectedFormat == PdfExportFormat.CARD_MTG -> "cartoes_mtg"
            else -> "cartoes_taro"
        }
        return PdfExportRequest(
            monsters = monsters,
            title = title,
            suggestedFileName = "${suggestedBaseName}_${suffix}.pdf",
            format = selectedFormat,
            contentMode = contentMode,
            palette = effectivePalette,
            includeArt = if (isCompactA4) false else includeArt,
            includeLore = if (isCompactA4) false else includeLore,
            includeEncounterCover = includeEncounterCover,
            includeHpBoxes = includeHpBoxes,
            encounterContext = encounterContext
        )
    }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.PictureAsPdf,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "${monsters.size} ${if (monsters.size == 1) "ficha" else "fichas"} • geração 100% offline",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider()

            Text("Formato de saída", style = MaterialTheme.typography.titleSmall)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PdfExportFormat.entries.forEach { format ->
                    FilterChip(
                        selected = selectedFormat == format,
                        onClick = { selectedFormat = format },
                        leadingIcon = {
                            Icon(
                                imageVector = if (format == PdfExportFormat.A4_SHEET) Icons.Outlined.Description else Icons.Outlined.Style,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = { Text(format.label) },
                        modifier = Modifier.testTag("pdf_format_${format.name}")
                    )
                }
            }
            Text(
                text = when {
                    isCompactA4 -> "Versão econômica para impressão: vários monstros por folha A4, sem arte, sem notas e com caixinhas de PV opcionais."
                    selectedFormat == PdfExportFormat.A4_SHEET -> "Bloco completo D&D 5.5 em folha A4 com margens seguras e continuação automática."
                    selectedFormat == PdfExportFormat.CARD_MTG -> CardFormat.MTG.detail + " • frente e verso espelhado com marcas de corte."
                    else -> CardFormat.TARO.detail + " • frente e verso espelhado com marcas de corte."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (selectedFormat == PdfExportFormat.A4_SHEET) {
                Text("Estilo das fichas", style = MaterialTheme.typography.titleSmall)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PdfContentMode.entries.forEach { mode ->
                        val selected = contentMode == mode
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                width = if (selected) 1.6.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { contentMode = mode }
                                .testTag("pdf_mode_${mode.name}")
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = mode.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider()

            if (isCompactA4) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Caixinhas de PV para anotar a lápis", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = if (encounterContext != null) "Uma caixa por unidade de cada monstro" else "Um campo de PV por criatura",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = includeHpBoxes,
                        onCheckedChange = { includeHpBoxes = it },
                        modifier = Modifier.testTag("pdf_hp_boxes_switch")
                    )
                }
            } else {
                // Independent PDF Theme selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Tema independente para o PDF", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = if (useCustomTheme) "Usar tema próprio na exportação" else "Seguir o tema atual do aplicativo",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = useCustomTheme,
                        onCheckedChange = { enabled ->
                            useCustomTheme = enabled
                            onSavePdfThemeId(if (enabled) customThemeId else null)
                        }
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = useCustomTheme) { showPdfThemePicker = true }
                        .testTag("pdf_theme_selector_card")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(effectivePalette.light.bg)
                                .border(2.dp, effectivePalette.light.accent, CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = effectivePalette.name + if (BestiaryThemeSkinRegistry.isIllustrated(effectivePalette.id)) " • Aquarela" else "",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = if (useCustomTheme) "Toque para escolher entre os 18 temas" else "Acompanhando o tema do app",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (useCustomTheme) {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = "Escolher tema do PDF",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Optional content toggles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Incluir retrato / arte", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = includeArt, onCheckedChange = { includeArt = it })
                }
                if (selectedFormat == PdfExportFormat.A4_SHEET) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Incluir notas e ecologia", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = includeLore, onCheckedChange = { includeLore = it })
                    }
                    if (encounterContext != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Capa com resumo do encontro", style = MaterialTheme.typography.bodyMedium)
                            Switch(
                                checked = includeEncounterCover,
                                onCheckedChange = { includeEncounterCover = it },
                                modifier = Modifier.testTag("pdf_encounter_cover_switch")
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    onSavePdfThemeId(if (useCustomTheme) customThemeId else null)
                    onSaveToDevice(buildRequest())
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("pdf_save_button")
            ) {
                Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Salvar PDF no aparelho")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onSavePdfThemeId(if (useCustomTheme) customThemeId else null)
                        onSharePdf(buildRequest())
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("pdf_share_button")
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Compartilhar")
                }
                OutlinedButton(
                    onClick = {
                        onSavePdfThemeId(if (useCustomTheme) customThemeId else null)
                        onPrintPdf(buildRequest())
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("pdf_print_button")
                ) {
                    Icon(Icons.Outlined.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Imprimir")
                }
            }
        }
    }

    if (showPdfThemePicker) {
        ThemePickerSheet(
            title = "Tema do PDF (18)",
            subtitle = "Independente do tema da tela do aplicativo.",
            selectedPaletteId = customThemeId,
            onSelect = { palette ->
                customThemeId = palette.id
                onSavePdfThemeId(palette.id)
            },
            onDismiss = { showPdfThemePicker = false }
        )
    }
}

object PdfExportRunner {

    fun writeToStream(context: Context, request: PdfExportRequest, output: java.io.OutputStream) {
        when (request.format) {
            PdfExportFormat.A4_SHEET -> if (request.contentMode == PdfContentMode.COMPACT_COMBAT) {
                CompactEncounterPdfGenerator.generate(
                    context = context,
                    monsters = request.monsters,
                    encounterContext = request.encounterContext,
                    includeHpBoxes = request.includeHpBoxes,
                    output = output
                )
            } else {
                EncounterPdfGenerator.generate(
                    context = context,
                    monsters = request.monsters,
                    palette = request.palette,
                    options = EncounterPdfOptions(
                        includeArt = request.includeArt,
                        includeLore = request.includeLore,
                        encounterContext = request.encounterContext,
                        includeEncounterCover = request.includeEncounterCover
                    ),
                    output = output
                )
            }
            PdfExportFormat.CARD_MTG -> MonsterCardPdfGenerator.generate(
                context = context,
                monsters = request.monsters,
                format = CardFormat.MTG,
                palette = request.palette,
                includeArt = request.includeArt,
                output = output
            )
            PdfExportFormat.CARD_TARO -> MonsterCardPdfGenerator.generate(
                context = context,
                monsters = request.monsters,
                format = CardFormat.TARO,
                palette = request.palette,
                includeArt = request.includeArt,
                output = output
            )
        }
    }

    fun writeCacheFile(context: Context, request: PdfExportRequest): File {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = request.suggestedFileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val file = File(exportDir, safeName)
        FileOutputStream(file).use { out ->
            writeToStream(context, request, out)
        }
        return file
    }

    fun sharePdfFile(context: Context, file: File, title: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Compartilhar PDF"))
    }

    fun printPdfFile(context: Context, file: File, jobName: String) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(file.name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                runCatching {
                    FileInputStream(file).use { input ->
                        FileOutputStream(destination.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                }.onSuccess {
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                }.onFailure { err ->
                    callback.onWriteFailed(err.message)
                }
            }
        }
        printManager.print(
            jobName,
            adapter,
            PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                .build()
        )
    }
}
