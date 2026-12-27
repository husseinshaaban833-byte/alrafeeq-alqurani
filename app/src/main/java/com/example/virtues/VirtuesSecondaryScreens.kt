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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ShortText
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import java.util.Locale

fun formatVirtueFullText(item: VirtueItem): String = buildString {
    appendLine("✨ ${item.title}")
    if (item.surah.isNotBlank()) {
        val ref = if (item.ayah.isNotBlank()) {
            "سورة ${item.surah} • الآية ${ArabicTextUtils.convertDigitsToArabicIndic(item.ayah)}"
        } else {
            "سورة ${item.surah}"
        }
        appendLine("📖 $ref")
    }
    appendLine()
    appendLine("الفضل:")
    appendLine(item.virtueText)
    appendLine()
    appendLine("الدليل (${item.evidenceType}):")
    appendLine(item.evidenceText)
    appendLine()
    appendLine("المصدر: ${item.source}")
    if (item.hadithGrade.isNotBlank()) {
        appendLine("درجة الحديث أو الأثر: ${item.hadithGrade}")
    }
}

fun formatVirtueShortText(item: VirtueItem): String = buildString {
    appendLine("✨ ${item.title}")
    appendLine(item.summaryText)
    append("المصدر: ${item.source}")
}

@Composable
fun VirtuesFavoritesScreen(
    favoriteItems: List<VirtueItem>,
    palette: VirtuesPalette,
    onBack: () -> Unit,
    onOpenDetail: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onShareVirtue: (VirtueItem) -> Unit
) {
    VirtueEntranceContainer(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .testTag("virtues_favorites_screen")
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
                Surface(color = palette.card, tonalElevation = 2.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("virtues_favorites_back_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "رجوع",
                                    tint = palette.primaryGreen
                                )
                            }
                            Text(
                                text = "المفضلة",
                                fontFamily = CalligraphyFontFamily,
                                fontSize = 24.sp,
                                color = palette.textPrimary
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            SectionSidebarsToggleButton(
                                tintActive = palette.primaryGreen,
                                tintInactive = palette.textSecondary,
                                testTag = "virtues_favorites_sidebars_toggle_btn"
                            )
                            VirtueBadgePill(
                                text = "${ArabicTextUtils.toArabicDigits(favoriteItems.size)} محفوظ",
                                bgColor = palette.softGoldBg,
                                contentColor = palette.gold,
                                modifier = Modifier.padding(end = 10.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = palette.cardBorder)

                LazyColumnWithReadingSidebars(
                    sectionLabel = "المفضلة",
                    contentKey = "virtues_favorites",
                    modifier = Modifier.fillMaxSize(),
                    topPadding = 16.dp,
                    bottomPadding = 24.dp,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    paletteOverride = palette.toSidebarReaderPalette(),
                    testTagPrefix = "virtues"
                ) {
                    if (favoriteItems.isEmpty()) {
                        item(key = "favorites_empty") {
                            VirtuesEmptyStateCard(
                                icon = Icons.Filled.FavoriteBorder,
                                title = "لا توجد فضائل محفوظة بعد",
                                subtitle = "ابدأ بإضافة العناصر المفضلة لديك",
                                palette = palette,
                                modifier = Modifier.testTag("virtues_favorites_empty")
                            )
                        }
                    } else {
                        items(favoriteItems, key = { "fav_${it.id}" }) { item ->
                            VirtueSummaryCard(
                                item = item,
                                palette = palette,
                                onOpenDetail = { onOpenDetail(item.id) },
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

@Composable
fun VirtuesGroupScreen(
    group: VirtueSmartGroup,
    items: List<VirtueItem>,
    palette: VirtuesPalette,
    onBack: () -> Unit,
    onOpenDetail: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onShareVirtue: (VirtueItem) -> Unit
) {
    VirtueEntranceContainer(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .testTag("virtues_group_screen")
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
                                    .testTag("virtues_group_back_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "رجوع",
                                    tint = palette.primaryGreen
                                )
                            }
                            Text(
                                text = group.title,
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
                                testTag = "virtues_group_sidebars_toggle_btn"
                            )
                            VirtueBadgePill(
                                text = "${ArabicTextUtils.toArabicDigits(items.size)} عنصر",
                                bgColor = palette.softGreenBg,
                                contentColor = palette.primaryGreen,
                                modifier = Modifier.padding(end = 10.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = palette.cardBorder)

                LazyColumnWithReadingSidebars(
                    sectionLabel = "القسم",
                    contentKey = "virtues_group_${group.name}",
                    modifier = Modifier.fillMaxSize(),
                    topPadding = 16.dp,
                    bottomPadding = 24.dp,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    paletteOverride = palette.toSidebarReaderPalette(),
                    testTagPrefix = "virtues"
                ) {
                    item(key = "group_header") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = palette.card,
                            border = BorderStroke(1.dp, palette.gold.copy(alpha = 0.55f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .islamicGeometricPattern(palette.gold.copy(alpha = 0.08f))
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = group.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.primaryGreen
                                )
                                Text(
                                    text = group.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }

                    if (items.isEmpty()) {
                        item(key = "group_empty") {
                            VirtuesEmptyStateCard(
                                title = "سيتم توفير محتوى هذا القسم قريباً",
                                subtitle = "يمكنك استعراض المجموعات الذكية الأخرى",
                                palette = palette
                            )
                        }
                    } else {
                        items(items, key = { "grp_${group.name}_${it.id}" }) { item ->
                            VirtueSummaryCard(
                                item = item,
                                palette = palette,
                                onOpenDetail = { onOpenDetail(item.id) },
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VirtueShareBottomSheet(
    item: VirtueItem,
    palette: VirtuesPalette,
    onDismiss: () -> Unit,
    onShareFullText: (VirtueItem) -> Unit,
    onShareShortText: (VirtueItem) -> Unit,
    onCopyFormatted: (VirtueItem) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.card
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "مشاركة الفضيلة",
                fontFamily = CalligraphyFontFamily,
                fontSize = 24.sp,
                color = palette.textPrimary
            )
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = palette.primaryGreen
            )

            ShareOptionTile(
                icon = Icons.Filled.Share,
                title = "مشاركة البطاقة الكاملة",
                subtitle = "العنوان والفضل والدليل والمصدر منسقاً",
                accent = palette.primaryGreen,
                palette = palette,
                testTag = "virtue_share_full_option",
                onClick = {
                    onShareFullText(item)
                    onDismiss()
                }
            )
            ShareOptionTile(
                icon = Icons.AutoMirrored.Filled.ShortText,
                title = "مشاركة ملخص مقتضب",
                subtitle = "نص سريع ومختصر مناسب للرسائل",
                accent = palette.gold,
                palette = palette,
                testTag = "virtue_share_short_option",
                onClick = {
                    onShareShortText(item)
                    onDismiss()
                }
            )
            ShareOptionTile(
                icon = Icons.Filled.ContentCopy,
                title = "نسخ النص المنسّق",
                subtitle = "حفظ نص الفضيلة في الحافظة",
                accent = palette.primaryGreen,
                palette = palette,
                testTag = "virtue_share_copy_option",
                onClick = {
                    onCopyFormatted(item)
                    onDismiss()
                }
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ShareOptionTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    palette: VirtuesPalette,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = palette.background,
        border = BorderStroke(1.dp, palette.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VirtueReminderBottomSheet(
    item: VirtueItem,
    palette: VirtuesPalette,
    onDismiss: () -> Unit,
    onSaveReminder: (VirtueReminderSchedule, Int, Int) -> Unit
) {
    var selectedSchedule by remember { mutableStateOf(VirtueReminderSchedule.DAILY) }
    var hour by remember { mutableIntStateOf(VirtueReminderSchedule.DAILY.defaultHour) }
    var minute by remember { mutableIntStateOf(VirtueReminderSchedule.DAILY.defaultMinute) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.card
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = palette.gold)
                Text(
                    text = "إنشاء تذكير بالفضل والورد",
                    fontFamily = CalligraphyFontFamily,
                    fontSize = 23.sp,
                    color = palette.textPrimary
                )
            }
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = palette.primaryGreen
            )

            Text(
                text = "اختر الموعد المناسب:",
                style = MaterialTheme.typography.labelLarge,
                color = palette.textSecondary
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VirtueReminderSchedule.entries.forEach { schedule ->
                    val selected = selectedSchedule == schedule
                    FilterChip(
                        selected = selected,
                        onClick = {
                            selectedSchedule = schedule
                            hour = schedule.defaultHour
                            minute = schedule.defaultMinute
                        },
                        label = { Text(schedule.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.softGreenBg,
                            selectedLabelColor = palette.primaryGreen
                        ),
                        modifier = Modifier.testTag("virtue_reminder_schedule_${schedule.name}")
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = palette.background,
                border = BorderStroke(1.dp, palette.cardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "وقت الإشعار",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = {
                                val total = ((hour * 60 + minute - 15) + 1440) % 1440
                                hour = total / 60
                                minute = total % 60
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "إنقاص 15 دقيقة", tint = palette.primaryGreen)
                        }
                        val formatted = String.format(Locale.US, "%02d:%02d", hour, minute)
                        Text(
                            text = ArabicTextUtils.convertDigitsToArabicIndic(formatted),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.gold
                        )
                        IconButton(
                            onClick = {
                                val total = (hour * 60 + minute + 15) % 1440
                                hour = total / 60
                                minute = total % 60
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "زيادة 15 دقيقة", tint = palette.primaryGreen)
                        }
                    }
                }
            }

            Button(
                onClick = {
                    onSaveReminder(selectedSchedule, hour, minute)
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("virtue_reminder_save_btn"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primaryGreen,
                    contentColor = Color.White
                )
            ) {
                Text("حفظ وتفعيل التذكير", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VirtuesRemindersManagerSheet(
    reminders: List<VirtueReminderItem>,
    palette: VirtuesPalette,
    onDismiss: () -> Unit,
    onToggleReminder: (String) -> Unit,
    onDeleteReminder: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.card
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "التذكيرات القرآنية المجدولة",
                fontFamily = CalligraphyFontFamily,
                fontSize = 23.sp,
                color = palette.textPrimary
            )
            if (reminders.isEmpty()) {
                VirtuesEmptyStateCard(
                    icon = Icons.Filled.NotificationsActive,
                    title = "لا توجد تذكيرات مجدولة",
                    subtitle = "افتح أي فضيلة أو ورد واضغط على «إنشاء تذكير» لإضافتها هنا",
                    palette = palette
                )
            } else {
                reminders.forEach { reminder ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = palette.background,
                        border = BorderStroke(1.dp, palette.cardBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = reminder.virtueTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val hhmm = String.format(Locale.US, "%02d:%02d", reminder.hour, reminder.minute)
                                Text(
                                    text = "${reminder.schedule.label} • ${ArabicTextUtils.convertDigitsToArabicIndic(hhmm)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.primaryGreen
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(
                                    checked = reminder.enabled,
                                    onCheckedChange = { onToggleReminder(reminder.id) }
                                )
                                Spacer(Modifier.width(4.dp))
                                IconButton(
                                    onClick = { onDeleteReminder(reminder.id) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = "حذف التذكير",
                                        tint = Color(0xFFD64550)
                                    )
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
fun VirtuesAboutDialog(
    totalCount: Int,
    palette: VirtuesPalette,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.card,
        title = {
            Text(
                text = "حول فضائل القرآن الكريم",
                fontFamily = CalligraphyFontFamily,
                fontSize = 23.sp,
                color = palette.primaryGreen
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "موسوعة معرفية تفاعلية تضم ${ArabicTextUtils.toArabicDigits(totalCount)} مادة منظّمة في فضائل سور القرآن الكريم والآيات والأوراد المأثورة وأوقات القراءة المباركة.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textPrimary
                )
                Text(
                    text = "المصادر الموثّقة: فضائل سور القرآن الكريم (تفاسير البرهان والصافي والثقلين)، وصحيح البخاري وصحيح مسلم وسنن الترمذي مع بيان درجة كل رواية والانتقال المباشر للسورة أو الآية في المصحف.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("حسناً", color = palette.primaryGreen, fontWeight = FontWeight.Bold)
            }
        }
    )
}
