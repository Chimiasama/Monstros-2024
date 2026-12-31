package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.example.data.local.ThemeMode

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
    val badgeText: Color,
    val isDark: Boolean
)

val LocalBestiaryColors = staticCompositionLocalOf {
    val p = BestiaryPalettes.TOMO_CLASSICO.light
    BestiaryColors(
        statRule = p.accent,
        statHeaderText = p.accent,
        abilityHeaderBg = p.surfaceHigh,
        abilityCellAlt = p.surfaceAlt,
        successAccent = p.successAccent,
        goldAccent = p.secondary,
        badgeBg = p.secondaryContainer,
        badgeText = p.onSecondaryContainer,
        isDark = false
    )
}

val LocalBestiaryPalette = staticCompositionLocalOf { BestiaryPalettes.TOMO_CLASSICO }

val LocalBestiarySkin = staticCompositionLocalOf { BestiaryThemeSkinRegistry.skinFor(BestiaryPalettes.TOMO_CLASSICO.id) }

val LocalStatMonoStyle = staticCompositionLocalOf {
    buildStatMonoStyle(BestiaryPalettes.TOMO_CLASSICO.fontTrio)
}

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
    palette: BestiaryThemePalette = BestiaryPalettes.TOMO_CLASSICO,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val p = palette.colors(isDark)
    val colorScheme = remember(palette.id, isDark) {
        if (isDark) {
            darkColorScheme(
                primary = p.accent,
                onPrimary = p.onAccent,
                primaryContainer = p.accentContainer,
                onPrimaryContainer = p.onAccentContainer,
                secondary = p.secondary,
                onSecondary = p.onSecondary,
                secondaryContainer = p.secondaryContainer,
                onSecondaryContainer = p.onSecondaryContainer,
                tertiary = p.secondary,
                onTertiary = p.onSecondary,
                tertiaryContainer = p.surfaceHigh,
                onTertiaryContainer = p.text,
                background = p.bg,
                onBackground = p.text,
                surface = p.bg,
                onSurface = p.text,
                surfaceVariant = p.surfaceAlt,
                onSurfaceVariant = p.textMuted,
                surfaceContainerLowest = p.surfaceCard,
                surfaceContainerLow = p.surfaceAlt,
                surfaceContainer = p.surfaceAlt,
                surfaceContainerHigh = p.surfaceHigh,
                surfaceContainerHighest = p.surfaceHigh,
                outline = p.outline,
                outlineVariant = p.border
            )
        } else {
            lightColorScheme(
                primary = p.accent,
                onPrimary = p.onAccent,
                primaryContainer = p.accentContainer,
                onPrimaryContainer = p.onAccentContainer,
                secondary = p.secondary,
                onSecondary = p.onSecondary,
                secondaryContainer = p.secondaryContainer,
                onSecondaryContainer = p.onSecondaryContainer,
                tertiary = p.secondary,
                onTertiary = p.onSecondary,
                tertiaryContainer = p.surfaceHigh,
                onTertiaryContainer = p.text,
                background = p.bg,
                onBackground = p.text,
                surface = p.bg,
                onSurface = p.text,
                surfaceVariant = p.surfaceAlt,
                onSurfaceVariant = p.textMuted,
                surfaceContainerLowest = p.surfaceCard,
                surfaceContainerLow = p.surfaceAlt,
                surfaceContainer = p.surfaceAlt,
                surfaceContainerHigh = p.surfaceHigh,
                surfaceContainerHighest = p.surfaceHigh,
                outline = p.outline,
                outlineVariant = p.border
            )
        }
    }

    val extraColors = remember(palette.id, isDark) {
        BestiaryColors(
            statRule = p.accent,
            statHeaderText = p.accent,
            abilityHeaderBg = p.surfaceHigh,
            abilityCellAlt = p.surfaceAlt,
            successAccent = p.successAccent,
            goldAccent = p.secondary,
            badgeBg = p.secondaryContainer,
            badgeText = p.onSecondaryContainer,
            isDark = isDark
        )
    }

    val typography = remember(palette.fontTrio) { buildBestiaryTypography(palette.fontTrio) }
    val statMono = remember(palette.fontTrio) { buildStatMonoStyle(palette.fontTrio) }
    val skin = remember(palette.id) { BestiaryThemeSkinRegistry.skinFor(palette.id) }
    val bookPalette = if (isDark) DarkSourceBookPalette else LightSourceBookPalette
    val shapes = remember(palette.frameStyle) {
        when (palette.frameStyle) {
            FrameStyle.CHAMFERED, FrameStyle.CRYSTAL, FrameStyle.INFERNAL_POINT -> Shapes(
                small = CutCornerShape(6.dp),
                medium = CutCornerShape(10.dp),
                large = CutCornerShape(14.dp),
                extraLarge = RoundedCornerShape(24.dp)
            )
            else -> AppShapes
        }
    }

    CompositionLocalProvider(
        LocalBestiaryColors provides extraColors,
        LocalBestiaryPalette provides palette,
        LocalBestiarySkin provides skin,
        LocalSourceBookPalette provides bookPalette,
        LocalStatMonoStyle provides statMono
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}
