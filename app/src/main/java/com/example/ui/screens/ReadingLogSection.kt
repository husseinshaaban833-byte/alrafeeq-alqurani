package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ReadingSession
import com.example.ui.QuranViewModel
import com.example.ui.components.LuxuryHeroGradientCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.LocalArabicDesignConfig
import com.example.ui.theme.MutedSandText
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmIvoryText
import com.example.ui.theme.toComposeWeight
import com.example.ui.theme.toFontFamily
import com.example.util.ArabicTextUtils
import com.example.util.PrayerTimesCalculator

private val SessionAccentEmerald = Color(0xFF52B788)

@Composable
fun ReadingLogContent(
    viewModel: QuranViewModel,
    onOpenSurahAyah: (surahNumber: Int, ayahNumber: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val sessions by viewModel.readingSessions.collectAsStateWithLifecycle()
    val activeSession by viewModel.activeReadingSession.collectAsStateWithLifecycle()
    val activeWird by viewModel.activeWirdBookmark.collectAsStateWithLifecycle()
    var showClearConfirm by remember { mutableStateOf(false) }

    val todayKey = PrayerTimesCalculator.formatGregorianDate(System.currentTimeMillis())
    val todayDurationSeconds = remember(sessions, todayKey) {
        sessions
            .filter { PrayerTimesCalculator.formatGregorianDate(it.endedAtMillis) == todayKey }
            .sumOf { it.durationSeconds }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = ObsidianSurface,
            title = { Text("مسح سجل القراءة", color = SoftGold) },
            text = { Text("هل تريد حذف جميع جلسات القراءة المسجلة؟ لا يؤثر هذا على الإشارات المرجعية.", color = WarmIvoryText) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearReadingSessions()
                        showClearConfirm = false
                    }
                ) {
                    Text("مسح الكل", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("إلغاء", color = SoftGold)
                }
            }
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Active Reading Session live banner (if user was reading in Mushaf)
        activeSession?.let { active ->
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianSurfaceVariant,
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.Timer, contentDescription = null, tint = SoftGold, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "جلسة قراءة جارية • ${PrayerTimesCalculator.formatDurationHms(active.elapsedSeconds)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SoftGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "من ${active.startAyah.surahName} (${active.startAyah.numberInSurah}) إلى ${active.lastAyah.surahName} (${active.lastAyah.numberInSurah})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSandText
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { viewModel.saveActiveReadingSession(minDurationSeconds = 1L, showToast = true) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AntiqueGold,
                                contentColor = DarkGoldText
                            ),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("save_active_reading_session_btn")
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("حفظ الجلسة", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Daily Wird & Reading Log Summary Card
        item {
            LuxuryHeroGradientCard {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "ملخص متابعة الورد اليومي",
                                style = MaterialTheme.typography.titleMedium,
                                color = SoftGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "إجمالي جلسات القراءة: ${ArabicTextUtils.toArabicDigits(sessions.size)} • مدة اليوم: ${PrayerTimesCalculator.formatDurationHms(todayDurationSeconds)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarmIvoryText.copy(alpha = 0.85f)
                            )
                        }
                        if (sessions.isNotEmpty()) {
                            IconButton(
                                onClick = { showClearConfirm = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("clear_reading_log_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "مسح سجل القراءة",
                                    tint = MutedSandText
                                )
                            }
                        }
                    }

                    activeWird?.let { wird ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onOpenSurahAyah(wird.surahNumber.toInt(), wird.ayahNumber.toInt())
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianSurface.copy(alpha = 0.72f),
                            border = BorderStroke(0.8.dp, AntiqueGold.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.Bookmark, contentDescription = null, tint = SoftGold, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "علامة الورد اليومي: سورة ${wird.surahName} - آية ${ArabicTextUtils.toArabicDigits(wird.ayahNumber.toInt())}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = WarmIvoryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "استئناف",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SoftGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        if (sessions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            tint = AntiqueGold.copy(alpha = 0.75f),
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "سجل القراءة فارغ حالياً",
                            style = MaterialTheme.typography.titleLarge,
                            color = WarmIvoryText
                        )
                        Text(
                            text = "عند فتح المصحف والقراءة ستُسجَّل جلساتك تلقائياً بالتاريخ الهجري والميلادي ومدة القراءة وآيتي البداية والنهاية.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSandText
                        )
                        Spacer(Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = { onOpenSurahAyah(1, 1) },
                            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.65f))
                        ) {
                            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = SoftGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("ابدأ القراءة الآن", color = SoftGold)
                        }
                    }
                }
            }
        } else {
            items(sessions, key = { it.id }) { session ->
                ReadingSessionCard(
                    session = session,
                    onOpenPosition = onOpenSurahAyah,
                    onDelete = { viewModel.deleteReadingSession(session.id) }
                )
            }
        }

        item { Spacer(Modifier.height(72.dp)) }
    }
}

@Composable
fun ReadingSessionCard(
    session: ReadingSession,
    onOpenPosition: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reading_session_card_${session.id}"),
        shape = RoundedCornerShape(18.dp),
        color = ObsidianSurface,
        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.42f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Card Header: Hijri + Gregorian Date on start side, HH:MM:SS duration on end side
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = PrayerTimesCalculator.formatHijriDateWithDay(session.endedAtMillis),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = WarmIvoryText
                    )
                    Text(
                        text = PrayerTimesCalculator.formatGregorianDate(session.endedAtMillis),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSandText
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = PrayerTimesCalculator.formatDurationHms(session.durationSeconds),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = SoftGold
                    )
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "حذف الجلسة",
                            tint = MutedSandText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = BorderHairline)

            // Start of Reading (بداية القراءة)
            SessionBoundaryBlock(
                label = "بداية القراءة",
                timeText = PrayerTimesCalculator.formatTimeArabic(session.startedAtMillis),
                surahName = session.startSurahName,
                ayahNumber = session.startAyahNumber,
                juzNumber = session.startJuzNumber,
                ayahText = session.startAyahText,
                onClick = { onOpenPosition(session.startSurahNumber, session.startAyahNumber) }
            )

            // End of Reading (نهاية القراءة)
            SessionBoundaryBlock(
                label = "نهاية القراءة",
                timeText = PrayerTimesCalculator.formatTimeArabic(session.endedAtMillis),
                surahName = session.endSurahName,
                ayahNumber = session.endAyahNumber,
                juzNumber = session.endJuzNumber,
                ayahText = session.endAyahText,
                onClick = { onOpenPosition(session.endSurahNumber, session.endAyahNumber) }
            )
        }
    }
}

@Composable
private fun SessionBoundaryBlock(
    label: String,
    timeText: String,
    surahName: String,
    ayahNumber: Int,
    juzNumber: Int,
    ayahText: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MutedSandText
            )
            Text(
                text = timeText,
                style = MaterialTheme.typography.labelLarge,
                color = AntiqueGold,
                fontWeight = FontWeight.Medium
            )
        }
        Text(
            text = "$surahName - آية $ayahNumber (جزء $juzNumber)",
            style = MaterialTheme.typography.titleSmall,
            color = SessionAccentEmerald,
            fontWeight = FontWeight.Bold
        )
        val designConfig = LocalArabicDesignConfig.current
        Text(
            text = ayahText,
            fontFamily = designConfig.fontChoice.toFontFamily(),
            fontWeight = designConfig.fontWeight.toComposeWeight(),
            fontSize = 17.sp,
            lineHeight = 30.sp,
            color = WarmIvoryText,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
