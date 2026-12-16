package com.example.ui.components

import android.graphics.Color as AndroidColor
import android.graphics.Paint as AndroidPaint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.SweepGradient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun QuranTextFrameSectionIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val inset = 2.5.dp.toPx()
            val strokeW = 1.6.dp.toPx()
            val handleSize = 3.2.dp.toPx()
            drawRect(
                color = tint,
                topLeft = Offset(inset, inset),
                size = Size(size.width - inset * 2f, size.height - inset * 2f),
                style = Stroke(width = strokeW)
            )
            // Corner square handles for classic text-frame aesthetic
            val corners = listOf(
                Offset(inset - handleSize / 2f, inset - handleSize / 2f),
                Offset(size.width - inset - handleSize / 2f, inset - handleSize / 2f),
                Offset(inset - handleSize / 2f, size.height - inset - handleSize / 2f),
                Offset(size.width - inset - handleSize / 2f, size.height - inset - handleSize / 2f)
            )
            corners.forEach { topLeft ->
                drawRect(
                    color = tint,
                    topLeft = topLeft,
                    size = Size(handleSize, handleSize)
                )
            }
        }
        Text(
            text = "أ",
            color = tint,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ClassicPreferenceActionRow(
    title: String,
    subtitle: String,
    testTag: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .alpha(if (enabled) 1f else 0.38f)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ClassicPreferenceColorRow(
    title: String,
    subtitle: String,
    previewColorArgb: Long,
    testTag: String,
    previewTag: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val contentAlpha = if (enabled) 1f else 0.38f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .alpha(contentAlpha)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        ColorSquarePreviewBox(
            color = Color(previewColorArgb),
            modifier = Modifier
                .size(28.dp)
                .testTag(previewTag)
        )
    }
}

@Composable
fun ClassicPreferenceCheckboxRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    checkboxTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(role = Role.Checkbox) { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(checkboxTag)
        )
    }
}

@Composable
private fun ColorSquarePreviewBox(
    color: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(3.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cell = 6.dp.toPx()
            val cols = (size.width / cell).toInt() + 1
            val rows = (size.height / cell).toInt() + 1
            for (r in 0..rows) {
                for (c in 0..cols) {
                    val isLight = (r + c) % 2 == 0
                    drawRect(
                        color = if (isLight) Color(0xFFFFFFFF) else Color(0xFFCCCCCC),
                        topLeft = Offset(c * cell, r * cell),
                        size = Size(cell, cell)
                    )
                }
            }
            drawRect(color = color)
        }
    }
}

@Composable
fun QuranFontSizeRadioDialog(
    currentSizeSp: Int,
    onSelectSize: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sizeOptions = remember { (18..70 step 2).toList() }
    val initialIndex = remember(currentSizeSp) {
        sizeOptions.indexOfFirst { it >= currentSizeSp }.let { if (it >= 0) it else 0 }
    }
    val listState = rememberLazyListState()
    LaunchedEffect(initialIndex) {
        if (initialIndex > 4) {
            listState.scrollToItem((initialIndex - 2).coerceAtLeast(0))
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "حجم الخط",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .testTag("font_size_radio_list")
            ) {
                items(sizeOptions, key = { it }) { size ->
                    val selected = currentSizeSp == size
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clickable(role = Role.RadioButton) {
                                onSelectSize(size)
                                onDismiss()
                            }
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                            .testTag("font_size_radio_$size"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selected,
                            onClick = {
                                onSelectSize(size)
                                onDismiss()
                            }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$size unit",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("font_size_dialog_cancel")
            ) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
fun HsvColorWheelPickerDialog(
    title: String = "اختيار لون",
    initialColorArgb: Long,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val initialInt = remember(initialColorArgb) { initialColorArgb.toInt() }
    val initialHsv = remember(initialInt) {
        FloatArray(3).also { AndroidColor.colorToHSV(initialInt, it) }
    }
    val initialAlpha = remember(initialInt) {
        ((initialInt ushr 24) and 0xFF) / 255f
    }

    var hue by remember(initialInt) { mutableFloatStateOf(initialHsv[0].coerceIn(0f, 360f)) }
    var saturation by remember(initialInt) { mutableFloatStateOf(initialHsv[1].coerceIn(0f, 1f)) }
    var brightness by remember(initialInt) { mutableFloatStateOf(initialHsv[2].coerceIn(0f, 1f)) }
    var alpha by remember(initialInt) { mutableFloatStateOf(initialAlpha.coerceIn(0f, 1f)) }

    val selectedColor = remember(hue, saturation, brightness, alpha) {
        val baseRgb = AndroidColor.HSVToColor(
            (alpha * 255f).toInt().coerceIn(0, 255),
            floatArrayOf(hue.coerceIn(0f, 360f), saturation.coerceIn(0f, 1f), brightness.coerceIn(0f, 1f))
        )
        Color(baseRgb)
    }
    val selectedArgbLong = remember(selectedColor) {
        selectedColor.toArgb().toLong() and 0xFFFFFFFFL
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hsv_color_wheel_dialog"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Interactive HSV Color Wheel
                HsvColorWheelCanvas(
                    hue = hue,
                    saturation = saturation,
                    onHueSaturationChange = { newHue, newSat ->
                        hue = newHue
                        saturation = newSat
                        if (brightness < 0.05f && newSat > 0.05f) {
                            brightness = 1f
                        }
                    },
                    modifier = Modifier
                        .size(210.dp)
                        .testTag("hsv_color_wheel_canvas")
                )

                // Brightness / Value Gradient Slider
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "السطوع",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    GradientBarSlider(
                        fraction = brightness,
                        onFractionChange = { brightness = it },
                        showCheckerboard = false,
                        startColor = Color.Black,
                        endColor = Color.hsv(hue.coerceIn(0f, 360f), saturation.coerceIn(0f, 1f), 1f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .testTag("hsv_brightness_slider")
                    )
                }

                // Alpha / Transparency Slider over Checkerboard
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "الشفافية",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    GradientBarSlider(
                        fraction = alpha,
                        onFractionChange = { alpha = it },
                        showCheckerboard = true,
                        startColor = Color.Transparent,
                        endColor = Color.hsv(
                            hue.coerceIn(0f, 360f),
                            saturation.coerceIn(0f, 1f),
                            brightness.coerceIn(0f, 1f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .testTag("hsv_alpha_slider")
                    )
                }

                // Live Preview Square + Hex Code
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ColorSquarePreviewBox(
                            color = selectedColor,
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("color_picker_preview_box")
                        )
                        Text(
                            text = String.format("#%08X", selectedArgbLong.toInt()),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = "${(alpha * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selectedArgbLong) },
                modifier = Modifier.testTag("color_picker_confirm_btn")
            ) {
                Text("حسناً")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("color_picker_cancel_btn")
            ) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
private fun HsvColorWheelCanvas(
    hue: Float,
    saturation: Float,
    onHueSaturationChange: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val hueColors = remember {
        intArrayOf(
            AndroidColor.RED,
            AndroidColor.YELLOW,
            AndroidColor.GREEN,
            AndroidColor.CYAN,
            AndroidColor.BLUE,
            AndroidColor.MAGENTA,
            AndroidColor.RED
        )
    }

    fun updateFromOffset(offset: Offset, width: Float, height: Float) {
        val cx = width / 2f
        val cy = height / 2f
        val radius = (minOf(width, height) / 2f).coerceAtLeast(1f)
        val dx = offset.x - cx
        val dy = offset.y - cy
        val dist = hypot(dx, dy)
        val sat = (dist / radius).coerceIn(0f, 1f)
        val angleDeg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
        val normalizedHue = ((angleDeg % 360f) + 360f) % 360f
        onHueSaturationChange(normalizedHue, sat)
    }

    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures { pos ->
                    updateFromOffset(pos, size.width.toFloat(), size.height.toFloat())
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    updateFromOffset(change.position, size.width.toFloat(), size.height.toFloat())
                }
            }
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = (minOf(size.width, size.height) / 2f) - 4.dp.toPx()

        drawIntoCanvas { canvas ->
            val huePaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                shader = SweepGradient(cx, cy, hueColors, null)
            }
            val satPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    cx,
                    cy,
                    radius.coerceAtLeast(1f),
                    AndroidColor.WHITE,
                    AndroidColor.TRANSPARENT,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.nativeCanvas.drawCircle(cx, cy, radius, huePaint)
            canvas.nativeCanvas.drawCircle(cx, cy, radius, satPaint)
        }

        drawCircle(
            color = Color.Gray.copy(alpha = 0.45f),
            radius = radius,
            center = Offset(cx, cy),
            style = Stroke(width = 1.2.dp.toPx())
        )

        val rad = Math.toRadians(hue.toDouble())
        val thumbX = cx + (saturation.coerceIn(0f, 1f) * radius * cos(rad)).toFloat()
        val thumbY = cy + (saturation.coerceIn(0f, 1f) * radius * sin(rad)).toFloat()
        drawCircle(
            color = Color.Black.copy(alpha = 0.55f),
            radius = 8.dp.toPx(),
            center = Offset(thumbX, thumbY),
            style = Stroke(width = 2.5.dp.toPx())
        )
        drawCircle(
            color = Color.White,
            radius = 7.dp.toPx(),
            center = Offset(thumbX, thumbY),
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

@Composable
private fun GradientBarSlider(
    fraction: Float,
    onFractionChange: (Float) -> Unit,
    showCheckerboard: Boolean,
    startColor: Color,
    endColor: Color,
    modifier: Modifier = Modifier
) {
    val clamped = fraction.coerceIn(0f, 1f)
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
            .pointerInput(Unit) {
                detectTapGestures { pos ->
                    val w = size.width.toFloat().coerceAtLeast(1f)
                    onFractionChange((pos.x / w).coerceIn(0f, 1f))
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val w = size.width.toFloat().coerceAtLeast(1f)
                    onFractionChange((change.position.x / w).coerceIn(0f, 1f))
                }
            }
    ) {
        if (showCheckerboard) {
            val cell = 6.dp.toPx()
            val cols = (size.width / cell).toInt() + 1
            val rows = (size.height / cell).toInt() + 1
            for (r in 0..rows) {
                for (c in 0..cols) {
                    val isLight = (r + c) % 2 == 0
                    drawRect(
                        color = if (isLight) Color(0xFFFFFFFF) else Color(0xFFCCCCCC),
                        topLeft = Offset(c * cell, r * cell),
                        size = Size(cell, cell)
                    )
                }
            }
        }

        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(startColor, endColor)),
            cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
        )

        val thumbX = (clamped * size.width).coerceIn(8.dp.toPx(), (size.width - 8.dp.toPx()).coerceAtLeast(8.dp.toPx()))
        val thumbY = size.height / 2f
        drawCircle(
            color = Color.Black.copy(alpha = 0.45f),
            radius = 9.dp.toPx(),
            center = Offset(thumbX, thumbY),
            style = Stroke(width = 2.5.dp.toPx())
        )
        drawCircle(
            color = Color.White,
            radius = 8.dp.toPx(),
            center = Offset(thumbX, thumbY),
            style = Stroke(width = 2.dp.toPx())
        )
    }
}
