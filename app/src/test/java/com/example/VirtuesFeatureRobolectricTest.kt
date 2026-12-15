package com.example

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AppSettings
import com.example.ui.theme.QuranCompanionTheme
import com.example.virtues.VirtueDetailScreen
import com.example.virtues.VirtueFilterState
import com.example.virtues.VirtueQuickSection
import com.example.virtues.VirtueReminderItem
import com.example.virtues.VirtueReminderReceiver
import com.example.virtues.VirtueReminderSchedule
import com.example.virtues.VirtueReminderScheduler
import com.example.virtues.VirtueSmartGroup
import com.example.virtues.VirtueTab
import com.example.virtues.VirtuesFavoritesScreen
import com.example.virtues.VirtuesHomeScreen
import com.example.virtues.VirtuesOnboardingScreen
import com.example.virtues.VirtuesSearchScreen
import com.example.virtues.VirtuesRepository
import com.example.virtues.VirtuesUiState
import com.example.virtues.VirtuesViewModel
import com.example.virtues.rememberVirtuesPalette
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class VirtuesFeatureRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `virtues_of_quran json asset loads 129 structured entries with valid fields and surah ayah links`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = VirtuesRepository(context)
        val items = repo.loadCatalog(forceRefresh = true)

        assertEquals(129, items.size)
        items.forEach { item ->
            assertTrue("id blank", item.id.isNotBlank())
            assertTrue("title blank for ${item.id}", item.title.isNotBlank())
            assertTrue("type blank for ${item.id}", item.type.isNotBlank())
            assertTrue("category blank for ${item.id}", item.category.isNotBlank())
            assertTrue("group blank for ${item.id}", item.group.isNotBlank())
            assertTrue("virtueText blank for ${item.id}", item.virtueText.isNotBlank())
            assertTrue("evidenceText blank for ${item.id}", item.evidenceText.isNotBlank())
            assertTrue("evidenceType blank for ${item.id}", item.evidenceType.isNotBlank())
            assertTrue("source blank for ${item.id}", item.source.isNotBlank())
            assertTrue("tags empty for ${item.id}", item.tags.isNotEmpty())
        }

        val kursi = items.firstOrNull { it.id == "ayah_kursi" }
        assertNotNull(kursi)
        assertEquals(2, kursi?.surahNumber)
        assertEquals(255, kursi?.ayahNumber)

        val kahf = items.firstOrNull { it.id == "surah_018_kahf_jumuah" }
        assertNotNull(kahf)
        assertEquals(18, kahf?.surahNumber)
    }

    @Test
    fun `VirtuesRepository filters tabs quick sections smart groups search and persists preferences`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = VirtuesRepository(context)
        val items = repo.loadCatalog(forceRefresh = true)

        VirtueTab.entries.forEach { tab ->
            val filtered = VirtuesRepository.filterByTab(items, tab)
            assertTrue("Tab ${tab.name} should have items", filtered.isNotEmpty())
        }

        VirtueQuickSection.entries.forEach { section ->
            val filtered = VirtuesRepository.filterByQuickSection(items, section)
            assertTrue("Quick section ${section.name} should have items", filtered.isNotEmpty())
        }

        VirtueSmartGroup.entries.forEach { group ->
            val filtered = VirtuesRepository.filterBySmartGroup(items, group)
            assertTrue("Smart group ${group.name} should have items", filtered.isNotEmpty())
        }

        val kahfResults = VirtuesRepository.searchAndFilter(
            items = items,
            query = "الكهف",
            filters = VirtueFilterState(onlySurahLinked = true)
        )
        assertTrue(kahfResults.any { it.surahNumber == 18 })

        val daily = VirtuesRepository.pickDailyVirtue(items, dayOfYear = 10, offset = 0)
        assertNotNull(daily)

        // Favorites DataStore persistence
        val testId = "ayah_kursi"
        repo.setFavorite(testId, false)
        assertFalse(testId in repo.favoriteIdsFlow.first())
        assertTrue(repo.toggleFavorite(testId))
        assertTrue(testId in repo.favoriteIdsFlow.first())
        repo.setFavorite(testId, false)

        // Onboarding flag
        repo.markOnboardingCompleted()
        assertTrue(repo.onboardingCompletedFlow.first())

        // Recent search + read counts + reminders
        repo.clearRecentSearches()
        repo.recordSearchQuery("سورة الملك")
        assertTrue("سورة الملك" in repo.recentSearchesFlow.first())
        repo.recordVirtueRead("surah_067_mulk")
        assertTrue((repo.readCountsFlow.first()["surah_067_mulk"] ?: 0) >= 1)

        val reminder = VirtueReminderItem(
            id = "test_reminder_mulk",
            virtueId = "surah_067_mulk",
            virtueTitle = "سورة الملك",
            schedule = VirtueReminderSchedule.BEFORE_SLEEP,
            hour = 22,
            minute = 0,
            enabled = true
        )
        repo.saveReminder(reminder)
        assertTrue(repo.remindersFlow.first().any { it.id == "test_reminder_mulk" })
        repo.deleteReminder("test_reminder_mulk")
        assertFalse(repo.remindersFlow.first().any { it.id == "test_reminder_mulk" })
    }

    @Test
    fun `VirtueReminderScheduler schedules next trigger accurately and receiver is registered in manifest`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val receiverInfo = context.packageManager.getReceiverInfo(
            ComponentName(context, VirtueReminderReceiver::class.java),
            PackageManager.GET_META_DATA
        )
        assertFalse(receiverInfo.exported)

        val now = Calendar.getInstance().apply {
            set(2026, Calendar.MAY, 4, 12, 0, 0) // Monday 12:00
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val jumuahNight = VirtueReminderItem(
            id = "kahf_thu",
            virtueId = "surah_018_kahf_jumuah",
            virtueTitle = "سورة الكهف",
            schedule = VirtueReminderSchedule.JUMUAH_NIGHT,
            hour = 20,
            minute = 0,
            enabled = true
        )
        val triggerMillis = VirtueReminderScheduler.computeNextTriggerMillis(jumuahNight, now)
        val triggerCal = Calendar.getInstance().apply { timeInMillis = triggerMillis }
        assertEquals(Calendar.THURSDAY, triggerCal.get(Calendar.DAY_OF_WEEK))
        assertEquals(20, triggerCal.get(Calendar.HOUR_OF_DAY))
    }

    @Test
    fun `AndroidViewModelFactory instantiates VirtuesViewModel cleanly`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = ViewModelProvider.AndroidViewModelFactory.getInstance(app)
            .create(VirtuesViewModel::class.java)
        assertNotNull(vm)
    }

    @Test
    fun `VirtuesOnboardingScreen navigates across 3 pages and triggers onFinish`() {
        var finishCount by mutableIntStateOf(0)
        composeRule.setContent {
            QuranCompanionTheme(appSettings = AppSettings()) {
                VirtuesOnboardingScreen(
                    palette = rememberVirtuesPalette(),
                    onFinish = { finishCount++ }
                )
            }
        }
        composeRule.onNodeWithTag("virtues_onboarding_screen").assertIsDisplayed()
        composeRule.onNodeWithText("فضائل القرآن الكريم").assertIsDisplayed()

        composeRule.onNodeWithTag("virtues_onboarding_next").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("أوراد ومناسبات").assertIsDisplayed()

        composeRule.onNodeWithTag("virtues_onboarding_next").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("ابدأ الآن").assertIsDisplayed()
        composeRule.onNodeWithTag("virtues_onboarding_start").performClick()
        assertEquals(1, finishCount)
    }

    @Test
    fun `VirtuesHomeScreen renders daily virtue quick grid smart groups and tabs`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val items = runBlocking { VirtuesRepository(context).loadCatalog(forceRefresh = true) }

        var uiState by mutableStateOf(
            VirtuesUiState(
                isLoading = false,
                showOnboarding = false,
                allItems = items
            )
        )

        composeRule.setContent {
            QuranCompanionTheme(appSettings = AppSettings()) {
                VirtuesHomeScreen(
                    uiState = uiState,
                    palette = rememberVirtuesPalette(),
                    onBack = {},
                    onOpenSearchScreen = {},
                    onOpenFavoritesScreen = {},
                    onOpenRemindersManager = {},
                    onShareApp = {},
                    onRefreshContent = {},
                    onShowAboutDialog = {},
                    onSearchQueryChange = { q -> uiState = uiState.copy(searchQuery = q) },
                    onSelectQuickSection = {},
                    onSelectTab = { t -> uiState = uiState.copy(selectedTab = t) },
                    onOpenSmartGroup = {},
                    onOpenDetail = {},
                    onOpenInMushaf = { _, _ -> },
                    onToggleFavorite = {},
                    onShareVirtue = {},
                    onLoadMore = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("virtues_home_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("virtue_daily_card").assertIsDisplayed()

        composeRule.onNodeWithTag("virtues_home_list").performScrollToKey("quick_access_grid")
        composeRule.onNodeWithTag("virtue_quick_BEFORE_SLEEP").assertIsDisplayed()

        composeRule.onNodeWithTag("virtues_home_list").performScrollToKey("smart_groups_carousel")
        composeRule.onNodeWithTag("virtues_smart_groups_row").performScrollToKey(VirtueSmartGroup.JUMUAH.name)
        composeRule.onNodeWithTag("virtue_group_JUMUAH").assertIsDisplayed()

        composeRule.onNodeWithTag("virtues_home_list").performScrollToKey("main_tabs")
        composeRule.onNodeWithTag("virtue_tab_JUMUAH").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(VirtueTab.JUMUAH, uiState.selectedTab)
    }

    @Test
    fun `VirtueDetailScreen renders sections and triggers Mushaf deep link`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val items = runBlocking { VirtuesRepository(context).loadCatalog(forceRefresh = true) }
        val kursi = items.first { it.id == "ayah_kursi" }
        var openedSurah by mutableIntStateOf(0)
        var openedAyah by mutableIntStateOf(0)

        composeRule.setContent {
            QuranCompanionTheme(appSettings = AppSettings()) {
                VirtueDetailScreen(
                    item = kursi,
                    relatedItems = VirtuesRepository.relatedVirtues(kursi, items),
                    palette = rememberVirtuesPalette(),
                    onBack = {},
                    onToggleFavorite = {},
                    onCopyText = {},
                    onShareClick = {},
                    onCreateReminderClick = {},
                    onOpenSurahAyah = { s, a ->
                        openedSurah = s
                        openedAyah = a ?: 0
                    },
                    onOpenRelated = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("virtue_detail_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("virtue_detail_open_mushaf_btn").performClick()
        assertEquals(2, openedSurah)
        assertEquals(255, openedAyah)
    }

    @Test
    fun `VirtuesSearchScreen filters results accurately in Arabic`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val items = runBlocking { VirtuesRepository(context).loadCatalog(forceRefresh = true) }
        var uiState by mutableStateOf(
            VirtuesUiState(
                isLoading = false,
                allItems = items,
                recentSearches = listOf("سورة الملك")
            )
        )

        composeRule.setContent {
            QuranCompanionTheme(appSettings = AppSettings()) {
                VirtuesSearchScreen(
                    uiState = uiState,
                    palette = rememberVirtuesPalette(),
                    onBack = {},
                    onQueryChange = { q -> uiState = uiState.copy(searchQuery = q) },
                    onSubmitSearch = { q -> uiState = uiState.copy(searchQuery = q) },
                    onClearRecentSearches = {},
                    onUpdateFilters = { f -> uiState = uiState.copy(filterState = f) },
                    onResetFilters = {},
                    onOpenDetail = {},
                    onToggleFavorite = {},
                    onShareVirtue = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("virtues_search_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("virtues_search_input").performTextInput("الكهف")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("virtue_card_surah_018_kahf_jumuah").assertIsDisplayed()
    }

    @Test
    fun `VirtuesFavoritesScreen shows exact Arabic empty state`() {
        composeRule.setContent {
            QuranCompanionTheme(appSettings = AppSettings()) {
                VirtuesFavoritesScreen(
                    favoriteItems = emptyList(),
                    palette = rememberVirtuesPalette(),
                    onBack = {},
                    onOpenDetail = {},
                    onToggleFavorite = {},
                    onShareVirtue = {}
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("virtues_favorites_empty").assertIsDisplayed()
        composeRule.onNodeWithText("لا توجد فضائل محفوظة بعد").assertIsDisplayed()
        composeRule.onNodeWithText("ابدأ بإضافة العناصر المفضلة لديك").assertIsDisplayed()
    }
}
