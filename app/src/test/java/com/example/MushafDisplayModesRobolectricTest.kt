package com.example

import android.content.Context
import android.content.pm.ActivityInfo
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.example.mushafs.core.MushafOrientationEffect
import com.example.mushafs.core.MushafOrientationMode
import com.example.mushafs.core.MushafPageLayoutMode
import com.example.mushafs.core.MushafSpreadLayoutHelper
import com.example.mushafs.core.MushafSystemBarsEffect
import com.example.mushafs.core.resolveAndroidScreenOrientation
import com.example.mushafs.lazuli569.Lazuli569DataStore
import com.example.mushafs.lazuli569.Lazuli569MushafProfile
import com.example.mushafs.lazuli569.MushafDisplaySettingsSheet
import com.example.mushafs.lazuli569.MushafDisplayToolbarStrip
import com.example.mushafs.lazuli569.MushafFullScreenFloatingControls
import com.example.ui.theme.QuranCompanionTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MushafDisplayModesRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    // Scenario 1: Portrait open uses single page and preserves aspect ratio
    @Test
    fun scenario01_portraitOpen_usesSinglePageAndPreservesAspect() {
        val showTwoPage = MushafSpreadLayoutHelper.shouldShowTwoPageSpread(
            layoutMode = MushafPageLayoutMode.SINGLE_PAGE,
            isLandscape = false,
            isCinematicMode = false,
            availableWidthDp = 412f
        )
        assertFalse(showTwoPage)

        val fit = MushafSpreadLayoutHelper.computeAspectFitSize(
            availableWidth = 400f,
            availableHeight = 760f,
            contentAspect = 0.707f
        )
        assertTrue(fit.width <= 400f)
        assertTrue(fit.height <= 760f)
        assertTrue(MushafSpreadLayoutHelper.isAspectRatioPreserved(0.707f, fit))
    }

    // Scenario 2: Rotate to Landscape switches orientation & expands available width
    @Test
    fun scenario02_rotateToLandscape_mapsToSensorLandscapeAndExpandsFit() {
        val nextMode = MushafSpreadLayoutHelper.resolveNextOrientationToggle(isCurrentlyLandscape = false)
        assertEquals(MushafOrientationMode.LANDSCAPE, nextMode)
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE,
            resolveAndroidScreenOrientation(nextMode)
        )

        val portraitFit = MushafSpreadLayoutHelper.computeAspectFitSize(390f, 700f, 0.707f)
        val landscapeSpread = MushafSpreadLayoutHelper.computeSpreadFitSizes(
            availableWidth = 840f,
            availableHeight = 380f,
            spineGap = 4f,
            rightAspect = 0.707f,
            leftAspect = 0.707f
        )
        val landscapeLeft = requireNotNull(landscapeSpread.left)
        assertTrue(
            MushafSpreadLayoutHelper.isAspectRatioPreserved(0.707f, landscapeSpread.right)
        )
        assertTrue(
            MushafSpreadLayoutHelper.isAspectRatioPreserved(0.707f, landscapeLeft)
        )
        assertTrue(landscapeSpread.right.width + landscapeLeft.width > portraitFit.width)
    }

    // Scenario 3: Return to Portrait maps correctly and displays single page
    @Test
    fun scenario03_returnToPortrait_mapsToSensorPortrait() {
        val backToPortrait = MushafSpreadLayoutHelper.resolveNextOrientationToggle(isCurrentlyLandscape = true)
        assertEquals(MushafOrientationMode.PORTRAIT, backToPortrait)
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT,
            resolveAndroidScreenOrientation(backToPortrait)
        )
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED,
            resolveAndroidScreenOrientation(MushafOrientationMode.AUTO)
        )
    }

    // Scenario 4 & 5: Enter Full Screen & Exit Full Screen button + SystemBarsEffect safety
    @Test
    fun scenario04_05_fullScreenEnterAndExit_controlsWorkSafely() {
        var fullScreen by mutableStateOf(false)
        var controlsVisible by mutableStateOf(false)

        composeTestRule.setContent {
            QuranCompanionTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    MushafSystemBarsEffect(isFullScreen = fullScreen)
                    if (!fullScreen) {
                        MushafDisplayToolbarStrip(
                            isLandscape = true,
                            orientationMode = MushafOrientationMode.LANDSCAPE,
                            effectiveTwoPageSpread = true,
                            preferredLayoutMode = MushafPageLayoutMode.TWO_PAGE_SPREAD,
                            isFullScreen = false,
                            isCinematicMode = false,
                            zoomScale = 1f,
                            canShowTwoPageHere = true,
                            onToggleOrientation = {},
                            onToggleSpreadLayout = {},
                            onToggleFullScreen = {
                                fullScreen = true
                                controlsVisible = true
                            },
                            onToggleCinematicMode = {},
                            onResetZoom = {},
                            onOpenDisplaySettings = {}
                        )
                    } else {
                        MushafFullScreenFloatingControls(
                            visible = controlsVisible,
                            pageLabel = "ص ١-٢/٥٦٩",
                            isLandscape = true,
                            effectiveTwoPageSpread = true,
                            isCinematicMode = false,
                            zoomScale = 1f,
                            onExitFullScreen = {
                                fullScreen = false
                                controlsVisible = false
                            },
                            onToggleOrientation = {},
                            onToggleSpreadLayout = {},
                            onToggleCinematicMode = {},
                            onResetZoom = {}
                        )
                    }
                }
            }
        }

        composeTestRule.onNodeWithTag("lazuli569_fullscreen_btn").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertTrue(fullScreen)

        composeTestRule.onNodeWithTag("lazuli569_exit_fullscreen_btn").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertFalse(fullScreen)
        composeTestRule.onNodeWithTag("lazuli569_fullscreen_btn").assertIsDisplayed()
    }

    // Scenario 6: Single-page Landscape stays single page when user selects SINGLE_PAGE
    @Test
    fun scenario06_singlePageLandscape_respectedEvenOnWideScreen() {
        val showTwoPage = MushafSpreadLayoutHelper.shouldShowTwoPageSpread(
            layoutMode = MushafPageLayoutMode.SINGLE_PAGE,
            isLandscape = true,
            isCinematicMode = false,
            availableWidthDp = 900f
        )
        assertFalse(showTwoPage)
    }

    // Scenario 7: Two-page spread strictly follows Arabic RTL order (rightPage < leftPage)
    @Test
    fun scenario07_twoPageSpread_strictlyFollowsArabicRtlOrder() {
        val spreads = MushafSpreadLayoutHelper.buildSpreads(Lazuli569MushafProfile.TOTAL_PAGES)
        // 569 pages => ceil(569 / 2) = 285 spreads
        assertEquals(285, spreads.size)
        // First spread: right = 1, left = 2
        assertEquals(1, spreads.first().rightPage)
        assertEquals(2, spreads.first().leftPage)
        // Second spread: right = 3, left = 4
        assertEquals(3, spreads[1].rightPage)
        assertEquals(4, spreads[1].leftPage)
        // Every facing pair satisfies rightPage < leftPage
        spreads.forEach { spread ->
            val left = spread.leftPage
            if (left != null) {
                assertTrue("Expected rightPage < leftPage for $spread", spread.rightPage < left)
            }
        }
        // Final odd page 569 stands alone on the right
        assertEquals(569, spreads.last().rightPage)
        assertNull(spreads.last().leftPage)
    }

    // Scenario 8: Zoom & Pan clamping in Landscape + Reset Zoom button visibility
    @Test
    fun scenario08_zoomInLandscape_clampsScaleAndPanAndShowsResetButton() {
        assertEquals(3.5f, MushafSpreadLayoutHelper.clampZoom(2.0f, 3.0f), 0.001f)
        assertEquals(1.0f, MushafSpreadLayoutHelper.clampZoom(1.2f, 0.5f), 0.001f)

        val unzoomedPan = MushafSpreadLayoutHelper.clampPanOffset(
            candidate = Offset(120f, -80f),
            zoomScale = 1.0f,
            contentWidthPx = 800f,
            contentHeightPx = 500f
        )
        assertEquals(Offset.Zero, unzoomedPan)

        val zoomedPan = MushafSpreadLayoutHelper.clampPanOffset(
            candidate = Offset(9999f, -9999f),
            zoomScale = 2.0f,
            contentWidthPx = 800f,
            contentHeightPx = 500f
        )
        // max offset = (size * (2 - 1)) / 2
        assertEquals(400f, zoomedPan.x, 0.01f)
        assertEquals(-250f, zoomedPan.y, 0.01f)

        var resetClicked = false
        composeTestRule.setContent {
            QuranCompanionTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    MushafDisplayToolbarStrip(
                        isLandscape = true,
                        orientationMode = MushafOrientationMode.LANDSCAPE,
                        effectiveTwoPageSpread = true,
                        preferredLayoutMode = MushafPageLayoutMode.TWO_PAGE_SPREAD,
                        isFullScreen = false,
                        isCinematicMode = false,
                        zoomScale = 2.2f,
                        canShowTwoPageHere = true,
                        onToggleOrientation = {},
                        onToggleSpreadLayout = {},
                        onToggleFullScreen = {},
                        onToggleCinematicMode = {},
                        onResetZoom = { resetClicked = true },
                        onOpenDisplaySettings = {}
                    )
                }
            }
        }
        composeTestRule.onNodeWithTag("lazuli569_reset_zoom_btn").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertTrue(resetClicked)
    }

    // Scenario 9: Bounded adjacent page preloading in Full Screen / Spread mode
    @Test
    fun scenario09_swipeTurnInFullScreen_preloadsBoundedAdjacentPages() {
        val spreads = MushafSpreadLayoutHelper.buildSpreads(569)
        val midSpread = spreads[MushafSpreadLayoutHelper.spreadIndexForPage(10, 569)]
        assertEquals(9, midSpread.rightPage)
        assertEquals(10, midSpread.leftPage)

        val preloadTwoPage = MushafSpreadLayoutHelper.adjacentPagesToPreload(midSpread, 569, twoPageSpread = true)
        assertEquals(listOf(11, 12, 8, 7), preloadTwoPage)
        assertTrue(preloadTwoPage.all { it in 1..569 })

        val firstSpreadPreload = MushafSpreadLayoutHelper.adjacentPagesToPreload(spreads.first(), 569, twoPageSpread = true)
        assertEquals(listOf(3, 4), firstSpreadPreload)

        val lastSpreadPreload = MushafSpreadLayoutHelper.adjacentPagesToPreload(spreads.last(), 569, twoPageSpread = true)
        assertEquals(listOf(568, 567), lastSpreadPreload)
    }

    // Scenario 10: Preserve page across orientation change & single <-> two-page toggle
    @Test
    fun scenario10_preservePage_acrossOrientationAndLayoutSwitches() {
        listOf(1, 2, 15, 16, 284, 568, 569).forEach { page ->
            val spreadIndex = MushafSpreadLayoutHelper.spreadIndexForPage(page, 569)
            val spreads = MushafSpreadLayoutHelper.buildSpreads(569)
            val spread = spreads[spreadIndex]
            assertTrue("Spread $spread should contain page $page", spread.contains(page))
            val primary = MushafSpreadLayoutHelper.primaryPageForSpread(spreadIndex, 569)
            assertTrue(primary == page || primary + 1 == page)
        }
    }

    // Scenario 11: Restore original Activity orientation on exiting Mushaf viewer
    @Test
    fun scenario11_restoreOriginalAppOrientation_onViewerDispose() {
        val activity = composeTestRule.activity
        activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        var inMushafViewer by mutableStateOf(true)

        composeTestRule.setContent {
            if (inMushafViewer) {
                MushafOrientationEffect(mode = MushafOrientationMode.LANDSCAPE)
            }
        }
        composeTestRule.waitForIdle()
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE, activity.requestedOrientation)

        composeTestRule.runOnUiThread { inMushafViewer = false }
        composeTestRule.waitForIdle()
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, activity.requestedOrientation)
    }

    // Scenario 12: No cropping & aspect ratio preserved across all common device ratios
    @Test
    fun scenario12_aspectRatioIntegrity_noCroppingAcrossScreenSizes() {
        val aspect = 0.707f
        val viewports = listOf(
            320f to 568f,   // small phone portrait
            390f to 844f,   // modern phone portrait
            844f to 390f,   // modern phone landscape
            1024f to 768f,  // tablet landscape
            768f to 1024f,  // tablet portrait
            1280f to 500f   // ultra-wide foldable landscape
        )
        viewports.forEach { (w, h) ->
            val single = MushafSpreadLayoutHelper.computeAspectFitSize(w, h, aspect)
            assertTrue("Single width overflow on ${w}x$h", single.width <= w + 0.01f)
            assertTrue("Single height overflow on ${w}x$h", single.height <= h + 0.01f)
            assertTrue("Single aspect drift on ${w}x$h", MushafSpreadLayoutHelper.isAspectRatioPreserved(aspect, single))

            val spread = MushafSpreadLayoutHelper.computeSpreadFitSizes(w, h, spineGap = 4f, aspect, aspect)
            val spreadLeft = requireNotNull(spread.left)
            assertTrue("Spread width overflow on ${w}x$h", spread.right.width + spreadLeft.width + 4f <= w + 0.05f)
            assertTrue("Spread height overflow on ${w}x$h", spread.right.height <= h + 0.01f)
            assertTrue("Spread right aspect drift on ${w}x$h", MushafSpreadLayoutHelper.isAspectRatioPreserved(aspect, spread.right))
            assertTrue("Spread left aspect drift on ${w}x$h", MushafSpreadLayoutHelper.isAspectRatioPreserved(aspect, spreadLeft))
        }
    }

    // Scenario 13: Tablet width enables two-page spread in portrait & cinematic mode
    @Test
    fun scenario13_tabletWidth_supportsTwoPageSpreadAndCinematicAuto() {
        val tabletPortraitTwoPage = MushafSpreadLayoutHelper.shouldShowTwoPageSpread(
            layoutMode = MushafPageLayoutMode.TWO_PAGE_SPREAD,
            isLandscape = false,
            isCinematicMode = false,
            availableWidthDp = 768f
        )
        assertTrue(tabletPortraitTwoPage)

        val cinematicLayout = MushafSpreadLayoutHelper.layoutModeForCinematicEntry(
            availableWidthDp = 768f,
            targetLandscapeWidthDp = 1024f
        )
        assertEquals(MushafPageLayoutMode.TWO_PAGE_SPREAD, cinematicLayout)
    }

    // Scenario 14: Small screen width gracefully stays single page
    @Test
    fun scenario14_smallScreenWidth_fallsBackToSinglePage() {
        val smallScreenTwoPage = MushafSpreadLayoutHelper.shouldShowTwoPageSpread(
            layoutMode = MushafPageLayoutMode.TWO_PAGE_SPREAD,
            isLandscape = false,
            isCinematicMode = true,
            availableWidthDp = 360f
        )
        assertFalse(smallScreenTwoPage)

        val tinyLandscape = MushafSpreadLayoutHelper.layoutModeForCinematicEntry(
            availableWidthDp = 320f,
            targetLandscapeWidthDp = 480f
        )
        assertEquals(MushafPageLayoutMode.SINGLE_PAGE, tinyLandscape)
    }

    // Scenario 15: Resume from background & DataStore persistence of display preferences + page
    @Test
    fun scenario15_resumeFromBackground_persistsOrientationLayoutAndLastPage() = runTest {
        val dataStore = Lazuli569DataStore(context)
        dataStore.setOrientationMode(MushafOrientationMode.LANDSCAPE)
        dataStore.setLandscapeLayoutMode(MushafPageLayoutMode.TWO_PAGE_SPREAD)
        dataStore.setFullScreenPreference(true)
        dataStore.saveLastPosition(pageNumber = 142, surahNumber = 6, ayahNumber = 1)

        assertEquals(MushafOrientationMode.LANDSCAPE, dataStore.orientationMode.first())
        assertEquals(MushafPageLayoutMode.TWO_PAGE_SPREAD, dataStore.landscapeLayoutMode.first())
        assertTrue(dataStore.fullScreenPreference.first())
        assertEquals(142, dataStore.getLastPositionSnapshot()?.pageNumber)
    }

    // Bonus UI test: Display Settings Sheet exposes all orientation, layout, full screen, and cinematic controls
    @Test
    fun ui_displaySettingsSheet_exposesAllRequestedOptions() {
        var selectedOrientation = MushafOrientationMode.AUTO
        var selectedLayout = MushafPageLayoutMode.SINGLE_PAGE
        var cinematicEnabled = false

        composeTestRule.setContent {
            QuranCompanionTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    MushafDisplaySettingsSheet(
                        orientationMode = selectedOrientation,
                        layoutMode = selectedLayout,
                        isFullScreen = false,
                        isCinematicMode = cinematicEnabled,
                        onOrientationModeChange = { selectedOrientation = it },
                        onLayoutModeChange = { selectedLayout = it },
                        onFullScreenChange = {},
                        onCinematicModeChange = { cinematicEnabled = it },
                        onDismiss = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("lazuli569_orientation_opt_landscape").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("lazuli569_layout_opt_two_page").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("lazuli569_settings_cinematic_switch").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        assertEquals(MushafOrientationMode.LANDSCAPE, selectedOrientation)
        assertEquals(MushafPageLayoutMode.TWO_PAGE_SPREAD, selectedLayout)
        assertTrue(cinematicEnabled)
    }
}
