package com.example.muezzin.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.muezzin.MuezzinAdhanPlayer
import com.example.muezzin.MuezzinHubTab
import com.example.muezzin.MuezzinViewModel
import com.example.ui.QuranViewModel
import com.example.ui.screens.QiblaCompassTabContent
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.DarkGoldText

@Composable
fun MuezzinHubScreen(
    muezzinViewModel: MuezzinViewModel,
    quranViewModel: QuranViewModel,
    initialTab: MuezzinHubTab = MuezzinHubTab.TODAY,
    initialOpenQibla: Boolean = false,
    onBack: () -> Unit,
    onOpenAdhkar: () -> Unit,
    onOpenDuas: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val state by muezzinViewModel.uiState.collectAsStateWithLifecycle()
    val extra by muezzinViewModel.extraState.collectAsStateWithLifecycle()
    val clockText by muezzinViewModel.currentClockText.collectAsStateWithLifecycle()
    val hijriGrid by muezzinViewModel.hijriGrid.collectAsStateWithLifecycle()
    val ramadanDays by muezzinViewModel.ramadanDays.collectAsStateWithLifecycle()
    val ramadanCountdownLabel by muezzinViewModel.ramadanCountdownLabel.collectAsStateWithLifecycle()
    val ramadanCountdownHms by muezzinViewModel.ramadanCountdownHms.collectAsStateWithLifecycle()
    val playbackState by MuezzinAdhanPlayer.playbackState.collectAsStateWithLifecycle()
    val appSettings by quranViewModel.appSettings.collectAsStateWithLifecycle()
    val prayerTimes by quranViewModel.prayerTimes.collectAsStateWithLifecycle()

    var showQiblaSubScreen by remember(initialOpenQibla) { mutableStateOf(initialOpenQibla) }
    var showHijriSheet by remember { mutableStateOf(false) }
    var showRamadanSheet by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onShowMessage("تم تفعيل إذن الإشعارات بنجاح")
        } else {
            onShowMessage("يمكنك تفعيل الإشعارات لاحقًا من إعدادات الهاتف")
        }
    }

    LaunchedEffect(initialTab) {
        muezzinViewModel.selectTab(initialTab)
    }

    LaunchedEffect(state.statusBannerMessage) {
        val msg = state.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            onShowMessage(msg)
            muezzinViewModel.clearBannerMessage()
        }
    }

    BackHandler {
        when {
            showQiblaSubScreen -> showQiblaSubScreen = false
            showHijriSheet -> showHijriSheet = false
            showRamadanSheet -> showRamadanSheet = false
            else -> onBack()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("muezzin_hub_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (showQiblaSubScreen) showQiblaSubScreen = false else onBack()
                    },
                    modifier = Modifier.testTag("muezzin_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = if (showQiblaSubScreen) "رجوع للمؤذن الذكي" else "رجوع",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = if (showQiblaSubScreen) "اتجاه القبلة" else "المؤذن الذكي",
                    fontFamily = CalligraphyFontFamily,
                    fontSize = 27.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                IconButton(
                    onClick = { showQiblaSubScreen = !showQiblaSubScreen },
                    modifier = Modifier.testTag("muezzin_qibla_toggle_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Explore,
                        contentDescription = "اتجاه القبلة",
                        tint = if (showQiblaSubScreen) AntiqueGold else MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (showQiblaSubScreen) {
                QiblaCompassTabContent(
                    prayerTimes = prayerTimes,
                    settings = appSettings,
                    onRequestLocation = { quranViewModel.refreshGpsLocationNow(showFeedback = true) },
                    onOpenCityPicker = {
                        showQiblaSubScreen = false
                        muezzinViewModel.selectTab(MuezzinHubTab.SETTINGS)
                    }
                )
            } else {
                // Scrollable Tabs Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MuezzinHubTab.entries.forEach { tab ->
                        val selected = state.selectedTab == tab
                        Surface(
                            modifier = Modifier
                                .clickable { muezzinViewModel.selectTab(tab) }
                                .testTag("muezzin_tab_${tab.name}"),
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) AntiqueGold else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                0.9.dp,
                                if (selected) AntiqueGold else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Text(
                                text = tab.arabicLabel,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) DarkGoldText else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Active Tab Content
                when (state.selectedTab) {
                    MuezzinHubTab.TODAY -> MuezzinTodayTab(
                        state = state,
                        extra = extra,
                        clockText = clockText,
                        athanEnabledGlobally = appSettings.athanEnabled,
                        ramadanCountdownLabel = ramadanCountdownLabel,
                        ramadanCountdownHms = ramadanCountdownHms,
                        onToggleGlobalAthan = { quranViewModel.setAthanEnabled(it) },
                        onTogglePrayerAdhan = { p, en -> muezzinViewModel.setPrayerAdhanEnabled(p, en) },
                        onStartManualIqamah = { p -> muezzinViewModel.startManualIqamah(p) },
                        onCancelIqamah = { muezzinViewModel.cancelActiveIqamah() },
                        onTestAdhanScreen = { p -> muezzinViewModel.testFullAdhanScreen(p) },
                        onOpenCitiesTab = { muezzinViewModel.selectTab(MuezzinHubTab.SETTINGS) },
                        onOpenRemindersTab = { muezzinViewModel.selectTab(MuezzinHubTab.REMINDERS) },
                        onOpenQibla = { showQiblaSubScreen = true },
                        onOpenHijriCalendar = { showHijriSheet = true },
                        onOpenRamadanMode = { showRamadanSheet = true },
                        onOpenAdhkar = onOpenAdhkar,
                        onOpenDuas = onOpenDuas
                    )

                    MuezzinHubTab.SCHEDULE -> MuezzinScheduleTab(
                        state = state,
                        onSelectRangeMode = { muezzinViewModel.setScheduleRangeMode(it) },
                        onSelectTimeFormat = { muezzinViewModel.setTimeFormatMode(it) },
                        onSelectCalculationMethod = { quranViewModel.setPrayerCalculationMethod(it) }
                    )

                    MuezzinHubTab.LIBRARY -> MuezzinLibraryTab(
                        state = state,
                        playback = playbackState,
                        downloadedTotalBytes = muezzinViewModel.totalDownloadedAudioBytes(),
                        onSetDefaultMuezzin = { muezzinViewModel.setDefaultMuezzin(it) },
                        onSetPrayerMuezzin = { p, id -> muezzinViewModel.setPrayerMuezzinOverride(p, id) },
                        onPreview = { id -> muezzinViewModel.previewMuezzin(id) },
                        onStop = { muezzinViewModel.stopAdhanPreviewOrPlayback() },
                        onDownload = { id -> muezzinViewModel.downloadMuezzin(id) },
                        onDelete = { id -> muezzinViewModel.deleteMuezzinFile(id) },
                        onDeleteAll = { muezzinViewModel.deleteAllDownloadedAudio() },
                        onVolumeChange = { muezzinViewModel.setAdhanVolume(it) },
                        onRespectDndChange = { muezzinViewModel.setRespectSilentAndDnd(it) },
                        onLockScreenChange = { muezzinViewModel.setShowLockScreenNotification(it) }
                    )

                    MuezzinHubTab.REMINDERS -> MuezzinRemindersTab(
                        state = state,
                        extra = extra,
                        onRequestNotificationPermission = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        onUpdateReminders = { muezzinViewModel.updateReminders(it) },
                        onSetIqamahMinutes = { p, m -> muezzinViewModel.setPrayerIqamahMinutes(p, m) },
                        onSetIqamahEnabled = { p, en -> muezzinViewModel.setPrayerIqamahAlertEnabled(p, en) },
                        onStartManualIqamah = { p -> muezzinViewModel.startManualIqamah(p) },
                        onSetPrayerAlertMode = { p, m -> muezzinViewModel.setPrayerAlertMode(p, m) },
                        onUpdateAudioCoordination = { muezzinViewModel.updateAudioCoordination(it) }
                    )

                    MuezzinHubTab.SETTINGS -> MuezzinSettingsCityTab(
                        state = state,
                        extra = extra,
                        appSettings = appSettings,
                        downloadedBytes = muezzinViewModel.totalDownloadedAudioBytes(),
                        onRequestGpsLocation = { quranViewModel.refreshGpsLocationNow(showFeedback = true) },
                        onSearchQueryChange = { muezzinViewModel.updateCitySearch(it) },
                        onSelectCountryFilter = { muezzinViewModel.selectCountryFilter(it) },
                        onSelectGovernorateFilter = { muezzinViewModel.selectGovernorateFilter(it) },
                        onSelectCity = { quranViewModel.selectCity(it) },
                        onSelectCalculationMethod = { quranViewModel.setPrayerCalculationMethod(it) },
                        onSelectAsrMadhab = { quranViewModel.setAsrMadhab(it) },
                        onSelectHighLatitudeRule = { muezzinViewModel.setHighLatitudeRule(it) },
                        onSetPrayerMinuteOffset = { key, min -> quranViewModel.setPrayerMinuteOffset(key, min) },
                        onResetPrayerOffsets = { quranViewModel.resetPrayerMinuteOffsets() },
                        onSelectTimeFormat = { muezzinViewModel.setTimeFormatMode(it) },
                        onToggleDarkMode = { quranViewModel.setDarkMode(it) },
                        onSelectHijriMode = { mode -> muezzinViewModel.updateHijriSettings { it.copy(mode = mode) } },
                        onSetHijriDayOffset = { off -> muezzinViewModel.updateHijriSettings { it.copy(dayOffset = off) } },
                        onDeleteAllAudio = { muezzinViewModel.deleteAllDownloadedAudio() },
                        onResetMuezzinDefaults = { muezzinViewModel.resetMuezzinDefaults() }
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showHijriSheet) {
        HijriCalendarSheet(
            grid = hijriGrid,
            hijriSettings = extra.hijri,
            onShiftMonth = { muezzinViewModel.shiftHijriMonth(it) },
            onResetToCurrentMonth = { muezzinViewModel.resetHijriMonthToCurrent() },
            onSelectMode = { mode -> muezzinViewModel.updateHijriSettings { it.copy(mode = mode) } },
            onSetDayOffset = { off -> muezzinViewModel.updateHijriSettings { it.copy(dayOffset = off) } },
            onDismiss = { showHijriSheet = false }
        )
    }

    if (showRamadanSheet) {
        RamadanModeSheet(
            ramadanSettings = extra.ramadan,
            ramadanDays = ramadanDays,
            countdownLabel = ramadanCountdownLabel,
            countdownHms = ramadanCountdownHms,
            cityDisplay = state.currentCity.formattedDisplay(),
            onUpdateRamadanSettings = { muezzinViewModel.updateRamadanSettings(it) },
            onDismiss = { showRamadanSheet = false }
        )
    }
}
