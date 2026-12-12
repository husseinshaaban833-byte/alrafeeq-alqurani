package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ArabicFontChoice
import com.example.data.model.ArabicFontWeightChoice
import com.example.data.model.IslamicFrameStyle
import com.example.data.model.ReaderTheme

val QuranFontFamily = FontFamily(
    Font(R.font.amiri_quran, FontWeight.Normal)
)

val CalligraphyFontFamily = FontFamily(
    Font(R.font.amiri, FontWeight.Normal)
)

val ScheherazadeFontFamily = FontFamily(
    Font(R.font.scheherazade_new, FontWeight.Normal)
)

val TafsirFontFamily = FontFamily(
    Font(R.font.noto_naskh_arabic, FontWeight.Normal)
)

val UiFontFamily = FontFamily(
    Font(R.font.cairo, FontWeight.Normal)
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
            lineHeight = 36.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = UiFontFamily,
            fontWeight = headingWeight,
            fontSize = 22.sp,
            lineHeight = 30.sp
        ),
        titleLarge = TextStyle(
            fontFamily = UiFontFamily,
            fontWeight = headingWeight,
            fontSize = 19.sp,
            lineHeight = 26.sp
        ),
        titleMedium = TextStyle(
            fontFamily = UiFontFamily,
            fontWeight = headingWeight,
            fontSize = 16.sp,
            lineHeight = 24.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = UiFontFamily,
            fontWeight = chosenWeight,
            fontSize = 15.sp,
            lineHeight = 23.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = UiFontFamily,
            fontWeight = chosenWeight,
            fontSize = 13.sp,
            lineHeight = 20.sp
        ),
        labelLarge = TextStyle(
            fontFamily = UiFontFamily,
            fontWeight = headingWeight,
            fontSize = 14.sp,
            lineHeight = 20.sp
        ),
        labelMedium = TextStyle(
            fontFamily = UiFontFamily,
            fontWeight = chosenWeight,
            fontSize = 12.sp,
            lineHeight = 16.sp
        ),
        labelSmall = TextStyle(
            fontFamily = UiFontFamily,
            fontWeight = chosenWeight,
            fontSize = 11.sp,
            lineHeight = 14.sp
        )
    )
}

val AppTypography = buildAppTypography()
