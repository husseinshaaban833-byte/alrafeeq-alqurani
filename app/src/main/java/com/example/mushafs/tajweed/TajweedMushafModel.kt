package com.example.mushafs.tajweed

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
 * Profile & metadata for the bundled 604-page Dar Al-Ma'rifah Tajweed Mushaf
 * (مصحف التجويد الملوّن مع كلمات القرآن تفسير وبيان على الهامش).
 */
object TajweedMushafProfile {
    const val MUSHAF_ID = "tajweed_colored_604"
    const val TOTAL_PAGES = 604

    const val ASSET_DIR = "mushafs/tajweed_pages"
    const val EXTRAS_ASSET_DIR = "mushafs/tajweed_extras"

    const val ARABIC_TITLE = "مصحف التجويد الملوّن"
    const val SHORT_ARABIC_TITLE = "مصحف التجويد"
    const val ENGLISH_TITLE = "Tajweed Colored Mushaf (Dar Al-Ma'rifah)"
    const val DESCRIPTION =
        "النسخة الأصلية المصوّرة لـ «مصحف التجويد» برسم عثمان طه مع الترميز اللوني لـ ٢٨ حكماً تجويدياً وهامش «كلمات القرآن تفسير وبيان»، كاملاً من الفاتحة إلى الناس ويعمل بدون إنترنت."
    const val RIWAYAH = "حفص عن عاصم"
    const val SCRIPT_LABEL = "رسم عثماني ملوّن (٦٠٤ صفحة • أوفلاين)"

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
        accentColorHex = 0xFF145A32L,
        secondaryColorHex = 0xFFD4AF37L,
        badgeText = "٦٠٤ صفحة • تجويد ملوّن + تفسير الكلمات",
        supportsSearch = true,
        supportsAudio = true,
        supportsBookmarks = true,
        supportsLastPosition = true
    )

    fun pageFileName(pageNumber: Int): String {
        val safe = pageNumber.coerceIn(1, TOTAL_PAGES)
        return String.format(Locale.US, "page_%03d.jpg", safe)
    }

    fun assetPathForPage(pageNumber: Int): String = "$ASSET_DIR/${pageFileName(pageNumber)}"

    fun extraAssetPath(extra: TajweedExtraPage): String = "$EXTRAS_ASSET_DIR/${extra.fileName}"
}

/**
 * Bundled authentic front/back matter pages from the uploaded Dar Al-Ma'rifah Tajweed Mushaf.
 */
enum class TajweedExtraPage(val fileName: String, val arabicTitle: String, val subtitle: String) {
    TAJWEED_WHEEL(
        fileName = "tajweed_wheel.jpg",
        arabicTitle = "دليل الألوان (٢٨ حكماً)",
        subtitle = "ترميز الألوان الثلاثة الرئيسية والرمادي للأحكام التجويدية"
    ),
    TAJWEED_EXAMPLE(
        fileName = "tajweed_example.jpg",
        arabicTitle = "مثال توضيحي",
        subtitle = "تطبيق عملي للأحكام التجويدية المرمّزة على سورة لقمان"
    ),
    COVER(
        fileName = "cover.jpg",
        arabicTitle = "غلاف المصحف",
        subtitle = "مصحف التجويد • كلمات القرآن تفسير وبيان على الهامش"
    ),
    AZHAR_APPROVAL(
        fileName = "azhar_approval.jpg",
        arabicTitle = "تصريح الأزهر الشريف",
        subtitle = "موافقة لجنة مراجعة المصاحف بمجمع البحوث الإسلامية"
    ),
    DUA_KHATM_1(
        fileName = "dua_khatm_1.jpg",
        arabicTitle = "دعاء ختم القرآن (١)",
        subtitle = "صفحة أ"
    ),
    DUA_KHATM_2(
        fileName = "dua_khatm_2.jpg",
        arabicTitle = "دعاء ختم القرآن (٢)",
        subtitle = "صفحة ب"
    )
}

@Immutable
data class TajweedPageHeaderInfo(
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
 * Color key entry reflecting the exact Dar Al-Ma'rifah Tajweed color legend printed on every page.
 */
@Immutable
data class TajweedColorRule(
    val colorHex: Long,
    val title: String,
    val detail: String
)

val TajweedColorLegend: List<TajweedColorRule> = listOf(
    TajweedColorRule(0xFFB71C1CL, "أحمر قانٍ", "مد لازم (٦ حركات لزوماً)"),
    TajweedColorRule(0xFFD32F2FL, "أحمر", "مد واجب متصل / منفصل (٤ أو ٥ حركات)"),
    TajweedColorRule(0xFFEF6C00L, "برتقالي", "مد عارض للسكون / لين / صلة كبرى (٢ أو ٤ أو ٦ حركات)"),
    TajweedColorRule(0xFFD4A017L, "كموني / ذهبي", "مد طبيعي / صلة صغرى / ألف خنجرية (حركتان)"),
    TajweedColorRule(0xFF2E7D32L, "أخضر", "إخفاء، إدغام بغنة، إقلاب، نون وميم مشددتان (حركتان)"),
    TajweedColorRule(0xFF757575L, "رمادي", "حروف لا تُلفظ (إدغام كامل، همزة وصل، لام شمسية)"),
    TajweedColorRule(0xFF1A237EL, "أزرق داكن", "تفخيم الراء"),
    TajweedColorRule(0xFF0288D1L, "أزرق فاتح", "قلقلة الحروف الساكنة (ق ط ب ج د)")
)

/**
 * Verified 604-page mapping aligned 1-to-1 with the scanned Dar Al-Ma'rifah Tajweed Mushaf
 * (page 1 = Al-Fatihah, page 2 = Al-Baqarah, page 100 = An-Nisa, page 300 = Al-Kahf,
 * page 411 = Luqman, page 500 = Al-Jathiyah, page 604 = Al-Ikhlas/Al-Falaq/An-Nas).
 */
object TajweedMushafPageMap : MushafPageMap {

    override val totalPages: Int = TajweedMushafProfile.TOTAL_PAGES

    private val surahs: List<SurahInfo> get() = QuranCatalog.surahs
    private val ajza: List<JuzInfo> get() = QuranCatalog.ajza

    fun getSurahInfo(surahNumber: Int): SurahInfo = QuranCatalog.getSurah(surahNumber)

    fun getJuzInfo(juzNumber: Int): JuzInfo =
        ajza.getOrElse(juzNumber.coerceIn(1, 30) - 1) { ajza.first() }

    fun getPageHeaderInfo(pageNumber: Int): TajweedPageHeaderInfo {
        val safePage = pageNumber.coerceIn(1, totalPages)
        val surahObjs = getSurahsOnPage(safePage).map { getSurahInfo(it) }
        val primary = getSurahInfo(getPrimarySurahForPage(safePage))
        val juz = getJuzInfo(getJuzForPage(safePage))
        return TajweedPageHeaderInfo(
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
            getSurahInfo(safeSurah + 1).startPage.coerceIn(startPage, totalPages)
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
}
