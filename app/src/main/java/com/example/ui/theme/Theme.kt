package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.AppSettings
import com.example.data.model.AppThemePreset
import com.example.data.model.CardCornerStyle

val LocalAppSettings = staticCompositionLocalOf { AppSettings() }

private fun buildIslamicColorScheme(
    isDarkMode: Boolean,
    preset: AppThemePreset
): ColorScheme {
    val presetPrimary = Color(preset.primaryHex)
    val presetSecondary = Color(preset.secondaryHex)
    val presetAccent = Color(preset.accentHex)

    return if (isDarkMode) {
        val bg = when (preset) {
            AppThemePreset.EMERALD_ISLAMIC -> Color(0xFF0A1513)
            AppThemePreset.CALM_TURQUOISE -> Color(0xFF091518)
            AppThemePreset.LUXURY_GOLD_NIGHT -> ObsidianBg
            AppThemePreset.CLASSIC_PARCHMENT -> Color(0xFF14110D)
        }
        val surface = lerp(bg, Color.White, 0.045f)
        val surfaceVariant = lerp(bg, presetSecondary, 0.16f)
        darkColorScheme(
            primary = if (preset == AppThemePreset.LUXURY_GOLD_NIGHT) AntiqueGold else SoftGold,
            onPrimary = DarkGoldText,
            primaryContainer = lerp(bg, presetPrimary, 0.42f),
            onPrimaryContainer = SoftGold,
            secondary = lerp(presetSecondary, Color.White, 0.28f),
            onSecondary = DarkGoldText,
            secondaryContainer = surfaceVariant,
            onSecondaryContainer = WarmIvoryText,
            tertiary = presetAccent,
            onTertiary = DarkGoldText,
            background = bg,
            onBackground = WarmIvoryText,
            surface = surface,
            onSurface = WarmIvoryText,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = Color(0xFFA6B6B1),
            outline = lerp(surface, presetAccent, 0.25f),
            outlineVariant = lerp(surface, Color.White, 0.12f)
        )
    } else {
        val bg = when (preset) {
            AppThemePreset.EMERALD_ISLAMIC -> Color(0xFFF5F9F7)
            AppThemePreset.CALM_TURQUOISE -> Color(0xFFF2F9F9)
            AppThemePreset.LUXURY_GOLD_NIGHT -> Color(0xFFFAF7F0)
            AppThemePreset.CLASSIC_PARCHMENT -> Color(0xFFF8F1E3)
        }
        val surface = Color(0xFFFFFFFF)
        val surfaceVariant = lerp(bg, presetPrimary, 0.09f)
        lightColorScheme(
            primary = presetPrimary,
            onPrimary = Color.White,
            primaryContainer = lerp(Color.White, presetPrimary, 0.14f),
            onPrimaryContainer = lerp(presetPrimary, Color.Black, 0.45f),
            secondary = presetSecondary,
            onSecondary = Color.White,
            secondaryContainer = surfaceVariant,
            onSecondaryContainer = DaylightInk,
            tertiary = Color(0xFF9B752A),
            onTertiary = Color.White,
            background = bg,
            onBackground = DaylightInk,
            surface = surface,
            onSurface = DaylightInk,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = DaylightMuted,
            outline = DaylightBorder,
            outlineVariant = lerp(bg, presetPrimary, 0.18f)
        )
    }
}

private fun buildAppShapes(cornerStyle: CardCornerStyle): Shapes {
    val base = cornerStyle.cornerDp
    return Shapes(
        small = RoundedCornerShape((base - 4).coerceAtLeast(4).dp),
        medium = RoundedCornerShape(base.dp),
        large = RoundedCornerShape((base + 6).dp),
        extraLarge = RoundedCornerShape((base + 12).dp)
    )
}

@Composable
fun QuranCompanionTheme(
    appSettings: AppSettings = AppSettings(),
    designConfig: ArabicDesignConfig = ArabicDesignConfig(
        fontChoice = appSettings.arabicFont,
        fontWeight = appSettings.arabicFontWeight,
        fontSizeSp = appSettings.fontSizeSp,
        readerTheme = appSettings.readerTheme,
        customBgColorArgb = appSettings.customBgColorArgb,
        frameStyle = appSettings.frameStyle
    ),
    content: @Composable () -> Unit
) {
    val dynamicTypography = remember(designConfig.fontChoice, designConfig.fontWeight, appSettings.isQuranTextBold) {
        buildAppTypography(
            fontChoice = designConfig.fontChoice,
            weightChoice = designConfig.fontWeight
        )
    }
    val dynamicColors = remember(appSettings.isDarkMode, appSettings.appThemePreset) {
        buildIslamicColorScheme(
            isDarkMode = appSettings.isDarkMode,
            preset = appSettings.appThemePreset
        )
    }
    val dynamicShapes = remember(appSettings.cardCornerStyle) {
        buildAppShapes(appSettings.cardCornerStyle)
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalArabicDesignConfig provides designConfig,
        LocalAppSettings provides appSettings
    ) {
        MaterialTheme(
            colorScheme = dynamicColors,
            typography = dynamicTypography,
            shapes = dynamicShapes,
            content = content
        )
    }
}
