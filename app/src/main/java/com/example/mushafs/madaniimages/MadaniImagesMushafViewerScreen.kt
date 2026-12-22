package com.example.mushafs.madaniimages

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.SearchResultItem
import com.example.mushafs.core.LocalMushafFullScreenController
import com.example.mushafs.core.MushafOrientationEffect
import com.example.mushafs.core.MushafOrientationMode
import com.example.mushafs.core.MushafPageLayoutMode
import com.example.mushafs.core.MushafSpread
import com.example.mushafs.core.MushafSpreadLayoutHelper
import com.example.mushafs.core.MushafSystemBarsEffect
import com.example.ui.QuranViewModel
import com.example.ui.components.BookmarkEditorBottomSheet
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.SoftGold
import com.example.util.ArabicTextUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val TopBottomBarEmerald = Color(0xFF0A4D3C)
private val WarmPaperCanvas = Color(0xFFFBF6EA)
private val CrispWhiteCanvas = Color(0xFFFFFFFF)
private val WarmPaperFilter = ColorFilter.colorMatrix(
    ColorMatrix(
        floatArrayOf(
            0.985f, 0f, 0f, 0f, 0f,
            0f, 0.960f, 0f, 0f, 0f,
            0f, 0f, 0.895f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
    )
)

/**
 * File 3 of 4 — Full-Page Image Mushaf Viewer Screen.
 *
 * Layout structure:
 * - **Top bar**: Surah name(s) & Juz name/number + quick actions (Index, Search, Bookmark, Display Settings).
 * - **Center**: Crisp full-page image (`page_001.png` ... `page_604.png`) supporting RTL swipe, pinch-zoom,
 *   double-tap zoom, warm parchment filter, and RTL two-page spread on landscape/tablet screens.
 * - **Bottom bar**: Page number indicator (`صفحة ٤٤٠ من ٦٠٤`), RTL prev/next arrows, and interactive scrubber slider.
 */
@Composable
fun MadaniImagesMushafViewerScreen(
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

    val dataStore = remember(context) { MadaniImagesDataStore(context.applicationContext) }
    val imageRepo = remember(context) { MadaniPageImageRepository(context.applicationContext) }

    DisposableEffect(settings.keepScreenOn) {
        view.keepScreenOn = settings.keepScreenOn
        onDispose { view.keepScreenOn = false }
    }
    DisposableEffect(imageRepo) {
        onDispose { imageRepo.evictMemoryCache() }
    }

    val totalPages = MadaniImagesMushafProfile.TOTAL_PAGES
    val bookmarks by dataStore.bookmarks.collectAsStateWithLifecycle(initialValue = emptyList())
    val followAudio by dataStore.followAudioRecitation.collectAsStateWithLifecycle(initialValue = true)
    val warmPaperTint by dataStore.warmPaperTint.collectAsStateWithLifecycle(initialValue = true)
    val storedOrientationMode by dataStore.orientationMode.collectAsStateWithLifecycle(initialValue = MushafOrientationMode.AUTO)
    val storedLayoutMode by dataStore.landscapeLayoutMode.collectAsStateWithLifecycle(initialValue = MushafPageLayoutMode.SINGLE_PAGE)
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val hostFullScreenController = LocalMushafFullScreenController.current

    var currentPage by rememberSaveable {
        val computed = when {
            initialPage != null -> initialPage.coerceIn(1, totalPages)
            initialSurah != null -> MadaniImagesPageMap.getPageForAyah(initialSurah, initialAyah ?: 1)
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
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPage by remember { mutableFloatStateOf(currentPage.toFloat()) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var offlineStatusTick by remember { mutableIntStateOf(0) }
    var cacheSummary by remember { mutableStateOf(CacheSummary(0, 0f)) }
    var isDownloadingJuz by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableStateOf(0 to 0) }
    var savedBannerMessage by remember { mutableStateOf<String?>(null) }

    val activeOrientationMode = sessionOrientationRaw?.let(MushafOrientationMode::fromRaw) ?: storedOrientationMode
    val activeLayoutMode = sessionLayoutRaw?.let(MushafPageLayoutMode::fromRaw) ?: storedLayoutMode

    MushafOrientationEffect(mode = activeOrientationMode)
    MushafSystemBarsEffect(isFullScreen = isFullScreen)

    DisposableEffect(isFullScreen) {
        hostFullScreenController(isFullScreen)
        onDispose { hostFullScreenController(false) }
    }

    // Restore last reading position only when opened without an explicit target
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

    LaunchedEffect(showSettingsSheet, offlineStatusTick) {
        if (showSettingsSheet) {
            cacheSummary = imageRepo.getCacheSummary()
        }
    }

    // Exit full screen or cinematic mode first on system Back press
    BackHandler {
        when {
            isCinematicMode || isFullScreen -> {
                isCinematicMode = false
                isFullScreen = false
                controlsVisibleInFullScreen = false
                sessionOrientationRaw = null
                sessionLayoutRaw = null
            }
            else -> onBackToMushafs()
        }
    }

    // Follow audio playback automatically when enabled
    LaunchedEffect(audioState.surahNumber, audioState.currentAyahNumber, audioState.isPlaying, followAudio) {
        if (followAudio && audioState.isPlaying) {
            val targetPage = MadaniImagesPageMap.getPageForAyah(
                surahNumber = audioState.surahNumber,
                ayahNumber = audioState.currentAyahNumber
            )
            if (targetPage in 1..totalPages && targetPage != currentPage) {
                currentPage = targetPage
            }
        }
    }

    // Persist reading position & prefetch adjacent pages smoothly
    LaunchedEffect(currentPage, hasInitializedLastPosition) {
        if (!hasInitializedLastPosition) return@LaunchedEffect
        val safePage = currentPage.coerceIn(1, totalPages)
        val header = MadaniImagesPageMap.getPageHeaderInfo(safePage)
        val firstAyah = MadaniImagesPageMap.getAyahRangeForPage(safePage).first.ayahNumber
        dataStore.saveLastPosition(
            pageNumber = safePage,
            surahNumber = header.primarySurah.number,
            ayahNumber = firstAyah
        )
        // Reset zoom cleanly on page change
        zoomScale = 1f
        panOffset = Offset.Zero
        if (!isScrubbing) scrubPage = safePage.toFloat()

        // Silently cache neighboring pages for snappy offline flips
        listOf(safePage + 1, safePage - 1, safePage + 2)
            .filter { it in 1..totalPages }
            .forEach { neighbor ->
                launch {
                    if (imageRepo.ensurePageCached(neighbor)) {
                        offlineStatusTick++
                    }
                }
            }
    }

    val headerInfo = remember(currentPage) { MadaniImagesPageMap.getPageHeaderInfo(currentPage) }
    val scrubHeaderInfo = remember(scrubPage.roundToInt()) {
        MadaniImagesPageMap.getPageHeaderInfo(scrubPage.roundToInt().coerceIn(1, totalPages))
    }
    val currentPageBookmarks = remember(bookmarks, currentPage) {
        bookmarks.filter { it.pageNumber == currentPage }
    }
    val isCurrentPageBookmarked = currentPageBookmarks.isNotEmpty()
    val isCurrentPageCached = remember(currentPage, offlineStatusTick) {
        imageRepo.isPageAvailableOffline(currentPage)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(if (warmPaperTint) WarmPaperCanvas else CrispWhiteCanvas)
            .testTag("madani_images_viewer_screen")
    ) {
        val availableWidthDp = maxWidth.value
        val availableHeightDp = maxHeight.value
        val isLandscape = availableWidthDp > availableHeightDp
        val showTwoPageSpread = MushafSpreadLayoutHelper.shouldShowTwoPageSpread(
            layoutMode = activeLayoutMode,
            isLandscape = isLandscape,
            isCinematicMode = isCinematicMode,
            availableWidthDp = availableWidthDp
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
        val pagerState = rememberPagerState(
            initialPage = initialPagerIndex,
            pageCount = { pagerCount }
        )

        // Sync pager swipe -> currentPage
        LaunchedEffect(pagerState, showTwoPageSpread) {
            snapshotFlow { pagerState.settledPage }
                .distinctUntilChanged()
                .collect { index ->
                    val target = if (showTwoPageSpread) {
                        MushafSpreadLayoutHelper.primaryPageForSpread(index, totalPages)
                    } else {
                        (index + 1).coerceIn(1, totalPages)
                    }
                    if (target != currentPage) {
                        currentPage = target
                    }
                }
        }

        // Sync external jumps (index / search / slider / arrows / audio) -> pager
        LaunchedEffect(currentPage, showTwoPageSpread) {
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
            scope.launch {
                val targetIndex = if (showTwoPageSpread) {
                    MushafSpreadLayoutHelper.spreadIndexForPage(safe, totalPages)
                } else {
                    safe - 1
                }
                pagerState.animateScrollToPage(targetIndex)
            }
        }

        val barsVisible = !isFullScreen || controlsVisibleInFullScreen

        // Center Full-Page RTL Mushaf Pager
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = zoomScale <= 1.05f,
                beyondViewportPageCount = 1,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("madani_images_rtl_pager")
            ) { pageIndex ->
                if (showTwoPageSpread) {
                    val spread = spreads.getOrNull(pageIndex) ?: MushafSpread(1, null)
                    MadaniTwoPageSpreadView(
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
                        onSingleTap = {
                            if (isFullScreen) {
                                controlsVisibleInFullScreen = !controlsVisibleInFullScreen
                            } else {
                                isFullScreen = true
                                controlsVisibleInFullScreen = false
                            }
                        },
                        onDoubleTap = {
                            if (zoomScale > 1.15f) {
                                zoomScale = 1f
                                panOffset = Offset.Zero
                            } else {
                                zoomScale = 2.15f
                            }
                        },
                        onCached = { offlineStatusTick++ },
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (barsVisible) {
                                    Modifier
                                        .statusBarsPadding()
                                        .navigationBarsPadding()
                                        .padding(top = 62.dp, bottom = 86.dp)
                                } else {
                                    Modifier.padding(vertical = 4.dp)
                                }
                            )
                    )
                } else {
                    val pageNum = (pageIndex + 1).coerceIn(1, totalPages)
                    MadaniSinglePageImageView(
                        pageNumber = pageNum,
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
                        onSingleTap = {
                            if (isFullScreen) {
                                controlsVisibleInFullScreen = !controlsVisibleInFullScreen
                            } else {
                                isFullScreen = true
                                controlsVisibleInFullScreen = false
                            }
                        },
                        onDoubleTap = {
                            if (zoomScale > 1.15f) {
                                zoomScale = 1f
                                panOffset = Offset.Zero
                            } else {
                                zoomScale = 2.2f
                            }
                        },
                        onCached = { offlineStatusTick++ },
                        modifier = Modifier
                            .fillMaxSize()
                            .then(
                                if (barsVisible) {
                                    Modifier
                                        .statusBarsPadding()
                                        .navigationBarsPadding()
                                        .padding(top = 62.dp, bottom = 86.dp)
                                } else {
                                    Modifier.padding(vertical = 4.dp)
                                }
                            )
                    )
                }
            }
        }

        // Top Bar: Surah Name + Juz Name + Actions
        AnimatedVisibility(
            visible = barsVisible,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            MadaniTopHeaderBar(
                headerInfo = headerInfo,
                isBookmarked = isCurrentPageBookmarked,
                isFullScreen = isFullScreen,
                onBack = {
                    if (isFullScreen || isCinematicMode) {
                        isFullScreen = false
                        isCinematicMode = false
                        controlsVisibleInFullScreen = false
                        sessionOrientationRaw = null
                        sessionLayoutRaw = null
                    } else {
                        onBackToMushafs()
                    }
                },
                onOpenIndex = { showIndexSheet = true },
                onOpenSearch = { showSearchSheet = true },
                onToggleBookmark = { showBookmarkSheet = true },
                onOpenSettings = { showSettingsSheet = true }
            )
        }

        // Floating Reset Zoom Pill when zoomed in
        if (zoomScale > 1.05f) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = if (barsVisible) 68.dp else 14.dp)
                    .clickable {
                        zoomScale = 1f
                        panOffset = Offset.Zero
                    }
                    .testTag("madani_img_reset_zoom_btn"),
                shape = RoundedCornerShape(24.dp),
                color = TopBottomBarEmerald.copy(alpha = 0.92f),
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

        // Live Scrub Preview Pill while dragging the page slider
        AnimatedVisibility(
            visible = isScrubbing,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 114.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = TopBottomBarEmerald.copy(alpha = 0.95f),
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

        // Subtle Feedback Toast Banner (e.g., bookmark saved / Juz cached)
        AnimatedVisibility(
            visible = savedBannerMessage != null && !isScrubbing,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 112.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = TopBottomBarEmerald.copy(alpha = 0.94f),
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

        // Subtle minimal page indicator in Full-Screen mode when bars are hidden
        if (isFullScreen && !controlsVisibleInFullScreen) {
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 8.dp),
                shape = RoundedCornerShape(16.dp),
                color = TopBottomBarEmerald.copy(alpha = 0.52f)
            ) {
                Text(
                    text = "${headerInfo.surahDisplayLabel} • ${ArabicTextUtils.toArabicDigits(currentPage)} / ${ArabicTextUtils.toArabicDigits(totalPages)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        // Bottom Bar: Page Number + RTL Arrows + Interactive Scrubber Slider
        AnimatedVisibility(
            visible = barsVisible,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            MadaniBottomPageBar(
                currentPage = currentPage,
                totalPages = totalPages,
                isCachedOffline = isCurrentPageCached,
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

    if (showIndexSheet) {
        MadaniIndexSheet(
            currentPage = currentPage,
            bookmarks = bookmarks,
            onSelectPage = { target -> currentPage = target.coerceIn(1, totalPages) },
            onDeleteBookmark = { id -> scope.launch { dataStore.deleteBookmark(id) } },
            onOpenBookmarksScreen = onOpenBookmarks,
            onDismiss = { showIndexSheet = false }
        )
    }

    if (showSearchSheet) {
        MadaniSearchSheet(
            onSearchVerses = onSearchVerses,
            onSelectPage = { target -> currentPage = target.coerceIn(1, totalPages) },
            onDismiss = { showSearchSheet = false }
        )
    }

    if (showBookmarkSheet) {
        val existing = currentPageBookmarks.firstOrNull()
        val firstAyah = MadaniImagesPageMap.getAyahRangeForPage(currentPage).first.ayahNumber
        BookmarkEditorBottomSheet(
            surahNumber = headerInfo.primarySurah.number,
            surahName = headerInfo.primarySurah.arabicName,
            ayahNumber = firstAyah,
            pageNumber = currentPage,
            ayahText = "${headerInfo.surahDisplayLabel} • ${headerInfo.juzInfo.arabicTitle} • صفحة ${ArabicTextUtils.toArabicDigits(currentPage)}",
            initialColorTag = existing?.colorTag ?: com.example.data.model.BookmarkColorTag.GREEN,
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
        MadaniDisplayAndCacheSheet(
            currentJuz = headerInfo.juzInfo.number,
            orientationMode = activeOrientationMode,
            layoutMode = activeLayoutMode,
            isFullScreen = isFullScreen,
            isCinematicMode = isCinematicMode,
            warmPaperTint = warmPaperTint,
            followAudio = followAudio,
            cacheSummary = cacheSummary,
            isDownloadingJuz = isDownloadingJuz,
            downloadProgress = downloadProgress,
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
                scope.launch { dataStore.setFullScreenPreference(enabled) }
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
            onWarmPaperTintChange = { enabled ->
                scope.launch { dataStore.setWarmPaperTint(enabled) }
            },
            onFollowAudioChange = { enabled ->
                scope.launch { dataStore.setFollowAudioRecitation(enabled) }
            },
            onDownloadCurrentJuz = {
                val juzNum = headerInfo.juzInfo.number
                val range = MadaniImagesPageMap.getPageRangeForJuz(juzNum)
                scope.launch {
                    isDownloadingJuz = true
                    downloadProgress = 0 to range.count()
                    val count = imageRepo.downloadPageRange(range) { done, total ->
                        downloadProgress = done to total
                    }
                    isDownloadingJuz = false
                    offlineStatusTick++
                    cacheSummary = imageRepo.getCacheSummary()
                    savedBannerMessage = "تم حفظ ${ArabicTextUtils.toArabicDigits(count)} صفحة من الجزء ${ArabicTextUtils.toArabicDigits(juzNum)}"
                }
            },
            onClearCache = {
                scope.launch {
                    imageRepo.clearCache()
                    offlineStatusTick++
                    cacheSummary = imageRepo.getCacheSummary()
                    savedBannerMessage = "تم مسح ذاكرة الصفحات المؤقتة"
                }
            },
            onDismiss = { showSettingsSheet = false }
        )
    }
}

@Composable
private fun MadaniTopHeaderBar(
    headerInfo: MadaniPageHeaderInfo,
    isBookmarked: Boolean,
    isFullScreen: Boolean,
    onBack: () -> Unit,
    onOpenIndex: () -> Unit,
    onOpenSearch: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("madani_images_top_bar"),
        color = TopBottomBarEmerald,
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("madani_img_back_btn")
                ) {
                    Icon(
                        imageVector = if (isFullScreen) Icons.Filled.FullscreenExit else Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = if (isFullScreen) "الخروج من ملء الشاشة" else "رجوع",
                        tint = SoftGold
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenIndex)
                        .padding(horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = headerInfo.surahDisplayLabel,
                        fontFamily = CalligraphyFontFamily,
                        fontSize = 20.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = headerInfo.juzInfo.arabicTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier.testTag("madani_img_search_btn")
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = "بحث في الآيات", tint = Color.White)
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("madani_img_bookmark_btn")
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "إشارة مرجعية",
                            tint = if (isBookmarked) AntiqueGold else Color.White
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("madani_img_settings_btn")
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = "إعدادات العرض والحفظ", tint = Color.White)
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(AntiqueGold.copy(alpha = 0.55f))
            )
        }
    }
}

@Composable
private fun MadaniBottomPageBar(
    currentPage: Int,
    totalPages: Int,
    isCachedOffline: Boolean,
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
            .testTag("madani_images_bottom_bar"),
        color = TopBottomBarEmerald,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(AntiqueGold.copy(alpha = 0.55f))
            )
            // Interactive RTL scrubber slider across pages 1..604
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Slider(
                    value = scrubValue.coerceIn(1f, totalPages.toFloat()),
                    onValueChange = onScrubChange,
                    onValueChangeFinished = onScrubFinished,
                    valueRange = 1f..totalPages.toFloat(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .height(30.dp)
                        .testTag("madani_img_page_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = AntiqueGold,
                        activeTrackColor = SoftGold,
                        inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                    )
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onPreviousPage,
                    enabled = currentPage > 1,
                    modifier = Modifier.testTag("madani_img_prev_page_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "الصفحة السابقة",
                        tint = if (currentPage > 1) SoftGold else Color.White.copy(alpha = 0.3f)
                    )
                }

                Surface(
                    modifier = Modifier
                        .clickable(onClick = onOpenIndex)
                        .testTag("madani_img_page_number_badge"),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.12f),
                    border = BorderStroke(0.8.dp, AntiqueGold.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = SoftGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "صفحة ${ArabicTextUtils.toArabicDigits(currentPage)} من ${ArabicTextUtils.toArabicDigits(totalPages)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        if (isCachedOffline) {
                            Icon(
                                imageVector = Icons.Filled.OfflinePin,
                                contentDescription = "محفوظة للقراءة أوفلاين",
                                tint = SoftGold,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onNextPage,
                    enabled = currentPage < totalPages,
                    modifier = Modifier.testTag("madani_img_next_page_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "الصفحة التالية",
                        tint = if (currentPage < totalPages) SoftGold else Color.White.copy(alpha = 0.3f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MadaniSinglePageImageView(
    pageNumber: Int,
    imageRepo: MadaniPageImageRepository,
    warmPaperTint: Boolean,
    zoomScale: Float,
    panOffset: Offset,
    onTransform: (scaleChange: Float, panChange: Offset, widthPx: Float, heightPx: Float) -> Unit,
    onSingleTap: () -> Unit,
    onDoubleTap: () -> Unit,
    onCached: () -> Unit,
    modifier: Modifier = Modifier
) {
    var retryNonce by remember(pageNumber) { mutableIntStateOf(0) }
    val state by produceState<MadaniPageLoadState>(
        initialValue = MadaniPageLoadState.Loading,
        key1 = pageNumber,
        key2 = retryNonce
    ) {
        value = MadaniPageLoadState.Loading
        val loaded = imageRepo.loadPage(pageNumber, forceRetry = retryNonce > 0)
        value = loaded
        if (loaded is MadaniPageLoadState.Ready && loaded.source == PageImageSource.DownloadedNow) {
            onCached()
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .pointerInput(pageNumber) {
                detectTapGestures(
                    onTap = { onSingleTap() },
                    onDoubleTap = { onDoubleTap() }
                )
            }
            .pointerInput(pageNumber) {
                detectTransformGestures { _, pan, zoom, _ ->
                    if (zoom != 1f || zoomScale > 1.02f) {
                        onTransform(zoom, pan, size.width.toFloat(), size.height.toFloat())
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        when (val s = state) {
            is MadaniPageLoadState.Loading -> PageLoadingPlaceholder(pageNumber = pageNumber)
            is MadaniPageLoadState.Error -> PageErrorPlaceholder(
                pageNumber = pageNumber,
                message = s.message,
                onRetry = { retryNonce++ }
            )
            is MadaniPageLoadState.Ready -> {
                val imageBitmap = remember(s.bitmap) { s.bitmap.asImageBitmap() }
                Image(
                    bitmap = imageBitmap,
                    contentDescription = "صفحة المصحف الشريف رقم ${ArabicTextUtils.toArabicDigits(pageNumber)}",
                    contentScale = ContentScale.Fit,
                    colorFilter = if (warmPaperTint) WarmPaperFilter else null,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 4.dp, vertical = 2.dp)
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
private fun MadaniTwoPageSpreadView(
    spread: MushafSpread,
    imageRepo: MadaniPageImageRepository,
    warmPaperTint: Boolean,
    zoomScale: Float,
    panOffset: Offset,
    onTransform: (scaleChange: Float, panChange: Offset, widthPx: Float, heightPx: Float) -> Unit,
    onSingleTap: () -> Unit,
    onDoubleTap: () -> Unit,
    onCached: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .pointerInput(spread) {
                detectTapGestures(
                    onTap = { onSingleTap() },
                    onDoubleTap = { onDoubleTap() }
                )
            }
            .pointerInput(spread) {
                detectTransformGestures { _, pan, zoom, _ ->
                    if (zoom != 1f || zoomScale > 1.02f) {
                        onTransform(zoom, pan, size.width.toFloat(), size.height.toFloat())
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Explicit RTL row: rightPage (smaller) renders on the right, leftPage (larger) on the left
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
                SpreadSingleImageCell(
                    pageNumber = spread.rightPage,
                    imageRepo = imageRepo,
                    warmPaperTint = warmPaperTint,
                    isRightSide = true,
                    onCached = onCached,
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
                                        Color.Black.copy(alpha = 0.0f),
                                        Color.Black.copy(alpha = 0.14f),
                                        Color.Black.copy(alpha = 0.0f)
                                    )
                                )
                            )
                    )
                    SpreadSingleImageCell(
                        pageNumber = spread.leftPage,
                        imageRepo = imageRepo,
                        warmPaperTint = warmPaperTint,
                        isRightSide = false,
                        onCached = onCached,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun SpreadSingleImageCell(
    pageNumber: Int,
    imageRepo: MadaniPageImageRepository,
    warmPaperTint: Boolean,
    isRightSide: Boolean,
    onCached: () -> Unit,
    modifier: Modifier = Modifier
) {
    var retryNonce by remember(pageNumber) { mutableIntStateOf(0) }
    val state by produceState<MadaniPageLoadState>(
        initialValue = MadaniPageLoadState.Loading,
        key1 = pageNumber,
        key2 = retryNonce
    ) {
        value = MadaniPageLoadState.Loading
        val loaded = imageRepo.loadPage(pageNumber, forceRetry = retryNonce > 0)
        value = loaded
        if (loaded is MadaniPageLoadState.Ready && loaded.source == PageImageSource.DownloadedNow) {
            onCached()
        }
    }

    Box(modifier = modifier, contentAlignment = if (isRightSide) Alignment.CenterStart else Alignment.CenterEnd) {
        when (val s = state) {
            is MadaniPageLoadState.Loading -> PageLoadingPlaceholder(pageNumber = pageNumber)
            is MadaniPageLoadState.Error -> PageErrorPlaceholder(
                pageNumber = pageNumber,
                message = s.message,
                onRetry = { retryNonce++ }
            )
            is MadaniPageLoadState.Ready -> {
                val bmp = remember(s.bitmap) { s.bitmap.asImageBitmap() }
                Image(
                    bitmap = bmp,
                    contentDescription = "صفحة المصحف رقم ${ArabicTextUtils.toArabicDigits(pageNumber)}",
                    contentScale = ContentScale.Fit,
                    colorFilter = if (warmPaperTint) WarmPaperFilter else null,
                    modifier = Modifier.fillMaxSize().padding(2.dp)
                )
            }
        }
    }
}

@Composable
private fun PageLoadingPlaceholder(pageNumber: Int) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = TopBottomBarEmerald,
            trackColor = AntiqueGold.copy(alpha = 0.25f),
            strokeWidth = 3.dp,
            modifier = Modifier.size(40.dp)
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = "جارٍ تحميل صفحة ${ArabicTextUtils.toArabicDigits(pageNumber)}...",
            style = MaterialTheme.typography.bodyMedium,
            color = TopBottomBarEmerald
        )
        Text(
            text = MadaniImagesMushafProfile.pageFileName(pageNumber),
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray
        )
    }
}

@Composable
private fun PageErrorPlaceholder(
    pageNumber: Int,
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            modifier = Modifier.size(64.dp),
            shape = CircleShape,
            color = TopBottomBarEmerald.copy(alpha = 0.1f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.CloudOff,
                    contentDescription = null,
                    tint = TopBottomBarEmerald,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = "تعذّر عرض صفحة ${ArabicTextUtils.toArabicDigits(pageNumber)}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TopBottomBarEmerald,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = Color.DarkGray,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onRetry,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = TopBottomBarEmerald,
                contentColor = Color.White
            ),
            modifier = Modifier.height(48.dp).testTag("madani_img_retry_btn")
        ) {
            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("إعادة المحاولة", fontWeight = FontWeight.Bold)
        }
    }
}
