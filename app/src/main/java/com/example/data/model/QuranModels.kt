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
    val style: String, // "مرتل", "مجود", "معلم"
    val bitrate: Int = 128
)

enum class ReaderTheme(val arabicLabel: String) {
    DARK_LUXURY("الداكن الفاخر"),
    OLED_BLACK("ليلي عميق OLED"),
    SEPIA_PARCHMENT("ورقي دافئ"),
    SOFT_DAYLIGHT("نهاري هادئ");

    companion object {
        fun fromRaw(raw: String?): ReaderTheme =
            entries.firstOrNull { it.name == raw } ?: DARK_LUXURY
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
    val timeZoneOffsetHours: Double
)

@Immutable
data class PrayerTimeEntry(
    val nameArabic: String,
    val timeFormatted: String,
    val totalMinutes: Int
)

@Immutable
data class PrayerTimesResult(
    val cityName: String,
    val hijriDate: String,
    val prayers: List<PrayerTimeEntry>,
    val nextPrayerName: String,
    val nextPrayerCountdown: String,
    val qiblaBearingDegrees: Double,
    val distanceToMeccaKm: Int
)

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
