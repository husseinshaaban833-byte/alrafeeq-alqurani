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

    fun formatRelativeTimeArabic(
        timestampMillis: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): String {
        if (timestampMillis <= 0L) return "لم تبدأ القراءة بعد"
        val diffMs = (nowMillis - timestampMillis).coerceAtLeast(0L)
        val minutes = diffMs / 60_000L
        val hours = diffMs / 3_600_000L
        val days = diffMs / 86_400_000L
        return when {
            minutes < 1L -> "الآن"
            minutes == 1L -> "منذ دقيقة"
            minutes == 2L -> "منذ دقيقتين"
            minutes in 3L..10L -> "منذ ${toArabicDigits(minutes.toInt())} دقائق"
            minutes < 60L -> "منذ ${toArabicDigits(minutes.toInt())} دقيقة"
            hours == 1L -> "منذ ساعة"
            hours == 2L -> "منذ ساعتين"
            hours in 3L..10L -> "منذ ${toArabicDigits(hours.toInt())} ساعات"
            hours < 24L -> "منذ ${toArabicDigits(hours.toInt())} ساعة"
            days == 1L -> "منذ يوم"
            days == 2L -> "منذ يومين"
            days in 3L..10L -> "منذ ${toArabicDigits(days.toInt())} أيام"
            else -> formatGregorianArabicDate(timestampMillis)
        }
    }

    fun formatGregorianArabicDate(timestampMillis: Long): String {
        if (timestampMillis <= 0L) return ""
        val months = arrayOf(
            "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
            "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
        )
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = timestampMillis }
        val day = cal.get(java.util.Calendar.DAY_OF_MONTH)
        val month = months[cal.get(java.util.Calendar.MONTH).coerceIn(0, 11)]
        val year = cal.get(java.util.Calendar.YEAR)
        return "${toArabicDigits(day)} $month ${toArabicDigits(year)}"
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
