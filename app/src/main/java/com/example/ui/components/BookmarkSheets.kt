package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Ayah
import com.example.data.model.BookmarkColorTag
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.toComposeWeight
import com.example.ui.theme.toFontFamily
import com.example.util.ArabicTextUtils

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BookmarkEditorBottomSheet(
    surahNumber: Int,
    surahName: String,
    ayahNumber: Int,
    pageNumber: Int,
    ayahText: String,
    initialColorTag: BookmarkColorTag = BookmarkColorTag.GREEN,
    initialNote: String = "",
    initialPageLevel: Boolean = false,
    existingBookmarkId: String? = null,
    onDismiss: () -> Unit,
    onSave: (colorTag: BookmarkColorTag, note: String, pageLevel: Boolean) -> Unit
) {
    val settings = LocalAppSettings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedColorTag by remember(existingBookmarkId, initialColorTag) { mutableStateOf(initialColorTag) }
    var noteInput by remember(existingBookmarkId, initialNote) { mutableStateOf(initialNote) }
    var isPageLevel by remember(existingBookmarkId, initialPageLevel) { mutableStateOf(initialPageLevel) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Bookmark,
                    contentDescription = null,
                    tint = Color(selectedColorTag.colorHex),
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = if (existingBookmarkId != null) "تعديل الإشارة المرجعية" else "إضافة إشارة مرجعية",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }

            // Surah, Ayah & Page badge
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isPageLevel) {
                            "الصفحة ${ArabicTextUtils.toArabicDigits(pageNumber)} كاملة • سورة $surahName"
                        } else {
                            "سورة $surahName • الآية ${ArabicTextUtils.toArabicDigits(ayahNumber)}"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "ص ${ArabicTextUtils.toArabicDigits(pageNumber)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (existingBookmarkId == null) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !isPageLevel,
                        onClick = { isPageLevel = false },
                        modifier = Modifier.testTag("bookmark_scope_ayah"),
                        label = { Text("إشارة للآية") }
                    )
                    FilterChip(
                        selected = isPageLevel,
                        onClick = { isPageLevel = true },
                        modifier = Modifier.testTag("bookmark_scope_page"),
                        label = { Text("إشارة للصفحة كاملة") }
                    )
                }
            }

            // Ayah preview
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
            ) {
                val previewRaw = "﴿${if (settings.showTashkeel) ayahText else ArabicTextUtils.stripTashkeel(ayahText)}﴾"
                Text(
                    text = ArabicTextUtils.buildTajweedAnnotatedText(
                        text = previewRaw,
                        baseColor = MaterialTheme.colorScheme.onSurface,
                        fontChoice = settings.arabicFont,
                        enableTajweed = false
                    ),
                    style = com.example.ui.theme.quranTextStyle(
                        fontFamily = settings.arabicFont.toFontFamily(),
                        fontWeight = if (settings.isQuranTextBold) settings.arabicFontWeight.toComposeWeight() else FontWeight.Normal,
                        fontSize = 18.sp,
                        lineHeight = 35.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                )
            }

            OutlinedTextField(
                value = noteInput,
                onValueChange = { if (it.length <= 500) noteInput = it },
                label = { Text("عنوان أو ملاحظة الإشارة (اختياري)") },
                placeholder = { Text("مثال: موضع الحفظ اليومي أو آية للتدبر") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bookmark_note_input"),
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp)
            )

            Text(
                text = "تصنيف ولون الإشارة:",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BookmarkColorTag.entries.forEach { tag ->
                    val tagColor = Color(tag.colorHex)
                    val isSelected = selectedColorTag == tag
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedColorTag = tag },
                        modifier = Modifier.testTag("bookmark_color_${tag.name.lowercase()}"),
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(tagColor),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                        },
                        label = { Text(tag.arabicLabel) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = tagColor.copy(alpha = 0.16f),
                            selectedLabelColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            selectedBorderColor = tagColor,
                            selectedBorderWidth = 1.5.dp
                        )
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onSave(selectedColorTag, noteInput.trim(), isPageLevel) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("bookmark_save_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("حفظ الإشارة", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("bookmark_cancel_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("إلغاء")
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAyahActionSheet(
    ayah: Ayah,
    isAlreadyBookmarked: Boolean,
    onDismiss: () -> Unit,
    onAddBookmark: () -> Unit,
    onAddNote: () -> Unit,
    onShareAyah: () -> Unit,
    onCopyAyah: () -> Unit,
    onPlayRecitation: () -> Unit,
    onShowTafsir: () -> Unit
) {
    val settings = LocalAppSettings.current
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
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "سورة ${ayah.surahName} • الآية ${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)} • ص ${ArabicTextUtils.toArabicDigits(ayah.page)}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            val quickPreviewRaw = "﴿${if (settings.showTashkeel) ayah.textUthmani else ArabicTextUtils.stripTashkeel(ayah.textUthmani)}﴾"
            Text(
                text = ArabicTextUtils.buildTajweedAnnotatedText(
                    text = quickPreviewRaw,
                    baseColor = MaterialTheme.colorScheme.onSurface,
                    fontChoice = settings.arabicFont,
                    enableTajweed = false
                ),
                style = com.example.ui.theme.quranTextStyle(
                    fontFamily = settings.arabicFont.toFontFamily(),
                    fontWeight = if (settings.isQuranTextBold) settings.arabicFontWeight.toComposeWeight() else FontWeight.Normal,
                    fontSize = 18.sp,
                    lineHeight = 35.sp,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            QuickActionMenuRow(
                icon = Icons.Filled.BookmarkAdd,
                title = if (isAlreadyBookmarked) "تعديل / إضافة إشارة مرجعية" else "إضافة إشارة مرجعية",
                accent = MaterialTheme.colorScheme.primary,
                testTag = "quick_menu_add_bookmark",
                onClick = {
                    onDismiss()
                    onAddBookmark()
                }
            )
            QuickActionMenuRow(
                icon = Icons.AutoMirrored.Filled.NoteAdd,
                title = "إضافة ملاحظة أو خاطرة",
                accent = AntiqueGold,
                testTag = "quick_menu_add_note",
                onClick = {
                    onDismiss()
                    onAddNote()
                }
            )
            QuickActionMenuRow(
                icon = Icons.Filled.Share,
                title = "مشاركة الآية",
                accent = MaterialTheme.colorScheme.primary,
                testTag = "quick_menu_share_ayah",
                onClick = {
                    onDismiss()
                    onShareAyah()
                }
            )
            QuickActionMenuRow(
                icon = Icons.Filled.ContentCopy,
                title = "نسخ الآية",
                accent = MaterialTheme.colorScheme.secondary,
                testTag = "quick_menu_copy_ayah",
                onClick = {
                    onDismiss()
                    onCopyAyah()
                }
            )
            QuickActionMenuRow(
                icon = Icons.Filled.PlayArrow,
                title = "تشغيل التلاوة",
                accent = MaterialTheme.colorScheme.primary,
                testTag = "quick_menu_play_ayah",
                onClick = {
                    onDismiss()
                    onPlayRecitation()
                }
            )
            QuickActionMenuRow(
                icon = Icons.AutoMirrored.Filled.MenuBook,
                title = "عرض التفسير",
                accent = MaterialTheme.colorScheme.primary,
                testTag = "quick_menu_show_tafsir",
                onClick = {
                    onDismiss()
                    onShowTafsir()
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun QuickActionMenuRow(
    icon: ImageVector,
    title: String,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
