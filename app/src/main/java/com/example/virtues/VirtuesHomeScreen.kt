package com.example.virtues

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.LazyColumnWithReadingSidebars
import com.example.ui.components.SectionSidebarsToggleButton
import com.example.ui.theme.CalligraphyFontFamily
import com.example.util.ArabicTextUtils

@Composable
fun VirtuesHomeScreen(
    uiState: VirtuesUiState,
    palette: VirtuesPalette,
    onBack: () -> Unit,
    onOpenSearchScreen: () -> Unit,
    onOpenFavoritesScreen: () -> Unit,
    onOpenRemindersManager: () -> Unit,
    onShareApp: () -> Unit,
    onRefreshContent: () -> Unit,
    onShowAboutDialog: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectQuickSection: (VirtueQuickSection) -> Unit,
    onSelectTab: (VirtueTab) -> Unit,
    onOpenSmartGroup: (VirtueSmartGroup) -> Unit,
    onOpenDetail: (String) -> Unit,
    onOpenInMushaf: (surahNumber: Int, ayahNumber: Int?) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onShareVirtue: (VirtueItem) -> Unit,
    onLoadMore: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    VirtueEntranceContainer(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .testTag("virtues_home_screen")
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 700.dp)
            ) {
                // Top App Bar
                Surface(color = palette.card, tonalElevation = 2.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("virtues_back_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "رجوع",
                                    tint = palette.primaryGreen
                                )
                            }
                            Text(
                                text = "فضائل القرآن الكريم",
                                fontFamily = CalligraphyFontFamily,
                                fontSize = 23.sp,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SectionSidebarsToggleButton(
                                tintActive = palette.primaryGreen,
                                tintInactive = palette.textSecondary,
                                testTag = "virtues_sidebars_toggle_btn"
                            )
                            IconButton(
                                onClick = onOpenSearchScreen,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("virtues_top_search_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = "بحث",
                                    tint = palette.primaryGreen
                                )
                            }
                            IconButton(
                                onClick = onOpenFavoritesScreen,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("virtues_top_favorites_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = "المفضلة",
                                    tint = Color(0xFFD64550)
                                )
                            }
                            Box {
                                IconButton(
                                    onClick = { menuExpanded = true },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("virtues_top_more_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MoreVert,
                                        contentDescription = "المزيد",
                                        tint = palette.textPrimary
                                    )
                                }
                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("المفضلة") },
                                        leadingIcon = { Icon(Icons.Filled.Bookmark, contentDescription = null) },
                                        onClick = {
                                            menuExpanded = false
                                            onOpenFavoritesScreen()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("التذكيرات القرآنية") },
                                        leadingIcon = { Icon(Icons.Filled.Notifications, contentDescription = null) },
                                        onClick = {
                                            menuExpanded = false
                                            onOpenRemindersManager()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("مشاركة التطبيق") },
                                        leadingIcon = { Icon(Icons.Filled.Share, contentDescription = null) },
                                        onClick = {
                                            menuExpanded = false
                                            onShareApp()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("تحديث المحتوى") },
                                        leadingIcon = { Icon(Icons.Filled.Refresh, contentDescription = null) },
                                        onClick = {
                                            menuExpanded = false
                                            onRefreshContent()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("حول فضائل القرآن") },
                                        leadingIcon = { Icon(Icons.Filled.Info, contentDescription = null) },
                                        onClick = {
                                            menuExpanded = false
                                            onShowAboutDialog()
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = palette.cardBorder)

                LazyColumnWithReadingSidebars(
                    sectionLabel = "الفضائل",
                    contentKey = "virtues_home_${uiState.selectedTab}_${uiState.selectedQuickSection}",
                    modifier = Modifier.fillMaxSize(),
                    listModifier = Modifier.testTag("virtues_home_list"),
                    topPadding = 16.dp,
                    bottomPadding = 24.dp,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    paletteOverride = palette.toSidebarReaderPalette(),
                    testTagPrefix = "virtues"
                ) {
                    // Header Hero Banner
                    item(key = "hero_header") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            border = BorderStroke(1.dp, palette.gold.copy(alpha = 0.45f)),
                            color = Color.Transparent
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(
                                            colors = if (palette.isDark) {
                                                listOf(Color(0xFF102A21), Color(0xFF1A221E))
                                            } else {
                                                listOf(Color(0xFF0B8457), Color(0xFF085D3D))
                                            }
                                        )
                                    )
                                    .islamicGeometricPattern(palette.gold.copy(alpha = 0.14f))
                                    .padding(18.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "فضائل القرآن الكريم",
                                        fontFamily = CalligraphyFontFamily,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "اكتشف فضائل السور والآيات والأوراد القرآنية المأثورة",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.White.copy(alpha = 0.88f)
                                    )
                                }
                            }
                        }
                    }

                    // Search Bar
                    item(key = "home_search_bar") {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = {
                                Text(
                                    text = "ابحث عن سورة أو آية أو فضيلة",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Filled.Search, contentDescription = null, tint = palette.primaryGreen)
                            },
                            trailingIcon = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (uiState.searchQuery.isNotBlank()) {
                                        IconButton(onClick = { onSearchQueryChange("") }) {
                                            Icon(Icons.Filled.Close, contentDescription = "مسح البحث")
                                        }
                                    }
                                    TextButton(onClick = onOpenSearchScreen) {
                                        Text("متقدم", color = palette.primaryGreen, fontWeight = FontWeight.Bold)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = palette.card,
                                unfocusedContainerColor = palette.card,
                                focusedBorderColor = palette.primaryGreen,
                                unfocusedBorderColor = palette.cardBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("virtues_home_search_field")
                        )
                    }

                    // Daily Virtue Card
                    uiState.dailyVirtue?.let { daily ->
                        item(key = "daily_virtue") {
                            DailyVirtueCard(
                                item = daily,
                                palette = palette,
                                onViewVirtue = { onOpenDetail(daily.id) },
                                onOpenSurah = {
                                    daily.surahNumber?.let { sNum ->
                                        onOpenInMushaf(sNum, daily.ayahNumber)
                                    }
                                }
                            )
                        }
                    }

                    // Quick Access Grid (9 cards)
                    item(key = "quick_access_grid") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "الوصول السريع",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            QuickAccessVirtuesGrid(
                                counts = uiState.quickSectionCounts,
                                selectedSection = uiState.selectedQuickSection,
                                palette = palette,
                                onSelectSection = onSelectQuickSection
                            )
                        }
                    }

                    // Smart Groups
                    item(key = "smart_groups_carousel") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "المجموعات الذكية",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            LazyRow(
                                modifier = Modifier.testTag("virtues_smart_groups_row"),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(VirtueSmartGroup.entries, key = { it.name }) { group ->
                                    val count = VirtuesRepository.filterBySmartGroup(uiState.itemsWithFavorites, group).size
                                    SmartGroupCard(
                                        group = group,
                                        itemCount = count,
                                        palette = palette,
                                        onClick = { onOpenSmartGroup(group) }
                                    )
                                }
                            }
                        }
                    }

                    // Main Tabs
                    item(key = "main_tabs") {
                        val selectedTabIdx = VirtueTab.entries.indexOf(uiState.selectedTab).coerceAtLeast(0)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.card,
                            border = BorderStroke(1.dp, palette.cardBorder)
                        ) {
                            ScrollableTabRow(
                                selectedTabIndex = selectedTabIdx,
                                edgePadding = 8.dp,
                                containerColor = Color.Transparent,
                                contentColor = palette.primaryGreen,
                                indicator = { tabPositions ->
                                    if (selectedTabIdx in tabPositions.indices) {
                                        TabRowDefaults.SecondaryIndicator(
                                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIdx]),
                                            color = palette.primaryGreen
                                        )
                                    }
                                }
                            ) {
                                VirtueTab.entries.forEach { tab ->
                                    val selected = tab == uiState.selectedTab && uiState.selectedQuickSection == null
                                    Tab(
                                        selected = selected,
                                        onClick = { onSelectTab(tab) },
                                        modifier = Modifier.testTag("virtue_tab_${tab.name}"),
                                        text = {
                                            Text(
                                                text = tab.label,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (selected) palette.primaryGreen else palette.textSecondary
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Virtues List (Skeleton / Empty / Paginated Cards)
                    if (uiState.isLoading) {
                        item(key = "skeleton_loading") {
                            VirtuesSkeletonCards(palette = palette)
                        }
                    } else if (uiState.homePagedItems.isEmpty()) {
                        item(key = "empty_list_state") {
                            if (uiState.searchQuery.isNotBlank() || uiState.filterState.hasActiveFilters) {
                                VirtuesEmptyStateCard(
                                    title = "لا توجد نتائج مطابقة",
                                    subtitle = "جرّب تغيير عبارة البحث أو اختيار تبويب آخر",
                                    palette = palette
                                )
                            } else {
                                VirtuesEmptyStateCard(
                                    icon = Icons.AutoMirrored.Filled.MenuBook,
                                    title = "سيتم توفير محتوى هذا القسم قريباً",
                                    subtitle = "يمكنك استعراض الأقسام الأخرى والمجموعات الذكية",
                                    palette = palette
                                )
                            }
                        }
                    } else {
                        items(uiState.homePagedItems, key = { it.id }) { item ->
                            VirtueSummaryCard(
                                item = item,
                                palette = palette,
                                onOpenDetail = { onOpenDetail(item.id) },
                                onSwipeFavorite = { onToggleFavorite(item.id) },
                                onSwipeShare = { onShareVirtue(item) }
                            )
                        }

                        if (uiState.hasMoreHomeItems) {
                            item(key = "load_more_btn") {
                                OutlinedButton(
                                    onClick = onLoadMore,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("virtues_load_more_btn"),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, palette.primaryGreen)
                                ) {
                                    Text(
                                        text = "عرض المزيد (${ArabicTextUtils.toArabicDigits(uiState.homeFilteredItems.size - uiState.homePagedItems.size)})",
                                        color = palette.primaryGreen,
                                        fontWeight = FontWeight.Bold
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

@Composable
private fun DailyVirtueCard(
    item: VirtueItem,
    palette: VirtuesPalette,
    onViewVirtue: () -> Unit,
    onOpenSurah: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("virtue_daily_card"),
        shape = RoundedCornerShape(20.dp),
        color = palette.card,
        border = BorderStroke(1.2.dp, palette.gold.copy(alpha = 0.65f)),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = palette.softGoldBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = palette.gold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "فضيلة اليوم",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.gold
                        )
                    }
                }
                if (item.surah.isNotBlank()) {
                    Text(
                        text = if (item.ayah.isNotBlank()) {
                            "سورة ${item.surah} • الآية ${ArabicTextUtils.convertDigitsToArabicIndic(item.ayah)}"
                        } else {
                            "سورة ${item.surah}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.primaryGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )

            Text(
                text = item.summaryText,
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 22.sp,
                color = palette.textSecondary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onViewVirtue,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("virtue_daily_view_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primaryGreen,
                        contentColor = Color.White
                    )
                ) {
                    Text("عرض الفضيلة", fontWeight = FontWeight.Bold, maxLines = 1)
                }

                if (item.surahNumber != null) {
                    OutlinedButton(
                        onClick = onOpenSurah,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("virtue_daily_read_surah_btn"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, palette.gold)
                    ) {
                        Text(
                            text = if (item.ayahNumber != null) "الانتقال للآية" else "قراءة السورة",
                            color = palette.gold,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickAccessVirtuesGrid(
    counts: Map<VirtueQuickSection, Int>,
    selectedSection: VirtueQuickSection?,
    palette: VirtuesPalette,
    onSelectSection: (VirtueQuickSection) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val columns = if (maxWidth < 360.dp) 2 else 3
        val rows = VirtueQuickSection.entries.chunked(columns)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { rowSections ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowSections.forEach { section ->
                        val isSelected = selectedSection == section
                        val count = counts[section] ?: 0
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 92.dp)
                                .clickable { onSelectSection(section) }
                                .testTag("virtue_quick_${section.name}"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) palette.softGreenBg else palette.card,
                            border = BorderStroke(
                                width = if (isSelected) 1.3.dp else 0.9.dp,
                                color = if (isSelected) palette.primaryGreen else palette.cardBorder
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = section.iconVector(),
                                    contentDescription = null,
                                    tint = if (isSelected) palette.primaryGreen else palette.gold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = section.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Text(
                                    text = "${ArabicTextUtils.toArabicDigits(count)} عنصر",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }
                    repeat(columns - rowSections.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SmartGroupCard(
    group: VirtueSmartGroup,
    itemCount: Int,
    palette: VirtuesPalette,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(210.dp)
            .heightIn(min = 104.dp)
            .clickable(onClick = onClick)
            .testTag("virtue_group_${group.name}"),
        shape = RoundedCornerShape(18.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.gold.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = group.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.primaryGreen,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                VirtueBadgePill(
                    text = ArabicTextUtils.toArabicDigits(itemCount),
                    bgColor = palette.softGoldBg,
                    contentColor = palette.gold
                )
            }
            Text(
                text = group.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
