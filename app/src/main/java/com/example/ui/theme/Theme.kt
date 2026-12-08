package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val LuxuryDarkColorScheme = darkColorScheme(
    primary = AntiqueGold,
    onPrimary = DarkGoldText,
    primaryContainer = EmeraldGlow,
    onPrimaryContainer = SoftGold,
    secondary = SoftGold,
    onSecondary = DarkGoldText,
    secondaryContainer = ObsidianSurfaceVariant,
    onSecondaryContainer = WarmIvoryText,
    tertiary = EmeraldGlow,
    onTertiary = WarmIvoryText,
    background = ObsidianBg,
    onBackground = WarmIvoryText,
    surface = ObsidianSurface,
    onSurface = WarmIvoryText,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = MutedSandText,
    outline = BorderHairline,
    outlineVariant = BorderHairline
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun QuranCompanionTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = LuxuryDarkColorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
