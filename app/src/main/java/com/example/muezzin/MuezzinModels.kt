package com.example.muezzin

import androidx.compose.runtime.Immutable
import com.example.data.model.CityLocation
import com.example.data.model.MuezzinChoice
import com.example.data.model.PrayerCalculationMethod

enum class PrayerId(
    val key: String,
    val arabicName: String,
    val isObligatory: Boolean,
    val defaultIqamahMinutes: Int
) {
    FAJR("fajr", "الفجر", isObligatory = true, defaultIqamahMinutes = 20),
    SUNRISE("sunrise", "الشروق", isObligatory = false, defaultIqamahMinutes = 0),
    DHUHR("dhuhr", "الظهر", isObligatory = true, defaultIqamahMinutes = 15),
    ASR("asr", "العصر", isObligatory = true, defaultIqamahMinutes = 15),
    MAGHRIB("maghrib", "المغرب", isObligatory = true, defaultIqamahMinutes = 10),
    ISHA("isha", "العشاء", isObligatory = true, defaultIqamahMinutes = 15);

    companion object {
        val obligatoryPrayers: List<PrayerId> = entries.filter { it.isObligatory }
        fun fromKey(key: String?): PrayerId? = entries.firstOrNull { it.key == key }
    }
}

enum class HighLatitudeRule(
    val arabicLabel: String,
    val description: String
) {
    ANGLE_BASED(
        arabicLabel = "حسب الزاوية (Angle-Based)",
        description = "تقسيم الليل بنسبة زاوية الفجر أو العشاء إلى ٦٠، مناسب لمعظم المدن الأوروبية"
    ),
    MIDNIGHT(
        arabicLabel = "منتصف الليل (Middle of Night)",
        description = "تقدير الفجر والعشاء عند منتصف الليل عند تعذّر الحساب الفلكي"
    ),
    ONE_SEVENTH(
        arabicLabel = "سبع الليل (One-Seventh)",
        description = "تقدير الفجر بآخر سبع من الليل والعشاء بأول سبع منه"
    ),
    NONE(
        arabicLabel = "بدون تعديل",
        description = "اعتماد الحساب الفلكي المباشر دون قاعدة تعويض للخطوط العليا"
    );

    companion object {
        fun fromRaw(raw: String?): HighLatitudeRule =
            entries.firstOrNull { it.name == raw } ?: ANGLE_BASED
    }
}

enum class TimeFormatMode(val arabicLabel: String) {
    HOUR_12("١٢ ساعة (ص / م)"),
    HOUR_24("٢٤ ساعة");

    companion object {
        fun fromRaw(raw: String?): TimeFormatMode =
            entries.firstOrNull { it.name == raw } ?: HOUR_12
    }
}

enum class IqamahSoundType(val arabicLabel: String) {
    SOFT_CHIME("نغمة تنبيه هادئة"),
    SYSTEM_NOTIFICATION("نغمة إشعارات النظام"),
    SILENT_VIBRATE("صامت مع اهتزاز"),
    MUEZZIN_SHORT("تكبيرة قصيرة (إن توفرت)");

    companion object {
        fun fromRaw(raw: String?): IqamahSoundType =
            entries.firstOrNull { it.name == raw } ?: SOFT_CHIME
    }
}

enum class MuezzinCategory(val arabicLabel: String) {
    ALL("الكل"),
    HARAMAIN("الحرمين الشريفين"),
    EGYPTIAN("المدرسة المصرية"),
    GULF("المدرسة الخليجية"),
    SYSTEM("نغمات النظام");
}

@Immutable
data class MuezzinCatalogItem(
    val id: String,
    val nameArabic: String,
    val subtitleArabic: String,
    val category: MuezzinCategory,
    val remoteUrl: String?,
    val sourceNote: String,
    val estimatedSizeLabel: String,
    val isBuiltInTone: Boolean = false,
    val legacyChoice: MuezzinChoice? = null
)

enum class DownloadState {
    NOT_DOWNLOADED,
    DOWNLOADING,
    DOWNLOADED,
    ERROR
}

@Immutable
data class MuezzinDownloadInfo(
    val muezzinId: String,
    val state: DownloadState = DownloadState.NOT_DOWNLOADED,
    val fileSizeBytes: Long = 0L,
    val progressPercent: Int = 0,
    val errorMessage: String? = null
)

@Immutable
data class PerPrayerConfig(
    val adhanEnabled: Boolean = true,
    val muezzinId: String? = null, // null -> use defaultMuezzinId
    val iqamahMinutesAfterAdhan: Int = 15,
    val iqamahAlertEnabled: Boolean = true,
    val preIqamahAlertMinutes: Int = 3
)

@Immutable
data class SmartReminderSettings(
    val prePrayerEnabled: Boolean = true,
    val prePrayerMinutes: Int = 15,
    val nextPrayerReminderEnabled: Boolean = true,
    val iqamahAlertsEnabled: Boolean = true,
    val iqamahSoundType: IqamahSoundType = IqamahSoundType.SOFT_CHIME,
    val morningAdhkarEnabled: Boolean = true,
    val morningAdhkarMinutesAfterFajr: Int = 25,
    val eveningAdhkarEnabled: Boolean = true,
    val eveningAdhkarMinutesAfterAsr: Int = 30,
    val sleepAdhkarEnabled: Boolean = false,
    val sleepAdhkarHour: Int = 22,
    val sleepAdhkarMinute: Int = 30,
    val duhaEnabled: Boolean = false,
    val duhaMinutesAfterSunrise: Int = 25,
    val qiyamEnabled: Boolean = false,
    val fridayReminderEnabled: Boolean = true,
    val mondayThursdayFastingEnabled: Boolean = false,
    val whiteDaysFastingEnabled: Boolean = false
)

@Immutable
data class MuezzinPreferences(
    val defaultMuezzinId: String = "haram_makki",
    val highLatitudeRule: HighLatitudeRule = HighLatitudeRule.ANGLE_BASED,
    val timeFormatMode: TimeFormatMode = TimeFormatMode.HOUR_12,
    val adhanVolumeFraction: Float = 0.85f,
    val respectSilentAndDnd: Boolean = true,
    val showLockScreenNotification: Boolean = true,
    val prayerConfigs: Map<PrayerId, PerPrayerConfig> = defaultPrayerConfigs(),
    val reminders: SmartReminderSettings = SmartReminderSettings(),
    val lastTriggeredAdhanKeys: Set<String> = emptySet()
) {
    fun configFor(prayerId: PrayerId): PerPrayerConfig =
        prayerConfigs[prayerId] ?: PerPrayerConfig(
            adhanEnabled = prayerId.isObligatory,
            iqamahMinutesAfterAdhan = prayerId.defaultIqamahMinutes
        )

    fun effectiveMuezzinId(prayerId: PrayerId): String =
        configFor(prayerId).muezzinId?.takeIf { it.isNotBlank() } ?: defaultMuezzinId

    companion object {
        fun defaultPrayerConfigs(): Map<PrayerId, PerPrayerConfig> =
            PrayerId.obligatoryPrayers.associateWith { prayer ->
                PerPrayerConfig(
                    adhanEnabled = true,
                    muezzinId = null,
                    iqamahMinutesAfterAdhan = prayer.defaultIqamahMinutes,
                    iqamahAlertEnabled = true,
                    preIqamahAlertMinutes = 3
                )
            }
    }
}

@Immutable
data class MuezzinCityEntry(
    val cityArabic: String,
    val governorateArabic: String,
    val countryArabic: String,
    val searchAliases: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneOffsetHours: Double,
    val timeZoneId: String
) {
    fun toCityLocation(): CityLocation = CityLocation(
        nameArabic = cityArabic,
        countryArabic = countryArabic,
        latitude = latitude,
        longitude = longitude,
        timeZoneOffsetHours = timeZoneOffsetHours,
        timeZoneId = timeZoneId
    )
}

@Immutable
data class PrayerScheduleSlot(
    val prayerId: PrayerId,
    val nameArabic: String,
    val totalMinutes: Int,
    val totalSeconds: Int,
    val formatted12h: String,
    val formatted24h: String,
    val manualOffsetMinutes: Int,
    val isNext: Boolean = false,
    val isCurrent: Boolean = false
) {
    fun formatted(mode: TimeFormatMode): String =
        if (mode == TimeFormatMode.HOUR_24) formatted24h else formatted12h
}

@Immutable
data class PrayerDaySchedule(
    val dateMillis: Long,
    val gregorianShort: String,
    val weekdayArabic: String,
    val hijriShort: String,
    val hijriDay: Int,
    val hijriMonthName: String,
    val isToday: Boolean,
    val isFriday: Boolean,
    val isWhiteDay: Boolean,
    val isMondayOrThursday: Boolean,
    val slots: List<PrayerScheduleSlot>,
    val duhaFormatted12h: String,
    val duhaFormatted24h: String,
    val zawalFormatted12h: String,
    val zawalFormatted24h: String,
    val midnightFormatted12h: String,
    val midnightFormatted24h: String,
    val lastThirdFormatted12h: String,
    val lastThirdFormatted24h: String,
    val nextPrayerId: PrayerId,
    val currentPrayerId: PrayerId?,
    val nextCountdownHms: String,
    val nextProgressFraction: Float,
    val highLatitudeFallbackApplied: Boolean
) {
    fun slot(id: PrayerId): PrayerScheduleSlot = slots.first { it.prayerId == id }
}

@Immutable
data class MethodComparisonRow(
    val method: PrayerCalculationMethod,
    val fajrFormatted: String,
    val dhuhrFormatted: String,
    val asrFormatted: String,
    val maghribFormatted: String,
    val ishaFormatted: String,
    val fajrDiffMinutes: Int,
    val ishaDiffMinutes: Int,
    val isSelected: Boolean
)

@Immutable
data class TimeZoneDstInfo(
    val timeZoneId: String,
    val offsetLabel: String,
    val isDstActive: Boolean,
    val dstSummaryArabic: String
)

@Immutable
data class ActiveIqamahState(
    val prayerId: PrayerId,
    val prayerNameArabic: String,
    val startTimeMillis: Long,
    val targetTimeMillis: Long,
    val expectedTimeFormatted: String,
    val totalDurationSeconds: Long,
    val remainingSeconds: Long,
    val isManual: Boolean = false
) {
    val progressFraction: Float
        get() {
            val total = totalDurationSeconds.coerceAtLeast(1L).toFloat()
            val elapsed = (totalDurationSeconds - remainingSeconds).coerceAtLeast(0L).toFloat()
            return (elapsed / total).coerceIn(0f, 1f)
        }
    val isCompleted: Boolean
        get() = remainingSeconds <= 0L
}

@Immutable
data class AdhanPlaybackState(
    val isPlaying: Boolean = false,
    val isPreview: Boolean = false,
    val prayerId: PrayerId = PrayerId.FAJR,
    val prayerNameArabic: String = "الفجر",
    val cityDisplayName: String = "",
    val muezzinId: String = "haram_makki",
    val muezzinNameArabic: String = "",
    val currentTimeFormatted: String = "",
    val startedAtMillis: Long = 0L,
    val usingFallbackTone: Boolean = false,
    val statusNote: String? = null,
    val volumeFraction: Float = 0.85f
)

enum class MuezzinHubTab(val arabicLabel: String) {
    TODAY("اليوم"),
    SCHEDULE("الجدول"),
    LIBRARY("المؤذنون"),
    REMINDERS("التنبيهات"),
    SETTINGS("المدن والطرق")
}

@Immutable
data class MuezzinUiState(
    val selectedTab: MuezzinHubTab = MuezzinHubTab.TODAY,
    val scheduleMode: ScheduleRangeMode = ScheduleRangeMode.WEEKLY,
    val todaySchedule: PrayerDaySchedule? = null,
    val weeklySchedule: List<PrayerDaySchedule> = emptyList(),
    val monthlySchedule: List<PrayerDaySchedule> = emptyList(),
    val methodComparisons: List<MethodComparisonRow> = emptyList(),
    val tzInfo: TimeZoneDstInfo? = null,
    val activeIqamah: ActiveIqamahState? = null,
    val downloadMap: Map<String, MuezzinDownloadInfo> = emptyMap(),
    val citySearchQuery: String = "",
    val selectedCountryFilter: String? = null,
    val selectedGovernorateFilter: String? = null,
    val currentCity: CityLocation = CityLocation("القاهرة", "مصر", 30.0444, 31.2357, 2.0, "Africa/Cairo"),
    val preferences: MuezzinPreferences = MuezzinPreferences(),
    val statusBannerMessage: String? = null
)

enum class ScheduleRangeMode(val arabicLabel: String) {
    WEEKLY("أسبوعي (٧ أيام)"),
    MONTHLY("شهري (٣٠ يومًا)")
}
