package com.example.data.local.db

import com.example.data.local.QuranCatalog
import com.example.data.model.Ayah
import com.example.data.model.AyahNote
import com.example.data.model.BookmarkColorTag
import com.example.data.model.BookmarkType
import com.example.data.model.FavoriteAyah
import com.example.data.model.ReadingProgress
import com.example.data.model.ReadingSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class BookmarkSaveResult(
    val id: String,
    val wasUpdated: Boolean,
    val isDuplicateSkipped: Boolean
)

class LocalQuranStoreRepository(
    private val dao: QuranLocalDao
) {

    fun observeReadingProgress(): Flow<ReadingProgress> =
        dao.observeReadingProgress().map { entity ->
            val target = entity ?: LocalReadingProgressEntity()
            target.toDomain()
        }

    fun observeFavorites(): Flow<List<FavoriteAyah>> =
        dao.observeFavorites().map { rows ->
            rows.map { it.toDomain() }
        }

    fun observeNotes(): Flow<List<AyahNote>> =
        dao.observeNotes().map { rows ->
            rows.map { r ->
                AyahNote(
                    id = r.id,
                    userId = "local_offline",
                    surahNumber = r.surahNumber.toLong(),
                    surahName = r.surahName,
                    ayahNumber = r.ayahNumber.toLong(),
                    ayahText = r.ayahText,
                    noteText = r.noteText,
                    tag = r.tag
                )
            }
        }

    fun observeCachedSurahNumbers(): Flow<Set<Int>> =
        dao.observeCachedSurahNumbers().map { it.toSet() }

    suspend fun ensureInitialized() {
        if (dao.getReadingProgressOnce() == null) {
            dao.upsertReadingProgress(
                LocalReadingProgressEntity(
                    id = 1,
                    lastSurahNumber = 1,
                    lastSurahName = "الفاتحة",
                    lastAyahNumber = 1,
                    lastPageNumber = 1,
                    khatmahTargetDays = 30,
                    khatmahProgressPercent = 1,
                    surahProgressPercent = 14,
                    pagesReadToday = 0,
                    totalPagesRead = 0,
                    streakCount = 1,
                    updatedAtMillis = 0L
                )
            )
        }
    }

    suspend fun updateReadingProgress(
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        pageNumber: Int,
        khatmahTargetDays: Int,
        pagesReadToday: Int,
        totalPagesRead: Int,
        streakCount: Int,
        timestampMillis: Long = System.currentTimeMillis()
    ) {
        val safeSurah = surahNumber.coerceIn(1, 114)
        val surahAyahCount = QuranCatalog.getSurah(safeSurah).ayahCount.coerceAtLeast(1)
        val safeAyah = ayahNumber.coerceIn(1, surahAyahCount)
        val safePage = pageNumber.coerceIn(1, 604)
        val khatmahPercent = ((safePage / 604.0) * 100.0).toInt().coerceIn(0, 100)
        val surahPercent = ((safeAyah.toFloat() / surahAyahCount.toFloat()) * 100f).toInt().coerceIn(1, 100)
        dao.upsertReadingProgress(
            LocalReadingProgressEntity(
                id = 1,
                lastSurahNumber = safeSurah,
                lastSurahName = surahName.ifBlank { QuranCatalog.getSurah(safeSurah).arabicName }.take(80),
                lastAyahNumber = safeAyah,
                lastPageNumber = safePage,
                khatmahTargetDays = khatmahTargetDays.coerceIn(1, 365),
                khatmahProgressPercent = khatmahPercent,
                surahProgressPercent = surahPercent,
                pagesReadToday = pagesReadToday.coerceIn(0, 604),
                totalPagesRead = totalPagesRead.coerceIn(0, 100_000),
                streakCount = streakCount.coerceIn(0, 10_000),
                updatedAtMillis = timestampMillis
            )
        )
    }

    suspend fun restoreCloudReadingProgress(progress: ReadingProgress) {
        val safeSurah = progress.lastSurahNumber.toInt().coerceIn(1, 114)
        val surahAyahCount = QuranCatalog.getSurah(safeSurah).ayahCount.coerceAtLeast(1)
        val safeAyah = progress.lastAyahNumber.toInt().coerceIn(1, surahAyahCount)
        val safePage = progress.lastPageNumber.toInt().coerceIn(1, 604)
        val restoredTime = progress.effectiveLastReadTimeMillis().takeIf { it > 0L }
            ?: System.currentTimeMillis()
        dao.upsertReadingProgress(
            LocalReadingProgressEntity(
                id = 1,
                lastSurahNumber = safeSurah,
                lastSurahName = progress.lastSurahName.ifBlank { QuranCatalog.getSurah(safeSurah).arabicName }.take(80),
                lastAyahNumber = safeAyah,
                lastPageNumber = safePage,
                khatmahTargetDays = progress.khatmahTargetDays.toInt().coerceIn(1, 365),
                khatmahProgressPercent = progress.khatmahProgressPercent.toInt().coerceIn(0, 100),
                surahProgressPercent = progress.effectiveSurahProgressPercent(surahAyahCount),
                pagesReadToday = progress.pagesReadToday.toInt().coerceIn(0, 604),
                totalPagesRead = progress.totalPagesRead.toInt().coerceIn(0, 100_000),
                streakCount = progress.streakCount.toInt().coerceIn(0, 10_000),
                updatedAtMillis = restoredTime
            )
        )
    }

    suspend fun saveBookmark(
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        pageNumber: Int,
        ayahText: String,
        colorTag: BookmarkColorTag,
        note: String = "",
        pageLevel: Boolean = false,
        existingId: String? = null
    ): BookmarkSaveResult {
        val safeSurah = surahNumber.coerceIn(1, 114)
        val safeAyah = ayahNumber.coerceIn(1, 286)
        val safePage = pageNumber.coerceIn(1, 604)
        val cleanName = surahName.ifBlank { QuranCatalog.getSurah(safeSurah).arabicName }.take(80)
        val cleanText = ayahText.ifBlank { "آية كريمة" }.take(4000)
        val cleanNote = note.trim().take(500)
        val now = System.currentTimeMillis()

        if (!existingId.isNullOrBlank()) {
            val current = dao.getFavoriteById(existingId)
            val preservedCreated = current?.createdAtMillis?.takeIf { it > 0L } ?: now
            dao.upsertFavorite(
                LocalFavoriteEntity(
                    id = existingId,
                    surahNumber = safeSurah,
                    surahName = cleanName,
                    ayahNumber = safeAyah,
                    pageNumber = safePage,
                    ayahText = cleanText,
                    bookmarkType = colorTag.mappedType.name,
                    note = cleanNote,
                    colorTag = colorTag.name,
                    pageLevel = pageLevel,
                    createdAtMillis = preservedCreated,
                    updatedAtMillis = now
                )
            )
            return BookmarkSaveResult(id = existingId, wasUpdated = true, isDuplicateSkipped = false)
        }

        val existingAtPosition = dao.getFavoritesForPosition(safeSurah, safeAyah, pageLevel)
        val sameNoteMatch = existingAtPosition.firstOrNull { it.note.trim() == cleanNote }
        if (sameNoteMatch != null) {
            if (sameNoteMatch.colorTag == colorTag.name && sameNoteMatch.pageNumber == safePage) {
                return BookmarkSaveResult(id = sameNoteMatch.id, wasUpdated = false, isDuplicateSkipped = true)
            }
            val preservedCreated = sameNoteMatch.createdAtMillis.takeIf { it > 0L } ?: now
            dao.upsertFavorite(
                sameNoteMatch.copy(
                    surahName = cleanName,
                    pageNumber = safePage,
                    ayahText = cleanText,
                    bookmarkType = colorTag.mappedType.name,
                    colorTag = colorTag.name,
                    createdAtMillis = preservedCreated,
                    updatedAtMillis = now
                )
            )
            return BookmarkSaveResult(id = sameNoteMatch.id, wasUpdated = true, isDuplicateSkipped = false)
        }

        val targetId = if (existingAtPosition.isEmpty()) {
            if (pageLevel) "page_${safePage}" else "${safeSurah}_${safeAyah}"
        } else {
            val base = if (pageLevel) "page_${safePage}" else "${safeSurah}_${safeAyah}"
            val noteHash = cleanNote.hashCode().toUInt().toString(16)
            "${base}_n_${noteHash}".take(120)
        }

        dao.upsertFavorite(
            LocalFavoriteEntity(
                id = targetId,
                surahNumber = safeSurah,
                surahName = cleanName,
                ayahNumber = safeAyah,
                pageNumber = safePage,
                ayahText = cleanText,
                bookmarkType = colorTag.mappedType.name,
                note = cleanNote,
                colorTag = colorTag.name,
                pageLevel = pageLevel,
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )
        return BookmarkSaveResult(id = targetId, wasUpdated = false, isDuplicateSkipped = false)
    }

    suspend fun saveFavorite(
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        pageNumber: Int,
        ayahText: String,
        bookmarkType: BookmarkType
    ): BookmarkSaveResult = saveBookmark(
        surahNumber = surahNumber,
        surahName = surahName,
        ayahNumber = ayahNumber,
        pageNumber = pageNumber,
        ayahText = ayahText,
        colorTag = BookmarkColorTag.fromBookmarkType(bookmarkType),
        note = "",
        pageLevel = false,
        existingId = null
    )

    suspend fun upsertSyncedFavorite(fav: FavoriteAyah) {
        val docId = fav.id.ifBlank {
            if (fav.pageLevel) "page_${fav.pageNumber}" else "${fav.surahNumber}_${fav.ayahNumber}"
        }
        val created = fav.effectiveCreatedAtMillis().takeIf { it > 0L } ?: System.currentTimeMillis()
        val updated = fav.updatedAt?.toDate()?.time ?: fav.updatedAtMillis.takeIf { it > 0L } ?: created
        dao.upsertFavorite(
            LocalFavoriteEntity(
                id = docId,
                surahNumber = fav.surahNumber.toInt().coerceIn(1, 114),
                surahName = fav.surahName.ifBlank { "الفاتحة" }.take(80),
                ayahNumber = fav.ayahNumber.toInt().coerceIn(1, 286),
                pageNumber = fav.pageNumber.toInt().coerceIn(1, 604),
                ayahText = fav.ayahText.ifBlank { "آية كريمة" }.take(4000),
                bookmarkType = fav.typeEnum().name,
                note = fav.note.trim().take(500),
                colorTag = fav.colorTagEnum().name,
                pageLevel = fav.pageLevel,
                createdAtMillis = created,
                updatedAtMillis = updated
            )
        )
    }

    suspend fun upsertSyncedNote(note: AyahNote) {
        val docId = note.id.ifBlank {
            "note_${note.surahNumber}_${note.ayahNumber}_${System.currentTimeMillis()}"
        }
        val updated = note.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
        dao.upsertNote(
            LocalNoteEntity(
                id = docId,
                surahNumber = note.surahNumber.toInt().coerceIn(1, 114),
                surahName = note.surahName.ifBlank { "الفاتحة" }.take(80),
                ayahNumber = note.ayahNumber.toInt().coerceIn(1, 286),
                ayahText = note.ayahText.ifBlank { "آية كريمة" }.take(4000),
                noteText = note.noteText.trim().take(2000),
                tag = note.tag.ifBlank { "تدبر" }.take(50),
                updatedAtMillis = updated
            )
        )
    }

    suspend fun deleteFavorite(favoriteId: String) {
        dao.deleteFavoriteById(favoriteId)
    }

    suspend fun saveNote(
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        ayahText: String,
        noteText: String,
        tag: String
    ) {
        val trimmed = noteText.trim()
        require(trimmed.isNotEmpty() && trimmed.length <= 2000)
        val id = "note_${surahNumber}_${ayahNumber}_${System.currentTimeMillis()}"
        dao.upsertNote(
            LocalNoteEntity(
                id = id,
                surahNumber = surahNumber,
                surahName = surahName,
                ayahNumber = ayahNumber,
                ayahText = ayahText,
                noteText = trimmed,
                tag = tag.ifBlank { "تدبر" }.take(50),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteNote(noteId: String) {
        dao.deleteNoteById(noteId)
    }

    suspend fun getFavoritesSnapshot(): List<FavoriteAyah> =
        dao.getFavoritesOnce().map { it.toDomain() }

    suspend fun getFavoriteById(favoriteId: String): FavoriteAyah? =
        dao.getFavoriteById(favoriteId)?.toDomain()

    suspend fun getNotesSnapshot(): List<AyahNote> =
        dao.getNotesOnce().map { r ->
            AyahNote(
                id = r.id,
                userId = "local_offline",
                surahNumber = r.surahNumber.toLong(),
                surahName = r.surahName,
                ayahNumber = r.ayahNumber.toLong(),
                ayahText = r.ayahText,
                noteText = r.noteText,
                tag = r.tag
            )
        }

    suspend fun getReadingProgressSnapshot(): ReadingProgress =
        (dao.getReadingProgressOnce() ?: LocalReadingProgressEntity()).toDomain()

    private fun LocalReadingProgressEntity.toDomain(): ReadingProgress = ReadingProgress(
        userId = "local_offline",
        lastSurahNumber = lastSurahNumber.toLong(),
        lastSurahName = lastSurahName,
        lastAyahNumber = lastAyahNumber.toLong(),
        lastPageNumber = lastPageNumber.toLong(),
        khatmahTargetDays = khatmahTargetDays.toLong(),
        khatmahProgressPercent = khatmahProgressPercent.toLong(),
        surahProgressPercent = surahProgressPercent.toLong(),
        pagesReadToday = pagesReadToday.toLong(),
        totalPagesRead = totalPagesRead.toLong(),
        streakCount = streakCount.toLong(),
        lastReadTimeMillis = updatedAtMillis
    )

    private fun LocalFavoriteEntity.toDomain(): FavoriteAyah {
        val resolvedType = BookmarkType.fromRaw(bookmarkType)
        val resolvedColor = BookmarkColorTag.fromRaw(colorTag, resolvedType)
        return FavoriteAyah(
            id = id,
            userId = "local_offline",
            surahNumber = surahNumber.toLong(),
            surahName = surahName,
            ayahNumber = ayahNumber.toLong(),
            pageNumber = pageNumber.toLong(),
            ayahText = ayahText,
            bookmarkType = resolvedType.name,
            note = note,
            colorTag = resolvedColor.name,
            pageLevel = pageLevel,
            createdAtMillis = createdAtMillis,
            updatedAtMillis = updatedAtMillis
        )
    }

    suspend fun cacheSurahAyahs(ayahs: List<Ayah>) {
        if (ayahs.isEmpty()) return
        dao.upsertAyahs(
            ayahs.map { a ->
                CachedAyahEntity(
                    globalNumber = a.globalNumber,
                    surahNumber = a.surahNumber,
                    surahName = a.surahName,
                    numberInSurah = a.numberInSurah,
                    page = a.page,
                    juz = a.juz,
                    textUthmani = a.textUthmani,
                    tafsirMuyassar = a.tafsirMuyassar,
                    translationEn = a.translationEn,
                    wordMeaning = a.wordMeaning
                )
            }
        )
    }

    fun observeReadingSessions(): Flow<List<ReadingSession>> =
        dao.observeReadingSessions().map { rows -> rows.map { it.toDomain() } }

    suspend fun getReadingSessionsSnapshot(): List<ReadingSession> =
        dao.getReadingSessionsOnce().map { it.toDomain() }

    suspend fun saveReadingSession(session: ReadingSession): Long =
        dao.insertReadingSession(
            ReadingSessionEntity(
                id = session.id,
                startedAtMillis = session.startedAtMillis,
                endedAtMillis = session.endedAtMillis,
                durationSeconds = session.durationSeconds.coerceAtLeast(1L),
                startSurahNumber = session.startSurahNumber,
                startSurahName = session.startSurahName,
                startAyahNumber = session.startAyahNumber,
                startJuzNumber = session.startJuzNumber,
                startPageNumber = session.startPageNumber,
                startAyahText = session.startAyahText,
                endSurahNumber = session.endSurahNumber,
                endSurahName = session.endSurahName,
                endAyahNumber = session.endAyahNumber,
                endJuzNumber = session.endJuzNumber,
                endPageNumber = session.endPageNumber,
                endAyahText = session.endAyahText
            )
        )

    suspend fun deleteReadingSession(sessionId: Long) {
        dao.deleteReadingSessionById(sessionId)
    }

    suspend fun clearReadingSessions() {
        dao.clearReadingSessions()
    }

    private fun ReadingSessionEntity.toDomain(): ReadingSession = ReadingSession(
        id = id,
        startedAtMillis = startedAtMillis,
        endedAtMillis = endedAtMillis,
        durationSeconds = durationSeconds,
        startSurahNumber = startSurahNumber,
        startSurahName = startSurahName,
        startAyahNumber = startAyahNumber,
        startJuzNumber = startJuzNumber,
        startPageNumber = startPageNumber,
        startAyahText = startAyahText,
        endSurahNumber = endSurahNumber,
        endSurahName = endSurahName,
        endAyahNumber = endAyahNumber,
        endJuzNumber = endJuzNumber,
        endPageNumber = endPageNumber,
        endAyahText = endAyahText
    )
}
