package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.local.ThemeMode

private val LightColorScheme = lightColorScheme(
    primary = CrimsonPrimary,
    onPrimary = Color.White,
    primaryContainer = CrimsonContainerLight,
    onPrimaryContainer = OnCrimsonContainerLight,
    secondary = GoldSecondary,
    onSecondary = Color.White,
    secondaryContainer = GoldContainerLight,
    onSecondaryContainer = OnGoldContainerLight,
    tertiary = SlateTertiary,
    onTertiary = Color.White,
    tertiaryContainer = SlateContainerLight,
    onTertiaryContainer = OnSlateContainerLight,
    background = ParchmentBg,
    onBackground = InkOnParchment,
    surface = ParchmentSurface,
    onSurface = InkOnParchment,
    surfaceVariant = ParchmentSurfaceContainer,
    onSurfaceVariant = InkMutedLight,
    surfaceContainerLowest = ParchmentSurfaceLowest,
    surfaceContainerLow = ParchmentSurfaceLow,
    surfaceContainer = ParchmentSurfaceContainer,
    surfaceContainerHigh = ParchmentSurfaceHigh,
    surfaceContainerHighest = ParchmentSurfaceHighest,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight
)

private val DarkColorScheme = darkColorScheme(
    primary = EmberPrimary,
    onPrimary = OnEmberDark,
    primaryContainer = EmberContainerDark,
    onPrimaryContainer = OnEmberContainerDark,
    secondary = BurnishedGold,
    onSecondary = OnBurnishedGoldDark,
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = OnGoldContainerDark,
    tertiary = MistSlate,
    onTertiary = Color(0xFF122731),
    tertiaryContainer = MistSlateContainerDark,
    onTertiaryContainer = OnMistSlateContainerDark,
    background = ObsidianBg,
    onBackground = ParchmentOnObsidian,
    surface = ObsidianSurface,
    onSurface = ParchmentOnObsidian,
    surfaceVariant = ObsidianSurfaceContainer,
    onSurfaceVariant = InkMutedDark,
    surfaceContainerLowest = ObsidianSurfaceLowest,
    surfaceContainerLow = ObsidianSurfaceLow,
    surfaceContainer = ObsidianSurfaceContainer,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = ObsidianSurfaceHighest,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark
)

val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Immutable
data class BestiaryColors(
    val statRule: Color,
    val statHeaderText: Color,
    val abilityHeaderBg: Color,
    val abilityCellAlt: Color,
    val successAccent: Color,
    val goldAccent: Color,
    val badgeBg: Color,
    val badgeText: Color
)

private val LightBestiaryColors = BestiaryColors(
    statRule = CrimsonPrimary,
    statHeaderText = CrimsonPrimary,
    abilityHeaderBg = Color(0xFFEBE2D3),
    abilityCellAlt = Color(0xFFF6F1E8),
    successAccent = StatAccentSuccessLight,
    goldAccent = GoldSecondary,
    badgeBg = Color(0xFFF3E4CE),
    badgeText = Color(0xFF5D3B0B)
)

private val DarkBestiaryColors = BestiaryColors(
    statRule = EmberPrimary,
    statHeaderText = EmberPrimary,
    abilityHeaderBg = Color(0xFF332B26),
    abilityCellAlt = Color(0xFF26201C),
    successAccent = StatAccentSuccessDark,
    goldAccent = BurnishedGold,
    badgeBg = Color(0xFF423117),
    badgeText = Color(0xFFF0CB8D)
)

val LocalBestiaryColors = staticCompositionLocalOf { LightBestiaryColors }

@Immutable
data class SourceBookStyle(
    val shortCode: String,
    val chipLabel: String,
    val bg: Color,
    val fg: Color
)

@Immutable
data class SourceBookPalette(
    val mm24: SourceBookStyle,
    val frFaerun: SourceBookStyle,
    val eberron: SourceBookStyle,
    val arcanaUnleashed: SourceBookStyle,
    val arcanaDeadfall: SourceBookStyle,
    val arcanaCompendium: SourceBookStyle,
    val lorwyn: SourceBookStyle,
    val netheril: SourceBookStyle,
    val scions: SourceBookStyle,
    val uni: SourceBookStyle,
    val hellfire: SourceBookStyle,
    val borderlands: SourceBookStyle,
    val warcraft: SourceBookStyle,
    val fallbackBg: Color,
    val fallbackFg: Color
) {
    fun styleFor(source: String): SourceBookStyle {
        val norm = source.trim().lowercase()
        return when {
            norm.contains("monster manual") -> mm24
            norm.contains("faer") || norm.contains("adventures in") -> frFaerun
            norm.contains("eberron") -> eberron
            norm.contains("deadfall") -> arcanaDeadfall
            norm.contains("compendium") -> arcanaCompendium
            norm.contains("arcana unleashed") -> arcanaUnleashed
            norm.contains("lorwyn") -> lorwyn
            norm.contains("netheril") -> netheril
            norm.contains("scions") -> scions
            norm.contains("uni ") || norm.contains("lost horn") -> uni
            norm.contains("hellfire") -> hellfire
            norm.contains("borderlands") -> borderlands
            norm.contains("warcraft") -> warcraft
            else -> SourceBookStyle(
                shortCode = source.trim()
                    .split(Regex("\\s+"))
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.first().uppercase() }
                    .ifBlank { "HB" },
                chipLabel = source.ifBlank { "Homebrew" },
                bg = fallbackBg,
                fg = fallbackFg
            )
        }
    }
}

private val LightSourceBookPalette = SourceBookPalette(
    mm24 = SourceBookStyle("MM24", "MM 2024", BookMmBgLight, BookMmFgLight),
    frFaerun = SourceBookStyle("FR:AF", "FR: Faerûn", BookFrBgLight, BookFrFgLight),
    eberron = SourceBookStyle("EB:FA", "Eberron", BookEbBgLight, BookEbFgLight),
    arcanaUnleashed = SourceBookStyle("AU", "Arcana Unl.", BookAuBgLight, BookAuFgLight),
    arcanaDeadfall = SourceBookStyle("AU:D", "Deadfall", BookAudBgLight, BookAudFgLight),
    arcanaCompendium = SourceBookStyle("AU:C", "AU Comp. (HB)", BookAucBgLight, BookAucFgLight),
    lorwyn = SourceBookStyle("LFL", "Lorwyn", BookLflBgLight, BookLflFgLight),
    netheril = SourceBookStyle("NF", "Netheril", BookNfBgLight, BookNfFgLight),
    scions = SourceBookStyle("SEE", "Scions EE", BookSeeBgLight, BookSeeFgLight),
    uni = SourceBookStyle("UNI", "Uni (2024)", BookUniBgLight, BookUniFgLight),
    hellfire = SourceBookStyle("WHC", "Hellfire", BookWhcBgLight, BookWhcFgLight),
    borderlands = SourceBookStyle("HotB", "Borderlands", BookHotbBgLight, BookHotbFgLight),
    warcraft = SourceBookStyle("WoW", "WoW 2026", BookWowBgLight, BookWowFgLight),
    fallbackBg = BookOtherBgLight,
    fallbackFg = BookOtherFgLight
)

private val DarkSourceBookPalette = SourceBookPalette(
    mm24 = SourceBookStyle("MM24", "MM 2024", BookMmBgDark, BookMmFgDark),
    frFaerun = SourceBookStyle("FR:AF", "FR: Faerûn", BookFrBgDark, BookFrFgDark),
    eberron = SourceBookStyle("EB:FA", "Eberron", BookEbBgDark, BookEbFgDark),
    arcanaUnleashed = SourceBookStyle("AU", "Arcana Unl.", BookAuBgDark, BookAuFgDark),
    arcanaDeadfall = SourceBookStyle("AU:D", "Deadfall", BookAudBgDark, BookAudFgDark),
    arcanaCompendium = SourceBookStyle("AU:C", "AU Comp. (HB)", BookAucBgDark, BookAucFgDark),
    lorwyn = SourceBookStyle("LFL", "Lorwyn", BookLflBgDark, BookLflFgDark),
    netheril = SourceBookStyle("NF", "Netheril", BookNfBgDark, BookNfFgDark),
    scions = SourceBookStyle("SEE", "Scions EE", BookSeeBgDark, BookSeeFgDark),
    uni = SourceBookStyle("UNI", "Uni (2024)", BookUniBgDark, BookUniFgDark),
    hellfire = SourceBookStyle("WHC", "Hellfire", BookWhcBgDark, BookWhcFgDark),
    borderlands = SourceBookStyle("HotB", "Borderlands", BookHotbBgDark, BookHotbFgDark),
    warcraft = SourceBookStyle("WoW", "WoW 2026", BookWowBgDark, BookWowFgDark),
    fallbackBg = BookOtherBgDark,
    fallbackFg = BookOtherFgDark
)

val LocalSourceBookPalette = staticCompositionLocalOf { LightSourceBookPalette }

@Composable
fun BestiaryTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    val extraColors = if (isDark) DarkBestiaryColors else LightBestiaryColors
    val bookPalette = if (isDark) DarkSourceBookPalette else LightSourceBookPalette

    CompositionLocalProvider(
        LocalBestiaryColors provides extraColors,
        LocalSourceBookPalette provides bookPalette
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}

