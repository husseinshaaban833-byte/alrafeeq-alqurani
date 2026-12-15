package com.example.virtues

import com.example.data.local.QuranCatalog
import com.example.util.ArabicTextUtils

data class VirtueItem(
    val id: String,
    val title: String,
    val type: String,
    val category: String,
    val group: String,
    val surah: String,
    val ayah: String,
    val virtueText: String,
    val evidenceText: String,
    val evidenceType: String,
    val source: String,
    val hadithGrade: String,
    val tags: List<String>,
    val favorite: Boolean = false
) {
    val surahNumber: Int?
        get() {
            val clean = ArabicTextUtils.normalizeForSearch(surah).trim()
            if (clean.isBlank()) return null
            return QuranCatalog.surahs.firstOrNull { surahInfo ->
                ArabicTextUtils.normalizeForSearch(surahInfo.arabicName) == clean
            }?.number
        }

    val ayahNumber: Int?
        get() = ayah.trim().takeWhile { it.isDigit() }.toIntOrNull()

    val summaryText: String
        get() = if (virtueText.length <= 108) {
            virtueText
        } else {
            val cut = virtueText.take(105)
            val lastSpace = cut.lastIndexOf(' ')
            (if (lastSpace > 40) cut.substring(0, lastSpace) else cut) + "…"
        }

    val searchBucket: VirtueSearchBucket
        get() = when {
            type == "فضل آية" || type == "فضل مجموعة آيات" || ayahNumber != null -> VirtueSearchBucket.AYAHS
            type == "فضل وقت ومناسبة" || type == "ورد قرآني" ||
                category in setOf("الجمعة", "قبل النوم", "اليومية", "الصلاة") -> VirtueSearchBucket.OCCASIONS
            type == "فضل سورة" || surahNumber != null -> VirtueSearchBucket.SURAHS
            else -> VirtueSearchBucket.GENERAL
        }
}

enum class VirtueTab(val label: String) {
    ALL("الكل"),
    SURAHS("السور"),
    AYAHS("الآيات"),
    JUMUAH("الجمعة"),
    BEFORE_SLEEP("قبل النوم"),
    PROTECTION("التحصين"),
    DAILY("اليومية"),
    PRAYER("الصلاة"),
    GENERAL("العامة")
}

enum class VirtueQuickSection(
    val title: String,
    val correspondingTab: VirtueTab?
) {
    SURAHS("فضائل السور", VirtueTab.SURAHS),
    AYAHS("فضائل الآيات", VirtueTab.AYAHS),
    JUMUAH("فضائل يوم الجمعة", VirtueTab.JUMUAH),
    BEFORE_SLEEP("قبل النوم", VirtueTab.BEFORE_SLEEP),
    DAILY("الأوراد اليومية", VirtueTab.DAILY),
    PROTECTION("التحصين والحفظ", VirtueTab.PROTECTION),
    TRANQUILITY("السكينة والطمأنينة", null),
    PRAYER("فضائل الصلاة", VirtueTab.PRAYER),
    GENERAL("فضائل القرآن العامة", VirtueTab.GENERAL)
}

enum class VirtueSmartGroup(
    val title: String,
    val subtitle: String
) {
    BEFORE_SLEEP("ورد قبل النوم", "آية الكرسي • آخر آيتين من البقرة • الملك • المعوذات"),
    DAILY_WIRD("الورد اليومي", "أوراد البركة والحفظ والمضاعفة اليومية"),
    JUMUAH("يوم الجمعة", "الكهف • الجمعة • الدخان • النساء • هود"),
    PRAYER("الصلاة", "الفاتحة • الإخلاص • الفيل • التكاثر • النصر"),
    PROTECTION("التحصين", "سور وآيات الحرز والأمان والرقية"),
    TRANQUILITY("السكينة", "آيات وسور الطمأنينة وانشراح الصدر"),
    MEMORIZATION("الحفظ والتدبر", "فضائل أهل القرآن وتقوية الحفظ والفهم"),
    SPECIAL_SURAHS("السور ذات الفضائل الخاصة", "سور البشائر والدرجات الرفيعة")
}

enum class VirtueSearchBucket(val label: String) {
    SURAHS("سور"),
    AYAHS("آيات"),
    GENERAL("فضائل عامة"),
    OCCASIONS("مناسبات")
}

data class VirtueFilterState(
    val typeFilter: String? = null,
    val occasionFilter: String? = null,
    val evidenceTypeFilter: String? = null,
    val onlySurahLinked: Boolean = false,
    val onlyAyahLinked: Boolean = false
) {
    val hasActiveFilters: Boolean
        get() = typeFilter != null ||
            occasionFilter != null ||
            evidenceTypeFilter != null ||
            onlySurahLinked ||
            onlyAyahLinked
}

enum class VirtueReminderSchedule(
    val label: String,
    val defaultHour: Int,
    val defaultMinute: Int
) {
    DAILY("يومي", 9, 0),
    WEEKLY("أسبوعي", 10, 0),
    BEFORE_SLEEP("قبل النوم", 22, 0),
    AFTER_FAJR("بعد الفجر", 5, 30),
    AFTER_MAGHRIB("بعد المغرب", 18, 15),
    JUMUAH_NIGHT("ليلة الجمعة", 20, 0)
}

data class VirtueReminderItem(
    val id: String,
    val virtueId: String,
    val virtueTitle: String,
    val schedule: VirtueReminderSchedule,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean = true
)
