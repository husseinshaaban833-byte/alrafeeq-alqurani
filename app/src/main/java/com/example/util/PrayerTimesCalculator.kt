package com.example.util

import android.hardware.GeomagneticField
import android.icu.util.IslamicCalendar
import com.example.data.model.AppSettings
import com.example.data.model.AsrMadhabChoice
import com.example.data.model.CityLocation
import com.example.data.model.PrayerCalculationMethod
import com.example.data.model.PrayerTimeEntry
import com.example.data.model.PrayerTimesResult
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
import kotlin.math.sqrt
import kotlin.math.tan

data class PrayerMinuteOffsets(
    val fajr: Int = 0,
    val sunrise: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0
) {
    companion object {
        fun fromSettings(settings: AppSettings): PrayerMinuteOffsets = PrayerMinuteOffsets(
            fajr = settings.fajrOffsetMin,
            sunrise = settings.sunriseOffsetMin,
            dhuhr = settings.dhuhrOffsetMin,
            asr = settings.asrOffsetMin,
            maghrib = settings.maghribOffsetMin,
            isha = settings.ishaOffsetMin
        )
    }
}

object PrayerTimesCalculator {

    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206

    private val HIJRI_MONTHS = arrayOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val GREGORIAN_ARABIC_MONTHS = arrayOf(
        "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
        "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    private val ARABIC_WEEKDAYS = arrayOf(
        "الأحد", "الإثنين", "الثلاثاء", "الأربعاء",
        "الخميس", "الجمعة", "السبت"
    )

    fun calculate(
        city: CityLocation,
        calendar: Calendar = Calendar.getInstance(),
        method: PrayerCalculationMethod = PrayerCalculationMethod.UMM_AL_QURA,
        madhab: AsrMadhabChoice = AsrMadhabChoice.SHAFI_STANDARD,
        offsets: PrayerMinuteOffsets = PrayerMinuteOffsets()
    ): PrayerTimesResult {
        val tzOffsetHours = resolveEffectiveTimeZoneOffsetHours(city, calendar.timeInMillis)

        val todayTimes = computeSolarTimesForDate(
            year = calendar.get(Calendar.YEAR),
            month = calendar.get(Calendar.MONTH) + 1,
            day = calendar.get(Calendar.DAY_OF_MONTH),
            lat = city.latitude,
            lon = city.longitude,
            tzOffsetHours = tzOffsetHours,
            method = method,
            madhab = madhab,
            offsets = offsets
        )

        val tomorrowCal = (calendar.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
        val tomorrowTimes = computeSolarTimesForDate(
            year = tomorrowCal.get(Calendar.YEAR),
            month = tomorrowCal.get(Calendar.MONTH) + 1,
            day = tomorrowCal.get(Calendar.DAY_OF_MONTH),
            lat = city.latitude,
            lon = city.longitude,
            tzOffsetHours = tzOffsetHours,
            method = method,
            madhab = madhab,
            offsets = offsets
        )

        val entries = listOf(
            buildEntry("fajr", "الفجر", todayTimes.fajrSec, offsets.fajr, isMajorPrayer = true),
            buildEntry("sunrise", "الشروق", todayTimes.sunriseSec, offsets.sunrise, isMajorPrayer = false),
            buildEntry("dhuhr", "الظهر", todayTimes.dhuhrSec, offsets.dhuhr, isMajorPrayer = true),
            buildEntry("asr", "العصر", todayTimes.asrSec, offsets.asr, isMajorPrayer = true),
            buildEntry("maghrib", "المغرب", todayTimes.maghribSec, offsets.maghrib, isMajorPrayer = true),
            buildEntry("isha", "العشاء", todayTimes.ishaSec, offsets.isha, isMajorPrayer = true)
        )

        val localNowCal = if (city.timeZoneId.isNotBlank()) {
            Calendar.getInstance(TimeZone.getTimeZone(city.timeZoneId)).apply {
                timeInMillis = calendar.timeInMillis
            }
        } else {
            calendar
        }
        val nowSeconds = localNowCal.get(Calendar.HOUR_OF_DAY) * 3600 +
            localNowCal.get(Calendar.MINUTE) * 60 +
            localNowCal.get(Calendar.SECOND)

        val entrySecs = listOf(
            todayTimes.fajrSec,
            todayTimes.sunriseSec,
            todayTimes.dhuhrSec,
            todayTimes.asrSec,
            todayTimes.maghribSec,
            todayTimes.ishaSec
        )

        val nextIdx = entrySecs.indexOfFirst { it > nowSeconds }
        val nextPrayerEntry: PrayerTimeEntry
        val prevSec: Int
        val nextSecAbsolute: Int

        if (nextIdx >= 0) {
            nextPrayerEntry = entries[nextIdx]
            nextSecAbsolute = entrySecs[nextIdx]
            prevSec = if (nextIdx == 0) {
                // Before Fajr: previous boundary was yesterday's Isha (approx today's isha - 24h)
                todayTimes.ishaSec - 86_400
            } else {
                entrySecs[nextIdx - 1]
            }
        } else {
            // After Isha: next prayer is tomorrow's Fajr
            nextPrayerEntry = buildEntry("fajr", "الفجر", tomorrowTimes.fajrSec, offsets.fajr, isMajorPrayer = true)
            prevSec = todayTimes.ishaSec
            nextSecAbsolute = 86_400 + tomorrowTimes.fajrSec
        }

        val remainingSeconds = (nextSecAbsolute - nowSeconds).coerceAtLeast(0)
        val totalWindowSeconds = (nextSecAbsolute - prevSec).coerceAtLeast(1)
        val elapsedFraction = ((nowSeconds - prevSec).toFloat() / totalWindowSeconds.toFloat()).coerceIn(0f, 1f)

        val diffH = remainingSeconds / 3600
        val diffM = (remainingSeconds % 3600) / 60
        val diffS = remainingSeconds % 60
        val countdownHm = String.format(Locale.US, "%02d:%02d", diffH, diffM)
        val countdownHms = String.format(Locale.US, "%02d:%02d:%02d", diffH, diffM, diffS)

        val currentActivePrayerName = when {
            nowSeconds >= todayTimes.ishaSec || nowSeconds < todayTimes.fajrSec -> "العشاء"
            nowSeconds >= todayTimes.maghribSec -> "المغرب"
            nowSeconds >= todayTimes.asrSec -> "العصر"
            nowSeconds >= todayTimes.dhuhrSec -> "الظهر"
            nowSeconds >= todayTimes.sunriseSec -> "الضحى"
            else -> "الفجر"
        }

        // Duha begins ~15 minutes after sunrise
        val duhaSec = todayTimes.sunriseSec + 15 * 60
        // Zawal (exact solar noon before manual offset)
        val zawalSec = todayTimes.solarNoonRawSec
        // Legal night runs from Maghrib/Sunset to next Fajr
        val maghribToNextFajrDuration = ((86_400 + tomorrowTimes.fajrSec) - todayTimes.maghribSec).coerceAtLeast(1)
        val midnightSec = (todayTimes.maghribSec + maghribToNextFajrDuration / 2) % 86_400
        val lastThirdSec = (todayTimes.maghribSec + (maghribToNextFajrDuration * 2) / 3) % 86_400

        val lastThird12h = formatSeconds12h(lastThirdSec)
        val fajr12h = formatSeconds12h(tomorrowTimes.fajrSec)

        return PrayerTimesResult(
            cityName = city.nameArabic,
            countryName = city.countryArabic,
            hijriDate = formatHijriDate(calendar.timeInMillis),
            gregorianDateFormatted = formatGregorianArabicLong(calendar.timeInMillis),
            prayers = entries,
            nextPrayerName = nextPrayerEntry.nameArabic,
            nextPrayerTimeFormatted12h = nextPrayerEntry.timeFormatted12h,
            nextPrayerCountdown = countdownHm,
            nextPrayerCountdownHms = countdownHms,
            nextPrayerProgressFraction = elapsedFraction,
            currentActivePrayerName = currentActivePrayerName,
            qiblaBearingDegrees = calculateQiblaBearing(city.latitude, city.longitude),
            distanceToMeccaKm = calculateDistanceKm(city.latitude, city.longitude),
            sunriseTime = formatSeconds12h(todayTimes.sunriseSec),
            duhaTime = formatSeconds12h(duhaSec),
            zawalTime = formatSeconds12h(zawalSec),
            islamicMidnightTime = formatSeconds12h(midnightSec),
            lastThirdNightTime = lastThird12h,
            qiyamTimeWindow = "$lastThird12h - $fajr12h",
            latitude = city.latitude,
            longitude = city.longitude,
            calculationMethodLabel = method.arabicLabel
        )
    }

    fun calculate(city: CityLocation, settings: AppSettings, calendar: Calendar = Calendar.getInstance()): PrayerTimesResult =
        calculate(
            city = city,
            calendar = calendar,
            method = settings.prayerCalculationMethod,
            madhab = settings.asrMadhab,
            offsets = PrayerMinuteOffsets.fromSettings(settings)
        )

    fun resolveEffectiveTimeZoneOffsetHours(city: CityLocation, timeMillis: Long = System.currentTimeMillis()): Double {
        return if (city.timeZoneId.isNotBlank()) {
            runCatching {
                TimeZone.getTimeZone(city.timeZoneId).getOffset(timeMillis) / 3_600_000.0
            }.getOrDefault(city.timeZoneOffsetHours)
        } else {
            city.timeZoneOffsetHours
        }
    }

    fun calculateMagneticDeclination(
        lat: Double,
        lon: Double,
        altitudeMeters: Float = 0f,
        timeMillis: Long = System.currentTimeMillis()
    ): Float {
        return runCatching {
            val field = GeomagneticField(lat.toFloat(), lon.toFloat(), altitudeMeters, timeMillis)
            field.declination
        }.getOrDefault(0f)
    }

    fun calculateQiblaBearing(lat: Double, lon: Double): Double {
        val phiK = Math.toRadians(KAABA_LAT)
        val lambdaK = Math.toRadians(KAABA_LON)
        val phi = Math.toRadians(lat)
        val lambda = Math.toRadians(lon)
        val psi = atan2(
            sin(lambdaK - lambda),
            cos(phi) * tan(phiK) - sin(phi) * cos(lambdaK - lambda)
        )
        return (Math.toDegrees(psi) + 360.0) % 360.0
    }

    fun calculateDistanceKm(lat: Double, lon: Double): Int =
        haversineDistanceKm(lat, lon, KAABA_LAT, KAABA_LON).roundToInt()

    fun haversineDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }

    fun formatHijriDate(timeMillis: Long = System.currentTimeMillis()): String {
        return try {
            val cal = IslamicCalendar().apply { this.timeInMillis = timeMillis }
            val d = cal.get(IslamicCalendar.DAY_OF_MONTH)
            val m = cal.get(IslamicCalendar.MONTH).coerceIn(0, 11)
            val y = cal.get(IslamicCalendar.YEAR)
            "$d ${HIJRI_MONTHS[m]} $y هـ"
        } catch (_: Exception) {
            ""
        }
    }

    fun formatGregorianArabicLong(timeMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { this.timeInMillis = timeMillis }
        val dayIdx = (cal.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
        val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
        val monthIdx = cal.get(Calendar.MONTH).coerceIn(0, 11)
        return "${ARABIC_WEEKDAYS[dayIdx]} $dayOfMonth ${GREGORIAN_ARABIC_MONTHS[monthIdx]}"
    }

    fun formatHijriDateWithDay(timeMillis: Long): String {
        return try {
            val greg = Calendar.getInstance().apply { this.timeInMillis = timeMillis }
            val dayIdx = (greg.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY).coerceIn(0, 6)
            val hijri = IslamicCalendar().apply { this.timeInMillis = timeMillis }
            val d = hijri.get(IslamicCalendar.DAY_OF_MONTH)
            val m = hijri.get(IslamicCalendar.MONTH).coerceIn(0, 11)
            val y = hijri.get(IslamicCalendar.YEAR)
            "${ARABIC_WEEKDAYS[dayIdx]} $d ${HIJRI_MONTHS[m]} $y"
        } catch (_: Exception) {
            formatGregorianDate(timeMillis)
        }
    }

    fun formatGregorianDate(timeMillis: Long): String {
        val cal = Calendar.getInstance().apply { this.timeInMillis = timeMillis }
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d/%d/%d", y, m, d)
    }

    fun formatTimeArabic(timeMillis: Long): String {
        val cal = Calendar.getInstance().apply { this.timeInMillis = timeMillis }
        val hour24 = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        return formatHm12h(hour24, minute)
    }

    fun formatDurationHms(durationSeconds: Long): String {
        val safe = durationSeconds.coerceAtLeast(0L)
        val hours = safe / 3600L
        val minutes = (safe % 3600L) / 60L
        val seconds = safe % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }

    private data class DailySolarSeconds(
        val fajrSec: Int,
        val sunriseSec: Int,
        val solarNoonRawSec: Int,
        val dhuhrSec: Int,
        val asrSec: Int,
        val maghribSec: Int,
        val ishaSec: Int
    )

    private fun computeSolarTimesForDate(
        year: Int,
        month: Int,
        day: Int,
        lat: Double,
        lon: Double,
        tzOffsetHours: Double,
        method: PrayerCalculationMethod,
        madhab: AsrMadhabChoice,
        offsets: PrayerMinuteOffsets
    ): DailySolarSeconds {
        val jd = julianDate(year, month, day) - lon / (15.0 * 24.0)
        val (declination, equationOfTime) = sunPosition(jd)

        val dhuhrHours = fixHour(12.0 + tzOffsetHours - lon / 15.0 - equationOfTime)
        val sunriseHa = hourAngleSafe(lat, declination, -0.8333)
        val sunriseHours = dhuhrHours - sunriseHa / 15.0
        val sunsetHours = dhuhrHours + sunriseHa / 15.0

        val nightHours = fixHour(sunriseHours + 24.0 - sunsetHours)

        val fajrHa = hourAngleOrNull(lat, declination, -method.fajrAngle)
        val fajrHours = if (fajrHa != null) {
            dhuhrHours - fajrHa / 15.0
        } else {
            // High-latitude Angle-Based portioning fallback
            sunriseHours - (method.fajrAngle / 60.0) * nightHours
        }

        val ishaHours = if (method.ishaIntervalMinutes != null) {
            sunsetHours + (method.ishaIntervalMinutes / 60.0)
        } else {
            val angle = method.ishaAngle ?: 17.5
            val ishaHa = hourAngleOrNull(lat, declination, -angle)
            if (ishaHa != null) {
                dhuhrHours + ishaHa / 15.0
            } else {
                sunsetHours + (angle / 60.0) * nightHours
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
        return DailySolarSeconds(
            fajrSec = toAdjustedSeconds(fajrHours, offsets.fajr),
            sunriseSec = toAdjustedSeconds(sunriseHours, offsets.sunrise),
            solarNoonRawSec = solarNoonRawSec,
            dhuhrSec = toAdjustedSeconds(dhuhrHours, offsets.dhuhr),
            asrSec = toAdjustedSeconds(asrHours, offsets.asr),
            maghribSec = toAdjustedSeconds(maghribHours, offsets.maghrib),
            ishaSec = toAdjustedSeconds(ishaHours, offsets.isha)
        )
    }

    private fun buildEntry(
        id: String,
        name: String,
        totalSec: Int,
        offsetMinutes: Int,
        isMajorPrayer: Boolean
    ): PrayerTimeEntry {
        val totalMin = ((totalSec + 30) / 60).coerceIn(0, 1439)
        val h24 = totalMin / 60
        val m = totalMin % 60
        return PrayerTimeEntry(
            id = id,
            nameArabic = name,
            timeFormatted = String.format(Locale.US, "%02d:%02d", h24, m),
            totalMinutes = totalMin,
            timeFormatted12h = formatHm12h(h24, m),
            manualOffsetMinutes = offsetMinutes,
            isMajorPrayer = isMajorPrayer
        )
    }

    private fun formatSeconds12h(totalSec: Int): String {
        val normalized = ((totalSec % 86_400) + 86_400) % 86_400
        val totalMin = (normalized + 30) / 60 % 1440
        val h24 = totalMin / 60
        val m = totalMin % 60
        return formatHm12h(h24, m)
    }

    private fun formatHm12h(hour24: Int, minute: Int): String {
        val suffix = if (hour24 < 12) "ص" else "م"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.US, "%02d:%02d %s", hour12, minute, suffix)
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
