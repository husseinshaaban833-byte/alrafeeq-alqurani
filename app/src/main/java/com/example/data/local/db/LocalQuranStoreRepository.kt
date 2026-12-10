package com.example.data.local.db

import com.example.data.model.Ayah
import com.example.data.model.AyahNote
import com.example.data.model.BookmarkType
import com.example.data.model.FavoriteAyah
import com.example.data.model.ReadingProgress
import com.example.data.model.ReadingSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocalQuranStoreRepository(
    private val dao: QuranLocalDao
) {

    fun observeReadingProgress(): Flow<ReadingProgress> =
        dao.observeReadingProgress().map { entity ->
            val target = entity ?: LocalReadingProgressEntity()
            ReadingProgress(
                userId = "local_offline",
                lastSurahNumber = target.lastSurahNumber.toLong(),
                lastSurahName = target.lastSurahName,
                lastAyahNumber = target.lastAyahNumber.toLong(),
                lastPageNumber = target.lastPageNumber.toLong(),
                khatmahTargetDays = target.khatmahTargetDays.toLong(),
                khatmahProgressPercent = target.khatmahProgressPercent.toLong(),
                pagesReadToday = target.pagesReadToday.toLong(),
                totalPagesRead = target.totalPagesRead.toLong(),
                streakCount = target.streakCount.toLong()
            )
        }

    fun observeFavorites(): Flow<List<FavoriteAyah>> =
        dao.observeFavorites().map { rows ->
            rows.map { r ->
                FavoriteAyah(
                    id = r.id,
                    userId = "local_offline",
                    surahNumber = r.surahNumber.toLong(),
                    surahName = r.surahName,
                    ayahNumber = r.ayahNumber.toLong(),
                    pageNumber = r.pageNumber.toLong(),
                    ayahText = r.ayahText,
                    bookmarkType = r.bookmarkType
                )
            }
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
                    pagesReadToday = 0,
                    totalPagesRead = 0,
                    streakCount = 1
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
        streakCount: Int
    ) {
        val safePage = pageNumber.coerceIn(1, 604)
        val progressPercent = ((safePage / 604.0) * 100.0).toInt().coerceIn(0, 100)
        dao.upsertReadingProgress(
            LocalReadingProgressEntity(
                id = 1,
                lastSurahNumber = surahNumber.coerceIn(1, 114),
                lastSurahName = surahName.ifBlank { "الفاتحة" }.take(80),
                lastAyahNumber = ayahNumber.coerceIn(1, 286),
                lastPageNumber = safePage,
                khatmahTargetDays = khatmahTargetDays.coerceIn(1, 365),
                khatmahProgressPercent = progressPercent,
                pagesReadToday = pagesReadToday.coerceIn(0, 604),
                totalPagesRead = totalPagesRead.coerceIn(0, 100_000),
                streakCount = streakCount.coerceIn(0, 10_000),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveFavorite(
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        pageNumber: Int,
        ayahText: String,
        bookmarkType: BookmarkType
    ) {
        val id = "${surahNumber}_$ayahNumber"
        dao.upsertFavorite(
            LocalFavoriteEntity(
                id = id,
                surahNumber = surahNumber,
                surahName = surahName,
                ayahNumber = ayahNumber,
                pageNumber = pageNumber,
                ayahText = ayahText,
                bookmarkType = bookmarkType.name,
                updatedAtMillis = System.currentTimeMillis()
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
        dao.getFavoritesOnce().map { r ->
            FavoriteAyah(
                id = r.id,
                userId = "local_offline",
                surahNumber = r.surahNumber.toLong(),
                surahName = r.surahName,
                ayahNumber = r.ayahNumber.toLong(),
                pageNumber = r.pageNumber.toLong(),
                ayahText = r.ayahText,
                bookmarkType = r.bookmarkType
            )
        }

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

    suspend fun getReadingProgressSnapshot(): ReadingProgress {
        val r = dao.getReadingProgressOnce() ?: LocalReadingProgressEntity()
        return ReadingProgress(
            userId = "local_offline",
            lastSurahNumber = r.lastSurahNumber.toLong(),
            lastSurahName = r.lastSurahName,
            lastAyahNumber = r.lastAyahNumber.toLong(),
            lastPageNumber = r.lastPageNumber.toLong(),
            khatmahTargetDays = r.khatmahTargetDays.toLong(),
            khatmahProgressPercent = r.khatmahProgressPercent.toLong(),
            pagesReadToday = r.pagesReadToday.toLong(),
            totalPagesRead = r.totalPagesRead.toLong(),
            streakCount = r.streakCount.toLong()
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
