package com.example.data.audio

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import com.example.data.model.ArabicFontChoice
import com.example.util.ArabicTextUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

data class WordTokenRange(
    val wordIndex: Int,
    val charStart: Int,
    val charEndExclusive: Int,
    val tokenText: String
)

data class WordTimingRange(
    val wordIndex: Int,
    val startFraction: Float,
    val endFraction: Float
)

/**
 * Provides real word-level audio timestamps from Quran.com API v4 when supported
 * by the active reciter, and seamless Tajweed/phonetic-weighted fallback timings
 * so every single reciter highlights word-by-word smoothly while reciting.
 */
object QuranWordSyncEngine {

    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .build()
    }

    // Cache key: "${quranComRecitationId}_${surahNumber}" -> Map<ayahNumberInSurah, List<WordTimingRange>>
    private val segmentCache = ConcurrentHashMap<String, Map<Int, List<WordTimingRange>>>()
    private val failedKeys = ConcurrentHashMap.newKeySet<String>()

    /**
     * Checks whether a token is purely standalone Quranic stop/ornament marks (Waqf/Hizb/Sajdah)
     * that should NOT count as a spoken word when mapping audio segments.
     */
    private fun isStandaloneMarkToken(token: String): Boolean {
        if (token.isBlank()) return true
        return token.all { ch ->
            val code = ch.code
            code in 0x06D6..0x06ED || code == 0xFD3E || code == 0xFD3F ||
                ch == '۝' || ch == '۞' || ch == '۩' || ch.isDigit() || ch in '٠'..'٩'
        }
    }

    /**
     * Extracts spoken Arabic word tokens with exact character ranges in [displayText].
     */
    fun extractWordTokens(displayText: String): List<WordTokenRange> {
        val tokens = ArrayList<WordTokenRange>()
        var i = 0
        val len = displayText.length
        var spokenIdx = 0
        while (i < len) {
            while (i < len && displayText[i].isWhitespace()) i++
            if (i >= len) break
            val start = i
            while (i < len && !displayText[i].isWhitespace()) i++
            val token = displayText.substring(start, i)
            if (!isStandaloneMarkToken(token)) {
                tokens.add(WordTokenRange(spokenIdx, start, i, token))
                spokenIdx++
            }
        }
        return tokens
    }

    /**
     * Computes phonetic / Tajweed-weighted proportional word timing fractions [0f..1f]
     * so word highlighting tracks natural recitation cadence for ALL reciters offline or online.
     */
    fun computeWeightedWordTimings(
        tokens: List<WordTokenRange>,
        isMuallim: Boolean = false
    ): List<WordTimingRange> {
        if (tokens.isEmpty()) return emptyList()
        if (tokens.size == 1) {
            return listOf(WordTimingRange(0, 0f, 1f))
        }

        val weights = FloatArray(tokens.size) { idx ->
            estimateWordRecitationWeight(tokens[idx].tokenText)
        }
        val totalWeight = weights.sum().coerceAtLeast(1f)
        // Small leading breath cushion; Muallim leaves slightly wider trailing pause for repetition
        val leadMargin = 0.02f
        val tailMargin = if (isMuallim) 0.14f else 0.025f
        val usableSpan = (1f - leadMargin - tailMargin).coerceAtLeast(0.5f)

        var cursor = leadMargin
        val result = ArrayList<WordTimingRange>(tokens.size)
        for (i in tokens.indices) {
            val share = (weights[i] / totalWeight) * usableSpan
            val start = cursor
            val end = if (i == tokens.lastIndex) (leadMargin + usableSpan) else (cursor + share)
            result.add(WordTimingRange(i, start, end))
            cursor = end
        }
        return result
    }

    private fun estimateWordRecitationWeight(word: String): Float {
        var weight = 0f
        var prevChar: Char? = null
        for (ch in word) {
            when {
                ch == '\u0653' || ch == 'آ' -> weight += 2.2f // Maddah (prolonged Madd)
                ch == '\u0670' || ch == '\u06E4' || ch == '\u06E5' || ch == '\u06E6' || ch == '\u06E7' -> weight += 0.9f
                ch == '\u0651' -> weight += 0.65f // Shaddah gemination
                ch in '\u064B'..'\u064D' || ch in '\u08F0'..'\u08F2' -> weight += 0.45f // Tanween
                ch == '\u0652' && (prevChar == 'ن' || prevChar == 'م') -> weight += 0.45f // Ghunnah/Ikhfa nasalization
                ch in '\u064E'..'\u0650' -> weight += 0.15f // Short vowel
                ch in 'ا'..'ي' || ch == 'ى' || ch == 'ٱ' || ch == 'ة' -> {
                    weight += 1.0f
                    if (ch == 'ا' || ch == 'و' || ch == 'ي' || ch == 'ى') {
                        weight += 0.55f // Potential Madd letter weight
                    }
                }
            }
            if (ch !in '\u064B'..'\u065F' && ch != '\u0670') {
                prevChar = ch
            }
        }
        return weight.coerceAtLeast(1.5f)
    }

    /**
     * Parses Quran.com API v4 `/chapter_recitations/{reciterId}/{chapter}?segments=true` response
     * into normalized per-ayah word timing ranges [0f..1f].
     */
    fun parseQuranComSegmentsJson(jsonString: String): Map<Int, List<WordTimingRange>> {
        val root = JSONObject(jsonString)
        val audioFile = root.optJSONObject("audio_file") ?: return emptyMap()
        val timestamps = audioFile.optJSONArray("timestamps") ?: return emptyMap()
        val result = HashMap<Int, List<WordTimingRange>>(timestamps.length())

        for (i in 0 until timestamps.length()) {
            val ts = timestamps.optJSONObject(i) ?: continue
            val verseKey = ts.optString("verse_key", "")
            val ayahNum = verseKey.substringAfter(':').toIntOrNull() ?: continue
            val verseFrom = ts.optLong("timestamp_from", 0L)
            val verseTo = ts.optLong("timestamp_to", verseFrom)
            val verseDur = (verseTo - verseFrom).toFloat()
            if (verseDur <= 100f) continue

            val segments = ts.optJSONArray("segments") ?: continue
            val ranges = ArrayList<WordTimingRange>(segments.length())
            for (s in 0 until segments.length()) {
                val seg = segments.optJSONArray(s) ?: continue
                if (seg.length() < 3) continue
                val oneBasedWordIdx = seg.optInt(0, -1)
                val segFrom = seg.optLong(1, verseFrom)
                val segTo = seg.optLong(2, segFrom)
                if (oneBasedWordIdx < 1 || segTo < segFrom) continue
                val startFrac = ((segFrom - verseFrom).toFloat() / verseDur).coerceIn(0f, 1f)
                val endFrac = ((segTo - verseFrom).toFloat() / verseDur).coerceIn(startFrac, 1f)
                ranges.add(WordTimingRange(oneBasedWordIdx - 1, startFrac, endFrac))
            }
            if (ranges.isNotEmpty()) {
                result[ayahNum] = ranges.sortedBy { it.wordIndex }
            }
        }
        return result
    }

    suspend fun getOrFetchSurahSegments(
        surahNumber: Int,
        quranComRecitationId: Int?
    ): Map<Int, List<WordTimingRange>> {
        if (quranComRecitationId == null || surahNumber !in 1..114) return emptyMap()
        val cacheKey = "${quranComRecitationId}_$surahNumber"
        segmentCache[cacheKey]?.let { return it }
        if (cacheKey in failedKeys) return emptyMap()

        return withContext(Dispatchers.IO) {
            try {
                val url = "https://api.quran.com/api/v4/chapter_recitations/$quranComRecitationId/$surahNumber?segments=true"
                val request = Request.Builder()
                    .url(url)
                    .header("Accept", "application/json")
                    .header("User-Agent", "QuranCompanionAndroid/1.0")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        failedKeys.add(cacheKey)
                        return@withContext emptyMap()
                    }
                    val body = response.body?.string().orEmpty()
                    val parsed = parseQuranComSegmentsJson(body)
                    if (parsed.isNotEmpty()) {
                        segmentCache[cacheKey] = parsed
                    }
                    parsed
                }
            } catch (_: Exception) {
                failedKeys.add(cacheKey)
                emptyMap()
            }
        }
    }

    /**
     * Resolves the 0-based active spoken word index for the current playback [progressFraction].
     */
    fun activeWordIndexFor(
        progressFraction: Float,
        ranges: List<WordTimingRange>
    ): Int {
        if (ranges.isEmpty()) return -1
        val p = progressFraction.coerceIn(0f, 1f)
        for (range in ranges) {
            if (p >= range.startFraction && p <= range.endFraction) {
                return range.wordIndex
            }
        }
        // If between segments (brief pause), keep the most recently started word highlighted
        val started = ranges.lastOrNull { p >= it.startFraction }
        return started?.wordIndex ?: ranges.first().wordIndex
    }

    /**
     * Computes the exact character range in [displayText] of the currently recited word.
     */
    fun resolveActiveWordCharRange(
        displayText: String,
        progressFraction: Float,
        remoteSegments: List<WordTimingRange>? = null,
        isMuallim: Boolean = false
    ): IntRange? {
        val tokens = extractWordTokens(displayText)
        if (tokens.isEmpty()) return null

        val useRemote = !remoteSegments.isNullOrEmpty() &&
            kotlin.math.abs(remoteSegments.size - tokens.size) <= 2
        val effectiveTimings = if (useRemote) {
            remoteSegments!!
        } else {
            computeWeightedWordTimings(tokens, isMuallim = isMuallim)
        }
        val activeIdx = activeWordIndexFor(progressFraction, effectiveTimings)
            .coerceIn(0, tokens.lastIndex)
        val token = tokens[activeIdx]
        return token.charStart until token.charEndExclusive
    }

    /**
     * Builds an [AnnotatedString] with Tajweed colors preserved AND word-by-word recitation
     * highlighting applied strictly on whole-word boundaries (preserving Arabic cursive joining).
     */
    fun buildRecitedAyahAnnotatedText(
        rawText: String,
        showTashkeel: Boolean,
        baseColor: Color,
        fontChoice: ArabicFontChoice,
        enableTajweed: Boolean,
        progressFraction: Float,
        remoteSegments: List<WordTimingRange>?,
        isMuallim: Boolean,
        ayahHighlightBg: Color,
        activeWordBg: Color,
        activeWordFg: Color,
        applyAyahBg: Boolean = true
    ): AnnotatedString {
        val cleanText = if (showTashkeel) rawText else ArabicTextUtils.stripTashkeel(rawText)
        val displayText = ArabicTextUtils.prepareForQuranDisplay(cleanText)
        val tajweedBase = ArabicTextUtils.buildTajweedAnnotatedText(
            text = cleanText,
            baseColor = baseColor,
            fontChoice = fontChoice,
            enableTajweed = enableTajweed
        )
        val activeRange = resolveActiveWordCharRange(
            displayText = displayText,
            progressFraction = progressFraction,
            remoteSegments = remoteSegments,
            isMuallim = isMuallim
        )

        return buildAnnotatedString {
            append(tajweedBase)
            if (applyAyahBg && tajweedBase.length > 0) {
                addStyle(
                    style = SpanStyle(background = ayahHighlightBg),
                    start = 0,
                    end = tajweedBase.length
                )
            }
            if (activeRange != null) {
                val safeStart = activeRange.first.coerceIn(0, tajweedBase.length)
                val safeEnd = (activeRange.last + 1).coerceIn(safeStart, tajweedBase.length)
                if (safeEnd > safeStart) {
                    addStyle(
                        style = SpanStyle(
                            background = activeWordBg,
                            color = activeWordFg
                        ),
                        start = safeStart,
                        end = safeEnd
                    )
                }
            }
        }
    }
}
