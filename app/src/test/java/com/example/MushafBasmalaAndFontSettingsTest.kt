package com.example

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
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
import com.example.data.model.BrowseMode
import com.example.data.remote.QuranRepository
import com.example.ui.QuranViewModel
import com.example.ui.components.HsvColorWheelPickerDialog
import com.example.ui.components.QuranFontSizeRadioDialog
import com.example.ui.screens.MushafScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.QuranCompanionTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class MushafBasmalaAndFontSettingsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun createTestViewModel(app: Application): QuranViewModel {
        val localDb = QuranAppDatabase.getInstance(app)
        val dao = localDb.quranLocalDao()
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
    fun `font size bounds support 18 to 70 sp in repository and datastore`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = SettingsRepository(app)
        val prefs = UserPreferencesDataStore(app)

        repo.setFontSizeSp(18)
        assertEquals(18, repo.settingsFlow.first().fontSizeSp)

        repo.setFontSizeSp(54)
        assertEquals(54, repo.settingsFlow.first().fontSizeSp)

        repo.setFontSizeSp(70)
        assertEquals(70, repo.settingsFlow.first().fontSizeSp)

        repo.setFontSizeSp(99)
        assertEquals(70, repo.settingsFlow.first().fontSizeSp)

        prefs.setFontSizeSp(68)
        assertEquals(68, prefs.fontSizeSp.first())
    }

    @Test
    fun `settings screen shows classic quran font section without excluded elements and gates outline color`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        runBlocking {
            val repo = SettingsRepository(app)
            repo.resetAllSettings()
            repo.setShowLetterOutline(false)
        }
        val viewModel = createTestViewModel(app)

        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                QuranCompanionTheme(appSettings = AppSettings()) {
                    SettingsScreen(viewModel = viewModel, onBack = {})
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("إعدادات").assertIsDisplayed()
        composeRule.onNodeWithText("خط القرآن الكريم").assertIsDisplayed()
        composeRule.onNodeWithTag("quran_font_section_icon").assertIsDisplayed()

        composeRule.onNodeWithText("حجم الخط").assertIsDisplayed()
        composeRule.onNodeWithText("تعيين حجم الخط لنص القرآن الكريم").assertIsDisplayed()

        composeRule.onNodeWithText("لون الخط").assertIsDisplayed()
        composeRule.onNodeWithText("تعيين لون الخط لنص القرآن الكريم").assertIsDisplayed()
        composeRule.onNodeWithTag("quran_text_color_preview_square", useUnmergedTree = true).assertIsDisplayed()

        composeRule.onNodeWithText("حدود الأحرف").assertIsDisplayed()
        composeRule.onNodeWithText("حدد هذا الخيار لتمكين رسم الحدود حول أحرف القرآن الكريم").assertIsDisplayed()

        composeRule.onNodeWithText("الخط سميك").assertIsDisplayed()
        composeRule.onNodeWithText("حدد هذا الخيار لإظهار النصوص الكريمة بالخط السميك").assertIsDisplayed()

        composeRule.onNodeWithText("لون حدود الأحرف").assertIsDisplayed()
        composeRule.onNodeWithText("يمكنك اختيار لون حدود المفضل في نص القرآن الكريم").assertIsDisplayed()
        composeRule.onNodeWithTag("setting_letter_outline_color").assertIsNotEnabled()

        // Verify excluded UI items are absent
        assertTrue(composeRule.onAllNodesWithText("تلقائي حسب الثيم").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("مريح").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("متوازن").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("مضغوط").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithText("الزخرفة والإطار الإسلامي").fetchSemanticsNodes().isEmpty())

        // Enable letter outline -> outline color preference becomes enabled
        composeRule.onNodeWithTag("setting_letter_outline").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            runCatching {
                composeRule.onNodeWithTag("setting_letter_outline_color").assertIsEnabled()
                true
            }.getOrDefault(false)
        }

        // Open Font Size Radio Dialog and select 60 unit
        composeRule.onNodeWithTag("setting_quran_font_size").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("font_size_radio_list").assertIsDisplayed()
        composeRule.onNodeWithText("18 unit").assertIsDisplayed()
        composeRule.onNodeWithTag("font_size_radio_list").performScrollToNode(hasTestTag("font_size_radio_60"))
        composeRule.onNodeWithText("60 unit").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Open HSV Color Picker Dialog from لون الخط
        composeRule.onNodeWithTag("setting_quran_text_color").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("اختيار لون").assertIsDisplayed()
        composeRule.onNodeWithTag("hsv_color_wheel_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("hsv_alpha_slider").assertIsDisplayed()
        composeRule.onNodeWithTag("hsv_brightness_slider").assertIsDisplayed()
        composeRule.onNodeWithText("حسناً").assertIsDisplayed()
        composeRule.onNodeWithText("إلغاء").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `font size radio dialog covers 18 to 70 step 2 and hsv dialog invokes confirm`() {
        var selectedSize by mutableStateOf(24)
        var confirmedColor by mutableStateOf(0L)
        var showSizeDialog by mutableStateOf(true)
        var showColorDialog by mutableStateOf(false)

        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                QuranCompanionTheme(appSettings = AppSettings()) {
                    if (showSizeDialog) {
                        QuranFontSizeRadioDialog(
                            currentSizeSp = selectedSize,
                            onSelectSize = { selectedSize = it },
                            onDismiss = { showSizeDialog = false }
                        )
                    }
                    if (showColorDialog) {
                        HsvColorWheelPickerDialog(
                            title = "اختيار لون",
                            initialColorArgb = 0xFFD32F2FL,
                            onConfirm = {
                                confirmedColor = it
                                showColorDialog = false
                            },
                            onDismiss = { showColorDialog = false }
                        )
                    }
                }
            }
        }

        composeRule.onNodeWithTag("font_size_radio_list").performScrollToNode(hasTestTag("font_size_radio_70"))
        composeRule.onNodeWithText("70 unit").performClick()
        composeRule.waitForIdle()
        assertEquals(70, selectedSize)

        showColorDialog = true
        composeRule.waitForIdle()
        composeRule.onNodeWithText("اختيار لون").assertIsDisplayed()
        composeRule.onNodeWithTag("color_picker_confirm_btn").performClick()
        composeRule.waitForIdle()
        assertEquals(0xFFD32F2FL, confirmedColor)
    }

    @Test
    fun `mushaf page places basmala centered inside page for surah 112 and omits for surah 9 and surah 1`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        runBlocking {
            val repo = SettingsRepository(app)
            repo.resetAllSettings()
            repo.setBrowseMode(BrowseMode.PAGE_BY_PAGE)
            repo.setShowTashkeel(true)

            val dao = QuranAppDatabase.getInstance(app).quranLocalDao()
            val tawbahAyahs = (1..129).map { num ->
                com.example.data.local.db.CachedAyahEntity(
                    globalNumber = 1235 + num,
                    surahNumber = 9,
                    surahName = "التوبة",
                    numberInSurah = num,
                    page = 187,
                    juz = 10,
                    textUthmani = if (num == 1) "بَرَآءَةٞ مِّنَ اللَّهِ وَرَسُولِهِۦ" else "آية $num",
                    tafsirMuyassar = "",
                    translationEn = "",
                    wordMeaning = ""
                )
            }
            dao.upsertAyahs(tawbahAyahs)
        }
        val viewModel = createTestViewModel(app)
        // Surah Al-Ikhlas (112) is bundled offline -> should display a single centered Basmala inside page
        viewModel.loadSurah(112, 1)

        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                QuranCompanionTheme(appSettings = AppSettings(browseMode = BrowseMode.PAGE_BY_PAGE)) {
                    MushafScreen(
                        viewModel = viewModel,
                        onOpenIndex = {},
                        onOpenAudioPlayer = {}
                    )
                }
            }
        }

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("قُلْ هُوَ اللَّهُ أَحَدٌ", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Only a single Basmala inside the Mushaf page frame (no duplicate standalone Basmala)
        val basmalaNodes = composeRule.onAllNodes(hasTestTag("mushaf_page_basmala")).fetchSemanticsNodes()
        assertEquals(1, basmalaNodes.size)
        composeRule.onNodeWithTag("mushaf_page_basmala").assertIsDisplayed()

        // Switch to Surah At-Tawbah (9) -> Basmala must NOT appear
        viewModel.loadSurah(9, 1)
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("بَرَآءَةٞ", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        val tawbahBasmalaNodes = composeRule.onAllNodes(hasTestTag("mushaf_page_basmala")).fetchSemanticsNodes()
        assertEquals(0, tawbahBasmalaNodes.size)

        // Switch to Surah Al-Fatihah (1) -> no separate mushaf_page_basmala header
        viewModel.loadSurah(1, 1)
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("الْحَمْدُ لِلَّهِ", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        val fatihahBasmalaNodes = composeRule.onAllNodes(hasTestTag("mushaf_page_basmala")).fetchSemanticsNodes()
        assertEquals(0, fatihahBasmalaNodes.size)
    }
}
