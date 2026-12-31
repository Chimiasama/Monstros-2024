package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AcEmblemStyle
import com.example.ui.theme.CrMedallionStyle
import com.example.ui.theme.DividerStyle
import com.example.ui.theme.LocalBestiaryColors
import com.example.ui.theme.LocalBestiaryPalette
import com.example.ui.theme.LocalStatMonoStyle
import kotlin.math.cos
import kotlin.math.sin

/**
 * Thematic heraldic AC shield rendered natively via Canvas so it adapts
 * cleanly to every palette and screen density.
 */
@Composable
fun AcShieldBadge(
    ac: Int,
    acNote: String? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalBestiaryColors.current
    val style = LocalBestiaryPalette.current.acEmblemStyle
    val statMono = LocalStatMonoStyle.current

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(width = 58.dp, height = 62.dp)
        ) {
            val fillColor = MaterialTheme.colorScheme.surfaceContainerLow
            val strokeColor = colors.statRule
            val innerAccent = colors.goldAccent.copy(alpha = 0.45f)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val path = when (style) {
                    AcEmblemStyle.MINIMAL -> Path().apply {
                        moveTo(w * 0.14f, h * 0.08f)
                        lineTo(w * 0.86f, h * 0.08f)
                        lineTo(w * 0.86f, h * 0.58f)
                        lineTo(w * 0.5f, h * 0.92f)
                        lineTo(w * 0.14f, h * 0.58f)
                        close()
                    }
                    AcEmblemStyle.HEX_SEAL, AcEmblemStyle.CRYSTAL -> Path().apply {
                        moveTo(w * 0.5f, h * 0.05f)
                        lineTo(w * 0.92f, h * 0.28f)
                        lineTo(w * 0.92f, h * 0.72f)
                        lineTo(w * 0.5f, h * 0.95f)
                        lineTo(w * 0.08f, h * 0.72f)
                        lineTo(w * 0.08f, h * 0.28f)
                        close()
                    }
                    AcEmblemStyle.INFERNAL, AcEmblemStyle.TOWER_SHIELD -> Path().apply {
                        moveTo(w * 0.08f, h * 0.10f)
                        lineTo(w * 0.92f, h * 0.10f)
                        lineTo(w * 0.88f, h * 0.62f)
                        lineTo(w * 0.5f, h * 0.95f)
                        lineTo(w * 0.12f, h * 0.62f)
                        close()
                    }
                    else -> Path().apply {
                        moveTo(w * 0.5f, h * 0.06f)
                        lineTo(w * 0.90f, h * 0.16f)
                        quadraticTo(w * 0.92f, h * 0.62f, w * 0.5f, h * 0.94f)
                        quadraticTo(w * 0.08f, h * 0.62f, w * 0.10f, h * 0.16f)
                        close()
                    }
                }
                drawPath(path, color = fillColor, style = Fill)
                drawPath(path, color = strokeColor, style = Stroke(width = 2.dp.toPx()))
                drawPath(
                    path,
                    color = innerAccent,
                    style = Stroke(width = 0.8.dp.toPx())
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 4.dp)
            ) {
                Text(
                    text = "CA",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = colors.statHeaderText
                )
                Text(
                    text = ac.toString(),
                    style = statMono.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        if (!acNote.isNullOrBlank()) {
            Text(
                text = acNote,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Signature thematic CR Medallion matching the active BestiaryThemePalette.
 */
@Composable
fun CrMedallion(
    cr: String,
    size: Dp = 50.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalBestiaryColors.current
    val style = LocalBestiaryPalette.current.crMedallionStyle
    val statMono = LocalStatMonoStyle.current
    val bgStart = MaterialTheme.colorScheme.primaryContainer
    val bgEnd = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f)
    val rimColor = colors.goldAccent.copy(alpha = 0.65f)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = minOf(w, h) * 0.47f
            val brush = Brush.linearGradient(listOf(bgStart, bgEnd))

            when (style) {
                CrMedallionStyle.ROUNDED_SQUARE -> {
                    drawRoundRect(
                        brush = brush,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx())
                    )
                    drawRoundRect(
                        color = rimColor,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
                CrMedallionStyle.DRAGON_DIAMOND -> {
                    val path = Path().apply {
                        moveTo(cx, cy - r)
                        lineTo(cx + r, cy)
                        lineTo(cx, cy + r)
                        lineTo(cx - r, cy)
                        close()
                    }
                    drawPath(path, brush = brush)
                    drawPath(path, color = rimColor, style = Stroke(width = 1.4.dp.toPx()))
                }
                CrMedallionStyle.OCTAGON, CrMedallionStyle.WAX_SEAL -> {
                    val sides = if (style == CrMedallionStyle.OCTAGON) 8 else 10
                    val path = Path().apply {
                        for (i in 0 until sides) {
                            val angle = Math.toRadians((i * 360.0 / sides) - 90.0)
                            val rad = if (style == CrMedallionStyle.WAX_SEAL && i % 2 == 1) r * 0.90f else r
                            val px = cx + (rad * cos(angle)).toFloat()
                            val py = cy + (rad * sin(angle)).toFloat()
                            if (i == 0) moveTo(px, py) else lineTo(px, py)
                        }
                        close()
                    }
                    drawPath(path, brush = brush)
                    drawPath(path, color = rimColor, style = Stroke(width = 1.2.dp.toPx()))
                }
                CrMedallionStyle.HEX_STAR -> {
                    val path = Path().apply {
                        for (i in 0 until 6) {
                            val angle = Math.toRadians((i * 60.0) - 90.0)
                            val px = cx + (r * cos(angle)).toFloat()
                            val py = cy + (r * sin(angle)).toFloat()
                            if (i == 0) moveTo(px, py) else lineTo(px, py)
                        }
                        close()
                    }
                    drawPath(path, brush = brush)
                    drawPath(path, color = rimColor, style = Stroke(width = 1.3.dp.toPx()))
                }
                CrMedallionStyle.SUN_DISC -> {
                    for (i in 0 until 12) {
                        val angle = Math.toRadians(i * 30.0)
                        val inner = r * 0.78f
                        val outer = r * 1.02f
                        drawLine(
                            color = rimColor,
                            start = Offset(cx + (inner * cos(angle)).toFloat(), cy + (inner * sin(angle)).toFloat()),
                            end = Offset(cx + (outer * cos(angle)).toFloat(), cy + (outer * sin(angle)).toFloat()),
                            strokeWidth = 1.3.dp.toPx()
                        )
                    }
                    drawCircle(brush = brush, radius = r * 0.84f)
                    drawCircle(color = rimColor, radius = r * 0.84f, style = Stroke(width = 1.2.dp.toPx()))
                }
                CrMedallionStyle.MOON_ECLIPSE, CrMedallionStyle.ORBITAL -> {
                    drawCircle(brush = brush, radius = r * 0.90f)
                    drawCircle(color = rimColor, radius = r * 0.90f, style = Stroke(width = 1.2.dp.toPx()))
                    if (style == CrMedallionStyle.ORBITAL) {
                        drawArc(
                            color = colors.statRule.copy(alpha = 0.6f),
                            startAngle = -35f,
                            sweepAngle = 210f,
                            useCenter = false,
                            topLeft = Offset(cx - r * 1.02f, cy - r * 0.42f),
                            size = androidx.compose.ui.geometry.Size(r * 2.04f, r * 0.84f),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }
                CrMedallionStyle.CIRCLE_STAMP -> {
                    drawCircle(brush = brush, radius = r * 0.96f)
                    drawCircle(color = rimColor, radius = r * 0.96f, style = Stroke(width = 1.3.dp.toPx()))
                    drawCircle(color = rimColor.copy(alpha = 0.45f), radius = r * 0.80f, style = Stroke(width = 0.8.dp.toPx()))
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "ND",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, lineHeight = 10.sp),
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f)
            )
            Text(
                text = cr,
                style = statMono.copy(
                    fontSize = if (size >= 48.dp) 15.sp else 13.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1
            )
        }
    }
}

/**
 * Ornamental horizontal rule tailored to the active theme's DividerStyle.
 */
@Composable
fun ThemedDivider(
    modifier: Modifier = Modifier,
    accentColor: Color = LocalBestiaryColors.current.statRule,
    secondaryColor: Color = LocalBestiaryColors.current.goldAccent
) {
    val style = LocalBestiaryPalette.current.dividerStyle
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
    ) {
        val w = size.width
        val cy = size.height / 2f
        val leftFade = Brush.horizontalGradient(
            listOf(accentColor, accentColor.copy(alpha = 0.12f))
        )

        when (style) {
            DividerStyle.LINEAR -> {
                drawLine(brush = leftFade, start = Offset(0f, cy), end = Offset(w, cy), strokeWidth = 1.5.dp.toPx())
            }
            DividerStyle.DIAMOND_TAPER, DividerStyle.DRAGON_SCALE, DividerStyle.RUNE_EYE -> {
                val taper = Path().apply {
                    moveTo(0f, cy - 1.8.dp.toPx())
                    lineTo(w * 0.96f, cy)
                    lineTo(0f, cy + 1.8.dp.toPx())
                    close()
                }
                drawPath(taper, brush = leftFade)
                // Central diamond ornament
                val dx = 22.dp.toPx()
                val dy = 4.dp.toPx()
                val d = Path().apply {
                    moveTo(dx, cy - dy)
                    lineTo(dx + dy, cy)
                    lineTo(dx, cy + dy)
                    lineTo(dx - dy, cy)
                    close()
                }
                drawPath(d, color = secondaryColor)
                drawPath(d, color = accentColor, style = Stroke(width = 0.8.dp.toPx()))
            }
            DividerStyle.WAVE -> {
                val path = Path().apply {
                    moveTo(0f, cy)
                    var x = 0f
                    val step = 18.dp.toPx()
                    while (x < w) {
                        quadraticTo(x + step * 0.25f, cy - 3.dp.toPx(), x + step * 0.5f, cy)
                        quadraticTo(x + step * 0.75f, cy + 3.dp.toPx(), x + step, cy)
                        x += step
                    }
                }
                drawPath(path, brush = leftFade, style = Stroke(width = 1.5.dp.toPx()))
            }
            DividerStyle.STEPPED_BAR -> {
                drawRect(brush = leftFade, topLeft = Offset(0f, cy - 1.5.dp.toPx()), size = androidx.compose.ui.geometry.Size(w, 2.dp.toPx()))
                drawRect(color = secondaryColor, topLeft = Offset(0f, cy - 3.dp.toPx()), size = androidx.compose.ui.geometry.Size(16.dp.toPx(), 5.dp.toPx()))
                drawRect(color = accentColor, topLeft = Offset(20.dp.toPx(), cy - 2.dp.toPx()), size = androidx.compose.ui.geometry.Size(6.dp.toPx(), 3.dp.toPx()))
            }
            DividerStyle.CRESCENT_MOON, DividerStyle.ASTRAL_ELLIPSE -> {
                drawLine(brush = leftFade, start = Offset(14.dp.toPx(), cy), end = Offset(w, cy), strokeWidth = 1.3.dp.toPx())
                drawCircle(color = secondaryColor, radius = 3.5.dp.toPx(), center = Offset(6.dp.toPx(), cy), style = Stroke(width = 1.3.dp.toPx()))
                drawCircle(color = accentColor, radius = 1.5.dp.toPx(), center = Offset(6.dp.toPx(), cy))
            }
            else -> {
                drawLine(brush = leftFade, start = Offset(0f, cy), end = Offset(w, cy), strokeWidth = 1.6.dp.toPx())
                drawCircle(color = secondaryColor, radius = 3.dp.toPx(), center = Offset(4.dp.toPx(), cy))
                drawCircle(color = accentColor, radius = 2.dp.toPx(), center = Offset(14.dp.toPx(), cy))
            }
        }
    }
}
