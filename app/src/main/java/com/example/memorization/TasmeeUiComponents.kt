package com.example.memorization

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Ayah
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.DarkGoldText
import com.example.ui.theme.ReaderPalette
import com.example.util.ArabicTextUtils

object TasmeeAnnotatedTextBuilder {

    private const val PLACEHOLDER_PREFIX = "tasmee_ph_"
    private const val ACTIVE_PLACEHOLDER_PREFIX = "tasmee_ph_active_"

    fun formatTimerMmSs(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return "${ArabicTextUtils.toArabicDigits(mins).padStart(2, '٠')}:${ArabicTextUtils.toArabicDigits(secs).padStart(2, '٠')}"
    }

    fun buildPlaceholderMap(
        placeholderColor: Color,
        activePlaceholderColor: Color,
        fontSizeSp: Int
    ): Map<String, InlineTextContent> {
        val map = LinkedHashMap<String, InlineTextContent>(22)
        for (bucket in 2..12) {
            val widthSp = (bucket * fontSizeSp * 0.42f).coerceIn(22f, fontSizeSp * 4.5f).sp
            val heightSp = (fontSizeSp * 1.12f).sp
            map["$PLACEHOLDER_PREFIX$bucket"] = createLineInlineContent(
                widthSp = widthSp,
                heightSp = heightSp,
                lineColor = placeholderColor.copy(alpha = 0.55f),
                strokeFactor = 0.085f,
                fontSizeSp = fontSizeSp
            )
            map["$ACTIVE_PLACEHOLDER_PREFIX$bucket"] = createLineInlineContent(
                widthSp = widthSp,
                heightSp = heightSp,
                lineColor = activePlaceholderColor.copy(alpha = 0.85f),
                strokeFactor = 0.11f,
                fontSizeSp = fontSizeSp
            )
        }
        return map
    }

    private fun createLineInlineContent(
        widthSp: androidx.compose.ui.unit.TextUnit,
        heightSp: androidx.compose.ui.unit.TextUnit,
        lineColor: Color,
        strokeFactor: Float,
        fontSizeSp: Int
    ): InlineTextContent = InlineTextContent(
        placeholder = Placeholder(
            width = widthSp,
            height = heightSp,
            placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val y = size.height * 0.58f
            val strokePx = (fontSizeSp * strokeFactor * density).coerceIn(3f, 8f)
            drawLine(
                color = lineColor,
                start = Offset(3f, y),
                end = Offset((size.width - 3f).coerceAtLeast(4f), y),
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )
        }
    }

    fun buildBasmalaTasmeeText(
        basmalaTokens: List<TasmeeWordToken>,
        uiState: TasmeeUiState,
        showTashkeel: Boolean,
        confirmedColor: Color,
        activeColor: Color,
        placeholderColor: Color,
        fontSizeSp: Int
    ): Pair<AnnotatedString, Map<String, InlineTextContent>> {
        val placeholders = buildPlaceholderMap(placeholderColor, activeColor, fontSizeSp)
        val text = buildAnnotatedString {
            basmalaTokens.forEachIndexed { idx, token ->
                appendToken(
                    token = token,
                    uiState = uiState,
                    showTashkeel = showTashkeel,
                    confirmedColor = confirmedColor,
                    activeColor = activeColor
                )
                if (idx < basmalaTokens.lastIndex) {
                    append(" ")
                }
            }
        }
        return text to placeholders
    }

    fun buildAyahsTasmeeText(
        ayahs: List<Ayah>,
        tokensBySurahAyah: Map<String, List<TasmeeWordToken>>,
        uiState: TasmeeUiState,
        showTashkeel: Boolean,
        showAyahNumbers: Boolean,
        confirmedColor: Color,
        activeColor: Color,
        accentColor: Color,
        placeholderColor: Color,
        fontSizeSp: Int
    ): Pair<AnnotatedString, Map<String, InlineTextContent>> {
        val placeholders = buildPlaceholderMap(placeholderColor, activeColor, fontSizeSp)
        val annotated = buildAnnotatedString {
            ayahs.forEach { ayah ->
                val ayahTokens = tokensBySurahAyah["${ayah.surahNumber}_${ayah.numberInSurah}"].orEmpty()
                if (ayahTokens.isEmpty()) {
                    val plainText = if (showTashkeel) {
                        ArabicTextUtils.prepareForQuranDisplay(ayah.textUthmani)
                    } else {
                        ArabicTextUtils.stripTashkeel(ArabicTextUtils.prepareForQuranDisplay(ayah.textUthmani))
                    }
                    withStyle(SpanStyle(color = confirmedColor)) {
                        append(plainText)
                    }
                } else {
                    ayahTokens.forEachIndexed { idx, token ->
                        appendToken(
                            token = token,
                            uiState = uiState,
                            showTashkeel = showTashkeel,
                            confirmedColor = confirmedColor,
                            activeColor = activeColor
                        )
                        if (idx < ayahTokens.lastIndex) {
                            append(" ")
                        }
                    }
                }
                if (showAyahNumbers) {
                    withStyle(SpanStyle(color = accentColor, fontWeight = FontWeight.Bold)) {
                        append(" ﴿${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)}﴾ ")
                    }
                } else {
                    append(" ")
                }
            }
        }
        return annotated to placeholders
    }

    private fun AnnotatedString.Builder.appendToken(
        token: TasmeeWordToken,
        uiState: TasmeeUiState,
        showTashkeel: Boolean,
        confirmedColor: Color,
        activeColor: Color
    ) {
        if (!token.isSpeakable) {
            withStyle(SpanStyle(color = confirmedColor)) {
                append(ArabicTextUtils.prepareForQuranDisplay(token.rawWord))
            }
            return
        }

        when (uiState.visibilityFor(token.globalIndex)) {
            TasmeeWordVisibilityState.REVEALED_CONFIRMED -> {
                val wordText = if (showTashkeel) {
                    ArabicTextUtils.prepareForQuranDisplay(token.rawWord)
                } else {
                    ArabicTextUtils.stripTashkeel(ArabicTextUtils.prepareForQuranDisplay(token.rawWord))
                }
                withStyle(SpanStyle(color = confirmedColor)) {
                    append(wordText)
                }
            }

            TasmeeWordVisibilityState.CURRENT_ACTIVE -> {
                val wordText = if (showTashkeel) {
                    ArabicTextUtils.prepareForQuranDisplay(token.rawWord)
                } else {
                    ArabicTextUtils.stripTashkeel(ArabicTextUtils.prepareForQuranDisplay(token.rawWord))
                }
                withStyle(
                    SpanStyle(
                        color = activeColor,
                        background = activeColor.copy(alpha = 0.14f),
                        fontWeight = FontWeight.SemiBold
                    )
                ) {
                    append(wordText)
                }
            }

            TasmeeWordVisibilityState.HIDDEN_PLACEHOLDER -> {
                val bucket = token.baseLetterCount.coerceIn(2, 12)
                val prefix = if (token.globalIndex == uiState.activeWordIndex) {
                    ACTIVE_PLACEHOLDER_PREFIX
                } else {
                    PLACEHOLDER_PREFIX
                }
                appendInlineContent(
                    id = "$prefix$bucket",
                    alternateText = "ـ".repeat(bucket)
                )
            }
        }
    }
}

@Composable
fun TasmeeFloatingOverlay(
    uiState: TasmeeUiState,
    palette: ReaderPalette,
    isMushafReady: Boolean,
    zenMode: Boolean,
    onStartTasmeeClick: () -> Unit,
    onToggleMicOrStop: () -> Unit,
    onResumeListening: () -> Unit,
    onFinishAndSave: () -> Unit,
    onToggleDisplayMode: () -> Unit,
    onStepBack: () -> Unit,
    onRestart: () -> Unit,
    onOpenMistakes: () -> Unit,
    onOpenBookOptions: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isMushafReady) return

    Box(modifier = modifier.fillMaxSize()) {
        if (!uiState.isSessionActive) {
            if (!zenMode) {
                FloatingActionButton(
                    onClick = onStartTasmeeClick,
                    shape = CircleShape,
                    containerColor = palette.accent,
                    contentColor = DarkGoldText,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(horizontal = 18.dp, vertical = 18.dp)
                        .size(56.dp)
                        .testTag("tasmee_start_fab")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = "بدء التسميع الصوتي",
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        } else {
            val isListening = uiState.status == TasmeePlaybackStatus.LISTENING
            val infiniteTransition = rememberInfiniteTransition(label = "tasmee_recording_pulse")
            val dotAlpha by infiniteTransition.animateFloat(
                initialValue = 0.35f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 700),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "tasmee_dot_alpha"
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnimatedVisibility(visible = uiState.showCompletedBanner) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tasmee_completed_banner"),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF14452F),
                        border = BorderStroke(1.dp, AntiqueGold)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF81E6B3)
                                )
                                Text(
                                    text = "أتممت التسميع • ${ArabicTextUtils.toArabicDigits(uiState.mistakeCount)} أخطاء",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            TextButton(onClick = onFinishAndSave) {
                                Text("حفظ وإنهاء", color = AntiqueGold)
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tasmee_session_bar"),
                    shape = RoundedCornerShape(22.dp),
                    color = palette.surface.copy(alpha = 0.97f),
                    tonalElevation = 6.dp,
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Top Row: Recording dot + Timer + Mistakes badge + Close
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .alpha(if (isListening) dotAlpha else 0.7f)
                                        .background(
                                            color = if (isListening) Color(0xFFD32F2F) else Color(0xFFF59E0B),
                                            shape = CircleShape
                                        )
                                        .testTag("tasmee_recording_dot")
                                )
                                Text(
                                    text = TasmeeAnnotatedTextBuilder.formatTimerMmSs(uiState.elapsedSeconds),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    modifier = Modifier.testTag("tasmee_timer_text")
                                )
                                Text(
                                    text = if (isListening) "تسجيل جارٍ" else "متوقف مؤقتاً",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .heightIn(min = 36.dp)
                                        .clickable(onClick = onOpenMistakes)
                                        .testTag("tasmee_mistakes_button"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (uiState.mistakeCount > 0) {
                                        Color(0xFFD32F2F).copy(alpha = 0.14f)
                                    } else {
                                        palette.accent.copy(alpha = 0.14f)
                                    },
                                    border = BorderStroke(
                                        0.8.dp,
                                        if (uiState.mistakeCount > 0) Color(0xFFD32F2F) else palette.accent.copy(alpha = 0.5f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "أخطاء ${ArabicTextUtils.toArabicDigits(uiState.mistakeCount)}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (uiState.mistakeCount > 0) Color(0xFFD32F2F) else palette.accent
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = onFinishAndSave,
                                    modifier = Modifier.testTag("tasmee_close_session_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "إنهاء وحفظ جلسة التسميع",
                                        tint = palette.textSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        if (uiState.permissionDenied || uiState.statusHint.isNotBlank()) {
                            Text(
                                text = uiState.statusHint,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (uiState.permissionDenied) MaterialTheme.colorScheme.error else palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Bottom Row: Book + Eye Toggle + Step Back + Restart + Floating Stop/Mic FAB
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                IconButton(
                                    onClick = onOpenBookOptions,
                                    modifier = Modifier.testTag("tasmee_book_options_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = "خيارات ونطاق التسميع",
                                        tint = palette.accent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                IconButton(
                                    onClick = onToggleDisplayMode,
                                    modifier = Modifier.testTag("tasmee_mode_toggle_button")
                                ) {
                                    Icon(
                                        imageVector = if (uiState.mode == TasmeeSessionMode.HIDE_ALL) {
                                            Icons.Filled.VisibilityOff
                                        } else {
                                            Icons.Filled.Visibility
                                        },
                                        contentDescription = "تبديل إخفاء وإظهار النص",
                                        tint = palette.accent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                IconButton(
                                    onClick = onStepBack,
                                    modifier = Modifier.testTag("tasmee_step_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.NavigateBefore,
                                        contentDescription = "التراجع لآخر كلمات",
                                        tint = palette.textPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }

                                IconButton(
                                    onClick = onRestart,
                                    modifier = Modifier.testTag("tasmee_restart_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Replay,
                                        contentDescription = "إعادة التسميع من البداية",
                                        tint = palette.textPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            FloatingActionButton(
                                onClick = {
                                    if (isListening) onToggleMicOrStop() else onResumeListening()
                                },
                                shape = CircleShape,
                                containerColor = if (isListening) Color(0xFFC62828) else palette.accent,
                                contentColor = if (isListening) Color.White else DarkGoldText,
                                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                                modifier = Modifier
                                    .size(52.dp)
                                    .testTag("tasmee_mic_stop_fab")
                            ) {
                                Icon(
                                    imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                                    contentDescription = if (isListening) "إيقاف وحفظ التسميع" else "متابعة التسميع الصوتي",
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TasmeeMistakesDialog(
    mistakes: List<TasmeeMistakeEntry>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "سجل الأخطاء (${ArabicTextUtils.toArabicDigits(mistakes.size)})",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            if (mistakes.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = "لا توجد أخطاء مسجلة حتى الآن، واصل بارك الله فيك.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(mistakes) { item ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "الآية ${ArabicTextUtils.toArabicDigits(item.ayahNumber)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = TasmeeAnnotatedTextBuilder.formatTimerMmSs(item.timestampSeconds),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "المتوقع: ${item.expectedWord}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "المقروء: ${item.spokenWord}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("حسناً")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TasmeeQuickOptionsDialog(
    uiState: TasmeeUiState,
    onSelectMode: (TasmeeSessionMode) -> Unit,
    onToggleStrict: (Boolean) -> Unit,
    onToggleSkipBasmala: (Boolean) -> Unit,
    onOpenTasmeeHub: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "إعدادات جلسة التسميع",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = uiState.scope.displayTitle(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "التقدم: ${ArabicTextUtils.toArabicDigits(uiState.revealedSpeakableWords)} / ${ArabicTextUtils.toArabicDigits(uiState.totalSpeakableWords)} كلمة",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text("وضع العرض:", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TasmeeSessionMode.entries.forEach { mode ->
                        FilterChip(
                            selected = uiState.mode == mode,
                            onClick = { onSelectMode(mode) },
                            label = { Text(mode.shortLabel) }
                        )
                    }
                }

                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "التغاضي عن البسملة عند البدء",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = uiState.preferences.allowSkipBasmala,
                        onCheckedChange = onToggleSkipBasmala
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "التدقيق الصارم لترتيب الكلمات",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = uiState.preferences.strictWordOrder,
                        onCheckedChange = onToggleStrict
                    )
                }

                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenTasmeeHub()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("تغيير النطاق / السجل الكامل")
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}
