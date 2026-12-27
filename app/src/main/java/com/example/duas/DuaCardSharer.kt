package com.example.duas

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.husseinshaaban.rafiqquran.R
import com.example.util.ArabicTextUtils
import java.io.File
import java.io.FileOutputStream
import kotlin.math.cos
import kotlin.math.sin

object DuaCardSharer {

    fun copyDuaText(context: Context, entry: DuaEntry) {
        val formatted = DuasViewModel.buildShareText(entry)
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(entry.title.ifBlank { "دعاء" }, formatted))
    }

    fun shareDuaText(context: Context, entry: DuaEntry) {
        val text = DuasViewModel.buildShareText(entry)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            putExtra(Intent.EXTRA_SUBJECT, entry.title)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "مشاركة الدعاء"))
        }
    }

    fun renderDuaCardBitmap(
        context: Context,
        entry: DuaEntry,
        bgStartHex: Int = Color.parseColor("#174F49"),
        bgMidHex: Int = Color.parseColor("#0D2D2A"),
        bgEndHex: Int = Color.parseColor("#091416")
    ): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(bgStartHex, bgMidHex, bgEndHex),
                floatArrayOf(0f, 0.48f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val goldColor = Color.parseColor("#C9A961")
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldColor
            style = Paint.Style.STROKE
            strokeWidth = 3f
            alpha = 145
        }
        canvas.drawRoundRect(RectF(48f, 48f, width - 48f, height - 48f), 36f, 36f, borderPaint)
        borderPaint.strokeWidth = 1.5f
        borderPaint.alpha = 80
        canvas.drawRoundRect(RectF(66f, 66f, width - 66f, height - 66f), 28f, 28f, borderPaint)

        drawEightPointStar(canvas, width / 2f, 210f, 76f, borderPaint)

        val quranTypeface = try {
            ResourcesCompat.getFont(context, R.font.amiri_quran) ?: Typeface.SERIF
        } catch (_: Exception) {
            Typeface.SERIF
        }
        val uiTypeface = try {
            ResourcesCompat.getFont(context, R.font.cairo) ?: Typeface.SANS_SERIF
        } catch (_: Exception) {
            Typeface.SANS_SERIF
        }

        val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldColor
            textSize = 36f
            typeface = uiTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("الرفيق القرآني  •  الأدعية المأثورة", width / 2f, 136f, headerPaint)

        val topSafeY = 305f
        val bottomSafeY = height - 240f
        val maxBodyHeight = (bottomSafeY - topSafeY).toInt()
        val bodyText = entry.text.trim()
        val textWidth = width - 190

        var candidateSize = 48f
        var layout: StaticLayout
        while (true) {
            val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#F5F0E6")
                textSize = candidateSize
                typeface = if (entry.isQuranVerse) quranTypeface else uiTypeface
            }
            layout = StaticLayout.Builder.obtain(bodyText, 0, bodyText.length, bodyPaint, textWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setIncludePad(true)
                .setLineSpacing(14f, 1.28f)
                .build()
            if (layout.height <= maxBodyHeight || candidateSize <= 22f) {
                break
            }
            candidateSize -= 2f
        }

        canvas.save()
        val centeredY = (topSafeY + bottomSafeY) / 2f - (layout.height / 2f)
        val clampedY = centeredY.coerceIn(topSafeY, (bottomSafeY - layout.height).coerceAtLeast(topSafeY))
        canvas.translate(95f, clampedY)
        layout.draw(canvas)
        canvas.restore()

        val footerText = buildString {
            append(entry.bookTitle)
            if (entry.pageNumber > 0) {
                append("  •  ص ").append(ArabicTextUtils.toArabicDigits(entry.pageNumber))
            }
        }
        val refPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldColor
            textSize = 30f
            typeface = uiTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(footerText, width / 2f, height - 165f, refPaint)

        if (entry.sourceCitation.isNotBlank()) {
            val citationPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#D8CFB8")
                textSize = 24f
                typeface = uiTypeface
            }
            val citationLayout = StaticLayout.Builder.obtain(
                entry.sourceCitation,
                0,
                entry.sourceCitation.length,
                citationPaint,
                width - 180
            )
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setMaxLines(2)
                .setIncludePad(true)
                .build()
            canvas.save()
            canvas.translate(90f, height - 140f)
            citationLayout.draw(canvas)
            canvas.restore()
        }

        return bitmap
    }

    fun shareDuaAsImageCard(context: Context, entry: DuaEntry) {
        val bitmap = renderDuaCardBitmap(context = context, entry = entry)
        val dir = File(context.cacheDir, "shared_duas").apply { mkdirs() }
        val safeId = entry.id.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val file = File(dir, "dua_$safeId.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching {
            context.startActivity(Intent.createChooser(shareIntent, "مشاركة بطاقة الدعاء"))
        }
    }

    private fun drawEightPointStar(canvas: Canvas, cx: Float, cy: Float, radius: Float, paint: Paint) {
        val half = radius * 0.72f
        canvas.save()
        canvas.translate(cx, cy)
        canvas.drawRect(-half, -half, half, half, paint)
        canvas.rotate(45f)
        canvas.drawRect(-half, -half, half, half, paint)
        canvas.restore()
        val ringPaint = Paint(paint).apply { alpha = 65 }
        for (i in 0 until 8) {
            val angle = Math.toRadians(i * 45.0)
            val x = cx + (radius * 1.15f * cos(angle)).toFloat()
            val y = cy + (radius * 1.15f * sin(angle)).toFloat()
            canvas.drawCircle(x, y, 4f, ringPaint)
        }
    }
}
