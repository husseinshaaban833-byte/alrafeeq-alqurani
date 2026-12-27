package com.example.util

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
import com.example.data.model.Ayah
import java.io.File
import java.io.FileOutputStream
import kotlin.math.cos
import kotlin.math.sin

object ShareCardHelper {

    fun copyAyahText(context: Context, ayah: Ayah) {
        val formatted = "﴿${ayah.textUthmani}﴾\n[سورة ${ayah.surahName}: ${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)}]"
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("آية قرآنية", formatted))
    }

    fun shareAyahText(context: Context, ayah: Ayah) {
        val text = buildString {
            append("﴿${ayah.textUthmani}﴾\n\n")
            if (ayah.tafsirMuyassar.isNotBlank()) {
                append("التفسير الميسر: ${ayah.tafsirMuyassar}\n\n")
            }
            append("— سورة ${ayah.surahName} | الآية ${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)}")
            append("\nمن تطبيق الرفيق القرآني")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة الآية"))
    }

    /**
     * Renders the shareable 1080x1350 Ayah card bitmap with explicit RTL BiDi direction,
     * font-padding preservation, and adaptive verse sizing so long verses (e.g. 2:255) never
     * collide with the ornament or footer bounds.
     */
    fun renderAyahCardBitmap(
        context: Context,
        ayah: Ayah,
        bgStartHex: Int = Color.parseColor("#174F49"),
        bgMidHex: Int = Color.parseColor("#0D2D2A"),
        bgEndHex: Int = Color.parseColor("#091416")
    ): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Background gradient (Islamic Emerald / Turquoise / Gilded)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(bgStartHex, bgMidHex, bgEndHex),
                floatArrayOf(0f, 0.45f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Subtle gold ornamental double border
        val goldColor = Color.parseColor("#C9A961")
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldColor
            style = Paint.Style.STROKE
            strokeWidth = 3f
            alpha = 140
        }
        canvas.drawRoundRect(RectF(48f, 48f, width - 48f, height - 48f), 36f, 36f, borderPaint)
        borderPaint.strokeWidth = 1.5f
        borderPaint.alpha = 80
        canvas.drawRoundRect(RectF(66f, 66f, width - 66f, height - 66f), 28f, 28f, borderPaint)

        // Subtle 8-pointed Islamic star motif in top center
        drawEightPointStar(canvas, width / 2f, 210f, 88f, borderPaint)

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
            textSize = 38f
            typeface = uiTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("الرفيق القرآني", width / 2f, 140f, headerPaint)

        val topSafeY = 320f
        val bottomSafeY = height - 210f
        val maxVerseHeight = (bottomSafeY - topSafeY).toInt()
        val verseText = "﴿ ${ArabicTextUtils.prepareForQuranDisplay(ayah.textUthmani)} ﴾"
        val textWidth = width - 190

        var candidateSize = 54f
        var layout: StaticLayout
        while (true) {
            val versePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#F5F0E6")
                textSize = candidateSize
                typeface = quranTypeface
            }
            layout = StaticLayout.Builder.obtain(verseText, 0, verseText.length, versePaint, textWidth)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setIncludePad(true)
                .setLineSpacing(16f, 1.25f)
                .build()
            if (layout.height <= maxVerseHeight || candidateSize <= 24f) {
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

        val refPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldColor
            textSize = 36f
            typeface = uiTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "سورة ${ayah.surahName}  •  الآية ${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)}",
            width / 2f,
            height - 150f,
            refPaint
        )

        return bitmap
    }

    fun shareAyahAsImageCard(
        context: Context,
        ayah: Ayah,
        bgStartHex: Int = Color.parseColor("#174F49"),
        bgMidHex: Int = Color.parseColor("#0D2D2A"),
        bgEndHex: Int = Color.parseColor("#091416")
    ) {
        val bitmap = renderAyahCardBitmap(
            context = context,
            ayah = ayah,
            bgStartHex = bgStartHex,
            bgMidHex = bgMidHex,
            bgEndHex = bgEndHex
        )

        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val file = File(dir, "ayah_${ayah.surahNumber}_${ayah.numberInSurah}.png")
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
        context.startActivity(Intent.createChooser(shareIntent, "مشاركة بطاقة الآية"))
    }

    private fun drawEightPointStar(canvas: Canvas, cx: Float, cy: Float, radius: Float, paint: Paint) {
        val half = radius * 0.72f
        canvas.save()
        canvas.translate(cx, cy)
        canvas.drawRect(-half, -half, half, half, paint)
        canvas.rotate(45f)
        canvas.drawRect(-half, -half, half, half, paint)
        canvas.restore()
        // Decorative inner ring
        val ringPaint = Paint(paint).apply { alpha = 60 }
        for (i in 0 until 8) {
            val angle = Math.toRadians(i * 45.0)
            val x = cx + (radius * 1.15f * cos(angle)).toFloat()
            val y = cy + (radius * 1.15f * sin(angle)).toFloat()
            canvas.drawCircle(x, y, 4f, ringPaint)
        }
    }
}
