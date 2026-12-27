package com.example.radio.livetracking

/**
 * High-level recognition lifecycle states displayed in the Radio Live Tracking card
 * and used to gate automatic Mushaf highlighting and scrolling.
 */
enum class LiveTrackingStatus(val arabicMessage: String) {
    IDLE("شغّل الإذاعة لبدء التعرف التلقائي على التلاوة"),
    PREPARING_INDEX("جارٍ تجهيز فهرس الآيات للمطابقة الدقيقة..."),
    LISTENING("جارٍ الاستماع إلى التلاوة..."),
    IDENTIFYING("جارٍ تحليل الصوت ومطابقة الآيات..."),
    CONFIRMED("تم التعرف على الآية"),
    LOW_CONFIDENCE("جارٍ التحقق من موضع التلاوة..."),
    NON_QURAN_CONTENT("لا توجد تلاوة قرآنية حالياً"),
    SYNC_REVERIFYING("جارٍ إعادة التحقق من موضع التلاوة..."),
    UNAVAILABLE("تعذر التقاط الصوت من هذا البث المباشر"),
    ERROR("تعذر إتمام التحليل مؤقتاً")
}

/**
 * Recitation flow signal inferred by AI and confirmed by the local Quran sequence matcher.
 */
enum class RecitationSignal {
    NORMAL,
    REPEATED,
    BACKTRACKED,
    STOPPED_MID_AYAH,
    SURAH_TRANSITION,
    NON_QURAN,
    UNCLEAR;

    companion object {
        fun fromRaw(raw: String?): RecitationSignal = when (raw?.trim()?.lowercase()) {
            "normal" -> NORMAL
            "repeated" -> REPEATED
            "backtracked" -> BACKTRACKED
            "stopped_mid_ayah" -> STOPPED_MID_AYAH
            "surah_transition" -> SURAH_TRANSITION
            "non_quran" -> NON_QURAN
            else -> UNCLEAR
        }
    }
}

/**
 * Reserved data contract for future verified word-level alignment during live radio playback.
 * Never populated with synthetic or timer-guessed timings.
 */
data class WordAlignmentSegment(
    val wordIndex: Int,
    val startOffsetMs: Long,
    val endOffsetMs: Long,
    val confidence: Float
)

/**
 * User-controlled preferences for Smart Quran Live Tracking.
 */
data class LiveTrackingSettings(
    val autoRecognizeEnabled: Boolean = true,
    val highlightAyahEnabled: Boolean = true,
    val followInMushafEnabled: Boolean = true,
    val autoTurnPagesEnabled: Boolean = true,
    val keepMushafSyncedEnabled: Boolean = true
)

/**
 * Verified recognition result linked strictly to the originating radio station and session.
 * All displayed Quranic text, page, and juz values MUST come from the trusted local Quran database.
 */
data class LiveRecognitionResult(
    val stationId: String,
    val sessionId: String,
    val surahNumber: Int,
    val ayahNumber: Int,
    val surahName: String,
    val ayahUthmaniText: String,
    val juzNumber: Int,
    val pageNumber: Int,
    val confidence: Float,
    val signal: RecitationSignal = RecitationSignal.NORMAL,
    val audioChunkTimestampMs: Long,
    val recognizedAtMs: Long,
    val transcriptSnippet: String = "",
    val wordAlignments: List<WordAlignmentSegment> = emptyList()
)

/**
 * Snapshot exposed to both RadioScreen and MushafScreen.
 */
data class LiveTrackingUiState(
    val status: LiveTrackingStatus = LiveTrackingStatus.IDLE,
    val settings: LiveTrackingSettings = LiveTrackingSettings(),
    val activeStationId: String? = null,
    val activeStationName: String? = null,
    val activeSessionId: String? = null,
    val isFollowModeActive: Boolean = false,
    val currentConfirmed: LiveRecognitionResult? = null,
    val pendingTranscript: String = "",
    val statusMessageArabic: String = LiveTrackingStatus.IDLE.arabicMessage,
    val lastCandidateConfidence: Float = 0f,
    val estimatedLatencyMs: Long = 0L,
    val indexedAyahCount: Int = 0,
    val errorDetail: String? = null,
    val chunksAnalyzed: Int = 0,
    val consecutiveUncertainCount: Int = 0
) {
    /**
     * Only highlights in Mushaf when the radio is actively tracking the same session
     * and the user kept the highlight toggle enabled.
     */
    fun activeHighlightForMushaf(): LiveRecognitionResult? {
        if (!settings.highlightAyahEnabled) return null
        val confirmed = currentConfirmed ?: return null
        if (confirmed.stationId != activeStationId || confirmed.sessionId != activeSessionId) {
            return null
        }
        return when (status) {
            LiveTrackingStatus.CONFIRMED,
            LiveTrackingStatus.LISTENING,
            LiveTrackingStatus.IDENTIFYING,
            LiveTrackingStatus.LOW_CONFIDENCE,
            LiveTrackingStatus.SYNC_REVERIFYING -> confirmed
            else -> null
        }
    }

    /**
     * Only drives automatic Mushaf scroll/page/surah navigation on verified CONFIRMED results.
     */
    fun shouldAutoFollowTo(result: LiveRecognitionResult?): Boolean {
        if (result == null) return false
        if (!isFollowModeActive) return false
        if (!settings.followInMushafEnabled || !settings.keepMushafSyncedEnabled) return false
        if (status != LiveTrackingStatus.CONFIRMED) return false
        return result.stationId == activeStationId && result.sessionId == activeSessionId
    }
}
