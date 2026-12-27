package com.example.mushafs.lazuli569

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.BookmarkColorTag
import com.example.data.model.SearchResultItem
import com.example.data.model.SurahLoadMode
import com.example.mushafs.core.LocalMushafFullScreenController
import com.example.mushafs.core.MushafBookmarkEntry
import com.example.mushafs.core.MushafOrientationEffect
import com.example.mushafs.core.MushafOrientationMode
import com.example.mushafs.core.MushafPageLayoutMode
import com.example.mushafs.core.MushafSpreadLayoutHelper
import com.example.mushafs.core.MushafSystemBarsEffect
import com.example.ui.QuranViewModel
import com.example.ui.components.AyahRosetteBadge
import com.example.ui.components.BookmarkEditorBottomSheet
import com.example.ui.components.MushafReadingSidebarsOverlay
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.ReaderPalette
import com.example.ui.theme.SoftGold
import com.example.ui.theme.quranTextStyle
import com.example.util.ArabicTextUtils
import com.example.util.ReadingScopeProgressCalculator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun Lazuli569MushafViewerScreen(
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

    val dataStore = remember(context) { Lazuli569DataStore(context.applicationContext) }
    val pdfRenderer = remember(context) { Lazuli569PdfRenderer(context.applicationContext) }

    DisposableEffect(settings.keepScreenOn) {
        view.keepScreenOn = settings.keepScreenOn
        onDispose { view.keepScreenOn = false }
    }

    DisposableEffect(pdfRenderer) {
        onDispose { pdfRenderer.close() }
    }

    val totalPages by produceState(initialValue = Lazuli569MushafProfile.TOTAL_PAGES, pdfRenderer) {
        value = pdfRenderer.getPageCount().coerceAtLeast(1)
    }
    val bookmarks by dataStore.bookmarks.collectAsStateWithLifecycle(initialValue = emptyList())
    val isVerticalScroll by dataStore.isVerticalScroll.collectAsStateWithLifecycle(initialValue = false)
    val followAudio by dataStore.followAudioRecitation.collectAsStateWithLifecycle(initialValue = true)
    val storedOrientationMode by dataStore.orientationMode.collectAsStateWithLifecycle(initialValue = MushafOrientationMode.AUTO)
    val storedLayoutMode by dataStore.landscapeLayoutMode.collectAsStateWithLifecycle(initialValue = MushafPageLayoutMode.SINGLE_PAGE)
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val hostFullScreenController = LocalMushafFullScreenController.current

    var currentPage by rememberSaveable {
        val computed = when {
            initialPage != null -> initialPage.coerceIn(1, Lazuli569MushafProfile.TOTAL_PAGES)
            initialSurah != null -> Lazuli569MushafPageMap.getPageForAyah(initialSurah, initialAyah ?: 1)
            else -> 1
        }
        mutableIntStateOf(computed)
    }
    var hasInitializedLastPosition by rememberSaveable { mutableStateOf(false) }
    var isProgrammaticScroll by remember { mutableStateOf(false) }
    var saveConfirmNonce by remember { mutableIntStateOf(0) }
    var showSavedFeedback by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val ioFlushScope = remember { CoroutineScope(SupervisorJob() + Dispatchers.IO) }

    LaunchedEffect(saveConfirmNonce) {
        if (saveConfirmNonce > 0) {
            showSavedFeedback = true
            delay(1400L)
            showSavedFeedback = false
        }
    }

    // Resolve last saved reading position silently only once when opened without an explicit target
    LaunchedEffect(initialPage, initialSurah, initialAyah) {
        if (!hasInitializedLastPosition) {
            if (initialPage != null) {
                currentPage = initialPage.coerceIn(1, totalPages)
            } else if (initialSurah != null) {
                currentPage = Lazuli569MushafPageMap.getPageForAyah(initialSurah, initialAyah ?: 1)
            } else {
                val saved = dataStore.getLastPositionSnapshot()
                if (saved != null && saved.pageNumber > 1) {
                    currentPage = saved.pageNumber.coerceIn(1, totalPages)
                }
            }
            hasInitializedLastPosition = true
        }
    }

    // Display mode states (preserved across configuration changes via rememberSaveable)
    var isFullScreen by rememberSaveable { mutableStateOf(false) }
    var isCinematicMode by rememberSaveable { mutableStateOf(false) }
    var controlsVisibleInFullScreen by rememberSaveable { mutableStateOf(false) }
    var sessionOrientationRaw by rememberSaveable { mutableStateOf<String?>(null) }
    var preCinematicOrientationRaw by rememberSaveable { mutableStateOf<String?>(null) }
    var sessionLayoutRaw by rememberSaveable { mutableStateOf<String?>(null) }
    var preCinematicLayoutRaw by rememberSaveable { mutableStateOf<String?>(null) }
    var showDisplaySettingsSheet by remember { mutableStateOf(false) }

    val activeOrientationMode = sessionOrientationRaw?.let(MushafOrientationMode::fromRaw) ?: storedOrientationMode
    val activeLayoutMode = sessionLayoutRaw?.let(MushafPageLayoutMode::fromRaw) ?: storedLayoutMode

    // Sync Activity orientation (restores original orientation on exit) and Android system bars
    MushafOrientationEffect(mode = activeOrientationMode)
    MushafSystemBarsEffect(isFullScreen = isFullScreen)

    LaunchedEffect(isFullScreen) {
        hostFullScreenController(isFullScreen)
    }
    DisposableEffect(Unit) {
        onDispose { hostFullScreenController(false) }
    }

    var showJumpSheet by remember { mutableStateOf(false) }
    var showSearchSheet by remember { mutableStateOf(false) }
    var showBookmarksSheet by remember { mutableStateOf(false) }
    var showAyahRecitePicker by remember { mutableStateOf(false) }
    var bookmarkSheetOpen by remember { mutableStateOf(false) }
    var editingBookmark by remember { mutableStateOf<MushafBookmarkEntry?>(null) }
    var zoomScale by rememberSaveable { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }
    var isAutoScrolling by remember { mutableStateOf(false) }
    var isUserDraggingList by remember { mutableStateOf(false) }
    var sidebarsExpanded by remember { mutableStateOf(true) }
    var sidebarInteractionNonce by remember { mutableIntStateOf(0) }
    var showTajweedLegendDialog by remember { mutableStateOf(false) }

    val spreads = remember(totalPages) {
        MushafSpreadLayoutHelper.buildSpreads(totalPages)
    }
    val pagerState = rememberPagerState(
        initialPage = (currentPage - 1).coerceIn(0, (totalPages - 1).coerceAtLeast(0)),
        pageCount = { totalPages }
    )
    val spreadPagerState = rememberPagerState(
        initialPage = MushafSpreadLayoutHelper.spreadIndexForPage(currentPage, totalPages),
        pageCount = { spreads.size.coerceAtLeast(1) }
    )
    val verticalListState = rememberLazyListState(
        initialFirstVisibleItemIndex = (currentPage - 1).coerceIn(0, (totalPages - 1).coerceAtLeast(0))
    )

    val lazuliMetrics = remember(settings.surahLoadMode, currentPage, settings.autoScrollSpeed) {
        ReadingScopeProgressCalculator.computeLazuli569Metrics(
            scope = settings.surahLoadMode,
            currentPage = currentPage,
            speedMultiplier = settings.autoScrollSpeed
        )
    }
    val latestSpeed by rememberUpdatedState(settings.autoScrollSpeed)
    val latestMetrics by rememberUpdatedState(lazuliMetrics)
    val latestPageForAutoScroll by rememberUpdatedState(currentPage)

    LaunchedEffect(verticalListState.interactionSource) {
        verticalListState.interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is DragInteraction.Start -> isUserDraggingList = true
                is DragInteraction.Stop, is DragInteraction.Cancel -> isUserDraggingList = false
            }
        }
    }

    LaunchedEffect(
        settings.showReadingSidebars,
        settings.autoHideReadingSidebars,
        isAutoScrolling,
        sidebarInteractionNonce,
        isFullScreen
    ) {
        if (settings.showReadingSidebars &&
            settings.autoHideReadingSidebars &&
            sidebarsExpanded &&
            !isAutoScrolling &&
            !isFullScreen
        ) {
            delay(5500L)
            sidebarsExpanded = false
        }
    }

    // Smooth auto-scroll in vertical mode & speed-timed page turn in horizontal mode
    LaunchedEffect(isAutoScrolling, isVerticalScroll) {
        if (!isAutoScrolling) return@LaunchedEffect
        if (isVerticalScroll) {
            var lastFrameNanos = 0L
            val basePxPerSecond = 38f
            while (isActive) {
                val deltaPx = withFrameNanos { frameNanos ->
                    if (lastFrameNanos == 0L || isUserDraggingList) {
                        lastFrameNanos = frameNanos
                        0f
                    } else {
                        val dtSec = ((frameNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                        lastFrameNanos = frameNanos
                        basePxPerSecond * latestSpeed * dtSec
                    }
                }
                if (isUserDraggingList) {
                    delay(120L)
                    lastFrameNanos = 0L
                    continue
                }
                if (deltaPx > 0f) {
                    val atScopeEnd = latestMetrics.scope != SurahLoadMode.FULL_MEMORY &&
                        latestPageForAutoScroll >= latestMetrics.endPage
                    if (!verticalListState.canScrollForward || atScopeEnd) {
                        isAutoScrolling = false
                        break
                    }
                    try {
                        verticalListState.scrollBy(deltaPx)
                    } catch (_: CancellationException) {
                        if (!isActive) break
                        delay(900L)
                        lastFrameNanos = 0L
                    }
                }
            }
        } else {
            while (isActive) {
                var waitedMs = 0L
                while (isActive && waitedMs < (12_000f / latestSpeed).toLong().coerceIn(3_000L, 28_000L)) {
                    delay(200L)
                    waitedMs += 200L
                }
                if (!isActive) break
                val pageNow = latestPageForAutoScroll
                if (pageNow < latestMetrics.endPage && pageNow < totalPages) {
                    currentPage = pageNow + 1
                } else {
                    isAutoScrolling = false
                    break
                }
            }
        }
    }

    // Keep single pager, spread pager, and vertical list synced when currentPage or layout changes
    LaunchedEffect(currentPage, isVerticalScroll, hasInitializedLastPosition, spreads.size) {
        if (!hasInitializedLastPosition) return@LaunchedEffect
        val targetIndex = (currentPage - 1).coerceIn(0, (totalPages - 1).coerceAtLeast(0))
        val targetSpreadIndex = MushafSpreadLayoutHelper.spreadIndexForPage(currentPage, totalPages)
        isProgrammaticScroll = true
        try {
            if (!isVerticalScroll && pagerState.currentPage != targetIndex) {
                pagerState.scrollToPage(targetIndex)
            }
            if (spreadPagerState.currentPage != targetSpreadIndex && targetSpreadIndex in spreads.indices) {
                spreadPagerState.scrollToPage(targetSpreadIndex)
            }
            if (isVerticalScroll && verticalListState.firstVisibleItemIndex != targetIndex) {
                verticalListState.scrollToItem(targetIndex)
            }
        } finally {
            isProgrammaticScroll = false
        }
        zoomScale = 1f
        panOffset = Offset.Zero
    }

    // Track user scrolls in vertical list
    LaunchedEffect(verticalListState, isVerticalScroll, hasInitializedLastPosition) {
        if (isVerticalScroll && hasInitializedLastPosition) {
            snapshotFlow { verticalListState.firstVisibleItemIndex }
                .distinctUntilChanged()
                .collect { itemIndex ->
                    if (isProgrammaticScroll) return@collect
                    val newPage = (itemIndex + 1).coerceIn(1, totalPages)
                    if (newPage != currentPage) {
                        currentPage = newPage
                    }
                }
        }
    }

    // Silently persist Last Reading Position (debounced) & update reading log
    LaunchedEffect(currentPage, hasInitializedLastPosition) {
        if (!hasInitializedLastPosition) return@LaunchedEffect
        val primarySurah = Lazuli569MushafPageMap.getPrimarySurahForPage(currentPage)
        val surahName = Lazuli569MushafPageMap.getSurahEntry(primarySurah).arabicName
        val range = Lazuli569MushafPageMap.getAyahRangeForPage(currentPage)
        val juz = Lazuli569MushafPageMap.getJuzForPage(currentPage)
        viewModel.updatePluginReadingSession(
            surahNumber = primarySurah,
            surahName = surahName,
            ayahNumber = range.first.ayahNumber,
            pageNumber = currentPage,
            juzNumber = juz,
            debounce = true,
            forceLogSave = false
        )
        delay(550L)
        withContext(NonCancellable) {
            dataStore.saveLastPosition(
                pageNumber = currentPage,
                surahNumber = primarySurah,
                ayahNumber = range.first.ayahNumber
            )
        }
    }

    // Flush last reading position & reading log immediately when backgrounded or leaving the screen
    val latestPageState = rememberUpdatedState(currentPage)
    val latestInitializedState = rememberUpdatedState(hasInitializedLastPosition)
    DisposableEffect(lifecycleOwner, dataStore) {
        fun flushPositionNow(finalizeSession: Boolean) {
            if (latestInitializedState.value) {
                val pageToSave = latestPageState.value
                val primarySurah = Lazuli569MushafPageMap.getPrimarySurahForPage(pageToSave)
                val range = Lazuli569MushafPageMap.getAyahRangeForPage(pageToSave)
                ioFlushScope.launch {
                    dataStore.saveLastPosition(
                        pageNumber = pageToSave,
                        surahNumber = primarySurah,
                        ayahNumber = range.first.ayahNumber
                    )
                }
            }
            viewModel.flushPluginReadingSession(finalize = finalizeSession)
        }

        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                flushPositionNow(finalizeSession = false)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            flushPositionNow(finalizeSession = true)
        }
    }

    // Sync PDF page with live audio recitation when followAudio is enabled
    LaunchedEffect(audioState.surahNumber, audioState.currentAyahNumber, audioState.isPlaying, followAudio) {
        if (followAudio && audioState.isPlaying) {
            val audioPage = Lazuli569MushafPageMap.getPageForAyah(
                surahNumber = audioState.surahNumber,
                ayahNumber = audioState.currentAyahNumber
            )
            if (audioPage != currentPage) {
                currentPage = audioPage
            }
        }
    }

    val currentPrimarySurah = remember(currentPage) {
        Lazuli569MushafPageMap.getPrimarySurahForPage(currentPage)
    }
    val currentSurahEntry = remember(currentPrimarySurah) {
        Lazuli569MushafPageMap.getSurahEntry(currentPrimarySurah)
    }
    val currentJuz = remember(currentPage) {
        Lazuli569MushafPageMap.getJuzForPage(currentPage)
    }
    val currentSegments = remember(currentPage) {
        Lazuli569MushafPageMap.getSurahAyahSegmentsOnPage(currentPage)
    }
    val currentPageBookmarks = remember(bookmarks, currentPage) {
        bookmarks.filter { it.pageNumber == currentPage }
    }

    val lazuliHeaderColor = Color(0xFF0D2B52)
    val lazuliBorderGold = AntiqueGold
    val lazuliSidebarPalette = remember {
        ReaderPalette(
            background = Color(0xFF091321),
            surface = Color(0xFF0D2B52),
            textPrimary = Color.White,
            textSecondary = SoftGold,
            accent = AntiqueGold,
            highlightAyahBg = Color(0xFF133B6E),
            border = AntiqueGold.copy(alpha = 0.45f),
            isDark = true
        )
    }

    // Helper actions for orientation, spread, full screen, and cinematic mode
    fun setOrientationMode(mode: MushafOrientationMode) {
        sessionOrientationRaw = mode.raw
        scope.launch { dataStore.setOrientationMode(mode) }
    }

    fun setLayoutMode(mode: MushafPageLayoutMode) {
        sessionLayoutRaw = mode.raw
        scope.launch { dataStore.setLandscapeLayoutMode(mode) }
    }

    fun enterFullScreen() {
        isFullScreen = true
        controlsVisibleInFullScreen = false
    }

    fun exitFullScreenAndCinematic() {
        isFullScreen = false
        controlsVisibleInFullScreen = false
        if (isCinematicMode) {
            isCinematicMode = false
            preCinematicOrientationRaw?.let { raw ->
                sessionOrientationRaw = raw
                preCinematicOrientationRaw = null
            }
            preCinematicLayoutRaw?.let { raw ->
                sessionLayoutRaw = raw
                preCinematicLayoutRaw = null
            }
        }
    }

    fun setCinematicMode(enabled: Boolean, availableWidthDp: Float, targetLandscapeWidthDp: Float) {
        if (enabled) {
            if (!isCinematicMode) {
                preCinematicOrientationRaw = activeOrientationMode.raw
                preCinematicLayoutRaw = activeLayoutMode.raw
            }
            isCinematicMode = true
            isFullScreen = true
            controlsVisibleInFullScreen = false
            sessionOrientationRaw = MushafOrientationMode.LANDSCAPE.raw
            val autoLayout = MushafSpreadLayoutHelper.layoutModeForCinematicEntry(
                availableWidthDp = availableWidthDp,
                targetLandscapeWidthDp = targetLandscapeWidthDp
            )
            sessionLayoutRaw = autoLayout.raw
            if (isVerticalScroll) {
                scope.launch { dataStore.setVerticalScroll(false) }
            }
        } else {
            exitFullScreenAndCinematic()
        }
    }

    BackHandler(enabled = isFullScreen) {
        exitFullScreenAndCinematic()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07111F))
            .testTag("lazuli569_viewer_root")
    ) {
        val containerWidthDp = maxWidth.value
        val containerHeightDp = maxHeight.value
        val isLandscape = containerWidthDp > containerHeightDp
        val estimatedLandscapeWidthDp = maxOf(containerWidthDp, containerHeightDp)
        val canShowTwoPageHere = containerWidthDp >= MushafSpreadLayoutHelper.MIN_WIDTH_FOR_TWO_PAGE_DP
        val effectiveTwoPageSpread = !isVerticalScroll && MushafSpreadLayoutHelper.shouldShowTwoPageSpread(
            layoutMode = activeLayoutMode,
            isLandscape = isLandscape,
            isCinematicMode = isCinematicMode,
            availableWidthDp = containerWidthDp
        )
        val activeSpreadIndex = remember(currentPage, totalPages) {
            MushafSpreadLayoutHelper.spreadIndexForPage(currentPage, totalPages)
        }
        val activeSpread = spreads.getOrElse(activeSpreadIndex) {
            MushafSpreadLayoutHelper.buildSpreads(1).first()
        }

        // Sync user swipes from the currently active pager only
        LaunchedEffect(pagerState, spreadPagerState, effectiveTwoPageSpread, isVerticalScroll, hasInitializedLastPosition) {
            if (!hasInitializedLastPosition || isVerticalScroll) return@LaunchedEffect
            if (effectiveTwoPageSpread) {
                snapshotFlow { spreadPagerState.currentPage }
                    .distinctUntilChanged()
                    .collect { spreadIdx ->
                        if (isProgrammaticScroll) return@collect
                        val newPage = MushafSpreadLayoutHelper.primaryPageForSpread(spreadIdx, totalPages)
                        if (!activeSpread.contains(newPage) && newPage != currentPage) {
                            currentPage = newPage
                        } else if (spreadIdx != activeSpreadIndex) {
                            currentPage = newPage
                        }
                    }
            } else {
                snapshotFlow { pagerState.currentPage }
                    .distinctUntilChanged()
                    .collect { pageIdx ->
                        if (isProgrammaticScroll) return@collect
                        val newPage = (pageIdx + 1).coerceIn(1, totalPages)
                        if (newPage != currentPage) {
                            currentPage = newPage
                        }
                    }
            }
        }

        // Bounded adjacent page preloading for smooth single & two-page spread navigation
        LaunchedEffect(currentPage, effectiveTwoPageSpread, hasInitializedLastPosition) {
            if (!hasInitializedLastPosition) return@LaunchedEffect
            val pagesToPreload = MushafSpreadLayoutHelper.adjacentPagesToPreload(
                currentSpread = activeSpread,
                totalPages = totalPages,
                twoPageSpread = effectiveTwoPageSpread
            )
            pdfRenderer.preloadPages(pagesToPreload, targetWidthPx = if (effectiveTwoPageSpread) 1080 else 1080)
        }

        val headerPageLabel = if (effectiveTwoPageSpread && activeSpread.leftPage != null) {
            "ص ${ArabicTextUtils.toArabicDigits(activeSpread.rightPage)}-${ArabicTextUtils.toArabicDigits(activeSpread.leftPage!!)}/${ArabicTextUtils.toArabicDigits(totalPages)}"
        } else {
            "ص ${ArabicTextUtils.toArabicDigits(currentPage)}/${ArabicTextUtils.toArabicDigits(totalPages)}"
        }

        val handleTransform: (Float, Offset, Float, Float) -> Unit = { zoomChange, panChange, contentW, contentH ->
            val nextScale = MushafSpreadLayoutHelper.clampZoom(zoomScale, zoomChange)
            zoomScale = nextScale
            panOffset = MushafSpreadLayoutHelper.clampPanOffset(
                candidate = panOffset + panChange,
                zoomScale = nextScale,
                contentWidthPx = contentW,
                contentHeightPx = contentH
            )
        }

        val handleDoubleTapZoom: () -> Unit = {
            if (zoomScale > 1.05f) {
                zoomScale = 1f
                panOffset = Offset.Zero
            } else {
                zoomScale = 2.0f
            }
        }

        val handleSingleTap: () -> Unit = {
            if (isFullScreen) {
                controlsVisibleInFullScreen = !controlsVisibleInFullScreen
            } else {
                enterFullScreen()
            }
        }

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top Toolbar + Display Controls Strip (hidden in Full Screen & Cinematic Modes)
            AnimatedVisibility(visible = !isFullScreen) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        color = lazuliHeaderColor,
                        border = BorderStroke(0.7.dp, lazuliBorderGold.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = onBackToMushafs,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("lazuli569_back_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = "العودة إلى المصاحف",
                                        tint = SoftGold
                                    )
                                }

                                Surface(
                                    modifier = Modifier
                                        .weight(1f, fill = false)
                                        .clickable { showJumpSheet = true }
                                        .testTag("lazuli569_page_jumper_pill"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFF133B6E),
                                    border = BorderStroke(0.9.dp, lazuliBorderGold.copy(alpha = 0.65f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "سورة ${currentSurahEntry.arabicName}",
                                            style = quranTextStyle(
                                                fontFamily = CalligraphyFontFamily,
                                                fontSize = 14.sp,
                                                lineHeight = 20.sp,
                                                color = Color.White
                                            ),
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "$headerPageLabel • ج ${ArabicTextUtils.toArabicDigits(currentJuz)}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 10.sp,
                                                    letterSpacing = 0.sp
                                                ),
                                                color = SoftGold,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { showTajweedLegendDialog = true },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(48.dp)
                                        .testTag("lazuli569_tajweed_guide_btn")
                                ) {
                                    Image(
                                        painter = androidx.compose.ui.res.painterResource(id = com.husseinshaaban.rafiqquran.R.drawable.ic_tajweed_guide),
                                        contentDescription = "دليل ألوان أحكام التجويد",
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { showSearchSheet = true },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(48.dp)
                                        .testTag("lazuli569_search_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = "البحث في المصحف",
                                        tint = SoftGold
                                    )
                                }
                                val isPageBookmarked = currentPageBookmarks.isNotEmpty()
                                val bookmarkIconScale by animateFloatAsState(
                                    targetValue = if (showSavedFeedback) 1.18f else 1f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    ),
                                    label = "lazuli_save_icon_scale"
                                )
                                val bookmarkIconTint by animateColorAsState(
                                    targetValue = when {
                                        showSavedFeedback -> Color(0xFF4ADE80)
                                        isPageBookmarked -> AntiqueGold
                                        else -> Color.White
                                    },
                                    animationSpec = tween(durationMillis = 220),
                                    label = "lazuli_save_icon_tint"
                                )
                                Surface(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .combinedClickable(
                                            onClick = {
                                                val range = Lazuli569MushafPageMap.getAyahRangeForPage(currentPage)
                                                val primarySurah = Lazuli569MushafPageMap.getPrimarySurahForPage(currentPage)
                                                val surahName = Lazuli569MushafPageMap.getSurahEntry(primarySurah).arabicName
                                                val existingPageBm = currentPageBookmarks.firstOrNull { it.pageLevel }
                                                ioFlushScope.launch {
                                                    dataStore.saveLastPosition(
                                                        pageNumber = currentPage,
                                                        surahNumber = primarySurah,
                                                        ayahNumber = range.first.ayahNumber
                                                    )
                                                    dataStore.saveOrUpdateBookmark(
                                                        pageNumber = currentPage,
                                                        surahNumber = existingPageBm?.surahNumber ?: primarySurah,
                                                        surahName = existingPageBm?.surahName ?: surahName,
                                                        ayahNumber = existingPageBm?.ayahNumber ?: range.first.ayahNumber,
                                                        colorTag = existingPageBm?.colorTag ?: BookmarkColorTag.BLUE,
                                                        note = existingPageBm?.note.orEmpty(),
                                                        pageLevel = true,
                                                        existingId = existingPageBm?.id
                                                    )
                                                }
                                                viewModel.updatePluginReadingSession(
                                                    surahNumber = primarySurah,
                                                    surahName = surahName,
                                                    ayahNumber = range.first.ayahNumber,
                                                    pageNumber = currentPage,
                                                    juzNumber = currentJuz,
                                                    debounce = false,
                                                    forceLogSave = true
                                                )
                                                saveConfirmNonce++
                                            },
                                            onLongClick = {
                                                editingBookmark = currentPageBookmarks.firstOrNull { it.pageLevel }
                                                bookmarkSheetOpen = true
                                            }
                                        )
                                        .testTag("lazuli569_bookmark_page_btn"),
                                    color = Color.Transparent,
                                    shape = CircleShape
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = when {
                                                showSavedFeedback -> Icons.Filled.BookmarkAdded
                                                isPageBookmarked -> Icons.Filled.Bookmark
                                                else -> Icons.Outlined.BookmarkBorder
                                            },
                                            contentDescription = "حفظ موضع القراءة والصفحة الحالية",
                                            tint = bookmarkIconTint,
                                            modifier = Modifier.graphicsLayer {
                                                scaleX = bookmarkIconScale
                                                scaleY = bookmarkIconScale
                                            }
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { showBookmarksSheet = true },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(48.dp)
                                        .testTag("lazuli569_bookmarks_list_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Bookmarks,
                                        contentDescription = "قائمة إشارات المصحف",
                                        tint = Color.White
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        scope.launch { dataStore.setVerticalScroll(!isVerticalScroll) }
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(48.dp)
                                        .testTag("lazuli569_scroll_mode_btn")
                                ) {
                                    Icon(
                                        imageVector = if (isVerticalScroll) Icons.Filled.ViewCarousel else Icons.Filled.SwapVert,
                                        contentDescription = if (isVerticalScroll) "التمرير الأفقي" else "التمرير العمودي",
                                        tint = SoftGold
                                    )
                                }
                            }
                        }
                    }

                    MushafDisplayToolbarStrip(
                        isLandscape = isLandscape,
                        orientationMode = activeOrientationMode,
                        effectiveTwoPageSpread = effectiveTwoPageSpread,
                        preferredLayoutMode = activeLayoutMode,
                        isFullScreen = isFullScreen,
                        isCinematicMode = isCinematicMode,
                        zoomScale = zoomScale,
                        canShowTwoPageHere = canShowTwoPageHere,
                        onToggleOrientation = {
                            val next = MushafSpreadLayoutHelper.resolveNextOrientationToggle(isLandscape)
                            setOrientationMode(next)
                        },
                        onToggleSpreadLayout = {
                            val next = if (activeLayoutMode == MushafPageLayoutMode.TWO_PAGE_SPREAD) {
                                MushafPageLayoutMode.SINGLE_PAGE
                            } else {
                                MushafPageLayoutMode.TWO_PAGE_SPREAD
                            }
                            setLayoutMode(next)
                            if (isVerticalScroll && next == MushafPageLayoutMode.TWO_PAGE_SPREAD) {
                                scope.launch { dataStore.setVerticalScroll(false) }
                            }
                        },
                        onToggleFullScreen = {
                            if (isFullScreen) exitFullScreenAndCinematic() else enterFullScreen()
                        },
                        onToggleCinematicMode = {
                            setCinematicMode(!isCinematicMode, containerWidthDp, estimatedLandscapeWidthDp)
                        },
                        onResetZoom = {
                            zoomScale = 1f
                            panOffset = Offset.Zero
                        },
                        onOpenDisplaySettings = { showDisplaySettingsSheet = true }
                    )
                }
            }

            // Main PDF Canvas Area (RTL Mushaf reading flow)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color(0xFF07111F))
            ) {
                if (effectiveTwoPageSpread) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        HorizontalPager(
                            state = spreadPagerState,
                            userScrollEnabled = zoomScale <= 1.05f,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("lazuli569_spread_pager")
                        ) { spreadIndex ->
                            val spread = spreads[spreadIndex]
                            val isActive = spreadIndex == activeSpreadIndex
                            MushafTwoPageSpreadCard(
                                spread = spread,
                                pdfRenderer = pdfRenderer,
                                zoomScale = if (isActive) zoomScale else 1f,
                                panOffset = if (isActive) panOffset else Offset.Zero,
                                onDoubleTapZoom = handleDoubleTapZoom,
                                onSingleTap = handleSingleTap,
                                onTransform = handleTransform
                            )
                        }
                    }
                } else if (!isVerticalScroll) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        HorizontalPager(
                            state = pagerState,
                            userScrollEnabled = zoomScale <= 1.05f,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("lazuli569_horizontal_pager")
                        ) { pageIndex ->
                            val pageNum = pageIndex + 1
                            PdfPageCard(
                                pageNumber = pageNum,
                                pdfRenderer = pdfRenderer,
                                zoomScale = if (pageNum == currentPage) zoomScale else 1f,
                                panOffset = if (pageNum == currentPage) panOffset else Offset.Zero,
                                onDoubleTapZoom = handleDoubleTapZoom,
                                onSingleTap = handleSingleTap,
                                onTransform = handleTransform
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        state = verticalListState,
                        contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 68.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("lazuli569_vertical_list")
                    ) {
                        items(totalPages, key = { it }) { pageIndex ->
                            val pageNum = pageIndex + 1
                            PdfPageCard(
                                pageNumber = pageNum,
                                pdfRenderer = pdfRenderer,
                                zoomScale = if (pageNum == currentPage) zoomScale else 1f,
                                panOffset = if (pageNum == currentPage) panOffset else Offset.Zero,
                                onDoubleTapZoom = handleDoubleTapZoom,
                                onSingleTap = handleSingleTap,
                                onTransform = handleTransform
                            )
                        }
                    }
                }

                // Full Screen / Cinematic overlay controls (revealed on single tap)
                if (isFullScreen) {
                    MushafFullScreenFloatingControls(
                        visible = controlsVisibleInFullScreen,
                        pageLabel = headerPageLabel,
                        isLandscape = isLandscape,
                        effectiveTwoPageSpread = effectiveTwoPageSpread,
                        isCinematicMode = isCinematicMode,
                        zoomScale = zoomScale,
                        onExitFullScreen = { exitFullScreenAndCinematic() },
                        onToggleOrientation = {
                            val next = MushafSpreadLayoutHelper.resolveNextOrientationToggle(isLandscape)
                            setOrientationMode(next)
                        },
                        onToggleSpreadLayout = {
                            val next = if (activeLayoutMode == MushafPageLayoutMode.TWO_PAGE_SPREAD) {
                                MushafPageLayoutMode.SINGLE_PAGE
                            } else {
                                MushafPageLayoutMode.TWO_PAGE_SPREAD
                            }
                            setLayoutMode(next)
                        },
                        onToggleCinematicMode = {
                            setCinematicMode(!isCinematicMode, containerWidthDp, estimatedLandscapeWidthDp)
                        },
                        onResetZoom = {
                            zoomScale = 1f
                            panOffset = Offset.Zero
                        },
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (zoomScale > 1.05f) {
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .clickable {
                                        zoomScale = 1f
                                        panOffset = Offset.Zero
                                    }
                                    .testTag("lazuli569_fab_reset_zoom_btn"),
                                shape = RoundedCornerShape(24.dp),
                                color = lazuliHeaderColor.copy(alpha = 0.92f),
                                border = BorderStroke(0.9.dp, AntiqueGold)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.ZoomOut, contentDescription = "إعادة ضبط التكبير", tint = SoftGold, modifier = Modifier.size(18.dp))
                                    Text("${(zoomScale * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                            }
                        } else {
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable { zoomScale = 1.85f }
                                    .testTag("lazuli569_fab_zoom_in_btn"),
                                shape = CircleShape,
                                color = lazuliHeaderColor.copy(alpha = 0.85f),
                                border = BorderStroke(0.8.dp, AntiqueGold.copy(alpha = 0.6f))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.ZoomIn,
                                        contentDescription = "تكبير الصفحة",
                                        tint = SoftGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { enterFullScreen() }
                                .testTag("lazuli569_fab_fullscreen_btn"),
                            shape = CircleShape,
                            color = lazuliHeaderColor.copy(alpha = 0.85f),
                            border = BorderStroke(0.8.dp, AntiqueGold.copy(alpha = 0.6f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.CenterFocusStrong,
                                    contentDescription = "تفعيل وضع ملء الشاشة",
                                    tint = SoftGold,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                MushafReadingSidebarsOverlay(
                    metrics = lazuliMetrics,
                    palette = lazuliSidebarPalette,
                    isVisible = settings.showReadingSidebars && !isFullScreen && zoomScale <= 1.05f,
                    isExpanded = sidebarsExpanded,
                    isAutoScrolling = isAutoScrolling,
                    autoScrollSpeed = settings.autoScrollSpeed,
                    onToggleAutoScroll = {
                        isAutoScrolling = !isAutoScrolling
                        sidebarInteractionNonce++
                    },
                    onSpeedChange = { speed ->
                        viewModel.setAutoScrollSpeed(speed)
                        sidebarInteractionNonce++
                    },
                    onSeekFraction = { fraction ->
                        val targetPage = ReadingScopeProgressCalculator.targetPageForLazuli569Seek(
                            scope = settings.surahLoadMode,
                            fraction = fraction,
                            currentPage = currentPage
                        )
                        currentPage = targetPage.coerceIn(1, totalPages)
                        sidebarInteractionNonce++
                    },
                    onScopeChange = { mode ->
                        viewModel.setSurahLoadMode(mode)
                        sidebarInteractionNonce++
                    },
                    onInteraction = {
                        sidebarInteractionNonce++
                    },
                    onRevealSidebars = {
                        sidebarsExpanded = true
                        sidebarInteractionNonce++
                    }
                )
            }

            if (showTajweedLegendDialog) {
                com.example.tajweed.ui.TajweedColorLegendModal(
                    showTajweedColors = settings.showTajweed,
                    onToggleShowTajweedColors = viewModel::setShowTajweed,
                    onDismiss = { showTajweedLegendDialog = false }
                )
            }

            if (showDisplaySettingsSheet) {
                MushafDisplaySettingsSheet(
                    orientationMode = activeOrientationMode,
                    layoutMode = activeLayoutMode,
                    isFullScreen = isFullScreen,
                    isCinematicMode = isCinematicMode,
                    onOrientationModeChange = { setOrientationMode(it) },
                    onLayoutModeChange = { mode ->
                        setLayoutMode(mode)
                        if (isVerticalScroll && mode == MushafPageLayoutMode.TWO_PAGE_SPREAD) {
                            scope.launch { dataStore.setVerticalScroll(false) }
                        }
                    },
                    onFullScreenChange = { enabled ->
                        showDisplaySettingsSheet = false
                        if (enabled) enterFullScreen() else exitFullScreenAndCinematic()
                    },
                    onCinematicModeChange = { enabled ->
                        showDisplaySettingsSheet = false
                        setCinematicMode(enabled, containerWidthDp, estimatedLandscapeWidthDp)
                    },
                    onDismiss = { showDisplaySettingsSheet = false }
                )
            }

            // Bottom Recitation & Page Footer Bar (hidden in Full Screen & Cinematic Modes)
            AnimatedVisibility(visible = !isFullScreen) {
                Surface(
                    color = lazuliHeaderColor,
                    border = BorderStroke(0.7.dp, lazuliBorderGold.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val surahSummary = remember(currentSegments) {
                            currentSegments.joinToString(" • ") {
                                "${it.surahName} (${ArabicTextUtils.toArabicDigits(it.startAyah)}-${ArabicTextUtils.toArabicDigits(it.endAyah)})"
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = surahSummary,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "صفحة ${ArabicTextUtils.toArabicDigits(currentPage)} من ${ArabicTextUtils.toArabicDigits(totalPages)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftGold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val firstSegment = currentSegments.firstOrNull()
                            Button(
                                onClick = {
                                    if (currentSegments.size > 1) {
                                        showAyahRecitePicker = true
                                    } else if (firstSegment != null) {
                                        viewModel.playSurahAyah(firstSegment.surahNumber, firstSegment.startAyah)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AntiqueGold,
                                    contentColor = DarkGoldText
                                ),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .height(42.dp)
                                    .testTag("lazuli569_play_page_btn")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("تلاوة الصفحة", fontWeight = FontWeight.Bold)
                            }

                            if (audioState.isPlaying || audioState.isBuffering || audioState.currentPositionMs > 0) {
                                OutlinedButton(
                                    onClick = { viewModel.audioPlayer.togglePlayPause() },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(0.9.dp, SoftGold.copy(alpha = 0.7f)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .height(42.dp)
                                        .weight(1f)
                                        .testTag("lazuli569_audio_toggle_btn")
                                ) {
                                    Icon(
                                        imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = "تشغيل أو إيقاف التلاوة",
                                        tint = SoftGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = "${audioState.surahName} (${ArabicTextUtils.toArabicDigits(audioState.currentAyahNumber)})",
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                                IconButton(
                                    onClick = onOpenAudioPlayer,
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Icon(Icons.Filled.GraphicEq, contentDescription = "مشغل التلاوة", tint = SoftGold)
                                }
                            } else {
                                Spacer(Modifier.weight(1f))
                            }

                            FilterChip(
                                selected = followAudio,
                                onClick = {
                                    scope.launch { dataStore.setFollowAudioRecitation(!followAudio) }
                                },
                                modifier = Modifier.testTag("lazuli569_follow_audio_chip"),
                                label = {
                                    Text("تتبع التلاوة", style = MaterialTheme.typography.labelSmall)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF1A4F91),
                                    selectedLabelColor = SoftGold,
                                    labelColor = Color.White.copy(alpha = 0.78f)
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    // Quick Surah / Juz / Page Jumper Sheet
    if (showJumpSheet) {
        val jumpSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var jumpTab by remember { mutableIntStateOf(0) }
        var pageInput by remember(currentPage) { mutableStateOf(currentPage.toString()) }

        ModalBottomSheet(
            onDismissRequest = { showJumpSheet = false },
            sheetState = jumpSheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 580.dp)
            ) {
                Text(
                    text = "فهرس المصحف المذهّب (${ArabicTextUtils.toArabicDigits(totalPages)} صفحة)",
                    style = quranTextStyle(
                        fontFamily = CalligraphyFontFamily,
                        fontSize = 22.sp,
                        lineHeight = 38.sp,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = pageInput,
                        onValueChange = { if (it.length <= 3 && it.all(Char::isDigit)) pageInput = it },
                        label = { Text("انتقال لصفحة (١..٥٦٩)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("lazuli569_jump_page_input")
                    )
                    Button(
                        onClick = {
                            val target = pageInput.toIntOrNull()?.coerceIn(1, totalPages) ?: return@Button
                            currentPage = target
                            showJumpSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = DarkGoldText),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("lazuli569_jump_page_btn")
                    ) {
                        Text("انتقال", fontWeight = FontWeight.Bold)
                    }
                }

                TabRow(selectedTabIndex = jumpTab) {
                    Tab(selected = jumpTab == 0, onClick = { jumpTab = 0 }, text = { Text("السور (١١٤)") })
                    Tab(selected = jumpTab == 1, onClick = { jumpTab = 1 }, text = { Text("الأجزاء (٣٠)") })
                }

                if (jumpTab == 0) {
                    LazyColumn(
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(Lazuli569MushafPageMap.surahs, key = { it.number }) { surah ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        currentPage = surah.bannerStartPage
                                        showJumpSheet = false
                                    }
                                    .testTag("lazuli569_surah_item_${surah.number}"),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        AyahRosetteBadge(
                                            number = surah.number,
                                            accentColor = MaterialTheme.colorScheme.primary,
                                            textColor = MaterialTheme.colorScheme.onSurface
                                        )
                                        Column {
                                            Text(
                                                text = "سورة ${surah.arabicName}",
                                                fontFamily = CalligraphyFontFamily,
                                                fontSize = 18.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${ArabicTextUtils.toArabicDigits(surah.ayahCount)} آية • الجزء ${ArabicTextUtils.toArabicDigits(surah.juzNumber)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "ص ${ArabicTextUtils.toArabicDigits(surah.bannerStartPage)}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(Lazuli569MushafPageMap.ajza, key = { it.number }) { juz ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        currentPage = juz.startPage
                                        showJumpSheet = false
                                    }
                                    .testTag("lazuli569_juz_item_${juz.number}"),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        AyahRosetteBadge(
                                            number = juz.number,
                                            accentColor = MaterialTheme.colorScheme.primary,
                                            textColor = MaterialTheme.colorScheme.onSurface
                                        )
                                        Column {
                                            Text(juz.arabicTitle, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                text = "سورة ${juz.startSurahName} • آية ${ArabicTextUtils.toArabicDigits(juz.startAyah)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Text(
                                        text = "ص ${ArabicTextUtils.toArabicDigits(juz.startPage)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // In-Mushaf Search Sheet (connected to existing search engine + mapped to 569 pages)
    if (showSearchSheet) {
        val searchSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var localQuery by remember { mutableStateOf("") }
        var localResults by remember { mutableStateOf<List<SearchResultItem>>(emptyList()) }
        var isSearching by remember { mutableStateOf(false) }

        LaunchedEffect(localQuery) {
            if (localQuery.isBlank()) {
                localResults = emptyList()
                isSearching = false
            } else {
                isSearching = true
                delay(180L)
                localResults = onSearchVerses(localQuery)
                isSearching = false
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showSearchSheet = false },
            sheetState = searchSheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 560.dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "البحث في المصحف الشريف (٥٦٩ صفحة)",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedTextField(
                    value = localQuery,
                    onValueChange = { localQuery = it },
                    placeholder = { Text("ابحث عن آية أو كلمة أو اسم سورة...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (localQuery.isNotEmpty()) {
                            IconButton(onClick = { localQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "مسح")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("lazuli569_search_input")
                )

                if (isSearching) {
                    Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (localQuery.isBlank()) {
                    Text(
                        text = "اكتب كلمة أو اسم سورة للانتقال الفوري إلى صفحتها في هذا المصحف.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else if (localResults.isEmpty()) {
                    Text(
                        text = "لا توجد نتائج مطابقة للبحث.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(localResults) { res ->
                            val mappedPage = Lazuli569MushafPageMap.getPageForAyah(res.surahNumber, res.ayahNumber)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        currentPage = mappedPage
                                        showSearchSheet = false
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "سورة ${res.surahName} • آية ${ArabicTextUtils.toArabicDigits(res.ayahNumber)}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "ص ${ArabicTextUtils.toArabicDigits(mappedPage)}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = AntiqueGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = ArabicTextUtils.buildTajweedAnnotatedText(
                                            text = if (settings.showTashkeel) res.ayahText else ArabicTextUtils.stripTashkeel(res.ayahText),
                                            baseColor = MaterialTheme.colorScheme.onSurface,
                                            fontChoice = settings.arabicFont,
                                            searchQuery = localQuery,
                                            searchHighlightBg = AntiqueGold.copy(alpha = 0.28f),
                                            searchHighlightFg = MaterialTheme.colorScheme.primary,
                                            enableTajweed = settings.showTajweed
                                        ),
                                        style = com.example.ui.theme.quranTextStyle(
                                            fontFamily = com.example.ui.theme.QuranFontFamily,
                                            fontSize = 16.sp,
                                            lineHeight = 31.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        ),
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Choose Surah/Ayah on Multi-Surah Pages for Recitation
    if (showAyahRecitePicker) {
        val pickerSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showAyahRecitePicker = false },
            sheetState = pickerSheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "اختر السورة للتلاوة من صفحة ${ArabicTextUtils.toArabicDigits(currentPage)}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                currentSegments.forEach { seg ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showAyahRecitePicker = false
                                viewModel.playSurahAyah(seg.surahNumber, seg.startAyah)
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("سورة ${seg.surahName}", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "من الآية ${ArabicTextUtils.toArabicDigits(seg.startAyah)} إلى ${ArabicTextUtils.toArabicDigits(seg.endAyah)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(Icons.Filled.PlayArrow, contentDescription = "تشغيل", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // Bookmark Editor Sheet for Current Page / Ayah
    if (bookmarkSheetOpen) {
        val editing = editingBookmark
        val firstSeg = currentSegments.firstOrNull()
        val targetSurah = editing?.surahNumber ?: firstSeg?.surahNumber ?: currentPrimarySurah
        val targetSurahName = editing?.surahName ?: Lazuli569MushafPageMap.getSurahEntry(targetSurah).arabicName
        val targetAyah = editing?.ayahNumber ?: firstSeg?.startAyah ?: 1
        val targetPage = editing?.pageNumber ?: currentPage
        BookmarkEditorBottomSheet(
            surahNumber = targetSurah,
            surahName = targetSurahName,
            ayahNumber = targetAyah,
            pageNumber = targetPage,
            ayahText = "المصحف المذهّب (٥٦٩ صفحة) • صفحة ${ArabicTextUtils.toArabicDigits(targetPage)}",
            initialColorTag = editing?.colorTag ?: BookmarkColorTag.BLUE,
            initialNote = editing?.note.orEmpty(),
            initialPageLevel = editing?.pageLevel ?: true,
            existingBookmarkId = editing?.id,
            onDismiss = {
                bookmarkSheetOpen = false
                editingBookmark = null
            },
            onSave = { colorTag, note, pageLevel ->
                scope.launch {
                    dataStore.saveOrUpdateBookmark(
                        pageNumber = targetPage,
                        surahNumber = targetSurah,
                        surahName = targetSurahName,
                        ayahNumber = targetAyah,
                        colorTag = colorTag,
                        note = note,
                        pageLevel = pageLevel,
                        existingId = editing?.id
                    )
                }
                bookmarkSheetOpen = false
                editingBookmark = null
            }
        )
    }

    // Bookmarks List Sheet for this Mushaf
    if (showBookmarksSheet) {
        val bookmarksSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showBookmarksSheet = false },
            sheetState = bookmarksSheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 540.dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "إشارات المصحف المذهّب (${ArabicTextUtils.toArabicDigits(bookmarks.size)})",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(
                        onClick = {
                            showBookmarksSheet = false
                            onOpenBookmarks()
                        }
                    ) {
                        Text("كل الإشارات")
                    }
                }

                if (bookmarks.isEmpty()) {
                    Text(
                        text = "لا توجد إشارات محفوظة في هذا المصحف بعد. اضغط على أيقونة الإشارة بالأعلى لحفظ الصفحة الحالية.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 18.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(bookmarks, key = { it.id }) { item ->
                            val tagColor = Color(item.colorTag.colorHex)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        currentPage = item.pageNumber
                                        showBookmarksSheet = false
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(0.9.dp, tagColor.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = "ص ${ArabicTextUtils.toArabicDigits(item.pageNumber)} • سورة ${item.surahName}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (item.note.isNotBlank()) {
                                            Text(
                                                text = item.note,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        Text(
                                            text = "${item.colorTag.shortLabel} • ${ArabicTextUtils.formatGregorianArabicDate(item.updatedAtMillis)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = tagColor
                                        )
                                    }
                                    Row {
                                        IconButton(
                                            onClick = {
                                                editingBookmark = item
                                                showBookmarksSheet = false
                                                bookmarkSheetOpen = true
                                            },
                                            modifier = Modifier.size(42.dp)
                                        ) {
                                            Icon(Icons.Filled.Edit, contentDescription = "تعديل الإشارة")
                                        }
                                        IconButton(
                                            onClick = {
                                                scope.launch { dataStore.deleteBookmark(item.id) }
                                            },
                                            modifier = Modifier.size(42.dp)
                                        ) {
                                            Icon(
                                                Icons.Filled.DeleteOutline,
                                                contentDescription = "حذف الإشارة",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
