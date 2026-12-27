package com.example.radio.livetracking

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ArabicLineHeightStyle
import com.example.ui.theme.ArabicPlatformTextStyle
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.IslamicTurquoiseLight
import com.example.ui.theme.QuranFontFamily
import com.example.util.ArabicTextUtils
import kotlin.math.roundToInt

private val CalmEmerald = Color(0xFF1F7A54)

/**
 * Smart Quran Live Recognition card displayed right below the active Quran Radio player.
 * Title: "التعرف الذكي على الآيات"
 */
@Composable
fun LiveTrackingCard(
    state: LiveTrackingUiState,
    isRadioPlaying: Boolean,
    onOpenAyahInMushaf: (surahNumber: Int, ayahNumber: Int) -> Unit,
    onStartLiveFollow: () -> Unit,
    onToggleFollowMode: () -> Unit,
    onUpdateSettings: ((LiveTrackingSettings) -> LiveTrackingSettings) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedSettings by remember { mutableStateOf(false) }

    val confirmed = state.currentConfirmed
    val isCurrentConfirmedStale = state.status == LiveTrackingStatus.LOW_CONFIDENCE ||
        state.status == LiveTrackingStatus.SYNC_REVERIFYING ||
        state.status == LiveTrackingStatus.NON_QURAN_CONTENT ||
        state.status == LiveTrackingStatus.ERROR

    val statusColor = when (state.status) {
        LiveTrackingStatus.CONFIRMED -> CalmEmerald
        LiveTrackingStatus.LISTENING,
        LiveTrackingStatus.IDENTIFYING,
        LiveTrackingStatus.PREPARING_INDEX -> IslamicTurquoiseLight
        LiveTrackingStatus.LOW_CONFIDENCE,
        LiveTrackingStatus.SYNC_REVERIFYING -> AntiqueGold
        LiveTrackingStatus.UNAVAILABLE,
        LiveTrackingStatus.ERROR -> MaterialTheme.colorScheme.error
        LiveTrackingStatus.NON_QURAN_CONTENT,
        LiveTrackingStatus.IDLE -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val isPulsing = isRadioPlaying && state.settings.autoRecognizeEnabled && (
        state.status == LiveTrackingStatus.LISTENING ||
            state.status == LiveTrackingStatus.IDENTIFYING ||
            state.status == LiveTrackingStatus.PREPARING_INDEX ||
            state.status == LiveTrackingStatus.SYNC_REVERIFYING
        )
    val pulseAlpha = if (isPulsing) {
        val transition = rememberInfiniteTransition(label = "live_tracking_pulse")
        val a by transition.animateFloat(
            initialValue = 0.35f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 850),
                repeatMode = RepeatMode.Reverse
            ),
            label = "live_dot_alpha"
        )
        a
    } else {
        1f
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("live_tracking_card"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (state.status == LiveTrackingStatus.CONFIRMED) {
                CalmEmerald.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
            }
        ),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header row: title + status pill + settings toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = statusColor.copy(alpha = 0.14f),
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = null,
                                tint = statusColor,
                                modifier = Modifier
                                    .size(18.dp)
                                    .alpha(pulseAlpha)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "التعرف الذكي على الآيات",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .alpha(pulseAlpha)
                                    .background(statusColor, CircleShape)
                            )
                            Text(
                                text = state.statusMessageArabic,
                                style = MaterialTheme.typography.labelSmall,
                                color = statusColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("live_tracking_status_text")
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { expandedSettings = !expandedSettings },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("live_tracking_settings_toggle")
                ) {
                    Icon(
                        imageVector = if (expandedSettings) Icons.Filled.KeyboardArrowUp else Icons.Filled.Settings,
                        contentDescription = "إعدادات التعرف الذكي",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Confirmed Verse or Last Confirmed Verse (never attributed to current audio when uncertain)
            if (confirmed != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("live_tracking_confirmed_verse"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (isCurrentConfirmedStale) {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    } else {
                        CalmEmerald.copy(alpha = 0.08f)
                    },
                    border = BorderStroke(
                        width = 0.8.dp,
                        color = if (isCurrentConfirmedStale) {
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        } else {
                            CalmEmerald.copy(alpha = 0.35f)
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isCurrentConfirmedStale) {
                            Text(
                                text = "آخر آية مؤكدة (جارٍ التحقق من الصوت الحالي):",
                                style = MaterialTheme.typography.labelSmall,
                                color = AntiqueGold,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.testTag("live_tracking_stale_notice")
                            )
                        }

                        // Metadata chips row: Surah, Ayah, Juz, Page
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "سورة ${confirmed.surahName} • آية ${ArabicTextUtils.toArabicDigits(confirmed.ayahNumber)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isCurrentConfirmedStale) MaterialTheme.colorScheme.onSurfaceVariant else CalmEmerald,
                                modifier = Modifier.testTag("live_tracking_surah_ayah")
                            )
                            Text(
                                text = "الجزء ${ArabicTextUtils.toArabicDigits(confirmed.juzNumber)} • ص ${ArabicTextUtils.toArabicDigits(confirmed.pageNumber)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.testTag("live_tracking_juz_page")
                            )
                        }

                        // Canonical Uthmani text from local trusted Quran DB
                        Text(
                            text = "﴿${confirmed.ayahUthmaniText}﴾",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = QuranFontFamily,
                                fontSize = 18.sp,
                                lineHeight = 32.sp,
                                textDirection = TextDirection.Rtl,
                                platformStyle = ArabicPlatformTextStyle,
                                lineHeightStyle = ArabicLineHeightStyle
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("live_tracking_ayah_text")
                        )

                        // Confidence indicator
                        val pct = (confirmed.confidence * 100f).roundToInt().coerceIn(0, 100)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "الثقة: ${ArabicTextUtils.toArabicDigits(pct)}٪",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LinearProgressIndicator(
                                progress = { confirmed.confidence.coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = if (isCurrentConfirmedStale) AntiqueGold else CalmEmerald,
                                trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                            )
                            if (state.estimatedLatencyMs > 0L) {
                                val sec = (state.estimatedLatencyMs / 1000.0)
                                Text(
                                    text = "تأخير ≈ ${ArabicTextUtils.toArabicDigits(sec.roundToInt().coerceAtLeast(1))}ث",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else if (state.status == LiveTrackingStatus.UNAVAILABLE || state.status == LiveTrackingStatus.ERROR) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.22f),
                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = state.errorDetail ?: state.statusMessageArabic,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        IconButton(
                            onClick = onRetry,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("live_tracking_retry_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "إعادة محاولة التعرف",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            // Show error note subtly even when a previous confirmed verse is visible
            if (confirmed != null && !state.errorDetail.isNullOrBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = state.errorDetail,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onRetry,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "إعادة المحاولة",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Primary action buttons row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        confirmed?.let { onOpenAyahInMushaf(it.surahNumber, it.ayahNumber) }
                    },
                    enabled = confirmed != null,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    border = BorderStroke(
                        1.dp,
                        if (confirmed != null) CalmEmerald.copy(alpha = 0.6f)
                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("live_tracking_open_mushaf_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                        tint = if (confirmed != null) CalmEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "فتح الآية في المصحف",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (confirmed != null) CalmEmerald else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = {
                        if (state.isFollowModeActive) {
                            onToggleFollowMode()
                        } else {
                            onStartLiveFollow()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.isFollowModeActive) CalmEmerald else AntiqueGold,
                        contentColor = if (state.isFollowModeActive) Color.White else DarkGoldText
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("live_tracking_follow_button")
                ) {
                    Icon(
                        imageVector = if (state.isFollowModeActive) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (state.isFollowModeActive) "إيقاف المتابعة" else "متابعة التلاوة مباشرة",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Expandable 5 user settings toggles
            AnimatedVisibility(visible = expandedSettings) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .testTag("live_tracking_settings_panel"),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    Spacer(Modifier.height(4.dp))
                    LiveTrackingToggleRow(
                        label = "التعرف التلقائي على الآيات",
                        checked = state.settings.autoRecognizeEnabled,
                        testTag = "toggle_auto_recognize",
                        onCheckedChange = { checked ->
                            onUpdateSettings { it.copy(autoRecognizeEnabled = checked) }
                        }
                    )
                    LiveTrackingToggleRow(
                        label = "تمييز الآية الحالية",
                        checked = state.settings.highlightAyahEnabled,
                        testTag = "toggle_highlight_ayah",
                        onCheckedChange = { checked ->
                            onUpdateSettings { it.copy(highlightAyahEnabled = checked) }
                        }
                    )
                    LiveTrackingToggleRow(
                        label = "متابعة التلاوة داخل المصحف",
                        checked = state.settings.followInMushafEnabled,
                        testTag = "toggle_follow_in_mushaf",
                        onCheckedChange = { checked ->
                            onUpdateSettings { it.copy(followInMushafEnabled = checked) }
                        }
                    )
                    LiveTrackingToggleRow(
                        label = "الانتقال التلقائي بين الصفحات",
                        checked = state.settings.autoTurnPagesEnabled,
                        testTag = "toggle_auto_turn_pages",
                        onCheckedChange = { checked ->
                            onUpdateSettings { it.copy(autoTurnPagesEnabled = checked) }
                        }
                    )
                    LiveTrackingToggleRow(
                        label = "إبقاء المصحف متزامنًا مع الإذاعة",
                        checked = state.settings.keepMushafSyncedEnabled,
                        testTag = "toggle_keep_synced",
                        onCheckedChange = { checked ->
                            onUpdateSettings { it.copy(keepMushafSyncedEnabled = checked) }
                        }
                    )
                    if (state.indexedAyahCount > 0) {
                        Text(
                            text = "الفهرس القرآني المحلي الموثوق: ${ArabicTextUtils.toArabicDigits(state.indexedAyahCount)} آية",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveTrackingToggleRow(
    label: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = CalmEmerald
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
