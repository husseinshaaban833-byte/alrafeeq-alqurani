package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.husseinshaaban.rafiqquran.R
import com.example.data.local.QuranCatalog
import com.example.data.model.CityLocation
import com.example.ui.components.IslamicGeometricBackground
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmIvoryText

@Composable
fun LocationOnboardingDialog(
    currentCity: CityLocation,
    onAllowLocationSuccess: () -> Unit,
    onSelectCityManual: (CityLocation) -> Unit,
    onDismissManualFallback: () -> Unit
) {
    var showDeniedDialog by remember { mutableStateOf(false) }
    var showCityPicker by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onAllowLocationSuccess()
        } else {
            showDeniedDialog = true
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "gps_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gps_ring_scale"
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gps_ring_alpha"
    )
    val pinOffsetY by pulseTransition.animateFloat(
        initialValue = -3f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gps_bounce"
    )

    if (showDeniedDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeniedDialog = false
                onDismissManualFallback()
            },
            title = { Text("الاعتماد على المدينة المختارة يدوياً") },
            text = {
                Text(
                    "يمكنك استخدام التطبيق بدون موقع، ولكن سيتم الاعتماد على المدينة المختارة يدوياً."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeniedDialog = false
                        showCityPicker = true
                    }
                ) {
                    Text("اختيار المدينة")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeniedDialog = false
                        onDismissManualFallback()
                    }
                ) {
                    Text("حسناً")
                }
            }
        )
    }

    if (showCityPicker) {
        CityPickerBottomSheet(
            selectedCity = currentCity,
            onDismiss = { showCityPicker = false },
            onSelectCity = { city ->
                showCityPicker = false
                onSelectCityManual(city)
            }
        )
    }

    Dialog(
        onDismissRequest = { onDismissManualFallback() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(EmeraldGlow, EmeraldDeep, Color(0xFF071B17))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            IslamicGeometricBackground(modifier = Modifier.fillMaxSize(), lineAlpha = 0.06f)

            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Modern Mosque Banner Image + Animated GPS badge
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 26.dp),
                        shape = RoundedCornerShape(24.dp),
                        shadowElevation = 10.dp,
                        border = BorderStroke(1.2.dp, AntiqueGold.copy(alpha = 0.55f))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_mosque_onboarding_1797067143631),
                            contentDescription = "صورة مسجد حديثة",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Animated GPS Pin Badge
                    Box(
                        modifier = Modifier.size(64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .scale(pulseScale)
                                .clip(CircleShape)
                                .background(AntiqueGold.copy(alpha = pulseAlpha))
                        )
                        Surface(
                            modifier = Modifier
                                .size(52.dp)
                                .offset(y = pinOffsetY.dp),
                            shape = CircleShape,
                            color = AntiqueGold,
                            shadowElevation = 8.dp,
                            border = BorderStroke(2.dp, Color.White.copy(alpha = 0.85f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = "تفعيل الموقع",
                                    tint = DarkGoldText,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }

                // Glassmorphic Content Card (20dp rounded)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF0E2924).copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f)),
                    shadowElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "📍 تفعيل الموقع",
                            fontFamily = CalligraphyFontFamily,
                            fontSize = 26.sp,
                            color = SoftGold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "نحتاج إلى موقعك الجغرافي من أجل:",
                            style = MaterialTheme.typography.titleMedium,
                            color = WarmIvoryText,
                            textAlign = TextAlign.Center
                        )

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OnboardingBenefitRow("✔ تحديد مواقيت الصلاة بدقة")
                            OnboardingBenefitRow("✔ تحديد اتجاه القبلة")
                            OnboardingBenefitRow("✔ تحديث الأوقات تلقائياً أثناء السفر")
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = {
                                permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("onboarding_allow_location_btn"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AntiqueGold,
                                contentColor = DarkGoldText
                            )
                        ) {
                            Icon(Icons.Filled.MyLocation, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "السماح بالموقع",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = { showCityPicker = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("onboarding_manual_city_btn"),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, SoftGold.copy(alpha = 0.65f))
                        ) {
                            Icon(Icons.Filled.LocationCity, contentDescription = null, tint = SoftGold)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "اختيار المدينة يدوياً",
                                style = MaterialTheme.typography.titleSmall,
                                color = SoftGold,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingBenefitRow(text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.06f),
        border = BorderStroke(0.6.dp, AntiqueGold.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = Color(0xFF4ADE80),
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = text.removePrefix("✔ "),
                style = MaterialTheme.typography.bodyLarge,
                color = WarmIvoryText
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityPickerBottomSheet(
    selectedCity: CityLocation,
    onDismiss: () -> Unit,
    onSelectCity: (CityLocation) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var search by remember { mutableStateOf("") }
    val filtered = remember(search) {
        val q = search.trim()
        if (q.isEmpty()) {
            QuranCatalog.cities
        } else {
            QuranCatalog.cities.filter {
                it.nameArabic.contains(q) || it.countryArabic.contains(q)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "اختيار المدينة يدوياً",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("ابحث باسم المدينة أو الدولة...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("city_picker_search")
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { "${it.nameArabic}_${it.countryArabic}" }) { city ->
                    val isSelected = city.nameArabic == selectedCity.nameArabic
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectCity(city) }
                            .testTag("city_item_${city.nameArabic}"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(
                            if (isSelected) 1.4.dp else 0.7.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = city.nameArabic,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = city.countryArabic,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "المدينة المختارة",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
