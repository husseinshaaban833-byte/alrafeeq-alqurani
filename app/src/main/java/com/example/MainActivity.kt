package com.example

import android.os.Bundle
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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.audio.QuranAudioPlayer
import com.example.data.firebase.CloudSyncRepository
import com.example.data.firebase.QuranAiRepository
import com.example.data.firebase.configureAppCheck
import com.example.data.local.UserPreferencesDataStore
import com.example.data.local.db.LocalQuranStoreRepository
import com.example.data.local.db.QuranAppDatabase
import com.example.data.remote.QuranRepository
import com.example.ui.QuranViewModel
import com.example.ui.screens.FavoritesAndNotesScreen
import com.example.ui.screens.FullAudioPlayerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MiniAudioPlayerBar
import com.example.ui.screens.MushafScreen
import com.example.ui.screens.SearchAndIndexScreen
import com.example.ui.screens.ToolSection
import com.example.ui.screens.ToolsHubScreen
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.MutedSandText
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianNavBg
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.QuranCompanionTheme
import com.example.ui.theme.SoftGold
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("الرئيسية", Icons.Filled.Home, Icons.Outlined.Home),
    MUSHAF("المصحف", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    SEARCH("البحث", Icons.Filled.Search, Icons.Outlined.Search),
    FAVORITES("المفضلة", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
    MORE("المزيد", Icons.Filled.MoreHoriz, Icons.Outlined.MoreHoriz)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check with launch intent before UI or ViewModels
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            QuranCompanionTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = ObsidianBg) {
                    AppContent()
                }
            }
        }
    }
}

@Composable
private fun AppContent() {
    val context = LocalContext.current
    val isFirebaseReady = remember(context) { FirebaseApp.getApps(context).isNotEmpty() }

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
                QuranViewModel(
                    localStore = LocalQuranStoreRepository(dao),
                    cloudSync = cloudSync,
                    quranRepository = quranRepo,
                    prefs = UserPreferencesDataStore(app),
                    audioPlayer = QuranAudioPlayer(),
                    aiRepository = QuranAiRepository(context = app, localDao = dao, quranRepository = quranRepo),
                    initialAuthUser = initialUser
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

    QuranCompanionScaffold(
        viewModel = viewModel,
        onAuthChanged = {
            val user = if (isFirebaseReady) runCatching { Firebase.auth.currentUser }.getOrNull() else null
            viewModel.refreshAuthState(user)
        }
    )
}

@Composable
private fun QuranCompanionScaffold(
    viewModel: QuranViewModel,
    onAuthChanged: () -> Unit
) {
    var activeTab by remember { mutableStateOf(MainTab.HOME) }
    var searchInitialTab by remember { mutableIntStateOf(0) }
    var favoritesInitialTab by remember { mutableIntStateOf(0) }
    var toolsInitialSection by remember { mutableStateOf(ToolSection.HUB) }
    var showFullAudioPlayer by remember { mutableStateOf(false) }

    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val zenMode by viewModel.zenMode.collectAsStateWithLifecycle()
    val uiMessage by viewModel.uiMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiMessage) {
        val msg = uiMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    val isExpandedScreen = LocalConfiguration.current.screenWidthDp >= 840
    val hideBottomBar = (activeTab == MainTab.MUSHAF && zenMode)

    if (showFullAudioPlayer) {
        BackHandler {
            showFullAudioPlayer = false
        }
        FullAudioPlayerScreen(
            viewModel = viewModel,
            onClose = { showFullAudioPlayer = false }
        )
        return
    }

    if (activeTab != MainTab.HOME) {
        BackHandler {
            activeTab = MainTab.HOME
        }
    }

    Scaffold(
        containerColor = ObsidianBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (!isExpandedScreen && !hideBottomBar) {
                Column {
                    if (audioState.isPlaying || audioState.isBuffering || audioState.currentPositionMs > 0) {
                        MiniAudioPlayerBar(
                            audioState = audioState,
                            onTogglePlay = { viewModel.audioPlayer.togglePlayPause() },
                            onOpenFullPlayer = { showFullAudioPlayer = true }
                        )
                    }
                    NavigationBar(
                        containerColor = ObsidianNavBg,
                        tonalElevation = 0.dp
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (tab == MainTab.MORE) toolsInitialSection = ToolSection.HUB
                                    if (tab == MainTab.SEARCH) searchInitialTab = 0
                                    if (tab == MainTab.FAVORITES) favoritesInitialTab = 0
                                    activeTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SoftGold,
                                    selectedTextColor = SoftGold,
                                    indicatorColor = ObsidianSurfaceVariant,
                                    unselectedIconColor = MutedSandText,
                                    unselectedTextColor = MutedSandText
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
                NavigationRail(containerColor = ObsidianNavBg) {
                    MainTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = {
                                if (tab == MainTab.MORE) toolsInitialSection = ToolSection.HUB
                                if (tab == MainTab.SEARCH) searchInitialTab = 0
                                if (tab == MainTab.FAVORITES) favoritesInitialTab = 0
                                activeTab = tab
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = SoftGold,
                                selectedTextColor = SoftGold,
                                indicatorColor = ObsidianSurfaceVariant,
                                unselectedIconColor = MutedSandText,
                                unselectedTextColor = MutedSandText
                            )
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                when (activeTab) {
                    MainTab.HOME -> HomeScreen(
                        viewModel = viewModel,
                        onOpenMushaf = { surah, ayah ->
                            viewModel.loadSurah(surah, ayah)
                            activeTab = MainTab.MUSHAF
                        },
                        onOpenIndex = {
                            searchInitialTab = 0
                            activeTab = MainTab.SEARCH
                        },
                        onOpenPrayerTimes = {
                            toolsInitialSection = ToolSection.PRAYER_QIBLA
                            activeTab = MainTab.MORE
                        },
                        onOpenAdhkar = {
                            toolsInitialSection = ToolSection.ADHKAR
                            activeTab = MainTab.MORE
                        },
                        onOpenKhatmah = {
                            toolsInitialSection = ToolSection.KHATMAH
                            activeTab = MainTab.MORE
                        },
                        onOpenSemanticMood = { query ->
                            viewModel.updateSearchQuery(query)
                            viewModel.runSemanticSearch(query)
                            searchInitialTab = 2
                            activeTab = MainTab.SEARCH
                        },
                        onOpenSettings = {
                            toolsInitialSection = ToolSection.SOURCES_SETTINGS
                            activeTab = MainTab.MORE
                        },
                        onOpenOfflineLibrary = {
                            toolsInitialSection = ToolSection.OFFLINE_LIBRARY
                            activeTab = MainTab.MORE
                        },
                        onOpenReadingLog = {
                            favoritesInitialTab = 1
                            activeTab = MainTab.FAVORITES
                        },
                        onOpenWirdBookmarks = {
                            favoritesInitialTab = 0
                            activeTab = MainTab.FAVORITES
                        }
                    )

                    MainTab.MUSHAF -> MushafScreen(
                        viewModel = viewModel,
                        onOpenIndex = {
                            searchInitialTab = 0
                            activeTab = MainTab.SEARCH
                        },
                        onOpenAudioPlayer = {
                            showFullAudioPlayer = true
                        }
                    )

                    MainTab.SEARCH -> SearchAndIndexScreen(
                        viewModel = viewModel,
                        initialTab = searchInitialTab,
                        onSelectSurahAyah = { surah, ayah ->
                            viewModel.loadSurah(surah, ayah)
                            activeTab = MainTab.MUSHAF
                        },
                        onOpenReadingLog = {
                            favoritesInitialTab = 1
                            activeTab = MainTab.FAVORITES
                        },
                        onOpenBookmarks = {
                            favoritesInitialTab = 0
                            activeTab = MainTab.FAVORITES
                        },
                        onOpenHifzQuiz = {
                            toolsInitialSection = ToolSection.HIFZ_QUIZ
                            activeTab = MainTab.MORE
                        },
                        onOpenKhatmah = {
                            toolsInitialSection = ToolSection.KHATMAH
                            activeTab = MainTab.MORE
                        },
                        onOpenOfflineLibrary = {
                            toolsInitialSection = ToolSection.OFFLINE_LIBRARY
                            activeTab = MainTab.MORE
                        },
                        onOpenSettings = {
                            toolsInitialSection = ToolSection.SOURCES_SETTINGS
                            activeTab = MainTab.MORE
                        }
                    )

                    MainTab.FAVORITES -> FavoritesAndNotesScreen(
                        viewModel = viewModel,
                        initialTab = favoritesInitialTab,
                        onOpenSurahAyah = { surah, ayah ->
                            viewModel.loadSurah(surah, ayah)
                            activeTab = MainTab.MUSHAF
                        }
                    )

                    MainTab.MORE -> ToolsHubScreen(
                        viewModel = viewModel,
                        initialSection = toolsInitialSection,
                        onOpenSurahAyah = { surah, ayah ->
                            viewModel.loadSurah(surah, ayah)
                            activeTab = MainTab.MUSHAF
                        },
                        onSignedOut = onAuthChanged
                    )
                }
            }
        }
    }
}
