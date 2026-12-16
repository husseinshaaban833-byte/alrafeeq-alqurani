package com.example.data.model

import androidx.compose.runtime.Immutable

enum class AppLanguage(val arabicLabel: String, val code: String) {
    ARABIC("العربية", "ar"),
    ENGLISH("English (مع واجهة عربية)", "en"),
    FRENCH("Français (مع واجهة عربية)", "fr");

    companion object {
        fun fromRaw(raw: String?): AppLanguage =
            entries.firstOrNull { it.name == raw } ?: ARABIC
    }
}

enum class BrowseMode(val arabicLabel: String, val description: String) {
    PAGE_BY_PAGE("التنقل بين الصفحات", "عرض كل صفحة مصحف متصلة مع أرقام الصفحات"),
    CONTINUOUS_SCROLL("التمرير المستمر", "عرض الآيات متتابعة مع إمكانية التفسير أسفل كل آية"),
    SWIPE_UP("السحب لأعلى", "بطاقات مركزة بمساحة قراءة واسعة للسحب السريع");

    companion object {
        fun fromRaw(raw: String?): BrowseMode =
            entries.firstOrNull { it.name == raw } ?: CONTINUOUS_SCROLL
    }
}

enum class SurahLoadMode(
    val arabicLabel: String,
    val description: String,
    val shortScopeLabel: String
) {
    FULL_MEMORY(
        arabicLabel = "القرآن كاملاً (ختمة كاملة)",
        description = "حفظ المصحف كاملاً وتتبع التقدم على مستوى الختمة الكاملة",
        shortScopeLabel = "القرآن"
    ),
    SINGLE_SURAH(
        arabicLabel = "السورة الحالية فقط",
        description = "تحميل السورة المفتوحة وتتبع التقدم ضمن حدودها",
        shortScopeLabel = "السورة"
    ),
    JUZ(
        arabicLabel = "الجزء الحالي كاملاً",
        description = "تهيئة سور الجزء الحالي وتتبع التقدم حتى نهايته",
        shortScopeLabel = "الجزء"
    ),
    HIZB(
        arabicLabel = "الحزب الحالي",
        description = "تصفح وتتبع التقدم ضمن حدود الحزب النشط",
        shortScopeLabel = "الحزب"
    ),
    HIZB_QUARTER(
        arabicLabel = "الربع الحزبي",
        description = "تحميل وتتبع التقدم ضمن الربع الحزبي النشط",
        shortScopeLabel = "الربع"
    );

    companion object {
        fun fromRaw(raw: String?): SurahLoadMode =
            entries.firstOrNull { it.name == raw } ?: SINGLE_SURAH
    }
}

enum class LastReadBehavior(val arabicLabel: String) {
    AUTO_RESUME("الانتقال تلقائياً لآخر موضع قراءة"),
    ASK_ON_OPEN("عرض تأكيد قبل الانتقال لآخر موضع"),
    START_FATIHA("البدء دائماً من سورة الفاتحة");

    companion object {
        fun fromRaw(raw: String?): LastReadBehavior =
            entries.firstOrNull { it.name == raw } ?: AUTO_RESUME
    }
}

enum class AppThemePreset(
    val arabicLabel: String,
    val subtitle: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long
) {
    EMERALD_ISLAMIC("زمردي إسلامي", "أخضر زمردي وذهبي مستوحى من المصحف", 0xFF0E6B54L, 0xFF148F84L, 0xFFC9A961L),
    CALM_TURQUOISE("تركواز هادئ", "تركواز نقي وهادئ للقراءة الطويلة", 0xFF0F766EL, 0xFF2AA198L, 0xFFD4B26EL),
    LUXURY_GOLD_NIGHT("ذهبي فاخر", "سبائك ذهبية دافئة مع خلفية عميقة", 0xFFC9A961L, 0xFF1F4745L, 0xFFE0C78BL),
    CLASSIC_PARCHMENT("رقّ تراثي", "ألوان مخطوطات المصحف الكلاسيكية", 0xFF8C6520L, 0xFF2B6E5AL, 0xFFC9A961L);

    companion object {
        fun fromRaw(raw: String?): AppThemePreset =
            entries.firstOrNull { it.name == raw } ?: EMERALD_ISLAMIC
    }
}

enum class RecitationBgStyle(
    val arabicLabel: String,
    val startHex: Long,
    val midHex: Long,
    val endHex: Long
) {
    EMERALD_DOME("قبّة زمردية", 0xFF174F49L, 0xFF0D2D2AL, 0xFF091416L),
    ANDALUSIAN_TURQUOISE("تركواز أندلسي", 0xFF136F68L, 0xFF0B3B3AL, 0xFF07161AL),
    GILDED_NIGHT("ليل مذهّب", 0xFF2B2212L, 0xFF16130BL, 0xFF0C0E10L),
    LAZULI_DAWN("فجر لازوردي", 0xFF163D6BL, 0xFF0E233FL, 0xFF09111CL),
    ANTIQUE_PARCHMENT("رقّ عتيق", 0xFF473923L, 0xFF271F13L, 0xFF14110CL);

    companion object {
        fun fromRaw(raw: String?): RecitationBgStyle =
            entries.firstOrNull { it.name == raw } ?: EMERALD_DOME
    }
}

enum class QuranTextAlign(val arabicLabel: String) {
    JUSTIFY("ضبط متساوي"),
    START("محاذاة لليمين"),
    CENTER("توسيط");

    companion object {
        fun fromRaw(raw: String?): QuranTextAlign =
            entries.firstOrNull { it.name == raw } ?: START
    }
}

enum class CardCornerStyle(val arabicLabel: String, val cornerDp: Int) {
    SOFT("ناعمة متوسطة", 16),
    ROUNDED("مستديرة واسعة", 24),
    CRISP("حادة أنيقة", 8);

    companion object {
        fun fromRaw(raw: String?): CardCornerStyle =
            entries.firstOrNull { it.name == raw } ?: SOFT
    }
}

enum class DisplayDensity(val arabicLabel: String, val cardPaddingDp: Int, val lineHeightMultiplier: Float) {
    COMFORTABLE("مريح (واسع)", 18, 2.12f),
    BALANCED("متوازن", 14, 1.96f),
    COMPACT("مضغوط", 10, 1.84f);

    companion object {
        fun fromRaw(raw: String?): DisplayDensity =
            entries.firstOrNull { it.name == raw } ?: BALANCED
    }
}

enum class AudioStorageMode(val arabicLabel: String, val subtitle: String) {
    INTERNAL_APP("ذاكرة التطبيق الداخلية (آمن)", "ملفات التلاوة محمية داخل التطبيق"),
    APP_EXTERNAL_MEDIA("مساحة الوسائط الخارجية للتطبيق", "مجلد الصوتيات المخصص داخل التخزين");

    companion object {
        fun fromRaw(raw: String?): AudioStorageMode =
            entries.firstOrNull { it.name == raw } ?: INTERNAL_APP
    }
}

enum class AudioRepeatUnit(val arabicLabel: String) {
    NONE("بدون تكرار وحدة"),
    SURAH("تكرار السورة كاملة"),
    JUZ("تكرار الجزء كاملاً"),
    HIZB_QUARTER("تكرار الربع الحزبي");

    companion object {
        fun fromRaw(raw: String?): AudioRepeatUnit =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

enum class WordMeaningSource(val arabicLabel: String) {
    ALMUJAM_ALMUFAHRAS("معاني مفردات القرآن الكريم"),
    JALALAYN_CONCISE("تفسير الجلالين الموجز"),
    IRAB_MUYASSAR("الإعراب الميسر للمفردات");

    companion object {
        fun fromRaw(raw: String?): WordMeaningSource =
            entries.firstOrNull { it.name == raw } ?: ALMUJAM_ALMUFAHRAS
    }
}

enum class TafsirSourceEdition(
    val arabicLabel: String,
    val editionId: String,
    val isTranslation: Boolean = false
) {
    MUYASSAR("التفسير الميسر - مجمع الملك فهد", "ar.muyassar"),
    JALALAYN("تفسير الجلالين", "ar.jalalayn"),
    WASEET("التفسير الوسيط", "ar.waseet"),
    SAHIH_EN("الترجمة الإنجليزية (Sahih International)", "en.sahih", isTranslation = true),
    HAMIDULLAH_FR("الترجمة الفرنسية (Hamidullah)", "fr.hamidullah", isTranslation = true);

    companion object {
        fun fromRaw(raw: String?): TafsirSourceEdition =
            entries.firstOrNull { it.name == raw } ?: MUYASSAR
    }
}

enum class PrayerCalculationMethod(
    val arabicLabel: String,
    val fajrAngle: Double,
    val ishaAngle: Double?,
    val ishaIntervalMinutes: Int? = null,
    val maghribDelayMinutes: Double = 0.0
) {
    UMM_AL_QURA("أم القرى - مكة المكرمة", 18.5, null, ishaIntervalMinutes = 90),
    EGYPTIAN("الهيئة المصرية العامة للمساحة", 19.5, 17.5),
    MUSLIM_WORLD_LEAGUE("رابطة العالم الإسلامي", 18.0, 17.0),
    KARACHI("جامعة العلوم الإسلامية كراتشي", 18.0, 18.0),
    ISNA("ISNA", 15.0, 15.0),
    MWL("MWL", 18.0, 17.0),
    NORTH_AMERICA("North America", 15.0, 15.0),
    DUBAI("دبي (Dubai)", 18.2, 18.2),
    KUWAIT("الكويت (Kuwait)", 18.0, 17.5),
    QATAR("قطر (Qatar)", 18.0, null, ishaIntervalMinutes = 90),
    TURKEY("تركيا (Turkey)", 18.0, 17.0),
    SINGAPORE("سنغافورة (Singapore)", 20.0, 18.0);

    companion object {
        fun fromRaw(raw: String?): PrayerCalculationMethod =
            entries.firstOrNull { it.name == raw } ?: UMM_AL_QURA
    }
}

enum class AsrMadhabChoice(val arabicLabel: String, val shadowFactor: Int) {
    SHAFI_STANDARD("الجمهور (الشافعي والمالكي والحنبلي)", 1),
    HANAFI("المذهب الحنفي", 2);

    companion object {
        fun fromRaw(raw: String?): AsrMadhabChoice =
            entries.firstOrNull { it.name == raw } ?: SHAFI_STANDARD
    }
}

enum class MuezzinChoice(
    val arabicLabel: String,
    val subtitle: String,
    val streamUrl: String
) {
    HARAM_MAKKI(
        arabicLabel = "الحرم المكي",
        subtitle = "أذان المسجد الحرام بمكة المكرمة",
        streamUrl = "https://www.islamcan.com/audio/adhan/azan1.mp3"
    ),
    MASJID_NABAWI(
        arabicLabel = "المسجد النبوي",
        subtitle = "أذان المسجد النبوي الشريف بالمدينة المنورة",
        streamUrl = "https://www.islamcan.com/audio/adhan/azan2.mp3"
    ),
    ALAFASY(
        arabicLabel = "مشاري راشد العفاسي",
        subtitle = "أذان عذب بصوت القارئ مشاري العفاسي",
        streamUrl = "https://www.islamcan.com/audio/adhan/azan3.mp3"
    ),
    ABDULBASIT(
        arabicLabel = "عبد الباسط عبد الصمد",
        subtitle = "الأذان الكلاسيكي بصوت الشيخ عبد الباسط",
        streamUrl = "https://www.islamcan.com/audio/adhan/azan4.mp3"
    ),
    AL_QATAMI(
        arabicLabel = "ناصر القطامي",
        subtitle = "أذان خاشع بصوت القارئ ناصر القطامي",
        streamUrl = "https://www.islamcan.com/audio/adhan/azan5.mp3"
    );

    companion object {
        fun fromRaw(raw: String?): MuezzinChoice =
            entries.firstOrNull { it.name == raw } ?: HARAM_MAKKI
    }
}

@Immutable
data class AppSettings(
    // 1. العرض والمظهر
    val keepScreenOn: Boolean = true,
    val appLanguage: AppLanguage = AppLanguage.ARABIC,
    val browseMode: BrowseMode = BrowseMode.CONTINUOUS_SCROLL,
    val surahLoadMode: SurahLoadMode = SurahLoadMode.SINGLE_SURAH,
    val lastReadBehavior: LastReadBehavior = LastReadBehavior.AUTO_RESUME,
    val isDarkMode: Boolean = true,
    val showDecorativeBg: Boolean = true,
    val appThemePreset: AppThemePreset = AppThemePreset.EMERALD_ISLAMIC,
    val readerTheme: ReaderTheme = ReaderTheme.AUTO_BY_THEME,
    val customBgColorArgb: Long = 0xFF152927L,
    val recitationBgStyle: RecitationBgStyle = RecitationBgStyle.EMERALD_DOME,
    val showAyahNumbers: Boolean = true,
    val showTashkeel: Boolean = true,
    val quranTextAlign: QuranTextAlign = QuranTextAlign.START,
    val selectionHighlightColorArgb: Long = 0xFFC9A961L,
    val cardCornerStyle: CardCornerStyle = CardCornerStyle.SOFT,
    val displayDensity: DisplayDensity = DisplayDensity.BALANCED,
    val frameStyle: IslamicFrameStyle = IslamicFrameStyle.MADINAH_MUSHAF,
    val autoScrollSpeed: Float = 1.0f,
    val showReadingSidebars: Boolean = true,
    val autoHideReadingSidebars: Boolean = true,

    // 2. خط القرآن الكريم
    val fontSizeSp: Int = 24,
    val arabicFont: ArabicFontChoice = ArabicFontChoice.AMIRI_QURAN,
    val arabicFontWeight: ArabicFontWeightChoice = ArabicFontWeightChoice.BOLD,
    val quranTextColorArgb: Long = 0L, // 0L = تلقائي حسب الثيم
    val isQuranTextBold: Boolean = true,
    val showLetterOutline: Boolean = false,
    val letterOutlineColorArgb: Long = 0xFFD32F2FL, // افتراضي أحمر

    // 3. الصوتيات والتلاوة
    val preferredReciterId: String = "ar.alafasy",
    val audioStorageMode: AudioStorageMode = AudioStorageMode.INTERNAL_APP,
    val wifiOnlyDownload: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val autoPlayNext: Boolean = true,
    val audioRepeatUnit: AudioRepeatUnit = AudioRepeatUnit.NONE,
    val repeatAyahEnabled: Boolean = false,
    val ayahRepeatCount: Int = 3,

    // 4. التفسير، الترجمة، والتدبر
    val wordTapEnabled: Boolean = true,
    val wordMeaningSource: WordMeaningSource = WordMeaningSource.ALMUJAM_ALMUFAHRAS,
    val showMutashabihat: Boolean = true,
    val showQuranTopics: Boolean = true,
    val showTajweed: Boolean = true,
    val showTafsirUnderAyah: Boolean = false,
    val selectedTafsirEdition: TafsirSourceEdition = TafsirSourceEdition.MUYASSAR,
    val tafsirFontSizeSp: Int = 15,

    // 5. البحث، التنبيهات، المزامنة، والمعلومات
    val searchHistory: List<String> = emptyList(),
    val prayerNotificationsEnabled: Boolean = true,
    val wirdReminderEnabled: Boolean = false,
    val dailyReadingReminderEnabled: Boolean = false,
    val wirdReminderHour: Int = 6,
    val wirdReminderMinute: Int = 30,
    val dailyReminderHour: Int = 21,
    val dailyReminderMinute: Int = 0,
    val cloudBackupEnabled: Boolean = false,
    val lastCloudSyncMillis: Long = 0L,

    // 6. مواقيت الصلاة والقبلة والموقع
    val prayerCalculationMethod: PrayerCalculationMethod = PrayerCalculationMethod.UMM_AL_QURA,
    val asrMadhab: AsrMadhabChoice = AsrMadhabChoice.SHAFI_STANDARD,
    val athanEnabled: Boolean = true,
    val muezzin: MuezzinChoice = MuezzinChoice.HARAM_MAKKI,
    val autoUpdateLocation: Boolean = true,
    val prayerVibrationEnabled: Boolean = true,
    val showPrayerCountdown: Boolean = true,
    val autoCompassCorrection: Boolean = true,
    val showHijriDate: Boolean = true,
    val fajrOffsetMin: Int = 0,
    val sunriseOffsetMin: Int = 0,
    val dhuhrOffsetMin: Int = 0,
    val asrOffsetMin: Int = 0,
    val maghribOffsetMin: Int = 0,
    val ishaOffsetMin: Int = 0,
    val locationOnboardingCompleted: Boolean = false,
    val usingGpsLocation: Boolean = false,
    val savedLocationName: String = "القاهرة",
    val savedCountryName: String = "مصر",
    val savedLatitude: Double = 30.0444,
    val savedLongitude: Double = 31.2357,
    val savedTimeZoneId: String = "Africa/Cairo"
)
