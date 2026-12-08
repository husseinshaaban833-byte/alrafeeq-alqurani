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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.ObsidianSurface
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
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(EmeraldGlow, EmeraldDeep, ObsidianSurface),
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
        IslamicGeometricBackground(
            modifier = Modifier.matchParentSize(),
            lineAlpha = 0.055f
        )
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
fun SurahHeaderCartouche(
    surahName: String,
    revelationType: String,
    ayahCount: Int,
    juzNumber: Int,
    accentColor: Color = AntiqueGold,
    textColor: Color = WarmIvoryText,
    surfaceColor: Color = ObsidianSurface,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = surfaceColor,
        border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.6f))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            IslamicGeometricBackground(
                modifier = Modifier.matchParentSize(),
                lineColor = accentColor,
                lineAlpha = 0.08f
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$revelationType\n${ArabicTextUtils.toArabicDigits(ayahCount)} آية",
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor,
                    textAlign = TextAlign.Center
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "سُورَةُ $surahName",
                        fontFamily = CalligraphyFontFamily,
                        fontSize = 24.sp,
                        color = textColor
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
