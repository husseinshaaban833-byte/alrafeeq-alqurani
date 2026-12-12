package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.AppSettings
import com.example.data.model.PrayerTimesResult
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmIvoryText
import com.example.util.ArabicTextUtils
import com.example.util.PrayerTimesCalculator
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun QiblaCompassTabContent(
    prayerTimes: PrayerTimesResult,
    settings: AppSettings,
    onRequestLocation: () -> Unit,
    onOpenCityPicker: () -> Unit
) {
    val context = LocalContext.current
    val hasGpsPermission = remember(context, prayerTimes.latitude, prayerTimes.longitude) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    var unwrappedAzimuth by remember { mutableFloatStateOf(0f) }
    var lastRawAzimuth by remember { mutableStateOf<Float?>(null) }
    var hasCompassSensor by remember { mutableStateOf(false) }
    var hasMagnetometer by remember { mutableStateOf(false) }
    var sensorAccuracy by remember { mutableIntStateOf(SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM) }
    var magneticFieldStrength by remember { mutableFloatStateOf(45f) }
    var calibrationDismissed by remember { mutableStateOf(false) }
    var forceShowCalibration by remember { mutableStateOf(false) }
    var wasAligned by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val magnetometerSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        hasCompassSensor = rotationSensor != null || (accelSensor != null && magnetometerSensor != null)
        hasMagnetometer = magnetometerSensor != null

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasMag = false

        fun pushAzimuth(rawDeg: Float) {
            val normalized = ((rawDeg % 360f) + 360f) % 360f
            val prev = lastRawAzimuth
            if (prev == null) {
                lastRawAzimuth = normalized
                unwrappedAzimuth = normalized
            } else {
                var delta = normalized - prev
                while (delta > 180f) delta -= 360f
                while (delta < -180f) delta += 360f
                // Smooth light jitter
                unwrappedAzimuth += delta * 0.35f
                lastRawAzimuth = normalized
            }
        }

        val listener = object : SensorEventListener {
            private val rotMatrix = FloatArray(9)
            private val orientation = FloatArray(3)

            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                        SensorManager.getOrientation(rotMatrix, orientation)
                        val deg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                        pushAzimuth(deg)
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasMag = true
                        val norm = sqrt(
                            event.values[0] * event.values[0] +
                                event.values[1] * event.values[1] +
                                event.values[2] * event.values[2]
                        )
                        magneticFieldStrength = norm
                        if (rotationSensor == null && hasGravity) {
                            if (SensorManager.getRotationMatrix(rotMatrix, null, gravity, geomagnetic)) {
                                SensorManager.getOrientation(rotMatrix, orientation)
                                pushAzimuth(Math.toDegrees(orientation[0].toDouble()).toFloat())
                            }
                        }
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                        if (rotationSensor == null && hasMag) {
                            if (SensorManager.getRotationMatrix(rotMatrix, null, gravity, geomagnetic)) {
                                SensorManager.getOrientation(rotMatrix, orientation)
                                pushAzimuth(Math.toDegrees(orientation[0].toDouble()).toFloat())
                            }
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD || sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
                    sensorAccuracy = accuracy
                }
            }
        }

        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        }
        if (magnetometerSensor != null) {
            sensorManager.registerListener(listener, magnetometerSensor, SensorManager.SENSOR_DELAY_UI)
        }
        if (rotationSensor == null && accelSensor != null) {
            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    val isFieldNormal = magneticFieldStrength in 22f..68f
    val qualityLevel = when {
        !hasCompassSensor && !hasMagnetometer -> CompassQualityLevel.LOW
        sensorAccuracy == SensorManager.SENSOR_STATUS_UNRELIABLE ||
            sensorAccuracy == SensorManager.SENSOR_STATUS_NO_CONTACT ||
            !isFieldNormal -> CompassQualityLevel.LOW
        sensorAccuracy == SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> CompassQualityLevel.HIGH
        else -> CompassQualityLevel.MEDIUM
    }
    val calibrationProgress = when (qualityLevel) {
        CompassQualityLevel.LOW -> 0.35f
        CompassQualityLevel.MEDIUM -> 0.72f
        CompassQualityLevel.HIGH -> 0.98f
    }

    val shouldShowCalibrationCard = forceShowCalibration ||
        (hasMagnetometer && qualityLevel == CompassQualityLevel.LOW && !calibrationDismissed)

    val declination = remember(prayerTimes.latitude, prayerTimes.longitude, settings.autoCompassCorrection) {
        if (settings.autoCompassCorrection) {
            PrayerTimesCalculator.calculateMagneticDeclination(
                lat = prayerTimes.latitude,
                lon = prayerTimes.longitude
            )
        } else {
            0f
        }
    }
    val trueAzimuth = unwrappedAzimuth + declination
    val qiblaBearing = prayerTimes.qiblaBearingDegrees.toFloat()

    val smoothCompassRotation by animateFloatAsState(
        targetValue = if (hasCompassSensor) -trueAzimuth else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.85f),
        label = "dial_rotation"
    )
    val smoothQiblaPointer by animateFloatAsState(
        targetValue = if (hasCompassSensor) (qiblaBearing - trueAzimuth) else qiblaBearing,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.85f),
        label = "qibla_pointer"
    )

    val wrappedDelta = (((qiblaBearing - trueAzimuth) % 360f) + 540f) % 360f - 180f
    val isAligned = hasCompassSensor && abs(wrappedDelta) <= 2.0f

    LaunchedEffect(isAligned, settings.prayerVibrationEnabled) {
        if (isAligned && !wasAligned && settings.prayerVibrationEnabled) {
            triggerAlignmentHaptic(context)
        }
        wasAligned = isAligned
    }

    val alignedEmerald = Color(0xFF10B981)
    val primaryAccent = MaterialTheme.colorScheme.primary
    val surfaceVariantColor = MaterialTheme.colorScheme.surfaceVariant
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (shouldShowCalibrationCard) {
            CompassCalibrationCard(
                hasGpsPermission = hasGpsPermission,
                hasCompassSensor = hasCompassSensor,
                hasMagnetometer = hasMagnetometer,
                qualityLevel = qualityLevel,
                calibrationProgress = calibrationProgress,
                onContinueToQibla = {
                    forceShowCalibration = false
                    calibrationDismissed = true
                },
                onResetCalibration = {
                    calibrationDismissed = false
                    lastRawAzimuth = null
                }
            )
        }

        // Main Qibla Compass Card (20dp rounded Glassmorphic)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("qibla_compass_card"),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                width = if (isAligned) 2.dp else 1.dp,
                color = if (isAligned) alignedEmerald else AntiqueGold.copy(alpha = 0.45f)
            ),
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Explore,
                            contentDescription = "اتجاه القبلة",
                            tint = if (isAligned) alignedEmerald else MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "🧭 اتجاه القبلة",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    OutlinedButton(
                        onClick = { forceShowCalibration = !forceShowCalibration },
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("qibla_calibrate_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Sensors, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("معايرة", style = MaterialTheme.typography.labelMedium)
                    }
                }

                // Alignment / Degree Badge
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isAligned) alignedEmerald.copy(alpha = 0.16f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(
                        1.dp,
                        if (isAligned) alignedEmerald else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isAligned) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "القبلة صحيحة",
                                tint = alignedEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = if (isAligned) {
                                "القبلة صحيحة ✅ (${ArabicTextUtils.toArabicDigits(qiblaBearing.roundToInt())}°)"
                            } else {
                                "زاوية القبلة: ${ArabicTextUtils.toArabicDigits(qiblaBearing.roundToInt())}°"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isAligned) alignedEmerald else MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Circular Smooth Compass Dial + Dynamic Kaaba Needle
                Box(
                    modifier = Modifier
                        .size(248.dp)
                        .testTag("qibla_dial_canvas"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val outerR = size.minDimension / 2f - 10.dp.toPx()

                        // Subtle glow when aligned
                        if (isAligned) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        alignedEmerald.copy(alpha = 0.22f),
                                        Color.Transparent
                                    ),
                                    center = Offset(cx, cy),
                                    radius = outerR + 10.dp.toPx()
                                ),
                                radius = outerR + 10.dp.toPx(),
                                center = Offset(cx, cy)
                            )
                        }

                        // Fixed top phone-heading marker triangle
                        val topMarker = Path().apply {
                            moveTo(cx, cy - outerR - 8.dp.toPx())
                            lineTo(cx - 7.dp.toPx(), cy - outerR + 3.dp.toPx())
                            lineTo(cx + 7.dp.toPx(), cy - outerR + 3.dp.toPx())
                            close()
                        }
                        drawPath(
                            path = topMarker,
                            color = if (isAligned) alignedEmerald else AntiqueGold
                        )

                        // Outer bezel ring
                        drawCircle(
                            color = if (isAligned) alignedEmerald else AntiqueGold.copy(alpha = 0.7f),
                            radius = outerR,
                            style = Stroke(width = 3.dp.toPx())
                        )
                        drawCircle(
                            color = surfaceVariantColor.copy(alpha = 0.35f),
                            radius = outerR - 8.dp.toPx()
                        )

                        // Rotating dial ticks anchored to North
                        rotate(degrees = smoothCompassRotation, pivot = Offset(cx, cy)) {
                            for (deg in 0 until 360 step 10) {
                                val rad = (deg - 90) * PI / 180.0
                                val isCardinal = deg % 90 == 0
                                val tickLen = if (isCardinal) 14.dp.toPx() else if (deg % 30 == 0) 9.dp.toPx() else 5.dp.toPx()
                                val rStart = outerR - 10.dp.toPx()
                                val rEnd = rStart - tickLen
                                val sx = cx + (rStart * cos(rad)).toFloat()
                                val sy = cy + (rStart * sin(rad)).toFloat()
                                val ex = cx + (rEnd * cos(rad)).toFloat()
                                val ey = cy + (rEnd * sin(rad)).toFloat()
                                val tickColor = when {
                                    deg == 0 -> Color(0xFFEF4444)
                                    isCardinal -> AntiqueGold
                                    else -> onSurfaceColor.copy(alpha = 0.38f)
                                }
                                drawLine(
                                    color = tickColor,
                                    start = Offset(sx, sy),
                                    end = Offset(ex, ey),
                                    strokeWidth = if (isCardinal) 3.dp.toPx() else 1.5.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        // Rotating Qibla Pointer Arrow
                        rotate(degrees = smoothQiblaPointer, pivot = Offset(cx, cy)) {
                            val pointerTip = cy - outerR + 22.dp.toPx()
                            val arrowPath = Path().apply {
                                moveTo(cx, pointerTip)
                                lineTo(cx - 15.dp.toPx(), cy + 8.dp.toPx())
                                lineTo(cx, cy - 4.dp.toPx())
                                lineTo(cx + 15.dp.toPx(), cy + 8.dp.toPx())
                                close()
                            }
                            drawPath(
                                path = arrowPath,
                                color = if (isAligned) alignedEmerald else primaryAccent
                            )
                            drawPath(
                                path = arrowPath,
                                color = AntiqueGold,
                                style = Stroke(width = 1.6.dp.toPx())
                            )

                            // Tail counterweight
                            drawLine(
                                color = AntiqueGold.copy(alpha = 0.7f),
                                start = Offset(cx, cy),
                                end = Offset(cx, cy + outerR * 0.48f),
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            drawCircle(
                                color = AntiqueGold,
                                radius = 5.dp.toPx(),
                                center = Offset(cx, cy + outerR * 0.48f)
                            )
                        }

                        // Center Kaaba emblem backdrop
                        drawCircle(
                            color = EmeraldDeep,
                            radius = 24.dp.toPx(),
                            center = Offset(cx, cy)
                        )
                        drawCircle(
                            color = AntiqueGold,
                            radius = 24.dp.toPx(),
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.dp.toPx())
                        )

                        // Tiny golden Kaaba icon vector inside center
                        val kaabaSize = 18.dp.toPx()
                        drawRoundRect(
                            color = Color(0xFF141414),
                            topLeft = Offset(cx - kaabaSize / 2f, cy - kaabaSize / 2f),
                            size = Size(kaabaSize, kaabaSize),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                        drawLine(
                            color = AntiqueGold,
                            start = Offset(cx - kaabaSize / 2f, cy - kaabaSize * 0.16f),
                            end = Offset(cx + kaabaSize / 2f, cy - kaabaSize * 0.16f),
                            strokeWidth = 2.5.dp.toPx()
                        )
                    }

                    // Cardinal labels around rim
                    Text(
                        text = "N",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 18.dp)
                    )
                    Text(
                        text = "S",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 18.dp)
                    )
                }

                Text(
                    text = if (hasCompassSensor) {
                        if (isAligned) {
                            "أنت تتجه مباشرة نحو الكعبة المشرفة الآن"
                        } else {
                            "أمسك الهاتف أفقياً وأدر جسمك حتى يصبح السهم للأعلى (القبلة)"
                        }
                    } else {
                        "لا يتوفر مستشعر مغناطيسي في هذا الجهاز؛ الزاوية المحسوبة ${ArabicTextUtils.toArabicDigits(qiblaBearing.roundToInt())}° من الشمال الجغرافي."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

        // 4 Info Cards (2x2 Grid, RoundedCornerShape(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QiblaInfoMetricCard(
                emojiTitle = "📍 المدينة",
                valueText = prayerTimes.displayLocation(),
                onClick = onOpenCityPicker,
                modifier = Modifier.weight(1f)
            )
            QiblaInfoMetricCard(
                emojiTitle = "🕋 القبلة",
                valueText = "${ArabicTextUtils.toArabicDigits(qiblaBearing.roundToInt())}°",
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QiblaInfoMetricCard(
                emojiTitle = "📏 المسافة التقريبية",
                valueText = "${ArabicTextUtils.toArabicDigits(prayerTimes.distanceToMeccaKm)} كم",
                modifier = Modifier.weight(1f)
            )
            QiblaInfoMetricCard(
                emojiTitle = "🟢 دقة المستشعر",
                valueText = "${qualityLevel.badgeText} • ${ArabicTextUtils.toArabicDigits(qualityLevel.percent)}%",
                accentColor = Color(qualityLevel.colorHex),
                onClick = { forceShowCalibration = true },
                modifier = Modifier.weight(1f)
            )
        }

        if (!hasGpsPermission) {
            Button(
                onClick = onRequestLocation,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("qibla_enable_gps_btn"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AntiqueGold,
                    contentColor = DarkGoldText
                )
            ) {
                Text("تفعيل الموقع لتحسين دقة القبلة", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun QiblaInfoMetricCard(
    emojiTitle: String,
    valueText: String,
    accentColor: Color? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = emojiTitle,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accentColor ?: MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Suppress("DEPRECATION")
private fun triggerAlignmentHaptic(context: Context) {
    runCatching {
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(35L, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            vibrator.vibrate(35L)
        }
    }
}
