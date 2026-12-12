package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.DarkGoldText
import com.example.util.ArabicTextUtils
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class CompassQualityLevel(
    val label: String,
    val badgeText: String,
    val percent: Int,
    val colorHex: Long
) {
    LOW("ضعيفة", "🔴 ضعيفة", 35, 0xFFEF4444L),
    MEDIUM("متوسطة", "🟡 متوسطة", 70, 0xFFF59E0BL),
    HIGH("ممتازة", "🟢 ممتازة", 98, 0xFF10B981L)
}

@Composable
fun CompassCalibrationCard(
    hasGpsPermission: Boolean,
    hasCompassSensor: Boolean,
    hasMagnetometer: Boolean,
    qualityLevel: CompassQualityLevel,
    calibrationProgress: Float,
    onContinueToQibla: () -> Unit,
    onResetCalibration: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "figure8_calib")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lissajous_phase"
    )
    val animatedProgress by animateFloatAsState(
        targetValue = calibrationProgress.coerceIn(0.08f, 1f),
        animationSpec = tween(350),
        label = "calib_prog"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val qualityColor = Color(qualityLevel.colorHex)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("compass_calibration_card"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, qualityColor.copy(alpha = 0.55f)),
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "🧭 معايرة البوصلة",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "يرجى تحريك الهاتف بشكل رقم 8 لزيادة دقة تحديد القبلة.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            // 3D-style Figure-8 Motion Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val rx = size.width * 0.34f
                    val ry = size.height * 0.34f

                    // Draw infinity / figure-8 guide track
                    val path = Path()
                    val steps = 120
                    for (i in 0..steps) {
                        val t = (i.toFloat() / steps) * (2f * PI.toFloat())
                        val x = cx + rx * sin(t)
                        val y = cy + ry * sin(t) * cos(t)
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    path.close()
                    drawPath(
                        path = path,
                        color = primaryColor.copy(alpha = 0.25f),
                        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Draw glowing trail behind animated phone
                    val trailPath = Path()
                    val trailSamples = 24
                    for (j in 0..trailSamples) {
                        val t = phase - (trailSamples - j) * 0.055f
                        val x = cx + rx * sin(t)
                        val y = cy + ry * sin(t) * cos(t)
                        if (j == 0) trailPath.moveTo(x, y) else trailPath.lineTo(x, y)
                    }
                    drawPath(
                        path = trailPath,
                        color = AntiqueGold,
                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Compute animated phone position & 3D tilt angle
                    val px = cx + rx * sin(phase)
                    val py = cy + ry * sin(phase) * cos(phase)
                    val tiltDeg = 28f * cos(phase)
                    val depthScale = 0.88f + 0.16f * cos(phase)

                    // Outer magnetic aura
                    drawCircle(
                        color = qualityColor.copy(alpha = 0.20f),
                        radius = 30.dp.toPx() * depthScale,
                        center = Offset(px, py)
                    )

                    // Tilted 3D Phone silhouette
                    val phoneW = 28.dp.toPx() * depthScale
                    val phoneH = 48.dp.toPx() * depthScale
                    rotate(degrees = tiltDeg, pivot = Offset(px, py)) {
                        drawRoundRect(
                            color = Color(0xFF0F2C26),
                            topLeft = Offset(px - phoneW / 2f, py - phoneH / 2f),
                            size = Size(phoneW, phoneH),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                        drawRoundRect(
                            color = AntiqueGold,
                            topLeft = Offset(px - phoneW / 2f, py - phoneH / 2f),
                            size = Size(phoneW, phoneH),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                            style = Stroke(width = 2.dp.toPx())
                        )
                        drawRoundRect(
                            color = primaryColor.copy(alpha = 0.75f),
                            topLeft = Offset(px - phoneW * 0.36f, py - phoneH * 0.36f),
                            size = Size(phoneW * 0.72f, phoneH * 0.72f),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                    }
                }
            }

            // Calibration progress bar & Quality Level Badge
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "مؤشر جودة الاستشعار: ${qualityLevel.badgeText}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = qualityColor
                    )
                    Text(
                        text = "${ArabicTextUtils.toArabicDigits((animatedProgress * 100).toInt())}%",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = qualityColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round
                )
            }

            // Sensor Pre-Check Pills (GPS / Compass / Magnetometer)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SensorStatusPill(
                    label = "GPS",
                    active = hasGpsPermission,
                    icon = Icons.Filled.GpsFixed,
                    modifier = Modifier.weight(1f)
                )
                SensorStatusPill(
                    label = "البوصلة",
                    active = hasCompassSensor,
                    icon = Icons.Filled.Explore,
                    modifier = Modifier.weight(1f)
                )
                SensorStatusPill(
                    label = "المغناطيس",
                    active = hasMagnetometer,
                    icon = Icons.Filled.Sensors,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onResetCalibration,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("إعادة الفحص")
                }
                Button(
                    onClick = onContinueToQibla,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("calibration_continue_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AntiqueGold,
                        contentColor = DarkGoldText
                    )
                ) {
                    Text("عرض القبلة", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SensorStatusPill(
    label: String,
    active: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    val tint = if (active) Color(0xFF10B981) else Color(0xFFF59E0B)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = tint.copy(alpha = 0.12f),
        border = BorderStroke(0.8.dp, tint.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (active) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            )
        }
    }
}
