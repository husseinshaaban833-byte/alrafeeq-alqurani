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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.AppThemePreset
import com.example.data.model.ArabicFontChoice
import com.example.data.model.BrowseMode
import com.example.data.model.CardCornerStyle
import com.example.data.model.IslamicFrameStyle
import com.example.data.model.LastReadBehavior
import com.example.data.model.QuranTextAlign
import com.example.data.model.ReaderTheme
import com.example.data.model.RecitationBgStyle
import com.example.data.model.SurahLoadMode
import com.example.ui.QuranViewModel
import com.example.ui.components.ClassicPreferenceActionRow
import com.example.ui.components.ClassicPreferenceCheckboxRow
import com.example.ui.components.ClassicPreferenceColorRow
import com.example.ui.components.HsvColorWheelPickerDialog
import com.example.ui.components.IslamicOrnamentalFrame
import com.example.ui.components.OutlinedQuranText
import com.example.ui.components.QuranFontSizeRadioDialog
import com.example.ui.components.QuranTextFrameSectionIcon
import com.example.ui.components.SettingsColorPickerRow
import com.example.ui.components.SettingsDropdownRow
import com.example.ui.components.SettingsSectionCard
import com.example.ui.components.SettingsSwitchRow
import com.example.ui.theme.CustomBackgroundSwatches
import com.example.ui.theme.SelectionHighlightSwatches
import com.example.ui.theme.previewSwatchColor
import com.example.ui.theme.toFontFamily
import com.example.ui.theme.toPalette
import com.example.util.ArabicTextUtils

@Composable
fun SettingsLivePreviewCard(
    settings: AppSettings,
    modifier: Modifier = Modifier
) {
    val palette = settings.readerTheme.toPalette(
        customColorArgb = settings.customBgColorArgb,
        isDarkMode = settings.isDarkMode,
        themePreset = settings.appThemePreset,
        textColorOverrideArgb = settings.quranTextColorArgb,
        selectionHighlightArgb = settings.selectionHighlightColorArgb
    )
    val fontFamily = settings.arabicFont.toFontFamily()
    val fontWeight = if (settings.isQuranTextBold) FontWeight.Bold else FontWeight.Normal
    val align = when (settings.quranTextAlign) {
        QuranTextAlign.JUSTIFY -> TextAlign.Justify
        QuranTextAlign.CENTER -> TextAlign.Center
        QuranTextAlign.START -> TextAlign.Start
    }
    val rawVerse = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ"
    val shownVerse = if (settings.showTashkeel) rawVerse else ArabicTextUtils.stripTashkeel(rawVerse)
    val annotated = buildAnnotatedString {
        append(
            ArabicTextUtils.buildTajweedAnnotatedText(
                text = shownVerse,
                baseColor = palette.textPrimary,
                fontChoice = settings.arabicFont,
                enableTajweed = settings.showTajweed
            )
        )
        if (settings.showAyahNumbers) {
            withStyle(SpanStyle(color = palette.accent, fontWeight = FontWeight.Bold)) {
                append(" ﴿٢﴾")
            }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_live_preview_card"),
        shape = MaterialTheme.shapes.large,
        color = palette.background,
        border = BorderStroke(1.2.dp, palette.accent.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "معاينة فورية للمصحف والثيم",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.accent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${settings.appThemePreset.arabicLabel} • ${if (settings.isDarkMode) "ليلي" else "نهاري"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
            }

            IslamicOrnamentalFrame(
                frameStyle = if (settings.showDecorativeBg) settings.frameStyle else IslamicFrameStyle.NONE,
                palette = palette,
                shape = MaterialTheme.shapes.medium,
                showBackgroundPattern = settings.showDecorativeBg
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(settings.displayDensity.cardPaddingDp.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedQuranText(
                        annotatedText = annotated,
                        fontFamily = fontFamily,
                        fontWeight = fontWeight,
                        fontSize = settings.fontSizeSp.sp,
                        lineHeight = (settings.fontSizeSp * settings.displayDensity.lineHeightMultiplier).sp,
                        textAlign = align,
                        showOutline = settings.showLetterOutline,
                        outlineColor = Color(settings.letterOutlineColorArgb)
                    )
                    if (settings.showTafsirUnderAyah) {
                        Text(
                            text = "${settings.selectedTafsirEdition.arabicLabel}: الثناء الكامل لله مالك المخلوقات ومربيها.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontSize = settings.tafsirFontSizeSp.sp,
                            color = palette.textSecondary
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DisplayAppearanceSettingsSection(
    settings: AppSettings,
    viewModel: QuranViewModel,
    expanded: Boolean,
    onToggleExpand: () -> Unit
) {
    SettingsSectionCard(
        title = "١. العرض والمظهر",
        subtitle = "الثيم، الوضع الليلي، التصفح، خلفيات القراءة والتلاوة",
        icon = Icons.Filled.DisplaySettings,
        expanded = expanded,
        onToggleExpand = onToggleExpand,
        testTag = "section_display_appearance"
    ) {
        SettingsSwitchRow(
            title = "إضاءة الخلفية (إبقاء الشاشة مضاءة)",
            subtitle = "منع انطفاء الشاشة أثناء القراءة أو الاستماع للتلاوة",
            checked = settings.keepScreenOn,
            onCheckedChange = viewModel::setKeepScreenOn,
            testTag = "setting_keep_screen_on"
        )

        SettingsDropdownRow(
            title = "اختيار لغة الواجهة",
            selectedLabel = settings.appLanguage.arabicLabel,
            options = AppLanguage.entries.map { it to it.arabicLabel },
            onSelect = viewModel::setAppLanguage,
            testTag = "setting_app_language"
        )

        SettingsDropdownRow(
            title = "طريقة التصفح",
            subtitle = settings.browseMode.description,
            selectedLabel = settings.browseMode.arabicLabel,
            options = BrowseMode.entries.map { it to it.arabicLabel },
            onSelect = viewModel::setBrowseMode,
            testTag = "setting_browse_mode"
        )

        SettingsDropdownRow(
            title = "طريقة تحميل السور",
            subtitle = settings.surahLoadMode.description,
            selectedLabel = settings.surahLoadMode.arabicLabel,
            options = SurahLoadMode.entries.map { it to it.arabicLabel },
            onSelect = viewModel::setSurahLoadMode,
            testTag = "setting_surah_load_mode"
        )

        SettingsDropdownRow(
            title = "آخر موضع للقراءة",
            selectedLabel = settings.lastReadBehavior.arabicLabel,
            options = LastReadBehavior.entries.map { it to it.arabicLabel },
            onSelect = viewModel::setLastReadBehavior,
            testTag = "setting_last_read_behavior"
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

        SettingsSwitchRow(
            title = "الوضع الليلي / وضع القراءة الليلية",
            subtitle = "التبديل الفوري بين الوضع الفاتح والوضع الداكن المريح للعين",
            checked = settings.isDarkMode,
            onCheckedChange = viewModel::setDarkMode,
            testTag = "setting_dark_mode"
        )

        SettingsSwitchRow(
            title = "إظهار الخلفية الزخرفية",
            subtitle = "زخارف إسلامية هادئة في البطاقات وصفحات المصحف",
            checked = settings.showDecorativeBg,
            onCheckedChange = viewModel::setShowDecorativeBg,
            testTag = "setting_decorative_bg"
        )

        Text(
            text = "اختيار الثيم العام للتطبيق",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppThemePreset.entries.forEach { preset ->
                val selected = settings.appThemePreset == preset
                Surface(
                    modifier = Modifier
                        .clickable { viewModel.setAppThemePreset(preset) }
                        .testTag("theme_preset_${preset.name.lowercase()}"),
                    shape = MaterialTheme.shapes.medium,
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 0.8.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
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
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(preset.primaryHex), Color(preset.accentHex))
                                    )
                                )
                        )
                        Text(
                            text = preset.arabicLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Text(
            text = "خلفية القراءة في المصحف",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ReaderTheme.entries.forEach { rTheme ->
                val selected = settings.readerTheme == rTheme
                val swatch = rTheme.previewSwatchColor(settings.customBgColorArgb, settings.isDarkMode)
                Surface(
                    modifier = Modifier
                        .clickable { viewModel.setReaderTheme(rTheme) }
                        .testTag("reader_bg_${rTheme.name.lowercase()}"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(
                        if (selected) 1.4.dp else 0.8.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(swatch)
                                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                        )
                        Text(rTheme.arabicLabel, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        if (settings.readerTheme == ReaderTheme.CUSTOM_COLOR) {
            SettingsColorPickerRow(
                title = "لون خلفية القراءة المخصص",
                subtitle = "اختر لوناً مخصصاً مريحاً لعينك",
                selectedColorArgb = settings.customBgColorArgb,
                swatches = CustomBackgroundSwatches,
                onColorSelected = viewModel::setCustomBgColor,
                testTag = "setting_custom_reader_bg"
            )
        }

        Text(
            text = "خلفية عرض التلاوة (المشغل الصوتي)",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RecitationBgStyle.entries.forEach { style ->
                val selected = settings.recitationBgStyle == style
                Surface(
                    modifier = Modifier
                        .clickable { viewModel.setRecitationBgStyle(style) }
                        .testTag("recitation_bg_${style.name.lowercase()}"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        if (selected) 2.dp else 0.8.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(style.startHex), Color(style.midHex), Color(style.endHex))
                                )
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (selected) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = Color(0xFFE0C78B), modifier = Modifier.size(16.dp))
                        }
                        Text(style.arabicLabel, style = MaterialTheme.typography.labelMedium, color = Color(0xFFF3EFE6))
                    }
                }
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

        Text(
            text = "خيارات عرض النص والبطاقات",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        SettingsSwitchRow(
            title = "إظهار أرقام الآيات",
            checked = settings.showAyahNumbers,
            onCheckedChange = viewModel::setShowAyahNumbers,
            testTag = "setting_show_ayah_numbers"
        )
        SettingsSwitchRow(
            title = "إظهار التشكيل الكامل",
            checked = settings.showTashkeel,
            onCheckedChange = viewModel::setShowTashkeel,
            testTag = "setting_show_tashkeel"
        )

        Text("محاذاة النص القرآني", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QuranTextAlign.entries.forEach { align ->
                FilterChip(
                    selected = settings.quranTextAlign == align,
                    onClick = { viewModel.setQuranTextAlign(align) },
                    label = { Text(align.arabicLabel) }
                )
            }
        }

        SettingsColorPickerRow(
            title = "لون تمييز وتحديد الآية",
            subtitle = "لون إبراز الآية النشطة أو المختارة",
            selectedColorArgb = settings.selectionHighlightColorArgb,
            swatches = SelectionHighlightSwatches,
            onColorSelected = viewModel::setSelectionHighlightColor,
            testTag = "setting_highlight_color"
        )

        Text("انحناء زوايا البطاقات", style = MaterialTheme.typography.labelLarge)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CardCornerStyle.entries.forEach { corner ->
                FilterChip(
                    selected = settings.cardCornerStyle == corner,
                    onClick = { viewModel.setCardCornerStyle(corner) },
                    label = { Text(corner.arabicLabel) }
                )
            }
        }

        SettingsDropdownRow(
            title = "نوع الخط العربي",
            subtitle = settings.arabicFont.subtitle,
            selectedLabel = settings.arabicFont.arabicLabel,
            options = ArabicFontChoice.entries.map { it to it.arabicLabel },
            onSelect = viewModel::setArabicFont,
            testTag = "setting_quran_font_family"
        )
    }
}

@Composable
fun QuranTypographySettingsSection(
    settings: AppSettings,
    viewModel: QuranViewModel,
    expanded: Boolean = true,
    onToggleExpand: () -> Unit = {}
) {
    var showFontSizeDialog by remember { mutableStateOf(false) }
    var showTextColorDialog by remember { mutableStateOf(false) }
    var showOutlineColorDialog by remember { mutableStateOf(false) }

    val effectiveTextColorArgb = if (settings.quranTextColorArgb == 0L) {
        0xFF000000L
    } else {
        settings.quranTextColorArgb
    }

    if (showFontSizeDialog) {
        QuranFontSizeRadioDialog(
            currentSizeSp = settings.fontSizeSp,
            onSelectSize = viewModel::setFontSizeSp,
            onDismiss = { showFontSizeDialog = false }
        )
    }

    if (showTextColorDialog) {
        HsvColorWheelPickerDialog(
            title = "اختيار لون",
            initialColorArgb = effectiveTextColorArgb,
            onConfirm = { pickedArgb ->
                viewModel.setQuranTextColor(pickedArgb)
                showTextColorDialog = false
            },
            onDismiss = { showTextColorDialog = false }
        )
    }

    if (showOutlineColorDialog) {
        HsvColorWheelPickerDialog(
            title = "اختيار لون",
            initialColorArgb = settings.letterOutlineColorArgb,
            onConfirm = { pickedArgb ->
                viewModel.setLetterOutlineColor(pickedArgb)
                showOutlineColorDialog = false
            },
            onDismiss = { showOutlineColorDialog = false }
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("section_quran_typography"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Classic Android Preference Category Header with square text-frame icon
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuranTextFrameSectionIcon(
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("quran_font_section_icon")
                )
                Text(
                    text = "خط القرآن الكريم",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            ClassicPreferenceActionRow(
                title = "حجم الخط",
                subtitle = "تعيين حجم الخط لنص القرآن الكريم",
                testTag = "setting_quran_font_size",
                onClick = { showFontSizeDialog = true }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

            ClassicPreferenceColorRow(
                title = "لون الخط",
                subtitle = "تعيين لون الخط لنص القرآن الكريم",
                previewColorArgb = effectiveTextColorArgb,
                testTag = "setting_quran_text_color",
                previewTag = "quran_text_color_preview_square",
                onClick = { showTextColorDialog = true }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

            ClassicPreferenceCheckboxRow(
                title = "حدود الأحرف",
                subtitle = "حدد هذا الخيار لتمكين رسم الحدود حول أحرف القرآن الكريم",
                checked = settings.showLetterOutline,
                testTag = "setting_letter_outline",
                checkboxTag = "setting_letter_outline_checkbox",
                onCheckedChange = viewModel::setShowLetterOutline
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

            ClassicPreferenceCheckboxRow(
                title = "الخط سميك",
                subtitle = "حدد هذا الخيار لإظهار النصوص الكريمة بالخط السميك",
                checked = settings.isQuranTextBold,
                testTag = "setting_quran_text_bold",
                checkboxTag = "setting_quran_text_bold_checkbox",
                onCheckedChange = viewModel::setQuranTextBold
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))

            ClassicPreferenceColorRow(
                title = "لون حدود الأحرف",
                subtitle = "يمكنك اختيار لون حدود المفضل في نص القرآن الكريم",
                previewColorArgb = settings.letterOutlineColorArgb,
                enabled = settings.showLetterOutline,
                testTag = "setting_letter_outline_color",
                previewTag = "letter_outline_color_preview_square",
                onClick = { showOutlineColorDialog = true }
            )
        }
    }
}
