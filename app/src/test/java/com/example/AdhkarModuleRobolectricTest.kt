package com.example

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.example.adhkar.AdhkarCatalogLoader
import com.example.adhkar.AdhkarHubScreen
import com.example.adhkar.AdhkarViewModel
import com.example.data.audio.AudioDownloadManager
import com.example.data.audio.QuranAudioPlayer
import com.example.data.firebase.QuranAiRepository
import com.example.data.local.SettingsRepository
import com.example.data.local.UserPreferencesDataStore
import com.example.data.local.db.LocalQuranStoreRepository
import com.example.data.local.db.QuranAppDatabase
import com.example.data.model.AppSettings
import com.example.data.model.AudioStorageMode
import com.example.data.remote.QuranRepository
import com.example.ui.QuranViewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ToolsHubScreen
import com.example.ui.theme.QuranCompanionTheme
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
class AdhkarModuleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun createQuranViewModel(app: Application): QuranViewModel {
        val db = QuranAppDatabase.getInstance(app)
        val dao = db.quranLocalDao()
        val quranRepo = QuranRepository(app, dao)
        val settingsRepo = SettingsRepository(app)
        val audioDlManager = AudioDownloadManager(app)
        val player = QuranAudioPlayer { reciterId, globalAyah ->
            audioDlManager.resolveLocalAudioFile(reciterId, globalAyah, AudioStorageMode.INTERNAL_APP)
        }
        return QuranViewModel(
            localStore = LocalQuranStoreRepository(dao),
            cloudSync = null,
            quranRepository = quranRepo,
            prefs = UserPreferencesDataStore(app),
            settingsRepository = settingsRepo,
            audioDownloadManager = audioDlManager,
            audioPlayer = player,
            aiRepository = QuranAiRepository(context = app, localDao = dao, quranRepository = quranRepo),
            initialAuthUser = null,
            appContext = app.applicationContext
        )
    }

    @Test
    fun `catalog contains complete verbatim Hisn Al-Muslim with zero missing chapters or items`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val catalog = AdhkarCatalogLoader.load(app)

        assertEquals(277, catalog.entries.size)
        val numbered = catalog.entries.mapNotNull { it.itemNumber }.sorted()
        assertEquals((1..267).toList(), numbered)

        val chapterNums = catalog.chapters.map { it.number }.sorted()
        assertEquals((0..132).toList(), chapterNums)

        // Only items printed with .. / ... in the 34th edition should contain ellipses
        val ellipsisItems = catalog.entries
            .filter { it.itemNumber != null && (it.text.contains("..") || it.text.contains("…")) }
            .mapNotNull { it.itemNumber }
            .sorted()
        assertEquals(listOf(5, 13, 19, 162), ellipsisItems)

        // Evening wording footnote variants preserved verbatim
        listOf(77, 78, 80, 81, 89, 90).forEach { num ->
            val entry = catalog.entries.first { it.itemNumber == num }
            assertTrue("Expected evening variants for #$num", entry.variants.isNotEmpty())
        }
    }

    @Test
    fun `only the 36 source-counted adhkar enable prescribed repetition counters`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val catalog = AdhkarCatalogLoader.load(app)

        val expectedCounted = listOf(
            31, 33, 41, 66, 69, 72, 76, 80, 82, 83, 86, 87,
            91, 92, 93, 94, 96, 97, 98, 99, 106, 114, 119, 130,
            138, 148, 195, 217, 236, 243, 248, 249, 253, 254, 255, 258
        )
        val actualCounted = catalog.entries
            .filter { it.hasPrescribedCount && it.itemNumber != null }
            .mapNotNull { it.itemNumber }
            .sorted()
        assertEquals(expectedCounted, actualCounted)

        // Multi-part counters preserved accurately
        listOf(66, 69, 106, 114, 217, 243).forEach { num ->
            val entry = catalog.entries.first { it.itemNumber == num }
            assertTrue("Expected multi-part repeat parts for #$num", entry.effectiveRepeatParts.size >= 2)
        }

        // Uncounted items must not show counters
        listOf(1, 5, 75, 100, 120).forEach { num ->
            val entry = catalog.entries.first { it.itemNumber == num }
            assertFalse("Item #$num should not have prescribed count", entry.hasPrescribedCount)
        }
    }

    @Test
    fun `tashkeel-insensitive search and share text include full details and source`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = AdhkarViewModel(app)
        waitUntilLoaded(vm)

        val ayatKursi = vm.searchEntries("اية الكرسي").mapNotNull { it.itemNumber }
        assertTrue("Expected #75 in search results, got $ayatKursi", ayatKursi.contains(75))
        assertTrue("Expected #100 in search results, got $ayatKursi", ayatKursi.contains(100))

        val subhan = vm.searchEntries("سبحان الله وبحمده").mapNotNull { it.itemNumber }
        assertTrue("Expected [91, 94, 254, 256] in $subhan", subhan.containsAll(listOf(91, 94, 254, 256)))

        val subhanAlAzeem = vm.searchEntries("سبحان الله العظيم وبحمده").mapNotNull { it.itemNumber }
        assertTrue(subhanAlAzeem.contains(259))

        val entry79 = vm.uiState.value.catalog!!.entries.first { it.itemNumber == 79 }
        val shareText = AdhkarViewModel.buildShareText(entry79)
        assertTrue(shareText.contains(entry79.text))
        assertTrue(shareText.contains("حصن المسلم"))
        assertTrue(shareText.contains("ص "))
        assertTrue(shareText.contains("التخريج"))
    }

    @Test
    fun `home quick access shows unified الأذكار label and removes old duplicate label`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val quranVm = createQuranViewModel(app)
        var homeOpenedAdhkar = false

        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                QuranCompanionTheme(appSettings = AppSettings()) {
                    HomeScreen(
                        viewModel = quranVm,
                        onOpenMushaf = { _, _ -> },
                        onOpenIndex = {},
                        onOpenPrayerTimes = {},
                        onOpenAdhkar = { homeOpenedAdhkar = true },
                        onOpenKhatmah = {},
                        onOpenSemanticMood = {},
                        onOpenSettings = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("quick_adhkar_btn").assertIsDisplayed().performClick()
        assertTrue(homeOpenedAdhkar)
        composeRule.onNodeWithText("الأذكار").assertIsDisplayed()
        composeRule.onAllNodesWithText("الأذكار\nوالأدعية").assertCountEquals(0)
        composeRule.onAllNodesWithText("الأذكار والأدعية").assertCountEquals(0)
    }

    @Test
    fun `more menu shows unified الأذكار tile and opens shared callback`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val quranVm = createQuranViewModel(app)
        var moreOpenedAdhkar = false

        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                QuranCompanionTheme(appSettings = AppSettings()) {
                    ToolsHubScreen(
                        viewModel = quranVm,
                        onOpenAdhkar = { moreOpenedAdhkar = true },
                        onSignedOut = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("tool_adhkar_card").assertIsDisplayed().performClick()
        assertTrue(moreOpenedAdhkar)
    }

    @Test
    fun `adhkar hub renders tabs, searches, shows counter only on counted items, and increments`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = AdhkarViewModel(app)

        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                QuranCompanionTheme(appSettings = AppSettings()) {
                    AdhkarHubScreen(viewModel = vm, onBack = {})
                }
            }
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            !vm.uiState.value.isLoading && vm.uiState.value.catalog != null
        }
        composeRule.waitForIdle()

        // Main screen tabs exist
        composeRule.onNodeWithTag("adhkar_hub_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("adhkar_tab_groups").assertIsDisplayed()
        composeRule.onNodeWithTag("adhkar_tab_chapters").assertIsDisplayed()
        composeRule.onNodeWithTag("adhkar_tab_favorites").assertIsDisplayed()
        composeRule.onNodeWithTag("adhkar_tab_recent").assertIsDisplayed()
        composeRule.onNodeWithTag("adhkar_tab_sources").assertIsDisplayed()

        // Search for #76 (counted 3x) and #75 (uncounted) via chapter 27
        val ch27 = vm.uiState.value.catalog!!.entries.first { it.itemNumber == 76 }
        val ch27Uncounted = vm.uiState.value.catalog!!.entries.first { it.itemNumber == 75 }

        composeRule.onNodeWithTag("adhkar_search_input").performTextInput("75")
        composeRule.waitForIdle()
        composeRule.onAllNodesWithTag("adhkar_counter_block_${ch27Uncounted.id}").assertCountEquals(0)

        composeRule.onNodeWithTag("adhkar_search_clear").performClick()
        composeRule.onNodeWithTag("adhkar_search_input").performTextInput("76")
        composeRule.waitForIdle()

        val part = ch27.effectiveRepeatParts.first()
        composeRule.onNodeWithTag("adhkar_counter_block_${ch27.id}").assertIsDisplayed()
        composeRule.onNodeWithTag("adhkar_counter_value_${ch27.id}_${part.id}", useUnmergedTree = true)
            .assertTextContains("٠ من ٣")

        composeRule.onNodeWithTag("adhkar_counter_btn_${ch27.id}_${part.id}").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            vm.uiState.value.repeatProgress.values.any { it >= 1 }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("adhkar_counter_value_${ch27.id}_${part.id}", useUnmergedTree = true)
            .assertTextContains("١ من ٣")

        // Toggle favorite
        composeRule.onNodeWithTag("adhkar_fav_${ch27.id}").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            vm.uiState.value.favoriteIds.contains(ch27.id)
        }
    }

    private fun waitUntilLoaded(vm: AdhkarViewModel) {
        val deadline = System.currentTimeMillis() + 5_000
        while (vm.uiState.value.isLoading && System.currentTimeMillis() < deadline) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(25)
        }
        assertTrue("Adhkar catalog failed to load", vm.uiState.value.catalog != null)
    }
}
