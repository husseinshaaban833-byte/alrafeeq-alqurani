package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.BookmarkType
import com.example.ui.CloudUiState
import com.example.ui.QuranViewModel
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FavoritesAndNotesScreen(
    viewModel: QuranViewModel,
    initialTab: Int = 0,
    onOpenSurahAyah: (surahNumber: Int, ayahNumber: Int) -> Unit
) {
    val favoritesState by viewModel.favoritesState.collectAsStateWithLifecycle()
    val notesState by viewModel.notesState.collectAsStateWithLifecycle()
    val activeWird by viewModel.activeWirdBookmark.collectAsStateWithLifecycle()
    val settings = LocalAppSettings.current
    val activeQuranFont = settings.arabicFont.toFontFamily()
    val activeQuranWeight = if (settings.isQuranTextBold) {
        settings.arabicFontWeight.toComposeWeight()
    } else {
        FontWeight.Normal
    }

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    var filterType by remember { mutableStateOf<BookmarkType?>(null) }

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
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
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
                FlowRow(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = filterType == null,
                        onClick = { filterType = null },
                        label = { Text("الكل") }
                    )
                    BookmarkType.entries.forEach { t ->
                        FilterChip(
                            selected = filterType == t,
                            onClick = { filterType = t },
                            label = { Text(t.arabicLabel) }
                        )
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
                        val filtered = if (filterType == null) st.data else st.data.filter { it.typeEnum() == filterType }
                        if (filtered.isEmpty()) {
                            EmptyStateBox(
                                icon = Icons.Filled.Bookmark,
                                title = "لا توجد علامات محفوظة بعد",
                                subtitle = "اضغط على أي آية داخل المصحف لحفظها في المفضلة أو الورد أو الحفظ."
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(filtered, key = { it.id }) { fav ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onOpenSurahAyah(fav.surahNumber.toInt(), fav.ayahNumber.toInt())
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
                                                Surface(
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = MaterialTheme.colorScheme.primaryContainer
                                                ) {
                                                    Text(
                                                        text = fav.typeEnum().arabicLabel,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                    )
                                                }
                                                IconButton(
                                                    onClick = { viewModel.deleteFavorite(fav.id) },
                                                    modifier = Modifier.size(48.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.DeleteOutline,
                                                        contentDescription = "حذف العلامة",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "﴿${if (settings.showTashkeel) fav.ayahText else ArabicTextUtils.stripTashkeel(fav.ayahText)}﴾",
                                                fontFamily = activeQuranFont,
                                                fontWeight = activeQuranWeight,
                                                fontSize = 19.sp,
                                                lineHeight = 32.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "سورة ${fav.surahName} • آية ${ArabicTextUtils.toArabicDigits(fav.ayahNumber.toInt())} • ص ${ArabicTextUtils.toArabicDigits(fav.pageNumber.toInt())}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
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
                                                text = "﴿${note.ayahText}﴾",
                                                fontFamily = activeQuranFont,
                                                fontWeight = activeQuranWeight,
                                                fontSize = 17.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2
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
