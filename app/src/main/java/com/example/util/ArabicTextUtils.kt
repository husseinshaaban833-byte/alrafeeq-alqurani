package com.example.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import com.example.data.model.ArabicFontChoice
import com.example.ui.theme.QuranFontFamily
import java.text.BreakIterator
import java.text.Normalizer
import java.util.Locale

object ArabicTextUtils {

    /**
     * Optional vocalization Harakat / Tanween / Shadda / Sukun / Honorifics removed ONLY when
     * the user disables Tashkeel display. Orthographic & Uthmanic structural symbols
     * (Waqf ۖۗۘۙۚۛۜ, Ayah ۝, Hizb ۞, Sajdah ۩, Dagger Alef ٰ, Maddah ٓ, Hamza above/below,
     * Tatweel ـ, small Quranic letters ۠ۡۢۥۦۧۨ) remain intact.
     */
    private val OPTIONAL_TASHKEEL_REGEX = Regex("[\\u0610-\\u0614\\u064B-\\u0652\\u0656-\\u065F\\u0670\\u08F0-\\u08F3]")

    /**
     * Comprehensive search stripping regex: strips all diacritics, Uthmanic marks, Tatweel,
     * invisible/zero-width/BiDi formatting marks, and ornate brackets for tolerant search matching ONLY.
     * Never applied to canonical stored textUthmani.
     */
    private val SEARCH_MARKS_AND_CONTROLS_REGEX = Regex(
        "[\\u0610-\\u061A\\u061C\\u0640\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u08F0-\\u08F3\\u200B-\\u200F\\u202A-\\u202E\\u2066-\\u2069\\uFEFF\\u00AD\\uFD3E\\uFD3F]"
    )

    private val MULTI_WHITESPACE_REGEX = Regex("\\s+")

    /**
     * Removes only optional vocalization Harakat for display mode `showTashkeel = false`
     * while preserving Quranic structural marks (Waqf, Sajdah, Rub El Hizb, End of Ayah,
     * Dagger Alef, Maddah, and base letters including Alef Wasla).
     */
    fun stripTashkeel(input: String): String =
        input.replace(OPTIONAL_TASHKEEL_REGEX, "")

    /**
     * Normalizes Arabic/Quranic text strictly for search indexing & query comparison.
     * Applies Unicode NFC, removes diacritics, Uthmanic annotations, and BiDi/ZWSP controls,
     * unifies Hamza/Alef/Yeh/Teh-Marbuta/Persian variants, and collapses whitespace.
     */
    fun normalizeForSearch(input: String): String {
        if (input.isEmpty()) return ""
        val nfc = Normalizer.normalize(input, Normalizer.Form.NFC)
        val stripped = nfc.replace(SEARCH_MARKS_AND_CONTROLS_REGEX, "")
        val sb = StringBuilder(stripped.length)
        for (ch in stripped) {
            val mapped = normalizeSearchChar(ch)
            if (mapped != null) sb.append(mapped)
        }
        return sb.toString().replace(MULTI_WHITESPACE_REGEX, " ").trim()
    }

    private fun normalizeSearchChar(ch: Char): Char? = when (ch) {
        'أ', 'إ', 'آ', 'ٱ', 'ٵ', 'ٶ', 'ٸ' -> 'ا'
        'ى', 'ی', 'ئ', 'ي' -> 'ي'
        'ة', 'ە' -> 'ه'
        'ؤ' -> 'و'
        'ک', 'ك' -> 'ك'
        'گ' -> 'ك'
        'پ' -> 'ب'
        'چ' -> 'ج'
        'ژ' -> 'ز'
        'ڤ' -> 'ف'
        else -> ch
    }

    fun toArabicDigits(number: Int): String {
        val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return number.toString().map { ch ->
            if (ch in '0'..'9') digits[ch - '0'] else ch
        }.joinToString("")
    }

    fun convertDigitsToArabicIndic(input: String): String {
        val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') sb.append(digits[ch - '0']) else sb.append(ch)
        }
        return sb.toString()
    }

    fun formatTime24(hour: Int, minute: Int): String =
        "${toArabicDigits(hour).padStart(2, '٠')}:${toArabicDigits(minute).padStart(2, '٠')}"

    fun formatBytesReadable(bytes: Long): String {
        if (bytes <= 0L) return "٠ م.ب"
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb < 0.1) "${toArabicDigits((bytes / 1024L).toInt().coerceAtLeast(1))} ك.ب"
        else String.format(Locale.US, "%.1f م.ب", mb)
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
     * Segments text strictly by Unicode Grapheme Clusters using ICU BreakIterator(Locale("ar")),
     * guaranteeing base letters and all attached combining marks (Shaddah, Harakat, Maddah,
     * Dagger Alef, small Quranic marks) remain indivisible.
     */
    fun graphemeClusterRanges(text: String): List<IntRange> {
        if (text.isEmpty()) return emptyList()
        val iterator = BreakIterator.getCharacterInstance(Locale.forLanguageTag("ar"))
        iterator.setText(text)
        val ranges = ArrayList<IntRange>(text.length)
        var start = iterator.first()
        var end = iterator.next()
        while (end != BreakIterator.DONE) {
            if (end > start) {
                ranges.add(start until end)
            }
            start = end
            end = iterator.next()
        }
        return ranges
    }

    /**
     * Returns true if a code point is an Uthmanic/Quranic mark missing in Cairo's cmap
     * (`cairo.ttf` / `cairo_bold.ttf`), requiring fallback to `QuranFontFamily` (`amiri_quran.ttf`)
     * on that cluster so zero missing-glyph boxes (tofu) occur.
     */
    fun requiresUthmanicFallbackInCairo(codePoint: Int): Boolean {
        return codePoint in 0x0617..0x061E ||
            codePoint == 0x0657 ||
            codePoint == 0x065C ||
            codePoint == 0x067A ||
            codePoint in 0x06D6..0x06ED ||
            codePoint in 0x08F0..0x08F3 ||
            codePoint == 0xFDFA ||
            codePoint == 0xFDFD
    }

    private fun clusterNeedsCairoFallback(text: String, range: IntRange): Boolean {
        var i = range.first
        while (i <= range.last) {
            val cp = Character.codePointAt(text, i)
            if (requiresUthmanicFallbackInCairo(cp)) return true
            i += Character.charCount(cp)
        }
        return false
    }

    /**
     * Maps normalized search matches back onto exact Grapheme Cluster ranges of the original text.
     * Supports queries with or without Tashkeel, Hamza variants, or Uthmanic letters.
     */
    fun findSearchMatchClusterRanges(
        text: String,
        clusters: List<IntRange>,
        query: String
    ): BooleanArray {
        val matched = BooleanArray(clusters.size)
        val normQuery = normalizeForSearch(query)
        if (normQuery.isBlank() || clusters.isEmpty()) return matched

        val normBuilder = StringBuilder(text.length)
        val charToCluster = ArrayList<Int>(text.length)
        var prevWasSpace = false

        clusters.forEachIndexed { clusterIdx, range ->
            val clusterStr = text.substring(range.first, range.last + 1)
            val normCluster = Normalizer.normalize(clusterStr, Normalizer.Form.NFC)
                .replace(SEARCH_MARKS_AND_CONTROLS_REGEX, "")
            for (ch in normCluster) {
                if (ch.isWhitespace()) {
                    if (!prevWasSpace && normBuilder.isNotEmpty()) {
                        normBuilder.append(' ')
                        charToCluster.add(clusterIdx)
                        prevWasSpace = true
                    }
                } else {
                    val mapped = normalizeSearchChar(ch) ?: ch
                    normBuilder.append(mapped)
                    charToCluster.add(clusterIdx)
                    prevWasSpace = false
                }
            }
        }

        val normText = normBuilder.toString()
        var searchFrom = 0
        while (searchFrom < normText.length) {
            val idx = normText.indexOf(normQuery, startIndex = searchFrom)
            if (idx < 0) break
            val end = (idx + normQuery.length).coerceAtMost(charToCluster.size)
            for (pos in idx until end) {
                matched[charToCluster[pos]] = true
            }
            searchFrom = idx + normQuery.length.coerceAtLeast(1)
        }
        return matched
    }

    private fun isStandaloneQuranicSymbol(ch: Char): Boolean {
        val code = ch.code
        return code in 0x06D6..0x06DD || code == 0x06DE || code == 0x06E9 || code == 0xFD3E || code == 0xFD3F
    }

    private fun isWordBoundaryCluster(text: String, range: IntRange): Boolean {
        val first = text[range.first]
        return first.isWhitespace() || isStandaloneQuranicSymbol(first)
    }

    /**
     * Highlights core Tajweed visual cues (Madd, Qalqalah, Ghunnah, Waqf) and optional
     * layered Search Match highlights on strict Unicode Grapheme Cluster boundaries.
     * Preserves the full underlying string without mid-word fontWeight/fontSize/letterSpacing
     * breaks so Arabic cursive joining (ccmp/init/medi/fina/mark/mkmk) remains completely intact.
     */
    fun buildTajweedAnnotatedText(
        text: String,
        baseColor: Color,
        maddColor: Color = Color(0xFFD47B5B),     // مدود
        ghunnahColor: Color = Color(0xFF52B788),  // غنة وإخفاء
        qalqalahColor: Color = Color(0xFF56B4D3), // قلقلة
        waqfColor: Color = Color(0xFFC9A961),     // علامات الوقف والآيات
        fontChoice: ArabicFontChoice? = null,
        searchQuery: String? = null,
        searchHighlightBg: Color = Color(0x55C9A961),
        searchHighlightFg: Color? = null,
        enableTajweed: Boolean = true
    ): AnnotatedString {
        if (text.isEmpty()) return AnnotatedString("")

        val clusters = graphemeClusterRanges(text)
        val searchMatches = if (!searchQuery.isNullOrBlank()) {
            findSearchMatchClusterRanges(text, clusters, searchQuery)
        } else {
            BooleanArray(clusters.size)
        }

        val cairoFallbackClusters = BooleanArray(clusters.size)
        if (fontChoice == ArabicFontChoice.CAIRO) {
            var i = 0
            while (i < clusters.size) {
                if (isWordBoundaryCluster(text, clusters[i])) {
                    if (clusterNeedsCairoFallback(text, clusters[i])) {
                        cairoFallbackClusters[i] = true
                    }
                    i++
                } else {
                    val wordStart = i
                    var needsWordFallback = false
                    while (i < clusters.size && !isWordBoundaryCluster(text, clusters[i])) {
                        if (clusterNeedsCairoFallback(text, clusters[i])) {
                            needsWordFallback = true
                        }
                        i++
                    }
                    if (needsWordFallback) {
                        for (w in wordStart until i) {
                            cairoFallbackClusters[w] = true
                        }
                    }
                }
            }
        }

        return buildAnnotatedString {
            // Pass the complete unbroken string once so raw text and shaping context stay intact.
            append(text)

            var currentRunStyle: SpanStyle? = null
            var currentRunStart = 0

            fun applyRun(endExclusive: Int) {
                val style = currentRunStyle
                if (endExclusive > currentRunStart && style != null) {
                    addStyle(style = style, start = currentRunStart, end = endExclusive)
                }
                currentRunStart = endExclusive
            }

            clusters.forEachIndexed { idx, range ->
                val clusterColor = if (enableTajweed) {
                    classifyTajweedClusterColor(
                        text = text,
                        range = range,
                        baseColor = baseColor,
                        maddColor = maddColor,
                        ghunnahColor = ghunnahColor,
                        qalqalahColor = qalqalahColor,
                        waqfColor = waqfColor
                    )
                } else {
                    baseColor
                }

                val isMatched = searchMatches[idx]
                // Never override fontWeight or fontSize mid-word so HarfBuzz cursive joining is never split.
                val effectiveFg = if (isMatched && (!enableTajweed || clusterColor == baseColor) && searchHighlightFg != null) {
                    searchHighlightFg
                } else {
                    clusterColor
                }
                val fallbackFont: FontFamily? = if (cairoFallbackClusters[idx]) QuranFontFamily else null

                val desiredStyle = SpanStyle(
                    color = effectiveFg,
                    background = if (isMatched) searchHighlightBg else Color.Unspecified,
                    fontFamily = fallbackFont
                )

                if (currentRunStyle == null) {
                    currentRunStyle = desiredStyle
                    currentRunStart = range.first
                } else if (desiredStyle != currentRunStyle) {
                    applyRun(range.first)
                    currentRunStyle = desiredStyle
                    currentRunStart = range.first
                }
            }

            applyRun(text.length)
        }
    }

    private fun classifyTajweedClusterColor(
        text: String,
        range: IntRange,
        baseColor: Color,
        maddColor: Color,
        ghunnahColor: Color,
        qalqalahColor: Color,
        waqfColor: Color
    ): Color {
        var baseChar: Char? = null
        var hasWaqf = false
        var hasMadd = false
        var hasShaddah = false
        var hasTanween = false
        var hasSukun = false

        var i = range.first
        while (i <= range.last) {
            val ch = text[i]
            if (i == range.first) {
                baseChar = ch
            }
            when {
                ch in '\u06D6'..'\u06DE' || ch == '\u06E9' -> hasWaqf = true
                ch == '\u0653' || ch == '\u0670' || ch == '\u06E4' || ch == 'آ' -> hasMadd = true
                ch == '\u0651' -> hasShaddah = true
                ch in '\u064B'..'\u064D' || ch in '\u08F0'..'\u08F2' -> hasTanween = true
                ch == '\u0652' || ch == '\u06E1' -> hasSukun = true
            }
            i++
        }

        return when {
            hasWaqf -> waqfColor
            hasMadd -> maddColor
            (baseChar == 'ن' || baseChar == 'م') && hasShaddah -> ghunnahColor
            hasTanween || (baseChar == 'ن' && hasSukun) -> ghunnahColor
            (baseChar == 'ق' || baseChar == 'ط' || baseChar == 'ب' || baseChar == 'ج' || baseChar == 'د') && hasSukun -> qalqalahColor
            else -> baseColor
        }
    }
}
