package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.audio.QuranAudioPlayer
import com.example.data.firebase.AiUiState
import com.example.data.firebase.CloudSyncRepository
import com.example.data.firebase.HifzQuizResponse
import com.example.data.firebase.QuranAiRepository
import com.example.data.firebase.SemanticVerseResponse
import com.example.data.local.OfflineQuranData
import com.example.data.local.QuranCatalog
import com.example.data.local.UserPreferencesDataStore
import com.example.data.local.db.LocalQuranStoreRepository
import com.example.data.model.AudioPlaybackState
import com.example.data.model.Ayah
import com.example.data.model.AyahNote
import com.example.data.model.BookmarkType
import com.example.data.model.CityLocation
import com.example.data.model.FavoriteAyah
import com.example.data.model.PrayerTimesResult
import com.example.data.model.ReaderTheme
import com.example.data.model.ReadingDisplayMode
import com.example.data.model.ReadingProgress
import com.example.data.model.Reciter
import com.example.data.model.RepeatMode
import com.example.data.model.SearchResultItem
import com.example.data.model.SurahDetail
import com.example.data.model.UserProfile
import com.example.data.remote.GitHubGist
import com.example.data.remote.GitHubRepo
import com.example.data.remote.GitHubRepository
import com.example.data.remote.GitHubUser
import com.example.data.remote.QuranRepository
import com.example.util.PrayerTimesCalculator
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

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

data class GitHubUiState(
    val searchQuery: String = "quran android",
    val isLoadingRepos: Boolean = false,
    val publicRepos: List<GitHubRepo> = emptyList(),
    val reposError: String? = null,
    val isConnectingAccount: Boolean = false,
    val hasSavedToken: Boolean = false,
    val connectedUser: GitHubUser? = null,
    val userRepos: List<GitHubRepo> = emptyList(),
    val userGists: List<GitHubGist> = emptyList(),
    val isBackingUpGist: Boolean = false,
    val lastCreatedGist: GitHubGist? = null,
    val accountError: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class QuranViewModel(
    private val localStore: LocalQuranStoreRepository,
    private val cloudSync: CloudSyncRepository?,
    private val quranRepository: QuranRepository,
    private val prefs: UserPreferencesDataStore,
    val audioPlayer: QuranAudioPlayer,
    private val aiRepository: QuranAiRepository,
    private val githubRepository: GitHubRepository = GitHubRepository(),
    initialAuthUser: FirebaseUser? = null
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

    val readerTheme: StateFlow<ReaderTheme> = prefs.readerTheme
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ReaderTheme.DARK_LUXURY)
    val displayMode: StateFlow<ReadingDisplayMode> = prefs.displayMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ReadingDisplayMode.FLOW_LIST)
    val fontSizeSp: StateFlow<Int> = prefs.fontSizeSp
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 24)
    val showTajweed: StateFlow<Boolean> = prefs.showTajweed
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)
    val showTranslation: StateFlow<Boolean> = prefs.showTranslation
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), false)
    val keepScreenOn: StateFlow<Boolean> = prefs.keepScreenOn
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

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

    private val _uiMessage = MutableStateFlow<String?>(null)
    val uiMessage: StateFlow<String?> = _uiMessage.asStateFlow()

    private val _githubState = MutableStateFlow(GitHubUiState())
    val githubState: StateFlow<GitHubUiState> = _githubState.asStateFlow()

    val dailyVerse: Ayah = OfflineQuranData.dailyVerses.first()

    private var surahLoadJob: Job? = null
    private var aiJob: Job? = null
    private var semanticJob: Job? = null
    private var quizJob: Job? = null
    private var githubSearchJob: Job? = null
    private var offlineDownloadJob: Job? = null

    init {
        viewModelScope.launch {
            localStore.ensureInitialized()
            quranRepository.seedBundledOfflineIfNeeded()
        }
        viewModelScope.launch {
            _authUser.value?.let { user ->
                cloudSync?.ensureUserInitialized(
                    displayName = user.displayName.orEmpty(),
                    email = user.email.orEmpty()
                )
            }
        }
        viewModelScope.launch {
            prefs.selectedCityName.collectLatest { name ->
                val city = QuranCatalog.cities.firstOrNull { it.nameArabic == name } ?: QuranCatalog.cities.first()
                _selectedCity.value = city
                _prayerTimes.value = PrayerTimesCalculator.calculate(city)
            }
        }
        viewModelScope.launch {
            prefs.githubToken.collectLatest { token ->
                if (token.isNotBlank()) {
                    _githubState.update { it.copy(hasSavedToken = true) }
                    refreshGitHubAccount(token)
                } else {
                    _githubState.update {
                        it.copy(
                            hasSavedToken = false,
                            connectedUser = null,
                            userRepos = emptyList(),
                            userGists = emptyList()
                        )
                    }
                }
            }
        }
        loadSurah(1)
    }

    fun refreshAuthState(user: FirebaseUser? = runCatching { Firebase.auth.currentUser }.getOrNull()) {
        _authUser.value = user
        if (user != null && cloudSync != null) {
            viewModelScope.launch {
                cloudSync.ensureUserInitialized(
                    displayName = user.displayName.orEmpty(),
                    email = user.email.orEmpty()
                )
                syncLocalDataToCloud()
                _uiMessage.value = "تم تسجيل الدخول ومزامنة البيانات مع حسابك في Google"
            }
        }
    }

    fun syncLocalDataToCloud() {
        val user = _authUser.value ?: return
        val syncRepo = cloudSync ?: return
        viewModelScope.launch {
            syncRepo.ensureUserInitialized(
                displayName = user.displayName.orEmpty(),
                email = user.email.orEmpty()
            )
            val localProg = localStore.getReadingProgressSnapshot()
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
            localStore.getFavoritesSnapshot().forEach { fav ->
                val type = BookmarkType.fromRaw(fav.bookmarkType)
                syncRepo.saveFavorite(
                    surahNumber = fav.surahNumber.toInt(),
                    surahName = fav.surahName,
                    ayahNumber = fav.ayahNumber.toInt(),
                    pageNumber = fav.pageNumber.toInt(),
                    ayahText = fav.ayahText,
                    bookmarkType = type
                )
            }
            localStore.getNotesSnapshot().forEach { note ->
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
                pagesReadToday = (prevToday + 1).coerceAtMost(604),
                totalPagesRead = prevTotal + 1,
                streakCount = streak
            )

            if (_authUser.value != null) {
                cloudSync?.updateReadingProgress(
                    surahNumber = ayah.surahNumber,
                    surahName = ayah.surahName,
                    ayahNumber = ayah.numberInSurah,
                    pageNumber = ayah.page,
                    khatmahTargetDays = targetDays,
                    pagesReadToday = (prevToday + 1).coerceAtMost(604),
                    totalPagesRead = prevTotal + 1,
                    streakCount = streak
                )
            }
            _uiMessage.value = "تم حفظ موضع القراءة: سورة ${ayah.surahName} - آية ${ayah.numberInSurah}"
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

    fun saveBookmark(ayah: Ayah, type: BookmarkType) {
        viewModelScope.launch {
            localStore.saveFavorite(
                surahNumber = ayah.surahNumber,
                surahName = ayah.surahName,
                ayahNumber = ayah.numberInSurah,
                pageNumber = ayah.page,
                ayahText = ayah.textUthmani,
                bookmarkType = type
            )
            if (_authUser.value != null) {
                cloudSync?.saveFavorite(
                    surahNumber = ayah.surahNumber,
                    surahName = ayah.surahName,
                    ayahNumber = ayah.numberInSurah,
                    pageNumber = ayah.page,
                    ayahText = ayah.textUthmani,
                    bookmarkType = type
                )
            }
            _uiMessage.value = "تم الحفظ في ${type.arabicLabel}"
        }
    }

    fun deleteFavorite(favoriteId: String) {
        viewModelScope.launch {
            localStore.deleteFavorite(favoriteId)
            if (_authUser.value != null) {
                cloudSync?.deleteFavorite(favoriteId)
            }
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
            prefs.setReaderTheme(theme)
            if (_authUser.value != null) {
                cloudSync?.updateUserPreferences(readerTheme = theme)
            }
        }
    }

    fun setDisplayMode(mode: ReadingDisplayMode) {
        viewModelScope.launch { prefs.setDisplayMode(mode) }
    }

    fun setFontSizeSp(size: Int) {
        viewModelScope.launch {
            prefs.setFontSizeSp(size)
            if (_authUser.value != null) {
                cloudSync?.updateUserPreferences(fontSizeSp = size)
            }
        }
    }

    fun setShowTajweed(enabled: Boolean) {
        viewModelScope.launch { prefs.setShowTajweed(enabled) }
    }

    fun setShowTranslation(enabled: Boolean) {
        viewModelScope.launch { prefs.setShowTranslation(enabled) }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch { prefs.setKeepScreenOn(enabled) }
    }

    fun toggleZenMode() {
        _zenMode.value = !_zenMode.value
    }

    fun selectReciter(reciter: Reciter) {
        audioPlayer.setReciter(reciter)
        if (_authUser.value != null) {
            viewModelScope.launch {
                cloudSync?.updateUserPreferences(preferredReciterId = reciter.id)
            }
        }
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
        _prayerTimes.value = PrayerTimesCalculator.calculate(city)
        viewModelScope.launch { prefs.setSelectedCity(city.nameArabic) }
    }

    fun updateLocationCoordinates(lat: Double, lon: Double) {
        val tzOffset = java.util.TimeZone.getDefault().rawOffset / 3600000.0
        val customCity = CityLocation("موقعك الحالي", "", lat, lon, tzOffset)
        _selectedCity.value = customCity
        _prayerTimes.value = PrayerTimesCalculator.calculate(customCity)
    }

    fun searchGitHubRepositories(query: String = _githubState.value.searchQuery) {
        val cleanQuery = query.trim().ifBlank { "quran android" }
        _githubState.update { it.copy(searchQuery = cleanQuery, isLoadingRepos = true, reposError = null) }
        githubSearchJob?.cancel()
        githubSearchJob = viewModelScope.launch {
            val token = prefs.githubToken.first()
            val res = githubRepository.searchRepositories(cleanQuery, token.ifBlank { null })
            res.onSuccess { repos ->
                _githubState.update { it.copy(isLoadingRepos = false, publicRepos = repos, reposError = null) }
            }.onFailure { err ->
                _githubState.update {
                    it.copy(
                        isLoadingRepos = false,
                        reposError = err.message ?: "تعذر الاتصال بخدمة GitHub، يرجى المحاولة لاحقاً"
                    )
                }
            }
        }
    }

    fun connectGitHubToken(tokenInput: String) {
        val clean = tokenInput.trim()
        if (clean.isEmpty()) {
            _githubState.update { it.copy(accountError = "يرجى إدخال رمز الوصول الشخصي الصالح") }
            return
        }
        viewModelScope.launch {
            _githubState.update { it.copy(isConnectingAccount = true, accountError = null) }
            val profileRes = githubRepository.fetchUserProfile(clean)
            profileRes.onSuccess { user ->
                prefs.setGitHubToken(clean)
                val repos = githubRepository.fetchUserRepos(clean).getOrDefault(emptyList())
                val gists = githubRepository.fetchUserGists(clean).getOrDefault(emptyList())
                _githubState.update {
                    it.copy(
                        isConnectingAccount = false,
                        hasSavedToken = true,
                        connectedUser = user,
                        userRepos = repos,
                        userGists = gists,
                        accountError = null
                    )
                }
                _uiMessage.value = "تم ربط حساب GitHub بنجاح (@${user.login})"
            }.onFailure { err ->
                _githubState.update {
                    it.copy(
                        isConnectingAccount = false,
                        accountError = "تعذر التحقق من رمز الوصول: ${err.message ?: "رمز غير صالح"}"
                    )
                }
            }
        }
    }

    fun disconnectGitHub() {
        viewModelScope.launch {
            prefs.clearGitHubToken()
            _githubState.update {
                it.copy(
                    hasSavedToken = false,
                    connectedUser = null,
                    userRepos = emptyList(),
                    userGists = emptyList(),
                    lastCreatedGist = null,
                    accountError = null
                )
            }
            _uiMessage.value = "تم فصل حساب GitHub"
        }
    }

    private suspend fun refreshGitHubAccount(token: String) {
        _githubState.update { it.copy(isConnectingAccount = true, accountError = null) }
        val profileRes = githubRepository.fetchUserProfile(token)
        profileRes.onSuccess { user ->
            val repos = githubRepository.fetchUserRepos(token).getOrDefault(emptyList())
            val gists = githubRepository.fetchUserGists(token).getOrDefault(emptyList())
            _githubState.update {
                it.copy(
                    isConnectingAccount = false,
                    connectedUser = user,
                    userRepos = repos,
                    userGists = gists,
                    accountError = null
                )
            }
        }.onFailure { err ->
            _githubState.update {
                it.copy(
                    isConnectingAccount = false,
                    accountError = err.message ?: "تعذر تحديث بيانات حساب GitHub"
                )
            }
        }
    }

    fun backupQuranNotesToGitHubGist(isPublic: Boolean = false) {
        viewModelScope.launch {
            val token = prefs.githubToken.first()
            if (token.isBlank()) {
                _uiMessage.value = "يرجى ربط حساب GitHub أولاً باستخدام رمز الوصول الشخصي"
                return@launch
            }
            val favorites = (favoritesState.value as? CloudUiState.Success)?.data.orEmpty()
            val notes = (notesState.value as? CloudUiState.Success)?.data.orEmpty()
            if (favorites.isEmpty() && notes.isEmpty()) {
                _uiMessage.value = "لا توجد علامات مرجعية أو خواطر محفوظة للنسخ الاحتياطي"
                return@launch
            }

            _githubState.update { it.copy(isBackingUpGist = true, accountError = null) }

            val md = buildString {
                appendLine("# نسخة احتياطية - الرفيق القرآني")
                appendLine()
                appendLine("## العلامات المرجعية (${favorites.size})")
                favorites.forEach { fav ->
                    appendLine("- **سورة ${fav.surahName} (${fav.ayahNumber})** [${fav.bookmarkType}]: ${fav.ayahText}")
                }
                appendLine()
                appendLine("## دفتر الخواطر والتدبر (${notes.size})")
                notes.forEach { n ->
                    appendLine("### سورة ${n.surahName} - آية ${n.ayahNumber} [${n.tag}]")
                    appendLine("> ${n.ayahText}")
                    appendLine()
                    appendLine(n.noteText)
                    appendLine()
                }
            }

            val jsonObj = JSONObject().apply {
                put("app", "الرفيق القرآني")
                put("favorites", JSONArray().apply {
                    favorites.forEach { f ->
                        put(JSONObject().apply {
                            put("surahNumber", f.surahNumber)
                            put("surahName", f.surahName)
                            put("ayahNumber", f.ayahNumber)
                            put("pageNumber", f.pageNumber)
                            put("bookmarkType", f.bookmarkType)
                            put("ayahText", f.ayahText)
                        })
                    }
                })
                put("notes", JSONArray().apply {
                    notes.forEach { n ->
                        put(JSONObject().apply {
                            put("surahNumber", n.surahNumber)
                            put("surahName", n.surahName)
                            put("ayahNumber", n.ayahNumber)
                            put("tag", n.tag)
                            put("ayahText", n.ayahText)
                            put("noteText", n.noteText)
                        })
                    }
                })
            }.toString(2)

            val res = githubRepository.createBackupGist(
                token = token,
                description = "الرفيق القرآني - نسخة احتياطية للمفضلة وخواطر التدبر",
                markdownContent = md,
                jsonContent = jsonObj,
                isPublic = isPublic
            )
            res.onSuccess { gist ->
                val updatedGists = githubRepository.fetchUserGists(token).getOrDefault(_githubState.value.userGists)
                _githubState.update {
                    it.copy(
                        isBackingUpGist = false,
                        lastCreatedGist = gist,
                        userGists = updatedGists
                    )
                }
                _uiMessage.value = "تم رفع النسخة الاحتياطية إلى GitHub Gist بنجاح"
            }.onFailure { err ->
                _githubState.update {
                    it.copy(
                        isBackingUpGist = false,
                        accountError = err.message ?: "تعذر رفع النسخة الاحتياطية إلى GitHub"
                    )
                }
                _uiMessage.value = "تعذر رفع النسخة الاحتياطية إلى GitHub"
            }
        }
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
        audioPlayer.release()
    }
}
