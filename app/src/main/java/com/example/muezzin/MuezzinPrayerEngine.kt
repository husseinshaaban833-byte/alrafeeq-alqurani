package com.example.muezzin

import androidx.compose.runtime.Immutable
import com.example.data.model.AsrMadhabChoice
import com.example.data.model.CityLocation
import com.example.data.model.PrayerCalculationMethod
import com.example.util.PrayerMinuteOffsets
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

@Immutable
data class RamadanDayEntry(
    val ramadanDayNumber: Int, // 1..30
    val gregorianShort: String,
    val weekdayArabic: String,
    val imsakFormatted: String,
    val fajrFormatted: String,
    val sunriseFormatted: String,
    val dhuhrFormatted: String,
    val asrFormatted: String,
    val maghribIftarFormatted: String,
    val ishaFormatted: String,
    val fastingDurationLabel: String,
    val isToday: Boolean
)

@Immutable
data class AdhanPhraseLine(
    val arabicText: String,
    val repeatCount: Int,
    val isFajrOnly: Boolean = false
)

object MuezzinPrayerEngine {

    /** Canonical calculation methods without legacy enum aliases (MWL/ISNA duplicates). */
    val primaryCalculationMethods: List<PrayerCalculationMethod> = listOf(
        PrayerCalculationMethod.EGYPTIAN,
        PrayerCalculationMethod.UMM_AL_QURA,
        PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE,
        PrayerCalculationMethod.KARACHI,
        PrayerCalculationMethod.ISNA,
        PrayerCalculationMethod.DUBAI,
        PrayerCalculationMethod.KUWAIT,
        PrayerCalculationMethod.QATAR,
        PrayerCalculationMethod.TURKEY,
        PrayerCalculationMethod.SINGAPORE
    )

    const val AFTER_ADHAN_DUA_ARABIC =
        "اللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ، وَالصَّلَاةِ الْقَائِمَةِ، آتِ مُحَمَّدًا الْوَسِيلَةَ وَالْفَضِيلَةَ، وَابْعَثْهُ مَقَامًا مَحْمُودًا الَّذِي وَعَدْتَهُ."

    const val AFTER_ADHAN_DUA_SOURCE = "صحيح البخاري (٦١٤) • حصن المسلم (٢٥)"

    const val IMSAK_EXPLANATION_ARABIC =
        "الإمساك هو وقت احتياطي يسبق أذان الفجر بعدد دقائق يحدّده المستخدم للاستعداد والتوقف عن الطعام؛ أما وقت الإمساك الشرعي الواجب فهو طلوع الفجر الصادق (أذان الفجر)."

    fun adhanTextLines(prayerId: PrayerId): List<AdhanPhraseLine> {
        val lines = mutableListOf(
            AdhanPhraseLine("اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ", 2),
            AdhanPhraseLine("أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ", 2),
            AdhanPhraseLine("أَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ", 2),
            AdhanPhraseLine("حَيَّ عَلَى الصَّلَاةِ", 2),
            AdhanPhraseLine("حَيَّ عَلَى الْفَلَاحِ", 2)
        )
        if (prayerId == PrayerId.FAJR) {
            lines.add(
                AdhanPhraseLine(
                    arabicText = "الصَّلَاةُ خَيْرٌ مِنَ النَّوْمِ",
                    repeatCount = 2,
                    isFajrOnly = true
                )
            )
        }
        lines.add(AdhanPhraseLine("اللَّهُ أَكْبَرُ، اللَّهُ أَكْبَرُ", 1))
        lines.add(AdhanPhraseLine("لَا إِلَهَ إِلَّا اللَّهُ", 1))
        return lines
    }

    fun resolveTimeZone(city: CityLocation): TimeZone =
        if (city.timeZoneId.isNotBlank()) TimeZone.getTimeZone(city.timeZoneId) else TimeZone.getDefault()

    fun resolveOffsetHours(city: CityLocation, timeMillis: Long): Double {
        return if (city.timeZoneId.isNotBlank()) {
            runCatching {
                TimeZone.getTimeZone(city.timeZoneId).getOffset(timeMillis) / 3_600_000.0
            }.getOrDefault(city.timeZoneOffsetHours)
        } else {
            city.timeZoneOffsetHours
        }
    }

    fun inspectTimeZoneDst(city: CityLocation, timeMillis: Long = System.currentTimeMillis()): TimeZoneDstInfo {
        val tz = resolveTimeZone(city)
        val offsetMs = tz.getOffset(timeMillis)
        val offsetHours = offsetMs / 3_600_000.0
        val wholeHours = offsetMs / 3_600_000
        val remMins = abs((offsetMs % 3_600_000) / 60_000)
        val sign = if (offsetMs >= 0) "+" else "-"
        val offsetLabel = if (remMins == 0) {
            "UTC$sign${abs(wholeHours)}"
        } else {
            String.format(Locale.US, "UTC%s%d:%02d", sign, abs(wholeHours), remMins)
        }
        val isDst = tz.inDaylightTime(java.util.Date(timeMillis))
        val dstSummary = when {
            isDst -> "التوقيت الصيفي (DST) مُفعّل حاليًا تلقائيًا ($offsetLabel)"
            tz.useDaylightTime() -> "التوقيت الشتوي القياسي مُفعّل ($offsetLabel) • يتبدّل تلقائيًا مع DST"
            else -> "توقيت ثابت طوال العام بدون توقيت صيفي ($offsetLabel)"
        }
        return TimeZoneDstInfo(
            timeZoneId = tz.id,
            offsetLabel = offsetLabel,
            isDstActive = isDst,
            dstSummaryArabic = dstSummary
        )
    }

    fun buildDaySchedule(
        city: CityLocation,
        targetDateMillis: Long = System.currentTimeMillis(),
        nowMillis: Long = System.currentTimeMillis(),
        method: PrayerCalculationMethod = PrayerCalculationMethod.EGYPTIAN,
        madhab: AsrMadhabChoice = AsrMadhabChoice.SHAFI_STANDARD,
        offsets: PrayerMinuteOffsets = PrayerMinuteOffsets(),
        highLatRule: HighLatitudeRule = HighLatitudeRule.ANGLE_BASED,
        hijriDayOffset: Int = 0,
        hijriMode: HijriCalendarMode = HijriCalendarMode.UMM_AL_QURA
    ): PrayerDaySchedule {
        val tz = resolveTimeZone(city)
        val targetCal = Calendar.getInstance(tz).apply { timeInMillis = targetDateMillis }
        val nowCal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }

        val tzOffsetHours = resolveOffsetHours(city, targetCal.timeInMillis)
        val todaySolar = computeSolarTimes(
            year = targetCal.get(Calendar.YEAR),
            month = targetCal.get(Calendar.MONTH) + 1,
            day = targetCal.get(Calendar.DAY_OF_MONTH),
            lat = city.latitude,
            lon = city.longitude,
            tzOffsetHours = tzOffsetHours,
            method = method,
            madhab = madhab,
            offsets = offsets,
            highLatRule = highLatRule
        )

        val tomorrowCal = (targetCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
        val tomorrowOffsetHours = resolveOffsetHours(city, tomorrowCal.timeInMillis)
        val tomorrowSolar = computeSolarTimes(
            year = tomorrowCal.get(Calendar.YEAR),
            month = tomorrowCal.get(Calendar.MONTH) + 1,
            day = tomorrowCal.get(Calendar.DAY_OF_MONTH),
            lat = city.latitude,
            lon = city.longitude,
            tzOffsetHours = tomorrowOffsetHours,
            method = method,
            madhab = madhab,
            offsets = offsets,
            highLatRule = highLatRule
        )

        val isToday = targetCal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) &&
            targetCal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR)

        val nowSeconds = nowCal.get(Calendar.HOUR_OF_DAY) * 3600 +
            nowCal.get(Calendar.MINUTE) * 60 +
            nowCal.get(Calendar.SECOND)

        val rawSecMap = linkedMapOf(
            PrayerId.FAJR to (todaySolar.fajrSec to offsets.fajr),
            PrayerId.SUNRISE to (todaySolar.sunriseSec to offsets.sunrise),
            PrayerId.DHUHR to (todaySolar.dhuhrSec to offsets.dhuhr),
            PrayerId.ASR to (todaySolar.asrSec to offsets.asr),
            PrayerId.MAGHRIB to (todaySolar.maghribSec to offsets.maghrib),
            PrayerId.ISHA to (todaySolar.ishaSec to offsets.isha)
        )

        val orderedIds = PrayerId.entries
        val nextIdx = if (isToday) {
            orderedIds.indexOfFirst { (rawSecMap[it]?.first ?: 0) > nowSeconds }
        } else {
            0
        }

        val nextPrayerId: PrayerId
        val nextSecAbsolute: Int
        val prevSecAbsolute: Int
        if (!isToday) {
            nextPrayerId = PrayerId.FAJR
            nextSecAbsolute = rawSecMap[PrayerId.FAJR]!!.first
            prevSecAbsolute = todaySolar.ishaSec - 86_400
        } else if (nextIdx >= 0) {
            nextPrayerId = orderedIds[nextIdx]
            nextSecAbsolute = rawSecMap[nextPrayerId]!!.first
            prevSecAbsolute = if (nextIdx == 0) {
                todaySolar.ishaSec - 86_400
            } else {
                rawSecMap[orderedIds[nextIdx - 1]]!!.first
            }
        } else {
            nextPrayerId = PrayerId.FAJR
            nextSecAbsolute = 86_400 + tomorrowSolar.fajrSec
            prevSecAbsolute = todaySolar.ishaSec
        }

        val currentPrayerId: PrayerId? = when {
            !isToday -> null
            nowSeconds >= todaySolar.ishaSec || nowSeconds < todaySolar.fajrSec -> PrayerId.ISHA
            nowSeconds >= todaySolar.maghribSec -> PrayerId.MAGHRIB
            nowSeconds >= todaySolar.asrSec -> PrayerId.ASR
            nowSeconds >= todaySolar.dhuhrSec -> PrayerId.DHUHR
            nowSeconds >= todaySolar.sunriseSec -> PrayerId.SUNRISE
            else -> PrayerId.FAJR
        }

        val remainingSec = if (isToday) (nextSecAbsolute - nowSeconds).coerceAtLeast(0) else 0
        val totalWindowSec = (nextSecAbsolute - prevSecAbsolute).coerceAtLeast(1)
        val progress = if (isToday) ((nowSeconds - prevSecAbsolute).toFloat() / totalWindowSec.toFloat()).coerceIn(0f, 1f) else 0f

        val slots = orderedIds.map { id ->
            val (sec, manualOff) = rawSecMap[id]!!
            val totalMin = ((sec + 30) / 60).coerceIn(0, 1439)
            val h = totalMin / 60
            val m = totalMin % 60
            PrayerScheduleSlot(
                prayerId = id,
                nameArabic = id.arabicName,
                totalMinutes = totalMin,
                totalSeconds = sec,
                formatted12h = formatHm12h(h, m),
                formatted24h = formatHm24h(h, m),
                manualOffsetMinutes = manualOff,
                isNext = isToday && id == nextPrayerId && (nextIdx >= 0 || id == PrayerId.FAJR),
                isCurrent = isToday && id == currentPrayerId
            )
        }

        val duhaSec = (todaySolar.sunriseSec + 15 * 60) % 86_400
        val zawalSec = todaySolar.solarNoonRawSec
        val nightDuration = ((86_400 + tomorrowSolar.fajrSec) - todaySolar.maghribSec).coerceAtLeast(1)
        val midnightSec = (todaySolar.maghribSec + nightDuration / 2) % 86_400
        val lastThirdSec = (todaySolar.maghribSec + (nightDuration * 2) / 3) % 86_400

        val hijri = HijriCalendarEngine.toHijriParts(
            timeMillis = targetCal.timeInMillis,
            dayOffset = hijriDayOffset,
            mode = hijriMode,
            timeZoneId = tz.id
        )
        val dow = targetCal.get(Calendar.DAY_OF_WEEK)
        val gDay = targetCal.get(Calendar.DAY_OF_MONTH)
        val gMonthIdx = targetCal.get(Calendar.MONTH).coerceIn(0, 11)

        return PrayerDaySchedule(
            dateMillis = targetCal.timeInMillis,
            gregorianShort = "$gDay ${HijriCalendarEngine.GREGORIAN_MONTHS[gMonthIdx]}",
            weekdayArabic = hijri.weekdayArabic,
            hijriShort = hijri.shortFormatted,
            hijriDay = hijri.day,
            hijriMonthName = hijri.monthNameArabic,
            isToday = isToday,
            isFriday = dow == Calendar.FRIDAY,
            isWhiteDay = hijri.isWhiteDay,
            isMondayOrThursday = dow == Calendar.MONDAY || dow == Calendar.THURSDAY,
            slots = slots,
            duhaFormatted12h = formatSeconds12h(duhaSec),
            duhaFormatted24h = formatSeconds24h(duhaSec),
            zawalFormatted12h = formatSeconds12h(zawalSec),
            zawalFormatted24h = formatSeconds24h(zawalSec),
            midnightFormatted12h = formatSeconds12h(midnightSec),
            midnightFormatted24h = formatSeconds24h(midnightSec),
            lastThirdFormatted12h = formatSeconds12h(lastThirdSec),
            lastThirdFormatted24h = formatSeconds24h(lastThirdSec),
            nextPrayerId = nextPrayerId,
            currentPrayerId = currentPrayerId,
            nextCountdownHms = formatDurationHms(remainingSec.toLong()),
            nextProgressFraction = progress,
            highLatitudeFallbackApplied = todaySolar.highLatFallbackApplied
        )
    }

    fun buildScheduleRange(
        city: CityLocation,
        startMillis: Long = System.currentTimeMillis(),
        daysCount: Int,
        method: PrayerCalculationMethod,
        madhab: AsrMadhabChoice,
        offsets: PrayerMinuteOffsets,
        highLatRule: HighLatitudeRule,
        hijriDayOffset: Int = 0,
        hijriMode: HijriCalendarMode = HijriCalendarMode.UMM_AL_QURA
    ): List<PrayerDaySchedule> {
        val tz = resolveTimeZone(city)
        val cal = Calendar.getInstance(tz).apply {
            timeInMillis = startMillis
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return (0 until daysCount.coerceIn(1, 31)).map { offset ->
            val dayCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, offset) }
            buildDaySchedule(
                city = city,
                targetDateMillis = dayCal.timeInMillis,
                nowMillis = startMillis,
                method = method,
                madhab = madhab,
                offsets = offsets,
                highLatRule = highLatRule,
                hijriDayOffset = hijriDayOffset,
                hijriMode = hijriMode
            )
        }
    }

    fun compareMethods(
        city: CityLocation,
        dateMillis: Long = System.currentTimeMillis(),
        selectedMethod: PrayerCalculationMethod,
        madhab: AsrMadhabChoice,
        offsets: PrayerMinuteOffsets,
        highLatRule: HighLatitudeRule,
        timeFormatMode: TimeFormatMode
    ): List<MethodComparisonRow> {
        val base = buildDaySchedule(city, dateMillis, dateMillis, selectedMethod, madhab, offsets, highLatRule)
        val baseFajrMin = base.slot(PrayerId.FAJR).totalMinutes
        val baseIshaMin = base.slot(PrayerId.ISHA).totalMinutes
        return primaryCalculationMethods.map { method ->
            val day = buildDaySchedule(city, dateMillis, dateMillis, method, madhab, offsets, highLatRule)
            val fajrSlot = day.slot(PrayerId.FAJR)
            val ishaSlot = day.slot(PrayerId.ISHA)
            MethodComparisonRow(
                method = method,
                fajrFormatted = fajrSlot.formatted(timeFormatMode),
                dhuhrFormatted = day.slot(PrayerId.DHUHR).formatted(timeFormatMode),
                asrFormatted = day.slot(PrayerId.ASR).formatted(timeFormatMode),
                maghribFormatted = day.slot(PrayerId.MAGHRIB).formatted(timeFormatMode),
                ishaFormatted = ishaSlot.formatted(timeFormatMode),
                fajrDiffMinutes = circularMinuteDiff(fajrSlot.totalMinutes, baseFajrMin),
                ishaDiffMinutes = circularMinuteDiff(ishaSlot.totalMinutes, baseIshaMin),
                isSelected = method == selectedMethod ||
                    (selectedMethod == PrayerCalculationMethod.MWL && method == PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE) ||
                    (selectedMethod == PrayerCalculationMethod.NORTH_AMERICA && method == PrayerCalculationMethod.ISNA)
            )
        }
    }

    fun buildRamadanSchedule(
        city: CityLocation,
        ramadanStartMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
        imsakOffsetMinutes: Int = 10,
        method: PrayerCalculationMethod,
        madhab: AsrMadhabChoice,
        offsets: PrayerMinuteOffsets,
        highLatRule: HighLatitudeRule,
        timeFormatMode: TimeFormatMode,
        hijriDayOffset: Int = 0,
        hijriMode: HijriCalendarMode = HijriCalendarMode.UMM_AL_QURA
    ): List<RamadanDayEntry> {
        val tz = resolveTimeZone(city)
        val safeImsakOffset = imsakOffsetMinutes.coerceIn(0, 60)
        val startCal = Calendar.getInstance(tz).apply {
            timeInMillis = ramadanStartMillis
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val nowCal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }

        return (0 until 30).map { idx ->
            val cal = (startCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, idx) }
            val day = buildDaySchedule(
                city = city,
                targetDateMillis = cal.timeInMillis,
                nowMillis = nowMillis,
                method = method,
                madhab = madhab,
                offsets = offsets,
                highLatRule = highLatRule,
                hijriDayOffset = hijriDayOffset,
                hijriMode = hijriMode
            )
            val fajrSlot = day.slot(PrayerId.FAJR)
            val maghribSlot = day.slot(PrayerId.MAGHRIB)
            val imsakMin = ((fajrSlot.totalMinutes - safeImsakOffset) % 1440 + 1440) % 1440
            val imsakFormatted = formatMinutes(imsakMin, timeFormatMode)
            val fastDurationMin = ((maghribSlot.totalMinutes - fajrSlot.totalMinutes) % 1440 + 1440) % 1440
            val fastH = fastDurationMin / 60
            val fastM = fastDurationMin % 60
            val isToday = cal.get(Calendar.YEAR) == nowCal.get(Calendar.YEAR) &&
                cal.get(Calendar.DAY_OF_YEAR) == nowCal.get(Calendar.DAY_OF_YEAR)

            RamadanDayEntry(
                ramadanDayNumber = idx + 1,
                gregorianShort = day.gregorianShort,
                weekdayArabic = day.weekdayArabic,
                imsakFormatted = imsakFormatted,
                fajrFormatted = fajrSlot.formatted(timeFormatMode),
                sunriseFormatted = day.slot(PrayerId.SUNRISE).formatted(timeFormatMode),
                dhuhrFormatted = day.slot(PrayerId.DHUHR).formatted(timeFormatMode),
                asrFormatted = day.slot(PrayerId.ASR).formatted(timeFormatMode),
                maghribIftarFormatted = maghribSlot.formatted(timeFormatMode),
                ishaFormatted = day.slot(PrayerId.ISHA).formatted(timeFormatMode),
                fastingDurationLabel = String.format(Locale.US, "%d س %02d د", fastH, fastM),
                isToday = isToday
            )
        }
    }

    fun computeIftarOrFajrCountdown(
        todaySchedule: PrayerDaySchedule,
        tomorrowFajrSeconds: Int,
        nowSecondsOfDay: Int
    ): Pair<String, String> {
        val fajrSec = todaySchedule.slot(PrayerId.FAJR).totalSeconds
        val maghribSec = todaySchedule.slot(PrayerId.MAGHRIB).totalSeconds
        return when {
            nowSecondsOfDay < fajrSec -> "المتبقي على أذان الفجر" to formatDurationHms((fajrSec - nowSecondsOfDay).toLong())
            nowSecondsOfDay < maghribSec -> "المتبقي على أذان المغرب (الإفطار)" to formatDurationHms((maghribSec - nowSecondsOfDay).toLong())
            else -> {
                val remain = (86_400 + tomorrowFajrSeconds) - nowSecondsOfDay
                "المتبقي على فجر الغد" to formatDurationHms(remain.coerceAtLeast(0).toLong())
            }
        }
    }

    fun formatMinutes(totalMinutes: Int, mode: TimeFormatMode): String {
        val normalized = ((totalMinutes % 1440) + 1440) % 1440
        val h = normalized / 60
        val m = normalized % 60
        return if (mode == TimeFormatMode.HOUR_24) formatHm24h(h, m) else formatHm12h(h, m)
    }

    fun formatSeconds12h(totalSec: Int): String {
        val normalized = ((totalSec % 86_400) + 86_400) % 86_400
        val totalMin = (normalized + 30) / 60 % 1440
        return formatHm12h(totalMin / 60, totalMin % 60)
    }

    fun formatSeconds24h(totalSec: Int): String {
        val normalized = ((totalSec % 86_400) + 86_400) % 86_400
        val totalMin = (normalized + 30) / 60 % 1440
        return formatHm24h(totalMin / 60, totalMin % 60)
    }

    fun formatHm12h(hour24: Int, minute: Int): String {
        val suffix = if (hour24 < 12) "ص" else "م"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.US, "%02d:%02d %s", hour12, minute, suffix)
    }

    fun formatHm24h(hour24: Int, minute: Int): String =
        String.format(Locale.US, "%02d:%02d", hour24.coerceIn(0, 23), minute.coerceIn(0, 59))

    fun formatDurationHms(durationSeconds: Long): String {
        val safe = durationSeconds.coerceAtLeast(0L)
        val hours = safe / 3600L
        val minutes = (safe % 3600L) / 60L
        val seconds = safe % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }

    private fun circularMinuteDiff(aMin: Int, bMin: Int): Int {
        var diff = aMin - bMin
        if (diff > 720) diff -= 1440
        if (diff < -720) diff += 1440
        return diff
    }

    private data class SolarDayResult(
        val fajrSec: Int,
        val sunriseSec: Int,
        val solarNoonRawSec: Int,
        val dhuhrSec: Int,
        val asrSec: Int,
        val maghribSec: Int,
        val ishaSec: Int,
        val highLatFallbackApplied: Boolean
    )

    private fun computeSolarTimes(
        year: Int,
        month: Int,
        day: Int,
        lat: Double,
        lon: Double,
        tzOffsetHours: Double,
        method: PrayerCalculationMethod,
        madhab: AsrMadhabChoice,
        offsets: PrayerMinuteOffsets,
        highLatRule: HighLatitudeRule
    ): SolarDayResult {
        val jd = julianDate(year, month, day) - lon / (15.0 * 24.0)
        val (declination, equationOfTime) = sunPosition(jd)

        val dhuhrHours = fixHour(12.0 + tzOffsetHours - lon / 15.0 - equationOfTime)
        val sunriseHa = hourAngleSafe(lat, declination, -0.8333)
        val sunriseHours = dhuhrHours - sunriseHa / 15.0
        val sunsetHours = dhuhrHours + sunriseHa / 15.0
        val nightHours = fixHour(sunriseHours + 24.0 - sunsetHours)

        var fallbackApplied = false

        val fajrHa = hourAngleOrNull(lat, declination, -method.fajrAngle)
        val fajrHours = if (fajrHa != null) {
            val raw = dhuhrHours - fajrHa / 15.0
            if (highLatRule != HighLatitudeRule.NONE && abs(lat) >= 48.0) {
                val portion = nightPortion(highLatRule, method.fajrAngle) * nightHours
                val rawNightDiff = fixHour(sunriseHours - raw)
                if (rawNightDiff > portion) {
                    fallbackApplied = true
                    sunriseHours - portion
                } else raw
            } else raw
        } else {
            fallbackApplied = true
            when (highLatRule) {
                HighLatitudeRule.NONE -> sunriseHours - (1.0 / 7.0) * nightHours
                else -> sunriseHours - nightPortion(highLatRule, method.fajrAngle) * nightHours
            }
        }

        val ishaHours = if (method.ishaIntervalMinutes != null) {
            sunsetHours + (method.ishaIntervalMinutes / 60.0)
        } else {
            val angle = method.ishaAngle ?: 17.5
            val ishaHa = hourAngleOrNull(lat, declination, -angle)
            if (ishaHa != null) {
                val raw = dhuhrHours + ishaHa / 15.0
                if (highLatRule != HighLatitudeRule.NONE && abs(lat) >= 48.0) {
                    val portion = nightPortion(highLatRule, angle) * nightHours
                    val rawNightDiff = fixHour(raw - sunsetHours)
                    if (rawNightDiff > portion) {
                        fallbackApplied = true
                        sunsetHours + portion
                    } else raw
                } else raw
            } else {
                fallbackApplied = true
                when (highLatRule) {
                    HighLatitudeRule.NONE -> sunsetHours + (1.0 / 7.0) * nightHours
                    else -> sunsetHours + nightPortion(highLatRule, angle) * nightHours
                }
            }
        }

        val asrAlt = Math.toDegrees(
            atan(1.0 / (madhab.shadowFactor.toDouble() + tan(Math.toRadians(abs(lat - declination)))))
        )
        val asrHours = dhuhrHours + hourAngleSafe(lat, declination, asrAlt) / 15.0
        val maghribHours = sunsetHours + (method.maghribDelayMinutes / 60.0)

        fun toAdjustedSeconds(baseHours: Double, offsetMinutes: Int): Int {
            val totalSecs = (fixHour(baseHours) * 3600.0).roundToInt() + offsetMinutes * 60
            return ((totalSecs % 86_400) + 86_400) % 86_400
        }

        val solarNoonRawSec = ((fixHour(dhuhrHours) * 3600.0).roundToInt() % 86_400 + 86_400) % 86_400
        return SolarDayResult(
            fajrSec = toAdjustedSeconds(fajrHours, offsets.fajr),
            sunriseSec = toAdjustedSeconds(sunriseHours, offsets.sunrise),
            solarNoonRawSec = solarNoonRawSec,
            dhuhrSec = toAdjustedSeconds(dhuhrHours, offsets.dhuhr),
            asrSec = toAdjustedSeconds(asrHours, offsets.asr),
            maghribSec = toAdjustedSeconds(maghribHours, offsets.maghrib),
            ishaSec = toAdjustedSeconds(ishaHours, offsets.isha),
            highLatFallbackApplied = fallbackApplied
        )
    }

    private fun nightPortion(rule: HighLatitudeRule, angle: Double): Double = when (rule) {
        HighLatitudeRule.MIDNIGHT -> 0.5
        HighLatitudeRule.ONE_SEVENTH -> 1.0 / 7.0
        HighLatitudeRule.ANGLE_BASED -> angle / 60.0
        HighLatitudeRule.NONE -> 1.0 / 7.0
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(Math.toRadians(g)) + 0.020 * sin(Math.toRadians(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = Math.toDegrees(atan2(cos(Math.toRadians(e)) * sin(Math.toRadians(l)), cos(Math.toRadians(l)))) / 15.0
        val decl = Math.toDegrees(asin(sin(Math.toRadians(e)) * sin(Math.toRadians(l))))
        val eqt = q / 15.0 - fixHour(ra)
        return decl to eqt
    }

    private fun hourAngleOrNull(lat: Double, decl: Double, alt: Double): Double? {
        val denom = cos(Math.toRadians(lat)) * cos(Math.toRadians(decl))
        if (abs(denom) < 1e-9) return null
        val cosH = (sin(Math.toRadians(alt)) - sin(Math.toRadians(lat)) * sin(Math.toRadians(decl))) / denom
        if (cosH < -1.0 || cosH > 1.0) return null
        return Math.toDegrees(acos(cosH))
    }

    private fun hourAngleSafe(lat: Double, decl: Double, alt: Double): Double {
        val cosH = (sin(Math.toRadians(alt)) - sin(Math.toRadians(lat)) * sin(Math.toRadians(decl))) /
            (cos(Math.toRadians(lat)) * cos(Math.toRadians(decl)))
        return Math.toDegrees(acos(cosH.coerceIn(-1.0, 1.0)))
    }

    private fun fixAngle(a: Double): Double {
        var res = a % 360.0
        if (res < 0) res += 360.0
        return res
    }

    private fun fixHour(h: Double): Double {
        var res = h % 24.0
        if (res < 0) res += 24.0
        return res
    }
}
