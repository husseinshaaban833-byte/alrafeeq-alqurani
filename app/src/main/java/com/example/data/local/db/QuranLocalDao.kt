package com.example.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranLocalDao {

    // Reading Progress
    @Query("SELECT * FROM local_reading_progress WHERE id = 1 LIMIT 1")
    fun observeReadingProgress(): Flow<LocalReadingProgressEntity?>

    @Query("SELECT * FROM local_reading_progress WHERE id = 1 LIMIT 1")
    suspend fun getReadingProgressOnce(): LocalReadingProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReadingProgress(progress: LocalReadingProgressEntity)

    // Favorites / Bookmarks
    @Query("SELECT * FROM local_favorites ORDER BY createdAtMillis DESC")
    fun observeFavorites(): Flow<List<LocalFavoriteEntity>>

    @Query("SELECT * FROM local_favorites ORDER BY createdAtMillis DESC")
    suspend fun getFavoritesOnce(): List<LocalFavoriteEntity>

    @Query("SELECT * FROM local_favorites WHERE id = :favoriteId LIMIT 1")
    suspend fun getFavoriteById(favoriteId: String): LocalFavoriteEntity?

    @Query("SELECT * FROM local_favorites WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber AND pageLevel = :pageLevel")
    suspend fun getFavoritesForPosition(surahNumber: Int, ayahNumber: Int, pageLevel: Boolean): List<LocalFavoriteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(favorite: LocalFavoriteEntity)

    @Query("DELETE FROM local_favorites WHERE id = :favoriteId")
    suspend fun deleteFavoriteById(favoriteId: String)

    // Notes / Tadabbur
    @Query("SELECT * FROM local_notes ORDER BY updatedAtMillis DESC")
    fun observeNotes(): Flow<List<LocalNoteEntity>>

    @Query("SELECT * FROM local_notes ORDER BY updatedAtMillis DESC")
    suspend fun getNotesOnce(): List<LocalNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: LocalNoteEntity)

    @Query("DELETE FROM local_notes WHERE id = :noteId")
    suspend fun deleteNoteById(noteId: String)

    // Cached Offline Quran Ayahs
    @Query("SELECT * FROM cached_ayahs WHERE surahNumber = :surahNumber ORDER BY numberInSurah ASC")
    suspend fun getSurahAyahs(surahNumber: Int): List<CachedAyahEntity>

    @Query("SELECT * FROM cached_ayahs WHERE page = :pageNumber ORDER BY globalNumber ASC")
    suspend fun getAyahsForPage(pageNumber: Int): List<CachedAyahEntity>

    @Query("SELECT DISTINCT surahNumber FROM cached_ayahs ORDER BY surahNumber ASC")
    fun observeCachedSurahNumbers(): Flow<List<Int>>

    @Query("SELECT COUNT(*) FROM cached_ayahs")
    suspend fun countCachedAyahs(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAyahs(ayahs: List<CachedAyahEntity>)

    @Query("SELECT * FROM cached_ayahs WHERE textUthmani LIKE '%' || :query || '%' OR tafsirMuyassar LIKE '%' || :query || '%' LIMIT 50")
    suspend fun searchCachedAyahsRaw(query: String): List<CachedAyahEntity>

    @Query("SELECT * FROM cached_ayahs")
    suspend fun getAllCachedAyahs(): List<CachedAyahEntity>

    @Query("SELECT * FROM cached_ayahs WHERE numberInSurah = 1 AND surahNumber != 1 AND surahNumber != 9")
    suspend fun getOpeningAyahsExcludingFatihahAndTawbah(): List<CachedAyahEntity>

    @Query("DELETE FROM cached_ayahs")
    suspend fun clearCachedAyahs()

    // Reading Log Sessions
    @Query("SELECT * FROM reading_sessions ORDER BY endedAtMillis DESC")
    fun observeReadingSessions(): Flow<List<ReadingSessionEntity>>

    @Query("SELECT * FROM reading_sessions ORDER BY endedAtMillis DESC")
    suspend fun getReadingSessionsOnce(): List<ReadingSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReadingSession(session: ReadingSessionEntity): Long

    @Query("DELETE FROM reading_sessions WHERE id = :sessionId")
    suspend fun deleteReadingSessionById(sessionId: Long)

    @Query("DELETE FROM reading_sessions")
    suspend fun clearReadingSessions()
}
