package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ArabicFontChoice
import com.example.data.model.ArabicFontWeightChoice
import com.example.data.model.IslamicFrameStyle
import com.example.data.model.ReaderTheme
import com.example.ui.QuranViewModel
import com.example.ui.components.IslamicOrnamentalFrame
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.CustomBackgroundSwatches
import com.example.ui.theme.MutedSandText
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceVariant
import com.example.ui.theme.SoftGold
import com.example.ui.theme.WarmIvoryText
import com.example.ui.theme.previewSwatchColor
import com.example.ui.theme.toComposeWeight
import com.example.ui.theme.toFontFamily
import com.example.ui.theme.toPalette
import com.example.util.ArabicTextUtils

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ArabicDesignCustomizationSection(
    viewModel: QuranViewModel
) {
    val selectedFont by viewModel.arabicFont.collectAsStateWithLifecycle()
    val selectedWeight by viewModel.arabicFontWeight.collectAsStateWithLifecycle()
    val fontSizeSp by viewModel.fontSizeSp.collectAsStateWithLifecycle()
    val readerTheme by viewModel.readerTheme.collectAsStateWithLifecycle()
    val customBgColorArgb by viewModel.customBgColorArgb.collectAsStateWithLifecycle()
    val frameStyle by viewModel.frameStyle.collectAsStateWithLifecycle()

    val palette = readerTheme.toPalette(customBgColorArgb)
    val activeFontFamily = selectedFont.toFontFamily()
    val activeFontWeight = selectedWeight.toComposeWeight()

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Live Preview Card inside active background & ornamental frame
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("design_live_preview_card"),
            shape = RoundedCornerShape(22.dp),
            color = palette.background,
            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f))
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
                    Text(
                        text = "معاينة التصميم المباشرة",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.accent
                    )
                    Text(
                        text = "${selectedFont.arabicLabel} • ${selectedWeight.arabicLabel} • ${ArabicTextUtils.toArabicDigits(fontSizeSp)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }

                IslamicOrnamentalFrame(
                    frameStyle = frameStyle,
                    palette = palette,
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                            style = com.example.ui.theme.quranTextStyle(
                                fontFamily = activeFontFamily,
                                fontWeight = activeFontWeight,
                                fontSize = fontSizeSp.sp,
                                lineHeight = (fontSizeSp * 1.96f).sp,
                                textAlign = TextAlign.Center,
                                color = palette.accent
                            )
                        )
                        Text(
                            text = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ ﴿٢﴾",
                            style = com.example.ui.theme.quranTextStyle(
                                fontFamily = activeFontFamily,
                                fontWeight = activeFontWeight,
                                fontSize = fontSizeSp.sp,
                                lineHeight = (fontSizeSp * 1.96f).sp,
                                textAlign = TextAlign.Center,
                                color = palette.textPrimary
                            )
                        )
                    }
                }
            }
        }

        // Section 1: اختيار الخط العربي
        DesignSectionCard(title = "١. اختيار الخط العربي") {
            ArabicFontChoice.entries.forEach { font ->
                val isSelected = selectedFont == font
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.setArabicFont(font) }
                        .testTag("font_choice_${font.name.lowercase()}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        width = if (isSelected) 1.3.dp else 0.8.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = font.arabicLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = font.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "وَلَقَدْ يَسَّرْنَا الْقُرْآنَ لِلذِّكْرِ",
                                style = com.example.ui.theme.quranTextStyle(
                                    fontFamily = font.toFontFamily(),
                                    fontWeight = activeFontWeight,
                                    fontSize = 18.sp,
                                    lineHeight = 35.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            )
                        }
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "محدد",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 2: أوزان وأحجام الخطوط
        DesignSectionCard(title = "٢. وزن وحجم الخط") {
            Text(
                text = "سُمك ووزن الخط",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ArabicFontWeightChoice.entries.forEach { weight ->
                    val isSelected = selectedWeight == weight
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.setArabicFontWeight(weight) },
                        modifier = Modifier.testTag("font_weight_${weight.name.lowercase()}"),
                        label = {
                            Text(
                                text = weight.arabicLabel,
                                fontWeight = weight.toComposeWeight()
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.FormatSize, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(
                        text = "حجم الخط: ${ArabicTextUtils.toArabicDigits(fontSizeSp)} درجة",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { viewModel.setFontSizeSp((fontSizeSp - 2).coerceIn(18, 70)) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Text("أ-", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                    IconButton(
                        onClick = { viewModel.setFontSizeSp((fontSizeSp + 2).coerceIn(18, 70)) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Text("أ+", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }

            Slider(
                value = fontSizeSp.toFloat(),
                onValueChange = { viewModel.setFontSizeSp(it.toInt()) },
                valueRange = 18f..70f,
                modifier = Modifier.testTag("design_font_size_slider"),
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary
                )
            )
        }

        // Section 3: تغيير الخلفية أو اختيار لون مخصص
        DesignSectionCard(title = "٣. الخلفية وألوان المصحف") {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReaderTheme.entries.forEach { theme ->
                    val isSelected = readerTheme == theme
                    val swatch = theme.previewSwatchColor(customBgColorArgb)
                    Surface(
                        modifier = Modifier
                            .clickable { viewModel.setReaderTheme(theme) }
                            .testTag("theme_choice_${theme.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            width = if (isSelected) 1.3.dp else 0.8.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), CircleShape)
                            )
                            Text(
                                text = theme.arabicLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            if (readerTheme == ReaderTheme.CUSTOM_COLOR) {
                CustomBackgroundColorPicker(
                    currentColorArgb = customBgColorArgb,
                    onColorSelected = { viewModel.setCustomBgColor(it) }
                )
            }
        }

        // Section 4: اختيار الزخرفة والإطار
        DesignSectionCard(title = "٤. الزخرفة والإطار الإسلامي") {
            IslamicFrameStyle.entries.forEach { style ->
                val isSelected = frameStyle == style
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.setFrameStyle(style) }
                        .testTag("frame_choice_${style.name.lowercase()}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        width = if (isSelected) 1.3.dp else 0.8.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.width(76.dp)) {
                            IslamicOrnamentalFrame(
                                frameStyle = style,
                                palette = palette,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "آية",
                                        style = com.example.ui.theme.quranTextStyle(
                                            fontFamily = activeFontFamily,
                                            fontSize = 13.sp,
                                            lineHeight = 25.sp,
                                            textAlign = TextAlign.Center,
                                            color = palette.textPrimary
                                        )
                                    )
                                }
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = style.arabicLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = style.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (isSelected) {
                            Icon(Icons.Filled.Check, contentDescription = "محدد", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = { viewModel.resetArabicDesignDefaults() },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("reset_arabic_design_button"),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
        ) {
            Icon(Icons.Filled.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.size(8.dp))
            Text("استعادة التصميم الافتراضي", color = MaterialTheme.colorScheme.primary)
        }

        Spacer(modifier = Modifier.height(60.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomBackgroundColorPicker(
    currentColorArgb: Long,
    onColorSelected: (Long) -> Unit
) {
    val activeColor = Color(currentColorArgb)
    val red = (activeColor.red * 255f).toInt().coerceIn(0, 255)
    val green = (activeColor.green * 255f).toInt().coerceIn(0, 255)
    val blue = (activeColor.blue * 255f).toInt().coerceIn(0, 255)
    val hexString = String.format("#%02X%02X%02X", red, green, blue)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Filled.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        "اختيار لون مخصص",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = hexString,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CustomBackgroundSwatches.forEach { swatchArgb ->
                    val isCurrent = swatchArgb == currentColorArgb
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { onColorSelected(swatchArgb) }
                            .padding(4.dp)
                            .clip(CircleShape)
                            .background(Color(swatchArgb))
                            .border(
                                width = if (isCurrent) 2.5.dp else 1.dp,
                                color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCurrent) {
                            val checkTint = if (Color(swatchArgb).red > 0.6f && Color(swatchArgb).green > 0.6f) {
                                Color(0xFF1A1D1F)
                            } else {
                                Color(0xFFF3EFE6)
                            }
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "لون مختار",
                                tint = checkTint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            RgbSliderRow(
                label = "أحمر",
                value = red,
                activeColor = Color(0xFFD96B6B),
                onChange = { newR ->
                    val argb = Color(newR / 255f, green / 255f, blue / 255f).toArgb().toLong() and 0xFFFFFFFFL
                    onColorSelected(argb)
                }
            )
            RgbSliderRow(
                label = "أخضر",
                value = green,
                activeColor = Color(0xFF52B788),
                onChange = { newG ->
                    val argb = Color(red / 255f, newG / 255f, blue / 255f).toArgb().toLong() and 0xFFFFFFFFL
                    onColorSelected(argb)
                }
            )
            RgbSliderRow(
                label = "أزرق",
                value = blue,
                activeColor = Color(0xFF5A9BD4),
                onChange = { newB ->
                    val argb = Color(red / 255f, green / 255f, newB / 255f).toArgb().toLong() and 0xFFFFFFFFL
                    onColorSelected(argb)
                }
            )
        }
    }
}

@Composable
private fun RgbSliderRow(
    label: String,
    value: Int,
    activeColor: Color,
    onChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "$label ($value)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(width = 66.dp, height = 20.dp)
        )
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.toInt().coerceIn(0, 255)) },
            valueRange = 0f..255f,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = activeColor,
                activeTrackColor = activeColor
            )
        )
    }
}

@Composable
private fun DesignSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.9.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}
