package com.example.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle

object ArabicTextUtils {

    private val DIACRITICS_REGEX = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]")

    fun stripTashkeel(input: String): String =
        input.replace(DIACRITICS_REGEX, "")

    fun normalizeForSearch(input: String): String {
        return input
            .replace(DIACRITICS_REGEX, "")
            .replace("أ", "ا")
            .replace("إ", "ا")
            .replace("آ", "ا")
            .replace("ٱ", "ا")
            .replace("ى", "ي")
            .replace("ة", "ه")
            .replace("ؤ", "و")
            .replace("ئ", "ي")
            .trim()
    }

    fun toArabicDigits(number: Int): String {
        val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return number.toString().map { ch ->
            if (ch in '0'..'9') digits[ch - '0'] else ch
        }.joinToString("")
    }

    fun formatTime24(hour: Int, minute: Int): String =
        "${toArabicDigits(hour).padStart(2, '٠')}:${toArabicDigits(minute).padStart(2, '٠')}"

    fun formatBytesReadable(bytes: Long): String {
        if (bytes <= 0L) return "٠ م.ب"
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb < 0.1) "${toArabicDigits((bytes / 1024L).toInt().coerceAtLeast(1))} ك.ب"
        else String.format(java.util.Locale.US, "%.1f م.ب", mb)
    }

    /**
     * Highlights core Tajweed visual cues (Madd, Qalqalah, Ghunnah, Silent Alef/Waqf)
     * when the user enables Tajweed color-coding in the Mushaf reader.
     */
    fun buildTajweedAnnotatedText(
        text: String,
        baseColor: Color,
        maddColor: Color = Color(0xFFD47B5B),     // مدود
        ghunnahColor: Color = Color(0xFF52B788),  // غنة وإخفاء
        qalqalahColor: Color = Color(0xFF56B4D3), // قلقلة
        waqfColor: Color = Color(0xFFC9A961)      // علامات الوقف
    ): AnnotatedString {
        return buildAnnotatedString {
            var i = 0
            while (i < text.length) {
                val ch = text[i]
                val next = text.getOrNull(i + 1)
                when {
                    // Waqf marks (U+06D6..U+06DC)
                    ch in '\u06D6'..'\u06DC' -> {
                        withStyle(SpanStyle(color = waqfColor)) { append(ch) }
                    }
                    // Maddah / superscript Alef / Madd sign
                    ch == '\u0653' || ch == '\u0670' || ch == 'آ' -> {
                        withStyle(SpanStyle(color = maddColor)) { append(ch) }
                    }
                    // Noon or Meem with Shaddah (Ghunnah)
                    (ch == 'ن' || ch == 'م') && next == '\u0651' -> {
                        withStyle(SpanStyle(color = ghunnahColor)) {
                            append(ch)
                            append(next)
                        }
                        i++
                    }
                    // Tanween / Noon Sakinah
                    ch == '\u064B' || ch == '\u064C' || ch == '\u064D' ||
                        (ch == 'ن' && next == '\u0652') -> {
                        withStyle(SpanStyle(color = ghunnahColor)) { append(ch) }
                    }
                    // Qalqalah letters with Sukun (ق ط ب ج د)
                    ch in charArrayOf('ق', 'ط', 'ب', 'ج', 'د') && next == '\u0652' -> {
                        withStyle(SpanStyle(color = qalqalahColor)) {
                            append(ch)
                            append(next)
                        }
                        i++
                    }
                    else -> {
                        withStyle(SpanStyle(color = baseColor)) { append(ch) }
                    }
                }
                i++
            }
        }
    }
}
