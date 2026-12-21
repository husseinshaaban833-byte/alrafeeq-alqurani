package com.example.muezzin

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SettingsRepository
import com.example.data.model.AppSettings
import com.example.data.model.CityLocation
import com.example.util.PrayerMinuteOffsets
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

class MuezzinViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val prefsRepo = MuezzinPreferencesRepository(appContext)
    private val settingsRepo = SettingsRepository(appContext)
    val downloadManager = MuezzinDownloadManager(appContext)

    private val _uiState = MutableStateFlow(MuezzinUiState())
    val uiState: StateFlow<MuezzinUiState> = _uiState.asStateFlow()

    private val _extraState = MutableStateFlow(MuezzinExtraState())
    val extraState: StateFlow<MuezzinExtraState> = _extraState.asStateFlow()

    private val _currentClockText = MutableStateFlow("")
    val currentClockText: StateFlow<String> = _currentClockText.asStateFlow()

    private val _hijriMonthShift = MutableStateFlow(0)
    val hijriMonthShift: StateFlow<Int> = _hijriMonthShift.asStateFlow()

    private val _hijriGrid = MutableStateFlow<HijriMonthGrid?>(null)
    val hijriGrid: StateFlow<HijriMonthGrid?> = _hijriGrid.asStateFlow()

    private val _ramadanDays = MutableStateFlow<List<RamadanDayEntry>>(emptyList())
    val ramadanDays: StateFlow<List<RamadanDayEntry>> = _ramadanDays.asStateFlow()

    private val _ramadanCountdownLabel = MutableStateFlow("")
    val ramadanCountdownLabel: StateFlow<String> = _ramadanCountdownLabel.asStateFlow()

    private val _ramadanCountdownHms = MutableStateFlow("00:00:00")
    val ramadanCountdownHms: StateFlow<String> = _ramadanCountdownHms.asStateFlow()

    private var latestAppSettings: AppSettings = AppSettings()
    private var latestBundle: FullMuezzinSettingsBundle = FullMuezzinSettingsBundle()
    private var lastScheduleDayKey: String = ""
    private var lastRescheduleSignature: String = ""

    init {
        viewModelScope.launch {
            downloadManager.downloads.collect { map ->
                _uiState.update { it.copy(downloadMap = map) }
            }
        }

        viewModelScope.launch {
            combine(
                settingsRepo.settingsFlow,
                prefsRepo.bundleFlow,
                _hijriMonthShift
            ) { appSettings, bundle, monthShift ->
                Triple(appSettings, bundle, monthShift)
            }.collect { (appSettings, bundle, monthShift) ->
                latestAppSettings = appSettings
                latestBundle = bundle
                _extraState.value = bundle.extra
                val city = cityFromSettings(appSettings)
                rebuildAllDerivedState(city, appSettings, bundle, monthShift, forceScheduleRefresh = true)
                restorePersistedIqamahIfNeeded(bundle.extra, bundle.preferences.timeFormatMode)

                val sig = "${city.nameArabic}|${city.latitude}|${city.longitude}|${appSettings.prayerCalculationMethod.name}|" +
                    "${appSettings.asrMadhab.name}|${appSettings.prayerNotificationsEnabled}|${appSettings.athanEnabled}|" +
                    "${bundle.preferences.highLatitudeRule.name}|${bundle.preferences.prayerConfigs.hashCode()}|" +
                    "${bundle.preferences.reminders.hashCode()}|${bundle.extra.hijri.dayOffset}|${bundle.extra.ramadan.hashCode()}"
                if (sig != lastRescheduleSignature) {
                    lastRescheduleSignature = sig
                    MuezzinSmartScheduler.rescheduleAll(appContext, city, appSettings, bundle)
                }
            }
        }

        // Live 1-second ticker for clock, prayer countdown, and active Iqamah countdown
        viewModelScope.launch {
            while (isActive) {
                val nowMillis = System.currentTimeMillis()
                val city = _uiState.value.currentCity
                val tz = MuezzinPrayerEngine.resolveTimeZone(city)
                val nowCal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
                val mode = latestBundle.preferences.timeFormatMode
                _currentClockText.value = if (mode == TimeFormatMode.HOUR_24) {
                    String.format(
                        Locale.US,
                        "%02d:%02d:%02d",
                        nowCal.get(Calendar.HOUR_OF_DAY),
                        nowCal.get(Calendar.MINUTE),
                        nowCal.get(Calendar.SECOND)
                    )
                } else {
                    val h24 = nowCal.get(Calendar.HOUR_OF_DAY)
                    val suffix = if (h24 < 12) "ص" else "م"
                    val h12 = when {
                        h24 == 0 -> 12
                        h24 > 12 -> h24 - 12
                        else -> h24
                    }
                    String.format(Locale.US, "%02d:%02d:%02d %s", h12, nowCal.get(Calendar.MINUTE), nowCal.get(Calendar.SECOND), suffix)
                }

                val dayKey = "${nowCal.get(Calendar.YEAR)}-${nowCal.get(Calendar.DAY_OF_YEAR)}-${tz.id}"
                val needFullRollover = dayKey != lastScheduleDayKey
                if (needFullRollover) {
                    rebuildAllDerivedState(city, latestAppSettings, latestBundle, _hijriMonthShift.value, forceScheduleRefresh = true)
                } else {
                    val today = MuezzinPrayerEngine.buildDaySchedule(
                        city = city,
                        targetDateMillis = nowMillis,
                        nowMillis = nowMillis,
                        method = latestAppSettings.prayerCalculationMethod,
                        madhab = latestAppSettings.asrMadhab,
                        offsets = PrayerMinuteOffsets.fromSettings(latestAppSettings),
                        highLatRule = latestBundle.preferences.highLatitudeRule,
                        hijriDayOffset = latestBundle.extra.hijri.dayOffset,
                        hijriMode = latestBundle.extra.hijri.mode
                    )
                    _uiState.update { it.copy(todaySchedule = today) }

                    // Update Ramadan live countdown
                    val nowSec = nowCal.get(Calendar.HOUR_OF_DAY) * 3600 +
                        nowCal.get(Calendar.MINUTE) * 60 +
                        nowCal.get(Calendar.SECOND)
                    val tomorrowFajrSec = _uiState.value.weeklySchedule.getOrNull(1)
                        ?.slot(PrayerId.FAJR)?.totalSeconds ?: today.slot(PrayerId.FAJR).totalSeconds
                    val (rLabel, rHms) = MuezzinPrayerEngine.computeIftarOrFajrCountdown(today, tomorrowFajrSec, nowSec)
                    _ramadanCountdownLabel.value = rLabel
                    _ramadanCountdownHms.value = rHms
                }

                tickActiveIqamah(nowMillis)
                delay(1_000L)
            }
        }
    }

    private fun cityFromSettings(s: AppSettings): CityLocation = CityLocation(
        nameArabic = s.savedLocationName.ifBlank { "القاهرة" },
        countryArabic = s.savedCountryName.ifBlank { "مصر" },
        latitude = s.savedLatitude,
        longitude = s.savedLongitude,
        timeZoneOffsetHours = MuezzinPrayerEngine.resolveOffsetHours(
            CityLocation(
                s.savedLocationName, s.savedCountryName,
                s.savedLatitude, s.savedLongitude, 2.0, s.savedTimeZoneId
            ),
            System.currentTimeMillis()
        ),
        timeZoneId = s.savedTimeZoneId.ifBlank { "Africa/Cairo" }
    )

    private fun rebuildAllDerivedState(
        city: CityLocation,
        appSettings: AppSettings,
        bundle: FullMuezzinSettingsBundle,
        monthShift: Int,
        forceScheduleRefresh: Boolean
    ) {
        val nowMillis = System.currentTimeMillis()
        val tz = MuezzinPrayerEngine.resolveTimeZone(city)
        val nowCal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
        lastScheduleDayKey = "${nowCal.get(Calendar.YEAR)}-${nowCal.get(Calendar.DAY_OF_YEAR)}-${tz.id}"

        val offsets = PrayerMinuteOffsets.fromSettings(appSettings)
        val today = MuezzinPrayerEngine.buildDaySchedule(
            city = city,
            targetDateMillis = nowMillis,
            nowMillis = nowMillis,
            method = appSettings.prayerCalculationMethod,
            madhab = appSettings.asrMadhab,
            offsets = offsets,
            highLatRule = bundle.preferences.highLatitudeRule,
            hijriDayOffset = bundle.extra.hijri.dayOffset,
            hijriMode = bundle.extra.hijri.mode
        )
        val weekly = if (forceScheduleRefresh) {
            MuezzinPrayerEngine.buildScheduleRange(
                city = city,
                startMillis = nowMillis,
                daysCount = 7,
                method = appSettings.prayerCalculationMethod,
                madhab = appSettings.asrMadhab,
                offsets = offsets,
                highLatRule = bundle.preferences.highLatitudeRule,
                hijriDayOffset = bundle.extra.hijri.dayOffset,
                hijriMode = bundle.extra.hijri.mode
            )
        } else _uiState.value.weeklySchedule

        val monthly = if (forceScheduleRefresh) {
            MuezzinPrayerEngine.buildScheduleRange(
                city = city,
                startMillis = nowMillis,
                daysCount = 30,
                method = appSettings.prayerCalculationMethod,
                madhab = appSettings.asrMadhab,
                offsets = offsets,
                highLatRule = bundle.preferences.highLatitudeRule,
                hijriDayOffset = bundle.extra.hijri.dayOffset,
                hijriMode = bundle.extra.hijri.mode
            )
        } else _uiState.value.monthlySchedule

        val comparisons = MuezzinPrayerEngine.compareMethods(
            city = city,
            dateMillis = nowMillis,
            selectedMethod = appSettings.prayerCalculationMethod,
            madhab = appSettings.asrMadhab,
            offsets = offsets,
            highLatRule = bundle.preferences.highLatitudeRule,
            timeFormatMode = bundle.preferences.timeFormatMode
        )

        val tzInfo = MuezzinPrayerEngine.inspectTimeZoneDst(city, nowMillis)

        _uiState.update {
            it.copy(
                currentCity = city,
                preferences = bundle.preferences,
                todaySchedule = today,
                weeklySchedule = weekly,
                monthlySchedule = monthly,
                methodComparisons = comparisons,
                tzInfo = tzInfo
            )
        }

        _hijriGrid.value = HijriCalendarEngine.buildMonthGrid(
            referenceMillis = nowMillis,
            monthShift = monthShift,
            dayOffset = bundle.extra.hijri.dayOffset,
            mode = bundle.extra.hijri.mode,
            timeZoneId = tz.id
        )

        val ramadanStart = HijriCalendarEngine.findNextRamadanStartMillis(
            referenceMillis = nowMillis,
            dayOffset = bundle.extra.hijri.dayOffset,
            mode = bundle.extra.hijri.mode,
            timeZoneId = tz.id
        )
        _ramadanDays.value = MuezzinPrayerEngine.buildRamadanSchedule(
            city = city,
            ramadanStartMillis = ramadanStart,
            nowMillis = nowMillis,
            imsakOffsetMinutes = bundle.extra.ramadan.imsakOffsetMinutes,
            method = appSettings.prayerCalculationMethod,
            madhab = appSettings.asrMadhab,
            offsets = offsets,
            highLatRule = bundle.preferences.highLatitudeRule,
            timeFormatMode = bundle.preferences.timeFormatMode,
            hijriDayOffset = bundle.extra.hijri.dayOffset,
            hijriMode = bundle.extra.hijri.mode
        )
    }

    private fun restorePersistedIqamahIfNeeded(extra: MuezzinExtraState, mode: TimeFormatMode) {
        if (_uiState.value.activeIqamah != null) return
        val key = extra.savedIqamahPrayerKey ?: return
        val target = extra.savedIqamahTargetMillis
        val now = System.currentTimeMillis()
        if (target <= now) return
        val prayerId = PrayerId.fromKey(key) ?: return
        val start = extra.savedIqamahStartMillis.takeIf { it > 0L } ?: now
        val totalSec = ((target - start) / 1000L).coerceAtLeast(1L)
        val remainSec = ((target - now) / 1000L).coerceAtLeast(0L)
        val cal = Calendar.getInstance().apply { timeInMillis = target }
        val expected = if (mode == TimeFormatMode.HOUR_24) {
            MuezzinPrayerEngine.formatHm24h(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
        } else {
            MuezzinPrayerEngine.formatHm12h(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
        }
        _uiState.update {
            it.copy(
                activeIqamah = ActiveIqamahState(
                    prayerId = prayerId,
                    prayerNameArabic = prayerId.arabicName,
                    startTimeMillis = start,
                    targetTimeMillis = target,
                    expectedTimeFormatted = expected,
                    totalDurationSeconds = totalSec,
                    remainingSeconds = remainSec,
                    isManual = extra.savedIqamahManual
                )
            )
        }
    }

    private fun tickActiveIqamah(nowMillis: Long) {
        val current = _uiState.value.activeIqamah ?: return
        val remain = ((current.targetTimeMillis - nowMillis) / 1000L).coerceAtLeast(0L)
        if (remain != current.remainingSeconds) {
            _uiState.update { it.copy(activeIqamah = current.copy(remainingSeconds = remain)) }
            if (remain == 0L) {
                viewModelScope.launch { prefsRepo.saveActiveIqamah(null) }
            }
        }
    }

    // --- UI Actions ---
    fun selectTab(tab: MuezzinHubTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun setScheduleRangeMode(mode: ScheduleRangeMode) {
        _uiState.update { it.copy(scheduleMode = mode) }
    }

    fun updateCitySearch(query: String) {
        _uiState.update { it.copy(citySearchQuery = query) }
    }

    fun selectCountryFilter(country: String?) {
        _uiState.update { it.copy(selectedCountryFilter = country, selectedGovernorateFilter = null) }
    }

    fun selectGovernorateFilter(gov: String?) {
        _uiState.update { it.copy(selectedGovernorateFilter = gov) }
    }

    fun shiftHijriMonth(delta: Int) {
        _hijriMonthShift.update { (it + delta).coerceIn(-24, 24) }
    }

    fun resetHijriMonthToCurrent() {
        _hijriMonthShift.value = 0
    }

    fun clearBannerMessage() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(statusBannerMessage = msg) }
    }

    // --- Preferences Mutations ---
    fun setDefaultMuezzin(id: String) {
        viewModelScope.launch {
            prefsRepo.setDefaultMuezzinId(id)
            val item = MuezzinAudioCatalog.findById(id)
            showMessage("تم اعتماد «${item.nameArabic}» كمؤذن افتراضي")
        }
    }

    fun setPrayerMuezzinOverride(prayerId: PrayerId, muezzinId: String?) {
        viewModelScope.launch {
            prefsRepo.updatePrayerConfig(prayerId) { it.copy(muezzinId = muezzinId) }
        }
    }

    fun setPrayerAdhanEnabled(prayerId: PrayerId, enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.updatePrayerConfig(prayerId) { it.copy(adhanEnabled = enabled) }
        }
    }

    fun setPrayerIqamahMinutes(prayerId: PrayerId, minutes: Int) {
        viewModelScope.launch {
            prefsRepo.updatePrayerConfig(prayerId) { it.copy(iqamahMinutesAfterAdhan = minutes.coerceIn(1, 60)) }
        }
    }

    fun setPrayerIqamahAlertEnabled(prayerId: PrayerId, enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.updatePrayerConfig(prayerId) { it.copy(iqamahAlertEnabled = enabled) }
        }
    }

    fun setPrayerPreIqamahMinutes(prayerId: PrayerId, minutes: Int) {
        viewModelScope.launch {
            prefsRepo.updatePrayerConfig(prayerId) { it.copy(preIqamahAlertMinutes = minutes.coerceIn(0, 15)) }
        }
    }

    fun setPrayerAlertMode(prayerId: PrayerId, mode: PrayerAlertMode) {
        viewModelScope.launch { prefsRepo.setAlertMode(prayerId, mode) }
    }

    fun setHighLatitudeRule(rule: HighLatitudeRule) {
        viewModelScope.launch { prefsRepo.setHighLatitudeRule(rule) }
    }

    fun setTimeFormatMode(mode: TimeFormatMode) {
        viewModelScope.launch { prefsRepo.setTimeFormatMode(mode) }
    }

    fun setAdhanVolume(volume: Float) {
        MuezzinAdhanPlayer.setVolume(volume)
        viewModelScope.launch { prefsRepo.setAdhanVolume(volume) }
    }

    fun setRespectSilentAndDnd(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setRespectSilentAndDnd(enabled) }
    }

    fun setShowLockScreenNotification(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setShowLockScreenNotification(enabled) }
    }

    fun updateReminders(transform: (SmartReminderSettings) -> SmartReminderSettings) {
        viewModelScope.launch { prefsRepo.updateReminders(transform) }
    }

    fun updateHijriSettings(transform: (HijriSettings) -> HijriSettings) {
        viewModelScope.launch { prefsRepo.updateHijriSettings(transform) }
    }

    fun updateRamadanSettings(transform: (RamadanSettings) -> RamadanSettings) {
        viewModelScope.launch { prefsRepo.updateRamadanSettings(transform) }
    }

    fun updateAudioCoordination(transform: (AudioCoordinationSettings) -> AudioCoordinationSettings) {
        viewModelScope.launch { prefsRepo.updateAudioCoordination(transform) }
    }

    // --- Manual Iqamah Controls ---
    fun startManualIqamah(prayerId: PrayerId) {
        val cfg = _uiState.value.preferences.configFor(prayerId)
        val now = System.currentTimeMillis()
        val durationSec = cfg.iqamahMinutesAfterAdhan.coerceIn(1, 60) * 60L
        val target = now + durationSec * 1000L
        val cal = Calendar.getInstance().apply { timeInMillis = target }
        val expected = if (_uiState.value.preferences.timeFormatMode == TimeFormatMode.HOUR_24) {
            MuezzinPrayerEngine.formatHm24h(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
        } else {
            MuezzinPrayerEngine.formatHm12h(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
        }
        val state = ActiveIqamahState(
            prayerId = prayerId,
            prayerNameArabic = prayerId.arabicName,
            startTimeMillis = now,
            targetTimeMillis = target,
            expectedTimeFormatted = expected,
            totalDurationSeconds = durationSec,
            remainingSeconds = durationSec,
            isManual = true
        )
        _uiState.update { it.copy(activeIqamah = state) }
        viewModelScope.launch { prefsRepo.saveActiveIqamah(state) }
        showMessage("تم بدء عدّاد إقامة صلاة ${prayerId.arabicName} (${cfg.iqamahMinutesAfterAdhan} دقيقة)")
    }

    fun cancelActiveIqamah() {
        _uiState.update { it.copy(activeIqamah = null) }
        viewModelScope.launch { prefsRepo.saveActiveIqamah(null) }
    }

    // --- Audio Library & Preview ---
    fun previewMuezzin(muezzinId: String, prayerId: PrayerId = PrayerId.FAJR) {
        val currentState = _uiState.value
        val timeFmt = currentState.todaySchedule?.slot(prayerId)?.formatted(currentState.preferences.timeFormatMode).orEmpty()
        MuezzinAdhanPlayer.startAdhan(
            context = appContext,
            prayerId = prayerId,
            cityDisplayName = currentState.currentCity.formattedDisplay(),
            muezzinId = muezzinId,
            timeFormatted = timeFmt,
            volumeFraction = currentState.preferences.adhanVolumeFraction,
            respectSilentAndDnd = false,
            isPreview = true
        )
    }

    fun stopAdhanPreviewOrPlayback() {
        MuezzinAdhanPlayer.stopAdhan()
        MuezzinAdhanService.stopSafely(appContext)
    }

    fun downloadMuezzin(muezzinId: String) {
        viewModelScope.launch {
            val res = downloadManager.download(muezzinId)
            if (res.isSuccess) {
                showMessage("تم تحميل الملف الصوتي للاستخدام بدون إنترنت")
            } else {
                showMessage("تعذّر التحميل — يمكنك استخدام النغمة المدمجة أوفلاين")
            }
        }
    }

    fun deleteMuezzinFile(muezzinId: String) {
        if (downloadManager.deleteDownloaded(muezzinId)) {
            showMessage("تم حذف الملف الصوتي وتحرير المساحة")
        }
    }

    fun deleteAllDownloadedAudio() {
        val count = downloadManager.deleteAllDownloaded()
        showMessage(if (count > 0) "تم حذف $count ملفات صوتية محمّلة" else "لا توجد ملفات خارجية محمّلة")
    }

    fun totalDownloadedAudioBytes(): Long = MuezzinAudioCatalog.totalDownloadedBytes(appContext)

    fun resetMuezzinDefaults() {
        viewModelScope.launch {
            prefsRepo.resetAllToDefaults()
            MuezzinAdhanPlayer.stopAdhan()
            showMessage("تمت استعادة الإعدادات الافتراضية لنظام المؤذن الذكي")
        }
    }

    fun testFullAdhanScreen(prayerId: PrayerId = PrayerId.FAJR) {
        previewMuezzin(_uiState.value.preferences.effectiveMuezzinId(prayerId), prayerId)
    }
}
