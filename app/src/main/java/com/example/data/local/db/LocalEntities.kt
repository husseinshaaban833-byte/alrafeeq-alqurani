package com.example.data.local.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "local_reading_progress")
data class LocalReadingProgressEntity(
    @PrimaryKey val id: Int = 1,
    val lastSurahNumber: Int = 1,
    val lastSurahName: String = "الفاتحة",
    val lastAyahNumber: Int = 1,
    val lastPageNumber: Int = 1,
    val khatmahTargetDays: Int = 30,
    val khatmahProgressPercent: Int = 1,
    val surahProgressPercent: Int = 0,
    val pagesReadToday: Int = 0,
    val totalPagesRead: Int = 0,
    val streakCount: Int = 1,
    val updatedAtMillis: Long = 0L
)

@Entity(tableName = "local_favorites")
data class LocalFavoriteEntity(
    @PrimaryKey val id: String,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val pageNumber: Int,
    val ayahText: String,
    val bookmarkType: String,
    val note: String = "",
    val colorTag: String = "GREEN",
    val pageLevel: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "local_notes")
data class LocalNoteEntity(
    @PrimaryKey val id: String,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val ayahText: String,
    val noteText: String,
    val tag: String,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "cached_ayahs",
    indices = [Index(value = ["surahNumber"])]
)
data class CachedAyahEntity(
    @PrimaryKey val globalNumber: Int,
    val surahNumber: Int,
    val surahName: String,
    val numberInSurah: Int,
    val page: Int,
    val juz: Int,
    val textUthmani: String,
    val tafsirMuyassar: String,
    val translationEn: String,
    val wordMeaning: String = ""
)

@Entity(tableName = "reading_sessions")
data class ReadingSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startedAtMillis: Long,
    val endedAtMillis: Long,
    val durationSeconds: Long,
    val startSurahNumber: Int,
    val startSurahName: String,
    val startAyahNumber: Int,
    val startJuzNumber: Int,
    val startPageNumber: Int,
    val startAyahText: String,
    val endSurahNumber: Int,
    val endSurahName: String,
    val endAyahNumber: Int,
    val endJuzNumber: Int,
    val endPageNumber: Int,
    val endAyahText: String
)
