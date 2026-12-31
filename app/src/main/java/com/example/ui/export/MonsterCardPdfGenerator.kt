package com.example.ui.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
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
import com.example.ui.theme.BestiaryThemePalette
import com.example.ui.theme.PaletteColors
import java.io.OutputStream

enum class CardFormat(
    val label: String,
    val detail: String,
    val cardWidthMm: Float,
    val cardHeightMm: Float,
    val cols: Int,
    val rows: Int
) {
    MTG("Padrão MTG (63×88 mm)", "Grade 3×3 por folha A4 (9 cartas)", 63f, 88f, 3, 3),
    TARO("Tarô (70×120 mm)", "Grade 2×2 por folha A4 (4 cartas)", 70f, 120f, 2, 2)
}

/**
 * Generates printable A4 sheets of front-and-back Encounter Cards (MTG or Tarot sizes)
 * with dashed cut guides, safe margins, portrait fronts, and compact stat block backs.
 */
object MonsterCardPdfGenerator {
    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MM_TO_PT = 72f / 25.4f

    fun generate(
        context: Context,
        monsters: List<Monster>,
        format: CardFormat,
        palette: BestiaryThemePalette,
        includeArt: Boolean,
        output: OutputStream
    ) {
        require(monsters.isNotEmpty()) { "Nenhum monstro selecionado para gerar cartões." }

        val colors = palette.colors(isDark = false)
        val fonts = PdfThemeAssets.loadFonts(context, palette.fontTrio)
        val cardW = format.cardWidthMm * MM_TO_PT
        val cardH = format.cardHeightMm * MM_TO_PT
        val perPage = format.cols * format.rows
        val gapPt = 4f * MM_TO_PT
        val totalGridW = format.cols * cardW + (format.cols - 1) * gapPt
        val totalGridH = format.rows * cardH + (format.rows - 1) * gapPt
        val startX = (PAGE_W - totalGridW) / 2f
        val startY = (PAGE_H - totalGridH) / 2f

        val pdf = PdfDocument()
        try {
            var pageNo = 1
            val chunks = monsters.chunked(perPage)
            chunks.forEach { batch ->
                // 1) Front page (visual portrait + name + CR/type/source)
                val frontInfo = PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNo++).create()
                val frontPage = pdf.startPage(frontInfo)
                batch.forEachIndexed { idx, monster ->
                    val col = idx % format.cols
                    val row = idx / format.cols
                    val rect = RectF(
                        startX + col * (cardW + gapPt),
                        startY + row * (cardH + gapPt),
                        startX + col * (cardW + gapPt) + cardW,
                        startY + row * (cardH + gapPt) + cardH
                    )
                    drawCutGuide(frontPage.canvas, rect)
                    val portrait = if (includeArt) {
                        PdfThemeAssets.decodeMonsterPortrait(context, monster, maxDim = 480)
                    } else null
                    drawCardFront(frontPage.canvas, rect, monster, colors, fonts, portrait)
                    portrait?.recycle()
                }
                pdf.finishPage(frontPage)

                // 2) Back page mirrored horizontally so double-sided printing lines up cleanly
                val backInfo = PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNo++).create()
                val backPage = pdf.startPage(backInfo)
                batch.forEachIndexed { idx, monster ->
                    val col = (format.cols - 1) - (idx % format.cols)
                    val row = idx / format.cols
                    val rect = RectF(
                        startX + col * (cardW + gapPt),
                        startY + row * (cardH + gapPt),
                        startX + col * (cardW + gapPt) + cardW,
                        startY + row * (cardH + gapPt) + cardH
                    )
                    drawCutGuide(backPage.canvas, rect)
                    drawCardBack(backPage.canvas, rect, monster, colors, fonts)
                }
                pdf.finishPage(backPage)
            }
            pdf.writeTo(output)
        } finally {
            pdf.close()
        }
    }

    private fun drawCutGuide(canvas: Canvas, rect: RectF) {
        val cutPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF888888.toInt()
            style = Paint.Style.STROKE
            strokeWidth = 0.6f
            pathEffect = DashPathEffect(floatArrayOf(4f, 3f), 0f)
        }
        val expand = 2f
        canvas.drawRect(rect.left - expand, rect.top - expand, rect.right + expand, rect.bottom + expand, cutPaint)
    }

    private fun drawCardFront(
        canvas: Canvas,
        rect: RectF,
        monster: Monster,
        colors: PaletteColors,
        fonts: PdfThemeFonts,
        portrait: Bitmap?
    ) {
        val accentArgb = colors.accent.toArgb()
        val secondaryArgb = colors.secondary.toArgb()
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colors.bg.toArgb() }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentArgb
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
        }
        val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondaryArgb
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.text.toArgb()
            textSize = if (rect.width() > 190f) 11f else 9.5f
            typeface = fonts.display
        }
        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.textMuted.toArgb()
            textSize = 7.2f
            typeface = fonts.bodyItalic
        }
        val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.onAccent.toArgb()
            textSize = 8f
            typeface = fonts.mono
        }

        canvas.drawRoundRect(rect, 8f, 8f, bgPaint)
        canvas.drawRoundRect(rect, 8f, 8f, borderPaint)

        val pad = 7f
        val artH = rect.height() * 0.60f
        val artRect = RectF(rect.left + pad, rect.top + pad, rect.right - pad, rect.top + pad + artH)
        val clip = Path().apply { addRoundRect(artRect, 5f, 5f, Path.Direction.CW) }
        val artTint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colors.surfaceHigh.toArgb() }
        canvas.drawRoundRect(artRect, 5f, 5f, artTint)

        if (portrait != null) {
            canvas.save()
            canvas.clipPath(clip)
            PdfThemeAssets.drawCenterCropBitmap(canvas, portrait, artRect, Paint(Paint.FILTER_BITMAP_FLAG))
            canvas.restore()
        } else {
            // Clean ornamental crest glyph when creature has no portrait
            val crestPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentArgb
                textSize = 18f
                typeface = fonts.display
            }
            val initial = monster.type.take(2).uppercase()
            val iw = crestPaint.measureText(initial)
            canvas.drawCircle(artRect.centerX(), artRect.centerY(), 24f, innerBorder)
            canvas.drawText(initial, artRect.centerX() - iw / 2f, artRect.centerY() + 6f, crestPaint)
        }
        canvas.drawRoundRect(artRect, 5f, 5f, innerBorder)

        // CR pill top-right inside card
        val crText = "ND ${monster.cr}"
        val crW = badgePaint.measureText(crText) + 10f
        val crRect = RectF(artRect.right - crW - 4f, artRect.top + 4f, artRect.right - 4f, artRect.top + 18f)
        val crBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentArgb }
        canvas.drawRoundRect(crRect, 7f, 7f, crBg)
        canvas.drawText(crText, crRect.left + 5f, crRect.bottom - 4f, badgePaint)

        // Footer text: name + type (safe player-facing front with NO hidden stats)
        val ty = artRect.bottom + 9f
        val titleLayout = PdfThemeAssets.makeStaticLayout(monster.name, titlePaint, (rect.width() - pad * 2).toInt())
        PdfThemeAssets.drawLayout(canvas, titleLayout, rect.left + pad, ty)

        val metaLayout = PdfThemeAssets.makeStaticLayout(
            "${monster.size} ${monster.type}",
            metaPaint,
            (rect.width() - pad * 2).toInt()
        )
        PdfThemeAssets.drawLayout(canvas, metaLayout, rect.left + pad, ty + titleLayout.height + 2f)

        val srcText = monster.source.ifBlank { "Homebrew" }
        val srcPaint = TextPaint(metaPaint).apply { textSize = 6.2f; typeface = fonts.body }
        canvas.drawText(srcText, rect.left + pad, rect.bottom - pad - 1f, srcPaint)
    }

    private fun drawCardBack(
        canvas: Canvas,
        rect: RectF,
        monster: Monster,
        colors: PaletteColors,
        fonts: PdfThemeFonts
    ) {
        val accentArgb = colors.accent.toArgb()
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colors.surfaceCard.toArgb() }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentArgb
            style = Paint.Style.STROKE
            strokeWidth = 1.4f
        }
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.border.toArgb()
            strokeWidth = 0.6f
        }
        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentArgb
            textSize = 9.2f
            typeface = fonts.display
        }
        val statPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.text.toArgb()
            textSize = 6.8f
            typeface = fonts.mono
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.text.toArgb()
            textSize = 6.2f
            typeface = fonts.body
        }

        canvas.drawRoundRect(rect, 8f, 8f, bgPaint)
        canvas.drawRoundRect(rect, 8f, 8f, borderPaint)

        val pad = 7f
        val innerW = (rect.width() - pad * 2).toInt()
        var y = rect.top + pad + 1f

        val nameLayout = PdfThemeAssets.makeStaticLayout(monster.name, namePaint, innerW)
        PdfThemeAssets.drawLayout(canvas, nameLayout, rect.left + pad, y)
        y += nameLayout.height + 2f
        canvas.drawLine(rect.left + pad, y, rect.right - pad, y, borderPaint)
        y += 8f

        // Compact combat strip
        canvas.drawText(
            "CA ${monster.ac}  •  PV ${monster.hp}  •  Ini ${Dnd55Rules.formatSigned(monster.initiativeBonus)}",
            rect.left + pad,
            y,
            statPaint
        )
        y += 8f
        canvas.drawText(
            "FOR ${Dnd55Rules.formatSigned(monster.abilities.strMod)}  DES ${Dnd55Rules.formatSigned(monster.abilities.dexMod)}  CON ${Dnd55Rules.formatSigned(monster.abilities.conMod)}",
            rect.left + pad,
            y,
            statPaint
        )
        y += 7f
        canvas.drawText(
            "INT ${Dnd55Rules.formatSigned(monster.abilities.intMod)}  SAB ${Dnd55Rules.formatSigned(monster.abilities.wisMod)}  CAR ${Dnd55Rules.formatSigned(monster.abilities.chaMod)}",
            rect.left + pad,
            y,
            statPaint
        )
        y += 5f
        canvas.drawLine(rect.left + pad, y, rect.right - pad, y, linePaint)
        y += 4f

        val maxBottom = rect.bottom - pad - 8f
        val features = (monster.traits + monster.actions).take(5)
        for (f in features) {
            if (y >= maxBottom - 8f) break
            val head = "${f.name.ifBlank { "Ação" }}: "
            val desc = f.description.take(150).let { if (f.description.length > 150) "$it…" else it }
            val ssb = SpannableStringBuilder().apply {
                append(head)
                setSpan(StyleSpan(Typeface.BOLD), 0, head.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                append(desc)
            }
            val layout = PdfThemeAssets.makeStaticLayout(ssb, bodyPaint, innerW)
            if (y + layout.height <= maxBottom) {
                PdfThemeAssets.drawLayout(canvas, layout, rect.left + pad, y)
                y += layout.height + 3f
            } else {
                break
            }
        }

        val footPaint = TextPaint(bodyPaint).apply { color = colors.textMuted.toArgb(); textSize = 5.6f }
        canvas.drawText("ND ${monster.cr}  •  Desl. ${monster.speed}", rect.left + pad, rect.bottom - pad, footPaint)
    }
}
