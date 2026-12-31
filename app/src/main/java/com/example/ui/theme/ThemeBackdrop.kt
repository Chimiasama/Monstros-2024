package com.example.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

/**
 * Non-interactive atmospheric skin backdrop rendered once behind the Scaffold.
 * Guarantees safe insets and never intercepts clicks or scroll gestures.
 */
@Composable
fun ThemeBackdrop(
    showCorners: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val palette = LocalBestiaryPalette.current
    val skin = LocalBestiarySkin.current
    val colors = LocalBestiaryColors.current
    val isDark = colors.isDark
    val bgColor = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        if (palette.id != BestiaryPalettes.LIMPO.id) {
            // Subtle atmospheric radial glow matching the theme palette
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                colors.statRule.copy(alpha = if (isDark) 0.11f else 0.055f),
                                Color.Transparent
                            ),
                            center = Offset(0.5f, 0.0f),
                            radius = 1400f
                        )
                    )
            )

            // Illustrated paper grain backdrop (when available)
            skin.pageBgAsset?.let { pageBg ->
                val tintMatrix = if (isDark) {
                    ColorMatrix().apply { setToSaturation(0.35f) }
                } else null
                AsyncImage(
                    model = "file:///android_asset/$pageBg",
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    colorFilter = tintMatrix?.let { ColorFilter.colorMatrix(it) },
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(if (isDark) 0.13f else 0.42f)
                )
            }

            // Corner ornaments rendered cleanly behind interactive UI
            if (showCorners) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(horizontal = 2.dp, vertical = 2.dp)
                ) {
                    if (skin.hasIllustratedSkin) {
                        val cornerAlpha = if (isDark) 0.34f else 0.62f
                        val cornerSize = 104.dp
                        CornerSticker(
                            assetPath = skin.cornerTlAsset,
                            alpha = cornerAlpha,
                            modifier = Modifier
                                .size(cornerSize)
                                .align(Alignment.TopStart)
                        )
                        CornerSticker(
                            assetPath = skin.cornerTrAsset,
                            alpha = cornerAlpha,
                            modifier = Modifier
                                .size(cornerSize)
                                .align(Alignment.TopEnd)
                        )
                        CornerSticker(
                            assetPath = skin.cornerBlAsset,
                            alpha = cornerAlpha * 0.85f,
                            modifier = Modifier
                                .size(cornerSize)
                                .align(Alignment.BottomStart)
                                .padding(bottom = 56.dp)
                        )
                        CornerSticker(
                            assetPath = skin.cornerBrAsset,
                            alpha = cornerAlpha * 0.85f,
                            modifier = Modifier
                                .size(cornerSize)
                                .align(Alignment.BottomEnd)
                                .padding(bottom = 56.dp)
                        )
                    } else {
                        // Procedural vector corner filigree for the other 13 themes
                        ProceduralThemeCorners(
                            accent = colors.statRule.copy(alpha = if (isDark) 0.28f else 0.24f),
                            secondary = colors.goldAccent.copy(alpha = if (isDark) 0.24f else 0.20f),
                            frameStyle = palette.frameStyle,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        // Foreground app content
        content()
    }
}

@Composable
private fun CornerSticker(
    assetPath: String?,
    alpha: Float,
    modifier: Modifier = Modifier
) {
    if (assetPath == null) return
    AsyncImage(
        model = "file:///android_asset/$assetPath",
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier.alpha(alpha)
    )
}

@Composable
private fun ProceduralThemeCorners(
    accent: Color,
    secondary: Color,
    frameStyle: FrameStyle,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pad = 10.dp.toPx()
        val arm = 44.dp.toPx()
        val strokeThin = 1.2.dp.toPx()
        val strokeAccent = 1.8.dp.toPx()
        val corners = listOf(
            Pair(Offset(pad, pad), Offset(1f, 1f)),
            Pair(Offset(w - pad, pad), Offset(-1f, 1f)),
            Pair(Offset(pad, h - 72.dp.toPx()), Offset(1f, -1f)),
            Pair(Offset(w - pad, h - 72.dp.toPx()), Offset(-1f, -1f))
        )

        corners.forEach { (origin, dir) ->
            when (frameStyle) {
                FrameStyle.CHAMFERED, FrameStyle.CRYSTAL, FrameStyle.INFERNAL_POINT -> {
                    val path = Path().apply {
                        moveTo(origin.x + dir.x * arm, origin.y)
                        lineTo(origin.x + dir.x * 14f, origin.y)
                        lineTo(origin.x, origin.y + dir.y * 14f)
                        lineTo(origin.x, origin.y + dir.y * arm)
                    }
                    drawPath(path, color = accent, style = Stroke(width = strokeAccent))
                    drawCircle(secondary, radius = 3.dp.toPx(), center = Offset(origin.x + dir.x * 14f, origin.y + dir.y * 14f))
                }
                FrameStyle.STEPPED -> {
                    val step = 12.dp.toPx()
                    val path = Path().apply {
                        moveTo(origin.x + dir.x * arm, origin.y)
                        lineTo(origin.x + dir.x * step, origin.y)
                        lineTo(origin.x + dir.x * step, origin.y + dir.y * step)
                        lineTo(origin.x, origin.y + dir.y * step)
                        lineTo(origin.x, origin.y + dir.y * arm)
                    }
                    drawPath(path, color = accent, style = Stroke(width = strokeAccent))
                    drawRect(secondary, topLeft = Offset(origin.x + dir.x * 3f - 2f, origin.y + dir.y * 3f - 2f), size = androidx.compose.ui.geometry.Size(4f, 4f))
                }
                FrameStyle.ORBITAL, FrameStyle.CELESTIAL_ARC -> {
                    drawArc(
                        color = accent,
                        startAngle = when {
                            dir.x > 0 && dir.y > 0 -> 180f
                            dir.x < 0 && dir.y > 0 -> 270f
                            dir.x > 0 && dir.y < 0 -> 90f
                            else -> 0f
                        },
                        sweepAngle = 90f,
                        useCenter = false,
                        topLeft = Offset(
                            if (dir.x > 0) origin.x else origin.x - arm * 1.4f,
                            if (dir.y > 0) origin.y else origin.y - arm * 1.4f
                        ),
                        size = androidx.compose.ui.geometry.Size(arm * 1.4f, arm * 1.4f),
                        style = Stroke(width = strokeThin)
                    )
                    drawCircle(secondary, radius = 2.5.dp.toPx(), center = Offset(origin.x + dir.x * 12f, origin.y + dir.y * 12f))
                }
                else -> {
                    drawLine(accent, origin, Offset(origin.x + dir.x * arm, origin.y), strokeWidth = strokeAccent)
                    drawLine(accent, origin, Offset(origin.x, origin.y + dir.y * arm), strokeWidth = strokeAccent)
                    drawLine(
                        secondary,
                        Offset(origin.x + dir.x * 6.dp.toPx(), origin.y + dir.y * 6.dp.toPx()),
                        Offset(origin.x + dir.x * (arm * 0.65f), origin.y + dir.y * 6.dp.toPx()),
                        strokeWidth = strokeThin
                    )
                    drawLine(
                        secondary,
                        Offset(origin.x + dir.x * 6.dp.toPx(), origin.y + dir.y * 6.dp.toPx()),
                        Offset(origin.x + dir.x * 6.dp.toPx(), origin.y + dir.y * (arm * 0.65f)),
                        strokeWidth = strokeThin
                    )
                }
            }
        }
    }
}
