package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AppSettings
import com.example.mindmaps.EditorialRole
import com.example.mindmaps.MasteryLevel
import com.example.mindmaps.MindMapCatalogData
import com.example.mindmaps.MindMapDisclaimers
import com.example.mindmaps.MindMapExportHelper
import com.example.mindmaps.MindMapRepository
import com.example.mindmaps.MindMapReviewStatus
import com.example.mindmaps.MindMapTab
import com.example.mindmaps.MindMapThemeCategory
import com.example.mindmaps.MindMapTier
import com.example.mindmaps.MindMapViewModel
import com.example.mindmaps.MindMapsScreen
import com.example.ui.theme.QuranCompanionTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class MindMapsRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun colorSystemContainsAllSixOrganizationalCategories() {
        val labels = MindMapThemeCategory.entries.map { it.arabicLabel }.toSet()
        assertEquals(6, MindMapThemeCategory.entries.size)
        assertTrue(labels.contains("الإيمان والعقيدة"))
        assertTrue(labels.contains("التشريعات والأحكام"))
        assertTrue(labels.contains("القصص القرآني"))
        assertTrue(labels.contains("القيم والأخلاق"))
        assertTrue(labels.contains("الهدايات والتدبر"))
        assertTrue(labels.contains("المعلومات التمهيدية"))
    }

    @Test
    fun alFatihahHasCompleteApprovedFiveLevelStructureWithSources() {
        val repo = MindMapRepository()
        val fatihah = repo.getSurahMap(1)

        assertEquals("الفاتحة", fatihah.arabicName)
        assertEquals(7, fatihah.ayahCount)
        assertEquals(MindMapReviewStatus.APPROVED, fatihah.reviewStatus)
        assertTrue(fatihah.isDetailedSeed)
        assertTrue(fatihah.axes.size >= 3)
        assertTrue(fatihah.objectiveSource.isNotBlank())

        val coveredAyahs = fatihah.allPassages.flatMap { (it.startAyah..it.endAyah).toList() }.toSet()
        assertEquals((1..7).toSet(), coveredAyahs)

        fatihah.allPassages.forEach { passage ->
            assertTrue("Passage ${passage.id} missing tafsirSource", passage.tafsirSource.isNotBlank())
            assertTrue("Passage ${passage.id} missing tafsirSummary", passage.tafsirSummary.isNotBlank())
            assertTrue("Passage ${passage.id} missing benefits", passage.benefits.isNotEmpty())
        }
    }

    @Test
    fun all114SurahsCoveredInGrandMapAndUnreviewedRemainDraft() {
        val repo = MindMapRepository()
        val clusters = repo.getGrandQuranClusters()
        val covered = clusters.flatMap { it.surahNumbers }.toSet()
        assertEquals((1..114).toSet(), covered)

        val allMaps = repo.getAllSurahMaps()
        assertEquals(114, allMaps.size)

        val unauthored = allMaps.filter { it.surahNumber !in MindMapCatalogData.authoredMaps.keys }
        assertTrue(unauthored.isNotEmpty())
        unauthored.forEach { map ->
            assertEquals(MindMapReviewStatus.DRAFT, map.reviewStatus)
            assertFalse(map.isApproved)
            assertTrue(map.reviewerNote.contains("بانتظار"))
        }
    }

    @Test
    fun surahComparisonAndQuizAndExportSummaryWork() {
        val repo = MindMapRepository()
        val comparison = repo.compareSurahs(1, 112)
        assertTrue(comparison.sharedCategories.contains(MindMapThemeCategory.FAITH_CREED))
        assertTrue(comparison.directLinks.isNotEmpty())

        val quiz = repo.buildHafizQuiz(repo.getSurahMap(1))
        assertTrue(quiz.isNotEmpty())
        quiz.forEach { q ->
            assertTrue(q.correctIndex in q.options.indices)
            assertTrue(q.reference.isNotBlank())
        }

        val summary = MindMapExportHelper.buildPlainTextSummary(repo.getSurahMap(1))
        assertTrue(summary.contains(MindMapDisclaimers.APP_TITLE))
        assertTrue(summary.contains("سورة الفاتحة"))
        assertTrue(summary.contains(MindMapDisclaimers.NOT_SUBSTITUTE))
    }

    @Test
    fun editorCannotApproveWithoutReviewerRoleAndMasteryUpdates() {
        val vm = MindMapViewModel(MindMapRepository())
        assertEquals(EditorialRole.EDITOR, vm.uiState.value.activeRole)

        vm.updateReviewStatus(2, MindMapReviewStatus.APPROVED)
        assertEquals(MindMapReviewStatus.DRAFT, vm.getAllMaps().first { it.surahNumber == 2 }.reviewStatus)
        assertNotNull(vm.uiState.value.statusMessage)

        vm.setEditorialRole(EditorialRole.REVIEWER)
        vm.updateReviewStatus(2, MindMapReviewStatus.APPROVED)
        assertEquals(MindMapReviewStatus.APPROVED, vm.getAllMaps().first { it.surahNumber == 2 }.reviewStatus)

        vm.setPassageMastery("fatihah_p_1", MasteryLevel.MASTERED)
        assertEquals(MasteryLevel.MASTERED, vm.uiState.value.prefs.masteryByPassageId["fatihah_p_1"])

        vm.setTier(MindMapTier.CONCISE)
        assertEquals(MindMapTier.CONCISE, vm.uiState.value.prefs.preferredTier)
    }

    @Test
    fun mindMapsScreenRendersCanvasSwitchesTabsAndTogglesVisibility() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val vm = MindMapViewModel(context)

        composeRule.setContent {
            QuranCompanionTheme(appSettings = AppSettings()) {
                MindMapsScreen(
                    viewModel = vm,
                    onBack = {},
                    onOpenSurahAyah = { _, _ -> },
                    onPlaySurahAyah = { _, _ -> }
                )
            }
        }

        composeRule.onNodeWithTag("mind_map_interactive_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("mind_map_center_node").assertIsDisplayed()

        // Toggle hide maps (traditional review mode)
        composeRule.onNodeWithTag("mind_maps_toggle_visibility").performClick()
        assertFalse(vm.uiState.value.prefs.showMaps)
        composeRule.onNodeWithTag("mind_maps_toggle_visibility").performClick()
        assertTrue(vm.uiState.value.prefs.showMaps)

        // Switch through tabs
        composeRule.onNodeWithTag("mind_map_tab_${MindMapTab.GRAND_MAP.name.lowercase()}").performClick()
        assertEquals(MindMapTab.GRAND_MAP, vm.uiState.value.activeTab)

        composeRule.onNodeWithTag("mind_map_tab_${MindMapTab.HAFIZ.name.lowercase()}").performClick()
        assertEquals(MindMapTab.HAFIZ, vm.uiState.value.activeTab)

        composeRule.onNodeWithTag("mind_map_tab_${MindMapTab.COMPARE.name.lowercase()}").performClick()
        assertEquals(MindMapTab.COMPARE, vm.uiState.value.activeTab)

        composeRule.onNodeWithTag("mind_map_tab_${MindMapTab.REVIEW_CMS.name.lowercase()}").performClick()
        assertEquals(MindMapTab.REVIEW_CMS, vm.uiState.value.activeTab)
    }
}
