package com.example.duas

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.ReaderPalette
import com.example.util.ArabicTextUtils
import com.example.util.ReadingScopeProgressCalculator
import kotlin.math.abs
import kotlin.math.roundToInt

private val DUAS_SPEED_PRESETS = listOf(0.7f, 1.0f, 1.5f, 2.0f, 2.5f)

@Immutable
data class DuasReadingProgressMetrics(
    val currentIndex: Int,
    val completedCount: Int,
    val totalCount: Int,
    val remainingCount: Int,
    val progressFraction: Float,
    val percentInt: Int,
    val estimatedRemainingSeconds: Int,
    val remainingFormatted: String,
    val etaFormatted: String
)

object DuasReadingProgressCalculator {
    // Average calm reading pace per dua at 1.0x speed
    private const val SECONDS_PER_DUA_AT_1X = 12f

    fun compute(
        totalCount: Int,
        currentIndex: Int,
        progressFraction: Float,
        speedMultiplier: Float
    ): DuasReadingProgressMetrics {
        if (totalCount <= 0) {
            return DuasReadingProgressMetrics(
                currentIndex = 0,
                completedCount = 0,
                totalCount = 0,
                remainingCount = 0,
                progressFraction = 0f,
                percentInt = 0,
                estimatedRemainingSeconds = 0,
                remainingFormatted = "—",
                etaFormatted = "—"
            )
        }

        val safeIndex = currentIndex.coerceIn(0, totalCount - 1)
        val safeFraction = if (totalCount == 1) 1f else progressFraction.coerceIn(0f, 1f)
        val percentInt = (safeFraction * 100f).roundToInt().coerceIn(0, 100)
        val completedCount = (safeIndex + 1).coerceIn(1, totalCount)
        val remainingCount = if (percentInt >= 100) 0 else (totalCount - completedCount).coerceAtLeast(0)

        val effectiveSpeed = speedMultiplier.coerceIn(
            ReadingScopeProgressCalculator.MIN_SCROLL_SPEED,
            ReadingScopeProgressCalculator.MAX_SCROLL_SPEED
        )
        val estimatedSeconds = if (remainingCount == 0) {
            0
        } else {
            ((remainingCount * SECONDS_PER_DUA_AT_1X) / effectiveSpeed).roundToInt().coerceAtLeast(1)
        }

        val remainingFormatted = when {
            totalCount == 1 || remainingCount == 0 -> "آخر دعاء"
            else -> "متبقي ${ArabicTextUtils.toArabicDigits(remainingCount)}"
        }

        return DuasReadingProgressMetrics(
            currentIndex = safeIndex,
            completedCount = completedCount,
            totalCount = totalCount,
            remainingCount = remainingCount,
            progressFraction = safeFraction,
            percentInt = percentInt,
            estimatedRemainingSeconds = estimatedSeconds,
            remainingFormatted = remainingFormatted,
            etaFormatted = ReadingScopeProgressCalculator.formatRemainingTimeArabic(estimatedSeconds)
        )
    }

    fun targetIndexForSeek(totalCount: Int, fraction: Float): Int {
        if (totalCount <= 1) return 0
        return ((totalCount - 1) * fraction.coerceIn(0f, 1f))
            .roundToInt()
            .coerceIn(0, totalCount - 1)
    }
}

@Composable
private fun duasSidebarPalette(): ReaderPalette {
    val scheme = MaterialTheme.colorScheme
    val settings = LocalAppSettings.current
    return ReaderPalette(
        background = scheme.background,
        surface = scheme.surface,
        textPrimary = scheme.onSurface,
        textSecondary = scheme.onSurfaceVariant,
        accent = scheme.primary,
        highlightAyahBg = scheme.primaryContainer,
        border = scheme.outlineVariant,
        isDark = settings.isDarkMode
    )
}

/**
 * Dual reading sidebars for Duas matching the text Mushaf experience:
 * - Start edge (Right in RTL): Reading speed & auto-scroll rail.
 * - End edge (Left in RTL): Reading progress percentage, remaining count, ETA & seek track.
 */
@Composable
fun BoxScope.DuasReadingSidebarsOverlay(
    metrics: DuasReadingProgressMetrics,
    isVisible: Boolean,
    isExpanded: Boolean,
    isAutoScrolling: Boolean,
    autoScrollSpeed: Float,
    onToggleAutoScroll: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onSeekFraction: (Float) -> Unit,
    onInteraction: () -> Unit,
    onRevealSidebars: () -> Unit
) {
    if (!isVisible || metrics.totalCount <= 0) return

    val palette = duasSidebarPalette()
    val railAlpha by animateFloatAsState(
        targetValue = if (isAutoScrolling) 0.72f else 0.94f,
        animationSpec = tween(220),
        label = "duas_sidebar_idle_alpha"
    )

    // 1. Start Edge (Right in RTL): Reading Speed & Auto-Scroll Control Sidebar
    Box(
        modifier = Modifier
            .align(Alignment.CenterStart)
            .padding(start = 2.dp)
    ) {
        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn(tween(200)) + slideInHorizontally(tween(220)) { -it / 2 },
            exit = fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { -it / 2 }
        ) {
            DuasAutoScrollSpeedSidebar(
                palette = palette,
                railAlpha = railAlpha,
                isAutoScrolling = isAutoScrolling,
                autoScrollSpeed = autoScrollSpeed,
                onToggleAutoScroll = {
                    onInteraction()
                    onToggleAutoScroll()
                },
                onSpeedChange = { speed ->
                    onInteraction()
                    onSpeedChange(speed)
                },
                onInteraction = onInteraction
            )
        }

        AnimatedVisibility(
            visible = !isExpanded,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(150))
        ) {
            DuasCollapsedSpeedHandle(
                palette = palette,
                isAutoScrolling = isAutoScrolling,
                autoScrollSpeed = autoScrollSpeed,
                onClick = onRevealSidebars
            )
        }
    }

    // 2. End Edge (Left in RTL): Reading Progress Percentage & Seek Sidebar
    Box(
        modifier = Modifier
            .align(Alignment.CenterEnd)
            .padding(end = 2.dp)
    ) {
        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn(tween(200)) + slideInHorizontally(tween(220)) { it / 2 },
            exit = fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { it / 2 }
        ) {
            DuasProgressSidebar(
                metrics = metrics,
                palette = palette,
                railAlpha = railAlpha,
                onSeekFraction = { fraction ->
                    onInteraction()
                    onSeekFraction(fraction)
                },
                onInteraction = onInteraction
            )
        }

        AnimatedVisibility(
            visible = !isExpanded,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(150))
        ) {
            DuasCollapsedProgressHandle(
                palette = palette,
                progressFraction = metrics.progressFraction,
                onClick = onRevealSidebars
            )
        }
    }
}

@Composable
private fun DuasCollapsedSpeedHandle(
    palette: ReaderPalette,
    isAutoScrolling: Boolean,
    autoScrollSpeed: Float,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .widthIn(min = 48.dp)
            .height(92.dp)
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = "إظهار شريط سرعة القراءة (${ReadingScopeProgressCalculator.formatSpeedBadge(autoScrollSpeed)})"
            }
            .testTag("duas_sidebar_speed_collapsed_handle"),
        contentAlignment = Alignment.CenterStart
    ) {
        Surface(
            shape = RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp),
            color = palette.surface.copy(alpha = 0.78f),
            border = BorderStroke(
                0.7.dp,
                if (isAutoScrolling) palette.accent.copy(alpha = 0.85f) else palette.border.copy(alpha = 0.85f)
            ),
            modifier = Modifier
                .width(16.dp)
                .height(68.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isAutoScrolling) Icons.Filled.Pause else Icons.Filled.Speed,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }
}

@Composable
private fun DuasCollapsedProgressHandle(
    palette: ReaderPalette,
    progressFraction: Float,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .widthIn(min = 48.dp)
            .height(104.dp)
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = "إظهار شريط نسبة ما تم قراءته"
            }
            .testTag("duas_sidebar_progress_collapsed_handle"),
        contentAlignment = Alignment.CenterEnd
    ) {
        Surface(
            shape = RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp),
            color = palette.surface.copy(alpha = 0.78f),
            border = BorderStroke(0.7.dp, palette.border.copy(alpha = 0.85f)),
            modifier = Modifier
                .width(12.dp)
                .height(82.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 8.dp, horizontal = 3.5.dp)
            ) {
                val trackW = size.width
                val trackH = size.height
                drawRoundRect(
                    color = palette.textSecondary.copy(alpha = 0.25f),
                    cornerRadius = CornerRadius(trackW / 2f, trackW / 2f)
                )
                val fillH = (trackH * progressFraction.coerceIn(0f, 1f)).coerceAtLeast(4f)
                drawRoundRect(
                    color = palette.accent,
                    size = Size(trackW, fillH),
                    cornerRadius = CornerRadius(trackW / 2f, trackW / 2f)
                )
            }
        }
    }
}

@Composable
private fun DuasAutoScrollSpeedSidebar(
    palette: ReaderPalette,
    railAlpha: Float,
    isAutoScrolling: Boolean,
    autoScrollSpeed: Float,
    onToggleAutoScroll: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onInteraction: () -> Unit
) {
    var isDragging by remember { mutableStateOf(false) }
    var dragSpeed by remember(autoScrollSpeed) { mutableFloatStateOf(autoScrollSpeed) }
    val activeSpeed = if (isDragging) dragSpeed else autoScrollSpeed
    val speedLabel = ReadingScopeProgressCalculator.speedCategoryLabel(activeSpeed)
    val speedBadge = ReadingScopeProgressCalculator.formatSpeedBadge(activeSpeed)

    val latestOnSpeedChange by rememberUpdatedState(onSpeedChange)
    val latestOnInteraction by rememberUpdatedState(onInteraction)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.surface.copy(alpha = railAlpha),
            border = BorderStroke(
                width = if (isAutoScrolling) 1.dp else 0.75.dp,
                color = if (isAutoScrolling) palette.accent.copy(alpha = 0.78f) else palette.border.copy(alpha = 0.9f)
            ),
            shadowElevation = 3.dp,
            modifier = Modifier
                .width(42.dp)
                .testTag("duas_sidebar_speed_rail")
        ) {
            Column(
                modifier = Modifier.padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Play / Pause Auto-Scroll Button (48.dp touch target)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleAutoScroll)
                        .semantics {
                            contentDescription = if (isAutoScrolling) {
                                "إيقاف التمرير التلقائي"
                            } else {
                                "بدء التمرير التلقائي"
                            }
                        }
                        .testTag("duas_sidebar_autoscroll_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isAutoScrolling) palette.accent else palette.accent.copy(alpha = 0.16f),
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isAutoScrolling) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = if (isAutoScrolling) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    palette.accent
                                },
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Vertical Interactive Speed Track (bottom = 0.5x, top = 3.0x)
                val minSpeed = ReadingScopeProgressCalculator.MIN_SCROLL_SPEED
                val maxSpeed = ReadingScopeProgressCalculator.MAX_SCROLL_SPEED
                val normalized = ((activeSpeed - minSpeed) / (maxSpeed - minSpeed)).coerceIn(0f, 1f)
                val animatedNorm by animateFloatAsState(
                    targetValue = normalized,
                    animationSpec = tween(durationMillis = if (isDragging) 0 else 140),
                    label = "duas_speed_track_norm"
                )

                fun yToSpeed(yPx: Float, heightPx: Float): Float {
                    if (heightPx <= 0f) return 1.0f
                    val fracFromBottom = (1f - (yPx / heightPx)).coerceIn(0f, 1f)
                    val raw = minSpeed + fracFromBottom * (maxSpeed - minSpeed)
                    return ((raw * 10f).roundToInt() / 10f).coerceIn(minSpeed, maxSpeed)
                }

                Box(
                    modifier = Modifier
                        .widthIn(min = 48.dp)
                        .height(124.dp)
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val nextSpeed = yToSpeed(offset.y, size.height.toFloat())
                                dragSpeed = nextSpeed
                                latestOnInteraction()
                                latestOnSpeedChange(nextSpeed)
                            }
                        }
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onDragStart = { offset ->
                                    isDragging = true
                                    dragSpeed = yToSpeed(offset.y, size.height.toFloat())
                                    latestOnInteraction()
                                    latestOnSpeedChange(dragSpeed)
                                },
                                onVerticalDrag = { change, _ ->
                                    change.consume()
                                    dragSpeed = yToSpeed(change.position.y, size.height.toFloat())
                                    latestOnSpeedChange(dragSpeed)
                                },
                                onDragEnd = {
                                    isDragging = false
                                    latestOnInteraction()
                                },
                                onDragCancel = {
                                    isDragging = false
                                }
                            )
                        }
                        .semantics {
                            contentDescription = "مؤشر سرعة القراءة التلقائية: $speedLabel $speedBadge"
                        }
                        .testTag("duas_sidebar_speed_slider"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .width(24.dp)
                            .height(114.dp)
                    ) {
                        val centerX = size.width / 2f
                        val trackW = 5.dp.toPx()
                        val trackH = size.height

                        drawRoundRect(
                            color = palette.textSecondary.copy(alpha = 0.24f),
                            topLeft = Offset(centerX - trackW / 2f, 0f),
                            size = Size(trackW, trackH),
                            cornerRadius = CornerRadius(trackW / 2f, trackW / 2f)
                        )

                        listOf(0.7f, 1.0f, 2.0f).forEach { preset ->
                            val pNorm = (preset - minSpeed) / (maxSpeed - minSpeed)
                            val y = trackH * (1f - pNorm)
                            drawCircle(
                                color = palette.textSecondary.copy(alpha = 0.55f),
                                radius = 2.dp.toPx(),
                                center = Offset(centerX, y)
                            )
                        }

                        val thumbY = trackH * (1f - animatedNorm)
                        drawRoundRect(
                            color = palette.accent.copy(alpha = if (isAutoScrolling) 0.95f else 0.65f),
                            topLeft = Offset(centerX - trackW / 2f, thumbY),
                            size = Size(trackW, (trackH - thumbY).coerceAtLeast(trackW)),
                            cornerRadius = CornerRadius(trackW / 2f, trackW / 2f)
                        )

                        drawCircle(
                            color = palette.surface,
                            radius = 7.dp.toPx(),
                            center = Offset(centerX, thumbY)
                        )
                        drawCircle(
                            color = palette.accent,
                            radius = 7.dp.toPx(),
                            center = Offset(centerX, thumbY),
                            style = Stroke(width = 2.2.dp.toPx())
                        )
                    }
                }

                // Speed Numeric Badge + Preset Cycle Tap (48.dp minimum touch target)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            val currentIdx = DUAS_SPEED_PRESETS.indexOfFirst { abs(it - autoScrollSpeed) < 0.15f }
                            val nextPreset = DUAS_SPEED_PRESETS[(currentIdx + 1) % DUAS_SPEED_PRESETS.size]
                            onSpeedChange(nextPreset)
                        }
                        .padding(horizontal = 3.dp, vertical = 2.dp)
                        .testTag("duas_sidebar_speed_badge"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = speedBadge,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.sp
                            ),
                            color = palette.accent,
                            maxLines = 1
                        )
                        Text(
                            text = speedLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.5.sp,
                                lineHeight = 11.sp,
                                letterSpacing = 0.sp
                            ),
                            color = palette.textSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isDragging,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(150))
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.surface.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.65f)),
                shadowElevation = 4.dp
            ) {
                Text(
                    text = "$speedLabel • $speedBadge",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.sp
                    ),
                    color = palette.accent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun DuasProgressSidebar(
    metrics: DuasReadingProgressMetrics,
    palette: ReaderPalette,
    railAlpha: Float,
    onSeekFraction: (Float) -> Unit,
    onInteraction: () -> Unit
) {
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember(metrics.progressFraction) { mutableFloatStateOf(metrics.progressFraction) }
    val activeFraction = if (isDragging) dragFraction else metrics.progressFraction
    val animatedFraction by animateFloatAsState(
        targetValue = activeFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = if (isDragging) 0 else 180),
        label = "duas_progress_fraction"
    )

    val latestOnSeek by rememberUpdatedState(onSeekFraction)
    val latestOnInteraction by rememberUpdatedState(onInteraction)

    val displayedPercent = if (isDragging) {
        (dragFraction * 100f).roundToInt().coerceIn(0, 100)
    } else {
        metrics.percentInt
    }
    val previewIndex = if (isDragging) {
        DuasReadingProgressCalculator.targetIndexForSeek(metrics.totalCount, dragFraction) + 1
    } else {
        metrics.completedCount
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        AnimatedVisibility(
            visible = isDragging,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(150))
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.surface.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.65f)),
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "دعاء ${ArabicTextUtils.toArabicDigits(previewIndex)} / ${ArabicTextUtils.toArabicDigits(metrics.totalCount)} • ${ArabicTextUtils.toArabicDigits(displayedPercent)}٪",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.sp
                        ),
                        color = palette.accent
                    )
                    Text(
                        text = "أفلت للانتقال الفوري",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp),
                        color = palette.textSecondary
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.surface.copy(alpha = railAlpha),
            border = BorderStroke(0.85.dp, palette.border.copy(alpha = 0.92f)),
            shadowElevation = 3.dp,
            modifier = Modifier
                .width(44.dp)
                .testTag("duas_sidebar_progress_rail")
        ) {
            Column(
                modifier = Modifier.padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Header Counter Badge
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = palette.accent.copy(alpha = 0.14f),
                    border = BorderStroke(0.6.dp, palette.accent.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "${ArabicTextUtils.toArabicDigits(previewIndex)}/${ArabicTextUtils.toArabicDigits(metrics.totalCount)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.sp
                        ),
                        color = palette.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp)
                    )
                }

                // Vertical Seekable Progress Track (Top = 0%, Bottom = 100%)
                fun yToFraction(yPx: Float, heightPx: Float): Float {
                    if (heightPx <= 0f) return 0f
                    return (yPx / heightPx).coerceIn(0f, 1f)
                }

                Box(
                    modifier = Modifier
                        .widthIn(min = 48.dp)
                        .height(124.dp)
                        .pointerInput(metrics.totalCount) {
                            detectTapGestures { offset ->
                                val f = yToFraction(offset.y, size.height.toFloat())
                                dragFraction = f
                                latestOnInteraction()
                                latestOnSeek(f)
                            }
                        }
                        .pointerInput(metrics.totalCount) {
                            detectVerticalDragGestures(
                                onDragStart = { offset ->
                                    isDragging = true
                                    dragFraction = yToFraction(offset.y, size.height.toFloat())
                                    latestOnInteraction()
                                },
                                onVerticalDrag = { change, _ ->
                                    change.consume()
                                    dragFraction = yToFraction(change.position.y, size.height.toFloat())
                                },
                                onDragEnd = {
                                    isDragging = false
                                    latestOnSeek(dragFraction)
                                    latestOnInteraction()
                                },
                                onDragCancel = {
                                    isDragging = false
                                }
                            )
                        }
                        .semantics {
                            contentDescription = "نسبة ما تم قراءته: ${ArabicTextUtils.toArabicDigits(displayedPercent)} بالمئة، ${metrics.remainingFormatted}"
                        }
                        .testTag("duas_sidebar_progress_track"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .width(24.dp)
                            .height(114.dp)
                    ) {
                        val centerX = size.width / 2f
                        val trackW = 5.dp.toPx()
                        val trackH = size.height

                        drawRoundRect(
                            color = palette.textSecondary.copy(alpha = 0.24f),
                            topLeft = Offset(centerX - trackW / 2f, 0f),
                            size = Size(trackW, trackH),
                            cornerRadius = CornerRadius(trackW / 2f, trackW / 2f)
                        )

                        val thumbY = trackH * animatedFraction
                        drawRoundRect(
                            color = palette.accent,
                            topLeft = Offset(centerX - trackW / 2f, 0f),
                            size = Size(trackW, thumbY.coerceAtLeast(trackW)),
                            cornerRadius = CornerRadius(trackW / 2f, trackW / 2f)
                        )

                        drawCircle(
                            color = palette.surface,
                            radius = 6.5.dp.toPx(),
                            center = Offset(centerX, thumbY)
                        )
                        drawCircle(
                            color = palette.accent,
                            radius = 6.5.dp.toPx(),
                            center = Offset(centerX, thumbY),
                            style = Stroke(width = 2.2.dp.toPx())
                        )
                    }
                }

                // Completion %, Remaining & ETA Readout
                Column(
                    modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .testTag("duas_sidebar_progress_stats"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "${ArabicTextUtils.toArabicDigits(displayedPercent)}٪",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.sp
                        ),
                        color = palette.accent,
                        maxLines = 1
                    )
                    Text(
                        text = metrics.remainingFormatted,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.sp,
                            lineHeight = 10.sp,
                            letterSpacing = 0.sp
                        ),
                        color = palette.textPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                    Text(
                        text = metrics.etaFormatted,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.sp,
                            lineHeight = 10.sp,
                            letterSpacing = 0.sp
                        ),
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
