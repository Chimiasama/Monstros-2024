package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

// All 10 bundled Google Fonts installed locally via font-util into res/font/
val CinzelFontFamily = FontFamily(
    Font(R.font.cinzel, FontWeight.Normal),
    Font(R.font.cinzel, FontWeight.Medium),
    Font(R.font.cinzel, FontWeight.SemiBold),
    Font(R.font.cinzel, FontWeight.Bold)
)

val LoraFontFamily = FontFamily(
    Font(R.font.lora, FontWeight.Normal),
    Font(R.font.lora, FontWeight.Medium),
    Font(R.font.lora, FontWeight.SemiBold),
    Font(R.font.lora, FontWeight.Bold)
)

val InterFontFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.inter, FontWeight.Bold)
)

val CormorantGaramondFontFamily = FontFamily(
    Font(R.font.cormorant_garamond, FontWeight.Normal),
    Font(R.font.cormorant_garamond, FontWeight.SemiBold),
    Font(R.font.cormorant_garamond, FontWeight.Bold)
)

val PlusJakartaSansFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

val BarlowCondensedFontFamily = FontFamily(
    Font(R.font.barlow_condensed, FontWeight.Normal),
    Font(R.font.barlow_condensed, FontWeight.Medium),
    Font(R.font.barlow_condensed, FontWeight.SemiBold),
    Font(R.font.barlow_condensed, FontWeight.Bold)
)

val SourceSans3FontFamily = FontFamily(
    Font(R.font.source_sans_3, FontWeight.Normal),
    Font(R.font.source_sans_3, FontWeight.Medium),
    Font(R.font.source_sans_3, FontWeight.SemiBold),
    Font(R.font.source_sans_3, FontWeight.Bold)
)

val MarcellusFontFamily = FontFamily(
    Font(R.font.marcellus, FontWeight.Normal),
    Font(R.font.marcellus, FontWeight.Bold)
)

val PhilosopherFontFamily = FontFamily(
    Font(R.font.philosopher, FontWeight.Normal),
    Font(R.font.philosopher, FontWeight.Bold)
)

enum class ThemeFontTrio(
    val display: FontFamily,
    val body: FontFamily,
    val statMono: FontFamily,
    val displayLabel: String,
    val bodyLabel: String,
    val monoLabel: String
) {
    LIMPO(InterFontFamily, InterFontFamily, JetBrainsMonoFontFamily, "Inter", "Inter", "JetBrains Mono"),
    TOMO_CLASSICO(CinzelFontFamily, LoraFontFamily, JetBrainsMonoFontFamily, "Cinzel", "Lora", "JetBrains Mono"),
    DRACO(CinzelFontFamily, SourceSans3FontFamily, BarlowCondensedFontFamily, "Cinzel", "Source Sans 3", "Barlow Condensed"),
    NATURALISTA(CormorantGaramondFontFamily, LoraFontFamily, JetBrainsMonoFontFamily, "Cormorant Garamond", "Lora", "JetBrains Mono"),
    FEERICO(CormorantGaramondFontFamily, PlusJakartaSansFontFamily, JetBrainsMonoFontFamily, "Cormorant Garamond", "Plus Jakarta Sans", "JetBrains Mono"),
    SELVA(MarcellusFontFamily, PlusJakartaSansFontFamily, JetBrainsMonoFontFamily, "Marcellus", "Plus Jakarta Sans", "JetBrains Mono"),
    DESERTO(CinzelFontFamily, SourceSans3FontFamily, BarlowCondensedFontFamily, "Cinzel", "Source Sans 3", "Barlow Condensed"),
    UNDERDARK(PhilosopherFontFamily, InterFontFamily, JetBrainsMonoFontFamily, "Philosopher", "Inter", "JetBrains Mono"),
    GLACIAL(CormorantGaramondFontFamily, PlusJakartaSansFontFamily, JetBrainsMonoFontFamily, "Cormorant Garamond", "Plus Jakarta Sans", "JetBrains Mono"),
    VULCANICO(CinzelFontFamily, SourceSans3FontFamily, BarlowCondensedFontFamily, "Cinzel", "Source Sans 3", "Barlow Condensed"),
    MARES(CormorantGaramondFontFamily, PlusJakartaSansFontFamily, JetBrainsMonoFontFamily, "Cormorant Garamond", "Plus Jakarta Sans", "JetBrains Mono"),
    PANTANO(MarcellusFontFamily, LoraFontFamily, JetBrainsMonoFontFamily, "Marcellus", "Lora", "JetBrains Mono"),
    GOTICO(CormorantGaramondFontFamily, LoraFontFamily, JetBrainsMonoFontFamily, "Cormorant Garamond", "Lora", "JetBrains Mono"),
    SOMBRAS(PhilosopherFontFamily, InterFontFamily, JetBrainsMonoFontFamily, "Philosopher", "Inter", "JetBrains Mono"),
    INFERNAL(CinzelFontFamily, SourceSans3FontFamily, BarlowCondensedFontFamily, "Cinzel", "Source Sans 3", "Barlow Condensed"),
    CELESTIAL(CormorantGaramondFontFamily, LoraFontFamily, JetBrainsMonoFontFamily, "Cormorant Garamond", "Lora", "JetBrains Mono"),
    ARCANO(CinzelFontFamily, PlusJakartaSansFontFamily, JetBrainsMonoFontFamily, "Cinzel", "Plus Jakarta Sans", "JetBrains Mono"),
    ASTRAL(MarcellusFontFamily, InterFontFamily, JetBrainsMonoFontFamily, "Marcellus", "Inter", "JetBrains Mono")
}

fun buildBestiaryTypography(trio: ThemeFontTrio): Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = trio.display,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = 0.4.sp
    ),
    displaySmall = TextStyle(
        fontFamily = trio.display,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.25.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = trio.display,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.2.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = trio.display,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = trio.display,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleLarge = TextStyle(
        fontFamily = trio.body,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp
    ),
    titleMedium = TextStyle(
        fontFamily = trio.body,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.1.sp
    ),
    titleSmall = TextStyle(
        fontFamily = trio.body,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = trio.body,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = trio.body,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = trio.body,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = trio.body,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.2.sp
    ),
    labelMedium = TextStyle(
        fontFamily = trio.body,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.35.sp
    ),
    labelSmall = TextStyle(
        fontFamily = trio.body,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.35.sp
    )
)

fun buildStatMonoStyle(trio: ThemeFontTrio): TextStyle = TextStyle(
    fontFamily = trio.statMono,
    fontWeight = FontWeight.SemiBold,
    fontSize = 14.sp,
    lineHeight = 18.sp,
    fontFeatureSettings = "tnum"
)
