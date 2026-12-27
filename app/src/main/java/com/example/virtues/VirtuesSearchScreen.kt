package com.example.virtues

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.ui.components.LazyColumnWithReadingSidebars
import com.example.ui.components.SectionSidebarsToggleButton

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VirtuesSearchScreen(
    uiState: VirtuesUiState,
    palette: VirtuesPalette,
    onBack: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onUpdateFilters: (VirtueFilterState) -> Unit,
    onResetFilters: () -> Unit,
    onOpenDetail: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onShareVirtue: (VirtueItem) -> Unit
) {
    var showFiltersPanel by remember { mutableStateOf(false) }

    val quickSuggestions = listOf("سورة الكهف", "سورة الملك", "آية الكرسي", "ورد الجمعة")
    val virtueTypes = listOf("فضل سورة", "فضل آية", "فضل مجموعة آيات", "ورد قرآني", "فضل وقت ومناسبة", "فضل القرآن العام")
    val occasionOptions = listOf("الجمعة", "قبل النوم", "التحصين", "اليومية", "الصلاة", "السكينة")
    val evidenceTypes = listOf("حديث نبوي", "أثر", "رواية", "قول عالم")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .testTag("virtues_search_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            // Top Bar + Search Box
            Surface(
                color = palette.card,
                tonalElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "رجوع",
                                tint = palette.primaryGreen
                            )
                        }

                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = onQueryChange,
                            placeholder = {
                                Text(
                                    text = "ابحث عن سورة أو آية أو فضيلة",
                                    maxLines = 1
                                )
                            },
                            leadingIcon = {
                                Icon(Icons.Filled.Search, contentDescription = null, tint = palette.primaryGreen)
                            },
                            trailingIcon = {
                                if (uiState.searchQuery.isNotBlank()) {
                                    IconButton(onClick = { onQueryChange("") }) {
                                        Icon(Icons.Filled.Close, contentDescription = "مسح البحث")
                                    }
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { onSubmitSearch(uiState.searchQuery) }),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = palette.primaryGreen,
                                unfocusedBorderColor = palette.cardBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("virtues_search_input")
                        )

                        SectionSidebarsToggleButton(
                            tintActive = palette.primaryGreen,
                            tintInactive = palette.textSecondary,
                            testTag = "virtues_search_sidebars_toggle_btn"
                        )
                        IconButton(
                            onClick = { showFiltersPanel = !showFiltersPanel },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("virtues_search_filters_toggle")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = "تصفية النتائج",
                                tint = if (uiState.filterState.hasActiveFilters || showFiltersPanel) palette.primaryGreen else palette.textSecondary
                            )
                        }
                    }

                    if (showFiltersPanel) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "الفلاتر المتقدمة",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary
                                )
                                if (uiState.filterState.hasActiveFilters) {
                                    TextButton(onClick = onResetFilters) {
                                        Text("إعادة ضبط", color = palette.primaryGreen)
                                    }
                                }
                            }

                            Text("نوع الفضيلة:", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(virtueTypes) { t ->
                                    val selected = uiState.filterState.typeFilter == t
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            onUpdateFilters(
                                                uiState.filterState.copy(typeFilter = if (selected) null else t)
                                            )
                                        },
                                        label = { Text(t) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.softGreenBg,
                                            selectedLabelColor = palette.primaryGreen
                                        )
                                    )
                                }
                            }

                            Text("المناسبة ووقت القراءة:", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(occasionOptions) { occ ->
                                    val selected = uiState.filterState.occasionFilter == occ
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            onUpdateFilters(
                                                uiState.filterState.copy(occasionFilter = if (selected) null else occ)
                                            )
                                        },
                                        label = { Text(occ) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.softGoldBg,
                                            selectedLabelColor = palette.gold
                                        )
                                    )
                                }
                            }

                            Text("نوع الدليل والربط بالمصحف:", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(evidenceTypes) { ev ->
                                    val selected = uiState.filterState.evidenceTypeFilter == ev
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            onUpdateFilters(
                                                uiState.filterState.copy(evidenceTypeFilter = if (selected) null else ev)
                                            )
                                        },
                                        label = { Text(ev) }
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = uiState.filterState.onlySurahLinked,
                                        onClick = {
                                            onUpdateFilters(
                                                uiState.filterState.copy(onlySurahLinked = !uiState.filterState.onlySurahLinked)
                                            )
                                        },
                                        label = { Text("مرتبط بسورة") }
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = uiState.filterState.onlyAyahLinked,
                                        onClick = {
                                            onUpdateFilters(
                                                uiState.filterState.copy(onlyAyahLinked = !uiState.filterState.onlyAyahLinked)
                                            )
                                        },
                                        label = { Text("مرتبط بآية") }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            LazyColumnWithReadingSidebars(
                sectionLabel = "البحث",
                contentKey = "virtues_search_${uiState.searchQuery}_${uiState.filterState}",
                modifier = Modifier.fillMaxSize(),
                topPadding = 16.dp,
                bottomPadding = 24.dp,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                paletteOverride = palette.toSidebarReaderPalette(),
                testTagPrefix = "virtues"
            ) {
                val isIdleSearch = uiState.searchQuery.isBlank() && !uiState.filterState.hasActiveFilters
                if (isIdleSearch) {
                    if (uiState.recentSearches.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Filled.History, contentDescription = null, tint = palette.primaryGreen, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "آخر عمليات البحث",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary
                                    )
                                }
                                TextButton(onClick = onClearRecentSearches) {
                                    Text("مسح", color = palette.textSecondary)
                                }
                            }
                        }
                        item {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                uiState.recentSearches.forEach { recent ->
                                    AssistChip(
                                        onClick = { onSubmitSearch(recent) },
                                        label = { Text(recent) },
                                        leadingIcon = {
                                            Icon(Icons.Filled.History, contentDescription = null, modifier = Modifier.size(16.dp))
                                        }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "اقتراحات فورية",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            quickSuggestions.forEach { suggestion ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = palette.softGoldBg,
                                    border = BorderStroke(0.8.dp, palette.gold.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .clickable { onSubmitSearch(suggestion) }
                                        .testTag("virtue_suggestion_$suggestion")
                                ) {
                                    Text(
                                        text = suggestion,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.gold,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "أكثر الفضائل قراءة",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                    }

                    items(uiState.mostReadItems, key = { "most_read_${it.id}" }) { item ->
                        VirtueSummaryCard(
                            item = item,
                            palette = palette,
                            onOpenDetail = { onOpenDetail(item.id) },
                            onSwipeFavorite = { onToggleFavorite(item.id) },
                            onSwipeShare = { onShareVirtue(item) }
                        )
                    }
                } else {
                    val grouped = uiState.groupedSearchResults
                    if (grouped.isEmpty()) {
                        item {
                            VirtuesEmptyStateCard(
                                title = "لا توجد نتائج مطابقة",
                                subtitle = "جرّب البحث باسم السورة أو المناسبة مثل: الكهف، الملك، الكرسي، أو الجمعة",
                                palette = palette
                            )
                        }
                    } else {
                        VirtueSearchBucket.entries.forEach { bucket ->
                            val bucketItems = grouped[bucket].orEmpty()
                            if (bucketItems.isNotEmpty()) {
                                item(key = "bucket_header_${bucket.name}") {
                                    val bucketIcon = when (bucket) {
                                        VirtueSearchBucket.SURAHS -> Icons.AutoMirrored.Filled.MenuBook
                                        VirtueSearchBucket.AYAHS -> Icons.Filled.Star
                                        VirtueSearchBucket.GENERAL -> Icons.Filled.AutoAwesome
                                        VirtueSearchBucket.OCCASIONS -> Icons.Filled.Schedule
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(top = 6.dp)
                                    ) {
                                        Icon(bucketIcon, contentDescription = null, tint = palette.primaryGreen, modifier = Modifier.size(18.dp))
                                        Text(
                                            text = "${bucket.label} (${bucketItems.size})",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.primaryGreen
                                        )
                                    }
                                }
                                items(bucketItems, key = { "search_${bucket.name}_${it.id}" }) { item ->
                                    VirtueSummaryCard(
                                        item = item,
                                        palette = palette,
                                        onOpenDetail = {
                                            if (uiState.searchQuery.isNotBlank()) onSubmitSearch(uiState.searchQuery)
                                            onOpenDetail(item.id)
                                        },
                                        onSwipeFavorite = { onToggleFavorite(item.id) },
                                        onSwipeShare = { onShareVirtue(item) }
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
