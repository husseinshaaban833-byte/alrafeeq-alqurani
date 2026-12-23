package com.example.mindmaps

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.UnfoldLess
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmIvoryText
import com.example.util.ArabicTextUtils

/**
 * Interactive zoomable & pannable thematic mind map canvas.
 * Renders the central Surah node connected by smooth cubic Bezier curves to:
 * Level 1 (Main Axes) -> Level 2 (Sub-topics) -> Level 3 (Passages & Ayah Ranges)
 * -> Level 4/5 (Documented Tafsir Summary + Benefits, shown when tier is DETAILED).
 */
@Composable
fun InteractiveMindMapCanvas(
    map: SurahMindMap,
    tier: MindMapTier,
    expandedNodeIds: Set<String>,
    masteryByPassageId: Map<String, MasteryLevel>,
    onToggleExpand: (String) -> Unit,
    onExpandAll: () -> Unit,
    onCollapseAll: () -> Unit,
    onSelectPassage: (MindMapAxis, MindMapPassage) -> Unit,
    onPlayPassage: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f || isSystemInDarkTheme()
    var scale by remember(map.surahNumber) { mutableFloatStateOf(0.92f) }
    var offset by remember(map.surahNumber) { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clipToBounds()
            .background(
                Brush.radialGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF14352F), Color(0xFF0A1614))
                    } else {
                        listOf(Color(0xFFF3F8F5), Color(0xFFE7F0EC))
                    }
                )
            )
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val nextScale = (scale * zoom).coerceIn(0.55f, 2.2f)
                    scale = nextScale
                    offset = Offset(
                        x = (offset.x + pan.x).coerceIn(-1200f, 1200f),
                        y = (offset.y + pan.y).coerceIn(-900f, 900f)
                    )
                }
            }
            .testTag("mind_map_interactive_canvas")
    ) {
        // Subtle dotted canvas grid
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 42.dp.toPx()
            val dotColor = if (isDark) Color.White.copy(alpha = 0.05f) else Color(0xFF1E4D42).copy(alpha = 0.07f)
            var x = 0f
            while (x < size.width) {
                var y = 0f
                while (y < size.height) {
                    drawCircle(color = dotColor, radius = 1.6f, center = Offset(x, y))
                    y += step
                }
                x += step
            }
        }

        // Transformable Mind Map Diagram
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(vertical = 28.dp, horizontal = 20.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Central Surah Node
                CentralSurahNode(map = map)

                // Bezier Connector Fan from central node to Level 1 Axes
                val axisColors = map.axes.map { it.category.colorForTheme(isDark) }
                Canvas(
                    modifier = Modifier
                        .width((map.axes.size.coerceAtLeast(1) * 260).dp)
                        .height(38.dp)
                ) {
                    val count = axisColors.size
                    if (count == 0) return@Canvas
                    val topCenter = Offset(size.width / 2f, 0f)
                    axisColors.forEachIndexed { idx, col ->
                        val targetX = if (count == 1) {
                            size.width / 2f
                        } else {
                            size.width * (idx + 0.5f) / count
                        }
                        val path = Path().apply {
                            moveTo(topCenter.x, topCenter.y)
                            cubicTo(
                                topCenter.x, size.height * 0.65f,
                                targetX, size.height * 0.35f,
                                targetX, size.height
                            )
                        }
                        drawPath(
                            path = path,
                            color = col.copy(alpha = 0.8f),
                            style = Stroke(width = 4.dp.toPx() * 0.65f, cap = StrokeCap.Round)
                        )
                    }
                }

                // Level 1 Axes Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    map.axes.forEach { axis ->
                        val axisColor = axis.category.colorForTheme(isDark)
                        val isAxisExpanded = axis.id in expandedNodeIds
                        AxisBranchColumn(
                            map = map,
                            axis = axis,
                            axisColor = axisColor,
                            tier = tier,
                            isDark = isDark,
                            isExpanded = isAxisExpanded,
                            expandedNodeIds = expandedNodeIds,
                            masteryByPassageId = masteryByPassageId,
                            onToggleExpand = onToggleExpand,
                            onSelectPassage = { passage -> onSelectPassage(axis, passage) },
                            onPlayPassage = { startAyah -> onPlayPassage(map.surahNumber, startAyah) }
                        )
                    }
                }
            }
        }

        // Accessible Zoom & Expand/Collapse Controls (48.dp touch targets)
        Surface(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { scale = (scale + 0.2f).coerceAtMost(2.2f) },
                    modifier = Modifier.testTag("mind_map_zoom_in")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "تكبير الخريطة", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(
                    onClick = { scale = (scale - 0.2f).coerceAtLeast(0.55f) },
                    modifier = Modifier.testTag("mind_map_zoom_out")
                ) {
                    Icon(Icons.Filled.Remove, contentDescription = "تصغير الخريطة", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(
                    onClick = {
                        scale = 0.92f
                        offset = Offset.Zero
                    },
                    modifier = Modifier.testTag("mind_map_zoom_reset")
                ) {
                    Icon(Icons.Filled.CenterFocusStrong, contentDescription = "إعادة توسيط الخريطة", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onExpandAll, modifier = Modifier.testTag("mind_map_expand_all")) {
                    Icon(Icons.Filled.UnfoldMore, contentDescription = "فتح جميع الفروع", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onCollapseAll, modifier = Modifier.testTag("mind_map_collapse_all")) {
                    Icon(Icons.Filled.UnfoldLess, contentDescription = "إغلاق جميع الفروع", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Zoom percentage badge
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
        ) {
            Text(
                text = "${ArabicTextUtils.toArabicDigits((scale * 100).toInt())}%",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun CentralSurahNode(map: SurahMindMap) {
    Surface(
        modifier = Modifier
            .widthIn(min = 210.dp, max = 300.dp)
            .testTag("mind_map_center_node"),
        shape = RoundedCornerShape(24.dp),
        color = EmeraldDeep,
        shadowElevation = 6.dp,
        border = BorderStroke(1.8.dp, AntiqueGold)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "سورة ${map.arabicName}",
                fontFamily = CalligraphyFontFamily,
                fontSize = 26.sp,
                color = WarmIvoryText
            )
            Text(
                text = "${map.revelationType} • ${ArabicTextUtils.toArabicDigits(map.ayahCount)} آية • ${map.reviewStatus.arabicLabel}",
                style = MaterialTheme.typography.labelMedium,
                color = SoftGold,
                textAlign = TextAlign.Center
            )
            Text(
                text = map.objective,
                style = MaterialTheme.typography.bodySmall,
                color = WarmIvoryText.copy(alpha = 0.88f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AxisBranchColumn(
    map: SurahMindMap,
    axis: MindMapAxis,
    axisColor: Color,
    tier: MindMapTier,
    isDark: Boolean,
    isExpanded: Boolean,
    expandedNodeIds: Set<String>,
    masteryByPassageId: Map<String, MasteryLevel>,
    onToggleExpand: (String) -> Unit,
    onSelectPassage: (MindMapPassage) -> Unit,
    onPlayPassage: (Int) -> Unit
) {
    Column(
        modifier = Modifier.width(248.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Level 1: Main Axis Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggleExpand(axis.id) }
                .testTag("mind_map_axis_${axis.id}"),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 3.dp,
            border = BorderStroke(1.6.dp, axisColor)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = axisColor.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = axis.category.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = axisColor,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = if (isExpanded) "إغلاق المحور" else "فتح المحور",
                        tint = axisColor
                    )
                }
                Text(
                    text = axis.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "المصدر: ${axis.tafsirSource}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Level 2 -> 3 -> 4/5 Children
        AnimatedVisibility(visible = isExpanded) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                axis.subTopics.forEach { sub ->
                    val subColor = sub.category.colorForTheme(isDark)
                    val isSubExpanded = sub.id in expandedNodeIds
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleExpand(sub.id) },
                        shape = RoundedCornerShape(14.dp),
                        color = subColor.copy(alpha = if (isDark) 0.16f else 0.09f),
                        border = BorderStroke(1.dp, subColor.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = sub.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = if (isSubExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = if (isSubExpanded) "إغلاق الموضوع الفرعي" else "فتح الموضوع الفرعي",
                                    tint = subColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            AnimatedVisibility(visible = isSubExpanded) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    sub.passages.forEach { passage ->
                                        PassageNodeCard(
                                            passage = passage,
                                            accentColor = passage.category.colorForTheme(isDark),
                                            showDetailedLevels = tier == MindMapTier.DETAILED,
                                            mastery = masteryByPassageId[passage.id] ?: MasteryLevel.UNRATED,
                                            onClick = { onSelectPassage(passage) },
                                            onPlay = { onPlayPassage(passage.startAyah) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PassageNodeCard(
    passage: MindMapPassage,
    accentColor: Color,
    showDetailedLevels: Boolean,
    mastery: MasteryLevel,
    onClick: () -> Unit,
    onPlay: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("mind_map_passage_${passage.id}"),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.9.dp, accentColor.copy(alpha = 0.55f))
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = accentColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "الآيات ${ArabicTextUtils.toArabicDigits(passage.startAyah)}" +
                            if (passage.endAyah > passage.startAyah) "–${ArabicTextUtils.toArabicDigits(passage.endAyah)}" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                IconButton(
                    onClick = onPlay,
                    modifier = Modifier.testTag("mind_map_play_${passage.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "استماع للمقطع",
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                text = passage.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (showDetailedLevels) {
                // Level 4: Documented Tafsir Summary
                Text(
                    text = passage.tafsirSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                // Level 5: Guidance & Benefits preview
                if (passage.benefits.isNotEmpty()) {
                    Text(
                        text = "هداية: ${passage.benefits.first()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (mastery != MasteryLevel.UNRATED) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(masteryBadgeColor(mastery))
                    )
                    Text(
                        text = mastery.arabicLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = masteryBadgeColor(mastery)
                    )
                }
            }
        }
    }
}

/**
 * Clean vertical hierarchical tree view alternative for easy reading on small phones
 * or when browsing alongside live ayahs in split view.
 */
@Composable
fun MindMapOutlineTreeView(
    map: SurahMindMap,
    tier: MindMapTier,
    expandedNodeIds: Set<String>,
    masteryByPassageId: Map<String, MasteryLevel>,
    onToggleExpand: (String) -> Unit,
    onSelectPassage: (MindMapAxis, MindMapPassage) -> Unit,
    onPlayPassage: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f || isSystemInDarkTheme()
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        map.axes.forEach { axis ->
            val axisColor = axis.category.colorForTheme(isDark)
            val isAxisExpanded = axis.id in expandedNodeIds
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, axisColor.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleExpand(axis.id) },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(axisColor)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(axis.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${axis.category.arabicLabel} • ${axis.tafsirSource}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (isAxisExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = if (isAxisExpanded) "إغلاق المحور" else "فتح المحور",
                            tint = axisColor
                        )
                    }

                    AnimatedVisibility(visible = isAxisExpanded) {
                        Column(
                            modifier = Modifier.padding(start = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            axis.subTopics.forEach { sub ->
                                Text(
                                    text = "▸ ${sub.title}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = sub.category.colorForTheme(isDark),
                                    fontWeight = FontWeight.SemiBold
                                )
                                sub.passages.forEach { passage ->
                                    PassageNodeCard(
                                        passage = passage,
                                        accentColor = passage.category.colorForTheme(isDark),
                                        showDetailedLevels = tier == MindMapTier.DETAILED,
                                        mastery = masteryByPassageId[passage.id] ?: MasteryLevel.UNRATED,
                                        onClick = { onSelectPassage(axis, passage) },
                                        onPlay = { onPlayPassage(map.surahNumber, passage.startAyah) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun masteryBadgeColor(level: MasteryLevel): Color = when (level) {
    MasteryLevel.MASTERED -> Color(0xFF2E7D32)
    MasteryLevel.AVERAGE -> Color(0xFFB8860B)
    MasteryLevel.NEEDS_REVIEW -> Color(0xFFC62828)
    MasteryLevel.UNRATED -> Color(0xFF607D8B)
}
