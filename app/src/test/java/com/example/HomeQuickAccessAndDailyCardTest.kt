package com.example

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.AudioDownloadManager
import com.example.data.audio.QuranAudioPlayer
import com.example.data.firebase.QuranAiRepository
import com.example.data.local.OfflineQuranData
import com.example.data.local.SettingsRepository
import com.example.data.local.UserPreferencesDataStore
import com.example.data.local.db.LocalQuranStoreRepository
import com.example.data.local.db.QuranAppDatabase
import com.example.data.model.AppSettings
import com.example.data.model.AudioStorageMode
import com.example.data.remote.QuranRepository
import com.example.ui.QuranViewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.QuranCompanionTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class HomeQuickAccessAndDailyCardTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `daily verse rotates deterministically to a new verse every day`() {
        val poolSize = OfflineQuranData.dailyVerses.size
        assertTrue("Expected rich daily verses pool, got $poolSize", poolSize >= 20)

        val day0 = OfflineQuranData.getDailyVerse(20_000L)
        val day0Again = OfflineQuranData.getDailyVerse(20_000L)
        val day1 = OfflineQuranData.getDailyVerse(20_001L)
        val day2 = OfflineQuranData.getDailyVerse(20_002L)

        assertEquals(day0.globalNumber, day0Again.globalNumber)
        assertNotEquals(day0.globalNumber, day1.globalNumber)
        assertNotEquals(day1.globalNumber, day2.globalNumber)

        val seen = (0 until poolSize).map { offset ->
            OfflineQuranData.getDailyVerse(20_000L + offset).globalNumber
        }.toSet()
        assertEquals(poolSize, seen.size)
    }

    @Test
    fun `home screen quick access includes virtues radio tajweed and settings shortcuts`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val db = QuranAppDatabase.getInstance(app)
        val dao = db.quranLocalDao()
        val quranRepo = QuranRepository(app, dao)
        val settingsRepo = SettingsRepository(app)
        val audioDlManager = AudioDownloadManager(app)
        val player = QuranAudioPlayer { reciterId, globalAyah ->
            audioDlManager.resolveLocalAudioFile(reciterId, globalAyah, AudioStorageMode.INTERNAL_APP)
        }
        val vm = QuranViewModel(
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

        var openedVirtues = false
        var openedRadio = false
        var openedTajweed = false
        var openedSettings = false

        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                QuranCompanionTheme(appSettings = AppSettings()) {
                    HomeScreen(
                        viewModel = vm,
                        onOpenMushaf = { _, _ -> },
                        onOpenIndex = {},
                        onOpenPrayerTimes = {},
                        onOpenAdhkar = {},
                        onOpenKhatmah = {},
                        onOpenSemanticMood = {},
                        onOpenSettings = { openedSettings = true },
                        onOpenVirtues = { openedVirtues = true },
                        onOpenRadio = { openedRadio = true },
                        onOpenTajweedGuide = { openedTajweed = true }
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("quick_virtues_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("quick_radio_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("quick_tajweed_btn").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("quick_settings_btn").assertIsDisplayed().performClick()

        assertTrue(openedVirtues)
        assertTrue(openedRadio)
        assertTrue(openedTajweed)
        assertTrue(openedSettings)
    }
}
