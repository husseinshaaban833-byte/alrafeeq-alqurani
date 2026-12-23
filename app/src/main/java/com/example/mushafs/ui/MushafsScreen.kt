package com.example.mushafs.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mushafs.core.MushafDefinition
import com.example.mushafs.core.MushafReadingPosition
import com.example.mushafs.core.MushafSourceType
import com.example.mushafs.core.MushafsRegistry
import com.example.mushafs.qatar.QatarMushafProfile
import com.example.mushafs.qatar.QatarMushafRuntimeState
import com.example.ui.CloudUiState
import com.example.ui.QuranViewModel
import com.example.ui.components.IslamicGeometricBackground
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.CalligraphyFontFamily
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.SoftGold
import com.example.util.ArabicTextUtils
import kotlinx.coroutines.launch

/**
 * Modular "المصاحف" (Mushafs) hub screen listing the built-in 604-page Mushaf
 * and all dynamically registered modular Mushafs (e.g. the 569-page PDF Mushaf).
 */
@Composable
fun MushafsScreen(
    viewModel: QuranViewModel,
    onBack: () -> Unit,
    onOpenBuiltinMushaf: () -> Unit,
    onOpenPluginMushaf: (mushafId: String, initialPage: Int?) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val activeMushafId by MushafsRegistry.observeActiveMushafId(context)
        .collectAsStateWithLifecycle(initialValue = MushafsRegistry.BUILTIN_MADINAH_ID)
    val pluginPositions by MushafsRegistry.observeAllPluginPositions(context)
        .collectAsStateWithLifecycle(initialValue = emptyMap())
    val pluginBookmarks by MushafsRegistry.observeAllPluginBookmarks(context)
        .collectAsStateWithLifecycle(initialValue = emptyList())

    val readingProgressState by viewModel.readingProgressState.collectAsStateWithLifecycle()
    val builtinProgress = (readingProgressState as? CloudUiState.Success)?.data
    val qatarMeta by QatarMushafRuntimeState.metadata.collectAsStateWithLifecycle()
    androidx.compose.runtime.LaunchedEffect(Unit) {
        QatarMushafRuntimeState.ensureLoaded(context)
    }
    val definitions = androidx.compose.runtime.remember(qatarMeta) { MushafsRegistry.allDefinitions }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("mushafs_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("mushafs_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "رجوع",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "المصاحف الشريفة",
                            fontFamily = CalligraphyFontFamily,
                            fontSize = 26.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${ArabicTextUtils.toArabicDigits(definitions.size)} مصاحف شريفة متاحة",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.size(48.dp))
                }
            }

            items(definitions, key = { it.id }) { def ->
                val isSelected = activeMushafId == def.id
                val pluginPos = pluginPositions[def.id]
                val bookmarkCount = pluginBookmarks.count { it.mushafId == def.id }

                val lastPositionLabel = if (def.sourceType == MushafSourceType.BUILTIN_TEXT) {
                    val surahName = builtinProgress?.lastSurahName?.ifBlank { "الفاتحة" } ?: "الفاتحة"
                    val page = (builtinProgress?.lastPageNumber ?: 1L).toInt()
                    val ayah = (builtinProgress?.lastAyahNumber ?: 1L).toInt()
                    "آخر موضع: سورة $surahName • ص ${ArabicTextUtils.toArabicDigits(page)} • آية ${ArabicTextUtils.toArabicDigits(ayah)}"
                } else {
                    if (def.id == QatarMushafProfile.MUSHAF_ID && def.totalPages <= 0) {
                        "غير منشور حالياً • اضغط لفتح لوحة المشرف ورفع الصفحات الأصلية"
                    } else if (pluginPos != null) {
                        "آخر موضع: سورة ${pluginPos.surahName} • ص ${ArabicTextUtils.toArabicDigits(pluginPos.pageNumber)} من ${ArabicTextUtils.toArabicDigits(def.totalPages)}"
                    } else {
                        "ابدأ القراءة من الصفحة ١ من ${ArabicTextUtils.toArabicDigits(def.totalPages)}"
                    }
                }

                MushafEditionCard(
                    definition = def,
                    isActive = isSelected,
                    lastPositionLabel = lastPositionLabel,
                    pluginPosition = pluginPos,
                    bookmarkCount = bookmarkCount,
                    onOpen = {
                        scope.launch {
                            MushafsRegistry.setActiveMushafId(context, def.id)
                        }
                        if (def.sourceType == MushafSourceType.BUILTIN_TEXT) {
                            onOpenBuiltinMushaf()
                        } else {
                            onOpenPluginMushaf(def.id, pluginPos?.pageNumber)
                        }
                    },
                    onSetActive = {
                        scope.launch {
                            MushafsRegistry.setActiveMushafId(context, def.id)
                        }
                    }
                )
            }

            item { Spacer(Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun MushafEditionCard(
    definition: MushafDefinition,
    isActive: Boolean,
    lastPositionLabel: String,
    pluginPosition: MushafReadingPosition?,
    bookmarkCount: Int,
    onOpen: () -> Unit,
    onSetActive: () -> Unit
) {
    val accent = Color(definition.accentColorHex)
    val gold = Color(definition.secondaryColorHex)
    val cardShape = RoundedCornerShape(20.dp)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("mushaf_card_${definition.id}"),
        shape = cardShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isActive) 1.6.dp else 1.dp,
            color = if (isActive) gold else MaterialTheme.colorScheme.outline
        ),
        shadowElevation = if (isActive) 6.dp else 2.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Ornamental gradient header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                accent.copy(alpha = 0.92f),
                                accent.copy(alpha = 0.65f),
                                Color(0xFF0A192F)
                            )
                        )
                    )
            ) {
                IslamicGeometricBackground(
                    modifier = Modifier.matchParentSize(),
                    lineColor = gold,
                    lineAlpha = 0.08f
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(52.dp),
                            shape = CircleShape,
                            color = gold.copy(alpha = 0.18f),
                            border = BorderStroke(1.2.dp, gold.copy(alpha = 0.8f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = when (definition.sourceType) {
                                        MushafSourceType.MODULAR_PDF -> Icons.Filled.PictureAsPdf
                                        MushafSourceType.MODULAR_IMAGES -> Icons.Filled.PhotoLibrary
                                        MushafSourceType.BUILTIN_TEXT -> Icons.AutoMirrored.Filled.MenuBook
                                    },
                                    contentDescription = definition.arabicTitle,
                                    tint = SoftGold,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = definition.arabicTitle,
                                fontFamily = CalligraphyFontFamily,
                                fontSize = 20.sp,
                                color = Color.White
                            )
                            Text(
                                text = "${definition.riwayah} • ${definition.badgeText}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SoftGold
                            )
                        }
                    }

                    if (isActive) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = gold,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "المصحف النشط",
                                    tint = DarkGoldText,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "النشط",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DarkGoldText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = definition.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = lastPositionLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (bookmarkCount > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bookmark,
                                    contentDescription = null,
                                    tint = gold,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = ArabicTextUtils.toArabicDigits(bookmarkCount),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.OfflinePin,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = when (definition.sourceType) {
                            MushafSourceType.MODULAR_PDF ->
                                "ملف PDF مدمج • يدعم الوضع الأفقي وصفحتين متقابلتين وملء الشاشة والوضع السينمائي"
                            MushafSourceType.MODULAR_IMAGES ->
                                if (definition.id == QatarMushafProfile.MUSHAF_ID) {
                                    "صور أصلية معتمدة لمصحف قطر • نظام رفع وإدارة وفحص ونشر مستقل بدون افتراض ٦٠٤ صفحة"
                                } else {
                                    "صور صفحات كاملة (٦٠٤ صفحة) مطابقة للمصحف الورقي • تمرير من اليمين لليسار وحفظ أوفلاين"
                                }
                            MushafSourceType.BUILTIN_TEXT ->
                                "مصحف تفاعلي • يدعم التفاسير والخطوط والزخارف"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpen,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("mushaf_open_btn_${definition.id}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AntiqueGold,
                            contentColor = DarkGoldText
                        )
                    ) {
                        Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (pluginPosition != null && pluginPosition.pageNumber > 1) {
                                "متابعة القراءة"
                            } else {
                                "فتح المصحف"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (!isActive) {
                        OutlinedButton(
                            onClick = onSetActive,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("mushaf_activate_btn_${definition.id}"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                        ) {
                            Text("تعيين كافتراضي")
                        }
                    }
                }
            }
        }
    }
}
