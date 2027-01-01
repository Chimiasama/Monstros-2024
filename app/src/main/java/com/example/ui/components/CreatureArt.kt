package com.example.ui.components

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.BubbleChart
import androidx.compose.material.icons.outlined.Coronavirus
import androidx.compose.material.icons.outlined.Dangerous
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Landscape
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.Monster
import com.example.ui.theme.LocalBestiaryColors
import java.io.File

/**
 * Resolves monster portraits following the roadmap's 5-level cascade:
 * 1) monster.imageUri (local user Photo Picker / SAF URI)
 * 2) monster.imageAsset (explicit JSON override)
 * 3) assets/creatures/<id>.webp (O(1) startup index)
 * 4) filesDir/art_packs/creatures/<id>.webp (optional external art pack)
 * 5) null -> graceful vector emblem fallback for all 14 official D&D 5.5 types
 */
object CreatureArtRegistry {
    @Volatile
    private var bundledIds: Set<String>? = null

    fun ensureIndexed(context: Context): Set<String> {
        bundledIds?.let { return it }
        synchronized(this) {
            bundledIds?.let { return it }
            val set = runCatching {
                context.assets.list("creatures")
                    ?.filter { it.endsWith(".webp", ignoreCase = true) || it.endsWith(".png", ignoreCase = true) || it.endsWith(".jpg", ignoreCase = true) }
                    ?.map { it.substringBeforeLast('.') }
                    ?.toSet()
                    .orEmpty()
            }.getOrDefault(emptySet())
            bundledIds = set
            return set
        }
    }

    fun resolveModel(context: Context, monster: Monster): Any? {
        monster.imageUri?.takeIf { it.isNotBlank() }?.let { return it }
        val ids = ensureIndexed(context)
        monster.imageAsset?.takeIf { it.isNotBlank() }?.let { asset ->
            val clean = asset.substringBeforeLast('.')
            if (clean in ids) {
                val ext = if (asset.contains('.')) asset.substringAfterLast('.') else "webp"
                return "file:///android_asset/creatures/$clean.$ext"
            }
            val externalFile = File(context.filesDir, "art_packs/creatures/$clean.webp")
            if (externalFile.exists()) return externalFile
        }
        if (monster.id in ids) {
            return "file:///android_asset/creatures/${monster.id}.webp"
        }
        val externalById = File(context.filesDir, "art_packs/creatures/${monster.id}.webp")
        if (externalById.exists()) return externalById
        return null
    }

    fun hasRealArtwork(context: Context, monster: Monster): Boolean =
        resolveModel(context, monster) != null

    private val SAFE_SPIDER_IDS = setOf(
        "mm24-giant-spider", "hotb-giant-spider", "whc-giant-spider",
        "mm24-spider", "mm24-giant-wolf-spider", "mm24-phase-spider",
        "mm24-drider", "mm24-ettercap", "mm24-yochlol",
        "fraf-aranea",
        "auc-web-weaver", "auc-cloudweb-tarantula", "auc-frostbite-spider",
        "auc-sandtrap-spider", "auc-scorch-spider",
        "wow-nerubian-warrior", "wow-nerubian-venomancer", "wow-nerubian-crypt-fiend",
        "wow-hadronox", "wow-krikthir-the-gatewatcher", "wow-anubarak"
    )

    fun isSafeVectorSpider(monster: Monster): Boolean {
        if (monster.id in SAFE_SPIDER_IDS) return true
        val n = monster.name.lowercase()
        return "spider" in n || "aranha" in n || "tarantula" in n || "aranea" in n || "nerubian" in n
    }

    fun resolveSafeSpiderDrawable(monster: Monster): Int? =
        if (isSafeVectorSpider(monster)) com.example.R.drawable.ic_creature_spider_safe else null

    fun resolvePackedVector(context: Context, monster: Monster): PackedVectorArt? {
        if (isSafeVectorSpider(monster)) return null
        return VectorCreatureArtRegistry.getVectorArt(context, monster.id)
    }

    fun hasVectorOrSafeSpider(context: Context, monster: Monster): Boolean =
        resolveSafeSpiderDrawable(monster) != null || resolvePackedVector(context, monster) != null

    fun hasAnyIllustratedArt(context: Context, monster: Monster): Boolean =
        hasRealArtwork(context, monster) || hasVectorOrSafeSpider(context, monster)
}

data class MonsterTypeVisual(
    val icon: ImageVector,
    val tintLight: Color,
    val tintDark: Color
)

fun typeVisualFor(type: String): MonsterTypeVisual = when (type.trim().lowercase()) {
    "aberração" -> MonsterTypeVisual(Icons.Outlined.Visibility, Color(0xFF5B21B6), Color(0xFFC4B5FD))
    "besta" -> MonsterTypeVisual(Icons.Outlined.Pets, Color(0xFF8B5E34), Color(0xFFD9AE82))
    "celestial" -> MonsterTypeVisual(Icons.Outlined.AutoAwesome, Color(0xFFA16207), Color(0xFFFDE047))
    "constructo" -> MonsterTypeVisual(Icons.Outlined.Memory, Color(0xFF475569), Color(0xFF94A3B8))
    "corruptor" -> MonsterTypeVisual(Icons.Outlined.Whatshot, Color(0xFF9F1239), Color(0xFFFB7185))
    "dragão" -> MonsterTypeVisual(Icons.Outlined.LocalFireDepartment, Color(0xFF991B1B), Color(0xFFF87171))
    "elemental" -> MonsterTypeVisual(Icons.Outlined.BubbleChart, Color(0xFF0369A1), Color(0xFF38BDF8))
    "fada" -> MonsterTypeVisual(Icons.Outlined.Eco, Color(0xFF166534), Color(0xFF4ADE80))
    "gigante" -> MonsterTypeVisual(Icons.Outlined.Landscape, Color(0xFF78350F), Color(0xFFD6A06B))
    "gosma" -> MonsterTypeVisual(Icons.Outlined.Coronavirus, Color(0xFF4D7C0F), Color(0xFFA3E635))
    "humanoide" -> MonsterTypeVisual(Icons.Outlined.Person, Color(0xFF334155), Color(0xFFCBD5E1))
    "monstruosidade" -> MonsterTypeVisual(Icons.Outlined.BugReport, Color(0xFF6B21A8), Color(0xFFD8B4FE))
    "morto-vivo" -> MonsterTypeVisual(Icons.Outlined.Dangerous, Color(0xFF3F6212), Color(0xFFBEF264))
    "planta" -> MonsterTypeVisual(Icons.Outlined.Eco, Color(0xFF15803D), Color(0xFF86EFAC))
    else -> MonsterTypeVisual(Icons.Outlined.Psychology, Color(0xFF6B21A8), Color(0xFFC4B5FD))
}

@Composable
fun CreatureArtView(
    monster: Monster,
    modifier: Modifier = Modifier,
    showTypeCaption: Boolean = true,
    contentScale: ContentScale = ContentScale.Crop,
    onClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val model = remember(monster.id, monster.imageUri, monster.imageAsset) {
        CreatureArtRegistry.resolveModel(context, monster)
    }
    val safeSpiderRes = remember(monster.id, monster.name, model) {
        if (model == null) CreatureArtRegistry.resolveSafeSpiderDrawable(monster) else null
    }
    val packedVector = remember(monster.id, monster.name, model, safeSpiderRes) {
        if (model == null && safeSpiderRes == null) {
            CreatureArtRegistry.resolvePackedVector(context, monster)
        } else null
    }
    val visual = remember(monster.type) { typeVisualFor(monster.type) }
    val isDark = LocalBestiaryColors.current.isDark
    val tint = if (isDark) visual.tintDark else visual.tintLight
    val bgTop = tint.copy(alpha = if (isDark) 0.28f else 0.16f)
    val bgBottom = MaterialTheme.colorScheme.surfaceContainerLow

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        if (model != null) {
            AsyncImage(
                model = model,
                contentDescription = "Ilustração de ${monster.name}",
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize()
            )
        } else if (safeSpiderRes != null) {
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(safeSpiderRes),
                contentDescription = "Ilustração vetorial amigável de ${monster.name}",
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize()
            )
        } else if (packedVector != null) {
            PackedVectorArtView(
                art = packedVector,
                contentDescription = "Ilustração vetorial de ${monster.name}",
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Elegant ornamental vector emblem fallback matching monster's official type
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = minOf(size.width, size.height) * 0.36f
                drawCircle(
                    color = tint.copy(alpha = 0.18f),
                    radius = r * 1.18f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.dp.toPx())
                )
                drawCircle(
                    color = tint.copy(alpha = 0.32f),
                    radius = r * 0.92f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.5.dp.toPx())
                )
                drawLine(
                    color = tint.copy(alpha = 0.16f),
                    start = Offset(cx - r * 1.45f, cy),
                    end = Offset(cx + r * 1.45f, cy),
                    strokeWidth = 0.8.dp.toPx()
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(if (showTypeCaption) 56.dp else 28.dp)
                        .clip(CircleShape)
                        .background(tint.copy(alpha = 0.16f))
                        .border(1.dp, tint.copy(alpha = 0.4f), CircleShape)
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = monster.type,
                        tint = tint,
                        modifier = Modifier.size(if (showTypeCaption) 30.dp else 18.dp)
                    )
                }
                if (showTypeCaption) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = monster.type.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = tint.copy(alpha = 0.9f),
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CreatureArtThumbnail(
    monster: Monster,
    size: Dp = 46.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val hasArt = remember(monster.id, monster.imageUri, monster.imageAsset) {
        CreatureArtRegistry.hasAnyIllustratedArt(context, monster)
    }
    if (!hasArt) return
    CreatureArtView(
        monster = monster,
        showTypeCaption = false,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
    )
}
