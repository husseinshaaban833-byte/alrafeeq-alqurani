package com.example.mushafs.qatar

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.util.ArabicTextUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun QatarManagePagesTabContent(
    repo: QatarMushafRepository,
    metadata: QatarMushafMetadata,
    onMetadataChanged: (QatarMushafMetadata) -> Unit,
    onStatus: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var searchNumber by remember { mutableStateOf("") }
    var filterMode by remember { mutableIntStateOf(0) } // 0=all, 1=missing, 2=issues
    var previewRecord by remember { mutableStateOf<QatarPageRecord?>(null) }
    var reorderTarget by remember { mutableStateOf<QatarPageRecord?>(null) }
    var replacePageNumber by remember { mutableStateOf<Int?>(null) }

    val replaceLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val pNum = replacePageNumber
        if (uri != null && pNum != null) {
            scope.launch {
                val res = repo.importSingleUri(uri, forcedPageNumber = pNum, allowReplace = true)
                if (res.isSuccess) {
                    onMetadataChanged(repo.loadMetadata())
                    onStatus("تم استبدال الصفحة $pNum وحفظ نسخة احتياطية للتراجع عند الحاجة.")
                } else {
                    onStatus(res.exceptionOrNull()?.message ?: "فشل استبدال الصورة.")
                }
            }
        }
        replacePageNumber = null
    }

    val validation = remember(metadata) { QatarPageValidationAndSorter.validateForPublish(metadata) }
    val filteredPages = remember(metadata.pages, searchNumber, filterMode) {
        metadata.pages.filter { rec ->
            val matchNum = searchNumber.isBlank() || rec.pageNumber.toString().contains(searchNumber)
            val matchFilter = when (filterMode) {
                2 -> rec.isCorrupt || rec.reviewStatus != QatarPageReviewStatus.APPROVED
                else -> true
            }
            matchNum && matchFilter
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("المرفوعة: ${ArabicTextUtils.toArabicDigits(metadata.pages.size)}", fontWeight = FontWeight.Bold)
                Text("المطلوب: ${ArabicTextUtils.toArabicDigits(metadata.expectedPageCount)}")
                Text("الناقصة: ${ArabicTextUtils.toArabicDigits(validation.missingPages.size)}", color = if (validation.missingPages.isNotEmpty()) QatarMushafColors.MutedError else QatarMushafColors.VerifiedGreen)
            }
        }
        item {
            OutlinedTextField(
                value = searchNumber,
                onValueChange = { searchNumber = it.filter(Char::isDigit) },
                label = { Text("بحث برقم الصفحة") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = filterMode == 0, onClick = { filterMode = 0 }, label = { Text("الكل") })
                FilterChip(selected = filterMode == 1, onClick = { filterMode = 1 }, label = { Text("الناقصة (${validation.missingPages.size})") })
                FilterChip(selected = filterMode == 2, onClick = { filterMode = 2 }, label = { Text("بحاجة مراجعة") })
            }
        }

        if (filterMode == 1) {
            if (validation.missingPages.isEmpty()) {
                item { Text("لا توجد صفحات ناقصة حالياً.") }
            } else {
                items(validation.missingPages) { missingPage ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, QatarMushafColors.MutedError.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("صفحة مفقودة: ${ArabicTextUtils.toArabicDigits(missingPage)}", fontWeight = FontWeight.Bold)
                            OutlinedButton(onClick = {
                                replacePageNumber = missingPage
                                replaceLauncher.launch(arrayOf("image/png", "image/jpeg", "image/webp"))
                            }) { Text("رفع الصفحة") }
                        }
                    }
                }
            }
        } else {
            items(filteredPages, key = { "${it.pageNumber}_${it.fileName}" }) { rec ->
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { previewRecord = rec },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AsyncImage(
                            model = repo.getThumbFile(rec),
                            contentDescription = "ص ${rec.pageNumber}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(width = 48.dp, height = 64.dp)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("صفحة ${ArabicTextUtils.toArabicDigits(rec.pageNumber)} (${rec.fileName})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                            Text("${rec.widthPx}×${rec.heightPx} • ${rec.reviewStatus.arabicLabel}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = {
                            onMetadataChanged(repo.setPageReviewStatus(rec.pageNumber, QatarPageReviewStatus.APPROVED))
                        }) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "اعتماد الصفحة", tint = if (rec.reviewStatus == QatarPageReviewStatus.APPROVED) QatarMushafColors.VerifiedGreen else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = {
                            replacePageNumber = rec.pageNumber
                            replaceLauncher.launch(arrayOf("image/png", "image/jpeg", "image/webp"))
                        }) {
                            Icon(Icons.Filled.UploadFile, contentDescription = "استبدال")
                        }
                        IconButton(onClick = { reorderTarget = rec }) {
                            Icon(Icons.Filled.SwapHoriz, contentDescription = "إعادة ترتيب")
                        }
                        if (rec.hasBackup) {
                            IconButton(onClick = {
                                repo.rollbackPageFromBackup(rec.pageNumber)
                                    .onSuccess {
                                        onMetadataChanged(it)
                                        onStatus("تم التراجع واسترجاع النسخة الاحتياطية للصفحة ${rec.pageNumber}.")
                                    }
                            }) {
                                Icon(Icons.Filled.Restore, contentDescription = "تراجع عن التحديث")
                            }
                        }
                        IconButton(onClick = {
                            onMetadataChanged(repo.deletePage(rec.pageNumber))
                            onStatus("تم حذف الصفحة ${rec.pageNumber}.")
                        }) {
                            Icon(Icons.Filled.Delete, contentDescription = "حذف", tint = QatarMushafColors.MutedError)
                        }
                    }
                }
            }
        }
    }

    previewRecord?.let { rec ->
        Dialog(onDismissRequest = { previewRecord = null }) {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("معاينة صفحة ${ArabicTextUtils.toArabicDigits(rec.pageNumber)}", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    AsyncImage(
                        model = repo.getPageFile(rec),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().height(420.dp)
                    )
                    TextButton(onClick = { previewRecord = null }) { Text("إغلاق") }
                }
            }
        }
    }

    reorderTarget?.let { rec ->
        var newNum by remember { mutableStateOf(rec.pageNumber.toString()) }
        AlertDialog(
            onDismissRequest = { reorderTarget = null },
            title = { Text("نقل/تبديل رقم الصفحة ${rec.pageNumber}") },
            text = {
                OutlinedTextField(
                    value = newNum,
                    onValueChange = { newNum = it.filter(Char::isDigit) },
                    label = { Text("رقم الصفحة الجديد") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val target = newNum.toIntOrNull()
                    if (target != null) {
                        repo.reorderPage(rec.pageNumber, target)
                            .onSuccess {
                                onMetadataChanged(it)
                                onStatus("تم تحديث ترتيب الصفحة إلى $target.")
                            }
                    }
                    reorderTarget = null
                }) { Text("تحديث") }
            },
            dismissButton = { TextButton(onClick = { reorderTarget = null }) { Text("إلغاء") } }
        )
    }
}

@Composable
internal fun QatarIndexingTabContent(
    repo: QatarMushafRepository,
    metadata: QatarMushafMetadata,
    onMetadataChanged: (QatarMushafMetadata) -> Unit,
    onStatus: (String) -> Unit
) {
    var mode by remember { mutableIntStateOf(0) } // 0 = surahs, 1 = ajza
    var editingSurah by remember { mutableStateOf<QatarSurahIndexEntry?>(null) }
    var editingJuz by remember { mutableStateOf<QatarJuzIndexEntry?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, QatarMushafColors.QuietGold.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("مطابقة فهرسة مصحف قطر", fontWeight = FontWeight.Bold)
                    Text(
                        "اربط كل سورة وجزء برقم صفحة بدايته الفعلي في نسخة مصحف قطر المرفوعة قبل اعتماد الفهرسة والنشر.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = metadata.indexData.isVerified,
                            onCheckedChange = { checked ->
                                onMetadataChanged(
                                    repo.saveMetadata(metadata.copy(indexData = metadata.indexData.copy(isVerified = checked)))
                                )
                                onStatus(if (checked) "تم تأكيد مراجعة الفهرسة." else "تم إلغاء تأكيد الفهرسة.")
                            }
                        )
                        Text("أُقر بمراجعة مطابقة الفهرسة للنسخة المصورة", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = mode == 0, onClick = { mode = 0 }, label = { Text("السور (١١٤)") })
                        FilterChip(selected = mode == 1, onClick = { mode = 1 }, label = { Text("الأجزاء (٣٠)") })
                    }
                }
            }
        }

        if (mode == 0) {
            items(metadata.indexData.surahs, key = { it.surahNumber }) { entry ->
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { editingSurah = entry },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${ArabicTextUtils.toArabicDigits(entry.surahNumber)}. سورة ${entry.arabicName}")
                        Text(
                            text = if (entry.startPage > 0) "ص ${ArabicTextUtils.toArabicDigits(entry.startPage)}" else "غير محددة",
                            color = if (entry.startPage > 0) QatarMushafColors.VerifiedGreen else QatarMushafColors.MutedError
                        )
                    }
                }
            }
        } else {
            items(metadata.indexData.ajza, key = { it.juzNumber }) { entry ->
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { editingJuz = entry },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(entry.arabicTitle)
                        Text(
                            text = if (entry.startPage > 0) "ص ${ArabicTextUtils.toArabicDigits(entry.startPage)}" else "غير محددة",
                            color = if (entry.startPage > 0) QatarMushafColors.VerifiedGreen else QatarMushafColors.MutedError
                        )
                    }
                }
            }
        }
    }

    editingSurah?.let { s ->
        var value by remember { mutableStateOf(if (s.startPage > 0) s.startPage.toString() else "") }
        AlertDialog(
            onDismissRequest = { editingSurah = null },
            title = { Text("صفحة بداية سورة ${s.arabicName}") },
            text = {
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it.filter(Char::isDigit) },
                    label = { Text("رقم الصفحة") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val p = value.toIntOrNull() ?: 0
                    val updated = metadata.indexData.surahs.map {
                        if (it.surahNumber == s.surahNumber) it.copy(startPage = p) else it
                    }
                    onMetadataChanged(repo.saveMetadata(metadata.copy(indexData = metadata.indexData.copy(surahs = updated))))
                    editingSurah = null
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { editingSurah = null }) { Text("إلغاء") } }
        )
    }

    editingJuz?.let { j ->
        var value by remember { mutableStateOf(if (j.startPage > 0) j.startPage.toString() else "") }
        AlertDialog(
            onDismissRequest = { editingJuz = null },
            title = { Text("صفحة بداية ${j.arabicTitle}") },
            text = {
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it.filter(Char::isDigit) },
                    label = { Text("رقم الصفحة") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val p = value.toIntOrNull() ?: 0
                    val updated = metadata.indexData.ajza.map {
                        if (it.juzNumber == j.juzNumber) it.copy(startPage = p) else it
                    }
                    onMetadataChanged(repo.saveMetadata(metadata.copy(indexData = metadata.indexData.copy(ajza = updated))))
                    editingJuz = null
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { editingJuz = null }) { Text("إلغاء") } }
        )
    }
}

@Composable
internal fun QatarReviewAndPublishTabContent(
    repo: QatarMushafRepository,
    metadata: QatarMushafMetadata,
    onMetadataChanged: (QatarMushafMetadata) -> Unit,
    onStatus: (String) -> Unit
) {
    val report = remember(metadata) { QatarPageValidationAndSorter.validateForPublish(metadata) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, if (report.canPublish) QatarMushafColors.VerifiedGreen else QatarMushafColors.QuietGold)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (report.canPublish) "جميع الفحوص الأساسية ناجحة — جاهز للنشر" else "تقرير الفحص قبل النشر (${report.issues.size} ملاحظات)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (report.canPublish) QatarMushafColors.VerifiedGreen else QatarMushafColors.MutedError
                    )
                    Text("المرفوع: ${report.totalUploaded} / ${report.expectedTotal} • الناقصة: ${report.missingPages.size} • المكررة: ${report.duplicatePageNumbers.size} • التالفة: ${report.corruptPages.size}", style = MaterialTheme.typography.bodySmall)
                    report.issues.forEach { issue ->
                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.Error, contentDescription = null, tint = QatarMushafColors.MutedError, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                            Text(issue, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = metadata.rightsConfirmed,
                            onCheckedChange = {
                                onMetadataChanged(repo.saveMetadata(metadata.copy(rightsConfirmed = it)))
                            }
                        )
                        Text("أؤكد التحقق من حقوق استخدام ونشر صور مصحف قطر الأصلية", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = metadata.aiFreeConfirmed,
                            onCheckedChange = {
                                onMetadataChanged(repo.saveMetadata(metadata.copy(aiFreeConfirmed = it)))
                            }
                        )
                        Text("أؤكد عدم استخدام صور مولدة بالذكاء الاصطناعي وعدم تعديل النص القرآني", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        onMetadataChanged(
                            repo.saveMetadata(
                                metadata.copy(
                                    publishState = QatarPublishState.UNDER_REVIEW,
                                    lastReviewedMillis = System.currentTimeMillis()
                                )
                            )
                        )
                        onStatus("تم تحويل حالة مصحف قطر إلى «قيد المراجعة».")
                    },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("qatar_review_btn")
                ) {
                    Text("مراجعة المصحف")
                }
                Button(
                    enabled = report.canPublish,
                    onClick = {
                        onMetadataChanged(repo.saveMetadata(metadata.copy(publishState = QatarPublishState.PUBLISHED)))
                        onStatus("تم نشر مصحف قطر للمستخدمين بنجاح.")
                    },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("qatar_publish_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = QatarMushafColors.DeepEmerald,
                        contentColor = QatarMushafColors.WarmIvory
                    )
                ) {
                    Text("نشر المصحف", fontWeight = FontWeight.Bold)
                }
            }
            if (metadata.publishState == QatarPublishState.PUBLISHED) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        onMetadataChanged(repo.saveMetadata(metadata.copy(publishState = QatarPublishState.UNPUBLISHED)))
                        onStatus("تم إيقاف نشر مصحف قطر مؤقتاً مع الاحتفاظ بالصفحات والعلامات المرجعية.")
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("إيقاف النشر مؤقتاً")
                }
            }
        }
    }
}
