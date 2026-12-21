package com.example.mushafs.lazuli569

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.ScreenLockPortrait
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.StayCurrentLandscape
import androidx.compose.material.icons.filled.StayCurrentPortrait
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.mushafs.core.MushafOrientationMode
import com.example.mushafs.core.MushafPageLayoutMode
import com.example.mushafs.core.MushafSpread
import com.example.mushafs.core.MushafSpreadLayoutHelper
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.SoftGold
import com.example.util.ArabicTextUtils

/**
 * Compact horizontal control strip for orientation, single/two-page spread,
 * full screen, cinematic mode, zoom reset, and display preferences.
 * Every control enforces >= 48.dp touch target for accessibility.
 */
@Composable
fun MushafDisplayToolbarStrip(
    isLandscape: Boolean,
    orientationMode: MushafOrientationMode,
    effectiveTwoPageSpread: Boolean,
    preferredLayoutMode: MushafPageLayoutMode,
    isFullScreen: Boolean,
    isCinematicMode: Boolean,
    zoomScale: Float,
    canShowTwoPageHere: Boolean,
    onToggleOrientation: () -> Unit,
    onToggleSpreadLayout: () -> Unit,
    onToggleFullScreen: () -> Unit,
    onToggleCinematicMode: () -> Unit,
    onResetZoom: () -> Unit,
    onOpenDisplaySettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color(0xFF0B2344),
        border = BorderStroke(0.5.dp, AntiqueGold.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DisplayActionChip(
                icon = if (isLandscape) Icons.Filled.StayCurrentPortrait else Icons.Filled.StayCurrentLandscape,
                label = if (isLandscape) "رأسي" else "أفقي",
                description = if (isLandscape) "التبديل إلى الوضع الرأسي" else "التبديل إلى الوضع الأفقي",
                selected = orientationMode != MushafOrientationMode.AUTO,
                testTag = "lazuli569_orientation_toggle_btn",
                onClick = onToggleOrientation
            )

            DisplayActionChip(
                icon = if (effectiveTwoPageSpread || preferredLayoutMode == MushafPageLayoutMode.TWO_PAGE_SPREAD) {
                    Icons.AutoMirrored.Filled.MenuBook
                } else {
                    Icons.Outlined.Description
                },
                label = if (preferredLayoutMode == MushafPageLayoutMode.TWO_PAGE_SPREAD) "صفحتان" else "صفحة",
                description = if (preferredLayoutMode == MushafPageLayoutMode.TWO_PAGE_SPREAD) {
                    "التبديل إلى صفحة واحدة"
                } else {
                    if (canShowTwoPageHere) "التبديل إلى صفحتين متقابلتين" else "تفعيل وضع الصفحتين للوضع الأفقي أو الشاشات الواسعة"
                },
                selected = effectiveTwoPageSpread,
                testTag = "lazuli569_spread_toggle_btn",
                onClick = onToggleSpreadLayout
            )

            DisplayActionChip(
                icon = if (isFullScreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                label = if (isFullScreen) "خروج" else "ملء الشاشة",
                description = if (isFullScreen) "الخروج من وضع ملء الشاشة" else "تفعيل وضع ملء الشاشة",
                selected = isFullScreen,
                testTag = "lazuli569_fullscreen_btn",
                onClick = onToggleFullScreen
            )

            DisplayActionChip(
                icon = Icons.Filled.AutoAwesome,
                label = "سينمائي",
                description = if (isCinematicMode) "إيقاف وضع القراءة السينمائي" else "تفعيل وضع القراءة السينمائي",
                selected = isCinematicMode,
                highlightGold = isCinematicMode,
                testTag = "lazuli569_cinematic_btn",
                onClick = onToggleCinematicMode
            )

            if (zoomScale > 1.03f) {
                DisplayActionChip(
                    icon = Icons.Filled.RestartAlt,
                    label = "${(zoomScale * 100).toInt()}%",
                    description = "إعادة ضبط التكبير",
                    selected = true,
                    testTag = "lazuli569_reset_zoom_btn",
                    onClick = onResetZoom
                )
            }

            DisplayActionChip(
                icon = Icons.Filled.Tune,
                label = "العرض",
                description = "إعدادات العرض والاتجاه",
                selected = false,
                testTag = "lazuli569_display_settings_btn",
                onClick = onOpenDisplaySettings
            )
        }
    }
}

@Composable
private fun DisplayActionChip(
    icon: ImageVector,
    label: String,
    description: String,
    selected: Boolean,
    testTag: String,
    highlightGold: Boolean = false,
    onClick: () -> Unit
) {
    val bgColor = when {
        highlightGold -> AntiqueGold
        selected -> Color(0xFF1A4F91)
        else -> Color(0xFF12305A)
    }
    val fgColor = when {
        highlightGold -> DarkGoldText
        selected -> SoftGold
        else -> Color.White.copy(alpha = 0.92f)
    }
    val borderColor = when {
        highlightGold -> AntiqueGold
        selected -> SoftGold.copy(alpha = 0.72f)
        else -> AntiqueGold.copy(alpha = 0.30f)
    }

    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .semantics { contentDescription = description }
            .testTag(testTag),
        color = Color.Transparent
    ) {
        Box(contentAlignment = Alignment.Center) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = bgColor,
                border = BorderStroke(0.8.dp, borderColor)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = fgColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = fgColor,
                        fontWeight = if (selected || highlightGold) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Minimal floating controls revealed on single tap in Full Screen or Cinematic modes.
 */
@Composable
fun MushafFullScreenFloatingControls(
    visible: Boolean,
    pageLabel: String,
    isLandscape: Boolean,
    effectiveTwoPageSpread: Boolean,
    isCinematicMode: Boolean,
    zoomScale: Float,
    onExitFullScreen: () -> Unit,
    onToggleOrientation: () -> Unit,
    onToggleSpreadLayout: () -> Unit,
    onToggleCinematicMode: () -> Unit,
    onResetZoom: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { -it / 2 },
        exit = fadeOut() + slideOutVertically { -it / 2 },
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF0D2B52).copy(alpha = 0.92f),
            border = BorderStroke(0.9.dp, AntiqueGold.copy(alpha = 0.65f)),
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DisplayActionChip(
                    icon = Icons.Filled.FullscreenExit,
                    label = "خروج من ملء الشاشة",
                    description = "الخروج من وضع ملء الشاشة وإظهار الواجهة",
                    selected = true,
                    highlightGold = true,
                    testTag = "lazuli569_exit_fullscreen_btn",
                    onClick = onExitFullScreen
                )

                Text(
                    text = pageLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = SoftGold,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )

                DisplayActionChip(
                    icon = if (isLandscape) Icons.Filled.StayCurrentPortrait else Icons.Filled.StayCurrentLandscape,
                    label = if (isLandscape) "رأسي" else "أفقي",
                    description = "تبديل اتجاه الشاشة",
                    selected = false,
                    testTag = "lazuli569_fs_orientation_btn",
                    onClick = onToggleOrientation
                )

                DisplayActionChip(
                    icon = if (effectiveTwoPageSpread) Icons.Outlined.Description else Icons.AutoMirrored.Filled.MenuBook,
                    label = if (effectiveTwoPageSpread) "صفحة" else "صفحتان",
                    description = "التبديل بين صفحة واحدة وصفحتين متقابلتين",
                    selected = effectiveTwoPageSpread,
                    testTag = "lazuli569_fs_spread_btn",
                    onClick = onToggleSpreadLayout
                )

                DisplayActionChip(
                    icon = Icons.Filled.AutoAwesome,
                    label = if (isCinematicMode) "إنهاء السينمائي" else "سينمائي",
                    description = "التبديل لوضع القراءة السينمائي",
                    selected = isCinematicMode,
                    testTag = "lazuli569_fs_cinematic_btn",
                    onClick = onToggleCinematicMode
                )

                if (zoomScale > 1.03f) {
                    DisplayActionChip(
                        icon = Icons.Filled.RestartAlt,
                        label = "إعادة التكبير",
                        description = "إعادة ضبط التكبير",
                        selected = true,
                        testTag = "lazuli569_fs_reset_zoom_btn",
                        onClick = onResetZoom
                    )
                }
            }
        }
    }
}

/**
 * Modal sheet for smart screen orientation, landscape reading layout,
 * full screen mode, and cinematic reading mode.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MushafDisplaySettingsSheet(
    orientationMode: MushafOrientationMode,
    layoutMode: MushafPageLayoutMode,
    isFullScreen: Boolean,
    isCinematicMode: Boolean,
    onOrientationModeChange: (MushafOrientationMode) -> Unit,
    onLayoutModeChange: (MushafPageLayoutMode) -> Unit,
    onFullScreenChange: (Boolean) -> Unit,
    onCinematicModeChange: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "إعدادات عرض المصحف",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )

            // Orientation Selector
            Text(
                text = "اتجاه الشاشة",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MushafOrientationMode.entries.forEach { mode ->
                    val selected = mode == orientationMode
                    val icon = when (mode) {
                        MushafOrientationMode.AUTO -> Icons.Filled.ScreenRotation
                        MushafOrientationMode.PORTRAIT -> Icons.Filled.ScreenLockPortrait
                        MushafOrientationMode.LANDSCAPE -> Icons.Filled.StayCurrentLandscape
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOrientationModeChange(mode) }
                            .testTag("lazuli569_orientation_opt_${mode.raw}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 0.7.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = mode.arabicLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            Text(
                text = "يُستعاد اتجاه التطبيق الأصلي تلقائياً عند مغادرة المصحف.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            // Landscape Layout Selector
            Text(
                text = "تخطيط العرض في الوضع الأفقي والشاشات الواسعة",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MushafPageLayoutMode.entries.forEach { mode ->
                    val selected = mode == layoutMode
                    val icon = if (mode == MushafPageLayoutMode.SINGLE_PAGE) {
                        Icons.Outlined.Description
                    } else {
                        Icons.AutoMirrored.Filled.MenuBook
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onLayoutModeChange(mode) }
                            .testTag("lazuli569_layout_opt_${mode.raw}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 0.7.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = mode.arabicLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            Text(
                text = "ترتيب الصفحات المتقابلة يلتزم بالمصحف العربي (الصفحة اليمنى ثم اليسرى من اليمين إلى اليسار).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            // Full Screen Switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onFullScreenChange(!isFullScreen) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "وضع ملء الشاشة",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "إخفاء شريط الحالة وأزرار التنقل وأشرطة التطبيق مع إمكانية إظهارها بلمسة واحدة.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = isFullScreen,
                    onCheckedChange = onFullScreenChange,
                    modifier = Modifier.testTag("lazuli569_settings_fullscreen_switch"),
                    colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary)
                )
            }

            // Cinematic Mode Switch
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onCinematicModeChange(!isCinematicMode) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "وضع القراءة السينمائي",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "تفعيل الوضع الأفقي وملء الشاشة وإخفاء الأشرطة مع عرض صفحتين متقابلتين تلقائياً عند توفر العرض الكافي.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = isCinematicMode,
                    onCheckedChange = onCinematicModeChange,
                    modifier = Modifier.testTag("lazuli569_settings_cinematic_switch"),
                    colors = SwitchDefaults.colors(checkedTrackColor = AntiqueGold)
                )
            }
        }
    }
}

/**
 * Renders a single PDF Mushaf page preserving exact aspect ratio with matching dark background.
 */
@Composable
fun PdfPageCard(
    pageNumber: Int,
    pdfRenderer: Lazuli569PdfRenderer,
    zoomScale: Float,
    panOffset: Offset,
    onDoubleTapZoom: () -> Unit,
    onSingleTap: () -> Unit,
    onTransform: (zoomChange: Float, panChange: Offset, contentWidthPx: Float, contentHeightPx: Float) -> Unit,
    horizontalPadding: Dp = 6.dp,
    verticalPadding: Dp = 4.dp
) {
    val density = LocalDensity.current
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = horizontalPadding, vertical = verticalPadding)
            .testTag("lazuli569_page_container_$pageNumber"),
        contentAlignment = Alignment.Center
    ) {
        val targetWidthPx = remember(maxWidth, density.density) {
            (maxWidth.value * density.density * 1.1f).toInt().coerceIn(720, 1800)
        }
        val bitmap by produceState<Bitmap?>(initialValue = null, pageNumber, targetWidthPx) {
            value = pdfRenderer.renderPage(pageNumber, targetWidthPx)
        }

        val cachedAspect = pdfRenderer.getCachedAspectRatio(pageNumber)
        val aspect = bitmap?.let {
            it.width.toFloat() / it.height.coerceAtLeast(1).toFloat()
        } ?: cachedAspect ?: MushafSpreadLayoutHelper.DEFAULT_PAGE_ASPECT_RATIO

        val availWidthDp = (maxWidth - horizontalPadding * 2).coerceAtLeast(100.dp)
        val availHeightDp = (maxHeight - verticalPadding * 2).coerceAtLeast(100.dp)
        val fitted = MushafSpreadLayoutHelper.computeAspectFitSize(
            availableWidth = availWidthDp.value,
            availableHeight = availHeightDp.value,
            contentAspect = aspect
        )
        val fittedWidth = fitted.width.dp
        val fittedHeight = fitted.height.dp
        val contentWidthPx = with(density) { fittedWidth.toPx() }
        val contentHeightPx = with(density) { fittedHeight.toPx() }

        val frameModifier = Modifier
            .size(width = fittedWidth, height = fittedHeight)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White)
            .pointerInput(pageNumber, contentWidthPx, contentHeightPx) {
                detectTapGestures(
                    onDoubleTap = { onDoubleTapZoom() },
                    onTap = { onSingleTap() }
                )
            }
            .then(
                if (zoomScale > 1.02f) {
                    Modifier.pointerInput(pageNumber, contentWidthPx, contentHeightPx) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            onTransform(zoom, pan, contentWidthPx, contentHeightPx)
                        }
                    }
                } else {
                    Modifier
                }
            )
            .graphicsLayer {
                scaleX = zoomScale
                scaleY = zoomScale
                translationX = panOffset.x
                translationY = panOffset.y
            }

        Surface(
            modifier = frameModifier,
            shape = RoundedCornerShape(8.dp),
            color = Color.White,
            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f)),
            shadowElevation = 4.dp
        ) {
            PdfPageBitmapContent(pageNumber = pageNumber, bitmap = bitmap)
        }
    }
}

/**
 * Renders two facing Mushaf pages side-by-side mimicking an open Arabic paper Mushaf.
 * Layout direction is strictly RTL: rightPage appears on the RIGHT, leftPage on the LEFT.
 */
@Composable
fun MushafTwoPageSpreadCard(
    spread: MushafSpread,
    pdfRenderer: Lazuli569PdfRenderer,
    zoomScale: Float,
    panOffset: Offset,
    onDoubleTapZoom: () -> Unit,
    onSingleTap: () -> Unit,
    onTransform: (zoomChange: Float, panChange: Offset, contentWidthPx: Float, contentHeightPx: Float) -> Unit
) {
    val density = LocalDensity.current
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07111F))
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .testTag("lazuli569_spread_container_${spread.rightPage}_${spread.leftPage ?: 0}"),
        contentAlignment = Alignment.Center
    ) {
        val spineGapDp = if (spread.leftPage != null) 4.dp else 0.dp
        val availWidthDp = (maxWidth - 12.dp).coerceAtLeast(160.dp)
        val availHeightDp = (maxHeight - 8.dp).coerceAtLeast(120.dp)

        val perPageWidthPx = remember(availWidthDp, density.density, spread.leftPage) {
            val divisor = if (spread.leftPage != null) 2f else 1f
            ((availWidthDp.value / divisor) * density.density * 1.1f).toInt().coerceIn(720, 1440)
        }

        val rightBitmap by produceState<Bitmap?>(initialValue = null, spread.rightPage, perPageWidthPx) {
            value = pdfRenderer.renderPage(spread.rightPage, perPageWidthPx)
        }
        val leftBitmap by produceState<Bitmap?>(initialValue = null, spread.leftPage, perPageWidthPx) {
            value = spread.leftPage?.let { pdfRenderer.renderPage(it, perPageWidthPx) }
        }

        val rightAspect = rightBitmap?.let {
            it.width.toFloat() / it.height.coerceAtLeast(1).toFloat()
        } ?: pdfRenderer.getCachedAspectRatio(spread.rightPage) ?: MushafSpreadLayoutHelper.DEFAULT_PAGE_ASPECT_RATIO

        val leftAspect = spread.leftPage?.let { leftNum ->
            leftBitmap?.let {
                it.width.toFloat() / it.height.coerceAtLeast(1).toFloat()
            } ?: pdfRenderer.getCachedAspectRatio(leftNum) ?: MushafSpreadLayoutHelper.DEFAULT_PAGE_ASPECT_RATIO
        }

        val fit = MushafSpreadLayoutHelper.computeSpreadFitSizes(
            availableWidth = availWidthDp.value,
            availableHeight = availHeightDp.value,
            spineGap = spineGapDp.value,
            rightAspect = rightAspect,
            leftAspect = leftAspect
        )

        val totalWidthDp = fit.right.width.dp + (fit.left?.width?.dp ?: 0.dp) + spineGapDp
        val totalHeightDp = maxOf(fit.right.height, fit.left?.height ?: 0f).dp
        val contentWidthPx = with(density) { totalWidthDp.toPx() }
        val contentHeightPx = with(density) { totalHeightDp.toPx() }

        Box(
            modifier = Modifier
                .size(width = totalWidthDp, height = totalHeightDp)
                .pointerInput(spread.rightPage, contentWidthPx, contentHeightPx) {
                    detectTapGestures(
                        onDoubleTap = { onDoubleTapZoom() },
                        onTap = { onSingleTap() }
                    )
                }
                .then(
                    if (zoomScale > 1.02f) {
                        Modifier.pointerInput(spread.rightPage, contentWidthPx, contentHeightPx) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                onTransform(zoom, pan, contentWidthPx, contentHeightPx)
                            }
                        }
                    } else {
                        Modifier
                    }
                )
                .graphicsLayer {
                    scaleX = zoomScale
                    scaleY = zoomScale
                    translationX = panOffset.x
                    translationY = panOffset.y
                },
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    // Right page (smaller page number — read first in Arabic RTL)
                    Surface(
                        modifier = Modifier
                            .size(width = fit.right.width.dp, height = fit.right.height.dp)
                            .testTag("lazuli569_spread_right_page_${spread.rightPage}"),
                        shape = if (spread.leftPage != null) {
                            RoundedCornerShape(topStart = 2.dp, bottomStart = 2.dp, topEnd = 8.dp, bottomEnd = 8.dp)
                        } else {
                            RoundedCornerShape(8.dp)
                        },
                        color = Color.White,
                        border = BorderStroke(0.9.dp, AntiqueGold.copy(alpha = 0.55f)),
                        shadowElevation = 6.dp
                    ) {
                        Box(Modifier.fillMaxSize()) {
                            PdfPageBitmapContent(pageNumber = spread.rightPage, bitmap = rightBitmap)
                            if (spread.leftPage != null) {
                                // Subtle gutter shadow along center spine edge (CenterEnd in RTL = left edge of right page)
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .width(12.dp)
                                        .fillMaxHeight()
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(Color.Black.copy(alpha = 0.14f), Color.Transparent)
                                            )
                                        )
                                )
                            }
                        }
                    }

                    if (spread.leftPage != null && fit.left != null) {
                        // Subtle gold spine separator simulating a bound paper Mushaf
                        Box(
                            modifier = Modifier
                                .width(spineGapDp)
                                .fillMaxHeight()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFF0A1B33),
                                            AntiqueGold.copy(alpha = 0.55f),
                                            Color(0xFF0A1B33)
                                        )
                                    )
                                )
                        )

                        // Left page (higher page number — read second in Arabic RTL)
                        Surface(
                            modifier = Modifier
                                .size(width = fit.left.width.dp, height = fit.left.height.dp)
                                .testTag("lazuli569_spread_left_page_${spread.leftPage}"),
                            shape = RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp, topEnd = 2.dp, bottomEnd = 2.dp),
                            color = Color.White,
                            border = BorderStroke(0.9.dp, AntiqueGold.copy(alpha = 0.55f)),
                            shadowElevation = 6.dp
                        ) {
                            Box(Modifier.fillMaxSize()) {
                                PdfPageBitmapContent(pageNumber = spread.leftPage, bitmap = leftBitmap)
                                // Subtle gutter shadow along center spine edge (CenterStart in RTL = right edge of left page)
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .width(12.dp)
                                        .fillMaxHeight()
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.14f))
                                            )
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PdfPageBitmapContent(
    pageNumber: Int,
    bitmap: Bitmap?
) {
    if (bitmap != null && !bitmap.isRecycled) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "صفحة المصحف الشريف رقم $pageNumber",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    } else {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CircularProgressIndicator(color = Color(0xFF1D4ED8))
                Text(
                    text = "جاري عرض الصفحة ${ArabicTextUtils.toArabicDigits(pageNumber)}...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF1E293B)
                )
            }
        }
    }
}
