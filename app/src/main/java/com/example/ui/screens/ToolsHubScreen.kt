package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DownloadForOffline
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.example.data.firebase.onGoogleSignInClicked
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.husseinshaaban.rafiqquran.R
import com.example.data.firebase.AiUiState
import com.example.data.firebase.signOut
import com.example.data.local.AdhkarData
import com.example.data.local.QuranCatalog
import com.example.ui.CloudUiState
import com.example.ui.QuranViewModel
import com.example.ui.components.GoldCircularProgressRing
import com.example.ui.components.LuxuryHeroGradientCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.MutedSandText
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmIvoryText
import com.example.util.ArabicTextUtils

enum class ToolSection(val title: String) {
    HUB("أدوات المسلم"),
    PRAYER_QIBLA("مواقيت الصلاة"),
    QIBLA("اتجاه القبلة"),
    TASBIH("السبحة الإلكترونية"),
    ADHKAR("الأذكار"),
    KHATMAH("الختمة الذكية والإحصائيات"),
    READING_LOG("سجل القراءة والورد"),
    HIFZ_QUIZ("اختبارات الحفظ الذكية"),
    OFFLINE_LIBRARY("مكتبة الأوفلاين والتحميل"),
    ARABIC_DESIGN("التصميم العربي الإسلامي"),
    SOURCES_SETTINGS("المصادر والحساب")
}

@Composable
fun ToolsHubScreen(
    viewModel: QuranViewModel,
    initialSection: ToolSection = ToolSection.HUB,
    onOpenSurahAyah: (surahNumber: Int, ayahNumber: Int) -> Unit = { _, _ -> },
    onOpenMushafs: () -> Unit = {},
    onOpenRadio: () -> Unit = {},
    onOpenVirtues: () -> Unit = {},
    onOpenTajweedGuide: () -> Unit = {},
    onOpenMindMaps: () -> Unit = {},
    onOpenTasmee: () -> Unit = {},
    onOpenAdhkar: () -> Unit = {},
    onOpenDuas: () -> Unit = {},
    onOpenMuezzin: (() -> Unit)? = null,
    onOpenFullSettings: () -> Unit = {},
    onOpenPrayerSettings: () -> Unit = onOpenFullSettings,
    onSignedOut: () -> Unit
) {
    var activeSection by remember(initialSection) { mutableStateOf(initialSection) }

    if (activeSection != ToolSection.HUB) {
        BackHandler { activeSection = ToolSection.HUB }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (activeSection != ToolSection.HUB) {
                        IconButton(
                            onClick = { activeSection = ToolSection.HUB },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "رجوع لأدوات المسلم",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        Spacer(Modifier.size(48.dp))
                    }

                    Text(
                        text = activeSection.title,
                        fontFamily = CalligraphyFontFamily,
                        fontSize = 26.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(Modifier.size(48.dp))
                }
            }

            when (activeSection) {
                ToolSection.HUB -> {
                    item {
                        val prayerTimes by viewModel.prayerTimes.collectAsStateWithLifecycle()
                        LuxuryHeroGradientCard(
                            modifier = Modifier.clickable {
                                onOpenMuezzin?.invoke() ?: run { activeSection = ToolSection.PRAYER_QIBLA }
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("مواقيت الصلاة • ${prayerTimes.displayLocation()}", color = SoftGold, style = MaterialTheme.typography.labelLarge)
                                    Text(
                                        text = "القادمة: ${prayerTimes.nextPrayerName} (${prayerTimes.nextPrayerTimeFormatted12h})",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = WarmIvoryText
                                    )
                                    Text(
                                        text = "متبقي ${prayerTimes.nextPrayerCountdownHms} • ${prayerTimes.hijriDate}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedSandText
                                    )
                                }
                                Icon(Icons.Filled.Mosque, contentDescription = null, tint = SoftGold, modifier = Modifier.size(36.dp))
                            }
                        }
                    }

                    item {
                        ToolTileCard(
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            title = "المصاحف الشريفة",
                            subtitle = "التنقل بين مصحف المدينة التفاعلي والمصحف الشريف المذهّب (٥٦٩ صفحة)",
                            testTag = "tool_mushafs_card",
                            onClick = onOpenMushafs
                        )
                    }
                    item {
                        ToolTileCard(
                            icon = Icons.Filled.Radio,
                            title = "الإذاعات",
                            subtitle = "بث مباشر لإذاعات القرآن الكريم في الدول العربية وإذاعات القراء",
                            testTag = "tool_radio_card",
                            onClick = onOpenRadio
                        )
                    }
                    item {
                        ToolTileCard(
                            icon = Icons.Filled.AutoStories,
                            title = "فضائل القرآن الكريم",
                            subtitle = "موسوعة فضائل السور والآيات والأوراد القرآنية المأثورة وأوقات قراءتها",
                            testTag = "tool_virtues_card",
                            onClick = onOpenVirtues
                        )
                    }
                    item {
                        ToolTileCard(
                            icon = Icons.Filled.AccountTree,
                            title = "خرائط القرآن | تدبر وفهم",
                            subtitle = "خرائط ذهنية تفاعلية لمحاور السور، خريطة القرآن الكبرى، وضع الحافظ، والمقارنة الموضوعية",
                            testTag = "tool_mind_maps_card",
                            onClick = onOpenMindMaps
                        )
                    }
                    item {
                        ToolTileCard(
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            title = "دليل أحكام التجويد",
                            subtitle = "شرح تفاعلي لأحكام التلاوة، أمثلة ملوّنة، استماع للنطق، تمارين واختبارات، والمرجع السريع",
                            testTag = "tool_tajweed_guide_card",
                            onClick = onOpenTajweedGuide
                        )
                    }
                    item {
                        ToolTileCard(
                            icon = Icons.Filled.Mic,
                            title = "التسميع (الحفظ والمراجعة)",
                            subtitle = "تسميع صوتي مستمر يختفي فيه النص ويظهر كلمة بكلمة مع عداد الأخطاء والوقت",
                            testTag = "tool_tasmee_card",
                            onClick = onOpenTasmee
                        )
                    }
                    item {
                        ToolTileCard(
                            icon = Icons.Filled.Settings,
                            title = "الإعدادات الشاملة للتطبيق",
                            subtitle = "المظهر الليلي والنهاري، خط القرآن، الصوتيات، التفسير، والتنبيهات",
                            testTag = "tool_full_settings_card",
                            onClick = onOpenFullSettings
                        )
                    }
                    item {
                        ToolTileCard(
                            icon = Icons.Filled.Palette,
                            title = "تخصيص التصميم العربي الإسلامي",
                            subtitle = "الخط العربي وأوزانه وأحجامه، الخلفية أو لون مخصص، والزخارف والإطارات",
                            testTag = "tool_arabic_design_card",
                            onClick = { activeSection = ToolSection.ARABIC_DESIGN }
                        )
                    }
                    item {
                        ToolTileCard(
                            icon = Icons.Filled.Spa,
                            title = "الأذكار",
                            subtitle = "حصن المسلم كاملًا — ١٣٢ بابًا و٢٦٧ ذكرًا بالتشكيل والمصدر وعداد التكرار المأثور",
                            testTag = "tool_adhkar_card",
                            onClick = onOpenAdhkar
                        )
                    }
                    item {
                        ToolTilePainterCard(
                            painter = painterResource(id = R.drawable.ic_dua_hands),
                            title = "الأدعية",
                            subtitle = "موسوعة أدعية الكتاب والسنة — ٣ مصادر معتمدة و٢٨٥ دعاءً بالتشكيل والرواة والتخريج",
                            testTag = "tool_duas_card",
                            onClick = onOpenDuas
                        )
                    }
                    item {
                        ToolTileCard(
                            icon = Icons.Filled.Fingerprint,
                            title = "السبحة الإلكترونية التفاعلية",
                            subtitle = "عدّاد تسبيح مع اهتزاز لطيف وحفظ الإجمالي اليومي",
                            testTag = "tool_tasbih_card",
                            onClick = { activeSection = ToolSection.TASBIH }
                        )
                    }
                    item {
                        ToolTileCard(
                            icon = Icons.Filled.CalendarMonth,
                            title = "الختمة الذكية وإحصائيات القراءة",
                            subtitle = "تقسيم الورد اليومي تلقائياً ومتابعة سلسلة الالتزام",
                            testTag = "tool_khatmah_card",
                            onClick = { activeSection = ToolSection.KHATMAH }
                        )
                    }
                    item {
                        val sessionCount by viewModel.readingSessions.collectAsStateWithLifecycle()
                        ToolTileCard(
                            icon = Icons.Filled.History,
                            title = "سجل القراءة والورد اليومي",
                            subtitle = "تاريخ ومدة كل جلسة مع آية البداية والنهاية (${ArabicTextUtils.toArabicDigits(sessionCount.size)} جلسات)",
                            testTag = "tool_reading_log_card",
                            onClick = { activeSection = ToolSection.READING_LOG }
                        )
                    }
                    item {
                        ToolTileCard(
                            icon = Icons.Filled.Psychology,
                            title = "اختبارات الحفظ التفاعلية (AI)",
                            subtitle = "اختبر حفظك بأسئلة ذكية في إكمال الآيات والمتشابهات",
                            testTag = "tool_quiz_card",
                            onClick = { activeSection = ToolSection.HIFZ_QUIZ }
                        )
                    }
                    item {
                        val cachedCount by viewModel.offlineCachedSurahCount.collectAsStateWithLifecycle()
                        ToolTileCard(
                            icon = Icons.Filled.DownloadForOffline,
                            title = "مكتبة العمل أوفلاين بدون إنترنت",
                            subtitle = "جاهز حالياً: ${ArabicTextUtils.toArabicDigits(cachedCount)} / ١١٤ سورة • تحميل المصحف والتفسير كاملاً",
                            testTag = "tool_offline_card",
                            onClick = { activeSection = ToolSection.OFFLINE_LIBRARY }
                        )
                    }
                    item {
                        ToolTileCard(
                            icon = Icons.Filled.VerifiedUser,
                            title = "المصادر والحساب الاختياري",
                            subtitle = "العمل محلياً أو ربط حساب Google للمزامنة السحابية لاحقاً",
                            testTag = "tool_sources_card",
                            onClick = { activeSection = ToolSection.SOURCES_SETTINGS }
                        )
                    }
                }

                ToolSection.PRAYER_QIBLA -> {
                    item {
                        PrayerTimesAndQiblaSection(
                            viewModel = viewModel,
                            initialTab = PrayerQiblaTab.PRAYER_TIMES,
                            onOpenPrayerSettings = onOpenPrayerSettings
                        )
                    }
                }

                ToolSection.QIBLA -> {
                    item {
                        PrayerTimesAndQiblaSection(
                            viewModel = viewModel,
                            initialTab = PrayerQiblaTab.QIBLA,
                            onOpenPrayerSettings = onOpenPrayerSettings
                        )
                    }
                }

                ToolSection.TASBIH -> {
                    item { TasbihSection(viewModel) }
                }

                ToolSection.ADHKAR -> {
                    item {
                        LaunchedEffect(Unit) {
                            activeSection = ToolSection.HUB
                            onOpenAdhkar()
                        }
                    }
                }

                ToolSection.KHATMAH -> {
                    item { KhatmahSection(viewModel) }
                }

                ToolSection.READING_LOG -> {
                    item {
                        Box(modifier = Modifier.height(540.dp)) {
                            ReadingLogContent(
                                viewModel = viewModel,
                                onOpenSurahAyah = onOpenSurahAyah
                            )
                        }
                    }
                }

                ToolSection.HIFZ_QUIZ -> {
                    item { HifzQuizSection(viewModel) }
                }

                ToolSection.OFFLINE_LIBRARY -> {
                    item { OfflineLibrarySection(viewModel) }
                }

                ToolSection.ARABIC_DESIGN -> {
                    item { ArabicDesignCustomizationSection(viewModel) }
                }

                ToolSection.SOURCES_SETTINGS -> {
                    item {
                        SourcesAndAccountSection(
                            viewModel = viewModel,
                            onOpenArabicDesign = { activeSection = ToolSection.ARABIC_DESIGN },
                            onSignedOut = onSignedOut
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun ToolTileCard(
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
        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ToolTilePainterCard(
    painter: Painter,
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
        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(painter = painter, contentDescription = title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TasbihSection(viewModel: QuranViewModel) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val count by viewModel.tasbihCount.collectAsStateWithLifecycle()
    val total by viewModel.tasbihTotal.collectAsStateWithLifecycle()
    val target by viewModel.tasbihTarget.collectAsStateWithLifecycle()
    val phrase by viewModel.tasbihPhrase.collectAsStateWithLifecycle()

    val phrases = listOf("سبحان الله", "الحمد لله", "الله أكبر", "لا إله إلا الله", "أستغفر الله")

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            phrases.forEach { p ->
                FilterChip(
                    selected = phrase == p,
                    onClick = { viewModel.setTasbihPhrase(p) },
                    label = { Text(p) }
                )
            }
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(33, 99, 100).forEach { t ->
                FilterChip(
                    selected = target == t,
                    onClick = { viewModel.setTasbihTarget(t) },
                    label = { Text("الهدف ${ArabicTextUtils.toArabicDigits(t)}") }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Surface(
            modifier = Modifier
                .size(210.dp)
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    triggerGentleVibration(context, count + 1 >= target)
                    viewModel.incrementTasbih()
                }
                .testTag("tasbih_tap_circle"),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            border = BorderStroke(2.5.dp, MaterialTheme.colorScheme.primary)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(phrase, fontFamily = CalligraphyFontFamily, fontSize = 24.sp, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = ArabicTextUtils.toArabicDigits(count),
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "من ${ArabicTextUtils.toArabicDigits(target)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "المجموع الكلي: ${ArabicTextUtils.toArabicDigits(total.toInt())}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            IconButton(
                onClick = { viewModel.resetTasbih() },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Filled.Refresh, contentDescription = "تصفير العداد", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Suppress("DEPRECATION")
private fun triggerGentleVibration(context: Context, strong: Boolean) {
    try {
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
        val ms = if (strong) 70L else 22L
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            vibrator.vibrate(ms)
        }
    } catch (_: Exception) {
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdhkarSection() {
    var selectedCategory by remember { mutableStateOf(AdhkarData.categories.first().id) }
    val remainingCounts = remember { mutableStateMapOf<String, Int>() }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AdhkarData.categories.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat.id,
                    onClick = { selectedCategory = cat.id },
                    label = { Text(cat.title) }
                )
            }
        }

        AdhkarData.items.filter { it.categoryId == selectedCategory }.forEach { item ->
            val left = remainingCounts[item.id] ?: item.targetCount
            val completed = left <= 0
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !completed) {
                        remainingCounts[item.id] = (left - 1).coerceAtLeast(0)
                    },
                shape = MaterialTheme.shapes.medium,
                color = if (completed) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (completed) Color(0xFF1B8A5A) else MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = item.text,
                        style = MaterialTheme.typography.titleMedium,
                        lineHeight = 28.sp,
                        color = if (completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                    )
                    if (item.virtue.isNotBlank()) {
                        Text(
                            text = item.virtue,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.reference,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (completed) Color(0xFF1B4332) else MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = if (completed) "تم ✓" else "المتبقي: ${ArabicTextUtils.toArabicDigits(left)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (completed) Color(0xFF95D5B2) else MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KhatmahSection(viewModel: QuranViewModel) {
    val progressState by viewModel.readingProgressState.collectAsStateWithLifecycle()
    val progress = (progressState as? CloudUiState.Success)?.data
    val targetDays = (progress?.khatmahTargetDays ?: 30L).toInt()
    val percent = (progress?.khatmahProgressPercent ?: 8L).toInt()
    val pagesPerDay = (604 / targetDays.coerceAtLeast(1)).coerceAtLeast(1)
    val pagesToday = (progress?.pagesReadToday ?: 0L).toInt()
    val totalPages = (progress?.totalPagesRead ?: 0L).toInt()
    val streak = (progress?.streakCount ?: 1L).toInt()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        LuxuryHeroGradientCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("خطة الختمة الحالية", style = MaterialTheme.typography.labelLarge, color = SoftGold)
                    Text(
                        text = "ختم القرآن في ${ArabicTextUtils.toArabicDigits(targetDays)} يوماً",
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmIvoryText
                    )
                    Text(
                        text = "الورد اليومي المقترح: ${ArabicTextUtils.toArabicDigits(pagesPerDay)} صفحة",
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmIvoryText.copy(alpha = 0.85f)
                    )
                }
                GoldCircularProgressRing(progressPercent = percent, size = 82.dp)
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("اختر مدة الختمة المناسبة لوقتك:", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(15, 30, 60, 90).forEach { days ->
                        FilterChip(
                            selected = targetDays == days,
                            onClick = { viewModel.updateKhatmahTargetDays(days) },
                            label = { Text("${ArabicTextUtils.toArabicDigits(days)} يوماً") }
                        )
                    }
                }
                Text(
                    text = "إحصائيات القراءة: ${ArabicTextUtils.toArabicDigits(pagesToday)} صفحة اليوم • الإجمالي ${ArabicTextUtils.toArabicDigits(totalPages)} صفحة • سلسلة الالتزام ${ArabicTextUtils.toArabicDigits(streak)} أيام",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun HifzQuizSection(viewModel: QuranViewModel) {
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()
    var selectedSurahNum by remember { mutableIntStateOf(1) }
    var searchQuery by remember { mutableStateOf("") }
    val selectedAnswers = remember { mutableStateMapOf<Int, Int>() }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        HifzQuizSurahSelectorCard(
            selectedSurahNum = selectedSurahNum,
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            onSelectSurah = { selectedSurahNum = it },
            onGenerateQuiz = { surahNum ->
                selectedAnswers.clear()
                viewModel.generateHifzQuiz(surahNum)
            }
        )

        when (val st = quizState) {
            AiUiState.Idle -> Unit
            AiUiState.Loading, is AiUiState.Streaming -> {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            is AiUiState.Error -> {
                Text(st.message, color = MaterialTheme.colorScheme.error)
            }
            is AiUiState.Success -> {
                st.data.questions.forEachIndexed { qIdx, q ->
                    val chosen = selectedAnswers[qIdx]
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("${q.questionType} (${ArabicTextUtils.toArabicDigits(qIdx + 1)})", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Text(q.prompt, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                            q.options.forEachIndexed { oIdx, option ->
                                val isSelected = chosen == oIdx
                                val isCorrect = oIdx == q.correctIndex
                                val bg = when {
                                    chosen == null -> MaterialTheme.colorScheme.surfaceVariant
                                    isCorrect -> Color(0xFF1B5E3A)
                                    isSelected -> Color(0xFF8C252E)
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                                val fg = if (chosen != null && (isCorrect || isSelected)) {
                                    Color.White
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = chosen == null) { selectedAnswers[qIdx] = oIdx },
                                    shape = RoundedCornerShape(12.dp),
                                    color = bg,
                                    border = BorderStroke(0.8.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                                ) {
                                    Text(option, modifier = Modifier.padding(12.dp), color = fg)
                                }
                            }
                            if (chosen != null && q.explanation.isNotBlank()) {
                                Text("التوضيح: ${q.explanation}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun HifzQuizSurahSelectorCard(
    selectedSurahNum: Int,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSelectSurah: (Int) -> Unit,
    onGenerateQuiz: (Int) -> Unit
) {
    val selectedSurah = remember(selectedSurahNum) { QuranCatalog.getSurah(selectedSurahNum) }
    val filteredSurahs = remember(searchQuery) { QuranCatalog.filterSurahs(searchQuery) }
    val listState = rememberLazyListState()

    LaunchedEffect(searchQuery) {
        if (filteredSurahs.isNotEmpty()) {
            listState.scrollToItem(0)
        }
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = "اختبارات الحفظ التفاعلية بالذكاء الاصطناعي",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = "ابحث عن أي سورة (الاسم أو الرقم ١ - ١١٤)...",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "بحث عن سورة",
                        tint = AntiqueGold
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.testTag("hifz_surah_search_clear")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "مسح البحث",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AntiqueGold,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.4f),
                    unfocusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.25f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hifz_surah_search_field")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (searchQuery.isBlank()) {
                        "جميع سور القرآن الكريم (${ArabicTextUtils.toArabicDigits(QuranCatalog.surahs.size)} سورة)"
                    } else {
                        "نتائج البحث: ${ArabicTextUtils.toArabicDigits(filteredSurahs.size)} سورة"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(0.7.dp, AntiqueGold.copy(alpha = 0.65f))
                ) {
                    Text(
                        text = "المختارة: ${selectedSurah.arabicName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftGold,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.38f),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
            ) {
                if (filteredSurahs.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp, horizontal = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "لا توجد سورة مطابقة للبحث",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = { onSearchQueryChange("") }) {
                            Text("عرض جميع السور (١١٤)")
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(232.dp)
                            .testTag("hifz_surah_list"),
                        contentPadding = PaddingValues(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filteredSurahs, key = { it.number }) { surah ->
                            val isSelected = surah.number == selectedSurahNum
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clickable { onSelectSurah(surah.number) }
                                    .testTag("hifz_surah_item_${surah.number}"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(
                                    width = if (isSelected) 1.1.dp else 0.6.dp,
                                    color = if (isSelected) AntiqueGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (isSelected) AntiqueGold else MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = ArabicTextUtils.toArabicDigits(surah.number),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSelected) DarkGoldText else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                            Text(
                                                text = "سورة ${surah.arabicName}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${ArabicTextUtils.toArabicDigits(surah.ayahCount)} آية • ${surah.revelationType}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = AntiqueGold,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { onGenerateQuiz(selectedSurahNum) },
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = DarkGoldText),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("hifz_generate_quiz_button")
            ) {
                Text(
                    text = "توليد اختبار حفظ لـ سورة ${selectedSurah.arabicName}",
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun OfflineLibrarySection(viewModel: QuranViewModel) {
    val cachedCount by viewModel.offlineCachedSurahCount.collectAsStateWithLifecycle()
    val cachedSurahs by viewModel.offlineCachedSurahs.collectAsStateWithLifecycle()
    val downloadState by viewModel.offlineDownloadState.collectAsStateWithLifecycle()
    val pct = ((cachedCount / 114.0) * 100.0).toInt().coerceIn(0, 100)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        LuxuryHeroGradientCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("جاهزية العمل بدون إنترنت (Offline)", style = MaterialTheme.typography.titleLarge, color = SoftGold)
                        Text(
                            text = "${ArabicTextUtils.toArabicDigits(cachedCount)} من ١١٤ سورة محفوظة محلياً",
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmIvoryText
                        )
                        Text(
                            text = "تشمل النص العثماني، التفسير الميسر، والبحث المحلي السريع دون أي حاجة للاتصال أو تسجيل حساب.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSandText
                        )
                    }
                    GoldCircularProgressRing(progressPercent = pct, size = 76.dp)
                }

                if (downloadState.isDownloading || downloadState.statusMessage.isNotBlank()) {
                    LinearProgressIndicator(
                        progress = { downloadState.progress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                        color = AntiqueGold,
                        trackColor = ObsidianSurfaceVariant
                    )
                    Text(
                        text = downloadState.statusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftGold
                    )
                }

                Button(
                    onClick = { viewModel.downloadFullQuranOffline() },
                    enabled = !downloadState.isDownloading && cachedCount < 114,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("download_full_quran_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = DarkGoldText)
                ) {
                    Icon(Icons.Filled.CloudDownload, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (cachedCount >= 114) "المصحف كاملاً متاح أوفلاين" else "تحميل المصحف والتفسير كاملاً (١١٤ سورة)",
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = { viewModel.downloadJuzAmmaOffline() },
                    enabled = !downloadState.isDownloading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("download_juz_amma_button"),
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f))
                ) {
                    Text("تحميل جزء عمّ أوفلاين (٣٧ سورة)", color = SoftGold)
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("حالة السور المحفوظة محلياً", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                QuranCatalog.surahs.take(30).forEach { surah ->
                    val availableOffline = cachedSurahs.contains(surah.number)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${ArabicTextUtils.toArabicDigits(surah.number)}. سورة ${surah.arabicName}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (availableOffline) Icons.Filled.OfflinePin else Icons.Filled.CloudDownload,
                                contentDescription = null,
                                tint = if (availableOffline) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (availableOffline) "جاهزة أوفلاين" else "غير محمّلة",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (availableOffline) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (cachedCount < 114) {
                    Text(
                        text = "ملاحظة: يتم حفظ أي سورة تفتحها تلقائياً في قاعدة البيانات المحلية للعمل بدون إنترنت في المرات القادمة.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SourcesAndAccountSection(
    viewModel: QuranViewModel,
    onOpenArabicDesign: () -> Unit,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val isCloudSignedIn by viewModel.isCloudSignedIn.collectAsStateWithLifecycle()
    val authUser by viewModel.authUser.collectAsStateWithLifecycle()
    val profile = (profileState as? CloudUiState.Success)?.data

    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ToolTileCard(
            icon = Icons.Filled.Palette,
            title = "تخصيص التصميم العربي الإسلامي",
            subtitle = "تغيير الخط العربي وأوزانه وأحجامه، لون الخلفية أو لون مخصص، والإطار الزخرفي",
            testTag = "settings_open_arabic_design_card",
            onClick = onOpenArabicDesign
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("المصادر والاعتماد الشرعي والتقني", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                Text("• النص القرآني: مصحف المدينة المنورة برواية حفص عن عاصم.", style = MaterialTheme.typography.bodyMedium)
                Text("• التفسير المعتمد: التفسير الميسر - مجمع الملك فهد لطباعة المصحف الشريف.", style = MaterialTheme.typography.bodyMedium)
                Text("• التلاوات الصوتية: تلاوات مرتلة ومجودة معتمدة لكبار القراء عبر شبكة التلاوات الإسلامية.", style = MaterialTheme.typography.bodyMedium)
                Text("• الأحاديث والأذكار: مخرّجة من الصحيحين والسنن وكتاب حصن المسلم.", style = MaterialTheme.typography.bodyMedium)
                Text("• الخصوصية والعمل أوفلاين: التطبيق يعمل بالكامل دون الحاجة لتسجيل حساب، وتُحفظ بياناتك محلياً مع خيار المزامنة السحابية وقتما تشاء.", style = MaterialTheme.typography.bodyMedium)
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!isCloudSignedIn) {
                    Text("وضع العمل المحلي (أوفلاين)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "التطبيق يعمل الآن بدون تسجيل حساب؛ يتم حفظ تقدم الختمة، العلامات المرجعية، وخواطر التدبر مباشرة في ذاكرة الجهاز.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (!authError.isNullOrBlank()) {
                        Text(authError.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = {
                            authError = null
                            isSigningIn = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isSigningIn = false
                                    viewModel.refreshAuthState()
                                },
                                onAuthError = { msg ->
                                    isSigningIn = false
                                    authError = msg
                                },
                                scope = scope,
                                onAuthCancelled = {
                                    isSigningIn = false
                                }
                            )
                        },
                        enabled = !isSigningIn,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("optional_google_signin_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = DarkGoldText)
                    ) {
                        if (isSigningIn) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = DarkGoldText, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("تسجيل التطبيق على حساب Google (اختياري)", fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.CloudDone, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("الحساب السحابي المتصل", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Text(
                        text = authUser?.displayName?.ifBlank { profile?.displayName } ?: profile?.displayName ?: "قارئ القرآن",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val emailText = authUser?.email?.ifBlank { profile?.email }.orEmpty()
                    if (emailText.isNotBlank()) {
                        Text(emailText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = { viewModel.syncLocalDataToCloud() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sync_local_to_cloud_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = DarkGoldText)
                    ) {
                        Icon(Icons.Filled.CloudSync, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("مزامنة البيانات المحلية إلى السحابة", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            signOut(
                                context = context,
                                credentialManager = credentialManager,
                                scope = scope,
                                onSignOutComplete = onSignedOut
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("sign_out_button"),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f))
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(8.dp))
                        Text("العودة للوضع المحلي (تسجيل الخروج)", color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}
