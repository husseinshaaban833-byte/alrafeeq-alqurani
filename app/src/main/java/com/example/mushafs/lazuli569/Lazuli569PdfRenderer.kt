package com.example.mushafs.lazuli569

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap

/**
 * Thread-safe PDF page renderer with asset extraction, width-bucketed caching,
 * cached page aspect ratios, and bounded LRU bitmap cache optimized for single
 * and two-page spread reading.
 * Guarantees PdfRenderer opens only one page at a time under a Mutex.
 */
class Lazuli569PdfRenderer(private val context: Context) {

    private val renderMutex = Mutex()
    private var fileDescriptor: ParcelFileDescriptor? = null
    private var pdfRenderer: PdfRenderer? = null
    private var cachedPageCount: Int = Lazuli569MushafProfile.TOTAL_PAGES
    private val aspectRatioCache = ConcurrentHashMap<Int, Float>()

    private val bitmapCache: LruCache<String, Bitmap> = object : LruCache<String, Bitmap>(40 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = (value.byteCount / 1024).coerceAtLeast(1)
    }

    suspend fun getPageCount(): Int = withContext(Dispatchers.IO) {
        renderMutex.withLock {
            ensureRendererOpen()?.pageCount ?: cachedPageCount
        }
    }

    fun getCachedAspectRatio(pageNumber: Int): Float? = aspectRatioCache[pageNumber]

    /**
     * Rounds requested render widths into clean buckets so slight DPI/inset changes
     * during rotation or full-screen transitions reuse cached crisp bitmaps immediately.
     */
    private fun bucketWidthPx(requested: Int): Int = when {
        requested <= 780 -> 720
        requested <= 1160 -> 1080
        requested <= 1560 -> 1440
        else -> 1800
    }

    suspend fun renderPage(
        pageNumber: Int,
        targetWidthPx: Int = 1080
    ): Bitmap? = withContext(Dispatchers.IO) {
        val safeWidth = bucketWidthPx(targetWidthPx.coerceIn(480, 2200))
        val safePage = pageNumber.coerceIn(1, Lazuli569MushafProfile.TOTAL_PAGES)
        val cacheKey = "${safePage}_$safeWidth"
        bitmapCache.get(cacheKey)?.let { cached ->
            if (!cached.isRecycled) return@withContext cached
        }

        renderMutex.withLock {
            bitmapCache.get(cacheKey)?.let { cached ->
                if (!cached.isRecycled) return@withLock cached
            }
            val renderer = ensureRendererOpen() ?: return@withLock null
            val index = (safePage - 1).coerceIn(0, (renderer.pageCount - 1).coerceAtLeast(0))
            runCatching {
                renderer.openPage(index).use { page ->
                    val widthOverHeight = page.width.coerceAtLeast(1).toFloat() /
                        page.height.coerceAtLeast(1).toFloat()
                    aspectRatioCache[safePage] = widthOverHeight
                    val ratio = page.height.toFloat() / page.width.coerceAtLeast(1).toFloat()
                    val renderHeight = (safeWidth * ratio).toInt().coerceIn(480, 3400)
                    val bitmap = Bitmap.createBitmap(safeWidth, renderHeight, Bitmap.Config.ARGB_8888)
                    Canvas(bitmap).drawColor(Color.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bitmapCache.put(cacheKey, bitmap)
                    bitmap
                }
            }.getOrNull()
        }
    }

    suspend fun preloadAdjacentPages(currentPage: Int, targetWidthPx: Int = 1080) {
        preloadPages(listOf(currentPage + 1, currentPage - 1), targetWidthPx)
    }

    suspend fun preloadPages(pages: List<Int>, targetWidthPx: Int = 1080) {
        pages.distinct().forEach { candidate ->
            if (candidate in 1..Lazuli569MushafProfile.TOTAL_PAGES) {
                renderPage(candidate, targetWidthPx)
            }
        }
    }

    private fun ensureRendererOpen(): PdfRenderer? {
        pdfRenderer?.let { return it }
        return runCatching {
            val dir = File(context.filesDir, "mushafs").apply { mkdirs() }
            val outFile = File(dir, Lazuli569MushafProfile.CACHE_FILE_NAME)
            if (!outFile.exists() || outFile.length() == 0L) {
                context.assets.open(Lazuli569MushafProfile.ASSET_PATH).use { input ->
                    FileOutputStream(outFile).use { output ->
                        input.copyTo(output)
                    }
                }
            }
            val pfd = ParcelFileDescriptor.open(outFile, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(pfd)
            fileDescriptor = pfd
            pdfRenderer = renderer
            cachedPageCount = renderer.pageCount
            renderer
        }.getOrNull()
    }

    fun close() {
        runCatching { pdfRenderer?.close() }
        runCatching { fileDescriptor?.close() }
        pdfRenderer = null
        fileDescriptor = null
        bitmapCache.evictAll()
    }
}
