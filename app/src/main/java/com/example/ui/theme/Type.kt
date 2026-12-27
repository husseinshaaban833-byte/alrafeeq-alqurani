package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.husseinshaaban.rafiqquran.R
import com.example.data.model.ArabicFontChoice
import com.example.data.model.ArabicFontWeightChoice
import com.example.data.model.IslamicFrameStyle
import com.example.data.model.ReaderTheme

val QuranFontFamily = FontFamily(
    Font(R.font.amiri_quran, FontWeight.Normal)
)

val CalligraphyFontFamily = FontFamily(
    Font(R.font.amiri, FontWeight.Normal),
    Font(R.font.amiri_bold, FontWeight.Bold)
)

val ScheherazadeFontFamily = FontFamily(
    Font(R.font.scheherazade_new, FontWeight.Normal),
    Font(R.font.scheherazade_new_bold, FontWeight.Bold)
)

val TafsirFontFamily = FontFamily(
    Font(R.font.noto_naskh_arabic, FontWeight.Normal),
    Font(R.font.noto_naskh_arabic_bold, FontWeight.Bold)
)

val UiFontFamily = FontFamily(
    Font(R.font.cairo, FontWeight.Normal),
    Font(R.font.cairo_bold, FontWeight.Bold)
)

fun ArabicFontChoice.toFontFamily(): FontFamily = when (this) {
    ArabicFontChoice.AMIRI_QURAN -> QuranFontFamily
    ArabicFontChoice.AMIRI -> CalligraphyFontFamily
    ArabicFontChoice.SCHEHERAZADE_NEW -> ScheherazadeFontFamily
    ArabicFontChoice.NOTO_NASKH -> TafsirFontFamily
    ArabicFontChoice.CAIRO -> UiFontFamily
}

fun ArabicFontWeightChoice.toComposeWeight(): FontWeight = when (this) {
    ArabicFontWeightChoice.LIGHT -> FontWeight.Light
    ArabicFontWeightChoice.REGULAR -> FontWeight.Normal
    ArabicFontWeightChoice.MEDIUM -> FontWeight.Medium
    ArabicFontWeightChoice.SEMI_BOLD -> FontWeight.SemiBold
    ArabicFontWeightChoice.BOLD -> FontWeight.Bold
}

@Suppress("DEPRECATION")
val ArabicPlatformTextStyle = PlatformTextStyle(includeFontPadding = true)

val ArabicLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

/**
 * Canonical TextStyle for Quranic / Uthmanic text rendering across the app.
 * Prevents vertical diacritic clipping (includeFontPadding = true, Trim.None),
 * preserves Arabic shaping (letterSpacing = 0.sp), enforces RTL Bidi direction,
 * and avoids mid-word glyph breaks (LineBreak.Paragraph).
 */
fun quranTextStyle(
    fontFamily: FontFamily = QuranFontFamily,
    fontWeight: FontWeight = FontWeight.Normal,
    fontSize: TextUnit = 24.sp,
    lineHeight: TextUnit = (fontSize.value * 1.94f).sp,
    textAlign: TextAlign = TextAlign.Start,
    color: Color = Color.Unspecified
): TextStyle = TextStyle(
    color = color,
    fontFamily = fontFamily,
    fontWeight = fontWeight,
    fontSize = fontSize,
    lineHeight = lineHeight,
    letterSpacing = 0.sp,
    textAlign = textAlign,
    textDirection = TextDirection.Rtl,
    lineBreak = LineBreak.Paragraph,
    platformStyle = ArabicPlatformTextStyle,
    lineHeightStyle = ArabicLineHeightStyle
)

@Immutable
data class ArabicDesignConfig(
    val fontChoice: ArabicFontChoice = ArabicFontChoice.AMIRI_QURAN,
    val fontWeight: ArabicFontWeightChoice = ArabicFontWeightChoice.REGULAR,
    val fontSizeSp: Int = 24,
    val readerTheme: ReaderTheme = ReaderTheme.DARK_LUXURY,
    val customBgColorArgb: Long = 0xFF152927L,
    val frameStyle: IslamicFrameStyle = IslamicFrameStyle.MADINAH_MUSHAF
)

val LocalArabicDesignConfig = staticCompositionLocalOf { ArabicDesignConfig() }

fun buildAppTypography(
    fontChoice: ArabicFontChoice = ArabicFontChoice.AMIRI_QURAN,
    weightChoice: ArabicFontWeightChoice = ArabicFontWeightChoice.REGULAR
): Typography {
    val activeArabicFamily = fontChoice.toFontFamily()
    val chosenWeight = weightChoice.toComposeWeight()
    val headingWeight = when (weightChoice) {
        ArabicFontWeightChoice.LIGHT -> FontWeight.Normal
        ArabicFontWeightChoice.REGULAR -> FontWeight.SemiBold
        ArabicFontWeightChoice.MEDIUM -> FontWeight.SemiBold
        ArabicFontWeightChoice.SEMI_BOLD -> FontWeight.Bold
        ArabicFontWeightChoice.BOLD -> FontWeight.ExtraBold
    }

    return Typography(
        displaySmall = TextStyle(
            fontFamily = activeArabicFamily,
            fontWeight = chosenWeight,
            fontSize = 28.sp,
            lineHeight = 52.sp,
            letterSpacing = 0.sp,
            textDirection = TextDirection.Rtl,
            platformStyle = ArabicPlatformTextStyle,
            lineHeightStyle = ArabicLineHeightStyle
        ),
        headlineMedium = TextStyle(
            fontFamily = UiFontFamily,
            fontWeight = headingWeight,
            fontSize = 22.sp,
            lineHeight = 34.sp,
            letterSpacing = 0.sp,
            textDirection = TextDirection.ContentOrRtl,
            platformStyle = ArabicPlatformTextStyle,
            lineHeightStyle = ArabicLineHeightStyle
        ),
        titleLarge = TextStyle(
            fontFamily = UiFontFamily,
            fontWeight = headingWeight,
            fontSize = 19.sp,
            lineHeight = 30.sp,
            letterSpacing = 0.sp,
            textDirection = TextDirection.ContentOrRtl,
            platformStyle = ArabicPlatformTextStyle,
            lineHeightStyle = ArabicLineHeightStyle
        ),
        titleMedium = TextStyle(
            fontFamily = UiFontFamily,
            fontWeight = headingWeight,
            fontSize = 16.sp,
            lineHeight = 26.sp,
            letterSpacing = 0.sp,
            textDirection = TextDirection.ContentOrRtl,
            platformStyle = ArabicPlatformTextStyle,
            lineHeightStyle = ArabicLineHeightStyle
        ),
        bodyLarge = TextStyle(
            fontFamily = UiFontFamily,
            fontWeight = chosenWeight,
            fontSize = 15.sp,
            lineHeight = 26.sp,
            letterSpacing = 0.sp,
            textDirection = TextDirection.ContentOrRtl,
            platformStyle = ArabicPlatformTextStyle,
            lineHeightStyle = ArabicLineHeightStyle
        ),
        bodyMedium = TextStyle(
            fontFamily = UiFontFamily,
            fontWeight = chosenWeight,
            fontSize = 13.sp,
            lineHeight = 22.sp,
            letterSpacing = 0.sp,
            textDirection = TextDirection.ContentOrRtl,
            platformStyle = ArabicPlatformTextStyle,
            lineHeightStyle = ArabicLineHeightStyle
        ),
        labelLarge = TextStyle(
            fontFamily = UiFontFamily,
            fontWeight = headingWeight,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            letterSpacing = 0.sp,
            textDirection = TextDirection.ContentOrRtl,
            platformStyle = ArabicPlatformTextStyle,
            lineHeightStyle = ArabicLineHeightStyle
        ),
        labelMedium = TextStyle(
            fontFamily = UiFontFamily,
            fontWeight = chosenWeight,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            letterSpacing = 0.sp,
            textDirection = TextDirection.ContentOrRtl,
            platformStyle = ArabicPlatformTextStyle,
            lineHeightStyle = ArabicLineHeightStyle
        ),
        labelSmall = TextStyle(
            fontFamily = UiFontFamily,
            fontWeight = chosenWeight,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.sp,
            textDirection = TextDirection.ContentOrRtl,
            platformStyle = ArabicPlatformTextStyle,
            lineHeightStyle = ArabicLineHeightStyle
        )
    )
}

val AppTypography = buildAppTypography()
