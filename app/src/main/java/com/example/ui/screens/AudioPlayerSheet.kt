package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.QuranCatalog
import com.example.data.model.AudioPlaybackState
import com.example.data.model.RepeatMode
import com.example.ui.QuranViewModel
import com.example.ui.components.IslamicGeometricBackground
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.MutedSandText
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmIvoryText
import com.example.util.ArabicTextUtils
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MiniAudioPlayerBar(
    audioState: AudioPlaybackState,
    onTogglePlay: () -> Unit,
    onOpenFullPlayer: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clickable(onClick = onOpenFullPlayer),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${audioState.surahName} • آية ${ArabicTextUtils.toArabicDigits(audioState.currentAyahNumber)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "القارئ: ${audioState.reciter.arabicName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }

                if (audioState.isBuffering) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(28.dp),
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    IconButton(
                        onClick = onTogglePlay,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (audioState.isPlaying) "إيقاف مؤقت" else "تشغيل",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            LinearProgressIndicator(
                progress = { audioState.progressFraction.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outline
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FullAudioPlayerScreen(
    viewModel: QuranViewModel,
    onClose: () -> Unit
) {
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val appSettings = LocalAppSettings.current
    val view = LocalView.current
    var showReciterDialog by remember { mutableStateOf(false) }
    var showRangeDialog by remember { mutableStateOf(false) }
    var showTimerDialog by remember { mutableStateOf(false) }

    DisposableEffect(appSettings.keepScreenOn) {
        view.keepScreenOn = appSettings.keepScreenOn
        onDispose { view.keepScreenOn = false }
    }

    val bgStyle = appSettings.recitationBgStyle
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(bgStyle.startHex), Color(bgStyle.midHex), Color(bgStyle.endHex)),
                    center = Offset(500f, 350f),
                    radius = 1100f
                )
            )
            .systemBarsPadding()
    ) {
        if (appSettings.showDecorativeBg) {
            IslamicGeometricBackground(
                modifier = Modifier.fillMaxSize(),
                lineAlpha = 0.06f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Header matching Image 2 center screen
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "إغلاق المشغل",
                        tint = SoftGold
                    )
                }
                Text(
                    text = "الرفيق القرآني",
                    fontFamily = CalligraphyFontFamily,
                    fontSize = 26.sp,
                    color = SoftGold
                )
                IconButton(onClick = { showReciterDialog = true }, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "تغيير القارئ",
                        tint = SoftGold
                    )
                }
            }

            // Large Circular Radial Waveform & Play Button
            Box(
                modifier = Modifier.size(230.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val outerR = size.minDimension / 2f - 8.dp.toPx()
                    val innerR = outerR - 18.dp.toPx()

                    drawCircle(
                        color = AntiqueGold.copy(alpha = 0.2f),
                        radius = innerR - 10.dp.toPx(),
                        style = Stroke(width = 2.dp.toPx())
                    )

                    val bars = 60
                    val activeBars = (bars * audioState.progressFraction).toInt()
                    for (i in 0 until bars) {
                        val angle = Math.toRadians(i * (360.0 / bars) - 90.0)
                        val waveFactor = if (i % 3 == 0) 1.0f else if (i % 2 == 0) 0.65f else 0.4f
                        val barLen = 14.dp.toPx() * waveFactor
                        val startR = innerR
                        val endR = startR + barLen
                        val color = if (i <= activeBars) SoftGold else AntiqueGold.copy(alpha = 0.25f)
                        drawLine(
                            color = color,
                            start = Offset(
                                cx + (startR * cos(angle)).toFloat(),
                                cy + (startR * sin(angle)).toFloat()
                            ),
                            end = Offset(
                                cx + (endR * cos(angle)).toFloat(),
                                cy + (endR * sin(angle)).toFloat()
                            ),
                            strokeWidth = 2.4.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .size(110.dp)
                        .clickable { viewModel.audioPlayer.togglePlayPause() },
                    shape = CircleShape,
                    color = ObsidianSurface.copy(alpha = 0.85f),
                    border = BorderStroke(2.dp, AntiqueGold)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (audioState.isBuffering) {
                            CircularProgressIndicator(color = SoftGold)
                        } else {
                            Icon(
                                imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (audioState.isPlaying) "إيقاف" else "تشغيل",
                                tint = SoftGold,
                                modifier = Modifier.size(54.dp)
                            )
                        }
                    }
                }
            }

            // Surah & Reciter Info + Ayah Stepper + Seekbar
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = audioState.surahName,
                    fontFamily = CalligraphyFontFamily,
                    fontSize = 30.sp,
                    color = WarmIvoryText
                )
                Text(
                    text = "القارئ: ${audioState.reciter.arabicName} (${audioState.reciter.style})",
                    style = MaterialTheme.typography.titleMedium,
                    color = SoftGold,
                    modifier = Modifier.clickable { showReciterDialog = true }
                )
                Text(
                    text = "الآية ${ArabicTextUtils.toArabicDigits(audioState.currentAyahNumber)} من ${ArabicTextUtils.toArabicDigits(audioState.totalAyahsInSurah)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSandText
                )

                if (!audioState.errorMessage.isNullOrBlank()) {
                    Text(
                        text = audioState.errorMessage!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Slider(
                    value = audioState.progressFraction,
                    onValueChange = { viewModel.audioPlayer.seekToFraction(it) },
                    colors = SliderDefaults.colors(
                        thumbColor = AntiqueGold,
                        activeTrackColor = AntiqueGold,
                        inactiveTrackColor = BorderHairline
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { viewModel.audioPlayer.previousAyah() },
                        modifier = Modifier.size(52.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipPrevious,
                            contentDescription = "الآية السابقة",
                            tint = WarmIvoryText,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(Modifier.width(28.dp))
                    IconButton(
                        onClick = { viewModel.audioPlayer.nextAyah() },
                        modifier = Modifier.size(52.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipNext,
                            contentDescription = "الآية التالية",
                            tint = WarmIvoryText,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            // Bottom 3 controls matching Image 2: تكرار | السرعة | مؤقت
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                PlayerActionTile(
                    icon = Icons.Filled.Repeat,
                    label = audioState.repeatMode.arabicLabel,
                    active = audioState.repeatMode != RepeatMode.NONE,
                    onClick = { showRangeDialog = true }
                )
                PlayerActionTile(
                    icon = Icons.Filled.Speed,
                    label = "${audioState.playbackSpeed}x",
                    active = audioState.playbackSpeed != 1.0f,
                    onClick = {
                        val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f)
                        val idx = speeds.indexOfFirst { it == audioState.playbackSpeed }
                        val next = speeds[(idx + 1) % speeds.size]
                        viewModel.setPlaybackSpeed(next)
                    }
                )
                PlayerActionTile(
                    icon = Icons.Filled.Timer,
                    label = if (audioState.sleepTimerRemainingSec > 0) {
                        "${audioState.sleepTimerRemainingSec / 60} د"
                    } else "مؤقت",
                    active = audioState.sleepTimerRemainingSec > 0,
                    onClick = { showTimerDialog = true }
                )
            }
        }
    }

    if (showReciterDialog) {
        var reciterQuery by remember { mutableStateOf("") }
        var selectedFilter by remember { mutableStateOf("الكل") }
        val filters = listOf("الكل", "المصحف المعلم", "مرتل", "مجود", "ورش عن نافع")
        val filteredReciters = remember(reciterQuery, selectedFilter) {
            val normQ = ArabicTextUtils.normalizeForSearch(reciterQuery).lowercase()
            QuranCatalog.reciters.filter { r ->
                val matchesFilter = when (selectedFilter) {
                    "المصحف المعلم" -> r.isMuallim
                    "مرتل" -> r.style.contains("مرتل")
                    "مجود" -> r.style.contains("مجود")
                    "ورش عن نافع" -> r.style.contains("ورش")
                    else -> true
                }
                val matchesQuery = normQ.isBlank() ||
                    ArabicTextUtils.normalizeForSearch(r.arabicName).lowercase().contains(normQ) ||
                    ArabicTextUtils.normalizeForSearch(r.country).lowercase().contains(normQ) ||
                    ArabicTextUtils.normalizeForSearch(r.style).lowercase().contains(normQ)
                matchesFilter && matchesQuery
            }
        }

        AlertDialog(
            onDismissRequest = { showReciterDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "اختر القارئ (${ArabicTextUtils.toArabicDigits(QuranCatalog.reciters.size)})",
                    color = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = reciterQuery,
                        onValueChange = { reciterQuery = it },
                        placeholder = { Text("ابحث بالاسم أو الدولة...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        filters.forEach { f ->
                            FilterChip(
                                selected = selectedFilter == f,
                                onClick = { selectedFilter = f },
                                label = { Text(f, maxLines = 1) }
                            )
                        }
                    }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filteredReciters, key = { it.id }) { reciter ->
                            val isCurrent = reciter.id == audioState.reciter.id
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.selectReciter(reciter)
                                        showReciterDialog = false
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isCurrent) {
                                    MaterialTheme.colorScheme.secondaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                border = if (isCurrent) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = reciter.arabicName,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = buildString {
                                                if (reciter.country.isNotBlank()) {
                                                    append(reciter.country)
                                                    append(" • ")
                                                }
                                                append(reciter.style)
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    if (isCurrent) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "القارئ الحالي",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showReciterDialog = false }) {
                    Text("إغلاق", color = MaterialTheme.colorScheme.primary)
                }
            }
        )
    }

    if (showRangeDialog) {
        var startStr by remember { mutableStateOf(audioState.currentAyahNumber.toString()) }
        var endStr by remember { mutableStateOf((audioState.currentAyahNumber + 4).coerceAtMost(audioState.totalAyahsInSurah).toString()) }
        var count by remember { mutableStateOf(3) }

        AlertDialog(
            onDismissRequest = { showRangeDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("أدوات الحفظ والتكرار", color = MaterialTheme.colorScheme.primary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RepeatMode.entries.forEach { mode ->
                            FilterChip(
                                selected = audioState.repeatMode == mode,
                                onClick = { viewModel.setRepeatMode(mode, count) },
                                label = { Text(mode.arabicLabel) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = startStr,
                            onValueChange = { if (it.all(Char::isDigit)) startStr = it },
                            label = { Text("من آية") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = endStr,
                            onValueChange = { if (it.all(Char::isDigit)) endStr = it },
                            label = { Text("إلى آية") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1, 3, 5, 10).forEach { c ->
                            FilterChip(
                                selected = count == c,
                                onClick = { count = c },
                                label = { Text("تكرار $c×") }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val s = startStr.toIntOrNull() ?: 1
                        val e = endStr.toIntOrNull() ?: s
                        viewModel.playAyahRange(audioState.surahNumber, s, e, count)
                        showRangeDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text("بدء التكرار", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRangeDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    if (showTimerDialog) {
        AlertDialog(
            onDismissRequest = { showTimerDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("مؤقت النوم التلقائي", color = MaterialTheme.colorScheme.primary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "إيقاف المؤقت", 15 to "15 دقيقة", 30 to "30 دقيقة", 45 to "45 دقيقة", 60 to "ساعة كاملة").forEach { (mins, label) ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.audioPlayer.setSleepTimer(mins)
                                    showTimerDialog = false
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(label, modifier = Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTimerDialog = false }) {
                    Text("إغلاق", color = MaterialTheme.colorScheme.primary)
                }
            }
        )
    }
}

@Composable
private fun PlayerActionTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(8.dp)
    ) {
        Surface(
            modifier = Modifier.size(52.dp),
            shape = CircleShape,
            color = if (active) AntiqueGold.copy(alpha = 0.22f) else ObsidianSurfaceVariant,
            border = BorderStroke(1.dp, if (active) SoftGold else BorderHairline)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (active) SoftGold else WarmIvoryText
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (active) SoftGold else WarmIvoryText
        )
    }
}
