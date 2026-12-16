package com.example.tajweed

import android.app.Application
import android.speech.tts.TextToSpeech
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

data class TajweedUiState(
    val activeTab: TajweedGuideTab = TajweedGuideTab.HOME,
    val openedLessonId: String? = null,
    val activeQuizTitle: String? = null,
    val activeQuizKey: String? = null,
    val activeQuizQuestions: List<TajweedPracticeQuestion> = emptyList(),
    val markCompleteOnQuizPassLessonId: String? = null,
    val searchQuery: String = "",
    val selectedCategory: TajweedCategory? = null,
    val selectedDifficulty: TajweedDifficulty? = null,
    val showBookmarkedOnly: Boolean = false,
    val selectedPracticeType: TajweedPracticeType? = null,
    val ttsReady: Boolean = false,
    val progress: TajweedProgressState = TajweedProgressState(),
    val statusBanner: String? = null
) {
    val allLessons: List<TajweedLesson>
        get() = TajweedCurriculum.lessons

    val filteredLessons: List<TajweedLesson>
        get() = TajweedCurriculum.filterLessons(
            query = searchQuery,
            category = selectedCategory,
            difficulty = selectedDifficulty,
            bookmarkedOnly = showBookmarkedOnly,
            bookmarkedIds = progress.bookmarkedLessonIds
        )

    val lastVisitedLesson: TajweedLesson?
        get() = TajweedCurriculum.findLesson(progress.lastVisitedLessonId)

    val mostStudiedLessons: List<TajweedLesson>
        get() = TajweedCurriculum.mostStudiedLessons(progress.lessonStudyCounts, limit = 5)

    val suggestedLessons: List<TajweedLesson>
        get() = TajweedCurriculum.suggestedNextLessons(progress.completedLessonIds, limit = 3)

    val completionFraction: Float
        get() = if (allLessons.isEmpty()) 0f
        else progress.completedLessonIds.size.toFloat() / allLessons.size.toFloat()

    val completionPercent: Int
        get() = (completionFraction * 100f).toInt().coerceIn(0, 100)

    val filteredPracticeQuestions: List<TajweedPracticeQuestion>
        get() = TajweedPracticeCurriculum.practiceQuestions.filter { q ->
            val matchesCat = selectedCategory == null || q.category == selectedCategory
            val matchesType = selectedPracticeType == null || q.type == selectedPracticeType
            matchesCat && matchesType
        }
}

class TajweedViewModel(
    application: Application,
    private val progressDataStore: TajweedProgressDataStore = TajweedProgressDataStore(application.applicationContext)
) : AndroidViewModel(application) {

    constructor(application: Application) : this(
        application = application,
        progressDataStore = TajweedProgressDataStore(application.applicationContext)
    )

    private val _uiState = MutableStateFlow(TajweedUiState())
    val uiState: StateFlow<TajweedUiState> = _uiState.asStateFlow()

    private var ttsEngine: TextToSpeech? = null

    init {
        viewModelScope.launch {
            progressDataStore.progressFlow.collect { prog ->
                _uiState.update { it.copy(progress = prog) }
            }
        }
        initTtsSafely(application)
    }

    private fun initTtsSafely(application: Application) {
        runCatching {
            lateinit var engine: TextToSpeech
            engine = TextToSpeech(application.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val arRes = engine.setLanguage(Locale("ar", "SA"))
                    val fallbackRes = if (arRes == TextToSpeech.LANG_MISSING_DATA || arRes == TextToSpeech.LANG_NOT_SUPPORTED) {
                        engine.setLanguage(Locale("ar"))
                    } else {
                        arRes
                    }
                    engine.setSpeechRate(0.84f)
                    val ok = fallbackRes != TextToSpeech.LANG_MISSING_DATA && fallbackRes != TextToSpeech.LANG_NOT_SUPPORTED
                    _uiState.update { it.copy(ttsReady = ok) }
                }
            }
            ttsEngine = engine
        }
    }

    fun selectTab(tab: TajweedGuideTab) {
        _uiState.update { it.copy(activeTab = tab, openedLessonId = null, activeQuizKey = null) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectCategory(category: TajweedCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun selectDifficulty(difficulty: TajweedDifficulty?) {
        _uiState.update { it.copy(selectedDifficulty = difficulty) }
    }

    fun toggleBookmarkedOnly() {
        _uiState.update { it.copy(showBookmarkedOnly = !it.showBookmarkedOnly) }
    }

    fun selectPracticeType(type: TajweedPracticeType?) {
        _uiState.update { it.copy(selectedPracticeType = type) }
    }

    fun openLesson(lessonId: String) {
        _uiState.update {
            it.copy(
                openedLessonId = lessonId,
                activeQuizKey = null
            )
        }
        viewModelScope.launch {
            progressDataStore.recordLessonVisit(lessonId)
        }
    }

    fun closeLesson() {
        _uiState.update { it.copy(openedLessonId = null) }
    }

    fun openShortLessonQuiz(lesson: TajweedLesson) {
        _uiState.update {
            it.copy(
                activeQuizTitle = "اختبار قصير: ${lesson.title}",
                activeQuizKey = "lesson_${lesson.id}",
                activeQuizQuestions = lesson.shortQuiz,
                markCompleteOnQuizPassLessonId = lesson.id
            )
        }
    }

    fun openUnitComprehensiveExam(category: TajweedCategory) {
        val questions = TajweedPracticeCurriculum.comprehensiveExamForUnit(category)
        _uiState.update {
            it.copy(
                activeQuizTitle = "اختبار الوحدة الشامل: ${category.shortTitle}",
                activeQuizKey = "unit_${category.name}",
                activeQuizQuestions = questions,
                markCompleteOnQuizPassLessonId = null
            )
        }
    }

    fun closeQuiz() {
        _uiState.update {
            it.copy(
                activeQuizTitle = null,
                activeQuizKey = null,
                activeQuizQuestions = emptyList(),
                markCompleteOnQuizPassLessonId = null
            )
        }
    }

    fun toggleLessonCompleted(lessonId: String) {
        val currentlyCompleted = lessonId in _uiState.value.progress.completedLessonIds
        viewModelScope.launch {
            progressDataStore.toggleLessonCompleted(
                lessonId = lessonId,
                complete = !currentlyCompleted,
                allLessonsCount = TajweedCurriculum.lessons.size
            )
            _uiState.update {
                it.copy(
                    statusBanner = if (!currentlyCompleted) "تم إتمام الدرس (+٢٥ نقطة)" else "تم إلغاء تحديد إتمام الدرس"
                )
            }
        }
    }

    fun toggleBookmark(lessonId: String) {
        val wasBookmarked = lessonId in _uiState.value.progress.bookmarkedLessonIds
        viewModelScope.launch {
            progressDataStore.toggleBookmark(lessonId)
            _uiState.update {
                it.copy(
                    statusBanner = if (!wasBookmarked) "تمت إضافة الحكم إلى المفضلة" else "تمت إزالة الحكم من المفضلة"
                )
            }
        }
    }

    fun recordPracticeSuccess(questionId: String) {
        viewModelScope.launch {
            progressDataStore.recordPracticeCorrect(
                questionId = questionId,
                pointsDelta = 10,
                totalLessons = TajweedCurriculum.lessons.size
            )
        }
    }

    fun submitQuizResult(correctCount: Int, totalCount: Int) {
        val state = _uiState.value
        val quizKey = state.activeQuizKey ?: return
        val percent = if (totalCount > 0) (correctCount * 100) / totalCount else 0
        val points = correctCount * 15
        viewModelScope.launch {
            progressDataStore.recordQuizCompletion(
                quizKey = quizKey,
                scorePercent = percent,
                pointsEarned = points,
                markLessonCompleteId = state.markCompleteOnQuizPassLessonId,
                totalLessons = TajweedCurriculum.lessons.size
            )
            _uiState.update {
                it.copy(statusBanner = "أتممت الاختبار بنسبة $percent% (+$points نقطة)")
            }
        }
    }

    fun speakPronunciation(text: String, onFallbackPlayAyah: (() -> Unit)? = null) {
        val engine = ttsEngine
        if (engine != null && _uiState.value.ttsReady) {
            runCatching {
                engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "tajweed_${System.currentTimeMillis()}")
            }.onFailure {
                onFallbackPlayAyah?.invoke()
            }
        } else {
            onFallbackPlayAyah?.invoke()
        }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    override fun onCleared() {
        runCatching {
            ttsEngine?.stop()
            ttsEngine?.shutdown()
        }
        ttsEngine = null
        super.onCleared()
    }
}
