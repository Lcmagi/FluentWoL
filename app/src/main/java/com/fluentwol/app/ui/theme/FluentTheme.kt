package com.fluentwol.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.fluentwol.app.model.AppColorScheme
import com.fluentwol.app.model.AppLanguage
import com.fluentwol.app.model.AppThemeMode
import com.fluentwol.app.ui.i18n.LocalAppStrings
import com.fluentwol.app.ui.i18n.appStringsFor

/**
 * Fluent 2 Luminous Acrylic (Light) & Sculpted Obsidian Mica (Dark) design token palette.
 * Supports 6 curated color schemes seamlessly across Light, Dark, and System modes.
 */
@Immutable
data class FluentPalette(
    val isDark: Boolean,
    // Soft pastel / obsidian silk backdrop
    val silkBase: Color,
    val silkMint: Color,
    val silkSky: Color,
    val silkPeriwinkle: Color,
    val silkLilac: Color,
    val silkVeil: Color,
    // Frosted glass navigation bars & shells
    val glassPrimary: Color,
    val glassSecondary: Color,
    val glassFooter: Color,
    val glassRim: Color,
    val glassDivider: Color,
    // Floating elevated cards & recessed inner panels
    val cardFloating: Color,
    val cardSubtle: Color,
    val cardRim: Color,
    val shadowAmbient: Color,
    val shadowKey: Color,
    // Typography
    val foreground1: Color,
    val foreground2: Color,
    val foreground3: Color,
    val foregroundOnColor: Color,
    // Brand & Accent
    val brandStart: Color,
    val brandEnd: Color,
    val brandTint: Color,
    val brandText: Color,
    val brandStroke: Color,
    // Semantic Status
    val successFg: Color,
    val successBg: Color,
    val warningFg: Color,
    val warningBg: Color,
    val dangerFg: Color,
    val dangerBg: Color
)

/** Preview dual-tone swatch colors for each scheme in Settings. */
fun colorSchemeSwatch(scheme: AppColorScheme, isDark: Boolean): Pair<Color, Color> = when (scheme) {
    AppColorScheme.FLUENT_AZURE -> if (isDark) Color(0xFF60B8FF) to Color(0xFF2589F5) else Color(0xFF2A9DF4) to Color(0xFF0078D4)
    AppColorScheme.EMERALD_MIST -> if (isDark) Color(0xFF4ADEA8) to Color(0xFF10B981) else Color(0xFF14B88A) to Color(0xFF0D8A6A)
    AppColorScheme.IRIS_VIOLET -> if (isDark) Color(0xFFA78BFA) to Color(0xFF7C6CF6) else Color(0xFF8170F2) to Color(0xFF5B4CD6)
    AppColorScheme.AMBER_GOLD -> if (isDark) Color(0xFFFBBF64) to Color(0xFFE68A2E) else Color(0xFFEA8A32) to Color(0xFFC45F12)
    AppColorScheme.ROSE_QUARTZ -> if (isDark) Color(0xFFF4729E) to Color(0xFFE04D82) else Color(0xFFE35A88) to Color(0xFFBE3464)
    AppColorScheme.SLATE_MONO -> if (isDark) Color(0xFFE2E8F0) to Color(0xFF94A3B8) else Color(0xFF64748B) to Color(0xFF334155)
}

private fun lightPaletteFor(scheme: AppColorScheme): FluentPalette {
    val base = FluentPalette(
        isDark = false,
        silkBase = Color(0xFFEDF4FF),
        silkMint = Color(0xFF9CEEE6),
        silkSky = Color(0xFF95C9FF),
        silkPeriwinkle = Color(0xFFB0BEFF),
        silkLilac = Color(0xFFDDB5F7),
        silkVeil = Color(0x38FFFFFF),
        glassPrimary = Color(0xF2FAFBFC),
        glassSecondary = Color(0xD9F0F4FA),
        glassFooter = Color(0xE0EEF3FA),
        glassRim = Color(0xEBFFFFFF),
        glassDivider = Color(0x18000000),
        cardFloating = Color(0xFFFFFFFF),
        cardSubtle = Color(0xFFF5F7FA),
        cardRim = Color(0x12000000),
        shadowAmbient = Color(0x1E000000),
        shadowKey = Color(0x24000000),
        foreground1 = Color(0xFF1A2742),
        foreground2 = Color(0xFF566887),
        foreground3 = Color(0xFF7F90AD),
        foregroundOnColor = Color(0xFFFFFFFF),
        brandStart = Color(0xFF2A9DF4),
        brandEnd = Color(0xFF0078D4),
        brandTint = Color(0xFFE6F3FF),
        brandText = Color(0xFF0067C0),
        brandStroke = Color(0xFF6BB7FA),
        successFg = Color(0xFF0F7B45),
        successBg = Color(0xFFE3F7EC),
        warningFg = Color(0xFFC8640A),
        warningBg = Color(0xFFFFF2E2),
        dangerFg = Color(0xFFC42B1C),
        dangerBg = Color(0xFFFDECEC)
    )

    return when (scheme) {
        AppColorScheme.FLUENT_AZURE -> base

        AppColorScheme.EMERALD_MIST -> base.copy(
            silkBase = Color(0xFFECF8F4),
            silkMint = Color(0xFF8BEAD0),
            silkSky = Color(0xFFA7E3F5),
            silkPeriwinkle = Color(0xFFB3E8D8),
            silkLilac = Color(0xFFC8EBD6),
            cardSubtle = Color(0xFFF3F8F6),
            foreground1 = Color(0xFF142B27),
            foreground2 = Color(0xFF4A6B64),
            foreground3 = Color(0xFF78968F),
            brandStart = Color(0xFF14B88A),
            brandEnd = Color(0xFF0D8A6A),
            brandTint = Color(0xFFE0F7EF),
            brandText = Color(0xFF097358),
            brandStroke = Color(0xFF52CCA8)
        )

        AppColorScheme.IRIS_VIOLET -> base.copy(
            silkBase = Color(0xFFF2F0FF),
            silkMint = Color(0xFFC7D2FE),
            silkSky = Color(0xFFB4C6FF),
            silkPeriwinkle = Color(0xFFC4B5FD),
            silkLilac = Color(0xFFE4B8FF),
            cardSubtle = Color(0xFFF6F5FB),
            foreground1 = Color(0xFF201D3D),
            foreground2 = Color(0xFF5A567C),
            foreground3 = Color(0xFF8682A6),
            brandStart = Color(0xFF8170F2),
            brandEnd = Color(0xFF5B4CD6),
            brandTint = Color(0xFFEDEAFE),
            brandText = Color(0xFF4F40C4),
            brandStroke = Color(0xFF9F92F7)
        )

        AppColorScheme.AMBER_GOLD -> base.copy(
            silkBase = Color(0xFFFFF6EE),
            silkMint = Color(0xFFFDE2B8),
            silkSky = Color(0xFFFED2B2),
            silkPeriwinkle = Color(0xFFFBCFA7),
            silkLilac = Color(0xFFF8D2DC),
            cardSubtle = Color(0xFFFAF6F2),
            foreground1 = Color(0xFF2E1E12),
            foreground2 = Color(0xFF6E5746),
            foreground3 = Color(0xFF9B8370),
            brandStart = Color(0xFFEA8A32),
            brandEnd = Color(0xFFC45F12),
            brandTint = Color(0xFFFFEFE0),
            brandText = Color(0xFFB3530C),
            brandStroke = Color(0xFFF2AA6B)
        )

        AppColorScheme.ROSE_QUARTZ -> base.copy(
            silkBase = Color(0xFFFFF1F6),
            silkMint = Color(0xFFFAC7DD),
            silkSky = Color(0xFFE3C8FF),
            silkPeriwinkle = Color(0xFFFBC4D8),
            silkLilac = Color(0xFFF2B8E6),
            cardSubtle = Color(0xFFFAF4F7),
            foreground1 = Color(0xFF331824),
            foreground2 = Color(0xFF735060),
            foreground3 = Color(0xFF9E7B8B),
            brandStart = Color(0xFFE35A88),
            brandEnd = Color(0xFFBE3464),
            brandTint = Color(0xFFFEE8F0),
            brandText = Color(0xFFA82956),
            brandStroke = Color(0xFFEC84A8)
        )

        AppColorScheme.SLATE_MONO -> base.copy(
            silkBase = Color(0xFFF1F3F6),
            silkMint = Color(0xFFDDE3EC),
            silkSky = Color(0xFFD5DCE7),
            silkPeriwinkle = Color(0xFFDEE2EA),
            silkLilac = Color(0xFFE5E7EE),
            silkVeil = Color(0x45FFFFFF),
            cardSubtle = Color(0xFFF4F5F7),
            foreground1 = Color(0xFF181C24),
            foreground2 = Color(0xFF525A69),
            foreground3 = Color(0xFF818A99),
            brandStart = Color(0xFF556377),
            brandEnd = Color(0xFF2F3A4B),
            brandTint = Color(0xFFE9EDF3),
            brandText = Color(0xFF253041),
            brandStroke = Color(0xFF8C99AC)
        )
    }
}

/**
 * Refined Sculpted Obsidian Dark Mica:
 * True neutral charcoal-obsidian base (#0A0D12) with subtle tinted ambient silk depth,
 * crisp multi-tier surface luminance (#11151D recessed -> #181C25 elevated card),
 * and refined specular glass hairline rims (#1CFFFFFF / #26FFFFFF).
 */
private fun darkPaletteFor(scheme: AppColorScheme): FluentPalette {
    val base = FluentPalette(
        isDark = true,
        silkBase = Color(0xFF0A0D12),
        silkMint = Color(0xFF10323C),
        silkSky = Color(0xFF122C54),
        silkPeriwinkle = Color(0xFF1F2248),
        silkLilac = Color(0xFF2D1B42),
        silkVeil = Color(0x5207090E),
        glassPrimary = Color(0xEB151922),
        glassSecondary = Color(0xE011151E),
        glassFooter = Color(0xE6131720),
        glassRim = Color(0x26FFFFFF),
        glassDivider = Color(0x18FFFFFF),
        cardFloating = Color(0xFF181C25),
        cardSubtle = Color(0xFF11151D),
        cardRim = Color(0x1CFFFFFF),
        shadowAmbient = Color(0x66000000),
        shadowKey = Color(0x8C000000),
        foreground1 = Color(0xFFF4F6FA),
        foreground2 = Color(0xFFA9B4C7),
        foreground3 = Color(0xFF76839A),
        foregroundOnColor = Color(0xFFFFFFFF),
        brandStart = Color(0xFF60B8FF),
        brandEnd = Color(0xFF2689F5),
        brandTint = Color(0x2E389BFF),
        brandText = Color(0xFF7AC8FF),
        brandStroke = Color(0xFF4CA8FF),
        successFg = Color(0xFF4ADE80),
        successBg = Color(0x224ADE80),
        warningFg = Color(0xFFFBBF64),
        warningBg = Color(0x24FBBF64),
        dangerFg = Color(0xFFFB7185),
        dangerBg = Color(0x24FB7185)
    )

    return when (scheme) {
        AppColorScheme.FLUENT_AZURE -> base

        AppColorScheme.EMERALD_MIST -> base.copy(
            silkBase = Color(0xFF090E0D),
            silkMint = Color(0xFF0E3B31),
            silkSky = Color(0xFF0E3440),
            silkPeriwinkle = Color(0xFF13332C),
            silkLilac = Color(0xFF1B3429),
            glassPrimary = Color(0xEB131A19),
            cardFloating = Color(0xFF161E1D),
            cardSubtle = Color(0xFF101615),
            brandStart = Color(0xFF4ADEA8),
            brandEnd = Color(0xFF10B981),
            brandTint = Color(0x2B10B981),
            brandText = Color(0xFF5EEAD4),
            brandStroke = Color(0xFF34D399)
        )

        AppColorScheme.IRIS_VIOLET -> base.copy(
            silkBase = Color(0xFF0B0A13),
            silkMint = Color(0xFF1D224A),
            silkSky = Color(0xFF211E54),
            silkPeriwinkle = Color(0xFF2B1F5C),
            silkLilac = Color(0xFF3A1C52),
            glassPrimary = Color(0xEB161522),
            cardFloating = Color(0xFF1A1926),
            cardSubtle = Color(0xFF12111C),
            brandStart = Color(0xFFA78BFA),
            brandEnd = Color(0xFF7C6CF6),
            brandTint = Color(0x2E8B5CF6),
            brandText = Color(0xFFC4B5FD),
            brandStroke = Color(0xFFA78BFA)
        )

        AppColorScheme.AMBER_GOLD -> base.copy(
            silkBase = Color(0xFF0F0C09),
            silkMint = Color(0xFF3D2812),
            silkSky = Color(0xFF422312),
            silkPeriwinkle = Color(0xFF382414),
            silkLilac = Color(0xFF3C1C22),
            glassPrimary = Color(0xEB1C1713),
            cardFloating = Color(0xFF201B16),
            cardSubtle = Color(0xFF171310),
            foregroundOnColor = Color(0xFF1A1108),
            brandStart = Color(0xFFFCD377),
            brandEnd = Color(0xFFF09638),
            brandTint = Color(0x2CF59E0B),
            brandText = Color(0xFFFDC66F),
            brandStroke = Color(0xFFF5A94C)
        )

        AppColorScheme.ROSE_QUARTZ -> base.copy(
            silkBase = Color(0xFF100A0D),
            silkMint = Color(0xFF421A2D),
            silkSky = Color(0xFF301B44),
            silkPeriwinkle = Color(0xFF441C34),
            silkLilac = Color(0xFF3E183C),
            glassPrimary = Color(0xEB1D151A),
            cardFloating = Color(0xFF21181E),
            cardSubtle = Color(0xFF181115),
            brandStart = Color(0xFFF4729E),
            brandEnd = Color(0xFFE04D82),
            brandTint = Color(0x2CF43F5E),
            brandText = Color(0xFFF9A8C6),
            brandStroke = Color(0xFFF4729E)
        )

        AppColorScheme.SLATE_MONO -> base.copy(
            silkBase = Color(0xFF0A0B0E),
            silkMint = Color(0xFF1F232C),
            silkSky = Color(0xFF232833),
            silkPeriwinkle = Color(0xFF1C2029),
            silkLilac = Color(0xFF242731),
            silkVeil = Color(0x5808090B),
            glassPrimary = Color(0xEB16181E),
            cardFloating = Color(0xFF1A1D24),
            cardSubtle = Color(0xFF12141A),
            foregroundOnColor = Color(0xFF0E1117),
            brandStart = Color(0xFFE5EAF2),
            brandEnd = Color(0xFFCBD5E1),
            brandTint = Color(0x26E2E8F0),
            brandText = Color(0xFFE2E8F0),
            brandStroke = Color(0xFF94A3B8)
        )
    }
}

val LocalFluentColors = staticCompositionLocalOf { lightPaletteFor(AppColorScheme.FLUENT_AZURE) }

private val FluentTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 25.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun FluentWoLTheme(
    themeMode: AppThemeMode,
    colorScheme: AppColorScheme = AppColorScheme.FLUENT_AZURE,
    language: AppLanguage = AppLanguage.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        AppThemeMode.DARK_MICA -> true
        AppThemeMode.LIGHT_MICA -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val fluent = if (useDark) darkPaletteFor(colorScheme) else lightPaletteFor(colorScheme)
    val strings = appStringsFor(language)
    val m3Colors = if (useDark) {
        darkColorScheme(
            primary = fluent.brandEnd,
            onPrimary = fluent.foregroundOnColor,
            surface = fluent.cardFloating,
            onSurface = fluent.foreground1,
            background = fluent.silkBase,
            onBackground = fluent.foreground1
        )
    } else {
        lightColorScheme(
            primary = fluent.brandEnd,
            onPrimary = fluent.foregroundOnColor,
            surface = fluent.cardFloating,
            onSurface = fluent.foreground1,
            background = fluent.silkBase,
            onBackground = fluent.foreground1
        )
    }

    CompositionLocalProvider(
        LocalFluentColors provides fluent,
        LocalAppStrings provides strings
    ) {
        MaterialTheme(
            colorScheme = m3Colors,
            typography = FluentTypography,
            content = content
        )
    }
}
