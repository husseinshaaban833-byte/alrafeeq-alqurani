package com.example.data.model

import androidx.compose.runtime.Immutable

@Immutable
data class SurahInfo(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val revelationType: String, // "مكية" or "مدنية"
    val ayahCount: Int,
    val startPage: Int,
    val juzNumber: Int,
    val themeSummary: String
)

@Immutable
data class JuzInfo(
    val number: Int,
    val arabicTitle: String,
    val startSurahNumber: Int,
    val startSurahName: String,
    val startAyah: Int,
    val startPage: Int
)

@Immutable
data class Ayah(
    val globalNumber: Int,
    val surahNumber: Int,
    val surahName: String,
    val numberInSurah: Int,
    val page: Int,
    val juz: Int,
    val textUthmani: String,
    val tafsirMuyassar: String,
    val translationEn: String,
    val wordMeaning: String = ""
)

@Immutable
data class SurahDetail(
    val info: SurahInfo,
    val ayahs: List<Ayah>,
    val isFromNetwork: Boolean = false
)

@Immutable
data class Reciter(
    val id: String,
    val arabicName: String,
    val style: String, // "مرتل", "مجود", "معلم", "ورش عن نافع"
    val bitrate: Int = 128,
    val country: String = "",
    val everyAyahFolder: String? = null,
    val quranComRecitationId: Int? = null
) {
    val isMuallim: Boolean
        get() = style.contains("معلم")

    fun audioCandidateUrls(surahNumber: Int, ayahNumber: Int, globalAyah: Int): List<String> {
        val urls = LinkedHashSet<String>()
        everyAyahFolder?.takeIf { it.isNotBlank() }?.let { folder ->
            val s = surahNumber.toString().padStart(3, '0')
            val a = ayahNumber.toString().padStart(3, '0')
            urls.add("https://everyayah.com/data/$folder/$s$a.mp3")
        }
        if (!id.startsWith("ea.")) {
            urls.add("https://cdn.islamic.network/quran/audio/$bitrate/$id/$globalAyah.mp3")
            listOf(128, 64, 192, 48, 40, 32).forEach { br ->
                if (br != bitrate) {
                    urls.add("https://cdn.islamic.network/quran/audio/$br/$id/$globalAyah.mp3")
                }
            }
        }
        return urls.toList()
    }

    fun primaryAudioUrl(surahNumber: Int, ayahNumber: Int, globalAyah: Int): String =
        audioCandidateUrls(surahNumber, ayahNumber, globalAyah).first()
}

enum class ReaderTheme(val arabicLabel: String) {
    AUTO_BY_THEME("تلقائية حسب الثيم"),
    ANTIQUE_PARCHMENT("رقّ مصحف عتيق"),
    PURE_WHITE("أبيض ناصع"),
    WARM_SAND_BEIGE("بيج رملي دافئ"),
    DARK_LUXURY("ليل هادئ"),
    ISLAMIC_EMERALD_DARK("زمردي إسلامي داكن"),
    CUSTOM_COLOR("لون مخصص");

    fun toCloudThemeName(): String = when (this) {
        ANTIQUE_PARCHMENT, WARM_SAND_BEIGE -> "SEPIA_PARCHMENT"
        PURE_WHITE -> "SOFT_DAYLIGHT"
        AUTO_BY_THEME, DARK_LUXURY, ISLAMIC_EMERALD_DARK, CUSTOM_COLOR -> "DARK_LUXURY"
    }

    companion object {
        fun fromRaw(raw: String?): ReaderTheme = when (raw) {
            "OLED_BLACK" -> DARK_LUXURY
            "SEPIA_PARCHMENT" -> WARM_SAND_BEIGE
            "SOFT_DAYLIGHT" -> PURE_WHITE
            else -> entries.firstOrNull { it.name == raw } ?: AUTO_BY_THEME
        }
    }
}

enum class ArabicFontChoice(val arabicLabel: String, val subtitle: String) {
    AMIRI_QURAN("Amiri Quran", "خط المصحف العثماني الكلاسيكي"),
    AMIRI("Amiri", "خط النسخ التراثي الأصيل"),
    SCHEHERAZADE_NEW("Scheherazade New", "خط نسخ واضح بتشكيل متناسق"),
    NOTO_NASKH("Noto Naskh Arabic", "خط نسخ حديث عالي الوضوح"),
    CAIRO("Cairo", "خط عصري أنيق وسلس");

    companion object {
        fun fromRaw(raw: String?): ArabicFontChoice =
            entries.firstOrNull { it.name == raw } ?: AMIRI_QURAN
    }
}

enum class ArabicFontWeightChoice(val arabicLabel: String, val weightValue: Int) {
    LIGHT("خفيف", 300),
    REGULAR("عادي", 400),
    MEDIUM("متوسط", 500),
    SEMI_BOLD("شبه عريض", 600),
    BOLD("عريض", 700);

    companion object {
        fun fromRaw(raw: String?): ArabicFontWeightChoice =
            entries.firstOrNull { it.name == raw } ?: REGULAR
    }
}

enum class IslamicFrameStyle(val arabicLabel: String, val description: String) {
    GILDED_ANDALUSIAN("زخرفة أندلسية مذهّبة", "إطار أندلسي مزدوج وزوايا هندسية مذهّبة"),
    MADINAH_MUSHAF("زخرفة مصحف المدينة", "إطار مصحف المدينة المنورة الكلاسيكي"),
    LAZULI_GOLD("إطار لازوردي وذهبي", "زخرفة المخطوطات باللازورد الملكي والذهب"),
    SOFT_MINIMAL("إطار ناعم بسيط", "إطار هادئ ومبسّط للقراءة المركّزة"),
    NONE("بدون زخرفة", "صفحة صافية خالية من الإطارات");

    companion object {
        fun fromRaw(raw: String?): IslamicFrameStyle =
            entries.firstOrNull { it.name == raw } ?: MADINAH_MUSHAF
    }
}

enum class ReadingDisplayMode(val arabicLabel: String) {
    MUSHAF_PAGE("وضع المصحف"),
    FLOW_LIST("القائمة المتتابعة")
}

enum class BookmarkType(val arabicLabel: String) {
    FAVORITE("المفضلة"),
    WIRD("الورد اليومي"),
    HIFZ("الحفظ"),
    TADABBUR("التدبر");

    companion object {
        fun fromRaw(raw: String?): BookmarkType =
            entries.firstOrNull { it.name == raw } ?: FAVORITE
    }
}

enum class BookmarkColorTag(
    val shortLabel: String,
    val arabicLabel: String,
    val colorHex: Long,
    val mappedType: BookmarkType
) {
    GREEN("حفظ", "أخضر (حفظ)", 0xFF2E9E6EL, BookmarkType.HIFZ),
    RED("مراجعة", "أحمر (مراجعة)", 0xFFD9534FL, BookmarkType.WIRD),
    YELLOW("تدبر", "أصفر (تدبر)", 0xFFD4A024L, BookmarkType.TADABBUR),
    BLUE("حفظ متشابهات", "أزرق (حفظ متشابهات)", 0xFF2F69AEL, BookmarkType.HIFZ),
    PURPLE("تفسير", "بنفسجي (تفسير)", 0xFF8B5CF6L, BookmarkType.FAVORITE);

    companion object {
        fun fromRaw(raw: String?, fallbackType: BookmarkType = BookmarkType.FAVORITE): BookmarkColorTag =
            entries.firstOrNull { it.name == raw } ?: fromBookmarkType(fallbackType)

        fun fromBookmarkType(type: BookmarkType): BookmarkColorTag = when (type) {
            BookmarkType.HIFZ -> GREEN
            BookmarkType.WIRD -> RED
            BookmarkType.TADABBUR -> YELLOW
            BookmarkType.FAVORITE -> PURPLE
        }
    }
}

enum class BookmarkSortOrder(val arabicLabel: String) {
    NEWEST("الأحدث"),
    OLDEST("الأقدم"),
    SURAH_NAME("اسم السورة")
}

enum class BookmarkFilterTab(val arabicLabel: String) {
    ALL("الكل"),
    HIFZ("الحفظ"),
    TADABBUR("التدبر"),
    REVIEW("المراجعة");

    fun matches(colorTag: BookmarkColorTag, bookmarkType: BookmarkType): Boolean = when (this) {
        ALL -> true
        HIFZ -> colorTag == BookmarkColorTag.GREEN || colorTag == BookmarkColorTag.BLUE || bookmarkType == BookmarkType.HIFZ
        TADABBUR -> colorTag == BookmarkColorTag.YELLOW || colorTag == BookmarkColorTag.PURPLE || bookmarkType == BookmarkType.TADABBUR || bookmarkType == BookmarkType.FAVORITE
        REVIEW -> colorTag == BookmarkColorTag.RED || bookmarkType == BookmarkType.WIRD
    }
}

enum class RepeatMode(val arabicLabel: String) {
    NONE("بدون تكرار"),
    SINGLE_AYAH("تكرار الآية"),
    AYAH_RANGE("تكرار المقطع"),
    SURAH_LOOP("تكرار السورة")
}

@Immutable
data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val surahNumber: Int = 55,
    val surahName: String = "سورة الرحمن",
    val currentAyahNumber: Int = 1,
    val totalAyahsInSurah: Int = 78,
    val reciter: Reciter = Reciter("ar.alafasy", "مشاري راشد العفاسي", "مرتل"),
    val playbackSpeed: Float = 1.0f,
    val autoPlayNext: Boolean = true,
    val repeatMode: RepeatMode = RepeatMode.NONE,
    val repeatCountTarget: Int = 3,
    val repeatCountRemaining: Int = 0,
    val rangeStartAyah: Int = 1,
    val rangeEndAyah: Int = 10,
    val sleepTimerMinutes: Int = 0,
    val sleepTimerRemainingSec: Int = 0,
    val progressFraction: Float = 0f,
    val currentPositionMs: Int = 0,
    val durationMs: Int = 0,
    val errorMessage: String? = null
)

@Immutable
data class AdhkarItem(
    val id: String,
    val categoryId: String,
    val text: String,
    val reference: String,
    val targetCount: Int,
    val virtue: String = ""
)

@Immutable
data class AdhkarCategory(
    val id: String,
    val title: String,
    val subtitle: String
)

@Immutable
data class CityLocation(
    val nameArabic: String,
    val countryArabic: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneOffsetHours: Double,
    val timeZoneId: String = ""
) {
    fun formattedDisplay(): String =
        if (countryArabic.isNotBlank()) "$nameArabic - $countryArabic" else nameArabic
}

@Immutable
data class PrayerTimeEntry(
    val id: String = "",
    val nameArabic: String,
    val timeFormatted: String,
    val totalMinutes: Int,
    val timeFormatted12h: String = timeFormatted,
    val manualOffsetMinutes: Int = 0,
    val isMajorPrayer: Boolean = true
)

@Immutable
data class PrayerTimesResult(
    val cityName: String,
    val countryName: String = "",
    val hijriDate: String,
    val gregorianDateFormatted: String = "",
    val prayers: List<PrayerTimeEntry>,
    val nextPrayerName: String,
    val nextPrayerTimeFormatted12h: String = "",
    val nextPrayerCountdown: String,
    val nextPrayerCountdownHms: String = nextPrayerCountdown,
    val nextPrayerProgressFraction: Float = 0f,
    val currentActivePrayerName: String = "",
    val qiblaBearingDegrees: Double,
    val distanceToMeccaKm: Int,
    val sunriseTime: String = "",
    val duhaTime: String = "",
    val zawalTime: String = "",
    val islamicMidnightTime: String = "",
    val lastThirdNightTime: String = "",
    val qiyamTimeWindow: String = "",
    val latitude: Double = 30.0444,
    val longitude: Double = 31.2357,
    val calculationMethodLabel: String = ""
) {
    fun displayLocation(): String =
        if (countryName.isNotBlank()) "$cityName - $countryName" else cityName
}

@Immutable
data class SearchResultItem(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val pageNumber: Int,
    val ayahText: String,
    val tafsirSnippet: String
)

@Immutable
data class ReadingSession(
    val id: Long = 0,
    val startedAtMillis: Long,
    val endedAtMillis: Long,
    val durationSeconds: Long,
    val startSurahNumber: Int,
    val startSurahName: String,
    val startAyahNumber: Int,
    val startJuzNumber: Int,
    val startPageNumber: Int,
    val startAyahText: String,
    val endSurahNumber: Int,
    val endSurahName: String,
    val endAyahNumber: Int,
    val endJuzNumber: Int,
    val endPageNumber: Int,
    val endAyahText: String
)

@Immutable
data class ActiveReadingSession(
    val startedAtMillis: Long,
    val startAyah: Ayah,
    val lastAyah: Ayah,
    val elapsedSeconds: Long = 0L
)
