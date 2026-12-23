package com.example.mushafs.qatar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.mushafs.core.MushafBookmarkEntry
import com.example.util.ArabicTextUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QatarIndexSheet(
    indexData: QatarMushafIndexData,
    maxPage: Int,
    onJumpToPage: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "فهرس مصحف قطر",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("السور (${ArabicTextUtils.toArabicDigits(indexData.surahs.size)})") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("الأجزاء (٣٠)") })
                if (indexData.ahzab.isNotEmpty()) {
                    Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("الأحزاب") })
                }
            }

            if (selectedTab == 0) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("ابحث باسم السورة أو رقمها...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                val filtered = remember(search, indexData.surahs) {
                    val q = ArabicTextUtils.normalizeForSearch(search)
                    if (q.isBlank()) indexData.surahs
                    else indexData.surahs.filter {
                        ArabicTextUtils.normalizeForSearch(it.arabicName).contains(q) ||
                            it.surahNumber.toString() == q
                    }
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(filtered, key = { it.surahNumber }) { s ->
                        val hasPage = s.startPage in 1..maxPage.coerceAtLeast(1)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = hasPage) {
                                    onJumpToPage(s.startPage)
                                    onDismiss()
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${ArabicTextUtils.toArabicDigits(s.surahNumber)}. سورة ${s.arabicName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${s.revelationType} • ${ArabicTextUtils.toArabicDigits(s.ayahCount)} آية",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = if (hasPage) "ص ${ArabicTextUtils.toArabicDigits(s.startPage)}" else "غير مفهرسة",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (hasPage) QatarMushafColors.QuietGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else if (selectedTab == 1) {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(indexData.ajza, key = { it.juzNumber }) { j ->
                        val hasPage = j.startPage in 1..maxPage.coerceAtLeast(1)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = hasPage) {
                                    onJumpToPage(j.startPage)
                                    onDismiss()
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(j.arabicTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (hasPage) "ص ${ArabicTextUtils.toArabicDigits(j.startPage)}" else "غير مفهرس",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (hasPage) QatarMushafColors.QuietGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(indexData.ahzab, key = { it.hizbNumber }) { h ->
                        val hasPage = h.startPage in 1..maxPage.coerceAtLeast(1)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = hasPage) {
                                    onJumpToPage(h.startPage)
                                    onDismiss()
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("الحزب ${ArabicTextUtils.toArabicDigits(h.hizbNumber)}", style = MaterialTheme.typography.titleSmall)
                                Text("ص ${ArabicTextUtils.toArabicDigits(h.startPage)}", color = QatarMushafColors.QuietGold)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QatarBookmarksSheet(
    currentPage: Int,
    bookmarks: List<MushafBookmarkEntry>,
    onAddBookmark: (note: String) -> Unit,
    onJumpToPage: (Int) -> Unit,
    onDeleteBookmark: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var noteText by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "العلامات المرجعية لمصحف قطر",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("ملاحظة اختيارية للصفحة ${ArabicTextUtils.toArabicDigits(currentPage)}") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    onAddBookmark(noteText)
                    noteText = ""
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("qatar_add_bookmark_confirm_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = QatarMushafColors.DeepEmerald,
                    contentColor = QatarMushafColors.WarmIvory
                )
            ) {
                Icon(Icons.Filled.BookmarkAdd, contentDescription = null)
                Text("  حفظ علامة على الصفحة ${ArabicTextUtils.toArabicDigits(currentPage)}")
            }

            if (bookmarks.isEmpty()) {
                Text(
                    text = "لا توجد علامات مرجعية محفوظة بعد.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(bookmarks, key = { it.id }) { bm ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onJumpToPage(bm.pageNumber)
                                    onDismiss()
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            border = BorderStroke(0.8.dp, QatarMushafColors.QuietGold.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.Bookmark, contentDescription = null, tint = QatarMushafColors.QuietGold)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "ص ${ArabicTextUtils.toArabicDigits(bm.pageNumber)} • سورة ${bm.surahName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (bm.note.isNotBlank()) {
                                        Text(bm.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                IconButton(
                                    onClick = { onDeleteBookmark(bm.id) },
                                    modifier = Modifier.testTag("qatar_delete_bm_${bm.id}")
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "حذف العلامة", tint = QatarMushafColors.MutedError)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
fun QatarGoToPageDialog(
    maxPage: Int,
    onJump: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    val num = input.toIntOrNull()
    val valid = num != null && num in 1..maxPage.coerceAtLeast(1)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("الانتقال إلى صفحة") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("أدخل رقم الصفحة من ١ إلى ${ArabicTextUtils.toArabicDigits(maxPage)}:")
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.filter { ch -> ch.isDigit() } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    label = { Text("رقم الصفحة") }
                )
            }
        },
        confirmButton = {
            Button(
                enabled = valid,
                onClick = {
                    if (num != null) onJump(num)
                    onDismiss()
                }
            ) { Text("انتقال") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
