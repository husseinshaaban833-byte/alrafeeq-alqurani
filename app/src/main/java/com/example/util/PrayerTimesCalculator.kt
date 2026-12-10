package com.example.util

import android.icu.util.IslamicCalendar
import com.example.data.model.CityLocation
import com.example.data.model.PrayerTimeEntry
import com.example.data.model.PrayerTimesResult
import java.util.Calendar
import java.util.Locale
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object PrayerTimesCalculator {

    private const val KAABA_LAT = 21.4225
    private const val KAABA_LON = 39.8262

    private val HIJRI_MONTHS = arrayOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val ARABIC_WEEKDAYS = arrayOf(
        "الأحد", "الإثنين", "الثلاثاء", "الأربعاء",
        "الخميس", "الجمعة", "السبت"
    )

    fun calculate(city: CityLocation, calendar: Calendar = Calendar.getInstance()): PrayerTimesResult {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val jd = julianDate(year, month, day) - city.longitude / (15.0 * 24.0)
        val (declination, equationOfTime) = sunPosition(jd)

        val dhuhrHours = fixHour(12.0 + city.timeZoneOffsetHours - city.longitude / 15.0 - equationOfTime)
        val sunriseHours = dhuhrHours - hourAngle(city.latitude, declination, -0.833) / 15.0
        val sunsetHours = dhuhrHours + hourAngle(city.latitude, declination, -0.833) / 15.0
        val fajrHours = dhuhrHours - hourAngle(city.latitude, declination, -18.5) / 15.0
        val ishaHours = dhuhrHours + hourAngle(city.latitude, declination, -17.5) / 15.0

        val asrAlt = Math.toDegrees(
            kotlin.math.atan(1.0 / (1.0 + tan(Math.toRadians(kotlin.math.abs(city.latitude - declination)))))
        )
        val asrHours = dhuhrHours + hourAngle(city.latitude, declination, asrAlt) / 15.0

        val entries = listOf(
            toEntry("الفجر", fajrHours),
            toEntry("الشروق", sunriseHours),
            toEntry("الظهر", dhuhrHours),
            toEntry("العصر", asrHours),
            toEntry("المغرب", sunsetHours),
            toEntry("العشاء", ishaHours)
        )

        val nowMinutes = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
        val nextPrayer = entries.firstOrNull { it.totalMinutes > nowMinutes } ?: entries.first()
        val diffMinutes = if (nextPrayer.totalMinutes > nowMinutes) {
            nextPrayer.totalMinutes - nowMinutes
        } else {
            (24 * 60 - nowMinutes) + nextPrayer.totalMinutes
        }
        val diffH = diffMinutes / 60
        val diffM = diffMinutes % 60
        val countdown = String.format(Locale.US, "%02d:%02d", diffH, diffM)

        return PrayerTimesResult(
            cityName = city.nameArabic,
            hijriDate = formatHijriDate(),
            prayers = entries,
            nextPrayerName = nextPrayer.nameArabic,
            nextPrayerCountdown = countdown,
            qiblaBearingDegrees = calculateQiblaBearing(city.latitude, city.longitude),
            distanceToMeccaKm = calculateDistanceKm(city.latitude, city.longitude)
        )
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

    fun calculateDistanceKm(lat: Double, lon: Double): Int {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(KAABA_LAT - lat)
        val dLon = Math.toRadians(KAABA_LON - lon)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat)) * cos(Math.toRadians(KAABA_LAT)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (earthRadiusKm * c).roundToInt()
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
        val suffix = if (hour24 < 12) "ص" else "م"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.US, "%d:%02d %s", hour12, minute, suffix)
    }

    fun formatDurationHms(durationSeconds: Long): String {
        val safe = durationSeconds.coerceAtLeast(0L)
        val hours = safe / 3600L
        val minutes = (safe % 3600L) / 60L
        val seconds = safe % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }

    private fun toEntry(name: String, hoursDecimal: Double): PrayerTimeEntry {
        val fixed = fixHour(hoursDecimal + 0.5 / 60.0)
        val h = floor(fixed).toInt()
        val m = floor((fixed - h) * 60.0).toInt().coerceIn(0, 59)
        return PrayerTimeEntry(
            nameArabic = name,
            timeFormatted = String.format(Locale.US, "%02d:%02d", h, m),
            totalMinutes = h * 60 + m
        )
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

    private fun hourAngle(lat: Double, decl: Double, alt: Double): Double {
        val cosH = (sin(Math.toRadians(alt)) - sin(Math.toRadians(lat)) * sin(Math.toRadians(decl))) /
            (cos(Math.toRadians(lat)) * cos(Math.toRadians(decl)))
        val clamped = cosH.coerceIn(-1.0, 1.0)
        return Math.toDegrees(acos(clamped))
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
