package com.example.mushafs.madaniimages

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.ScreenLockPortrait
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.StayCurrentLandscape
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.QuranCatalog
import com.example.data.model.SearchResultItem
import com.example.mushafs.core.MushafBookmarkEntry
import com.example.mushafs.core.MushafOrientationMode
import com.example.mushafs.core.MushafPageLayoutMode
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.DarkGoldText
import com.example.util.ArabicTextUtils
import kotlinx.coroutines.delay
import java.util.Locale

private val EmeraldAccent = Color(0xFF0A4D3C)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MadaniIndexSheet(
    currentPage: Int,
    bookmarks: List<MushafBookmarkEntry>,
    onSelectPage: (Int) -> Unit,
    onDeleteBookmark: (String) -> Unit,
    onOpenBookmarksScreen: () -> Unit,
    onOpenSearch: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }
    var surahFilter by remember { mutableStateOf("") }
    var pageInput by remember { mutableStateOf(currentPage.toString()) }
    val filteredSurahs = remember(surahFilter) { QuranCatalog.filterSurahs(surahFilter) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .padding(bottom = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "فهرس المصحف المصوّر",
                    fontFamily = CalligraphyFontFamily,
                    fontSize = 22.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(
                    onClick = onOpenSearch,
                    modifier = Modifier.testTag("madani_img_index_open_search_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "البحث في آيات المصحف",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                listOf("السور", "الأجزاء", "صفحة", "العلامات").forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                text = label,
                                fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                0 -> {
                    OutlinedTextField(
                        value = surahFilter,
                        onValueChange = { surahFilter = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("madani_img_surah_filter_input"),
                        placeholder = { Text("ابحث باسم السورة أو رقمها...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredSurahs, key = { it.number }) { surah ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelectPage(surah.startPage)
                                        onDismiss()
                                    }
                                    .testTag("madani_img_surah_item_${surah.number}"),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = EmeraldAccent.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = ArabicTextUtils.toArabicDigits(surah.number),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = "سورة ${surah.arabicName}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${surah.revelationType} • ${ArabicTextUtils.toArabicDigits(surah.ayahCount)} آية",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Text(
                                        text = "ص ${ArabicTextUtils.toArabicDigits(surah.startPage)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AntiqueGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(QuranCatalog.ajza, key = { it.number }) { juz ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelectPage(juz.startPage)
                                        onDismiss()
                                    }
                                    .testTag("madani_img_juz_item_${juz.number}"),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = juz.arabicTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "بداية سورة ${juz.startSurahName} • آية ${ArabicTextUtils.toArabicDigits(juz.startAyah)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "ص ${ArabicTextUtils.toArabicDigits(juz.startPage)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AntiqueGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                2 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val parsed = pageInput.trim().toIntOrNull()
                        val validPage = parsed?.takeIf { it in 1..MadaniImagesMushafProfile.TOTAL_PAGES }
                        val previewHeader = validPage?.let { MadaniImagesPageMap.getPageHeaderInfo(it) }

                        OutlinedTextField(
                            value = pageInput,
                            onValueChange = { raw ->
                                if (raw.length <= 3 && raw.all { it.isDigit() }) {
                                    pageInput = raw
                                }
                            },
                            label = { Text("رقم الصفحة (١ إلى ٦٠٤)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("madani_img_page_jump_input"),
                            shape = RoundedCornerShape(14.dp)
                        )
                        if (previewHeader != null) {
                            Text(
                                text = "${previewHeader.surahDisplayLabel} • ${previewHeader.juzInfo.arabicTitle}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Button(
                            onClick = {
                                if (validPage != null) {
                                    onSelectPage(validPage)
                                    onDismiss()
                                }
                            },
                            enabled = validPage != null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("madani_img_page_jump_confirm_btn"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AntiqueGold,
                                contentColor = DarkGoldText
                            )
                        ) {
                            Text("الانتقال إلى الصفحة", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                else -> {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (bookmarks.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bookmark,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "لا توجد علامات مرجعية محفوظة لهذا المصحف بعد.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(bookmarks, key = { it.id }) { bm ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onSelectPage(bm.pageNumber)
                                                onDismiss()
                                            },
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "سورة ${bm.surahName} • ص ${ArabicTextUtils.toArabicDigits(bm.pageNumber)}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                if (bm.note.isNotBlank()) {
                                                    Text(
                                                        text = bm.note,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            IconButton(onClick = { onDeleteBookmark(bm.id) }) {
                                                Icon(
                                                    imageVector = Icons.Filled.DeleteOutline,
                                                    contentDescription = "حذف العلامة",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onOpenBookmarksScreen()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("فتح شاشة جميع الإشارات المرجعية")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MadaniSearchSheet(
    onSearchVerses: suspend (String) -> List<SearchResultItem>,
    onSelectPage: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }
    var results by remember { mutableStateOf<List<SearchResultItem>>(emptyList()) }

    LaunchedEffect(query) {
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            results = emptyList()
            isSearching = false
            return@LaunchedEffect
        }
        delay(280L)
        isSearching = true
        results = onSearchVerses(trimmed)
        isSearching = false
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 540.dp)
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "البحث في آيات المصحف",
                fontFamily = CalligraphyFontFamily,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.primary
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("اكتب كلمة أو جزءاً من آية...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("madani_img_search_input"),
                shape = RoundedCornerShape(14.dp)
            )
            if (isSearching) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(results, key = { "${it.surahNumber}_${it.ayahNumber}" }) { item ->
                        val page = item.pageNumber.coerceIn(1, MadaniImagesMushafProfile.TOTAL_PAGES)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectPage(page)
                                    onDismiss()
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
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
                                        text = "سورة ${item.surahName} • آية ${ArabicTextUtils.toArabicDigits(item.ayahNumber)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "ص ${ArabicTextUtils.toArabicDigits(page)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = AntiqueGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = item.ayahText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 2,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MadaniDisplayAndCacheSheet(
    currentJuz: Int,
    orientationMode: MushafOrientationMode,
    layoutMode: MushafPageLayoutMode,
    isFullScreen: Boolean,
    isCinematicMode: Boolean,
    warmPaperTint: Boolean,
    followAudio: Boolean,
    cacheSummary: CacheSummary,
    isDownloadingJuz: Boolean,
    downloadProgress: Pair<Int, Int>,
    onOrientationModeChange: (MushafOrientationMode) -> Unit,
    onLayoutModeChange: (MushafPageLayoutMode) -> Unit,
    onFullScreenChange: (Boolean) -> Unit,
    onCinematicModeChange: (Boolean) -> Unit,
    onWarmPaperTintChange: (Boolean) -> Unit,
    onFollowAudioChange: (Boolean) -> Unit,
    onDownloadCurrentJuz: () -> Unit,
    onClearCache: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "إعدادات المصحف المصوّر",
                fontFamily = CalligraphyFontFamily,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.primary
            )

            Text("اتجاه الشاشة", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MushafOrientationMode.entries.forEach { mode ->
                    val selected = mode == orientationMode
                    val icon = when (mode) {
                        MushafOrientationMode.AUTO -> Icons.Filled.ScreenRotation
                        MushafOrientationMode.PORTRAIT -> Icons.Filled.ScreenLockPortrait
                        MushafOrientationMode.LANDSCAPE -> Icons.Filled.StayCurrentLandscape
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOrientationModeChange(mode) }
                            .testTag("madani_img_orientation_${mode.raw}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            if (selected) 1.5.dp else 0.7.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(mode.arabicLabel, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                    }
                }
            }

            Text("تخطيط الوضع الأفقي والشاشات الواسعة", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MushafPageLayoutMode.entries.forEach { mode ->
                    val selected = mode == layoutMode
                    val icon = if (mode == MushafPageLayoutMode.SINGLE_PAGE) {
                        Icons.Outlined.Description
                    } else {
                        Icons.AutoMirrored.Filled.MenuBook
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onLayoutModeChange(mode) }
                            .testTag("madani_img_layout_${mode.raw}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            if (selected) 1.5.dp else 0.7.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(mode.arabicLabel, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                        }
                    }
                }
            }

            HorizontalDivider()

            ToggleSettingRow(
                icon = Icons.Filled.Fullscreen,
                title = "وضع ملء الشاشة",
                subtitle = "إخفاء الأشرطة لعرض أوسع للصفحة",
                checked = isFullScreen,
                onCheckedChange = onFullScreenChange
            )
            ToggleSettingRow(
                icon = Icons.Filled.AutoAwesome,
                title = "وضع القراءة السينمائي",
                subtitle = "وضع أفقي مريح بصفحتين متقابلتين على الشاشات الواسعة",
                checked = isCinematicMode,
                onCheckedChange = onCinematicModeChange
            )
            ToggleSettingRow(
                icon = Icons.Filled.Palette,
                title = "درجة ورق دافئة مريحة للعين",
                subtitle = "تحويل خلفية الصفحة البيضاء إلى لون ورق مصحف دافئ",
                checked = warmPaperTint,
                onCheckedChange = onWarmPaperTintChange
            )
            ToggleSettingRow(
                icon = Icons.Filled.GraphicEq,
                title = "متابعة التلاوة الصوتية تلقائياً",
                subtitle = "قلب الصفحة تلقائياً عند الانتقال لصفحة الآية المتلوة",
                checked = followAudio,
                onCheckedChange = onFollowAudioChange
            )

            HorizontalDivider()

            Text("الحفظ للقراءة بدون إنترنت", style = MaterialTheme.typography.titleSmall)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val sizeText = String.format(Locale.US, "%.1f MB", cacheSummary.totalSizeMb)
                    Text(
                        text = "الصفحات المحفوظة محلياً: ${ArabicTextUtils.toArabicDigits(cacheSummary.cachedCount)} من ٦٠٤ ($sizeText)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isDownloadingJuz) {
                        val (done, total) = downloadProgress
                        LinearProgressIndicator(
                            progress = { if (total > 0) done.toFloat() / total.toFloat() else 0f },
                            modifier = Modifier.fillMaxWidth(),
                            color = AntiqueGold
                        )
                        Text(
                            text = "جارٍ حفظ صفحات الجزء ${ArabicTextUtils.toArabicDigits(currentJuz)}: ${ArabicTextUtils.toArabicDigits(done)} / ${ArabicTextUtils.toArabicDigits(total)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onDownloadCurrentJuz,
                            enabled = !isDownloadingJuz,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("madani_img_download_juz_btn"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldAccent,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Filled.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("حفظ الجزء ${ArabicTextUtils.toArabicDigits(currentJuz)}", maxLines = 1)
                        }
                        if (cacheSummary.cachedCount > 0) {
                            OutlinedButton(
                                onClick = onClearCache,
                                enabled = !isDownloadingJuz,
                                modifier = Modifier.height(48.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("مسح الكاش", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleSettingRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = DarkGoldText,
                checkedTrackColor = AntiqueGold
            )
        )
    }
}
