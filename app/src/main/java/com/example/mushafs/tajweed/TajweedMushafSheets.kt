package com.example.mushafs.tajweed

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.QuranCatalog
import com.example.data.model.SearchResultItem
import com.example.mushafs.core.MushafBookmarkEntry
import com.example.mushafs.core.MushafOrientationMode
import com.example.mushafs.core.MushafPageLayoutMode
import com.example.mushafs.core.MushafSpreadLayoutHelper
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.SoftGold
import com.example.util.ArabicTextUtils
import kotlinx.coroutines.delay

private val TajweedEmerald = Color(0xFF145A32)

/**
 * Interactive bottom sheet presenting the Dar Al-Ma'rifah Tajweed color legend
 * and one-tap access to the scanned 28-rule wheel, example page, Azhar approval, cover, and Dua Khatm.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TajweedGuideSheet(
    onOpenExtraPage: (TajweedExtraPage) -> Unit,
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
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = TajweedEmerald.copy(alpha = 0.14f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Palette, contentDescription = null, tint = TajweedEmerald, modifier = Modifier.size(22.dp))
                    }
                }
                Column {
                    Text(
                        text = "دليل ألوان مصحف التجويد",
                        fontFamily = CalligraphyFontFamily,
                        fontSize = 22.sp,
                        color = TajweedEmerald
                    )
                    Text(
                        text = "دار المعرفة • ٢٨ حكماً تجويدياً بالألوان",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            TajweedColorLegend.forEach { rule ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(0.6.dp, Color(rule.colorHex).copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Color(rule.colorHex))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rule.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = rule.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            Text(
                text = "صفحات المصحف التوضيحية والختم",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = TajweedEmerald
            )

            TajweedExtraPage.entries.forEach { extra ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onDismiss()
                            onOpenExtraPage(extra)
                        }
                        .testTag("tajweed_extra_${extra.name.lowercase()}"),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.8.dp, AntiqueGold.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Image,
                            contentDescription = null,
                            tint = AntiqueGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = extra.arabicTitle,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = extra.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Full-screen pinch/double-tap zoom viewer for bundled Tajweed Mushaf extra pages
 * (28-rule wheel, annotated example, cover, Azhar approval, Dua Khatm al-Quran).
 */
@Composable
internal fun TajweedExtraPageDialog(
    extraPage: TajweedExtraPage,
    imageRepo: TajweedPageImageRepository,
    onSelectExtraPage: (TajweedExtraPage) -> Unit,
    onDismiss: () -> Unit
) {
    var zoomScale by remember(extraPage) { mutableFloatStateOf(1f) }
    var panOffset by remember(extraPage) { mutableStateOf(Offset.Zero) }
    val state by produceState<TajweedPageLoadState>(
        initialValue = TajweedPageLoadState.Loading,
        key1 = extraPage
    ) {
        value = TajweedPageLoadState.Loading
        value = imageRepo.loadExtraPage(extraPage)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0A1D14))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 64.dp, bottom = 52.dp)
                        .pointerInput(extraPage) {
                            detectTapGestures(
                                onDoubleTap = {
                                    if (zoomScale > 1.15f) {
                                        zoomScale = 1f
                                        panOffset = Offset.Zero
                                    } else {
                                        zoomScale = 2.2f
                                    }
                                }
                            )
                        }
                        .pointerInput(extraPage) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                if (zoom != 1f || zoomScale > 1.02f) {
                                    val next = MushafSpreadLayoutHelper.clampZoom(zoomScale, zoom)
                                    zoomScale = next
                                    panOffset = MushafSpreadLayoutHelper.clampPanOffset(
                                        candidate = panOffset + pan,
                                        zoomScale = next,
                                        contentWidthPx = size.width.toFloat(),
                                        contentHeightPx = size.height.toFloat()
                                    )
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    when (val s = state) {
                        is TajweedPageLoadState.Loading -> CircularProgressIndicator(color = SoftGold)
                        is TajweedPageLoadState.Error -> Text(s.message, color = Color.White)
                        is TajweedPageLoadState.Ready -> {
                            val bmp = remember(s.bitmap) { s.bitmap.asImageBitmap() }
                            Image(
                                bitmap = bmp,
                                contentDescription = extraPage.arabicTitle,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp)
                                    .graphicsLayer {
                                        scaleX = zoomScale
                                        scaleY = zoomScale
                                        translationX = panOffset.x
                                        translationY = panOffset.y
                                    }
                            )
                        }
                    }
                }

                // Header
                Surface(
                    color = TajweedEmerald,
                    modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .height(58.dp)
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = SoftGold)
                        }
                        Text(
                            text = extraPage.arabicTitle,
                            fontFamily = CalligraphyFontFamily,
                            fontSize = 20.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.size(48.dp))
                    }
                }

                // Quick switcher for Dua Khatm 1/2
                if (extraPage == TajweedExtraPage.DUA_KHATM_1 || extraPage == TajweedExtraPage.DUA_KHATM_2) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(TajweedExtraPage.DUA_KHATM_1 to "صفحة أ", TajweedExtraPage.DUA_KHATM_2 to "صفحة ب").forEach { (p, label) ->
                            val selected = p == extraPage
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (selected) AntiqueGold else Color.White.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { onSelectExtraPage(p) }
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) DarkGoldText else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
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
internal fun TajweedIndexSheet(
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
                    text = "فهرس مصحف التجويد",
                    fontFamily = CalligraphyFontFamily,
                    fontSize = 22.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                IconButton(
                    onClick = onOpenSearch,
                    modifier = Modifier.testTag("tajweed_index_open_search_btn")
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
                            .testTag("tajweed_surah_filter_input"),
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
                                    .testTag("tajweed_surah_item_${surah.number}"),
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
                                            color = TajweedEmerald.copy(alpha = 0.14f)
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
                                    .testTag("tajweed_juz_item_${juz.number}"),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = juz.arabicTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "صفحة ${ArabicTextUtils.toArabicDigits(juz.startPage)}",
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
                        Text(
                            text = "الانتقال المباشر إلى صفحة (١ - ٦٠٤)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = pageInput,
                            onValueChange = { raw ->
                                pageInput = raw.filter { it.isDigit() }.take(3)
                            },
                            label = { Text("رقم الصفحة") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tajweed_goto_page_input")
                        )
                        Button(
                            onClick = {
                                val parsed = pageInput.toIntOrNull()?.coerceIn(1, TajweedMushafProfile.TOTAL_PAGES) ?: currentPage
                                onSelectPage(parsed)
                                onDismiss()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("tajweed_goto_page_btn"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AntiqueGold,
                                contentColor = DarkGoldText
                            )
                        ) {
                            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("فتح الصفحة", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                3 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (bookmarks.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bookmark,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "لا توجد علامات محفوظة في مصحف التجويد بعد",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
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
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("إدارة كل العلامات المرجعية")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TajweedSearchSheet(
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
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "البحث في آيات القرآن",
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
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tajweed_search_input")
            )
            when {
                isSearching -> Box(
                    modifier = Modifier.fillMaxWidth().padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = TajweedEmerald)
                }
                query.trim().length >= 2 && results.isEmpty() -> Text(
                    text = "لا توجد نتائج مطابقة لبحثك.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 20.dp)
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(results, key = { "${it.surahNumber}:${it.ayahNumber}" }) { item ->
                        val targetPage = if (item.pageNumber in 1..604) {
                            item.pageNumber
                        } else {
                            TajweedMushafPageMap.getPageForAyah(item.surahNumber, item.ayahNumber)
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectPage(targetPage)
                                    onDismiss()
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "سورة ${item.surahName} • آية ${ArabicTextUtils.toArabicDigits(item.ayahNumber)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TajweedEmerald,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "ص ${ArabicTextUtils.toArabicDigits(targetPage)}",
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
internal fun TajweedDisplaySettingsSheet(
    orientationMode: MushafOrientationMode,
    layoutMode: MushafPageLayoutMode,
    isFullScreen: Boolean,
    isCinematicMode: Boolean,
    warmPaperTint: Boolean,
    followAudio: Boolean,
    onOrientationModeChange: (MushafOrientationMode) -> Unit,
    onLayoutModeChange: (MushafPageLayoutMode) -> Unit,
    onFullScreenChange: (Boolean) -> Unit,
    onCinematicModeChange: (Boolean) -> Unit,
    onWarmPaperTintChange: (Boolean) -> Unit,
    onFollowAudioChange: (Boolean) -> Unit,
    onOpenGuide: () -> Unit,
    onOpenDuaKhatm: () -> Unit,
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
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "إعدادات عرض مصحف التجويد",
                fontFamily = CalligraphyFontFamily,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.primary
            )

            // Orientation selector
            Text(
                text = "اتجاه الشاشة",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple(MushafOrientationMode.AUTO, "تلقائي", Icons.Filled.ScreenRotation),
                    Triple(MushafOrientationMode.PORTRAIT, "رأسي", Icons.Filled.ScreenLockPortrait),
                    Triple(MushafOrientationMode.LANDSCAPE, "أفقي", Icons.Filled.StayCurrentLandscape)
                ).forEach { (mode, label, icon) ->
                    val selected = orientationMode == mode
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable { onOrientationModeChange(mode) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) TajweedEmerald else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (selected) AntiqueGold else Color.Transparent)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (selected) SoftGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            // Landscape spread mode
            Text(
                text = "نمط العرض الأفقي",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    MushafPageLayoutMode.SINGLE_PAGE to "صفحة واحدة",
                    MushafPageLayoutMode.TWO_PAGE_SPREAD to "صفحتان متقابلتان"
                ).forEach { (mode, label) ->
                    val selected = layoutMode == mode
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable { onLayoutModeChange(mode) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) TajweedEmerald else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (selected) AntiqueGold else Color.Transparent)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (mode == MushafPageLayoutMode.SINGLE_PAGE) {
                                    Icons.Outlined.Description
                                } else {
                                    Icons.AutoMirrored.Filled.MenuBook
                                },
                                contentDescription = null,
                                tint = if (selected) SoftGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            HorizontalDivider()

            TajweedToggleRow(
                icon = Icons.Filled.Fullscreen,
                title = "وضع ملء الشاشة",
                subtitle = "إخفاء الأشرطة لقراءة هادئة بكامل المساحة",
                checked = isFullScreen,
                onCheckedChange = onFullScreenChange
            )
            TajweedToggleRow(
                icon = Icons.Filled.AutoAwesome,
                title = "الوضع السينمائي (صفحتان أفقي)",
                subtitle = "عرض صفحتين متقابلتين بملء الشاشة",
                checked = isCinematicMode,
                onCheckedChange = onCinematicModeChange
            )
            TajweedToggleRow(
                icon = Icons.Filled.Palette,
                title = "تأثير الورق الدافئ",
                subtitle = "مُعطّل افتراضياً للحفاظ على دقة ألوان التجويد الأصلية",
                checked = warmPaperTint,
                onCheckedChange = onWarmPaperTintChange
            )
            TajweedToggleRow(
                icon = Icons.Filled.GraphicEq,
                title = "تتبع التلاوة تلقائياً",
                subtitle = "الانتقال إلى الصفحة الموافقة للآية المتلوّة",
                checked = followAudio,
                onCheckedChange = onFollowAudioChange
            )

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenGuide()
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, TajweedEmerald)
                ) {
                    Icon(Icons.Filled.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("دليل الألوان")
                }
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenDuaKhatm()
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, AntiqueGold)
                ) {
                    Text("دعاء الختم")
                }
            }
        }
    }
}

@Composable
private fun TajweedToggleRow(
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
            Icon(icon, contentDescription = null, tint = TajweedEmerald, modifier = Modifier.size(22.dp))
            Column {
                Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = SoftGold,
                checkedTrackColor = TajweedEmerald
            )
        )
    }
}
