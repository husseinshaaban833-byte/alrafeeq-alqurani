package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.data.model.AppSettings
import com.example.data.model.Ayah
import com.example.radio.livetracking.LiveRecognitionResult
import com.example.radio.livetracking.LiveTrackingCard
import com.example.radio.livetracking.LiveTrackingSettings
import com.example.radio.livetracking.LiveTrackingStatus
import com.example.radio.livetracking.LiveTrackingUiState
import com.example.radio.livetracking.QuranVerseMatcher
import com.example.radio.livetracking.RecitationSignal
import com.example.ui.theme.QuranCompanionTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class LiveQuranTrackingRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleCorpus(): List<Ayah> = listOf(
        Ayah(1, 1, "الفاتحة", 1, 1, 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "", "", ""),
        Ayah(2, 1, "الفاتحة", 2, 1, 1, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "", "", ""),
        Ayah(3, 1, "الفاتحة", 3, 1, 1, "الرَّحْمَٰنِ الرَّحِيمِ", "", "", ""),
        Ayah(4, 1, "الفاتحة", 4, 1, 1, "مَالِكِ يَوْمِ الدِّينِ", "", "", ""),
        Ayah(5, 1, "الفاتحة", 5, 1, 1, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "", "", ""),
        Ayah(6, 1, "الفاتحة", 6, 1, 1, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "", "", ""),
        // Identical mutashabihat pair (Surah 55)
        Ayah(4914, 55, "الرحمن", 13, 531, 27, "فَبِأَيِّ آلَاءِ رَبِّكُمَا تُكَذِّبَانِ", "", "", ""),
        Ayah(4917, 55, "الرحمن", 16, 531, 27, "فَبِأَيِّ آلَاءِ رَبِّكُمَا تُكَذِّبَانِ", "", "", ""),
        // Surah transition pair (112 -> 113)
        Ayah(6225, 112, "الإخلاص", 4, 604, 30, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "", "", ""),
        Ayah(6226, 113, "الفلق", 1, 604, 30, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "", "", ""),
        Ayah(6227, 113, "الفلق", 2, 604, 30, "مِن شَرِّ مَا خَلَقَ", "", "", ""),
        // Long verse for mid-ayah snippet test (Ayat al-Kursi)
        Ayah(
            262, 2, "البقرة", 255, 42, 3,
            "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ",
            "", "", ""
        )
    )

    @Test
    fun `matcher identifies unvocalized verse accurately and rejects non-quran audio`() {
        val matcher = QuranVerseMatcher(sampleCorpus())

        val hit = matcher.match(
            heardArabicText = "اياك نعبد واياك نستعين",
            isQuranRecitation = true,
            aiConfidence = 0.90f
        )
        assertTrue(hit is QuranVerseMatcher.MatchOutcome.Confirmed)
        val confirmed = hit as QuranVerseMatcher.MatchOutcome.Confirmed
        assertEquals(1, confirmed.ayah.surahNumber)
        assertEquals(5, confirmed.ayah.numberInSurah)
        assertTrue(confirmed.confidence >= 0.70f)

        val nonQuran = matcher.match(
            heardArabicText = "اهلا بكم في اذاعة القران الكريم",
            isQuranRecitation = false,
            aiConfidence = 0.95f,
            aiSignal = RecitationSignal.NON_QURAN
        )
        assertTrue(nonQuran is QuranVerseMatcher.MatchOutcome.NonQuran)
    }

    @Test
    fun `matcher handles repetition backtracking mid-ayah snippet and surah transition`() {
        val matcher = QuranVerseMatcher(sampleCorpus())

        // Repetition
        val repeat = matcher.match(
            heardArabicText = "مالك يوم الدين",
            isQuranRecitation = true,
            aiConfidence = 0.88f,
            previousConfirmed = 1 to 4
        ) as QuranVerseMatcher.MatchOutcome.Confirmed
        assertEquals(1 to 4, repeat.ayah.surahNumber to repeat.ayah.numberInSurah)
        assertEquals(RecitationSignal.REPEATED, repeat.signal)

        // Backtracking
        val back = matcher.match(
            heardArabicText = "مالك يوم الدين",
            isQuranRecitation = true,
            aiConfidence = 0.85f,
            previousConfirmed = 1 to 5
        ) as QuranVerseMatcher.MatchOutcome.Confirmed
        assertEquals(1 to 4, back.ayah.surahNumber to back.ayah.numberInSurah)
        assertEquals(RecitationSignal.BACKTRACKED, back.signal)

        // Surah transition (112:4 -> 113:1)
        val transition = matcher.match(
            heardArabicText = "قل اعوذ برب الفلق",
            isQuranRecitation = true,
            aiConfidence = 0.92f,
            previousConfirmed = 112 to 4
        ) as QuranVerseMatcher.MatchOutcome.Confirmed
        assertEquals(113 to 1, transition.ayah.surahNumber to transition.ayah.numberInSurah)
        assertEquals(RecitationSignal.SURAH_TRANSITION, transition.signal)

        // Mid-ayah snippet (Ayat al-Kursi)
        val mid = matcher.match(
            heardArabicText = "لا تاخذه سنة ولا نوم",
            isQuranRecitation = true,
            aiConfidence = 0.86f
        ) as QuranVerseMatcher.MatchOutcome.Confirmed
        assertEquals(2 to 255, mid.ayah.surahNumber to mid.ayah.numberInSurah)
    }

    @Test
    fun `matcher refuses to guess randomly on identical mutashabihat without context`() {
        val matcher = QuranVerseMatcher(sampleCorpus())

        val ambiguous = matcher.match(
            heardArabicText = "فباي الاء ربكما تكذبان",
            isQuranRecitation = true,
            aiConfidence = 0.90f,
            previousConfirmed = null
        )
        assertTrue(
            "Expected LowConfidence on ambiguous identical verses without context, got $ambiguous",
            ambiguous is QuranVerseMatcher.MatchOutcome.LowConfidence
        )

        // With context (55:12 -> 55:13), context disambiguates safely
        val disambiguated = matcher.match(
            heardArabicText = "فباي الاء ربكما تكذبان",
            isQuranRecitation = true,
            aiConfidence = 0.90f,
            previousConfirmed = 55 to 12
        )
        assertTrue(disambiguated is QuranVerseMatcher.MatchOutcome.Confirmed)
        assertEquals(13, (disambiguated as QuranVerseMatcher.MatchOutcome.Confirmed).ayah.numberInSurah)
    }

    @Test
    fun `ui state blocks stale session highlights and gates auto follow strictly on confirmed status`() {
        val resultA = LiveRecognitionResult(
            stationId = "station_cairo",
            sessionId = "session_1",
            surahNumber = 2,
            ayahNumber = 255,
            surahName = "البقرة",
            ayahUthmaniText = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ",
            juzNumber = 3,
            pageNumber = 42,
            confidence = 0.92f,
            audioChunkTimestampMs = 1000L,
            recognizedAtMs = 4000L
        )

        // Different station -> never highlight or follow
        val mismatched = LiveTrackingUiState(
            status = LiveTrackingStatus.CONFIRMED,
            activeStationId = "station_saudi",
            activeSessionId = "session_2",
            isFollowModeActive = true,
            currentConfirmed = resultA
        )
        assertNull(mismatched.activeHighlightForMushaf())
        assertFalse(mismatched.shouldAutoFollowTo(resultA))

        // Low confidence -> keeps highlight only for same session, MUST NOT auto-follow
        val uncertain = LiveTrackingUiState(
            status = LiveTrackingStatus.LOW_CONFIDENCE,
            activeStationId = "station_cairo",
            activeSessionId = "session_1",
            isFollowModeActive = true,
            currentConfirmed = resultA
        )
        assertNotNull(uncertain.activeHighlightForMushaf())
        assertFalse(uncertain.shouldAutoFollowTo(resultA))

        // Confirmed & same session & follow ON -> highlight + auto-follow enabled
        val confirmedState = uncertain.copy(status = LiveTrackingStatus.CONFIRMED)
        assertNotNull(confirmedState.activeHighlightForMushaf())
        assertTrue(confirmedState.shouldAutoFollowTo(resultA))

        // Highlight toggle OFF -> highlight returns null
        val noHighlight = confirmedState.copy(settings = LiveTrackingSettings(highlightAyahEnabled = false))
        assertNull(noHighlight.activeHighlightForMushaf())
    }

    @Test
    fun `LiveTrackingCard displays confirmed verse stale warning open button and all 5 settings toggles`() {
        val sampleResult = LiveRecognitionResult(
            stationId = "station_cairo",
            sessionId = "session_1",
            surahNumber = 1,
            ayahNumber = 5,
            surahName = "الفاتحة",
            ayahUthmaniText = "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
            juzNumber = 1,
            pageNumber = 1,
            confidence = 0.91f,
            audioChunkTimestampMs = 1000L,
            recognizedAtMs = 3500L
        )

        var state by mutableStateOf(
            LiveTrackingUiState(
                status = LiveTrackingStatus.CONFIRMED,
                activeStationId = "station_cairo",
                activeSessionId = "session_1",
                statusMessageArabic = LiveTrackingStatus.CONFIRMED.arabicMessage,
                currentConfirmed = sampleResult,
                indexedAyahCount = 6236
            )
        )
        var openedRef: Pair<Int, Int>? = null

        composeRule.setContent {
            QuranCompanionTheme(appSettings = AppSettings()) {
                LiveTrackingCard(
                    state = state,
                    isRadioPlaying = true,
                    onOpenAyahInMushaf = { s, a -> openedRef = s to a },
                    onStartLiveFollow = { state = state.copy(isFollowModeActive = true) },
                    onToggleFollowMode = { state = state.copy(isFollowModeActive = !state.isFollowModeActive) },
                    onUpdateSettings = { transform -> state = state.copy(settings = transform(state.settings)) },
                    onRetry = {}
                )
            }
        }

        composeRule.onNodeWithText("التعرف الذكي على الآيات").assertIsDisplayed()
        composeRule.onNodeWithTag("live_tracking_ayah_text").assertIsDisplayed()
        composeRule.onNodeWithTag("live_tracking_open_mushaf_button").performClick()
        assertEquals(1 to 5, openedRef)

        // Low confidence shows explicit non-attribution notice while preserving last confirmed verse
        state = state.copy(
            status = LiveTrackingStatus.LOW_CONFIDENCE,
            statusMessageArabic = LiveTrackingStatus.LOW_CONFIDENCE.arabicMessage
        )
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("live_tracking_stale_notice").assertIsDisplayed()

        // Expand settings panel and verify all 5 toggles appear and respond
        composeRule.onNodeWithTag("live_tracking_settings_toggle").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("toggle_auto_recognize").assertIsDisplayed()
        composeRule.onNodeWithTag("toggle_highlight_ayah").assertIsDisplayed()
        composeRule.onNodeWithTag("toggle_follow_in_mushaf").assertIsDisplayed()
        composeRule.onNodeWithTag("toggle_auto_turn_pages").assertIsDisplayed()
        composeRule.onNodeWithTag("toggle_keep_synced").assertIsDisplayed()
        composeRule.onNodeWithTag("toggle_auto_turn_pages").performClick()
        assertFalse(state.settings.autoTurnPagesEnabled)
    }
}
