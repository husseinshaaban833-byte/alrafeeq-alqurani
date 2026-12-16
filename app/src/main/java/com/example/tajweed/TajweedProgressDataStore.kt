package com.example.tajweed

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.tajweedProgressDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tajweed_guide_prefs"
)

class TajweedProgressDataStore(private val context: Context) {

    private object Keys {
        val COMPLETED_LESSONS = stringSetPreferencesKey("tajweed_completed_lessons")
        val BOOKMARKED_LESSONS = stringSetPreferencesKey("tajweed_bookmarked_lessons")
        val COMPLETED_PRACTICES = stringSetPreferencesKey("tajweed_completed_practices")
        val LAST_VISITED_LESSON = stringPreferencesKey("tajweed_last_visited_lesson")
        val STUDY_COUNTS_JSON = stringPreferencesKey("tajweed_study_counts_json")
        val QUIZ_SCORES_JSON = stringPreferencesKey("tajweed_quiz_scores_json")
        val TOTAL_POINTS = intPreferencesKey("tajweed_total_points")
        val UNLOCKED_BADGES = stringSetPreferencesKey("tajweed_unlocked_badges")
    }

    val progressFlow: Flow<TajweedProgressState> = context.tajweedProgressDataStore.data.map { prefs ->
        TajweedProgressState(
            completedLessonIds = prefs[Keys.COMPLETED_LESSONS].orEmpty(),
            bookmarkedLessonIds = prefs[Keys.BOOKMARKED_LESSONS].orEmpty(),
            completedPracticeIds = prefs[Keys.COMPLETED_PRACTICES].orEmpty(),
            lastVisitedLessonId = prefs[Keys.LAST_VISITED_LESSON],
            lessonStudyCounts = parseIntMap(prefs[Keys.STUDY_COUNTS_JSON]),
            quizBestScores = parseIntMap(prefs[Keys.QUIZ_SCORES_JSON]),
            totalPoints = prefs[Keys.TOTAL_POINTS] ?: 0,
            unlockedBadgeIds = prefs[Keys.UNLOCKED_BADGES].orEmpty()
        )
    }

    suspend fun recordLessonVisit(lessonId: String) {
        context.tajweedProgressDataStore.edit { prefs ->
            prefs[Keys.LAST_VISITED_LESSON] = lessonId
            val counts = parseIntMap(prefs[Keys.STUDY_COUNTS_JSON]).toMutableMap()
            counts[lessonId] = (counts[lessonId] ?: 0) + 1
            prefs[Keys.STUDY_COUNTS_JSON] = encodeIntMap(counts)
        }
    }

    suspend fun toggleLessonCompleted(lessonId: String, complete: Boolean, allLessonsCount: Int) {
        context.tajweedProgressDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_LESSONS].orEmpty().toMutableSet()
            val added = if (complete) current.add(lessonId) else {
                current.remove(lessonId)
                false
            }
            prefs[Keys.COMPLETED_LESSONS] = current
            var pts = prefs[Keys.TOTAL_POINTS] ?: 0
            if (added) {
                pts += 25
                prefs[Keys.TOTAL_POINTS] = pts
            }
            prefs[Keys.UNLOCKED_BADGES] = computeUnlockedBadges(
                points = pts,
                completedCount = current.size,
                existing = prefs[Keys.UNLOCKED_BADGES].orEmpty(),
                allLessonsCount = allLessonsCount
            )
        }
    }

    suspend fun toggleBookmark(lessonId: String) {
        context.tajweedProgressDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_LESSONS].orEmpty().toMutableSet()
            if (!current.add(lessonId)) {
                current.remove(lessonId)
            }
            prefs[Keys.BOOKMARKED_LESSONS] = current
        }
    }

    suspend fun recordPracticeCorrect(questionId: String, pointsDelta: Int = 10, totalLessons: Int) {
        context.tajweedProgressDataStore.edit { prefs ->
            val completed = prefs[Keys.COMPLETED_PRACTICES].orEmpty().toMutableSet()
            val isNew = completed.add(questionId)
            prefs[Keys.COMPLETED_PRACTICES] = completed
            var pts = prefs[Keys.TOTAL_POINTS] ?: 0
            if (isNew) {
                pts += pointsDelta
                prefs[Keys.TOTAL_POINTS] = pts
            }
            val completedLessons = prefs[Keys.COMPLETED_LESSONS].orEmpty().size
            prefs[Keys.UNLOCKED_BADGES] = computeUnlockedBadges(
                points = pts,
                completedCount = completedLessons,
                existing = prefs[Keys.UNLOCKED_BADGES].orEmpty(),
                allLessonsCount = totalLessons
            )
        }
    }

    suspend fun recordQuizCompletion(
        quizKey: String,
        scorePercent: Int,
        pointsEarned: Int,
        markLessonCompleteId: String?,
        totalLessons: Int
    ) {
        context.tajweedProgressDataStore.edit { prefs ->
            val scores = parseIntMap(prefs[Keys.QUIZ_SCORES_JSON]).toMutableMap()
            val prev = scores[quizKey] ?: 0
            if (scorePercent > prev) {
                scores[quizKey] = scorePercent
            }
            prefs[Keys.QUIZ_SCORES_JSON] = encodeIntMap(scores)

            val lessons = prefs[Keys.COMPLETED_LESSONS].orEmpty().toMutableSet()
            if (markLessonCompleteId != null && scorePercent >= 50) {
                lessons.add(markLessonCompleteId)
                prefs[Keys.COMPLETED_LESSONS] = lessons
            }

            val pts = (prefs[Keys.TOTAL_POINTS] ?: 0) + pointsEarned
            prefs[Keys.TOTAL_POINTS] = pts
            prefs[Keys.UNLOCKED_BADGES] = computeUnlockedBadges(
                points = pts,
                completedCount = lessons.size,
                existing = prefs[Keys.UNLOCKED_BADGES].orEmpty(),
                allLessonsCount = totalLessons
            )
        }
    }

    private fun computeUnlockedBadges(
        points: Int,
        completedCount: Int,
        existing: Set<String>,
        allLessonsCount: Int
    ): Set<String> {
        val next = existing.toMutableSet()
        TajweedCurriculum.badges.forEach { badge ->
            val neededLessons = if (badge.requiredCompletedLessons < 0) allLessonsCount else badge.requiredCompletedLessons
            if (points >= badge.requiredPoints && completedCount >= neededLessons) {
                next.add(badge.id)
            }
        }
        return next
    }

    private fun parseIntMap(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val result = LinkedHashMap<String, Int>(obj.length())
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                result[k] = obj.optInt(k, 0)
            }
            result
        }.getOrDefault(emptyMap())
    }

    private fun encodeIntMap(map: Map<String, Int>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }
}
