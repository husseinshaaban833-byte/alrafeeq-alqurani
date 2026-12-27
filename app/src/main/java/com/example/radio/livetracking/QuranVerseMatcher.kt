package com.example.radio.livetracking

import com.example.data.local.QuranCatalog
import com.example.data.model.Ayah
import com.example.util.ArabicTextUtils
import kotlin.math.min

/**
 * Pure-Kotlin Quran Verse Matching engine backed exclusively by verified local [Ayah] records.
 *
 * Uses normalized Arabic tokens for comparison ONLY — canonical [Ayah.textUthmani] is never
 * modified and never replaced by AI-generated text.
 */
class QuranVerseMatcher(ayahs: List<Ayah>) {

    private data class IndexedAyah(
        val ayah: Ayah,
        val key: Long,
        val tokens: List<String>,
        val tokenSet: Set<String>,
        val bigrams: Set<String>,
        val normalizedText: String
    )

    data class MatchCandidate(
        val ayah: Ayah,
        val score: Float,
        val rawTextScore: Float,
        val inferredSignal: RecitationSignal
    )

    sealed interface MatchOutcome {
        data class Confirmed(
            val ayah: Ayah,
            val confidence: Float,
            val signal: RecitationSignal
        ) : MatchOutcome

        data class LowConfidence(
            val bestScore: Float,
            val reason: String,
            val topCandidates: List<MatchCandidate> = emptyList()
        ) : MatchOutcome

        data class NonQuran(val reason: String) : MatchOutcome
    }

    private val entries: List<IndexedAyah>
    private val bySurahAyah: Map<Long, IndexedAyah>
    private val invertedIndex: Map<String, IntArray>

    val size: Int
        get() = entries.size

    init {
        val deduped = LinkedHashMap<Long, Ayah>(ayahs.size)
        for (a in ayahs) {
            if (a.surahNumber in 1..114 && a.numberInSurah >= 1 && a.textUthmani.isNotBlank()) {
                val key = packKey(a.surahNumber, a.numberInSurah)
                // Prefer entries with richer metadata (valid page/juz) if duplicates appear
                val existing = deduped[key]
                if (existing == null || (existing.tafsirMuyassar.isBlank() && a.tafsirMuyassar.isNotBlank())) {
                    deduped[key] = a
                }
            }
        }

        val tempEntries = ArrayList<IndexedAyah>(deduped.size)
        val tempMap = HashMap<Long, IndexedAyah>(deduped.size)
        val tempIndex = HashMap<String, MutableList<Int>>(4096)

        for (ayah in deduped.values) {
            val normalized = ArabicTextUtils.normalizeForSearch(ayah.textUthmani)
            val tokens = tokenize(normalized)
            if (tokens.isEmpty()) continue
            val bigrams = buildBigrams(tokens)
            val key = packKey(ayah.surahNumber, ayah.numberInSurah)
            val entry = IndexedAyah(
                ayah = ayah,
                key = key,
                tokens = tokens,
                tokenSet = tokens.toHashSet(),
                bigrams = bigrams,
                normalizedText = normalized
            )
            val idx = tempEntries.size
            tempEntries.add(entry)
            tempMap[key] = entry
            for (tok in entry.tokenSet) {
                if (tok.length >= 2) {
                    tempIndex.getOrPut(tok) { ArrayList(8) }.add(idx)
                }
            }
        }

        entries = tempEntries
        bySurahAyah = tempMap
        invertedIndex = tempIndex.mapValues { (_, list) -> list.toIntArray() }
    }

    fun match(
        heardArabicText: String,
        isQuranRecitation: Boolean,
        aiConfidence: Float,
        surahHint: Int = 0,
        ayahHint: Int = 0,
        aiSignal: RecitationSignal = RecitationSignal.UNCLEAR,
        previousConfirmed: Pair<Int, Int>? = null
    ): MatchOutcome {
        if (!isQuranRecitation || aiSignal == RecitationSignal.NON_QURAN) {
            return MatchOutcome.NonQuran("لا توجد تلاوة قرآنية حالياً")
        }
        if (entries.isEmpty()) {
            return MatchOutcome.LowConfidence(0f, "فهرس الآيات المحلي غير محمّل بعد")
        }

        val cleanedTranscript = stripOptionalOpeningBasmalaForSearch(
            ArabicTextUtils.normalizeForSearch(heardArabicText)
        )
        val rawTokens = tokenize(cleanedTranscript)
        if (rawTokens.isEmpty()) {
            return MatchOutcome.LowConfidence(0f, "لم تُلتقط كلمات واضحة بعد")
        }
        // Reject single tiny words except known muqatta'at / short surah openings if strongly hinted
        if (rawTokens.size == 1 && rawTokens[0].length < 4 && (surahHint <= 0 || ayahHint <= 0)) {
            return MatchOutcome.LowConfidence(0f, "جارٍ التحقق من موضع التلاوة...")
        }

        val transcriptTokenSet = rawTokens.toHashSet()
        val transcriptBigrams = buildBigrams(rawTokens)
        val transcriptPhrase = rawTokens.joinToString(" ")

        val candidateHitCounts = HashMap<Int, Int>(128)
        for (tok in transcriptTokenSet) {
            val postings = invertedIndex[tok] ?: continue
            // Skip ultra-common stop tokens if there are plenty of rarer tokens
            if (postings.size > 900 && transcriptTokenSet.size >= 4) continue
            for (idx in postings) {
                candidateHitCounts[idx] = (candidateHitCounts[idx] ?: 0) + 1
            }
        }

        // If skipping stop tokens yielded no hits, retry including all tokens
        if (candidateHitCounts.isEmpty()) {
            for (tok in transcriptTokenSet) {
                val postings = invertedIndex[tok] ?: continue
                for (idx in postings) {
                    candidateHitCounts[idx] = (candidateHitCounts[idx] ?: 0) + 1
                }
            }
        }

        // Always include previous context window & AI hint window in candidates
        val candidateIndices = LinkedHashSet<Int>(MAX_CANDIDATES + 16)
        candidateHitCounts.entries
            .sortedByDescending { it.value }
            .take(MAX_CANDIDATES)
            .forEach { candidateIndices.add(it.key) }

        val entryIndexByKey = HashMap<Long, Int>()
        if (previousConfirmed != null || (surahHint in 1..114 && ayahHint >= 1)) {
            // Fast lookup for tiny context neighborhood without scanning entire list when possible
            fun addKeyIfExists(s: Int, a: Int) {
                val entry = bySurahAyah[packKey(s, a)] ?: return
                val idx = entries.indexOf(entry)
                if (idx >= 0) {
                    candidateIndices.add(idx)
                    entryIndexByKey[entry.key] = idx
                }
            }
            if (previousConfirmed != null) {
                val (ps, pa) = previousConfirmed
                for (da in -1..3) {
                    if (pa + da >= 1) addKeyIfExists(ps, pa + da)
                }
                if (ps < 114) {
                    addKeyIfExists(ps + 1, 1)
                }
            }
            if (surahHint in 1..114 && ayahHint >= 1) {
                for (da in -2..2) {
                    if (ayahHint + da >= 1) addKeyIfExists(surahHint, ayahHint + da)
                }
            }
        }

        if (candidateIndices.isEmpty()) {
            return MatchOutcome.LowConfidence(0f, "جارٍ التحقق من موضع التلاوة...")
        }

        val scored = ArrayList<MatchCandidate>(candidateIndices.size)
        for (idx in candidateIndices) {
            val entry = entries[idx]
            val rawTextScore = computeTextSimilarity(
                transcriptTokens = rawTokens,
                transcriptTokenSet = transcriptTokenSet,
                transcriptBigrams = transcriptBigrams,
                transcriptPhrase = transcriptPhrase,
                entry = entry
            )
            if (rawTextScore < MIN_TEXT_CONSIDERATION) continue

            val (contextBonus, inferredSignal) = computeContextBonus(
                candidate = entry.ayah,
                previousConfirmed = previousConfirmed,
                rawTextScore = rawTextScore,
                aiSignal = aiSignal
            )

            // AI hint acts only as a gentle tie-breaker when text actually agrees with the verse
            val hintBonus = if (
                surahHint == entry.ayah.surahNumber &&
                rawTextScore >= 0.48f
            ) {
                if (ayahHint == entry.ayah.numberInSurah) 0.08f
                else if (kotlin.math.abs(ayahHint - entry.ayah.numberInSurah) <= 2) 0.03f
                else 0f
            } else {
                0f
            }

            // Keep unclamped during ranking & margin comparison so context breaks ties even on 100% identical verses
            val totalScore = (rawTextScore + contextBonus + hintBonus).coerceAtLeast(0f)
            scored.add(
                MatchCandidate(
                    ayah = entry.ayah,
                    score = totalScore,
                    rawTextScore = rawTextScore,
                    inferredSignal = inferredSignal
                )
            )
        }

        if (scored.isEmpty()) {
            return MatchOutcome.LowConfidence(0f, "جارٍ التحقق من موضع التلاوة...")
        }

        scored.sortByDescending { it.score }
        val top = scored[0]
        val second = scored.getOrNull(1)

        // Strict threshold check: never hallucinate or guess on weak audio / fragments
        val effectiveConfidence = computeEffectiveConfidence(
            top = top,
            second = second,
            aiConfidence = aiConfidence,
            tokenCount = rawTokens.size
        )

        if (top.rawTextScore < MIN_RAW_TEXT_CONFIRM || effectiveConfidence < MIN_CONFIRM_CONFIDENCE) {
            return MatchOutcome.LowConfidence(
                bestScore = effectiveConfidence,
                reason = "جارٍ التحقق من موضع التلاوة...",
                topCandidates = scored.take(3)
            )
        }

        // Mutashabihat protection: if two verses are indistinguishable (even 100% identical) without context breaking the tie, refuse to guess
        if (second != null && (top.score - second.score) < AMBIGUITY_MARGIN) {
            return MatchOutcome.LowConfidence(
                bestScore = effectiveConfidence,
                reason = "جارٍ تحديد موضع التلاوة بدقة (تشابه بين عدة آيات)...",
                topCandidates = scored.take(3)
            )
        }

        return MatchOutcome.Confirmed(
            ayah = top.ayah,
            confidence = effectiveConfidence,
            signal = top.inferredSignal
        )
    }

    private fun computeTextSimilarity(
        transcriptTokens: List<String>,
        transcriptTokenSet: Set<String>,
        transcriptBigrams: Set<String>,
        transcriptPhrase: String,
        entry: IndexedAyah
    ): Float {
        var matchedTranscriptCount = 0
        for (tok in transcriptTokens) {
            if (tok in entry.tokenSet || entry.tokens.any { fuzzyTokenMatch(tok, it) }) {
                matchedTranscriptCount++
            }
        }
        val coverage = matchedTranscriptCount.toFloat() / transcriptTokens.size.coerceAtLeast(1)

        var matchedAyahUnique = 0
        for (tok in entry.tokenSet) {
            if (tok in transcriptTokenSet || transcriptTokens.any { fuzzyTokenMatch(it, tok) }) {
                matchedAyahUnique++
            }
        }
        val ayahPrecision = matchedAyahUnique.toFloat() / entry.tokenSet.size.coerceAtLeast(1)

        val bigramScore = if (transcriptBigrams.isNotEmpty() && entry.bigrams.isNotEmpty()) {
            val hits = transcriptBigrams.count { it in entry.bigrams }
            hits.toFloat() / transcriptBigrams.size
        } else {
            coverage
        }

        val exactSubstringBoost = if (
            transcriptPhrase.length >= 8 &&
            entry.normalizedText.contains(transcriptPhrase)
        ) {
            0.14f
        } else {
            0f
        }

        // Weighted blend tuned for both full-ayah and mid-ayah live snippets
        val blended = (coverage * 0.46f) + (bigramScore * 0.30f) + (ayahPrecision * 0.24f) + exactSubstringBoost
        return blended.coerceIn(0f, 1f)
    }

    private fun computeContextBonus(
        candidate: Ayah,
        previousConfirmed: Pair<Int, Int>?,
        rawTextScore: Float,
        aiSignal: RecitationSignal
    ): Pair<Float, RecitationSignal> {
        if (previousConfirmed == null || rawTextScore < MIN_CONTEXT_TEXT_FLOOR) {
            return 0f to if (aiSignal == RecitationSignal.UNCLEAR) RecitationSignal.NORMAL else aiSignal
        }
        val (prevSurah, prevAyah) = previousConfirmed
        val prevSurahAyahCount = runCatching { QuranCatalog.getSurah(prevSurah).ayahCount }.getOrDefault(0)

        return when {
            candidate.surahNumber == prevSurah && candidate.numberInSurah == prevAyah + 1 ->
                0.22f to RecitationSignal.NORMAL
            candidate.surahNumber == prevSurah && candidate.numberInSurah == prevAyah ->
                0.20f to RecitationSignal.REPEATED
            candidate.surahNumber == prevSurah && candidate.numberInSurah == prevAyah - 1 ->
                0.13f to RecitationSignal.BACKTRACKED
            candidate.surahNumber == prevSurah && candidate.numberInSurah in (prevAyah + 2)..(prevAyah + 4) ->
                0.10f to RecitationSignal.NORMAL
            candidate.surahNumber == prevSurah + 1 && candidate.numberInSurah == 1 &&
                (prevSurahAyahCount == 0 || prevAyah >= (prevSurahAyahCount - 2).coerceAtLeast(1)) ->
                0.20f to RecitationSignal.SURAH_TRANSITION
            else -> 0f to if (aiSignal == RecitationSignal.UNCLEAR) RecitationSignal.NORMAL else aiSignal
        }
    }

    private fun computeEffectiveConfidence(
        top: MatchCandidate,
        second: MatchCandidate?,
        aiConfidence: Float,
        tokenCount: Int
    ): Float {
        val clampedAi = aiConfidence.coerceIn(0.25f, 1.0f)
        val marginBoost = if (second == null) {
            0.08f
        } else {
            ((top.score - second.score).coerceIn(0f, 0.25f)) * 0.45f
        }
        val lengthFactor = when {
            tokenCount >= 5 -> 1.0f
            tokenCount == 4 -> 0.96f
            tokenCount == 3 -> 0.91f
            tokenCount == 2 -> 0.84f
            else -> 0.65f
        }
        val combined = ((top.score * 0.78f) + (clampedAi * 0.17f) + marginBoost) * lengthFactor
        return combined.coerceIn(0f, 0.99f)
    }

    private fun fuzzyTokenMatch(a: String, b: String): Boolean {
        if (a == b) return true
        val minLen = min(a.length, b.length)
        if (minLen < 4) return false
        if (kotlin.math.abs(a.length - b.length) > 1) return false
        // Handle slight Uthmani vs standard spelling variations (e.g., dagger alef omission / extra alif)
        val aNoAlif = a.replace("ا", "")
        val bNoAlif = b.replace("ا", "")
        if (aNoAlif.length >= 3 && aNoAlif == bNoAlif) return true
        return levenshteinAtMostOne(a, b)
    }

    private fun levenshteinAtMostOne(a: String, b: String): Boolean {
        val la = a.length
        val lb = b.length
        if (kotlin.math.abs(la - lb) > 1) return false
        var i = 0
        var j = 0
        var diffs = 0
        while (i < la && j < lb) {
            if (a[i] == b[j]) {
                i++
                j++
            } else {
                diffs++
                if (diffs > 1) return false
                if (la > lb) i++
                else if (lb > la) j++
                else {
                    i++
                    j++
                }
            }
        }
        if (i < la || j < lb) diffs++
        return diffs <= 1
    }

    private fun stripOptionalOpeningBasmalaForSearch(normalized: String): String {
        val prefix = "بسم الله الرحمن الرحيم "
        return if (normalized.startsWith(prefix) && normalized.length > prefix.length + 3) {
            normalized.removePrefix(prefix).trim()
        } else {
            normalized
        }
    }

    private fun tokenize(normalized: String): List<String> {
        if (normalized.isBlank()) return emptyList()
        return normalized.split(' ')
            .map { it.trim().trim('،', '.', ':', '؛', '؟', '!', '"', '\'', '(', ')', '﴿', '﴾', '-') }
            .filter { it.isNotEmpty() }
    }

    private fun buildBigrams(tokens: List<String>): Set<String> {
        if (tokens.size < 2) return emptySet()
        val set = HashSet<String>(tokens.size)
        for (i in 0 until tokens.size - 1) {
            set.add("${tokens[i]}_${tokens[i + 1]}")
        }
        return set
    }

    companion object {
        private const val MAX_CANDIDATES = 180
        private const val MIN_TEXT_CONSIDERATION = 0.28f
        private const val MIN_CONTEXT_TEXT_FLOOR = 0.42f
        private const val MIN_RAW_TEXT_CONFIRM = 0.46f
        private const val MIN_CONFIRM_CONFIDENCE = 0.62f
        private const val AMBIGUITY_MARGIN = 0.06f

        private fun packKey(surah: Int, ayah: Int): Long =
            (surah.toLong() shl 16) or (ayah.toLong() and 0xFFFFL)
    }
}
