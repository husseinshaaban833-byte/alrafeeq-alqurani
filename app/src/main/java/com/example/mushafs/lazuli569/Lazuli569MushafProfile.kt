package com.example.mushafs.lazuli569

import com.example.mushafs.core.MushafDefinition
import com.example.mushafs.core.MushafSourceType

/**
 * Profile & metadata for the modular 569-page Holy Quran PDF Mushaf.
 */
object Lazuli569MushafProfile {
    const val MUSHAF_ID = "lazuli_569_pdf"
    const val TOTAL_PAGES = 569
    const val ASSET_PATH = "mushafs/holy_quran_mushaf_569.pdf"
    const val CACHE_FILE_NAME = "holy_quran_mushaf_569_cached.pdf"

    const val ARABIC_TITLE = "المصحف الشريف المذهّب (٥٦٩ صفحة)"
    const val SHORT_ARABIC_TITLE = "المصحف المذهّب ٥٦٩"
    const val ENGLISH_TITLE = "Holy Quran Mushaf (569 Pages)"
    const val DESCRIPTION =
        "نسخة مصحف مصوّرة كاملة عالية الدقة من ٥٦٩ صفحة بإطار لازوردي مذهّب، تدعم التصفح أوفلاين والوضع الأفقي وصفحتين متقابلتين وملء الشاشة والوضع السينمائي والتكبير والبحث والتلاوة والإشارات وحفظ آخر موضع."
    const val RIWAYAH = "حفص عن عاصم"
    const val SCRIPT_LABEL = "مصحف مصوّر (٥٦٩ صفحة • PDF)"

    val definition = MushafDefinition(
        id = MUSHAF_ID,
        arabicTitle = ARABIC_TITLE,
        shortArabicTitle = SHORT_ARABIC_TITLE,
        englishTitle = ENGLISH_TITLE,
        description = DESCRIPTION,
        totalPages = TOTAL_PAGES,
        riwayah = RIWAYAH,
        scriptLabel = SCRIPT_LABEL,
        sourceType = MushafSourceType.MODULAR_PDF,
        isRemovable = true,
        accentColorHex = 0xFF1D4ED8L,
        secondaryColorHex = 0xFFC9A961L,
        badgeText = "٥٦٩ صفحة • PDF أوفلاين",
        supportsSearch = true,
        supportsAudio = true,
        supportsBookmarks = true,
        supportsLastPosition = true
    )
}
