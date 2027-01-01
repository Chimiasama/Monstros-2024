package com.example.ui.components

import android.content.Context
import android.util.LruCache
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import android.util.Log
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.InputStream
import java.util.zip.GZIPInputStream

private const val TAG = "VectorCreatureArt"
private const val VECTOR_ASSET_JSON = "vector_creatures.json"
private const val VECTOR_ASSET_GZIP = "vector_creatures.json.gz"
private const val VIEWPORT_WIDTH = 320f
private const val VIEWPORT_HEIGHT = 200f

data class PackedVectorPath(
    val fillColor: Color?,
    val fillAlpha: Float,
    val strokeColor: Color?,
    val strokeWidth: Float,
    val pathData: String
)

data class PackedVectorArt(
    val id: String,
    val paths: List<PackedVectorPath>
)

/**
 * Loads all 649 custom creature vector illustrations from a single compact
 * gzipped asset (`assets/vector_creatures.json.gz`, ~83.5 KB in repo instead of 649 XML files).
 * Android aapt2 strips `.gz` and decompresses it into `assets/vector_creatures.json` inside the APK,
 * so the loader checks both filenames and auto-detects gzip magic bytes.
 */
object VectorCreatureArtRegistry {
    @Volatile
    private var packedById: Map<String, PackedVectorArt>? = null

    private val pathCache = object : LruCache<String, List<Path>>(140) {}

    fun ensureLoaded(context: Context): Map<String, PackedVectorArt> {
        packedById?.let { return it }
        synchronized(this) {
            packedById?.let { return it }
            val loaded = loadFromAssets(context)
            if (loaded.isNotEmpty()) {
                packedById = loaded
            }
            return loaded
        }
    }

    fun getVectorArt(context: Context, monsterId: String): PackedVectorArt? =
        ensureLoaded(context)[monsterId]

    fun hasVectorArt(context: Context, monsterId: String): Boolean =
        monsterId in ensureLoaded(context)

    fun count(context: Context): Int = ensureLoaded(context).size

    internal fun getOrParsePaths(art: PackedVectorArt): List<Path> {
        synchronized(pathCache) {
            pathCache.get(art.id)?.let { return it }
        }
        val parsed = art.paths.map { p ->
            runCatching { PathParser().parsePathString(p.pathData).toPath() }
                .getOrElse { Path() }
        }
        synchronized(pathCache) {
            pathCache.put(art.id, parsed)
        }
        return parsed
    }

    private fun openVectorAssetStream(context: Context): InputStream {
        // aapt2 strips .gz and stores the uncompressed JSON under vector_creatures.json in APKs
        return runCatching { context.assets.open(VECTOR_ASSET_JSON) }
            .getOrElse { context.assets.open(VECTOR_ASSET_GZIP) }
    }

    private fun readJsonText(rawStream: InputStream): String {
        val buffered = BufferedInputStream(rawStream)
        buffered.mark(2)
        val b0 = buffered.read()
        val b1 = buffered.read()
        buffered.reset()
        val isGzip = (b0 == 0x1F && b1 == 0x8B)
        val stream: InputStream = if (isGzip) GZIPInputStream(buffered) else buffered
        return stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

    private fun loadFromAssets(context: Context): Map<String, PackedVectorArt> =
        runCatching {
            val jsonText = openVectorAssetStream(context).use { readJsonText(it) }
            val root = JSONObject(jsonText)
            val result = HashMap<String, PackedVectorArt>(root.length())
            val keys = root.keys()
            while (keys.hasNext()) {
                val id = keys.next()
                val arr = root.getJSONArray(id)
                val paths = ArrayList<PackedVectorPath>(arr.length())
                for (i in 0 until arr.length()) {
                    val entry = arr.getJSONArray(i)
                    val fillHex = entry.optString(0, "")
                    val fillAlpha = entry.optDouble(1, 1.0).toFloat()
                    val strokeHex = entry.optString(2, "")
                    val strokeWidth = entry.optDouble(3, 0.0).toFloat()
                    val pathData = entry.optString(4, "")
                    if (pathData.isEmpty()) continue
                    paths.add(
                        PackedVectorPath(
                            fillColor = parseHexColorOrNull(fillHex),
                            fillAlpha = fillAlpha,
                            strokeColor = parseHexColorOrNull(strokeHex),
                            strokeWidth = strokeWidth,
                            pathData = pathData
                        )
                    )
                }
                result[id] = PackedVectorArt(id = id, paths = paths)
            }
            result
        }.onFailure { err ->
            Log.e(TAG, "Failed to load packed vector creature art", err)
        }.getOrDefault(emptyMap())

    private fun parseHexColorOrNull(hex: String): Color? {
        if (hex.isBlank()) return null
        return runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrNull()
    }
}

@Composable
fun PackedVectorArtView(
    art: PackedVectorArt,
    contentDescription: String?,
    contentScale: ContentScale = ContentScale.Crop,
    modifier: Modifier = Modifier
) {
    val parsedPaths = remember(art.id) {
        VectorCreatureArtRegistry.getOrParsePaths(art)
    }
    val semanticsModifier = if (contentDescription != null) {
        Modifier.semantics { this.contentDescription = contentDescription }
    } else {
        Modifier
    }

    Canvas(
        modifier = modifier
            .clipToBounds()
            .then(semanticsModifier)
    ) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val scaleX = size.width / VIEWPORT_WIDTH
        val scaleY = size.height / VIEWPORT_HEIGHT
        val scale = if (contentScale == ContentScale.Crop) {
            maxOf(scaleX, scaleY)
        } else {
            minOf(scaleX, scaleY)
        }
        val dx = (size.width - VIEWPORT_WIDTH * scale) / 2f
        val dy = (size.height - VIEWPORT_HEIGHT * scale) / 2f

        withTransform({
            translate(left = dx, top = dy)
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
        }) {
            val specs = art.paths
            for (i in specs.indices) {
                val spec = specs[i]
                val path = parsedPaths[i]
                spec.fillColor?.let { fill ->
                    drawPath(
                        path = path,
                        color = fill,
                        alpha = spec.fillAlpha
                    )
                }
                val stroke = spec.strokeColor
                if (stroke != null && spec.strokeWidth > 0f) {
                    drawPath(
                        path = path,
                        color = stroke,
                        style = Stroke(
                            width = spec.strokeWidth,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }
        }
    }
}
