package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.husseinshaaban.rafiqquran.R
import com.example.data.local.QuranCatalog
import com.example.data.model.ReadingProgress
import com.example.mushafs.core.MushafsRegistry
import com.example.ui.CloudUiState
import com.example.ui.QuranViewModel
import com.example.ui.components.GoldCircularProgressRing
import com.example.ui.components.IslamicGeometricBackground
import com.example.ui.components.LuxuryHeroGradientCard
import com.example.ui.components.OutlinedQuranText
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmIvoryText
import com.example.ui.theme.toComposeWeight
import com.example.ui.theme.toFontFamily
import com.example.util.ArabicTextUtils
import com.example.util.ShareCardHelper

private val MOOD_PROMPTS = listOf(
    "قلق وتوتر" to "آيات تمنح السكينة والطمأنينة عند القلق والتوتر",
    "حاجة للصبر" to "آيات عن الصبر والفرج بعد الشدة",
    "ضيق رزق" to "آيات عن الرزق والتوكل على الله والبركة",
    "شكر وحمد" to "آيات عن شكر النعم والحمد",
    "طلب هداية" to "آيات عن الثبات والهداية وصلاح القلب"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    viewModel: QuranViewModel,
    onOpenMushaf: (surahNumber: Int, ayahNumber: Int?) -> Unit,
    onOpenIndex: () -> Unit,
    onOpenPrayerTimes: () -> Unit,
    onOpenQibla: () -> Unit = {},
    onOpenAdhkar: () -> Unit,
    onOpenDuas: () -> Unit = {},
    onOpenKhatmah: () -> Unit,
    onOpenSemanticMood: (query: String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenOfflineLibrary: () -> Unit = {},
    onOpenReadingLog: () -> Unit = {},
    onOpenWirdBookmarks: () -> Unit = {},
    onOpenMushafs: () -> Unit = {},
    onOpenVirtues: () -> Unit = {},
    onOpenRadio: () -> Unit = {},
    onOpenTajweedGuide: () -> Unit = {},
    onOpenMindMaps: () -> Unit = {}
) {
    val context = LocalContext.current
    val settings = LocalAppSettings.current
    val activeQuranFont = settings.arabicFont.toFontFamily()
    val activeQuranWeight = if (settings.isQuranTextBold) {
        settings.arabicFontWeight.toComposeWeight()
    } else {
        FontWeight.Normal
    }
    val progressState by viewModel.readingProgressState.collectAsStateWithLifecycle()
    val prayerTimes by viewModel.prayerTimes.collectAsStateWithLifecycle()
    val offlineCachedCount by viewModel.offlineCachedSurahCount.collectAsStateWithLifecycle()
    val activeWird by viewModel.activeWirdBookmark.collectAsStateWithLifecycle()
    val sessions by viewModel.readingSessions.collectAsStateWithLifecycle()
    val dailyVerse by viewModel.dailyVerseFlow.collectAsStateWithLifecycle()

    val activeMushafId by MushafsRegistry.observeActiveMushafId(context)
        .collectAsStateWithLifecycle(initialValue = MushafsRegistry.BUILTIN_MADINAH_ID)
    val pluginPositions by MushafsRegistry.observeAllPluginPositions(context)
        .collectAsStateWithLifecycle(initialValue = emptyMap())
    val activeMushafDef = remember(activeMushafId) { MushafsRegistry.findDefinition(activeMushafId) }
    val activePlugin = remember(activeMushafId) { MushafsRegistry.findPlugin(activeMushafId) }
    val activePluginPos = pluginPositions[activeMushafId]

    val progress: ReadingProgress? = (progressState as? CloudUiState.Success)?.data
    val lastSurahNum = activePluginPos?.surahNumber ?: (progress?.lastSurahNumber ?: 1L).toInt().coerceIn(1, 114)
    val lastSurahInfo = QuranCatalog.getSurah(lastSurahNum)
    val lastSurahName = activePluginPos?.surahName ?: (progress?.lastSurahName?.ifBlank { lastSurahInfo.arabicName } ?: lastSurahInfo.arabicName)
    val lastAyahNum = activePluginPos?.ayahNumber ?: (progress?.lastAyahNumber ?: 1L).toInt().coerceAtLeast(1)
    val totalMushafPages = activePlugin?.pageMap?.totalPages ?: 604
    val lastPageNum = (activePluginPos?.pageNumber ?: (progress?.lastPageNumber ?: 1L).toInt()).coerceIn(1, totalMushafPages)
    val khatmahPercent = if (activePluginPos != null) {
        ((activePluginPos.pageNumber / totalMushafPages.toDouble()) * 100.0).toInt().coerceIn(0, 100)
    } else {
        (progress?.khatmahProgressPercent ?: 1L).toInt().coerceIn(0, 100)
    }
    val surahProgressPercent = if (activePluginPos != null) {
        ((lastAyahNum.toFloat() / lastSurahInfo.ayahCount.coerceAtLeast(1).toFloat()) * 100f)
            .toInt()
            .coerceIn(1, 100)
    } else {
        progress?.effectiveSurahProgressPercent(lastSurahInfo.ayahCount) ?: 14
    }
    val lastReadTimeMillis = activePluginPos?.updatedAtMillis ?: (progress?.effectiveLastReadTimeMillis() ?: 0L)
    val relativeLastRead = ArabicTextUtils.formatRelativeTimeArabic(lastReadTimeMillis)
    val streakDays = (progress?.streakCount ?: 1L).toInt()
    val pagesToday = (progress?.pagesReadToday ?: 0L).toInt()

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onOpenAdhkar,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsNone,
                            contentDescription = "تذكير الأذكار",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "الرفيق القرآني",
                            fontFamily = CalligraphyFontFamily,
                            fontSize = 28.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (prayerTimes.hijriDate.isNotBlank()) {
                            Text(
                                text = prayerTimes.hijriDate,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("home_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "الإعدادات الشاملة",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Live Prayer Card (Glassmorphic 20dp): 🕌 الصلاة القادمة
            item {
                val prayerCardShape = RoundedCornerShape(20.dp)
                val animatedPrayerProgress by animateFloatAsState(
                    targetValue = prayerTimes.nextPrayerProgressFraction.coerceIn(0f, 1f),
                    animationSpec = tween(durationMillis = 450),
                    label = "home_prayer_progress"
                )
                val progressPct = kotlin.math.round(animatedPrayerProgress * 100f).toInt().coerceIn(0, 100)

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenPrayerTimes() }
                        .testTag("home_live_prayer_card"),
                    shape = prayerCardShape,
                    shadowElevation = 6.dp,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    border = BorderStroke(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                AntiqueGold.copy(alpha = 0.65f),
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                            )
                        )
                    )
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (settings.showDecorativeBg) {
                            IslamicGeometricBackground(
                                modifier = Modifier.matchParentSize(),
                                lineColor = MaterialTheme.colorScheme.primary,
                                lineAlpha = 0.05f
                            )
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier.size(38.dp),
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.Mosque,
                                                contentDescription = "الصلاة القادمة",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = "🕌 الصلاة القادمة",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = prayerTimes.displayLocation(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = AntiqueGold.copy(alpha = 0.18f),
                                    border = BorderStroke(0.8.dp, AntiqueGold.copy(alpha = 0.55f))
                                ) {
                                    Text(
                                        text = "${prayerTimes.nextPrayerName} • ${prayerTimes.nextPrayerTimeFormatted12h}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            if (settings.showPrayerCountdown) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "متبقي: ${prayerTimes.nextPrayerCountdownHms}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${ArabicTextUtils.toArabicDigits(progressPct)}%",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                LinearProgressIndicator(
                                    progress = { animatedPrayerProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(6.dp)),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    strokeCap = StrokeCap.Round
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onOpenPrayerTimes,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("home_prayer_card_times_btn"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Icon(Icons.Filled.Mosque, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("المواقيت", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = onOpenQibla,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("home_prayer_card_qibla_btn"),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                                ) {
                                    Icon(Icons.Filled.Explore, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("القبلة", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }

            // Hero Card: 📖 متابعة القراءة (آخر موضع قراءة)
            item {
                val heroShape = RoundedCornerShape(16.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(elevation = 8.dp, shape = heroShape, clip = false)
                        .clip(heroShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(EmeraldGlow, EmeraldDeep, Color(0xFF0A241E)),
                                start = Offset(0f, 0f),
                                end = Offset(900f, 700f)
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    AntiqueGold.copy(alpha = 0.65f),
                                    AntiqueGold.copy(alpha = 0.18f)
                                )
                            ),
                            shape = heroShape
                        )
                        .clickable { onOpenMushaf(lastSurahNum, lastAyahNum) }
                        .testTag("last_reading_hero_card")
                ) {
                    if (settings.showDecorativeBg) {
                        IslamicGeometricBackground(
                            modifier = Modifier.matchParentSize(),
                            lineAlpha = 0.06f
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Quran / Mushaf Icon on the right (RTL start)
                                Surface(
                                    modifier = Modifier.size(48.dp),
                                    shape = CircleShape,
                                    color = AntiqueGold.copy(alpha = 0.18f),
                                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f))
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                            contentDescription = "آخر موضع قراءة",
                                            tint = SoftGold,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = "📖 متابعة القراءة • آخر موضع قراءة",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SoftGold,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "سورة $lastSurahName",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = WarmIvoryText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "الصفحة ${ArabicTextUtils.toArabicDigits(lastPageNum)} - الآية ${ArabicTextUtils.toArabicDigits(lastAyahNum)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = WarmIvoryText.copy(alpha = 0.9f),
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }

                            GoldCircularProgressRing(
                                progressPercent = khatmahPercent,
                                size = 76.dp,
                                label = "الختمة",
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }

                        // Surah Progress Bar + Relative Time
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "التقدم في السورة: ${ArabicTextUtils.toArabicDigits(surahProgressPercent)}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = WarmIvoryText.copy(alpha = 0.86f)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AccessTime,
                                        contentDescription = null,
                                        tint = SoftGold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = relativeLastRead,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SoftGold
                                    )
                                }
                            }
                            LinearProgressIndicator(
                                progress = { (surahProgressPercent / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(6.dp)),
                                color = AntiqueGold,
                                trackColor = WarmIvoryText.copy(alpha = 0.18f),
                                strokeCap = StrokeCap.Round
                            )
                        }

                        Text(
                            text = "سلسلة الالتزام: ${ArabicTextUtils.toArabicDigits(streakDays)} أيام • صفحات اليوم: ${ArabicTextUtils.toArabicDigits(pagesToday)} • جلسات: ${ArabicTextUtils.toArabicDigits(sessions.size)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmIvoryText.copy(alpha = 0.74f)
                        )

                        activeWird?.let { wird ->
                            Surface(
                                modifier = Modifier
                                    .clickable {
                                        onOpenMushaf(wird.surahNumber.toInt(), wird.ayahNumber.toInt())
                                    }
                                    .testTag("home_wird_bookmark_chip"),
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF0E1D1B).copy(alpha = 0.72f),
                                border = BorderStroke(0.7.dp, AntiqueGold.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Filled.Bookmark, contentDescription = null, tint = SoftGold, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "علامة الورد: ${wird.surahName} (${ArabicTextUtils.toArabicDigits(wird.ayahNumber.toInt())})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SoftGold
                                    )
                                }
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onOpenMushaf(lastSurahNum, lastAyahNum) },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("resume_reading_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AntiqueGold,
                                    contentColor = DarkGoldText
                                )
                            ) {
                                Text(
                                    text = "متابعة القراءة",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedButton(
                                onClick = onOpenReadingLog,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("home_reading_log_btn"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.65f))
                            ) {
                                Icon(Icons.Filled.History, contentDescription = null, tint = SoftGold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "سجل القراءة",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SoftGold
                                )
                            }
                        }
                    }
                }
            }

            // Quick Access section: وصول سريع
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "وصول سريع",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        QuickAccessCircleItem(
                            label = "فهرس\nالقرآن",
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            testTag = "quick_index_btn",
                            contentDesc = "فهرس القرآن",
                            modifier = Modifier.weight(1f),
                            onClick = onOpenIndex
                        )
                        QuickAccessCircleItem(
                            label = "مواقيت\nالصلاة",
                            icon = Icons.Filled.Mosque,
                            testTag = "quick_prayer_btn",
                            contentDesc = "مواقيت الصلاة",
                            modifier = Modifier.weight(1f),
                            onClick = onOpenPrayerTimes
                        )
                        QuickAccessCircleItem(
                            label = "الأذكار",
                            icon = Icons.Filled.Spa,
                            testTag = "quick_adhkar_btn",
                            contentDesc = "الأذكار",
                            modifier = Modifier.weight(1f),
                            onClick = onOpenAdhkar
                        )
                        QuickAccessCircleItem(
                            label = "الختمة\nالذكية",
                            icon = Icons.Filled.CalendarMonth,
                            testTag = "quick_khatmah_btn",
                            contentDesc = "الختمة الذكية",
                            modifier = Modifier.weight(1f),
                            onClick = onOpenKhatmah
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        QuickAccessCircleItem(
                            label = "فضائل\nالقرآن",
                            icon = Icons.Filled.AutoStories,
                            testTag = "quick_virtues_btn",
                            contentDesc = "فضائل القرآن الكريم",
                            modifier = Modifier.weight(1f),
                            onClick = onOpenVirtues
                        )
                        QuickAccessCircleItem(
                            label = "الإذاعات",
                            icon = Icons.Filled.Radio,
                            testTag = "quick_radio_btn",
                            contentDesc = "الإذاعات",
                            modifier = Modifier.weight(1f),
                            onClick = onOpenRadio
                        )
                        QuickAccessCircleItem(
                            label = "أحكام\nالتجويد",
                            icon = Icons.Filled.School,
                            testTag = "quick_tajweed_btn",
                            contentDesc = "دليل أحكام التجويد",
                            modifier = Modifier.weight(1f),
                            onClick = onOpenTajweedGuide
                        )
                        QuickAccessCircleItem(
                            label = "الإعدادات\nالشاملة",
                            icon = Icons.Filled.Settings,
                            testTag = "quick_settings_btn",
                            contentDesc = "الإعدادات الشاملة للتطبيق",
                            modifier = Modifier.weight(1f),
                            onClick = onOpenSettings
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        QuickAccessCirclePainterItem(
                            label = "الأدعية",
                            painter = painterResource(id = R.drawable.ic_dua_hands),
                            testTag = "quick_duas_btn",
                            contentDesc = "الأدعية من الكتاب والسنة",
                            modifier = Modifier.weight(1f),
                            onClick = onOpenDuas
                        )
                        QuickAccessCircleItem(
                            label = "خرائط\nالقرآن",
                            icon = Icons.Filled.AccountTree,
                            testTag = "quick_mind_maps_btn",
                            contentDesc = "خرائط القرآن الذهنية للتدبر والفهم",
                            modifier = Modifier.weight(1f),
                            onClick = onOpenMindMaps
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // Mushafs Hub Banner: المصاحف الشريفة
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenMushafs() }
                        .testTag("home_mushafs_banner"),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = "المصاحف الشريفة",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = "المصاحف الشريفة (${ArabicTextUtils.toArabicDigits(MushafsRegistry.allDefinitions.size)})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "النشط: ${activeMushafDef.arabicTitle}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "فتح شاشة المصاحف",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Offline-first status pill
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenOfflineLibrary() }
                        .testTag("home_offline_library_banner"),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.OfflinePin,
                                contentDescription = "حالة العمل أوفلاين",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = "العمل بدون إنترنت (أوفلاين)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (offlineCachedCount >= 114) {
                                        "المصحف والتفسير كاملاً متاحان أوفلاين"
                                    } else {
                                        "متاح الآن ${ArabicTextUtils.toArabicDigits(offlineCachedCount)} / ١١٤ سورة • اضغط لتحميل المصحف كاملاً"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "فتح مكتبة الأوفلاين",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Daily Verse Card: بطاقة اليوم
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "بطاقة اليوم",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenMushaf(dailyVerse.surahNumber, dailyVerse.numberInSurah) }
                            .testTag("home_daily_verse_card"),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (settings.showDecorativeBg) {
                                IslamicGeometricBackground(
                                    modifier = Modifier.matchParentSize(),
                                    lineColor = MaterialTheme.colorScheme.primary,
                                    lineAlpha = 0.06f
                                )
                            }
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "آية لليوم",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                        ) {
                                            Text(
                                                text = "تتجدد يومياً",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { ShareCardHelper.shareAyahAsImageCard(context, dailyVerse) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Share,
                                            contentDescription = "مشاركة بطاقة الآية",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                val dailyText = if (settings.showTashkeel) {
                                    "﴿${dailyVerse.textUthmani}﴾"
                                } else {
                                    "﴿${ArabicTextUtils.stripTashkeel(dailyVerse.textUthmani)}﴾"
                                }
                                OutlinedQuranText(
                                    annotatedText = ArabicTextUtils.buildTajweedAnnotatedText(
                                        text = dailyText,
                                        baseColor = MaterialTheme.colorScheme.onSurface,
                                        fontChoice = settings.arabicFont,
                                        enableTajweed = false
                                    ),
                                    fontFamily = activeQuranFont,
                                    fontWeight = activeQuranWeight,
                                    fontSize = 21.sp,
                                    lineHeight = 42.sp,
                                    showOutline = settings.showLetterOutline,
                                    outlineColor = androidx.compose.ui.graphics.Color(settings.letterOutlineColorArgb)
                                )
                                Text(
                                    text = "سورة ${dailyVerse.surahName} - آية ${ArabicTextUtils.toArabicDigits(dailyVerse.numberInSurah)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Ayah for every mood
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "آية لكل شعور",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(MOOD_PROMPTS) { (label, prompt) ->
                            Surface(
                                modifier = Modifier.clickable { onOpenSemanticMood(prompt) },
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun QuickAccessCircleItem(
    label: String,
    icon: ImageVector,
    testTag: String,
    contentDesc: String = label.replace("\n", " "),
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(4.dp)
            .testTag(testTag)
    ) {
        Surface(
            modifier = Modifier.size(60.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDesc,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickAccessCirclePainterItem(
    label: String,
    painter: Painter,
    testTag: String,
    contentDesc: String = label.replace("\n", " "),
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(4.dp)
            .testTag(testTag)
    ) {
        Surface(
            modifier = Modifier.size(60.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painter,
                    contentDescription = contentDesc,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
