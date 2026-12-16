package com.example

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.SettingsRepository
import com.example.data.model.AppSettings
import com.example.tajweed.TajweedCategory
import com.example.tajweed.TajweedColorKey
import com.example.tajweed.TajweedCurriculum
import com.example.tajweed.TajweedDifficulty
import com.example.tajweed.TajweedPracticeCurriculum
import com.example.tajweed.TajweedPracticeType
import com.example.tajweed.TajweedProgressDataStore
import com.example.tajweed.TajweedViewModel
import com.example.tajweed.ui.TajweedColorLegendModal
import com.example.tajweed.ui.TajweedGuideScaffoldScreen
import com.example.ui.theme.QuranCompanionTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class TajweedGuideRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `curriculum covers all categories difficulties examples quizzes and filters cleanly`() {
        assertTrue(TajweedCurriculum.lessons.size >= 15)
        TajweedCategory.entries.forEach { cat ->
            assertTrue("Missing lessons in $cat", TajweedCurriculum.lessonsForCategory(cat).isNotEmpty())
            assertTrue("Missing exam in $cat", TajweedPracticeCurriculum.comprehensiveExamForUnit(cat).isNotEmpty())
        }
        TajweedCurriculum.lessons.forEach { lesson ->
            assertTrue(lesson.examples.isNotEmpty())
            assertTrue(lesson.tips.isNotEmpty())
            assertTrue(lesson.commonMistakes.isNotEmpty())
            assertTrue(lesson.didYouKnow.isNotBlank())
            assertTrue(lesson.shortQuiz.isNotEmpty())
            lesson.examples.forEach { ex ->
                assertTrue(ex.surahNumber in 1..114)
                assertTrue(ex.ayahNumber >= 1)
            }
        }

        val beginners = TajweedCurriculum.filterLessons(
            query = "",
            category = null,
            difficulty = TajweedDifficulty.BEGINNER,
            bookmarkedOnly = false,
            bookmarkedIds = emptySet()
        )
        assertTrue(beginners.isNotEmpty())
        assertTrue(beginners.all { it.difficulty == TajweedDifficulty.BEGINNER })

        val qalqalahQuery = TajweedCurriculum.filterLessons(
            query = "قلقلة",
            category = null,
            difficulty = null,
            bookmarkedOnly = false,
            bookmarkedIds = emptySet()
        )
        assertTrue(qalqalahQuery.any { it.id == "qalqalah" })
    }

    @Test
    fun `progress datastore persists visited lessons completions bookmarks quiz scores points and badges`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val store = TajweedProgressDataStore(app)

        store.recordLessonVisit("iqlab")
        store.toggleBookmark("iqlab")
        store.toggleLessonCompleted("iqlab", complete = true, allLessonsCount = TajweedCurriculum.lessons.size)
        store.recordPracticeCorrect("p_tap_iqlab_1", pointsDelta = 10, totalLessons = TajweedCurriculum.lessons.size)
        store.recordQuizCompletion(
            quizKey = "lesson_iqlab",
            scorePercent = 100,
            pointsEarned = 15,
            markLessonCompleteId = "iqlab",
            totalLessons = TajweedCurriculum.lessons.size
        )

        val state = store.progressFlow.first()
        assertEquals("iqlab", state.lastVisitedLessonId)
        assertTrue((state.lessonStudyCounts["iqlab"] ?: 0) >= 1)
        assertTrue("iqlab" in state.bookmarkedLessonIds)
        assertTrue("iqlab" in state.completedLessonIds)
        assertTrue("p_tap_iqlab_1" in state.completedPracticeIds)
        assertEquals(100, state.quizBestScores["lesson_iqlab"])
        assertTrue(state.totalPoints >= 50)
        assertTrue("badge_starter" in state.unlockedBadgeIds)
    }

    @Test
    fun `settings repository toggles showTajweed cleanly`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = SettingsRepository(app)

        repo.setShowTajweed(false)
        assertFalse(repo.settingsFlow.first().showTajweed)

        repo.setShowTajweed(true)
        assertTrue(repo.settingsFlow.first().showTajweed)
    }

    @Test
    fun `tajweed guide ui supports search lesson navigation and practice word selection`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = TajweedViewModel(app)

        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                QuranCompanionTheme(appSettings = AppSettings()) {
                    TajweedGuideScaffoldScreen(
                        tajweedViewModel = vm,
                        onBack = {},
                        onPlaySurahAyah = { _, _ -> },
                        onOpenSurahAyah = { _, _ -> }
                    )
                }
            }
        }
        composeRule.waitForIdle()

        // Home screen visible with main heading & continue learning card
        composeRule.onNodeWithTag("tajweed_guide_root").assertIsDisplayed()
        composeRule.onNodeWithTag("tajweed_continue_learning_card").assertIsDisplayed()

        // Switch to Lessons tab & filter by search
        composeRule.onNodeWithTag("tajweed_tab_lessons").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tajweed_lessons_search").performTextInput("الإقلاب")
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tajweed_lesson_card_iqlab").performClick()
        composeRule.waitForIdle()

        // Lesson detail view renders mark complete & scrollable quiz CTA
        composeRule.onNodeWithTag("tajweed_mark_complete_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("tajweed_lesson_content_iqlab").performScrollToNode(hasTestTag("tajweed_lesson_quiz_btn"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tajweed_lesson_quiz_btn").assertIsDisplayed()

        // Go back to tabs & open Practice tab
        composeRule.onNodeWithTag("tajweed_lesson_back_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tajweed_tab_practice").performClick()
        composeRule.waitForIdle()

        // Tap word position in interactive Ayah exercise
        composeRule.onNodeWithTag("tajweed_practice_type_${TajweedPracticeType.TAP_POSITION.name.lowercase()}").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tajweed_practice_list").performScrollToNode(hasTestTag("tajweed_word_p_tap_izhar_1_2"))
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tajweed_word_p_tap_izhar_1_2").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("أحسنت! نون ساكنة جاء بعدها حرف العين (ع) في كلمة واحدة، وهو إظهار حلقي.").assertIsDisplayed()
    }

    @Test
    fun `tajweed color legend modal displays all rule colors and toggles state`() {
        var colorsEnabled by mutableStateOf(true)
        var openedFullGuide = false

        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                QuranCompanionTheme(appSettings = AppSettings()) {
                    TajweedColorLegendModal(
                        showTajweedColors = colorsEnabled,
                        onToggleShowTajweedColors = { colorsEnabled = it },
                        onOpenFullGuide = { openedFullGuide = true },
                        onDismiss = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("ألوان أحكام التجويد").assertIsDisplayed()
        TajweedColorKey.entries.forEach { key ->
            composeRule.onNodeWithTag("tajweed_legend_item_${key.name.lowercase()}").assertExists()
        }

        composeRule.onNodeWithTag("tajweed_modal_colors_switch").performClick()
        composeRule.waitForIdle()
        assertFalse(colorsEnabled)

        composeRule.onNodeWithTag("tajweed_modal_open_full_guide").performClick()
        composeRule.waitForIdle()
        assertTrue(openedFullGuide)
    }
}
