package com.example.mindmaps

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ViewSidebar
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.SurahDetail
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.toFontFamily
import com.example.util.ArabicTextUtils

@Composable
fun MindMapsScreen(
    viewModel: MindMapViewModel,
    onBack: () -> Unit,
    onOpenSurahAyah: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onPlaySurahAyah: (surahNumber: Int, ayahNumber: Int) -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentMap = remember(state.selectedSurahNumber, state.prefs) { viewModel.getCurrentMap() }
    val allMaps = remember(state.prefs) { viewModel.getAllMaps() }
    val allMapsByNumber = remember(allMaps) { allMaps.associateBy { it.surahNumber } }
    val filteredMaps = remember(state.searchQuery, state.searchOnlyApproved, state.prefs) {
        viewModel.getFilteredMaps()
    }
    val clusters = remember { viewModel.getGrandClusters() }
    val comparison = remember(state.compareSurahLeft, state.compareSurahRight, state.prefs) {
        viewModel.getComparisonResult()
    }
    val quiz = remember(currentMap) { viewModel.getHafizQuiz() }
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f || isSystemInDarkTheme()
    var showExportMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 920.dp)
        ) {
            // Top Bar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("mind_maps_back_btn")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "رجوع",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = MindMapDisclaimers.APP_TITLE,
                            fontFamily = CalligraphyFontFamily,
                            fontSize = 21.sp,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "سورة ${currentMap.arabicName} • ${currentMap.reviewStatus.arabicLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    // Hide / Show Maps toggle for traditional review
                    IconButton(
                        onClick = { viewModel.setShowMaps(!state.prefs.showMaps) },
                        modifier = Modifier.testTag("mind_maps_toggle_visibility")
                    ) {
                        Icon(
                            imageVector = if (state.prefs.showMaps) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                            contentDescription = if (state.prefs.showMaps) "إخفاء الخرائط" else "إظهار الخرائط",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    // Shariah & Methodological Info
                    IconButton(
                        onClick = { viewModel.setShowDisclaimerDialog(true) },
                        modifier = Modifier.testTag("mind_maps_info_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = "الضوابط الشرعية والمنهجية",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    // Export / Share Menu
                    Box {
                        IconButton(
                            onClick = { showExportMenu = true },
                            modifier = Modifier.testTag("mind_maps_export_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = "تصدير ومشاركة الخريطة",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        DropdownMenu(
                            expanded = showExportMenu,
                            onDismissRequest = { showExportMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("تصدير كصورة PNG ومشاركة") },
                                leadingIcon = { Icon(Icons.Filled.Share, contentDescription = null) },
                                onClick = {
                                    showExportMenu = false
                                    runCatching { MindMapExportHelper.exportAndSharePng(context, currentMap) }
                                        .onFailure { viewModel.showMessage("تعذر تصدير الصورة حالياً.") }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("تصدير كملف PDF ومشاركة") },
                                leadingIcon = { Icon(Icons.Filled.PictureAsPdf, contentDescription = null) },
                                onClick = {
                                    showExportMenu = false
                                    runCatching { MindMapExportHelper.exportAndSharePdf(context, currentMap) }
                                        .onFailure { viewModel.showMessage("تعذر تصدير ملف PDF حالياً.") }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("مشاركة ملخص نصي موثق") },
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null) },
                                onClick = {
                                    showExportMenu = false
                                    MindMapExportHelper.shareTextSummary(context, currentMap)
                                }
                            )
                        }
                    }
                }
            }

            // Tabs
            ScrollableTabRow(
                selectedTabIndex = state.activeTab.ordinal,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary,
                edgePadding = 12.dp
            ) {
                MindMapTab.entries.forEach { tab ->
                    Tab(
                        selected = state.activeTab == tab,
                        onClick = { viewModel.selectTab(tab) },
                        modifier = Modifier.testTag("mind_map_tab_${tab.name.lowercase()}"),
                        text = {
                            Text(
                                text = tab.shortLabel,
                                fontWeight = if (state.activeTab == tab) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1
                            )
                        }
                    )
                }
            }

            // Optional feedback banner
            state.statusMessage?.let { msg ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .clickable { viewModel.clearMessage() },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // Hidden maps mode (traditional review preference)
            if (!state.prefs.showMaps && state.activeTab == MindMapTab.MAP) {
                TraditionalReviewPlaceholder(
                    map = currentMap,
                    onShowMaps = { viewModel.setShowMaps(true) },
                    onOpenMushaf = { onOpenSurahAyah(currentMap.surahNumber, 1) }
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (state.activeTab) {
                        MindMapTab.MAP -> {
                            // Disclaimer + Organizational Color Legend
                            item {
                                ColorLegendStrip(isDark = isDark)
                            }

                            // Surah Switcher + Tier + Split Mushaf + Tree/Canvas Controls
                            item {
                                MapControlsBar(
                                    currentMap = currentMap,
                                    tier = state.prefs.preferredTier,
                                    showSplitMushaf = state.showSideBySideMushaf,
                                    useOutlineTree = state.useOutlineTreeView,
                                    onSelectTier = viewModel::setTier,
                                    onToggleSplit = viewModel::toggleSideBySideMushaf,
                                    onToggleTree = { viewModel.setUseOutlineTreeView(!state.useOutlineTreeView) },
                                    onOpenSurahPicker = { viewModel.selectTab(MindMapTab.INDEX) }
                                )
                            }

                            // Draft notice if unreviewed
                            if (!currentMap.isApproved) {
                                item {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                                        border = BorderStroke(0.9.dp, AntiqueGold.copy(alpha = 0.6f))
                                    ) {
                                        Text(
                                            text = MindMapDisclaimers.DRAFT_OUTLINE_NOTICE,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }

                            // Main Map + optional Side-by-Side Live Mushaf ayahs
                            item {
                                if (state.useOutlineTreeView) {
                                    MindMapOutlineTreeView(
                                        map = currentMap,
                                        tier = state.prefs.preferredTier,
                                        expandedNodeIds = state.expandedNodeIds,
                                        masteryByPassageId = state.prefs.masteryByPassageId,
                                        onToggleExpand = viewModel::toggleNodeExpanded,
                                        onSelectPassage = viewModel::openPassageDetails,
                                        onPlayPassage = onPlaySurahAyah
                                    )
                                } else {
                                    InteractiveMindMapCanvas(
                                        map = currentMap,
                                        tier = state.prefs.preferredTier,
                                        expandedNodeIds = state.expandedNodeIds,
                                        masteryByPassageId = state.prefs.masteryByPassageId,
                                        onToggleExpand = viewModel::toggleNodeExpanded,
                                        onExpandAll = viewModel::expandAllNodes,
                                        onCollapseAll = viewModel::collapseAllNodes,
                                        onSelectPassage = viewModel::openPassageDetails,
                                        onPlayPassage = onPlaySurahAyah,
                                        modifier = Modifier.height(470.dp)
                                    )
                                }
                            }

                            if (state.showSideBySideMushaf) {
                                item {
                                    LiveMushafPreviewPanel(
                                        map = currentMap,
                                        detail = state.previewSurahDetail,
                                        isLoading = state.isLoadingPreviewSurah,
                                        onOpenInMushaf = { ayah -> onOpenSurahAyah(currentMap.surahNumber, ayah) },
                                        onPlayAyah = { ayah -> onPlaySurahAyah(currentMap.surahNumber, ayah) }
                                    )
                                }
                            }
                        }

                        MindMapTab.INDEX -> item {
                            MindMapSurahIndexSection(
                                maps = filteredMaps,
                                searchQuery = state.searchQuery,
                                onlyApproved = state.searchOnlyApproved,
                                selectedSurahNumber = state.selectedSurahNumber,
                                reviewSessionsCompleted = state.prefs.reviewSessionsCompleted,
                                masteryCount = state.prefs.masteryByPassageId.size,
                                onSearchChange = viewModel::updateSearchQuery,
                                onToggleOnlyApproved = viewModel::setSearchOnlyApproved,
                                onSelectSurah = { num -> viewModel.selectSurah(num, switchToMap = true) }
                            )
                        }

                        MindMapTab.GRAND_MAP -> item {
                            GrandQuranMapSection(
                                clusters = clusters,
                                allMapsByNumber = allMapsByNumber,
                                onSelectSurah = { num -> viewModel.selectSurah(num, switchToMap = true) }
                            )
                        }

                        MindMapTab.HAFIZ -> item {
                            HafizReviewSection(
                                map = currentMap,
                                revealedIds = state.hafizRevealedIds,
                                masteryByPassageId = state.prefs.masteryByPassageId,
                                onlyNeedsReview = state.hafizOnlyNeedsReview,
                                quizQuestions = quiz,
                                onToggleReveal = viewModel::toggleHafizReveal,
                                onToggleOnlyNeedsReview = viewModel::setHafizOnlyNeedsReview,
                                onSetMastery = viewModel::setPassageMastery,
                                onPlayPassage = onPlaySurahAyah,
                                onJumpToAyah = onOpenSurahAyah
                            )
                        }

                        MindMapTab.COMPARE -> item {
                            SurahComparisonSection(
                                comparison = comparison,
                                onChangeLeft = { viewModel.setCompareSurahs(it, state.compareSurahRight) },
                                onChangeRight = { viewModel.setCompareSurahs(state.compareSurahLeft, it) },
                                onOpenMap = { num -> viewModel.selectSurah(num, switchToMap = true) }
                            )
                        }

                        MindMapTab.REVIEW_CMS -> item {
                            ScientificReviewCmsSection(
                                currentMap = currentMap,
                                activeRole = state.activeRole,
                                onSelectRole = viewModel::setEditorialRole,
                                onUpdateStatus = viewModel::updateReviewStatus,
                                onEditAxis = viewModel::updateAxisMetadata
                            )
                        }
                    }

                    item { Spacer(Modifier.height(64.dp)) }
                }
            }
        }
    }

    // Node Detail Bottom Sheet
    val selAxis = state.selectedAxis
    val selPassage = state.selectedPassage
    if (selAxis != null && selPassage != null) {
        PassageDetailBottomSheet(
            surahNumber = currentMap.surahNumber,
            surahName = currentMap.arabicName,
            axis = selAxis,
            passage = selPassage,
            mastery = state.prefs.masteryByPassageId[selPassage.id] ?: MasteryLevel.UNRATED,
            onDismiss = viewModel::dismissPassageDetails,
            onPlayPassage = onPlaySurahAyah,
            onJumpToAyah = onOpenSurahAyah,
            onSetMastery = { level -> viewModel.setPassageMastery(selPassage.id, level) }
        )
    }

    if (state.showDisclaimerDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.setShowDisclaimerDialog(false) },
            title = { Text("الضوابط الشرعية والمنهجية") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• ${MindMapDisclaimers.NOT_SUBSTITUTE}")
                    Text("• ${MindMapDisclaimers.NO_AI_TAFSIR}")
                    Text("• ${MindMapDisclaimers.COLOR_DISCLAIMER}")
                    Text("• لا تتضمن الخرائط أي تصوير للأنبياء أو الملائكة أو الغيبيات.")
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.setShowDisclaimerDialog(false) }) { Text("حسناً") }
            }
        )
    }
}

@Composable
private fun ColorLegendStrip(isDark: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MindMapThemeCategory.entries.forEach { cat ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(cat.colorForTheme(isDark))
                        )
                        Text(cat.arabicLabel, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            Text(
                text = MindMapDisclaimers.COLOR_DISCLAIMER,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MapControlsBar(
    currentMap: SurahMindMap,
    tier: MindMapTier,
    showSplitMushaf: Boolean,
    useOutlineTree: Boolean,
    onSelectTier: (MindMapTier) -> Unit,
    onToggleSplit: () -> Unit,
    onToggleTree: () -> Unit,
    onOpenSurahPicker: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterChip(
            selected = false,
            onClick = onOpenSurahPicker,
            label = { Text("السورة: ${currentMap.arabicName}") }
        )
        MindMapTier.entries.forEach { t ->
            FilterChip(
                selected = tier == t,
                onClick = { onSelectTier(t) },
                label = { Text(t.shortLabel) }
            )
        }
        FilterChip(
            selected = showSplitMushaf,
            onClick = onToggleSplit,
            leadingIcon = { Icon(Icons.Filled.ViewSidebar, contentDescription = null, modifier = Modifier.size(16.dp)) },
            label = { Text("المصحف جنباً إلى جنب") },
            modifier = Modifier.testTag("mind_map_split_mushaf_chip")
        )
        FilterChip(
            selected = useOutlineTree,
            onClick = onToggleTree,
            leadingIcon = { Icon(Icons.Filled.AccountTree, contentDescription = null, modifier = Modifier.size(16.dp)) },
            label = { Text(if (useOutlineTree) "عرض شجري" else "عرض خريطة") }
        )
    }
}

@Composable
private fun LiveMushafPreviewPanel(
    map: SurahMindMap,
    detail: SurahDetail?,
    isLoading: Boolean,
    onOpenInMushaf: (Int) -> Unit,
    onPlayAyah: (Int) -> Unit
) {
    val settings = LocalAppSettings.current
    val quranFont = settings.arabicFont.toFontFamily()
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mind_map_live_mushaf_panel"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "آيات سورة ${map.arabicName} (النص القرآني الصحيح)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                TextButton(onClick = { onOpenInMushaf(1) }) { Text("فتح المصحف الكامل") }
            }
            if (isLoading) {
                Box(Modifier.fillMaxWidth().padding(18.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                }
            } else if (detail == null || detail.ayahs.isEmpty()) {
                Text(
                    text = "تعذر تحميل الآيات حالياً — اضغط «فتح المصحف الكامل» للقراءة والتلاوة.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                detail.ayahs.take(15).forEach { ayah ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenInMushaf(ayah.numberInSurah) },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "${ayah.textUthmani} ﴿${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)}﴾",
                                fontFamily = quranFont,
                                fontSize = 20.sp,
                                lineHeight = 36.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { onPlayAyah(ayah.numberInSurah) }) {
                                    Text("تلاوة الآية ${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)}")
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
private fun TraditionalReviewPlaceholder(
    map: SurahMindMap,
    onShowMaps: () -> Unit,
    onOpenMushaf: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.VisibilityOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "تم إخفاء الخرائط الذهنية",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "يمكنك متابعة المراجعة التقليدية من المصحف الشريف لسورة ${map.arabicName} أو إظهار الخرائط متى شئت.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onShowMaps, modifier = Modifier.height(48.dp)) {
                Text("إظهار الخرائط")
            }
            OutlinedButton(onClick = onOpenMushaf, modifier = Modifier.height(48.dp)) {
                Text("فتح المصحف")
            }
        }
    }
}
