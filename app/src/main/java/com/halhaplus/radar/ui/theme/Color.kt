package com.halhaplus.radar.ui.theme

import androidx.compose.ui.graphics.Color

enum class AppThemeStyle(
    val key: String,
    val label: String,
    val shortLabel: String,
    val subtitle: String,
    val isDark: Boolean,
    val previewAccent: Color,
    val previewBg: Color
) {
    SILVER_VIOLET(
        key = "silver-violet",
        label = "الفضي البنفسجي الزجاجي",
        shortLabel = "فضي بنفسجي",
        subtitle = "زجاج سائل فضي مع أزرار كبسولية بنفسجية متوهجة",
        isDark = false,
        previewAccent = Color(0xFF7C3AED),
        previewBg = Color(0xFFE6EBF5)
    ),
    GOLD_NEON(
        key = "gold-neon",
        label = "النيون الذهبي الفاخر",
        shortLabel = "نيون ذهبي",
        subtitle = "أوبسيديان داكن مع توهج ذهبي فاخر",
        isDark = true,
        previewAccent = Color(0xFFF5B942),
        previewBg = Color(0xFF08090C)
    ),
    SAGE_GLASS(
        key = "sage-glass",
        label = "الزجاج الضبابي الفاتح",
        shortLabel = "زجاج فاتح",
        subtitle = "تدرج أخضر مريمي ناعم مع بطاقات زجاجية",
        isDark = false,
        previewAccent = Color(0xFF0C3B38),
        previewBg = Color(0xFFDCE7E4)
    ),
    ICY_CYBER(
        key = "icy-cyber",
        label = "الأزرق الجليدي النيوني",
        shortLabel = "أزرق جليدي",
        subtitle = "لؤلؤي فاتح مع سيان كهربائي وكحلي",
        isDark = false,
        previewAccent = Color(0xFF00A8FF),
        previewBg = Color(0xFFEEF4FC)
    ),
    TACTILE_DARK(
        key = "tactile-dark",
        label = "الداكن الأزرق الناعم",
        shortLabel = "داكن أزرق",
        subtitle = "أزرق ليلي عميق مع لمسات نيون زرقاء",
        isDark = true,
        previewAccent = Color(0xFF0A84FF),
        previewBg = Color(0xFF0B1019)
    );

    fun next(): AppThemeStyle {
        val list = entries
        return list[(ordinal + 1) % list.size]
    }

    companion object {
        fun fromKey(key: String?): AppThemeStyle =
            entries.firstOrNull { it.key == key } ?: SILVER_VIOLET
    }
}

data class RadarThemePalette(
    val style: AppThemeStyle,
    val isDark: Boolean,
    val appBg: Color,
    val bgGlowTop: Color,
    val bgGlowBottom: Color,
    val bgGradientEnd: Color,
    val surface: Color,
    val surfaceSolid: Color,
    val surfaceElevated: Color,
    val surfaceBorder: Color,
    val surfaceBorderSubtle: Color,
    val glassHighlight: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accent: Color,
    val accent2: Color,
    val accentContrast: Color,
    val accentSoft: Color,
    val success: Color,
    val successSoft: Color,
    val danger: Color,
    val dangerSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val navBg: Color,
    val navBorder: Color,
    val navActiveBg: Color,
    val navActiveText: Color,
    val navInactiveText: Color,
    val inputBg: Color
)

val WhatsAppGreen = Color(0xFF25D366)
val TelegramBlue = Color(0xFF229ED9)

val SilverVioletPalette = RadarThemePalette(
    style = AppThemeStyle.SILVER_VIOLET,
    isDark = false,
    appBg = Color(0xFFE9EDF6),
    bgGlowTop = Color(0x408B5CF6),
    bgGlowBottom = Color(0x3338BDF8),
    bgGradientEnd = Color(0xFFD5DCEE),
    surface = Color(0xC7FFFFFF),
    surfaceSolid = Color(0xFFF3F5FB),
    surfaceElevated = Color(0xEBFFFFFF),
    surfaceBorder = Color(0x668B5CF6),
    surfaceBorderSubtle = Color(0x264C1D95),
    glassHighlight = Color(0xE6FFFFFF),
    textPrimary = Color(0xFF1A1635),
    textSecondary = Color(0xFF4F4B73),
    textMuted = Color(0xFF7B779E),
    accent = Color(0xFF7C3AED),
    accent2 = Color(0xFF6366F1),
    accentContrast = Color(0xFFFFFFFF),
    accentSoft = Color(0x217C3AED),
    success = Color(0xFF059669),
    successSoft = Color(0x21059669),
    danger = Color(0xFFE11D48),
    dangerSoft = Color(0x21E11D48),
    warning = Color(0xFFD97706),
    warningSoft = Color(0x21D97706),
    navBg = Color(0xE6F6F7FC),
    navBorder = Color(0x80FFFFFF),
    navActiveBg = Color(0xFF7C3AED),
    navActiveText = Color(0xFFFFFFFF),
    navInactiveText = Color(0xFF6D6891),
    inputBg = Color(0xE6FFFFFF)
)

val GoldNeonPalette = RadarThemePalette(
    style = AppThemeStyle.GOLD_NEON,
    isDark = true,
    appBg = Color(0xFF08090C),
    bgGlowTop = Color(0x24F5B942),
    bgGlowBottom = Color(0x1AD97706),
    bgGradientEnd = Color(0xFF08090C),
    surface = Color(0xEB12141A),
    surfaceSolid = Color(0xFF12141A),
    surfaceElevated = Color(0xFF1A1D26),
    surfaceBorder = Color(0x38F5B942),
    surfaceBorderSubtle = Color(0x14FFFFFF),
    glassHighlight = Color(0x33F5B942),
    textPrimary = Color(0xFFFAF8F5),
    textSecondary = Color(0xFFA1A1AA),
    textMuted = Color(0xFF71717A),
    accent = Color(0xFFF5B942),
    accent2 = Color(0xFFD97706),
    accentContrast = Color(0xFF08090C),
    accentSoft = Color(0x24F5B942),
    success = Color(0xFF22C55E),
    successSoft = Color(0x2422C55E),
    danger = Color(0xFFFB7185),
    dangerSoft = Color(0x24FB7185),
    warning = Color(0xFFFBBF24),
    warningSoft = Color(0x24FBBF24),
    navBg = Color(0xF00C0D12),
    navBorder = Color(0x36F5B942),
    navActiveBg = Color(0x29F5B942),
    navActiveText = Color(0xFFF5B942),
    navInactiveText = Color(0xFF71717A),
    inputBg = Color(0xFF0A0B0F)
)

val SageGlassPalette = RadarThemePalette(
    style = AppThemeStyle.SAGE_GLASS,
    isDark = false,
    appBg = Color(0xFFE5EFEC),
    bgGlowTop = Color(0x66B8CEC9),
    bgGlowBottom = Color(0x886D928C),
    bgGradientEnd = Color(0xFF8AAEA8),
    surface = Color(0xB8FFFFFF),
    surfaceSolid = Color(0xFFEDF4F2),
    surfaceElevated = Color(0xE0FFFFFF),
    surfaceBorder = Color(0xB3FFFFFF),
    surfaceBorderSubtle = Color(0x210C3B38),
    glassHighlight = Color(0xE6FFFFFF),
    textPrimary = Color(0xFF0C2B29),
    textSecondary = Color(0xFF2E524F),
    textMuted = Color(0xFF4B706C),
    accent = Color(0xFF0C3B38),
    accent2 = Color(0xFF1F6B64),
    accentContrast = Color(0xFFFFFFFF),
    accentSoft = Color(0x1F0C3B38),
    success = Color(0xFF0D7A5F),
    successSoft = Color(0x240D7A5F),
    danger = Color(0xFFD9465F),
    dangerSoft = Color(0x24D9465F),
    warning = Color(0xFFD97706),
    warningSoft = Color(0x24D97706),
    navBg = Color(0xF20C3B38),
    navBorder = Color(0x40FFFFFF),
    navActiveBg = Color(0xFFFFFFFF),
    navActiveText = Color(0xFF0C3B38),
    navInactiveText = Color(0xB8FFFFFF),
    inputBg = Color(0xD9FFFFFF)
)

val IcyCyberPalette = RadarThemePalette(
    style = AppThemeStyle.ICY_CYBER,
    isDark = false,
    appBg = Color(0xFFEEF4FC),
    bgGlowTop = Color(0x3838BDF8),
    bgGlowBottom = Color(0x2900A8FF),
    bgGradientEnd = Color(0xFFE0ECFA),
    surface = Color(0xD9FFFFFF),
    surfaceSolid = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xF5FFFFFF),
    surfaceBorder = Color(0x5238BDF8),
    surfaceBorderSubtle = Color(0x170F1E3D),
    glassHighlight = Color(0xE6FFFFFF),
    textPrimary = Color(0xFF0F1E3D),
    textSecondary = Color(0xFF475D85),
    textMuted = Color(0xFF647AA3),
    accent = Color(0xFF00A8FF),
    accent2 = Color(0xFF0F1E3D),
    accentContrast = Color(0xFFFFFFFF),
    accentSoft = Color(0x2100A8FF),
    success = Color(0xFF059669),
    successSoft = Color(0x1F059669),
    danger = Color(0xFFE11D48),
    dangerSoft = Color(0x1FE11D48),
    warning = Color(0xFF0284C7),
    warningSoft = Color(0x1F0284C7),
    navBg = Color(0xEBFFFFFF),
    navBorder = Color(0x4038BDF8),
    navActiveBg = Color(0xFF0F1E3D),
    navActiveText = Color(0xFFFFFFFF),
    navInactiveText = Color(0xFF647AA3),
    inputBg = Color(0xFFF3F8FE)
)

val TactileDarkPalette = RadarThemePalette(
    style = AppThemeStyle.TACTILE_DARK,
    isDark = true,
    appBg = Color(0xFF0B1019),
    bgGlowTop = Color(0x290A84FF),
    bgGlowBottom = Color(0x1A38BDF8),
    bgGradientEnd = Color(0xFF0B1019),
    surface = Color(0xFF151D2B),
    surfaceSolid = Color(0xFF151D2B),
    surfaceElevated = Color(0xFF1C273A),
    surfaceBorder = Color(0x1AFFFFFF),
    surfaceBorderSubtle = Color(0x12FFFFFF),
    glassHighlight = Color(0x2E38BDF8),
    textPrimary = Color(0xFFF1F5F9),
    textSecondary = Color(0xFF94A3B8),
    textMuted = Color(0xFF64748B),
    accent = Color(0xFF0A84FF),
    accent2 = Color(0xFF38BDF8),
    accentContrast = Color(0xFFFFFFFF),
    accentSoft = Color(0x290A84FF),
    success = Color(0xFF30D158),
    successSoft = Color(0x2430D158),
    danger = Color(0xFFFF453A),
    dangerSoft = Color(0x24FF453A),
    warning = Color(0xFFFF9F0A),
    warningSoft = Color(0x24FF9F0A),
    navBg = Color(0xF0121926),
    navBorder = Color(0x17FFFFFF),
    navActiveBg = Color(0x330A84FF),
    navActiveText = Color(0xFF0A84FF),
    navInactiveText = Color(0xFF64748B),
    inputBg = Color(0xFF0F1622)
)

fun paletteFor(style: AppThemeStyle): RadarThemePalette = when (style) {
    AppThemeStyle.SILVER_VIOLET -> SilverVioletPalette
    AppThemeStyle.GOLD_NEON -> GoldNeonPalette
    AppThemeStyle.SAGE_GLASS -> SageGlassPalette
    AppThemeStyle.ICY_CYBER -> IcyCyberPalette
    AppThemeStyle.TACTILE_DARK -> TactileDarkPalette
}
