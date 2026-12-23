package com.example.mushafs.qatar

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.util.ArabicTextUtils
import kotlinx.coroutines.launch

@Composable
fun QatarMushafAdminDialog(
    repo: QatarMushafRepository,
    metadata: QatarMushafMetadata,
    onMetadataChanged: (QatarMushafMetadata) -> Unit,
    onPreviewReader: () -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val hasPasscode by repo.hasAdminPasscode.collectAsStateWithLifecycle(initialValue = false)
    var isUnlocked by remember { mutableStateOf(false) }
    var activeTab by remember { mutableIntStateOf(0) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
            color = MaterialTheme.colorScheme.background
        ) {
            if (!isUnlocked) {
                AdminPasscodeGate(
                    hasExistingPasscode = hasPasscode,
                    onSetup = { pin ->
                        scope.launch {
                            val ok = repo.setupAdminPasscode(pin)
                            if (ok) isUnlocked = true
                            else statusMessage = "يجب أن يتكون رمز المشرف من ٤ أرقام أو أحرف على الأقل."
                        }
                    },
                    onVerify = { pin ->
                        scope.launch {
                            val ok = repo.verifyAdminPasscode(pin)
                            if (ok) isUnlocked = true
                            else statusMessage = "رمز المشرف غير صحيح."
                        }
                    },
                    statusMessage = statusMessage,
                    onCancel = onDismiss
                )
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header
                    Surface(color = QatarMushafColors.DeepEmerald) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onDismiss, modifier = Modifier.testTag("qatar_admin_close_btn")) {
                                Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = QatarMushafColors.WarmIvory)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "لوحة المشرف — مصحف قطر المصوّر",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = QatarMushafColors.WarmIvory
                                )
                                Text(
                                    text = "${metadata.publishState.arabicLabel} • ${ArabicTextUtils.toArabicDigits(metadata.pages.size)} صفحة مرفوعة",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = QatarMushafColors.SoftGoldText
                                )
                            }
                            if (metadata.pages.isNotEmpty()) {
                                IconButton(onClick = onPreviewReader) {
                                    Icon(Icons.Filled.Visibility, contentDescription = "معاينة القارئ", tint = QatarMushafColors.QuietGold)
                                }
                            }
                        }
                    }

                    ScrollableTabRow(selectedTabIndex = activeTab, edgePadding = 12.dp) {
                        Tab(selected = activeTab == 0, onClick = { activeTab = 0 }, text = { Text("الرفع والإعداد") }, modifier = Modifier.testTag("qatar_admin_tab_upload"))
                        Tab(selected = activeTab == 1, onClick = { activeTab = 1 }, text = { Text("إدارة الصفحات") }, modifier = Modifier.testTag("qatar_admin_tab_pages"))
                        Tab(selected = activeTab == 2, onClick = { activeTab = 2 }, text = { Text("فهرسة السور والأجزاء") }, modifier = Modifier.testTag("qatar_admin_tab_index"))
                        Tab(selected = activeTab == 3, onClick = { activeTab = 3 }, text = { Text("الفحص والنشر") }, modifier = Modifier.testTag("qatar_admin_tab_publish"))
                    }

                    statusMessage?.let { msg ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(msg, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                                IconButton(onClick = { statusMessage = null }) {
                                    Icon(Icons.Filled.Close, contentDescription = "إخفاء", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    when (activeTab) {
                        0 -> QatarUploadTabContent(
                            repo = repo,
                            metadata = metadata,
                            onMetadataChanged = onMetadataChanged,
                            onStatus = { statusMessage = it }
                        )
                        1 -> QatarManagePagesTabContent(
                            repo = repo,
                            metadata = metadata,
                            onMetadataChanged = onMetadataChanged,
                            onStatus = { statusMessage = it }
                        )
                        2 -> QatarIndexingTabContent(
                            repo = repo,
                            metadata = metadata,
                            onMetadataChanged = onMetadataChanged,
                            onStatus = { statusMessage = it }
                        )
                        3 -> QatarReviewAndPublishTabContent(
                            repo = repo,
                            metadata = metadata,
                            onMetadataChanged = onMetadataChanged,
                            onStatus = { statusMessage = it }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminPasscodeGate(
    hasExistingPasscode: Boolean,
    statusMessage: String?,
    onSetup: (String) -> Unit,
    onVerify: (String) -> Unit,
    onCancel: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxSize().background(QatarMushafColors.DeepEmerald).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = QatarMushafColors.EmeraldSurface,
            border = BorderStroke(1.2.dp, QatarMushafColors.QuietGold.copy(alpha = 0.65f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Filled.Lock, contentDescription = null, tint = QatarMushafColors.QuietGold, modifier = Modifier.size(40.dp))
                Text(
                    text = if (hasExistingPasscode) "دخول المشرف المصرح له" else "إعداد رمز حماية المشرف",
                    style = MaterialTheme.typography.titleLarge,
                    color = QatarMushafColors.WarmIvory,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (hasExistingPasscode) {
                        "رفع وإدارة ونشر صفحات مصحف قطر محصور بالمشرف المصرح له فقط."
                    } else {
                        "أنشئ رمزاً محلياً لحماية لوحة رفع وإدارة صفحات مصحف قطر (يُحفظ مشفراً على الجهاز)."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = QatarMushafColors.SoftGoldText
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = { pin = it },
                    label = { Text("رمز المشرف (٤ خانات فأكثر)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("qatar_admin_pin_input")
                )
                statusMessage?.let {
                    Text(it, color = QatarMushafColors.SoftGoldText, style = MaterialTheme.typography.labelMedium)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("إلغاء", color = QatarMushafColors.WarmIvory)
                    }
                    Button(
                        onClick = { if (hasExistingPasscode) onVerify(pin) else onSetup(pin) },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("qatar_admin_pin_submit"),
                        colors = ButtonDefaults.buttonColors(containerColor = QatarMushafColors.QuietGold, contentColor = QatarMushafColors.DeepEmerald)
                    ) {
                        Text(if (hasExistingPasscode) "فتح اللوحة" else "حفظ وفتح", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QatarUploadTabContent(
    repo: QatarMushafRepository,
    metadata: QatarMushafMetadata,
    onMetadataChanged: (QatarMushafMetadata) -> Unit,
    onStatus: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var expectedPagesInput by remember(metadata.expectedPageCount) {
        mutableStateOf(if (metadata.expectedPageCount > 0) metadata.expectedPageCount.toString() else "")
    }
    var allowReplace by remember { mutableStateOf(false) }
    var queue by remember { mutableStateOf<List<QatarUploadQueueItem>>(emptyList()) }
    var progress by remember { mutableStateOf(QatarUploadProgress()) }

    val singleImageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val items = repo.inspectSelectedUris(listOf(uri))
                queue = items
            }
        }
    }
    val multiImageLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch { queue = repo.inspectSelectedUris(uris) }
        }
    }
    val folderLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { treeUri ->
        if (treeUri != null) {
            scope.launch {
                val uris = repo.listImagesInTreeUri(treeUri)
                queue = repo.inspectSelectedUris(uris)
                onStatus("تم العثور على ${uris.size} صورة داخل المجلد.")
            }
        }
    }
    val zipLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val res = repo.importZipUri(uri, allowReplace = allowReplace) { p -> progress = p }
                progress = res
                val updated = repo.loadMetadata()
                onMetadataChanged(updated)
                onStatus(res.message ?: "انتهى استيراد ملف ZIP.")
            }
        }
    }

    fun startQueueUpload(itemsToRun: List<QatarUploadQueueItem>) {
        if (itemsToRun.isEmpty() || progress.isRunning) return
        scope.launch {
            var done = 0
            var okCount = 0
            var failCount = 0
            var dupCount = 0
            val updatedQueue = queue.toMutableList()
            progress = QatarUploadProgress(isRunning = true, totalCount = itemsToRun.size)

            itemsToRun.forEach { item ->
                val idx = updatedQueue.indexOfFirst { it.id == item.id }
                if (idx >= 0) updatedQueue[idx] = updatedQueue[idx].copy(status = QatarUploadStatus.UPLOADING)
                queue = updatedQueue.toList()

                val uri = Uri.parse(item.sourceUri)
                val res = repo.importSingleUri(uri, forcedPageNumber = item.detectedPageNumber, allowReplace = allowReplace)
                done++
                if (res.isSuccess) {
                    okCount++
                    if (idx >= 0) updatedQueue[idx] = updatedQueue[idx].copy(status = QatarUploadStatus.SUCCESS, errorMessage = null)
                } else {
                    val msg = res.exceptionOrNull()?.message ?: "خطأ غير معروف"
                    if (msg.startsWith("DUPLICATE_PAGE")) {
                        dupCount++
                        if (idx >= 0) updatedQueue[idx] = updatedQueue[idx].copy(status = QatarUploadStatus.DUPLICATE, errorMessage = "رقم الصفحة مكرر")
                    } else {
                        failCount++
                        if (idx >= 0) updatedQueue[idx] = updatedQueue[idx].copy(status = QatarUploadStatus.FAILED, errorMessage = msg)
                    }
                }
                queue = updatedQueue.toList()
                progress = QatarUploadProgress(
                    isRunning = true,
                    processedCount = done,
                    totalCount = itemsToRun.size,
                    successCount = okCount,
                    failedCount = failCount,
                    duplicateCount = dupCount,
                    currentFileName = item.originalName
                )
            }
            val latest = repo.loadMetadata()
            onMetadataChanged(latest)
            progress = progress.copy(
                isRunning = false,
                message = "اكتمل الرفع: نجح $okCount • مكرر $dupCount • فشل $failCount"
            )
            onStatus(progress.message ?: "")
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, QatarMushafColors.QuietGold.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("العدد الفعلي لصفحات نسخة مصحف قطر", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = "لا يفترض النظام ٦٠٤ صفحات تلقائياً؛ أدخل العدد الفعلي المطابق للنسخة الأصلية التي سترفعها.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = expectedPagesInput,
                            onValueChange = { expectedPagesInput = it.filter(Char::isDigit) },
                            label = { Text("عدد الصفحات") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                val count = expectedPagesInput.toIntOrNull() ?: 0
                                if (count in 1..2000) {
                                    onMetadataChanged(repo.saveMetadata(metadata.copy(expectedPageCount = count)))
                                    onStatus("تم حفظ العدد الفعلي للصفحات: $count صفحة.")
                                } else {
                                    onStatus("أدخل عدداً صحيحاً بين ١ و ٢٠٠٠.")
                                }
                            },
                            modifier = Modifier.height(52.dp)
                        ) { Text("حفظ العدد") }
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("رفع صور الصفحات الأصلية (PNG / JPG / JPEG / WebP)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = allowReplace, onCheckedChange = { allowReplace = it })
                        Text("السماح باستبدال الصفحات الموجودة (مع أخذ نسخة احتياطية)", style = MaterialTheme.typography.bodySmall)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { singleImageLauncher.launch(arrayOf("image/png", "image/jpeg", "image/webp")) }) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("صورة واحدة")
                        }
                        OutlinedButton(onClick = { multiImageLauncher.launch(arrayOf("image/png", "image/jpeg", "image/webp")) }) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("عدة صور")
                        }
                        OutlinedButton(onClick = { folderLauncher.launch(null) }) {
                            Icon(Icons.Filled.FolderOpen, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("مجلد كامل")
                        }
                        OutlinedButton(onClick = { zipLauncher.launch(arrayOf("application/zip", "application/x-zip-compressed")) }) {
                            Icon(Icons.Filled.FolderZip, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("ملف ZIP")
                        }
                    }
                    Text(
                        text = "التخزين المستخدم: ${ArabicTextUtils.toArabicDigits((repo.getStorageUsedBytes() / (1024 * 1024)).toInt())} م.ب • التسمية الموحدة: page_001.jpg",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (progress.isRunning || progress.totalCount > 0) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LinearProgressIndicator(progress = { progress.fraction }, modifier = Modifier.fillMaxWidth())
                    Text(
                        text = if (progress.isRunning) {
                            "جاري الرفع: ${progress.currentFileName} (${progress.processedCount}/${progress.totalCount})"
                        } else {
                            progress.message ?: ""
                        },
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        if (queue.isNotEmpty()) {
            item {
                val failedItems = queue.filter { it.status == QatarUploadStatus.FAILED }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("الصور المحددة: ${ArabicTextUtils.toArabicDigits(queue.size)}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (failedItems.isNotEmpty()) {
                            OutlinedButton(onClick = { startQueueUpload(failedItems) }) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("إعادة الفاشلة")
                            }
                        }
                        Button(
                            onClick = { startQueueUpload(queue.filter { it.status != QatarUploadStatus.SUCCESS }) },
                            enabled = !progress.isRunning
                        ) { Text("بدء الرفع") }
                    }
                }
            }

            items(queue, key = { it.id }) { item ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AsyncImage(
                            model = Uri.parse(item.sourceUri),
                            contentDescription = item.originalName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(48.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.originalName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(
                                text = "الصفحة المكتشفة: ${item.detectedPageNumber ?: "غير محددة"} • ${item.status.arabicLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            item.errorMessage?.let {
                                Text(it, style = MaterialTheme.typography.labelSmall, color = QatarMushafColors.MutedError)
                            }
                        }
                    }
                }
            }
        }
    }
}
