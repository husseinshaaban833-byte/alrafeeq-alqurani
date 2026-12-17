package com.example.memorization

import androidx.compose.runtime.Immutable
import com.example.data.local.QuranCatalog
import com.example.util.ArabicTextUtils

enum class TasmeeSessionMode(
    val arabicLabel: String,
    val shortLabel: String,
    val description: String
) {
    HIDE_ALL(
        arabicLabel = "اختبار بإخفاء كامل",
        shortLabel = "إخفاء كامل",
        description = "إخفاء النص كسطور فارغة وكشفه كلمة بكلمة عند التلاوة الصحيحة"
    ),
    REVIEW_VISIBLE(
        arabicLabel = "مراجعة بإظهار النص",
        shortLabel = "مراجعة ظاهرة",
        description = "إظهار النص كاملاً مع تمييز الكلمة الحالية باللون الأزرق"
    );

    companion object {
        fun fromRaw(raw: String?): TasmeeSessionMode =
            entries.firstOrNull { it.name == raw } ?: HIDE_ALL
    }
}

enum class TasmeeScopeType(val arabicLabel: String) {
    CURRENT_PAGE("الصفحة الحالية"),
    SURAH("سورة كاملة"),
    PAGE("صفحة من المصحف"),
    JUZ("جزء كامل"),
    AYAH_RANGE("نطاق آيات")
}

@Immutable
data class TasmeeScope(
    val type: TasmeeScopeType = TasmeeScopeType.SURAH,
    val surahNumber: Int = 1,
    val startAyah: Int = 1,
    val endAyah: Int = 7,
    val pageNumber: Int = 1,
    val juzNumber: Int = 1
) {
    fun displayTitle(): String {
        val surahName = QuranCatalog.getSurah(surahNumber).arabicName
        return when (type) {
            TasmeeScopeType.CURRENT_PAGE -> "صفحة ${ArabicTextUtils.toArabicDigits(pageNumber)} • سورة $surahName"
            TasmeeScopeType.SURAH -> "سورة $surahName"
            TasmeeScopeType.PAGE -> "صفحة ${ArabicTextUtils.toArabicDigits(pageNumber)} (سورة $surahName)"
            TasmeeScopeType.JUZ -> "الجزء ${ArabicTextUtils.toArabicDigits(juzNumber)}"
            TasmeeScopeType.AYAH_RANGE ->
                "سورة $surahName (${ArabicTextUtils.toArabicDigits(startAyah)}–${ArabicTextUtils.toArabicDigits(endAyah)})"
        }
    }
}

enum class TasmeePlaybackStatus {
    IDLE,
    LISTENING,
    PAUSED
}

enum class TasmeeWordVisibilityState {
    HIDDEN_PLACEHOLDER,
    CURRENT_ACTIVE,
    REVEALED_CONFIRMED
}

@Immutable
data class TasmeeWordToken(
    val globalIndex: Int,
    val surahNumber: Int,
    val ayahNumber: Int,
    val pageNumber: Int,
    val rawWord: String,
    val normalizedWord: String,
    val skeletonWord: String,
    val isSpeakable: Boolean,
    val isBasmalaToken: Boolean = false,
    val baseLetterCount: Int
)

@Immutable
data class TasmeeMistakeEntry(
    val ayahNumber: Int,
    val expectedWord: String,
    val spokenWord: String,
    val timestampSeconds: Int
)

@Immutable
data class TasmeeSessionRecord(
    val id: String,
    val timestampMillis: Long,
    val scopeTitle: String,
    val surahNumber: Int,
    val pageNumber: Int,
    val mistakesCount: Int,
    val durationSeconds: Long,
    val revealedWordsCount: Int,
    val totalWordsCount: Int,
    val modeName: String
)

@Immutable
data class TasmeePreferences(
    val defaultMode: TasmeeSessionMode = TasmeeSessionMode.HIDE_ALL,
    val autoScrollNextPage: Boolean = true,
    val strictWordOrder: Boolean = false,
    val allowSkipBasmala: Boolean = true,
    val vibrateOnMistake: Boolean = true
)

@Immutable
data class TasmeeUiState(
    val isSessionActive: Boolean = false,
    val status: TasmeePlaybackStatus = TasmeePlaybackStatus.IDLE,
    val mode: TasmeeSessionMode = TasmeeSessionMode.HIDE_ALL,
    val scope: TasmeeScope = TasmeeScope(),
    val currentSurahNumber: Int = 1,
    val currentSurahName: String = "الفاتحة",
    val currentPageNumber: Int = 1,
    val currentAyahNumber: Int = 1,
    val currentAyahIndex: Int = 0,
    val lastRevealedWordIndex: Int = -1,
    val provisionalWordIndex: Int = -1,
    val activeWordIndex: Int = 0,
    val mistakeCount: Int = 0,
    val mistakesLog: List<TasmeeMistakeEntry> = emptyList(),
    val elapsedSeconds: Int = 0,
    val partialRecognizedText: String = "",
    val statusHint: String = "",
    val permissionDenied: Boolean = false,
    val showCompletedBanner: Boolean = false,
    val tokens: List<TasmeeWordToken> = emptyList(),
    val basmalaStartIndex: Int = -1,
    val basmalaEndIndex: Int = -1,
    val history: List<TasmeeSessionRecord> = emptyList(),
    val preferences: TasmeePreferences = TasmeePreferences()
) {
    val totalSpeakableWords: Int
        get() = tokens.count { it.isSpeakable }

    val revealedSpeakableWords: Int
        get() = tokens.count { it.isSpeakable && it.globalIndex <= lastRevealedWordIndex }

    fun visibilityFor(tokenGlobalIndex: Int): TasmeeWordVisibilityState {
        if (!isSessionActive) return TasmeeWordVisibilityState.REVEALED_CONFIRMED
        if (mode == TasmeeSessionMode.REVIEW_VISIBLE) {
            return when {
                tokenGlobalIndex == activeWordIndex -> TasmeeWordVisibilityState.CURRENT_ACTIVE
                else -> TasmeeWordVisibilityState.REVEALED_CONFIRMED
            }
        }
        return when {
            tokenGlobalIndex == provisionalWordIndex -> TasmeeWordVisibilityState.CURRENT_ACTIVE
            tokenGlobalIndex <= lastRevealedWordIndex -> TasmeeWordVisibilityState.REVEALED_CONFIRMED
            else -> TasmeeWordVisibilityState.HIDDEN_PLACEHOLDER
        }
    }
}
