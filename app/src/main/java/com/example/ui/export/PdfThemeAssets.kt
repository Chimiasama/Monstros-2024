package com.example.ui.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.model.Monster
import com.example.ui.components.CreatureArtRegistry
import com.example.ui.theme.BestiaryThemePalette
import com.example.ui.theme.BestiaryThemeSkinRegistry
import com.example.ui.theme.FrameStyle
import com.example.ui.theme.PaletteColors
import com.example.ui.theme.ThemeFontTrio
import java.io.File

internal data class PdfThemeFonts(
    val display: Typeface,
    val body: Typeface,
    val bodyBold: Typeface,
    val bodyItalic: Typeface,
    val mono: Typeface
)

internal object PdfThemeAssets {

    fun loadFonts(context: Context, trio: ThemeFontTrio): PdfThemeFonts {
        val displayRes = when (trio) {
            ThemeFontTrio.LIMPO -> R.font.inter
            ThemeFontTrio.NATURALISTA, ThemeFontTrio.FEERICO, ThemeFontTrio.GLACIAL, ThemeFontTrio.MARES, ThemeFontTrio.GOTICO, ThemeFontTrio.CELESTIAL -> R.font.cormorant_garamond
            ThemeFontTrio.UNDERDARK, ThemeFontTrio.SOMBRAS -> R.font.philosopher
            ThemeFontTrio.SELVA, ThemeFontTrio.PANTANO, ThemeFontTrio.ASTRAL -> R.font.marcellus
            else -> R.font.cinzel
        }
        val bodyRes = when (trio) {
            ThemeFontTrio.LIMPO, ThemeFontTrio.UNDERDARK, ThemeFontTrio.SOMBRAS, ThemeFontTrio.ASTRAL -> R.font.inter
            ThemeFontTrio.DRACO, ThemeFontTrio.DESERTO, ThemeFontTrio.VULCANICO, ThemeFontTrio.INFERNAL -> R.font.source_sans_3
            ThemeFontTrio.FEERICO, ThemeFontTrio.SELVA, ThemeFontTrio.GLACIAL, ThemeFontTrio.MARES, ThemeFontTrio.ARCANO -> R.font.plus_jakarta_sans
            else -> R.font.lora
        }
        val monoRes = when (trio) {
            ThemeFontTrio.DRACO, ThemeFontTrio.DESERTO, ThemeFontTrio.VULCANICO, ThemeFontTrio.INFERNAL -> R.font.barlow_condensed
            else -> R.font.jetbrains_mono
        }

        val displayBase = safeFont(context, displayRes, Typeface.SERIF)
        val bodyBase = safeFont(context, bodyRes, Typeface.SERIF)
        val monoBase = safeFont(context, monoRes, Typeface.MONOSPACE)

        return PdfThemeFonts(
            display = Typeface.create(displayBase, Typeface.BOLD),
            body = Typeface.create(bodyBase, Typeface.NORMAL),
            bodyBold = Typeface.create(bodyBase, Typeface.BOLD),
            bodyItalic = Typeface.create(bodyBase, Typeface.ITALIC),
            mono = Typeface.create(monoBase, Typeface.BOLD)
        )
    }

    private fun safeFont(context: Context, resId: Int, fallback: Typeface): Typeface =
        runCatching { ResourcesCompat.getFont(context, resId) }.getOrNull() ?: fallback

    fun decodeA4Background(context: Context, paletteId: String): Bitmap? {
        val skin = BestiaryThemeSkinRegistry.skinFor(paletteId)
        val assetPath = skin.pdfBgA4Asset ?: return null
        return runCatching {
            context.assets.open(assetPath).use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }.getOrNull()
    }

    fun decodeMonsterPortrait(context: Context, monster: Monster, maxDim: Int = 720): Bitmap? {
        val rawModel = CreatureArtRegistry.resolveModel(context, monster) ?: return null
        return runCatching {
            fun openStream(): java.io.InputStream? = when (rawModel) {
                is File -> if (rawModel.exists()) rawModel.inputStream() else null
                is String -> when {
                    rawModel.startsWith("file:///android_asset/") -> {
                        val rel = rawModel.removePrefix("file:///android_asset/")
                        context.assets.open(rel)
                    }
                    rawModel.startsWith("file://") -> {
                        val f = File(Uri.parse(rawModel).path.orEmpty())
                        if (f.exists()) f.inputStream() else null
                    }
                    else -> {
                        context.contentResolver.openInputStream(Uri.parse(rawModel))
                    }
                }
                else -> null
            }

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            openStream()?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            var sample = 1
            while (bounds.outWidth / sample > maxDim * 2 || bounds.outHeight / sample > maxDim * 2) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            openStream()?.use { BitmapFactory.decodeStream(it, null, opts) }
        }.getOrNull()
    }

    fun drawPageBackdrop(
        canvas: Canvas,
        width: Int,
        height: Int,
        palette: BestiaryThemePalette,
        colors: PaletteColors,
        bgBitmap: Bitmap?
    ) {
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colors.bg.toArgb() }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        if (bgBitmap != null) {
            val src = Rect(0, 0, bgBitmap.width, bgBitmap.height)
            val dst = Rect(0, 0, width, height)
            val bmpPaint = Paint(Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(bgBitmap, src, dst, bmpPaint)
            return
        }

        if (palette.id == "limpo") return

        // Procedural print-safe vector frame for the 13 non-illustrated themes
        val outer = 24f
        val inner = 31f
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.accent.copy(alpha = 0.58f).toArgb()
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
        }
        val secPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.secondary.copy(alpha = 0.48f).toArgb()
            style = Paint.Style.STROKE
            strokeWidth = 0.9f
        }
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colors.secondary.copy(alpha = 0.65f).toArgb()
            style = Paint.Style.FILL
        }

        when (palette.frameStyle) {
            FrameStyle.CHAMFERED, FrameStyle.CRYSTAL, FrameStyle.INFERNAL_POINT -> {
                val cut = 18f
                val outerPath = chamferedRectPath(outer, outer, width - outer, height - outer, cut)
                val innerPath = chamferedRectPath(inner, inner, width - inner, height - inner, cut * 0.72f)
                canvas.drawPath(outerPath, accentPaint)
                canvas.drawPath(innerPath, secPaint)
            }
            FrameStyle.ORBITAL, FrameStyle.CELESTIAL_ARC -> {
                canvas.drawRoundRect(outer, outer, width - outer, height - outer, 20f, 20f, accentPaint)
                canvas.drawRoundRect(inner, inner, width - inner, height - inner, 15f, 15f, secPaint)
                canvas.drawCircle(width / 2f, outer, 3f, dotPaint)
                canvas.drawCircle(width / 2f, height - outer, 3f, dotPaint)
            }
            else -> {
                canvas.drawRect(outer, outer, width - outer, height - outer, accentPaint)
                canvas.drawRect(inner, inner, width - inner, height - inner, secPaint)
                val cornerArm = 16f
                listOf(
                    outer to outer,
                    (width - outer) to outer,
                    outer to (height - outer),
                    (width - outer) to (height - outer)
                ).forEach { (cx, cy) ->
                    val dx = if (cx < width / 2f) 1f else -1f
                    val dy = if (cy < height / 2f) 1f else -1f
                    canvas.drawRect(
                        minOf(cx, cx + dx * cornerArm * 0.5f),
                        minOf(cy, cy + dy * cornerArm * 0.5f),
                        maxOf(cx, cx + dx * cornerArm * 0.5f),
                        maxOf(cy, cy + dy * cornerArm * 0.5f),
                        secPaint
                    )
                    canvas.drawCircle(cx + dx * 2f, cy + dy * 2f, 2.2f, dotPaint)
                }
            }
        }
    }

    private fun chamferedRectPath(l: Float, t: Float, r: Float, b: Float, cut: Float): Path =
        Path().apply {
            moveTo(l + cut, t)
            lineTo(r - cut, t)
            lineTo(r, t + cut)
            lineTo(r, b - cut)
            lineTo(r - cut, b)
            lineTo(l + cut, b)
            lineTo(l, b - cut)
            lineTo(l, t + cut)
            close()
        }

    fun drawCenterCropBitmap(canvas: Canvas, bitmap: Bitmap, dst: RectF, paint: Paint) {
        val bw = bitmap.width.toFloat()
        val bh = bitmap.height.toFloat()
        val dstRatio = dst.width() / dst.height().coerceAtLeast(1f)
        val bmpRatio = bw / bh.coerceAtLeast(1f)
        val src = if (bmpRatio > dstRatio) {
            val cropW = bh * dstRatio
            val left = ((bw - cropW) / 2f).toInt()
            Rect(left, 0, (left + cropW).toInt(), bitmap.height)
        } else {
            val cropH = bw / dstRatio
            val top = ((bh - cropH) / 2f).toInt()
            Rect(0, top, bitmap.width, (top + cropH).toInt())
        }
        canvas.drawBitmap(bitmap, src, dst, paint)
    }

    fun makeStaticLayout(
        text: CharSequence,
        paint: TextPaint,
        width: Int,
        alignment: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL
    ): StaticLayout = StaticLayout.Builder
        .obtain(text, 0, text.length, paint, width.coerceAtLeast(10))
        .setAlignment(alignment)
        .setIncludePad(false)
        .setLineSpacing(1.4f, 1.12f)
        .build()

    fun drawLayout(canvas: Canvas, layout: StaticLayout, x: Float, y: Float) {
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }
}
