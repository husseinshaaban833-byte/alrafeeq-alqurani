package com.example

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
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
import com.example.duas.DuasCatalogLoader
import com.example.duas.DuasHubScreen
import com.example.duas.DuasViewModel
import com.example.ui.QuranViewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ToolsHubScreen
import com.example.ui.theme.QuranCompanionTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class DuasModuleRobolectricTest {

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
    fun `catalog loads all 279 duas across 3 books and 22 categories with zero duplicates`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val catalog = DuasCatalogLoader.load(app)

        assertEquals(279, catalog.entries.size)
        assertEquals(3, catalog.books.size)
        assertEquals(22, catalog.categories.size)

        val bySource = catalog.entries.groupingBy { it.sourceId }.eachCount()
        assertEquals(107, bySource["munajjid_100"])
        assertEquals(122, bySource["jamie_tuwaijri"])
        assertEquals(50, bySource["jawami_nabi"])

        val uniqueIds = catalog.entries.map { it.id }.toSet()
        assertEquals("Duplicate dua IDs detected", catalog.entries.size, uniqueIds.size)
        assertTrue(
            "Found blank dua text",
            catalog.entries.none { it.text.isBlank() }
        )
    }

    @Test
    fun `printed source review notes are preserved on flagged jawami_nabi entries`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val catalog = DuasCatalogLoader.load(app)
        val byId = catalog.entries.associateBy { it.id }

        val flaggedIds = listOf(
            "jn_010", "jn_015", "jn_019", "jn_020", "jn_024",
            "jn_026", "jn_035", "jn_045", "jn_050"
        )
        flaggedIds.forEach { id ->
            val entry = byId[id]
            assertTrue("Missing entry $id", entry != null)
            assertTrue(
                "Expected non-blank reviewNote for $id",
                entry!!.reviewNote.isNotBlank()
            )
        }
    }

    @Test
    fun `tashkeel-insensitive search matches entries and share text includes source metadata`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = DuasViewModel(app)
        waitUntilLoaded(vm)

        val catalog = vm.uiState.value.catalog!!
        val target = catalog.entries.first { it.id == "jn_001" }
        val results = vm.searchEntries("اللهم")
        assertTrue("Expected search results for اللهم", results.isNotEmpty())

        val noTashkeelHit = vm.searchEntries("اهدني")
        assertTrue("Expected tashkeel-insensitive hit for اهدني", noTashkeelHit.isNotEmpty())

        val shareText = DuasViewModel.buildShareText(target)
        assertTrue(shareText.contains(target.text))
        assertTrue(shareText.contains("المصدر: ${target.bookTitle}"))
        if (target.pageNumber > 0) {
            assertTrue(shareText.contains("ص "))
        }
        if (target.sourceCitation.isNotBlank()) {
            assertTrue(shareText.contains("التخريج:"))
        }
    }

    @Test
    fun `home quick access displays الأدعية shortcut and invokes callback`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val quranVm = createQuranViewModel(app)
        var homeOpenedDuas = false

        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                QuranCompanionTheme(appSettings = AppSettings()) {
                    HomeScreen(
                        viewModel = quranVm,
                        onOpenMushaf = { _, _ -> },
                        onOpenIndex = {},
                        onOpenPrayerTimes = {},
                        onOpenAdhkar = {},
                        onOpenDuas = { homeOpenedDuas = true },
                        onOpenKhatmah = {},
                        onOpenSemanticMood = {},
                        onOpenSettings = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        val node = composeRule.onNodeWithTag("quick_duas_btn")
        try {
            node.performScrollTo()
        } catch (_: Throwable) {
            composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("quick_duas_btn"))
        }
        node.assertIsDisplayed().performClick()
        assertTrue(homeOpenedDuas)
        composeRule.onNodeWithText("الأدعية").assertIsDisplayed()
    }

    @Test
    fun `more menu displays الأدعية tile and invokes callback`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val quranVm = createQuranViewModel(app)
        var moreOpenedDuas = false

        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                QuranCompanionTheme(appSettings = AppSettings()) {
                    ToolsHubScreen(
                        viewModel = quranVm,
                        onOpenAdhkar = {},
                        onOpenDuas = { moreOpenedDuas = true },
                        onSignedOut = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        val node = composeRule.onNodeWithTag("tool_duas_card")
        try {
            node.performScrollTo()
        } catch (_: Throwable) {
            composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag("tool_duas_card"))
        }
        node.assertIsDisplayed().performClick()
        assertTrue(moreOpenedDuas)
    }

    @Test
    fun `duas hub renders tabs, searches, and toggles favorite`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = DuasViewModel(app)

        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                QuranCompanionTheme(appSettings = AppSettings()) {
                    DuasHubScreen(viewModel = vm, onBack = {})
                }
            }
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            !vm.uiState.value.isLoading && vm.uiState.value.catalog != null
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("duas_hub_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("duas_tab_books").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("duas_tab_categories").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("duas_tab_favorites").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("duas_tab_recent").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("duas_tab_all").performScrollTo().assertIsDisplayed()

        // Search and toggle favorite on a matching entry
        val firstMatch = vm.searchEntries("اهدني").first()
        composeRule.onNodeWithTag("duas_search_input").performTextInput("اهدني")
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("dua_fav_${firstMatch.id}").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            vm.uiState.value.favoriteIds.contains(firstMatch.id)
        }
        assertTrue(vm.uiState.value.favoriteIds.contains(firstMatch.id))
    }

    private fun waitUntilLoaded(vm: DuasViewModel) {
        val deadline = System.currentTimeMillis() + 5_000
        while (vm.uiState.value.isLoading && System.currentTimeMillis() < deadline) {
            org.robolectric.shadows.ShadowLooper.idleMainLooper()
            Thread.sleep(25)
        }
        assertTrue("Duas catalog failed to load", vm.uiState.value.catalog != null)
    }
}
