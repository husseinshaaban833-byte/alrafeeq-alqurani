package com.example.muezzin

import android.icu.util.IslamicCalendar
import android.icu.util.ULocale
import androidx.compose.runtime.Immutable
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@Immutable
enum class HijriCalendarMode(val arabicLabel: String) {
    UMM_AL_QURA("تقويم أم القرى"),
    TABULAR_CIVIL("التقويم الهجري الحسابي");

    companion object {
        fun fromRaw(raw: String?): HijriCalendarMode =
            entries.firstOrNull { it.name == raw } ?: UMM_AL_QURA
    }
}

@Immutable
data class HijriDateParts(
    val year: Int,
    val monthOneBased: Int, // 1..12
    val day: Int,           // 1..30
    val monthNameArabic: String,
    val weekdayArabic: String,
    val gregorianDay: Int,
    val gregorianMonthOneBased: Int,
    val gregorianYear: Int,
    val gregorianMonthNameArabic: String,
    val timeMillis: Long
) {
    val isRamadan: Boolean get() = monthOneBased == 9
    val isWhiteDay: Boolean get() = day in 13..15
    val shortFormatted: String get() = "$day $monthNameArabic $year هـ"
    val gregorianShort: String get() = "$gregorianDay $gregorianMonthNameArabic $gregorianYear"
}

@Immutable
data class IslamicOccasion(
    val id: String,
    val titleArabic: String,
    val descriptionArabic: String,
    val hijriMonthOneBased: Int,
    val hijriDay: Int,
    val badgeColorKey: String = "gold"
)

@Immutable
data class HijriCalendarDay(
    val date: HijriDateParts,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val isFriday: Boolean,
    val isMondayOrThursday: Boolean,
    val occasions: List<IslamicOccasion>
)

@Immutable
data class HijriMonthGrid(
    val hijriYear: Int,
    val hijriMonthOneBased: Int,
    val hijriMonthNameArabic: String,
    val firstDayMillis: Long,
    val days: List<HijriCalendarDay>,
    val monthOccasions: List<Pair<HijriDateParts, IslamicOccasion>>,
    val gregorianSpanLabel: String,
    val disclaimer: String
)

object HijriCalendarEngine {

    const val OFFICIAL_DISCLAIMER_ARABIC =
        "تنبيه: التاريخ الهجري المعروض ناتج عن حساب تقويمي فلكي/جَدولي تقريبي (تقويم أم القرى أو الحسابي) مع إمكانية التصحيح اليدوي (±٢ يوم)، ولا يُعدّ إثباتًا شرعيًا رسميًا لرؤية الهلال."

    val HIJRI_MONTHS = arrayOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    val GREGORIAN_MONTHS = arrayOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    val ARABIC_WEEKDAYS = arrayOf(
        "الأحد", "الإثنين", "الثلاثاء", "الأربعاء",
        "الخميس", "الجمعة", "السبت"
    )

    val SHORT_WEEKDAYS = arrayOf("ح", "ن", "ث", "ر", "خ", "ج", "س")

    val ISLAMIC_OCCASIONS: List<IslamicOccasion> = listOf(
        IslamicOccasion(
            id = "hijri_new_year",
            titleArabic = "رأس السنة الهجرية",
            descriptionArabic = "بداية العام الهجري الجديد",
            hijriMonthOneBased = 1, hijriDay = 1
        ),
        IslamicOccasion(
            id = "tasua",
            titleArabic = "يوم تاسوعاء",
            descriptionArabic = "يُستحب صيامه مع عاشوراء",
            hijriMonthOneBased = 1, hijriDay = 9
        ),
        IslamicOccasion(
            id = "ashura",
            titleArabic = "يوم عاشوراء",
            descriptionArabic = "يُسنّ صيامه؛ يكفّر السنة التي قبله",
            hijriMonthOneBased = 1, hijriDay = 10
        ),
        IslamicOccasion(
            id = "isra_miraj",
            titleArabic = "ذكرى الإسراء والمعراج",
            descriptionArabic = "تُذكر في ٢٧ رجب على المشهور تاريخيًا",
            hijriMonthOneBased = 7, hijriDay = 27
        ),
        IslamicOccasion(
            id = "mid_shaban",
            titleArabic = "ليلة النصف من شعبان",
            descriptionArabic = "ليلة الخامس عشر من شهر شعبان",
            hijriMonthOneBased = 8, hijriDay = 15
        ),
        IslamicOccasion(
            id = "ramadan_start",
            titleArabic = "بداية شهر رمضان المبارك",
            descriptionArabic = "أول أيام الصيام — حسب ثبوت الرؤية المحلية",
            hijriMonthOneBased = 9, hijriDay = 1
        ),
        IslamicOccasion(
            id = "last_ten_ramadan",
            titleArabic = "دخول العشر الأواخر من رمضان",
            descriptionArabic = "بداية تحرّي ليلة القدر في الليالي الوترية",
            hijriMonthOneBased = 9, hijriDay = 21
        ),
        IslamicOccasion(
            id = "laylat_qadr_27",
            titleArabic = "ليلة ٢٧ رمضان (من أرجى الوتر)",
            descriptionArabic = "تُتحرّى ليلة القدر في جميع وتر العشر الأواخر",
            hijriMonthOneBased = 9, hijriDay = 27
        ),
        IslamicOccasion(
            id = "eid_fitr",
            titleArabic = "عيد الفطر المبارك",
            descriptionArabic = "أول أيام شهر شوال (يحرم صيامه)",
            hijriMonthOneBased = 10, hijriDay = 1
        ),
        IslamicOccasion(
            id = "dhul_hijjah_ten",
            titleArabic = "دخول عشر ذي الحجة",
            descriptionArabic = "أفضل أيام الدنيا للعمل الصالح",
            hijriMonthOneBased = 12, hijriDay = 1
        ),
        IslamicOccasion(
            id = "arafah",
            titleArabic = "يوم عرفة",
            descriptionArabic = "يُسنّ صيامه لغير الحاج؛ يكفّر سنتين",
            hijriMonthOneBased = 12, hijriDay = 9
        ),
        IslamicOccasion(
            id = "eid_adha",
            titleArabic = "عيد الأضحى المبارك",
            descriptionArabic = "العاشر من ذي الحجة",
            hijriMonthOneBased = 12, hijriDay = 10
        )
    )

    fun toHijriParts(
        timeMillis: Long,
        dayOffset: Int = 0,
        mode: HijriCalendarMode = HijriCalendarMode.UMM_AL_QURA,
        timeZoneId: String = ""
    ): HijriDateParts {
        val safeOffset = dayOffset.coerceIn(-2, 2)
        val tz = resolveTimeZone(timeZoneId)
        val adjustedMillis = timeMillis + safeOffset * 86_400_000L

        val greg = Calendar.getInstance(tz).apply { this.timeInMillis = timeMillis }
        val dayOfWeekIdx = (greg.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
        val gDay = greg.get(Calendar.DAY_OF_MONTH)
        val gMonth = greg.get(Calendar.MONTH) + 1
        val gYear = greg.get(Calendar.YEAR)

        val (hYear, hMonthOneBased, hDay) = try {
            val cal = createIslamicCalendar(mode, tz)
            cal.timeInMillis = adjustedMillis
            Triple(
                cal.get(IslamicCalendar.YEAR),
                (cal.get(IslamicCalendar.MONTH) + 1).coerceIn(1, 12),
                cal.get(IslamicCalendar.DAY_OF_MONTH).coerceIn(1, 30)
            )
        } catch (_: Exception) {
            Triple(1448, 1, 1)
        }

        return HijriDateParts(
            year = hYear,
            monthOneBased = hMonthOneBased,
            day = hDay,
            monthNameArabic = HIJRI_MONTHS[(hMonthOneBased - 1).coerceIn(0, 11)],
            weekdayArabic = ARABIC_WEEKDAYS[dayOfWeekIdx],
            gregorianDay = gDay,
            gregorianMonthOneBased = gMonth,
            gregorianYear = gYear,
            gregorianMonthNameArabic = GREGORIAN_MONTHS[(gMonth - 1).coerceIn(0, 11)],
            timeMillis = timeMillis
        )
    }

    fun occasionsFor(parts: HijriDateParts): List<IslamicOccasion> =
        ISLAMIC_OCCASIONS.filter {
            it.hijriMonthOneBased == parts.monthOneBased && it.hijriDay == parts.day
        }

    fun buildMonthGrid(
        referenceMillis: Long = System.currentTimeMillis(),
        monthShift: Int = 0,
        dayOffset: Int = 0,
        mode: HijriCalendarMode = HijriCalendarMode.UMM_AL_QURA,
        timeZoneId: String = ""
    ): HijriMonthGrid {
        val tz = resolveTimeZone(timeZoneId)
        val todayParts = toHijriParts(referenceMillis, dayOffset, mode, timeZoneId)

        var targetYear = todayParts.year
        var targetMonth = todayParts.monthOneBased + monthShift
        while (targetMonth > 12) {
            targetMonth -= 12
            targetYear += 1
        }
        while (targetMonth < 1) {
            targetMonth += 12
            targetYear -= 1
        }

        val safeOffset = dayOffset.coerceIn(-2, 2)
        // Find the actual Gregorian millis corresponding to Hijri (targetYear, targetMonth, 1)
        val firstDayMillis = findGregorianMillisForHijri(
            hijriYear = targetYear,
            hijriMonthOneBased = targetMonth,
            hijriDay = 1,
            dayOffset = safeOffset,
            mode = mode,
            tz = tz
        )

        val monthDays = mutableListOf<HijriCalendarDay>()
        val monthOccasions = mutableListOf<Pair<HijriDateParts, IslamicOccasion>>()

        // Build all days belonging to targetYear/targetMonth (29 or 30 days)
        val cursor = Calendar.getInstance(tz).apply {
            this.timeInMillis = firstDayMillis
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        for (i in 0 until 32) {
            val parts = toHijriParts(cursor.timeInMillis, safeOffset, mode, timeZoneId)
            if (i > 0 && (parts.monthOneBased != targetMonth || parts.year != targetYear)) break
            val dow = cursor.get(Calendar.DAY_OF_WEEK)
            val occasions = occasionsFor(parts)
            occasions.forEach { occ -> monthOccasions.add(parts to occ) }
            val isToday = parts.gregorianYear == todayParts.gregorianYear &&
                parts.gregorianMonthOneBased == todayParts.gregorianMonthOneBased &&
                parts.gregorianDay == todayParts.gregorianDay
            monthDays.add(
                HijriCalendarDay(
                    date = parts,
                    isCurrentMonth = true,
                    isToday = isToday,
                    isFriday = dow == Calendar.FRIDAY,
                    isMondayOrThursday = dow == Calendar.MONDAY || dow == Calendar.THURSDAY,
                    occasions = occasions
                )
            )
            cursor.add(Calendar.DAY_OF_MONTH, 1)
        }

        // Determine leading padding cells (Sunday = 0 ... Saturday = 6)
        val firstCal = Calendar.getInstance(tz).apply { this.timeInMillis = firstDayMillis }
        val leadingEmpty = (firstCal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
        val padded = mutableListOf<HijriCalendarDay>()
        for (lead in leadingEmpty downTo 1) {
            val prevMillis = firstDayMillis - lead * 86_400_000L
            val prevParts = toHijriParts(prevMillis, safeOffset, mode, timeZoneId)
            val prevCal = Calendar.getInstance(tz).apply { this.timeInMillis = prevMillis }
            val dow = prevCal.get(Calendar.DAY_OF_WEEK)
            padded.add(
                HijriCalendarDay(
                    date = prevParts,
                    isCurrentMonth = false,
                    isToday = false,
                    isFriday = dow == Calendar.FRIDAY,
                    isMondayOrThursday = dow == Calendar.MONDAY || dow == Calendar.THURSDAY,
                    occasions = occasionsFor(prevParts)
                )
            )
        }
        padded.addAll(monthDays)

        // Trailing cells to complete final week row
        val trailing = (7 - (padded.size % 7)) % 7
        val lastMillis = monthDays.lastOrNull()?.date?.timeMillis ?: firstDayMillis
        for (trail in 1..trailing) {
            val nextMillis = lastMillis + trail * 86_400_000L
            val nextParts = toHijriParts(nextMillis, safeOffset, mode, timeZoneId)
            val nextCal = Calendar.getInstance(tz).apply { this.timeInMillis = nextMillis }
            val dow = nextCal.get(Calendar.DAY_OF_WEEK)
            padded.add(
                HijriCalendarDay(
                    date = nextParts,
                    isCurrentMonth = false,
                    isToday = false,
                    isFriday = dow == Calendar.FRIDAY,
                    isMondayOrThursday = dow == Calendar.MONDAY || dow == Calendar.THURSDAY,
                    occasions = occasionsFor(nextParts)
                )
            )
        }

        val firstGreg = monthDays.firstOrNull()?.date
        val lastGreg = monthDays.lastOrNull()?.date
        val gregSpan = if (firstGreg != null && lastGreg != null) {
            if (firstGreg.gregorianMonthOneBased == lastGreg.gregorianMonthOneBased &&
                firstGreg.gregorianYear == lastGreg.gregorianYear
            ) {
                "${firstGreg.gregorianMonthNameArabic} ${firstGreg.gregorianYear}"
            } else if (firstGreg.gregorianYear == lastGreg.gregorianYear) {
                "${firstGreg.gregorianMonthNameArabic} - ${lastGreg.gregorianMonthNameArabic} ${firstGreg.gregorianYear}"
            } else {
                "${firstGreg.gregorianMonthNameArabic} ${firstGreg.gregorianYear} - ${lastGreg.gregorianMonthNameArabic} ${lastGreg.gregorianYear}"
            }
        } else {
            ""
        }

        return HijriMonthGrid(
            hijriYear = targetYear,
            hijriMonthOneBased = targetMonth,
            hijriMonthNameArabic = HIJRI_MONTHS[(targetMonth - 1).coerceIn(0, 11)],
            firstDayMillis = firstDayMillis,
            days = padded,
            monthOccasions = monthOccasions,
            gregorianSpanLabel = gregSpan,
            disclaimer = OFFICIAL_DISCLAIMER_ARABIC
        )
    }

    fun findNextRamadanStartMillis(
        referenceMillis: Long = System.currentTimeMillis(),
        dayOffset: Int = 0,
        mode: HijriCalendarMode = HijriCalendarMode.UMM_AL_QURA,
        timeZoneId: String = ""
    ): Long {
        val tz = resolveTimeZone(timeZoneId)
        val nowParts = toHijriParts(referenceMillis, dayOffset, mode, timeZoneId)
        val targetYear = if (nowParts.monthOneBased <= 9) nowParts.year else nowParts.year + 1
        return findGregorianMillisForHijri(targetYear, 9, 1, dayOffset, mode, tz)
    }

    private fun findGregorianMillisForHijri(
        hijriYear: Int,
        hijriMonthOneBased: Int,
        hijriDay: Int,
        dayOffset: Int,
        mode: HijriCalendarMode,
        tz: TimeZone
    ): Long {
        val cal = createIslamicCalendar(mode, tz)
        cal.set(IslamicCalendar.YEAR, hijriYear)
        cal.set(IslamicCalendar.MONTH, (hijriMonthOneBased - 1).coerceIn(0, 11))
        cal.set(IslamicCalendar.DAY_OF_MONTH, hijriDay)
        cal.set(IslamicCalendar.HOUR_OF_DAY, 12)
        cal.set(IslamicCalendar.MINUTE, 0)
        cal.set(IslamicCalendar.SECOND, 0)
        cal.set(IslamicCalendar.MILLISECOND, 0)
        return cal.timeInMillis - dayOffset.coerceIn(-2, 2) * 86_400_000L
    }

    private fun createIslamicCalendar(mode: HijriCalendarMode, tz: TimeZone): IslamicCalendar {
        val cal = IslamicCalendar(android.icu.util.TimeZone.getTimeZone(tz.id), ULocale("ar@calendar=islamic-umalqura"))
        cal.calculationType = when (mode) {
            HijriCalendarMode.UMM_AL_QURA -> IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
            HijriCalendarMode.TABULAR_CIVIL -> IslamicCalendar.CalculationType.ISLAMIC_CIVIL
        }
        return cal
    }

    private fun resolveTimeZone(timeZoneId: String): TimeZone =
        if (timeZoneId.isNotBlank()) TimeZone.getTimeZone(timeZoneId) else TimeZone.getDefault()

    fun formatArabicDateLine(timeMillis: Long, dayOffset: Int, mode: HijriCalendarMode, tzId: String = ""): Pair<String, String> {
        val parts = toHijriParts(timeMillis, dayOffset, mode, tzId)
        val greg = "${parts.weekdayArabic} ${parts.gregorianDay} ${parts.gregorianMonthNameArabic} ${parts.gregorianYear}"
        val hijri = parts.shortFormatted
        return greg to hijri
    }

    fun formatWeekdayArabic(cal: Calendar): String {
        val idx = (cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
        return ARABIC_WEEKDAYS[idx]
    }
}
