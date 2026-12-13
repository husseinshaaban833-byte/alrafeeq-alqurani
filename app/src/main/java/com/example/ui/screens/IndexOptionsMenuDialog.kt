package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DownloadForOffline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ReadingProgress
import com.example.ui.CloudUiState
import com.example.ui.QuranViewModel
import com.example.ui.theme.CalligraphyFontFamily
import com.example.util.ArabicTextUtils

@Composable
fun IndexOptionsMenuDialog(
    viewModel: QuranViewModel,
    onDismiss: () -> Unit,
    onOpenMushafPosition: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onOpenReadingLog: () -> Unit,
    onOpenBookmarks: () -> Unit,
    onFocusSearch: () -> Unit,
    onOpenHifzQuiz: () -> Unit,
    onOpenKhatmah: () -> Unit,
    onOpenOfflineLibrary: () -> Unit,
    onOpenArabicDesign: () -> Unit = {},
    onOpenMushafs: () -> Unit = {},
    activeMushafLabel: String? = null,
    activePluginLastSurahName: String? = null,
    activePluginLastPage: Int? = null,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val progressState by viewModel.readingProgressState.collectAsStateWithLifecycle()
    val progress: ReadingProgress? = (progressState as? CloudUiState.Success)?.data
    val lastSurahNum = (progress?.lastSurahNumber ?: 1L).toInt()
    val lastSurahName = activePluginLastSurahName ?: (progress?.lastSurahName ?: "الفاتحة")
    val lastAyahNum = (progress?.lastAyahNumber ?: 1L).toInt()
    val lastPositionSubtitle = if (activePluginLastPage != null) {
        "سورة $lastSurahName • صفحة ${ArabicTextUtils.toArabicDigits(activePluginLastPage)}"
    } else {
        "سورة $lastSurahName • آية ${ArabicTextUtils.toArabicDigits(lastAyahNum)}"
    }

    var showHelpDialog by remember { mutableStateOf(false) }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("دليل استخدام الرفيق القرآني", color = MaterialTheme.colorScheme.primary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("• تصفح السور والأجزاء أو ابحث بالكلمات والمعاني في شاشة الفهرس.", color = MaterialTheme.colorScheme.onSurface)
                    Text("• اضغط على أي آية في المصحف لعرض التفسير، التدبر الذكي، حفظ علامة الورد، أو مشاركة بطاقة الآية.", color = MaterialTheme.colorScheme.onSurface)
                    Text("• تُسجَّل جلسات القراءة تلقائياً بالتاريخ الهجري والميلادي ومدة القراءة في سجل القراءة.", color = MaterialTheme.colorScheme.onSurface)
                    Text("• يمكنك تحميل المصحف أو التلاوات الصوتية أو كتب التفسير من الإعدادات للعمل بدون إنترنت.", color = MaterialTheme.colorScheme.onSurface)
                }
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text("حسناً", color = MaterialTheme.colorScheme.primary)
                }
            }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 460.dp)
                .heightIn(max = 680.dp)
                .testTag("index_options_menu_dialog"),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
            tonalElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Top Modal Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "الرفيق القرآني",
                            fontFamily = CalligraphyFontFamily,
                            fontSize = 24.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "قائمة الفهرس والأدوات السريعة",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("index_menu_close_btn")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "إغلاق القائمة",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Section 1: القرآن الكريم والقراءة
                    item { MenuSectionHeader("القرآن الكريم والقراءة") }
                    item {
                        IndexMenuRowItem(
                            icon = Icons.Filled.History,
                            title = "سجل القراءة",
                            subtitle = "متابعة سجل قراءتك اليومية ومدد التلاوة",
                            testTag = "menu_item_reading_log",
                            onClick = {
                                onDismiss()
                                onOpenReadingLog()
                            }
                        )
                    }
                    item {
                        IndexMenuRowItem(
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            title = "المصاحف الشريفة",
                            subtitle = activeMushafLabel ?: "اختيار المصحف النشط والنسخ المعتمدة",
                            testTag = "menu_item_mushafs",
                            onClick = {
                                onDismiss()
                                onOpenMushafs()
                            }
                        )
                    }
                    item {
                        IndexMenuRowItem(
                            icon = Icons.Filled.Restore,
                            title = "إلى آخر موضع قراءة",
                            subtitle = lastPositionSubtitle,
                            testTag = "menu_item_last_position",
                            onClick = {
                                onDismiss()
                                onOpenMushafPosition(lastSurahNum, lastAyahNum)
                            }
                        )
                    }
                    item {
                        IndexMenuRowItem(
                            icon = Icons.Filled.Bookmark,
                            title = "الإشارات المرجعية",
                            subtitle = "الصفحات والآيات المحفوظة وعلامات الورد",
                            testTag = "menu_item_bookmarks",
                            onClick = {
                                onDismiss()
                                onOpenBookmarks()
                            }
                        )
                    }
                    item {
                        IndexMenuRowItem(
                            icon = Icons.Filled.Search,
                            title = "البحث",
                            subtitle = "البحث في الآيات والكلمات والمعاني",
                            testTag = "menu_item_search",
                            onClick = {
                                onDismiss()
                                onFocusSearch()
                            }
                        )
                    }

                    // Section 2: التحفيظ واختبار الحفظ
                    item { Spacer(Modifier.height(4.dp)) }
                    item { MenuSectionHeader("التحفيظ واختبار الحفظ") }
                    item {
                        IndexMenuRowItem(
                            icon = Icons.Filled.Psychology,
                            title = "اختبارات الحفظ الذكية",
                            subtitle = "اختبارات تفاعلية في إكمال الآيات والمتشابهات",
                            testTag = "menu_item_hifz_quiz",
                            onClick = {
                                onDismiss()
                                onOpenHifzQuiz()
                            }
                        )
                    }
                    item {
                        IndexMenuRowItem(
                            icon = Icons.Filled.CalendarMonth,
                            title = "الختمة الذكية والورد اليومي",
                            subtitle = "تقسيم الورد اليومي ومتابعة سلسلة الالتزام",
                            testTag = "menu_item_khatmah",
                            onClick = {
                                onDismiss()
                                onOpenKhatmah()
                            }
                        )
                    }

                    // Section 3: الإعدادات والتخصيص
                    item { Spacer(Modifier.height(4.dp)) }
                    item { MenuSectionHeader("الإعدادات والتخصيص") }
                    item {
                        IndexMenuRowItem(
                            icon = Icons.Filled.DownloadForOffline,
                            title = "مكتبة العمل أوفلاين",
                            subtitle = "تحميل المصحف والتفسير كاملاً بدون إنترنت",
                            testTag = "menu_item_offline",
                            onClick = {
                                onDismiss()
                                onOpenOfflineLibrary()
                            }
                        )
                    }
                    item {
                        IndexMenuRowItem(
                            icon = Icons.Filled.Palette,
                            title = "التصميم العربي الإسلامي",
                            subtitle = "الخطوط العربية، الخلفية، والألوان والزخارف",
                            testTag = "menu_item_arabic_design",
                            onClick = {
                                onDismiss()
                                onOpenArabicDesign()
                            }
                        )
                    }
                    item {
                        IndexMenuRowItem(
                            icon = Icons.Filled.Settings,
                            title = "الإعدادات والمصادر",
                            subtitle = "المصادر الشرعية والمزامنة الاختيارية",
                            testTag = "menu_item_settings",
                            onClick = {
                                onDismiss()
                                onOpenSettings()
                            }
                        )
                    }

                    // Section 4: المشاركة والتواصل
                    item { Spacer(Modifier.height(4.dp)) }
                    item { MenuSectionHeader("المشاركة والمساعدة") }
                    item {
                        IndexMenuRowItem(
                            icon = Icons.Filled.Share,
                            title = "مشاركة تطبيق القرآن",
                            subtitle = "شارك التطبيق وانشر الأجر مع أصدقائك",
                            testTag = "menu_item_share_app",
                            onClick = {
                                onDismiss()
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "تطبيق الرفيق القرآني — قراءة المصحف، التفسير الميسر، سجل القراءة ومتابعة الورد اليومي بدون إنترنت."
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "مشاركة تطبيق الرفيق القرآني"))
                            }
                        )
                    }
                    item {
                        IndexMenuRowItem(
                            icon = Icons.AutoMirrored.Filled.HelpOutline,
                            title = "مساعدة ودليل الاستخدام",
                            subtitle = "شرح مبسط لكيفية استخدام أدوات المصحف والحفظ",
                            testTag = "menu_item_help",
                            onClick = { showHelpDialog = true }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
    )
}

@Composable
private fun IndexMenuRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
