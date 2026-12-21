package com.example

import android.app.Application
import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.LayoutDirection
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AsrMadhabChoice
import com.example.data.model.CityLocation
import com.example.data.model.PrayerCalculationMethod
import com.example.muezzin.AdhanPlaybackState
import com.example.muezzin.HighLatitudeRule
import com.example.muezzin.HijriCalendarEngine
import com.example.muezzin.HijriCalendarMode
import com.example.muezzin.MuezzinAdhanPlayer
import com.example.muezzin.MuezzinAudioCatalog
import com.example.muezzin.MuezzinCitiesCatalog
import com.example.muezzin.MuezzinPrayerEngine
import com.example.muezzin.MuezzinPreferencesRepository
import com.example.muezzin.PrayerAlertMode
import com.example.muezzin.PrayerId
import com.example.muezzin.TimeFormatMode
import com.example.muezzin.muezzinPrefsDataStore
import com.example.muezzin.ui.AdhanFullScreenOverlay
import com.example.ui.theme.QuranCompanionTheme
import com.example.util.PrayerMinuteOffsets
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MuezzinSystemRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext<Application>()
        MuezzinAdhanPlayer.clearInMemoryTriggersForTest()
        MuezzinAdhanPlayer.onPauseCompetingAudio = null
        MuezzinAdhanPlayer.onResumeCompetingAudio = null
    }

    private fun cityByArabicName(name: String): CityLocation {
        val entry = MuezzinCitiesCatalog.allCities.first { it.cityArabic == name }
        return entry.toCityLocation()
    }

    private fun utcMillis(year: Int, monthOneBased: Int, day: Int, hour: Int = 12, minute: Int = 0): Long {
        return Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(year, monthOneBased - 1, day, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun primaryCalculationMethods_containsTenCanonicalMethods() {
        assertEquals(10, MuezzinPrayerEngine.primaryCalculationMethods.size)
        assertEquals(
            10,
            MuezzinPrayerEngine.primaryCalculationMethods.distinct().size
        )
    }

    @Test
    fun daySchedule_producesSixOrderedSlotsForMajorWorldCities() {
        val dateMillis = utcMillis(2026, 3, 21, 9, 0)
        val cities = listOf("القاهرة", "مكة المكرمة", "لندن", "أوسلو", "نيويورك")

        cities.forEach { name ->
            val city = cityByArabicName(name)
            val schedule = MuezzinPrayerEngine.buildDaySchedule(
                city = city,
                targetDateMillis = dateMillis,
                nowMillis = dateMillis,
                method = PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE
            )
            assertEquals("Expected 6 slots for $name", 6, schedule.slots.size)
            val seconds = schedule.slots.map { it.totalSeconds }
            for (i in 0 until seconds.size - 1) {
                assertTrue(
                    "Slot order broken for $name: $seconds",
                    seconds[i] < seconds[i + 1]
                )
            }
            schedule.slots.forEach { slot ->
                assertTrue(slot.totalMinutes in 0..1439)
                assertTrue(slot.formatted12h.isNotBlank())
                assertTrue(slot.formatted24h.matches(Regex("\\d{2}:\\d{2}")))
            }
        }
    }

    @Test
    fun calculationMethods_produceMeasurableDifferencesAndCompareTable() {
        val makkah = cityByArabicName("مكة المكرمة")
        val dateMillis = utcMillis(2026, 6, 15, 10, 0)

        val rows = MuezzinPrayerEngine.compareMethods(
            city = makkah,
            dateMillis = dateMillis,
            selectedMethod = PrayerCalculationMethod.UMM_AL_QURA,
            madhab = AsrMadhabChoice.SHAFI_STANDARD,
            offsets = PrayerMinuteOffsets(),
            highLatRule = HighLatitudeRule.ANGLE_BASED,
            timeFormatMode = TimeFormatMode.HOUR_24
        )
        assertEquals(10, rows.size)
        assertEquals(1, rows.count { it.isSelected })

        val egypt = rows.first { it.method == PrayerCalculationMethod.EGYPTIAN }
        val ummAlQura = rows.first { it.method == PrayerCalculationMethod.UMM_AL_QURA }
        val isna = rows.first { it.method == PrayerCalculationMethod.ISNA }
        val karachi = rows.first { it.method == PrayerCalculationMethod.KARACHI }
        val mwl = rows.first { it.method == PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE }

        assertEquals(0, ummAlQura.fajrDiffMinutes)
        assertEquals(0, ummAlQura.ishaDiffMinutes)
        assertNotEquals(egypt.fajrFormatted, isna.fajrFormatted)
        assertNotEquals(karachi.ishaFormatted, ummAlQura.ishaFormatted)
        assertTrue(mwl.fajrFormatted.isNotBlank())
    }

    @Test
    fun asrMadhabAndManualOffsets_affectExpectedSlots() {
        val cairo = cityByArabicName("القاهرة")
        val dateMillis = utcMillis(2026, 5, 1, 10, 0)

        val shafi = MuezzinPrayerEngine.buildDaySchedule(
            city = cairo,
            targetDateMillis = dateMillis,
            nowMillis = dateMillis,
            method = PrayerCalculationMethod.EGYPTIAN,
            madhab = AsrMadhabChoice.SHAFI_STANDARD
        )
        val hanafi = MuezzinPrayerEngine.buildDaySchedule(
            city = cairo,
            targetDateMillis = dateMillis,
            nowMillis = dateMillis,
            method = PrayerCalculationMethod.EGYPTIAN,
            madhab = AsrMadhabChoice.HANAFI
        )
        assertTrue(
            "Hanafi Asr should be later than Shafi Asr",
            hanafi.slot(PrayerId.ASR).totalSeconds > shafi.slot(PrayerId.ASR).totalSeconds
        )

        val shifted = MuezzinPrayerEngine.buildDaySchedule(
            city = cairo,
            targetDateMillis = dateMillis,
            nowMillis = dateMillis,
            method = PrayerCalculationMethod.EGYPTIAN,
            madhab = AsrMadhabChoice.SHAFI_STANDARD,
            offsets = PrayerMinuteOffsets(fajr = 5, dhuhr = -3, maghrib = 4)
        )
        assertEquals(300, shifted.slot(PrayerId.FAJR).totalSeconds - shafi.slot(PrayerId.FAJR).totalSeconds)
        assertEquals(-180, shifted.slot(PrayerId.DHUHR).totalSeconds - shafi.slot(PrayerId.DHUHR).totalSeconds)
        assertEquals(240, shifted.slot(PrayerId.MAGHRIB).totalSeconds - shafi.slot(PrayerId.MAGHRIB).totalSeconds)
    }

    @Test
    fun timeZoneDstInspection_handlesLondonWinterAndSummer() {
        val london = cityByArabicName("لندن")
        val winterInfo = MuezzinPrayerEngine.inspectTimeZoneDst(london, utcMillis(2026, 1, 15, 12, 0))
        val summerInfo = MuezzinPrayerEngine.inspectTimeZoneDst(london, utcMillis(2026, 7, 15, 12, 0))

        assertEquals("Europe/London", winterInfo.timeZoneId)
        assertFalse(winterInfo.isDstActive)
        assertEquals("UTC+0", winterInfo.offsetLabel)

        assertTrue(summerInfo.isDstActive)
        assertEquals("UTC+1", summerInfo.offsetLabel)

        val ny = cityByArabicName("نيويورك")
        val nyWinter = MuezzinPrayerEngine.inspectTimeZoneDst(ny, utcMillis(2026, 1, 15, 12, 0))
        val nySummer = MuezzinPrayerEngine.inspectTimeZoneDst(ny, utcMillis(2026, 7, 15, 12, 0))
        assertEquals("UTC-5", nyWinter.offsetLabel)
        assertEquals("UTC-4", nySummer.offsetLabel)
    }

    @Test
    fun postIshaNextPrayer_wrapsToTomorrowFajrWithValidHmsCountdown() {
        val cairo = cityByArabicName("القاهرة")
        val tz = TimeZone.getTimeZone("Africa/Cairo")
        val lateNightMillis = Calendar.getInstance(tz).apply {
            set(2026, Calendar.APRIL, 10, 23, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val schedule = MuezzinPrayerEngine.buildDaySchedule(
            city = cairo,
            targetDateMillis = lateNightMillis,
            nowMillis = lateNightMillis,
            method = PrayerCalculationMethod.EGYPTIAN
        )
        assertEquals(PrayerId.FAJR, schedule.nextPrayerId)
        assertEquals(PrayerId.ISHA, schedule.currentPrayerId)
        assertTrue(schedule.nextCountdownHms.matches(Regex("\\d{2}:\\d{2}:\\d{2}")))
        assertTrue(schedule.slot(PrayerId.FAJR).isNext)
        assertTrue(schedule.slot(PrayerId.ISHA).isCurrent)
    }

    @Test
    fun highLatitudeRules_allFourProduceValidOrderedTimesAtOsloSolstice() {
        val oslo = cityByArabicName("أوسلو")
        val solsticeMillis = utcMillis(2026, 6, 21, 10, 0)

        HighLatitudeRule.entries.forEach { rule ->
            val schedule = MuezzinPrayerEngine.buildDaySchedule(
                city = oslo,
                targetDateMillis = solsticeMillis,
                nowMillis = solsticeMillis,
                method = PrayerCalculationMethod.MUSLIM_WORLD_LEAGUE,
                highLatRule = rule
            )
            assertEquals("Rule $rule slots", 6, schedule.slots.size)
            val fajr = schedule.slot(PrayerId.FAJR)
            val sunrise = schedule.slot(PrayerId.SUNRISE)
            val dhuhr = schedule.slot(PrayerId.DHUHR)
            val asr = schedule.slot(PrayerId.ASR)
            val maghrib = schedule.slot(PrayerId.MAGHRIB)
            val isha = schedule.slot(PrayerId.ISHA)

            assertTrue("Rule $rule fallback applied", schedule.highLatitudeFallbackApplied)
            assertTrue("Rule $rule fajr < sunrise", fajr.totalSeconds < sunrise.totalSeconds)
            assertTrue("Rule $rule sunrise < dhuhr < asr < maghrib",
                sunrise.totalSeconds < dhuhr.totalSeconds &&
                    dhuhr.totalSeconds < asr.totalSeconds &&
                    asr.totalSeconds < maghrib.totalSeconds
            )
            // At ~59.9°N on June 21, sunset is ~22:43 local so Isha may cross midnight (00:xx–01:xx)
            val maghribToIshaSec = ((isha.totalSeconds - maghrib.totalSeconds) % 86_400 + 86_400) % 86_400
            assertTrue("Rule $rule maghrib->isha positive & < 6h (got ${maghribToIshaSec}s)",
                maghribToIshaSec in 1..(6 * 3600)
            )
            assertTrue("Rule $rule fajr valid", fajr.totalMinutes in 0..720)
            assertTrue("Rule $rule isha valid", isha.totalMinutes in 0..1439)
        }
    }

    @Test
    fun adhanTextLines_includeFajrPhraseOnlyForFajr() {
        val fajrLines = MuezzinPrayerEngine.adhanTextLines(PrayerId.FAJR)
        val dhuhrLines = MuezzinPrayerEngine.adhanTextLines(PrayerId.DHUHR)

        assertTrue(fajrLines.any { it.isFajrOnly && it.arabicText.contains("الصَّلَاةُ خَيْرٌ مِنَ النَّوْمِ") })
        assertFalse(dhuhrLines.any { it.isFajrOnly || it.arabicText.contains("النَّوْمِ") })
    }

    @Test
    fun adhanTriggerDeduplication_preventsDuplicateTriggersInMemoryAndDataStore() = runTest {
        val repo = MuezzinPreferencesRepository(context)
        repo.resetAllToDefaults()

        val key = "2026-04-10_fajr"
        assertTrue(MuezzinAdhanPlayer.claimInMemoryTrigger(key))
        assertFalse(MuezzinAdhanPlayer.claimInMemoryTrigger(key))
        assertTrue(MuezzinAdhanPlayer.claimInMemoryTrigger("2026-04-10_dhuhr"))

        assertTrue(repo.markAdhanTriggeredIfNew(key))
        assertFalse(repo.markAdhanTriggeredIfNew(key))
        repo.clearTriggeredKeys()
        assertTrue(repo.markAdhanTriggeredIfNew(key))
    }

    @Test
    fun preferencesRepository_clampsBoundsRecoversFromCorruptJsonAndResets() = runTest {
        val repo = MuezzinPreferencesRepository(context)
        repo.resetAllToDefaults()

        repo.setAdhanVolume(1.8f)
        repo.updateHijriSettings { it.copy(mode = HijriCalendarMode.TABULAR_CIVIL, dayOffset = 5) }
        repo.updateRamadanSettings { it.copy(imsakOffsetMinutes = 95, suhoorMinutesBeforeFajr = 5, forceRamadanMode = true) }
        repo.updatePrayerConfig(PrayerId.ASR) { it.copy(iqamahMinutesAfterAdhan = 120, preIqamahAlertMinutes = -4) }
        repo.setAlertMode(PrayerId.ISHA, PrayerAlertMode.SHORT_CHIME)

        val snap = repo.getSnapshot()
        assertEquals(1.0f, snap.preferences.adhanVolumeFraction, 0.001f)
        assertEquals(HijriCalendarMode.TABULAR_CIVIL, snap.extra.hijri.mode)
        assertEquals(2, snap.extra.hijri.dayOffset)
        assertEquals(60, snap.extra.ramadan.imsakOffsetMinutes)
        assertEquals(10, snap.extra.ramadan.suhoorMinutesBeforeFajr)
        assertTrue(snap.extra.ramadan.forceRamadanMode)
        assertEquals(60, snap.preferences.configFor(PrayerId.ASR).iqamahMinutesAfterAdhan)
        assertEquals(0, snap.preferences.configFor(PrayerId.ASR).preIqamahAlertMinutes)
        assertEquals(PrayerAlertMode.SHORT_CHIME, snap.extra.alertModeFor(PrayerId.ISHA))

        // Inject corrupt JSON to verify safe recovery
        context.muezzinPrefsDataStore.edit { prefs ->
            prefs[stringPreferencesKey("prayer_configs_json")] = "{not valid json"
            prefs[stringPreferencesKey("smart_reminders_json")] = "[broken"
            prefs[stringPreferencesKey("alert_modes_json")] = "corrupt"
            prefs[stringPreferencesKey("triggered_adhan_keys_json")] = "corrupt"
        }
        val recovered = repo.getSnapshot()
        assertEquals(PrayerId.obligatoryPrayers.size, recovered.preferences.prayerConfigs.size)
        assertTrue(recovered.preferences.lastTriggeredAdhanKeys.isEmpty())

        // Reset restores defaults
        repo.resetAllToDefaults()
        val defaults = repo.getSnapshot()
        assertEquals(HijriCalendarMode.UMM_AL_QURA, defaults.extra.hijri.mode)
        assertEquals(0, defaults.extra.hijri.dayOffset)
        assertFalse(defaults.extra.ramadan.forceRamadanMode)
        assertEquals(0.85f, defaults.preferences.adhanVolumeFraction, 0.001f)
    }

    @Test
    fun hijriCalendarEngine_supportsModesOffsetsGridAndOccasions() {
        val sampleMillis = utcMillis(2026, 3, 10, 12, 0)
        val umm = HijriCalendarEngine.toHijriParts(sampleMillis, dayOffset = 0, mode = HijriCalendarMode.UMM_AL_QURA, timeZoneId = "Asia/Riyadh")
        val shifted = HijriCalendarEngine.toHijriParts(sampleMillis, dayOffset = 2, mode = HijriCalendarMode.UMM_AL_QURA, timeZoneId = "Asia/Riyadh")
        val civil = HijriCalendarEngine.toHijriParts(sampleMillis, dayOffset = 0, mode = HijriCalendarMode.TABULAR_CIVIL, timeZoneId = "Asia/Riyadh")

        assertTrue(umm.day in 1..30)
        assertTrue(umm.monthOneBased in 1..12)
        assertTrue(civil.day in 1..30)
        assertNotEquals(umm.day, shifted.day)

        val grid = HijriCalendarEngine.buildMonthGrid(
            referenceMillis = sampleMillis,
            monthShift = 0,
            dayOffset = 0,
            mode = HijriCalendarMode.UMM_AL_QURA,
            timeZoneId = "Asia/Riyadh"
        )
        assertEquals(0, grid.days.size % 7)
        assertTrue(grid.days.count { it.isCurrentMonth } in 29..30)
        assertEquals(HijriCalendarEngine.OFFICIAL_DISCLAIMER_ARABIC, grid.disclaimer)

        val whiteDays = grid.days.filter { it.isCurrentMonth && it.date.isWhiteDay }
        assertEquals(3, whiteDays.size)
        assertEquals(12, HijriCalendarEngine.ISLAMIC_OCCASIONS.size)

        val ramadanStart = HijriCalendarEngine.findNextRamadanStartMillis(
            referenceMillis = sampleMillis,
            dayOffset = 0,
            mode = HijriCalendarMode.UMM_AL_QURA,
            timeZoneId = "Asia/Riyadh"
        )
        val ramadanParts = HijriCalendarEngine.toHijriParts(ramadanStart, 0, HijriCalendarMode.UMM_AL_QURA, "Asia/Riyadh")
        assertEquals(9, ramadanParts.monthOneBased)
        assertEquals(1, ramadanParts.day)
    }

    @Test
    fun ramadanScheduleAndCountdown_separateImsakFromFajr() {
        val cairo = cityByArabicName("القاهرة")
        val ramadanStart = HijriCalendarEngine.findNextRamadanStartMillis(
            referenceMillis = utcMillis(2026, 2, 1, 12, 0),
            timeZoneId = "Africa/Cairo"
        )
        val days = MuezzinPrayerEngine.buildRamadanSchedule(
            city = cairo,
            ramadanStartMillis = ramadanStart,
            nowMillis = ramadanStart,
            imsakOffsetMinutes = 15,
            method = PrayerCalculationMethod.EGYPTIAN,
            madhab = AsrMadhabChoice.SHAFI_STANDARD,
            offsets = PrayerMinuteOffsets(),
            highLatRule = HighLatitudeRule.ANGLE_BASED,
            timeFormatMode = TimeFormatMode.HOUR_24
        )
        assertEquals(30, days.size)
        assertEquals(1, days.first().ramadanDayNumber)
        assertEquals(30, days.last().ramadanDayNumber)
        assertNotEquals(days.first().imsakFormatted, days.first().fajrFormatted)
        assertTrue(MuezzinPrayerEngine.IMSAK_EXPLANATION_ARABIC.contains("طلوع الفجر"))

        val todaySchedule = MuezzinPrayerEngine.buildDaySchedule(
            city = cairo,
            targetDateMillis = ramadanStart,
            nowMillis = ramadanStart,
            method = PrayerCalculationMethod.EGYPTIAN
        )
        val (middayLabel, middayHms) = MuezzinPrayerEngine.computeIftarOrFajrCountdown(
            todaySchedule = todaySchedule,
            tomorrowFajrSeconds = todaySchedule.slot(PrayerId.FAJR).totalSeconds,
            nowSecondsOfDay = 12 * 3600
        )
        assertTrue(middayLabel.contains("الإفطار"))
        assertTrue(middayHms.matches(Regex("\\d{2}:\\d{2}:\\d{2}")))

        val (preFajrLabel, _) = MuezzinPrayerEngine.computeIftarOrFajrCountdown(
            todaySchedule = todaySchedule,
            tomorrowFajrSeconds = todaySchedule.slot(PrayerId.FAJR).totalSeconds,
            nowSecondsOfDay = 2 * 3600
        )
        assertTrue(preFajrLabel.contains("الفجر"))
    }

    @Test
    fun audioCatalog_generatesValidRiffWavAndSafeStorageCleanup() {
        val wavFile = MuezzinAudioCatalog.ensureBuiltInToneFile(context, MuezzinAudioCatalog.DEFAULT_BUILT_IN_ID)
        assertTrue(wavFile.exists())
        assertTrue(wavFile.length() > 44L)
        val header = wavFile.readBytes().copyOfRange(0, 4).toString(Charsets.US_ASCII)
        assertEquals("RIFF", header)

        val fajrFile = MuezzinAudioCatalog.ensureBuiltInToneFile(context, MuezzinAudioCatalog.BUILT_IN_FAJR_ID)
        assertTrue(fajrFile.exists() && fajrFile.length() > 44L)

        // Ensure downloaded bytes counts only external mp3 files
        val fakeMp3 = File(MuezzinAudioCatalog.audioDirectory(context), "haram_makki.mp3")
        fakeMp3.writeBytes(ByteArray(2048) { 1 })
        assertTrue(MuezzinAudioCatalog.totalDownloadedBytes(context) >= 2048L)

        // Clean up external mp3 without deleting built-in WAV tone
        fakeMp3.delete()
        assertEquals(0L, MuezzinAudioCatalog.totalDownloadedBytes(context))
        assertTrue(wavFile.exists())
    }

    @Test
    fun cityCatalog_supportsArabicAndEnglishSearch() {
        assertTrue(MuezzinCitiesCatalog.filterCities("القاهره").any { it.cityArabic == "القاهرة" })
        assertTrue(MuezzinCitiesCatalog.filterCities("London").any { it.cityArabic == "لندن" })
        assertTrue(MuezzinCitiesCatalog.filterCities("makkah").any { it.cityArabic == "مكة المكرمة" })
        assertTrue(MuezzinCitiesCatalog.countries.size >= 10)
    }

    @Test
    fun adhanFullScreenOverlay_displaysFajrPhraseDuaAndStopActionInRtl() {
        var stopClicked = false
        val state = AdhanPlaybackState(
            isPlaying = true,
            isPreview = true,
            prayerId = PrayerId.FAJR,
            prayerNameArabic = PrayerId.FAJR.arabicName,
            cityDisplayName = "القاهرة، مصر",
            muezzinId = MuezzinAudioCatalog.BUILT_IN_FAJR_ID,
            muezzinNameArabic = "نغمة الفجر الهادئة (مدمجة)",
            currentTimeFormatted = "04:45 ص",
            volumeFraction = 0.8f,
            startedAtMillis = 123456L
        )

        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                QuranCompanionTheme {
                    AdhanFullScreenOverlay(
                        playbackState = state,
                        onVolumeChange = {},
                        onStop = { stopClicked = true },
                        onDismiss = {},
                        onOpenAdhkar = {},
                        onOpenDuas = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("adhan_full_screen_overlay").assertIsDisplayed()
        composeTestRule.onNodeWithText("الصَّلَاةُ خَيْرٌ مِنَ النَّوْمِ").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("دعاء ما بعد الأذان").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("adhan_overlay_stop_btn").performScrollTo().performClick()
        assertTrue(stopClicked)
    }
}
