package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.BookmarkFilterTab
import com.example.data.model.BookmarkSortOrder
import com.example.data.model.FavoriteAyah
import com.example.ui.CloudUiState
import com.example.ui.QuranViewModel
import com.example.ui.components.BookmarkEditorBottomSheet
import com.example.ui.components.LuxuryHeroGradientCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.SoftGold
import com.example.ui.theme.TafsirFontFamily
import com.example.ui.theme.WarmIvoryText
import com.example.ui.theme.toComposeWeight
import com.example.ui.theme.toFontFamily
import com.example.util.ArabicTextUtils

import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.mushafs.core.MushafBookmarkEntry
import com.example.mushafs.core.MushafsRegistry
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FavoritesAndNotesScreen(
    viewModel: QuranViewModel,
    initialTab: Int = 0,
    onOpenSurahAyah: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onOpenPluginBookmark: (mushafId: String, pageNumber: Int) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val favoritesState by viewModel.favoritesState.collectAsStateWithLifecycle()
    val notesState by viewModel.notesState.collectAsStateWithLifecycle()
    val activeWird by viewModel.activeWirdBookmark.collectAsStateWithLifecycle()
    val pluginBookmarks by MushafsRegistry.observeAllPluginBookmarks(context)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val settings = LocalAppSettings.current
    val activeQuranFont = settings.arabicFont.toFontFamily()
    val activeQuranWeight = if (settings.isQuranTextBold) {
        settings.arabicFontWeight.toComposeWeight()
    } else {
        FontWeight.Normal
    }

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var searchQuery by remember { mutableStateOf("") }
    var sortOrder by remember { mutableStateOf(BookmarkSortOrder.NEWEST) }
    var filterTab by remember { mutableStateOf(BookmarkFilterTab.ALL) }
    var editingBookmark by remember { mutableStateOf<FavoriteAyah?>(null) }
    var editingPluginBookmark by remember { mutableStateOf<MushafBookmarkEntry?>(null) }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
        ) {
            Text(
                text = "الإشارات المرجعية والسجل",
                fontFamily = CalligraphyFontFamily,
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.testTag("tab_bookmarks"),
                    text = { Text("الإشارات المرجعية") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.testTag("tab_reading_log"),
                    text = { Text("سجل القراءة") }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    modifier = Modifier.testTag("tab_notes"),
                    text = { Text("دفتر الخواطر") }
                )
            }

            if (selectedTab == 0) {
                activeWird?.let { wird ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        LuxuryHeroGradientCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "علامة متابعة الورد اليومي",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SoftGold
                                    )
                                    Text(
                                        text = "سورة ${wird.surahName} • آية ${ArabicTextUtils.toArabicDigits(wird.ayahNumber.toInt())}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = WarmIvoryText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "صفحة ${ArabicTextUtils.toArabicDigits(wird.pageNumber.toInt())}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WarmIvoryText.copy(alpha = 0.72f)
                                    )
                                }
                                Button(
                                    onClick = {
                                        onOpenSurahAyah(wird.surahNumber.toInt(), wird.ayahNumber.toInt())
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AntiqueGold,
                                        contentColor = DarkGoldText
                                    ),
                                    modifier = Modifier
                                        .height(44.dp)
                                        .testTag("resume_wird_bookmark_btn")
                                ) {
                                    Text("استئناف الورد", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Search bar + Sort + Filter tabs
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("ابحث عن سورة أو ملاحظة") },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "مسح البحث")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bookmarks_search_input")
                    )

                    // Filter tabs: الكل، الحفظ، التدبر، المراجعة
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        BookmarkFilterTab.entries.forEach { tab ->
                            FilterChip(
                                selected = filterTab == tab,
                                onClick = { filterTab = tab },
                                modifier = Modifier.testTag("bookmark_filter_${tab.name.lowercase()}"),
                                label = { Text(tab.arabicLabel) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }

                    // Sort order selector: الأحدث، الأقدم، اسم السورة
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "الترتيب:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        BookmarkSortOrder.entries.forEach { order ->
                            FilterChip(
                                selected = sortOrder == order,
                                onClick = { sortOrder = order },
                                modifier = Modifier.testTag("bookmark_sort_${order.name.lowercase()}"),
                                label = { Text(order.arabicLabel) }
                            )
                        }
                    }
                }

                when (val st = favoritesState) {
                    CloudUiState.Loading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = AntiqueGold)
                        }
                    }
                    is CloudUiState.Error -> {
                        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                            Text(st.message, color = MaterialTheme.colorScheme.error)
                        }
                    }
                    is CloudUiState.Success -> {
                        val normalizedQuery = searchQuery.trim()
                        val filtered = st.data
                            .filter { fav ->
                                filterTab.matches(fav.colorTagEnum(), fav.typeEnum())
                            }
                            .filter { fav ->
                                if (normalizedQuery.isEmpty()) {
                                    true
                                } else {
                                    fav.surahName.contains(normalizedQuery, ignoreCase = true) ||
                                        fav.note.contains(normalizedQuery, ignoreCase = true) ||
                                        fav.ayahText.contains(normalizedQuery, ignoreCase = true) ||
                                        fav.colorTagEnum().arabicLabel.contains(normalizedQuery, ignoreCase = true) ||
                                        fav.pageNumber.toString() == normalizedQuery ||
                                        fav.ayahNumber.toString() == normalizedQuery
                                }
                            }
                            .let { list ->
                                when (sortOrder) {
                                    BookmarkSortOrder.NEWEST -> list.sortedByDescending { it.effectiveCreatedAtMillis() }
                                    BookmarkSortOrder.OLDEST -> list.sortedBy { it.effectiveCreatedAtMillis() }
                                    BookmarkSortOrder.SURAH_NAME -> list.sortedWith(
                                        compareBy<FavoriteAyah> { it.surahName }
                                            .thenBy { it.ayahNumber }
                                    )
                                }
                            }

                        val filteredPluginBookmarks = pluginBookmarks
                            .filter { bm -> filterTab.matches(bm.colorTag, bm.colorTag.mappedType) }
                            .filter { bm ->
                                if (normalizedQuery.isEmpty()) {
                                    true
                                } else {
                                    bm.surahName.contains(normalizedQuery, ignoreCase = true) ||
                                        bm.note.contains(normalizedQuery, ignoreCase = true) ||
                                        bm.pageNumber.toString() == normalizedQuery ||
                                        MushafsRegistry.findDefinition(bm.mushafId).arabicTitle.contains(normalizedQuery, ignoreCase = true)
                                }
                            }
                            .let { list ->
                                when (sortOrder) {
                                    BookmarkSortOrder.NEWEST -> list.sortedByDescending { it.updatedAtMillis }
                                    BookmarkSortOrder.OLDEST -> list.sortedBy { it.updatedAtMillis }
                                    BookmarkSortOrder.SURAH_NAME -> list.sortedWith(
                                        compareBy<MushafBookmarkEntry> { it.surahName }.thenBy { it.pageNumber }
                                    )
                                }
                            }

                        if (filtered.isEmpty() && filteredPluginBookmarks.isEmpty()) {
                            EmptyStateBox(
                                icon = Icons.Filled.Bookmark,
                                title = if (normalizedQuery.isNotEmpty()) "لا توجد نتائج مطابقة" else "لا توجد إشارات مرجعية بعد",
                                subtitle = if (normalizedQuery.isNotEmpty()) {
                                    "جرّب البحث باسم سورة آخر أو كلمة من ملاحظاتك."
                                } else {
                                    "اضغط على زر الإشارة 🔖 بجانب أي آية أو اضغط مطولاً داخل المصحف لإضافة إشارة مع ملاحظة."
                                }
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (filteredPluginBookmarks.isNotEmpty()) {
                                    item(key = "plugin_bookmarks_header") {
                                        Text(
                                            text = "إشارات المصاحف المضافة (${ArabicTextUtils.toArabicDigits(filteredPluginBookmarks.size)})",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    items(filteredPluginBookmarks, key = { "plugin_${it.id}" }) { bm ->
                                        val tagColor = Color(bm.colorTag.colorHex)
                                        val mushafDef = MushafsRegistry.findDefinition(bm.mushafId)
                                        val dateText = ArabicTextUtils.formatGregorianArabicDate(bm.updatedAtMillis)
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onOpenPluginBookmark(bm.mushafId, bm.pageNumber) }
                                                .testTag("plugin_bookmark_card_${bm.id}"),
                                            shape = RoundedCornerShape(16.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, tagColor.copy(alpha = 0.45f))
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(16.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = Color(mushafDef.accentColorHex).copy(alpha = 0.16f)
                                                    ) {
                                                        Text(
                                                            text = mushafDef.shortArabicTitle,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = MaterialTheme.colorScheme.primary,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                    if (dateText.isNotBlank()) {
                                                        Text(
                                                            text = dateText,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = "سورة ${bm.surahName} • الصفحة ${ArabicTextUtils.toArabicDigits(bm.pageNumber)}",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                if (bm.note.isNotBlank()) {
                                                    Text(
                                                        text = "📝 ${bm.note}",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Button(
                                                        onClick = { onOpenPluginBookmark(bm.mushafId, bm.pageNumber) },
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(44.dp),
                                                        shape = RoundedCornerShape(12.dp)
                                                    ) {
                                                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(Modifier.width(4.dp))
                                                        Text("انتقال", fontWeight = FontWeight.SemiBold)
                                                    }
                                                    OutlinedButton(
                                                        onClick = { editingPluginBookmark = bm },
                                                        modifier = Modifier.height(44.dp),
                                                        shape = RoundedCornerShape(12.dp)
                                                    ) {
                                                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(Modifier.width(4.dp))
                                                        Text("تعديل")
                                                    }
                                                    IconButton(
                                                        onClick = {
                                                            scope.launch {
                                                                MushafsRegistry.findPlugin(bm.mushafId)
                                                                    ?.deleteBookmark(context, bm.id)
                                                            }
                                                        },
                                                        modifier = Modifier.size(48.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.DeleteOutline,
                                                            contentDescription = "حذف الإشارة",
                                                            tint = MaterialTheme.colorScheme.error
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                items(filtered, key = { it.id }) { fav ->
                                    val tag = fav.colorTagEnum()
                                    val tagColor = Color(tag.colorHex)
                                    val dateText = ArabicTextUtils.formatGregorianArabicDate(fav.effectiveCreatedAtMillis())
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onOpenSurahAyah(fav.surahNumber.toInt(), fav.ayahNumber.toInt())
                                            }
                                            .testTag("bookmark_card_${fav.id}"),
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, tagColor.copy(alpha = 0.4f))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                                    Box(
                                                        modifier = Modifier
                                                            .size(12.dp)
                                                            .clip(CircleShape)
                                                            .background(tagColor)
                                                    )
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = tagColor.copy(alpha = 0.14f)
                                                    ) {
                                                        Text(
                                                            text = tag.shortLabel,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = tagColor,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                    if (fav.pageLevel) {
                                                        Surface(
                                                            shape = RoundedCornerShape(8.dp),
                                                            color = MaterialTheme.colorScheme.secondaryContainer
                                                        ) {
                                                            Text(
                                                                text = "صفحة كاملة",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                                if (dateText.isNotBlank()) {
                                                    Text(
                                                        text = dateText,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }

                                            Text(
                                                text = if (fav.pageLevel) {
                                                    "سورة ${fav.surahName} • الصفحة ${ArabicTextUtils.toArabicDigits(fav.pageNumber.toInt())}"
                                                } else {
                                                    "سورة ${fav.surahName} • الآية ${ArabicTextUtils.toArabicDigits(fav.ayahNumber.toInt())} • الصفحة ${ArabicTextUtils.toArabicDigits(fav.pageNumber.toInt())}"
                                                },
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )

                                            if (fav.note.isNotBlank()) {
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = tagColor.copy(alpha = 0.09f),
                                                    border = BorderStroke(0.6.dp, tagColor.copy(alpha = 0.25f))
                                                ) {
                                                    Text(
                                                        text = "📝 ${fav.note}",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                                    )
                                                }
                                            }

                                            val favPreviewRaw = "﴿${if (settings.showTashkeel) fav.ayahText else ArabicTextUtils.stripTashkeel(fav.ayahText)}﴾"
                                            Text(
                                                text = ArabicTextUtils.buildTajweedAnnotatedText(
                                                    text = favPreviewRaw,
                                                    baseColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    fontChoice = settings.arabicFont,
                                                    enableTajweed = false
                                                ),
                                                style = com.example.ui.theme.quranTextStyle(
                                                    fontFamily = activeQuranFont,
                                                    fontWeight = activeQuranWeight,
                                                    fontSize = 18.sp,
                                                    lineHeight = 35.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                ),
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis
                                            )

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Button(
                                                    onClick = {
                                                        onOpenSurahAyah(fav.surahNumber.toInt(), fav.ayahNumber.toInt())
                                                    },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(44.dp)
                                                        .testTag("bookmark_jump_${fav.id}"),
                                                    shape = RoundedCornerShape(12.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp)
                                                ) {
                                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("انتقال", fontWeight = FontWeight.SemiBold)
                                                }
                                                OutlinedButton(
                                                    onClick = { editingBookmark = fav },
                                                    modifier = Modifier
                                                        .height(44.dp)
                                                        .testTag("bookmark_edit_${fav.id}"),
                                                    shape = RoundedCornerShape(12.dp),
                                                    contentPadding = PaddingValues(horizontal = 12.dp)
                                                ) {
                                                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text("تعديل")
                                                }
                                                IconButton(
                                                    onClick = { viewModel.deleteFavorite(fav.id) },
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .testTag("bookmark_delete_${fav.id}")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.DeleteOutline,
                                                        contentDescription = "حذف الإشارة",
                                                        tint = MaterialTheme.colorScheme.error
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                item { Spacer(Modifier.height(72.dp)) }
                            }
                        }
                    }
                }
            } else if (selectedTab == 1) {
                ReadingLogContent(
                    viewModel = viewModel,
                    onOpenSurahAyah = onOpenSurahAyah
                )
            } else {
                when (val st = notesState) {
                    CloudUiState.Loading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    is CloudUiState.Error -> {
                        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                            Text(st.message, color = MaterialTheme.colorScheme.error)
                        }
                    }
                    is CloudUiState.Success -> {
                        if (st.data.isEmpty()) {
                            EmptyStateBox(
                                icon = Icons.Filled.EditNote,
                                title = "دفتر التدبر فارغ",
                                subtitle = "افتح أي آية في المصحف واختر (خاطرة) لتدوين تأملاتك وحفظها في جهازك."
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(st.data, key = { it.id }) { note ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onOpenSurahAyah(note.surahNumber.toInt(), note.ayahNumber.toInt())
                                            },
                                        shape = MaterialTheme.shapes.medium,
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${note.tag} • سورة ${note.surahName} (${ArabicTextUtils.toArabicDigits(note.ayahNumber.toInt())})",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                IconButton(
                                                    onClick = { viewModel.deleteNote(note.id) },
                                                    modifier = Modifier.size(48.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.DeleteOutline,
                                                        contentDescription = "حذف الخاطرة",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            Text(
                                                text = ArabicTextUtils.buildTajweedAnnotatedText(
                                                    text = "﴿${note.ayahText}﴾",
                                                    baseColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    fontChoice = settings.arabicFont,
                                                    enableTajweed = false
                                                ),
                                                style = com.example.ui.theme.quranTextStyle(
                                                    fontFamily = activeQuranFont,
                                                    fontWeight = activeQuranWeight,
                                                    fontSize = 17.sp,
                                                    lineHeight = 34.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                ),
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = note.noteText,
                                                fontFamily = TafsirFontFamily,
                                                fontSize = settings.tafsirFontSizeSp.sp,
                                                lineHeight = (settings.tafsirFontSizeSp * 1.6f).sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                                item { Spacer(Modifier.height(72.dp)) }
                            }
                        }
                    }
                }
            }
        }
    }

    editingBookmark?.let { fav ->
        BookmarkEditorBottomSheet(
            surahNumber = fav.surahNumber.toInt(),
            surahName = fav.surahName,
            ayahNumber = fav.ayahNumber.toInt(),
            pageNumber = fav.pageNumber.toInt(),
            ayahText = fav.ayahText,
            initialColorTag = fav.colorTagEnum(),
            initialNote = fav.note,
            initialPageLevel = fav.pageLevel,
            existingBookmarkId = fav.id,
            onDismiss = { editingBookmark = null },
            onSave = { colorTag, note, pageLevel ->
                viewModel.saveOrUpdateBookmark(
                    surahNumber = fav.surahNumber.toInt(),
                    surahName = fav.surahName,
                    ayahNumber = fav.ayahNumber.toInt(),
                    pageNumber = fav.pageNumber.toInt(),
                    ayahText = fav.ayahText,
                    colorTag = colorTag,
                    note = note,
                    pageLevel = pageLevel,
                    existingId = fav.id
                )
                editingBookmark = null
            }
        )
    }

    editingPluginBookmark?.let { bm ->
        BookmarkEditorBottomSheet(
            surahNumber = bm.surahNumber,
            surahName = bm.surahName,
            ayahNumber = bm.ayahNumber,
            pageNumber = bm.pageNumber,
            ayahText = "${MushafsRegistry.findDefinition(bm.mushafId).shortArabicTitle} • صفحة ${ArabicTextUtils.toArabicDigits(bm.pageNumber)}",
            initialColorTag = bm.colorTag,
            initialNote = bm.note,
            initialPageLevel = bm.pageLevel,
            existingBookmarkId = bm.id,
            onDismiss = { editingPluginBookmark = null },
            onSave = { colorTag, note, pageLevel ->
                scope.launch {
                    MushafsRegistry.findPlugin(bm.mushafId)?.saveOrUpdateBookmark(
                        context = context,
                        pageNumber = bm.pageNumber,
                        surahNumber = bm.surahNumber,
                        surahName = bm.surahName,
                        ayahNumber = bm.ayahNumber,
                        colorTag = colorTag,
                        note = note,
                        pageLevel = pageLevel,
                        existingId = bm.id
                    )
                }
                editingPluginBookmark = null
            }
        )
    }
}

@Composable
private fun EmptyStateBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                modifier = Modifier.size(48.dp)
            )
            Text(title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
