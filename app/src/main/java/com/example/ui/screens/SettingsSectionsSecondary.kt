package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.QuranCatalog
import com.example.data.model.AppSettings
import com.example.data.model.AudioRepeatUnit
import com.example.data.model.AudioStorageMode
import com.example.data.model.TafsirSourceEdition
import com.example.data.model.WordMeaningSource
import com.example.ui.QuranViewModel
import com.example.ui.components.QuranImageCardGeneratorDialog
import com.example.ui.components.ReminderTimePickerDialog
import com.example.ui.components.SettingsDropdownRow
import com.example.ui.components.SettingsSectionCard
import com.example.ui.components.SettingsSliderRow
import com.example.ui.components.SettingsSwitchRow
import com.example.ui.components.TajweedColorGuideDialog
import com.example.ui.theme.CalligraphyFontFamily
import com.example.util.ArabicTextUtils
import com.example.util.ShareCardHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AudioRecitationSettingsSection(
    settings: AppSettings,
    viewModel: QuranViewModel,
    expanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val activeReciter = remember(settings.preferredReciterId) {
        QuranCatalog.reciters.firstOrNull { it.id == settings.preferredReciterId } ?: QuranCatalog.reciters.first()
    }
    val selectedSurahNum by viewModel.selectedSurahNumber.collectAsStateWithLifecycle()
    val audioDownloadState by viewModel.audioDownloadState.collectAsStateWithLifecycle()
    val downloadedSummaries by viewModel.downloadedAudioSummaries.collectAsStateWithLifecycle()

    var pendingDeleteReciterId by remember { mutableStateOf<String?>(null) }
    var confirmDeleteAll by remember { mutableStateOf(false) }

    if (pendingDeleteReciterId != null || confirmDeleteAll) {
        AlertDialog(
            onDismissRequest = {
                pendingDeleteReciterId = null
                confirmDeleteAll = false
            },
            title = { Text("تأكيد حذف الملفات الصوتية") },
            text = {
                Text(
                    if (confirmDeleteAll) {
                        "هل أنت متأكد من حذف جميع تلاوات القرآن المحفوظة من ذاكرة الجهاز؟"
                    } else {
                        "هل تريد حذف الملفات الصوتية المحمّلة لهذا القارئ لتوفير المساحة؟"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (confirmDeleteAll) {
                            viewModel.deleteAllDownloadedAudio()
                        } else {
                            pendingDeleteReciterId?.let(viewModel::deleteReciterAudio)
                        }
                        pendingDeleteReciterId = null
                        confirmDeleteAll = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("حذف")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    pendingDeleteReciterId = null
                    confirmDeleteAll = false
                }) {
                    Text("إلغاء")
                }
            }
        )
    }

    SettingsSectionCard(
        title = "٣. الصوتيات والتلاوة",
        subtitle = "القارئ: ${activeReciter.arabicName} • السرعة ${settings.playbackSpeed}x",
        icon = Icons.Filled.GraphicEq,
        expanded = expanded,
        onToggleExpand = onToggleExpand,
        testTag = "section_audio_recitation"
    ) {
        Text(
            text = "القارئ الحالي (${ArabicTextUtils.toArabicDigits(QuranCatalog.reciters.size)} قارئ)",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        var selectedReciterFilter by remember { mutableStateOf("الكل") }
        val reciterFilters = listOf("الكل", "المصحف المعلم", "مرتل", "مجود", "ورش عن نافع")
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            reciterFilters.forEach { label ->
                FilterChip(
                    selected = selectedReciterFilter == label,
                    onClick = { selectedReciterFilter = label },
                    label = { Text(label, maxLines = 1) }
                )
            }
        }
        val filteredSettingsReciters = remember(selectedReciterFilter) {
            QuranCatalog.reciters.filter { r ->
                when (selectedReciterFilter) {
                    "المصحف المعلم" -> r.isMuallim
                    "مرتل" -> r.style.contains("مرتل")
                    "مجود" -> r.style.contains("مجود")
                    "ورش عن نافع" -> r.style.contains("ورش")
                    else -> true
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            filteredSettingsReciters.forEach { reciter ->
                val isSelected = reciter.id == activeReciter.id
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectReciter(reciter) }
                        .testTag("reciter_card_${reciter.id}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(
                        if (isSelected) 1.4.dp else 0.8.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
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
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.RecordVoiceOver,
                                contentDescription = reciter.arabicName,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = reciter.arabicName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = buildString {
                                    if (reciter.country.isNotBlank()) {
                                        append(reciter.country)
                                        append(" • ")
                                    }
                                    append("تلاوة ${reciter.style} • ${reciter.bitrate} kbps")
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isSelected) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = "نشط",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        val storagePath = remember(settings.audioStorageMode) {
            viewModel.audioDownloadManager.getStorageDisplayPath(settings.audioStorageMode)
        }
        SettingsDropdownRow(
            title = "تخزين الصوتيات",
            subtitle = "المسار الحالي: $storagePath",
            selectedLabel = settings.audioStorageMode.arabicLabel,
            options = AudioStorageMode.entries.map { it to it.arabicLabel },
            onSelect = viewModel::setAudioStorageMode,
            testTag = "setting_audio_storage"
        )

        SettingsSwitchRow(
            title = "التحميل عبر الواي فاي فقط",
            subtitle = "منع استهلاك بيانات الهاتف عند تحميل ملفات التلاوة والتفسير",
            checked = settings.wifiOnlyDownload,
            onCheckedChange = viewModel::setWifiOnlyDownload,
            testTag = "setting_wifi_only"
        )

        val currentSurahName = QuranCatalog.getSurah(selectedSurahNum).arabicName
        Button(
            onClick = { viewModel.downloadCurrentReciterAudio(selectedSurahNum) },
            enabled = !audioDownloadState.isDownloading,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("download_reciter_audio_btn")
        ) {
            Icon(Icons.Filled.CloudDownload, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("تحميل صوتيات سورة $currentSurahName (${activeReciter.arabicName})")
        }

        if (audioDownloadState.isDownloading || audioDownloadState.statusMessage.isNotBlank()) {
            LinearProgressIndicator(
                progress = { audioDownloadState.progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = audioDownloadState.statusMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "إدارة وحذف الملفات المحمّلة",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (downloadedSummaries.isNotEmpty()) {
                        TextButton(onClick = { confirmDeleteAll = true }) {
                            Text("حذف الكل", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
                if (downloadedSummaries.isEmpty()) {
                    Text(
                        text = "لا توجد ملفات تلاوة محمّلة حالياً (${ArabicTextUtils.formatBytesReadable(0L)}).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    downloadedSummaries.forEach { summary ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(summary.reciter.arabicName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "${ArabicTextUtils.toArabicDigits(summary.fileCount)} آية • ${ArabicTextUtils.formatBytesReadable(summary.totalBytes)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { pendingDeleteReciterId = summary.reciter.id },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف صوتيات القارئ", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

        Text("سرعة التشغيل", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { spd ->
                FilterChip(
                    selected = settings.playbackSpeed == spd,
                    onClick = { viewModel.setPlaybackSpeed(spd) },
                    label = { Text("${spd}x") }
                )
            }
        }

        SettingsSwitchRow(
            title = "التشغيل التلقائي للآية التالية",
            checked = settings.autoPlayNext,
            onCheckedChange = viewModel::setAutoPlayNext,
            testTag = "setting_auto_play_next"
        )

        SettingsDropdownRow(
            title = "تكرار السورة / الجزء / الربع",
            selectedLabel = settings.audioRepeatUnit.arabicLabel,
            options = AudioRepeatUnit.entries.map { it to it.arabicLabel },
            onSelect = viewModel::setAudioRepeatUnit,
            testTag = "setting_repeat_unit"
        )

        SettingsSwitchRow(
            title = "تكرار الآيات (للمراجعة والحفظ)",
            checked = settings.repeatAyahEnabled,
            onCheckedChange = viewModel::setRepeatAyahEnabled,
            testTag = "setting_repeat_ayah_enabled"
        )

        if (settings.repeatAyahEnabled) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("عدد مرات تكرار الآيات", style = MaterialTheme.typography.bodyLarge)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = { viewModel.setAyahRepeatCount(settings.ayahRepeatCount - 1) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = "تقليل التكرار")
                    }
                    Text(
                        text = "${ArabicTextUtils.toArabicDigits(settings.ayahRepeatCount)}×",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { viewModel.setAyahRepeatCount(settings.ayahRepeatCount + 1) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "زيادة التكرار")
                    }
                }
            }
        }
    }
}

@Composable
fun TafsirStudySettingsSection(
    settings: AppSettings,
    viewModel: QuranViewModel,
    expanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val tafsirDownloadState by viewModel.tafsirDownloadState.collectAsStateWithLifecycle()
    var showTajweedGuide by remember { mutableStateOf(false) }

    if (showTajweedGuide) {
        TajweedColorGuideDialog(
            showTajweedColors = settings.showTajweed,
            onToggleShowTajweedColors = viewModel::setShowTajweed,
            onDismiss = { showTajweedGuide = false }
        )
    }

    SettingsSectionCard(
        title = "٤. التفسير، الترجمة، والتدبر",
        subtitle = settings.selectedTafsirEdition.arabicLabel,
        icon = Icons.AutoMirrored.Filled.MenuBook,
        expanded = expanded,
        onToggleExpand = onToggleExpand,
        testTag = "section_tafsir_study"
    ) {
        SettingsSwitchRow(
            title = "وضع النقر على الكلمة",
            subtitle = "عرض معاني المفردات والتفسير عند الضغط على الآية",
            checked = settings.wordTapEnabled,
            onCheckedChange = viewModel::setWordTapEnabled,
            testTag = "setting_word_tap"
        )

        SettingsDropdownRow(
            title = "مصدر بيانات النقر على الكلمات",
            selectedLabel = settings.wordMeaningSource.arabicLabel,
            options = WordMeaningSource.entries.map { it to it.arabicLabel },
            onSelect = viewModel::setWordMeaningSource,
            testTag = "setting_word_source"
        )

        SettingsSwitchRow(
            title = "المتشابهات اللفظية",
            subtitle = "إبراز الآيات المتشابهة للمساعدة على ضبط الحفظ",
            checked = settings.showMutashabihat,
            onCheckedChange = viewModel::setShowMutashabihat,
            testTag = "setting_mutashabihat"
        )

        SettingsSwitchRow(
            title = "مواضيع القرآن ومحاور السور",
            subtitle = "إظهار ملخص الموضوع الرئيسي في رأس كل سورة",
            checked = settings.showQuranTopics,
            onCheckedChange = viewModel::setShowQuranTopics,
            testTag = "setting_quran_topics"
        )

        SettingsSwitchRow(
            title = "ألوان أحكام التجويد",
            subtitle = "إظهار أو إخفاء تلوين الحروف والكلمات وفق أحكام التجويد أثناء القراءة.",
            checked = settings.showTajweed,
            onCheckedChange = viewModel::setShowTajweed,
            testTag = "setting_show_tajweed"
        )

        OutlinedButton(
            onClick = { showTajweedGuide = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("open_tajweed_guide_btn"),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
        ) {
            Icon(Icons.Filled.Info, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("دليل أحكام التجويد الملوّن")
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

        SettingsSwitchRow(
            title = "عرض التفسير / الترجمة أسفل كل آية",
            subtitle = "يظهر مباشرة تحت كل آية في وضع التمرير المستمر",
            checked = settings.showTafsirUnderAyah,
            onCheckedChange = viewModel::setShowTafsirUnderAyah,
            testTag = "setting_tafsir_under_ayah"
        )

        SettingsDropdownRow(
            title = "اختيار التفسير أو الترجمة",
            selectedLabel = settings.selectedTafsirEdition.arabicLabel,
            options = TafsirSourceEdition.entries.map { it to it.arabicLabel },
            onSelect = viewModel::setSelectedTafsirEdition,
            testTag = "setting_tafsir_edition"
        )

        val isDownloaded = viewModel.isSelectedEditionDownloaded(settings.selectedTafsirEdition)
        Button(
            onClick = { viewModel.downloadSelectedTafsirEdition(settings.selectedTafsirEdition) },
            enabled = !tafsirDownloadState.isDownloading,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("download_tafsir_edition_btn")
        ) {
            Icon(Icons.Filled.CloudDownload, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(
                if (isDownloaded) {
                    "تحديث ${settings.selectedTafsirEdition.arabicLabel} (محفوظ أوفلاين)"
                } else {
                    "تحميل ${settings.selectedTafsirEdition.arabicLabel} للعمل أوفلاين"
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (tafsirDownloadState.isDownloading || tafsirDownloadState.statusMessage.isNotBlank()) {
            LinearProgressIndicator(
                progress = { tafsirDownloadState.progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = tafsirDownloadState.statusMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        SettingsSliderRow(
            title = "حجم خط التفسير / الترجمة",
            valueLabel = "${ArabicTextUtils.toArabicDigits(settings.tafsirFontSizeSp)} درجة",
            value = settings.tafsirFontSizeSp.toFloat(),
            valueRange = 12f..26f,
            onValueChange = { viewModel.setTafsirFontSizeSp(it.toInt()) },
            testTag = "setting_tafsir_font_size"
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchAlertsSyncSettingsSection(
    settings: AppSettings,
    viewModel: QuranViewModel,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenSearchQuran: () -> Unit,
    onOpenSearchTafsir: () -> Unit,
    onOpenVoiceSearchResult: (String) -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenNotes: () -> Unit
) {
    val context = LocalContext.current
    val currentSurahDetail by viewModel.currentSurahDetail.collectAsStateWithLifecycle()
    val lastBackupJson by viewModel.lastBackupJsonPreview.collectAsStateWithLifecycle()

    var showWirdTimePicker by remember { mutableStateOf(false) }
    var showDailyTimePicker by remember { mutableStateOf(false) }
    var showRestoreConfirm by remember { mutableStateOf(false) }
    var showImageGenerator by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            viewModel.setPrayerNotificationsEnabled(false)
            viewModel.setWirdReminderEnabled(false)
            viewModel.setDailyReadingReminderEnabled(false)
        }
    }

    val voiceSearchLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        val matches = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        val spoken = matches?.firstOrNull().orEmpty()
        if (spoken.isNotBlank()) {
            viewModel.recordSearchQuery(spoken)
            onOpenVoiceSearchResult(spoken)
        }
    }

    fun ensureNotificationPermissionAndRun(onAllowed: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        onAllowed()
    }

    if (showWirdTimePicker) {
        ReminderTimePickerDialog(
            title = "تحديد وقت تنبيه الورد اليومي",
            initialHour = settings.wirdReminderHour,
            initialMinute = settings.wirdReminderMinute,
            onConfirm = { h, m -> viewModel.setWirdReminderTime(h, m) },
            onDismiss = { showWirdTimePicker = false }
        )
    }
    if (showDailyTimePicker) {
        ReminderTimePickerDialog(
            title = "تحديد وقت التذكير بالقراءة اليومية",
            initialHour = settings.dailyReminderHour,
            initialMinute = settings.dailyReminderMinute,
            onConfirm = { h, m -> viewModel.setDailyReminderTime(h, m) },
            onDismiss = { showDailyTimePicker = false }
        )
    }
    if (showRestoreConfirm) {
        AlertDialog(
            onDismissRequest = { showRestoreConfirm = false },
            title = { Text("استعادة البيانات والنسخ الاحتياطي") },
            text = { Text("سيتم فحص قاعدة البيانات المحلية ومزامنة الإشارات المرجعية والملاحظات مع السحابة في حال تسجيل الدخول.") },
            confirmButton = {
                Button(onClick = {
                    viewModel.restoreUserDataFromCloudOrLocal()
                    showRestoreConfirm = false
                }) {
                    Text("استعادة الآن")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreConfirm = false }) { Text("إلغاء") }
            }
        )
    }
    if (showImageGenerator) {
        QuranImageCardGeneratorDialog(
            initialBgStyle = settings.recitationBgStyle,
            onDismiss = { showImageGenerator = false }
        )
    }
    if (showBackupDialog && !lastBackupJson.isNullOrBlank()) {
        AlertDialog(
            onDismissRequest = { showBackupDialog = false },
            title = { Text("نسخة البيانات الاحتياطية (JSON)") },
            text = { Text(lastBackupJson.orEmpty(), style = MaterialTheme.typography.bodySmall) },
            confirmButton = {
                Button(onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, lastBackupJson)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "تصدير النسخة الاحتياطية"))
                    showBackupDialog = false
                }) { Text("مشاركة وتصدير") }
            },
            dismissButton = {
                TextButton(onClick = { showBackupDialog = false }) { Text("إغلاق") }
            }
        )
    }

    SettingsSectionCard(
        title = "٥. البحث، التنبيهات، المزامنة، والأدوات",
        subtitle = "البحث الصوتي، تذكيرات الورد، النسخ الاحتياطي، ومولد الصور",
        icon = Icons.Filled.NotificationsActive,
        expanded = expanded,
        onToggleExpand = onToggleExpand,
        testTag = "section_search_alerts_sync"
    ) {
        Text("البحث والفهرسة", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsChipButton(icon = Icons.Filled.Search, label = "البحث في القرآن", onClick = onOpenSearchQuran)
            SettingsChipButton(icon = Icons.Filled.MenuBook, label = "البحث في التفسير", onClick = onOpenSearchTafsir)
            SettingsChipButton(
                icon = Icons.Filled.Mic,
                label = "البحث الصوتي",
                onClick = {
                    runCatching {
                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA")
                            putExtra(RecognizerIntent.EXTRA_PROMPT, "انطق الآية أو الكلمة للبحث...")
                        }
                        voiceSearchLauncher.launch(intent)
                    }
                }
            )
        }

        if (settings.searchHistory.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("سجل البحث", style = MaterialTheme.typography.labelLarge)
                        TextButton(onClick = viewModel::clearSearchHistory) {
                            Text("مسح السجل", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        settings.searchHistory.forEach { term ->
                            FilterChip(
                                selected = false,
                                onClick = { onOpenVoiceSearchResult(term) },
                                label = { Text(term) }
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

        Text("التنبيهات والتذكير", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        SettingsSwitchRow(
            title = "تنبيهات أوقات الصلاة",
            checked = settings.prayerNotificationsEnabled,
            onCheckedChange = { enabled ->
                if (enabled) ensureNotificationPermissionAndRun { viewModel.setPrayerNotificationsEnabled(true) }
                else viewModel.setPrayerNotificationsEnabled(false)
            },
            testTag = "setting_prayer_notifications"
        )
        SettingsSwitchRow(
            title = "تنبيهات الورد اليومي",
            subtitle = "الوقت المحدد: ${ArabicTextUtils.formatTime24(settings.wirdReminderHour, settings.wirdReminderMinute)}",
            checked = settings.wirdReminderEnabled,
            onCheckedChange = { enabled ->
                if (enabled) ensureNotificationPermissionAndRun { viewModel.setWirdReminderEnabled(true) }
                else viewModel.setWirdReminderEnabled(false)
            },
            testTag = "setting_wird_reminder"
        )
        if (settings.wirdReminderEnabled) {
            OutlinedButton(onClick = { showWirdTimePicker = true }, modifier = Modifier.fillMaxWidth()) {
                Text("تغيير وقت تنبيه الورد (${ArabicTextUtils.formatTime24(settings.wirdReminderHour, settings.wirdReminderMinute)})")
            }
        }
        SettingsSwitchRow(
            title = "التذكير بالقراءة اليومية",
            subtitle = "الوقت المحدد: ${ArabicTextUtils.formatTime24(settings.dailyReminderHour, settings.dailyReminderMinute)}",
            checked = settings.dailyReadingReminderEnabled,
            onCheckedChange = { enabled ->
                if (enabled) ensureNotificationPermissionAndRun { viewModel.setDailyReadingReminderEnabled(true) }
                else viewModel.setDailyReadingReminderEnabled(false)
            },
            testTag = "setting_daily_reminder"
        )
        if (settings.dailyReadingReminderEnabled) {
            OutlinedButton(onClick = { showDailyTimePicker = true }, modifier = Modifier.fillMaxWidth()) {
                Text("تغيير وقت التذكير اليومي (${ArabicTextUtils.formatTime24(settings.dailyReminderHour, settings.dailyReminderMinute)})")
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

        Text("النسخ الاحتياطي والمزامنة", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        SettingsSwitchRow(
            title = "النسخ الاحتياطي السحابي التلقائي",
            subtitle = "مزامنة الإشارات المرجعية والملاحظات وتقدم الختمة",
            checked = settings.cloudBackupEnabled,
            onCheckedChange = viewModel::setCloudBackupEnabled,
            testTag = "setting_cloud_backup"
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    viewModel.backupAndExportLocalSnapshot()
                    showBackupDialog = true
                },
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Icon(Icons.Filled.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("نسخ وتصدير")
            }
            OutlinedButton(
                onClick = { showRestoreConfirm = true },
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("استعادة البيانات")
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

        Text("أدوات إضافية سريعة", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsChipButton(icon = Icons.Filled.Bookmark, label = "الإشارات المرجعية", onClick = onOpenBookmarks)
            SettingsChipButton(icon = Icons.Filled.Favorite, label = "المفضلة", onClick = onOpenFavorites)
            SettingsChipButton(icon = Icons.Filled.EditNote, label = "الملاحظات", onClick = onOpenNotes)
            SettingsChipButton(
                icon = Icons.Filled.Share,
                label = "مشاركة آية",
                onClick = {
                    val sampleAyah = currentSurahDetail?.ayahs?.firstOrNull() ?: viewModel.dailyVerse
                    ShareCardHelper.shareAyahText(context, sampleAyah)
                }
            )
            SettingsChipButton(
                icon = Icons.Filled.Image,
                label = "مولد الصور القرآنية",
                onClick = { showImageGenerator = true }
            )
        }
    }
}

@Composable
private fun SettingsChipButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
    }
}
