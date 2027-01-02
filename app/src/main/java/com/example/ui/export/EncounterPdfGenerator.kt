package com.example.ui.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.text.style.StyleSpan
import androidx.compose.ui.graphics.toArgb
import com.example.data.model.Dnd55Rules
import com.example.data.model.Monster
import com.example.data.model.MonsterFeature
import com.example.ui.theme.BestiaryThemePalette
import com.example.ui.theme.PaletteColors
import java.io.OutputStream

data class EncounterPdfOptions(
    val includeArt: Boolean = true,
    val includeLore: Boolean = true,
    val useDarkPaper: Boolean = false,
    val encounterContext: EncounterPdfContext? = null,
    val includeEncounterCover: Boolean = true
)

/**
 * Generates offline, print-ready A4 (595 x 842 pt) D&D 5.5 monster stat blocks
 * or complete multi-monster Session Packs directly on device via PdfDocument.
 */
object EncounterPdfGenerator {
    const val PAGE_WIDTH = 595
    const val PAGE_HEIGHT = 842

    // Safe printable content box inside the illustrated watercolor borders (12%-88% W, 11%-87% H)
    private const val MARGIN_LEFT = 72f
    private const val MARGIN_RIGHT = 72f
    private const val MARGIN_TOP = 88f
    private const val MARGIN_BOTTOM = 104f
    private const val CONTENT_WIDTH = PAGE_WIDTH - MARGIN_LEFT - MARGIN_RIGHT

    fun generate(
        context: Context,
        monsters: List<Monster>,
        palette: BestiaryThemePalette,
        options: EncounterPdfOptions,
        output: OutputStream
    ) {
        require(monsters.isNotEmpty()) { "Nenhum monstro selecionado para exportar." }

        // Watercolor A4 backgrounds are light parchment; force light palette text when using them
        val bgBitmap = if (!options.useDarkPaper) {
            PdfThemeAssets.decodeA4Background(context, palette.id)
        } else {
            null
        }
        val effectiveDark = options.useDarkPaper && bgBitmap == null
        val colors = palette.colors(isDark = effectiveDark)
        val fonts = PdfThemeAssets.loadFonts(context, palette.fontTrio)

        val pdf = PdfDocument()
        try {
            var pageNumber = 1
            val ctx = options.encounterContext
            if (ctx != null && options.includeEncounterCover) {
                val coverWriter = PageWriter(
                    pdf = pdf,
                    palette = palette,
                    colors = colors,
                    fonts = fonts,
                    bgBitmap = bgBitmap,
                    monsterName = ctx.title,
                    monsterSource = "Resumo do Encontro • SRD 5.2",
                    pageNumber = pageNumber
                )
                coverWriter.drawEncounterCover(ctx, monsters)
                pageNumber = coverWriter.finish()
            }
            monsters.forEach { monster ->
                val qty = ctx?.quantityFor(monster.id) ?: 1
                val writer = PageWriter(
                    pdf = pdf,
                    palette = palette,
                    colors = colors,
                    fonts = fonts,
                    bgBitmap = bgBitmap,
                    monsterName = monster.name,
                    monsterSource = monster.source,
                    pageNumber = pageNumber
                )
                writer.drawMonster(context, monster, options, quantity = qty)
                pageNumber = writer.finish()
            }
            pdf.writeTo(output)
        } finally {
            bgBitmap?.recycle()
            pdf.close()
        }
    }

    private class PageWriter(
        private val pdf: PdfDocument,
        private val palette: BestiaryThemePalette,
        private val colors: PaletteColors,
        private val fonts: PdfThemeFonts,
        private val bgBitmap: Bitmap?,
        private val monsterName: String,
        private val monsterSource: String,
        private var pageNumber: Int
    ) {
        private lateinit var page: PdfDocument.Page
        private lateinit var canvas: Canvas
        private var y = MARGIN_TOP
        private val bottomLimit = PAGE_HEIGHT - MARGIN_BOTTOM

        private val accentArgb = colors.accent.toArgb()
        private val secondaryArgb = colors.secondary.toArgb()
        private val textArgb = colors.text.toArgb()
        private val mutedArgb = colors.textMuted.toArgb()
        private val cardBgArgb = colors.surfaceCard.copy(alpha = if (bgBitmap != null) 0.76f else 1f).toArgb()
        private val altBgArgb = colors.surfaceAlt.copy(alpha = if (bgBitmap != null) 0.68f else 1f).toArgb()
        private val borderArgb = colors.border.toArgb()

        private val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentArgb
            textSize = 21f
            typeface = fonts.display
        }
        private val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedArgb
            textSize = 9.5f
            typeface = fonts.bodyItalic
        }
        private val sectionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentArgb
            textSize = 11.5f
            typeface = fonts.display
        }
        private val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textArgb
            textSize = 8.6f
            typeface = fonts.body
        }
        private val labelPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentArgb
            textSize = 8.2f
            typeface = fonts.bodyBold
        }
        private val monoPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textArgb
            textSize = 9.2f
            typeface = fonts.mono
        }
        private val smallMutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedArgb
            textSize = 7.4f
            typeface = fonts.body
        }
        private val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentArgb
            strokeWidth = 1.6f
        }
        private val thinRulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderArgb
            strokeWidth = 0.7f
        }
        private val cardFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardBgArgb
            style = Paint.Style.FILL
        }
        private val altFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = altBgArgb
            style = Paint.Style.FILL
        }
        private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderArgb
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }

        init {
            startPage(isContinuation = false)
        }

        private fun startPage(isContinuation: Boolean) {
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            page = pdf.startPage(info)
            canvas = page.canvas
            PdfThemeAssets.drawPageBackdrop(canvas, PAGE_WIDTH, PAGE_HEIGHT, palette, colors, bgBitmap)
            y = MARGIN_TOP
            if (isContinuation) {
                val contText = "$monsterName — continuação"
                canvas.drawText(contText, MARGIN_LEFT, y + 10f, labelPaint)
                y += 16f
                drawAccentRule(y)
                y += 12f
            }
        }

        private fun finishCurrentPage() {
            // Subtle centered page footer safely above bottom margin
            val footer = "$monsterSource  •  Bestiário 5.5  •  Pág. $pageNumber"
            val fw = smallMutedPaint.measureText(footer)
            canvas.drawText(footer, (PAGE_WIDTH - fw) / 2f, PAGE_HEIGHT - 76f, smallMutedPaint)
            pdf.finishPage(page)
            pageNumber++
        }

        private fun ensureSpace(requiredHeight: Float) {
            if (y + requiredHeight > bottomLimit) {
                finishCurrentPage()
                startPage(isContinuation = true)
            }
        }

        fun finish(): Int {
            finishCurrentPage()
            return pageNumber
        }

        fun drawEncounterCover(ctx: EncounterPdfContext, monsters: List<Monster>) {
            val ev = ctx.evaluation
            val titleLayout = PdfThemeAssets.makeStaticLayout(ctx.title.ifBlank { "Encontro" }, titlePaint, CONTENT_WIDTH.toInt())
            PdfThemeAssets.drawLayout(canvas, titleLayout, MARGIN_LEFT, y)
            y += titleLayout.height + 4f

            val subText = buildString {
                append(ctx.partySummary())
                append("  •  SRD 5.2")
                if (ctx.inLair) append("  •  No Covil")
            }
            canvas.drawText(subText, MARGIN_LEFT, y + 8f, subtitlePaint)
            y += 16f
            drawAccentRule(y)
            y += 14f

            // Summary strip card
            val stripH = 48f
            val stripRect = RectF(MARGIN_LEFT, y, MARGIN_LEFT + CONTENT_WIDTH, y + stripH)
            canvas.drawRoundRect(stripRect, 6f, 6f, cardFillPaint)
            canvas.drawRoundRect(stripRect, 6f, 6f, strokePaint)
            val thirdW = CONTENT_WIDTH / 3f
            drawCoreStatCell(MARGIN_LEFT, y, thirdW, "DIFICULDADE", ev.difficulty.label.uppercase(), "SRD 5.2 (sem mult.)")
            drawCoreStatCell(MARGIN_LEFT + thirdW, y, thirdW, "XP TOTAL", Dnd55Rules.formatXp(ev.totalXp), "${ev.totalMonsters} ${if (ev.totalMonsters == 1) "criatura" else "criaturas"}")
            drawCoreStatCell(MARGIN_LEFT + thirdW * 2f, y, thirdW, "ORÇAMENTO ALTO", Dnd55Rules.formatXp(ev.budget.high), "Baixa ${Dnd55Rules.formatXp(ev.budget.low)} / Mod. ${Dnd55Rules.formatXp(ev.budget.moderate)}")
            canvas.drawLine(MARGIN_LEFT + thirdW, y + 8f, MARGIN_LEFT + thirdW, y + stripH - 8f, thinRulePaint)
            canvas.drawLine(MARGIN_LEFT + thirdW * 2f, y + 8f, MARGIN_LEFT + thirdW * 2f, y + stripH - 8f, thinRulePaint)
            y += stripH + 14f

            if (ev.warnings.isNotEmpty()) {
                drawSectionHeader("Alertas do Encontro")
                ev.warnings.forEach { w ->
                    val wLayout = PdfThemeAssets.makeStaticLayout("• ${w.message}", bodyPaint, CONTENT_WIDTH.toInt())
                    ensureSpace(wLayout.height + 4f)
                    PdfThemeAssets.drawLayout(canvas, wLayout, MARGIN_LEFT, y)
                    y += wLayout.height + 4f
                }
                y += 8f
            }

            drawSectionHeader("Criaturas do Encontro")
            val headerY = y
            val rowH = 22f
            val hdrRect = RectF(MARGIN_LEFT, headerY, MARGIN_LEFT + CONTENT_WIDTH, headerY + 18f)
            canvas.drawRoundRect(hdrRect, 4f, 4f, altFillPaint)
            canvas.drawText("QTD", MARGIN_LEFT + 8f, headerY + 12f, labelPaint)
            canvas.drawText("CRIATURA", MARGIN_LEFT + 44f, headerY + 12f, labelPaint)
            canvas.drawText("ND", MARGIN_LEFT + 250f, headerY + 12f, labelPaint)
            canvas.drawText("CA", MARGIN_LEFT + 292f, headerY + 12f, labelPaint)
            canvas.drawText("INIC.", MARGIN_LEFT + 328f, headerY + 12f, labelPaint)
            canvas.drawText("PV", MARGIN_LEFT + 368f, headerY + 12f, labelPaint)
            canvas.drawText("XP", MARGIN_LEFT + 408f, headerY + 12f, labelPaint)
            y += 20f

            monsters.forEachIndexed { idx, m ->
                ensureSpace(rowH + 4f)
                if (idx % 2 == 1) {
                    canvas.drawRect(MARGIN_LEFT, y, MARGIN_LEFT + CONTENT_WIDTH, y + rowH, altFillPaint)
                }
                val qty = ctx.quantityFor(m.id)
                val unitXp = if (ctx.inLair && m.lairXp != null && m.lairXp > 0) m.lairXp else if (m.xp > 0) m.xp else Dnd55Rules.xpForCr(m.cr)
                canvas.drawText("${qty}×", MARGIN_LEFT + 8f, y + 14f, monoPaint)
                val safeName = if (m.name.length > 29) m.name.take(28) + "…" else m.name
                canvas.drawText(safeName, MARGIN_LEFT + 44f, y + 14f, bodyPaint)
                canvas.drawText(m.cr, MARGIN_LEFT + 250f, y + 14f, monoPaint)
                canvas.drawText(m.ac.toString(), MARGIN_LEFT + 292f, y + 14f, monoPaint)
                canvas.drawText(Dnd55Rules.formatSigned(m.initiativeBonus), MARGIN_LEFT + 328f, y + 14f, monoPaint)
                canvas.drawText(m.hp.toString(), MARGIN_LEFT + 368f, y + 14f, monoPaint)
                canvas.drawText(Dnd55Rules.formatXp(unitXp * qty), MARGIN_LEFT + 408f, y + 14f, monoPaint)
                canvas.drawLine(MARGIN_LEFT, y + rowH, MARGIN_LEFT + CONTENT_WIDTH, y + rowH, thinRulePaint)
                y += rowH
            }

            if (ctx.notes.isNotBlank()) {
                y += 12f
                drawSectionHeader("Notas do Mestre")
                val nLayout = PdfThemeAssets.makeStaticLayout(ctx.notes, bodyPaint, CONTENT_WIDTH.toInt())
                ensureSpace(nLayout.height + 6f)
                PdfThemeAssets.drawLayout(canvas, nLayout, MARGIN_LEFT, y)
                y += nLayout.height + 6f
            }
        }

        fun drawMonster(context: Context, monster: Monster, options: EncounterPdfOptions, quantity: Int = 1) {
            val portrait = if (options.includeArt) {
                PdfThemeAssets.decodeMonsterPortrait(context, monster, maxDim = 640)
            } else null

            // Header block (optional thumbnail on the right)
            val artSize = if (portrait != null) 78f else 0f
            val headerTextWidth = (CONTENT_WIDTH - (if (portrait != null) artSize + 12f else 0f)).toInt()

            val titleDisplay = if (quantity > 1) "${quantity}× ${monster.name}" else monster.name
            val titleLayout = PdfThemeAssets.makeStaticLayout(titleDisplay, titlePaint, headerTextWidth)
            val subLayout = PdfThemeAssets.makeStaticLayout(monster.typeHeader, subtitlePaint, headerTextWidth)
            val headerH = maxOf(titleLayout.height + subLayout.height + 10f, artSize)

            PdfThemeAssets.drawLayout(canvas, titleLayout, MARGIN_LEFT, y)
            PdfThemeAssets.drawLayout(canvas, subLayout, MARGIN_LEFT, y + titleLayout.height + 3f)

            val sourceLabel = "${monster.source.ifBlank { "Homebrew" }} • ${monster.origin.label}"
            canvas.drawText(sourceLabel, MARGIN_LEFT, y + titleLayout.height + subLayout.height + 15f, smallMutedPaint)

            if (portrait != null) {
                val rect = RectF(
                    MARGIN_LEFT + CONTENT_WIDTH - artSize,
                    y,
                    MARGIN_LEFT + CONTENT_WIDTH,
                    y + artSize
                )
                val clipPath = Path().apply { addRoundRect(rect, 8f, 8f, Path.Direction.CW) }
                canvas.save()
                canvas.clipPath(clipPath)
                PdfThemeAssets.drawCenterCropBitmap(canvas, portrait, rect, Paint(Paint.FILTER_BITMAP_FLAG))
                canvas.restore()
                val borderP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = secondaryArgb
                    style = Paint.Style.STROKE
                    strokeWidth = 1.2f
                }
                canvas.drawRoundRect(rect, 8f, 8f, borderP)
                portrait.recycle()
            }

            y += maxOf(headerH, titleLayout.height + subLayout.height + 22f) + 6f
            drawAccentRule(y)
            y += 10f

            // Core combat strip card
            val stripH = 42f
            ensureSpace(stripH + 10f)
            val stripRect = RectF(MARGIN_LEFT, y, MARGIN_LEFT + CONTENT_WIDTH, y + stripH)
            canvas.drawRoundRect(stripRect, 6f, 6f, cardFillPaint)
            canvas.drawRoundRect(stripRect, 6f, 6f, strokePaint)

            val thirdW = CONTENT_WIDTH / 3f
            drawCoreStatCell(
                left = MARGIN_LEFT,
                top = y,
                width = thirdW,
                label = "CA",
                value = monster.ac.toString(),
                sub = monster.acNote.ifBlank { "Classe de Armadura" }
            )
            drawCoreStatCell(
                left = MARGIN_LEFT + thirdW,
                top = y,
                width = thirdW,
                label = "INICIATIVA",
                value = Dnd55Rules.formatSigned(monster.initiativeBonus),
                sub = "Passiva ${monster.initiativePassive}"
            )
            drawCoreStatCell(
                left = MARGIN_LEFT + thirdW * 2f,
                top = y,
                width = thirdW,
                label = "PONTOS DE VIDA",
                value = monster.hp.toString(),
                sub = monster.hitDice.ifBlank { "Máximo" }
            )
            canvas.drawLine(MARGIN_LEFT + thirdW, y + 7f, MARGIN_LEFT + thirdW, y + stripH - 7f, thinRulePaint)
            canvas.drawLine(MARGIN_LEFT + thirdW * 2f, y + 7f, MARGIN_LEFT + thirdW * 2f, y + stripH - 7f, thinRulePaint)
            y += stripH + 8f

            drawInlineStat("Deslocamento", monster.speed)
            if (monster.habitat.isNotBlank()) drawInlineStat("Habitat", monster.habitat)
            if (monster.treasure.isNotBlank()) drawInlineStat("Tesouro", monster.treasure)
            y += 4f

            // Signature D&D 5.5 (2024) 6-Ability Table with Mod & Save
            drawAbilityTable(monster)
            y += 10f

            // Secondary traits card
            if (monster.skills.isNotBlank()) drawInlineStat("Perícias", monster.skills)
            if (monster.vulnerabilities.isNotBlank()) drawInlineStat("Vulnerabilidades", monster.vulnerabilities)
            if (monster.resistances.isNotBlank()) drawInlineStat("Resistências", monster.resistances)
            if (monster.damageImmunities.isNotBlank()) drawInlineStat("Imunidades a Dano", monster.damageImmunities)
            if (monster.conditionImmunities.isNotBlank()) drawInlineStat("Imunidades a Condição", monster.conditionImmunities)
            drawInlineStat("Sentidos", monster.senses)
            drawInlineStat("Idiomas", monster.languages)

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
            drawInlineStat("ND", xpText)
            y += 6f

            // Feature Sections
            if (monster.traits.isNotEmpty()) {
                drawFeatureSection("Características", monster.traits)
            }
            if (monster.actions.isNotEmpty()) {
                drawFeatureSection("Ações", monster.actions)
            }
            if (monster.bonusActions.isNotEmpty()) {
                drawFeatureSection("Ações Bônus", monster.bonusActions)
            }
            if (monster.reactions.isNotEmpty()) {
                drawFeatureSection("Reações", monster.reactions)
            }
            if (monster.legendaryUses > 0 || monster.legendaryActions.isNotEmpty()) {
                drawFeatureSection(
                    title = "Ações Lendárias",
                    features = monster.legendaryActions,
                    subtitle = monster.legendaryNote.ifBlank {
                        if (monster.legendaryUses > 0) "Usos por rodada: ${monster.legendaryUses}" else null
                    }
                )
            }
            if (options.includeLore && monster.lore.isNotBlank()) {
                drawSectionHeader("Notas e Ecologia")
                val loreLayout = PdfThemeAssets.makeStaticLayout(monster.lore, bodyPaint, CONTENT_WIDTH.toInt())
                ensureSpace(loreLayout.height.toFloat() + 6f)
                PdfThemeAssets.drawLayout(canvas, loreLayout, MARGIN_LEFT, y)
                y += loreLayout.height + 8f
            }
        }

        private fun drawCoreStatCell(
            left: Float,
            top: Float,
            width: Float,
            label: String,
            value: String,
            sub: String
        ) {
            val cx = left + width / 2f
            val lblW = smallMutedPaint.measureText(label)
            canvas.drawText(label, cx - lblW / 2f, top + 12f, smallMutedPaint)
            val valPaint = TextPaint(monoPaint).apply { textSize = 13.5f; color = accentArgb }
            val vw = valPaint.measureText(value)
            canvas.drawText(value, cx - vw / 2f, top + 27f, valPaint)
            val clampedSub = if (sub.length > 22) sub.take(21) + "…" else sub
            val sw = smallMutedPaint.measureText(clampedSub)
            canvas.drawText(clampedSub, cx - sw / 2f, top + 37f, smallMutedPaint)
        }

        private fun drawAbilityTable(monster: Monster) {
            val scores = monster.abilities
            val saves = monster.saves
            data class RowData(val label: String, val score: Int, val mod: Int, val save: Int?)

            val leftCol = listOf(
                RowData("FOR", scores.str, scores.strMod, saves.str),
                RowData("DES", scores.dex, scores.dexMod, saves.dex),
                RowData("CON", scores.con, scores.conMod, saves.con)
            )
            val rightCol = listOf(
                RowData("INT", scores.int, scores.intMod, saves.int),
                RowData("SAB", scores.wis, scores.wisMod, saves.wis),
                RowData("CAR", scores.cha, scores.chaMod, saves.cha)
            )

            val tableH = 16f + 3 * 16f
            ensureSpace(tableH + 6f)
            val gap = 10f
            val colW = (CONTENT_WIDTH - gap) / 2f

            listOf(leftCol to MARGIN_LEFT, rightCol to (MARGIN_LEFT + colW + gap)).forEach { (rows, startX) ->
                val rect = RectF(startX, y, startX + colW, y + tableH)
                canvas.drawRoundRect(rect, 5f, 5f, cardFillPaint)
                canvas.drawRoundRect(rect, 5f, 5f, strokePaint)

                // Header band
                val hdrRect = RectF(startX + 0.5f, y + 0.5f, startX + colW - 0.5f, y + 16f)
                canvas.drawRoundRect(hdrRect, 4f, 4f, altFillPaint)
                canvas.drawText("ATR", startX + 8f, y + 11.5f, smallMutedPaint)
                canvas.drawText("VAL", startX + colW * 0.34f, y + 11.5f, smallMutedPaint)
                canvas.drawText("MOD", startX + colW * 0.56f, y + 11.5f, smallMutedPaint)
                canvas.drawText("TESTE", startX + colW * 0.76f, y + 11.5f, smallMutedPaint)

                rows.forEachIndexed { i, row ->
                    val ry = y + 16f + i * 16f
                    if (i % 2 == 1) {
                        canvas.drawRect(startX + 1f, ry, startX + colW - 1f, ry + 16f, altFillPaint)
                    }
                    val saveVal = row.save ?: row.mod
                    val isProf = row.save != null && row.save != row.mod
                    canvas.drawText(row.label, startX + 8f, ry + 11.5f, labelPaint)
                    canvas.drawText(row.score.toString(), startX + colW * 0.35f, ry + 11.5f, monoPaint)
                    canvas.drawText(Dnd55Rules.formatSigned(row.mod), startX + colW * 0.56f, ry + 11.5f, monoPaint)
                    val savePaint = if (isProf) TextPaint(monoPaint).apply { color = accentArgb } else monoPaint
                    canvas.drawText(Dnd55Rules.formatSigned(saveVal), startX + colW * 0.78f, ry + 11.5f, savePaint)
                }
            }
            y += tableH
        }

        private fun drawInlineStat(label: String, value: String) {
            val ssb = SpannableStringBuilder().apply {
                append("$label ")
                setSpan(StyleSpan(Typeface.BOLD), 0, label.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                append(value)
            }
            val layout = PdfThemeAssets.makeStaticLayout(ssb, bodyPaint, CONTENT_WIDTH.toInt())
            ensureSpace(layout.height + 3f)
            PdfThemeAssets.drawLayout(canvas, layout, MARGIN_LEFT, y)
            y += layout.height + 3f
        }

        private fun drawSectionHeader(title: String, subtitle: String? = null) {
            ensureSpace(26f)
            y += 6f
            canvas.drawText(title.uppercase(), MARGIN_LEFT, y + 10f, sectionPaint)
            y += 14f
            drawAccentRule(y)
            y += 6f
            if (!subtitle.isNullOrBlank()) {
                val sub = PdfThemeAssets.makeStaticLayout(subtitle, subtitlePaint, CONTENT_WIDTH.toInt())
                ensureSpace(sub.height + 4f)
                PdfThemeAssets.drawLayout(canvas, sub, MARGIN_LEFT, y)
                y += sub.height + 5f
            }
        }

        private fun drawFeatureSection(
            title: String,
            features: List<MonsterFeature>,
            subtitle: String? = null
        ) {
            drawSectionHeader(title, subtitle)
            features.forEach { feature ->
                val head = buildString {
                    append(feature.name.ifBlank { "Habilidade" })
                    if (feature.recharge.isNotBlank()) append(" (${feature.recharge})")
                    append(". ")
                }
                val ssb = SpannableStringBuilder().apply {
                    append(head)
                    setSpan(StyleSpan(Typeface.BOLD_ITALIC), 0, head.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    append(feature.description)
                }
                val layout = PdfThemeAssets.makeStaticLayout(ssb, bodyPaint, CONTENT_WIDTH.toInt())
                ensureSpace(layout.height + 6f)
                PdfThemeAssets.drawLayout(canvas, layout, MARGIN_LEFT, y)
                y += layout.height + 5.5f
            }
            y += 3f
        }

        private fun drawAccentRule(atY: Float) {
            val endX = MARGIN_LEFT + CONTENT_WIDTH
            canvas.drawLine(MARGIN_LEFT, atY, endX, atY, rulePaint)
            val diamondPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = secondaryArgb }
            val dx = MARGIN_LEFT + 14f
            val path = Path().apply {
                moveTo(dx, atY - 3f)
                lineTo(dx + 3f, atY)
                lineTo(dx, atY + 3f)
                lineTo(dx - 3f, atY)
                close()
            }
            canvas.drawPath(path, diamondPaint)
        }
    }
}
