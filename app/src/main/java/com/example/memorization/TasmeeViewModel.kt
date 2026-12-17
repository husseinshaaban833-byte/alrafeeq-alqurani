package com.example.memorization

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.QuranCatalog
import com.example.data.model.Ayah
import com.example.util.ArabicTextUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID

class TasmeeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TasmeeRepository(application.applicationContext)

    private val _sessionState = MutableStateFlow(TasmeeUiState())
    private val _requestedNextSurah = MutableStateFlow<Int?>(null)
    val requestedNextSurah: StateFlow<Int?> = _requestedNextSurah

    private var timerJob: Job? = null
    private var consumedSpokenCountInUtterance = 0
    private var lastMistakeCursorRecorded = -1
    private var sessionAlreadySaved = false
    private var cachedPreferences = TasmeePreferences()

    private val speechEngine: TasmeeSpeechEngine by lazy {
        TasmeeSpeechEngine(
            context = getApplication<Application>().applicationContext,
            onPartialResult = { partial -> onSpeechPartialResult(partial) },
            onFinalResult = { finalText -> onSpeechFinalResult(finalText) },
            onStatusHint = { hint ->
                _sessionState.update { it.copy(statusHint = hint) }
            },
            onFatalError = { errorMsg ->
                pauseListening(hint = errorMsg)
            }
        )
    }

    val uiState: StateFlow<TasmeeUiState> = combine(
        _sessionState,
        repository.preferencesFlow.onStart { emit(TasmeePreferences()) },
        repository.historyFlow.onStart { emit(emptyList()) }
    ) { session, prefs, history ->
        cachedPreferences = prefs
        session.copy(
            mode = if (session.isSessionActive) session.mode else prefs.defaultMode,
            preferences = prefs,
            history = history
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = TasmeeUiState()
    )

    init {
        viewModelScope.launch {
            val prefs = repository.preferencesFlow.first()
            cachedPreferences = prefs
            _sessionState.update { current ->
                if (!current.isSessionActive) current.copy(mode = prefs.defaultMode) else current
            }
        }
    }

    fun prepareAndStartSession(
        surahNumber: Int,
        surahName: String,
        ayahs: List<Ayah>,
        startAyahNumber: Int = 1,
        scope: TasmeeScope = TasmeeScope(
            type = TasmeeScopeType.SURAH,
            surahNumber = surahNumber,
            startAyah = startAyahNumber,
            endAyah = QuranCatalog.getSurah(surahNumber).ayahCount,
            pageNumber = ayahs.firstOrNull { it.numberInSurah == startAyahNumber }?.page
                ?: ayahs.firstOrNull()?.page
                ?: QuranCatalog.getSurah(surahNumber).startPage
        ),
        overrideMode: TasmeeSessionMode? = null,
        startListeningImmediately: Boolean = true
    ) {
        val scopedAyahs = filterAyahsForScope(ayahs, scope)
        val effectiveAyahs = if (scopedAyahs.isNotEmpty()) scopedAyahs else ayahs
        val firstVisibleAyah = effectiveAyahs.firstOrNull()?.numberInSurah ?: 1
        val includeBasmala = firstVisibleAyah == 1 && surahNumber != 1 && surahNumber != 9
        val tokenBuild = TasmeeWordMatcher.buildTokensForAyahs(
            ayahs = effectiveAyahs,
            includeOpeningBasmalaHeader = includeBasmala
        )

        val firstTargetAyah = startAyahNumber.coerceAtLeast(firstVisibleAyah)
        val initialLastRevealed = findLastRevealedBeforeAyah(
            tokens = tokenBuild.tokens,
            targetAyahNumber = firstTargetAyah,
            includeBasmalaAtStart = firstTargetAyah == 1 && includeBasmala
        )
        val firstActiveIdx = TasmeeWordMatcher.findNextSpeakableIndex(
            tokens = tokenBuild.tokens,
            startFrom = initialLastRevealed + 1
        ).coerceAtMost(tokenBuild.tokens.size)

        val activeToken = tokenBuild.tokens.getOrNull(firstActiveIdx)
        val chosenMode = overrideMode ?: cachedPreferences.defaultMode

        consumedSpokenCountInUtterance = 0
        lastMistakeCursorRecorded = -1
        sessionAlreadySaved = false
        _requestedNextSurah.value = null

        _sessionState.update {
            it.copy(
                isSessionActive = true,
                status = if (startListeningImmediately) TasmeePlaybackStatus.LISTENING else TasmeePlaybackStatus.PAUSED,
                mode = chosenMode,
                scope = scope,
                currentSurahNumber = surahNumber,
                currentSurahName = surahName.ifBlank { QuranCatalog.getSurah(surahNumber).arabicName },
                currentPageNumber = activeToken?.pageNumber ?: effectiveAyahs.firstOrNull()?.page ?: scope.pageNumber,
                currentAyahNumber = (activeToken?.ayahNumber ?: firstTargetAyah).coerceAtLeast(1),
                currentAyahIndex = findAyahIndex(effectiveAyahs, (activeToken?.ayahNumber ?: firstTargetAyah).coerceAtLeast(1)),
                lastRevealedWordIndex = initialLastRevealed,
                provisionalWordIndex = -1,
                activeWordIndex = firstActiveIdx,
                mistakeCount = 0,
                mistakesLog = emptyList(),
                elapsedSeconds = 0,
                partialRecognizedText = "",
                statusHint = if (startListeningImmediately) "جاري بدء التعرف الصوتي..." else "اضغط على الميكروفون للبدء",
                permissionDenied = false,
                showCompletedBanner = false,
                tokens = tokenBuild.tokens,
                basmalaStartIndex = tokenBuild.basmalaStartIndex,
                basmalaEndIndex = tokenBuild.basmalaEndIndex
            )
        }

        if (startListeningImmediately && tokenBuild.tokens.isNotEmpty()) {
            startListening()
        } else {
            stopTimerAndEngine()
        }
    }

    fun syncLoadedAyahsIfActive(
        surahNumber: Int,
        surahName: String,
        ayahs: List<Ayah>
    ) {
        val state = _sessionState.value
        if (!state.isSessionActive || ayahs.isEmpty()) return
        if (state.currentSurahNumber == surahNumber && state.tokens.isNotEmpty()) return

        val scopedAyahs = filterAyahsForScope(ayahs, state.scope.copy(surahNumber = surahNumber))
        val effectiveAyahs = if (scopedAyahs.isNotEmpty()) scopedAyahs else ayahs
        val firstVisibleAyah = effectiveAyahs.firstOrNull()?.numberInSurah ?: 1
        val includeBasmala = firstVisibleAyah == 1 && surahNumber != 1 && surahNumber != 9
        val tokenBuild = TasmeeWordMatcher.buildTokensForAyahs(
            ayahs = effectiveAyahs,
            includeOpeningBasmalaHeader = includeBasmala
        )
        val firstActiveIdx = TasmeeWordMatcher.findNextSpeakableIndex(tokenBuild.tokens, 0)
            .coerceAtMost(tokenBuild.tokens.size)
        val activeToken = tokenBuild.tokens.getOrNull(firstActiveIdx)

        consumedSpokenCountInUtterance = 0
        lastMistakeCursorRecorded = -1
        _requestedNextSurah.value = null

        _sessionState.update {
            it.copy(
                currentSurahNumber = surahNumber,
                currentSurahName = surahName.ifBlank { QuranCatalog.getSurah(surahNumber).arabicName },
                currentPageNumber = activeToken?.pageNumber ?: effectiveAyahs.first().page,
                currentAyahNumber = (activeToken?.ayahNumber ?: firstVisibleAyah).coerceAtLeast(1),
                currentAyahIndex = 0,
                lastRevealedWordIndex = -1,
                provisionalWordIndex = -1,
                activeWordIndex = firstActiveIdx,
                showCompletedBanner = false,
                tokens = tokenBuild.tokens,
                basmalaStartIndex = tokenBuild.basmalaStartIndex,
                basmalaEndIndex = tokenBuild.basmalaEndIndex
            )
        }
    }

    fun consumeRequestedNextSurah() {
        _requestedNextSurah.value = null
    }

    fun startListening() {
        val state = _sessionState.value
        if (!state.isSessionActive || state.tokens.isEmpty()) return
        _sessionState.update {
            it.copy(
                status = TasmeePlaybackStatus.LISTENING,
                permissionDenied = false,
                showCompletedBanner = false,
                statusHint = "تلاوة نشطة..."
            )
        }
        startTimerIfNeeded()
        speechEngine.startContinuousListening()
    }

    fun pauseListening(hint: String = "تم إيقاف الاستماع مؤقتاً") {
        stopTimerAndEngine()
        _sessionState.update {
            it.copy(
                status = TasmeePlaybackStatus.PAUSED,
                statusHint = hint
            )
        }
    }

    fun toggleListeningOrStop() {
        val state = _sessionState.value
        if (!state.isSessionActive) return
        if (state.status == TasmeePlaybackStatus.LISTENING) {
            stopAndSaveSession()
        } else {
            startListening()
        }
    }

    fun stopAndSaveSession() {
        val state = _sessionState.value
        stopTimerAndEngine()
        if (state.isSessionActive && !sessionAlreadySaved &&
            (state.elapsedSeconds > 0 || state.revealedSpeakableWords > 0 || state.mistakeCount > 0)
        ) {
            sessionAlreadySaved = true
            val record = TasmeeSessionRecord(
                id = UUID.randomUUID().toString(),
                timestampMillis = System.currentTimeMillis(),
                scopeTitle = state.scope.displayTitle(),
                surahNumber = state.currentSurahNumber,
                pageNumber = state.currentPageNumber,
                mistakesCount = state.mistakeCount,
                durationSeconds = state.elapsedSeconds.toLong(),
                revealedWordsCount = state.revealedSpeakableWords,
                totalWordsCount = state.totalSpeakableWords,
                modeName = state.mode.arabicLabel
            )
            viewModelScope.launch {
                repository.addSessionRecord(record)
            }
        }
        consumedSpokenCountInUtterance = 0
        lastMistakeCursorRecorded = -1
        _requestedNextSurah.value = null
        _sessionState.update {
            it.copy(
                isSessionActive = false,
                status = TasmeePlaybackStatus.IDLE,
                partialRecognizedText = "",
                statusHint = "",
                showCompletedBanner = false
            )
        }
    }

    fun toggleDisplayMode() {
        _sessionState.update { current ->
            val nextMode = if (current.mode == TasmeeSessionMode.HIDE_ALL) {
                TasmeeSessionMode.REVIEW_VISIBLE
            } else {
                TasmeeSessionMode.HIDE_ALL
            }
            current.copy(
                mode = nextMode,
                statusHint = nextMode.arabicLabel
            )
        }
    }

    fun setDisplayMode(mode: TasmeeSessionMode) {
        _sessionState.update {
            it.copy(mode = mode, statusHint = mode.arabicLabel)
        }
    }

    fun stepBack(wordsBack: Int = 3) {
        val state = _sessionState.value
        if (!state.isSessionActive || state.tokens.isEmpty()) return
        val newRevealed = TasmeeWordMatcher.findPreviousRewindIndex(
            tokens = state.tokens,
            currentLastRevealed = state.lastRevealedWordIndex,
            wordsBack = wordsBack
        )
        val newActive = TasmeeWordMatcher.findNextSpeakableIndex(state.tokens, newRevealed + 1)
            .coerceAtMost(state.tokens.size)
        val activeToken = state.tokens.getOrNull(newActive)
        consumedSpokenCountInUtterance = 0
        lastMistakeCursorRecorded = -1
        _sessionState.update {
            it.copy(
                lastRevealedWordIndex = newRevealed,
                provisionalWordIndex = -1,
                activeWordIndex = newActive,
                currentPageNumber = activeToken?.pageNumber ?: it.currentPageNumber,
                currentAyahNumber = (activeToken?.ayahNumber ?: it.currentAyahNumber).coerceAtLeast(1),
                showCompletedBanner = false,
                statusHint = "تم التراجع لتصحيح التلاوة"
            )
        }
    }

    fun restartFromBeginning() {
        val state = _sessionState.value
        if (!state.isSessionActive || state.tokens.isEmpty()) return
        val firstActive = TasmeeWordMatcher.findNextSpeakableIndex(state.tokens, 0)
            .coerceAtMost(state.tokens.size)
        val activeToken = state.tokens.getOrNull(firstActive)
        consumedSpokenCountInUtterance = 0
        lastMistakeCursorRecorded = -1
        sessionAlreadySaved = false
        _sessionState.update {
            it.copy(
                lastRevealedWordIndex = -1,
                provisionalWordIndex = -1,
                activeWordIndex = firstActive,
                currentPageNumber = activeToken?.pageNumber ?: it.currentPageNumber,
                currentAyahNumber = (activeToken?.ayahNumber ?: 1).coerceAtLeast(1),
                currentAyahIndex = 0,
                mistakeCount = 0,
                mistakesLog = emptyList(),
                elapsedSeconds = 0,
                partialRecognizedText = "",
                showCompletedBanner = false,
                statusHint = "بدأت الجلسة من جديد"
            )
        }
    }

    fun onSpeechPartialResult(transcript: String) {
        processSpeechTranscript(transcript = transcript, isFinal = false)
    }

    fun onSpeechFinalResult(transcript: String) {
        processSpeechTranscript(transcript = transcript, isFinal = true)
    }

    private fun processSpeechTranscript(transcript: String, isFinal: Boolean) {
        val state = _sessionState.value
        if (!state.isSessionActive || state.tokens.isEmpty()) return

        val step = TasmeeWordMatcher.matchIncremental(
            spokenTranscript = transcript,
            tokens = state.tokens,
            currentLastRevealed = state.lastRevealedWordIndex,
            alreadyConsumedSpokenCount = consumedSpokenCountInUtterance,
            strictMode = cachedPreferences.strictWordOrder,
            allowBasmalaSkip = cachedPreferences.allowSkipBasmala,
            elapsedSeconds = state.elapsedSeconds,
            lastMistakeCursor = lastMistakeCursorRecorded
        )

        consumedSpokenCountInUtterance = if (isFinal) 0 else step.consumedSpokenWordCount
        if (step.newActiveWordIndex != state.activeWordIndex) {
            lastMistakeCursorRecorded = -1
        } else if (step.newMistakes.isNotEmpty()) {
            lastMistakeCursorRecorded = step.newActiveWordIndex
        }

        if (step.newMistakes.isNotEmpty() && cachedPreferences.vibrateOnMistake) {
            vibrateOnMistake()
        }

        val activeToken = state.tokens.getOrNull(step.newActiveWordIndex)
            ?: state.tokens.getOrNull(step.newLastRevealedIndex)
        val nextAyahNumber = (activeToken?.ayahNumber ?: state.currentAyahNumber).coerceAtLeast(1)
        val nextPageNumber = activeToken?.pageNumber ?: state.currentPageNumber
        val nextSurahNumber = activeToken?.surahNumber ?: state.currentSurahNumber

        val nextProvisional = when {
            isFinal -> -1
            step.newLastRevealedIndex > state.lastRevealedWordIndex -> step.newLastRevealedIndex
            else -> state.provisionalWordIndex
        }

        _sessionState.update { current ->
            current.copy(
                currentSurahNumber = nextSurahNumber,
                currentSurahName = QuranCatalog.getSurah(nextSurahNumber).arabicName,
                currentPageNumber = nextPageNumber,
                currentAyahNumber = nextAyahNumber,
                lastRevealedWordIndex = step.newLastRevealedIndex,
                provisionalWordIndex = nextProvisional,
                activeWordIndex = step.newActiveWordIndex,
                mistakeCount = current.mistakeCount + step.newMistakes.size,
                mistakesLog = current.mistakesLog + step.newMistakes,
                partialRecognizedText = transcript,
                showCompletedBanner = step.completedAllWords,
                statusHint = when {
                    step.completedAllWords -> "أحسنت! أتممت التسميع بنجاح"
                    step.newMistakes.isNotEmpty() -> "تنبيه: راجع الكلمة المظللة بالأزرق"
                    else -> current.statusHint
                }
            )
        }

        if (step.completedAllWords) {
            handleScopeCompleted()
        }
    }

    private fun handleScopeCompleted() {
        val state = _sessionState.value
        val canAdvanceSurah = state.scope.type == TasmeeScopeType.JUZ &&
            cachedPreferences.autoScrollNextPage &&
            hasMoreSurahsInJuz(state.currentSurahNumber, state.scope.juzNumber)

        if (canAdvanceSurah && state.currentSurahNumber < 114) {
            _requestedNextSurah.value = state.currentSurahNumber + 1
            return
        }

        stopTimerAndEngine()
        if (!sessionAlreadySaved && state.totalSpeakableWords > 0) {
            sessionAlreadySaved = true
            val record = TasmeeSessionRecord(
                id = UUID.randomUUID().toString(),
                timestampMillis = System.currentTimeMillis(),
                scopeTitle = state.scope.displayTitle(),
                surahNumber = state.currentSurahNumber,
                pageNumber = state.currentPageNumber,
                mistakesCount = state.mistakeCount,
                durationSeconds = state.elapsedSeconds.toLong(),
                revealedWordsCount = state.totalSpeakableWords,
                totalWordsCount = state.totalSpeakableWords,
                modeName = state.mode.arabicLabel
            )
            viewModelScope.launch {
                repository.addSessionRecord(record)
            }
        }
        _sessionState.update {
            it.copy(
                status = TasmeePlaybackStatus.PAUSED,
                showCompletedBanner = true,
                statusHint = "ما شاء الله! اكتمل تسميع النطاق (${ArabicTextUtils.toArabicDigits(it.mistakeCount)} أخطاء)"
            )
        }
    }

    fun onPermissionDenied() {
        stopTimerAndEngine()
        _sessionState.update {
            it.copy(
                status = TasmeePlaybackStatus.PAUSED,
                permissionDenied = true,
                statusHint = "يرجى السماح بصلاحية الميكروفون للتسميع الصوتي"
            )
        }
    }

    fun setDefaultMode(mode: TasmeeSessionMode) {
        viewModelScope.launch { repository.setDefaultMode(mode) }
    }

    fun setAutoScrollNextPage(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoScrollNextPage(enabled) }
    }

    fun setStrictWordOrder(enabled: Boolean) {
        viewModelScope.launch { repository.setStrictWordOrder(enabled) }
    }

    fun setAllowSkipBasmala(enabled: Boolean) {
        viewModelScope.launch { repository.setAllowSkipBasmala(enabled) }
    }

    fun setVibrateOnMistake(enabled: Boolean) {
        viewModelScope.launch { repository.setVibrateOnMistake(enabled) }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearHistory() }
    }

    private fun startTimerIfNeeded() {
        if (timerJob?.isActive == true) return
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                _sessionState.update { current ->
                    if (current.isSessionActive && current.status == TasmeePlaybackStatus.LISTENING) {
                        current.copy(elapsedSeconds = current.elapsedSeconds + 1)
                    } else {
                        current
                    }
                }
            }
        }
    }

    private fun stopTimerAndEngine() {
        timerJob?.cancel()
        timerJob = null
        speechEngine.stopListening()
    }

    @Suppress("DEPRECATION")
    private fun vibrateOnMistake() {
        runCatching {
            val ctx = getApplication<Application>().applicationContext
            val vibrator = ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(45L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                vibrator.vibrate(45L)
            }
        }
    }

    private fun filterAyahsForScope(ayahs: List<Ayah>, scope: TasmeeScope): List<Ayah> {
        if (ayahs.isEmpty()) return emptyList()
        return when (scope.type) {
            TasmeeScopeType.SURAH,
            TasmeeScopeType.CURRENT_PAGE -> ayahs
            TasmeeScopeType.PAGE -> {
                val matched = ayahs.filter { it.page == scope.pageNumber }
                matched.ifEmpty { ayahs }
            }
            TasmeeScopeType.AYAH_RANGE -> {
                val start = scope.startAyah.coerceAtLeast(1)
                val end = scope.endAyah.coerceAtLeast(start)
                ayahs.filter { it.numberInSurah in start..end }.ifEmpty { ayahs }
            }
            TasmeeScopeType.JUZ -> {
                val juz = QuranCatalog.ajza.firstOrNull { it.number == scope.juzNumber } ?: return ayahs
                val nextJuz = QuranCatalog.ajza.firstOrNull { it.number == scope.juzNumber + 1 }
                ayahs.filter { ayah ->
                    val afterStart = (ayah.surahNumber > juz.startSurahNumber) ||
                        (ayah.surahNumber == juz.startSurahNumber && ayah.numberInSurah >= juz.startAyah)
                    val beforeEnd = nextJuz == null ||
                        (ayah.surahNumber < nextJuz.startSurahNumber) ||
                        (ayah.surahNumber == nextJuz.startSurahNumber && ayah.numberInSurah < nextJuz.startAyah)
                    afterStart && beforeEnd
                }.ifEmpty { ayahs }
            }
        }
    }

    private fun hasMoreSurahsInJuz(currentSurahNumber: Int, juzNumber: Int): Boolean {
        val nextJuz = QuranCatalog.ajza.firstOrNull { it.number == juzNumber + 1 }
        return if (nextJuz == null) {
            currentSurahNumber < 114
        } else {
            currentSurahNumber < nextJuz.startSurahNumber ||
                (currentSurahNumber == nextJuz.startSurahNumber && nextJuz.startAyah > 1)
        }
    }

    private fun findLastRevealedBeforeAyah(
        tokens: List<TasmeeWordToken>,
        targetAyahNumber: Int,
        includeBasmalaAtStart: Boolean
    ): Int {
        if (tokens.isEmpty() || (targetAyahNumber <= 1 && includeBasmalaAtStart)) return -1
        val idx = tokens.indexOfFirst { !it.isBasmalaToken && it.ayahNumber >= targetAyahNumber && it.isSpeakable }
        return if (idx <= 0) -1 else idx - 1
    }

    private fun findAyahIndex(ayahs: List<Ayah>, ayahNumber: Int): Int =
        ayahs.indexOfFirst { it.numberInSurah == ayahNumber }.coerceAtLeast(0)

    override fun onCleared() {
        super.onCleared()
        stopTimerAndEngine()
        speechEngine.release()
    }
}
