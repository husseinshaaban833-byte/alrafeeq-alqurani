package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.QuranViewModel
import com.example.ui.theme.CalligraphyFontFamily

@Composable
fun SettingsScreen(
    viewModel: QuranViewModel,
    initialFocusPrayer: Boolean = false,
    onBack: (() -> Unit)? = null,
    onOpenSearchQuran: () -> Unit = {},
    onOpenSearchTafsir: () -> Unit = {},
    onOpenVoiceSearchResult: (String) -> Unit = {},
    onOpenBookmarks: () -> Unit = {},
    onOpenFavorites: () -> Unit = {},
    onOpenNotes: () -> Unit = {}
) {
    val settings by viewModel.appSettings.collectAsStateWithLifecycle()

    var filterText by remember { mutableStateOf("") }
    var expandDisplay by remember { mutableStateOf(false) }
    var expandTypography by remember(initialFocusPrayer) { mutableStateOf(!initialFocusPrayer) }
    var expandAudio by remember { mutableStateOf(false) }
    var expandTafsir by remember { mutableStateOf(false) }
    var expandSearchAlerts by remember { mutableStateOf(false) }
    var expandPrayerQibla by remember(initialFocusPrayer) { mutableStateOf(initialFocusPrayer) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val q = filterText.trim()
    val showDisplay = q.isEmpty() || listOf("عرض", "مظهر", "ثيم", "ليلي", "صفح", "خلفية", "لغة", "تشكيل", "إطار", "زخرف", "بطاقات").any { q.contains(it) || it.contains(q) }
    val showTypography = q.isEmpty() || listOf("خط", "حجم", "سميك", "حدود", "لون", "Amiri", "Cairo", "Noto").any { q.contains(it, ignoreCase = true) || it.contains(q, ignoreCase = true) }
    val showAudio = q.isEmpty() || listOf("صوت", "تلاوة", "قارئ", "تحمي", "واي فاي", "سرعة", "تكرار", "تخزين", "حذف").any { q.contains(it) || it.contains(q) }
    val showTafsir = q.isEmpty() || listOf("تفسير", "ترجم", "تدبر", "تجويد", "كلمة", "متشابه", "مواضيع").any { q.contains(it) || it.contains(q) }
    val showSearchAlerts = q.isEmpty() || listOf("بحث", "صوتي", "تنبيه", "صلاة", "ورد", "نسخ", "مزامن", "مشارك", "صور", "مفضل", "ملاحظ").any { q.contains(it) || it.contains(q) }
    val showPrayerQibla = q.isEmpty() || listOf("صلاة", "مواقيت", "أذان", "اذان", "مؤذن", "قبلة", "بوصلة", "موقع", "مذهب", "حساب", "هجري", "اهتزاز", "عد").any { q.contains(it) || it.contains(q) }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("استعادة الإعدادات الافتراضية") },
            text = { Text("سيتم إعادة جميع خيارات المظهر والخط والصوت والتفسير إلى القيم الافتراضية الهادئة دون مسح علاماتك أو سجل القراءة.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetAllAppSettings()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("استعادة")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("إلغاء") }
            }
        )
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .testTag("settings_screen_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (onBack != null) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("settings_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "رجوع",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        Spacer(Modifier.size(48.dp))
                    }

                    Text(
                        text = "إعدادات",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    IconButton(
                        onClick = { viewModel.setDarkMode(!settings.isDarkMode) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("settings_quick_theme_toggle")
                    ) {
                        Icon(
                            imageVector = if (settings.isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = "تبديل الوضع الليلي والنهاري",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (showTypography && !initialFocusPrayer) {
                item {
                    QuranTypographySettingsSection(
                        settings = settings,
                        viewModel = viewModel,
                        expanded = expandTypography || q.isNotEmpty(),
                        onToggleExpand = { expandTypography = !expandTypography }
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = filterText,
                    onValueChange = { filterText = it },
                    placeholder = { Text("ابحث في الإعدادات (الخط، الثيم، القارئ، التجويد...)") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                    trailingIcon = {
                        if (filterText.isNotBlank()) {
                            IconButton(onClick = { filterText = "" }) {
                                Icon(Icons.Filled.Clear, contentDescription = "مسح")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_search_input")
                )
            }

            item {
                SettingsLivePreviewCard(settings = settings)
            }

            if (showTypography && initialFocusPrayer) {
                item {
                    QuranTypographySettingsSection(
                        settings = settings,
                        viewModel = viewModel,
                        expanded = expandTypography || q.isNotEmpty(),
                        onToggleExpand = { expandTypography = !expandTypography }
                    )
                }
            }

            if (showDisplay) {
                item {
                    DisplayAppearanceSettingsSection(
                        settings = settings,
                        viewModel = viewModel,
                        expanded = expandDisplay || q.isNotEmpty(),
                        onToggleExpand = { expandDisplay = !expandDisplay }
                    )
                }
            }

            if (showAudio) {
                item {
                    AudioRecitationSettingsSection(
                        settings = settings,
                        viewModel = viewModel,
                        expanded = expandAudio || q.isNotEmpty(),
                        onToggleExpand = { expandAudio = !expandAudio }
                    )
                }
            }

            if (showTafsir) {
                item {
                    TafsirStudySettingsSection(
                        settings = settings,
                        viewModel = viewModel,
                        expanded = expandTafsir || q.isNotEmpty(),
                        onToggleExpand = { expandTafsir = !expandTafsir }
                    )
                }
            }

            if (showSearchAlerts) {
                item {
                    SearchAlertsSyncSettingsSection(
                        settings = settings,
                        viewModel = viewModel,
                        expanded = expandSearchAlerts || q.isNotEmpty(),
                        onToggleExpand = { expandSearchAlerts = !expandSearchAlerts },
                        onOpenSearchQuran = onOpenSearchQuran,
                        onOpenSearchTafsir = onOpenSearchTafsir,
                        onOpenVoiceSearchResult = onOpenVoiceSearchResult,
                        onOpenBookmarks = onOpenBookmarks,
                        onOpenFavorites = onOpenFavorites,
                        onOpenNotes = onOpenNotes
                    )
                }
            }

            if (showPrayerQibla) {
                item {
                    PrayerAndQiblaSettingsSection(
                        settings = settings,
                        viewModel = viewModel,
                        expanded = expandPrayerQibla || q.isNotEmpty(),
                        onToggleExpand = { expandPrayerQibla = !expandPrayerQibla }
                    )
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "حول التطبيق والمصادر المعتمدة",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "مصحف المدينة المنورة برواية حفص • التفسير الميسر والجلالين والوسيط • تلاوات مرتلة ومجودة بدون اتصال.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = { showResetConfirm = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("reset_all_settings_btn"),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f))
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(8.dp))
                            Text("استعادة كافة الإعدادات الافتراضية", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(72.dp)) }
        }
    }
}
