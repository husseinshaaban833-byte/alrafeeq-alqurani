package com.example.mushafs.qatar

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.data.local.QuranCatalog
import com.example.mushafs.core.MushafDefinition
import com.example.mushafs.core.MushafSourceType
import java.util.Locale

/**
 * Palette & visual identity for مصحف قطر المصوّر:
 * Dark emerald green, quiet antique gold, and warm ivory.
 */
object QatarMushafColors {
    val DeepEmerald = Color(0xFF0B3D2E)
    val EmeraldSurface = Color(0xFF104F3C)
    val QuietGold = Color(0xFFC9A961)
    val SoftGoldText = Color(0xFFE7D4A1)
    val WarmIvory = Color(0xFFF7F3E8)
    val NightCanvas = Color(0xFF0A1411)
    val NightSurface = Color(0xFF13221D)
    val MutedError = Color(0xFFC62828)
    val VerifiedGreen = Color(0xFF2E7D32)
}

object QatarMushafProfile {
    const val MUSHAF_ID = "qatar_images"
    const val BASE_DIR = "mushafs/qatar"
    const val PAGES_DIR = "mushafs/qatar/pages"
    const val BACKUP_DIR = "mushafs/qatar/backup"
    const val THUMBS_DIR = "mushafs/qatar/thumbs"
    const val METADATA_FILE = "metadata.json"

    const val MAX_IMAGE_BYTES = 25L * 1024L * 1024L // 25 MB safety limit per page
    const val MAX_ZIP_ENTRIES = 1000
    const val MAX_ZIP_TOTAL_BYTES = 1_200L * 1024L * 1024L // 1.2 GB guard against zip bombs
    const val MIN_RECOMMENDED_WIDTH_PX = 500
    const val MIN_RECOMMENDED_HEIGHT_PX = 700

    val ALLOWED_EXTENSIONS = setOf("png", "jpg", "jpeg", "webp")

    const val ARABIC_TITLE = "مصحف قطر"
    const val SHORT_ARABIC_TITLE = "مصحف قطر"
    const val ENGLISH_TITLE = "Qatar Mushaf (Official Scanned Edition)"
    const val DESCRIPTION =
        "مصحف قطر المصوّر المستقل بصور الصفحات الأصلية المعتمدة كما هي تماماً دون تغيير النص أو الخط أو التشكيل أو علامات الوقف، مع نظام رفع وإدارة وفحص ونشر للمشرف وقراءة بدون إنترنت."
    const val RIWAYAH = "حفص عن عاصم"
    const val SCRIPT_LABEL = "صور أصلية معتمدة (PNG / JPG / WebP)"

    fun buildDefinition(metadata: QatarMushafMetadata = QatarMushafMetadata()): MushafDefinition {
        val pageCount = if (metadata.expectedPageCount > 0) metadata.expectedPageCount else metadata.pages.size
        val badge = when (metadata.publishState) {
            QatarPublishState.PUBLISHED -> if (pageCount > 0) "$pageCount صفحة • معتمد ومنشور" else "منشور"
            QatarPublishState.UNDER_REVIEW -> "قيد المراجعة العلمية"
            QatarPublishState.UNPUBLISHED -> "غير منشور • بانتظار الصور الأصلية"
        }
        return MushafDefinition(
            id = MUSHAF_ID,
            arabicTitle = ARABIC_TITLE,
            shortArabicTitle = SHORT_ARABIC_TITLE,
            englishTitle = ENGLISH_TITLE,
            description = DESCRIPTION,
            totalPages = pageCount,
            riwayah = RIWAYAH,
            scriptLabel = SCRIPT_LABEL,
            sourceType = MushafSourceType.MODULAR_IMAGES,
            isRemovable = true,
            accentColorHex = 0xFF0B3D2EL,
            secondaryColorHex = 0xFFC9A961L,
            badgeText = badge,
            supportsSearch = true,
            supportsAudio = true,
            supportsBookmarks = true,
            supportsLastPosition = true
        )
    }

    fun formatUnifiedFileName(pageNumber: Int, extension: String): String {
        val cleanExt = extension.lowercase(Locale.US).let {
            if (it == "jpeg") "jpg" else if (it in ALLOWED_EXTENSIONS) it else "jpg"
        }
        return String.format(Locale.US, "page_%03d.%s", pageNumber.coerceAtLeast(1), cleanExt)
    }
}

enum class QatarPublishState(val arabicLabel: String) {
    UNPUBLISHED("غير منشور"),
    UNDER_REVIEW("قيد المراجعة"),
    PUBLISHED("منشور للمستخدمين")
}

enum class QatarPageReviewStatus(val arabicLabel: String) {
    PENDING("بانتظار المراجعة"),
    APPROVED("مراجعة ومعتمدة"),
    NEEDS_FIX("تحتاج مراجعة"),
    CORRUPT("ملف تالف")
}

enum class QatarUploadStatus(val arabicLabel: String) {
    PENDING("في الانتظار"),
    UPLOADING("جاري الرفع"),
    SUCCESS("تم الرفع"),
    DUPLICATE("مكرر"),
    FAILED("فشل")
}

@Immutable
data class QatarPageRecord(
    val pageNumber: Int,
    val fileName: String,
    val originalFileName: String,
    val extension: String,
    val fileSizeBytes: Long,
    val widthPx: Int,
    val heightPx: Int,
    val sha256: String,
    val isCorrupt: Boolean = false,
    val reviewStatus: QatarPageReviewStatus = QatarPageReviewStatus.PENDING,
    val uploadedAtMillis: Long = 0L,
    val hasBackup: Boolean = false
)

@Immutable
data class QatarSurahIndexEntry(
    val surahNumber: Int,
    val arabicName: String,
    val startPage: Int,
    val ayahCount: Int,
    val revelationType: String
)

@Immutable
data class QatarJuzIndexEntry(
    val juzNumber: Int,
    val arabicTitle: String,
    val startPage: Int
)

@Immutable
data class QatarHizbIndexEntry(
    val hizbNumber: Int,
    val startPage: Int
)

@Immutable
data class QatarMushafIndexData(
    val isVerified: Boolean = false,
    val surahs: List<QatarSurahIndexEntry> = defaultEmptySurahEntries(),
    val ajza: List<QatarJuzIndexEntry> = defaultEmptyJuzEntries(),
    val ahzab: List<QatarHizbIndexEntry> = emptyList()
) {
    companion object {
        fun defaultEmptySurahEntries(): List<QatarSurahIndexEntry> =
            QuranCatalog.surahs.map { s ->
                QatarSurahIndexEntry(
                    surahNumber = s.number,
                    arabicName = s.arabicName,
                    startPage = 0,
                    ayahCount = s.ayahCount,
                    revelationType = s.revelationType
                )
            }

        fun defaultEmptyJuzEntries(): List<QatarJuzIndexEntry> =
            QuranCatalog.ajza.map { j ->
                QatarJuzIndexEntry(
                    juzNumber = j.number,
                    arabicTitle = j.arabicTitle,
                    startPage = 0
                )
            }
    }
}

@Immutable
data class QatarMushafMetadata(
    /**
     * Actual page count of the uploaded Qatar Mushaf edition.
     * ZERO means unconfigured — we NEVER assume 604!
     */
    val expectedPageCount: Int = 0,
    val editionLabel: String = "مصحف قطر المصوّر المعتمد",
    val publishState: QatarPublishState = QatarPublishState.UNPUBLISHED,
    val rightsConfirmed: Boolean = false,
    val aiFreeConfirmed: Boolean = false,
    val officialPackageUrl: String = "",
    val lastUpdatedMillis: Long = 0L,
    val lastReviewedMillis: Long = 0L,
    val pages: List<QatarPageRecord> = emptyList(),
    val indexData: QatarMushafIndexData = QatarMushafIndexData()
)

@Immutable
data class QatarValidationReport(
    val expectedTotal: Int,
    val totalUploaded: Int,
    val missingPages: List<Int>,
    val duplicatePageNumbers: List<Int>,
    val duplicateContentHashes: List<String>,
    val corruptPages: List<Int>,
    val lowResolutionPages: List<Int>,
    val unindexedSurahCount: Int,
    val unindexedJuzCount: Int,
    val isOrderValid: Boolean,
    val isIndexVerified: Boolean,
    val rightsConfirmed: Boolean,
    val aiFreeConfirmed: Boolean,
    val issues: List<String>
) {
    val canPublish: Boolean
        get() = expectedTotal > 0 &&
            totalUploaded == expectedTotal &&
            missingPages.isEmpty() &&
            duplicatePageNumbers.isEmpty() &&
            corruptPages.isEmpty() &&
            isOrderValid &&
            isIndexVerified &&
            rightsConfirmed &&
            aiFreeConfirmed
}

@Immutable
data class QatarUploadQueueItem(
    val id: String,
    val sourceUri: String,
    val originalName: String,
    val detectedPageNumber: Int?,
    val extension: String,
    val status: QatarUploadStatus = QatarUploadStatus.PENDING,
    val errorMessage: String? = null,
    val previewFilePath: String? = null
)

@Immutable
data class QatarUploadProgress(
    val isRunning: Boolean = false,
    val processedCount: Int = 0,
    val totalCount: Int = 0,
    val successCount: Int = 0,
    val failedCount: Int = 0,
    val duplicateCount: Int = 0,
    val currentFileName: String = "",
    val message: String? = null
) {
    val fraction: Float
        get() = if (totalCount <= 0) 0f else (processedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
}
