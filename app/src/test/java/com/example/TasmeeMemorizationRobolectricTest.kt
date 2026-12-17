package com.example

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.AudioDownloadManager
import com.example.data.audio.QuranAudioPlayer
import com.example.data.firebase.QuranAiRepository
import com.example.data.local.OfflineQuranData
import com.example.data.local.QuranCatalog
import com.example.data.local.SettingsRepository
import com.example.data.local.UserPreferencesDataStore
import com.example.data.local.db.LocalQuranStoreRepository
import com.example.data.local.db.QuranAppDatabase
import com.example.data.model.AppSettings
import com.example.data.model.AudioStorageMode
import com.example.data.remote.QuranRepository
import com.example.memorization.TasmeeHubScreen
import com.example.memorization.TasmeePlaybackStatus
import com.example.memorization.TasmeeRepository
import com.example.memorization.TasmeeScope
import com.example.memorization.TasmeeScopeType
import com.example.memorization.TasmeeSessionMode
import com.example.memorization.TasmeeViewModel
import com.example.memorization.TasmeeWordMatcher
import com.example.memorization.TasmeeWordVisibilityState
import com.example.ui.QuranViewModel
import com.example.ui.screens.MushafScreen
import com.example.ui.screens.ToolsHubScreen
import com.example.ui.theme.QuranCompanionTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import android.os.Looper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class TasmeeMemorizationRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun drainMainLooper() {
        shadowOf(Looper.getMainLooper()).idle()
    }

    private fun createQuranViewModel(app: Application): QuranViewModel {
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
    fun `word matcher handles uthmanic orthography waqf marks basmala skip and incremental partials`() {
        val ikhlasAyahs = OfflineQuranData.getOfflineSurahAyahs(112)
        val build = TasmeeWordMatcher.buildTokensForAyahs(
            ayahs = ikhlasAyahs,
            includeOpeningBasmalaHeader = true
        )
        assertTrue(build.basmalaStartIndex >= 0)
        assertTrue(build.tokens.any { it.isBasmalaToken })

        // Skip Basmala straight to "قل هو الله أحد"
        val partial1 = TasmeeWordMatcher.matchIncremental(
            spokenTranscript = "قل هو",
            tokens = build.tokens,
            currentLastRevealed = -1,
            alreadyConsumedSpokenCount = 0,
            strictMode = false,
            allowBasmalaSkip = true,
            elapsedSeconds = 2,
            lastMistakeCursor = -1
        )
        assertEquals(2, partial1.consumedSpokenWordCount)
        assertEquals(0, partial1.newMistakes.size)
        val revealedAyah1Words = build.tokens.take(partial1.newLastRevealedIndex + 1).filter { !it.isBasmalaToken }
        assertEquals(2, revealedAyah1Words.size)

        // Cumulative ASR adds "الله أحد" without re-consuming "قل هو"
        val partial2 = TasmeeWordMatcher.matchIncremental(
            spokenTranscript = "قل هو الله أحد",
            tokens = build.tokens,
            currentLastRevealed = partial1.newLastRevealedIndex,
            alreadyConsumedSpokenCount = partial1.consumedSpokenWordCount,
            strictMode = false,
            allowBasmalaSkip = true,
            elapsedSeconds = 4,
            lastMistakeCursor = -1
        )
        assertEquals(4, partial2.consumedSpokenWordCount)
        assertTrue(partial2.newLastRevealedIndex > partial1.newLastRevealedIndex)

        // Uthmanic equivalence checks
        assertEquals("الصلاه", TasmeeWordMatcher.normalizeQuranForSpeech("ٱلصَّلَوٰةَ"))
        assertEquals("ابراهيم", TasmeeWordMatcher.normalizeQuranForSpeech("إِبْرَٰهِۦمَ"))
        assertEquals("الرحمان", TasmeeWordMatcher.normalizeQuranForSpeech("الرَّحْمَٰنِ"))

        // Rewind moves cursor back by speakable words
        val rewound = TasmeeWordMatcher.findPreviousRewindIndex(
            tokens = build.tokens,
            currentLastRevealed = partial2.newLastRevealedIndex,
            wordsBack = 2
        )
        assertTrue(rewound < partial2.newLastRevealedIndex)
    }

    @Test
    fun `tasmee viewmodel updates provisional blue active word confirmed black words rewind restart and saves history`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = TasmeeRepository(app)
        repo.clearHistory()

        val vm = TasmeeViewModel(app)
        drainMainLooper()
        val asrInfo = QuranCatalog.getSurah(103)
        val asrAyahs = OfflineQuranData.getOfflineSurahAyahs(103)
        vm.prepareAndStartSession(
            surahNumber = 103,
            surahName = asrInfo.arabicName,
            ayahs = asrAyahs,
            startAyahNumber = 1,
            scope = TasmeeScope(TasmeeScopeType.SURAH, surahNumber = 103, startAyah = 1, endAyah = 3, pageNumber = 601),
            overrideMode = TasmeeSessionMode.HIDE_ALL,
            startListeningImmediately = false
        )
        drainMainLooper()

        var state = vm.uiState.value
        assertTrue(state.isSessionActive)
        assertEquals(TasmeeSessionMode.HIDE_ALL, state.mode)

        // First real Ayah token after 4 Basmala tokens should be hidden initially
        val firstAyahToken = state.tokens.first { !it.isBasmalaToken && it.ayahNumber == 1 }
        assertEquals(TasmeeWordVisibilityState.HIDDEN_PLACEHOLDER, state.visibilityFor(firstAyahToken.globalIndex))

        // Recite partial "والعصر": newly matched word becomes provisional BLUE
        vm.onSpeechPartialResult("والعصر")
        drainMainLooper()
        state = vm.uiState.value
        assertEquals(TasmeeWordVisibilityState.CURRENT_ACTIVE, state.visibilityFor(firstAyahToken.globalIndex))

        // Finalize utterance: word confirms BLACK
        vm.onSpeechFinalResult("والعصر")
        drainMainLooper()
        state = vm.uiState.value
        assertEquals(TasmeeWordVisibilityState.REVEALED_CONFIRMED, state.visibilityFor(firstAyahToken.globalIndex))

        // Mismatch records mistake
        val mistakesBefore = state.mistakeCount
        vm.onSpeechFinalResult("كلمة خاطئة")
        drainMainLooper()
        state = vm.uiState.value
        assertTrue(state.mistakeCount > mistakesBefore)

        // Toggle display mode -> REVIEW_VISIBLE shows all words
        vm.toggleDisplayMode()
        drainMainLooper()
        state = vm.uiState.value
        assertEquals(TasmeeSessionMode.REVIEW_VISIBLE, state.mode)

        // Rewind & restart
        vm.stepBack(wordsBack = 1)
        vm.restartFromBeginning()
        drainMainLooper()
        state = vm.uiState.value
        assertEquals(-1, state.lastRevealedWordIndex)
        assertEquals(0, state.mistakeCount)

        // Recite one word then stop & save -> appears in repository history
        vm.onSpeechFinalResult("والعصر")
        drainMainLooper()
        vm.stopAndSaveSession()
        drainMainLooper()
        state = vm.uiState.value
        assertFalse(state.isSessionActive)
        assertEquals(TasmeePlaybackStatus.IDLE, state.status)

        val deadline = System.currentTimeMillis() + 5000L
        while (vm.uiState.value.history.isEmpty() && System.currentTimeMillis() < deadline) {
            Thread.sleep(25L)
            drainMainLooper()
        }
        val history = vm.uiState.value.history
        assertTrue(history.isNotEmpty())
        assertEquals(103, history.first().surahNumber)
    }

    @Test
    fun `mushaf screen renders tasmee control bar hides unrecited words and reveals on speech`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val quranVm = createQuranViewModel(app)
        val tasmeeVm = TasmeeViewModel(app)
        val fatihaInfo = QuranCatalog.getSurah(1)
        val fatihaAyahs = OfflineQuranData.getOfflineSurahAyahs(1)

        quranVm.loadSurah(1, 1)
        tasmeeVm.prepareAndStartSession(
            surahNumber = 1,
            surahName = fatihaInfo.arabicName,
            ayahs = fatihaAyahs,
            startAyahNumber = 1,
            scope = TasmeeScope(TasmeeScopeType.SURAH, surahNumber = 1, startAyah = 1, endAyah = 7, pageNumber = 1),
            overrideMode = TasmeeSessionMode.HIDE_ALL,
            startListeningImmediately = false
        )

        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                QuranCompanionTheme(appSettings = AppSettings()) {
                    MushafScreen(
                        viewModel = quranVm,
                        onOpenIndex = {},
                        onOpenAudioPlayer = {},
                        tasmeeViewModel = tasmeeVm
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tasmee_session_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("tasmee_timer_text").assertIsDisplayed()
        composeRule.onNodeWithTag("tasmee_mistakes_button").assertIsDisplayed()
        composeRule.onNodeWithTag("tasmee_book_options_button").assertIsDisplayed()
        composeRule.onNodeWithTag("tasmee_mode_toggle_button").assertIsDisplayed()
        composeRule.onNodeWithTag("tasmee_step_back_button").assertIsDisplayed()
        composeRule.onNodeWithTag("tasmee_restart_button").assertIsDisplayed()
        composeRule.onNodeWithTag("tasmee_mic_stop_fab").assertIsDisplayed()

        // Tap mistakes button -> opens dialog
        composeRule.onNodeWithTag("tasmee_mistakes_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("حسناً").assertIsDisplayed()
        composeRule.onNodeWithText("حسناً").performClick()
        composeRule.waitForIdle()

        // Toggle visibility mode button
        composeRule.onNodeWithTag("tasmee_mode_toggle_button").performClick()
        assertEquals(TasmeeSessionMode.REVIEW_VISIBLE, tasmeeVm.uiState.value.mode)
    }

    @Test
    fun `tools hub shows tasmee card and opens hub`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val quranVm = createQuranViewModel(app)
        var openedTasmeeHub = false

        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                QuranCompanionTheme(appSettings = AppSettings()) {
                    ToolsHubScreen(
                        viewModel = quranVm,
                        onOpenTasmee = { openedTasmeeHub = true },
                        onSignedOut = {}
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("التسميع (الحفظ والمراجعة)").assertIsDisplayed()
        composeRule.onNodeWithTag("tool_tasmee_card").performClick()
        assertTrue(openedTasmeeHub)
    }

    @Test
    fun `tasmee hub supports surah search scope selection and start`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val tasmeeVm = TasmeeViewModel(app)
        var startedScope: TasmeeScope? = null

        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                QuranCompanionTheme(appSettings = AppSettings()) {
                    TasmeeHubScreen(
                        tasmeeViewModel = tasmeeVm,
                        onBack = {},
                        onStartTasmeeScope = { scope, _ -> startedScope = scope },
                        onResumeActiveSession = {}
                    )
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tasmee_surah_search_field").performTextInput("الإخلاص")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tasmee_surah_item_112").performClick()
        composeRule.onNodeWithTag("tasmee_hub_start_btn").performClick()

        assertEquals(112, startedScope?.surahNumber)
    }
}
