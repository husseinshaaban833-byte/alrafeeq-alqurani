package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.IslamicFrameStyle
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.LazuliBlue
import com.example.ui.theme.LazuliSoft
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ReaderPalette
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmIvoryText
import com.example.util.ArabicTextUtils
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws an intricate subtle Islamic 8-pointed star geometric pattern
 * matching the luxury card aesthetic from the reference designs.
 */
@Composable
fun IslamicGeometricBackground(
    modifier: Modifier = Modifier,
    lineColor: Color = AntiqueGold,
    lineAlpha: Float = 0.08f
) {
    Canvas(modifier = modifier) {
        val step = 64.dp.toPx()
        val stroke = 1.dp.toPx()
        val cols = (size.width / step).toInt() + 2
        val rows = (size.height / step).toInt() + 2
        val color = lineColor.copy(alpha = lineAlpha)

        for (r in 0..rows) {
            for (c in 0..cols) {
                val cx = c * step
                val cy = r * step
                val half = step * 0.34f
                drawRect(
                    color = color,
                    topLeft = Offset(cx - half, cy - half),
                    size = Size(half * 2, half * 2),
                    style = Stroke(width = stroke)
                )
                rotate(45f, pivot = Offset(cx, cy)) {
                    drawRect(
                        color = color,
                        topLeft = Offset(cx - half, cy - half),
                        size = Size(half * 2, half * 2),
                        style = Stroke(width = stroke)
                    )
                }
            }
        }
    }
}

@Composable
fun LuxuryHeroGradientCard(
    modifier: Modifier = Modifier,
    showBackgroundPattern: Boolean = com.example.ui.theme.LocalAppSettings.current.showDecorativeBg,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(EmeraldGlow, EmeraldDeep, Color(0xFF0C201D)),
                    center = Offset(750f, 80f),
                    radius = 950f
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        AntiqueGold.copy(alpha = 0.55f),
                        AntiqueGold.copy(alpha = 0.14f)
                    )
                ),
                shape = RoundedCornerShape(22.dp)
            )
    ) {
        if (showBackgroundPattern) {
            IslamicGeometricBackground(
                modifier = Modifier.matchParentSize(),
                lineAlpha = 0.055f
            )
        }
        content()
    }
}

@Composable
fun GoldCircularProgressRing(
    progressPercent: Int,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    label: String = "إنجاز"
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (progressPercent.coerceIn(0, 100) / 100f) * 360f,
        animationSpec = tween(durationMillis = 700),
        label = "khatmah_ring"
    )
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 6.dp.toPx()
            drawArc(
                color = AntiqueGold.copy(alpha = 0.18f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(AntiqueGold, SoftGold, AntiqueGold)),
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = WarmIvoryText.copy(alpha = 0.78f)
            )
            Text(
                text = "${progressPercent}%",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = SoftGold
            )
        }
    }
}

@Composable
fun IslamicOrnamentalFrame(
    frameStyle: IslamicFrameStyle,
    palette: ReaderPalette,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
    containerColor: Color = palette.surface,
    showBackgroundPattern: Boolean = com.example.ui.theme.LocalAppSettings.current.showDecorativeBg,
    content: @Composable () -> Unit
) {
    val accent = palette.accent
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(containerColor)
    ) {
        if (showBackgroundPattern && (frameStyle == IslamicFrameStyle.GILDED_ANDALUSIAN || frameStyle == IslamicFrameStyle.MADINAH_MUSHAF)) {
            IslamicGeometricBackground(
                modifier = Modifier.matchParentSize(),
                lineColor = accent,
                lineAlpha = if (frameStyle == IslamicFrameStyle.GILDED_ANDALUSIAN) 0.075f else 0.045f
            )
        }

        if (frameStyle != IslamicFrameStyle.NONE) {
            Canvas(modifier = Modifier.matchParentSize()) {
                when (frameStyle) {
                    IslamicFrameStyle.GILDED_ANDALUSIAN -> drawAndalusianFrame(accent)
                    IslamicFrameStyle.MADINAH_MUSHAF -> drawMadinahFrame(accent)
                    IslamicFrameStyle.LAZULI_GOLD -> drawLazuliGoldFrame(accent)
                    IslamicFrameStyle.SOFT_MINIMAL -> drawSoftMinimalFrame(accent)
                    IslamicFrameStyle.NONE -> Unit
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    when (frameStyle) {
                        IslamicFrameStyle.NONE -> 4.dp
                        IslamicFrameStyle.SOFT_MINIMAL -> 6.dp
                        else -> 14.dp
                    }
                )
        ) {
            content()
        }
    }
}

private fun DrawScope.drawAndalusianFrame(accent: Color) {
    val outerPad = 4.dp.toPx()
    val innerPad = 10.dp.toPx()
    val outerRadius = 16.dp.toPx()
    val innerRadius = 12.dp.toPx()

    drawRoundRect(
        color = accent.copy(alpha = 0.85f),
        topLeft = Offset(outerPad, outerPad),
        size = Size(size.width - outerPad * 2, size.height - outerPad * 2),
        cornerRadius = CornerRadius(outerRadius, outerRadius),
        style = Stroke(width = 1.8.dp.toPx())
    )
    drawRoundRect(
        color = accent.copy(alpha = 0.45f),
        topLeft = Offset(innerPad, innerPad),
        size = Size(size.width - innerPad * 2, size.height - innerPad * 2),
        cornerRadius = CornerRadius(innerRadius, innerRadius),
        style = Stroke(width = 0.9.dp.toPx())
    )
    val starRadius = 7.dp.toPx()
    val corners = listOf(
        Offset(innerPad + 6.dp.toPx(), innerPad + 6.dp.toPx()),
        Offset(size.width - innerPad - 6.dp.toPx(), innerPad + 6.dp.toPx()),
        Offset(innerPad + 6.dp.toPx(), size.height - innerPad - 6.dp.toPx()),
        Offset(size.width - innerPad - 6.dp.toPx(), size.height - innerPad - 6.dp.toPx())
    )
    corners.forEach { center ->
        drawRect(
            color = accent.copy(alpha = 0.85f),
            topLeft = Offset(center.x - starRadius, center.y - starRadius),
            size = Size(starRadius * 2, starRadius * 2),
            style = Stroke(width = 1.1.dp.toPx())
        )
        rotate(45f, pivot = center) {
            drawRect(
                color = accent.copy(alpha = 0.85f),
                topLeft = Offset(center.x - starRadius, center.y - starRadius),
                size = Size(starRadius * 2, starRadius * 2),
                style = Stroke(width = 1.1.dp.toPx())
            )
        }
        drawCircle(
            color = accent,
            radius = 2.dp.toPx(),
            center = center
        )
    }
}

private fun DrawScope.drawMadinahFrame(accent: Color) {
    val outerPad = 4.dp.toPx()
    val midPad = 8.dp.toPx()
    val innerPad = 12.dp.toPx()

    drawRoundRect(
        color = accent.copy(alpha = 0.8f),
        topLeft = Offset(outerPad, outerPad),
        size = Size(size.width - outerPad * 2, size.height - outerPad * 2),
        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
        style = Stroke(width = 1.6.dp.toPx())
    )
    drawRoundRect(
        color = accent.copy(alpha = 0.25f),
        topLeft = Offset(midPad, midPad),
        size = Size(size.width - midPad * 2, size.height - midPad * 2),
        cornerRadius = CornerRadius(11.dp.toPx(), 11.dp.toPx()),
        style = Stroke(width = 2.5.dp.toPx())
    )
    drawRoundRect(
        color = accent.copy(alpha = 0.65f),
        topLeft = Offset(innerPad, innerPad),
        size = Size(size.width - innerPad * 2, size.height - innerPad * 2),
        cornerRadius = CornerRadius(9.dp.toPx(), 9.dp.toPx()),
        style = Stroke(width = 0.9.dp.toPx())
    )
    // Medallions at top & bottom centers
    val topCenter = Offset(size.width / 2f, midPad)
    val bottomCenter = Offset(size.width / 2f, size.height - midPad)
    listOf(topCenter, bottomCenter).forEach { center ->
        drawCircle(color = accent.copy(alpha = 0.85f), radius = 4.dp.toPx(), center = center)
    }
}

private fun DrawScope.drawLazuliGoldFrame(accent: Color) {
    val outerPad = 4.dp.toPx()
    val innerPad = 10.dp.toPx()
    drawRoundRect(
        color = LazuliSoft.copy(alpha = 0.92f),
        topLeft = Offset(outerPad, outerPad),
        size = Size(size.width - outerPad * 2, size.height - outerPad * 2),
        cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
        style = Stroke(width = 3.2.dp.toPx())
    )
    drawRoundRect(
        color = accent.copy(alpha = 0.9f),
        topLeft = Offset(innerPad, innerPad),
        size = Size(size.width - innerPad * 2, size.height - innerPad * 2),
        cornerRadius = CornerRadius(12.dp.toPx(), 12.dp.toPx()),
        style = Stroke(width = 1.2.dp.toPx())
    )
    val dotR = 3.dp.toPx()
    val corners = listOf(
        Offset(outerPad + 9.dp.toPx(), outerPad + 9.dp.toPx()),
        Offset(size.width - outerPad - 9.dp.toPx(), outerPad + 9.dp.toPx()),
        Offset(outerPad + 9.dp.toPx(), size.height - outerPad - 9.dp.toPx()),
        Offset(size.width - outerPad - 9.dp.toPx(), size.height - outerPad - 9.dp.toPx())
    )
    corners.forEach { corner ->
        drawCircle(color = LazuliBlue, radius = dotR * 1.6f, center = corner)
        drawCircle(color = accent, radius = dotR * 0.95f, center = corner)
    }
}

private fun DrawScope.drawSoftMinimalFrame(accent: Color) {
    val pad = 3.dp.toPx()
    drawRoundRect(
        color = accent.copy(alpha = 0.35f),
        topLeft = Offset(pad, pad),
        size = Size(size.width - pad * 2, size.height - pad * 2),
        cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
        style = Stroke(width = 1.dp.toPx())
    )
}

@Composable
fun SurahHeaderCartouche(
    surahName: String,
    revelationType: String,
    ayahCount: Int,
    juzNumber: Int,
    accentColor: Color = AntiqueGold,
    textColor: Color = WarmIvoryText,
    surfaceColor: Color = ObsidianSurface,
    frameStyle: IslamicFrameStyle = IslamicFrameStyle.MADINAH_MUSHAF,
    headerFontFamily: FontFamily = CalligraphyFontFamily,
    modifier: Modifier = Modifier
) {
    val palette = ReaderPalette(
        background = surfaceColor,
        surface = surfaceColor,
        textPrimary = textColor,
        textSecondary = textColor.copy(alpha = 0.7f),
        accent = accentColor,
        highlightAyahBg = surfaceColor,
        border = accentColor.copy(alpha = 0.5f)
    )
    IslamicOrnamentalFrame(
        frameStyle = frameStyle,
        palette = palette,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "$revelationType\n${ArabicTextUtils.toArabicDigits(ayahCount)} آية",
                style = MaterialTheme.typography.labelMedium,
                color = accentColor,
                textAlign = TextAlign.Center
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "سُورَةُ $surahName",
                    style = com.example.ui.theme.quranTextStyle(
                        fontFamily = headerFontFamily,
                        fontSize = 24.sp,
                        lineHeight = 42.sp,
                        textAlign = TextAlign.Center,
                        color = textColor
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "الجزء ${ArabicTextUtils.toArabicDigits(juzNumber)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor.copy(alpha = 0.7f)
                )
            }
            AyahRosetteBadge(
                number = ayahCount,
                accentColor = accentColor,
                textColor = textColor,
                size = 38.dp
            )
        }
    }
}

@Composable
fun AyahRosetteBadge(
    number: Int,
    accentColor: Color = AntiqueGold,
    textColor: Color = WarmIvoryText,
    size: Dp = 32.dp
) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = this.size.minDimension / 2f
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val stroke = 1.3.dp.toPx()
            val half = r * 0.68f
            drawRect(
                color = accentColor.copy(alpha = 0.8f),
                topLeft = Offset(cx - half, cy - half),
                size = Size(half * 2, half * 2),
                style = Stroke(width = stroke)
            )
            rotate(45f, pivot = Offset(cx, cy)) {
                drawRect(
                    color = accentColor.copy(alpha = 0.8f),
                    topLeft = Offset(cx - half, cy - half),
                    size = Size(half * 2, half * 2),
                    style = Stroke(width = stroke)
                )
            }
            for (i in 0 until 8) {
                val angle = Math.toRadians(i * 45.0)
                drawCircle(
                    color = accentColor.copy(alpha = 0.65f),
                    radius = 1.4.dp.toPx(),
                    center = Offset(
                        cx + (r * 0.92f * cos(angle)).toFloat(),
                        cy + (r * 0.92f * sin(angle)).toFloat()
                    )
                )
            }
        }
        Text(
            text = ArabicTextUtils.toArabicDigits(number),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}
