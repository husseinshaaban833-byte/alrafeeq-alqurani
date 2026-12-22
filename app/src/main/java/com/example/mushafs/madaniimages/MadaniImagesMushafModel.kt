package com.example.mushafs.madaniimages

import androidx.compose.runtime.Immutable
import com.example.data.local.QuranCatalog
import com.example.data.model.JuzInfo
import com.example.data.model.SurahInfo
import com.example.mushafs.core.MushafAyahRef
import com.example.mushafs.core.MushafDefinition
import com.example.mushafs.core.MushafPageMap
import com.example.mushafs.core.MushafPageSurahSegment
import com.example.mushafs.core.MushafSourceType
import java.util.Locale

/**
 * File 1 of 4 — Model, Profile & 604-Page Madani Mushaf Mapping.
 *
 * Uses full-page PNG images (e.g. `page_440.png`) for exact visual fidelity
 * matching the printed Madinah Mushaf across all Android devices and fonts.
 */
object MadaniImagesMushafProfile {
    const val MUSHAF_ID = "madani_images_604"
    const val TOTAL_PAGES = 604

    /**
     * Optional local asset directory inside `app/src/main/assets/`.
     * Placing `page_001.png` ... `page_604.png` here makes them available offline immediately.
     */
    const val ASSET_DIR = "mushafs/madani_pages"

    /**
     * App-private cache directory inside `context.filesDir` where downloaded pages
     * are saved permanently for offline reading.
     */
    const val CACHE_DIR = "mushafs/madani_pages"

    const val ARABIC_TITLE = "مصحف المدينة المصوّر (٦٠٤ صفحة)"
    const val SHORT_ARABIC_TITLE = "المدينة المصوّر ٦٠٤"
    const val ENGLISH_TITLE = "Madinah Mushaf (Full-Page Images)"
    const val DESCRIPTION =
        "تطابق تام مع المصحف الورقي عبر صور الصفحات الكاملة (page_001.png إلى page_604.png) دون اختلاف الخطوط بين الهواتف، مع تمرير من اليمين لليسار وحفظ الصفحات للقراءة بدون إنترنت."
    const val RIWAYAH = "حفص عن عاصم"
    const val SCRIPT_LABEL = "صور صفحات كاملة (٦٠٤ صفحة • PNG)"

    val definition = MushafDefinition(
        id = MUSHAF_ID,
        arabicTitle = ARABIC_TITLE,
        shortArabicTitle = SHORT_ARABIC_TITLE,
        englishTitle = ENGLISH_TITLE,
        description = DESCRIPTION,
        totalPages = TOTAL_PAGES,
        riwayah = RIWAYAH,
        scriptLabel = SCRIPT_LABEL,
        sourceType = MushafSourceType.MODULAR_IMAGES,
        isRemovable = true,
        accentColorHex = 0xFF0E6B54L,
        secondaryColorHex = 0xFFD4AF37L,
        badgeText = "٦٠٤ صفحة • صور مطابقة للورقي",
        supportsSearch = true,
        supportsAudio = true,
        supportsBookmarks = true,
        supportsLastPosition = true
    )

    /**
     * Local filename convention matching `page_001.png` ... `page_440.png` ... `page_604.png`.
     */
    fun pageFileName(pageNumber: Int): String {
        val safe = pageNumber.coerceIn(1, TOTAL_PAGES)
        return String.format(Locale.US, "page_%03d.png", safe)
    }

    /**
     * Asset path inside `app/src/main/assets/` for pre-bundled page images.
     */
    fun assetPathForPage(pageNumber: Int): String = "$ASSET_DIR/${pageFileName(pageNumber)}"

    /**
     * Ordered list of verified HTTPS CDN mirrors serving authentic 604-page Madani Mushaf PNGs.
     */
    fun remoteUrlsForPage(pageNumber: Int): List<String> {
        val safe = pageNumber.coerceIn(1, TOTAL_PAGES)
        val padded = String.format(Locale.US, "%03d", safe)
        return listOf(
            "https://android.quran.com/data/width_1260/page$padded.png",
            "https://android.quran.com/data/width_1024/page$padded.png",
            "https://cdn.jsdelivr.net/gh/tarekeldeeb/madina_images@w1024/w1024_page$padded.png"
        )
    }
}

/**
 * UI-ready page metadata displayed in the viewer's top bar and bottom bar.
 */
@Immutable
data class MadaniPageHeaderInfo(
    val pageNumber: Int,
    val primarySurah: SurahInfo,
    val surahsOnPage: List<SurahInfo>,
    val juzInfo: JuzInfo
) {
    val surahDisplayLabel: String
        get() = when {
            surahsOnPage.size <= 1 -> "سورة ${primarySurah.arabicName}"
            surahsOnPage.size == 2 -> "${surahsOnPage[0].arabicName} • ${surahsOnPage[1].arabicName}"
            else -> "${surahsOnPage.first().arabicName} - ${surahsOnPage.last().arabicName}"
        }
}

/**
 * Standard 604-page Madinah Mushaf page mapping backed by [QuranCatalog].
 * Supports all 114 surahs, all 30 juz, multi-surah pages (e.g. 604), and ayah lookup.
 */
object MadaniImagesPageMap : MushafPageMap {

    override val totalPages: Int = MadaniImagesMushafProfile.TOTAL_PAGES

    private val surahs: List<SurahInfo> get() = QuranCatalog.surahs
    private val ajza: List<JuzInfo> get() = QuranCatalog.ajza

    fun getSurahInfo(surahNumber: Int): SurahInfo = QuranCatalog.getSurah(surahNumber)

    fun getJuzInfo(juzNumber: Int): JuzInfo =
        ajza.getOrElse(juzNumber.coerceIn(1, 30) - 1) { ajza.first() }

    fun getPageHeaderInfo(pageNumber: Int): MadaniPageHeaderInfo {
        val safePage = pageNumber.coerceIn(1, totalPages)
        val surahObjs = getSurahsOnPage(safePage).map { getSurahInfo(it) }
        val primary = getSurahInfo(getPrimarySurahForPage(safePage))
        val juz = getJuzInfo(getJuzForPage(safePage))
        return MadaniPageHeaderInfo(
            pageNumber = safePage,
            primarySurah = primary,
            surahsOnPage = surahObjs,
            juzInfo = juz
        )
    }

    override fun getSurahStartPage(surahNumber: Int): Int =
        getSurahInfo(surahNumber).startPage.coerceIn(1, totalPages)

    override fun getJuzStartPage(juzNumber: Int): Int =
        getJuzInfo(juzNumber).startPage.coerceIn(1, totalPages)

    override fun getJuzForPage(pageNumber: Int): Int {
        val safePage = pageNumber.coerceIn(1, totalPages)
        return ajza.lastOrNull { it.startPage <= safePage }?.number ?: 1
    }

    override fun getPrimarySurahForPage(pageNumber: Int): Int {
        val safePage = pageNumber.coerceIn(1, totalPages)
        return surahs.lastOrNull { it.startPage <= safePage }?.number ?: 1
    }

    override fun getSurahsOnPage(pageNumber: Int): List<Int> {
        val safePage = pageNumber.coerceIn(1, totalPages)
        val startingHere = surahs.filter { it.startPage == safePage }.map { it.number }
        if (startingHere.isNotEmpty()) return startingHere
        return listOf(getPrimarySurahForPage(safePage))
    }

    override fun getPageForAyah(surahNumber: Int, ayahNumber: Int): Int {
        val safeSurah = surahNumber.coerceIn(1, 114)
        val info = getSurahInfo(safeSurah)
        val startPage = info.startPage.coerceIn(1, totalPages)
        val endPage = if (safeSurah < 114) {
            (getSurahInfo(safeSurah + 1).startPage).coerceIn(startPage, totalPages)
        } else {
            totalPages
        }
        val safeAyah = ayahNumber.coerceIn(1, info.ayahCount)
        if (startPage == endPage || info.ayahCount <= 1 || safeAyah == 1) return startPage

        val span = (endPage - startPage).coerceAtLeast(1)
        val ratio = (safeAyah - 1).toDouble() / info.ayahCount.toDouble()
        return (startPage + (ratio * span).toInt()).coerceIn(startPage, endPage)
    }

    override fun getSurahAyahSegmentsOnPage(pageNumber: Int): List<MushafPageSurahSegment> {
        val safePage = pageNumber.coerceIn(1, totalPages)
        val surahNumbers = getSurahsOnPage(safePage)
        return surahNumbers.map { surahNum ->
            val info = getSurahInfo(surahNum)
            val startPage = info.startPage.coerceIn(1, totalPages)
            val endPage = if (surahNum < 114) {
                getSurahInfo(surahNum + 1).startPage.coerceIn(startPage, totalPages)
            } else {
                totalPages
            }
            val startAyah = if (safePage <= startPage) {
                1
            } else {
                val span = (endPage - startPage + 1).coerceAtLeast(1)
                val offset = safePage - startPage
                (((offset.toDouble() / span.toDouble()) * info.ayahCount).toInt() + 1)
                    .coerceIn(1, info.ayahCount)
            }
            val endAyah = if (safePage >= endPage || surahNumbers.size > 1) {
                info.ayahCount
            } else {
                val span = (endPage - startPage + 1).coerceAtLeast(1)
                val offset = safePage - startPage + 1
                (((offset.toDouble() / span.toDouble()) * info.ayahCount).toInt())
                    .coerceIn(startAyah, info.ayahCount)
            }
            MushafPageSurahSegment(
                surahNumber = surahNum,
                surahName = info.arabicName,
                startAyah = startAyah,
                endAyah = endAyah
            )
        }
    }

    override fun getAyahRangeForPage(pageNumber: Int): Pair<MushafAyahRef, MushafAyahRef> {
        val segments = getSurahAyahSegmentsOnPage(pageNumber)
        if (segments.isEmpty()) {
            return MushafAyahRef(1, 1) to MushafAyahRef(1, 7)
        }
        val first = segments.first()
        val last = segments.last()
        return MushafAyahRef(first.surahNumber, first.startAyah) to
            MushafAyahRef(last.surahNumber, last.endAyah)
    }

    /**
     * Returns the inclusive page range belonging to a specific Juz (1..30).
     */
    fun getPageRangeForJuz(juzNumber: Int): IntRange {
        val safeJuz = juzNumber.coerceIn(1, 30)
        val start = getJuzStartPage(safeJuz)
        val end = if (safeJuz < 30) (getJuzStartPage(safeJuz + 1) - 1).coerceAtLeast(start) else totalPages
        return start..end
    }
}
