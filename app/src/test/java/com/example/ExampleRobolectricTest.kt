package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.db.LocalQuranStoreRepository
import com.example.data.local.db.QuranAppDatabase
import com.example.data.model.BookmarkType
import com.example.data.remote.QuranRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("الرفيق القرآني", appName)
  }

  @Test
  fun `offline room store persists reading progress favorites and notes without auth`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, QuranAppDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      val repo = LocalQuranStoreRepository(db.quranLocalDao())
      repo.ensureInitialized()
      repo.updateReadingProgress(
        surahNumber = 18,
        surahName = "الكهف",
        ayahNumber = 10,
        pageNumber = 294,
        khatmahTargetDays = 30,
        pagesReadToday = 5,
        totalPagesRead = 120,
        streakCount = 4
      )
      repo.saveFavorite(
        surahNumber = 18,
        surahName = "الكهف",
        ayahNumber = 10,
        pageNumber = 294,
        ayahText = "رَبَّنَا آتِنَا مِن لَّدُنكَ رَحْمَةً",
        bookmarkType = BookmarkType.TADABBUR
      )
      repo.saveNote(
        surahNumber = 18,
        surahName = "الكهف",
        ayahNumber = 10,
        ayahText = "رَبَّنَا آتِنَا مِن لَّدُنكَ رَحْمَةً",
        noteText = "دعاء الفتية بالرحمة والرشد",
        tag = "تدبر"
      )

      val progress = repo.getReadingProgressSnapshot()
      val favorites = repo.getFavoritesSnapshot()
      val notes = repo.getNotesSnapshot()

      assertEquals(18L, progress.lastSurahNumber)
      assertEquals("الكهف", progress.lastSurahName)
      assertEquals(1, favorites.size)
      assertTrue(notes.any { it.noteText.contains("الفتية") })
    } finally {
      db.close()
    }
  }

  @Test
  fun `offline quran repository seeds bundled surahs and supports tashkeel insensitive search`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, QuranAppDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      val quranRepo = QuranRepository(context, db.quranLocalDao())
      quranRepo.seedBundledOfflineIfNeeded()

      val fatiha = quranRepo.getSurah(1)
      assertEquals(7, fatiha.ayahs.size)

      val results = quranRepo.searchVerses("العالمين")
      assertTrue(results.any { it.surahNumber == 1 && it.ayahNumber == 2 })
    } finally {
      db.close()
    }
  }
}
