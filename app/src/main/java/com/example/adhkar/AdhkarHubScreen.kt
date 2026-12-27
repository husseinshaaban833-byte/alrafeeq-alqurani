package com.example.adhkar

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Spa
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.LazyColumnWithReadingSidebars
import com.example.ui.components.ProvideSectionSidebarSettings
import com.example.ui.components.SectionSidebarsToggleButton
import com.example.ui.components.rememberSectionSidebarSettings
import com.example.ui.theme.CalligraphyFontFamily
import com.example.util.ArabicTextUtils

@Composable
fun AdhkarHubScreen(
    viewModel: AdhkarViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val sidebarSettings = rememberSectionSidebarSettings()

    val copyEntry: (AdhkarEntry) -> Unit = { entry ->
        val text = AdhkarViewModel.buildShareText(entry)
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(entry.title, text))
        Toast.makeText(context, "تم نسخ الذكر مع مصدره", Toast.LENGTH_SHORT).show()
    }

    val shareEntry: (AdhkarEntry) -> Unit = { entry ->
        val text = AdhkarViewModel.buildShareText(entry)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            putExtra(Intent.EXTRA_SUBJECT, entry.title)
        }
        runCatching {
            context.startActivity(Intent.createChooser(sendIntent, "مشاركة الذكر"))
        }
    }

    ProvideSectionSidebarSettings(sidebarSettings) {
    val activeDetail = state.activeDetail
    if (activeDetail != null) {
        BackHandler { viewModel.closeDetail() }
        val entries = remember(activeDetail, state.catalog, state.favoriteIds, state.recentReadIds) {
            viewModel.entriesForDetail(activeDetail)
        }
        AdhkarDetailListScreen(
            selection = activeDetail,
            entries = entries,
            state = state,
            onBack = { viewModel.closeDetail() },
            onAdjustFontSize = { viewModel.adjustFontSize(it) },
            onToggleFavorite = { viewModel.toggleFavorite(it) },
            onIncrementPart = { entry, part -> viewModel.incrementRepeatPart(entry, part) },
            onResetCounter = { viewModel.resetEntryCounter(it) },
            onCopy = copyEntry,
            onShare = shareEntry,
            onMarkRead = { viewModel.markRead(it) }
        )
        return@ProvideSectionSidebarSettings
    }

    BackHandler { onBack() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("adhkar_hub_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            // Top bar
            AdhkarTopHeader(
                title = "الأذكار",
                subtitle = state.catalog?.let {
                    "حصن المسلم • ${ArabicTextUtils.toArabicDigits(it.chapters.size - 1)} باباً • ${ArabicTextUtils.toArabicDigits(it.entries.count { e -> e.itemNumber != null })} ذكراً"
                } ?: "حصن المسلم من أذكار الكتاب والسنة",
                onBack = onBack,
                onDecreaseFont = { viewModel.adjustFontSize(-1) },
                onIncreaseFont = { viewModel.adjustFontSize(1) }
            )

            // Search bar
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("adhkar_search_input"),
                placeholder = { Text("ابحث في الأذكار أو الأبواب أو المصادر...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.searchQuery.isNotBlank()) {
                        IconButton(
                            onClick = { viewModel.updateSearchQuery("") },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("adhkar_search_clear")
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
                            Text("جارٍ تحميل أذكار حصن المسلم كاملة...")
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
                    val matchedChapters = remember(state.searchQuery, catalog) {
                        viewModel.searchChapters(state.searchQuery)
                    }
                    LazyColumnWithReadingSidebars(
                        sectionLabel = "البحث",
                        contentKey = "adhkar_search_${state.searchQuery}",
                        modifier = Modifier.fillMaxSize(),
                        topPadding = 16.dp,
                        bottomPadding = 24.dp,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        testTagPrefix = "adhkar"
                    ) {
                        if (matchedChapters.isNotEmpty()) {
                            item {
                                Text(
                                    text = "الأبواب المطابقة (${ArabicTextUtils.toArabicDigits(matchedChapters.size)})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.height(6.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(matchedChapters, key = { "sch_${it.number}" }) { ch ->
                                        FilterChip(
                                            selected = false,
                                            onClick = {
                                                viewModel.openDetail(
                                                    AdhkarDetailSelection.Chapter(ch.number, ch.title)
                                                )
                                            },
                                            modifier = Modifier.heightIn(min = 48.dp),
                                            label = {
                                                Text(
                                                    text = if (ch.number == 0) ch.title else "${ArabicTextUtils.toArabicDigits(ch.number)}. ${ch.title}",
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
                                text = "نتائج الأذكار (${ArabicTextUtils.toArabicDigits(matchedEntries.size)})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (matchedEntries.isEmpty()) {
                            item {
                                EmptyAdhkarMessage(
                                    title = "لا توجد نتائج مطابقة",
                                    subtitle = "جرّب البحث بكلمة أخرى مع أو بدون تشكيل، أو برقم الذكر."
                                )
                            }
                        } else {
                            items(matchedEntries, key = { it.id }) { entry ->
                                AdhkarEntryCard(
                                    entry = entry,
                                    isFavorite = state.favoriteIds.contains(entry.id),
                                    repeatProgress = state.repeatProgress,
                                    fontSizeOffsetSp = state.fontSizeOffsetSp,
                                    onToggleFavorite = { viewModel.toggleFavorite(entry.id) },
                                    onIncrementPart = { part -> viewModel.incrementRepeatPart(entry, part) },
                                    onResetCounter = { viewModel.resetEntryCounter(entry) },
                                    onCopy = { copyEntry(entry) },
                                    onShare = { shareEntry(entry) },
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
                        AdhkarBrowseTab.entries.forEach { tab ->
                            val countSuffix = when (tab) {
                                AdhkarBrowseTab.FAVORITES -> if (state.favoriteIds.isNotEmpty()) " (${ArabicTextUtils.toArabicDigits(state.favoriteIds.size)})" else ""
                                AdhkarBrowseTab.RECENT -> if (state.recentReadIds.isNotEmpty()) " (${ArabicTextUtils.toArabicDigits(state.recentReadIds.size)})" else ""
                                AdhkarBrowseTab.CHAPTERS -> " (${ArabicTextUtils.toArabicDigits(catalog.chapters.size)})"
                                else -> ""
                            }
                            Tab(
                                selected = state.selectedTab == tab,
                                onClick = { viewModel.selectTab(tab) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("adhkar_tab_${tab.name.lowercase()}"),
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
                        AdhkarBrowseTab.GROUPS -> {
                            LazyColumnWithReadingSidebars(
                                sectionLabel = "الأقسام",
                                contentKey = "adhkar_groups",
                                modifier = Modifier.fillMaxSize(),
                                topPadding = 16.dp,
                                bottomPadding = 24.dp,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                testTagPrefix = "adhkar"
                            ) {
                                item {
                                    HisnAlMuslimBannerCard(
                                        catalog = catalog,
                                        onBrowseAll = {
                                            viewModel.openDetail(AdhkarDetailSelection.AllBook())
                                        }
                                    )
                                }
                                items(catalog.groups, key = { it.id }) { group ->
                                    val groupCount = remember(group.id, catalog) {
                                        viewModel.entriesForGroup(group.id).size
                                    }
                                    if (groupCount > 0) {
                                        AdhkarGroupCard(
                                            group = group,
                                            entryCount = groupCount,
                                            onClick = {
                                                viewModel.openDetail(
                                                    AdhkarDetailSelection.Group(
                                                        groupId = group.id,
                                                        title = group.title,
                                                        subtitle = group.subtitle
                                                    )
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        AdhkarBrowseTab.CHAPTERS -> {
                            LazyColumnWithReadingSidebars(
                                sectionLabel = "الأبواب",
                                contentKey = "adhkar_chapters",
                                modifier = Modifier.fillMaxSize(),
                                topPadding = 16.dp,
                                bottomPadding = 24.dp,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                testTagPrefix = "adhkar"
                            ) {
                                items(catalog.chapters, key = { "ch_${it.number}" }) { ch ->
                                    AdhkarChapterRowCard(
                                        chapter = ch,
                                        onClick = {
                                            viewModel.openDetail(
                                                AdhkarDetailSelection.Chapter(ch.number, ch.title)
                                            )
                                        }
                                    )
                                }
                            }
                        }

                        AdhkarBrowseTab.FAVORITES -> {
                            val favEntries = remember(state.favoriteIds, catalog) {
                                viewModel.entriesForDetail(AdhkarDetailSelection.AllFavorites)
                            }
                            LazyColumnWithReadingSidebars(
                                sectionLabel = "المفضلة",
                                contentKey = "adhkar_favs",
                                modifier = Modifier.fillMaxSize(),
                                topPadding = 16.dp,
                                bottomPadding = 24.dp,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                testTagPrefix = "adhkar"
                            ) {
                                if (favEntries.isEmpty()) {
                                    item {
                                        EmptyAdhkarMessage(
                                            title = "لا توجد أذكار في المفضلة بعد",
                                            subtitle = "اضغط على أيقونة القلب بجانب أي ذكر لحفظه هنا والرجوع إليه سريعاً."
                                        )
                                    }
                                } else {
                                    items(favEntries, key = { "fav_${it.id}" }) { entry ->
                                        AdhkarEntryCard(
                                            entry = entry,
                                            isFavorite = true,
                                            repeatProgress = state.repeatProgress,
                                            fontSizeOffsetSp = state.fontSizeOffsetSp,
                                            onToggleFavorite = { viewModel.toggleFavorite(entry.id) },
                                            onIncrementPart = { part -> viewModel.incrementRepeatPart(entry, part) },
                                            onResetCounter = { viewModel.resetEntryCounter(entry) },
                                            onCopy = { copyEntry(entry) },
                                            onShare = { shareEntry(entry) },
                                            onReadInteract = { viewModel.markRead(entry.id) }
                                        )
                                    }
                                }
                            }
                        }

                        AdhkarBrowseTab.RECENT -> {
                            val recentEntries = remember(state.recentReadIds, catalog) {
                                viewModel.entriesForDetail(AdhkarDetailSelection.AllRecent)
                            }
                            LazyColumnWithReadingSidebars(
                                sectionLabel = "الأخيرة",
                                contentKey = "adhkar_recent",
                                modifier = Modifier.fillMaxSize(),
                                topPadding = 16.dp,
                                bottomPadding = 24.dp,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                testTagPrefix = "adhkar"
                            ) {
                                if (recentEntries.isEmpty()) {
                                    item {
                                        EmptyAdhkarMessage(
                                            title = "لم تقرأ أي ذكر بعد",
                                            subtitle = "ستظهر هنا الأذكار التي تتصفحها أو تستخدم عدّاد تكرارها تلقائياً."
                                        )
                                    }
                                } else {
                                    items(recentEntries, key = { "rec_${it.id}" }) { entry ->
                                        AdhkarEntryCard(
                                            entry = entry,
                                            isFavorite = state.favoriteIds.contains(entry.id),
                                            repeatProgress = state.repeatProgress,
                                            fontSizeOffsetSp = state.fontSizeOffsetSp,
                                            onToggleFavorite = { viewModel.toggleFavorite(entry.id) },
                                            onIncrementPart = { part -> viewModel.incrementRepeatPart(entry, part) },
                                            onResetCounter = { viewModel.resetEntryCounter(entry) },
                                            onCopy = { copyEntry(entry) },
                                            onShare = { shareEntry(entry) },
                                            onReadInteract = { viewModel.markRead(entry.id) }
                                        )
                                    }
                                }
                            }
                        }

                        AdhkarBrowseTab.SOURCES -> {
                            LazyColumnWithReadingSidebars(
                                sectionLabel = "المصادر",
                                contentKey = "adhkar_sources",
                                modifier = Modifier.fillMaxSize(),
                                topPadding = 16.dp,
                                bottomPadding = 24.dp,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                testTagPrefix = "adhkar"
                            ) {
                                item {
                                    Text(
                                        text = "التصفح حسب المصدر والتخريج",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "المصدر الأساسي المعتمد: حصن المسلم من أذكار الكتاب والسنة، مع تصنيف الأحاديث حسب كتب التخريج الواردة في حواشي الكتاب.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                items(catalog.availableSourceTags, key = { "src_$it" }) { tag ->
                                    val count = remember(tag, catalog) {
                                        viewModel.entriesForSource(tag).size
                                    }
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 56.dp)
                                            .clickable {
                                                viewModel.openDetail(AdhkarDetailSelection.Source(tag))
                                            }
                                            .testTag("adhkar_source_$tag"),
                                        shape = MaterialTheme.shapes.medium,
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = tag,
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(16.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    text = "${ArabicTextUtils.toArabicDigits(count)} ذكر",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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
    }
}

@Composable
private fun AdhkarDetailListScreen(
    selection: AdhkarDetailSelection,
    entries: List<AdhkarEntry>,
    state: AdhkarUiState,
    onBack: () -> Unit,
    onAdjustFontSize: (Int) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onIncrementPart: (AdhkarEntry, AdhkarRepeatPart) -> Unit,
    onResetCounter: (AdhkarEntry) -> Unit,
    onCopy: (AdhkarEntry) -> Unit,
    onShare: (AdhkarEntry) -> Unit,
    onMarkRead: (String) -> Unit
) {
    val title = when (selection) {
        is AdhkarDetailSelection.Group -> selection.title
        is AdhkarDetailSelection.Chapter -> selection.title
        is AdhkarDetailSelection.Source -> selection.sourceTag
        AdhkarDetailSelection.AllFavorites -> "المفضلة"
        AdhkarDetailSelection.AllRecent -> "آخر قراءة"
        is AdhkarDetailSelection.AllBook -> selection.title
    }
    val subtitle = when (selection) {
        is AdhkarDetailSelection.Chapter -> if (selection.chapterNumber == 0) {
            "مقدمة الكتاب • ${ArabicTextUtils.toArabicDigits(entries.size)} فقرات"
        } else {
            "الباب ${ArabicTextUtils.toArabicDigits(selection.chapterNumber)} • ${ArabicTextUtils.toArabicDigits(entries.size)} ذكر"
        }
        else -> "${ArabicTextUtils.toArabicDigits(entries.size)} ذكر • نص كامل بالتشكيل والمصدر"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("adhkar_detail_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            AdhkarTopHeader(
                title = title,
                subtitle = subtitle,
                onBack = onBack,
                onDecreaseFont = { onAdjustFontSize(-1) },
                onIncreaseFont = { onAdjustFontSize(1) }
            )

            LazyColumnWithReadingSidebars(
                sectionLabel = "الأذكار",
                contentKey = "adhkar_detail_$selection",
                modifier = Modifier.fillMaxSize(),
                topPadding = 16.dp,
                bottomPadding = 24.dp,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                testTagPrefix = "adhkar"
            ) {
                items(entries, key = { it.id }) { entry ->
                    AdhkarEntryCard(
                        entry = entry,
                        isFavorite = state.favoriteIds.contains(entry.id),
                        repeatProgress = state.repeatProgress,
                        fontSizeOffsetSp = state.fontSizeOffsetSp,
                        onToggleFavorite = { onToggleFavorite(entry.id) },
                        onIncrementPart = { part -> onIncrementPart(entry, part) },
                        onResetCounter = { onResetCounter(entry) },
                        onCopy = { onCopy(entry) },
                        onShare = { onShare(entry) },
                        onReadInteract = { onMarkRead(entry.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AdhkarTopHeader(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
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
                    .testTag("adhkar_back_btn")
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
            SectionSidebarsToggleButton(
                testTag = "adhkar_sidebars_toggle_btn"
            )
            IconButton(
                onClick = onDecreaseFont,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("adhkar_font_dec_btn")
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
                    .testTag("adhkar_font_inc_btn")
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
private fun HisnAlMuslimBannerCard(
    catalog: AdhkarCatalog,
    onBrowseAll: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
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
                            imageVector = Icons.Filled.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = catalog.bookTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "${catalog.author} • ${catalog.editionInfo}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
            Text(
                text = "نصوص كاملة مضبوطة بالشكل مع الآيات القرآنية الكاملة وألفاظ الروايات والحواشي، ويعمل عدّاد التكرار للأذكار التي ورد لها عدد في المصدر فقط.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f)
            )
            Button(
                onClick = onBrowseAll,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("adhkar_browse_all_btn")
            ) {
                Text("تصفح جميع الأذكار (${ArabicTextUtils.toArabicDigits(catalog.entries.size)})")
            }
        }
    }
}

@Composable
private fun AdhkarGroupCard(
    group: AdhkarCategoryGroup,
    entryCount: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("adhkar_group_${group.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = adhkarGroupIcon(group.iconKey),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = group.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = group.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = ArabicTextUtils.toArabicDigits(entryCount),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun AdhkarChapterRowCard(
    chapter: AdhkarChapter,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(onClick = onClick)
            .testTag("adhkar_chapter_${chapter.number}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = if (chapter.number == 0) "م" else ArabicTextUtils.toArabicDigits(chapter.number),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = chapter.title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "ص ${ArabicTextUtils.toArabicDigits(chapter.startPage)} • ${ArabicTextUtils.toArabicDigits(chapter.entryCount)} ذكر",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EmptyAdhkarMessage(
    title: String,
    subtitle: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Spa,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
