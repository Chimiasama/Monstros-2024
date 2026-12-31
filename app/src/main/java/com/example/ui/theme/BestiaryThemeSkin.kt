package com.example.ui.theme

import androidx.compose.runtime.Immutable

@Immutable
data class BestiaryThemeSkin(
    val paletteId: String,
    val pageBgAsset: String? = null,
    val cornerTlAsset: String? = null,
    val cornerTrAsset: String? = null,
    val cornerBlAsset: String? = null,
    val cornerBrAsset: String? = null,
    val pdfBgA4Asset: String? = null
) {
    val hasIllustratedSkin: Boolean get() = cornerTlAsset != null
    val hasPdfBackground: Boolean get() = pdfBgA4Asset != null
}

object BestiaryThemeSkinRegistry {
    private val illustratedThemeIds = setOf(
        "tomo_classico",
        "dragoes_masmorras",
        "floresta_feerica",
        "horror_gotico",
        "underdark"
    )

    fun skinFor(paletteId: String): BestiaryThemeSkin {
        if (paletteId in illustratedThemeIds) {
            val base = "themes/$paletteId"
            return BestiaryThemeSkin(
                paletteId = paletteId,
                pageBgAsset = "$base/page_bg.webp",
                cornerTlAsset = "$base/corner_tl.webp",
                cornerTrAsset = "$base/corner_tr.webp",
                cornerBlAsset = "$base/corner_bl.webp",
                cornerBrAsset = "$base/corner_br.webp",
                pdfBgA4Asset = "$base/pdf_a4_bg.jpg"
            )
        }
        return BestiaryThemeSkin(paletteId = paletteId)
    }

    fun isIllustrated(paletteId: String): Boolean = paletteId in illustratedThemeIds
}
