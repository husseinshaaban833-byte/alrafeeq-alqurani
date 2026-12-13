package com.example.mushafs.lazuli569

import androidx.compose.runtime.Immutable
import com.example.mushafs.core.MushafAyahRef
import com.example.mushafs.core.MushafPageMap
import com.example.mushafs.core.MushafPageSurahSegment

@Immutable
data class Lazuli569SurahEntry(
    val number: Int,
    val arabicName: String,
    val ayahCount: Int,
    val bannerStartPage: Int,
    val firstAyahPage: Int,
    val juzNumber: Int
)

@Immutable
data class Lazuli569JuzEntry(
    val number: Int,
    val arabicTitle: String,
    val startSurahNumber: Int,
    val startSurahName: String,
    val startAyah: Int,
    val startPage: Int
)

/**
 * Independent 569-page map extracted directly from Holy-Quran-Mushaf_073981fc.pdf.
 * Completely self-contained so it never reads or modifies the 604-page Madinah Mushaf catalog.
 */
object Lazuli569MushafPageMap : MushafPageMap {

    override val totalPages: Int = Lazuli569MushafProfile.TOTAL_PAGES // 569

    val surahs: List<Lazuli569SurahEntry> = listOf(
        Lazuli569SurahEntry(1, "الفاتحة", 7, 1, 1, 1),
        Lazuli569SurahEntry(2, "البقرة", 286, 2, 2, 1),
        Lazuli569SurahEntry(3, "آل عمران", 200, 45, 45, 3),
        Lazuli569SurahEntry(4, "النساء", 176, 69, 69, 4),
        Lazuli569SurahEntry(5, "المائدة", 120, 95, 96, 6),
        Lazuli569SurahEntry(6, "الأنعام", 165, 115, 115, 7),
        Lazuli569SurahEntry(7, "الأعراف", 206, 136, 136, 8),
        Lazuli569SurahEntry(8, "الأنفال", 75, 160, 160, 9),
        Lazuli569SurahEntry(9, "التوبة", 129, 169, 169, 10),
        Lazuli569SurahEntry(10, "يونس", 109, 187, 187, 11),
        Lazuli569SurahEntry(11, "هود", 123, 199, 199, 11),
        Lazuli569SurahEntry(12, "يوسف", 111, 212, 213, 12),
        Lazuli569SurahEntry(13, "الرعد", 43, 225, 225, 13),
        Lazuli569SurahEntry(14, "إبراهيم", 52, 231, 231, 13),
        Lazuli569SurahEntry(15, "الحجر", 99, 237, 237, 14),
        Lazuli569SurahEntry(16, "النحل", 128, 242, 242, 14),
        Lazuli569SurahEntry(17, "الإسراء", 111, 255, 255, 15),
        Lazuli569SurahEntry(18, "الكهف", 110, 266, 266, 15),
        Lazuli569SurahEntry(19, "مريم", 98, 277, 277, 16),
        Lazuli569SurahEntry(20, "طه", 135, 284, 284, 16),
        Lazuli569SurahEntry(21, "الأنبياء", 112, 294, 294, 17),
        Lazuli569SurahEntry(22, "الحج", 78, 302, 303, 17),
        Lazuli569SurahEntry(23, "المؤمنون", 118, 311, 311, 18),
        Lazuli569SurahEntry(24, "النور", 64, 319, 319, 18),
        Lazuli569SurahEntry(25, "الفرقان", 77, 329, 329, 18),
        Lazuli569SurahEntry(26, "الشعراء", 227, 335, 335, 19),
        Lazuli569SurahEntry(27, "النمل", 93, 345, 345, 19),
        Lazuli569SurahEntry(28, "القصص", 88, 354, 354, 20),
        Lazuli569SurahEntry(29, "العنكبوت", 69, 364, 364, 20),
        Lazuli569SurahEntry(30, "الروم", 60, 371, 371, 21),
        Lazuli569SurahEntry(31, "لقمان", 34, 377, 377, 21),
        Lazuli569SurahEntry(32, "السجدة", 30, 381, 381, 21),
        Lazuli569SurahEntry(33, "الأحزاب", 73, 383, 383, 21),
        Lazuli569SurahEntry(34, "سبأ", 54, 393, 393, 22),
        Lazuli569SurahEntry(35, "فاطر", 45, 399, 399, 22),
        Lazuli569SurahEntry(36, "يس", 83, 404, 404, 22),
        Lazuli569SurahEntry(37, "الصافات", 182, 410, 410, 23),
        Lazuli569SurahEntry(38, "ص", 88, 417, 417, 23),
        Lazuli569SurahEntry(39, "الزمر", 75, 422, 422, 23),
        Lazuli569SurahEntry(40, "غافر", 85, 431, 431, 24),
        Lazuli569SurahEntry(41, "فصلت", 54, 439, 439, 24),
        Lazuli569SurahEntry(42, "الشورى", 53, 445, 445, 25),
        Lazuli569SurahEntry(43, "الزخرف", 89, 451, 451, 25),
        Lazuli569SurahEntry(44, "الدخان", 59, 457, 457, 25),
        Lazuli569SurahEntry(45, "الجاثية", 37, 460, 460, 25),
        Lazuli569SurahEntry(46, "الأحقاف", 35, 464, 464, 26),
        Lazuli569SurahEntry(47, "محمد", 38, 468, 468, 26),
        Lazuli569SurahEntry(48, "الفتح", 29, 472, 472, 26),
        Lazuli569SurahEntry(49, "الحجرات", 18, 477, 477, 26),
        Lazuli569SurahEntry(50, "ق", 45, 479, 479, 26),
        Lazuli569SurahEntry(51, "الذاريات", 60, 482, 482, 26),
        Lazuli569SurahEntry(52, "الطور", 49, 485, 485, 27),
        Lazuli569SurahEntry(53, "النجم", 62, 487, 487, 27),
        Lazuli569SurahEntry(54, "القمر", 55, 490, 490, 27),
        Lazuli569SurahEntry(55, "الرحمن", 78, 493, 493, 27),
        Lazuli569SurahEntry(56, "الواقعة", 96, 496, 496, 27),
        Lazuli569SurahEntry(57, "الحديد", 29, 499, 500, 27),
        Lazuli569SurahEntry(58, "المجادلة", 22, 504, 504, 28),
        Lazuli569SurahEntry(59, "الحشر", 24, 507, 507, 28),
        Lazuli569SurahEntry(60, "الممتحنة", 13, 510, 511, 28),
        Lazuli569SurahEntry(61, "الصف", 14, 513, 513, 28),
        Lazuli569SurahEntry(62, "الجمعة", 11, 515, 515, 28),
        Lazuli569SurahEntry(63, "المنافقون", 11, 516, 516, 28),
        Lazuli569SurahEntry(64, "التغابن", 18, 518, 518, 28),
        Lazuli569SurahEntry(65, "الطلاق", 12, 520, 520, 28),
        Lazuli569SurahEntry(66, "التحريم", 12, 522, 522, 28),
        Lazuli569SurahEntry(67, "الملك", 30, 524, 524, 29),
        Lazuli569SurahEntry(68, "القلم", 52, 526, 526, 29),
        Lazuli569SurahEntry(69, "الحاقة", 52, 529, 529, 29),
        Lazuli569SurahEntry(70, "المعارج", 44, 531, 531, 29),
        Lazuli569SurahEntry(71, "نوح", 28, 533, 533, 29),
        Lazuli569SurahEntry(72, "الجن", 28, 535, 535, 29),
        Lazuli569SurahEntry(73, "المزمل", 20, 537, 537, 29),
        Lazuli569SurahEntry(74, "المدثر", 56, 538, 538, 29),
        Lazuli569SurahEntry(75, "القيامة", 40, 540, 540, 29),
        Lazuli569SurahEntry(76, "الإنسان", 31, 542, 542, 29),
        Lazuli569SurahEntry(77, "المرسلات", 50, 544, 544, 29),
        Lazuli569SurahEntry(78, "النبأ", 40, 545, 545, 30),
        Lazuli569SurahEntry(79, "النازعات", 46, 547, 547, 30),
        Lazuli569SurahEntry(80, "عبس", 42, 548, 549, 30),
        Lazuli569SurahEntry(81, "التكوير", 29, 550, 550, 30),
        Lazuli569SurahEntry(82, "الانفطار", 19, 551, 551, 30),
        Lazuli569SurahEntry(83, "المطففين", 36, 552, 552, 30),
        Lazuli569SurahEntry(84, "الانشقاق", 25, 553, 553, 30),
        Lazuli569SurahEntry(85, "البروج", 22, 554, 554, 30),
        Lazuli569SurahEntry(86, "الطارق", 17, 555, 555, 30),
        Lazuli569SurahEntry(87, "الأعلى", 19, 556, 556, 30),
        Lazuli569SurahEntry(88, "الغاشية", 26, 556, 557, 30),
        Lazuli569SurahEntry(89, "الفجر", 30, 557, 557, 30),
        Lazuli569SurahEntry(90, "البلد", 20, 559, 559, 30),
        Lazuli569SurahEntry(91, "الشمس", 15, 559, 559, 30),
        Lazuli569SurahEntry(92, "الليل", 21, 560, 560, 30),
        Lazuli569SurahEntry(93, "الضحى", 11, 561, 561, 30),
        Lazuli569SurahEntry(94, "الشرح", 8, 561, 561, 30),
        Lazuli569SurahEntry(95, "التين", 8, 562, 562, 30),
        Lazuli569SurahEntry(96, "العلق", 19, 562, 562, 30),
        Lazuli569SurahEntry(97, "القدر", 5, 563, 563, 30),
        Lazuli569SurahEntry(98, "البينة", 8, 563, 563, 30),
        Lazuli569SurahEntry(99, "الزلزلة", 8, 564, 564, 30),
        Lazuli569SurahEntry(100, "العاديات", 11, 564, 564, 30),
        Lazuli569SurahEntry(101, "القارعة", 11, 565, 565, 30),
        Lazuli569SurahEntry(102, "التكاثر", 8, 565, 565, 30),
        Lazuli569SurahEntry(103, "العصر", 3, 566, 566, 30),
        Lazuli569SurahEntry(104, "الهمزة", 9, 566, 566, 30),
        Lazuli569SurahEntry(105, "الفيل", 5, 566, 566, 30),
        Lazuli569SurahEntry(106, "قريش", 4, 567, 567, 30),
        Lazuli569SurahEntry(107, "الماعون", 7, 567, 567, 30),
        Lazuli569SurahEntry(108, "الكوثر", 3, 567, 568, 30),
        Lazuli569SurahEntry(109, "الكافرون", 6, 568, 568, 30),
        Lazuli569SurahEntry(110, "النصر", 3, 568, 568, 30),
        Lazuli569SurahEntry(111, "المسد", 5, 568, 568, 30),
        Lazuli569SurahEntry(112, "الإخلاص", 4, 569, 569, 30),
        Lazuli569SurahEntry(113, "الفلق", 5, 569, 569, 30),
        Lazuli569SurahEntry(114, "الناس", 6, 569, 569, 30)
    )

    val ajza: List<Lazuli569JuzEntry> = listOf(
        Lazuli569JuzEntry(1, "الجزء الأول", 1, "الفاتحة", 1, 1),
        Lazuli569JuzEntry(2, "الجزء الثاني", 2, "البقرة", 142, 20),
        Lazuli569JuzEntry(3, "الجزء الثالث", 2, "البقرة", 253, 38),
        Lazuli569JuzEntry(4, "الجزء الرابع", 3, "آل عمران", 93, 56),
        Lazuli569JuzEntry(5, "الجزء الخامس", 4, "النساء", 24, 74),
        Lazuli569JuzEntry(6, "الجزء السادس", 4, "النساء", 148, 93),
        Lazuli569JuzEntry(7, "الجزء السابع", 5, "المائدة", 82, 109),
        Lazuli569JuzEntry(8, "الجزء الثامن", 6, "الأنعام", 111, 128),
        Lazuli569JuzEntry(9, "الجزء التاسع", 7, "الأعراف", 88, 146),
        Lazuli569JuzEntry(10, "الجزء العاشر", 8, "الأنفال", 41, 164),
        Lazuli569JuzEntry(11, "الجزء الحادي عشر", 9, "التوبة", 93, 181),
        Lazuli569JuzEntry(12, "الجزء الثاني عشر", 11, "هود", 6, 200),
        Lazuli569JuzEntry(13, "الجزء الثالث عشر", 12, "يوسف", 53, 219),
        Lazuli569JuzEntry(14, "الجزء الرابع عشر", 15, "الحجر", 1, 237),
        Lazuli569JuzEntry(15, "الجزء الخامس عشر", 17, "الإسراء", 1, 255),
        Lazuli569JuzEntry(16, "الجزء السادس عشر", 18, "الكهف", 75, 274),
        Lazuli569JuzEntry(17, "الجزء السابع عشر", 21, "الأنبياء", 1, 294),
        Lazuli569JuzEntry(18, "الجزء الثامن عشر", 23, "المؤمنون", 1, 311),
        Lazuli569JuzEntry(19, "الجزء التاسع عشر", 25, "الفرقان", 21, 331),
        Lazuli569JuzEntry(20, "الجزء العشرون", 27, "النمل", 56, 350),
        Lazuli569JuzEntry(21, "الجزء الحادي والعشرون", 29, "العنكبوت", 46, 368),
        Lazuli569JuzEntry(22, "الجزء الثاني والعشرون", 33, "الأحزاب", 31, 387),
        Lazuli569JuzEntry(23, "الجزء الثالث والعشرون", 36, "يس", 28, 406),
        Lazuli569JuzEntry(24, "الجزء الرابع والعشرون", 39, "الزمر", 32, 426),
        Lazuli569JuzEntry(25, "الجزء الخامس والعشرون", 41, "فصلت", 47, 444),
        Lazuli569JuzEntry(26, "الجزء السادس والعشرون", 46, "الأحقاف", 1, 464),
        Lazuli569JuzEntry(27, "الجزء السابع والعشرون", 51, "الذاريات", 31, 483),
        Lazuli569JuzEntry(28, "الجزء الثامن والعشرون", 58, "المجادلة", 1, 504),
        Lazuli569JuzEntry(29, "الجزء التاسع والعشرون", 67, "الملك", 1, 524),
        Lazuli569JuzEntry(30, "الجزء الثلاثون", 78, "النبأ", 1, 545)
    )

    // Cumulative global ayah start offset for each surah (1..114)
    private val surahGlobalOffset: IntArray by lazy {
        IntArray(115).also { offsets ->
            var sum = 0
            for (i in 1..114) {
                offsets[i] = sum
                sum += surahs[i - 1].ayahCount
            }
        }
    }

    private const val TOTAL_QURAN_AYAHS = 6236

    // Exact verified page segments from Holy-Quran-Mushaf_073981fc.pdf
    private val exactPageOverrides: Map<Int, List<MushafPageSurahSegment>> by lazy {
        mapOf(
            1 to listOf(seg(1, 1, 7)),
            2 to listOf(seg(2, 1, 4)),
            3 to listOf(seg(2, 5, 16)),
            556 to listOf(seg(87, 1, 19)),
            557 to listOf(seg(88, 1, 26), seg(89, 1, 3)),
            559 to listOf(seg(89, 25, 30), seg(90, 1, 20), seg(91, 1, 2)),
            560 to listOf(seg(91, 3, 15), seg(92, 1, 17)),
            561 to listOf(seg(92, 18, 21), seg(93, 1, 11), seg(94, 1, 8)),
            562 to listOf(seg(95, 1, 8), seg(96, 1, 14)),
            563 to listOf(seg(96, 15, 19), seg(97, 1, 5), seg(98, 1, 5)),
            564 to listOf(seg(98, 6, 8), seg(99, 1, 8), seg(100, 1, 2)),
            565 to listOf(seg(100, 3, 11), seg(101, 1, 11), seg(102, 1, 4)),
            566 to listOf(seg(102, 5, 8), seg(103, 1, 3), seg(104, 1, 9), seg(105, 1, 1)),
            567 to listOf(seg(105, 2, 5), seg(106, 1, 4), seg(107, 1, 7)),
            568 to listOf(seg(108, 1, 3), seg(109, 1, 6), seg(110, 1, 3), seg(111, 1, 4)),
            569 to listOf(seg(111, 5, 5), seg(112, 1, 4), seg(113, 1, 5), seg(114, 1, 6))
        )
    }

    private fun seg(surahNum: Int, startAyah: Int, endAyah: Int): MushafPageSurahSegment {
        val info = getSurahEntry(surahNum)
        return MushafPageSurahSegment(
            surahNumber = surahNum,
            surahName = info.arabicName,
            startAyah = startAyah.coerceIn(1, info.ayahCount),
            endAyah = endAyah.coerceIn(startAyah, info.ayahCount)
        )
    }

    private fun toGlobalAyah(surahNumber: Int, ayahNumber: Int): Int {
        val safeSurah = surahNumber.coerceIn(1, 114)
        val maxAyah = surahs[safeSurah - 1].ayahCount
        return surahGlobalOffset[safeSurah] + ayahNumber.coerceIn(1, maxAyah)
    }

    private fun fromGlobalAyah(globalAyah: Int): MushafAyahRef {
        val g = globalAyah.coerceIn(1, TOTAL_QURAN_AYAHS)
        for (i in 1..114) {
            val start = surahGlobalOffset[i] + 1
            val end = surahGlobalOffset[i] + surahs[i - 1].ayahCount
            if (g in start..end) {
                return MushafAyahRef(i, g - surahGlobalOffset[i])
            }
        }
        return MushafAyahRef(114, 6)
    }

    // Precomputed 1-indexed globalAyah -> pageNumber (1..569) guaranteed monotonic and complete
    private val globalAyahToPage: IntArray by lazy {
        val table = IntArray(TOTAL_QURAN_AYAHS + 1)

        // Collect all exact (globalAyah -> page) anchors from Surahs, Ajza, and exact page overrides
        val anchors = sortedMapOf<Int, Int>()
        surahs.forEach { s ->
            anchors[toGlobalAyah(s.number, 1)] = s.firstAyahPage
        }
        ajza.forEach { j ->
            anchors[toGlobalAyah(j.startSurahNumber, j.startAyah)] = j.startPage
        }
        exactPageOverrides.forEach { (page, segments) ->
            segments.forEach { seg ->
                for (a in seg.startAyah..seg.endAyah) {
                    anchors[toGlobalAyah(seg.surahNumber, a)] = page
                }
            }
        }
        anchors[toGlobalAyah(2, 17)] = 4
        anchors[TOTAL_QURAN_AYAHS] = totalPages

        // Enforce monotonic non-decreasing page values across sorted anchors
        val sortedPairs = mutableListOf<Pair<Int, Int>>()
        var maxPageSeen = 1
        anchors.forEach { (g, p) ->
            val safeP = p.coerceIn(maxPageSeen, totalPages)
            maxPageSeen = safeP
            sortedPairs.add(g to safeP)
        }

        // Interpolate cleanly between consecutive anchor points
        for (idx in 0 until sortedPairs.lastIndex) {
            val (g0, p0) = sortedPairs[idx]
            val (g1, p1) = sortedPairs[idx + 1]
            table[g0] = p0
            val gSpan = (g1 - g0).coerceAtLeast(1)
            val pSpan = (p1 - p0).coerceAtLeast(0)
            for (g in (g0 + 1) until g1) {
                val frac = (g - g0).toDouble() / gSpan.toDouble()
                val interpolated = (p0 + (frac * pSpan)).toInt().coerceIn(p0, p1)
                table[g] = interpolated
            }
        }
        table[TOTAL_QURAN_AYAHS] = totalPages
        table
    }

    // Reverse lookup: for every page 1..569, ordered list of surah segments on that page
    private val pageSegmentsTable: Array<List<MushafPageSurahSegment>> by lazy {
        Array(totalPages + 1) { page ->
            if (page == 0) return@Array emptyList()
            val exact = exactPageOverrides[page]
            if (exact != null) return@Array exact

            val segments = mutableListOf<MushafPageSurahSegment>()
            var currentSurah = -1
            var startAyah = -1
            var endAyah = -1
            for (g in 1..TOTAL_QURAN_AYAHS) {
                if (globalAyahToPage[g] == page) {
                    val ref = fromGlobalAyah(g)
                    if (ref.surahNumber != currentSurah) {
                        if (currentSurah != -1) {
                            segments.add(seg(currentSurah, startAyah, endAyah))
                        }
                        currentSurah = ref.surahNumber
                        startAyah = ref.ayahNumber
                        endAyah = ref.ayahNumber
                    } else {
                        endAyah = ref.ayahNumber
                    }
                }
            }
            if (currentSurah != -1) {
                segments.add(seg(currentSurah, startAyah, endAyah))
            }
            if (segments.isEmpty()) {
                val fallbackSurah = surahs.lastOrNull { it.bannerStartPage <= page } ?: surahs.first()
                listOf(seg(fallbackSurah.number, 1, 1))
            } else {
                segments
            }
        }
    }

    fun getSurahEntry(surahNumber: Int): Lazuli569SurahEntry =
        surahs.getOrElse(surahNumber.coerceIn(1, 114) - 1) { surahs.first() }

    override fun getPageForAyah(surahNumber: Int, ayahNumber: Int): Int {
        val g = toGlobalAyah(surahNumber, ayahNumber)
        return globalAyahToPage[g].coerceIn(1, totalPages)
    }

    override fun getSurahStartPage(surahNumber: Int): Int =
        getSurahEntry(surahNumber).bannerStartPage.coerceIn(1, totalPages)

    override fun getJuzStartPage(juzNumber: Int): Int =
        ajza.getOrElse(juzNumber.coerceIn(1, 30) - 1) { ajza.first() }.startPage

    override fun getJuzForPage(pageNumber: Int): Int {
        val clamped = pageNumber.coerceIn(1, totalPages)
        return ajza.lastOrNull { it.startPage <= clamped }?.number ?: 1
    }

    override fun getPrimarySurahForPage(pageNumber: Int): Int {
        val clamped = pageNumber.coerceIn(1, totalPages)
        val bannerSurah = surahs.firstOrNull { it.bannerStartPage == clamped }
        if (bannerSurah != null) return bannerSurah.number
        return pageSegmentsTable[clamped].firstOrNull()?.surahNumber
            ?: surahs.lastOrNull { it.bannerStartPage <= clamped }?.number
            ?: 1
    }

    override fun getSurahsOnPage(pageNumber: Int): List<Int> {
        val clamped = pageNumber.coerceIn(1, totalPages)
        val segSurahs = pageSegmentsTable[clamped].map { it.surahNumber }
        val bannerSurahs = surahs.filter { it.bannerStartPage == clamped }.map { it.number }
        return (segSurahs + bannerSurahs).distinct()
    }

    override fun getSurahAyahSegmentsOnPage(pageNumber: Int): List<MushafPageSurahSegment> =
        pageSegmentsTable[pageNumber.coerceIn(1, totalPages)]

    override fun getAyahRangeForPage(pageNumber: Int): Pair<MushafAyahRef, MushafAyahRef> {
        val segments = getSurahAyahSegmentsOnPage(pageNumber)
        val first = segments.firstOrNull() ?: return MushafAyahRef(1, 1) to MushafAyahRef(1, 1)
        val last = segments.last()
        return MushafAyahRef(first.surahNumber, first.startAyah) to
            MushafAyahRef(last.surahNumber, last.endAyah)
    }
}
