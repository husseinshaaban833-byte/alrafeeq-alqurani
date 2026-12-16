package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.LayoutDirection
import com.example.data.model.AppSettings
import com.example.data.model.ReaderTheme
import com.example.data.model.SurahLoadMode
import com.example.ui.components.MushafReadingSidebarsOverlay
import com.example.ui.theme.QuranCompanionTheme
import com.example.ui.theme.toPalette
import com.example.util.ReadingScopeProgressCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class ReadingSidebarsRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `madinah calculator computes accurate metrics and seek across all five scopes`() {
        // 1. Single Surah (Al-Fatihah: 7 ayahs)
        val surahStart = ReadingScopeProgressCalculator.computeMadinahMetrics(
            scope = SurahLoadMode.SINGLE_SURAH,
            surahNumber = 1,
            ayahNumber = 1,
            pageNumber = 1,
            speedMultiplier = 1.0f
        )
        assertEquals(0, surahStart.percentInt)
        assertEquals(6, surahStart.remainingUnits)
        assertEquals(1, surahStart.startGlobalAyah)
        assertEquals(7, surahStart.endGlobalAyah)

        val surahEnd = ReadingScopeProgressCalculator.computeMadinahMetrics(
            scope = SurahLoadMode.SINGLE_SURAH,
            surahNumber = 1,
            ayahNumber = 7,
            pageNumber = 1,
            speedMultiplier = 1.0f
        )
        assertEquals(100, surahEnd.percentInt)
        assertEquals(0, surahEnd.remainingUnits)
        assertEquals(0, surahEnd.estimatedRemainingSeconds)

        // 2. Full Quran (Page 302 midpoint / Page 604 end)
        val fullMid = ReadingScopeProgressCalculator.computeMadinahMetrics(
            scope = SurahLoadMode.FULL_MEMORY,
            surahNumber = 18,
            ayahNumber = 75,
            pageNumber = 302,
            speedMultiplier = 1.0f
        )
        assertTrue(fullMid.percentInt in 30..45)
        assertEquals(302, fullMid.remainingUnits)

        val fullEnd = ReadingScopeProgressCalculator.computeMadinahMetrics(
            scope = SurahLoadMode.FULL_MEMORY,
            surahNumber = 114,
            ayahNumber = 6,
            pageNumber = 604,
            speedMultiplier = 1.0f
        )
        assertEquals(100, fullEnd.percentInt)
        assertEquals(0, fullEnd.remainingUnits)

        // 3. Juz 30 (starts at Surah 78 Ayah 1, page 582)
        val juz30Start = ReadingScopeProgressCalculator.computeMadinahMetrics(
            scope = SurahLoadMode.JUZ,
            surahNumber = 78,
            ayahNumber = 1,
            pageNumber = 582,
            speedMultiplier = 1.0f
        )
        assertEquals(0, juz30Start.percentInt)
        assertEquals(22, juz30Start.remainingUnits)
        assertEquals(582, juz30Start.startPage)
        assertEquals(604, juz30Start.endPage)

        // 4. Hizb & Quarter scopes partition Juz cleanly
        val hizbStart = ReadingScopeProgressCalculator.computeMadinahMetrics(
            scope = SurahLoadMode.HIZB,
            surahNumber = 78,
            ayahNumber = 1,
            pageNumber = 582,
            speedMultiplier = 1.0f
        )
        val quarterStart = ReadingScopeProgressCalculator.computeMadinahMetrics(
            scope = SurahLoadMode.HIZB_QUARTER,
            surahNumber = 78,
            ayahNumber = 1,
            pageNumber = 582,
            speedMultiplier = 1.0f
        )
        val juzAyahSpan = juz30Start.endGlobalAyah - juz30Start.startGlobalAyah + 1
        val hizbAyahSpan = hizbStart.endGlobalAyah - hizbStart.startGlobalAyah + 1
        val quarterAyahSpan = quarterStart.endGlobalAyah - quarterStart.startGlobalAyah + 1
        assertTrue(quarterAyahSpan < hizbAyahSpan)
        assertTrue(hizbAyahSpan < juzAyahSpan)

        // 5. Speed multiplier scales remaining ETA inversely
        val slowEta = ReadingScopeProgressCalculator.computeMadinahMetrics(
            scope = SurahLoadMode.JUZ,
            surahNumber = 78,
            ayahNumber = 1,
            pageNumber = 582,
            speedMultiplier = 0.5f
        ).estimatedRemainingSeconds
        val fastEta = ReadingScopeProgressCalculator.computeMadinahMetrics(
            scope = SurahLoadMode.JUZ,
            surahNumber = 78,
            ayahNumber = 1,
            pageNumber = 582,
            speedMultiplier = 2.0f
        ).estimatedRemainingSeconds
        assertTrue(slowEta >= fastEta * 3)

        // 6. Seek fraction targets exact scope boundaries
        val seekStart = ReadingScopeProgressCalculator.targetAyahForMadinahSeek(
            scope = SurahLoadMode.JUZ,
            fraction = 0f,
            currentSurahNumber = 87,
            currentAyahNumber = 1,
            currentPageNumber = 591
        )
        assertEquals(78, seekStart.surahNumber)
        assertEquals(1, seekStart.ayahNumber)

        val seekEnd = ReadingScopeProgressCalculator.targetAyahForMadinahSeek(
            scope = SurahLoadMode.JUZ,
            fraction = 1f,
            currentSurahNumber = 87,
            currentAyahNumber = 1,
            currentPageNumber = 591
        )
        assertEquals(114, seekEnd.surahNumber)
        assertEquals(6, seekEnd.ayahNumber)
    }

    @Test
    fun `lazuli569 calculator computes accurate page progress and seek targets`() {
        val fullMid = ReadingScopeProgressCalculator.computeLazuli569Metrics(
            scope = SurahLoadMode.FULL_MEMORY,
            currentPage = 285,
            speedMultiplier = 1.0f
        )
        assertEquals(50, fullMid.percentInt)
        assertEquals(284, fullMid.remainingUnits)

        val juz30Start = ReadingScopeProgressCalculator.computeLazuli569Metrics(
            scope = SurahLoadMode.JUZ,
            currentPage = 545,
            speedMultiplier = 1.0f
        )
        assertEquals(545, juz30Start.startPage)
        assertEquals(569, juz30Start.endPage)
        assertEquals(0, juz30Start.percentInt)

        val targetEnd = ReadingScopeProgressCalculator.targetPageForLazuli569Seek(
            scope = SurahLoadMode.JUZ,
            fraction = 1f,
            currentPage = 545
        )
        assertEquals(569, targetEnd)
    }

    @Test
    fun `dual sidebars render in rtl allow speed cycling scope switching and collapse reveal`() {
        var currentScope by mutableStateOf(SurahLoadMode.SINGLE_SURAH)
        var isScrolling by mutableStateOf(false)
        var currentSpeed by mutableFloatStateOf(1.0f)
        var isExpanded by mutableStateOf(true)
        var seekCount = 0

        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                QuranCompanionTheme(appSettings = AppSettings(isDarkMode = true)) {
                    val palette = ReaderTheme.ISLAMIC_EMERALD_DARK.toPalette(isDarkMode = true)
                    val metrics = ReadingScopeProgressCalculator.computeMadinahMetrics(
                        scope = currentScope,
                        surahNumber = 2,
                        ayahNumber = 143,
                        pageNumber = 22,
                        speedMultiplier = currentSpeed,
                        isAutoScrolling = isScrolling
                    )
                    Box(modifier = Modifier.fillMaxSize()) {
                        MushafReadingSidebarsOverlay(
                            metrics = metrics,
                            palette = palette,
                            isVisible = true,
                            isExpanded = isExpanded,
                            isAutoScrolling = isScrolling,
                            autoScrollSpeed = currentSpeed,
                            onToggleAutoScroll = { isScrolling = !isScrolling },
                            onSpeedChange = { currentSpeed = it },
                            onSeekFraction = { seekCount++ },
                            onScopeChange = { currentScope = it },
                            onInteraction = {},
                            onRevealSidebars = { isExpanded = true }
                        )
                    }
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sidebar_speed_rail").assertIsDisplayed()
        composeRule.onNodeWithTag("sidebar_progress_rail").assertIsDisplayed()
        composeRule.onNodeWithTag("sidebar_progress_stats").assertIsDisplayed()

        // Toggle auto-scroll play/pause
        composeRule.onNodeWithTag("sidebar_autoscroll_toggle").performClick()
        composeRule.waitForIdle()
        assertTrue(isScrolling)

        // Tap speed badge to cycle preset (1.0x -> 1.5x)
        composeRule.onNodeWithTag("sidebar_speed_badge").performClick()
        composeRule.waitForIdle()
        assertEquals(1.5f, currentSpeed, 0.01f)

        // Open scope selector menu and switch to HIZB
        composeRule.onNodeWithTag("sidebar_scope_selector").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("scope_option_hizb").performClick()
        composeRule.waitForIdle()
        assertEquals(SurahLoadMode.HIZB, currentScope)

        // Tap progress track triggers seek
        composeRule.onNodeWithTag("sidebar_progress_track").performClick()
        composeRule.waitForIdle()
        assertTrue(seekCount > 0)

        // Collapse to minimal handles and tap to reveal
        composeRule.runOnUiThread { isExpanded = false }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sidebar_speed_collapsed_handle").assertIsDisplayed()
        composeRule.onNodeWithTag("sidebar_progress_collapsed_handle").assertIsDisplayed()
        composeRule.onNodeWithTag("sidebar_progress_collapsed_handle").performClick()
        composeRule.waitForIdle()
        assertTrue(isExpanded)
        composeRule.onNodeWithTag("sidebar_speed_rail").assertIsDisplayed()
    }
}
