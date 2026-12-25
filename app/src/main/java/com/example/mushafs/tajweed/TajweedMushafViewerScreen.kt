package com.example.mushafs.tajweed

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.BookmarkColorTag
import com.example.data.model.RepeatMode
import com.example.data.model.SearchResultItem
import com.example.mushafs.core.LocalMushafFullScreenController
import com.example.mushafs.core.MushafOrientationEffect
import com.example.mushafs.core.MushafOrientationMode
import com.example.mushafs.core.MushafPageLayoutMode
import com.example.mushafs.core.MushafPageSurahSegment
import com.example.mushafs.core.MushafSlimPageSlider
import com.example.mushafs.core.MushafSpread
import com.example.mushafs.core.MushafSpreadLayoutHelper
import com.example.mushafs.core.MushafSystemBarsEffect
import com.example.ui.QuranViewModel
import com.example.ui.components.BookmarkEditorBottomSheet
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.SoftGold
import com.example.ui.theme.UiFontFamily
import com.example.util.ArabicTextUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class TajweedTapZoneAction {
    PREVIOUS_PAGE,
    NEXT_PAGE,
    TOGGLE_BARS
}

private fun resolveTajweedTapZone(tapX: Float, widthPx: Float, zoomScale: Float): TajweedTapZoneAction {
    if (widthPx <= 0f || zoomScale > 1.05f) return TajweedTapZoneAction.TOGGLE_BARS
    val fraction = (tapX / widthPx).coerceIn(0f, 1f)
    return when {
        fraction < 0.25f -> TajweedTapZoneAction.NEXT_PAGE
        fraction > 0.75f -> TajweedTapZoneAction.PREVIOUS_PAGE
        else -> TajweedTapZoneAction.TOGGLE_BARS
    }
}

private val TajweedBarEmerald = Color(0xFF145A32)
private val CrispWhitePaper = Color(0xFFFFFFFF)
private val WarmCreamPaper = Color(0xFFFCF7EC)
private val GentleWarmFilter = ColorFilter.colorMatrix(
    ColorMatrix(
        floatArrayOf(
            0.985f, 0f, 0f, 0f, 0f,
            0f, 0.968f, 0f, 0f, 0f,
            0f, 0f, 0.915f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
    )
)

/**
 * Full-page offline viewer for the bundled 604-page Dar Al-Ma'rifah Tajweed Colored Mushaf.
 * Displays authentic scanned pages unchanged with full RTL flipping, pinch/double-tap zoom,
 * two-page landscape spread, Tajweed color guide, Dua Khatm, and synchronized recitation.
 */
@Composable
fun TajweedMushafViewerScreen(
    viewModel: QuranViewModel,
    initialPage: Int?,
    initialSurah: Int?,
    initialAyah: Int?,
    onBackToMushafs: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenAudioPlayer: () -> Unit,
    onSearchVerses: suspend (String) -> List<SearchResultItem>
) {
    val context = LocalContext.current
    val view = LocalView.current
    val settings = LocalAppSettings.current
    val scope = rememberCoroutineScope()

    val dataStore = remember(context) { TajweedMushafDataStore(context.applicationContext) }
    val imageRepo = remember(context) { TajweedPageImageRepository(context.applicationContext) }
    val exactResolver = remember(context) { TajweedExactPageMetadataResolver(context.applicationContext) }

    DisposableEffect(settings.keepScreenOn) {
        view.keepScreenOn = settings.keepScreenOn
        onDispose { view.keepScreenOn = false }
    }
    DisposableEffect(imageRepo) {
        onDispose { imageRepo.evictMemoryCache() }
    }

    val totalPages = TajweedMushafProfile.TOTAL_PAGES
    val bookmarks by dataStore.bookmarks.collectAsStateWithLifecycle(initialValue = emptyList())
    val followAudio by dataStore.followAudioRecitation.collectAsStateWithLifecycle(initialValue = true)
    val warmPaperTint by dataStore.warmPaperTint.collectAsStateWithLifecycle(initialValue = false)
    val storedOrientation by dataStore.orientationMode.collectAsStateWithLifecycle(initialValue = MushafOrientationMode.AUTO)
    val storedLayout by dataStore.landscapeLayoutMode.collectAsStateWithLifecycle(initialValue = MushafPageLayoutMode.SINGLE_PAGE)
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val hostFullScreenController = LocalMushafFullScreenController.current

    var currentPage by rememberSaveable {
        val computed = when {
            initialPage != null -> initialPage.coerceIn(1, totalPages)
            initialSurah != null -> TajweedMushafPageMap.getPageForAyah(initialSurah, initialAyah ?: 1)
            else -> 1
        }
        mutableIntStateOf(computed)
    }
    var hasInitializedLastPosition by rememberSaveable { mutableStateOf(false) }
    var isFullScreen by rememberSaveable { mutableStateOf(false) }
    var isCinematicMode by rememberSaveable { mutableStateOf(false) }
    var controlsVisibleInFullScreen by rememberSaveable { mutableStateOf(false) }
    var sessionOrientationRaw by rememberSaveable { mutableStateOf<String?>(null) }
    var sessionLayoutRaw by rememberSaveable { mutableStateOf<String?>(null) }

    var showIndexSheet by remember { mutableStateOf(false) }
    var showSearchSheet by remember { mutableStateOf(false) }
    var showBookmarkSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showGuideSheet by remember { mutableStateOf(false) }
    var activeExtraPage by remember { mutableStateOf<TajweedExtraPage?>(null) }

    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPage by remember { mutableFloatStateOf(currentPage.toFloat()) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var savedBannerMessage by remember { mutableStateOf<String?>(null) }
    var exactPageSegments by remember { mutableStateOf<List<MushafPageSurahSegment>?>(null) }
    var isResolvingPageAudio by remember { mutableStateOf(false) }
    var pendingMultiSurahSegments by remember { mutableStateOf<List<MushafPageSurahSegment>?>(null) }
    var lastAdvancedSegmentKey by remember { mutableStateOf<String?>(null) }

    val activeOrientationMode = sessionOrientationRaw?.let(MushafOrientationMode::fromRaw) ?: storedOrientation
    val activeLayoutMode = sessionLayoutRaw?.let(MushafPageLayoutMode::fromRaw) ?: storedLayout

    MushafOrientationEffect(mode = activeOrientationMode)
    MushafSystemBarsEffect(isFullScreen = isFullScreen)

    DisposableEffect(isFullScreen) {
        hostFullScreenController(isFullScreen)
        onDispose { hostFullScreenController(false) }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val ioFlushScope = remember { CoroutineScope(SupervisorJob() + Dispatchers.IO) }
    val latestPageState by rememberUpdatedState(currentPage)
    val latestHasInitialized by rememberUpdatedState(hasInitializedLastPosition)

    val flushPositionNow: () -> Unit = {
        if (latestHasInitialized) {
            val safePage = latestPageState.coerceIn(1, totalPages)
            val header = TajweedMushafPageMap.getPageHeaderInfo(safePage)
            val firstAyah = TajweedMushafPageMap.getAyahRangeForPage(safePage).first.ayahNumber
            ioFlushScope.launch(NonCancellable) {
                dataStore.saveLastPosition(
                    pageNumber = safePage,
                    surahNumber = header.primarySurah.number,
                    ayahNumber = firstAyah
                )
            }
        }
    }

    DisposableEffect(lifecycleOwner, dataStore) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                flushPositionNow()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            flushPositionNow()
        }
    }

    LaunchedEffect(initialPage, initialSurah, initialAyah) {
        if (!hasInitializedLastPosition) {
            if (initialPage == null && initialSurah == null) {
                val saved = dataStore.getLastPositionSnapshot()
                if (saved != null && saved.pageNumber in 1..totalPages) {
                    currentPage = saved.pageNumber
                }
            }
            hasInitializedLastPosition = true
        }
    }

    LaunchedEffect(savedBannerMessage) {
        if (savedBannerMessage != null) {
            delay(1800L)
            savedBannerMessage = null
        }
    }

    BackHandler {
        when {
            activeExtraPage != null -> activeExtraPage = null
            isCinematicMode || isFullScreen -> {
                isCinematicMode = false
                isFullScreen = false
                controlsVisibleInFullScreen = false
                sessionOrientationRaw = null
                sessionLayoutRaw = null
            }
            else -> {
                flushPositionNow()
                onBackToMushafs()
            }
        }
    }

    // Follow audio playback when exact page boundaries are cached
    LaunchedEffect(audioState.surahNumber, audioState.currentAyahNumber, audioState.isPlaying, followAudio) {
        if (followAudio && audioState.isPlaying) {
            val targetPage = exactResolver.findExactCachedPageForAyah(
                surahNumber = audioState.surahNumber,
                ayahNumber = audioState.currentAyahNumber
            )
            if (targetPage != null && targetPage in 1..totalPages && targetPage != currentPage) {
                currentPage = targetPage
            }
        }
    }

    // Seamless cross-surah continuation for multi-surah pages
    LaunchedEffect(
        pendingMultiSurahSegments,
        audioState.surahNumber,
        audioState.currentAyahNumber,
        audioState.isPlaying,
        audioState.isBuffering,
        audioState.progressFraction
    ) {
        val segments = pendingMultiSurahSegments ?: return@LaunchedEffect
        if (audioState.isPlaying || audioState.isBuffering || audioState.progressFraction < 0.99f) return@LaunchedEffect
        val finishedIndex = segments.indexOfFirst { seg ->
            audioState.surahNumber == seg.surahNumber && audioState.currentAyahNumber == seg.endAyah
        }
        if (finishedIndex in 0 until segments.lastIndex) {
            val nextSeg = segments[finishedIndex + 1]
            val key = "${audioState.surahNumber}:${audioState.currentAyahNumber}->${nextSeg.surahNumber}:${nextSeg.startAyah}"
            if (lastAdvancedSegmentKey != key) {
                lastAdvancedSegmentKey = key
                viewModel.audioPlayer.setRepeatMode(RepeatMode.NONE)
                viewModel.playSurahAyah(nextSeg.surahNumber, nextSeg.startAyah)
            }
        } else if (finishedIndex == segments.lastIndex) {
            pendingMultiSurahSegments = null
        }
    }

    // Persist reading position, prefetch neighboring pages in RAM, and resolve exact ayah segments
    LaunchedEffect(currentPage, hasInitializedLastPosition) {
        if (!hasInitializedLastPosition) return@LaunchedEffect
        val safePage = currentPage.coerceIn(1, totalPages)
        exactPageSegments = exactResolver.getCachedSegments(safePage)
        zoomScale = 1f
        panOffset = Offset.Zero
        if (!isScrubbing) scrubPage = safePage.toFloat()

        val header = TajweedMushafPageMap.getPageHeaderInfo(safePage)
        val fallbackFirstAyah = TajweedMushafPageMap.getAyahRangeForPage(safePage).first.ayahNumber
        dataStore.saveLastPosition(
            pageNumber = safePage,
            surahNumber = exactPageSegments?.firstOrNull()?.surahNumber ?: header.primarySurah.number,
            ayahNumber = exactPageSegments?.firstOrNull()?.startAyah ?: fallbackFirstAyah
        )

        launch {
            imageRepo.prefetchPages(listOf(safePage + 1, safePage - 1, safePage + 2))
        }
        launch {
            val resolved = exactResolver.resolveExactSegments(safePage)
            if (currentPage == safePage) exactPageSegments = resolved
            resolved.firstOrNull()?.let { firstSeg ->
                dataStore.saveLastPosition(
                    pageNumber = safePage,
                    surahNumber = firstSeg.surahNumber,
                    ayahNumber = firstSeg.startAyah
                )
            }
        }
    }

    val headerInfo = remember(currentPage) { TajweedMushafPageMap.getPageHeaderInfo(currentPage) }
    val activePageSegments = remember(currentPage, exactPageSegments) {
        exactPageSegments?.takeIf { it.isNotEmpty() }
            ?: TajweedMushafPageMap.getSurahAyahSegmentsOnPage(currentPage)
    }
    val effectiveHeaderSurahLabel = remember(headerInfo, exactPageSegments) {
        val segs = exactPageSegments
        when {
            segs.isNullOrEmpty() -> headerInfo.surahDisplayLabel
            segs.size == 1 -> "سورة ${segs[0].surahName}"
            segs.size == 2 -> "${segs[0].surahName} • ${segs[1].surahName}"
            else -> "${segs.first().surahName} - ${segs.last().surahName}"
        }
    }
    val isRecitingCurrentPage = audioState.isPlaying && activePageSegments.any { seg ->
        audioState.surahNumber == seg.surahNumber &&
            audioState.currentAyahNumber in seg.startAyah..seg.endAyah
    }
    val isAudioActive = audioState.isPlaying || audioState.isBuffering || audioState.currentPositionMs > 0
    val scrubHeaderInfo = remember(scrubPage.roundToInt()) {
        TajweedMushafPageMap.getPageHeaderInfo(scrubPage.roundToInt().coerceIn(1, totalPages))
    }
    val currentPageBookmarks = remember(bookmarks, currentPage) {
        bookmarks.filter { it.pageNumber == currentPage }
    }
    val isCurrentPageBookmarked = currentPageBookmarks.isNotEmpty()

    val handleTopBarReciteClick: () -> Unit = {
        if (isRecitingCurrentPage) {
            viewModel.audioPlayer.togglePlayPause()
        } else if (!isResolvingPageAudio) {
            val targetPage = currentPage
            scope.launch {
                isResolvingPageAudio = true
                val segments = exactResolver.resolveExactSegments(targetPage)
                if (currentPage == targetPage) exactPageSegments = segments
                isResolvingPageAudio = false
                val firstSeg = segments.firstOrNull() ?: return@launch
                lastAdvancedSegmentKey = null
                if (segments.size == 1) {
                    pendingMultiSurahSegments = null
                    viewModel.playAyahRange(
                        surahNumber = firstSeg.surahNumber,
                        startAyah = firstSeg.startAyah,
                        endAyah = firstSeg.endAyah,
                        repeatCount = 1
                    )
                    savedBannerMessage =
                        "تلاوة ص ${ArabicTextUtils.toArabicDigits(targetPage)}: سورة ${firstSeg.surahName}"
                } else {
                    pendingMultiSurahSegments = segments
                    viewModel.audioPlayer.setRepeatMode(RepeatMode.NONE)
                    viewModel.playSurahAyah(firstSeg.surahNumber, firstSeg.startAyah)
                    savedBannerMessage =
                        "تلاوة ص ${ArabicTextUtils.toArabicDigits(targetPage)}: بدءاً من سورة ${firstSeg.surahName}"
                }
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(if (warmPaperTint) WarmCreamPaper else CrispWhitePaper)
            .testTag("tajweed_mushaf_viewer_screen")
    ) {
        val isLandscape = maxWidth.value > maxHeight.value
        val isCompactLandscape = isLandscape && maxHeight.value < 520f
        val showTwoPageSpread = MushafSpreadLayoutHelper.shouldShowTwoPageSpread(
            layoutMode = activeLayoutMode,
            isLandscape = isLandscape,
            isCinematicMode = isCinematicMode,
            availableWidthDp = maxWidth.value
        )

        val spreads = remember(showTwoPageSpread, totalPages) {
            if (showTwoPageSpread) MushafSpreadLayoutHelper.buildSpreads(totalPages) else emptyList()
        }
        val pagerCount = if (showTwoPageSpread) spreads.size else totalPages
        val initialPagerIndex = remember(showTwoPageSpread) {
            if (showTwoPageSpread) {
                MushafSpreadLayoutHelper.spreadIndexForPage(currentPage, totalPages)
            } else {
                (currentPage - 1).coerceIn(0, totalPages - 1)
            }
        }
        val pagerState = rememberPagerState(initialPage = initialPagerIndex, pageCount = { pagerCount })

        LaunchedEffect(pagerState, showTwoPageSpread, hasInitializedLastPosition) {
            if (!hasInitializedLastPosition) return@LaunchedEffect
            snapshotFlow { pagerState.settledPage }
                .distinctUntilChanged()
                .collect { index ->
                    val target = if (showTwoPageSpread) {
                        MushafSpreadLayoutHelper.primaryPageForSpread(index, totalPages)
                    } else {
                        (index + 1).coerceIn(1, totalPages)
                    }
                    if (target != currentPage) currentPage = target
                }
        }

        LaunchedEffect(currentPage, showTwoPageSpread, hasInitializedLastPosition) {
            if (!hasInitializedLastPosition) return@LaunchedEffect
            val expectedIndex = if (showTwoPageSpread) {
                MushafSpreadLayoutHelper.spreadIndexForPage(currentPage, totalPages)
            } else {
                (currentPage - 1).coerceIn(0, totalPages - 1)
            }
            if (pagerState.currentPage != expectedIndex && !pagerState.isScrollInProgress) {
                pagerState.scrollToPage(expectedIndex)
            }
        }

        val jumpToPage: (Int) -> Unit = { target ->
            val safe = target.coerceIn(1, totalPages)
            currentPage = safe
            val h = TajweedMushafPageMap.getPageHeaderInfo(safe)
            val a = TajweedMushafPageMap.getAyahRangeForPage(safe).first.ayahNumber
            ioFlushScope.launch(NonCancellable) {
                dataStore.saveLastPosition(pageNumber = safe, surahNumber = h.primarySurah.number, ayahNumber = a)
            }
            scope.launch {
                val idx = if (showTwoPageSpread) {
                    MushafSpreadLayoutHelper.spreadIndexForPage(safe, totalPages)
                } else {
                    safe - 1
                }
                pagerState.animateScrollToPage(idx)
            }
        }

        val handleTapZone: (TajweedTapZoneAction) -> Unit = { action ->
            val step = if (showTwoPageSpread) 2 else 1
            when (action) {
                TajweedTapZoneAction.PREVIOUS_PAGE -> if (currentPage > 1) jumpToPage(currentPage - step)
                TajweedTapZoneAction.NEXT_PAGE -> if (currentPage < totalPages) jumpToPage(currentPage + step)
                TajweedTapZoneAction.TOGGLE_BARS -> {
                    if (isFullScreen) {
                        controlsVisibleInFullScreen = !controlsVisibleInFullScreen
                    } else {
                        isFullScreen = true
                        controlsVisibleInFullScreen = false
                    }
                }
            }
        }

        val barsVisible = !isFullScreen || controlsVisibleInFullScreen
        val topBarHeightDp = if (isCompactLandscape) 45.dp else 59.dp
        val bottomBarHeightDp = if (isCompactLandscape) {
            if (isAudioActive) 104.dp else 49.dp
        } else {
            if (isAudioActive) 134.dp else 77.dp
        }
        val pageContentPadding = when {
            !barsVisible || isFullScreen -> Modifier.padding(vertical = if (isCompactLandscape) 0.dp else 2.dp)
            else -> Modifier.padding(top = topBarHeightDp, bottom = bottomBarHeightDp)
        }

        // Full-screen RTL HorizontalPager
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = zoomScale <= 1.05f,
                beyondViewportPageCount = 1,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("tajweed_rtl_pager")
            ) { pageIndex ->
                val contentModifier = Modifier
                    .fillMaxSize()
                    .then(pageContentPadding)

                if (showTwoPageSpread) {
                    val spread = spreads.getOrNull(pageIndex) ?: MushafSpread(1, null)
                    TajweedTwoPageSpreadView(
                        spread = spread,
                        imageRepo = imageRepo,
                        warmPaperTint = warmPaperTint,
                        zoomScale = zoomScale,
                        panOffset = panOffset,
                        onTransform = { scaleChange, panChange, widthPx, heightPx ->
                            val nextScale = MushafSpreadLayoutHelper.clampZoom(zoomScale, scaleChange)
                            zoomScale = nextScale
                            panOffset = MushafSpreadLayoutHelper.clampPanOffset(
                                candidate = panOffset + panChange,
                                zoomScale = nextScale,
                                contentWidthPx = widthPx,
                                contentHeightPx = heightPx
                            )
                        },
                        onTapZone = handleTapZone,
                        onDoubleTap = {
                            if (zoomScale > 1.15f) {
                                zoomScale = 1f
                                panOffset = Offset.Zero
                            } else {
                                zoomScale = 2.15f
                            }
                        },
                        modifier = contentModifier
                    )
                } else {
                    TajweedSinglePageImageView(
                        pageNumber = (pageIndex + 1).coerceIn(1, totalPages),
                        imageRepo = imageRepo,
                        warmPaperTint = warmPaperTint,
                        zoomScale = zoomScale,
                        panOffset = panOffset,
                        onTransform = { scaleChange, panChange, widthPx, heightPx ->
                            val nextScale = MushafSpreadLayoutHelper.clampZoom(zoomScale, scaleChange)
                            zoomScale = nextScale
                            panOffset = MushafSpreadLayoutHelper.clampPanOffset(
                                candidate = panOffset + panChange,
                                zoomScale = nextScale,
                                contentWidthPx = widthPx,
                                contentHeightPx = heightPx
                            )
                        },
                        onTapZone = handleTapZone,
                        onDoubleTap = {
                            if (zoomScale > 1.15f) {
                                zoomScale = 1f
                                panOffset = Offset.Zero
                            } else {
                                zoomScale = 2.25f
                            }
                        },
                        modifier = contentModifier
                    )
                }
            }
        }

        // Top Bar
        AnimatedVisibility(
            visible = barsVisible,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            TajweedTopHeaderBar(
                headerInfo = headerInfo,
                surahTitleOverride = effectiveHeaderSurahLabel,
                isBookmarked = isCurrentPageBookmarked,
                isRecitingCurrentPage = isRecitingCurrentPage,
                isResolvingAudio = isResolvingPageAudio,
                isFullScreen = isFullScreen,
                compactLandscape = isCompactLandscape,
                onBack = {
                    if (isFullScreen || isCinematicMode) {
                        isFullScreen = false
                        isCinematicMode = false
                        controlsVisibleInFullScreen = false
                        sessionOrientationRaw = null
                        sessionLayoutRaw = null
                    } else {
                        flushPositionNow()
                        onBackToMushafs()
                    }
                },
                onToggleFullScreen = {
                    if (isFullScreen) {
                        isFullScreen = false
                        isCinematicMode = false
                        controlsVisibleInFullScreen = false
                        sessionOrientationRaw = null
                        sessionLayoutRaw = null
                    } else {
                        isFullScreen = true
                        controlsVisibleInFullScreen = false
                    }
                },
                onOpenIndex = { showIndexSheet = true },
                onOpenGuide = { showGuideSheet = true },
                onToggleRecite = handleTopBarReciteClick,
                onToggleBookmark = { showBookmarkSheet = true },
                onOpenSettings = { showSettingsSheet = true }
            )
        }

        // Reset Zoom Pill
        if (zoomScale > 1.05f) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .then(if (isFullScreen) Modifier.statusBarsPadding() else Modifier)
                    .padding(top = if (barsVisible) topBarHeightDp + 6.dp else 12.dp)
                    .minimumInteractiveComponentSize()
                    .clickable {
                        zoomScale = 1f
                        panOffset = Offset.Zero
                    }
                    .testTag("tajweed_reset_zoom_btn"),
                shape = RoundedCornerShape(24.dp),
                color = TajweedBarEmerald.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Filled.RestartAlt, contentDescription = "إعادة ضبط التكبير", tint = SoftGold, modifier = Modifier.size(16.dp))
                    Text(
                        text = "${(zoomScale * 100).roundToInt()}% • إعادة الضبط",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }
            }
        }

        // Scrub Preview Pill
        AnimatedVisibility(
            visible = isScrubbing,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .then(if (isFullScreen) Modifier.navigationBarsPadding() else Modifier)
                .padding(bottom = bottomBarHeightDp + 10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = TajweedBarEmerald.copy(alpha = 0.95f),
                border = BorderStroke(1.dp, AntiqueGold)
            ) {
                Text(
                    text = "${scrubHeaderInfo.surahDisplayLabel} • ${scrubHeaderInfo.juzInfo.arabicTitle} • ص ${ArabicTextUtils.toArabicDigits(scrubHeaderInfo.pageNumber)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = SoftGold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        // Toast Banner
        AnimatedVisibility(
            visible = savedBannerMessage != null && !isScrubbing,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .then(if (isFullScreen) Modifier.navigationBarsPadding() else Modifier)
                .padding(bottom = bottomBarHeightDp + 10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = TajweedBarEmerald.copy(alpha = 0.94f),
                border = BorderStroke(0.8.dp, AntiqueGold)
            ) {
                Text(
                    text = savedBannerMessage.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        // Minimal page badge when chrome is hidden
        if (isFullScreen && !controlsVisibleInFullScreen) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 8.dp),
                shape = RoundedCornerShape(16.dp),
                color = TajweedBarEmerald.copy(alpha = 0.56f)
            ) {
                Text(
                    text = "$effectiveHeaderSurahLabel • ${ArabicTextUtils.toArabicDigits(currentPage)} / ${ArabicTextUtils.toArabicDigits(totalPages)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        // Bottom Bars
        AnimatedVisibility(
            visible = barsVisible,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (isAudioActive) {
                    TajweedRecitationMiniBar(
                        surahName = audioState.surahName,
                        ayahNumber = audioState.currentAyahNumber,
                        reciterName = audioState.reciter.arabicName,
                        isPlaying = audioState.isPlaying,
                        isBuffering = audioState.isBuffering,
                        onTogglePlayPause = { viewModel.audioPlayer.togglePlayPause() },
                        onPreviousAyah = { viewModel.audioPlayer.previousAyah() },
                        onNextAyah = { viewModel.audioPlayer.nextAyah() },
                        onOpenFullPlayer = onOpenAudioPlayer
                    )
                }
                TajweedBottomPageBar(
                    currentPage = currentPage,
                    totalPages = totalPages,
                    isFullScreen = isFullScreen,
                    compactLandscape = isCompactLandscape,
                    scrubValue = scrubPage,
                    onScrubChange = {
                        isScrubbing = true
                        scrubPage = it
                    },
                    onScrubFinished = {
                        isScrubbing = false
                        jumpToPage(scrubPage.roundToInt())
                    },
                    onPreviousPage = {
                        if (currentPage > 1) jumpToPage(currentPage - (if (showTwoPageSpread) 2 else 1))
                    },
                    onNextPage = {
                        if (currentPage < totalPages) jumpToPage(currentPage + (if (showTwoPageSpread) 2 else 1))
                    },
                    onOpenIndex = { showIndexSheet = true }
                )
            }
        }
    }

    if (showGuideSheet) {
        TajweedGuideSheet(
            onOpenExtraPage = { activeExtraPage = it },
            onDismiss = { showGuideSheet = false }
        )
    }

    activeExtraPage?.let { extra ->
        TajweedExtraPageDialog(
            extraPage = extra,
            imageRepo = imageRepo,
            onSelectExtraPage = { activeExtraPage = it },
            onDismiss = { activeExtraPage = null }
        )
    }

    if (showIndexSheet) {
        TajweedIndexSheet(
            currentPage = currentPage,
            bookmarks = bookmarks,
            onSelectPage = { target -> currentPage = target.coerceIn(1, totalPages) },
            onDeleteBookmark = { id -> scope.launch { dataStore.deleteBookmark(id) } },
            onOpenBookmarksScreen = onOpenBookmarks,
            onOpenSearch = {
                showIndexSheet = false
                showSearchSheet = true
            },
            onDismiss = { showIndexSheet = false }
        )
    }

    if (showSearchSheet) {
        TajweedSearchSheet(
            onSearchVerses = onSearchVerses,
            onSelectPage = { target -> currentPage = target.coerceIn(1, totalPages) },
            onDismiss = { showSearchSheet = false }
        )
    }

    if (showBookmarkSheet) {
        val existing = currentPageBookmarks.firstOrNull()
        val firstAyah = TajweedMushafPageMap.getAyahRangeForPage(currentPage).first.ayahNumber
        BookmarkEditorBottomSheet(
            surahNumber = headerInfo.primarySurah.number,
            surahName = headerInfo.primarySurah.arabicName,
            ayahNumber = firstAyah,
            pageNumber = currentPage,
            ayahText = "${headerInfo.surahDisplayLabel} • ${headerInfo.juzInfo.arabicTitle} • صفحة ${ArabicTextUtils.toArabicDigits(currentPage)}",
            initialColorTag = existing?.colorTag ?: BookmarkColorTag.GREEN,
            initialNote = existing?.note.orEmpty(),
            initialPageLevel = true,
            existingBookmarkId = existing?.id,
            onDismiss = { showBookmarkSheet = false },
            onSave = { colorTag, note, pageLevel ->
                scope.launch {
                    val ok = dataStore.saveOrUpdateBookmark(
                        pageNumber = currentPage,
                        surahNumber = headerInfo.primarySurah.number,
                        surahName = headerInfo.primarySurah.arabicName,
                        ayahNumber = firstAyah,
                        colorTag = colorTag,
                        note = note,
                        pageLevel = pageLevel,
                        existingId = existing?.id
                    )
                    if (ok) savedBannerMessage = "تم حفظ الإشارة المرجعية للصفحة ${ArabicTextUtils.toArabicDigits(currentPage)}"
                }
                showBookmarkSheet = false
            }
        )
    }

    if (showSettingsSheet) {
        TajweedDisplaySettingsSheet(
            orientationMode = activeOrientationMode,
            layoutMode = activeLayoutMode,
            isFullScreen = isFullScreen,
            isCinematicMode = isCinematicMode,
            warmPaperTint = warmPaperTint,
            followAudio = followAudio,
            onOrientationModeChange = { mode ->
                sessionOrientationRaw = mode.raw
                scope.launch { dataStore.setOrientationMode(mode) }
            },
            onLayoutModeChange = { mode ->
                sessionLayoutRaw = mode.raw
                scope.launch { dataStore.setLandscapeLayoutMode(mode) }
            },
            onFullScreenChange = { enabled ->
                isFullScreen = enabled
                controlsVisibleInFullScreen = false
            },
            onCinematicModeChange = { enabled ->
                isCinematicMode = enabled
                if (enabled) {
                    isFullScreen = true
                    controlsVisibleInFullScreen = false
                    sessionOrientationRaw = MushafOrientationMode.LANDSCAPE.raw
                    sessionLayoutRaw = MushafPageLayoutMode.TWO_PAGE_SPREAD.raw
                } else {
                    isFullScreen = false
                    sessionOrientationRaw = null
                    sessionLayoutRaw = null
                }
            },
            onWarmPaperTintChange = { scope.launch { dataStore.setWarmPaperTint(it) } },
            onFollowAudioChange = { scope.launch { dataStore.setFollowAudioRecitation(it) } },
            onOpenGuide = { showGuideSheet = true },
            onOpenDuaKhatm = { activeExtraPage = TajweedExtraPage.DUA_KHATM_1 },
            onDismiss = { showSettingsSheet = false }
        )
    }
}

@Composable
private fun TajweedTopHeaderBar(
    headerInfo: TajweedPageHeaderInfo,
    surahTitleOverride: String,
    isBookmarked: Boolean,
    isRecitingCurrentPage: Boolean,
    isResolvingAudio: Boolean,
    isFullScreen: Boolean,
    compactLandscape: Boolean,
    onBack: () -> Unit,
    onToggleFullScreen: () -> Unit,
    onOpenIndex: () -> Unit,
    onOpenGuide: () -> Unit,
    onToggleRecite: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tajweed_top_bar"),
        color = if (isFullScreen) TajweedBarEmerald.copy(alpha = 0.94f) else TajweedBarEmerald,
        shadowElevation = 6.dp
    ) {
        val barHeight = if (compactLandscape) 44.dp else 58.dp
        val iconSize = if (compactLandscape) 20.dp else 23.dp
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isFullScreen) Modifier.statusBarsPadding() else Modifier)
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(barHeight)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("tajweed_back_btn")) {
                        Icon(
                            imageVector = if (isFullScreen) Icons.Filled.FullscreenExit else Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = if (isFullScreen) "الخروج من ملء الشاشة" else "رجوع",
                            tint = SoftGold,
                            modifier = Modifier.size(iconSize)
                        )
                    }
                    if (compactLandscape) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(onClick = onOpenIndex)
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$surahTitleOverride  •  ${headerInfo.juzInfo.arabicTitle}",
                                fontFamily = UiFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                lineHeight = 18.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable(onClick = onOpenIndex)
                                .padding(horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = surahTitleOverride,
                                fontFamily = CalligraphyFontFamily,
                                fontSize = 18.sp,
                                lineHeight = 22.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${headerInfo.juzInfo.arabicTitle} • مصحف التجويد",
                                style = MaterialTheme.typography.labelSmall.copy(lineHeight = 14.sp),
                                color = SoftGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onOpenGuide, modifier = Modifier.testTag("tajweed_guide_btn")) {
                            Icon(
                                Icons.Filled.Palette,
                                contentDescription = "دليل ألوان التجويد",
                                tint = SoftGold,
                                modifier = Modifier.size(iconSize)
                            )
                        }
                        IconButton(
                            onClick = onToggleRecite,
                            enabled = !isResolvingAudio,
                            modifier = Modifier.testTag("tajweed_recite_btn")
                        ) {
                            if (isResolvingAudio) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = SoftGold)
                            } else {
                                Icon(
                                    imageVector = if (isRecitingCurrentPage) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                                    contentDescription = if (isRecitingCurrentPage) "إيقاف التلاوة مؤقتاً" else "تلاوة الصفحة",
                                    tint = if (isRecitingCurrentPage) AntiqueGold else SoftGold,
                                    modifier = Modifier.size(if (compactLandscape) 22.dp else 25.dp)
                                )
                            }
                        }
                        IconButton(onClick = onToggleBookmark, modifier = Modifier.testTag("tajweed_bookmark_btn")) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "إشارة مرجعية",
                                tint = if (isBookmarked) AntiqueGold else Color.White,
                                modifier = Modifier.size(iconSize)
                            )
                        }
                        if (compactLandscape) {
                            IconButton(
                                onClick = onToggleFullScreen,
                                modifier = Modifier.testTag("tajweed_fullscreen_btn")
                            ) {
                                Icon(
                                    imageVector = if (isFullScreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                                    contentDescription = if (isFullScreen) "إظهار الأشرطة" else "ملء الشاشة",
                                    tint = SoftGold,
                                    modifier = Modifier.size(iconSize)
                                )
                            }
                        }
                        IconButton(onClick = onOpenSettings, modifier = Modifier.testTag("tajweed_settings_btn")) {
                            Icon(
                                Icons.Filled.Tune,
                                contentDescription = "إعدادات العرض",
                                tint = Color.White,
                                modifier = Modifier.size(iconSize)
                            )
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(AntiqueGold.copy(alpha = 0.6f))
            )
        }
    }
}

@Composable
private fun TajweedRecitationMiniBar(
    surahName: String,
    ayahNumber: Int,
    reciterName: String,
    isPlaying: Boolean,
    isBuffering: Boolean,
    onTogglePlayPause: () -> Unit,
    onPreviousAyah: () -> Unit,
    onNextAyah: () -> Unit,
    onOpenFullPlayer: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .testTag("tajweed_recitation_mini_bar"),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0B3A20).copy(alpha = 0.96f),
        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
        shadowElevation = 6.dp
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenFullPlayer)
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = SoftGold, modifier = Modifier.size(20.dp))
                    Column {
                        val displaySurah = if (surahName.startsWith("سورة")) surahName else "سورة $surahName"
                        Text(
                            text = "$displaySurah • آية ${ArabicTextUtils.toArabicDigits(ayahNumber)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = reciterName,
                            style = MaterialTheme.typography.labelSmall,
                            color = SoftGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPreviousAyah) {
                        Icon(Icons.Filled.SkipNext, contentDescription = "الآية السابقة", tint = Color.White)
                    }
                    IconButton(onClick = onTogglePlayPause) {
                        if (isBuffering) {
                            CircularProgressIndicator(color = SoftGold, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        } else {
                            Icon(
                                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (isPlaying) "إيقاف مؤقت" else "تشغيل",
                                tint = AntiqueGold
                            )
                        }
                    }
                    IconButton(onClick = onNextAyah) {
                        Icon(Icons.Filled.SkipPrevious, contentDescription = "الآية التالية", tint = Color.White)
                    }
                    IconButton(onClick = onOpenFullPlayer) {
                        Icon(Icons.Filled.OpenInFull, contentDescription = "فتح المشغل الكامل", tint = SoftGold, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun TajweedBottomPageBar(
    currentPage: Int,
    totalPages: Int,
    isFullScreen: Boolean,
    compactLandscape: Boolean,
    scrubValue: Float,
    onScrubChange: (Float) -> Unit,
    onScrubFinished: () -> Unit,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit,
    onOpenIndex: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tajweed_bottom_bar"),
        color = if (isFullScreen) TajweedBarEmerald.copy(alpha = 0.94f) else TajweedBarEmerald,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isFullScreen) Modifier.navigationBarsPadding() else Modifier)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(AntiqueGold.copy(alpha = 0.6f))
            )
            if (compactLandscape) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TextButton(
                            onClick = onPreviousPage,
                            enabled = currentPage > 1,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(48.dp)
                                .testTag("tajweed_prev_page_btn")
                        ) {
                            Text(
                                text = "السابق",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (currentPage > 1) SoftGold else Color.White.copy(alpha = 0.35f),
                                maxLines = 1
                            )
                        }
                        MushafSlimPageSlider(
                            value = scrubValue,
                            valueRange = 1f..totalPages.toFloat(),
                            onValueChange = onScrubChange,
                            onValueChangeFinished = onScrubFinished,
                            thumbColor = AntiqueGold,
                            activeTrackColor = SoftGold,
                            inactiveTrackColor = Color.White.copy(alpha = 0.25f),
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp)
                                .testTag("tajweed_page_slider")
                        )
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onOpenIndex)
                                .testTag("tajweed_page_badge"),
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(0.8.dp, AntiqueGold.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = SoftGold, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "${ArabicTextUtils.toArabicDigits(currentPage)} / ${ArabicTextUtils.toArabicDigits(totalPages)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Icon(Icons.Filled.OfflinePin, contentDescription = "متاح بدون إنترنت", tint = SoftGold, modifier = Modifier.size(14.dp))
                            }
                        }
                        TextButton(
                            onClick = onNextPage,
                            enabled = currentPage < totalPages,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(48.dp)
                                .testTag("tajweed_next_page_btn")
                        ) {
                            Text(
                                text = "التالي",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (currentPage < totalPages) SoftGold else Color.White.copy(alpha = 0.35f),
                                maxLines = 1
                            )
                        }
                    }
                }
            } else {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    MushafSlimPageSlider(
                        value = scrubValue,
                        valueRange = 1f..totalPages.toFloat(),
                        onValueChange = onScrubChange,
                        onValueChangeFinished = onScrubFinished,
                        thumbColor = AntiqueGold,
                        activeTrackColor = SoftGold,
                        inactiveTrackColor = Color.White.copy(alpha = 0.25f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .height(28.dp)
                            .testTag("tajweed_page_slider")
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = onPreviousPage,
                            enabled = currentPage > 1,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(48.dp)
                                .testTag("tajweed_prev_page_btn")
                        ) {
                            Text(
                                text = "السابق",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (currentPage > 1) SoftGold else Color.White.copy(alpha = 0.35f)
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onOpenIndex)
                                .testTag("tajweed_page_badge"),
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(0.8.dp, AntiqueGold.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = SoftGold, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "صفحة ${ArabicTextUtils.toArabicDigits(currentPage)} من ${ArabicTextUtils.toArabicDigits(totalPages)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(Icons.Filled.OfflinePin, contentDescription = "متاح بدون إنترنت", tint = SoftGold, modifier = Modifier.size(15.dp))
                            }
                        }
                        TextButton(
                            onClick = onNextPage,
                            enabled = currentPage < totalPages,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(48.dp)
                                .testTag("tajweed_next_page_btn")
                        ) {
                            Text(
                                text = "التالي",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (currentPage < totalPages) SoftGold else Color.White.copy(alpha = 0.35f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TajweedSinglePageImageView(
    pageNumber: Int,
    imageRepo: TajweedPageImageRepository,
    warmPaperTint: Boolean,
    zoomScale: Float,
    panOffset: Offset,
    onTransform: (scaleChange: Float, panChange: Offset, widthPx: Float, heightPx: Float) -> Unit,
    onTapZone: (TajweedTapZoneAction) -> Unit,
    onDoubleTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by produceState<TajweedPageLoadState>(
        initialValue = TajweedPageLoadState.Loading,
        key1 = pageNumber
    ) {
        value = TajweedPageLoadState.Loading
        value = imageRepo.loadPage(pageNumber)
    }

    val latestZoom by rememberUpdatedState(zoomScale)
    val latestOnTapZone by rememberUpdatedState(onTapZone)

    Box(
        modifier = modifier
            .pointerInput(pageNumber) {
                detectTapGestures(
                    onTap = { tapOffset ->
                        latestOnTapZone(
                            resolveTajweedTapZone(tapOffset.x, size.width.toFloat(), latestZoom)
                        )
                    },
                    onDoubleTap = { onDoubleTap() }
                )
            }
            .pointerInput(pageNumber) {
                detectTransformGestures { _, pan, zoom, _ ->
                    if (zoom != 1f || latestZoom > 1.02f) {
                        onTransform(zoom, pan, size.width.toFloat(), size.height.toFloat())
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        when (val s = state) {
            is TajweedPageLoadState.Loading -> CircularProgressIndicator(color = TajweedBarEmerald)
            is TajweedPageLoadState.Error -> Text(
                text = s.message,
                style = MaterialTheme.typography.bodyMedium,
                color = TajweedBarEmerald,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(24.dp)
            )
            is TajweedPageLoadState.Ready -> {
                val bmp = remember(s.bitmap) { s.bitmap.asImageBitmap() }
                Image(
                    bitmap = bmp,
                    contentDescription = "صفحة مصحف التجويد رقم ${ArabicTextUtils.toArabicDigits(pageNumber)}",
                    contentScale = ContentScale.Fit,
                    colorFilter = if (warmPaperTint) GentleWarmFilter else null,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 2.dp, vertical = 2.dp)
                        .graphicsLayer {
                            scaleX = zoomScale
                            scaleY = zoomScale
                            translationX = panOffset.x
                            translationY = panOffset.y
                        }
                )
            }
        }
    }
}

@Composable
private fun TajweedTwoPageSpreadView(
    spread: MushafSpread,
    imageRepo: TajweedPageImageRepository,
    warmPaperTint: Boolean,
    zoomScale: Float,
    panOffset: Offset,
    onTransform: (scaleChange: Float, panChange: Offset, widthPx: Float, heightPx: Float) -> Unit,
    onTapZone: (TajweedTapZoneAction) -> Unit,
    onDoubleTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val latestZoom by rememberUpdatedState(zoomScale)
    val latestOnTapZone by rememberUpdatedState(onTapZone)

    Box(
        modifier = modifier
            .pointerInput(spread) {
                detectTapGestures(
                    onTap = { tapOffset ->
                        latestOnTapZone(
                            resolveTajweedTapZone(tapOffset.x, size.width.toFloat(), latestZoom)
                        )
                    },
                    onDoubleTap = { onDoubleTap() }
                )
            }
            .pointerInput(spread) {
                detectTransformGestures { _, pan, zoom, _ ->
                    if (zoom != 1f || latestZoom > 1.02f) {
                        onTransform(zoom, pan, size.width.toFloat(), size.height.toFloat())
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = zoomScale
                        scaleY = zoomScale
                        translationX = panOffset.x
                        translationY = panOffset.y
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                TajweedSpreadCell(
                    pageNumber = spread.rightPage,
                    imageRepo = imageRepo,
                    warmPaperTint = warmPaperTint,
                    isRightSide = true,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                if (spread.leftPage != null) {
                    Box(
                        modifier = Modifier
                            .width(8.dp)
                            .fillMaxHeight()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0f),
                                        Color.Black.copy(alpha = 0.14f),
                                        Color.Black.copy(alpha = 0f)
                                    )
                                )
                            )
                    )
                    TajweedSpreadCell(
                        pageNumber = spread.leftPage,
                        imageRepo = imageRepo,
                        warmPaperTint = warmPaperTint,
                        isRightSide = false,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun TajweedSpreadCell(
    pageNumber: Int,
    imageRepo: TajweedPageImageRepository,
    warmPaperTint: Boolean,
    isRightSide: Boolean,
    modifier: Modifier = Modifier
) {
    val state by produceState<TajweedPageLoadState>(
        initialValue = TajweedPageLoadState.Loading,
        key1 = pageNumber
    ) {
        value = TajweedPageLoadState.Loading
        value = imageRepo.loadPage(pageNumber)
    }

    Box(modifier = modifier, contentAlignment = if (isRightSide) Alignment.CenterStart else Alignment.CenterEnd) {
        when (val s = state) {
            is TajweedPageLoadState.Loading -> CircularProgressIndicator(color = TajweedBarEmerald, modifier = Modifier.size(32.dp))
            is TajweedPageLoadState.Error -> Text(s.message, color = TajweedBarEmerald, textAlign = TextAlign.Center)
            is TajweedPageLoadState.Ready -> {
                val bmp = remember(s.bitmap) { s.bitmap.asImageBitmap() }
                Image(
                    bitmap = bmp,
                    contentDescription = "صفحة مصحف التجويد رقم ${ArabicTextUtils.toArabicDigits(pageNumber)}",
                    contentScale = ContentScale.Fit,
                    colorFilter = if (warmPaperTint) GentleWarmFilter else null,
                    modifier = Modifier.fillMaxSize().padding(2.dp)
                )
            }
        }
    }
}
