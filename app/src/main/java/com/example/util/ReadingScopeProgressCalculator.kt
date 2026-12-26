package com.example.util

import androidx.compose.runtime.Immutable
import com.example.data.local.QuranCatalog
import com.example.data.model.SurahLoadMode
import com.example.mushafs.lazuli569.Lazuli569MushafPageMap
import kotlin.math.roundToInt

@Immutable
data class ScopeProgressMetrics(
    val scope: SurahLoadMode,
    val scopeTitleArabic: String,
    val scopeShortLabel: String,
    val scopeSubtitleArabic: String,
    val completedUnits: Int,
    val totalUnits: Int,
    val remainingUnits: Int,
    val remainingFormatted: String,
    val progressFraction: Float,
    val percentInt: Int,
    val estimatedRemainingSeconds: Int,
    val etaFormatted: String,
    val startGlobalAyah: Int,
    val endGlobalAyah: Int,
    val startPage: Int,
    val endPage: Int
)

@Immutable
data class SeekAyahTarget(
    val surahNumber: Int,
    val ayahNumber: Int,
    val globalAyah: Int,
    val pageNumber: Int
)

object ReadingScopeProgressCalculator {

    const val TOTAL_QURAN_AYAHS = 6236
    const val MADINAH_TOTAL_PAGES = 604
    const val MIN_SCROLL_SPEED = 0.5f
    const val MAX_SCROLL_SPEED = 3.0f

    // Average calm reading pace at 1.0x multiplier
    private const val SECONDS_PER_AYAH_AT_1X = 7.5f
    private const val SECONDS_PER_PAGE_AT_1X = 105f

    private val surahCumulativeOffset: IntArray by lazy {
        IntArray(115).also { offsets ->
            var sum = 0
            for (i in 1..114) {
                offsets[i] = sum
                sum += QuranCatalog.surahs[i - 1].ayahCount
            }
        }
    }

    fun fromGlobalAyah(globalAyah: Int): Pair<Int, Int> {
        val g = globalAyah.coerceIn(1, TOTAL_QURAN_AYAHS)
        for (i in 1..114) {
            val start = surahCumulativeOffset[i] + 1
            val end = surahCumulativeOffset[i] + QuranCatalog.surahs[i - 1].ayahCount
            if (g in start..end) {
                return i to (g - surahCumulativeOffset[i])
            }
        }
        return 114 to 6
    }

    fun speedCategoryLabel(speedMultiplier: Float): String = when {
        speedMultiplier < 0.85f -> "بطيء"
        speedMultiplier <= 1.35f -> "متوسط"
        speedMultiplier <= 2.15f -> "سريع"
        else -> "فائق"
    }

    fun formatSpeedBadge(speedMultiplier: Float): String {
        val clamped = speedMultiplier.coerceIn(MIN_SCROLL_SPEED, MAX_SCROLL_SPEED)
        val roundedTenth = (clamped * 10f).roundToInt() / 10f
        val ascii = String.format(java.util.Locale.US, "%.1f", roundedTenth)
        return "${ArabicTextUtils.convertDigitsToArabicIndic(ascii)}×"
    }

    fun formatRemainingTimeArabic(seconds: Int): String {
        if (seconds <= 0) return "مكتمل"
        if (seconds < 60) {
            return "~${ArabicTextUtils.toArabicDigits(seconds.coerceAtLeast(1))} ث"
        }
        val totalMinutes = (seconds / 60.0).roundToInt().coerceAtLeast(1)
        if (totalMinutes < 60) {
            return "~${ArabicTextUtils.toArabicDigits(totalMinutes)} د"
        }
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        return if (mins == 0) {
            "~${ArabicTextUtils.toArabicDigits(hours)} س"
        } else {
            "~${ArabicTextUtils.toArabicDigits(hours)} س ${ArabicTextUtils.toArabicDigits(mins)} د"
        }
    }

    fun computeMadinahMetrics(
        scope: SurahLoadMode,
        surahNumber: Int,
        ayahNumber: Int,
        pageNumber: Int,
        speedMultiplier: Float,
        isAutoScrolling: Boolean = true
    ): ScopeProgressMetrics {
        val safeSurah = surahNumber.coerceIn(1, 114)
        val surahInfo = QuranCatalog.getSurah(safeSurah)
        val safeAyah = ayahNumber.coerceIn(1, surahInfo.ayahCount)
        val globalAyah = QuranCatalog.getGlobalAyahNumber(safeSurah, safeAyah)
        val safePage = pageNumber.coerceIn(1, MADINAH_TOTAL_PAGES)

        val ajza = QuranCatalog.ajza
        val currentJuzIdx = ajza.indexOfLast {
            QuranCatalog.getGlobalAyahNumber(it.startSurahNumber, it.startAyah) <= globalAyah
        }.coerceAtLeast(0)
        val currentJuz = ajza[currentJuzIdx]
        val nextJuz = ajza.getOrNull(currentJuzIdx + 1)

        val juzStartG = QuranCatalog.getGlobalAyahNumber(currentJuz.startSurahNumber, currentJuz.startAyah)
        val juzEndG = if (nextJuz != null) {
            (QuranCatalog.getGlobalAyahNumber(nextJuz.startSurahNumber, nextJuz.startAyah) - 1)
                .coerceAtLeast(juzStartG)
        } else {
            TOTAL_QURAN_AYAHS
        }
        val juzStartPage = currentJuz.startPage
        val juzEndPage = if (nextJuz != null) {
            (nextJuz.startPage - 1).coerceAtLeast(juzStartPage)
        } else {
            MADINAH_TOTAL_PAGES
        }
        val juzAyahSpan = (juzEndG - juzStartG + 1).coerceAtLeast(1)
        val juzPageSpan = (juzEndPage - juzStartPage + 1).coerceAtLeast(1)

        // Exact 8-part Rub' & 2-part Hizb partition inside the Juz boundaries
        val quarterInJuz = (((globalAyah - juzStartG).toLong() * 8L) / juzAyahSpan.toLong())
            .toInt()
            .coerceIn(0, 7)
        val hizbInJuz = quarterInJuz / 4
        val globalHizbNumber = (currentJuz.number - 1) * 2 + hizbInJuz + 1
        val globalQuarterNumber = (currentJuz.number - 1) * 8 + quarterInJuz + 1
        val quarterInHizb = (quarterInJuz % 4) + 1

        val startG: Int
        val endG: Int
        val startP: Int
        val endP: Int
        val titleAr: String
        val shortLabel: String
        val subtitleAr: String
        val displayPagesAsUnit: Boolean

        when (scope) {
            SurahLoadMode.FULL_MEMORY -> {
                startG = 1
                endG = TOTAL_QURAN_AYAHS
                startP = 1
                endP = MADINAH_TOTAL_PAGES
                titleAr = "الختمة الكاملة"
                shortLabel = "القرآن"
                subtitleAr = "ص ${ArabicTextUtils.toArabicDigits(safePage)} من ${ArabicTextUtils.toArabicDigits(MADINAH_TOTAL_PAGES)}"
                displayPagesAsUnit = true
            }
            SurahLoadMode.SINGLE_SURAH -> {
                startG = QuranCatalog.getGlobalAyahNumber(safeSurah, 1)
                endG = QuranCatalog.getGlobalAyahNumber(safeSurah, surahInfo.ayahCount)
                startP = surahInfo.startPage
                val nextSurahStart = QuranCatalog.surahs.getOrNull(safeSurah)?.startPage
                endP = if (nextSurahStart != null) {
                    nextSurahStart.coerceAtLeast(startP)
                } else {
                    MADINAH_TOTAL_PAGES
                }
                titleAr = "سورة ${surahInfo.arabicName}"
                shortLabel = "السورة"
                subtitleAr = "آية ${ArabicTextUtils.toArabicDigits(safeAyah)} / ${ArabicTextUtils.toArabicDigits(surahInfo.ayahCount)}"
                displayPagesAsUnit = false
            }
            SurahLoadMode.JUZ -> {
                startG = juzStartG
                endG = juzEndG
                startP = juzStartPage
                endP = juzEndPage
                titleAr = currentJuz.arabicTitle
                shortLabel = "ج ${ArabicTextUtils.toArabicDigits(currentJuz.number)}"
                subtitleAr = "ص ${ArabicTextUtils.toArabicDigits(safePage)} / ${ArabicTextUtils.toArabicDigits(endP)}"
                displayPagesAsUnit = true
            }
            SurahLoadMode.HIZB -> {
                startG = juzStartG + (hizbInJuz * juzAyahSpan) / 2
                endG = (juzStartG + ((hizbInJuz + 1) * juzAyahSpan) / 2 - 1).coerceAtLeast(startG)
                startP = juzStartPage + (hizbInJuz * juzPageSpan) / 2
                endP = (juzStartPage + ((hizbInJuz + 1) * juzPageSpan) / 2 - 1).coerceAtLeast(startP)
                titleAr = "الحزب ${ArabicTextUtils.toArabicDigits(globalHizbNumber)}"
                shortLabel = "ح ${ArabicTextUtils.toArabicDigits(globalHizbNumber)}"
                subtitleAr = currentJuz.arabicTitle
                displayPagesAsUnit = false
            }
            SurahLoadMode.HIZB_QUARTER -> {
                startG = juzStartG + (quarterInJuz * juzAyahSpan) / 8
                endG = (juzStartG + ((quarterInJuz + 1) * juzAyahSpan) / 8 - 1).coerceAtLeast(startG)
                startP = juzStartPage + (quarterInJuz * juzPageSpan) / 8
                endP = (juzStartPage + ((quarterInJuz + 1) * juzPageSpan) / 8 - 1).coerceAtLeast(startP)
                titleAr = "الربع ${ArabicTextUtils.toArabicDigits(quarterInHizb)} • ح ${ArabicTextUtils.toArabicDigits(globalHizbNumber)}"
                shortLabel = "ر ${ArabicTextUtils.toArabicDigits(globalQuarterNumber)}"
                subtitleAr = "من ${currentJuz.arabicTitle}"
                displayPagesAsUnit = false
            }
        }

        val totalAyahsInScope = (endG - startG + 1).coerceAtLeast(1)
        val ayahOffset = (globalAyah - startG).coerceIn(0, totalAyahsInScope - 1)
        val remainingAyahs = (totalAyahsInScope - 1 - ayahOffset).coerceAtLeast(0)

        val totalPagesInScope = (endP - startP + 1).coerceAtLeast(1)
        val pageOffset = (safePage - startP).coerceIn(0, totalPagesInScope - 1)
        val remainingPages = (totalPagesInScope - 1 - pageOffset).coerceAtLeast(0)

        val progressFraction = if (totalAyahsInScope <= 1) {
            1f
        } else {
            (ayahOffset.toFloat() / (totalAyahsInScope - 1).toFloat()).coerceIn(0f, 1f)
        }
        val percentInt = (progressFraction * 100f).roundToInt().coerceIn(0, 100)

        val effectiveSpeed = if (isAutoScrolling) {
            speedMultiplier.coerceIn(MIN_SCROLL_SPEED, MAX_SCROLL_SPEED)
        } else {
            speedMultiplier.coerceIn(MIN_SCROLL_SPEED, MAX_SCROLL_SPEED)
        }

        val estimatedSeconds = if (remainingAyahs == 0) {
            0
        } else if (displayPagesAsUnit && remainingPages >= 2) {
            ((remainingPages * SECONDS_PER_PAGE_AT_1X) / effectiveSpeed).roundToInt().coerceAtLeast(1)
        } else {
            ((remainingAyahs * SECONDS_PER_AYAH_AT_1X) / effectiveSpeed).roundToInt().coerceAtLeast(1)
        }

        val remainingFormatted = if (displayPagesAsUnit) {
            if (remainingPages == 0) {
                "آخر صفحة"
            } else {
                "متبقي ${ArabicTextUtils.toArabicDigits(remainingPages)} ص"
            }
        } else {
            if (remainingAyahs == 0) {
                "نهاية النطاق"
            } else {
                "متبقي ${ArabicTextUtils.toArabicDigits(remainingAyahs)} آية"
            }
        }

        return ScopeProgressMetrics(
            scope = scope,
            scopeTitleArabic = titleAr,
            scopeShortLabel = shortLabel,
            scopeSubtitleArabic = subtitleAr,
            completedUnits = if (displayPagesAsUnit) pageOffset + 1 else ayahOffset + 1,
            totalUnits = if (displayPagesAsUnit) totalPagesInScope else totalAyahsInScope,
            remainingUnits = if (displayPagesAsUnit) remainingPages else remainingAyahs,
            remainingFormatted = remainingFormatted,
            progressFraction = progressFraction,
            percentInt = percentInt,
            estimatedRemainingSeconds = estimatedSeconds,
            etaFormatted = formatRemainingTimeArabic(estimatedSeconds),
            startGlobalAyah = startG,
            endGlobalAyah = endG,
            startPage = startP,
            endPage = endP
        )
    }

    fun targetAyahForMadinahSeek(
        scope: SurahLoadMode,
        fraction: Float,
        currentSurahNumber: Int,
        currentAyahNumber: Int,
        currentPageNumber: Int
    ): SeekAyahTarget {
        val metrics = computeMadinahMetrics(
            scope = scope,
            surahNumber = currentSurahNumber,
            ayahNumber = currentAyahNumber,
            pageNumber = currentPageNumber,
            speedMultiplier = 1.0f
        )
        val clampedFraction = fraction.coerceIn(0f, 1f)
        val span = (metrics.endGlobalAyah - metrics.startGlobalAyah).coerceAtLeast(0)
        val targetGlobal = (metrics.startGlobalAyah + (span * clampedFraction).roundToInt())
            .coerceIn(metrics.startGlobalAyah, metrics.endGlobalAyah)
        val (targetSurah, targetAyah) = fromGlobalAyah(targetGlobal)
        val pageSpan = (metrics.endPage - metrics.startPage).coerceAtLeast(0)
        val estimatedPage = (metrics.startPage + (pageSpan * clampedFraction).roundToInt())
            .coerceIn(metrics.startPage, metrics.endPage)
        return SeekAyahTarget(
            surahNumber = targetSurah,
            ayahNumber = targetAyah,
            globalAyah = targetGlobal,
            pageNumber = estimatedPage
        )
    }

    fun computeLazuli569Metrics(
        scope: SurahLoadMode,
        currentPage: Int,
        speedMultiplier: Float,
        isAutoScrolling: Boolean = true
    ): ScopeProgressMetrics {
        val totalPages = Lazuli569MushafPageMap.totalPages
        val safePage = currentPage.coerceIn(1, totalPages)
        val primarySurah = Lazuli569MushafPageMap.getPrimarySurahForPage(safePage)
        val surahEntry = Lazuli569MushafPageMap.getSurahEntry(primarySurah)
        val ajza = Lazuli569MushafPageMap.ajza
        val currentJuzIdx = ajza.indexOfLast { it.startPage <= safePage }.coerceAtLeast(0)
        val currentJuz = ajza[currentJuzIdx]
        val nextJuz = ajza.getOrNull(currentJuzIdx + 1)

        val juzStartP = currentJuz.startPage.coerceIn(1, totalPages)
        val juzEndP = if (nextJuz != null) {
            (nextJuz.startPage - 1).coerceIn(juzStartP, totalPages)
        } else {
            totalPages
        }
        val juzPageSpan = (juzEndP - juzStartP + 1).coerceAtLeast(1)

        val quarterInJuz = (((safePage - juzStartP).toLong() * 8L) / juzPageSpan.toLong())
            .toInt()
            .coerceIn(0, 7)
        val hizbInJuz = quarterInJuz / 4
        val globalHizbNumber = (currentJuz.number - 1) * 2 + hizbInJuz + 1
        val globalQuarterNumber = (currentJuz.number - 1) * 8 + quarterInJuz + 1
        val quarterInHizb = (quarterInJuz % 4) + 1

        val startP: Int
        val endP: Int
        val titleAr: String
        val shortLabel: String
        val subtitleAr: String

        when (scope) {
            SurahLoadMode.FULL_MEMORY -> {
                startP = 1
                endP = totalPages
                titleAr = "الختمة الكاملة"
                shortLabel = "القرآن"
                subtitleAr = "ص ${ArabicTextUtils.toArabicDigits(safePage)} من ${ArabicTextUtils.toArabicDigits(totalPages)}"
            }
            SurahLoadMode.SINGLE_SURAH -> {
                startP = surahEntry.bannerStartPage.coerceIn(1, totalPages)
                val nextSurah = Lazuli569MushafPageMap.surahs.getOrNull(primarySurah)
                endP = if (nextSurah != null) {
                    nextSurah.bannerStartPage.coerceIn(startP, totalPages)
                } else {
                    totalPages
                }
                titleAr = "سورة ${surahEntry.arabicName}"
                shortLabel = "السورة"
                subtitleAr = "ص ${ArabicTextUtils.toArabicDigits(safePage)} / ${ArabicTextUtils.toArabicDigits(endP)}"
            }
            SurahLoadMode.JUZ -> {
                startP = juzStartP
                endP = juzEndP
                titleAr = currentJuz.arabicTitle
                shortLabel = "ج ${ArabicTextUtils.toArabicDigits(currentJuz.number)}"
                subtitleAr = "ص ${ArabicTextUtils.toArabicDigits(safePage)} / ${ArabicTextUtils.toArabicDigits(endP)}"
            }
            SurahLoadMode.HIZB -> {
                startP = (juzStartP + (hizbInJuz * juzPageSpan) / 2).coerceIn(juzStartP, juzEndP)
                endP = (juzStartP + ((hizbInJuz + 1) * juzPageSpan) / 2 - 1).coerceIn(startP, juzEndP)
                titleAr = "الحزب ${ArabicTextUtils.toArabicDigits(globalHizbNumber)}"
                shortLabel = "ح ${ArabicTextUtils.toArabicDigits(globalHizbNumber)}"
                subtitleAr = currentJuz.arabicTitle
            }
            SurahLoadMode.HIZB_QUARTER -> {
                startP = (juzStartP + (quarterInJuz * juzPageSpan) / 8).coerceIn(juzStartP, juzEndP)
                endP = (juzStartP + ((quarterInJuz + 1) * juzPageSpan) / 8 - 1).coerceIn(startP, juzEndP)
                titleAr = "الربع ${ArabicTextUtils.toArabicDigits(quarterInHizb)} • ح ${ArabicTextUtils.toArabicDigits(globalHizbNumber)}"
                shortLabel = "ر ${ArabicTextUtils.toArabicDigits(globalQuarterNumber)}"
                subtitleAr = "من ${currentJuz.arabicTitle}"
            }
        }

        val totalPagesInScope = (endP - startP + 1).coerceAtLeast(1)
        val pageOffset = (safePage - startP).coerceIn(0, totalPagesInScope - 1)
        val remainingPages = (totalPagesInScope - 1 - pageOffset).coerceAtLeast(0)
        val progressFraction = if (totalPagesInScope <= 1) {
            1f
        } else {
            (pageOffset.toFloat() / (totalPagesInScope - 1).toFloat()).coerceIn(0f, 1f)
        }
        val percentInt = (progressFraction * 100f).roundToInt().coerceIn(0, 100)

        val effectiveSpeed = speedMultiplier.coerceIn(MIN_SCROLL_SPEED, MAX_SCROLL_SPEED)
        val estimatedSeconds = if (remainingPages == 0) {
            0
        } else {
            ((remainingPages * SECONDS_PER_PAGE_AT_1X) / effectiveSpeed).roundToInt().coerceAtLeast(1)
        }
        val remainingFormatted = if (remainingPages == 0) {
            "آخر صفحة"
        } else {
            "متبقي ${ArabicTextUtils.toArabicDigits(remainingPages)} ص"
        }

        val startRange = Lazuli569MushafPageMap.getAyahRangeForPage(startP).first
        val endRange = Lazuli569MushafPageMap.getAyahRangeForPage(endP).second
        val startG = QuranCatalog.getGlobalAyahNumber(startRange.surahNumber, startRange.ayahNumber)
        val endG = QuranCatalog.getGlobalAyahNumber(endRange.surahNumber, endRange.ayahNumber)
            .coerceAtLeast(startG)

        return ScopeProgressMetrics(
            scope = scope,
            scopeTitleArabic = titleAr,
            scopeShortLabel = shortLabel,
            scopeSubtitleArabic = subtitleAr,
            completedUnits = pageOffset + 1,
            totalUnits = totalPagesInScope,
            remainingUnits = remainingPages,
            remainingFormatted = remainingFormatted,
            progressFraction = progressFraction,
            percentInt = percentInt,
            estimatedRemainingSeconds = estimatedSeconds,
            etaFormatted = formatRemainingTimeArabic(estimatedSeconds),
            startGlobalAyah = startG,
            endGlobalAyah = endG,
            startPage = startP,
            endPage = endP
        )
    }

    fun targetPageForLazuli569Seek(
        scope: SurahLoadMode,
        fraction: Float,
        currentPage: Int
    ): Int {
        val metrics = computeLazuli569Metrics(
            scope = scope,
            currentPage = currentPage,
            speedMultiplier = 1.0f
        )
        val clampedFraction = fraction.coerceIn(0f, 1f)
        val pageSpan = (metrics.endPage - metrics.startPage).coerceAtLeast(0)
        return (metrics.startPage + (pageSpan * clampedFraction).roundToInt())
            .coerceIn(metrics.startPage, metrics.endPage)
    }
}

