package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.audio.AudioDownloadManager
import com.example.data.audio.AudioDownloadUiState
import com.example.data.audio.DownloadedReciterAudioSummary
import com.example.data.audio.QuranAudioPlayer
import com.example.data.firebase.AiUiState
import com.example.data.firebase.CloudSyncRepository
import com.example.data.firebase.HifzQuizResponse
import com.example.data.firebase.QuranAiRepository
import com.example.data.firebase.SemanticVerseResponse
import com.example.data.local.OfflineQuranData
import com.example.data.local.QuranCatalog
import com.example.data.local.SettingsRepository
import com.example.data.local.UserPreferencesDataStore
import com.example.data.local.db.LocalQuranStoreRepository
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.AppThemePreset
import com.example.data.model.AsrMadhabChoice
import com.example.data.model.AudioPlaybackState
import com.example.data.model.AudioRepeatUnit
import com.example.data.model.AudioStorageMode
import com.example.data.model.Ayah
import com.example.data.model.AyahNote
import com.example.data.model.BookmarkColorTag
import com.example.data.model.BookmarkType
import com.example.data.model.BrowseMode
import com.example.data.model.CardCornerStyle
import com.example.data.model.CityLocation
import com.example.data.model.DisplayDensity
import com.example.data.model.FavoriteAyah
import com.example.data.model.LastReadBehavior
import com.example.data.model.MuezzinChoice
import com.example.data.model.PrayerCalculationMethod
import com.example.data.model.PrayerTimesResult
import com.example.data.model.QuranTextAlign
import com.example.data.model.ReaderTheme
import com.example.data.model.ReadingDisplayMode
import com.example.data.model.ReadingProgress
import com.example.data.model.ReadingSession
import com.example.data.model.ActiveReadingSession
import com.example.data.model.ArabicFontChoice
import com.example.data.model.ArabicFontWeightChoice
import com.example.data.model.IslamicFrameStyle
import com.example.data.model.RecitationBgStyle
import com.example.data.model.Reciter
import com.example.data.model.RepeatMode
import com.example.data.model.SearchResultItem
import com.example.data.model.SurahDetail
import com.example.data.model.SurahLoadMode
import com.example.data.model.TafsirSourceEdition
import com.example.data.model.UserProfile
import com.example.data.model.WordMeaningSource
import com.example.data.remote.QuranRepository
import com.example.notifications.PrayerNotificationScheduler
import com.example.ui.theme.ArabicDesignConfig
import com.example.util.LocationHelper
import com.example.util.PrayerTimesCalculator
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs

sealed interface CloudUiState<out T> {
    data object Loading : CloudUiState<Nothing>
    data class Success<T>(val data: T) : CloudUiState<T>
    data class Error(val message: String) : CloudUiState<Nothing>
}

data class OfflineDownloadUiState(
    val isDownloading: Boolean = false,
    val progress: Float = 0f,
    val statusMessage: String = ""
)

@OptIn(ExperimentalCoroutinesApi::class)
class QuranViewModel(
    private val localStore: LocalQuranStoreRepository,
    private val cloudSync: CloudSyncRepository?,
    private val quranRepository: QuranRepository,
    private val prefs: UserPreferencesDataStore,
    private val settingsRepository: SettingsRepository,
    val audioDownloadManager: AudioDownloadManager,
    val audioPlayer: QuranAudioPlayer,
    private val aiRepository: QuranAiRepository,
    initialAuthUser: FirebaseUser? = null,
    private val appContext: Context? = null
) : ViewModel() {

    private val _authUser = MutableStateFlow<FirebaseUser?>(initialAuthUser)
    val authUser: StateFlow<FirebaseUser?> = _authUser.asStateFlow()

    val isCloudSignedIn: StateFlow<Boolean> = _authUser
        .map { it != null }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), initialAuthUser != null)

    val userProfileState: StateFlow<CloudUiState<UserProfile?>> =
        _authUser.flatMapLatest { user ->
            if (user == null || cloudSync == null) {
                combine(prefs.readerTheme, prefs.fontSizeSp) { theme, fontSize ->
                    CloudUiState.Success(
                        UserProfile(
                            userId = "local_offline",
                            displayName = "الوضع المحلي (أوفلاين)",
                            email = "",
                            khatmahTargetDays = 30L,
                            preferredReciterId = "ar.alafasy",
                            readerTheme = theme.name,
                            fontSizeSp = fontSize.toLong()
                        )
                    ) as CloudUiState<UserProfile?>
                }
            } else {
                cloudSync.observeUserProfile(user.uid)
                    .map<UserProfile?, CloudUiState<UserProfile?>> { CloudUiState.Success(it) }
                    .catch { err -> emitCloudError("profile", err) }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)

    val readingProgressState: StateFlow<CloudUiState<ReadingProgress?>> =
        _authUser.flatMapLatest { user ->
            if (user == null || cloudSync == null) {
                localStore.observeReadingProgress()
                    .map<ReadingProgress, CloudUiState<ReadingProgress?>> { CloudUiState.Success(it) }
            } else {
                cloudSync.observeReadingProgress(user.uid)
                    .map<ReadingProgress?, CloudUiState<ReadingProgress?>> { CloudUiState.Success(it) }
                    .catch {
                        // Fall back cleanly to local Room store if network/cloud fails
                        localStore.observeReadingProgress().collect { local ->
                            emit(CloudUiState.Success(local))
                        }
                    }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)

    val favoritesState: StateFlow<CloudUiState<List<FavoriteAyah>>> =
        _authUser.flatMapLatest { user ->
            if (user == null || cloudSync == null) {
                localStore.observeFavorites()
                    .map<List<FavoriteAyah>, CloudUiState<List<FavoriteAyah>>> { CloudUiState.Success(it) }
            } else {
                cloudSync.observeFavorites(user.uid)
                    .map<List<FavoriteAyah>, CloudUiState<List<FavoriteAyah>>> { CloudUiState.Success(it) }
                    .catch {
                        localStore.observeFavorites().collect { local ->
                            emit(CloudUiState.Success(local))
                        }
                    }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)

    val notesState: StateFlow<CloudUiState<List<AyahNote>>> =
        _authUser.flatMapLatest { user ->
            if (user == null || cloudSync == null) {
                localStore.observeNotes()
                    .map<List<AyahNote>, CloudUiState<List<AyahNote>>> { CloudUiState.Success(it) }
            } else {
                cloudSync.observeNotes(user.uid)
                    .map<List<AyahNote>, CloudUiState<List<AyahNote>>> { CloudUiState.Success(it) }
                    .catch {
                        localStore.observeNotes().collect { local ->
                            emit(CloudUiState.Success(local))
                        }
                    }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), CloudUiState.Loading)

    val offlineCachedSurahCount: StateFlow<Int> = quranRepository.observeCachedSurahCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 7)

    val offlineCachedSurahs: StateFlow<Set<Int>> = quranRepository.observeCachedSurahNumbers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), setOf(1, 97, 103, 108, 112, 113, 114))

    private val _offlineDownloadState = MutableStateFlow(OfflineDownloadUiState())
    val offlineDownloadState: StateFlow<OfflineDownloadUiState> = _offlineDownloadState.asStateFlow()

    val appSettings: StateFlow<AppSettings> = settingsRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppSettings())

    private val _audioDownloadState = MutableStateFlow(AudioDownloadUiState())
    val audioDownloadState: StateFlow<AudioDownloadUiState> = _audioDownloadState.asStateFlow()

    private val _downloadedAudioSummaries = MutableStateFlow<List<DownloadedReciterAudioSummary>>(emptyList())
    val downloadedAudioSummaries: StateFlow<List<DownloadedReciterAudioSummary>> = _downloadedAudioSummaries.asStateFlow()

    private val _tafsirDownloadState = MutableStateFlow(OfflineDownloadUiState())
    val tafsirDownloadState: StateFlow<OfflineDownloadUiState> = _tafsirDownloadState.asStateFlow()

    private val _activeEditionTextMap = MutableStateFlow<Map<String, String>>(emptyMap())
    val activeEditionTextMap: StateFlow<Map<String, String>> = _activeEditionTextMap.asStateFlow()

    private val _lastBackupJsonPreview = MutableStateFlow<String?>(null)
    val lastBackupJsonPreview: StateFlow<String?> = _lastBackupJsonPreview.asStateFlow()

    private val _lastReadResumePrompt = MutableStateFlow<ReadingProgress?>(null)
    val lastReadResumePrompt: StateFlow<ReadingProgress?> = _lastReadResumePrompt.asStateFlow()

    fun dismissLastReadPrompt() {
        _lastReadResumePrompt.value = null
    }

    fun resumeFromLastReading(progress: ReadingProgress) {
        _lastReadResumePrompt.value = null
        loadSurah(progress.lastSurahNumber.toInt(), progress.lastAyahNumber.toInt())
        _uiMessage.value = "متابعة القراءة من آخر موضع"
    }

    fun startNewReadingFromBeginning() {
        _lastReadResumePrompt.value = null
        viewModelScope.launch {
            val current = localStore.getReadingProgressSnapshot()
            localStore.updateReadingProgress(
                surahNumber = 1,
                surahName = "الفاتحة",
                ayahNumber = 1,
                pageNumber = 1,
                khatmahTargetDays = current.khatmahTargetDays.toInt(),
                pagesReadToday = current.pagesReadToday.toInt(),
                totalPagesRead = current.totalPagesRead.toInt(),
                streakCount = current.streakCount.toInt().coerceAtLeast(1)
            )
            if (_authUser.value != null) {
                cloudSync?.updateReadingProgress(
                    surahNumber = 1,
                    surahName = "الفاتحة",
                    ayahNumber = 1,
                    pageNumber = 1,
                    khatmahTargetDays = current.khatmahTargetDays.toInt(),
                    pagesReadToday = current.pagesReadToday.toInt(),
                    totalPagesRead = current.totalPagesRead.toInt(),
                    streakCount = current.streakCount.toInt().coerceAtLeast(1)
                )
            }
        }
        loadSurah(1, 1)
    }

    val readerTheme: StateFlow<ReaderTheme> = appSettings.map { it.readerTheme }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ReaderTheme.AUTO_BY_THEME)
    val customBgColorArgb: StateFlow<Long> = appSettings.map { it.customBgColorArgb }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0xFF152927L)
    val arabicFont: StateFlow<ArabicFontChoice> = appSettings.map { it.arabicFont }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ArabicFontChoice.AMIRI_QURAN)
    val arabicFontWeight: StateFlow<ArabicFontWeightChoice> = appSettings.map { it.arabicFontWeight }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ArabicFontWeightChoice.BOLD)
    val frameStyle: StateFlow<IslamicFrameStyle> = appSettings.map { it.frameStyle }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), IslamicFrameStyle.MADINAH_MUSHAF)
    val displayMode: StateFlow<ReadingDisplayMode> = appSettings.map {
        if (it.browseMode == BrowseMode.PAGE_BY_PAGE) ReadingDisplayMode.MUSHAF_PAGE else ReadingDisplayMode.FLOW_LIST
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ReadingDisplayMode.FLOW_LIST)
    val fontSizeSp: StateFlow<Int> = appSettings.map { it.fontSizeSp }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 24)
    val showTajweed: StateFlow<Boolean> = appSettings.map { it.showTajweed }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)
    val showTranslation: StateFlow<Boolean> = appSettings.map { it.showTafsirUnderAyah }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)
    val keepScreenOn: StateFlow<Boolean> = appSettings.map { it.keepScreenOn }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    val arabicDesignConfig: StateFlow<ArabicDesignConfig> = appSettings.map { s ->
        ArabicDesignConfig(
            fontChoice = s.arabicFont,
            fontWeight = s.arabicFontWeight,
            fontSizeSp = s.fontSizeSp,
            readerTheme = s.readerTheme,
            customBgColorArgb = s.customBgColorArgb,
            frameStyle = s.frameStyle
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ArabicDesignConfig())

    val tasbihCount: StateFlow<Int> = prefs.tasbihCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)
    val tasbihTotal: StateFlow<Long> = prefs.tasbihTotal
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0L)
    val tasbihTarget: StateFlow<Int> = prefs.tasbihTarget
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 33)
    val tasbihPhrase: StateFlow<String> = prefs.tasbihPhrase
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), "سبحان الله")

    val audioState: StateFlow<AudioPlaybackState> = audioPlayer.state

    private val _selectedSurahNumber = MutableStateFlow(1)
    val selectedSurahNumber: StateFlow<Int> = _selectedSurahNumber.asStateFlow()

    private val _targetAyahHighlight = MutableStateFlow<Int?>(null)
    val targetAyahHighlight: StateFlow<Int?> = _targetAyahHighlight.asStateFlow()

    private val _currentSurahDetail = MutableStateFlow<SurahDetail?>(null)
    val currentSurahDetail: StateFlow<SurahDetail?> = _currentSurahDetail.asStateFlow()

    private val _isLoadingSurah = MutableStateFlow(false)
    val isLoadingSurah: StateFlow<Boolean> = _isLoadingSurah.asStateFlow()

    private val _zenMode = MutableStateFlow(false)
    val zenMode: StateFlow<Boolean> = _zenMode.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<SearchResultItem>>(emptyList())
    val searchResults: StateFlow<List<SearchResultItem>> = _searchResults.asStateFlow()

    private val _semanticSearchState = MutableStateFlow<AiUiState<SemanticVerseResponse>>(AiUiState.Idle)
    val semanticSearchState: StateFlow<AiUiState<SemanticVerseResponse>> = _semanticSearchState.asStateFlow()

    private val _tadabburState = MutableStateFlow<AiUiState<String>>(AiUiState.Idle)
    val tadabburState: StateFlow<AiUiState<String>> = _tadabburState.asStateFlow()

    private val _quizState = MutableStateFlow<AiUiState<HifzQuizResponse>>(AiUiState.Idle)
    val quizState: StateFlow<AiUiState<HifzQuizResponse>> = _quizState.asStateFlow()

    private val _selectedCity = MutableStateFlow(QuranCatalog.cities.first())
    val selectedCity: StateFlow<CityLocation> = _selectedCity.asStateFlow()

    private val _prayerTimes = MutableStateFlow(PrayerTimesCalculator.calculate(QuranCatalog.cities.first()))
    val prayerTimes: StateFlow<PrayerTimesResult> = _prayerTimes.asStateFlow()

    val readingSessions: StateFlow<List<ReadingSession>> = localStore.observeReadingSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val dailyWirdBookmarks: StateFlow<List<FavoriteAyah>> = favoritesState
        .map { state ->
            (state as? CloudUiState.Success)?.data
                ?.filter { it.typeEnum() == BookmarkType.WIRD }
                .orEmpty()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val activeWirdBookmark: StateFlow<FavoriteAyah?> = dailyWirdBookmarks
        .map { it.firstOrNull() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    private val _activeReadingSession = MutableStateFlow<ActiveReadingSession?>(null)
    val activeReadingSession: StateFlow<ActiveReadingSession?> = _activeReadingSession.asStateFlow()

    private val _uiMessage = MutableStateFlow<String?>(null)
    val uiMessage: StateFlow<String?> = _uiMessage.asStateFlow()

    val dailyVerse: Ayah = OfflineQuranData.dailyVerses.first()

    private var surahLoadJob: Job? = null
    private var aiJob: Job? = null
    private var semanticJob: Job? = null
    private var quizJob: Job? = null
    private var offlineDownloadJob: Job? = null
    private var audioDownloadJob: Job? = null
    private var tafsirDownloadJob: Job? = null
    private var sessionTickerJob: Job? = null
    private var lastAppliedAudioReciterId: String? = null
    private var lastAppliedSpeed: Float? = null
    private var lastAppliedAutoPlay: Boolean? = null

    private var autoSaveDebounceJob: Job? = null
    private var lastAutoSavedPositionKey: String? = null
    private var lastAutoSavedCloudKey: String? = null
    private var lastAutoSavedCloudTimeMillis: Long = 0L

    init {
        viewModelScope.launch {
            localStore.ensureInitialized()
            quranRepository.seedBundledOfflineIfNeeded()
            refreshDownloadedAudio()
            val initialSettings = settingsRepository.settingsFlow.first()
            val initialProgress = localStore.getReadingProgressSnapshot()
            val hasSavedPosition = initialProgress.lastSurahNumber > 1L ||
                initialProgress.lastAyahNumber > 1L ||
                initialProgress.lastPageNumber > 1L ||
                initialProgress.lastReadTimeMillis > 0L
            when (initialSettings.lastReadBehavior) {
                LastReadBehavior.AUTO_RESUME -> {
                    if (hasSavedPosition) {
                        loadSurah(
                            initialProgress.lastSurahNumber.toInt(),
                            initialProgress.lastAyahNumber.toInt()
                        )
                        _uiMessage.value = "متابعة القراءة من آخر موضع"
                    } else {
                        loadSurah(1)
                    }
                }
                LastReadBehavior.ASK_ON_OPEN -> {
                    loadSurah(1)
                    if (hasSavedPosition) {
                        _lastReadResumePrompt.value = initialProgress
                    }
                }
                LastReadBehavior.START_FATIHA -> {
                    loadSurah(1)
                }
            }
        }
        viewModelScope.launch {
            _authUser.value?.let {
                syncLocalDataToCloud()
            }
        }
        viewModelScope.launch {
            settingsRepository.settingsFlow.collectLatest { s ->
                val city = CityLocation(
                    nameArabic = s.savedLocationName,
                    countryArabic = s.savedCountryName,
                    latitude = s.savedLatitude,
                    longitude = s.savedLongitude,
                    timeZoneOffsetHours = PrayerTimesCalculator.resolveEffectiveTimeZoneOffsetHours(
                        CityLocation(s.savedLocationName, s.savedCountryName, s.savedLatitude, s.savedLongitude, 2.0, s.savedTimeZoneId)
                    ),
                    timeZoneId = s.savedTimeZoneId
                )
                _selectedCity.value = city
                _prayerTimes.value = PrayerTimesCalculator.calculate(city, s)
                appContext?.let { ctx ->
                    PrayerNotificationScheduler.rescheduleAll(ctx, city, s)
                }

                if (lastAppliedAudioReciterId != s.preferredReciterId) {
                    lastAppliedAudioReciterId = s.preferredReciterId
                    val reciter = QuranCatalog.reciters.firstOrNull { it.id == s.preferredReciterId }
                        ?: QuranCatalog.reciters.first()
                    audioPlayer.setReciter(reciter)
                }
                if (lastAppliedSpeed != s.playbackSpeed) {
                    lastAppliedSpeed = s.playbackSpeed
                    audioPlayer.setSpeed(s.playbackSpeed)
                }
                if (lastAppliedAutoPlay != s.autoPlayNext) {
                    lastAppliedAutoPlay = s.autoPlayNext
                    audioPlayer.setAutoPlayNext(s.autoPlayNext)
                }
            }
        }
        // Live 1-second prayer countdown & current-prayer ticker
        viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val city = _selectedCity.value
                val s = appSettings.value
                _prayerTimes.value = PrayerTimesCalculator.calculate(city, s)
            }
        }
        // Automatic travel/location refresh on app startup if permitted and autoUpdateLocation is enabled
        viewModelScope.launch {
            val s = settingsRepository.settingsFlow.first()
            val ctx = appContext
            if (ctx != null && s.autoUpdateLocation && LocationHelper.hasLocationPermission(ctx)) {
                val latest = LocationHelper.fetchBestCurrentLocation(ctx)
                if (latest != null && LocationHelper.hasTraveledSignificantly(
                        s.savedLatitude,
                        s.savedLongitude,
                        latest.latitude,
                        latest.longitude
                    )
                ) {
                    settingsRepository.saveLocation(latest, usingGps = true)
                    _uiMessage.value = "تم تحديث مواقيت الصلاة تلقائياً لموقعك الجديد: ${latest.formattedDisplay()}"
                }
            }
        }
        viewModelScope.launch {
            settingsRepository.settingsFlow
                .map { it.selectedTafsirEdition }
                .distinctUntilChanged()
                .collectLatest { edition ->
                    val map = withContext(Dispatchers.IO) {
                        quranRepository.loadDownloadedEditionMap(edition.editionId)
                    }
                    _activeEditionTextMap.value = map
                }
        }
    }

    fun refreshAuthState(user: FirebaseUser? = runCatching { Firebase.auth.currentUser }.getOrNull()) {
        _authUser.value = user
        if (user != null && cloudSync != null) {
            viewModelScope.launch {
                syncLocalDataToCloud()
                _uiMessage.value = "تم تسجيل الدخول ومزامنة البيانات مع حسابك في Google"
            }
        }
    }

    fun syncLocalDataToCloud() {
        val user = _authUser.value ?: return
        val syncRepo = cloudSync ?: return
        viewModelScope.launch {
            val localProg = localStore.getReadingProgressSnapshot()
            syncRepo.ensureUserInitialized(
                displayName = user.displayName.orEmpty(),
                email = user.email.orEmpty(),
                seedProgress = localProg
            )
            val bundle = syncRepo.fetchUserRestoreBundle().getOrNull()

            // Restore or push Last Reading Position based on newest valid activity
            val cloudProg = bundle?.progress
            val localUntouched = localProg.lastSurahNumber <= 1L &&
                localProg.lastAyahNumber <= 1L &&
                localProg.lastPageNumber <= 1L &&
                localProg.lastReadTimeMillis <= 0L
            val cloudTime = cloudProg?.effectiveLastReadTimeMillis() ?: 0L
            val localTime = localProg.effectiveLastReadTimeMillis()

            if (cloudProg != null && (localUntouched || cloudTime > localTime)) {
                localStore.restoreCloudReadingProgress(cloudProg)
            } else {
                syncRepo.updateReadingProgress(
                    surahNumber = localProg.lastSurahNumber.toInt(),
                    surahName = localProg.lastSurahName,
                    ayahNumber = localProg.lastAyahNumber.toInt(),
                    pageNumber = localProg.lastPageNumber.toInt(),
                    khatmahTargetDays = localProg.khatmahTargetDays.toInt(),
                    pagesReadToday = localProg.pagesReadToday.toInt(),
                    totalPagesRead = localProg.totalPagesRead.toInt(),
                    streakCount = localProg.streakCount.toInt()
                )
            }

            // Merge Bookmarks bidirectionally without duplicating
            val cloudFavs = bundle?.favorites.orEmpty()
            val localFavs = localStore.getFavoritesSnapshot()
            val cloudFavMap = cloudFavs.associateBy { it.id }
            val localFavMap = localFavs.associateBy { it.id }

            cloudFavs.forEach { cloudFav ->
                val localMatch = localFavMap[cloudFav.id]
                val cloudFavTime = cloudFav.updatedAt?.toDate()?.time ?: cloudFav.effectiveCreatedAtMillis()
                if (localMatch == null || cloudFavTime >= localMatch.updatedAtMillis) {
                    localStore.upsertSyncedFavorite(cloudFav)
                }
            }
            localFavs.forEach { fav ->
                val cloudMatch = cloudFavMap[fav.id]
                val cloudFavTime = cloudMatch?.updatedAt?.toDate()?.time ?: cloudMatch?.effectiveCreatedAtMillis() ?: 0L
                if (cloudMatch == null || fav.updatedAtMillis > cloudFavTime) {
                    val color = fav.colorTagEnum()
                    syncRepo.saveFavorite(
                        surahNumber = fav.surahNumber.toInt(),
                        surahName = fav.surahName,
                        ayahNumber = fav.ayahNumber.toInt(),
                        pageNumber = fav.pageNumber.toInt(),
                        ayahText = fav.ayahText,
                        bookmarkType = color.mappedType,
                        favoriteId = fav.id,
                        note = fav.note,
                        colorTag = color,
                        pageLevel = fav.pageLevel
                    )
                }
            }

            // Merge Notes without duplicating identical entries
            val cloudNotes = bundle?.notes.orEmpty()
            val localNotes = localStore.getNotesSnapshot()
            val cloudNoteKeys = cloudNotes.map { "${it.surahNumber}_${it.ayahNumber}_${it.noteText.trim()}" }.toSet()
            val localNoteKeys = localNotes.map { "${it.surahNumber}_${it.ayahNumber}_${it.noteText.trim()}" }.toSet()

            cloudNotes.forEach { note ->
                val key = "${note.surahNumber}_${note.ayahNumber}_${note.noteText.trim()}"
                if (key !in localNoteKeys) {
                    localStore.upsertSyncedNote(note)
                }
            }
            localNotes.forEach { note ->
                val key = "${note.surahNumber}_${note.ayahNumber}_${note.noteText.trim()}"
                if (key !in cloudNoteKeys) {
                    syncRepo.saveNote(
                        surahNumber = note.surahNumber.toInt(),
                        surahName = note.surahName,
                        ayahNumber = note.ayahNumber.toInt(),
                        ayahText = note.ayahText,
                        noteText = note.noteText,
                        tag = note.tag
                    )
                }
            }
        }
    }

    fun clearMessage() {
        _uiMessage.value = null
    }

    fun loadSurah(surahNumber: Int, focusAyah: Int? = null) {
        val safeSurah = surahNumber.coerceIn(1, 114)
        _selectedSurahNumber.value = safeSurah
        _targetAyahHighlight.value = focusAyah
        surahLoadJob?.cancel()
        surahLoadJob = viewModelScope.launch {
            _isLoadingSurah.value = true
            val detail = quranRepository.getSurah(safeSurah)
            _currentSurahDetail.value = detail
            _isLoadingSurah.value = false
        }
    }

    fun downloadFullQuranOffline() {
        if (_offlineDownloadState.value.isDownloading) return
        offlineDownloadJob = viewModelScope.launch {
            _offlineDownloadState.value = OfflineDownloadUiState(
                isDownloading = true,
                progress = 0.05f,
                statusMessage = "جاري بدء تحميل المصحف الشريف كاملاً للعمل أوفلاين..."
            )
            val res = quranRepository.downloadFullQuranOffline { msg, pct ->
                _offlineDownloadState.value = OfflineDownloadUiState(
                    isDownloading = pct < 1.0f,
                    progress = pct,
                    statusMessage = msg
                )
            }
            res.onSuccess { count ->
                _offlineDownloadState.value = OfflineDownloadUiState(
                    isDownloading = false,
                    progress = 1f,
                    statusMessage = "تم حفظ $count آية للعمل بدون إنترنت"
                )
                _uiMessage.value = "اكتمل تحميل المصحف والتفسير الميسر بالكامل للعمل أوفلاين"
                loadSurah(_selectedSurahNumber.value, _targetAyahHighlight.value)
            }.onFailure { err ->
                _offlineDownloadState.value = OfflineDownloadUiState(
                    isDownloading = false,
                    progress = 0f,
                    statusMessage = "تعذر التحميل الآن: تأكد من الاتصال بالإنترنت للمرة الأولى فقط"
                )
                Log.w("QuranVM", "Offline download failed", err)
                _uiMessage.value = "يرجى الاتصال بالإنترنت لإتمام تحميل حزمة الأوفلاين"
            }
        }
    }

    fun downloadJuzAmmaOffline() {
        if (_offlineDownloadState.value.isDownloading) return
        offlineDownloadJob = viewModelScope.launch {
            val juzAmmaSurahs = (78..114).toList()
            _offlineDownloadState.value = OfflineDownloadUiState(
                isDownloading = true,
                progress = 0.05f,
                statusMessage = "جاري تحميل جزء عم (37 سورة) للعمل أوفلاين..."
            )
            val res = quranRepository.downloadSurahsOffline(juzAmmaSurahs) { done, total, name ->
                val pct = if (total == 0) 1f else done.toFloat() / total.toFloat()
                _offlineDownloadState.value = OfflineDownloadUiState(
                    isDownloading = done < total,
                    progress = pct,
                    statusMessage = "تم تحميل سورة $name ($done / $total)"
                )
            }
            res.onSuccess {
                _offlineDownloadState.value = OfflineDownloadUiState(
                    isDownloading = false,
                    progress = 1f,
                    statusMessage = "تم حفظ جزء عم كاملاً للعمل أوفلاين"
                )
                _uiMessage.value = "تم تحميل جزء عم بنجاح للاستخدام بدون إنترنت"
                if (_currentSurahDetail.value?.ayahs.isNullOrEmpty()) {
                    loadSurah(_selectedSurahNumber.value, _targetAyahHighlight.value)
                }
            }.onFailure {
                _offlineDownloadState.value = OfflineDownloadUiState(
                    isDownloading = false,
                    progress = 0f,
                    statusMessage = "تعذر تحميل جزء عم بدون اتصال بالإنترنت"
                )
                _uiMessage.value = "يرجى توفر اتصال بالإنترنت لتحميل السور"
            }
        }
    }

    fun saveReadingPosition(ayah: Ayah) {
        viewModelScope.launch {
            persistReadingPositionInternal(ayah = ayah, incrementPageStats = true, syncCloudImmediately = true)
            _uiMessage.value = "تم حفظ موضع القراءة: سورة ${ayah.surahName} - آية ${ayah.numberInSurah}"
        }
    }

    private suspend fun persistReadingPositionInternal(
        ayah: Ayah,
        incrementPageStats: Boolean,
        syncCloudImmediately: Boolean
    ) {
        val posKey = "${ayah.surahNumber}_${ayah.numberInSurah}_${ayah.page}"
        val previous = localStore.getReadingProgressSnapshot()
        val pageChanged = previous.lastPageNumber.toInt() != ayah.page
        val positionChanged = posKey != lastAutoSavedPositionKey ||
            previous.lastSurahNumber.toInt() != ayah.surahNumber ||
            previous.lastAyahNumber.toInt() != ayah.numberInSurah ||
            previous.lastPageNumber.toInt() != ayah.page

        if (!positionChanged && !incrementPageStats) {
            return
        }
        lastAutoSavedPositionKey = posKey

        val targetDays = previous.khatmahTargetDays.toInt().coerceIn(1, 365)
        val delta = if (incrementPageStats || pageChanged) 1 else 0
        val newToday = (previous.pagesReadToday.toInt() + delta).coerceIn(0, 604)
        val newTotal = (previous.totalPagesRead.toInt() + delta).coerceAtLeast(0)
        val streak = previous.streakCount.toInt().coerceAtLeast(1)

        localStore.updateReadingProgress(
            surahNumber = ayah.surahNumber,
            surahName = ayah.surahName,
            ayahNumber = ayah.numberInSurah,
            pageNumber = ayah.page,
            khatmahTargetDays = targetDays,
            pagesReadToday = newToday,
            totalPagesRead = newTotal,
            streakCount = streak
        )

        val now = System.currentTimeMillis()
        val shouldSyncCloud = _authUser.value != null && cloudSync != null && (
            syncCloudImmediately ||
                posKey != lastAutoSavedCloudKey && (now - lastAutoSavedCloudTimeMillis >= 4500L)
            )
        if (shouldSyncCloud) {
            lastAutoSavedCloudKey = posKey
            lastAutoSavedCloudTimeMillis = now
            cloudSync?.updateReadingProgress(
                surahNumber = ayah.surahNumber,
                surahName = ayah.surahName,
                ayahNumber = ayah.numberInSurah,
                pageNumber = ayah.page,
                khatmahTargetDays = targetDays,
                pagesReadToday = newToday,
                totalPagesRead = newTotal,
                streakCount = streak
            )
        }
    }

    fun updateKhatmahTargetDays(days: Int) {
        viewModelScope.launch {
            val clamped = days.coerceIn(1, 365)
            val current = (readingProgressState.value as? CloudUiState.Success)?.data
            val surahNum = (current?.lastSurahNumber ?: 1L).toInt()
            val surahName = current?.lastSurahName ?: "الفاتحة"
            val ayahNum = (current?.lastAyahNumber ?: 1L).toInt()
            val pageNum = (current?.lastPageNumber ?: 1L).toInt()
            val pagesToday = (current?.pagesReadToday ?: 0L).toInt()
            val totalPages = (current?.totalPagesRead ?: 0L).toInt()
            val streak = (current?.streakCount ?: 1L).toInt()

            localStore.updateReadingProgress(
                surahNumber = surahNum,
                surahName = surahName,
                ayahNumber = ayahNum,
                pageNumber = pageNum,
                khatmahTargetDays = clamped,
                pagesReadToday = pagesToday,
                totalPagesRead = totalPages,
                streakCount = streak
            )

            if (_authUser.value != null) {
                cloudSync?.updateUserPreferences(khatmahTargetDays = clamped)
                cloudSync?.updateReadingProgress(
                    surahNumber = surahNum,
                    surahName = surahName,
                    ayahNumber = ayahNum,
                    pageNumber = pageNum,
                    khatmahTargetDays = clamped,
                    pagesReadToday = pagesToday,
                    totalPagesRead = totalPages,
                    streakCount = streak
                )
            }
            _uiMessage.value = "تم ضبط خطة الختمة الذكية على $clamped يوماً"
        }
    }

    fun saveOrUpdateBookmark(
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        pageNumber: Int,
        ayahText: String,
        colorTag: BookmarkColorTag,
        note: String,
        pageLevel: Boolean = false,
        existingId: String? = null
    ) {
        viewModelScope.launch {
            val result = localStore.saveBookmark(
                surahNumber = surahNumber,
                surahName = surahName,
                ayahNumber = ayahNumber,
                pageNumber = pageNumber,
                ayahText = ayahText,
                colorTag = colorTag,
                note = note,
                pageLevel = pageLevel,
                existingId = existingId
            )
            if (result.isDuplicateSkipped) {
                _uiMessage.value = "هذه الإشارة المرجعية محفوظة بالفعل بنفس الملاحظة"
                return@launch
            }
            if (_authUser.value != null) {
                cloudSync?.saveFavorite(
                    surahNumber = surahNumber,
                    surahName = surahName,
                    ayahNumber = ayahNumber,
                    pageNumber = pageNumber,
                    ayahText = ayahText,
                    bookmarkType = colorTag.mappedType,
                    favoriteId = result.id,
                    note = note,
                    colorTag = colorTag,
                    pageLevel = pageLevel
                )
            }
            _uiMessage.value = "✅ تم حفظ الإشارة المرجعية بنجاح"
        }
    }

    fun saveBookmark(ayah: Ayah, type: BookmarkType) {
        saveOrUpdateBookmark(
            surahNumber = ayah.surahNumber,
            surahName = ayah.surahName,
            ayahNumber = ayah.numberInSurah,
            pageNumber = ayah.page,
            ayahText = ayah.textUthmani,
            colorTag = BookmarkColorTag.fromBookmarkType(type),
            note = "",
            pageLevel = false,
            existingId = null
        )
    }

    fun deleteFavorite(favoriteId: String) {
        viewModelScope.launch {
            localStore.deleteFavorite(favoriteId)
            if (_authUser.value != null) {
                cloudSync?.deleteFavorite(favoriteId)
            }
            _uiMessage.value = "تم حذف الإشارة المرجعية"
        }
    }

    fun startReadingSession(initialAyah: Ayah) {
        val current = _activeReadingSession.value
        if (current != null) {
            _activeReadingSession.value = current.copy(lastAyah = initialAyah)
            viewModelScope.launch {
                persistReadingPositionInternal(ayah = initialAyah, incrementPageStats = false, syncCloudImmediately = false)
            }
            return
        }
        val startedAt = System.currentTimeMillis()
        _activeReadingSession.value = ActiveReadingSession(
            startedAtMillis = startedAt,
            startAyah = initialAyah,
            lastAyah = initialAyah,
            elapsedSeconds = 0L
        )
        viewModelScope.launch {
            persistReadingPositionInternal(ayah = initialAyah, incrementPageStats = false, syncCloudImmediately = false)
        }
        sessionTickerJob?.cancel()
        sessionTickerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val active = _activeReadingSession.value ?: break
                val elapsed = ((System.currentTimeMillis() - active.startedAtMillis) / 1000L).coerceAtLeast(0L)
                _activeReadingSession.value = active.copy(elapsedSeconds = elapsed)
                if (elapsed > 0L && elapsed % 5L == 0L) {
                    persistReadingPositionInternal(
                        ayah = active.lastAyah,
                        incrementPageStats = false,
                        syncCloudImmediately = true
                    )
                }
            }
        }
    }

    fun updateReadingSessionAyah(ayah: Ayah) {
        val current = _activeReadingSession.value
        if (current == null) {
            startReadingSession(ayah)
            return
        }
        val pageOrSurahChanged = current.lastAyah.page != ayah.page || current.lastAyah.surahNumber != ayah.surahNumber
        _activeReadingSession.value = current.copy(lastAyah = ayah)
        autoSaveDebounceJob?.cancel()
        autoSaveDebounceJob = viewModelScope.launch {
            if (!pageOrSurahChanged) {
                delay(450L)
            }
            persistReadingPositionInternal(
                ayah = ayah,
                incrementPageStats = pageOrSurahChanged,
                syncCloudImmediately = pageOrSurahChanged
            )
        }
    }

    fun saveActiveReadingSession(
        minDurationSeconds: Long = 1L,
        showToast: Boolean = true,
        restartAfter: Boolean = false
    ) {
        val active = _activeReadingSession.value ?: return
        sessionTickerJob?.cancel()
        sessionTickerJob = null
        autoSaveDebounceJob?.cancel()
        autoSaveDebounceJob = null
        _activeReadingSession.value = null

        val endedAt = System.currentTimeMillis()
        val durationSec = ((endedAt - active.startedAtMillis) / 1000L).coerceAtLeast(1L)

        if (durationSec >= minDurationSeconds) {
            viewModelScope.launch {
                val startJuz = if (active.startAyah.juz > 0) {
                    active.startAyah.juz
                } else {
                    QuranCatalog.getSurah(active.startAyah.surahNumber).juzNumber
                }
                val endJuz = if (active.lastAyah.juz > 0) {
                    active.lastAyah.juz
                } else {
                    QuranCatalog.getSurah(active.lastAyah.surahNumber).juzNumber
                }
                localStore.saveReadingSession(
                    ReadingSession(
                        startedAtMillis = active.startedAtMillis,
                        endedAtMillis = endedAt,
                        durationSeconds = durationSec,
                        startSurahNumber = active.startAyah.surahNumber,
                        startSurahName = active.startAyah.surahName,
                        startAyahNumber = active.startAyah.numberInSurah,
                        startJuzNumber = startJuz,
                        startPageNumber = active.startAyah.page,
                        startAyahText = active.startAyah.textUthmani,
                        endSurahNumber = active.lastAyah.surahNumber,
                        endSurahName = active.lastAyah.surahName,
                        endAyahNumber = active.lastAyah.numberInSurah,
                        endJuzNumber = endJuz,
                        endPageNumber = active.lastAyah.page,
                        endAyahText = active.lastAyah.textUthmani
                    )
                )

                val pagesDelta = (abs(active.lastAyah.page - active.startAyah.page) + 1).coerceAtLeast(1)
                val currentProgress = localStore.getReadingProgressSnapshot()
                val targetDays = currentProgress.khatmahTargetDays.toInt().coerceIn(1, 365)
                val prevTotal = currentProgress.totalPagesRead.toInt()
                val prevToday = currentProgress.pagesReadToday.toInt()
                val streak = currentProgress.streakCount.toInt().coerceAtLeast(1)

                localStore.updateReadingProgress(
                    surahNumber = active.lastAyah.surahNumber,
                    surahName = active.lastAyah.surahName,
                    ayahNumber = active.lastAyah.numberInSurah,
                    pageNumber = active.lastAyah.page,
                    khatmahTargetDays = targetDays,
                    pagesReadToday = (prevToday + pagesDelta).coerceAtMost(604),
                    totalPagesRead = prevTotal + pagesDelta,
                    streakCount = streak
                )
                if (_authUser.value != null) {
                    cloudSync?.updateReadingProgress(
                        surahNumber = active.lastAyah.surahNumber,
                        surahName = active.lastAyah.surahName,
                        ayahNumber = active.lastAyah.numberInSurah,
                        pageNumber = active.lastAyah.page,
                        khatmahTargetDays = targetDays,
                        pagesReadToday = (prevToday + pagesDelta).coerceAtMost(604),
                        totalPagesRead = prevTotal + pagesDelta,
                        streakCount = streak
                    )
                }

                if (showToast) {
                    _uiMessage.value = "تم حفظ جلسة القراءة في السجل (${PrayerTimesCalculator.formatDurationHms(durationSec)})"
                }
            }
        } else {
            viewModelScope.launch {
                persistReadingPositionInternal(
                    ayah = active.lastAyah,
                    incrementPageStats = false,
                    syncCloudImmediately = true
                )
            }
        }

        if (restartAfter) {
            startReadingSession(active.lastAyah)
        }
    }

    fun markDailyWirdBookmark(ayah: Ayah) {
        viewModelScope.launch {
            val result = localStore.saveBookmark(
                surahNumber = ayah.surahNumber,
                surahName = ayah.surahName,
                ayahNumber = ayah.numberInSurah,
                pageNumber = ayah.page,
                ayahText = ayah.textUthmani,
                colorTag = BookmarkColorTag.RED,
                note = "علامة الورد اليومي",
                pageLevel = false
            )
            if (_authUser.value != null) {
                cloudSync?.saveFavorite(
                    surahNumber = ayah.surahNumber,
                    surahName = ayah.surahName,
                    ayahNumber = ayah.numberInSurah,
                    pageNumber = ayah.page,
                    ayahText = ayah.textUthmani,
                    bookmarkType = BookmarkType.WIRD,
                    favoriteId = result.id,
                    note = "علامة الورد اليومي",
                    colorTag = BookmarkColorTag.RED,
                    pageLevel = false
                )
            }

            val currentProgress = (readingProgressState.value as? CloudUiState.Success)?.data
            val targetDays = (currentProgress?.khatmahTargetDays ?: 30L).toInt()
            val prevTotal = (currentProgress?.totalPagesRead ?: 0L).toInt()
            val prevToday = (currentProgress?.pagesReadToday ?: 0L).toInt()
            val streak = (currentProgress?.streakCount ?: 1L).toInt().coerceAtLeast(1)
            localStore.updateReadingProgress(
                surahNumber = ayah.surahNumber,
                surahName = ayah.surahName,
                ayahNumber = ayah.numberInSurah,
                pageNumber = ayah.page,
                khatmahTargetDays = targetDays,
                pagesReadToday = prevToday.coerceAtLeast(1),
                totalPagesRead = prevTotal.coerceAtLeast(1),
                streakCount = streak
            )
            _uiMessage.value = "تم تعيين علامة الورد اليومي: سورة ${ayah.surahName} - آية ${ayah.numberInSurah}"
        }
    }

    fun deleteReadingSession(sessionId: Long) {
        viewModelScope.launch {
            localStore.deleteReadingSession(sessionId)
            _uiMessage.value = "تم حذف جلسة القراءة"
        }
    }

    fun clearReadingSessions() {
        viewModelScope.launch {
            localStore.clearReadingSessions()
            _uiMessage.value = "تم مسح سجل القراءة"
        }
    }

    fun saveAyahNote(ayah: Ayah, noteText: String, tag: String) {
        viewModelScope.launch {
            val trimmed = noteText.trim()
            if (trimmed.isEmpty() || trimmed.length > 2000) {
                _uiMessage.value = "يرجى كتابة نص الخاطرة بشكل صحيح"
                return@launch
            }
            localStore.saveNote(
                surahNumber = ayah.surahNumber,
                surahName = ayah.surahName,
                ayahNumber = ayah.numberInSurah,
                ayahText = ayah.textUthmani,
                noteText = trimmed,
                tag = tag
            )
            if (_authUser.value != null) {
                cloudSync?.saveNote(
                    surahNumber = ayah.surahNumber,
                    surahName = ayah.surahName,
                    ayahNumber = ayah.numberInSurah,
                    ayahText = ayah.textUthmani,
                    noteText = trimmed,
                    tag = tag
                )
            }
            _uiMessage.value = "تم حفظ الخاطرة في دفتر التدبر"
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            localStore.deleteNote(noteId)
            if (_authUser.value != null) {
                cloudSync?.deleteNote(noteId)
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            _searchResults.value = quranRepository.searchVerses(query)
        }
    }

    suspend fun searchVersesReadOnly(query: String): List<SearchResultItem> =
        quranRepository.searchVerses(query)

    fun runSemanticSearch(query: String) {
        if (query.isBlank()) return
        semanticJob?.cancel()
        semanticJob = viewModelScope.launch {
            aiRepository.findVersesByMoodOrQuery(query).collect { state ->
                _semanticSearchState.value = state
            }
        }
    }

    fun clearSemanticSearch() {
        semanticJob?.cancel()
        _semanticSearchState.value = AiUiState.Idle
    }

    fun requestAyahTadabbur(ayah: Ayah) {
        aiJob?.cancel()
        aiJob = viewModelScope.launch {
            aiRepository.streamAyahTadabbur(ayah).collect { state ->
                _tadabburState.value = state
            }
        }
    }

    fun clearTadabbur() {
        aiJob?.cancel()
        _tadabburState.value = AiUiState.Idle
    }

    fun generateHifzQuiz(surahNumber: Int) {
        val surah = QuranCatalog.getSurah(surahNumber)
        quizJob?.cancel()
        quizJob = viewModelScope.launch {
            aiRepository.generateHifzQuiz(surah.arabicName, surah.number).collect { state ->
                _quizState.value = state
            }
        }
    }

    fun setReaderTheme(theme: ReaderTheme) {
        viewModelScope.launch {
            settingsRepository.setReaderTheme(theme)
            if (_authUser.value != null) {
                cloudSync?.updateUserPreferences(readerTheme = theme)
            }
        }
    }

    fun setCustomBgColor(argbLong: Long) {
        viewModelScope.launch { settingsRepository.setCustomBgColor(argbLong) }
    }

    fun setArabicFont(choice: ArabicFontChoice) {
        viewModelScope.launch { settingsRepository.setArabicFont(choice) }
    }

    fun setArabicFontWeight(weight: ArabicFontWeightChoice) {
        viewModelScope.launch { settingsRepository.setArabicFontWeight(weight) }
    }

    fun setFrameStyle(style: IslamicFrameStyle) {
        viewModelScope.launch { settingsRepository.setFrameStyle(style) }
    }

    fun resetArabicDesignDefaults() {
        viewModelScope.launch {
            prefs.resetArabicDesignDefaults()
            _uiMessage.value = "تمت استعادة التصميم الافتراضي"
        }
    }

    fun setDisplayMode(mode: ReadingDisplayMode) {
        val browse = if (mode == ReadingDisplayMode.MUSHAF_PAGE) BrowseMode.PAGE_BY_PAGE else BrowseMode.CONTINUOUS_SCROLL
        viewModelScope.launch { settingsRepository.setBrowseMode(browse) }
    }

    fun setFontSizeSp(size: Int) {
        viewModelScope.launch {
            settingsRepository.setFontSizeSp(size)
            if (_authUser.value != null) {
                cloudSync?.updateUserPreferences(fontSizeSp = size)
            }
        }
    }

    fun setShowTajweed(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowTajweed(enabled) }
    }

    fun setShowTranslation(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowTafsirUnderAyah(enabled) }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setKeepScreenOn(enabled) }
    }

    // --- Section 1: العرض والمظهر ---
    fun setAppLanguage(language: AppLanguage) { viewModelScope.launch { settingsRepository.setAppLanguage(language) } }
    fun setBrowseMode(mode: BrowseMode) { viewModelScope.launch { settingsRepository.setBrowseMode(mode) } }
    fun setSurahLoadMode(mode: SurahLoadMode) {
        viewModelScope.launch {
            settingsRepository.setSurahLoadMode(mode)
            if (mode == SurahLoadMode.FULL_MEMORY && offlineCachedSurahCount.value < 114) {
                _uiMessage.value = "تم ضبط التحميل الكامل؛ يمكنك تحميل المصحف كاملاً من مكتبة الأوفلاين"
            }
        }
    }
    fun setLastReadBehavior(behavior: LastReadBehavior) { viewModelScope.launch { settingsRepository.setLastReadBehavior(behavior) } }
    fun setDarkMode(enabled: Boolean) { viewModelScope.launch { settingsRepository.setDarkMode(enabled) } }
    fun setShowDecorativeBg(enabled: Boolean) { viewModelScope.launch { settingsRepository.setShowDecorativeBg(enabled) } }
    fun setAppThemePreset(preset: AppThemePreset) { viewModelScope.launch { settingsRepository.setAppThemePreset(preset) } }
    fun setRecitationBgStyle(style: RecitationBgStyle) { viewModelScope.launch { settingsRepository.setRecitationBgStyle(style) } }
    fun setShowAyahNumbers(enabled: Boolean) { viewModelScope.launch { settingsRepository.setShowAyahNumbers(enabled) } }
    fun setShowTashkeel(enabled: Boolean) { viewModelScope.launch { settingsRepository.setShowTashkeel(enabled) } }
    fun setQuranTextAlign(align: QuranTextAlign) { viewModelScope.launch { settingsRepository.setQuranTextAlign(align) } }
    fun setSelectionHighlightColor(argbLong: Long) { viewModelScope.launch { settingsRepository.setSelectionHighlightColor(argbLong) } }
    fun setCardCornerStyle(style: CardCornerStyle) { viewModelScope.launch { settingsRepository.setCardCornerStyle(style) } }
    fun setDisplayDensity(density: DisplayDensity) { viewModelScope.launch { settingsRepository.setDisplayDensity(density) } }

    // --- Section 2: خط القرآن الكريم ---
    fun setQuranTextColor(argbLong: Long) { viewModelScope.launch { settingsRepository.setQuranTextColor(argbLong) } }
    fun setQuranTextBold(bold: Boolean) { viewModelScope.launch { settingsRepository.setQuranTextBold(bold) } }
    fun setShowLetterOutline(enabled: Boolean) { viewModelScope.launch { settingsRepository.setShowLetterOutline(enabled) } }
    fun setLetterOutlineColor(argbLong: Long) { viewModelScope.launch { settingsRepository.setLetterOutlineColor(argbLong) } }

    // --- Section 3: الصوتيات والتلاوة ---
    fun selectReciter(reciter: Reciter) {
        audioPlayer.setReciter(reciter)
        viewModelScope.launch {
            settingsRepository.setPreferredReciterId(reciter.id)
            if (_authUser.value != null) {
                cloudSync?.updateUserPreferences(preferredReciterId = reciter.id)
            }
        }
    }

    fun setAudioStorageMode(mode: AudioStorageMode) {
        viewModelScope.launch {
            settingsRepository.setAudioStorageMode(mode)
            refreshDownloadedAudio()
        }
    }

    fun setWifiOnlyDownload(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setWifiOnlyDownload(enabled) }
    }

    fun setPlaybackSpeed(speed: Float) {
        audioPlayer.setSpeed(speed)
        viewModelScope.launch { settingsRepository.setPlaybackSpeed(speed) }
    }

    fun setAutoPlayNext(enabled: Boolean) {
        audioPlayer.setAutoPlayNext(enabled)
        viewModelScope.launch { settingsRepository.setAutoPlayNext(enabled) }
    }

    fun setAudioRepeatUnit(unit: AudioRepeatUnit) {
        viewModelScope.launch { settingsRepository.setAudioRepeatUnit(unit) }
        if (unit != AudioRepeatUnit.NONE) {
            audioPlayer.setRepeatMode(RepeatMode.SURAH_LOOP, appSettings.value.ayahRepeatCount)
        } else if (!appSettings.value.repeatAyahEnabled) {
            audioPlayer.setRepeatMode(RepeatMode.NONE, appSettings.value.ayahRepeatCount)
        }
    }

    fun setRepeatAyahEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setRepeatAyahEnabled(enabled) }
        val count = appSettings.value.ayahRepeatCount
        audioPlayer.setRepeatMode(
            mode = if (enabled) RepeatMode.SINGLE_AYAH else RepeatMode.NONE,
            repeatCount = count
        )
    }

    fun setAyahRepeatCount(count: Int) {
        val clamped = count.coerceIn(1, 20)
        viewModelScope.launch { settingsRepository.setAyahRepeatCount(clamped) }
        if (appSettings.value.repeatAyahEnabled) {
            audioPlayer.setRepeatMode(RepeatMode.SINGLE_AYAH, clamped)
        }
    }

    fun downloadCurrentReciterAudio(surahNumber: Int = _selectedSurahNumber.value) {
        if (_audioDownloadState.value.isDownloading) return
        val settings = appSettings.value
        if (!audioDownloadManager.isNetworkAvailable()) {
            _uiMessage.value = "يرجى الاتصال بالإنترنت لتحميل ملفات التلاوة"
            return
        }
        if (settings.wifiOnlyDownload && !audioDownloadManager.isWifiConnected()) {
            _uiMessage.value = "التحميل مقيد بشبكة الواي فاي فقط حسب إعداداتك"
            return
        }
        val reciter = QuranCatalog.reciters.firstOrNull { it.id == settings.preferredReciterId }
            ?: QuranCatalog.reciters.first()
        audioDownloadJob = viewModelScope.launch {
            _audioDownloadState.value = AudioDownloadUiState(
                isDownloading = true,
                progress = 0.05f,
                statusMessage = "بدء تحميل تلاوة ${reciter.arabicName}..."
            )
            val res = audioDownloadManager.downloadSurahAudio(
                reciter = reciter,
                surahNumber = surahNumber,
                storageMode = settings.audioStorageMode
            ) { done, total, msg ->
                _audioDownloadState.value = AudioDownloadUiState(
                    isDownloading = done < total,
                    progress = if (total == 0) 1f else done.toFloat() / total.toFloat(),
                    statusMessage = msg
                )
            }
            res.onSuccess { count ->
                _audioDownloadState.value = AudioDownloadUiState(
                    isDownloading = false,
                    progress = 1f,
                    statusMessage = "تم حفظ $count ملف تلاوة للعمل أوفلاين"
                )
                _uiMessage.value = "تم تحميل صوتيات سورة ${QuranCatalog.getSurah(surahNumber).arabicName} للقارئ ${reciter.arabicName}"
                refreshDownloadedAudio()
            }.onFailure { err ->
                _audioDownloadState.value = AudioDownloadUiState(
                    isDownloading = false,
                    progress = 0f,
                    statusMessage = "تعذر تحميل الصوتيات الآن"
                )
                Log.w("QuranVM", "Audio download error", err)
                _uiMessage.value = "فشل تحميل الصوتيات؛ تأكد من اتصال الإنترنت"
            }
        }
    }

    fun refreshDownloadedAudio() {
        viewModelScope.launch {
            _downloadedAudioSummaries.value = audioDownloadManager.scanDownloadedAudio()
        }
    }

    fun deleteReciterAudio(reciterId: String) {
        viewModelScope.launch {
            val count = audioDownloadManager.deleteReciterDownloads(reciterId)
            refreshDownloadedAudio()
            _uiMessage.value = "تم حذف $count ملف تلاوة من الذاكرة"
        }
    }

    fun deleteAllDownloadedAudio() {
        viewModelScope.launch {
            val count = audioDownloadManager.deleteAllDownloads()
            refreshDownloadedAudio()
            _uiMessage.value = "تم تنظيف جميع الصوتيات المحمّلة ($count ملف)"
        }
    }

    // --- Section 4: التفسير، الترجمة، والتدبر ---
    fun setWordTapEnabled(enabled: Boolean) { viewModelScope.launch { settingsRepository.setWordTapEnabled(enabled) } }
    fun setWordMeaningSource(source: WordMeaningSource) { viewModelScope.launch { settingsRepository.setWordMeaningSource(source) } }
    fun setShowMutashabihat(enabled: Boolean) { viewModelScope.launch { settingsRepository.setShowMutashabihat(enabled) } }
    fun setShowQuranTopics(enabled: Boolean) { viewModelScope.launch { settingsRepository.setShowQuranTopics(enabled) } }
    fun setShowTafsirUnderAyah(enabled: Boolean) { viewModelScope.launch { settingsRepository.setShowTafsirUnderAyah(enabled) } }
    fun setSelectedTafsirEdition(edition: TafsirSourceEdition) {
        viewModelScope.launch { settingsRepository.setSelectedTafsirEdition(edition) }
    }
    fun setTafsirFontSizeSp(size: Int) { viewModelScope.launch { settingsRepository.setTafsirFontSizeSp(size) } }

    fun isSelectedEditionDownloaded(edition: TafsirSourceEdition): Boolean =
        quranRepository.isEditionDownloaded(edition.editionId) ||
            (edition == TafsirSourceEdition.MUYASSAR && offlineCachedSurahCount.value >= 114)

    fun downloadSelectedTafsirEdition(edition: TafsirSourceEdition = appSettings.value.selectedTafsirEdition) {
        if (_tafsirDownloadState.value.isDownloading) return
        val settings = appSettings.value
        if (!audioDownloadManager.isNetworkAvailable()) {
            _uiMessage.value = "يرجى الاتصال بالإنترنت لتحميل التفسير أو الترجمة"
            return
        }
        if (settings.wifiOnlyDownload && !audioDownloadManager.isWifiConnected()) {
            _uiMessage.value = "التحميل مقيد بالواي فاي فقط حسب إعداداتك"
            return
        }
        tafsirDownloadJob = viewModelScope.launch {
            _tafsirDownloadState.value = OfflineDownloadUiState(
                isDownloading = true,
                progress = 0.1f,
                statusMessage = "بدء تحميل ${edition.arabicLabel}..."
            )
            val res = quranRepository.downloadEditionOffline(edition.editionId, edition.arabicLabel) { msg, pct ->
                _tafsirDownloadState.value = OfflineDownloadUiState(
                    isDownloading = pct < 1f,
                    progress = pct,
                    statusMessage = msg
                )
            }
            res.onSuccess { count ->
                val map = withContext(Dispatchers.IO) {
                    quranRepository.loadDownloadedEditionMap(edition.editionId)
                }
                _activeEditionTextMap.value = map
                _tafsirDownloadState.value = OfflineDownloadUiState(
                    isDownloading = false,
                    progress = 1f,
                    statusMessage = "تم حفظ ${edition.arabicLabel} ($count نص) أوفلاين"
                )
                _uiMessage.value = "اكتمل تحميل ${edition.arabicLabel} بنجاح"
            }.onFailure {
                _tafsirDownloadState.value = OfflineDownloadUiState(
                    isDownloading = false,
                    progress = 0f,
                    statusMessage = "تعذر تحميل ${edition.arabicLabel} الآن"
                )
                _uiMessage.value = "تعذر التحميل؛ تحقق من اتصال الإنترنت"
            }
        }
    }

    // --- Section 5: البحث، التنبيهات، المزامنة ---
    fun recordSearchQuery(query: String) {
        viewModelScope.launch { settingsRepository.recordSearchQuery(query) }
    }
    fun clearSearchHistory() {
        viewModelScope.launch {
            settingsRepository.clearSearchHistory()
            _uiMessage.value = "تم مسح سجل البحث"
        }
    }
    fun setPrayerNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setPrayerNotificationsEnabled(enabled)
            _uiMessage.value = if (enabled) "تم تفعيل تنبيهات أوقات الصلاة" else "تم إيقاف تنبيهات الصلاة"
        }
    }
    fun setWirdReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setWirdReminderEnabled(enabled)
            _uiMessage.value = if (enabled) "تم تفعيل تنبيه الورد اليومي" else "تم إيقاف تنبيه الورد اليومي"
        }
    }
    fun setDailyReadingReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setDailyReadingReminderEnabled(enabled)
            _uiMessage.value = if (enabled) "تم تفعيل التذكير بالقراءة اليومية" else "تم إيقاف التذكير بالقراءة اليومية"
        }
    }
    fun setWirdReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch { settingsRepository.setWirdReminderTime(hour, minute) }
    }
    fun setDailyReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch { settingsRepository.setDailyReminderTime(hour, minute) }
    }
    fun setCloudBackupEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setCloudBackupEnabled(enabled) }
    }

    fun backupAndExportLocalSnapshot() {
        viewModelScope.launch {
            val prog = localStore.getReadingProgressSnapshot()
            val favs = localStore.getFavoritesSnapshot()
            val notes = localStore.getNotesSnapshot()
            val sessions = localStore.getReadingSessionsSnapshot()
            val json = JSONObject().apply {
                put("exportedAtMillis", System.currentTimeMillis())
                put("lastSurah", prog.lastSurahName)
                put("lastAyah", prog.lastAyahNumber)
                put("favoritesCount", favs.size)
                put("notesCount", notes.size)
                put("sessionsCount", sessions.size)
                put("bookmarks", JSONArray().apply {
                    favs.forEach { f ->
                        put(JSONObject().apply {
                            put("surah", f.surahNumber)
                            put("ayah", f.ayahNumber)
                            put("type", f.bookmarkType)
                        })
                    }
                })
            }.toString(2)
            _lastBackupJsonPreview.value = json
            settingsRepository.markCloudSyncCompleted()
            if (_authUser.value != null) {
                syncLocalDataToCloud()
            }
            _uiMessage.value = "تم إنشاء نسخة احتياطية (${favs.size} إشارة، ${notes.size} خاطرة، ${sessions.size} جلسة)"
        }
    }

    fun restoreUserDataFromCloudOrLocal() {
        viewModelScope.launch {
            localStore.ensureInitialized()
            if (_authUser.value != null && cloudSync != null) {
                syncLocalDataToCloud()
                settingsRepository.markCloudSyncCompleted()
                _uiMessage.value = "تمت مزامنة واستعادة الإشارات والملاحظات مع السحابة"
            } else {
                _uiMessage.value = "تم التحقق من سلامة البيانات المحلية واستعادتها بنجاح"
            }
        }
    }

    fun resetAllAppSettings() {
        viewModelScope.launch {
            settingsRepository.resetAllSettings()
            _uiMessage.value = "تمت استعادة جميع الإعدادات الافتراضية"
        }
    }

    fun toggleZenMode() {
        _zenMode.value = !_zenMode.value
    }

    fun playSurahAyah(surahNumber: Int, ayahNumber: Int) {
        audioPlayer.playAyah(surahNumber, ayahNumber)
    }

    fun playAyahRange(surahNumber: Int, startAyah: Int, endAyah: Int, repeatCount: Int) {
        audioPlayer.playRange(surahNumber, startAyah, endAyah, repeatCount)
    }

    fun setRepeatMode(mode: RepeatMode, count: Int) {
        audioPlayer.setRepeatMode(mode, count)
    }

    fun incrementTasbih() {
        viewModelScope.launch { prefs.incrementTasbih() }
    }

    fun resetTasbih() {
        viewModelScope.launch { prefs.resetTasbihCount() }
    }

    fun setTasbihTarget(target: Int) {
        viewModelScope.launch { prefs.setTasbihTarget(target) }
    }

    fun setTasbihPhrase(phrase: String) {
        viewModelScope.launch { prefs.setTasbihPhrase(phrase) }
    }

    fun selectCity(city: CityLocation) {
        _selectedCity.value = city
        _prayerTimes.value = PrayerTimesCalculator.calculate(city, appSettings.value)
        viewModelScope.launch {
            prefs.setSelectedCity(city.nameArabic)
            settingsRepository.saveLocation(city, usingGps = false)
            _uiMessage.value = "تم تحديث مواقيت الصلاة والقبلة لمدينة ${city.formattedDisplay()}"
        }
    }

    fun updateLocationCoordinates(
        lat: Double,
        lon: Double,
        cityName: String? = null,
        countryName: String? = null
    ) {
        viewModelScope.launch {
            val resolved = if (!cityName.isNullOrBlank()) {
                val tz = java.util.TimeZone.getDefault()
                CityLocation(
                    nameArabic = cityName,
                    countryArabic = countryName.orEmpty(),
                    latitude = lat,
                    longitude = lon,
                    timeZoneOffsetHours = tz.getOffset(System.currentTimeMillis()) / 3_600_000.0,
                    timeZoneId = tz.id
                )
            } else if (appContext != null) {
                LocationHelper.resolveCityFromCoordinates(appContext, lat, lon)
            } else {
                val tz = java.util.TimeZone.getDefault()
                CityLocation("موقعك الحالي", "", lat, lon, tz.rawOffset / 3_600_000.0, tz.id)
            }
            _selectedCity.value = resolved
            _prayerTimes.value = PrayerTimesCalculator.calculate(resolved, appSettings.value)
            settingsRepository.saveLocation(resolved, usingGps = true)
        }
    }

    fun refreshGpsLocationNow(showFeedback: Boolean = true) {
        val ctx = appContext ?: return
        viewModelScope.launch {
            val resolved = LocationHelper.fetchBestCurrentLocation(ctx)
            if (resolved != null) {
                _selectedCity.value = resolved
                _prayerTimes.value = PrayerTimesCalculator.calculate(resolved, appSettings.value)
                settingsRepository.saveLocation(resolved, usingGps = true)
                if (showFeedback) {
                    _uiMessage.value = "تم تحديد الموقع وتحديث المواقيت: ${resolved.formattedDisplay()}"
                }
            } else if (showFeedback) {
                _uiMessage.value = "تعذر الحصول على إشارة الموقع؛ تأكد من تفعيل GPS أو اختر المدينة يدوياً"
            }
        }
    }

    fun completeLocationOnboardingManual() {
        viewModelScope.launch {
            settingsRepository.setLocationOnboardingCompleted(true)
        }
    }

    // --- Section 6: مواقيت الصلاة والقبلة ---
    fun setPrayerCalculationMethod(method: PrayerCalculationMethod) {
        viewModelScope.launch { settingsRepository.setPrayerCalculationMethod(method) }
    }

    fun setAsrMadhab(madhab: AsrMadhabChoice) {
        viewModelScope.launch { settingsRepository.setAsrMadhab(madhab) }
    }

    fun setAthanEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAthanEnabled(enabled) }
    }

    fun setMuezzin(muezzin: MuezzinChoice) {
        viewModelScope.launch { settingsRepository.setMuezzin(muezzin) }
    }

    fun setAutoUpdateLocation(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoUpdateLocation(enabled) }
    }

    fun setPrayerVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setPrayerVibrationEnabled(enabled) }
    }

    fun setShowPrayerCountdown(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowPrayerCountdown(enabled) }
    }

    fun setAutoCompassCorrection(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setAutoCompassCorrection(enabled) }
    }

    fun setShowHijriDate(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setShowHijriDate(enabled) }
    }

    fun setPrayerMinuteOffset(prayerId: String, offsetMinutes: Int) {
        viewModelScope.launch { settingsRepository.setPrayerMinuteOffset(prayerId, offsetMinutes) }
    }

    fun resetPrayerMinuteOffsets() {
        viewModelScope.launch {
            settingsRepository.resetPrayerOffsets()
            _uiMessage.value = "تمت استعادة الفوارق اليدوية للصلوات إلى الصفر"
        }
    }

    fun sendTestSmartPrayerNotification() {
        val ctx = appContext ?: return
        val s = appSettings.value
        val nextPrayer = _prayerTimes.value.nextPrayerName
        PrayerNotificationScheduler.sendPreviewSmartNotification(
            context = ctx,
            prayerName = nextPrayer,
            muezzin = s.muezzin,
            vibrate = s.prayerVibrationEnabled,
            athanEnabled = s.athanEnabled
        )
        _uiMessage.value = "تم إرسال معاينة لإشعار صلاة $nextPrayer الذكي"
    }

    private suspend fun <T> kotlinx.coroutines.flow.FlowCollector<CloudUiState<T>>.emitCloudError(
        label: String,
        error: Throwable
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w("QuranVM", "Error observing $label", rootError)
        emit(CloudUiState.Error(rootError.message ?: "تعذر تحميل البيانات السحابية"))
    }

    override fun onCleared() {
        super.onCleared()
        sessionTickerJob?.cancel()
        audioPlayer.release()
    }
}
