package com.example.memorization

import com.example.data.model.Ayah
import com.example.util.ArabicTextUtils
import kotlin.math.min

data class TasmeeTokenBuildResult(
    val tokens: List<TasmeeWordToken>,
    val basmalaStartIndex: Int,
    val basmalaEndIndex: Int
)

data class TasmeeMatchStepResult(
    val newLastRevealedIndex: Int,
    val newActiveWordIndex: Int,
    val consumedSpokenWordCount: Int,
    val newMistakes: List<TasmeeMistakeEntry>,
    val completedAllWords: Boolean
)

object TasmeeWordMatcher {

    private val NON_SPEAKABLE_CHARS = setOf(
        'ۖ', 'ۗ', 'ۘ', 'ۙ', 'ۚ', 'ۛ', 'ۜ', '۞', '۩', '۝', '﴿', '﴾'
    )

    private val BASMALA_WORDS = listOf("بِسْمِ", "اللَّهِ", "الرَّحْمَٰنِ", "الرَّحِيمِ")

    private val UTHMANIC_CANONICAL_REPLACEMENTS = mapOf(
        "صلوه" to "صلاه",
        "الصلوه" to "الصلاه",
        "بالصلوه" to "بالصلاه",
        "زكوه" to "زكاه",
        "الزكوه" to "الزكاه",
        "حيوه" to "حياه",
        "الحيوه" to "الحياه",
        "ابرهيم" to "ابراهيم",
        "ابرهم" to "ابراهيم",
        "اسمعيل" to "اسماعيل",
        "اسحق" to "اسحاق",
        "هرون" to "هارون",
        "سليمن" to "سليمان",
        "عثمن" to "عثمان",
        "سموت" to "سماوات",
        "السموت" to "السماوات",
        "الرحمن" to "الرحمان",
        "رحمن" to "رحمان",
        "ملك" to "مالك",
        "ملكي" to "مالكي",
        "ذالك" to "ذلك",
        "هذا" to "هذا",
        "هذان" to "هذان",
        "هولا" to "هؤلاء",
        "اولئك" to "اولائك",
        "اوليك" to "اولائك",
        "يايها" to "ياايها",
        "ياهل" to "يااهل",
        "ياموسي" to "ياموسي",
        "يس" to "ياسين",
        "الم" to "الفلامميم",
        "المص" to "الفلامميمصاد",
        "الر" to "الفلامرا",
        "كهيعص" to "كافهاياعينصاد",
        "طه" to "طاها",
        "حم" to "حاميم",
        "طسم" to "طاسينميم",
        "طس" to "طاسين",
        "القرءان" to "القران",
        "قرءانا" to "قرانا",
        "ءامنوا" to "امنوا",
        "ءامن" to "امن",
        "عليهمو" to "عليهم",
        "اليهمو" to "اليهم",
        "منهمو" to "منهم",
        "انتمو" to "انتم",
        "لكمو" to "لكم",
        "لنا" to "لنا",
        "ننجي" to "ننجي",
        "الصراط" to "الصراط",
        "الصرط" to "الصراط",
        "صرط" to "صراط"
    )

    fun buildTokensForAyahs(
        ayahs: List<Ayah>,
        includeOpeningBasmalaHeader: Boolean
    ): TasmeeTokenBuildResult {
        if (ayahs.isEmpty()) {
            return TasmeeTokenBuildResult(emptyList(), -1, -1)
        }
        val tokens = mutableListOf<TasmeeWordToken>()
        var basmalaStart = -1
        var basmalaEnd = -1

        val firstAyah = ayahs.first()
        if (includeOpeningBasmalaHeader &&
            firstAyah.numberInSurah == 1 &&
            firstAyah.surahNumber != 1 &&
            firstAyah.surahNumber != 9
        ) {
            basmalaStart = 0
            BASMALA_WORDS.forEach { w ->
                val norm = normalizeQuranForSpeech(w)
                tokens += TasmeeWordToken(
                    globalIndex = tokens.size,
                    surahNumber = firstAyah.surahNumber,
                    ayahNumber = 0,
                    pageNumber = firstAyah.page,
                    rawWord = w,
                    normalizedWord = norm,
                    skeletonWord = toConsonantSkeleton(norm),
                    isSpeakable = true,
                    isBasmalaToken = true,
                    baseLetterCount = norm.length.coerceAtLeast(2)
                )
            }
            basmalaEnd = tokens.lastIndex
        }

        ayahs.forEach { ayah ->
            // In multi-surah modes, if a mid-list Surah starts at Ayah 1, insert Basmala tokens too
            if (ayah != firstAyah &&
                ayah.numberInSurah == 1 &&
                ayah.surahNumber != 1 &&
                ayah.surahNumber != 9
            ) {
                BASMALA_WORDS.forEach { w ->
                    val norm = normalizeQuranForSpeech(w)
                    tokens += TasmeeWordToken(
                        globalIndex = tokens.size,
                        surahNumber = ayah.surahNumber,
                        ayahNumber = 0,
                        pageNumber = ayah.page,
                        rawWord = w,
                        normalizedWord = norm,
                        skeletonWord = toConsonantSkeleton(norm),
                        isSpeakable = true,
                        isBasmalaToken = true,
                        baseLetterCount = norm.length.coerceAtLeast(2)
                    )
                }
            }

            val cleanedText = ArabicTextUtils.stripLeadingBasmalaIfPresent(
                surahNumber = ayah.surahNumber,
                ayahNumberInSurah = ayah.numberInSurah,
                text = ayah.textUthmani
            )
            val splitWords = cleanedText.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            splitWords.forEach { rawWord ->
                val norm = normalizeQuranForSpeech(rawWord)
                val onlyNonSpeakable = rawWord.all { it in NON_SPEAKABLE_CHARS || !it.isLetterOrDigit() } || norm.isBlank()
                tokens += TasmeeWordToken(
                    globalIndex = tokens.size,
                    surahNumber = ayah.surahNumber,
                    ayahNumber = ayah.numberInSurah,
                    pageNumber = ayah.page,
                    rawWord = rawWord,
                    normalizedWord = norm,
                    skeletonWord = toConsonantSkeleton(norm),
                    isSpeakable = !onlyNonSpeakable,
                    isBasmalaToken = false,
                    baseLetterCount = norm.length.coerceAtLeast(rawWord.length.coerceIn(2, 10))
                )
            }
        }

        return TasmeeTokenBuildResult(
            tokens = tokens,
            basmalaStartIndex = basmalaStart,
            basmalaEndIndex = basmalaEnd
        )
    }

    fun normalizeQuranForSpeech(input: String): String {
        val base = ArabicTextUtils.normalizeForSearch(input)
            .replace(Regex("[^\\p{IsArabic}0-9\\s]"), "")
            .trim()
        if (base.isEmpty()) return ""
        val words = base.split(Regex("\\s+")).filter { it.isNotBlank() }
        return words.joinToString(" ") { token ->
            var canonical = UTHMANIC_CANONICAL_REPLACEMENTS[token] ?: token
            if (canonical.startsWith("و") && canonical.length > 3) {
                val tail = canonical.substring(1)
                val mappedTail = UTHMANIC_CANONICAL_REPLACEMENTS[tail]
                if (mappedTail != null) canonical = "و$mappedTail"
            }
            if (canonical.endsWith("و") && canonical.length >= 4 && (canonical.endsWith("همو") || canonical.endsWith("كمو"))) {
                canonical = canonical.dropLast(1)
            }
            canonical
        }
    }

    private fun toConsonantSkeleton(normalized: String): String {
        if (normalized.length <= 2) return normalized
        val sb = StringBuilder(normalized.length)
        normalized.forEachIndexed { idx, ch ->
            // Strip medial alef (ا) to reconcile Uthmanic omitted alefs like الصالحات vs الصلحت / الكتاب vs الكتب
            if (idx > 0 && idx < normalized.lastIndex && ch == 'ا') {
                return@forEachIndexed
            }
            sb.append(ch)
        }
        return sb.toString()
    }

    fun wordsMatch(expected: TasmeeWordToken, spokenRaw: String, strictMode: Boolean): Boolean {
        val spokenNorm = normalizeQuranForSpeech(spokenRaw)
        if (spokenNorm.isBlank() || expected.normalizedWord.isBlank()) return false
        if (expected.normalizedWord == spokenNorm) return true

        val spokenCompact = spokenNorm.replace(" ", "")
        val expectedCompact = expected.normalizedWord.replace(" ", "")
        if (expectedCompact == spokenCompact) return true

        val spokenSkeleton = toConsonantSkeleton(spokenCompact)
        if (expected.skeletonWord.isNotBlank() && expected.skeletonWord == spokenSkeleton) return true

        if (strictMode) {
            return levenshteinDistance(expectedCompact, spokenCompact) <= 1 &&
                minOf(expectedCompact.length, spokenCompact.length) >= 4
        }

        // Gentle ASR noise tolerance based on word length
        val maxLen = maxOf(expectedCompact.length, spokenCompact.length)
        val dist = levenshteinDistance(expectedCompact, spokenCompact)
        val skelDist = levenshteinDistance(expected.skeletonWord, spokenSkeleton)
        return when {
            maxLen <= 2 -> dist == 0 || skelDist == 0
            maxLen <= 4 -> dist <= 1 || skelDist <= 1
            else -> dist <= 2 || skelDist <= 1 || (dist.toFloat() / maxLen.toFloat()) <= 0.34f
        }
    }

    /**
     * Advances cursor across [tokens] starting from [currentLastRevealed] using newly received
     * spoken tokens starting at [alreadyConsumedSpokenCount].
     */
    fun matchIncremental(
        spokenTranscript: String,
        tokens: List<TasmeeWordToken>,
        currentLastRevealed: Int,
        alreadyConsumedSpokenCount: Int,
        strictMode: Boolean,
        allowBasmalaSkip: Boolean,
        elapsedSeconds: Int,
        lastMistakeCursor: Int
    ): TasmeeMatchStepResult {
        if (tokens.isEmpty()) {
            return TasmeeMatchStepResult(currentLastRevealed, 0, alreadyConsumedSpokenCount, emptyList(), false)
        }

        val spokenWords = spokenTranscript
            .trim()
            .split(Regex("\\s+"))
            .map { normalizeQuranForSpeech(it) }
            .filter { it.isNotBlank() }

        if (spokenWords.isEmpty() || alreadyConsumedSpokenCount >= spokenWords.size) {
            val nextActive = findNextSpeakableIndex(tokens, currentLastRevealed + 1)
            return TasmeeMatchStepResult(
                newLastRevealedIndex = currentLastRevealed,
                newActiveWordIndex = nextActive,
                consumedSpokenWordCount = spokenWords.size.coerceAtMost(alreadyConsumedSpokenCount),
                newMistakes = emptyList(),
                completedAllWords = nextActive >= tokens.size
            )
        }

        var revealedIdx = currentLastRevealed
        var cursor = findNextSpeakableIndex(tokens, revealedIdx + 1)
        var spokenIdx = alreadyConsumedSpokenCount.coerceAtLeast(0)
        val newMistakes = mutableListOf<TasmeeMistakeEntry>()
        var mistakeRecordedForCursor = lastMistakeCursor

        while (spokenIdx < spokenWords.size && cursor < tokens.size) {
            val spoken = spokenWords[spokenIdx]
            val currentExpected = tokens[cursor]

            // Handle optional Basmala skip if user starts directly with Ayah 1
            if (allowBasmalaSkip && currentExpected.isBasmalaToken && !wordsMatch(currentExpected, spoken, strictMode)) {
                val firstRealAyahIdx = tokens.indexOfFirst { !it.isBasmalaToken && it.isSpeakable && it.globalIndex > cursor }
                if (firstRealAyahIdx >= 0 && wordsMatch(tokens[firstRealAyahIdx], spoken, strictMode)) {
                    revealedIdx = firstRealAyahIdx
                    cursor = findNextSpeakableIndex(tokens, revealedIdx + 1)
                    spokenIdx++
                    continue
                }
            }

            // 1. Direct match on active word
            if (wordsMatch(currentExpected, spoken, strictMode)) {
                revealedIdx = cursor
                cursor = findNextSpeakableIndex(tokens, revealedIdx + 1)
                spokenIdx++
                continue
            }

            // 2. Two-spoken-words merged into one Uthmanic token (e.g. ASR "يا ايها" vs "يأَيُّهَا")
            if (spokenIdx + 1 < spokenWords.size) {
                val mergedSpoken = "${spokenWords[spokenIdx]}${spokenWords[spokenIdx + 1]}"
                if (wordsMatch(currentExpected, mergedSpoken, strictMode)) {
                    revealedIdx = cursor
                    cursor = findNextSpeakableIndex(tokens, revealedIdx + 1)
                    spokenIdx += 2
                    continue
                }
            }

            // 3. One-spoken-word covers two Uthmanic tokens (e.g. "وان" vs "وَ أَن" or "يأيها" split)
            val nextSpeakableAfter = findNextSpeakableIndex(tokens, cursor + 1)
            if (nextSpeakableAfter < tokens.size) {
                val mergedExpected = tokens[cursor].normalizedWord + tokens[nextSpeakableAfter].normalizedWord
                if (mergedExpected == spoken.replace(" ", "")) {
                    revealedIdx = nextSpeakableAfter
                    cursor = findNextSpeakableIndex(tokens, revealedIdx + 1)
                    spokenIdx++
                    continue
                }
            }

            // 4. Small lookahead window (up to 2 words ahead) in case ASR dropped an unstressed particle
            val lookaheadLimit = if (strictMode) 1 else 2
            var matchedAheadIndex = -1
            var checkIdx = cursor
            for (step in 1..lookaheadLimit) {
                checkIdx = findNextSpeakableIndex(tokens, checkIdx + 1)
                if (checkIdx >= tokens.size) break
                if (wordsMatch(tokens[checkIdx], spoken, strictMode)) {
                    matchedAheadIndex = checkIdx
                    break
                }
            }

            if (matchedAheadIndex >= 0) {
                // Skipped word(s) missed -> reveal up to matched word and count 1 mistake if significant
                if (mistakeRecordedForCursor != cursor) {
                    newMistakes += TasmeeMistakeEntry(
                        ayahNumber = currentExpected.ayahNumber.coerceAtLeast(1),
                        expectedWord = currentExpected.rawWord,
                        spokenWord = spoken,
                        timestampSeconds = elapsedSeconds
                    )
                    mistakeRecordedForCursor = cursor
                }
                revealedIdx = matchedAheadIndex
                cursor = findNextSpeakableIndex(tokens, revealedIdx + 1)
                spokenIdx++
                continue
            }

            // 5. Mismatch on current word: record mistake once for this cursor position and consume ASR token
            if (spoken.length >= 2 && mistakeRecordedForCursor != cursor) {
                newMistakes += TasmeeMistakeEntry(
                    ayahNumber = currentExpected.ayahNumber.coerceAtLeast(1),
                    expectedWord = currentExpected.rawWord,
                    spokenWord = spoken,
                    timestampSeconds = elapsedSeconds
                )
                mistakeRecordedForCursor = cursor
            }
            spokenIdx++
        }

        // Reveal any trailing non-speakable Waqf tokens immediately following the last revealed word
        while (revealedIdx + 1 < tokens.size && !tokens[revealedIdx + 1].isSpeakable) {
            revealedIdx++
        }

        val finalActive = findNextSpeakableIndex(tokens, revealedIdx + 1)
        val allDone = finalActive >= tokens.size && tokens.any { it.isSpeakable }

        return TasmeeMatchStepResult(
            newLastRevealedIndex = revealedIdx,
            newActiveWordIndex = finalActive.coerceAtMost(tokens.size),
            consumedSpokenWordCount = spokenWords.size,
            newMistakes = newMistakes,
            completedAllWords = allDone
        )
    }

    fun findNextSpeakableIndex(tokens: List<TasmeeWordToken>, startFrom: Int): Int {
        var idx = startFrom.coerceAtLeast(0)
        while (idx < tokens.size && !tokens[idx].isSpeakable) {
            idx++
        }
        return idx
    }

    fun findPreviousRewindIndex(tokens: List<TasmeeWordToken>, currentLastRevealed: Int, wordsBack: Int = 3): Int {
        if (currentLastRevealed < 0 || tokens.isEmpty()) return -1
        var count = 0
        var idx = currentLastRevealed.coerceAtMost(tokens.lastIndex)
        while (idx >= 0 && count < wordsBack) {
            if (tokens[idx].isSpeakable) {
                count++
            }
            idx--
        }
        return idx
    }

    private fun levenshteinDistance(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        val prev = IntArray(b.length + 1) { it }
        val curr = IntArray(b.length + 1)
        for (i in 1..a.length) {
            curr[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = min(
                    min(curr[j - 1] + 1, prev[j] + 1),
                    prev[j - 1] + cost
                )
            }
            for (j in 0..b.length) prev[j] = curr[j]
        }
        return prev[b.length]
    }
}
