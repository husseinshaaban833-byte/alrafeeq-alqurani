package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.example.data.model.AppThemePreset
import com.example.data.model.ReaderTheme

val ObsidianBg = Color(0xFF0E1214)
val ObsidianSurface = Color(0xFF151B1E)
val ObsidianSurfaceVariant = Color(0xFF1C2428)
val ObsidianNavBg = Color(0xFF101518)

val EmeraldGlow = Color(0xFF1F4745)
val EmeraldDeep = Color(0xFF132D2C)
val IslamicEmeraldLight = Color(0xFF0E6B54)
val IslamicTurquoiseLight = Color(0xFF148F84)
val AntiqueGold = Color(0xFFC9A961)
val SoftGold = Color(0xFFE0C78B)
val DarkGoldText = Color(0xFF16130B)

val WarmIvoryText = Color(0xFFF3EFE6)
val MutedSandText = Color(0xFF9EA7AB)
val BorderHairline = Color(0xFF273136)

val SepiaBg = Color(0xFFFAF5EA)
val SepiaSurface = Color(0xFFF2EAD9)
val SepiaInk = Color(0xFF1F2421)
val SepiaMuted = Color(0xFF6B6254)

val DaylightBg = Color(0xFFF6F9F7)
val DaylightSurface = Color(0xFFFFFFFF)
val DaylightSurfaceVariant = Color(0xFFEBF3EF)
val DaylightInk = Color(0xFF12211D)
val DaylightMuted = Color(0xFF4F635D)
val DaylightBorder = Color(0xFFD5E3DD)

val LazuliBlue = Color(0xFF1A4B84)
val LazuliSoft = Color(0xFF2F69AE)

val CustomBackgroundSwatches: List<Long> = listOf(
    0xFFF4EAD2L, // رق عتيق دافئ
    0xFFFFFFFFL, // أبيض صافي
    0xFFF3E7D0L, // بيج رملي
    0xFFEDF3ECL, // نعناع هادئ فاتح
    0xFFEAEFF7L, // أزرق لازوردي ناعم
    0xFFF6EFECL, // وردي رملي لطيف
    0xFF0E1214L, // ليل هادئ
    0xFF0B211EL, // زمردي إسلامي داكن
    0xFF101B2EL, // لازوردي ليلي ملكي
    0xFF1D1614L, // قهوة عتيقة داكنة
    0xFF1A1624L, // أرجواني ليلي
    0xFF040607L  // أسود عميق
)

val QuranTextColorSwatches: List<Long> = listOf(
    0L,          // تلقائي حسب الثيم
    0xFFF3EFE6L, // عاجي دافئ
    0xFF151A1EL, // أسود فحمي
    0xFF0E5A47L, // زمردي إسلامي
    0xFF147D73L, // تركواز هادئ
    0xFF5A3E1BL, // بني مخطوطات
    0xFFD8B86BL, // ذهبي ناعم
    0xFF1A4B84L  // أزرق لازوردي
)

val LetterOutlineColorSwatches: List<Long> = listOf(
    0xFFD32F2FL, // أحمر (افتراضي)
    0xFFC9A961L, // ذهبي عتيق
    0xFF148F84L, // تركواز
    0xFF0E6B54L, // أخضر زمردي
    0xFF1A4B84L, // أزرق لازوردي
    0xFFFFFFFFL, // أبيض ناصع
    0xFF121619L  // أسود
)

val SelectionHighlightSwatches: List<Long> = listOf(
    0xFFC9A961L, // ذهبي عتيق
    0xFF148F84L, // تركواز
    0xFF0E6B54L, // زمردي
    0xFF2F69AEL, // لازوردي
    0xFF9E5A3EL  // عنبري دافئ
)

@Immutable
data class ReaderPalette(
    val background: Color,
    val surface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val highlightAyahBg: Color,
    val border: Color,
    val isDark: Boolean = true
)

fun ReaderTheme.previewSwatchColor(
    customColorArgb: Long = 0xFF152927L,
    isDarkMode: Boolean = true
): Color = when (this) {
    ReaderTheme.AUTO_BY_THEME -> if (isDarkMode) Color(0xFF0C221F) else Color(0xFFF6F9F7)
    ReaderTheme.ANTIQUE_PARCHMENT -> Color(0xFFF4EAD2)
    ReaderTheme.PURE_WHITE -> Color(0xFFFFFFFF)
    ReaderTheme.WARM_SAND_BEIGE -> Color(0xFFEFE1C6)
    ReaderTheme.DARK_LUXURY -> ObsidianBg
    ReaderTheme.ISLAMIC_EMERALD_DARK -> Color(0xFF0D2824)
    ReaderTheme.CUSTOM_COLOR -> Color(customColorArgb)
}

fun ReaderTheme.toPalette(
    customColorArgb: Long = 0xFF152927L,
    isDarkMode: Boolean = true,
    themePreset: AppThemePreset = AppThemePreset.EMERALD_ISLAMIC,
    textColorOverrideArgb: Long = 0L,
    selectionHighlightArgb: Long = 0xFFC9A961L
): ReaderPalette {
    val base = when (this) {
        ReaderTheme.AUTO_BY_THEME -> {
            val accent = Color(themePreset.accentHex)
            val highlightBase = Color(selectionHighlightArgb)
            if (isDarkMode) {
                val bg = when (themePreset) {
                    AppThemePreset.EMERALD_ISLAMIC -> Color(0xFF0B1C19)
                    AppThemePreset.CALM_TURQUOISE -> Color(0xFF0A1B1E)
                    AppThemePreset.LUXURY_GOLD_NIGHT -> ObsidianBg
                    AppThemePreset.CLASSIC_PARCHMENT -> Color(0xFF18140E)
                }
                val surface = lerp(bg, Color.White, 0.055f)
                ReaderPalette(
                    background = bg,
                    surface = surface,
                    textPrimary = WarmIvoryText,
                    textSecondary = Color(0xFFA7BCB6),
                    accent = SoftGold,
                    highlightAyahBg = lerp(surface, highlightBase, 0.22f),
                    border = lerp(surface, accent, 0.25f),
                    isDark = true
                )
            } else {
                val bg = when (themePreset) {
                    AppThemePreset.EMERALD_ISLAMIC -> Color(0xFFF6FAF8)
                    AppThemePreset.CALM_TURQUOISE -> Color(0xFFF3FAFA)
                    AppThemePreset.LUXURY_GOLD_NIGHT -> Color(0xFFFAF8F2)
                    AppThemePreset.CLASSIC_PARCHMENT -> Color(0xFFF8F2E4)
                }
                val surface = Color(0xFFFFFFFF)
                ReaderPalette(
                    background = bg,
                    surface = surface,
                    textPrimary = DaylightInk,
                    textSecondary = DaylightMuted,
                    accent = Color(themePreset.primaryHex),
                    highlightAyahBg = lerp(surface, highlightBase, 0.18f),
                    border = DaylightBorder,
                    isDark = false
                )
            }
        }
        ReaderTheme.ANTIQUE_PARCHMENT -> ReaderPalette(
            background = Color(0xFFF4EAD2),
            surface = Color(0xFFEDE0C2),
            textPrimary = Color(0xFF241A10),
            textSecondary = Color(0xFF6A5842),
            accent = Color(0xFF8B6520),
            highlightAyahBg = Color(0xFFE4D3AE),
            border = Color(0xFFD5C199),
            isDark = false
        )
        ReaderTheme.PURE_WHITE -> ReaderPalette(
            background = Color(0xFFFFFFFF),
            surface = Color(0xFFF6F8FA),
            textPrimary = Color(0xFF151A1E),
            textSecondary = Color(0xFF5A6570),
            accent = Color(0xFF0E6B54),
            highlightAyahBg = Color(0xFFE7F2EE),
            border = Color(0xFFE0E5EB),
            isDark = false
        )
        ReaderTheme.WARM_SAND_BEIGE -> ReaderPalette(
            background = Color(0xFFF5ECDA),
            surface = Color(0xFFECE0C8),
            textPrimary = Color(0xFF231F18),
            textSecondary = Color(0xFF6B604F),
            accent = Color(0xFF936C27),
            highlightAyahBg = Color(0xFFE4D6B8),
            border = Color(0xFFD9C9AB),
            isDark = false
        )
        ReaderTheme.DARK_LUXURY -> ReaderPalette(
            background = ObsidianBg,
            surface = ObsidianSurface,
            textPrimary = WarmIvoryText,
            textSecondary = MutedSandText,
            accent = AntiqueGold,
            highlightAyahBg = Color(0xFF1B3332),
            border = BorderHairline,
            isDark = true
        )
        ReaderTheme.ISLAMIC_EMERALD_DARK -> ReaderPalette(
            background = Color(0xFF0A211E),
            surface = Color(0xFF102E2A),
            textPrimary = Color(0xFFF4EFE4),
            textSecondary = Color(0xFFA2BDB8),
            accent = Color(0xFFD8B86B),
            highlightAyahBg = Color(0xFF18443E),
            border = Color(0xFF1E4842),
            isDark = true
        )
        ReaderTheme.CUSTOM_COLOR -> {
            val bg = Color(customColorArgb)
            val isDark = bg.luminance() < 0.44f
            val surface = if (isDark) lerp(bg, Color.White, 0.06f) else lerp(bg, Color.Black, 0.045f)
            val highlight = lerp(surface, Color(selectionHighlightArgb), if (isDark) 0.2f else 0.16f)
            val border = if (isDark) lerp(bg, Color.White, 0.14f) else lerp(bg, Color.Black, 0.14f)
            ReaderPalette(
                background = bg,
                surface = surface,
                textPrimary = if (isDark) Color(0xFFF4EFE6) else Color(0xFF181C20),
                textSecondary = if (isDark) Color(0xFFB3BDC1) else Color(0xFF566069),
                accent = if (isDark) SoftGold else Color(0xFF8C6520),
                highlightAyahBg = highlight,
                border = border,
                isDark = isDark
            )
        }
    }

    val finalHighlight = if (this != ReaderTheme.AUTO_BY_THEME && selectionHighlightArgb != 0xFFC9A961L) {
        lerp(base.surface, Color(selectionHighlightArgb), if (base.isDark) 0.24f else 0.18f)
    } else {
        base.highlightAyahBg
    }

    return base.copy(
        textPrimary = if (textColorOverrideArgb != 0L) Color(textColorOverrideArgb) else base.textPrimary,
        highlightAyahBg = finalHighlight
    )
}
