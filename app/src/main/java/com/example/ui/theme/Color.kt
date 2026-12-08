package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.data.model.ReaderTheme

val ObsidianBg = Color(0xFF0E1214)
val ObsidianSurface = Color(0xFF151B1E)
val ObsidianSurfaceVariant = Color(0xFF1C2428)
val ObsidianNavBg = Color(0xFF101518)

val EmeraldGlow = Color(0xFF1F4745)
val EmeraldDeep = Color(0xFF132D2C)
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

val DaylightBg = Color(0xFFF7F8FA)
val DaylightSurface = Color(0xFFFFFFFF)
val DaylightInk = Color(0xFF1A2026)

@Immutable
data class ReaderPalette(
    val background: Color,
    val surface: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val highlightAyahBg: Color,
    val border: Color
)

fun ReaderTheme.toPalette(): ReaderPalette = when (this) {
    ReaderTheme.DARK_LUXURY -> ReaderPalette(
        background = ObsidianBg,
        surface = ObsidianSurface,
        textPrimary = WarmIvoryText,
        textSecondary = MutedSandText,
        accent = AntiqueGold,
        highlightAyahBg = Color(0xFF1B3332),
        border = BorderHairline
    )
    ReaderTheme.OLED_BLACK -> ReaderPalette(
        background = Color(0xFF050607),
        surface = Color(0xFF0D1012),
        textPrimary = Color(0xFFE8E4DA),
        textSecondary = Color(0xFF8C9498),
        accent = AntiqueGold,
        highlightAyahBg = Color(0xFF152928),
        border = Color(0xFF1F262A)
    )
    ReaderTheme.SEPIA_PARCHMENT -> ReaderPalette(
        background = SepiaBg,
        surface = SepiaSurface,
        textPrimary = SepiaInk,
        textSecondary = SepiaMuted,
        accent = Color(0xFF8C6828),
        highlightAyahBg = Color(0xFFE9DEC5),
        border = Color(0xFFDCD0B8)
    )
    ReaderTheme.SOFT_DAYLIGHT -> ReaderPalette(
        background = DaylightBg,
        surface = DaylightSurface,
        textPrimary = DaylightInk,
        textSecondary = Color(0xFF5D6770),
        accent = Color(0xFF1B5E4A),
        highlightAyahBg = Color(0xFFE6F1ED),
        border = Color(0xFFE1E5EA)
    )
}
