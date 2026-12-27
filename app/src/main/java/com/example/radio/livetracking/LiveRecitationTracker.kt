package com.example.radio.livetracking

import android.content.Context
import android.util.Log
import com.example.data.local.OfflineQuranData
import com.example.data.local.QuranCatalog
import com.example.data.local.db.CachedAyahEntity
import com.example.data.local.db.QuranAppDatabase
import com.example.data.model.Ayah
import com.example.util.ArabicTextUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

/**
 * Coordinates live Quran Radio audio capture, Gemini multimodal transcription,
 * trusted local Quran verse matching, and strict session isolation.
 *
 * Guarantees:
 * - Zero overlapping AI requests (single sequential analysis loop).
 * - Immediate cancellation and state clearing on station switch or radio stop.
 * - Stale results from an older station/session are strictly discarded.
 * - Displayed Ayah text, page, and juz always come from the verified Quran index.
 */
class LiveRecitationTracker(
    private val context: Context,
    private val scope: CoroutineScope,
    private val settingsStore: LiveTrackingSettingsStore = LiveTrackingSettingsStore(context),
    private val capturer: LiveStreamAudioCapturer = LiveStreamAudioCapturer(),
    private val analyzer: GeminiRecitationAnalyzer = GeminiRecitationAnalyzer(context)
) {
    private val _uiState = MutableStateFlow(LiveTrackingUiState())
    val uiState: StateFlow<LiveTrackingUiState> = _uiState.asStateFlow()

    private val indexMutex = Mutex()
    private var matcher: QuranVerseMatcher? = null
    private var indexedAyahs: List<Ayah> = emptyList()
    private var fullIndexFetchAttempted = false

    private var activeTrackingJob: Job? = null
    private var activeStationId: String? = null
    private var activeStationName: String? = null
    private var activeStreamUrl: String? = null
    private var activeSessionId: String? = null
    private var lastConfirmedResult: LiveRecognitionResult? = null
    private var isRadioPlaying: Boolean = false

    init {
        scope.launch {
            settingsStore.settingsFlow.collect { savedSettings ->
                val prevAuto = _uiState.value.settings.autoRecognizeEnabled
                _uiState.update { it.copy(settings = savedSettings) }
                if (!savedSettings.autoRecognizeEnabled && activeTrackingJob != null) {
                    stopTrackingLoop(keepLastConfirmed = false, message = "التعرف التلقائي متوقف من الإعدادات")
                } else if (savedSettings.autoRecognizeEnabled && !prevAuto && isRadioPlaying) {
                    restartLoopIfEligible()
                }
            }
        }
    }

    /**
     * Synchronizes tracker lifecycle with RadioViewModel's playback status and station changes.
     */
    fun onPlaybackContextChanged(
        stationId: String?,
        stationName: String?,
        streamUrl: String?,
        isPlaying: Boolean
    ) {
        val stationChanged = stationId != activeStationId || streamUrl != activeStreamUrl
        isRadioPlaying = isPlaying

        if (stationId.isNullOrBlank() || streamUrl.isNullOrBlank() || !isPlaying) {
            if (stationChanged) {
                activeStationId = stationId
                activeStationName = stationName
                activeStreamUrl = streamUrl
                lastConfirmedResult = null
                activeSessionId = null
            }
            stopTrackingLoop(
                keepLastConfirmed = false,
                message = LiveTrackingStatus.IDLE.arabicMessage
            )
            return
        }

        if (stationChanged || activeTrackingJob?.isActive != true) {
            if (stationChanged) {
                // Hard session reset when switching radio stations so results never mix
                lastConfirmedResult = null
                activeSessionId = UUID.randomUUID().toString()
            } else if (activeSessionId == null) {
                activeSessionId = UUID.randomUUID().toString()
            }
            activeStationId = stationId
            activeStationName = stationName
            activeStreamUrl = streamUrl
            restartLoopIfEligible()
        }
    }

    fun setFollowModeActive(active: Boolean) {
        _uiState.update { it.copy(isFollowModeActive = active) }
    }

    fun toggleFollowMode(): Boolean {
        var nowActive = false
        _uiState.update { state ->
            nowActive = !state.isFollowModeActive
            state.copy(isFollowModeActive = nowActive)
        }
        return nowActive
    }

    fun updateSettings(transform: (LiveTrackingSettings) -> LiveTrackingSettings) {
        val next = transform(_uiState.value.settings)
        _uiState.update { it.copy(settings = next) }
        scope.launch {
            settingsStore.update(next)
        }
        if (!next.autoRecognizeEnabled) {
            stopTrackingLoop(keepLastConfirmed = false, message = "التعرف التلقائي متوقف من الإعدادات")
        } else if (isRadioPlaying) {
            restartLoopIfEligible()
        }
    }

    fun retryNow() {
        fullIndexFetchAttempted = false
        if (isRadioPlaying && !activeStationId.isNullOrBlank() && !activeStreamUrl.isNullOrBlank()) {
            restartLoopIfEligible()
        }
    }

    fun stopAll() {
        isRadioPlaying = false
        stopTrackingLoop(keepLastConfirmed = false, message = LiveTrackingStatus.IDLE.arabicMessage)
    }

    private fun stopTrackingLoop(keepLastConfirmed: Boolean, message: String) {
        activeTrackingJob?.cancel()
        activeTrackingJob = null
        if (!keepLastConfirmed) {
            lastConfirmedResult = null
        }
        _uiState.update { state ->
            state.copy(
                status = LiveTrackingStatus.IDLE,
                activeStationId = activeStationId,
                activeStationName = activeStationName,
                activeSessionId = activeSessionId,
                currentConfirmed = if (keepLastConfirmed) lastConfirmedResult else null,
                pendingTranscript = "",
                statusMessageArabic = message,
                errorDetail = null,
                consecutiveUncertainCount = 0
            )
        }
    }

    private fun restartLoopIfEligible() {
        activeTrackingJob?.cancel()
        activeTrackingJob = null

        if (!isRadioPlaying || !_uiState.value.settings.autoRecognizeEnabled) return
        val stationId = activeStationId ?: return
        val stationName = activeStationName
        val streamUrl = activeStreamUrl ?: return
        val sessionId = activeSessionId ?: UUID.randomUUID().toString().also { activeSessionId = it }

        activeTrackingJob = scope.launch {
            runTrackingSession(
                stationId = stationId,
                stationName = stationName,
                streamUrl = streamUrl,
                sessionId = sessionId
            )
        }
    }

    private fun isSessionStillActive(stationId: String, sessionId: String): Boolean {
        return isRadioPlaying &&
            activeStationId == stationId &&
            activeSessionId == sessionId &&
            _uiState.value.settings.autoRecognizeEnabled
    }

    private suspend fun runTrackingSession(
        stationId: String,
        stationName: String?,
        streamUrl: String,
        sessionId: String
    ) {
        // Phase 1: Load local verified Quran index (and fetch lightweight full Uthmani index once if needed)
        _uiState.update {
            it.copy(
                status = LiveTrackingStatus.PREPARING_INDEX,
                activeStationId = stationId,
                activeStationName = stationName,
                activeSessionId = sessionId,
                statusMessageArabic = LiveTrackingStatus.PREPARING_INDEX.arabicMessage,
                errorDetail = null,
                pendingTranscript = ""
            )
        }

        val currentMatcher = ensureMatcherLoaded()
        if (!isSessionStillActive(stationId, sessionId)) return

        _uiState.update {
            it.copy(
                indexedAyahCount = currentMatcher.size,
                status = LiveTrackingStatus.LISTENING,
                statusMessageArabic = LiveTrackingStatus.LISTENING.arabicMessage
            )
        }

        var consecutiveUncertain = 0
        var chunksCount = 0

        // Phase 2: Sequential, non-overlapping capture -> analyze -> match loop
        while (scope.isActive && isSessionStillActive(stationId, sessionId)) {
            val captureResult = capturer.captureChunk(streamUrl)
            if (!isSessionStillActive(stationId, sessionId)) return

            when (captureResult) {
                is LiveStreamAudioCapturer.CaptureResult.Unavailable -> {
                    _uiState.update {
                        it.copy(
                            status = LiveTrackingStatus.UNAVAILABLE,
                            statusMessageArabic = LiveTrackingStatus.UNAVAILABLE.arabicMessage,
                            errorDetail = captureResult.reasonArabic
                        )
                    }
                    // Don't hammer uncapturable streams endlessly
                    return
                }
                is LiveStreamAudioCapturer.CaptureResult.Error -> {
                    consecutiveUncertain++
                    _uiState.update {
                        it.copy(
                            status = LiveTrackingStatus.ERROR,
                            statusMessageArabic = "جارٍ إعادة محاولة التقاط البث الصوتي...",
                            errorDetail = captureResult.reasonArabic,
                            consecutiveUncertainCount = consecutiveUncertain
                        )
                    }
                    delay(RETRY_AFTER_ERROR_MS)
                    continue
                }
                is LiveStreamAudioCapturer.CaptureResult.Success -> {
                    val chunk = captureResult.chunk
                    _uiState.update {
                        it.copy(
                            status = LiveTrackingStatus.IDENTIFYING,
                            statusMessageArabic = LiveTrackingStatus.IDENTIFYING.arabicMessage,
                            errorDetail = null
                        )
                    }

                    val prevPair = lastConfirmedResult?.takeIf {
                        it.stationId == stationId && it.sessionId == sessionId
                    }?.let { it.surahNumber to it.ayahNumber }

                    val aiResult = analyzer.analyzeAudioChunk(chunk, prevPair)
                    if (!isSessionStillActive(stationId, sessionId)) return

                    when (aiResult) {
                        is GeminiRecitationAnalyzer.AnalysisResult.Error -> {
                            consecutiveUncertain++
                            _uiState.update {
                                it.copy(
                                    status = if (aiResult.isAuthOrConfigIssue) LiveTrackingStatus.UNAVAILABLE else LiveTrackingStatus.ERROR,
                                    statusMessageArabic = if (aiResult.isAuthOrConfigIssue) aiResult.messageArabic else "جارٍ إعادة التحقق من موضع التلاوة...",
                                    errorDetail = aiResult.messageArabic,
                                    consecutiveUncertainCount = consecutiveUncertain
                                )
                            }
                            if (aiResult.isAuthOrConfigIssue) return
                            delay(RETRY_AFTER_ERROR_MS)
                            continue
                        }
                        is GeminiRecitationAnalyzer.AnalysisResult.Success -> {
                            chunksCount++
                            val output = aiResult.output
                            val recognizedAt = System.currentTimeMillis()
                            val latencyMs = (recognizedAt - chunk.captureStartedAtMs).coerceAtLeast(0L)

                            val outcome = currentMatcher.match(
                                heardArabicText = output.heardArabicText,
                                isQuranRecitation = output.isQuranRecitation,
                                aiConfidence = output.confidence,
                                surahHint = output.surahNumberHint,
                                ayahHint = output.ayahNumberHint,
                                aiSignal = output.signal,
                                previousConfirmed = prevPair
                            )
                            if (!isSessionStillActive(stationId, sessionId)) return

                            when (outcome) {
                                is QuranVerseMatcher.MatchOutcome.NonQuran -> {
                                    consecutiveUncertain = 0
                                    _uiState.update {
                                        it.copy(
                                            status = LiveTrackingStatus.NON_QURAN_CONTENT,
                                            statusMessageArabic = outcome.reason,
                                            pendingTranscript = "",
                                            estimatedLatencyMs = latencyMs,
                                            chunksAnalyzed = chunksCount,
                                            consecutiveUncertainCount = 0
                                        )
                                    }
                                    delay(NON_QURAN_POLL_INTERVAL_MS)
                                }
                                is QuranVerseMatcher.MatchOutcome.LowConfidence -> {
                                    consecutiveUncertain++
                                    val nextStatus = if (consecutiveUncertain >= 3) {
                                        LiveTrackingStatus.SYNC_REVERIFYING
                                    } else {
                                        LiveTrackingStatus.LOW_CONFIDENCE
                                    }
                                    val msg = if (consecutiveUncertain >= 3) {
                                        LiveTrackingStatus.SYNC_REVERIFYING.arabicMessage
                                    } else {
                                        outcome.reason
                                    }
                                    // Preserve lastConfirmedResult strictly WITHOUT attributing it to current audio
                                    _uiState.update {
                                        it.copy(
                                            status = nextStatus,
                                            statusMessageArabic = msg,
                                            pendingTranscript = output.heardArabicText.take(120),
                                            lastCandidateConfidence = outcome.bestScore,
                                            estimatedLatencyMs = latencyMs,
                                            chunksAnalyzed = chunksCount,
                                            consecutiveUncertainCount = consecutiveUncertain
                                        )
                                    }
                                    delay(LOOP_BREATH_MS)
                                }
                                is QuranVerseMatcher.MatchOutcome.Confirmed -> {
                                    consecutiveUncertain = 0
                                    val confirmed = LiveRecognitionResult(
                                        stationId = stationId,
                                        sessionId = sessionId,
                                        surahNumber = outcome.ayah.surahNumber,
                                        ayahNumber = outcome.ayah.numberInSurah,
                                        surahName = outcome.ayah.surahName.ifBlank {
                                            QuranCatalog.getSurah(outcome.ayah.surahNumber).arabicName
                                        },
                                        ayahUthmaniText = outcome.ayah.textUthmani,
                                        juzNumber = outcome.ayah.juz.coerceIn(1, 30),
                                        pageNumber = outcome.ayah.page.coerceIn(1, 604),
                                        confidence = outcome.confidence,
                                        signal = outcome.signal,
                                        audioChunkTimestampMs = chunk.captureStartedAtMs,
                                        recognizedAtMs = recognizedAt,
                                        transcriptSnippet = output.heardArabicText.take(160),
                                        wordAlignments = emptyList()
                                    )
                                    lastConfirmedResult = confirmed
                                    _uiState.update {
                                        it.copy(
                                            status = LiveTrackingStatus.CONFIRMED,
                                            currentConfirmed = confirmed,
                                            pendingTranscript = "",
                                            statusMessageArabic = LiveTrackingStatus.CONFIRMED.arabicMessage,
                                            lastCandidateConfidence = outcome.confidence,
                                            estimatedLatencyMs = latencyMs,
                                            chunksAnalyzed = chunksCount,
                                            consecutiveUncertainCount = 0,
                                            errorDetail = null
                                        )
                                    }
                                    delay(LOOP_BREATH_MS)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private suspend fun ensureMatcherLoaded(): QuranVerseMatcher = indexMutex.withLock {
        val current = matcher
        if (current != null && current.size >= FULL_QURAN_MIN_AYAHS) {
            return@withLock current
        }

        val loaded = withContext(Dispatchers.IO) {
            val map = LinkedHashMap<Pair<Int, Int>, Ayah>(6300)

            // 1. Seed with bundled offline ayahs
            OfflineQuranData.getAllOfflineAyahs().forEach { a ->
                map[a.surahNumber to a.numberInSurah] = a
            }

            // 2. Load any Room-cached ayahs (full authentic text/page/juz)
            runCatching {
                val dao = QuranAppDatabase.getInstance(context).quranLocalDao()
                dao.getAllCachedAyahs().forEach { entity ->
                    map[entity.surahNumber to entity.numberInSurah] = entity.toAyah()
                }
            }.onFailure { Log.w(TAG, "Unable to read Room ayahs for live index", it) }

            // 3. Load dedicated lightweight Uthmani live-tracking cache file if present
            val indexFile = File(File(context.filesDir, INDEX_DIR_NAME), INDEX_FILE_NAME)
            if (map.size < FULL_QURAN_MIN_AYAHS && indexFile.exists()) {
                runCatching {
                    parseCompactUthmaniIndex(indexFile.readText(Charsets.UTF_8)).forEach { a ->
                        map.putIfAbsent(a.surahNumber to a.numberInSurah, a)
                    }
                }.onFailure { Log.w(TAG, "Unable to parse cached Uthmani live index", it) }
            }

            // 4. If still incomplete, download lightweight quran-uthmani once (does NOT pollute Room tafsir rows)
            if (map.size < FULL_QURAN_MIN_AYAHS && !fullIndexFetchAttempted) {
                fullIndexFetchAttempted = true
                val fetched = fetchAndCacheLightweightUthmaniIndex(indexFile)
                fetched.forEach { a ->
                    map.putIfAbsent(a.surahNumber to a.numberInSurah, a)
                }
            }

            map.values.toList()
        }

        indexedAyahs = loaded
        val built = QuranVerseMatcher(loaded)
        matcher = built
        built
    }

    private fun fetchAndCacheLightweightUthmaniIndex(targetFile: File): List<Ayah> {
        return try {
            val conn = (URL(FULL_UTHMANI_ENDPOINT).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 25_000
                requestMethod = "GET"
            }
            val body = try {
                if (conn.responseCode !in 200..299) return emptyList()
                conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            } finally {
                conn.disconnect()
            }

            val root = JSONObject(body)
            val surahs = root.getJSONObject("data").getJSONArray("surahs")
            val compactArray = JSONArray()
            val result = ArrayList<Ayah>(6236)

            for (sIdx in 0 until surahs.length()) {
                val sObj = surahs.getJSONObject(sIdx)
                val surahNum = sObj.optInt("number", sIdx + 1)
                val surahName = QuranCatalog.getSurah(surahNum).arabicName
                val ayahs = sObj.getJSONArray("ayahs")
                for (aIdx in 0 until ayahs.length()) {
                    val aObj = ayahs.getJSONObject(aIdx)
                    val numberInSurah = aObj.optInt("numberInSurah", aIdx + 1)
                    val globalNum = aObj.optInt("number", QuranCatalog.getGlobalAyahNumber(surahNum, numberInSurah))
                    val page = aObj.optInt("page", 1)
                    val juz = aObj.optInt("juz", 1)
                    val cleanedText = ArabicTextUtils.stripLeadingBasmalaIfPresent(
                        surahNumber = surahNum,
                        ayahNumberInSurah = numberInSurah,
                        text = aObj.optString("text", "")
                    )
                    if (cleanedText.isBlank()) continue
                    val ayah = Ayah(
                        globalNumber = globalNum,
                        surahNumber = surahNum,
                        surahName = surahName,
                        numberInSurah = numberInSurah,
                        page = page,
                        juz = juz,
                        textUthmani = cleanedText,
                        tafsirMuyassar = "",
                        translationEn = "",
                        wordMeaning = ""
                    )
                    result.add(ayah)
                    compactArray.put(
                        JSONArray()
                            .put(globalNum)
                            .put(surahNum)
                            .put(numberInSurah)
                            .put(page)
                            .put(juz)
                            .put(cleanedText)
                    )
                }
            }

            if (result.size >= FULL_QURAN_MIN_AYAHS) {
                runCatching {
                    targetFile.parentFile?.mkdirs()
                    targetFile.writeText(compactArray.toString(), Charsets.UTF_8)
                }
            }
            result
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Unable to fetch lightweight full Uthmani index", e)
            emptyList()
        }
    }

    private fun parseCompactUthmaniIndex(raw: String): List<Ayah> {
        val arr = JSONArray(raw)
        val list = ArrayList<Ayah>(arr.length())
        for (i in 0 until arr.length()) {
            val row = arr.optJSONArray(i) ?: continue
            if (row.length() < 6) continue
            val surahNum = row.optInt(1)
            list.add(
                Ayah(
                    globalNumber = row.optInt(0),
                    surahNumber = surahNum,
                    surahName = QuranCatalog.getSurah(surahNum).arabicName,
                    numberInSurah = row.optInt(2),
                    page = row.optInt(3, 1),
                    juz = row.optInt(4, 1),
                    textUthmani = row.optString(5),
                    tafsirMuyassar = "",
                    translationEn = "",
                    wordMeaning = ""
                )
            )
        }
        return list
    }

    private fun CachedAyahEntity.toAyah(): Ayah = Ayah(
        globalNumber = globalNumber,
        surahNumber = surahNumber,
        surahName = surahName,
        numberInSurah = numberInSurah,
        page = page,
        juz = juz,
        textUthmani = ArabicTextUtils.stripLeadingBasmalaIfPresent(
            surahNumber = surahNumber,
            ayahNumberInSurah = numberInSurah,
            text = textUthmani
        ),
        tafsirMuyassar = tafsirMuyassar,
        translationEn = translationEn,
        wordMeaning = wordMeaning
    )

    companion object {
        private const val TAG = "LiveRecitationTracker"
        private const val FULL_QURAN_MIN_AYAHS = 6000
        private const val INDEX_DIR_NAME = "quran_live_index"
        private const val INDEX_FILE_NAME = "uthmani_index.json"
        private const val FULL_UTHMANI_ENDPOINT = "https://api.alquran.cloud/v1/quran/quran-uthmani"
        private const val LOOP_BREATH_MS = 1_200L
        private const val NON_QURAN_POLL_INTERVAL_MS = 6_000L
        private const val RETRY_AFTER_ERROR_MS = 4_500L
    }
}
