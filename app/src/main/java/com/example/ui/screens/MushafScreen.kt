package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.core.content.ContextCompat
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
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwipeUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Flag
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.audio.QuranWordSyncEngine
import com.example.data.audio.WordTimingRange
import com.example.data.firebase.AiUiState
import com.example.data.local.QuranCatalog
import com.example.data.model.AppSettings
import com.example.data.model.ArabicFontChoice
import com.example.data.model.ArabicFontWeightChoice
import com.example.data.model.Ayah
import com.example.data.model.BookmarkColorTag
import com.example.data.model.BookmarkType
import com.example.data.model.BrowseMode
import com.example.data.model.FavoriteAyah
import com.example.data.model.IslamicFrameStyle
import com.example.data.model.QuranTextAlign
import com.example.data.model.ReaderTheme
import com.example.data.model.RepeatMode
import com.example.data.model.SurahLoadMode
import com.example.ui.CloudUiState
import com.example.ui.QuranViewModel
import com.example.ui.components.AyahRosetteBadge
import com.example.ui.components.BookmarkEditorBottomSheet
import com.example.ui.components.IslamicOrnamentalFrame
import com.example.ui.components.MushafReadingSidebarsOverlay
import com.example.ui.components.OutlinedQuranText
import com.example.ui.components.QuickAyahActionSheet
import com.example.ui.components.SurahHeaderCartouche
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ArabicLineHeightStyle
import com.example.ui.theme.ArabicPlatformTextStyle
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.TafsirFontFamily
import com.example.ui.theme.quranTextStyle
import com.example.ui.theme.toComposeWeight
import com.example.ui.theme.toFontFamily
import com.example.ui.theme.toPalette
import com.example.util.ArabicTextUtils
import com.example.util.ReadingScopeProgressCalculator
import com.example.util.ShareCardHelper
import com.example.memorization.TasmeeAnnotatedTextBuilder
import com.example.memorization.TasmeeFloatingOverlay
import com.example.memorization.TasmeeMistakesDialog
import com.example.memorization.TasmeeQuickOptionsDialog
import com.example.memorization.TasmeeScope
import com.example.memorization.TasmeeScopeType
import com.example.memorization.TasmeeSessionMode
import com.example.memorization.TasmeeUiState
import com.example.memorization.TasmeeViewModel
import com.example.memorization.TasmeeWordToken
import com.example.radio.livetracking.LiveTrackingStatus
import com.example.radio.livetracking.LiveTrackingUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private data class BookmarkModalRequest(
    val ayah: Ayah,
    val existing: FavoriteAyah?,
    val pageLevel: Boolean
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun MushafScreen(
    viewModel: QuranViewModel,
    onOpenIndex: () -> Unit,
    onOpenAudioPlayer: () -> Unit,
    onOpenFullSettings: () -> Unit = {},
    onOpenTajweedGuide: () -> Unit = {},
    tasmeeViewModel: TasmeeViewModel? = null,
    autoStartTasmeeNonce: Int = 0,
    pendingTasmeeScope: TasmeeScope? = null,
    pendingTasmeeMode: TasmeeSessionMode? = null,
    onConsumePendingTasmee: () -> Unit = {},
    onOpenTasmeeHub: () -> Unit = {},
    liveTrackingState: LiveTrackingUiState? = null,
    onToggleLiveFollowMode: () -> Unit = {},
    onOpenRadioScreen: () -> Unit = {}
) {
    val context = LocalContext.current
    val view = LocalView.current

    val settings = LocalAppSettings.current
    val surahDetail by viewModel.currentSurahDetail.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoadingSurah.collectAsStateWithLifecycle()
    val targetAyah by viewModel.targetAyahHighlight.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val zenMode by viewModel.zenMode.collectAsStateWithLifecycle()
    val tadabburState by viewModel.tadabburState.collectAsStateWithLifecycle()
    val currentReadingAyah by viewModel.currentReadingAyah.collectAsStateWithLifecycle()
    val activeWird by viewModel.activeWirdBookmark.collectAsStateWithLifecycle()
    val favoritesState by viewModel.favoritesState.collectAsStateWithLifecycle()
    val activeEditionMap by viewModel.activeEditionTextMap.collectAsStateWithLifecycle()

    val readerTheme = settings.readerTheme
    val customBgColorArgb = settings.customBgColorArgb
    val arabicFont = settings.arabicFont
    val arabicFontWeight = settings.arabicFontWeight
    val frameStyle = settings.frameStyle
    val effectiveFrameStyle = if (settings.showDecorativeBg) frameStyle else IslamicFrameStyle.NONE
    val browseMode = settings.browseMode
    val fontSizeSp = settings.fontSizeSp
    val showTajweed = settings.showTajweed
    val showTranslation = settings.showTafsirUnderAyah
    val keepScreenOn = settings.keepScreenOn
    val effectiveTextAlign = when (settings.quranTextAlign) {
        QuranTextAlign.JUSTIFY -> TextAlign.Justify
        QuranTextAlign.CENTER -> TextAlign.Center
        QuranTextAlign.START -> TextAlign.Start
    }

    val favoritesList = remember(favoritesState) {
        (favoritesState as? CloudUiState.Success)?.data.orEmpty()
    }
    val bookmarksByAyah = remember(favoritesList) {
        favoritesList.filter { !it.pageLevel }.groupBy { "${it.surahNumber}_${it.ayahNumber}" }
    }
    val pageBookmarksByPage = remember(favoritesList) {
        favoritesList.filter { it.pageLevel }.associateBy { it.pageNumber.toInt() }
    }

    val palette = readerTheme.toPalette(
        customColorArgb = customBgColorArgb,
        isDarkMode = settings.isDarkMode,
        themePreset = settings.appThemePreset,
        textColorOverrideArgb = settings.quranTextColorArgb,
        selectionHighlightArgb = settings.selectionHighlightColorArgb
    )
    val activeFontFamily = arabicFont.toFontFamily()
    val activeFontWeight = if (settings.isQuranTextBold) {
        arabicFontWeight.toComposeWeight()
    } else {
        FontWeight.Normal
    }
    val letterOutlineColor = Color(settings.letterOutlineColorArgb)

    DisposableEffect(keepScreenOn) {
        view.keepScreenOn = keepScreenOn
        onDispose { view.keepScreenOn = false }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                viewModel.flushReadingProgressOnBackground()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.flushAndFinalizeReadingSessionOnExit()
        }
    }

    var selectedAyah by remember { mutableStateOf<Ayah?>(null) }
    var selectedAyahInitialTab by remember { mutableIntStateOf(0) }
    var quickMenuAyah by remember { mutableStateOf<Ayah?>(null) }
    var bookmarkModalRequest by remember { mutableStateOf<BookmarkModalRequest?>(null) }
    var showReaderSettings by remember { mutableStateOf(false) }
    var showTajweedLegendDialog by remember { mutableStateOf(false) }
    var saveConfirmNonce by remember { mutableIntStateOf(0) }
    var showSavedFeedback by remember { mutableStateOf(false) }
    var isPositioningInitialScroll by remember { mutableStateOf(false) }
    var isAutoScrolling by remember { mutableStateOf(false) }
    var isUserDraggingList by remember { mutableStateOf(false) }
    var sidebarsExpanded by remember { mutableStateOf(true) }
    var sidebarInteractionNonce by remember { mutableIntStateOf(0) }
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val pagerAyahCount = (surahDetail?.ayahs?.size ?: 1).coerceAtLeast(1)
    val pagerState = rememberPagerState(pageCount = { pagerAyahCount })

    val currentAnchorAyah = currentReadingAyah
        ?.takeIf { it.surahNumber == surahDetail?.info?.number }
        ?: surahDetail?.ayahs?.firstOrNull()
    val anchorSurahNum = currentAnchorAyah?.surahNumber ?: (surahDetail?.info?.number ?: 1)
    val anchorAyahNum = currentAnchorAyah?.numberInSurah ?: 1
    val anchorPageNum = currentAnchorAyah?.page ?: (surahDetail?.info?.startPage ?: 1)

    val scopeMetrics = remember(
        settings.surahLoadMode,
        anchorSurahNum,
        anchorAyahNum,
        anchorPageNum,
        settings.autoScrollSpeed,
        isAutoScrolling
    ) {
        ReadingScopeProgressCalculator.computeMadinahMetrics(
            scope = settings.surahLoadMode,
            surahNumber = anchorSurahNum,
            ayahNumber = anchorAyahNum,
            pageNumber = anchorPageNum,
            speedMultiplier = settings.autoScrollSpeed,
            isAutoScrolling = isAutoScrolling
        )
    }

    val latestSpeed by rememberUpdatedState(settings.autoScrollSpeed)
    val latestDetail by rememberUpdatedState(surahDetail)
    val latestScopeMetrics by rememberUpdatedState(scopeMetrics)

    val tasmeeUiState by (tasmeeViewModel?.uiState ?: remember { MutableStateFlow(TasmeeUiState()) })
        .collectAsStateWithLifecycle()
    val requestedNextTasmeeSurah by (tasmeeViewModel?.requestedNextSurah ?: remember { MutableStateFlow<Int?>(null) })
        .collectAsStateWithLifecycle()
    var showTasmeeMistakesDialog by remember { mutableStateOf(false) }
    var showTasmeeOptionsDialog by remember { mutableStateOf(false) }
    var pendingListenAfterPermission by remember { mutableStateOf(false) }
    var lastHandledTasmeeNonce by remember { mutableIntStateOf(0) }

    val recordAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            if (pendingListenAfterPermission) {
                tasmeeViewModel?.startListening()
            }
        } else {
            tasmeeViewModel?.onPermissionDenied()
        }
        pendingListenAfterPermission = false
    }

    fun launchTasmeeWithPermissionCheck(
        scope: TasmeeScope,
        startAyahNumber: Int,
        overrideMode: TasmeeSessionMode?
    ) {
        val detail = latestDetail ?: return
        if (detail.ayahs.isEmpty() || tasmeeViewModel == null) return
        isAutoScrolling = false
        viewModel.audioPlayer.pause()
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        tasmeeViewModel.prepareAndStartSession(
            surahNumber = detail.info.number,
            surahName = detail.info.arabicName,
            ayahs = detail.ayahs,
            startAyahNumber = startAyahNumber,
            scope = scope,
            overrideMode = overrideMode,
            startListeningImmediately = hasPerm
        )
        if (!hasPerm) {
            pendingListenAfterPermission = true
            recordAudioLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val tasmeeTokensBySurahAyah = remember(tasmeeUiState.tokens) {
        tasmeeUiState.tokens
            .filter { !it.isBasmalaToken }
            .groupBy { "${it.surahNumber}_${it.ayahNumber}" }
    }
    val tasmeeBasmalaBySurah = remember(tasmeeUiState.tokens) {
        tasmeeUiState.tokens
            .filter { it.isBasmalaToken }
            .groupBy { it.surahNumber }
    }
    val tasmeeActiveBlueColor = if (settings.isDarkMode) Color(0xFF64B5F6) else Color(0xFF1565C0)
    val isAudioActive = audioState.isPlaying || audioState.isBuffering
    val shouldHighlightAudioWord = isAudioActive || (audioState.currentPositionMs > 0 && audioState.errorMessage == null)
    val activeAudioAyahBg = palette.accent.copy(alpha = if (settings.isDarkMode) 0.14f else 0.11f)
    val activeAudioWordBg = palette.accent.copy(alpha = if (settings.isDarkMode) 0.44f else 0.34f)
    val activeAudioWordFg = if (settings.isDarkMode) Color(0xFFFFFFFF) else Color(0xFF1A140B)
    val liveTrackedHighlight = liveTrackingState?.activeHighlightForMushaf()
    val liveRadioHighlightBg = if (settings.isDarkMode) {
        Color(0xFF2E9E6B).copy(alpha = 0.24f)
    } else {
        Color(0xFF1F7A54).copy(alpha = 0.14f)
    }
    var surahWordSegments by remember { mutableStateOf<Map<Int, List<WordTimingRange>>>(emptyMap()) }

    // Fetch real word-level timestamps when the active reciter supports them; fallback is automatic for ALL reciters.
    LaunchedEffect(audioState.surahNumber, audioState.reciter.id, audioState.reciter.quranComRecitationId) {
        surahWordSegments = emptyMap()
        val reciterSegId = audioState.reciter.quranComRecitationId
        if (reciterSegId != null) {
            surahWordSegments = QuranWordSyncEngine.getOrFetchSurahSegments(
                surahNumber = audioState.surahNumber,
                quranComRecitationId = reciterSegId
            )
        }
    }

    LaunchedEffect(surahDetail?.info?.number, surahDetail?.ayahs?.size) {
        val detail = surahDetail ?: return@LaunchedEffect
        if (detail.ayahs.isNotEmpty()) {
            tasmeeViewModel?.syncLoadedAyahsIfActive(
                surahNumber = detail.info.number,
                surahName = detail.info.arabicName,
                ayahs = detail.ayahs
            )
        }
    }

    LaunchedEffect(autoStartTasmeeNonce, surahDetail?.info?.number, surahDetail?.ayahs?.size) {
        if (autoStartTasmeeNonce <= 0 || autoStartTasmeeNonce == lastHandledTasmeeNonce) return@LaunchedEffect
        val detail = surahDetail ?: return@LaunchedEffect
        if (detail.ayahs.isEmpty() || tasmeeViewModel == null) return@LaunchedEffect
        if (pendingTasmeeScope != null && detail.info.number != pendingTasmeeScope.surahNumber) return@LaunchedEffect

        lastHandledTasmeeNonce = autoStartTasmeeNonce
        val effectiveScope = pendingTasmeeScope ?: TasmeeScope(
            type = TasmeeScopeType.CURRENT_PAGE,
            surahNumber = detail.info.number,
            startAyah = anchorAyahNum,
            endAyah = detail.info.ayahCount,
            pageNumber = anchorPageNum,
            juzNumber = detail.info.juzNumber
        )
        val startAyah = if (pendingTasmeeScope != null) {
            pendingTasmeeScope.startAyah
        } else {
            detail.ayahs.firstOrNull { it.page == anchorPageNum }?.numberInSurah ?: anchorAyahNum
        }
        launchTasmeeWithPermissionCheck(
            scope = effectiveScope,
            startAyahNumber = startAyah,
            overrideMode = pendingTasmeeMode
        )
        onConsumePendingTasmee()
    }

    LaunchedEffect(requestedNextTasmeeSurah) {
        val nextSurah = requestedNextTasmeeSurah ?: return@LaunchedEffect
        viewModel.loadSurah(nextSurah, 1)
        tasmeeViewModel?.consumeRequestedNextSurah()
    }

    LaunchedEffect(
        tasmeeUiState.isSessionActive,
        tasmeeUiState.currentPageNumber,
        tasmeeUiState.currentAyahNumber,
        browseMode,
        surahDetail?.info?.number
    ) {
        val detail = surahDetail ?: return@LaunchedEffect
        if (!tasmeeUiState.isSessionActive || !tasmeeUiState.preferences.autoScrollNextPage) return@LaunchedEffect
        if (detail.info.number != tasmeeUiState.currentSurahNumber) return@LaunchedEffect

        when (browseMode) {
            BrowseMode.PAGE_BY_PAGE -> {
                val pages = detail.ayahs.groupBy { it.page }.toSortedMap().values.toList()
                val targetPageIdx = pages.indexOfFirst { pageList ->
                    pageList.any {
                        it.page == tasmeeUiState.currentPageNumber ||
                            it.numberInSurah == tasmeeUiState.currentAyahNumber
                    }
                }
                if (targetPageIdx >= 0) {
                    val itemIdx = targetPageIdx + 1
                    val visible = listState.layoutInfo.visibleItemsInfo.any { it.index == itemIdx }
                    if (!visible) {
                        listState.animateScrollToItem(itemIdx)
                    }
                }
            }
            BrowseMode.CONTINUOUS_SCROLL -> {
                val idx = detail.ayahs.indexOfFirst { it.numberInSurah == tasmeeUiState.currentAyahNumber }
                if (idx >= 0) {
                    val itemIdx = idx + 1
                    val visible = listState.layoutInfo.visibleItemsInfo.any { it.index == itemIdx }
                    if (!visible) {
                        listState.animateScrollToItem(itemIdx)
                    }
                }
            }
            BrowseMode.SWIPE_UP -> {
                val idx = detail.ayahs.indexOfFirst { it.numberInSurah == tasmeeUiState.currentAyahNumber }
                if (idx >= 0 && pagerState.currentPage != idx) {
                    pagerState.animateScrollToPage(idx)
                }
            }
        }
    }

    // Exact Audio-to-Page / Audio-to-Ayah / Audio-to-Surah sync for ALL reciters
    LaunchedEffect(
        isAudioActive,
        audioState.surahNumber,
        audioState.currentAyahNumber,
        browseMode,
        surahDetail?.info?.number,
        surahDetail?.ayahs?.size
    ) {
        if (!isAudioActive) return@LaunchedEffect
        isAutoScrolling = false
        val detail = surahDetail ?: return@LaunchedEffect
        if (detail.info.number != audioState.surahNumber) {
            viewModel.loadSurah(audioState.surahNumber, audioState.currentAyahNumber)
            return@LaunchedEffect
        }
        val recitedAyah = detail.ayahs.firstOrNull {
            it.numberInSurah == audioState.currentAyahNumber
        } ?: return@LaunchedEffect

        // Keep top toolbar, page number, bookmark pill, and sidebars strictly matched with recitation
        viewModel.updateReadingSessionAyah(recitedAyah)

        when (browseMode) {
            BrowseMode.PAGE_BY_PAGE -> {
                val pages = detail.ayahs.groupBy { it.page }.toSortedMap().values.toList()
                val targetPageIdx = pages.indexOfFirst { pageAyahs ->
                    pageAyahs.any { it.numberInSurah == recitedAyah.numberInSurah }
                }
                if (targetPageIdx >= 0) {
                    val targetItemIdx = targetPageIdx + 1
                    val itemInfo = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == targetItemIdx }
                    val viewportHeight = listState.layoutInfo.viewportEndOffset - listState.layoutInfo.viewportStartOffset
                    val needsScroll = itemInfo == null ||
                        itemInfo.offset < -itemInfo.size / 3 ||
                        (viewportHeight > 0 && itemInfo.offset > viewportHeight / 2)
                    if (needsScroll) {
                        val distance = kotlin.math.abs(listState.firstVisibleItemIndex - targetItemIdx)
                        if (distance > 2) {
                            listState.scrollToItem(targetItemIdx)
                        } else {
                            listState.animateScrollToItem(targetItemIdx)
                        }
                    }
                }
            }
            BrowseMode.CONTINUOUS_SCROLL -> {
                val idx = detail.ayahs.indexOfFirst { it.numberInSurah == recitedAyah.numberInSurah }
                if (idx >= 0) {
                    val targetItemIdx = idx + 1
                    val itemInfo = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == targetItemIdx }
                    val viewportHeight = listState.layoutInfo.viewportEndOffset - listState.layoutInfo.viewportStartOffset
                    val needsScroll = itemInfo == null ||
                        itemInfo.offset < 0 ||
                        (viewportHeight > 0 && itemInfo.offset + itemInfo.size > viewportHeight)
                    if (needsScroll) {
                        val distance = kotlin.math.abs(listState.firstVisibleItemIndex - targetItemIdx)
                        if (distance > 4) {
                            listState.scrollToItem(targetItemIdx)
                        } else {
                            listState.animateScrollToItem(targetItemIdx)
                        }
                    }
                }
            }
            BrowseMode.SWIPE_UP -> {
                val idx = detail.ayahs.indexOfFirst { it.numberInSurah == recitedAyah.numberInSurah }
                if (idx >= 0 && pagerState.currentPage != idx) {
                    pagerState.animateScrollToPage(idx)
                }
            }
        }
    }

    // Smart Quran Live Radio Tracking -> follow verified Ayah, auto-turn pages & switch Surahs
    val liveFollowTarget = liveTrackingState?.currentConfirmed
    LaunchedEffect(
        liveTrackingState?.isFollowModeActive,
        liveTrackingState?.status,
        liveTrackingState?.settings?.followInMushafEnabled,
        liveTrackingState?.settings?.keepMushafSyncedEnabled,
        liveTrackingState?.settings?.autoTurnPagesEnabled,
        liveFollowTarget?.stationId,
        liveFollowTarget?.sessionId,
        liveFollowTarget?.surahNumber,
        liveFollowTarget?.ayahNumber,
        browseMode,
        surahDetail?.info?.number,
        surahDetail?.ayahs?.size
    ) {
        val tracking = liveTrackingState ?: return@LaunchedEffect
        val target = liveFollowTarget ?: return@LaunchedEffect
        if (!tracking.shouldAutoFollowTo(target)) return@LaunchedEffect
        // Do not fight active local Quran recitation playback or active Tasmee session
        if (isAudioActive || tasmeeUiState.isSessionActive) return@LaunchedEffect

        isAutoScrolling = false
        val detail = surahDetail
        if (detail == null || detail.info.number != target.surahNumber) {
            viewModel.loadSurah(target.surahNumber, target.ayahNumber)
            return@LaunchedEffect
        }
        val matchedAyah = detail.ayahs.firstOrNull { it.numberInSurah == target.ayahNumber } ?: return@LaunchedEffect
        viewModel.updateReadingSessionAyah(matchedAyah)

        if (!tracking.settings.autoTurnPagesEnabled) return@LaunchedEffect

        when (browseMode) {
            BrowseMode.PAGE_BY_PAGE -> {
                val pages = detail.ayahs.groupBy { it.page }.toSortedMap().values.toList()
                val targetPageIdx = pages.indexOfFirst { pageAyahs ->
                    pageAyahs.any { it.numberInSurah == matchedAyah.numberInSurah }
                }
                if (targetPageIdx >= 0) {
                    val targetItemIdx = targetPageIdx + 1
                    val itemInfo = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == targetItemIdx }
                    val viewportHeight = listState.layoutInfo.viewportEndOffset - listState.layoutInfo.viewportStartOffset
                    val needsScroll = itemInfo == null ||
                        itemInfo.offset < -itemInfo.size / 3 ||
                        (viewportHeight > 0 && itemInfo.offset > viewportHeight / 2)
                    if (needsScroll) {
                        val distance = kotlin.math.abs(listState.firstVisibleItemIndex - targetItemIdx)
                        if (distance > 2) listState.scrollToItem(targetItemIdx)
                        else listState.animateScrollToItem(targetItemIdx)
                    }
                }
            }
            BrowseMode.CONTINUOUS_SCROLL -> {
                val idx = detail.ayahs.indexOfFirst { it.numberInSurah == matchedAyah.numberInSurah }
                if (idx >= 0) {
                    val targetItemIdx = idx + 1
                    val itemInfo = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == targetItemIdx }
                    val viewportHeight = listState.layoutInfo.viewportEndOffset - listState.layoutInfo.viewportStartOffset
                    val needsScroll = itemInfo == null ||
                        itemInfo.offset < 0 ||
                        (viewportHeight > 0 && itemInfo.offset + itemInfo.size > viewportHeight)
                    if (needsScroll) {
                        val distance = kotlin.math.abs(listState.firstVisibleItemIndex - targetItemIdx)
                        if (distance > 4) listState.scrollToItem(targetItemIdx)
                        else listState.animateScrollToItem(targetItemIdx)
                    }
                }
            }
            BrowseMode.SWIPE_UP -> {
                val idx = detail.ayahs.indexOfFirst { it.numberInSurah == matchedAyah.numberInSurah }
                if (idx >= 0 && pagerState.currentPage != idx) {
                    pagerState.animateScrollToPage(idx)
                }
            }
        }
    }

    LaunchedEffect(listState.interactionSource) {
        listState.interactionSource.interactions.collect { interaction ->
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
        zenMode
    ) {
        if (settings.showReadingSidebars &&
            settings.autoHideReadingSidebars &&
            sidebarsExpanded &&
            !isAutoScrolling &&
            !zenMode
        ) {
            delay(5500L)
            sidebarsExpanded = false
        }
    }

    LaunchedEffect(saveConfirmNonce) {
        if (saveConfirmNonce > 0) {
            showSavedFeedback = true
            delay(1400L)
            showSavedFeedback = false
        }
    }

    LaunchedEffect(surahDetail?.info?.number, targetAyah, browseMode) {
        val ayahs = surahDetail?.ayahs.orEmpty()
        if (ayahs.isNotEmpty()) {
            val anchor = targetAyah?.let { t -> ayahs.firstOrNull { it.numberInSurah == t } } ?: ayahs.first()
            viewModel.startReadingSession(anchor)
            if (browseMode != BrowseMode.SWIPE_UP) {
                isPositioningInitialScroll = true
                try {
                    if (targetAyah != null) {
                        if (browseMode == BrowseMode.CONTINUOUS_SCROLL) {
                            val idx = ayahs.indexOfFirst { it.numberInSurah == targetAyah }
                            if (idx >= 0) {
                                listState.scrollToItem(idx + 1)
                            }
                        } else {
                            val pageList = ayahs.groupBy { it.page }.toSortedMap().values.toList()
                            val pageIdx = pageList.indexOfFirst { pageAyahs ->
                                pageAyahs.any { it.numberInSurah == targetAyah }
                            }
                            if (pageIdx >= 0) {
                                listState.scrollToItem(pageIdx + 1)
                            }
                        }
                    } else {
                        listState.scrollToItem(0)
                    }
                } finally {
                    isPositioningInitialScroll = false
                }
            }
        }
    }

    // Continuous smooth auto-scroll loop for CONTINUOUS_SCROLL & PAGE_BY_PAGE (live speed updates without restarting)
    LaunchedEffect(isAutoScrolling, browseMode, surahDetail?.info?.number) {
        if (!isAutoScrolling || browseMode == BrowseMode.SWIPE_UP) return@LaunchedEffect
        var lastFrameNanos = 0L
        val basePxPerSecond = if (browseMode == BrowseMode.PAGE_BY_PAGE) 34f else 46f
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
                if (!listState.canScrollForward) {
                    val activeSurah = latestDetail?.info?.number ?: 1
                    val nextSurahFirstGlobal = if (activeSurah < 114) {
                        QuranCatalog.getGlobalAyahNumber(activeSurah + 1, 1)
                    } else {
                        Int.MAX_VALUE
                    }
                    val canContinueScope = latestScopeMetrics.scope != SurahLoadMode.SINGLE_SURAH &&
                        activeSurah < 114 &&
                        nextSurahFirstGlobal <= latestScopeMetrics.endGlobalAyah
                    if (canContinueScope) {
                        viewModel.loadSurah(activeSurah + 1, null)
                        break
                    } else {
                        isAutoScrolling = false
                        break
                    }
                }
                try {
                    listState.scrollBy(deltaPx)
                } catch (_: CancellationException) {
                    if (!isActive) break
                    delay(900L)
                    lastFrameNanos = 0L
                }
            }
        }
    }

    // Timed auto-advance for SWIPE_UP card mode (reacts dynamically to speed changes)
    LaunchedEffect(isAutoScrolling, browseMode, surahDetail?.info?.number) {
        if (!isAutoScrolling || browseMode != BrowseMode.SWIPE_UP) return@LaunchedEffect
        while (isActive) {
            var waitedMs = 0L
            while (isActive && waitedMs < (4200f / latestSpeed).toLong().coerceIn(900L, 12_000L)) {
                delay(120L)
                waitedMs += 120L
            }
            if (!isActive) break
            val detailNow = latestDetail ?: break
            val curPage = pagerState.currentPage
            if (curPage + 1 < detailNow.ayahs.size) {
                pagerState.animateScrollToPage(curPage + 1)
            } else {
                val activeSurah = detailNow.info.number
                val nextSurahFirstGlobal = if (activeSurah < 114) {
                    QuranCatalog.getGlobalAyahNumber(activeSurah + 1, 1)
                } else {
                    Int.MAX_VALUE
                }
                val canContinueScope = latestScopeMetrics.scope != SurahLoadMode.SINGLE_SURAH &&
                    activeSurah < 114 &&
                    nextSurahFirstGlobal <= latestScopeMetrics.endGlobalAyah
                if (canContinueScope) {
                    viewModel.loadSurah(activeSurah + 1, 1)
                    break
                } else {
                    isAutoScrolling = false
                    break
                }
            }
        }
    }

    LaunchedEffect(listState, surahDetail?.ayahs, browseMode) {
        if (browseMode == BrowseMode.SWIPE_UP) return@LaunchedEffect
        val ayahs = surahDetail?.ayahs.orEmpty()
        if (ayahs.isEmpty()) return@LaunchedEffect
        val pageList = if (browseMode == BrowseMode.PAGE_BY_PAGE) {
            ayahs.groupBy { it.page }.toSortedMap().values.toList()
        } else {
            emptyList()
        }
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { itemIdx ->
                if (isPositioningInitialScroll) return@collect
                val currentAyah = if (browseMode == BrowseMode.CONTINUOUS_SCROLL) {
                    ayahs.getOrNull((itemIdx - 1).coerceIn(0, ayahs.lastIndex))
                } else {
                    val pageIdx = (itemIdx - 1).coerceIn(0, (pageList.size - 1).coerceAtLeast(0))
                    pageList.getOrNull(pageIdx)?.firstOrNull()
                }
                if (currentAyah != null) {
                    viewModel.updateReadingSessionAyah(currentAyah)
                }
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            // Collapsible Single-Row Reader Toolbar (Hidden in Zen Mode)
            AnimatedVisibility(visible = !zenMode) {
                Surface(
                    color = palette.surface,
                    border = BorderStroke(0.5.dp, palette.border)
                ) {
                    val currentAnchorAyah = currentReadingAyah
                        ?.takeIf { anchor ->
                            surahDetail?.ayahs?.any { it.globalNumber == anchor.globalNumber } == true
                        }
                        ?: surahDetail?.ayahs?.firstOrNull()
                    val currentPageNum = currentAnchorAyah?.page ?: (surahDetail?.info?.startPage ?: 1)
                    val currentJuzNum = currentAnchorAyah?.juz ?: (surahDetail?.info?.juzNumber ?: 1)
                    val currentSurahName = surahDetail?.info?.arabicName ?: "الفاتحة"
                    val currentPageBookmark = pageBookmarksByPage[currentPageNum]
                    val currentPageAyahs = remember(surahDetail?.ayahs, currentPageNum) {
                        surahDetail?.ayahs.orEmpty().filter { it.page == currentPageNum }
                    }
                    val isRecitingCurrentPage = (audioState.isPlaying || audioState.isBuffering) && currentPageAyahs.any { ayah ->
                        audioState.surahNumber == ayah.surahNumber &&
                            audioState.currentAyahNumber == ayah.numberInSurah
                    }

                    val saveIconScale by animateFloatAsState(
                        targetValue = if (showSavedFeedback) 1.18f else 1f,
                        animationSpec = spring(dampingRatio = 0.55f),
                        label = "mushaf_save_icon_scale"
                    )
                    val saveIconTint by animateColorAsState(
                        targetValue = when {
                            showSavedFeedback -> Color(0xFF4ADE80)
                            currentPageBookmark != null -> Color(currentPageBookmark.colorTagEnum().colorHex)
                            else -> palette.accent
                        },
                        label = "mushaf_save_icon_tint"
                    )
                    val saveHaloBg by animateColorAsState(
                        targetValue = when {
                            showSavedFeedback -> palette.accent.copy(alpha = 0.22f)
                            currentPageBookmark != null -> Color(currentPageBookmark.colorTagEnum().colorHex).copy(alpha = 0.14f)
                            else -> Color.Transparent
                        },
                        label = "mushaf_save_halo_bg"
                    )

                    Column(modifier = Modifier.fillMaxWidth()) {
                        // First Top Bar: Spacious, evenly distributed reader tools (Surah name moved to second bar)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                .testTag("mushaf_primary_tools_bar"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            IconButton(
                                onClick = {
                                    val nextMode = when (browseMode) {
                                        BrowseMode.CONTINUOUS_SCROLL -> BrowseMode.PAGE_BY_PAGE
                                        BrowseMode.PAGE_BY_PAGE -> BrowseMode.SWIPE_UP
                                        BrowseMode.SWIPE_UP -> BrowseMode.CONTINUOUS_SCROLL
                                    }
                                    viewModel.setBrowseMode(nextMode)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("mushaf_browse_mode_btn")
                            ) {
                                Icon(
                                    imageVector = when (browseMode) {
                                        BrowseMode.PAGE_BY_PAGE -> Icons.AutoMirrored.Filled.MenuBook
                                        BrowseMode.CONTINUOUS_SCROLL -> Icons.AutoMirrored.Filled.ListAlt
                                        BrowseMode.SWIPE_UP -> Icons.Filled.SwipeUp
                                    },
                                    contentDescription = "تبديل نمط التصفح (${browseMode.arabicLabel})",
                                    tint = palette.accent
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(CircleShape)
                                    .combinedClickable(
                                        onClick = {
                                            currentAnchorAyah?.let { anchor ->
                                                viewModel.confirmSaveReadingPositionAndPage(anchor)
                                                saveConfirmNonce++
                                            }
                                        },
                                        onLongClick = {
                                            currentAnchorAyah?.let { anchor ->
                                                bookmarkModalRequest = BookmarkModalRequest(
                                                    ayah = anchor,
                                                    existing = currentPageBookmark,
                                                    pageLevel = true
                                                )
                                            }
                                        }
                                    )
                                    .testTag("mushaf_bookmark_page_pill"),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = saveHaloBg,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = when {
                                                showSavedFeedback -> Icons.Filled.BookmarkAdded
                                                currentPageBookmark != null -> Icons.Filled.Bookmark
                                                else -> Icons.Outlined.BookmarkBorder
                                            },
                                            contentDescription = "حفظ موضع القراءة والصفحة",
                                            tint = saveIconTint,
                                            modifier = Modifier
                                                .size(22.dp)
                                                .graphicsLayer {
                                                    scaleX = saveIconScale
                                                    scaleY = saveIconScale
                                                }
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clip(CircleShape)
                                    .combinedClickable(
                                        onClick = {
                                            val currentWird = activeWird
                                            if (currentWird != null) {
                                                viewModel.loadSurah(
                                                    currentWird.surahNumber.toInt(),
                                                    currentWird.ayahNumber.toInt()
                                                )
                                            } else if (currentAnchorAyah != null) {
                                                viewModel.markDailyWirdBookmark(currentAnchorAyah)
                                            }
                                        },
                                        onLongClick = {
                                            if (currentAnchorAyah != null) {
                                                viewModel.markDailyWirdBookmark(currentAnchorAyah)
                                            }
                                        }
                                    )
                                    .testTag("mushaf_wird_pill"),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (activeWird != null) palette.accent.copy(alpha = 0.14f) else Color.Transparent,
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (activeWird != null) Icons.Filled.Flag else Icons.Outlined.Flag,
                                            contentDescription = activeWird?.let {
                                                "الورد اليومي: ${it.surahName} (${ArabicTextUtils.toArabicDigits(it.ayahNumber.toInt())})"
                                            } ?: "علامة الورد اليومي",
                                            tint = if (activeWird != null) palette.accent else palette.textSecondary,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                }
                            }

                            IconButton(
                                onClick = {
                                    if (isRecitingCurrentPage) {
                                        viewModel.audioPlayer.togglePlayPause()
                                    } else {
                                        val detail = surahDetail
                                        val livePageAyahs = if (detail != null && detail.ayahs.isNotEmpty()) {
                                            when (browseMode) {
                                                BrowseMode.PAGE_BY_PAGE -> {
                                                    val pageList = detail.ayahs.groupBy { it.page }.toSortedMap().values.toList()
                                                    val pageIdx = (listState.firstVisibleItemIndex - 1)
                                                        .coerceIn(0, (pageList.size - 1).coerceAtLeast(0))
                                                    pageList.getOrNull(pageIdx).orEmpty()
                                                }
                                                BrowseMode.CONTINUOUS_SCROLL -> {
                                                    val idx = (listState.firstVisibleItemIndex - 1)
                                                        .coerceIn(0, detail.ayahs.lastIndex)
                                                    val visiblePage = detail.ayahs[idx].page
                                                    detail.ayahs.filter { it.page == visiblePage }
                                                }
                                                BrowseMode.SWIPE_UP -> {
                                                    val visiblePage = detail.ayahs.getOrNull(pagerState.currentPage)?.page
                                                        ?: currentPageNum
                                                    detail.ayahs.filter { it.page == visiblePage }
                                                }
                                            }
                                        } else {
                                            emptyList()
                                        }
                                        val startAyah = livePageAyahs.firstOrNull() ?: currentAnchorAyah
                                        val targetSurahNum = startAyah?.surahNumber ?: (detail?.info?.number ?: 1)
                                        val targetAyahNum = startAyah?.numberInSurah ?: 1
                                        viewModel.audioPlayer.setRepeatMode(RepeatMode.NONE)
                                        viewModel.playSurahAyah(targetSurahNum, targetAyahNum)
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("mushaf_play_surah_button")
                            ) {
                                Icon(
                                    imageVector = if (isRecitingCurrentPage) {
                                        Icons.Filled.Pause
                                    } else {
                                        Icons.Filled.PlayArrow
                                    },
                                    contentDescription = if (isRecitingCurrentPage) {
                                        "إيقاف تلاوة الصفحة مؤقتاً"
                                    } else {
                                        "تلاوة الصفحة الحالية"
                                    },
                                    tint = palette.accent
                                )
                            }

                            IconButton(
                                onClick = { showTajweedLegendDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("mushaf_tajweed_guide_btn")
                            ) {
                                Image(
                                    painter = painterResource(id = com.husseinshaaban.rafiqquran.R.drawable.ic_tajweed_guide),
                                    contentDescription = "دليل ألوان أحكام التجويد",
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            IconButton(
                                onClick = { showReaderSettings = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("mushaf_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = "إعدادات القراءة والخط",
                                    tint = palette.accent
                                )
                            }

                            IconButton(
                                onClick = { viewModel.toggleZenMode() },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CenterFocusStrong,
                                    contentDescription = "وضع التركيز الكامل",
                                    tint = palette.textSecondary
                                )
                            }
                        }

                        HorizontalDivider(thickness = 0.6.dp, color = palette.border)

                        // Second Top Bar: Surah name (opens index), Page number, Juz number
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(palette.background.copy(alpha = 0.55f))
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                                .testTag("mushaf_second_info_bar"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1.2f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onOpenIndex)
                                    .padding(horizontal = 6.dp, vertical = 8.dp)
                                    .testTag("mushaf_surah_picker"),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    text = "سورة $currentSurahName",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.sp
                                    ),
                                    color = palette.accent,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(14.dp)
                                    .background(palette.border)
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 6.dp, vertical = 8.dp)
                                    .testTag("mushaf_info_page_number"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "صفحة ${ArabicTextUtils.toArabicDigits(currentPageNum)}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 0.sp
                                    ),
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(14.dp)
                                    .background(palette.border)
                            )

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 6.dp, vertical = 8.dp)
                                    .testTag("mushaf_info_juz_number"),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Text(
                                    text = "الجزء ${ArabicTextUtils.toArabicDigits(currentJuzNum)}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 0.sp
                                    ),
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            // Compact live radio tracking banner when Radio Live Tracking is active
            if (liveTrackingState != null &&
                (liveTrackingState.isFollowModeActive || liveTrackedHighlight != null) &&
                liveTrackingState.status != LiveTrackingStatus.IDLE
            ) {
                val emeraldAccent = if (settings.isDarkMode) Color(0xFF4CC38A) else Color(0xFF1F7A54)
                val isFollowing = liveTrackingState.isFollowModeActive
                val statusLabel = when {
                    liveTrackingState.status == LiveTrackingStatus.CONFIRMED && liveTrackedHighlight != null ->
                        "الإذاعة: سورة ${liveTrackedHighlight.surahName} • آية ${ArabicTextUtils.toArabicDigits(liveTrackedHighlight.ayahNumber)}"
                    else -> "الإذاعة: ${liveTrackingState.statusMessageArabic}"
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .testTag("mushaf_live_radio_banner"),
                    shape = RoundedCornerShape(12.dp),
                    color = emeraldAccent.copy(alpha = if (settings.isDarkMode) 0.16f else 0.10f),
                    border = BorderStroke(0.8.dp, emeraldAccent.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(onClick = onOpenRadioScreen),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .background(emeraldAccent, CircleShape)
                            )
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = emeraldAccent,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextButton(
                            onClick = onToggleLiveFollowMode,
                            modifier = Modifier.testTag("mushaf_live_radio_toggle_follow")
                        ) {
                            Text(
                                text = if (isFollowing) "إيقاف المتابعة" else "متابعة",
                                style = MaterialTheme.typography.labelMedium,
                                color = emeraldAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Zen Mode floating exit pill
            if (zenMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Surface(
                        modifier = Modifier.clickable { viewModel.toggleZenMode() },
                        shape = RoundedCornerShape(20.dp),
                        color = palette.surface.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "إظهار الأدوات",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.accent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val horizontalContentPadding = if (settings.showReadingSidebars) 30.dp else 16.dp
                if (isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = palette.accent)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "جاري تحميل المصحف الشريف...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textSecondary
                            )
                        }
                    }
                } else {
                    val detail = surahDetail
                    if (detail == null || detail.ayahs.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "سورة ${detail?.info?.arabicName ?: ""}",
                                    style = quranTextStyle(
                                        fontFamily = CalligraphyFontFamily,
                                        fontSize = 28.sp,
                                        lineHeight = 52.sp,
                                        textAlign = TextAlign.Center,
                                        color = palette.accent
                                    )
                                )
                                Text(
                                    text = detail?.info?.themeSummary.orEmpty(),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = palette.textPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "هذه السورة لم تُحفظ في مكتبة الأوفلاين بعد. يمكنك تحميل المصحف كاملاً للعمل بدون إنترنت من تبويب المزيد > مكتبة العمل أوفلاين.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = { viewModel.loadSurah(detail?.info?.number ?: 1) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.accent,
                                        contentColor = DarkGoldText
                                    )
                                ) {
                                    Text("إعادة التحميل")
                                }
                            }
                        }
                    } else if (browseMode == BrowseMode.SWIPE_UP) {
                        var isPositioningPager by remember { mutableStateOf(false) }
                        LaunchedEffect(surahDetail?.info?.number, targetAyah) {
                            isPositioningPager = true
                            try {
                                if (targetAyah != null) {
                                    val idx = detail.ayahs.indexOfFirst { it.numberInSurah == targetAyah }
                                    if (idx >= 0) {
                                        pagerState.scrollToPage(idx)
                                    }
                                } else {
                                    pagerState.scrollToPage(0)
                                }
                            } finally {
                                isPositioningPager = false
                            }
                        }
                        LaunchedEffect(pagerState, detail.ayahs) {
                            snapshotFlow { pagerState.currentPage }
                                .distinctUntilChanged()
                                .collect { pageIdx ->
                                    if (isPositioningPager) return@collect
                                    detail.ayahs.getOrNull(pageIdx)?.let {
                                        viewModel.updateReadingSessionAyah(it)
                                    }
                                }
                        }

                    Column(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SurahHeaderCartouche(
                                surahName = detail.info.arabicName,
                                revelationType = detail.info.revelationType,
                                ayahCount = detail.info.ayahCount,
                                juzNumber = detail.info.juzNumber,
                                accentColor = palette.accent,
                                textColor = palette.textPrimary,
                                surfaceColor = palette.surface,
                                frameStyle = effectiveFrameStyle,
                                headerFontFamily = activeFontFamily
                            )
                            if (settings.showQuranTopics && detail.info.themeSummary.isNotBlank()) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = MaterialTheme.shapes.small,
                                    color = palette.surface.copy(alpha = 0.7f),
                                    border = BorderStroke(0.8.dp, palette.border)
                                ) {
                                    Text(
                                        text = "محور السورة: ${detail.info.themeSummary}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        VerticalPager(
                            state = pagerState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(
                                start = horizontalContentPadding,
                                end = horizontalContentPadding,
                                top = 4.dp,
                                bottom = if (tasmeeUiState.isSessionActive) 144.dp else 96.dp
                            ),
                            pageSpacing = 12.dp
                        ) { pageIndex ->
                            val ayah = detail.ayahs[pageIndex]
                            val isPlayingThis = shouldHighlightAudioWord &&
                                audioState.surahNumber == ayah.surahNumber &&
                                audioState.currentAyahNumber == ayah.numberInSurah
                            val isLiveRadioAyah = liveTrackedHighlight != null &&
                                liveTrackedHighlight.surahNumber == ayah.surahNumber &&
                                liveTrackedHighlight.ayahNumber == ayah.numberInSurah
                            val ayahBookmarks = bookmarksByAyah["${ayah.surahNumber}_${ayah.numberInSurah}"].orEmpty()
                            val primaryBookmark = ayahBookmarks.firstOrNull()
                            val displayAyahText = if (settings.showTashkeel) {
                                ayah.textUthmani
                            } else {
                                ArabicTextUtils.stripTashkeel(ayah.textUthmani)
                            }
                            val (rendered, swipeInlineContent) = if (tasmeeUiState.isSessionActive) {
                                TasmeeAnnotatedTextBuilder.buildAyahsTasmeeText(
                                    ayahs = listOf(ayah),
                                    tokensBySurahAyah = tasmeeTokensBySurahAyah,
                                    uiState = tasmeeUiState,
                                    showTashkeel = settings.showTashkeel,
                                    showAyahNumbers = false,
                                    confirmedColor = palette.textPrimary,
                                    activeColor = tasmeeActiveBlueColor,
                                    accentColor = palette.accent,
                                    placeholderColor = palette.textSecondary,
                                    fontSizeSp = fontSizeSp
                                )
                            } else if (isPlayingThis) {
                                QuranWordSyncEngine.buildRecitedAyahAnnotatedText(
                                    rawText = ayah.textUthmani,
                                    showTashkeel = settings.showTashkeel,
                                    baseColor = palette.textPrimary,
                                    fontChoice = settings.arabicFont,
                                    enableTajweed = showTajweed,
                                    progressFraction = audioState.progressFraction,
                                    remoteSegments = surahWordSegments[ayah.numberInSurah],
                                    isMuallim = audioState.reciter.isMuallim,
                                    ayahHighlightBg = activeAudioAyahBg,
                                    activeWordBg = activeAudioWordBg,
                                    activeWordFg = activeAudioWordFg,
                                    applyAyahBg = false
                                ) to emptyMap()
                            } else {
                                ArabicTextUtils.buildTajweedAnnotatedText(
                                    text = displayAyahText,
                                    baseColor = palette.textPrimary,
                                    fontChoice = settings.arabicFont,
                                    enableTajweed = showTajweed
                                ) to emptyMap()
                            }
                            val editionText = activeEditionMap["${ayah.surahNumber}_${ayah.numberInSurah}"]
                            val underText = when {
                                !editionText.isNullOrBlank() -> editionText
                                settings.selectedTafsirEdition.isTranslation -> ayah.translationEn
                                else -> ayah.tafsirMuyassar
                            }

                            val swipeCardColor by animateColorAsState(
                                targetValue = when {
                                    isPlayingThis -> palette.highlightAyahBg
                                    isLiveRadioAyah -> liveRadioHighlightBg
                                    else -> palette.surface
                                },
                                label = "swipe_ayah_bg"
                            )
                            IslamicOrnamentalFrame(
                                frameStyle = effectiveFrameStyle,
                                palette = palette,
                                shape = MaterialTheme.shapes.large,
                                containerColor = swipeCardColor,
                                showBackgroundPattern = settings.showDecorativeBg,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .combinedClickable(
                                        onClick = {
                                            viewModel.updateReadingSessionAyah(ayah)
                                            if (settings.wordTapEnabled) {
                                                selectedAyahInitialTab = 0
                                                selectedAyah = ayah
                                            }
                                        },
                                        onLongClick = {
                                            viewModel.updateReadingSessionAyah(ayah)
                                            quickMenuAyah = ayah
                                        }
                                    )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(
                                            start = settings.displayDensity.cardPaddingDp.dp,
                                            end = settings.displayDensity.cardPaddingDp.dp,
                                            top = settings.displayDensity.cardPaddingDp.dp,
                                            bottom = (settings.displayDensity.cardPaddingDp + 16).dp
                                        )
                                        .verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (settings.showAyahNumbers) {
                                                AyahRosetteBadge(
                                                    number = ayah.numberInSurah,
                                                    accentColor = palette.accent,
                                                    textColor = palette.textPrimary
                                                )
                                            }
                                            primaryBookmark?.let { bFav ->
                                                val bColor = Color(bFav.colorTagEnum().colorHex)
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = bColor.copy(alpha = 0.16f)
                                                ) {
                                                    Text(
                                                        text = bFav.colorTagEnum().shortLabel,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = bColor,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "ص ${ArabicTextUtils.toArabicDigits(ayah.page)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.textSecondary
                                            )
                                            IconButton(
                                                onClick = {
                                                    bookmarkModalRequest = BookmarkModalRequest(
                                                        ayah = ayah,
                                                        existing = primaryBookmark,
                                                        pageLevel = false
                                                    )
                                                },
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .testTag("ayah_bookmark_btn_${ayah.surahNumber}_${ayah.numberInSurah}")
                                            ) {
                                                Icon(
                                                    imageVector = if (primaryBookmark != null) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                                    contentDescription = "إشارة مرجعية للآية",
                                                    tint = primaryBookmark?.let { Color(it.colorTagEnum().colorHex) } ?: palette.textSecondary
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    selectedAyahInitialTab = 0
                                                    selectedAyah = ayah
                                                },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                                    contentDescription = "عرض التفسير",
                                                    tint = palette.textSecondary
                                                )
                                            }
                                            IconButton(
                                                onClick = { viewModel.playSurahAyah(ayah.surahNumber, ayah.numberInSurah) },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.PlayArrow,
                                                    contentDescription = "تشغيل الآية",
                                                    tint = palette.accent
                                                )
                                            }
                                        }
                                    }

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        if (ayah.numberInSurah == 1 && ayah.surahNumber != 1 && ayah.surahNumber != 9) {
                                            MushafBasmalaLine(
                                                settings = settings,
                                                fontFamily = activeFontFamily,
                                                fontWeight = activeFontWeight,
                                                fontSizeSp = fontSizeSp,
                                                textColor = palette.textPrimary,
                                                outlineColor = letterOutlineColor,
                                                showTajweed = showTajweed,
                                                basmalaTokens = tasmeeBasmalaBySurah[ayah.surahNumber].orEmpty(),
                                                tasmeeState = tasmeeUiState,
                                                activeWordColor = tasmeeActiveBlueColor,
                                                placeholderColor = palette.textSecondary
                                            )
                                        }
                                        OutlinedQuranText(
                                            annotatedText = rendered,
                                            fontFamily = activeFontFamily,
                                            fontWeight = activeFontWeight,
                                            fontSize = fontSizeSp.sp,
                                            lineHeight = (fontSizeSp * settings.displayDensity.lineHeightMultiplier).sp,
                                            textAlign = effectiveTextAlign,
                                            showOutline = settings.showLetterOutline,
                                            outlineColor = letterOutlineColor,
                                            inlineContent = swipeInlineContent,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 8.dp)
                                        )
                                        if (showTranslation && underText.isNotBlank()) {
                                            HorizontalDivider(color = palette.border.copy(alpha = 0.45f))
                                            Text(
                                                text = underText,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontFamily = TafsirFontFamily,
                                                    fontSize = settings.tafsirFontSizeSp.sp,
                                                    lineHeight = (settings.tafsirFontSizeSp * 1.72f).sp,
                                                    letterSpacing = 0.sp,
                                                    textDirection = TextDirection.ContentOrRtl,
                                                    platformStyle = ArabicPlatformTextStyle,
                                                    lineHeightStyle = ArabicLineHeightStyle,
                                                    color = palette.textSecondary
                                                ),
                                                modifier = Modifier.padding(bottom = 6.dp)
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "اسحب لأعلى للآية التالية",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textSecondary
                                        )
                                        Text(
                                            text = "${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)} / ${ArabicTextUtils.toArabicDigits(detail.ayahs.size)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.accent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = horizontalContentPadding,
                            end = horizontalContentPadding,
                            top = 12.dp,
                            bottom = if (tasmeeUiState.isSessionActive) 152.dp else 112.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Surah Header Cartouche + Theme Summary + Bismillah
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SurahHeaderCartouche(
                                    surahName = detail.info.arabicName,
                                    revelationType = detail.info.revelationType,
                                    ayahCount = detail.info.ayahCount,
                                    juzNumber = detail.info.juzNumber,
                                    accentColor = palette.accent,
                                    textColor = palette.textPrimary,
                                    surfaceColor = palette.surface,
                                    frameStyle = effectiveFrameStyle,
                                    headerFontFamily = activeFontFamily
                                )

                                // Thematic Mind-map summary banner controlled by settings.showQuranTopics
                                if (settings.showQuranTopics && detail.info.themeSummary.isNotBlank()) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = MaterialTheme.shapes.medium,
                                        color = palette.surface.copy(alpha = 0.7f),
                                        border = BorderStroke(0.8.dp, palette.border)
                                    ) {
                                        Text(
                                            text = "محور السورة: ${detail.info.themeSummary}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = palette.textSecondary,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (browseMode == BrowseMode.PAGE_BY_PAGE) {
                            // Traditional Connected Mushaf Page Layout grouped by page
                            val pages = detail.ayahs.groupBy { it.page }.toSortedMap()
                            pages.forEach { (pageNum, pageAyahs) ->
                                item(key = "page_$pageNum") {
                                    IslamicOrnamentalFrame(
                                        frameStyle = effectiveFrameStyle,
                                        palette = palette,
                                        shape = MaterialTheme.shapes.large,
                                        showBackgroundPattern = settings.showDecorativeBg
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(settings.displayDensity.cardPaddingDp.dp),
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            val surahRuns = mutableListOf<MutableList<Ayah>>()
                                            pageAyahs.forEach { ayah ->
                                                val lastRun = surahRuns.lastOrNull()
                                                if (lastRun != null && lastRun.first().surahNumber == ayah.surahNumber) {
                                                    lastRun.add(ayah)
                                                } else {
                                                    surahRuns.add(mutableListOf(ayah))
                                                }
                                            }
                                            surahRuns.forEach { runAyahs ->
                                                val firstInRun = runAyahs.first()
                                                if (firstInRun.numberInSurah == 1 &&
                                                    firstInRun.surahNumber != 1 &&
                                                    firstInRun.surahNumber != 9
                                                ) {
                                                    MushafBasmalaLine(
                                                        settings = settings,
                                                        fontFamily = activeFontFamily,
                                                        fontWeight = activeFontWeight,
                                                        fontSizeSp = fontSizeSp,
                                                        textColor = palette.textPrimary,
                                                        outlineColor = letterOutlineColor,
                                                        showTajweed = showTajweed,
                                                        basmalaTokens = tasmeeBasmalaBySurah[firstInRun.surahNumber].orEmpty(),
                                                        tasmeeState = tasmeeUiState,
                                                        activeWordColor = tasmeeActiveBlueColor,
                                                        placeholderColor = palette.textSecondary
                                                    )
                                                }
                                                val (fullPageText, pageInlineContent) = if (tasmeeUiState.isSessionActive) {
                                                    TasmeeAnnotatedTextBuilder.buildAyahsTasmeeText(
                                                        ayahs = runAyahs,
                                                        tokensBySurahAyah = tasmeeTokensBySurahAyah,
                                                        uiState = tasmeeUiState,
                                                        showTashkeel = settings.showTashkeel,
                                                        showAyahNumbers = settings.showAyahNumbers,
                                                        confirmedColor = palette.textPrimary,
                                                        activeColor = tasmeeActiveBlueColor,
                                                        accentColor = palette.accent,
                                                        placeholderColor = palette.textSecondary,
                                                        fontSizeSp = fontSizeSp
                                                    )
                                                } else {
                                                    buildAnnotatedString {
                                                        runAyahs.forEach { ayah ->
                                                            val isPlayingThis = shouldHighlightAudioWord &&
                                                                audioState.surahNumber == ayah.surahNumber &&
                                                                audioState.currentAyahNumber == ayah.numberInSurah
                                                            val isLiveRadioAyah = liveTrackedHighlight != null &&
                                                                liveTrackedHighlight.surahNumber == ayah.surahNumber &&
                                                                liveTrackedHighlight.ayahNumber == ayah.numberInSurah
                                                            val textSpan = if (isPlayingThis) {
                                                                QuranWordSyncEngine.buildRecitedAyahAnnotatedText(
                                                                    rawText = ayah.textUthmani,
                                                                    showTashkeel = settings.showTashkeel,
                                                                    baseColor = palette.textPrimary,
                                                                    fontChoice = settings.arabicFont,
                                                                    enableTajweed = showTajweed,
                                                                    progressFraction = audioState.progressFraction,
                                                                    remoteSegments = surahWordSegments[ayah.numberInSurah],
                                                                    isMuallim = audioState.reciter.isMuallim,
                                                                    ayahHighlightBg = activeAudioAyahBg,
                                                                    activeWordBg = activeAudioWordBg,
                                                                    activeWordFg = activeAudioWordFg,
                                                                    applyAyahBg = true
                                                                )
                                                            } else {
                                                                val ayahStr = if (settings.showTashkeel) {
                                                                    ayah.textUthmani
                                                                } else {
                                                                    ArabicTextUtils.stripTashkeel(ayah.textUthmani)
                                                                }
                                                                val baseAnnotated = ArabicTextUtils.buildTajweedAnnotatedText(
                                                                    text = ayahStr,
                                                                    baseColor = palette.textPrimary,
                                                                    fontChoice = settings.arabicFont,
                                                                    enableTajweed = showTajweed
                                                                )
                                                                if (isLiveRadioAyah) {
                                                                    buildAnnotatedString {
                                                                        withStyle(SpanStyle(background = liveRadioHighlightBg)) {
                                                                            append(baseAnnotated)
                                                                        }
                                                                    }
                                                                } else {
                                                                    baseAnnotated
                                                                }
                                                            }
                                                            append(textSpan)
                                                            if (settings.showAyahNumbers) {
                                                                withStyle(
                                                                    SpanStyle(
                                                                        color = palette.accent,
                                                                        fontWeight = FontWeight.Bold,
                                                                        background = when {
                                                                            isPlayingThis -> activeAudioAyahBg
                                                                            isLiveRadioAyah -> liveRadioHighlightBg
                                                                            else -> Color.Unspecified
                                                                        }
                                                                    )
                                                                ) {
                                                                    append(" ﴿${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)}﴾ ")
                                                                }
                                                            } else {
                                                                append(" ")
                                                            }
                                                        }
                                                    } to emptyMap()
                                                }
                                                OutlinedQuranText(
                                                    annotatedText = fullPageText,
                                                    fontFamily = activeFontFamily,
                                                    fontWeight = activeFontWeight,
                                                    fontSize = fontSizeSp.sp,
                                                    lineHeight = (fontSizeSp * settings.displayDensity.lineHeightMultiplier).sp,
                                                    textAlign = effectiveTextAlign,
                                                    showOutline = settings.showLetterOutline,
                                                    outlineColor = letterOutlineColor,
                                                    inlineContent = pageInlineContent,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(bottom = 8.dp)
                                                )
                                            }
                                            // Interactive Ayah quick chips at bottom of Mushaf page
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                pageAyahs.forEach { ayah ->
                                                    val chipBookmark = bookmarksByAyah["${ayah.surahNumber}_${ayah.numberInSurah}"]?.firstOrNull()
                                                    val chipColor = chipBookmark?.let { Color(it.colorTagEnum().colorHex) } ?: palette.accent
                                                    Surface(
                                                        modifier = Modifier.combinedClickable(
                                                            onClick = {
                                                                viewModel.updateReadingSessionAyah(ayah)
                                                                if (settings.wordTapEnabled) {
                                                                    selectedAyahInitialTab = 0
                                                                    selectedAyah = ayah
                                                                }
                                                            },
                                                            onLongClick = {
                                                                viewModel.updateReadingSessionAyah(ayah)
                                                                quickMenuAyah = ayah
                                                            }
                                                        ),
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = if (chipBookmark != null) chipColor.copy(alpha = 0.15f) else palette.background.copy(alpha = 0.6f),
                                                        border = BorderStroke(0.7.dp, if (chipBookmark != null) chipColor else palette.border)
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            if (chipBookmark != null) {
                                                                Icon(
                                                                    imageVector = Icons.Filled.Bookmark,
                                                                    contentDescription = null,
                                                                    tint = chipColor,
                                                                    modifier = Modifier.size(12.dp)
                                                                )
                                                            }
                                                            Text(
                                                                text = "آية ${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)}",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = chipColor
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            val pageBookmark = pageBookmarksByPage[pageNum]
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "— صفحة ${ArabicTextUtils.toArabicDigits(pageNum)} —",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = palette.textSecondary
                                                )
                                                Surface(
                                                    modifier = Modifier
                                                        .clickable {
                                                            pageAyahs.firstOrNull()?.let { anchor ->
                                                                bookmarkModalRequest = BookmarkModalRequest(
                                                                    ayah = anchor,
                                                                    existing = pageBookmark,
                                                                    pageLevel = true
                                                                )
                                                            }
                                                        }
                                                        .testTag("page_bookmark_btn_$pageNum"),
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = pageBookmark?.let { Color(it.colorTagEnum().colorHex).copy(alpha = 0.16f) }
                                                        ?: palette.background.copy(alpha = 0.55f),
                                                    border = BorderStroke(
                                                        0.8.dp,
                                                        pageBookmark?.let { Color(it.colorTagEnum().colorHex) } ?: palette.border
                                                    )
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = if (pageBookmark != null) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                                            contentDescription = "إشارة للصفحة",
                                                            tint = pageBookmark?.let { Color(it.colorTagEnum().colorHex) } ?: palette.accent,
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Text(
                                                            text = if (pageBookmark != null) "صفحة محفوظة" else "حفظ الصفحة",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = pageBookmark?.let { Color(it.colorTagEnum().colorHex) } ?: palette.accent
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            // Flowing Continuous Scroll Mode with Audio Sync Highlighting & Live Tafsir
                            items(
                                items = detail.ayahs,
                                key = { "${it.surahNumber}_${it.numberInSurah}" }
                            ) { ayah ->
                                val isPlayingThis = shouldHighlightAudioWord &&
                                    audioState.surahNumber == ayah.surahNumber &&
                                    audioState.currentAyahNumber == ayah.numberInSurah
                                val isLiveRadioAyah = liveTrackedHighlight != null &&
                                    liveTrackedHighlight.surahNumber == ayah.surahNumber &&
                                    liveTrackedHighlight.ayahNumber == ayah.numberInSurah
                                val isFocused = targetAyah == ayah.numberInSurah
                                val ayahBookmarks = bookmarksByAyah["${ayah.surahNumber}_${ayah.numberInSurah}"].orEmpty()
                                val primaryBookmark = ayahBookmarks.firstOrNull()
                                val continuousCardColor by animateColorAsState(
                                    targetValue = when {
                                        isPlayingThis || isFocused -> palette.highlightAyahBg
                                        isLiveRadioAyah -> liveRadioHighlightBg
                                        else -> palette.surface
                                    },
                                    label = "continuous_ayah_bg"
                                )

                                IslamicOrnamentalFrame(
                                    frameStyle = effectiveFrameStyle,
                                    palette = palette,
                                    shape = MaterialTheme.shapes.medium,
                                    containerColor = continuousCardColor,
                                    showBackgroundPattern = settings.showDecorativeBg,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .combinedClickable(
                                            onClick = {
                                                viewModel.updateReadingSessionAyah(ayah)
                                                if (settings.wordTapEnabled) {
                                                    selectedAyahInitialTab = 0
                                                    selectedAyah = ayah
                                                }
                                            },
                                            onLongClick = {
                                                viewModel.updateReadingSessionAyah(ayah)
                                                quickMenuAyah = ayah
                                            }
                                        )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(settings.displayDensity.cardPaddingDp.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                if (settings.showAyahNumbers) {
                                                    AyahRosetteBadge(
                                                        number = ayah.numberInSurah,
                                                        accentColor = palette.accent,
                                                        textColor = palette.textPrimary
                                                    )
                                                }
                                                primaryBookmark?.let { bFav ->
                                                    val bColor = Color(bFav.colorTagEnum().colorHex)
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = bColor.copy(alpha = 0.16f),
                                                        border = BorderStroke(0.6.dp, bColor.copy(alpha = 0.55f))
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Filled.Bookmark,
                                                                contentDescription = bFav.colorTagEnum().shortLabel,
                                                                tint = bColor,
                                                                modifier = Modifier.size(12.dp)
                                                            )
                                                            Text(
                                                                text = bFav.colorTagEnum().shortLabel,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = bColor
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = "ص ${ArabicTextUtils.toArabicDigits(ayah.page)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.textSecondary,
                                                    modifier = Modifier.align(Alignment.CenterVertically)
                                                )
                                                IconButton(
                                                    onClick = {
                                                        bookmarkModalRequest = BookmarkModalRequest(
                                                            ayah = ayah,
                                                            existing = primaryBookmark,
                                                            pageLevel = false
                                                        )
                                                    },
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .testTag("ayah_bookmark_btn_${ayah.surahNumber}_${ayah.numberInSurah}")
                                                ) {
                                                    Icon(
                                                        imageVector = if (primaryBookmark != null) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                                        contentDescription = "إضافة إشارة مرجعية",
                                                        tint = primaryBookmark?.let { Color(it.colorTagEnum().colorHex) } ?: palette.textSecondary
                                                    )
                                                }
                                                IconButton(
                                                    onClick = {
                                                        selectedAyahInitialTab = 0
                                                        selectedAyah = ayah
                                                    },
                                                    modifier = Modifier.size(48.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                                        contentDescription = "عرض التفسير والخواطر",
                                                        tint = palette.textSecondary
                                                    )
                                                }
                                                IconButton(
                                                    onClick = {
                                                        viewModel.playSurahAyah(ayah.surahNumber, ayah.numberInSurah)
                                                    },
                                                    modifier = Modifier.size(48.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.PlayArrow,
                                                        contentDescription = "تشغيل الآية",
                                                        tint = palette.accent
                                                    )
                                                }
                                            }
                                        }

                                        if (ayah.numberInSurah == 1 && ayah.surahNumber != 1 && ayah.surahNumber != 9) {
                                            MushafBasmalaLine(
                                                settings = settings,
                                                fontFamily = activeFontFamily,
                                                fontWeight = activeFontWeight,
                                                fontSizeSp = fontSizeSp,
                                                textColor = palette.textPrimary,
                                                outlineColor = letterOutlineColor,
                                                showTajweed = showTajweed,
                                                basmalaTokens = tasmeeBasmalaBySurah[ayah.surahNumber].orEmpty(),
                                                tasmeeState = tasmeeUiState,
                                                activeWordColor = tasmeeActiveBlueColor,
                                                placeholderColor = palette.textSecondary
                                            )
                                        }
                                        val ayahStr = if (settings.showTashkeel) {
                                            ayah.textUthmani
                                        } else {
                                            ArabicTextUtils.stripTashkeel(ayah.textUthmani)
                                        }
                                        val (rendered, continuousInlineContent) = if (tasmeeUiState.isSessionActive) {
                                            TasmeeAnnotatedTextBuilder.buildAyahsTasmeeText(
                                                ayahs = listOf(ayah),
                                                tokensBySurahAyah = tasmeeTokensBySurahAyah,
                                                uiState = tasmeeUiState,
                                                showTashkeel = settings.showTashkeel,
                                                showAyahNumbers = false,
                                                confirmedColor = palette.textPrimary,
                                                activeColor = tasmeeActiveBlueColor,
                                                accentColor = palette.accent,
                                                placeholderColor = palette.textSecondary,
                                                fontSizeSp = fontSizeSp
                                            )
                                        } else if (isPlayingThis) {
                                            QuranWordSyncEngine.buildRecitedAyahAnnotatedText(
                                                rawText = ayah.textUthmani,
                                                showTashkeel = settings.showTashkeel,
                                                baseColor = palette.textPrimary,
                                                fontChoice = settings.arabicFont,
                                                enableTajweed = showTajweed,
                                                progressFraction = audioState.progressFraction,
                                                remoteSegments = surahWordSegments[ayah.numberInSurah],
                                                isMuallim = audioState.reciter.isMuallim,
                                                ayahHighlightBg = activeAudioAyahBg,
                                                activeWordBg = activeAudioWordBg,
                                                activeWordFg = activeAudioWordFg,
                                                applyAyahBg = false
                                            ) to emptyMap()
                                        } else {
                                            ArabicTextUtils.buildTajweedAnnotatedText(
                                                text = ayahStr,
                                                baseColor = palette.textPrimary,
                                                fontChoice = settings.arabicFont,
                                                enableTajweed = showTajweed
                                            ) to emptyMap()
                                        }
                                        OutlinedQuranText(
                                            annotatedText = rendered,
                                            fontFamily = activeFontFamily,
                                            fontWeight = activeFontWeight,
                                            fontSize = fontSizeSp.sp,
                                            lineHeight = (fontSizeSp * settings.displayDensity.lineHeightMultiplier).sp,
                                            textAlign = effectiveTextAlign,
                                            showOutline = settings.showLetterOutline,
                                            outlineColor = letterOutlineColor,
                                            inlineContent = continuousInlineContent,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 8.dp)
                                        )

                                        val editionText = activeEditionMap["${ayah.surahNumber}_${ayah.numberInSurah}"]
                                        val displayedUnderText = when {
                                            !editionText.isNullOrBlank() -> editionText
                                            settings.selectedTafsirEdition.isTranslation -> ayah.translationEn
                                            else -> ayah.tafsirMuyassar
                                        }
                                        if (showTranslation && displayedUnderText.isNotBlank()) {
                                            HorizontalDivider(color = palette.border.copy(alpha = 0.4f))
                                            Text(
                                                text = displayedUnderText,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontFamily = TafsirFontFamily,
                                                    fontSize = settings.tafsirFontSizeSp.sp,
                                                    lineHeight = (settings.tafsirFontSizeSp * 1.72f).sp,
                                                    letterSpacing = 0.sp,
                                                    textDirection = TextDirection.ContentOrRtl,
                                                    platformStyle = ArabicPlatformTextStyle,
                                                    lineHeightStyle = ArabicLineHeightStyle,
                                                    color = palette.textSecondary
                                                ),
                                                modifier = Modifier.padding(bottom = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Next/Prev Surah navigation footer
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                if (detail.info.number > 1) {
                                    OutlinedButton(
                                        onClick = { viewModel.loadSurah(detail.info.number - 1) },
                                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.5f))
                                    ) {
                                        Text("السورة السابقة", color = palette.accent)
                                    }
                                } else {
                                    Spacer(modifier = Modifier.width(1.dp))
                                }
                                if (detail.info.number < 114) {
                                    Button(
                                        onClick = { viewModel.loadSurah(detail.info.number + 1) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.accent,
                                            contentColor = DarkGoldText
                                        )
                                    ) {
                                        Text("السورة التالية")
                                    }
                                }
                            }
                        }
                    }
                }
            }

                MushafReadingSidebarsOverlay(
                    metrics = scopeMetrics,
                    palette = palette,
                    isVisible = !isLoading &&
                        surahDetail?.ayahs?.isNotEmpty() == true &&
                        settings.showReadingSidebars &&
                        !zenMode &&
                        !tasmeeUiState.isSessionActive,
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
                        val target = ReadingScopeProgressCalculator.targetAyahForMadinahSeek(
                            scope = settings.surahLoadMode,
                            fraction = fraction,
                            currentSurahNumber = anchorSurahNum,
                            currentAyahNumber = anchorAyahNum,
                            currentPageNumber = anchorPageNum
                        )
                        val openDetail = surahDetail
                        if (openDetail != null && target.surahNumber == openDetail.info.number) {
                            coroutineScope.launch {
                                when (browseMode) {
                                    BrowseMode.CONTINUOUS_SCROLL -> {
                                        val idx = openDetail.ayahs.indexOfFirst { it.numberInSurah == target.ayahNumber }
                                        if (idx >= 0) {
                                            listState.scrollToItem(idx + 1)
                                        }
                                    }
                                    BrowseMode.PAGE_BY_PAGE -> {
                                        val pages = openDetail.ayahs.groupBy { it.page }.toSortedMap().values.toList()
                                        val pIdx = pages.indexOfFirst { list -> list.any { it.numberInSurah == target.ayahNumber } }
                                        if (pIdx >= 0) {
                                            listState.scrollToItem(pIdx + 1)
                                        }
                                    }
                                    BrowseMode.SWIPE_UP -> {
                                        val idx = openDetail.ayahs.indexOfFirst { it.numberInSurah == target.ayahNumber }
                                        if (idx >= 0) {
                                            pagerState.scrollToPage(idx)
                                        }
                                    }
                                }
                                openDetail.ayahs.firstOrNull { it.numberInSurah == target.ayahNumber }?.let {
                                    viewModel.updateReadingSessionAyah(it)
                                }
                            }
                        } else {
                            viewModel.loadSurah(target.surahNumber, target.ayahNumber)
                        }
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

                if (tasmeeViewModel != null) {
                    TasmeeFloatingOverlay(
                        uiState = tasmeeUiState,
                        palette = palette,
                        isMushafReady = !isLoading && surahDetail?.ayahs?.isNotEmpty() == true,
                        zenMode = zenMode,
                        onStartTasmeeClick = {
                            val detail = surahDetail ?: return@TasmeeFloatingOverlay
                            val startAyah = detail.ayahs.firstOrNull { it.page == anchorPageNum }?.numberInSurah ?: anchorAyahNum
                            launchTasmeeWithPermissionCheck(
                                scope = TasmeeScope(
                                    type = TasmeeScopeType.CURRENT_PAGE,
                                    surahNumber = detail.info.number,
                                    startAyah = startAyah,
                                    endAyah = detail.info.ayahCount,
                                    pageNumber = anchorPageNum,
                                    juzNumber = detail.info.juzNumber
                                ),
                                startAyahNumber = startAyah,
                                overrideMode = null
                            )
                        },
                        onToggleMicOrStop = { tasmeeViewModel.toggleListeningOrStop() },
                        onResumeListening = {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                viewModel.audioPlayer.pause()
                                tasmeeViewModel.startListening()
                            } else {
                                pendingListenAfterPermission = true
                                recordAudioLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        onFinishAndSave = { tasmeeViewModel.stopAndSaveSession() },
                        onToggleDisplayMode = { tasmeeViewModel.toggleDisplayMode() },
                        onStepBack = { tasmeeViewModel.stepBack() },
                        onRestart = { tasmeeViewModel.restartFromBeginning() },
                        onOpenMistakes = { showTasmeeMistakesDialog = true },
                        onOpenBookOptions = { showTasmeeOptionsDialog = true }
                    )
                }
            }
        }
    }

    // Ayah Action Bottom Sheet
    selectedAyah?.let { ayah ->
        AyahDetailBottomSheet(
            ayah = ayah,
            viewModel = viewModel,
            tadabburState = tadabburState,
            activeEditionText = activeEditionMap["${ayah.surahNumber}_${ayah.numberInSurah}"],
            initialTab = selectedAyahInitialTab,
            onOpenBookmarkEditor = {
                val existing = bookmarksByAyah["${ayah.surahNumber}_${ayah.numberInSurah}"]?.firstOrNull()
                bookmarkModalRequest = BookmarkModalRequest(ayah = ayah, existing = existing, pageLevel = false)
            },
            onDismiss = {
                viewModel.clearTadabbur()
                selectedAyah = null
            },
            onPlayFromHere = {
                viewModel.playSurahAyah(ayah.surahNumber, ayah.numberInSurah)
                onOpenAudioPlayer()
                selectedAyah = null
            },
            onCopy = {
                ShareCardHelper.copyAyahText(context, ayah)
            },
            onShareCard = {
                ShareCardHelper.shareAyahAsImageCard(context, ayah)
            }
        )
    }

    // Long-press Quick Action Menu
    quickMenuAyah?.let { ayah ->
        val existingList = bookmarksByAyah["${ayah.surahNumber}_${ayah.numberInSurah}"].orEmpty()
        QuickAyahActionSheet(
            ayah = ayah,
            isAlreadyBookmarked = existingList.isNotEmpty(),
            onDismiss = { quickMenuAyah = null },
            onAddBookmark = {
                bookmarkModalRequest = BookmarkModalRequest(
                    ayah = ayah,
                    existing = existingList.firstOrNull(),
                    pageLevel = false
                )
            },
            onAddNote = {
                selectedAyahInitialTab = 3
                selectedAyah = ayah
            },
            onShareAyah = {
                ShareCardHelper.shareAyahAsImageCard(context, ayah)
            },
            onCopyAyah = {
                ShareCardHelper.copyAyahText(context, ayah)
            },
            onPlayRecitation = {
                viewModel.playSurahAyah(ayah.surahNumber, ayah.numberInSurah)
            },
            onShowTafsir = {
                selectedAyahInitialTab = 0
                selectedAyah = ayah
            }
        )
    }

    // Add / Edit Bookmark Modal
    bookmarkModalRequest?.let { req ->
        BookmarkEditorBottomSheet(
            surahNumber = req.ayah.surahNumber,
            surahName = req.ayah.surahName,
            ayahNumber = req.ayah.numberInSurah,
            pageNumber = req.ayah.page,
            ayahText = req.ayah.textUthmani,
            initialColorTag = req.existing?.colorTagEnum() ?: BookmarkColorTag.GREEN,
            initialNote = req.existing?.note.orEmpty(),
            initialPageLevel = req.pageLevel,
            existingBookmarkId = req.existing?.id,
            onDismiss = { bookmarkModalRequest = null },
            onSave = { colorTag, note, pageLevel ->
                viewModel.saveOrUpdateBookmark(
                    surahNumber = req.ayah.surahNumber,
                    surahName = req.ayah.surahName,
                    ayahNumber = req.ayah.numberInSurah,
                    pageNumber = req.ayah.page,
                    ayahText = req.ayah.textUthmani,
                    colorTag = colorTag,
                    note = note,
                    pageLevel = pageLevel,
                    existingId = req.existing?.id
                )
                bookmarkModalRequest = null
            }
        )
    }

    if (showTajweedLegendDialog) {
        com.example.tajweed.ui.TajweedColorLegendModal(
            showTajweedColors = showTajweed,
            onToggleShowTajweedColors = viewModel::setShowTajweed,
            onOpenFullGuide = onOpenTajweedGuide,
            onDismiss = { showTajweedLegendDialog = false }
        )
    }

    if (showTasmeeMistakesDialog) {
        TasmeeMistakesDialog(
            mistakes = tasmeeUiState.mistakesLog,
            onDismiss = { showTasmeeMistakesDialog = false }
        )
    }

    if (showTasmeeOptionsDialog && tasmeeViewModel != null) {
        TasmeeQuickOptionsDialog(
            uiState = tasmeeUiState,
            onSelectMode = { tasmeeViewModel.setDisplayMode(it) },
            onToggleStrict = { tasmeeViewModel.setStrictWordOrder(it) },
            onToggleSkipBasmala = { tasmeeViewModel.setAllowSkipBasmala(it) },
            onOpenTasmeeHub = onOpenTasmeeHub,
            onDismiss = { showTasmeeOptionsDialog = false }
        )
    }

    // Reader Settings Sheet
    if (showReaderSettings) {
        val settingsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showReaderSettings = false },
            sheetState = settingsSheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "إعدادات القراءة السريعة",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedButton(
                        onClick = {
                            showReaderSettings = false
                            onOpenFullSettings()
                        },
                        modifier = Modifier.testTag("mushaf_open_full_settings_btn")
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("الإعدادات الشاملة")
                    }
                }

                Text(
                    text = "الخط العربي",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ArabicFontChoice.entries.forEach { font ->
                        FilterChip(
                            selected = arabicFont == font,
                            onClick = { viewModel.setArabicFont(font) },
                            modifier = Modifier.testTag("mushaf_font_${font.name.lowercase()}"),
                            label = {
                                Text(
                                    text = font.arabicLabel,
                                    fontFamily = font.toFontFamily()
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }

                Text(
                    text = "وزن الخط",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ArabicFontWeightChoice.entries.forEach { weight ->
                        FilterChip(
                            selected = arabicFontWeight == weight,
                            onClick = { viewModel.setArabicFontWeight(weight) },
                            modifier = Modifier.testTag("mushaf_weight_${weight.name.lowercase()}"),
                            label = {
                                Text(
                                    text = weight.arabicLabel,
                                    fontWeight = weight.toComposeWeight()
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }

                Column {
                    Text(
                        text = "حجم الخط: ${ArabicTextUtils.toArabicDigits(fontSizeSp)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Slider(
                        value = fontSizeSp.toFloat(),
                        onValueChange = { viewModel.setFontSizeSp(it.toInt()) },
                        valueRange = 18f..70f,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }

                Text(
                    text = "الخلفية وألوان القراءة",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReaderTheme.entries.forEach { theme ->
                        FilterChip(
                            selected = readerTheme == theme,
                            onClick = { viewModel.setReaderTheme(theme) },
                            modifier = Modifier.testTag("mushaf_theme_${theme.name.lowercase()}"),
                            label = { Text(theme.arabicLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }

                if (readerTheme == ReaderTheme.CUSTOM_COLOR) {
                    CustomBackgroundColorPicker(
                        currentColorArgb = customBgColorArgb,
                        onColorSelected = { viewModel.setCustomBgColor(it) }
                    )
                }

                Text(
                    text = "الزخرفة والإطار",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IslamicFrameStyle.entries.forEach { style ->
                        FilterChip(
                            selected = frameStyle == style,
                            onClick = { viewModel.setFrameStyle(style) },
                            modifier = Modifier.testTag("mushaf_frame_${style.name.lowercase()}"),
                            label = { Text(style.arabicLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }

                HorizontalDivider()

                SettingSwitchRow(
                    title = "ألوان أحكام التجويد",
                    subtitle = "إظهار أو إخفاء تلوين الحروف والكلمات وفق أحكام التجويد أثناء القراءة.",
                    checked = showTajweed,
                    onCheckedChange = viewModel::setShowTajweed,
                    testTag = "setting_show_tajweed_quick"
                )
                SettingSwitchRow(
                    title = "إظهار التفسير / الترجمة أسفل كل آية",
                    checked = showTranslation,
                    onCheckedChange = viewModel::setShowTafsirUnderAyah
                )
                SettingSwitchRow(
                    title = "إبقاء الشاشة مضاءة أثناء القراءة",
                    checked = keepScreenOn,
                    onCheckedChange = viewModel::setKeepScreenOn
                )

                HorizontalDivider()

                Text(
                    text = "نطاق التقدم والأشرطة الجانبية",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SurahLoadMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.surahLoadMode == mode,
                            onClick = { viewModel.setSurahLoadMode(mode) },
                            modifier = Modifier.testTag("mushaf_scope_${mode.name.lowercase()}"),
                            label = { Text(mode.shortScopeLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }
                SettingSwitchRow(
                    title = "إظهار شريطي السرعة والتقدم الجانبيين",
                    checked = settings.showReadingSidebars,
                    onCheckedChange = viewModel::setShowReadingSidebars
                )
                SettingSwitchRow(
                    title = "إخفاء الشريطين تلقائياً أثناء التركيز",
                    checked = settings.autoHideReadingSidebars,
                    onCheckedChange = viewModel::setAutoHideReadingSidebars
                )
                Column {
                    Text(
                        text = "سرعة التمرير التلقائي: ${ReadingScopeProgressCalculator.formatSpeedBadge(settings.autoScrollSpeed)} (${ReadingScopeProgressCalculator.speedCategoryLabel(settings.autoScrollSpeed)})",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Slider(
                        value = settings.autoScrollSpeed,
                        onValueChange = { viewModel.setAutoScrollSpeed(it) },
                        valueRange = ReadingScopeProgressCalculator.MIN_SCROLL_SPEED..ReadingScopeProgressCalculator.MAX_SCROLL_SPEED,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }

            Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun MushafBasmalaLine(
    settings: AppSettings,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    fontSizeSp: Int,
    textColor: Color,
    outlineColor: Color,
    showTajweed: Boolean,
    basmalaTokens: List<TasmeeWordToken> = emptyList(),
    tasmeeState: TasmeeUiState? = null,
    activeWordColor: Color = Color(0xFF1565C0),
    placeholderColor: Color = textColor,
    modifier: Modifier = Modifier
) {
    val basmalaText = if (settings.showTashkeel) {
        "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
    } else {
        "بسم الله الرحمن الرحيم"
    }
    val (annotated, inlineContent) = if (tasmeeState != null && tasmeeState.isSessionActive && basmalaTokens.isNotEmpty()) {
        TasmeeAnnotatedTextBuilder.buildBasmalaTasmeeText(
            basmalaTokens = basmalaTokens,
            uiState = tasmeeState,
            showTashkeel = settings.showTashkeel,
            confirmedColor = textColor,
            activeColor = activeWordColor,
            placeholderColor = placeholderColor,
            fontSizeSp = fontSizeSp
        )
    } else {
        ArabicTextUtils.buildTajweedAnnotatedText(
            text = basmalaText,
            baseColor = textColor,
            fontChoice = settings.arabicFont,
            enableTajweed = showTajweed
        ) to emptyMap()
    }
    OutlinedQuranText(
        annotatedText = annotated,
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        fontSize = fontSizeSp.sp,
        lineHeight = (fontSizeSp * settings.displayDensity.lineHeightMultiplier).sp,
        textAlign = TextAlign.Center,
        showOutline = settings.showLetterOutline,
        outlineColor = outlineColor,
        inlineContent = inlineContent,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 14.dp)
            .testTag("mushaf_page_basmala")
    )
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .let { if (testTag != null) it.testTag(testTag) else it },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AyahDetailBottomSheet(
    ayah: Ayah,
    viewModel: QuranViewModel,
    tadabburState: AiUiState<String>,
    activeEditionText: String?,
    initialTab: Int = 0,
    onOpenBookmarkEditor: () -> Unit = {},
    onDismiss: () -> Unit,
    onPlayFromHere: () -> Unit,
    onCopy: () -> Unit,
    onShareCard: () -> Unit
) {
    val settings = LocalAppSettings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember(ayah, initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 3)) }
    var noteInput by remember { mutableStateOf("") }
    var noteTag by remember { mutableStateOf("تدبر") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "سورة ${ayah.surahName} • الآية ${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)}",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            val sheetAyahRaw = "﴿${if (settings.showTashkeel) ayah.textUthmani else ArabicTextUtils.stripTashkeel(ayah.textUthmani)}﴾"
            Text(
                text = ArabicTextUtils.buildTajweedAnnotatedText(
                    text = sheetAyahRaw,
                    baseColor = MaterialTheme.colorScheme.onSurface,
                    fontChoice = settings.arabicFont,
                    enableTajweed = settings.showTajweed
                ),
                style = com.example.ui.theme.quranTextStyle(
                    fontFamily = settings.arabicFont.toFontFamily(),
                    fontWeight = if (settings.isQuranTextBold) settings.arabicFontWeight.toComposeWeight() else FontWeight.Normal,
                    fontSize = 20.sp,
                    lineHeight = 39.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            )

            // Quick Actions
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onPlayFromHere,
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = DarkGoldText),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("استماع")
                }
                OutlinedButton(
                    onClick = {
                        viewModel.playAyahRange(ayah.surahNumber, ayah.numberInSurah, ayah.numberInSurah, settings.ayahRepeatCount)
                        onDismiss()
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.Repeat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("تكرار ${ArabicTextUtils.toArabicDigits(settings.ayahRepeatCount)}×")
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenBookmarkEditor()
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("sheet_open_bookmark_editor_btn")
                ) {
                    Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("إشارة مع ملاحظة")
                }
                OutlinedButton(
                    onClick = { viewModel.markDailyWirdBookmark(ayah) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("sheet_mark_wird_btn")
                ) {
                    Icon(Icons.Filled.Bookmark, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("علامة الورد اليومي")
                }
                OutlinedButton(
                    onClick = onShareCard,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("بطاقة مشاركة")
                }
                OutlinedButton(
                    onClick = onCopy,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("نسخ")
                }
            }

            // Categorized Bookmarks
            Text(
                text = "حفظ علامة مرجعية:",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BookmarkType.entries.forEach { type ->
                    FilterChip(
                        selected = false,
                        onClick = { viewModel.saveBookmark(ayah, type) },
                        label = { Text(type.arabicLabel) },
                        leadingIcon = {
                            Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    )
                }
            }

            HorizontalDivider()

            val tabs = listOf("التفسير", "المعاني والترجمة", "التدبر الذكي", "خاطرة")
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = {
                            selectedTab = idx
                            if (idx == 2 && tadabburState is AiUiState.Idle) {
                                viewModel.requestAyahTadabbur(ayah)
                            }
                        },
                        text = { Text(label, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    val tafsirBody = when {
                        !activeEditionText.isNullOrBlank() -> activeEditionText
                        settings.selectedTafsirEdition.isTranslation -> ayah.translationEn
                        else -> ayah.tafsirMuyassar
                    }.ifBlank { "التفسير الميسر — مجمع الملك فهد لطباعة المصحف الشريف." }

                    Text(
                        text = tafsirBody,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = TafsirFontFamily,
                            fontSize = settings.tafsirFontSizeSp.sp,
                            lineHeight = (settings.tafsirFontSizeSp * 1.75f).sp,
                            letterSpacing = 0.sp,
                            textDirection = TextDirection.ContentOrRtl,
                            platformStyle = ArabicPlatformTextStyle,
                            lineHeightStyle = ArabicLineHeightStyle,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Text(
                        text = "المصدر: ${settings.selectedTafsirEdition.arabicLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (settings.showMutashabihat) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Text(
                                text = "المتشابهات اللفظية مفعّلة: اضغط على تبويب التدبر الذكي لاستكشاف المواضع المتشابهة في السور الأخرى.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
                1 -> {
                    Text(
                        text = "مصدر المفردات: ${settings.wordMeaningSource.arabicLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (ayah.wordMeaning.isNotBlank()) {
                        Text(
                            text = "معاني الكلمات: ${ayah.wordMeaning}",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = TafsirFontFamily,
                                fontSize = settings.tafsirFontSizeSp.sp,
                                lineHeight = (settings.tafsirFontSizeSp * 1.75f).sp,
                                letterSpacing = 0.sp,
                                textDirection = TextDirection.Rtl,
                                platformStyle = ArabicPlatformTextStyle,
                                lineHeightStyle = ArabicLineHeightStyle,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                    Text(
                        text = ayah.translationEn.ifBlank { "Sahih International English Translation" },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                2 -> {
                    when (tadabburState) {
                        AiUiState.Idle, AiUiState.Loading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.primary)
                                Text("جاري استحضار لطائف التدبر وأسباب النزول...")
                            }
                        }
                        is AiUiState.Streaming -> {
                            Text(
                                text = tadabburState.partialText,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = TafsirFontFamily,
                                    fontSize = settings.tafsirFontSizeSp.sp,
                                    lineHeight = (settings.tafsirFontSizeSp * 1.75f).sp,
                                    letterSpacing = 0.sp,
                                    textDirection = TextDirection.Rtl,
                                    platformStyle = ArabicPlatformTextStyle,
                                    lineHeightStyle = ArabicLineHeightStyle
                                )
                            )
                        }
                        is AiUiState.Success -> {
                            Text(
                                text = tadabburState.data,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = TafsirFontFamily,
                                    fontSize = settings.tafsirFontSizeSp.sp,
                                    lineHeight = (settings.tafsirFontSizeSp * 1.75f).sp,
                                    letterSpacing = 0.sp,
                                    textDirection = TextDirection.Rtl,
                                    platformStyle = ArabicPlatformTextStyle,
                                    lineHeightStyle = ArabicLineHeightStyle
                                )
                            )
                        }
                        is AiUiState.Error -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(tadabburState.message, color = MaterialTheme.colorScheme.error)
                                OutlinedButton(onClick = { viewModel.requestAyahTadabbur(ayah) }) {
                                    Text("إعادة المحاولة")
                                }
                            }
                        }
                    }
                }
                3 -> {
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        label = { Text("اكتب خاطرتك أو تأملك في الآية") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("تدبر", "حفظ", "دعاء", "عمل بالآية").forEach { tag ->
                            FilterChip(
                                selected = noteTag == tag,
                                onClick = { noteTag = tag },
                                label = { Text(tag) }
                            )
                        }
                    }
                    Button(
                        onClick = {
                            if (noteInput.isNotBlank()) {
                                viewModel.saveAyahNote(ayah, noteInput, noteTag)
                                noteInput = ""
                            }
                        },
                        enabled = noteInput.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = DarkGoldText),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.NoteAdd, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("حفظ في دفتر التدبر")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
