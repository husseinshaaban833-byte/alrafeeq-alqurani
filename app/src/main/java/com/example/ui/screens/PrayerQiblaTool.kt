package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.QuranCatalog
import com.example.ui.QuranViewModel
import com.example.ui.components.LuxuryHeroGradientCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.MutedSandText
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmIvoryText
import com.example.util.ArabicTextUtils
import com.google.android.gms.location.LocationServices
import kotlin.math.abs

@OptIn(ExperimentalLayoutApi::class)
@SuppressLint("MissingPermission")
@Composable
fun PrayerTimesAndQiblaSection(viewModel: QuranViewModel) {
    val context = LocalContext.current
    val prayerTimes by viewModel.prayerTimes.collectAsStateWithLifecycle()
    val selectedCity by viewModel.selectedCity.collectAsStateWithLifecycle()
    var locationStatus by remember { mutableStateOf<String?>(null) }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val fused = LocationServices.getFusedLocationProviderClient(context)
            fused.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    viewModel.updateLocationCoordinates(loc.latitude, loc.longitude)
                    locationStatus = "تم تحديث المواقيت والقبلة حسب موقعك"
                } else {
                    locationStatus = "تعذر الحصول على الموقع الحالي؛ يمكنك اختيار المدينة يدوياً"
                }
            }
        } else {
            locationStatus = "يمكنك استخدام قائمة المدن أعلاه لحساب المواقيت بدقة"
        }
    }

    var deviceAzimuth by remember { mutableFloatStateOf(0f) }
    var hasCompassSensor by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        hasCompassSensor = rotationSensor != null
        val listener = object : SensorEventListener {
            private val rotMatrix = FloatArray(9)
            private val orientation = FloatArray(3)
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
                    SensorManager.getRotationMatrixFromVector(rotMatrix, event.values)
                    SensorManager.getOrientation(rotMatrix, orientation)
                    val deg = (Math.toDegrees(orientation[0].toDouble()).toFloat() + 360f) % 360f
                    deviceAzimuth = deg
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        if (rotationSensor != null) {
            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Prayer Times Hero Card matching Image 2 right screen
        LuxuryHeroGradientCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "مواقيت الصلاة",
                            style = MaterialTheme.typography.titleLarge,
                            color = WarmIvoryText
                        )
                        Text(
                            text = "${prayerTimes.cityName} • ${prayerTimes.hijriDate}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftGold
                        )
                    }
                    Button(
                        onClick = {
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                val fused = LocationServices.getFusedLocationProviderClient(context)
                                fused.lastLocation.addOnSuccessListener { loc ->
                                    if (loc != null) {
                                        viewModel.updateLocationCoordinates(loc.latitude, loc.longitude)
                                        locationStatus = "تم تحديث المواقيت حسب موقعك"
                                    } else {
                                        locationStatus = "تعذر الحصول على الموقع الحالي؛ يمكنك اختيار المدينة يدوياً"
                                    }
                                }
                            } else {
                                locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = DarkGoldText),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.MyLocation, contentDescription = "تحديد الموقع", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("موقعي", style = MaterialTheme.typography.labelMedium)
                    }
                }

                // Prayer Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    prayerTimes.prayers.filter { it.nameArabic != "الشروق" }.forEach { p ->
                        val isNext = p.nameArabic == prayerTimes.nextPrayerName
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 2.dp)
                        ) {
                            Text(
                                text = p.nameArabic,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isNext) SoftGold else WarmIvoryText
                            )
                            Text(
                                text = p.timeFormatted,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal,
                                color = if (isNext) SoftGold else MutedSandText
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianSurface.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = "الصلاة القادمة: ${prayerTimes.nextPrayerName} بعد ${prayerTimes.nextPrayerCountdown}",
                        style = MaterialTheme.typography.titleMedium,
                        color = SoftGold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                }

                if (!locationStatus.isNullOrBlank()) {
                    Text(
                        text = locationStatus!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSandText
                    )
                }
            }
        }

        // City selector chips
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            QuranCatalog.cities.forEach { city ->
                FilterChip(
                    selected = selectedCity.nameArabic == city.nameArabic,
                    onClick = { viewModel.selectCity(city) },
                    label = { Text(city.nameArabic) }
                )
            }
        }

        // Qibla Compass Card
        val qiblaAngle = prayerTimes.qiblaBearingDegrees.toFloat()
        val relativeNeedle = (qiblaAngle - deviceAzimuth + 360f) % 360f
        val isAligned = abs(((relativeNeedle + 180f) % 360f) - 180f) < 8f

        val compassBgColor = MaterialTheme.colorScheme.surfaceVariant
        val compassAccent = MaterialTheme.colorScheme.primary
        val alignedGreen = Color(0xFF2E9E6E)

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, if (isAligned) alignedGreen else MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Explore, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "بوصلة القبلة الذكية",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Box(
                    modifier = Modifier.size(180.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = size.minDimension / 2f - 8.dp.toPx()

                        drawCircle(
                            color = if (isAligned) alignedGreen else compassAccent.copy(alpha = 0.5f),
                            radius = r,
                            style = Stroke(width = 2.dp.toPx())
                        )
                        drawCircle(
                            color = compassBgColor,
                            radius = r - 10.dp.toPx()
                        )

                        // Rotate compass needle toward Qibla
                        val needleRotation = if (hasCompassSensor) relativeNeedle else qiblaAngle
                        rotate(needleRotation, pivot = Offset(cx, cy)) {
                            val arrowPath = Path().apply {
                                moveTo(cx, cy - r + 18.dp.toPx())
                                lineTo(cx - 12.dp.toPx(), cy + 10.dp.toPx())
                                lineTo(cx, cy)
                                lineTo(cx + 12.dp.toPx(), cy + 10.dp.toPx())
                                close()
                            }
                            drawPath(
                                path = arrowPath,
                                color = if (isAligned) alignedGreen else compassAccent
                            )
                        }
                        drawCircle(color = compassAccent, radius = 6.dp.toPx(), center = Offset(cx, cy))
                    }
                }

                Text(
                    text = "زاوية القبلة: ${ArabicTextUtils.toArabicDigits(qiblaAngle.toInt())}° • المسافة إلى مكة: ${ArabicTextUtils.toArabicDigits(prayerTimes.distanceToMeccaKm)} كم",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (hasCompassSensor) {
                        if (isAligned) "أنت تتجه نحو القبلة الشريفة الآن" else "أدر الهاتف أفقياً حتى يشير السهم للأعلى"
                    } else {
                        "مستشعر البوصلة غير متاح على هذا الجهاز؛ الزاوية المحسوبة ${qiblaAngle.toInt()}° من الشمال"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
