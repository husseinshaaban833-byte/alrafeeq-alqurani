package com.example.virtues

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.ReaderPalette
import com.example.util.ArabicTextUtils
import kotlin.math.cos
import kotlin.math.sin

@Immutable
data class VirtuesPalette(
    val background: Color,
    val card: Color,
    val cardBorder: Color,
    val primaryGreen: Color,
    val gold: Color,
    val softGoldBg: Color,
    val softGreenBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val isDark: Boolean
)

@Composable
fun rememberVirtuesPalette(): VirtuesPalette {
    val isDark = LocalAppSettings.current.isDarkMode
    return remember(isDark) {
        if (isDark) {
            VirtuesPalette(
                background = Color(0xFF121212),
                card = Color(0xFF1E1E1E),
                cardBorder = Color(0xFF2D3732),
                primaryGreen = Color(0xFF4CAF50),
                gold = Color(0xFFE7C873),
                softGoldBg = Color(0x26E7C873),
                softGreenBg = Color(0x264CAF50),
                textPrimary = Color(0xFFF3EFE6),
                textSecondary = Color(0xFFA7B3AC),
                isDark = true
            )
        } else {
            VirtuesPalette(
                background = Color(0xFFF8F9FA),
                card = Color(0xFFFFFFFF),
                cardBorder = Color(0xFFE0E7E3),
                primaryGreen = Color(0xFF0B8457),
                gold = Color(0xFFC9A227),
                softGoldBg = Color(0x1AC9A227),
                softGreenBg = Color(0x160B8457),
                textPrimary = Color(0xFF13221C),
                textSecondary = Color(0xFF55675F),
                isDark = false
            )
        }
    }
}

fun VirtuesPalette.toSidebarReaderPalette(): ReaderPalette = ReaderPalette(
    background = background,
    surface = card,
    textPrimary = textPrimary,
    textSecondary = textSecondary,
    accent = primaryGreen,
    highlightAyahBg = softGreenBg,
    border = cardBorder,
    isDark = isDark
)

fun VirtueQuickSection.iconVector(): ImageVector = when (this) {
    VirtueQuickSection.SURAHS -> Icons.AutoMirrored.Filled.MenuBook
    VirtueQuickSection.AYAHS -> Icons.Filled.Star
    VirtueQuickSection.JUMUAH -> Icons.Filled.CalendarMonth
    VirtueQuickSection.BEFORE_SLEEP -> Icons.Filled.Bedtime
    VirtueQuickSection.DAILY -> Icons.Filled.WbSunny
    VirtueQuickSection.PROTECTION -> Icons.Filled.Shield
    VirtueQuickSection.TRANQUILITY -> Icons.Filled.Favorite
    VirtueQuickSection.PRAYER -> Icons.Filled.Mosque
    VirtueQuickSection.GENERAL -> Icons.Filled.AutoStories
}

fun Modifier.islamicGeometricPattern(lineColor: Color): Modifier = drawBehind {
    val step = 64.dp.toPx()
    val r = step * 0.36f
    var y = step / 2f
    while (y < size.height + step) {
        var x = step / 2f
        while (x < size.width + step) {
            val path = Path()
            for (i in 0 until 8) {
                val angle = (i * 45.0) * Math.PI / 180.0
                val rad = if (i % 2 == 0) r else r * 0.56f
                val px = x + (rad * cos(angle)).toFloat()
                val py = y + (rad * sin(angle)).toFloat()
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            drawPath(path = path, color = lineColor, style = Stroke(width = 1.dp.toPx()))
            drawCircle(
                color = lineColor,
                radius = r * 0.18f,
                center = Offset(x, y),
                style = Stroke(width = 0.8.dp.toPx())
            )
            x += step
        }
        y += step
    }
}

@Composable
fun VirtueEntranceContainer(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(animationSpec = tween(durationMillis = 240)) +
            slideInVertically(
                animationSpec = tween(durationMillis = 260),
                initialOffsetY = { it / 16 }
            )
    ) {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VirtueSummaryCard(
    item: VirtueItem,
    palette: VirtuesPalette,
    onOpenDetail: () -> Unit,
    onSwipeFavorite: () -> Unit,
    onSwipeShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "card_press_scale"
    )

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.EndToStart -> onSwipeFavorite()
                SwipeToDismissBoxValue.StartToEnd -> onSwipeShare()
                SwipeToDismissBoxValue.Settled -> Unit
            }
            false
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier.scale(scale),
        backgroundContent = {
            val dir = dismissState.dismissDirection
            val bgColor = when (dir) {
                SwipeToDismissBoxValue.EndToStart -> palette.softGreenBg
                SwipeToDismissBoxValue.StartToEnd -> palette.softGoldBg
                SwipeToDismissBoxValue.Settled -> Color.Transparent
            }
            val align = if (dir == SwipeToDismissBoxValue.EndToStart) Alignment.CenterStart else Alignment.CenterEnd
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(bgColor)
                    .padding(horizontal = 20.dp),
                contentAlignment = align
            ) {
                if (dir == SwipeToDismissBoxValue.EndToStart) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Favorite, contentDescription = null, tint = palette.primaryGreen)
                        Text("إضافة للمفضلة", color = palette.primaryGreen, fontWeight = FontWeight.Bold)
                    }
                } else if (dir == SwipeToDismissBoxValue.StartToEnd) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, tint = palette.gold)
                        Text("مشاركة الفضيلة", color = palette.gold, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = interactionSource,
                    indication = androidx.compose.material3.ripple(),
                    onClick = onOpenDetail
                )
                .testTag("virtue_card_${item.id}"),
            shape = RoundedCornerShape(18.dp),
            color = palette.card,
            border = BorderStroke(1.dp, palette.cardBorder),
            tonalElevation = 1.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = palette.softGoldBg,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = palette.gold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (item.surah.isNotBlank()) {
                            val surahLabel = if (item.ayah.isNotBlank()) {
                                "سورة ${item.surah} • الآية ${ArabicTextUtils.convertDigitsToArabicIndic(item.ayah)}"
                            } else {
                                "سورة ${item.surah}"
                            }
                            Text(
                                text = surahLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.primaryGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    IconButton(
                        onClick = onSwipeFavorite,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("virtue_fav_btn_${item.id}")
                    ) {
                        Icon(
                            imageVector = if (item.favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = if (item.favorite) "إزالة من المفضلة" else "إضافة للمفضلة",
                            tint = if (item.favorite) Color(0xFFD64550) else palette.textSecondary
                        )
                    }
                }

                Text(
                    text = item.summaryText,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp,
                    color = palette.textSecondary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VirtueBadgePill(
                            text = item.evidenceType,
                            bgColor = palette.softGreenBg,
                            contentColor = palette.primaryGreen
                        )
                        VirtueBadgePill(
                            text = item.category,
                            bgColor = palette.softGoldBg,
                            contentColor = palette.gold
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    FilledTonalButton(
                        onClick = onOpenDetail,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.heightIn(min = 38.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = palette.softGreenBg,
                            contentColor = palette.primaryGreen
                        )
                    ) {
                        Text(
                            text = "عرض التفاصيل",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VirtueBadgePill(
    text: String,
    bgColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = bgColor
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun VirtuesSkeletonCards(palette: VirtuesPalette) {
    val transition = rememberInfiniteTransition(label = "skeleton_shimmer")
    val alpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(750),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skeleton_alpha"
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(4) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp),
                shape = RoundedCornerShape(18.dp),
                color = palette.card,
                border = BorderStroke(1.dp, palette.cardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.textSecondary.copy(alpha = alpha))
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(20.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(palette.textSecondary.copy(alpha = alpha))
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(palette.textSecondary.copy(alpha = alpha * 0.7f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.65f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(palette.textSecondary.copy(alpha = alpha * 0.7f))
                    )
                }
            }
        }
    }
}

@Composable
fun VirtuesEmptyStateCard(
    icon: ImageVector = Icons.Filled.SearchOff,
    title: String,
    subtitle: String,
    palette: VirtuesPalette,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = palette.card,
        border = BorderStroke(1.dp, palette.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = palette.softGoldBg,
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = palette.gold,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}
