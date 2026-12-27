package com.example

import android.content.Intent
import android.os.Bundle
import com.husseinshaaban.rafiqquran.R
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MicNone
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.audio.AudioDownloadManager
import com.example.data.audio.QuranAudioPlayer
import com.example.data.firebase.CloudSyncRepository
import com.example.data.firebase.QuranAiRepository
import com.example.data.firebase.configureAppCheck
import com.example.data.local.SettingsRepository
import com.example.data.local.UserPreferencesDataStore
import com.example.data.local.db.LocalQuranStoreRepository
import com.example.data.local.db.QuranAppDatabase
import com.example.data.remote.QuranRepository
import com.example.notifications.PrayerAlarmReceiver
import com.example.ui.QuranViewModel
import com.example.ui.screens.FavoritesAndNotesScreen
import com.example.ui.screens.FullAudioPlayerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LocationOnboardingDialog
import com.example.ui.screens.MiniAudioPlayerBar
import com.example.ui.screens.MushafScreen
import com.example.ui.screens.SearchAndIndexScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ToolSection
import com.example.ui.screens.ToolsHubScreen
import com.example.ui.theme.QuranCompanionTheme
import com.example.util.ArabicTextUtils
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

import com.example.mushafs.core.LocalMushafFullScreenController
import com.example.mushafs.core.MushafsRegistry
import com.example.mushafs.ui.MushafsScreen
import com.example.radio.QuranRadioPlaybackService
import com.example.radio.RadioScreen
import com.example.radio.RadioViewModel
import com.example.virtues.VirtueReminderScheduler
import com.example.virtues.VirtuesFeatureScreen
import com.example.virtues.VirtuesViewModel
import com.example.tajweed.TajweedViewModel
import com.example.tajweed.ui.TajweedGuideScaffoldScreen
import com.example.memorization.TasmeeHubScreen
import com.example.memorization.TasmeeScope
import com.example.memorization.TasmeeSessionMode
import com.example.memorization.TasmeeViewModel
import com.example.adhkar.AdhkarHubScreen
import com.example.adhkar.AdhkarViewModel
import com.example.duas.DuasHubScreen
import com.example.duas.DuasViewModel
import com.example.muezzin.MuezzinAdhanPlayer
import com.example.muezzin.MuezzinAdhanService
import com.example.muezzin.MuezzinHubTab
import com.example.muezzin.MuezzinSmartScheduler
import com.example.muezzin.MuezzinViewModel
import com.example.muezzin.ui.AdhanFullScreenOverlay
import com.example.muezzin.ui.MuezzinHubScreen

private enum class AppDestination {
    HOME,
    INDEX,
    MUSHAF,
    MUSHAFS,
    PLUGIN_MUSHAF,
    SEARCH,
    FAVORITES,
    MORE,
    RADIO,
    VIRTUES,
    TAJWEED_GUIDE,
    TASMEE_HUB,
    ADHKAR,
    DUAS,
    MUEZZIN,
    SETTINGS
}

private enum class BottomNavTab(
    val destination: AppDestination,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME(AppDestination.HOME, "الرئيسية", Icons.Filled.Home, Icons.Outlined.Home),
    INDEX(AppDestination.INDEX, "فهرس السور", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    TASMEE(AppDestination.MUSHAF, "التسميع", Icons.Filled.Mic, Icons.Outlined.MicNone),
    FAVORITES(AppDestination.FAVORITES, "الإشارات", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder),
    MORE(AppDestination.MORE, "المزيد", Icons.Filled.MoreHoriz, Icons.Outlined.MoreHoriz)
}

class MainActivity : ComponentActivity() {
    private var launchTargetState = mutableStateOf<String?>(null)
    private var launchVirtueIdState = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        launchTargetState.value = intent?.getStringExtra(PrayerAlarmReceiver.EXTRA_TARGET_SCREEN)
        launchVirtueIdState.value = intent?.getStringExtra(VirtueReminderScheduler.EXTRA_TARGET_VIRTUE_ID)
        enableEdgeToEdge()
        setContent {
            AppContent(
                notificationLaunchTarget = launchTargetState.value,
                notificationTargetVirtueId = launchVirtueIdState.value,
                onConsumeLaunchTarget = { launchTargetState.value = null },
                onConsumeTargetVirtueId = { launchVirtueIdState.value = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        launchTargetState.value = intent.getStringExtra(PrayerAlarmReceiver.EXTRA_TARGET_SCREEN)
        launchVirtueIdState.value = intent.getStringExtra(VirtueReminderScheduler.EXTRA_TARGET_VIRTUE_ID)
    }
}

@Composable
private fun AppContent(
    notificationLaunchTarget: String?,
    notificationTargetVirtueId: String?,
    onConsumeLaunchTarget: () -> Unit,
    onConsumeTargetVirtueId: () -> Unit
) {
    val context = LocalContext.current
    val isFirebaseReady = remember(context) { FirebaseApp.getApps(context).isNotEmpty() }

    val storageModeRef = remember {
        java.util.concurrent.atomic.AtomicReference(
            com.example.data.model.AudioStorageMode.INTERNAL_APP
        )
    }

    val viewModel: QuranViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val cloudSync = if (FirebaseApp.getApps(app).isNotEmpty()) {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    CloudSyncRepository(FirebaseFirestore.getInstance(databaseId))
                } else {
                    null
                }
                val initialUser = if (FirebaseApp.getApps(app).isNotEmpty()) {
                    runCatching { Firebase.auth.currentUser }.getOrNull()
                } else {
                    null
                }
                val localDb = QuranAppDatabase.getInstance(app)
                val dao = localDb.quranLocalDao()
                val quranRepo = QuranRepository(app, dao)
                val settingsRepo = SettingsRepository(app)
                val audioDlManager = AudioDownloadManager(app)
                val player = QuranAudioPlayer { reciterId, globalAyah ->
                    audioDlManager.resolveLocalAudioFile(reciterId, globalAyah, storageModeRef.get())
                }
                QuranViewModel(
                    localStore = LocalQuranStoreRepository(dao),
                    cloudSync = cloudSync,
                    quranRepository = quranRepo,
                    prefs = UserPreferencesDataStore(app),
                    settingsRepository = settingsRepo,
                    audioDownloadManager = audioDlManager,
                    audioPlayer = player,
                    aiRepository = QuranAiRepository(context = app, localDao = dao, quranRepository = quranRepo),
                    initialAuthUser = initialUser,
                    appContext = app.applicationContext
                )
            }
        }
    )

    DisposableEffect(isFirebaseReady) {
        if (!isFirebaseReady) {
            return@DisposableEffect onDispose {}
        }
        val listener = FirebaseAuth.AuthStateListener { auth ->
            viewModel.refreshAuthState(auth.currentUser)
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()
    val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
    LaunchedEffect(appSettings.audioStorageMode) {
        storageModeRef.set(appSettings.audioStorageMode)
        viewModel.refreshDownloadedAudio()
    }

    QuranCompanionTheme(appSettings = appSettings) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            if (!appSettings.locationOnboardingCompleted) {
                LocationOnboardingDialog(
                    currentCity = selectedCity,
                    onAllowLocationSuccess = {
                        viewModel.refreshGpsLocationNow(showFeedback = true)
                        viewModel.completeLocationOnboardingManual()
                    },
                    onSelectCityManual = { city ->
                        viewModel.selectCity(city)
                        viewModel.completeLocationOnboardingManual()
                    },
                    onDismissManualFallback = {
                        viewModel.completeLocationOnboardingManual()
                    }
                )
            }

            QuranCompanionScaffold(
                viewModel = viewModel,
                notificationLaunchTarget = notificationLaunchTarget,
                notificationTargetVirtueId = notificationTargetVirtueId,
                onConsumeLaunchTarget = onConsumeLaunchTarget,
                onConsumeTargetVirtueId = onConsumeTargetVirtueId,
                onAuthChanged = {
                    val user = if (isFirebaseReady) runCatching { Firebase.auth.currentUser }.getOrNull() else null
                    viewModel.refreshAuthState(user)
                }
            )
        }
    }
}

@Composable
private fun QuranCompanionScaffold(
    viewModel: QuranViewModel,
    notificationLaunchTarget: String?,
    notificationTargetVirtueId: String?,
    onConsumeLaunchTarget: () -> Unit,
    onConsumeTargetVirtueId: () -> Unit,
    onAuthChanged: () -> Unit
) {
    var activeDestination by remember { mutableStateOf(AppDestination.HOME) }
    var lastNonOverlayDestination by remember { mutableStateOf(AppDestination.HOME) }
    var searchInitialTab by remember { mutableIntStateOf(0) }
    var focusSearchNonce by remember { mutableIntStateOf(0) }
    var favoritesInitialTab by remember { mutableIntStateOf(0) }
    var toolsInitialSection by remember { mutableStateOf(ToolSection.HUB) }
    var settingsFocusPrayer by remember { mutableStateOf(false) }
    var showFullAudioPlayer by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val activeMushafId by MushafsRegistry.observeActiveMushafId(context)
        .collectAsStateWithLifecycle(initialValue = MushafsRegistry.BUILTIN_MADINAH_ID)
    var activePluginId by remember { mutableStateOf(MushafsRegistry.BUILTIN_MADINAH_ID) }
    var pluginInitialPage by remember { mutableStateOf<Int?>(null) }
    var pluginInitialSurah by remember { mutableStateOf<Int?>(null) }
    var pluginInitialAyah by remember { mutableStateOf<Int?>(null) }
    val radioViewModel: RadioViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                RadioViewModel(app)
            }
        }
    )
    val virtuesViewModel: VirtuesViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                VirtuesViewModel(app)
            }
        }
    )
    val tajweedViewModel: TajweedViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                TajweedViewModel(app)
            }
        }
    )
    val tasmeeViewModel: TasmeeViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                TasmeeViewModel(app)
            }
        }
    )
    val adhkarViewModel: AdhkarViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                AdhkarViewModel(app)
            }
        }
    )
    val duasViewModel: DuasViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                DuasViewModel(app)
            }
        }
    )
    val muezzinViewModel: MuezzinViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                MuezzinViewModel(app)
            }
        }
    )
    val tasmeeState by tasmeeViewModel.uiState.collectAsStateWithLifecycle()
    val liveTrackingState by radioViewModel.liveTrackingState.collectAsStateWithLifecycle()
    val adhanPlaybackState by MuezzinAdhanPlayer.playbackState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var quranPausedByAdhan by remember { mutableStateOf(false) }
    var muezzinInitialTab by remember { mutableStateOf(MuezzinHubTab.TODAY) }
    var muezzinInitialOpenQibla by remember { mutableStateOf(false) }
    var autoStartTasmeeNonce by remember { mutableIntStateOf(0) }
    var pendingTasmeeScope by remember { mutableStateOf<TasmeeScope?>(null) }
    var pendingTasmeeMode by remember { mutableStateOf<TasmeeSessionMode?>(null) }
    val scaffoldSettings by viewModel.appSettings.collectAsStateWithLifecycle()

    DisposableEffect(viewModel, radioViewModel) {
        MuezzinAdhanPlayer.onPauseCompetingAudio = { pauseQuran, pauseRadio ->
            if (pauseQuran && viewModel.audioPlayer.state.value.isPlaying) {
                quranPausedByAdhan = true
                viewModel.audioPlayer.pause()
            }
            if (pauseRadio) {
                radioViewModel.pausePlayback()
            }
        }
        MuezzinAdhanPlayer.onResumeCompetingAudio = {
            if (quranPausedByAdhan && !viewModel.audioPlayer.state.value.isPlaying) {
                quranPausedByAdhan = false
                viewModel.audioPlayer.togglePlayPause()
            } else {
                quranPausedByAdhan = false
            }
        }
        onDispose {
            MuezzinAdhanPlayer.onPauseCompetingAudio = null
            MuezzinAdhanPlayer.onResumeCompetingAudio = null
        }
    }

    LaunchedEffect(notificationLaunchTarget) {
        when (notificationLaunchTarget) {
            PrayerAlarmReceiver.TARGET_PRAYER,
            MuezzinSmartScheduler.TARGET_MUEZZIN,
            MuezzinAdhanService.TARGET_ADHAN_OVERLAY -> {
                lastNonOverlayDestination = AppDestination.HOME
                muezzinInitialTab = MuezzinHubTab.TODAY
                muezzinInitialOpenQibla = false
                activeDestination = AppDestination.MUEZZIN
                onConsumeLaunchTarget()
            }
            PrayerAlarmReceiver.TARGET_ADHKAR,
            MuezzinSmartScheduler.TARGET_ADHKAR -> {
                lastNonOverlayDestination = AppDestination.HOME
                activeDestination = AppDestination.ADHKAR
                onConsumeLaunchTarget()
            }
            MuezzinSmartScheduler.TARGET_DUAS -> {
                lastNonOverlayDestination = AppDestination.HOME
                activeDestination = AppDestination.DUAS
                onConsumeLaunchTarget()
            }
            QuranRadioPlaybackService.TARGET_RADIO_SCREEN -> {
                lastNonOverlayDestination = AppDestination.MORE
                activeDestination = AppDestination.RADIO
                onConsumeLaunchTarget()
            }
            VirtueReminderScheduler.TARGET_VIRTUES_SCREEN -> {
                lastNonOverlayDestination = AppDestination.MORE
                activeDestination = AppDestination.VIRTUES
                onConsumeLaunchTarget()
            }
        }
    }

    fun openMushafsHub() {
        if (activeDestination != AppDestination.MUSHAFS &&
            activeDestination != AppDestination.MUSHAF &&
            activeDestination != AppDestination.PLUGIN_MUSHAF &&
            activeDestination != AppDestination.SETTINGS
        ) {
            lastNonOverlayDestination = activeDestination
        }
        activeDestination = AppDestination.MUSHAFS
    }

    fun openPluginMushaf(mushafId: String, page: Int? = null, surah: Int? = null, ayah: Int? = null) {
        if (activeDestination != AppDestination.MUSHAF &&
            activeDestination != AppDestination.PLUGIN_MUSHAF &&
            activeDestination != AppDestination.SETTINGS
        ) {
            lastNonOverlayDestination = activeDestination
        }
        activePluginId = mushafId
        pluginInitialPage = page
        pluginInitialSurah = surah
        pluginInitialAyah = ayah
        activeDestination = AppDestination.PLUGIN_MUSHAF
    }

    fun openMushaf(surah: Int, ayah: Int?) {
        val plugin = MushafsRegistry.findPlugin(activeMushafId)
        if (plugin != null) {
            val mappedPage = plugin.pageMap.getPageForAyah(surah, ayah ?: 1)
            openPluginMushaf(plugin.definition.id, page = mappedPage, surah = surah, ayah = ayah)
        } else {
            if (activeDestination != AppDestination.MUSHAF && activeDestination != AppDestination.SETTINGS) {
                lastNonOverlayDestination = activeDestination
            }
            viewModel.loadSurah(surah, ayah)
            activeDestination = AppDestination.MUSHAF
        }
    }

    fun openSettings(focusPrayer: Boolean = false) {
        if (activeDestination != AppDestination.SETTINGS) {
            lastNonOverlayDestination = activeDestination
        }
        settingsFocusPrayer = focusPrayer
        activeDestination = AppDestination.SETTINGS
    }

    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val zenMode by viewModel.zenMode.collectAsStateWithLifecycle()
    val uiMessage by viewModel.uiMessage.collectAsStateWithLifecycle()
    val resumePrompt by viewModel.lastReadResumePrompt.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiMessage) {
        val msg = uiMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    resumePrompt?.let { prog ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissLastReadPrompt() },
            title = { Text("📖 لديك قراءة سابقة") },
            text = {
                Text(
                    "سورة ${prog.lastSurahName} - الصفحة ${ArabicTextUtils.toArabicDigits(prog.lastPageNumber.toInt())} • الآية ${ArabicTextUtils.toArabicDigits(prog.lastAyahNumber.toInt())}"
                )
            },
            confirmButton = {
                Button(onClick = {
                    lastNonOverlayDestination = activeDestination
                    viewModel.resumeFromLastReading(prog)
                    activeDestination = AppDestination.MUSHAF
                }) {
                    Text("متابعة القراءة")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    lastNonOverlayDestination = activeDestination
                    viewModel.startNewReadingFromBeginning()
                    activeDestination = AppDestination.MUSHAF
                }) {
                    Text("بدء قراءة جديدة")
                }
            }
        )
    }

    var pluginFullScreenActive by remember { mutableStateOf(false) }
    LaunchedEffect(activeDestination) {
        if (activeDestination != AppDestination.PLUGIN_MUSHAF) {
            pluginFullScreenActive = false
        }
    }

    val isExpandedScreen = LocalConfiguration.current.screenWidthDp >= 840
    val hideBottomBar = (activeDestination == AppDestination.MUSHAF && zenMode) ||
        activeDestination == AppDestination.PLUGIN_MUSHAF ||
        activeDestination == AppDestination.MUEZZIN ||
        activeDestination == AppDestination.SETTINGS

    if (showFullAudioPlayer) {
        BackHandler { showFullAudioPlayer = false }
        FullAudioPlayerScreen(
            viewModel = viewModel,
            onClose = { showFullAudioPlayer = false }
        )
        return
    }

    if (activeDestination != AppDestination.HOME) {
        BackHandler {
            activeDestination = when (activeDestination) {
                AppDestination.MUSHAF,
                AppDestination.PLUGIN_MUSHAF,
                AppDestination.SETTINGS,
                AppDestination.RADIO,
                AppDestination.VIRTUES,
                AppDestination.TAJWEED_GUIDE,
                AppDestination.TASMEE_HUB,
                AppDestination.ADHKAR,
                AppDestination.DUAS,
                AppDestination.MUEZZIN -> lastNonOverlayDestination
                AppDestination.MUSHAFS -> AppDestination.HOME
                else -> AppDestination.HOME
            }
        }
    }

    fun handleBottomTabClick(tab: BottomNavTab) {
        when (tab) {
            BottomNavTab.MORE -> {
                toolsInitialSection = ToolSection.HUB
                activeDestination = tab.destination
            }
            BottomNavTab.INDEX -> {
                searchInitialTab = 0
                activeDestination = tab.destination
            }
            BottomNavTab.FAVORITES -> {
                favoritesInitialTab = 0
                activeDestination = tab.destination
            }
            BottomNavTab.HOME -> {
                activeDestination = tab.destination
            }
            BottomNavTab.TASMEE -> {
                if (activeDestination != AppDestination.MUSHAF && activeDestination != AppDestination.SETTINGS) {
                    lastNonOverlayDestination = activeDestination
                }
                if (viewModel.currentSurahDetail.value == null) {
                    viewModel.loadSurah(1, null)
                }
                if (!tasmeeState.isSessionActive) {
                    pendingTasmeeScope = null
                    pendingTasmeeMode = null
                    autoStartTasmeeNonce++
                }
                activeDestination = AppDestination.MUSHAF
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = if (activeDestination == AppDestination.PLUGIN_MUSHAF && pluginFullScreenActive) {
            WindowInsets(0, 0, 0, 0)
        } else {
            WindowInsets.safeDrawing
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            Column {
                val showMiniPlayer = (audioState.isPlaying || audioState.isBuffering || audioState.currentPositionMs > 0) &&
                    (!isExpandedScreen && !hideBottomBar)
                if (showMiniPlayer) {
                    MiniAudioPlayerBar(
                        audioState = audioState,
                        onTogglePlay = { viewModel.audioPlayer.togglePlayPause() },
                        onOpenFullPlayer = { showFullAudioPlayer = true }
                    )
                }
                if (!isExpandedScreen && !hideBottomBar) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        BottomNavTab.entries.forEach { tab ->
                            val selected = if (tab == BottomNavTab.TASMEE) {
                                (activeDestination == AppDestination.MUSHAF && tasmeeState.isSessionActive) ||
                                    activeDestination == AppDestination.TASMEE_HUB
                            } else {
                                activeDestination == tab.destination && !(tab == BottomNavTab.MORE && activeDestination == AppDestination.TASMEE_HUB)
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { handleBottomTabClick(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isExpandedScreen && !hideBottomBar) {
                NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                    BottomNavTab.entries.forEach { tab ->
                        val selected = if (tab == BottomNavTab.TASMEE) {
                            (activeDestination == AppDestination.MUSHAF && tasmeeState.isSessionActive) ||
                                activeDestination == AppDestination.TASMEE_HUB
                        } else {
                            activeDestination == tab.destination
                        }
                        NavigationRailItem(
                            selected = selected,
                            onClick = { handleBottomTabClick(tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                when (activeDestination) {
                    AppDestination.HOME -> HomeScreen(
                        viewModel = viewModel,
                        onOpenMushaf = { surah, ayah -> openMushaf(surah, ayah) },
                        onOpenIndex = {
                            searchInitialTab = 0
                            activeDestination = AppDestination.INDEX
                        },
                        onOpenPrayerTimes = {
                            lastNonOverlayDestination = AppDestination.HOME
                            muezzinInitialTab = MuezzinHubTab.TODAY
                            muezzinInitialOpenQibla = false
                            activeDestination = AppDestination.MUEZZIN
                        },
                        onOpenQibla = {
                            lastNonOverlayDestination = AppDestination.HOME
                            muezzinInitialTab = MuezzinHubTab.TODAY
                            muezzinInitialOpenQibla = true
                            activeDestination = AppDestination.MUEZZIN
                        },
                        onOpenAdhkar = {
                            lastNonOverlayDestination = AppDestination.HOME
                            activeDestination = AppDestination.ADHKAR
                        },
                        onOpenDuas = {
                            lastNonOverlayDestination = AppDestination.HOME
                            activeDestination = AppDestination.DUAS
                        },
                        onOpenKhatmah = {
                            toolsInitialSection = ToolSection.KHATMAH
                            activeDestination = AppDestination.MORE
                        },
                        onOpenSemanticMood = { query ->
                            viewModel.updateSearchQuery(query)
                            viewModel.runSemanticSearch(query)
                            searchInitialTab = 2
                            activeDestination = AppDestination.SEARCH
                        },
                        onOpenSettings = { openSettings() },
                        onOpenOfflineLibrary = {
                            toolsInitialSection = ToolSection.OFFLINE_LIBRARY
                            activeDestination = AppDestination.MORE
                        },
                        onOpenReadingLog = {
                            favoritesInitialTab = 1
                            activeDestination = AppDestination.FAVORITES
                        },
                        onOpenWirdBookmarks = {
                            favoritesInitialTab = 0
                            activeDestination = AppDestination.FAVORITES
                        },
                        onOpenMushafs = { openMushafsHub() },
                        onOpenVirtues = {
                            lastNonOverlayDestination = AppDestination.HOME
                            activeDestination = AppDestination.VIRTUES
                        },
                        onOpenRadio = {
                            lastNonOverlayDestination = AppDestination.HOME
                            activeDestination = AppDestination.RADIO
                        },
                        onOpenTajweedGuide = {
                            lastNonOverlayDestination = AppDestination.HOME
                            activeDestination = AppDestination.TAJWEED_GUIDE
                        }
                    )

                    AppDestination.MUSHAF -> MushafScreen(
                        viewModel = viewModel,
                        onOpenIndex = {
                            searchInitialTab = 0
                            activeDestination = AppDestination.INDEX
                        },
                        onOpenAudioPlayer = { showFullAudioPlayer = true },
                        onOpenFullSettings = { openSettings() },
                        onOpenTajweedGuide = {
                            lastNonOverlayDestination = AppDestination.MUSHAF
                            activeDestination = AppDestination.TAJWEED_GUIDE
                        },
                        tasmeeViewModel = tasmeeViewModel,
                        autoStartTasmeeNonce = autoStartTasmeeNonce,
                        pendingTasmeeScope = pendingTasmeeScope,
                        pendingTasmeeMode = pendingTasmeeMode,
                        onConsumePendingTasmee = {
                            pendingTasmeeScope = null
                            pendingTasmeeMode = null
                        },
                        onOpenTasmeeHub = {
                            lastNonOverlayDestination = AppDestination.MUSHAF
                            activeDestination = AppDestination.TASMEE_HUB
                        },
                        liveTrackingState = liveTrackingState,
                        onToggleLiveFollowMode = { radioViewModel.toggleLiveFollowMode() },
                        onOpenRadioScreen = {
                            lastNonOverlayDestination = AppDestination.MUSHAF
                            activeDestination = AppDestination.RADIO
                        }
                    )

                    AppDestination.MUSHAFS -> MushafsScreen(
                        viewModel = viewModel,
                        onBack = { activeDestination = lastNonOverlayDestination },
                        onOpenBuiltinMushaf = {
                            lastNonOverlayDestination = AppDestination.MUSHAFS
                            activeDestination = AppDestination.MUSHAF
                        },
                        onOpenPluginMushaf = { mushafId, initialPage ->
                            lastNonOverlayDestination = AppDestination.MUSHAFS
                            openPluginMushaf(mushafId, page = initialPage)
                        }
                    )

                    AppDestination.PLUGIN_MUSHAF -> {
                        val plugin = MushafsRegistry.findPlugin(activePluginId)
                        if (plugin != null) {
                            CompositionLocalProvider(
                                LocalMushafFullScreenController provides { fullScreen ->
                                    pluginFullScreenActive = fullScreen
                                }
                            ) {
                                plugin.ViewerScreen(
                                    viewModel = viewModel,
                                    initialPage = pluginInitialPage,
                                    initialSurah = pluginInitialSurah,
                                    initialAyah = pluginInitialAyah,
                                    onBackToMushafs = { activeDestination = AppDestination.MUSHAFS },
                                    onOpenBookmarks = {
                                        favoritesInitialTab = 0
                                        activeDestination = AppDestination.FAVORITES
                                    },
                                    onOpenAudioPlayer = { showFullAudioPlayer = true },
                                    onSearchVerses = { query -> viewModel.searchVersesReadOnly(query) }
                                )
                            }
                        } else {
                            activeDestination = AppDestination.MUSHAFS
                        }
                    }

                    AppDestination.INDEX, AppDestination.SEARCH -> SearchAndIndexScreen(
                        viewModel = viewModel,
                        initialTab = if (activeDestination == AppDestination.INDEX) 0 else searchInitialTab,
                        focusSearchNonce = if (activeDestination == AppDestination.SEARCH) focusSearchNonce else 0,
                        activeMushafId = activeMushafId,
                        onOpenMushafs = { openMushafsHub() },
                        onSelectSurahAyah = { surah, ayah -> openMushaf(surah, ayah) },
                        onOpenReadingLog = {
                            favoritesInitialTab = 1
                            activeDestination = AppDestination.FAVORITES
                        },
                        onOpenBookmarks = {
                            favoritesInitialTab = 0
                            activeDestination = AppDestination.FAVORITES
                        },
                        onOpenHifzQuiz = {
                            toolsInitialSection = ToolSection.HIFZ_QUIZ
                            activeDestination = AppDestination.MORE
                        },
                        onOpenKhatmah = {
                            toolsInitialSection = ToolSection.KHATMAH
                            activeDestination = AppDestination.MORE
                        },
                        onOpenOfflineLibrary = {
                            toolsInitialSection = ToolSection.OFFLINE_LIBRARY
                            activeDestination = AppDestination.MORE
                        },
                        onOpenArabicDesign = {
                            toolsInitialSection = ToolSection.ARABIC_DESIGN
                            activeDestination = AppDestination.MORE
                        },
                        onOpenSettings = { openSettings() }
                    )

                    AppDestination.FAVORITES -> FavoritesAndNotesScreen(
                        viewModel = viewModel,
                        initialTab = favoritesInitialTab,
                        onOpenSurahAyah = { surah, ayah -> openMushaf(surah, ayah) },
                        onOpenPluginBookmark = { mushafId, pageNumber ->
                            openPluginMushaf(mushafId, page = pageNumber)
                        }
                    )

                    AppDestination.MORE -> ToolsHubScreen(
                        viewModel = viewModel,
                        initialSection = toolsInitialSection,
                        onOpenSurahAyah = { surah, ayah -> openMushaf(surah, ayah) },
                        onOpenMushafs = { openMushafsHub() },
                        onOpenRadio = {
                            lastNonOverlayDestination = AppDestination.MORE
                            activeDestination = AppDestination.RADIO
                        },
                        onOpenVirtues = {
                            lastNonOverlayDestination = AppDestination.MORE
                            activeDestination = AppDestination.VIRTUES
                        },
                        onOpenTajweedGuide = {
                            lastNonOverlayDestination = AppDestination.MORE
                            activeDestination = AppDestination.TAJWEED_GUIDE
                        },
                        onOpenTasmee = {
                            lastNonOverlayDestination = AppDestination.MORE
                            activeDestination = AppDestination.TASMEE_HUB
                        },
                        onOpenAdhkar = {
                            lastNonOverlayDestination = AppDestination.MORE
                            activeDestination = AppDestination.ADHKAR
                        },
                        onOpenDuas = {
                            lastNonOverlayDestination = AppDestination.MORE
                            activeDestination = AppDestination.DUAS
                        },
                        onOpenMuezzin = {
                            lastNonOverlayDestination = AppDestination.MORE
                            muezzinInitialTab = MuezzinHubTab.TODAY
                            muezzinInitialOpenQibla = false
                            activeDestination = AppDestination.MUEZZIN
                        },
                        onOpenFullSettings = { openSettings(focusPrayer = false) },
                        onOpenPrayerSettings = { openSettings(focusPrayer = true) },
                        onSignedOut = onAuthChanged
                    )

                    AppDestination.RADIO -> RadioScreen(
                        radioViewModel = radioViewModel,
                        onBack = { activeDestination = lastNonOverlayDestination },
                        onBeforeStartPlayback = { viewModel.audioPlayer.pause() },
                        onOpenAyahInMushaf = { surah, ayah ->
                            viewModel.audioPlayer.pause()
                            lastNonOverlayDestination = AppDestination.RADIO
                            viewModel.loadSurah(surah, ayah)
                            activeDestination = AppDestination.MUSHAF
                        },
                        onStartLiveFollowInMushaf = {
                            viewModel.audioPlayer.pause()
                            lastNonOverlayDestination = AppDestination.RADIO
                            val confirmed = liveTrackingState.currentConfirmed
                            if (confirmed != null) {
                                viewModel.loadSurah(confirmed.surahNumber, confirmed.ayahNumber)
                            } else if (viewModel.currentSurahDetail.value == null) {
                                viewModel.loadSurah(1, null)
                            }
                            activeDestination = AppDestination.MUSHAF
                        }
                    )

                    AppDestination.VIRTUES -> VirtuesFeatureScreen(
                        virtuesViewModel = virtuesViewModel,
                        initialTargetVirtueId = notificationTargetVirtueId,
                        onConsumeTargetVirtueId = onConsumeTargetVirtueId,
                        onBack = { activeDestination = lastNonOverlayDestination },
                        onOpenSurahAyah = { surah, ayah -> openMushaf(surah, ayah) }
                    )

                    AppDestination.TAJWEED_GUIDE -> TajweedGuideScaffoldScreen(
                        tajweedViewModel = tajweedViewModel,
                        arabicFont = scaffoldSettings.arabicFont,
                        onBack = { activeDestination = lastNonOverlayDestination },
                        onPlaySurahAyah = { surah, ayah -> viewModel.playSurahAyah(surah, ayah) },
                        onOpenSurahAyah = { surah, ayah -> openMushaf(surah, ayah) }
                    )

                    AppDestination.TASMEE_HUB -> TasmeeHubScreen(
                        tasmeeViewModel = tasmeeViewModel,
                        onBack = { activeDestination = lastNonOverlayDestination },
                        onStartTasmeeScope = { scope, mode ->
                            viewModel.loadSurah(scope.surahNumber, scope.startAyah)
                            pendingTasmeeScope = scope
                            pendingTasmeeMode = mode
                            autoStartTasmeeNonce++
                            lastNonOverlayDestination = AppDestination.TASMEE_HUB
                            activeDestination = AppDestination.MUSHAF
                        },
                        onResumeActiveSession = {
                            lastNonOverlayDestination = AppDestination.TASMEE_HUB
                            activeDestination = AppDestination.MUSHAF
                        }
                    )

                    AppDestination.ADHKAR -> AdhkarHubScreen(
                        viewModel = adhkarViewModel,
                        onBack = { activeDestination = lastNonOverlayDestination }
                    )

                    AppDestination.DUAS -> DuasHubScreen(
                        viewModel = duasViewModel,
                        onBack = { activeDestination = lastNonOverlayDestination }
                    )

                    AppDestination.MUEZZIN -> MuezzinHubScreen(
                        muezzinViewModel = muezzinViewModel,
                        quranViewModel = viewModel,
                        initialTab = muezzinInitialTab,
                        initialOpenQibla = muezzinInitialOpenQibla,
                        onBack = { activeDestination = lastNonOverlayDestination },
                        onOpenAdhkar = {
                            lastNonOverlayDestination = AppDestination.MUEZZIN
                            activeDestination = AppDestination.ADHKAR
                        },
                        onOpenDuas = {
                            lastNonOverlayDestination = AppDestination.MUEZZIN
                            activeDestination = AppDestination.DUAS
                        },
                        onShowMessage = { msg ->
                            scope.launch { snackbarHostState.showSnackbar(msg) }
                        }
                    )

                    AppDestination.SETTINGS -> SettingsScreen(
                        viewModel = viewModel,
                        initialFocusPrayer = settingsFocusPrayer,
                        onBack = { activeDestination = lastNonOverlayDestination },
                        onOpenSearchQuran = {
                            searchInitialTab = 0
                            focusSearchNonce++
                            activeDestination = AppDestination.SEARCH
                        },
                        onOpenSearchTafsir = {
                            searchInitialTab = 2
                            focusSearchNonce++
                            activeDestination = AppDestination.SEARCH
                        },
                        onOpenVoiceSearchResult = { spoken ->
                            viewModel.updateSearchQuery(spoken)
                            searchInitialTab = 0
                            activeDestination = AppDestination.SEARCH
                        },
                        onOpenBookmarks = {
                            favoritesInitialTab = 0
                            activeDestination = AppDestination.FAVORITES
                        },
                        onOpenFavorites = {
                            favoritesInitialTab = 0
                            activeDestination = AppDestination.FAVORITES
                        },
                        onOpenNotes = {
                            favoritesInitialTab = 2
                            activeDestination = AppDestination.FAVORITES
                        }
                    )
                }
            }
        }
    }

    if (adhanPlaybackState.isPlaying || adhanPlaybackState.startedAtMillis > 0L) {
        AdhanFullScreenOverlay(
            playbackState = adhanPlaybackState,
            onVolumeChange = { vol -> muezzinViewModel.setAdhanVolume(vol) },
            onStop = {
                MuezzinAdhanPlayer.stopAdhan()
                MuezzinAdhanService.stopSafely(context)
            },
            onDismiss = {
                MuezzinAdhanPlayer.dismissOverlay()
                MuezzinAdhanService.stopSafely(context)
            },
            onOpenAdhkar = {
                MuezzinAdhanPlayer.dismissOverlay()
                MuezzinAdhanService.stopSafely(context)
                lastNonOverlayDestination = activeDestination
                activeDestination = AppDestination.ADHKAR
            },
            onOpenDuas = {
                MuezzinAdhanPlayer.dismissOverlay()
                MuezzinAdhanService.stopSafely(context)
                lastNonOverlayDestination = activeDestination
                activeDestination = AppDestination.DUAS
            }
        )
    }
}
