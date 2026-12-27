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

    CompositionLocalProvider(LocalBestiaryColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
