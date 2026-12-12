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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.QuranCatalog
import com.example.data.model.ReadingProgress
import com.example.ui.CloudUiState
import com.example.ui.QuranViewModel
import com.example.ui.components.GoldCircularProgressRing
import com.example.ui.components.IslamicGeometricBackground
import com.example.ui.components.LuxuryHeroGradientCard
import com.example.ui.components.OutlinedQuranText
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.DarkGoldText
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
    onOpenAdhkar: () -> Unit,
    onOpenKhatmah: () -> Unit,
    onOpenSemanticMood: (query: String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenOfflineLibrary: () -> Unit = {},
    onOpenReadingLog: () -> Unit = {},
    onOpenWirdBookmarks: () -> Unit = {}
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
    val dailyVerse = viewModel.dailyVerse

    val progress: ReadingProgress? = (progressState as? CloudUiState.Success)?.data
    val lastSurahNum = (progress?.lastSurahNumber ?: 1L).toInt()
    val lastSurahName = progress?.lastSurahName ?: QuranCatalog.getSurah(lastSurahNum).arabicName
    val lastAyahNum = (progress?.lastAyahNumber ?: 1L).toInt()
    val khatmahPercent = (progress?.khatmahProgressPercent ?: 1L).toInt()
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

            // Hero Card: متابعة الورد اليومي
            item {
                LuxuryHeroGradientCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "متابعة الورد اليومي",
                                style = MaterialTheme.typography.labelMedium,
                                color = SoftGold
                            )
                            Text(
                                text = "متابعة من حيث توقفت",
                                style = MaterialTheme.typography.headlineMedium,
                                color = WarmIvoryText
                            )
                            Text(
                                text = "سورة $lastSurahName - الآية ${ArabicTextUtils.toArabicDigits(lastAyahNum)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = WarmIvoryText.copy(alpha = 0.85f)
                            )
                            Text(
                                text = "سلسلة الالتزام: ${ArabicTextUtils.toArabicDigits(streakDays)} أيام • صفحات اليوم: ${ArabicTextUtils.toArabicDigits(pagesToday)} • جلسات: ${ArabicTextUtils.toArabicDigits(sessions.size)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarmIvoryText.copy(alpha = 0.72f)
                            )
                            activeWird?.let { wird ->
                                Surface(
                                    modifier = Modifier
                                        .clickable {
                                            onOpenMushaf(wird.surahNumber.toInt(), wird.ayahNumber.toInt())
                                        }
                                        .testTag("home_wird_bookmark_chip"),
                                    shape = RoundedCornerShape(10.dp),
                                    color = androidx.compose.ui.graphics.Color(0xFF0E1D1B).copy(alpha = 0.72f),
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
                            Spacer(modifier = Modifier.height(6.dp))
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
                                        text = "استئناف التلاوة",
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

                        GoldCircularProgressRing(
                            progressPercent = khatmahPercent,
                            size = 86.dp,
                            modifier = Modifier.padding(start = 12.dp)
                        )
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
                            onClick = onOpenIndex
                        )
                        QuickAccessCircleItem(
                            label = "مواقيت\nالصلاة",
                            icon = Icons.Filled.Mosque,
                            testTag = "quick_prayer_btn",
                            onClick = onOpenPrayerTimes
                        )
                        QuickAccessCircleItem(
                            label = "الأذكار\nوالأدعية",
                            icon = Icons.Filled.Spa,
                            testTag = "quick_adhkar_btn",
                            onClick = onOpenAdhkar
                        )
                        QuickAccessCircleItem(
                            label = "الختمة\nالذكية",
                            icon = Icons.Filled.CalendarMonth,
                            testTag = "quick_khatmah_btn",
                            onClick = onOpenKhatmah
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
                            .clickable { onOpenMushaf(dailyVerse.surahNumber, dailyVerse.numberInSurah) },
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
                                    Text(
                                        text = "آية لليوم",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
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
                                    annotatedText = androidx.compose.ui.text.AnnotatedString(
                                        text = dailyText,
                                        spanStyle = androidx.compose.ui.text.SpanStyle(
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    ),
                                    fontFamily = activeQuranFont,
                                    fontWeight = activeQuranWeight,
                                    fontSize = 21.sp,
                                    lineHeight = 36.sp,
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

            // Next prayer strip at bottom of Home
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenPrayerTimes),
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Mosque,
                                contentDescription = "مواقيت الصلاة",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = "الصلاة القادمة: ${prayerTimes.nextPrayerName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${prayerTimes.cityName} • اتجاه القبلة ${prayerTimes.qiblaBearingDegrees.toInt()}°",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = "بعد ${prayerTimes.nextPrayerCountdown}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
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
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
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
                    contentDescription = label.replace("\n", " "),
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
