package com.example.muezzin.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.muezzin.AdhanPlaybackState
import com.example.muezzin.DownloadState
import com.example.muezzin.MuezzinAudioCatalog
import com.example.muezzin.MuezzinCatalogItem
import com.example.muezzin.MuezzinCategory
import com.example.muezzin.MuezzinDownloadInfo
import com.example.muezzin.MuezzinUiState
import com.example.muezzin.PrayerId
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.DarkGoldText

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MuezzinLibraryTab(
    state: MuezzinUiState,
    playback: AdhanPlaybackState,
    downloadedTotalBytes: Long,
    onSetDefaultMuezzin: (String) -> Unit,
    onSetPrayerMuezzin: (PrayerId, String?) -> Unit,
    onPreview: (String) -> Unit,
    onStop: () -> Unit,
    onDownload: (String) -> Unit,
    onDelete: (String) -> Unit,
    onDeleteAll: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onRespectDndChange: (Boolean) -> Unit,
    onLockScreenChange: (Boolean) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(MuezzinCategory.ALL) }
    val filtered = remember(selectedCategory) {
        if (selectedCategory == MuezzinCategory.ALL) MuezzinAudioCatalog.items
        else MuezzinAudioCatalog.items.filter { it.category == selectedCategory }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Transparency & licensing note
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
            border = BorderStroke(0.8.dp, AntiqueGold.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Filled.Info, contentDescription = null, tint = AntiqueGold, modifier = Modifier.size(20.dp))
                Text(
                    text = "شفافية المصادر والتراخيص: تتوفر نغمات أصلية مدمجة تعمل بدون إنترنت دائمًا. الأصوات الخارجية اختيارية وتُحمَّل فقط عند طلبك داخل مساحة التطبيق الخاصة، مع بديل فوري بالنغمة المدمجة عند تعذّر الاتصال.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Audio volume & system behavior settings
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("مستوى صوت الأذان (ضمن حدود النظام)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Text("${(state.preferences.adhanVolumeFraction * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = state.preferences.adhanVolumeFraction,
                    onValueChange = onVolumeChange,
                    valueRange = 0.1f..1f,
                    modifier = Modifier.testTag("muezzin_volume_slider")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("احترام الصمت وعدم الإزعاج (DND)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text("يتحوّل لإشعار صامت عند تفعيل الصمت أو وجود مكالمة", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = state.preferences.respectSilentAndDnd,
                        onCheckedChange = onRespectDndChange,
                        modifier = Modifier.testTag("muezzin_respect_dnd_switch")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("إشعار على شاشة القفل مع أزرار التحكم", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text("يقيّد نظام Android فتح الشاشة الكاملة قسريًا في الخلفية، لذا يظهر إشعار عالي الأولوية", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = state.preferences.showLockScreenNotification,
                        onCheckedChange = onLockScreenChange,
                        modifier = Modifier.testTag("muezzin_lockscreen_switch")
                    )
                }
            }
        }

        // Category chips
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MuezzinCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat.arabicLabel) },
                    modifier = Modifier.testTag("muezzin_cat_${cat.name.lowercase()}")
                )
            }
        }

        // Storage summary if any external files downloaded
        if (downloadedTotalBytes > 0L) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "المساحة المستخدمة للصوتيات المحمّلة: ${MuezzinAudioCatalog.formatBytesArabic(downloadedTotalBytes)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = onDeleteAll) {
                    Text("حذف الكل", color = MaterialTheme.colorScheme.error)
                }
            }
        }

        // Muezzin cards
        filtered.forEach { item ->
            val info = state.downloadMap[item.id] ?: MuezzinDownloadInfo(item.id)
            val isDefault = state.preferences.defaultMuezzinId == item.id
            val isPlayingThis = playback.isPlaying && playback.muezzinId == item.id
            MuezzinLibraryCard(
                item = item,
                downloadInfo = info,
                isDefault = isDefault,
                isPlaying = isPlayingThis,
                onPreview = { onPreview(item.id) },
                onStop = onStop,
                onSetDefault = { onSetDefaultMuezzin(item.id) },
                onDownload = { onDownload(item.id) },
                onDelete = { onDelete(item.id) }
            )
        }

        // Per-Prayer Muezzin Assignment
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "تخصيص مؤذن لكل صلاة",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                PrayerId.obligatoryPrayers.forEach { prayer ->
                    PerPrayerMuezzinRow(
                        prayerId = prayer,
                        overrideId = state.preferences.configFor(prayer).muezzinId,
                        defaultId = state.preferences.defaultMuezzinId,
                        onSelect = { onSetPrayerMuezzin(prayer, it) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MuezzinLibraryCard(
    item: MuezzinCatalogItem,
    downloadInfo: MuezzinDownloadInfo,
    isDefault: Boolean,
    isPlaying: Boolean,
    onPreview: () -> Unit,
    onStop: () -> Unit,
    onSetDefault: () -> Unit,
    onDownload: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("muezzin_item_${item.id}"),
        shape = RoundedCornerShape(16.dp),
        color = if (isDefault) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (isDefault) 1.3.dp else 0.8.dp, if (isDefault) AntiqueGold else MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text(item.nameArabic, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Text(item.subtitleArabic, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${item.category.arabicLabel} • ${item.estimatedSizeLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(item.sourceNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f))
                }
                if (isDefault) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = "المؤذن الافتراضي", tint = AntiqueGold)
                }
            }

            if (downloadInfo.state == DownloadState.DOWNLOADING) {
                LinearProgressIndicator(
                    progress = { (downloadInfo.progressPercent / 100f).coerceIn(0.05f, 1f) },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("جاري التحميل... ${downloadInfo.progressPercent}%", style = MaterialTheme.typography.labelSmall)
            }
            if (downloadInfo.state == DownloadState.ERROR && !downloadInfo.errorMessage.isNullOrBlank()) {
                Text(downloadInfo.errorMessage, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { if (isPlaying) onStop() else onPreview() },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("muezzin_preview_${item.id}"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isPlaying) "إيقاف" else "معاينة")
                }

                Button(
                    onClick = onSetDefault,
                    enabled = !isDefault,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("muezzin_set_default_${item.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AntiqueGold,
                        contentColor = DarkGoldText
                    )
                ) {
                    Text(if (isDefault) "معتمد" else "اعتماد افتراضي", maxLines = 1)
                }

                if (!item.isBuiltInTone) {
                    when (downloadInfo.state) {
                        DownloadState.DOWNLOADED -> {
                            IconButton(
                                onClick = onDelete,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("muezzin_delete_${item.id}")
                            ) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "حذف الملف المحمّل", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        DownloadState.DOWNLOADING -> Unit
                        else -> {
                            IconButton(
                                onClick = onDownload,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("muezzin_download_${item.id}")
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = "تحميل للاستخدام أوفلاين", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PerPrayerMuezzinRow(
    prayerId: PrayerId,
    overrideId: String?,
    defaultId: String,
    onSelect: (String?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val display = if (overrideId == null) {
        "الافتراضي (${MuezzinAudioCatalog.findById(defaultId).nameArabic.substringBefore(" (")})"
    } else {
        MuezzinAudioCatalog.findById(overrideId).nameArabic.substringBefore(" (")
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(prayerId.arabicName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        Column {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.height(48.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(display, maxLines = 1)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DropdownMenuItem(
                    text = { Text("استخدام الافتراضي") },
                    onClick = {
                        expanded = false
                        onSelect(null)
                    }
                )
                MuezzinAudioCatalog.items.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(item.nameArabic) },
                        onClick = {
                            expanded = false
                            onSelect(item.id)
                        }
                    )
                }
            }
        }
    }
}
