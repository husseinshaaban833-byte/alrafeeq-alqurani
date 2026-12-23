package com.example.mushafs.qatar

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.local.QuranCatalog
import com.example.data.model.BookmarkColorTag
import com.example.mushafs.core.MushafBookmarkEntry
import com.example.mushafs.core.MushafReadingPosition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.security.SecureRandom
import java.util.Base64
import java.util.Locale
import java.util.UUID
import java.util.zip.ZipInputStream
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

private val Context.qatarMushafDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "qatar_mushaf_prefs"
)

/**
 * Isolated storage & persistence repository for مصحف قطر المصوّر.
 * - Independent folders under `filesDir/mushafs/qatar/` (pages, backup, thumbs, metadata.json)
 * - Never mixes files with other Mushafs
 * - Preserves original image bytes without re-encoding or altering Quranic text
 * - Independent DataStore for reading position, bookmarks, night mode, and salted admin PIN hash
 */
class QatarMushafRepository(context: Context) {

    private val appContext = context.applicationContext
    val baseDir = File(appContext.filesDir, QatarMushafProfile.BASE_DIR).apply { mkdirs() }
    val pagesDir = File(appContext.filesDir, QatarMushafProfile.PAGES_DIR).apply { mkdirs() }
    val backupDir = File(appContext.filesDir, QatarMushafProfile.BACKUP_DIR).apply { mkdirs() }
    val thumbsDir = File(appContext.filesDir, QatarMushafProfile.THUMBS_DIR).apply { mkdirs() }
    private val metadataFile = File(baseDir, QatarMushafProfile.METADATA_FILE)

    private object Keys {
        val LAST_PAGE = intPreferencesKey("last_page")
        val LAST_SURAH = intPreferencesKey("last_surah")
        val LAST_SURAH_NAME = stringPreferencesKey("last_surah_name")
        val LAST_AYAH = intPreferencesKey("last_ayah")
        val LAST_JUZ = intPreferencesKey("last_juz")
        val LAST_UPDATED = longPreferencesKey("last_updated_ms")
        val BOOKMARKS_JSON = stringPreferencesKey("bookmarks_json")
        val NIGHT_MODE = booleanPreferencesKey("night_mode")
        val ADMIN_HASH = stringPreferencesKey("admin_pin_hash")
        val ADMIN_SALT = stringPreferencesKey("admin_pin_salt")
    }

    val lastPosition: Flow<MushafReadingPosition?> = appContext.qatarMushafDataStore.data.map { prefs ->
        val page = prefs[Keys.LAST_PAGE] ?: return@map null
        MushafReadingPosition(
            mushafId = QatarMushafProfile.MUSHAF_ID,
            pageNumber = page.coerceAtLeast(1),
            surahNumber = (prefs[Keys.LAST_SURAH] ?: 1).coerceIn(1, 114),
            surahName = prefs[Keys.LAST_SURAH_NAME] ?: QuranCatalog.getSurah(1).arabicName,
            ayahNumber = (prefs[Keys.LAST_AYAH] ?: 1).coerceAtLeast(1),
            juzNumber = (prefs[Keys.LAST_JUZ] ?: 1).coerceIn(1, 30),
            updatedAtMillis = prefs[Keys.LAST_UPDATED] ?: 0L
        )
    }

    val bookmarks: Flow<List<MushafBookmarkEntry>> = appContext.qatarMushafDataStore.data.map { prefs ->
        decodeBookmarks(prefs[Keys.BOOKMARKS_JSON])
    }

    val nightMode: Flow<Boolean> = appContext.qatarMushafDataStore.data.map { prefs ->
        prefs[Keys.NIGHT_MODE] ?: false
    }

    val hasAdminPasscode: Flow<Boolean> = appContext.qatarMushafDataStore.data.map { prefs ->
        !prefs[Keys.ADMIN_HASH].isNullOrBlank()
    }

    suspend fun saveLastPosition(
        pageNumber: Int,
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        juzNumber: Int
    ) {
        appContext.qatarMushafDataStore.edit { prefs ->
            prefs[Keys.LAST_PAGE] = pageNumber.coerceAtLeast(1)
            prefs[Keys.LAST_SURAH] = surahNumber.coerceIn(1, 114)
            prefs[Keys.LAST_SURAH_NAME] = surahName
            prefs[Keys.LAST_AYAH] = ayahNumber.coerceAtLeast(1)
            prefs[Keys.LAST_JUZ] = juzNumber.coerceIn(1, 30)
            prefs[Keys.LAST_UPDATED] = System.currentTimeMillis()
        }
    }

    suspend fun setNightMode(enabled: Boolean) {
        appContext.qatarMushafDataStore.edit { it[Keys.NIGHT_MODE] = enabled }
    }

    suspend fun saveOrUpdateBookmark(
        pageNumber: Int,
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        colorTag: BookmarkColorTag,
        note: String,
        pageLevel: Boolean,
        existingId: String? = null
    ): Boolean {
        val now = System.currentTimeMillis()
        appContext.qatarMushafDataStore.edit { prefs ->
            val current = decodeBookmarks(prefs[Keys.BOOKMARKS_JSON]).toMutableList()
            val idx = if (existingId != null) current.indexOfFirst { it.id == existingId } else -1
            if (idx >= 0) {
                current[idx] = current[idx].copy(
                    pageNumber = pageNumber,
                    surahNumber = surahNumber,
                    surahName = surahName,
                    ayahNumber = ayahNumber,
                    colorTag = colorTag,
                    note = note.trim(),
                    pageLevel = pageLevel,
                    updatedAtMillis = now
                )
            } else {
                current.add(
                    0,
                    MushafBookmarkEntry(
                        id = existingId ?: "qatar_bm_${UUID.randomUUID()}",
                        mushafId = QatarMushafProfile.MUSHAF_ID,
                        pageNumber = pageNumber,
                        surahNumber = surahNumber,
                        surahName = surahName,
                        ayahNumber = ayahNumber,
                        note = note.trim(),
                        colorTag = colorTag,
                        pageLevel = pageLevel,
                        createdAtMillis = now,
                        updatedAtMillis = now
                    )
                )
            }
            prefs[Keys.BOOKMARKS_JSON] = encodeBookmarks(current)
        }
        return true
    }

    suspend fun deleteBookmark(bookmarkId: String) {
        appContext.qatarMushafDataStore.edit { prefs ->
            val updated = decodeBookmarks(prefs[Keys.BOOKMARKS_JSON]).filterNot { it.id == bookmarkId }
            prefs[Keys.BOOKMARKS_JSON] = encodeBookmarks(updated)
        }
    }

    // --- Admin authorization (PBKDF2 salted hash — zero hardcoded secrets) ---

    suspend fun setupAdminPasscode(pin: String): Boolean {
        if (pin.length < 4) return false
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash = pbkdf2Hash(pin, salt)
        appContext.qatarMushafDataStore.edit { prefs ->
            prefs[Keys.ADMIN_SALT] = Base64.getEncoder().encodeToString(salt)
            prefs[Keys.ADMIN_HASH] = hash
        }
        return true
    }

    suspend fun verifyAdminPasscode(pin: String): Boolean {
        var matched = false
        appContext.qatarMushafDataStore.edit { prefs ->
            val saltB64 = prefs[Keys.ADMIN_SALT] ?: return@edit
            val expectedHash = prefs[Keys.ADMIN_HASH] ?: return@edit
            val salt = runCatching { Base64.getDecoder().decode(saltB64) }.getOrNull() ?: return@edit
            matched = pbkdf2Hash(pin, salt) == expectedHash
        }
        return matched
    }

    private fun pbkdf2Hash(pin: String, salt: ByteArray): String {
        val spec = PBEKeySpec(pin.toCharArray(), salt, 12_000, 256)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val bytes = factory.generateSecret(spec).encoded
        return Base64.getEncoder().encodeToString(bytes)
    }

    // --- Metadata manifest (JSON) ---

    fun loadMetadata(): QatarMushafMetadata {
        if (!metadataFile.exists()) return QatarMushafMetadata()
        return runCatching {
            val raw = metadataFile.readText()
            decodeMetadata(JSONObject(raw))
        }.getOrDefault(QatarMushafMetadata())
    }

    fun saveMetadata(metadata: QatarMushafMetadata): QatarMushafMetadata {
        val stamped = metadata.copy(
            lastUpdatedMillis = System.currentTimeMillis(),
            pages = QatarPageValidationAndSorter.sortPages(metadata.pages)
        )
        metadataFile.writeText(encodeMetadata(stamped).toString(2))
        QatarMushafRuntimeState.update(stamped)
        return stamped
    }

    fun getPageFile(record: QatarPageRecord): File = File(pagesDir, record.fileName)

    fun getPageFileForNumber(pageNumber: Int, metadata: QatarMushafMetadata = loadMetadata()): File? {
        val record = metadata.pages.firstOrNull { it.pageNumber == pageNumber && !it.isCorrupt } ?: return null
        val file = File(pagesDir, record.fileName)
        return if (file.exists() && file.length() > 0L) file else null
    }

    fun getThumbFile(record: QatarPageRecord): File? {
        val file = File(thumbsDir, "thumb_${record.pageNumber}.jpg")
        return if (file.exists()) file else getPageFile(record).takeIf { it.exists() }
    }

    // --- Safe file & ZIP importing ---

    suspend fun inspectSelectedUris(uris: List<Uri>): List<QatarUploadQueueItem> = withContext(Dispatchers.IO) {
        uris.mapIndexed { idx, uri ->
            val name = queryDisplayName(uri) ?: "page_${idx + 1}.jpg"
            val mime = runCatching { appContext.contentResolver.getType(uri) }.getOrNull()
            val ext = QatarPageValidationAndSorter.normalizeExtension(name, mime) ?: "invalid"
            QatarUploadQueueItem(
                id = "${UUID.randomUUID()}",
                sourceUri = uri.toString(),
                originalName = name,
                detectedPageNumber = QatarPageValidationAndSorter.extractPageNumber(name),
                extension = ext,
                status = if (ext == "invalid") QatarUploadStatus.FAILED else QatarUploadStatus.PENDING,
                errorMessage = if (ext == "invalid") "صيغة غير مدعومة (المسموح: PNG, JPG, JPEG, WebP)" else null
            )
        }
    }

    suspend fun listImagesInTreeUri(treeUri: Uri): List<Uri> = withContext(Dispatchers.IO) {
        val result = mutableListOf<Uri>()
        runCatching {
            val docId = DocumentsContract.getTreeDocumentId(treeUri)
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)
            val projection = arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE
            )
            appContext.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameIdx = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeIdx = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
                while (cursor.moveToNext()) {
                    val childId = cursor.getString(idIdx)
                    val name = cursor.getString(nameIdx) ?: ""
                    val mime = cursor.getString(mimeIdx) ?: ""
                    if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                        val subTree = DocumentsContract.buildDocumentUriUsingTree(treeUri, childId)
                        result.addAll(listImagesInSubdir(treeUri, childId))
                        subTree // keep lint quiet
                    } else if (QatarPageValidationAndSorter.normalizeExtension(name, mime) != null) {
                        result.add(DocumentsContract.buildDocumentUriUsingTree(treeUri, childId))
                    }
                }
            }
        }
        result
    }

    private fun listImagesInSubdir(treeUri: Uri, parentDocId: String): List<Uri> {
        val out = mutableListOf<Uri>()
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE
        )
        runCatching {
            appContext.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameIdx = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeIdx = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
                while (cursor.moveToNext()) {
                    val childId = cursor.getString(idIdx)
                    val name = cursor.getString(nameIdx) ?: ""
                    val mime = cursor.getString(mimeIdx) ?: ""
                    if (mime != DocumentsContract.Document.MIME_TYPE_DIR &&
                        QatarPageValidationAndSorter.normalizeExtension(name, mime) != null
                    ) {
                        out.add(DocumentsContract.buildDocumentUriUsingTree(treeUri, childId))
                    }
                }
            }
        }
        return out
    }

    suspend fun importImageBytesForPage(
        pageNumber: Int,
        originalFileName: String,
        extension: String,
        bytes: ByteArray,
        allowReplace: Boolean
    ): Result<QatarPageRecord> = withContext(Dispatchers.IO) {
        if (pageNumber !in 1..2000) {
            return@withContext Result.failure(IllegalArgumentException("رقم الصفحة غير صالح: $pageNumber"))
        }
        if (bytes.isEmpty() || bytes.size > QatarMushafProfile.MAX_IMAGE_BYTES) {
            return@withContext Result.failure(IllegalArgumentException("حجم الصورة غير مقبول أو يتجاوز الحد المسموح."))
        }
        if (!QatarPageValidationAndSorter.hasValidImageMagicBytes(bytes)) {
            return@withContext Result.failure(IllegalArgumentException("الملف ليس صورة صالحة (تم رفضه أمنياً)."))
        }

        val normExt = extension.lowercase(Locale.US).let { if (it == "jpeg") "jpg" else it }
        if (normExt !in QatarMushafProfile.ALLOWED_EXTENSIONS) {
            return@withContext Result.failure(IllegalArgumentException("صيغة غير مدعومة: $normExt"))
        }

        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, boundsOpts)
        val isCorrupt = boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0
        if (isCorrupt) {
            return@withContext Result.failure(IllegalArgumentException("تعذر قراءة أبعاد الصورة — الملف تالف."))
        }

        val sha = QatarPageValidationAndSorter.sha256Hex(bytes)
        val current = loadMetadata()
        val existingByPage = current.pages.firstOrNull { it.pageNumber == pageNumber }
        if (existingByPage != null && !allowReplace) {
            return@withContext Result.failure(IllegalStateException("DUPLICATE_PAGE:$pageNumber"))
        }

        val targetFileName = QatarMushafProfile.formatUnifiedFileName(pageNumber, normExt)
        val targetFile = File(pagesDir, targetFileName)

        // Create backup before overwriting an existing page so admin can rollback/undo
        var hasBackup = existingByPage?.hasBackup ?: false
        if (existingByPage != null) {
            val prevFile = File(pagesDir, existingByPage.fileName)
            if (prevFile.exists()) {
                val backupFile = File(backupDir, "backup_${pageNumber}_${existingByPage.fileName}")
                runCatching { prevFile.copyTo(backupFile, overwrite = true) }
                hasBackup = backupFile.exists()
                if (existingByPage.fileName != targetFileName) {
                    prevFile.delete()
                }
            }
        }

        // Preserve original unmodified image bytes
        FileOutputStream(targetFile).use { it.write(bytes) }

        // Generate lightweight cached thumbnail for fast admin browsing (never alters original!)
        generateThumbnail(bytes, File(thumbsDir, "thumb_$pageNumber.jpg"))

        val newRecord = QatarPageRecord(
            pageNumber = pageNumber,
            fileName = targetFileName,
            originalFileName = originalFileName,
            extension = normExt,
            fileSizeBytes = bytes.size.toLong(),
            widthPx = boundsOpts.outWidth,
            heightPx = boundsOpts.outHeight,
            sha256 = sha,
            isCorrupt = false,
            reviewStatus = QatarPageReviewStatus.PENDING,
            uploadedAtMillis = System.currentTimeMillis(),
            hasBackup = hasBackup
        )

        val updatedPages = current.pages.filterNot { it.pageNumber == pageNumber } + newRecord
        saveMetadata(current.copy(pages = updatedPages))
        Result.success(newRecord)
    }

    suspend fun importSingleUri(
        uri: Uri,
        forcedPageNumber: Int? = null,
        allowReplace: Boolean = true
    ): Result<QatarPageRecord> = withContext(Dispatchers.IO) {
        val name = queryDisplayName(uri) ?: "page.jpg"
        val mime = runCatching { appContext.contentResolver.getType(uri) }.getOrNull()
        val ext = QatarPageValidationAndSorter.normalizeExtension(name, mime)
            ?: return@withContext Result.failure(IllegalArgumentException("صيغة غير مدعومة: $name"))
        val pageNum = forcedPageNumber ?: QatarPageValidationAndSorter.extractPageNumber(name)
            ?: return@withContext Result.failure(IllegalArgumentException("تعذر استخراج رقم الصفحة من اسم الملف: $name"))

        val bytes = readBytesLimited(uri, QatarMushafProfile.MAX_IMAGE_BYTES)
            ?: return@withContext Result.failure(IllegalArgumentException("تعذر قراءة الملف أو يتجاوز الحد المسموح: $name"))

        importImageBytesForPage(pageNum, name, ext, bytes, allowReplace)
    }

    suspend fun importZipUri(
        zipUri: Uri,
        allowReplace: Boolean = false,
        onProgress: (QatarUploadProgress) -> Unit = {}
    ): QatarUploadProgress = withContext(Dispatchers.IO) {
        var processed = 0
        var success = 0
        var failed = 0
        var duplicates = 0
        var totalBytesRead = 0L

        onProgress(QatarUploadProgress(isRunning = true, message = "جاري فحص ملف ZIP..."))
        runCatching {
            appContext.contentResolver.openInputStream(zipUri)?.use { rawIn ->
                ZipInputStream(rawIn).use { zis ->
                    var entry = zis.nextEntry
                    while (entry != null && processed < QatarMushafProfile.MAX_ZIP_ENTRIES) {
                        val name = entry.name
                        if (!entry.isDirectory && QatarPageValidationAndSorter.isSafeZipEntryName(name)) {
                            val ext = QatarPageValidationAndSorter.normalizeExtension(name)
                            if (ext != null) {
                                processed++
                                val out = ByteArrayOutputStream()
                                val buf = ByteArray(16 * 1024)
                                var entryBytes = 0L
                                var read = zis.read(buf)
                                while (read != -1) {
                                    entryBytes += read
                                    totalBytesRead += read
                                    if (entryBytes > QatarMushafProfile.MAX_IMAGE_BYTES ||
                                        totalBytesRead > QatarMushafProfile.MAX_ZIP_TOTAL_BYTES
                                    ) {
                                        break
                                    }
                                    out.write(buf, 0, read)
                                    read = zis.read(buf)
                                }
                                val pageNum = QatarPageValidationAndSorter.extractPageNumber(name)
                                if (pageNum == null || entryBytes > QatarMushafProfile.MAX_IMAGE_BYTES) {
                                    failed++
                                } else {
                                    val res = importImageBytesForPage(pageNum, name, ext, out.toByteArray(), allowReplace)
                                    if (res.isSuccess) {
                                        success++
                                    } else if (res.exceptionOrNull()?.message?.startsWith("DUPLICATE_PAGE") == true) {
                                        duplicates++
                                    } else {
                                        failed++
                                    }
                                }
                                onProgress(
                                    QatarUploadProgress(
                                        isRunning = true,
                                        processedCount = processed,
                                        totalCount = processed,
                                        successCount = success,
                                        failedCount = failed,
                                        duplicateCount = duplicates,
                                        currentFileName = name.substringAfterLast('/')
                                    )
                                )
                            }
                        }
                        zis.closeEntry()
                        entry = zis.nextEntry
                    }
                }
            }
        }.onFailure {
            return@withContext QatarUploadProgress(
                isRunning = false,
                processedCount = processed,
                totalCount = processed,
                successCount = success,
                failedCount = failed + 1,
                duplicateCount = duplicates,
                message = "فشل قراءة ملف ZIP: ${it.message}"
            )
        }

        QatarUploadProgress(
            isRunning = false,
            processedCount = processed,
            totalCount = processed,
            successCount = success,
            failedCount = failed,
            duplicateCount = duplicates,
            message = "اكتمل استيراد ZIP: نجح $success • مكرر $duplicates • فشل $failed"
        )
    }

    fun deletePage(pageNumber: Int): QatarMushafMetadata {
        val current = loadMetadata()
        val target = current.pages.firstOrNull { it.pageNumber == pageNumber }
        if (target != null) {
            File(pagesDir, target.fileName).delete()
            File(thumbsDir, "thumb_$pageNumber.jpg").delete()
        }
        return saveMetadata(current.copy(pages = current.pages.filterNot { it.pageNumber == pageNumber }))
    }

    fun rollbackPageFromBackup(pageNumber: Int): Result<QatarMushafMetadata> {
        val current = loadMetadata()
        val record = current.pages.firstOrNull { it.pageNumber == pageNumber }
            ?: return Result.failure(IllegalStateException("الصفحة غير موجودة"))
        val backupFile = backupDir.listFiles()?.firstOrNull {
            it.name.startsWith("backup_${pageNumber}_")
        } ?: return Result.failure(IllegalStateException("لا توجد نسخة احتياطية لهذه الصفحة"))

        val targetFile = File(pagesDir, record.fileName)
        backupFile.copyTo(targetFile, overwrite = true)
        val bytes = targetFile.readBytes()
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        generateThumbnail(bytes, File(thumbsDir, "thumb_$pageNumber.jpg"))

        val restored = record.copy(
            fileSizeBytes = bytes.size.toLong(),
            widthPx = opts.outWidth,
            heightPx = opts.outHeight,
            sha256 = QatarPageValidationAndSorter.sha256Hex(bytes),
            isCorrupt = false,
            reviewStatus = QatarPageReviewStatus.PENDING,
            uploadedAtMillis = System.currentTimeMillis()
        )
        val updated = saveMetadata(
            current.copy(pages = current.pages.filterNot { it.pageNumber == pageNumber } + restored)
        )
        return Result.success(updated)
    }

    fun reorderPage(oldPageNumber: Int, newPageNumber: Int): Result<QatarMushafMetadata> {
        if (newPageNumber !in 1..2000) return Result.failure(IllegalArgumentException("رقم غير صالح"))
        val current = loadMetadata()
        val target = current.pages.firstOrNull { it.pageNumber == oldPageNumber }
            ?: return Result.failure(IllegalStateException("الصفحة غير موجودة"))
        if (current.pages.any { it.pageNumber == newPageNumber && it.pageNumber != oldPageNumber }) {
            // Swap cleanly!
            val other = current.pages.first { it.pageNumber == newPageNumber }
            val tempA = File(pagesDir, "tmp_swap_a.${target.extension}")
            val fileA = File(pagesDir, target.fileName)
            val fileB = File(pagesDir, other.fileName)
            val newNameA = QatarMushafProfile.formatUnifiedFileName(newPageNumber, target.extension)
            val newNameB = QatarMushafProfile.formatUnifiedFileName(oldPageNumber, other.extension)
            if (fileA.exists()) fileA.renameTo(tempA)
            if (fileB.exists()) fileB.renameTo(File(pagesDir, newNameB))
            if (tempA.exists()) tempA.renameTo(File(pagesDir, newNameA))
            val updatedPages = current.pages.map { rec ->
                when (rec.pageNumber) {
                    oldPageNumber -> rec.copy(pageNumber = newPageNumber, fileName = newNameA)
                    newPageNumber -> rec.copy(pageNumber = oldPageNumber, fileName = newNameB)
                    else -> rec
                }
            }
            return Result.success(saveMetadata(current.copy(pages = updatedPages)))
        } else {
            val fileA = File(pagesDir, target.fileName)
            val newNameA = QatarMushafProfile.formatUnifiedFileName(newPageNumber, target.extension)
            if (fileA.exists()) fileA.renameTo(File(pagesDir, newNameA))
            val updatedPages = current.pages.map { rec ->
                if (rec.pageNumber == oldPageNumber) rec.copy(pageNumber = newPageNumber, fileName = newNameA) else rec
            }
            return Result.success(saveMetadata(current.copy(pages = updatedPages)))
        }
    }

    fun setPageReviewStatus(pageNumber: Int, status: QatarPageReviewStatus): QatarMushafMetadata {
        val current = loadMetadata()
        val updated = current.pages.map { if (it.pageNumber == pageNumber) it.copy(reviewStatus = status) else it }
        return saveMetadata(current.copy(pages = updated))
    }

    fun getStorageUsedBytes(): Long =
        (pagesDir.listFiles()?.sumOf { it.length() } ?: 0L) +
            (thumbsDir.listFiles()?.sumOf { it.length() } ?: 0L)

    private fun generateThumbnail(bytes: ByteArray, outFile: File) {
        runCatching {
            val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
            val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts) ?: return
            FileOutputStream(outFile).use { out ->
                bmp.compress(Bitmap.CompressFormat.JPEG, 78, out)
            }
            bmp.recycle()
        }
    }

    private fun readBytesLimited(uri: Uri, maxBytes: Long): ByteArray? = runCatching {
        appContext.contentResolver.openInputStream(uri)?.use { input ->
            val out = ByteArrayOutputStream()
            val buf = ByteArray(16 * 1024)
            var total = 0L
            var read = input.read(buf)
            while (read != -1) {
                total += read
                if (total > maxBytes) return null
                out.write(buf, 0, read)
                read = input.read(buf)
            }
            out.toByteArray()
        }
    }.getOrNull()

    private fun queryDisplayName(uri: Uri): String? = runCatching {
        appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }.getOrNull()

    // --- JSON serialization ---

    private fun encodeMetadata(m: QatarMushafMetadata): JSONObject = JSONObject().apply {
        put("expectedPageCount", m.expectedPageCount)
        put("editionLabel", m.editionLabel)
        put("publishState", m.publishState.name)
        put("rightsConfirmed", m.rightsConfirmed)
        put("aiFreeConfirmed", m.aiFreeConfirmed)
        put("officialPackageUrl", m.officialPackageUrl)
        put("lastUpdatedMillis", m.lastUpdatedMillis)
        put("lastReviewedMillis", m.lastReviewedMillis)
        put("pages", JSONArray().apply {
            m.pages.forEach { p ->
                put(JSONObject().apply {
                    put("pageNumber", p.pageNumber)
                    put("fileName", p.fileName)
                    put("originalFileName", p.originalFileName)
                    put("extension", p.extension)
                    put("fileSizeBytes", p.fileSizeBytes)
                    put("widthPx", p.widthPx)
                    put("heightPx", p.heightPx)
                    put("sha256", p.sha256)
                    put("isCorrupt", p.isCorrupt)
                    put("reviewStatus", p.reviewStatus.name)
                    put("uploadedAtMillis", p.uploadedAtMillis)
                    put("hasBackup", p.hasBackup)
                })
            }
        })
        put("indexVerified", m.indexData.isVerified)
        put("surahStarts", JSONArray().apply {
            m.indexData.surahs.forEach { s ->
                put(JSONObject().apply {
                    put("n", s.surahNumber)
                    put("p", s.startPage)
                })
            }
        })
        put("juzStarts", JSONArray().apply {
            m.indexData.ajza.forEach { j ->
                put(JSONObject().apply {
                    put("n", j.juzNumber)
                    put("p", j.startPage)
                })
            }
        })
        put("hizbStarts", JSONArray().apply {
            m.indexData.ahzab.forEach { h ->
                put(JSONObject().apply {
                    put("n", h.hizbNumber)
                    put("p", h.startPage)
                })
            }
        })
    }

    private fun decodeMetadata(obj: JSONObject): QatarMushafMetadata {
        val pagesArr = obj.optJSONArray("pages") ?: JSONArray()
        val pages = buildList {
            for (i in 0 until pagesArr.length()) {
                val p = pagesArr.optJSONObject(i) ?: continue
                add(
                    QatarPageRecord(
                        pageNumber = p.optInt("pageNumber"),
                        fileName = p.optString("fileName"),
                        originalFileName = p.optString("originalFileName"),
                        extension = p.optString("extension", "jpg"),
                        fileSizeBytes = p.optLong("fileSizeBytes"),
                        widthPx = p.optInt("widthPx"),
                        heightPx = p.optInt("heightPx"),
                        sha256 = p.optString("sha256"),
                        isCorrupt = p.optBoolean("isCorrupt"),
                        reviewStatus = runCatching {
                            QatarPageReviewStatus.valueOf(p.optString("reviewStatus"))
                        }.getOrDefault(QatarPageReviewStatus.PENDING),
                        uploadedAtMillis = p.optLong("uploadedAtMillis"),
                        hasBackup = p.optBoolean("hasBackup")
                    )
                )
            }
        }
        val surahMap = mutableMapOf<Int, Int>()
        obj.optJSONArray("surahStarts")?.let { arr ->
            for (i in 0 until arr.length()) {
                val s = arr.optJSONObject(i) ?: continue
                surahMap[s.optInt("n")] = s.optInt("p")
            }
        }
        val juzMap = mutableMapOf<Int, Int>()
        obj.optJSONArray("juzStarts")?.let { arr ->
            for (i in 0 until arr.length()) {
                val j = arr.optJSONObject(i) ?: continue
                juzMap[j.optInt("n")] = j.optInt("p")
            }
        }
        val ahzab = buildList {
            obj.optJSONArray("hizbStarts")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val h = arr.optJSONObject(i) ?: continue
                    add(QatarHizbIndexEntry(h.optInt("n"), h.optInt("p")))
                }
            }
        }
        return QatarMushafMetadata(
            expectedPageCount = obj.optInt("expectedPageCount", 0),
            editionLabel = obj.optString("editionLabel", "مصحف قطر المصوّر المعتمد"),
            publishState = runCatching {
                QatarPublishState.valueOf(obj.optString("publishState"))
            }.getOrDefault(QatarPublishState.UNPUBLISHED),
            rightsConfirmed = obj.optBoolean("rightsConfirmed", false),
            aiFreeConfirmed = obj.optBoolean("aiFreeConfirmed", false),
            officialPackageUrl = obj.optString("officialPackageUrl", ""),
            lastUpdatedMillis = obj.optLong("lastUpdatedMillis", 0L),
            lastReviewedMillis = obj.optLong("lastReviewedMillis", 0L),
            pages = QatarPageValidationAndSorter.sortPages(pages),
            indexData = QatarMushafIndexData(
                isVerified = obj.optBoolean("indexVerified", false),
                surahs = QatarMushafIndexData.defaultEmptySurahEntries().map {
                    it.copy(startPage = surahMap[it.surahNumber] ?: 0)
                },
                ajza = QatarMushafIndexData.defaultEmptyJuzEntries().map {
                    it.copy(startPage = juzMap[it.juzNumber] ?: 0)
                },
                ahzab = ahzab
            )
        )
    }

    private fun encodeBookmarks(list: List<MushafBookmarkEntry>): String = JSONArray().apply {
        list.forEach { bm ->
            put(JSONObject().apply {
                put("id", bm.id)
                put("pageNumber", bm.pageNumber)
                put("surahNumber", bm.surahNumber)
                put("surahName", bm.surahName)
                put("ayahNumber", bm.ayahNumber)
                put("note", bm.note)
                put("colorTag", bm.colorTag.name)
                put("pageLevel", bm.pageLevel)
                put("createdAtMillis", bm.createdAtMillis)
                put("updatedAtMillis", bm.updatedAtMillis)
            })
        }
    }.toString()

    private fun decodeBookmarks(raw: String?): List<MushafBookmarkEntry> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        MushafBookmarkEntry(
                            id = o.optString("id"),
                            mushafId = QatarMushafProfile.MUSHAF_ID,
                            pageNumber = o.optInt("pageNumber", 1),
                            surahNumber = o.optInt("surahNumber", 1),
                            surahName = o.optString("surahName", "الفاتحة"),
                            ayahNumber = o.optInt("ayahNumber", 1),
                            note = o.optString("note", ""),
                            colorTag = runCatching {
                                BookmarkColorTag.valueOf(o.optString("colorTag"))
                            }.getOrDefault(BookmarkColorTag.YELLOW),
                            pageLevel = o.optBoolean("pageLevel", true),
                            createdAtMillis = o.optLong("createdAtMillis"),
                            updatedAtMillis = o.optLong("updatedAtMillis")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}

/**
 * In-memory reactive snapshot of Qatar Mushaf metadata so `MushafsRegistry` and
 * `QatarMushafPageMap` stay up to date whenever the admin uploads, indexes, or publishes.
 */
object QatarMushafRuntimeState {
    private val _metadata = MutableStateFlow(QatarMushafMetadata())
    val metadata: StateFlow<QatarMushafMetadata> = _metadata.asStateFlow()

    fun update(meta: QatarMushafMetadata) {
        _metadata.value = meta
    }

    fun ensureLoaded(context: Context): QatarMushafMetadata {
        val loaded = QatarMushafRepository(context).loadMetadata()
        _metadata.value = loaded
        return loaded
    }
}
