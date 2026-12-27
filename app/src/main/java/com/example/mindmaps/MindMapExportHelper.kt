package com.example.mindmaps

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
import android.graphics.pdf.PdfDocument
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

object MindMapExportHelper {

    fun buildPlainTextSummary(map: SurahMindMap): String = buildString {
        appendLine(MindMapDisclaimers.APP_TITLE)
        appendLine("سورة ${map.arabicName} (${map.surahNumber}) — ${map.revelationType} • ${ArabicTextUtils.toArabicDigits(map.ayahCount)} آية")
        appendLine("الحالة العلمية: ${map.reviewStatus.arabicLabel}")
        appendLine()
        appendLine("مقصد السورة: ${map.objective}")
        appendLine("المصدر: ${map.objectiveSource}")
        appendLine()
        map.axes.forEachIndexed { i, axis ->
            appendLine("${ArabicTextUtils.toArabicDigits(i + 1)}. ${axis.title} [${axis.category.arabicLabel}]")
            appendLine("   المصدر: ${axis.tafsirSource}")
            axis.subTopics.forEach { sub ->
                appendLine("   • ${sub.title}")
                sub.passages.forEach { p ->
                    appendLine("     - ${p.title} (الآيات ${p.ayahRangeLabel}): ${p.tafsirSummary}")
                    if (p.benefits.isNotEmpty()) {
                        appendLine("       الفوائد: ${p.benefits.joinToString(" | ")}")
                    }
                }
            }
            appendLine()
        }
        appendLine("---")
        appendLine(MindMapDisclaimers.NOT_SUBSTITUTE)
        appendLine(MindMapDisclaimers.COLOR_DISCLAIMER)
    }

    fun shareTextSummary(context: Context, map: SurahMindMap) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, buildPlainTextSummary(map))
        }
        context.startActivity(Intent.createChooser(intent, "مشاركة خريطة سورة ${map.arabicName}"))
    }

    fun renderMindMapBitmap(context: Context, map: SurahMindMap): Bitmap {
        val width = 1080
        val estimatedPassages = map.allPassages.size.coerceAtLeast(1)
        val height = (680 + map.axes.size * 185 + estimatedPassages * 135).coerceIn(1350, 3200)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Emerald Islamic minimal canvas background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(Color.parseColor("#0D2F29"), Color.parseColor("#091A18")),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val goldColor = Color.parseColor("#D4AF37")
        val ivoryColor = Color.parseColor("#F5F0E6")
        val mutedColor = Color.parseColor("#B6C6C1")
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldColor
            style = Paint.Style.STROKE
            strokeWidth = 3f
            alpha = 150
        }
        canvas.drawRoundRect(RectF(32f, 32f, width - 32f, height - 32f), 28f, 28f, borderPaint)

        val uiTypeface = runCatching {
            ResourcesCompat.getFont(context, R.font.cairo)
        }.getOrNull() ?: Typeface.SANS_SERIF

        var cursorY = 74f

        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = goldColor
            textSize = 30f
            typeface = uiTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(MindMapDisclaimers.APP_TITLE, width / 2f, cursorY, brandPaint)
        cursorY += 56f

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ivoryColor
            textSize = 52f
            typeface = Typeface.create(uiTypeface, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("سورة ${map.arabicName}", width / 2f, cursorY, titlePaint)
        cursorY += 42f

        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = mutedColor
            textSize = 26f
            typeface = uiTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "${map.revelationType} • ${ArabicTextUtils.toArabicDigits(map.ayahCount)} آية • الجزء ${ArabicTextUtils.toArabicDigits(map.juzNumber)} • ${map.reviewStatus.arabicLabel}",
            width / 2f, cursorY, metaPaint
        )
        cursorY += 44f

        // Objective card
        val objLayout = buildRtlLayout(
            text = "مقصد السورة: ${map.objective}\nالمصدر: ${map.objectiveSource}",
            width = width - 160,
            textSize = 26f,
            color = ivoryColor,
            typeface = uiTypeface
        )
        val objRect = RectF(64f, cursorY, width - 64f, cursorY + objLayout.height + 36f)
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#143B35")
        }
        canvas.drawRoundRect(objRect, 20f, 20f, cardPaint)
        canvas.drawRoundRect(objRect, 20f, 20f, borderPaint.apply { strokeWidth = 1.6f; alpha = 120 })
        drawLayout(canvas, objLayout, 80f, cursorY + 18f)
        cursorY = objRect.bottom + 28f

        // Axes & passages
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = 5f }
        for (axis in map.axes) {
            if (cursorY > height - 200f) break
            val axisColor = (axis.category.darkColorHex and 0xFFFFFFFFL).toInt()
            val axisHeaderLayout = buildRtlLayout(
                text = "${axis.title}\n[${axis.category.arabicLabel}] • ${axis.tafsirSource}",
                width = width - 180,
                textSize = 26f,
                color = ivoryColor,
                typeface = Typeface.create(uiTypeface, Typeface.BOLD)
            )
            val bodyBuilder = buildString {
                axis.subTopics.forEach { sub ->
                    append("• ").append(sub.title).append('\n')
                    sub.passages.forEach { p ->
                        append("  - ").append(p.title)
                            .append(" (").append(p.ayahRangeLabel).append("): ")
                            .append(p.tafsirSummary).append('\n')
                    }
                }
            }.trimEnd()
            val bodyLayout = buildRtlLayout(
                text = bodyBuilder,
                width = width - 190,
                textSize = 22f,
                color = mutedColor,
                typeface = uiTypeface
            )
            val totalCardH = axisHeaderLayout.height + bodyLayout.height + 46f
            val axisRect = RectF(64f, cursorY, width - 64f, (cursorY + totalCardH).coerceAtMost(height - 150f))
            canvas.drawRoundRect(axisRect, 18f, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#112925")
            })
            linePaint.color = axisColor
            canvas.drawRoundRect(RectF(width - 80f, axisRect.top + 12f, width - 68f, axisRect.bottom - 12f), 6f, 6f, linePaint)

            drawLayout(canvas, axisHeaderLayout, 88f, cursorY + 14f)
            drawLayout(canvas, bodyLayout, 88f, cursorY + 24f + axisHeaderLayout.height)
            cursorY = axisRect.bottom + 20f
        }

        // Disclaimer footer
        val footerLayout = buildRtlLayout(
            text = "${MindMapDisclaimers.NOT_SUBSTITUTE}\n${MindMapDisclaimers.COLOR_DISCLAIMER}",
            width = width - 140,
            textSize = 21f,
            color = goldColor,
            typeface = uiTypeface,
            alignment = Layout.Alignment.ALIGN_CENTER
        )
        drawLayout(canvas, footerLayout, 70f, height - footerLayout.height - 52f)
        return bitmap
    }

    fun exportAndSharePng(context: Context, map: SurahMindMap): File {
        val bitmap = renderMindMapBitmap(context, map)
        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val file = File(dir, "mindmap_surah_${map.surahNumber}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        bitmap.recycle()
        shareFile(context, file, "image/png", "تصدير خريطة سورة ${map.arabicName} كصورة")
        return file
    }

    fun exportAndSharePdf(context: Context, map: SurahMindMap): File {
        val bitmap = renderMindMapBitmap(context, map)
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, 1).create()
        val page = document.startPage(pageInfo)
        page.canvas.drawBitmap(bitmap, 0f, 0f, null)
        document.finishPage(page)

        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val file = File(dir, "mindmap_surah_${map.surahNumber}.pdf")
        FileOutputStream(file).use { out ->
            document.writeTo(out)
        }
        document.close()
        bitmap.recycle()
        shareFile(context, file, "application/pdf", "تصدير خريطة سورة ${map.arabicName} بصيغة PDF")
        return file
    }

    private fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    private fun buildRtlLayout(
        text: String,
        width: Int,
        textSize: Float,
        color: Int,
        typeface: Typeface,
        alignment: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL
    ): StaticLayout {
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.textSize = textSize
            this.typeface = typeface
        }
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, width.coerceAtLeast(100))
            .setAlignment(alignment)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setIncludePad(true)
            .setLineSpacing(6f, 1.18f)
            .build()
    }

    private fun drawLayout(canvas: Canvas, layout: StaticLayout, x: Float, y: Float) {
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }
}
