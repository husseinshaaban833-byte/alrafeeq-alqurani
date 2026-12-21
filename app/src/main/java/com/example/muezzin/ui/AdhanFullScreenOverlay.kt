package com.example.muezzin.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.muezzin.AdhanPlaybackState
import com.example.muezzin.MuezzinPrayerEngine
import com.example.ui.components.IslamicGeometricBackground
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmIvoryText

@Composable
fun AdhanFullScreenOverlay(
    playbackState: AdhanPlaybackState,
    onVolumeChange: (Float) -> Unit,
    onStop: () -> Unit,
    onDismiss: () -> Unit,
    onOpenAdhkar: () -> Unit,
    onOpenDuas: () -> Unit
) {
    val lines = remember(playbackState.prayerId) {
        MuezzinPrayerEngine.adhanTextLines(playbackState.prayerId)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            EmeraldDeep,
                            Color(0xFF0A1B1A),
                            Color(0xFF091213)
                        )
                    )
                )
                .testTag("adhan_full_screen_overlay")
        ) {
            IslamicGeometricBackground(
                modifier = Modifier.fillMaxSize(),
                lineColor = AntiqueGold,
                lineAlpha = 0.08f
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = AntiqueGold.copy(alpha = 0.16f),
                        border = BorderStroke(0.8.dp, SoftGold.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = null,
                                tint = SoftGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = when {
                                    playbackState.isPreview && playbackState.isPlaying -> "معاينة صوت الأذان"
                                    playbackState.isPlaying -> "الأذان يُرفع الآن"
                                    else -> "تنبيه وقت الصلاة"
                                },
                                color = SoftGold,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("adhan_overlay_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "إغلاق شاشة الأذان",
                            tint = WarmIvoryText
                        )
                    }
                }

                Spacer(Modifier.height(4.dp))

                Surface(
                    shape = CircleShape,
                    color = EmeraldGlow.copy(alpha = 0.7f),
                    border = BorderStroke(1.5.dp, AntiqueGold.copy(alpha = 0.75f))
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mosque,
                        contentDescription = null,
                        tint = SoftGold,
                        modifier = Modifier
                            .padding(20.dp)
                            .size(44.dp)
                    )
                }

                Text(
                    text = "صلاة ${playbackState.prayerNameArabic}",
                    fontFamily = CalligraphyFontFamily,
                    fontSize = 38.sp,
                    color = WarmIvoryText,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = buildString {
                        if (playbackState.currentTimeFormatted.isNotBlank()) {
                            append(playbackState.currentTimeFormatted)
                        }
                        if (playbackState.cityDisplayName.isNotBlank()) {
                            if (isNotEmpty()) append(" • ")
                            append(playbackState.cityDisplayName)
                        }
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = SoftGold,
                    textAlign = TextAlign.Center
                )

                if (playbackState.muezzinNameArabic.isNotBlank()) {
                    Text(
                        text = playbackState.muezzinNameArabic,
                        style = MaterialTheme.typography.bodyMedium,
                        color = WarmIvoryText.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                }

                playbackState.statusNote?.takeIf { it.isNotBlank() }?.let { note ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = AntiqueGold.copy(alpha = 0.14f),
                        border = BorderStroke(0.8.dp, AntiqueGold.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = note,
                            color = WarmIvoryText,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                // Volume Control
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.06f),
                    border = BorderStroke(0.8.dp, SoftGold.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VolumeUp,
                            contentDescription = "مستوى صوت الأذان",
                            tint = SoftGold
                        )
                        Slider(
                            value = playbackState.volumeFraction,
                            onValueChange = onVolumeChange,
                            valueRange = 0f..1f,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("adhan_overlay_volume_slider"),
                            colors = SliderDefaults.colors(
                                thumbColor = SoftGold,
                                activeTrackColor = AntiqueGold,
                                inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                            )
                        )
                        Text(
                            text = "${(playbackState.volumeFraction * 100).toInt()}%",
                            color = WarmIvoryText,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                // Full Arabic Adhan Phrases Card (highlighting Fajr variant)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.05f),
                    border = BorderStroke(0.9.dp, AntiqueGold.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "ألفاظ الأذان الشرعي",
                            style = MaterialTheme.typography.labelLarge,
                            color = SoftGold,
                            fontWeight = FontWeight.Bold
                        )
                        lines.forEach { line ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = if (line.isFajrOnly) {
                                    AntiqueGold.copy(alpha = 0.22f)
                                } else {
                                    Color.Transparent
                                },
                                border = if (line.isFajrOnly) {
                                    BorderStroke(0.9.dp, SoftGold.copy(alpha = 0.6f))
                                } else null
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = line.arabicText,
                                        color = if (line.isFajrOnly) SoftGold else WarmIvoryText,
                                        fontSize = if (line.isFajrOnly) 18.sp else 16.sp,
                                        fontWeight = if (line.isFajrOnly) FontWeight.Bold else FontWeight.Medium,
                                        textAlign = TextAlign.Center
                                    )
                                    if (line.repeatCount > 1) {
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "(×${line.repeatCount})",
                                            color = SoftGold.copy(alpha = 0.85f),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Authentic After-Adhan Dua
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = EmeraldGlow.copy(alpha = 0.45f),
                    border = BorderStroke(0.9.dp, AntiqueGold.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "دعاء ما بعد الأذان",
                            style = MaterialTheme.typography.labelLarge,
                            color = SoftGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = MuezzinPrayerEngine.AFTER_ADHAN_DUA_ARABIC,
                            color = WarmIvoryText,
                            fontSize = 17.sp,
                            lineHeight = 28.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = MuezzinPrayerEngine.AFTER_ADHAN_DUA_SOURCE,
                            color = SoftGold.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.labelMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (playbackState.isPlaying) {
                        Button(
                            onClick = onStop,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFB33A3A),
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("adhan_overlay_stop_btn")
                        ) {
                            Icon(Icons.Filled.Stop, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("إيقاف الأذان", fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AntiqueGold,
                            contentColor = DarkGoldText
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("adhan_overlay_done_btn")
                    ) {
                        Text("إغلاق", fontWeight = FontWeight.Bold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenAdhkar()
                        },
                        border = BorderStroke(0.9.dp, SoftGold.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WarmIvoryText)
                    ) {
                        Icon(Icons.Filled.Spa, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("الأذكار")
                    }
                    TextButton(
                        onClick = {
                            onDismiss()
                            onOpenDuas()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = SoftGold)
                    ) {
                        Text("الأدعية المأثورة")
                    }
                }
            }
        }
    }
}
