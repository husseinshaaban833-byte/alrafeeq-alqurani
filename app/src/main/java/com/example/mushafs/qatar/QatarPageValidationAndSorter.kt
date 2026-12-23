package com.example.mushafs.qatar

import java.security.MessageDigest
import java.util.Locale

/**
 * Pure, testable engine for:
 * - Strict image extension / MIME / magic-byte verification (security & content safety)
 * - Natural page number extraction and unified naming (`page_001.jpg`)
 * - Duplicate / missing / corrupt / low-res detection
 * - Strict publish gate validation (NEVER assumes 604 pages)
 */
object QatarPageValidationAndSorter {

    private val PAGE_NUMBER_REGEX = Regex("""(\d{1,4})""")

    fun normalizeExtension(fileName: String, mimeType: String? = null): String? {
        val ext = fileName.substringAfterLast('.', "").lowercase(Locale.US)
        if (ext in QatarMushafProfile.ALLOWED_EXTENSIONS) {
            return if (ext == "jpeg") "jpg" else ext
        }
        return when (mimeType?.lowercase(Locale.US)) {
            "image/png" -> "png"
            "image/jpeg", "image/jpg" -> "jpg"
            "image/webp" -> "webp"
            else -> null
        }
    }

    /**
     * Checks file magic bytes so non-image/malicious executables renamed to `.png`/`.jpg`
     * are strictly rejected before saving.
     */
    fun hasValidImageMagicBytes(bytes: ByteArray): Boolean {
        if (bytes.size < 12) return false
        // PNG: 89 50 4E 47 0D 0A 1A 0A
        val isPng = bytes[0] == 0x89.toByte() &&
            bytes[1] == 0x50.toByte() &&
            bytes[2] == 0x4E.toByte() &&
            bytes[3] == 0x47.toByte()
        // JPEG: FF D8 FF
        val isJpg = bytes[0] == 0xFF.toByte() &&
            bytes[1] == 0xD8.toByte() &&
            bytes[2] == 0xFF.toByte()
        // WebP: RIFF....WEBP
        val isWebp = bytes[0] == 'R'.code.toByte() &&
            bytes[1] == 'I'.code.toByte() &&
            bytes[2] == 'F'.code.toByte() &&
            bytes[3] == 'F'.code.toByte() &&
            bytes[8] == 'W'.code.toByte() &&
            bytes[9] == 'E'.code.toByte() &&
            bytes[10] == 'B'.code.toByte() &&
            bytes[11] == 'P'.code.toByte()
        return isPng || isJpg || isWebp
    }

    fun isSafeZipEntryName(entryName: String): Boolean {
        if (entryName.isBlank()) return false
        if (entryName.startsWith("/") || entryName.startsWith("\\")) return false
        if (entryName.contains("..")) return false
        if (entryName.contains("__MACOSX")) return false
        return true
    }

    /**
     * Extracts page number from filenames such as:
     * `page_001.jpg`, `001.png`, `qatar-042.webp`, `IMG_12.jpeg`
     */
    fun extractPageNumber(fileName: String): Int? {
        val baseName = fileName.substringAfterLast('/').substringAfterLast('\\').substringBeforeLast('.')
        // Prefer the last numeric group (e.g., "qatar_v2_page_007" -> 7)
        val matches = PAGE_NUMBER_REGEX.findAll(baseName).toList()
        val num = matches.lastOrNull()?.groupValues?.getOrNull(1)?.toIntOrNull() ?: return null
        return if (num in 1..2000) num else null
    }

    fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        val sb = StringBuilder(digest.size * 2)
        for (b in digest) {
            sb.append(String.format(Locale.US, "%02x", b))
        }
        return sb.toString()
    }

    fun sortPages(pages: List<QatarPageRecord>): List<QatarPageRecord> =
        pages.sortedWith(compareBy<QatarPageRecord> { it.pageNumber }.thenBy { it.fileName })

    /**
     * Runs the full pre-publish quality & integrity audit on the Qatar Mushaf edition.
     * Refuses to publish unless EVERY requirement passes.
     */
    fun validateForPublish(metadata: QatarMushafMetadata): QatarValidationReport {
        val expected = metadata.expectedPageCount
        val pages = sortPages(metadata.pages)
        val issues = mutableListOf<String>()

        if (expected <= 0) {
            issues.add("لم يتم تحديد العدد الفعلي لصفحات نسخة مصحف قطر (لا يُفترض ٦٠٤ تلقائياً).")
        }

        val countByPage = pages.groupingBy { it.pageNumber }.eachCount()
        val duplicatePageNumbers = countByPage.filterValues { it > 1 }.keys.sorted()
        if (duplicatePageNumbers.isNotEmpty()) {
            issues.add("توجد أرقام صفحات مكررة: ${duplicatePageNumbers.take(10).joinToString("، ")}")
        }

        val validHashes = pages.filter { it.sha256.isNotBlank() }.groupingBy { it.sha256 }.eachCount()
        val duplicateHashes = validHashes.filterValues { it > 1 }.keys.toList()
        if (duplicateHashes.isNotEmpty()) {
            issues.add("توجد صور متطابقة المحتوى (مكررة) في ${duplicateHashes.size} مجموعة.")
        }

        val presentNumbers = pages.map { it.pageNumber }.toSet()
        val missingPages = if (expected > 0) {
            (1..expected).filter { it !in presentNumbers }
        } else {
            emptyList()
        }
        if (missingPages.isNotEmpty()) {
            issues.add("عدد الصفحات المفقودة: ${missingPages.size} صفحة (أولها: ${missingPages.take(8).joinToString("، ")}).")
        }

        val corruptPages = pages.filter { it.isCorrupt || it.reviewStatus == QatarPageReviewStatus.CORRUPT }
            .map { it.pageNumber }
            .distinct()
            .sorted()
        if (corruptPages.isNotEmpty()) {
            issues.add("توجد صور تالفة غير صالحة للعرض: ${corruptPages.take(10).joinToString("، ")}")
        }

        val lowResPages = pages.filter {
            !it.isCorrupt && (it.widthPx in 1 until QatarMushafProfile.MIN_RECOMMENDED_WIDTH_PX ||
                it.heightPx in 1 until QatarMushafProfile.MIN_RECOMMENDED_HEIGHT_PX)
        }.map { it.pageNumber }.distinct().sorted()
        if (lowResPages.isNotEmpty()) {
            issues.add("تنبيه: ${lowResPages.size} صفحة بدقة أقل من الموصى بها لوضوح النص القرآني.")
        }

        val unindexedSurahs = metadata.indexData.surahs.count { it.startPage <= 0 || (expected > 0 && it.startPage > expected) }
        val unindexedJuz = metadata.indexData.ajza.count { it.startPage <= 0 || (expected > 0 && it.startPage > expected) }
        val isOrderValid = expected > 0 &&
            missingPages.isEmpty() &&
            duplicatePageNumbers.isEmpty() &&
            pages.all { it.pageNumber in 1..expected }

        if (!metadata.indexData.isVerified) {
            issues.add("فهرسة السور والأجزاء لم يتم اعتمادها ومراجعتها بعد.")
        } else if (unindexedSurahs > 0 || unindexedJuz > 0) {
            issues.add("بيانات الفهرسة غير مكتملة ($unindexedSurahs سورة / $unindexedJuz جزء غير مربوط).")
        }

        if (!metadata.rightsConfirmed) {
            issues.add("يجب تأكيد حقوق استخدام ونشر صور مصحف قطر الأصلية.")
        }
        if (!metadata.aiFreeConfirmed) {
            issues.add("يجب تأكيد أن جميع الصور أصلية ومطابقة للمصحف الورقي وليست مولدة بالذكاء الاصطناعي.")
        }

        return QatarValidationReport(
            expectedTotal = expected,
            totalUploaded = pages.size,
            missingPages = missingPages,
            duplicatePageNumbers = duplicatePageNumbers,
            duplicateContentHashes = duplicateHashes,
            corruptPages = corruptPages,
            lowResolutionPages = lowResPages,
            unindexedSurahCount = unindexedSurahs,
            unindexedJuzCount = unindexedJuz,
            isOrderValid = isOrderValid,
            isIndexVerified = metadata.indexData.isVerified && unindexedSurahs == 0 && unindexedJuz == 0,
            rightsConfirmed = metadata.rightsConfirmed,
            aiFreeConfirmed = metadata.aiFreeConfirmed,
            issues = issues
        )
    }
}
