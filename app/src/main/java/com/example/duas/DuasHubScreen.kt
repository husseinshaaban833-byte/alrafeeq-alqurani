package com.example.duas

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.husseinshaaban.rafiqquran.R
import com.example.ui.theme.CalligraphyFontFamily
import com.example.util.ArabicTextUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@Composable
fun DuasHubScreen(
    viewModel: DuasViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val onCopy: (DuaEntry) -> Unit = { entry ->
        DuaCardSharer.copyDuaText(context, entry)
        Toast.makeText(context, "تم نسخ الدعاء مع مصدره", Toast.LENGTH_SHORT).show()
    }
    val onShareText: (DuaEntry) -> Unit = { entry ->
        DuaCardSharer.shareDuaText(context, entry)
    }
    val onShareImage: (DuaEntry) -> Unit = { entry ->
        DuaCardSharer.shareDuaAsImageCard(context, entry)
    }

    val activeDetail = state.activeDetail
    if (activeDetail != null) {
        BackHandler { viewModel.closeDetail() }
        val entries = remember(activeDetail, state.catalog, state.favoriteIds, state.recentReadIds) {
            viewModel.entriesForDetail(activeDetail)
        }
        DuasDetailListScreen(
            selection = activeDetail,
            entries = entries,
            state = state,
            onBack = { viewModel.closeDetail() },
            onAdjustFontSize = { viewModel.adjustFontSize(it) },
            onToggleSidebars = { viewModel.toggleReadingSidebars() },
            onSpeedChange = { viewModel.setAutoScrollSpeed(it) },
            onToggleFavorite = { viewModel.toggleFavorite(it) },
            onCopy = onCopy,
            onShareText = onShareText,
            onShareImage = onShareImage,
            onMarkRead = { viewModel.markRead(it) }
        )
        return
    }

    BackHandler { onBack() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("duas_hub_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            DuasTopHeader(
                title = stringResource(R.string.duas_title),
                subtitle = state.catalog?.let {
                    "${ArabicTextUtils.toArabicDigits(it.books.size)} مصادر معتمدة • ${ArabicTextUtils.toArabicDigits(it.entries.size)} دعاء"
                } ?: stringResource(R.string.duas_subtitle),
                showSidebars = state.showReadingSidebars,
                onBack = onBack,
                onToggleSidebars = { viewModel.toggleReadingSidebars() },
                onDecreaseFont = { viewModel.adjustFontSize(-1) },
                onIncreaseFont = { viewModel.adjustFontSize(1) }
            )

            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("duas_search_input"),
                placeholder = { Text(stringResource(R.string.duas_search_hint)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.searchQuery.isNotBlank()) {
                        IconButton(
                            onClick = { viewModel.updateSearchQuery("") },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("duas_search_clear")
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "مسح البحث")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )

            when {
                state.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator()
                            Text("جارٍ تحميل الأدعية والمصادر...")
                        }
                    }
                }

                state.errorMessage != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = state.errorMessage ?: "حدث خطأ أثناء التحميل",
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                state.searchQuery.isNotBlank() -> {
                    val catalog = state.catalog
                    val matchedEntries = remember(state.searchQuery, catalog) {
                        viewModel.searchEntries(state.searchQuery)
                    }
                    val matchedCategories = remember(state.searchQuery, catalog) {
                        viewModel.searchCategories(state.searchQuery)
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (matchedCategories.isNotEmpty()) {
                            item {
                                Text(
                                    text = "التصنيفات المطابقة (${ArabicTextUtils.toArabicDigits(matchedCategories.size)})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(6.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(matchedCategories, key = { "scat_${it.id}" }) { cat ->
                                        FilterChip(
                                            selected = false,
                                            onClick = {
                                                viewModel.openDetail(
                                                    DuasDetailSelection.Category(cat.id, cat.title, cat.subtitle)
                                                )
                                            },
                                            modifier = Modifier.heightIn(min = 48.dp),
                                            label = {
                                                Text(
                                                    text = cat.title,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = "نتائج الأدعية (${ArabicTextUtils.toArabicDigits(matchedEntries.size)})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (matchedEntries.isEmpty()) {
                            item {
                                EmptyDuasMessage(
                                    title = "لا توجد نتائج مطابقة",
                                    subtitle = "جرّب البحث بكلمة أخرى مع أو بدون تشكيل، أو باسم الراوي أو المصدر."
                                )
                            }
                        } else {
                            items(matchedEntries, key = { it.id }) { entry ->
                                DuaEntryCard(
                                    entry = entry,
                                    isFavorite = state.favoriteIds.contains(entry.id),
                                    fontSizeOffsetSp = state.fontSizeOffsetSp,
                                    onToggleFavorite = { viewModel.toggleFavorite(entry.id) },
                                    onCopy = { onCopy(entry) },
                                    onShareText = { onShareText(entry) },
                                    onShareImage = { onShareImage(entry) },
                                    onReadInteract = { viewModel.markRead(entry.id) }
                                )
                            }
                        }
                    }
                }

                else -> {
                    val catalog = state.catalog ?: return@Column
                    ScrollableTabRow(
                        selectedTabIndex = state.selectedTab.ordinal,
                        edgePadding = 12.dp,
                        containerColor = MaterialTheme.colorScheme.background
                    ) {
                        DuasBrowseTab.entries.forEach { tab ->
                            val countSuffix = when (tab) {
                                DuasBrowseTab.BOOKS -> " (${ArabicTextUtils.toArabicDigits(catalog.books.size)})"
                                DuasBrowseTab.CATEGORIES -> " (${ArabicTextUtils.toArabicDigits(catalog.categories.size)})"
                                DuasBrowseTab.FAVORITES -> if (state.favoriteIds.isNotEmpty()) " (${ArabicTextUtils.toArabicDigits(state.favoriteIds.size)})" else ""
                                DuasBrowseTab.RECENT -> if (state.recentReadIds.isNotEmpty()) " (${ArabicTextUtils.toArabicDigits(state.recentReadIds.size)})" else ""
                                DuasBrowseTab.ALL -> " (${ArabicTextUtils.toArabicDigits(catalog.entries.size)})"
                            }
                            Tab(
                                selected = state.selectedTab == tab,
                                onClick = { viewModel.selectTab(tab) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("duas_tab_${tab.name.lowercase()}"),
                                text = {
                                    Text(
                                        text = tab.label + countSuffix,
                                        maxLines = 1,
                                        fontWeight = if (state.selectedTab == tab) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            )
                        }
                    }

                    when (state.selectedTab) {
                        DuasBrowseTab.BOOKS -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    DuasBannerCard(
                                        catalog = catalog,
                                        onBrowseAll = { viewModel.openDetail(DuasDetailSelection.AllDuas) }
                                    )
                                }
                                items(catalog.books, key = { it.sourceId }) { book ->
                                    DuaBookCard(
                                        book = book,
                                        onClick = {
                                            viewModel.openDetail(
                                                DuasDetailSelection.Book(
                                                    sourceId = book.sourceId,
                                                    title = book.title,
                                                    subtitle = book.author
                                                )
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        DuasBrowseTab.CATEGORIES -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(catalog.categories, key = { it.id }) { cat ->
                                    DuaCategoryCard(
                                        category = cat,
                                        onClick = {
                                            viewModel.openDetail(
                                                DuasDetailSelection.Category(cat.id, cat.title, cat.subtitle)
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        DuasBrowseTab.FAVORITES -> {
                            val favEntries = remember(state.favoriteIds, catalog) {
                                viewModel.entriesForDetail(DuasDetailSelection.AllFavorites)
                            }
                            DuaEntryLazyList(
                                entries = favEntries,
                                state = state,
                                keyPrefix = "fav_",
                                emptyTitle = "لا توجد أدعية في المفضلة بعد",
                                emptySubtitle = "اضغط على أيقونة القلب بجانب أي دعاء لحفظه هنا والرجوع إليه سريعاً.",
                                showSidebars = state.showReadingSidebars,
                                autoScrollSpeed = state.autoScrollSpeed,
                                onSpeedChange = { viewModel.setAutoScrollSpeed(it) },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onCopy = onCopy,
                                onShareText = onShareText,
                                onShareImage = onShareImage,
                                onMarkRead = { viewModel.markRead(it) }
                            )
                        }

                        DuasBrowseTab.RECENT -> {
                            val recentEntries = remember(state.recentReadIds, catalog) {
                                viewModel.entriesForDetail(DuasDetailSelection.AllRecent)
                            }
                            DuaEntryLazyList(
                                entries = recentEntries,
                                state = state,
                                keyPrefix = "rec_",
                                emptyTitle = "لم تقرأ أي دعاء بعد",
                                emptySubtitle = "ستظهر هنا الأدعية التي تتصفحها أو تنسخها أو تشاركها تلقائياً.",
                                showSidebars = state.showReadingSidebars,
                                autoScrollSpeed = state.autoScrollSpeed,
                                onSpeedChange = { viewModel.setAutoScrollSpeed(it) },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onCopy = onCopy,
                                onShareText = onShareText,
                                onShareImage = onShareImage,
                                onMarkRead = { viewModel.markRead(it) }
                            )
                        }

                        DuasBrowseTab.ALL -> {
                            DuaEntryLazyList(
                                entries = catalog.entries,
                                state = state,
                                keyPrefix = "all_",
                                emptyTitle = "لا توجد أدعية",
                                emptySubtitle = "",
                                showSidebars = state.showReadingSidebars,
                                autoScrollSpeed = state.autoScrollSpeed,
                                onSpeedChange = { viewModel.setAutoScrollSpeed(it) },
                                onToggleFavorite = { viewModel.toggleFavorite(it) },
                                onCopy = onCopy,
                                onShareText = onShareText,
                                onShareImage = onShareImage,
                                onMarkRead = { viewModel.markRead(it) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DuaEntryLazyList(
    entries: List<DuaEntry>,
    state: DuasUiState,
    keyPrefix: String,
    emptyTitle: String,
    emptySubtitle: String,
    showSidebars: Boolean,
    autoScrollSpeed: Float,
    onSpeedChange: (Float) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCopy: (DuaEntry) -> Unit,
    onShareText: (DuaEntry) -> Unit,
    onShareImage: (DuaEntry) -> Unit,
    onMarkRead: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val isUserDragging by listState.interactionSource.collectIsDraggedAsState()

    var isAutoScrolling by remember(keyPrefix) { mutableStateOf(false) }
    var sidebarsExpanded by remember(keyPrefix) { mutableStateOf(true) }
    var sidebarInteractionNonce by remember { mutableIntStateOf(0) }

    val latestSpeed by rememberUpdatedState(autoScrollSpeed)
    val latestIsUserDragging by rememberUpdatedState(isUserDragging)
    val totalCount = entries.size

    LaunchedEffect(showSidebars, totalCount) {
        if (!showSidebars || totalCount <= 0) {
            isAutoScrolling = false
        }
    }

    // Auto-collapse sidebars to slim translucent handles after 5.5s idle (matching the text Mushaf)
    LaunchedEffect(showSidebars, sidebarsExpanded, isAutoScrolling, sidebarInteractionNonce) {
        if (showSidebars && sidebarsExpanded && !isAutoScrolling) {
            delay(5500L)
            sidebarsExpanded = false
        }
    }

    // Smooth frame-synced auto-scroll loop driven by the right-edge speed rail
    LaunchedEffect(isAutoScrolling, listState, totalCount) {
        if (!isAutoScrolling || totalCount <= 0) return@LaunchedEffect
        var lastFrameNanos = 0L
        val basePxPerSecond = 46f
        while (isActive) {
            val deltaPx = withFrameNanos { frameNanos ->
                if (lastFrameNanos == 0L || latestIsUserDragging) {
                    lastFrameNanos = frameNanos
                    0f
                } else {
                    val dtSec = ((frameNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    lastFrameNanos = frameNanos
                    basePxPerSecond * latestSpeed * dtSec
                }
            }
            if (latestIsUserDragging) {
                delay(120L)
                lastFrameNanos = 0L
                continue
            }
            if (deltaPx > 0f) {
                if (!listState.canScrollForward) {
                    isAutoScrolling = false
                    break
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

    val progressState by remember(listState, totalCount) {
        derivedStateOf {
            when {
                totalCount <= 0 -> 0 to 0f
                totalCount == 1 -> 0 to 1f
                !listState.canScrollForward -> (totalCount - 1) to 1f
                else -> {
                    val firstIdx = listState.firstVisibleItemIndex.coerceIn(0, totalCount - 1)
                    val firstVisible = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.index == firstIdx }
                    val intra = if (firstVisible != null && firstVisible.size > 0) {
                        (listState.firstVisibleItemScrollOffset.toFloat() / firstVisible.size.toFloat()).coerceIn(0f, 0.99f)
                    } else {
                        0f
                    }
                    val fraction = ((firstIdx + intra) / (totalCount - 1).coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                    firstIdx to fraction
                }
            }
        }
    }

    val metrics = remember(totalCount, progressState, autoScrollSpeed) {
        DuasReadingProgressCalculator.compute(
            totalCount = totalCount,
            currentIndex = progressState.first,
            progressFraction = progressState.second,
            speedMultiplier = autoScrollSpeed
        )
    }

    val horizontalPadding by animateDpAsState(
        targetValue = if (showSidebars && totalCount > 0 && sidebarsExpanded) 48.dp else 16.dp,
        animationSpec = tween(220),
        label = "duas_list_horizontal_padding"
    )

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("duas_entry_list"),
            contentPadding = PaddingValues(
                start = horizontalPadding,
                end = horizontalPadding,
                top = 16.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (entries.isEmpty()) {
                item {
                    EmptyDuasMessage(title = emptyTitle, subtitle = emptySubtitle)
                }
            } else {
                items(entries, key = { "$keyPrefix${it.id}" }) { entry ->
                    DuaEntryCard(
                        entry = entry,
                        isFavorite = state.favoriteIds.contains(entry.id),
                        fontSizeOffsetSp = state.fontSizeOffsetSp,
                        onToggleFavorite = { onToggleFavorite(entry.id) },
                        onCopy = { onCopy(entry) },
                        onShareText = { onShareText(entry) },
                        onShareImage = { onShareImage(entry) },
                        onReadInteract = { onMarkRead(entry.id) }
                    )
                }
            }
        }

        DuasReadingSidebarsOverlay(
            metrics = metrics,
            isVisible = showSidebars && totalCount > 0,
            isExpanded = sidebarsExpanded,
            isAutoScrolling = isAutoScrolling,
            autoScrollSpeed = autoScrollSpeed,
            onToggleAutoScroll = {
                isAutoScrolling = !isAutoScrolling
                sidebarInteractionNonce++
            },
            onSpeedChange = { speed ->
                onSpeedChange(speed)
                sidebarInteractionNonce++
            },
            onSeekFraction = { fraction ->
                val targetIndex = DuasReadingProgressCalculator.targetIndexForSeek(totalCount, fraction)
                coroutineScope.launch {
                    listState.scrollToItem(targetIndex)
                }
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
}

@Composable
private fun DuasDetailListScreen(
    selection: DuasDetailSelection,
    entries: List<DuaEntry>,
    state: DuasUiState,
    onBack: () -> Unit,
    onAdjustFontSize: (Int) -> Unit,
    onToggleSidebars: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCopy: (DuaEntry) -> Unit,
    onShareText: (DuaEntry) -> Unit,
    onShareImage: (DuaEntry) -> Unit,
    onMarkRead: (String) -> Unit
) {
    val title = when (selection) {
        is DuasDetailSelection.Book -> selection.title
        is DuasDetailSelection.Category -> selection.title
        DuasDetailSelection.AllFavorites -> "المفضلة"
        DuasDetailSelection.AllRecent -> "آخر قراءة"
        DuasDetailSelection.AllDuas -> "جميع الأدعية"
    }
    val subtitle = "${ArabicTextUtils.toArabicDigits(entries.size)} دعاء • نص كامل بالتشكيل والمصدر"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("duas_detail_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            DuasTopHeader(
                title = title,
                subtitle = subtitle,
                showSidebars = state.showReadingSidebars,
                onBack = onBack,
                onToggleSidebars = onToggleSidebars,
                onDecreaseFont = { onAdjustFontSize(-1) },
                onIncreaseFont = { onAdjustFontSize(1) }
            )

            DuaEntryLazyList(
                entries = entries,
                state = state,
                keyPrefix = "det_",
                emptyTitle = "لا توجد أدعية في هذا القسم",
                emptySubtitle = "اختر مصدراً أو تصنيفاً آخر لعرض الأدعية المتاحة.",
                showSidebars = state.showReadingSidebars,
                autoScrollSpeed = state.autoScrollSpeed,
                onSpeedChange = onSpeedChange,
                onToggleFavorite = onToggleFavorite,
                onCopy = onCopy,
                onShareText = onShareText,
                onShareImage = onShareImage,
                onMarkRead = onMarkRead,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun DuasTopHeader(
    title: String,
    subtitle: String,
    showSidebars: Boolean,
    onBack: () -> Unit,
    onToggleSidebars: () -> Unit,
    onDecreaseFont: () -> Unit,
    onIncreaseFont: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("duas_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "رجوع",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = CalligraphyFontFamily,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onToggleSidebars,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("duas_sidebars_toggle_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.Speed,
                    contentDescription = if (showSidebars) "إخفاء شريطي القراءة" else "إظهار شريطي القراءة",
                    tint = if (showSidebars) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onDecreaseFont,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("duas_font_dec_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.TextDecrease,
                    contentDescription = "تصغير الخط",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onIncreaseFont,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("duas_font_inc_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.TextIncrease,
                    contentDescription = "تكبير الخط",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DuasBannerCard(
    catalog: DuasCatalog,
    onBrowseAll: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_dua_hands),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.duas_banner_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "${ArabicTextUtils.toArabicDigits(catalog.books.size)} كتب ومجموعات • ${ArabicTextUtils.toArabicDigits(catalog.entries.size)} دعاء موثق",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
            Text(
                text = "أدعية كاملة من القرآن الكريم والسنة النبوية الصحيحة منقولة بأمانة بالتشكيل والرواة والتخريج، مع إمكانية البحث والمفضلة ومشاركة البطاقة المصورة.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
            )
            Button(
                onClick = onBrowseAll,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("duas_browse_all_btn")
            ) {
                Text("تصفح جميع الأدعية (${ArabicTextUtils.toArabicDigits(catalog.entries.size)})")
            }
        }
    }
}
