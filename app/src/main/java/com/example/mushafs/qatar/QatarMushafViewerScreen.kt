package com.example.mushafs.qatar

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ImageNotSupported
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import coil.imageLoader
import coil.request.ImageRequest
import com.example.data.local.QuranCatalog
import com.example.data.model.BookmarkColorTag
import com.example.mushafs.core.LocalMushafFullScreenController
import com.example.mushafs.core.MushafSpreadLayoutHelper
import com.example.ui.theme.CalligraphyFontFamily
import com.example.util.ArabicTextUtils
import kotlinx.coroutines.launch

/**
 * Calm, luxurious Islamic reading viewer for مصحف قطر المصوّر.
 * - Strictly displays authentic uploaded original page images (ZERO fake/AI/substituted pages!)
 * - Supports Portrait & Landscape (facing RTL two-page spreads on wide/landscape screens)
 * - Pinch-to-Zoom, Double-Tap Zoom, Single-Tap toggle controls, Night Reading Mode
 * - Coil lazy loading + smart caching + next-page prefetching
 * - Auto-saves reading position & supports multiple local bookmarks
 */
@Composable
fun QatarMushafViewerScreen(
    initialPage: Int? = null,
    initialSurah: Int? = null,
    onBackToMushafs: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember(context) { QatarMushafRepository(context) }
    val setFullScreen = LocalMushafFullScreenController.current

    DisposableEffect(Unit) {
        setFullScreen(true)
        onDispose { setFullScreen(false) }
    }

    var metadata by remember { mutableStateOf(QatarMushafRuntimeState.ensureLoaded(context)) }
    val nightMode by repo.nightMode.collectAsStateWithLifecycle(initialValue = false)
    val lastPosition by repo.lastPosition.collectAsStateWithLifecycle(initialValue = null)
    val bookmarks by repo.bookmarks.collectAsStateWithLifecycle(initialValue = emptyList())

    var showControls by remember { mutableStateOf(true) }
    var showIndexSheet by remember { mutableStateOf(false) }
    var showBookmarksSheet by remember { mutableStateOf(false) }
    var showGoToPageDialog by remember { mutableStateOf(false) }
    var showAdminPanel by remember { mutableStateOf(false) }
    var adminPreviewMode by remember { mutableStateOf(false) }

    val totalPages = when {
        metadata.expectedPageCount > 0 -> metadata.expectedPageCount
        metadata.pages.isNotEmpty() -> metadata.pages.maxOf { it.pageNumber }
        else -> 0
    }
    val canRead = (metadata.publishState == QatarPublishState.PUBLISHED || adminPreviewMode) &&
        metadata.pages.isNotEmpty() && totalPages > 0

    val bgColor = if (nightMode) QatarMushafColors.NightCanvas else QatarMushafColors.WarmIvory
    val surfaceColor = if (nightMode) QatarMushafColors.NightSurface else QatarMushafColors.DeepEmerald

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .testTag("qatar_mushaf_viewer_root")
    ) {
        if (!canRead) {
            QatarUnpublishedEmptyState(
                metadata = metadata,
                onBack = onBackToMushafs,
                onOpenAdmin = { showAdminPanel = true },
                onEnterAdminPreview = { adminPreviewMode = true }
            )
        } else {
            val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE ||
                LocalConfiguration.current.screenWidthDp >= 720
            val spreads = remember(totalPages) {
                MushafSpreadLayoutHelper.buildSpreads(totalPages)
            }
            val startPage = remember(initialPage, initialSurah, lastPosition, totalPages) {
                when {
                    initialPage != null -> initialPage.coerceIn(1, totalPages)
                    initialSurah != null -> QatarMushafPageMap.getSurahStartPage(initialSurah).coerceIn(1, totalPages)
                    lastPosition != null -> lastPosition!!.pageNumber.coerceIn(1, totalPages)
                    else -> 1
                }
            }

            if (isLandscape && totalPages >= 2) {
                val initialSpreadIdx = spreads.indexOfFirst { it.contains(startPage) }.coerceAtLeast(0)
                val pagerState = rememberPagerState(initialPage = initialSpreadIdx, pageCount = { spreads.size })
                val currentSpread = spreads[pagerState.currentPage]
                val currentPageNum = currentSpread.rightPage

                LaunchedEffect(currentPageNum) {
                    val sNum = QatarMushafPageMap.getPrimarySurahForPage(currentPageNum)
                    val sInfo = QuranCatalog.getSurah(sNum)
                    val juz = QatarMushafPageMap.getJuzForPage(currentPageNum)
                    repo.saveLastPosition(currentPageNum, sNum, sInfo.arabicName, 1, juz)
                    // Prefetch adjacent pages into Coil cache for zero blank flashes
                    listOf(currentPageNum + 1, currentPageNum + 2, currentPageNum - 1).forEach { p ->
                        if (p in 1..totalPages) {
                            repo.getPageFileForNumber(p, metadata)?.let { f ->
                                context.imageLoader.enqueue(ImageRequest.Builder(context).data(f).build())
                            }
                        }
                    }
                }

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { spreadIdx ->
                        val spread = spreads[spreadIdx]
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            QatarZoomablePageSurface(
                                pageNumber = spread.rightPage,
                                metadata = metadata,
                                repo = repo,
                                nightMode = nightMode,
                                onToggleControls = { showControls = !showControls },
                                modifier = Modifier.weight(1f).fillMaxHeight()
                            )
                            if (spread.leftPage != null) {
                                QatarZoomablePageSurface(
                                    pageNumber = spread.leftPage,
                                    metadata = metadata,
                                    repo = repo,
                                    nightMode = nightMode,
                                    onToggleControls = { showControls = !showControls },
                                    modifier = Modifier.weight(1f).fillMaxHeight()
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                QatarReaderControlsOverlay(
                    visible = showControls,
                    currentPage = currentPageNum,
                    totalPages = totalPages,
                    nightMode = nightMode,
                    isBookmarked = bookmarks.any { it.pageNumber == currentPageNum },
                    lastSavedPage = lastPosition?.pageNumber,
                    surfaceColor = surfaceColor,
                    isAdminPreview = adminPreviewMode && metadata.publishState != QatarPublishState.PUBLISHED,
                    onBack = onBackToMushafs,
                    onToggleNightMode = { scope.launch { repo.setNightMode(!nightMode) } },
                    onToggleBookmark = {
                        val existing = bookmarks.firstOrNull { it.pageNumber == currentPageNum }
                        scope.launch {
                            if (existing != null) {
                                repo.deleteBookmark(existing.id)
                            } else {
                                val sNum = QatarMushafPageMap.getPrimarySurahForPage(currentPageNum)
                                repo.saveOrUpdateBookmark(
                                    pageNumber = currentPageNum,
                                    surahNumber = sNum,
                                    surahName = QuranCatalog.getSurah(sNum).arabicName,
                                    ayahNumber = 1,
                                    colorTag = BookmarkColorTag.YELLOW,
                                    note = "",
                                    pageLevel = true
                                )
                            }
                        }
                    },
                    onOpenBookmarks = { showBookmarksSheet = true },
                    onOpenIndex = { showIndexSheet = true },
                    onOpenGoToPage = { showGoToPageDialog = true },
                    onOpenAdmin = { showAdminPanel = true },
                    onScrubToPage = { p ->
                        val targetSpread = spreads.indexOfFirst { it.contains(p) }.coerceAtLeast(0)
                        scope.launch { pagerState.scrollToPage(targetSpread) }
                    },
                    onExitPreview = { adminPreviewMode = false }
                )

                if (showIndexSheet) {
                    QatarIndexSheet(
                        indexData = metadata.indexData,
                        maxPage = totalPages,
                        onJumpToPage = { p ->
                            val idx = spreads.indexOfFirst { it.contains(p) }.coerceAtLeast(0)
                            scope.launch { pagerState.scrollToPage(idx) }
                        },
                        onDismiss = { showIndexSheet = false }
                    )
                }
                if (showGoToPageDialog) {
                    QatarGoToPageDialog(
                        maxPage = totalPages,
                        onJump = { p ->
                            val idx = spreads.indexOfFirst { it.contains(p) }.coerceAtLeast(0)
                            scope.launch { pagerState.scrollToPage(idx) }
                        },
                        onDismiss = { showGoToPageDialog = false }
                    )
                }
                if (showBookmarksSheet) {
                    QatarBookmarksSheet(
                        currentPage = currentPageNum,
                        bookmarks = bookmarks,
                        onAddBookmark = { note ->
                            val sNum = QatarMushafPageMap.getPrimarySurahForPage(currentPageNum)
                            scope.launch {
                                repo.saveOrUpdateBookmark(
                                    currentPageNum, sNum, QuranCatalog.getSurah(sNum).arabicName,
                                    1, BookmarkColorTag.YELLOW, note, true
                                )
                            }
                        },
                        onJumpToPage = { p ->
                            val idx = spreads.indexOfFirst { it.contains(p) }.coerceAtLeast(0)
                            scope.launch { pagerState.scrollToPage(idx) }
                        },
                        onDeleteBookmark = { id -> scope.launch { repo.deleteBookmark(id) } },
                        onDismiss = { showBookmarksSheet = false }
                    )
                }
            } else {
                // Portrait Single-Page RTL Pager
                val pagerState = rememberPagerState(
                    initialPage = (startPage - 1).coerceIn(0, (totalPages - 1).coerceAtLeast(0)),
                    pageCount = { totalPages }
                )
                val currentPageNum = pagerState.currentPage + 1

                LaunchedEffect(currentPageNum) {
                    val sNum = QatarMushafPageMap.getPrimarySurahForPage(currentPageNum)
                    val sInfo = QuranCatalog.getSurah(sNum)
                    val juz = QatarMushafPageMap.getJuzForPage(currentPageNum)
                    repo.saveLastPosition(currentPageNum, sNum, sInfo.arabicName, 1, juz)
                    listOf(currentPageNum + 1, currentPageNum - 1).forEach { p ->
                        if (p in 1..totalPages) {
                            repo.getPageFileForNumber(p, metadata)?.let { f ->
                                context.imageLoader.enqueue(ImageRequest.Builder(context).data(f).build())
                            }
                        }
                    }
                }

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("qatar_mushaf_pager")
                    ) { idx ->
                        QatarZoomablePageSurface(
                            pageNumber = idx + 1,
                            metadata = metadata,
                            repo = repo,
                            nightMode = nightMode,
                            onToggleControls = { showControls = !showControls },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                QatarReaderControlsOverlay(
                    visible = showControls,
                    currentPage = currentPageNum,
                    totalPages = totalPages,
                    nightMode = nightMode,
                    isBookmarked = bookmarks.any { it.pageNumber == currentPageNum },
                    lastSavedPage = lastPosition?.pageNumber,
                    surfaceColor = surfaceColor,
                    isAdminPreview = adminPreviewMode && metadata.publishState != QatarPublishState.PUBLISHED,
                    onBack = onBackToMushafs,
                    onToggleNightMode = { scope.launch { repo.setNightMode(!nightMode) } },
                    onToggleBookmark = {
                        val existing = bookmarks.firstOrNull { it.pageNumber == currentPageNum }
                        scope.launch {
                            if (existing != null) {
                                repo.deleteBookmark(existing.id)
                            } else {
                                val sNum = QatarMushafPageMap.getPrimarySurahForPage(currentPageNum)
                                repo.saveOrUpdateBookmark(
                                    currentPageNum, sNum, QuranCatalog.getSurah(sNum).arabicName,
                                    1, BookmarkColorTag.YELLOW, "", true
                                )
                            }
                        }
                    },
                    onOpenBookmarks = { showBookmarksSheet = true },
                    onOpenIndex = { showIndexSheet = true },
                    onOpenGoToPage = { showGoToPageDialog = true },
                    onOpenAdmin = { showAdminPanel = true },
                    onScrubToPage = { p -> scope.launch { pagerState.scrollToPage((p - 1).coerceIn(0, totalPages - 1)) } },
                    onExitPreview = { adminPreviewMode = false }
                )

                if (showIndexSheet) {
                    QatarIndexSheet(
                        indexData = metadata.indexData,
                        maxPage = totalPages,
                        onJumpToPage = { p -> scope.launch { pagerState.scrollToPage((p - 1).coerceIn(0, totalPages - 1)) } },
                        onDismiss = { showIndexSheet = false }
                    )
                }
                if (showGoToPageDialog) {
                    QatarGoToPageDialog(
                        maxPage = totalPages,
                        onJump = { p -> scope.launch { pagerState.scrollToPage((p - 1).coerceIn(0, totalPages - 1)) } },
                        onDismiss = { showGoToPageDialog = false }
                    )
                }
                if (showBookmarksSheet) {
                    QatarBookmarksSheet(
                        currentPage = currentPageNum,
                        bookmarks = bookmarks,
                        onAddBookmark = { note ->
                            val sNum = QatarMushafPageMap.getPrimarySurahForPage(currentPageNum)
                            scope.launch {
                                repo.saveOrUpdateBookmark(
                                    currentPageNum, sNum, QuranCatalog.getSurah(sNum).arabicName,
                                    1, BookmarkColorTag.YELLOW, note, true
                                )
                            }
                        },
                        onJumpToPage = { p -> scope.launch { pagerState.scrollToPage((p - 1).coerceIn(0, totalPages - 1)) } },
                        onDeleteBookmark = { id -> scope.launch { repo.deleteBookmark(id) } },
                        onDismiss = { showBookmarksSheet = false }
                    )
                }
            }
        }
    }

    if (showAdminPanel) {
        QatarMushafAdminDialog(
            repo = repo,
            metadata = metadata,
            onMetadataChanged = { updated -> metadata = updated },
            onPreviewReader = {
                adminPreviewMode = true
                showAdminPanel = false
            },
            onDismiss = { showAdminPanel = false }
        )
    }
}

@Composable
private fun QatarZoomablePageSurface(
    pageNumber: Int,
    metadata: QatarMushafMetadata,
    repo: QatarMushafRepository,
    nightMode: Boolean,
    onToggleControls: () -> Unit,
    modifier: Modifier = Modifier
) {
    val file = remember(pageNumber, metadata.pages, metadata.lastUpdatedMillis) {
        repo.getPageFileForNumber(pageNumber, metadata)
    }
    var scale by remember(pageNumber) { mutableFloatStateOf(1f) }
    var offset by remember(pageNumber) { mutableStateOf(Offset.Zero) }

    // Gentle eye-comfort sepia/dim filter for night reading without inverting/blurring calligraphy
    val nightFilter = remember(nightMode) {
        if (nightMode) {
            ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        -0.88f, 0f, 0f, 0f, 238f,
                        0f, -0.88f, 0f, 0f, 232f,
                        0f, 0f, -0.82f, 0f, 214f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
        } else {
            null
        }
    }

    Box(
        modifier = modifier
            .pointerInput(pageNumber) {
                detectTapGestures(
                    onTap = { onToggleControls() },
                    onDoubleTap = {
                        if (scale > 1.2f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            scale = 2.25f
                        }
                    }
                )
            }
            .pointerInput(pageNumber) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val next = (scale * zoom).coerceIn(1f, 3.5f)
                    if (next > 1.02f) {
                        scale = next
                        offset = Offset(
                            x = (offset.x + pan.x).coerceIn(-1200f, 1200f),
                            y = (offset.y + pan.y).coerceIn(-1500f, 1500f)
                        )
                    } else {
                        scale = 1f
                        offset = Offset.Zero
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (file == null) {
            // Strictly NEVER substitute a different page when a page is missing!
            Surface(
                modifier = Modifier.padding(24.dp),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, QatarMushafColors.QuietGold.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.ImageNotSupported, contentDescription = null, tint = QatarMushafColors.QuietGold, modifier = Modifier.size(40.dp))
                    Text(
                        text = "صورة الصفحة ${ArabicTextUtils.toArabicDigits(pageNumber)} غير متوفرة",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "حرصاً على سلامة الترتيب القرآني، لا يتم عرض صفحة بديلة. يرجى رفع صورة الصفحة من لوحة المشرف.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            SubcomposeAsyncImage(
                model = file,
                contentDescription = "صفحة ${ArabicTextUtils.toArabicDigits(pageNumber)} من مصحف قطر",
                contentScale = ContentScale.Fit,
                colorFilter = nightFilter,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y
                    ),
                error = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.ImageNotSupported, contentDescription = null, tint = QatarMushafColors.MutedError)
                        Text("تعذر فتح صورة الصفحة ${ArabicTextUtils.toArabicDigits(pageNumber)}")
                    }
                }
            )
        }
    }
}

@Composable
private fun QatarReaderControlsOverlay(
    visible: Boolean,
    currentPage: Int,
    totalPages: Int,
    nightMode: Boolean,
    isBookmarked: Boolean,
    lastSavedPage: Int?,
    surfaceColor: Color,
    isAdminPreview: Boolean,
    onBack: () -> Unit,
    onToggleNightMode: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenIndex: () -> Unit,
    onOpenGoToPage: () -> Unit,
    onOpenAdmin: () -> Unit,
    onScrubToPage: (Int) -> Unit,
    onExitPreview: () -> Unit
) {
    val surahNum = QatarMushafPageMap.getPrimarySurahForPage(currentPage)
    val surahName = QuranCatalog.getSurah(surahNum).arabicName
    val juzNum = QatarMushafPageMap.getJuzForPage(currentPage)

    Box(modifier = Modifier.fillMaxSize()) {
        // Top Overlay Bar
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Surface(
                color = surfaceColor.copy(alpha = 0.94f),
                shadowElevation = 6.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth().statusBarsPadding()) {
                    if (isAdminPreview) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(QatarMushafColors.QuietGold)
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("معاينة المشرف (غير منشور للمستخدمين)", color = QatarMushafColors.DeepEmerald, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            OutlinedButton(onClick = onExitPreview, modifier = Modifier.height(36.dp)) {
                                Text("إنهاء المعاينة", color = QatarMushafColors.DeepEmerald, fontSize = 11.sp)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "رجوع", tint = QatarMushafColors.WarmIvory)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "مصحف قطر • سورة $surahName",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = QatarMushafColors.WarmIvory
                            )
                            Text(
                                text = "الجزء ${ArabicTextUtils.toArabicDigits(juzNum)} • ص ${ArabicTextUtils.toArabicDigits(currentPage)} من ${ArabicTextUtils.toArabicDigits(totalPages)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = QatarMushafColors.SoftGoldText
                            )
                        }
                        IconButton(onClick = onToggleNightMode) {
                            Icon(
                                imageVector = if (nightMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                contentDescription = if (nightMode) "الوضع النهاري" else "الوضع الليلي",
                                tint = QatarMushafColors.SoftGoldText
                            )
                        }
                        IconButton(onClick = onToggleBookmark) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = "إضافة علامة مرجعية",
                                tint = QatarMushafColors.QuietGold
                            )
                        }
                        IconButton(onClick = onOpenIndex) {
                            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = "فهرس السور والأجزاء", tint = QatarMushafColors.WarmIvory)
                        }
                        IconButton(onClick = onOpenAdmin, modifier = Modifier.testTag("qatar_open_admin_btn")) {
                            Icon(Icons.Filled.AdminPanelSettings, contentDescription = "لوحة المشرف", tint = QatarMushafColors.SoftGoldText)
                        }
                    }
                }
            }
        }

        // Bottom Scrubber & Navigation Bar
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                color = surfaceColor.copy(alpha = 0.94f),
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Slider(
                        value = currentPage.toFloat(),
                        onValueChange = { onScrubToPage(it.toInt()) },
                        valueRange = 1f..totalPages.coerceAtLeast(2).toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = QatarMushafColors.QuietGold,
                            activeTrackColor = QatarMushafColors.QuietGold,
                            inactiveTrackColor = QatarMushafColors.WarmIvory.copy(alpha = 0.25f)
                        )
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onOpenGoToPage) {
                            Icon(Icons.Filled.FormatListNumbered, contentDescription = "الانتقال إلى صفحة", tint = QatarMushafColors.WarmIvory)
                        }
                        IconButton(onClick = onOpenBookmarks) {
                            Icon(Icons.Filled.Bookmark, contentDescription = "قائمة العلامات", tint = QatarMushafColors.QuietGold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Filled.OfflinePin, contentDescription = null, tint = QatarMushafColors.SoftGoldText, modifier = Modifier.size(16.dp))
                            Text(
                                text = "محفوظ أوفلاين • ص ${ArabicTextUtils.toArabicDigits(currentPage)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = QatarMushafColors.SoftGoldText
                            )
                        }
                        if (lastSavedPage != null && lastSavedPage != currentPage) {
                            IconButton(onClick = { onScrubToPage(lastSavedPage) }) {
                                Icon(Icons.Filled.History, contentDescription = "العودة لآخر صفحة", tint = QatarMushafColors.QuietGold)
                            }
                        } else {
                            Spacer(Modifier.size(48.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QatarUnpublishedEmptyState(
    metadata: QatarMushafMetadata,
    onBack: () -> Unit,
    onOpenAdmin: () -> Unit,
    onEnterAdminPreview: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(QatarMushafColors.DeepEmerald)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("qatar_empty_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "رجوع", tint = QatarMushafColors.WarmIvory)
            }
            Text(
                text = "مصحف قطر المصوّر",
                fontFamily = CalligraphyFontFamily,
                fontSize = 24.sp,
                color = QatarMushafColors.QuietGold
            )
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = QatarMushafColors.EmeraldSurface,
            border = BorderStroke(1.2.dp, QatarMushafColors.QuietGold.copy(alpha = 0.65f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = QatarMushafColors.QuietGold,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = "بانتظار رفع صفحات مصحف قطر الأصلية",
                    style = MaterialTheme.typography.titleLarge,
                    color = QatarMushafColors.WarmIvory,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "حرصاً على قدسية القرآن الكريم ودقة النسخة المطبوعة، لا يستخدم التطبيق أي صور تجريبية أو مولدة بالذكاء الاصطناعي ولا يستبدل مصحف قطر بمصحف آخر.\n\nالمصحف حالياً في حالة: «${metadata.publishState.arabicLabel}» (${ArabicTextUtils.toArabicDigits(metadata.pages.size)} صفحة مرفوعة).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = QatarMushafColors.WarmIvory.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = onOpenAdmin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("qatar_empty_open_admin_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = QatarMushafColors.QuietGold,
                        contentColor = QatarMushafColors.DeepEmerald
                    )
                ) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("لوحة المشرف: رفع وإدارة الصفحات", fontWeight = FontWeight.Bold)
                }
                if (metadata.pages.isNotEmpty()) {
                    OutlinedButton(
                        onClick = onEnterAdminPreview,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        border = BorderStroke(1.dp, QatarMushafColors.QuietGold)
                    ) {
                        Text("معاينة الصفحات المرفوعة (${ArabicTextUtils.toArabicDigits(metadata.pages.size)})", color = QatarMushafColors.SoftGoldText)
                    }
                }
            }
        }

        Text(
            text = "نظام مستقل تماماً عن بقية المصاحف • يدعم PNG / JPG / WebP وملفات ZIP والمجلدات",
            style = MaterialTheme.typography.labelSmall,
            color = QatarMushafColors.SoftGoldText,
            textAlign = TextAlign.Center
        )
    }
}
