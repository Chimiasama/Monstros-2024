package com.example.ui.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import com.example.data.model.Dnd55Rules
import com.example.data.model.EncounterEvaluation
import com.example.data.model.Monster
import com.example.data.model.MonsterFeature
import com.example.data.model.PartyConfig
import java.io.OutputStream

/**
 * Encounter metadata passed to PDF generators when exporting from the Encounters tab.
 * When null (e.g., single monster sheet or Favorites), PDFs omit the encounter cover/quantities.
 */
data class EncounterPdfContext(
    val title: String,
    val notes: String = "",
    val party: PartyConfig,
    val evaluation: EncounterEvaluation,
    val inLair: Boolean = false,
    val quantitiesByMonsterId: Map<String, Int> = emptyMap()
) {
    fun quantityFor(monsterId: String): Int = (quantitiesByMonsterId[monsterId] ?: 1).coerceAtLeast(1)

    fun partySummary(): String = if (party.mixedMode) {
        val sorted = party.memberLevels.sorted().joinToString(", ")
        "${party.size} ${if (party.size == 1) "herói" else "heróis"} • Níveis mistos ($sorted)"
    } else {
        "${party.size} ${if (party.size == 1) "herói" else "heróis"} • Nível ${party.uniformLevel}"
    }
}

/**
 * Generates clean, ink-saving A4 (595 x 842 pt) combat reference PDFs with zero artwork,
 * zero lore/ecology, crisp white background, optional pencil HP tracking boxes,
 * and automatic multi-monster packing per page.
 */
object CompactEncounterPdfGenerator {
    const val PAGE_WIDTH = 595
    const val PAGE_HEIGHT = 842

    private const val MARGIN_X = 28f
    private const val MARGIN_TOP = 28f
    private const val MARGIN_BOTTOM = 34f
    private const val CONTENT_WIDTH = PAGE_WIDTH - MARGIN_X * 2f
    private const val CARD_PAD_X = 9f
    private const val CARD_PAD_Y = 7f
    private const val INNER_W = CONTENT_WIDTH - CARD_PAD_X * 2f

    // Print-friendly high-contrast grayscale + restrained dark crimson accent
    private const val COLOR_BG = 0xFFFFFFFF.toInt()
    private const val COLOR_INK = 0xFF16181D.toInt()
    private const val COLOR_MUTED = 0xFF525866.toInt()
    private const val COLOR_ACCENT = 0xFF7A1C1C.toInt()
    private const val COLOR_BORDER = 0xFFB8BEC9.toInt()
    private const val COLOR_BAND = 0xFFF3F4F6.toInt()
    private const val COLOR_RULE = 0xFFD5D9E0.toInt()

    fun generate(
        context: Context,
        monsters: List<Monster>,
        encounterContext: EncounterPdfContext?,
        includeHpBoxes: Boolean,
        output: OutputStream
    ) {
        require(monsters.isNotEmpty()) { "Nenhum monstro selecionado para exportar." }

        val baseBody = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val baseBold = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        val baseItalic = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
        val baseMono = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)

        val paints = CompactPaints(baseBody, baseBold, baseItalic, baseMono)
        val pdf = PdfDocument()
        try {
            val writer = CompactWriter(pdf, paints, encounterContext?.title ?: "Ficha de Combate")
            if (encounterContext != null) {
                writer.drawEncounterBanner(encounterContext, monsters)
            }
            monsters.forEach { monster ->
                val qty = encounterContext?.quantityFor(monster.id) ?: 1
                writer.drawMonsterCard(monster, qty, encounterContext?.inLair == true, includeHpBoxes)
            }
            writer.finish()
            pdf.writeTo(output)
        } finally {
            pdf.close()
        }
    }

    private class CompactPaints(
        val bodyFace: Typeface,
        val boldFace: Typeface,
        val italicFace: Typeface,
        val monoFace: Typeface
    ) {
        val docTitle = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_ACCENT
            textSize = 14.5f
            typeface = boldFace
        }
        val monsterName = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 11f
            typeface = boldFace
        }
        val badgeText = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BG
            textSize = 8f
            typeface = boldFace
        }
        val statLine = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 8f
            typeface = bodyFace
        }
        val mono = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 7.6f
            typeface = monoFace
        }
        val smallMuted = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED
            textSize = 7f
            typeface = bodyFace
        }
        val sectionLabel = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_ACCENT
            textSize = 7.2f
            typeface = boldFace
        }
        val body = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_INK
            textSize = 7.4f
            typeface = bodyFace
        }
        val footer = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED
            textSize = 6.8f
            typeface = bodyFace
        }
        val bgFill = Paint().apply { color = COLOR_BG; style = Paint.Style.FILL }
        val bandFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_BAND; style = Paint.Style.FILL }
        val accentFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_ACCENT; style = Paint.Style.FILL }
        val borderStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        val accentRule = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_ACCENT
            strokeWidth = 1.2f
        }
        val thinRule = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_RULE
            strokeWidth = 0.6f
        }
        val boxStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_MUTED
            style = Paint.Style.STROKE
            strokeWidth = 0.7f
        }
    }

    private class CompactWriter(
        private val pdf: PdfDocument,
        private val p: CompactPaints,
        private val docLabel: String
    ) {
        private var pageNumber = 1
        private lateinit var page: PdfDocument.Page
        private lateinit var canvas: Canvas
        private var y = MARGIN_TOP
        private val bottomLimit = PAGE_HEIGHT - MARGIN_BOTTOM

        init {
            startPage()
        }

        private fun startPage() {
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            page = pdf.startPage(info)
            canvas = page.canvas
            canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), p.bgFill)
            y = MARGIN_TOP
        }

        private fun finishPage() {
            canvas.drawLine(MARGIN_X, PAGE_HEIGHT - 22f, PAGE_WIDTH - MARGIN_X, PAGE_HEIGHT - 22f, p.thinRule)
            val footerText = "$docLabel  •  Simplificado (Combate)  •  Bestiário 5.5  •  Pág. $pageNumber"
            canvas.drawText(footerText, MARGIN_X, PAGE_HEIGHT - 12f, p.footer)
            pdf.finishPage(page)
            pageNumber++
        }

        private fun newPage() {
            finishPage()
            startPage()
        }

        fun finish() {
            finishPage()
        }

        private fun ensureSpace(height: Float) {
            if (y + height > bottomLimit && y > MARGIN_TOP + 1f) {
                newPage()
            }
        }

        fun drawEncounterBanner(ctx: EncounterPdfContext, monsters: List<Monster>) {
            val ev = ctx.evaluation
            val headerLine = buildString {
                append(ctx.partySummary())
                append("  •  SRD 5.2: ")
                append(ev.difficulty.label.uppercase())
                append(" (")
                append(Dnd55Rules.formatXp(ev.totalXp))
                append(" XP)")
                if (ctx.inLair) append("  •  NO COVIL")
            }
            val budgetLine = "Orçamento: Baixa ${Dnd55Rules.formatXp(ev.budget.low)}  |  Moderada ${Dnd55Rules.formatXp(ev.budget.moderate)}  |  Alta ${Dnd55Rules.formatXp(ev.budget.high)} XP  •  ${ev.totalMonsters} ${if (ev.totalMonsters == 1) "criatura" else "criaturas"}"
            val roster = monsters.joinToString("  •  ") { m ->
                val q = ctx.quantityFor(m.id)
                if (q > 1) "${q}× ${m.name} (ND ${m.cr})" else "${m.name} (ND ${m.cr})"
            }

            val titleLayout = layout(ctx.title.ifBlank { "Encontro" }, p.docTitle, INNER_W.toInt())
            val metaLayout = layout(headerLine, p.statLine, INNER_W.toInt())
            val budgetLayout = layout(budgetLine, p.smallMuted, INNER_W.toInt())
            val rosterLayout = layout("Lista: $roster", p.smallMuted, INNER_W.toInt())
            val notesLayout = if (ctx.notes.isNotBlank()) layout("Notas: ${ctx.notes}", p.smallMuted, INNER_W.toInt()) else null
            val warningsLayout = if (ev.warnings.isNotEmpty()) {
                val joined = ev.warnings.joinToString(" | ") { "⚠ ${it.message}" }
                layout(joined, p.smallMuted, INNER_W.toInt())
            } else null

            var bannerH = CARD_PAD_Y * 2f + titleLayout.height + 3f + metaLayout.height + 2f + budgetLayout.height + 3f + rosterLayout.height
            if (notesLayout != null) bannerH += 3f + notesLayout.height
            if (warningsLayout != null) bannerH += 3f + warningsLayout.height

            val rect = RectF(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + bannerH)
            canvas.drawRoundRect(rect, 4f, 4f, p.bandFill)
            canvas.drawRoundRect(rect, 4f, 4f, p.borderStroke)

            var cy = y + CARD_PAD_Y
            draw(canvas, titleLayout, MARGIN_X + CARD_PAD_X, cy); cy += titleLayout.height + 3f
            draw(canvas, metaLayout, MARGIN_X + CARD_PAD_X, cy); cy += metaLayout.height + 2f
            draw(canvas, budgetLayout, MARGIN_X + CARD_PAD_X, cy); cy += budgetLayout.height + 3f
            draw(canvas, rosterLayout, MARGIN_X + CARD_PAD_X, cy); cy += rosterLayout.height
            if (notesLayout != null) {
                cy += 3f
                draw(canvas, notesLayout, MARGIN_X + CARD_PAD_X, cy)
                cy += notesLayout.height
            }
            if (warningsLayout != null) {
                cy += 3f
                draw(canvas, warningsLayout, MARGIN_X + CARD_PAD_X, cy)
            }

            y += bannerH + 9f
        }

        fun drawMonsterCard(
            monster: Monster,
            quantity: Int,
            inLair: Boolean,
            includeHpBoxes: Boolean
        ) {
            val blocks = buildCardBlocks(monster, quantity, inLair, includeHpBoxes)
            val totalHeight = blocks.headerH + blocks.contentH + CARD_PAD_Y * 2f
            val fullPageH = bottomLimit - MARGIN_TOP

            // Keep whole card together whenever it fits on a single page
            if (totalHeight <= fullPageH) {
                ensureSpace(totalHeight + 7f)
                val rect = RectF(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + totalHeight)
                canvas.drawRoundRect(rect, 4f, 4f, p.bgFill)
                drawCardHeader(monster, quantity, inLair, MARGIN_X, y, blocks.headerH)
                var cy = y + blocks.headerH + CARD_PAD_Y
                cy = drawBlocks(blocks.items, cy)
                canvas.drawRoundRect(rect, 4f, 4f, p.borderStroke)
                y += totalHeight + 8f
                return
            }

            // Very tall stat blocks (e.g., high-CR dragons/bosses): flow across pages cleanly
            if (y + blocks.headerH + 46f > bottomLimit) {
                newPage()
            }
            var cardTop = y
            drawCardHeader(monster, quantity, inLair, MARGIN_X, cardTop, blocks.headerH)
            y = cardTop + blocks.headerH + CARD_PAD_Y

            for (item in blocks.items) {
                val itemH = item.height()
                if (y + itemH + CARD_PAD_Y > bottomLimit && y > cardTop + blocks.headerH + CARD_PAD_Y + 1f) {
                    val segRect = RectF(MARGIN_X, cardTop, MARGIN_X + CONTENT_WIDTH, y + CARD_PAD_Y)
                    canvas.drawRoundRect(segRect, 4f, 4f, p.borderStroke)
                    newPage()
                    cardTop = y
                    val contH = 16f
                    canvas.drawRect(MARGIN_X, cardTop, MARGIN_X + CONTENT_WIDTH, cardTop + contH, p.bandFill)
                    canvas.drawText("${monster.name} (cont.)", MARGIN_X + CARD_PAD_X, cardTop + 11f, p.sectionLabel)
                    canvas.drawLine(MARGIN_X, cardTop + contH, MARGIN_X + CONTENT_WIDTH, cardTop + contH, p.accentRule)
                    y = cardTop + contH + CARD_PAD_Y
                }
                y = item.draw(canvas, MARGIN_X + CARD_PAD_X, y)
            }
            val finalRect = RectF(MARGIN_X, cardTop, MARGIN_X + CONTENT_WIDTH, y + CARD_PAD_Y)
            canvas.drawRoundRect(finalRect, 4f, 4f, p.borderStroke)
            y += CARD_PAD_Y + 8f
        }

        private fun drawCardHeader(
            monster: Monster,
            quantity: Int,
            inLair: Boolean,
            left: Float,
            top: Float,
            headerH: Float
        ) {
            val bandRect = RectF(left + 0.5f, top + 0.5f, left + CONTENT_WIDTH - 0.5f, top + headerH)
            canvas.drawRoundRect(bandRect, 3f, 3f, p.bandFill)
            canvas.drawLine(left, top + headerH, left + CONTENT_WIDTH, top + headerH, p.accentRule)

            var cursorX = left + CARD_PAD_X
            if (quantity > 1) {
                val qText = "${quantity}×"
                val qw = p.badgeText.measureText(qText) + 8f
                val pill = RectF(cursorX, top + 5f, cursorX + qw, top + 17f)
                canvas.drawRoundRect(pill, 3f, 3f, p.accentFill)
                canvas.drawText(qText, cursorX + 4f, top + 14f, p.badgeText)
                cursorX += qw + 5f
            }

            val xp = if (inLair && monster.lairXp != null && monster.lairXp > 0) {
                "${Dnd55Rules.formatXp(monster.lairXp)} XP (covil)"
            } else {
                val eff = if (monster.xp > 0) monster.xp else Dnd55Rules.xpForCr(monster.cr)
                "${Dnd55Rules.formatXp(eff)} XP"
            }
            val rightMeta = "ND ${monster.cr}  •  $xp"
            val rightW = p.smallMuted.measureText(rightMeta)
            canvas.drawText(rightMeta, left + CONTENT_WIDTH - CARD_PAD_X - rightW, top + 14.5f, p.smallMuted)

            val maxNameW = (left + CONTENT_WIDTH - CARD_PAD_X - rightW - cursorX - 8f).coerceAtLeast(100f)
            val displayName = ellipsize(monster.name, p.monsterName, maxNameW)
            canvas.drawText(displayName, cursorX, top + 15f, p.monsterName)

            val subLine = "${monster.size} ${monster.type}${if (monster.alignment.isNotBlank()) ", ${monster.alignment}" else ""}"
            canvas.drawText(ellipsize(subLine, p.smallMuted, INNER_W), left + CARD_PAD_X, top + 24.5f, p.smallMuted)
        }

        private fun buildCardBlocks(
            monster: Monster,
            quantity: Int,
            inLair: Boolean,
            includeHpBoxes: Boolean
        ): CardBlocks {
            val items = mutableListOf<DrawItem>()

            // 1. Core combat line (CA | Iniciativa | PV | Deslocamento)
            val coreText = SpannableStringBuilder().apply {
                appendBold("CA ", this)
                append("${monster.ac}")
                if (monster.acNote.isNotBlank()) append(" (${monster.acNote})")
                append("   |   ")
                appendBold("Inic. ", this)
                append("${Dnd55Rules.formatSigned(monster.initiativeBonus)} (${monster.initiativePassive})")
                append("   |   ")
                appendBold("PV ", this)
                append("${monster.hp}")
                if (monster.hitDice.isNotBlank()) append(" (${monster.hitDice})")
                append("   |   ")
                appendBold("Desl. ", this)
                append(monster.speed.ifBlank { "—" })
            }
            items += LayoutItem(layout(coreText, p.statLine, INNER_W.toInt()), gapAfter = 3f)

            // 2. Pencil-friendly HP tracking boxes (optional)
            if (includeHpBoxes) {
                items += HpTrackerItem(quantity.coerceAtMost(18), monster.hp, p)
            }

            // 3. Single-row 6 abilities + saves
            val s = monster.abilities
            val sv = monster.saves
            val statParts = listOf(
                Triple("FOR", s.str, s.strMod to sv.str),
                Triple("DES", s.dex, s.dexMod to sv.dex),
                Triple("CON", s.con, s.conMod to sv.con),
                Triple("INT", s.int, s.intMod to sv.int),
                Triple("SAB", s.wis, s.wisMod to sv.wis),
                Triple("CAR", s.cha, s.chaMod to sv.cha)
            )
            items += AbilityStripItem(statParts, p)

            // 4. Compact combat metadata (only non-empty)
            val metaLines = buildList {
                if (monster.skills.isNotBlank()) add("Perícias" to monster.skills)
                if (monster.vulnerabilities.isNotBlank()) add("Vuln." to monster.vulnerabilities)
                if (monster.resistances.isNotBlank()) add("Resist." to monster.resistances)
                if (monster.damageImmunities.isNotBlank()) add("Imun. Dano" to monster.damageImmunities)
                if (monster.conditionImmunities.isNotBlank()) add("Imun. Cond." to monster.conditionImmunities)
                if (monster.senses.isNotBlank()) add("Sentidos" to monster.senses)
                if (monster.languages.isNotBlank()) add("Idiomas" to monster.languages)
            }
            if (metaLines.isNotEmpty()) {
                val ssb = SpannableStringBuilder()
                metaLines.forEachIndexed { idx, (label, value) ->
                    if (idx > 0) ssb.append("  •  ")
                    appendBold("$label: ", ssb)
                    ssb.append(value)
                }
                items += LayoutItem(layout(ssb, p.body, INNER_W.toInt()), gapAfter = 3f)
            }

            // 5. Combat features (NO lore/ecology!)
            fun addSection(title: String, features: List<MonsterFeature>, note: String? = null) {
                if (features.isEmpty() && note.isNullOrBlank()) return
                items += SectionHeaderItem(title, p)
                if (!note.isNullOrBlank()) {
                    items += LayoutItem(layout(note, p.smallMuted, INNER_W.toInt()), gapAfter = 2f)
                }
                features.forEach { feat ->
                    val ssb = SpannableStringBuilder()
                    val head = buildString {
                        append(feat.name.ifBlank { "Habilidade" })
                        if (feat.recharge.isNotBlank()) append(" (${feat.recharge})")
                        append(". ")
                    }
                    val start = ssb.length
                    ssb.append(head)
                    ssb.setSpan(StyleSpan(Typeface.BOLD_ITALIC), start, ssb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    ssb.append(feat.description)
                    items += LayoutItem(layout(ssb, p.body, INNER_W.toInt()), gapAfter = 2.5f)
                }
            }

            addSection("Características", monster.traits)
            addSection("Ações", monster.actions)
            addSection("Ações Bônus", monster.bonusActions)
            addSection("Reações", monster.reactions)
            if (monster.legendaryUses > 0 || monster.legendaryActions.isNotEmpty()) {
                val legNote = monster.legendaryNote.ifBlank {
                    if (monster.legendaryUses > 0) "Usos por rodada: ${monster.legendaryUses}" else null
                }
                addSection("Ações Lendárias", monster.legendaryActions, legNote)
            }

            val contentH = items.sumOf { it.height().toDouble() }.toFloat()
            return CardBlocks(headerH = 29f, items = items, contentH = contentH)
        }

        private fun drawBlocks(items: List<DrawItem>, startY: Float): Float {
            var cy = startY
            for (item in items) {
                cy = item.draw(canvas, MARGIN_X + CARD_PAD_X, cy)
            }
            return cy
        }

        private fun appendBold(text: String, ssb: SpannableStringBuilder) {
            val start = ssb.length
            ssb.append(text)
            ssb.setSpan(StyleSpan(Typeface.BOLD), start, ssb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            ssb.setSpan(ForegroundColorSpan(COLOR_ACCENT), start, ssb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        private fun layout(text: CharSequence, paint: TextPaint, width: Int): StaticLayout =
            PdfThemeAssets.makeStaticLayout(text, paint, width.coerceAtLeast(40))

        private fun draw(canvas: Canvas, layout: StaticLayout, x: Float, y: Float) =
            PdfThemeAssets.drawLayout(canvas, layout, x, y)

        private fun ellipsize(text: String, paint: TextPaint, maxW: Float): String {
            if (paint.measureText(text) <= maxW) return text
            var end = text.length
            while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxW) end--
            return text.substring(0, end).trimEnd() + "…"
        }
    }

    private data class CardBlocks(
        val headerH: Float,
        val items: List<DrawItem>,
        val contentH: Float
    )

    private sealed interface DrawItem {
        fun height(): Float
        fun draw(canvas: Canvas, x: Float, y: Float): Float
    }

    private class LayoutItem(private val layout: StaticLayout, private val gapAfter: Float) : DrawItem {
        override fun height(): Float = layout.height + gapAfter
        override fun draw(canvas: Canvas, x: Float, y: Float): Float {
            PdfThemeAssets.drawLayout(canvas, layout, x, y)
            return y + layout.height + gapAfter
        }
    }

    private class SectionHeaderItem(private val title: String, private val p: CompactPaints) : DrawItem {
        override fun height(): Float = 13f
        override fun draw(canvas: Canvas, x: Float, y: Float): Float {
            canvas.drawText(title.uppercase(), x, y + 8f, p.sectionLabel)
            canvas.drawLine(x, y + 10f, x + INNER_W, y + 10f, p.thinRule)
            return y + 13f
        }
    }

    private class AbilityStripItem(
        private val stats: List<Triple<String, Int, Pair<Int, Int?>>>,
        private val p: CompactPaints
    ) : DrawItem {
        override fun height(): Float = 19f
        override fun draw(canvas: Canvas, x: Float, y: Float): Float {
            val rect = RectF(x, y, x + INNER_W, y + 15f)
            canvas.drawRoundRect(rect, 2f, 2f, p.bandFill)
            canvas.drawRoundRect(rect, 2f, 2f, p.thinRule)
            val cellW = INNER_W / 6f
            stats.forEachIndexed { idx, (label, score, modSave) ->
                val cx = x + idx * cellW
                if (idx > 0) {
                    canvas.drawLine(cx, y + 2f, cx, y + 13f, p.thinRule)
                }
                val (mod, save) = modSave
                val saveStr = if (save != null && save != mod) " / TR ${Dnd55Rules.formatSigned(save)}" else ""
                val text = "$label $score (${Dnd55Rules.formatSigned(mod)})$saveStr"
                val tw = p.mono.measureText(text)
                val tx = cx + ((cellW - tw) / 2f).coerceAtLeast(2f)
                val paint = if (save != null && save != mod) {
                    TextPaint(p.mono).apply { textSize = 6.7f; color = COLOR_ACCENT }
                } else {
                    TextPaint(p.mono).apply { textSize = 6.7f; color = COLOR_INK }
                }
                val adjustedTx = cx + ((cellW - paint.measureText(text)) / 2f).coerceAtLeast(2f)
                canvas.drawText(text, adjustedTx, y + 10.2f, paint)
            }
            return y + 19f
        }
    }

    private class HpTrackerItem(
        private val count: Int,
        private val maxHp: Int,
        private val p: CompactPaints
    ) : DrawItem {
        private val boxW = 68f
        private val boxH = 13f
        private val gap = 5f
        private val perRow = ((INNER_W + gap) / (boxW + gap)).toInt().coerceAtLeast(1)
        private val rows = ((count + perRow - 1) / perRow).coerceAtLeast(1)

        override fun height(): Float = rows * (boxH + 3f) + 3f

        override fun draw(canvas: Canvas, x: Float, y: Float): Float {
            for (i in 0 until count) {
                val row = i / perRow
                val col = i % perRow
                val bx = x + col * (boxW + gap)
                val by = y + row * (boxH + 3f)
                val rect = RectF(bx, by, bx + boxW, by + boxH)
                canvas.drawRect(rect, p.boxStroke)
                val label = if (count > 1) "#${i + 1}" else "PV"
                canvas.drawText(label, bx + 3f, by + 9.2f, p.smallMuted)
                val cap = "/$maxHp"
                val cw = p.smallMuted.measureText(cap)
                canvas.drawText(cap, bx + boxW - cw - 3f, by + 9.2f, p.smallMuted)
            }
            return y + height()
        }
    }
}
