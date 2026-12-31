package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class ThemeGroup(val label: String) {
    PADRAO("Padrão"),
    BIOMAS("Biomas & Selvagem"),
    ELEMENTAIS("Elementais & Climas"),
    SOMBRIO("Sombrio & Horror"),
    PLANOS("Planos & Arcano")
}

enum class FrameStyle {
    MINIMAL,
    DOUBLE_RULE,
    CHAMFERED,
    BOTANICAL,
    STEPPED,
    CRYSTAL,
    GOTHIC_ARCH,
    INFERNAL_POINT,
    CELESTIAL_ARC,
    ORBITAL
}

enum class AcEmblemStyle {
    MINIMAL,
    HERALDIC,
    TOWER_SHIELD,
    LEAF_SHIELD,
    CRYSTAL,
    WAVE_CREST,
    GOTHIC,
    INFERNAL,
    WINGED,
    HEX_SEAL
}

enum class CrMedallionStyle {
    ROUNDED_SQUARE,
    WAX_SEAL,
    DRAGON_DIAMOND,
    CIRCLE_STAMP,
    OCTAGON,
    HEX_STAR,
    SUN_DISC,
    MOON_ECLIPSE,
    ORBITAL
}

enum class DividerStyle {
    LINEAR,
    DIAMOND_TAPER,
    DRAGON_SCALE,
    VINE_LEAF,
    STEPPED_BAR,
    CRYSTAL_FILAMENT,
    SNOWFLAKE,
    FLAME_RIDGE,
    WAVE,
    BONE_BRANCH,
    GOTHIC_GATE,
    CRESCENT_MOON,
    CHAIN_SPEAR,
    SOLAR_RAYS,
    RUNE_EYE,
    ASTRAL_ELLIPSE
}

@Immutable
data class PaletteColors(
    val bg: Color,
    val surfaceCard: Color,
    val surfaceAlt: Color,
    val surfaceHigh: Color,
    val accent: Color,
    val onAccent: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val text: Color,
    val textMuted: Color,
    val border: Color,
    val outline: Color,
    val successAccent: Color
)

@Immutable
data class BestiaryThemePalette(
    val id: String,
    val name: String,
    val description: String,
    val group: ThemeGroup,
    val fontTrio: ThemeFontTrio,
    val frameStyle: FrameStyle,
    val acEmblemStyle: AcEmblemStyle,
    val crMedallionStyle: CrMedallionStyle,
    val dividerStyle: DividerStyle,
    val light: PaletteColors,
    val dark: PaletteColors
) {
    fun colors(isDark: Boolean): PaletteColors = if (isDark) dark else light
}

object BestiaryPalettes {

    val LIMPO = BestiaryThemePalette(
        id = "limpo",
        name = "Padrão Limpo",
        description = "Minimalista e ultraleve para leitura rápida.",
        group = ThemeGroup.PADRAO,
        fontTrio = ThemeFontTrio.LIMPO,
        frameStyle = FrameStyle.MINIMAL,
        acEmblemStyle = AcEmblemStyle.MINIMAL,
        crMedallionStyle = CrMedallionStyle.ROUNDED_SQUARE,
        dividerStyle = DividerStyle.LINEAR,
        light = PaletteColors(
            bg = Color(0xFFF5F4F0), surfaceCard = Color(0xFFFFFFFF), surfaceAlt = Color(0xFFECEAE3), surfaceHigh = Color(0xFFE3E0D6),
            accent = Color(0xFF7F1D1D), onAccent = Color.White, accentContainer = Color(0xFFF7DFDF), onAccentContainer = Color(0xFF3E0A0A),
            secondary = Color(0xFF6B7280), onSecondary = Color.White, secondaryContainer = Color(0xFFE5E7EB), onSecondaryContainer = Color(0xFF1F2937),
            text = Color(0xFF1B1917), textMuted = Color(0xFF5D5752), border = Color(0xFFDEDBD2), outline = Color(0xFF9C968E),
            successAccent = Color(0xFF266141)
        ),
        dark = PaletteColors(
            bg = Color(0xFF0F1115), surfaceCard = Color(0xFF171A21), surfaceAlt = Color(0xFF20252E), surfaceHigh = Color(0xFF2A303C),
            accent = Color(0xFFE05A55), onAccent = Color(0xFF3B0908), accentContainer = Color(0xFF521A19), onAccentContainer = Color(0xFFFFDAD6),
            secondary = Color(0xFF9CA3AF), onSecondary = Color(0xFF1E222A), secondaryContainer = Color(0xFF2D3340), onSecondaryContainer = Color(0xFFE5E7EB),
            text = Color(0xFFF1F2F4), textMuted = Color(0xFFB3B8C2), border = Color(0xFF2A303C), outline = Color(0xFF656E7E),
            successAccent = Color(0xFF7FD1A0)
        )
    )

    val TOMO_CLASSICO = BestiaryThemePalette(
        id = "tomo_classico",
        name = "Tomo Clássico",
        description = "Pergaminho iluminado, carmesim e ouro envelhecido.",
        group = ThemeGroup.PADRAO,
        fontTrio = ThemeFontTrio.TOMO_CLASSICO,
        frameStyle = FrameStyle.DOUBLE_RULE,
        acEmblemStyle = AcEmblemStyle.HERALDIC,
        crMedallionStyle = CrMedallionStyle.WAX_SEAL,
        dividerStyle = DividerStyle.DIAMOND_TAPER,
        light = PaletteColors(
            bg = Color(0xFFF6F0E2), surfaceCard = Color(0xFFFDF9EE), surfaceAlt = Color(0xFFECE3CE), surfaceHigh = Color(0xFFE2D6BC),
            accent = Color(0xFF8A1C1C), onAccent = Color.White, accentContainer = Color(0xFFF9E1DE), onAccentContainer = Color(0xFF3E0A0A),
            secondary = Color(0xFF9A6B26), onSecondary = Color.White, secondaryContainer = Color(0xFFF5E6C9), onSecondaryContainer = Color(0xFF362104),
            text = Color(0xFF1F1812), textMuted = Color(0xFF5E5043), border = Color(0xFFD6C6A8), outline = Color(0xFF8F7D63),
            successAccent = Color(0xFF266141)
        ),
        dark = PaletteColors(
            bg = Color(0xFF16120D), surfaceCard = Color(0xFF221B14), surfaceAlt = Color(0xFF2C231A), surfaceHigh = Color(0xFF382D21),
            accent = Color(0xFFE36B63), onAccent = Color(0xFF470808), accentContainer = Color(0xFF631918), onAccentContainer = Color(0xFFFFDAD6),
            secondary = Color(0xFFE0B166), onSecondary = Color(0xFF3E2600), secondaryContainer = Color(0xFF573B0B), onSecondaryContainer = Color(0xFFFFDEAA),
            text = Color(0xFFF3ECE0), textMuted = Color(0xFFC8B9A6), border = Color(0xFF4A3B2B), outline = Color(0xFF8C7860),
            successAccent = Color(0xFF7FD1A0)
        )
    )

    val DRAGOES_MASMORRAS = BestiaryThemePalette(
        id = "dragoes_masmorras",
        name = "Dragões & Masmorras",
        description = "Pedra talhada, escamas carmesim e brasas douradas.",
        group = ThemeGroup.PADRAO,
        fontTrio = ThemeFontTrio.DRACO,
        frameStyle = FrameStyle.CHAMFERED,
        acEmblemStyle = AcEmblemStyle.TOWER_SHIELD,
        crMedallionStyle = CrMedallionStyle.DRAGON_DIAMOND,
        dividerStyle = DividerStyle.DRAGON_SCALE,
        light = PaletteColors(
            bg = Color(0xFFF7EFE6), surfaceCard = Color(0xFFFFF9F2), surfaceAlt = Color(0xFFEEE0D0), surfaceHigh = Color(0xFFE4D1BC),
            accent = Color(0xFF991B1B), onAccent = Color.White, accentContainer = Color(0xFFFCE0DC), onAccentContainer = Color(0xFF410808),
            secondary = Color(0xFFB45309), onSecondary = Color.White, secondaryContainer = Color(0xFFFCE7C6), onSecondaryContainer = Color(0xFF3E1C00),
            text = Color(0xFF201410), textMuted = Color(0xFF634C40), border = Color(0xFFD6B48F), outline = Color(0xFF967554),
            successAccent = Color(0xFF226341)
        ),
        dark = PaletteColors(
            bg = Color(0xFF140B09), surfaceCard = Color(0xFF23130F), surfaceAlt = Color(0xFF301A14), surfaceHigh = Color(0xFF3F221A),
            accent = Color(0xFFEF4444), onAccent = Color(0xFF410505), accentContainer = Color(0xFF691513), onAccentContainer = Color(0xFFFFDAD6),
            secondary = Color(0xFFF59E0B), onSecondary = Color(0xFF3D2200), secondaryContainer = Color(0xFF5C3504), onSecondaryContainer = Color(0xFFFFE1A6),
            text = Color(0xFFFAF0E6), textMuted = Color(0xFFD2B9A8), border = Color(0xFF5C2A1E), outline = Color(0xFF995B49),
            successAccent = Color(0xFF6EE7B7)
        )
    )

    val NATURALISTA = BestiaryThemePalette(
        id = "naturalista",
        name = "Caderno do Naturalista",
        description = "Papel algodão, tinta sépia e herbário de campo.",
        group = ThemeGroup.PADRAO,
        fontTrio = ThemeFontTrio.NATURALISTA,
        frameStyle = FrameStyle.DOUBLE_RULE,
        acEmblemStyle = AcEmblemStyle.LEAF_SHIELD,
        crMedallionStyle = CrMedallionStyle.CIRCLE_STAMP,
        dividerStyle = DividerStyle.VINE_LEAF,
        light = PaletteColors(
            bg = Color(0xFFF2EEE3), surfaceCard = Color(0xFFFAF7EE), surfaceAlt = Color(0xFFE7E1D0), surfaceHigh = Color(0xFFDBD2BC),
            accent = Color(0xFF3F5A36), onAccent = Color.White, accentContainer = Color(0xFFDCE8D5), onAccentContainer = Color(0xFF152510),
            secondary = Color(0xFF8B5E34), onSecondary = Color.White, secondaryContainer = Color(0xFFF2E2D0), onSecondaryContainer = Color(0xFF35200B),
            text = Color(0xFF232018), textMuted = Color(0xFF5B5546), border = Color(0xFFC9BE9F), outline = Color(0xFF887E62),
            successAccent = Color(0xFF2D6A4F)
        ),
        dark = PaletteColors(
            bg = Color(0xFF131510), surfaceCard = Color(0xFF1E2118), surfaceAlt = Color(0xFF282D20), surfaceHigh = Color(0xFF343B2A),
            accent = Color(0xFF8FB37B), onAccent = Color(0xFF182C11), accentContainer = Color(0xFF2F4425), onAccentContainer = Color(0xFFD9ECCE),
            secondary = Color(0xFFD4A36A), onSecondary = Color(0xFF3D2407), secondaryContainer = Color(0xFF543716), onSecondaryContainer = Color(0xFFF7DEC0),
            text = Color(0xFFEFECE2), textMuted = Color(0xFFBEBBA8), border = Color(0xFF404636), outline = Color(0xFF7B836B),
            successAccent = Color(0xFF8FD9A8)
        )
    )

    val FLORESTA_FEERICA = BestiaryThemePalette(
        id = "floresta_feerica",
        name = "Floresta Feérica",
        description = "Musgo suave, hera dourada e magia silvestre.",
        group = ThemeGroup.BIOMAS,
        fontTrio = ThemeFontTrio.FEERICO,
        frameStyle = FrameStyle.BOTANICAL,
        acEmblemStyle = AcEmblemStyle.LEAF_SHIELD,
        crMedallionStyle = CrMedallionStyle.CIRCLE_STAMP,
        dividerStyle = DividerStyle.VINE_LEAF,
        light = PaletteColors(
            bg = Color(0xFFEEF5EE), surfaceCard = Color(0xFFF9FCF5), surfaceAlt = Color(0xFFDDEBD9), surfaceHigh = Color(0xFFCCE0C7),
            accent = Color(0xFF166534), onAccent = Color.White, accentContainer = Color(0xFFD2F0D9), onAccentContainer = Color(0xFF062E14),
            secondary = Color(0xFFA16207), onSecondary = Color.White, secondaryContainer = Color(0xFFF9EAC4), onSecondaryContainer = Color(0xFF3B2100),
            text = Color(0xFF132318), textMuted = Color(0xFF47604E), border = Color(0xFF8FA87C), outline = Color(0xFF627E52),
            successAccent = Color(0xFF15803D)
        ),
        dark = PaletteColors(
            bg = Color(0xFF0B1510), surfaceCard = Color(0xFF13241A), surfaceAlt = Color(0xFF1B3325), surfaceHigh = Color(0xFF254532),
            accent = Color(0xFF4ADE80), onAccent = Color(0xFF052E16), accentContainer = Color(0xFF164D2A), onAccentContainer = Color(0xFFCCFAD9),
            secondary = Color(0xFFFACC15), onSecondary = Color(0xFF3B2D00), secondaryContainer = Color(0xFF544106), onSecondaryContainer = Color(0xFFFEF0B0),
            text = Color(0xFFECFDF5), textMuted = Color(0xFF9EC9B3), border = Color(0xFF33593D), outline = Color(0xFF568A65),
            successAccent = Color(0xFF4ADE80)
        )
    )

    val SELVA_ANCESTRAL = BestiaryThemePalette(
        id = "selva_ancestral",
        name = "Selva Ancestral",
        description = "Jade talhado, templos musgosos e ouro solar.",
        group = ThemeGroup.BIOMAS,
        fontTrio = ThemeFontTrio.SELVA,
        frameStyle = FrameStyle.STEPPED,
        acEmblemStyle = AcEmblemStyle.TOWER_SHIELD,
        crMedallionStyle = CrMedallionStyle.SUN_DISC,
        dividerStyle = DividerStyle.STEPPED_BAR,
        light = PaletteColors(
            bg = Color(0xFFF1F3E6), surfaceCard = Color(0xFFFAFBF2), surfaceAlt = Color(0xFFE3E7CF), surfaceHigh = Color(0xFFD6DCBB),
            accent = Color(0xFF115E59), onAccent = Color.White, accentContainer = Color(0xFFCCEDE8), onAccentContainer = Color(0xFF042B28),
            secondary = Color(0xFFB45309), onSecondary = Color.White, secondaryContainer = Color(0xFFFBE5C2), onSecondaryContainer = Color(0xFF3D1A00),
            text = Color(0xFF171F14), textMuted = Color(0xFF4E5B48), border = Color(0xFF93A373), outline = Color(0xFF6B7B4D),
            successAccent = Color(0xFF166534)
        ),
        dark = PaletteColors(
            bg = Color(0xFF0D150D), surfaceCard = Color(0xFF162315), surfaceAlt = Color(0xFF1F311E), surfaceHigh = Color(0xFF2B4229),
            accent = Color(0xFF2DD4BF), onAccent = Color(0xFF042F2E), accentContainer = Color(0xFF114B47), onAccentContainer = Color(0xFFCCFBF1),
            secondary = Color(0xFFF59E0B), onSecondary = Color(0xFF3D2100), secondaryContainer = Color(0xFF5A3405), onSecondaryContainer = Color(0xFFFDE6A8),
            text = Color(0xFFF0F7EC), textMuted = Color(0xFFB0C4A9), border = Color(0xFF385232), outline = Color(0xFF5E8055),
            successAccent = Color(0xFF86EFAC)
        )
    )

    val DESERTO_RUINAS = BestiaryThemePalette(
        id = "deserto_ruinas",
        name = "Deserto & Ruínas",
        description = "Arenito dourado, sol em eclipse e turquesa.",
        group = ThemeGroup.BIOMAS,
        fontTrio = ThemeFontTrio.DESERTO,
        frameStyle = FrameStyle.STEPPED,
        acEmblemStyle = AcEmblemStyle.HERALDIC,
        crMedallionStyle = CrMedallionStyle.OCTAGON,
        dividerStyle = DividerStyle.STEPPED_BAR,
        light = PaletteColors(
            bg = Color(0xFFF8F0E1), surfaceCard = Color(0xFFFFFBF2), surfaceAlt = Color(0xFFEEE0C7), surfaceHigh = Color(0xFFE4D1AF),
            accent = Color(0xFFB45309), onAccent = Color.White, accentContainer = Color(0xFFFCE6C4), onAccentContainer = Color(0xFF401B00),
            secondary = Color(0xFF0F766E), onSecondary = Color.White, secondaryContainer = Color(0xFFCCEEE9), onSecondaryContainer = Color(0xFF052E2B),
            text = Color(0xFF291C10), textMuted = Color(0xFF6B533B), border = Color(0xFFD8BF96), outline = Color(0xFF9C8156),
            successAccent = Color(0xFF0F766E)
        ),
        dark = PaletteColors(
            bg = Color(0xFF18120B), surfaceCard = Color(0xFF261C11), surfaceAlt = Color(0xFF332617), surfaceHigh = Color(0xFF42321F),
            accent = Color(0xFFF59E0B), onAccent = Color(0xFF3D1F00), accentContainer = Color(0xFF5E3405), onAccentContainer = Color(0xFFFFE5B0),
            secondary = Color(0xFF2DD4BF), onSecondary = Color(0xFF042F2E), secondaryContainer = Color(0xFF104944), onSecondaryContainer = Color(0xFFCCFBF1),
            text = Color(0xFFFBF3E4), textMuted = Color(0xFFD1BFA1), border = Color(0xFF594225), outline = Color(0xFF947247),
            successAccent = Color(0xFF5EEAD4)
        )
    )

    val UNDERDARK = BestiaryThemePalette(
        id = "underdark",
        name = "Subterrâneo / Underdark",
        description = "Lavanda escura, cristais violeta e esporos ciano.",
        group = ThemeGroup.BIOMAS,
        fontTrio = ThemeFontTrio.UNDERDARK,
        frameStyle = FrameStyle.CRYSTAL,
        acEmblemStyle = AcEmblemStyle.CRYSTAL,
        crMedallionStyle = CrMedallionStyle.HEX_STAR,
        dividerStyle = DividerStyle.CRYSTAL_FILAMENT,
        light = PaletteColors(
            bg = Color(0xFFEDEAF3), surfaceCard = Color(0xFFF7F5FB), surfaceAlt = Color(0xFFE0DAEB), surfaceHigh = Color(0xFFD2C9E3),
            accent = Color(0xFF5B21B6), onAccent = Color.White, accentContainer = Color(0xFFE4D8FC), onAccentContainer = Color(0xFF230852),
            secondary = Color(0xFF0891B2), onSecondary = Color.White, secondaryContainer = Color(0xFFCDEFF7), onSecondaryContainer = Color(0xFF03303D),
            text = Color(0xFF1A1526), textMuted = Color(0xFF554A6E), border = Color(0xFFB4A9CC), outline = Color(0xFF7B6E99),
            successAccent = Color(0xFF0E7490)
        ),
        dark = PaletteColors(
            bg = Color(0xFF0C0A14), surfaceCard = Color(0xFF161224), surfaceAlt = Color(0xFF201A34), surfaceHigh = Color(0xFF2C2447),
            accent = Color(0xFFA78BFA), onAccent = Color(0xFF240F5C), accentContainer = Color(0xFF3E267A), onAccentContainer = Color(0xFFEDE9FE),
            secondary = Color(0xFF22D3EE), onSecondary = Color(0xFF04303B), secondaryContainer = Color(0xFF0E4D5C), onSecondaryContainer = Color(0xFFCFFAFE),
            text = Color(0xFFF2EFFB), textMuted = Color(0xFFBDB3D9), border = Color(0xFF3D315C), outline = Color(0xFF6B5994),
            successAccent = Color(0xFF67E8F9)
        )
    )

    val GELEIRA_TUNDRA = BestiaryThemePalette(
        id = "geleira_tundra",
        name = "Geleira & Tundra",
        description = "Cristais de gelo, prata ártica e azul polar.",
        group = ThemeGroup.ELEMENTAIS,
        fontTrio = ThemeFontTrio.GLACIAL,
        frameStyle = FrameStyle.CRYSTAL,
        acEmblemStyle = AcEmblemStyle.CRYSTAL,
        crMedallionStyle = CrMedallionStyle.HEX_STAR,
        dividerStyle = DividerStyle.SNOWFLAKE,
        light = PaletteColors(
            bg = Color(0xFFECF4FA), surfaceCard = Color(0xFFF8FCFF), surfaceAlt = Color(0xFFDAE9F5), surfaceHigh = Color(0xFFC9DFEE),
            accent = Color(0xFF0369A1), onAccent = Color.White, accentContainer = Color(0xFFCFE9FA), onAccentContainer = Color(0xFF032940),
            secondary = Color(0xFF475569), onSecondary = Color.White, secondaryContainer = Color(0xFFDFE6EE), onSecondaryContainer = Color(0xFF17202C),
            text = Color(0xFF0F1F2E), textMuted = Color(0xFF465F75), border = Color(0xFF9FC2DE), outline = Color(0xFF6791B3),
            successAccent = Color(0xFF0F766E)
        ),
        dark = PaletteColors(
            bg = Color(0xFF09131C), surfaceCard = Color(0xFF10202E), surfaceAlt = Color(0xFF182E42), surfaceHigh = Color(0xFF213F59),
            accent = Color(0xFF38BDF8), onAccent = Color(0xFF042D45), accentContainer = Color(0xFF0E4A6B), onAccentContainer = Color(0xFFE0F2FE),
            secondary = Color(0xFF94A3B8), onSecondary = Color(0xFF1A2430), secondaryContainer = Color(0xFF2A3B4F), onSecondaryContainer = Color(0xFFE2E8F0),
            text = Color(0xFFEEF7FD), textMuted = Color(0xFFA9C2D6), border = Color(0xFF284A66), outline = Color(0xFF4D7BA1),
            successAccent = Color(0xFF67E8F9)
        )
    )

    val VULCANICO_ELEMENTAL = BestiaryThemePalette(
        id = "vulcanico_elemental",
        name = "Vulcânico & Elemental",
        description = "Basalto escuro, veias de magma e brasa âmbar.",
        group = ThemeGroup.ELEMENTAIS,
        fontTrio = ThemeFontTrio.VULCANICO,
        frameStyle = FrameStyle.CHAMFERED,
        acEmblemStyle = AcEmblemStyle.INFERNAL,
        crMedallionStyle = CrMedallionStyle.DRAGON_DIAMOND,
        dividerStyle = DividerStyle.FLAME_RIDGE,
        light = PaletteColors(
            bg = Color(0xFFF9EFE8), surfaceCard = Color(0xFFFFF8F2), surfaceAlt = Color(0xFFF1DDD0), surfaceHigh = Color(0xFFE8CCB9),
            accent = Color(0xFFC2410C), onAccent = Color.White, accentContainer = Color(0xFFFDE0D0), onAccentContainer = Color(0xFF461300),
            secondary = Color(0xFFB45309), onSecondary = Color.White, secondaryContainer = Color(0xFFFEECC2), onSecondaryContainer = Color(0xFF422000),
            text = Color(0xFF24130B), textMuted = Color(0xFF694839), border = Color(0xFFDDA988), outline = Color(0xFFA36D4B),
            successAccent = Color(0xFF226341)
        ),
        dark = PaletteColors(
            bg = Color(0xFF160C08), surfaceCard = Color(0xFF26140D), surfaceAlt = Color(0xFF351D13), surfaceHigh = Color(0xFF46271A),
            accent = Color(0xFFFB923C), onAccent = Color(0xFF431600), accentContainer = Color(0xFF6A2B0D), onAccentContainer = Color(0xFFFFE5D0),
            secondary = Color(0xFFFDE047), onSecondary = Color(0xFF3C2F00), secondaryContainer = Color(0xFF5A4505), onSecondaryContainer = Color(0xFFFEF9C3),
            text = Color(0xFFFFF1E6), textMuted = Color(0xFFD6B4A1), border = Color(0xFF5E2F1B), outline = Color(0xFF9C5B3E),
            successAccent = Color(0xFF86EFAC)
        )
    )

    val MARES_ABISSAL = BestiaryThemePalette(
        id = "mares_abissal",
        name = "Mares & Abissal",
        description = "Espuma salina, corais e profundezas azul-petróleo.",
        group = ThemeGroup.ELEMENTAIS,
        fontTrio = ThemeFontTrio.MARES,
        frameStyle = FrameStyle.CELESTIAL_ARC,
        acEmblemStyle = AcEmblemStyle.WAVE_CREST,
        crMedallionStyle = CrMedallionStyle.CIRCLE_STAMP,
        dividerStyle = DividerStyle.WAVE,
        light = PaletteColors(
            bg = Color(0xFFE9F3F5), surfaceCard = Color(0xFFF5FBFC), surfaceAlt = Color(0xFFD4E8EC), surfaceHigh = Color(0xFFC1DCE1),
            accent = Color(0xFF0F766E), onAccent = Color.White, accentContainer = Color(0xFFCCEEEA), onAccentContainer = Color(0xFF042D2A),
            secondary = Color(0xFF1D4ED8), onSecondary = Color.White, secondaryContainer = Color(0xFFD6E4FF), onSecondaryContainer = Color(0xFF082061),
            text = Color(0xFF0D2026), textMuted = Color(0xFF40606A), border = Color(0xFF95BFC7), outline = Color(0xFF5F8F99),
            successAccent = Color(0xFF0F766E)
        ),
        dark = PaletteColors(
            bg = Color(0xFF071418), surfaceCard = Color(0xFF0E2329), surfaceAlt = Color(0xFF16323B), surfaceHigh = Color(0xFF1F4551),
            accent = Color(0xFF2DD4BF), onAccent = Color(0xFF042F2E), accentContainer = Color(0xFF0F4C46), onAccentContainer = Color(0xFFCCFBF1),
            secondary = Color(0xFF60A5FA), onSecondary = Color(0xFF0A2454), secondaryContainer = Color(0xFF163975), onSecondaryContainer = Color(0xFFDBEAFE),
            text = Color(0xFFE8F8FA), textMuted = Color(0xFF9DC2C9), border = Color(0xFF1F4A54), outline = Color(0xFF457E8B),
            successAccent = Color(0xFF5EEAD4)
        )
    )

    val PANTANO_NECROMANCIA = BestiaryThemePalette(
        id = "pantano_necromancia",
        name = "Pântano & Necromancia",
        description = "Musgo espectral, névoa tóxica e magia profana.",
        group = ThemeGroup.SOMBRIO,
        fontTrio = ThemeFontTrio.PANTANO,
        frameStyle = FrameStyle.BOTANICAL,
        acEmblemStyle = AcEmblemStyle.GOTHIC,
        crMedallionStyle = CrMedallionStyle.WAX_SEAL,
        dividerStyle = DividerStyle.BONE_BRANCH,
        light = PaletteColors(
            bg = Color(0xFFEEF1E6), surfaceCard = Color(0xFFF7F9F2), surfaceAlt = Color(0xFFDFE5D2), surfaceHigh = Color(0xFFD0D9BF),
            accent = Color(0xFF4D7C0F), onAccent = Color.White, accentContainer = Color(0xFFDFEECC), onAccentContainer = Color(0xFF1B2E03),
            secondary = Color(0xFF581C87), onSecondary = Color.White, secondaryContainer = Color(0xFFEADCF6), onSecondaryContainer = Color(0xFF270742),
            text = Color(0xFF1A1F14), textMuted = Color(0xFF4E5743), border = Color(0xFFA6B38B), outline = Color(0xFF728057),
            successAccent = Color(0xFF3F6212)
        ),
        dark = PaletteColors(
            bg = Color(0xFF0D110A), surfaceCard = Color(0xFF171E12), surfaceAlt = Color(0xFF222C1A), surfaceHigh = Color(0xFF2E3C23),
            accent = Color(0xFFA3E635), onAccent = Color(0xFF213600), accentContainer = Color(0xFF38540D), onAccentContainer = Color(0xFFECFCCB),
            secondary = Color(0xFFC084FC), onSecondary = Color(0xFF320E52), secondaryContainer = Color(0xFF4F1D7A), onSecondaryContainer = Color(0xFFF3E8FF),
            text = Color(0xFFEEF3E6), textMuted = Color(0xFFB4C2A5), border = Color(0xFF3B4D28), outline = Color(0xFF67804A),
            successAccent = Color(0xFFA3E635)
        )
    )

    val HORROR_GOTICO = BestiaryThemePalette(
        id = "horror_gotico",
        name = "Horror Gótico",
        description = "Ferro forjado, rosas secas e vinho sombrio.",
        group = ThemeGroup.SOMBRIO,
        fontTrio = ThemeFontTrio.GOTICO,
        frameStyle = FrameStyle.GOTHIC_ARCH,
        acEmblemStyle = AcEmblemStyle.GOTHIC,
        crMedallionStyle = CrMedallionStyle.WAX_SEAL,
        dividerStyle = DividerStyle.GOTHIC_GATE,
        light = PaletteColors(
            bg = Color(0xFFF2EAEB), surfaceCard = Color(0xFFFBF5F6), surfaceAlt = Color(0xFFE5D7D9), surfaceHigh = Color(0xFFD8C5C8),
            accent = Color(0xFF881337), onAccent = Color.White, accentContainer = Color(0xFFF6D6DF), onAccentContainer = Color(0xFF3A0415),
            secondary = Color(0xFF475569), onSecondary = Color.White, secondaryContainer = Color(0xFFDFE5ED), onSecondaryContainer = Color(0xFF17202C),
            text = Color(0xFF1F1215), textMuted = Color(0xFF5D464C), border = Color(0xFFC7A3AC), outline = Color(0xFF8F6B74),
            successAccent = Color(0xFF2F634B)
        ),
        dark = PaletteColors(
            bg = Color(0xFF0D0709), surfaceCard = Color(0xFF1B0F13), surfaceAlt = Color(0xFF28161C), surfaceHigh = Color(0xFF371F27),
            accent = Color(0xFFFB7185), onAccent = Color(0xFF4B0516), accentContainer = Color(0xFF6B142A), onAccentContainer = Color(0xFFFFE4E6),
            secondary = Color(0xFF94A3B8), onSecondary = Color(0xFF1B2430), secondaryContainer = Color(0xFF2E3A4B), onSecondaryContainer = Color(0xFFE2E8F0),
            text = Color(0xFFF9ECEF), textMuted = Color(0xFFCBB1B8), border = Color(0xFF4D2431), outline = Color(0xFF854C5E),
            successAccent = Color(0xFF86EFAC)
        )
    )

    val NOITE_SOMBRAS = BestiaryThemePalette(
        id = "noite_sombras",
        name = "Noite & Sombras",
        description = "Prata lunar, névoa fria e eclipse índigo.",
        group = ThemeGroup.SOMBRIO,
        fontTrio = ThemeFontTrio.SOMBRAS,
        frameStyle = FrameStyle.DOUBLE_RULE,
        acEmblemStyle = AcEmblemStyle.HERALDIC,
        crMedallionStyle = CrMedallionStyle.MOON_ECLIPSE,
        dividerStyle = DividerStyle.CRESCENT_MOON,
        light = PaletteColors(
            bg = Color(0xFFECEFF4), surfaceCard = Color(0xFFF6F8FB), surfaceAlt = Color(0xFFDDE3EC), surfaceHigh = Color(0xFFCED6E3),
            accent = Color(0xFF334155), onAccent = Color.White, accentContainer = Color(0xFFD9E1EB), onAccentContainer = Color(0xFF111827),
            secondary = Color(0xFF6366F1), onSecondary = Color.White, secondaryContainer = Color(0xFFE0E2FD), onSecondaryContainer = Color(0xFF1E1B5E),
            text = Color(0xFF111827), textMuted = Color(0xFF4A5568), border = Color(0xFFB4C0D0), outline = Color(0xFF7B899E),
            successAccent = Color(0xFF166534)
        ),
        dark = PaletteColors(
            bg = Color(0xFF090B11), surfaceCard = Color(0xFF121622), surfaceAlt = Color(0xFF1B2133), surfaceHigh = Color(0xFF252D44),
            accent = Color(0xFF94A3B8), onAccent = Color(0xFF111827), accentContainer = Color(0xFF2A3447), onAccentContainer = Color(0xFFE2E8F0),
            secondary = Color(0xFF818CF8), onSecondary = Color(0xFF16134D), secondaryContainer = Color(0xFF2D2B6E), onSecondaryContainer = Color(0xFFE0E7FF),
            text = Color(0xFFE8EDF5), textMuted = Color(0xFFA6B2C7), border = Color(0xFF2B3347), outline = Color(0xFF566380),
            successAccent = Color(0xFF6EE7B7)
        )
    )

    val INFERNAL_AVERNUS = BestiaryThemePalette(
        id = "infernal_avernus",
        name = "Infernal / Avernus",
        description = "Correntes forjadas, sangue e cinzas em brasa.",
        group = ThemeGroup.PLANOS,
        fontTrio = ThemeFontTrio.INFERNAL,
        frameStyle = FrameStyle.INFERNAL_POINT,
        acEmblemStyle = AcEmblemStyle.INFERNAL,
        crMedallionStyle = CrMedallionStyle.OCTAGON,
        dividerStyle = DividerStyle.CHAIN_SPEAR,
        light = PaletteColors(
            bg = Color(0xFFF6EBE7), surfaceCard = Color(0xFFFCF5F2), surfaceAlt = Color(0xFFEAD6CF), surfaceHigh = Color(0xFFDFC3B9),
            accent = Color(0xFF9F1239), onAccent = Color.White, accentContainer = Color(0xFFF9D5DF), onAccentContainer = Color(0xFF420416),
            secondary = Color(0xFFEA580C), onSecondary = Color.White, secondaryContainer = Color(0xFFFEE1CF), onSecondaryContainer = Color(0xFF481600),
            text = Color(0xFF23100E), textMuted = Color(0xFF63413C), border = Color(0xFFCCA299), outline = Color(0xFF94685F),
            successAccent = Color(0xFF266141)
        ),
        dark = PaletteColors(
            bg = Color(0xFF150908), surfaceCard = Color(0xFF24100E), surfaceAlt = Color(0xFF331714), surfaceHigh = Color(0xFF441F1B),
            accent = Color(0xFFF43F5E), onAccent = Color(0xFF460516), accentContainer = Color(0xFF6C1226), onAccentContainer = Color(0xFFFFE4E6),
            secondary = Color(0xFFFB923C), onSecondary = Color(0xFF431600), secondaryContainer = Color(0xFF692B0C), onSecondaryContainer = Color(0xFFFFE4CE),
            text = Color(0xFFFCECE8), textMuted = Color(0xFFD1B0A8), border = Color(0xFF592520), outline = Color(0xFF995149),
            successAccent = Color(0xFF86EFAC)
        )
    )

    val CELESTIAL_SUPERIORES = BestiaryThemePalette(
        id = "celestial_superiores",
        name = "Celestial / Planos Superiores",
        description = "Marfim luminoso, ouro sacro e azul-celeste.",
        group = ThemeGroup.PLANOS,
        fontTrio = ThemeFontTrio.CELESTIAL,
        frameStyle = FrameStyle.CELESTIAL_ARC,
        acEmblemStyle = AcEmblemStyle.WINGED,
        crMedallionStyle = CrMedallionStyle.SUN_DISC,
        dividerStyle = DividerStyle.SOLAR_RAYS,
        light = PaletteColors(
            bg = Color(0xFFFAF7EC), surfaceCard = Color(0xFFFFFDF5), surfaceAlt = Color(0xFFF2EBCE), surfaceHigh = Color(0xFFE9DEB5),
            accent = Color(0xFFA16207), onAccent = Color.White, accentContainer = Color(0xFFFAEAC0), onAccentContainer = Color(0xFF3B2000),
            secondary = Color(0xFF0284C7), onSecondary = Color.White, secondaryContainer = Color(0xFFD0EEFC), onSecondaryContainer = Color(0xFF022B42),
            text = Color(0xFF231C0B), textMuted = Color(0xFF665A3B), border = Color(0xFFD8C692), outline = Color(0xFF9C8A56),
            successAccent = Color(0xFF166534)
        ),
        dark = PaletteColors(
            bg = Color(0xFF141109), surfaceCard = Color(0xFF211C0E), surfaceAlt = Color(0xFF2E2714), surfaceHigh = Color(0xFF3D341B),
            accent = Color(0xFFFACC15), onAccent = Color(0xFF3A2D00), accentContainer = Color(0xFF574406), onAccentContainer = Color(0xFFFEF9C3),
            secondary = Color(0xFF7DD3FC), onSecondary = Color(0xFF033047), secondaryContainer = Color(0xFF0D4E6E), onSecondaryContainer = Color(0xFFE0F2FE),
            text = Color(0xFFFEF9E7), textMuted = Color(0xFFD4C9A5), border = Color(0xFF52441E), outline = Color(0xFF8C773E),
            successAccent = Color(0xFF86EFAC)
        )
    )

    val GRIMORIO_ARCANO = BestiaryThemePalette(
        id = "grimorio_arcano",
        name = "Grimório Arcano",
        description = "Índigo estelar, selos geométricos e aura celeste.",
        group = ThemeGroup.PLANOS,
        fontTrio = ThemeFontTrio.ARCANO,
        frameStyle = FrameStyle.DOUBLE_RULE,
        acEmblemStyle = AcEmblemStyle.HEX_SEAL,
        crMedallionStyle = CrMedallionStyle.OCTAGON,
        dividerStyle = DividerStyle.RUNE_EYE,
        light = PaletteColors(
            bg = Color(0xFFEFF1FA), surfaceCard = Color(0xFFF9FAFE), surfaceAlt = Color(0xFFDFE3F5), surfaceHigh = Color(0xFFCFD6EF),
            accent = Color(0xFF3730A3), onAccent = Color.White, accentContainer = Color(0xFFDADDFB), onAccentContainer = Color(0xFF130E4D),
            secondary = Color(0xFF0284C7), onSecondary = Color.White, secondaryContainer = Color(0xFFCDECFB), onSecondaryContainer = Color(0xFF022B40),
            text = Color(0xFF14172E), textMuted = Color(0xFF4B5075), border = Color(0xFFAEB6DE), outline = Color(0xFF717CB0),
            successAccent = Color(0xFF0F766E)
        ),
        dark = PaletteColors(
            bg = Color(0xFF0B0D1B), surfaceCard = Color(0xFF141930), surfaceAlt = Color(0xFF1D2445), surfaceHigh = Color(0xFF28325E),
            accent = Color(0xFF818CF8), onAccent = Color(0xFF15124D), accentContainer = Color(0xFF2B2B73), onAccentContainer = Color(0xFFE0E7FF),
            secondary = Color(0xFF38BDF8), onSecondary = Color(0xFF042D45), secondaryContainer = Color(0xFF0E496B), onSecondaryContainer = Color(0xFFE0F2FE),
            text = Color(0xFFEEF0FD), textMuted = Color(0xFFAEB6DB), border = Color(0xFF323C6E), outline = Color(0xFF5C6BA8),
            successAccent = Color(0xFF67E8F9)
        )
    )

    val ABERRANTE_ASTRAL = BestiaryThemePalette(
        id = "aberrante_astral",
        name = "Aberrante / Plano Astral",
        description = "Nebulosa teal, órbitas finas e brilho magenta.",
        group = ThemeGroup.PLANOS,
        fontTrio = ThemeFontTrio.ASTRAL,
        frameStyle = FrameStyle.ORBITAL,
        acEmblemStyle = AcEmblemStyle.HEX_SEAL,
        crMedallionStyle = CrMedallionStyle.ORBITAL,
        dividerStyle = DividerStyle.ASTRAL_ELLIPSE,
        light = PaletteColors(
            bg = Color(0xFFEEF3F7), surfaceCard = Color(0xFFF7FBFC), surfaceAlt = Color(0xFFDBE7EE), surfaceHigh = Color(0xFFC9DCE6),
            accent = Color(0xFF0D9488), onAccent = Color.White, accentContainer = Color(0xFFCCF0EC), onAccentContainer = Color(0xFF042E2A),
            secondary = Color(0xFF9333EA), onSecondary = Color.White, secondaryContainer = Color(0xFFEFDDFC), onSecondaryContainer = Color(0xFF340B5C),
            text = Color(0xFF101E24), textMuted = Color(0xFF455D66), border = Color(0xFF98BAC4), outline = Color(0xFF638A96),
            successAccent = Color(0xFF0F766E)
        ),
        dark = PaletteColors(
            bg = Color(0xFF081016), surfaceCard = Color(0xFF101E28), surfaceAlt = Color(0xFF182D3B), surfaceHigh = Color(0xFF213E52),
            accent = Color(0xFF2DD4BF), onAccent = Color(0xFF042F2E), accentContainer = Color(0xFF0E4B45), onAccentContainer = Color(0xFFCCFBF1),
            secondary = Color(0xFFD8B4FE), onSecondary = Color(0xFF381163), secondaryContainer = Color(0xFF531E8A), onSecondaryContainer = Color(0xFFF3E8FF),
            text = Color(0xFFEAF7FA), textMuted = Color(0xFFA0C2CC), border = Color(0xFF274B56), outline = Color(0xFF4E8394),
            successAccent = Color(0xFF5EEAD4)
        )
    )

    val all: List<BestiaryThemePalette> = listOf(
        LIMPO, TOMO_CLASSICO, DRAGOES_MASMORRAS, NATURALISTA,
        FLORESTA_FEERICA, SELVA_ANCESTRAL, DESERTO_RUINAS, UNDERDARK,
        GELEIRA_TUNDRA, VULCANICO_ELEMENTAL, MARES_ABISSAL,
        PANTANO_NECROMANCIA, HORROR_GOTICO, NOITE_SOMBRAS,
        INFERNAL_AVERNUS, CELESTIAL_SUPERIORES, GRIMORIO_ARCANO, ABERRANTE_ASTRAL
    )

    val byGroup: Map<ThemeGroup, List<BestiaryThemePalette>> = all.groupBy { it.group }

    fun findById(id: String?): BestiaryThemePalette =
        all.firstOrNull { it.id == id } ?: TOMO_CLASSICO
}
