package com.example.mushafs.core

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import kotlin.math.abs

/**
 * Callback provided by the host Activity/Scaffold so Mushaf viewers can request
 * true edge-to-edge full screen (zeroing Scaffold WindowInsets) without breaking
 * the modular MushafPlugin contract.
 */
val LocalMushafFullScreenController = staticCompositionLocalOf<(Boolean) -> Unit> { {} }

/**
 * Smart screen orientation modes persisted per Mushaf viewer.
 * Original app orientation is always captured and restored on viewer exit.
 */
enum class MushafOrientationMode(val raw: String, val arabicLabel: String) {
    AUTO("auto", "تلقائي"),
    PORTRAIT("portrait", "رأسي"),
    LANDSCAPE("landscape", "أفقي");

    companion object {
        fun fromRaw(value: String?): MushafOrientationMode =
            entries.firstOrNull { it.raw.equals(value, ignoreCase = true) } ?: AUTO
    }
}

/**
 * Reading layout modes available when reading in landscape or wide screens.
 */
enum class MushafPageLayoutMode(val raw: String, val arabicLabel: String) {
    SINGLE_PAGE("single", "صفحة واحدة"),
    TWO_PAGE_SPREAD("two_page", "صفحتان متقابلتان");

    companion object {
        fun fromRaw(value: String?): MushafPageLayoutMode =
            entries.firstOrNull { it.raw.equals(value, ignoreCase = true) } ?: SINGLE_PAGE
    }
}

/**
 * Represents an Arabic RTL open-book spread.
 * In Arabic Mushaf reading order (right-to-left):
 * - [rightPage] is always the earlier/smaller page number (read first).
 * - [leftPage] is the following/higher page number (read second), or null on the final odd page.
 */
@Immutable
data class MushafSpread(
    val rightPage: Int,
    val leftPage: Int?
) {
    val pages: List<Int>
        get() = if (leftPage != null) listOf(rightPage, leftPage) else listOf(rightPage)

    fun contains(pageNumber: Int): Boolean =
        rightPage == pageNumber || leftPage == pageNumber
}

@Immutable
data class AspectFitDimensions(
    val width: Float,
    val height: Float
)

@Immutable
data class SpreadFitDimensions(
    val right: AspectFitDimensions,
    val left: AspectFitDimensions?
)

/**
 * Pure, testable layout and state helpers for Landscape, Two-Page RTL Spread,
 * Full Screen, Zoom clamping, and Cinematic Reading Mode.
 */
object MushafSpreadLayoutHelper {

    const val MIN_ZOOM = 1f
    const val MAX_ZOOM = 3.5f
    const val DEFAULT_PAGE_ASPECT_RATIO = 0.707f
    const val MIN_WIDTH_FOR_TWO_PAGE_DP = 520f
    const val CINEMATIC_TWO_PAGE_THRESHOLD_DP = 560f
    const val PORTRAIT_TABLET_TWO_PAGE_THRESHOLD_DP = 600f

    /**
     * Groups pages 1..[totalPages] into Arabic RTL facing spreads:
     * Spread 0 -> (right = 1, left = 2)
     * Spread 1 -> (right = 3, left = 4)
     * ...
     * Final odd page (if totalPages is odd) -> (right = last, left = null)
     */
    fun buildSpreads(totalPages: Int): List<MushafSpread> {
        if (totalPages <= 0) return emptyList()
        val result = ArrayList<MushafSpread>((totalPages + 1) / 2)
        var page = 1
        while (page <= totalPages) {
            val left = if (page + 1 <= totalPages) page + 1 else null
            result.add(MushafSpread(rightPage = page, leftPage = left))
            page += 2
        }
        return result
    }

    /**
     * Returns the zero-based spread index that contains [pageNumber].
     */
    fun spreadIndexForPage(pageNumber: Int, totalPages: Int): Int {
        if (totalPages <= 0) return 0
        val safePage = pageNumber.coerceIn(1, totalPages)
        return (safePage - 1) / 2
    }

    /**
     * Returns the primary (right/lower) page number for the given zero-based spread index.
     */
    fun primaryPageForSpread(spreadIndex: Int, totalPages: Int): Int {
        if (totalPages <= 0) return 1
        val maxSpreadIndex = (totalPages - 1) / 2
        val safeIndex = spreadIndex.coerceIn(0, maxSpreadIndex)
        return (safeIndex * 2 + 1).coerceIn(1, totalPages)
    }

    /**
     * Returns bounded adjacent pages to preload for smooth page/spread turns without excessive memory use.
     */
    fun adjacentPagesToPreload(
        currentSpread: MushafSpread,
        totalPages: Int,
        twoPageSpread: Boolean
    ): List<Int> {
        if (totalPages <= 0) return emptyList()
        val candidates = if (twoPageSpread) {
            val prevRight = currentSpread.rightPage - 2
            val prevLeft = currentSpread.rightPage - 1
            val nextRight = currentSpread.rightPage + 2
            val nextLeft = currentSpread.rightPage + 3
            listOf(nextRight, nextLeft, prevLeft, prevRight)
        } else {
            listOf(currentSpread.rightPage + 1, currentSpread.rightPage - 1)
        }
        return candidates
            .filter { it in 1..totalPages }
            .distinct()
    }

    /**
     * Determines whether two facing pages should be shown based on user layout preference,
     * current orientation, cinematic mode, and actual available container width in dp.
     */
    fun shouldShowTwoPageSpread(
        layoutMode: MushafPageLayoutMode,
        isLandscape: Boolean,
        isCinematicMode: Boolean,
        availableWidthDp: Float
    ): Boolean {
        if (availableWidthDp < MIN_WIDTH_FOR_TWO_PAGE_DP) return false
        if (isCinematicMode && layoutMode == MushafPageLayoutMode.TWO_PAGE_SPREAD) {
            return availableWidthDp >= CINEMATIC_TWO_PAGE_THRESHOLD_DP
        }
        if (layoutMode != MushafPageLayoutMode.TWO_PAGE_SPREAD) return false
        return isLandscape || availableWidthDp >= PORTRAIT_TABLET_TWO_PAGE_THRESHOLD_DP
    }

    /**
     * Determines the ideal layout mode when entering Cinematic Reading Mode.
     */
    fun layoutModeForCinematicEntry(availableWidthDp: Float, targetLandscapeWidthDp: Float): MushafPageLayoutMode {
        val effectiveWidth = maxOf(availableWidthDp, targetLandscapeWidthDp)
        return if (effectiveWidth >= CINEMATIC_TWO_PAGE_THRESHOLD_DP) {
            MushafPageLayoutMode.TWO_PAGE_SPREAD
        } else {
            MushafPageLayoutMode.SINGLE_PAGE
        }
    }

    /**
     * Computes exact fitted dimensions preserving original aspect ratio with zero distortion or clipping.
     */
    fun computeAspectFitSize(
        availableWidth: Float,
        availableHeight: Float,
        contentAspect: Float
    ): AspectFitDimensions {
        val safeAvailW = availableWidth.coerceAtLeast(1f)
        val safeAvailH = availableHeight.coerceAtLeast(1f)
        val safeAspect = if (contentAspect.isFinite() && contentAspect > 0.1f) {
            contentAspect
        } else {
            DEFAULT_PAGE_ASPECT_RATIO
        }
        val fitByHeightWidth = safeAvailH * safeAspect
        return if (fitByHeightWidth <= safeAvailW) {
            AspectFitDimensions(width = fitByHeightWidth, height = safeAvailH)
        } else {
            AspectFitDimensions(width = safeAvailW, height = safeAvailW / safeAspect)
        }
    }

    /**
     * Computes aspect-ratio-preserving dimensions for two facing pages side-by-side
     * separated by [spineGap].
     */
    fun computeSpreadFitSizes(
        availableWidth: Float,
        availableHeight: Float,
        spineGap: Float,
        rightAspect: Float,
        leftAspect: Float?
    ): SpreadFitDimensions {
        if (leftAspect == null) {
            return SpreadFitDimensions(
                right = computeAspectFitSize(availableWidth, availableHeight, rightAspect),
                left = null
            )
        }
        val safeGap = spineGap.coerceAtLeast(0f)
        val perPageMaxW = ((availableWidth - safeGap) / 2f).coerceAtLeast(1f)
        val rightFit = computeAspectFitSize(perPageMaxW, availableHeight, rightAspect)
        val leftFit = computeAspectFitSize(perPageMaxW, availableHeight, leftAspect)
        return SpreadFitDimensions(right = rightFit, left = leftFit)
    }

    /**
     * Verifies aspect ratio preservation within floating-point tolerance.
     */
    fun isAspectRatioPreserved(
        originalAspect: Float,
        rendered: AspectFitDimensions,
        tolerance: Float = 0.01f
    ): Boolean {
        if (rendered.height <= 0f || originalAspect <= 0f) return false
        val renderedAspect = rendered.width / rendered.height
        return abs(renderedAspect - originalAspect) <= tolerance
    }

    /**
     * Clamps zoom level cleanly inside supported reading bounds.
     */
    fun clampZoom(current: Float, zoomChange: Float): Float =
        (current * zoomChange).coerceIn(MIN_ZOOM, MAX_ZOOM)

    /**
     * Clamps pan translation so zoomed pages never drift completely off screen.
     */
    fun clampPanOffset(
        candidate: Offset,
        zoomScale: Float,
        contentWidthPx: Float,
        contentHeightPx: Float
    ): Offset {
        if (zoomScale <= 1.02f) return Offset.Zero
        val maxOffsetX = ((contentWidthPx * (zoomScale - 1f)) / 2f).coerceAtLeast(0f)
        val maxOffsetY = ((contentHeightPx * (zoomScale - 1f)) / 2f).coerceAtLeast(0f)
        return Offset(
            x = candidate.x.coerceIn(-maxOffsetX, maxOffsetX),
            y = candidate.y.coerceIn(-maxOffsetY, maxOffsetY)
        )
    }

    /**
     * Manual orientation toggle button logic: switches cleanly between Landscape and Portrait.
     */
    fun resolveNextOrientationToggle(isCurrentlyLandscape: Boolean): MushafOrientationMode =
        if (isCurrentlyLandscape) MushafOrientationMode.PORTRAIT else MushafOrientationMode.LANDSCAPE
}
