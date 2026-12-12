package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.db.LocalQuranStoreRepository
import com.example.data.local.db.QuranAppDatabase
import com.example.data.model.ArabicFontChoice
import com.example.data.model.ArabicFontWeightChoice
import com.example.data.model.BookmarkType
import com.example.data.model.IslamicFrameStyle
import com.example.data.model.ReaderTheme
import com.example.data.remote.QuranRepository
import com.example.ui.theme.toPalette
import kotlinx.coroutines.flow.first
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

  @Test
  fun `ai repository semantic search tadabbur and hifz quiz work offline without firebase initialization`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, QuranAppDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      val dao = db.quranLocalDao()
      val quranRepo = QuranRepository(context, dao)
      quranRepo.seedBundledOfflineIfNeeded()

      // context = null exercises the exact uninitialized-FirebaseApp fallback path
      val aiRepo = com.example.data.firebase.QuranAiRepository(context = null, localDao = dao)

      val semanticStates = mutableListOf<com.example.data.firebase.AiUiState<com.example.data.firebase.SemanticVerseResponse>>()
      aiRepo.findVersesByMoodOrQuery("آيات تمنح السكينة والطمأنينة عند القلق والتوتر").collect {
        semanticStates.add(it)
      }
      val semanticLast = semanticStates.last()
      assertTrue(semanticLast is com.example.data.firebase.AiUiState.Success)
      val semanticData = (semanticLast as com.example.data.firebase.AiUiState.Success).data
      assertTrue(semanticData.verses.isNotEmpty())
      assertTrue(semanticData.verses.any { it.surahNumber == 13 && it.ayahNumber == 28 })

      val fatiha = quranRepo.getSurah(1)
      val tadabburStates = mutableListOf<com.example.data.firebase.AiUiState<String>>()
      aiRepo.streamAyahTadabbur(fatiha.ayahs.first()).collect {
        tadabburStates.add(it)
      }
      val tadabburLast = tadabburStates.last()
      assertTrue(tadabburLast is com.example.data.firebase.AiUiState.Success)
      assertTrue((tadabburLast as com.example.data.firebase.AiUiState.Success).data.contains("الفاتحة"))

      val featuredSurahs = listOf(18 to "الكهف", 55 to "الرحمن", 67 to "الملك", 78 to "النبأ", 87 to "الأعلى", 93 to "الضحى")
      for ((surahNum, surahName) in listOf(1 to "الفاتحة") + featuredSurahs) {
        val quizStates = mutableListOf<com.example.data.firebase.AiUiState<com.example.data.firebase.HifzQuizResponse>>()
        aiRepo.generateHifzQuiz(surahName, surahNum).collect {
          quizStates.add(it)
        }
        val quizLast = quizStates.last()
        assertTrue("Expected Success for surah $surahName ($surahNum), got $quizLast", quizLast is com.example.data.firebase.AiUiState.Success)
        assertTrue((quizLast as com.example.data.firebase.AiUiState.Success).data.questions.isNotEmpty())
      }
    } finally {
      db.close()
    }
  }

  @Test
  fun `reading sessions persist with start end boundaries and arabic formatters`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, QuranAppDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      val repo = LocalQuranStoreRepository(db.quranLocalDao())
      val startMillis = 1796886720000L
      val endMillis = startMillis + 131_000L // 2m 11s

      repo.saveReadingSession(
        com.example.data.model.ReadingSession(
          startedAtMillis = startMillis,
          endedAtMillis = endMillis,
          durationSeconds = 131L,
          startSurahNumber = 9,
          startSurahName = "التوبة",
          startAyahNumber = 84,
          startJuzNumber = 10,
          startPageNumber = 200,
          startAyahText = "وَلَا تُصَلِّ عَلَىٰ أَحَدٍ مِّنْهُم مَّاتَ أَبَدًا",
          endSurahNumber = 9,
          endSurahName = "التوبة",
          endAyahNumber = 93,
          endJuzNumber = 11,
          endPageNumber = 202,
          endAyahText = "إِنَّمَا السَّبِيلُ عَلَى الَّذِينَ يَسْتَأْذِنُونَكَ"
        )
      )

      val sessions = repo.getReadingSessionsSnapshot()
      assertEquals(1, sessions.size)
      assertEquals("التوبة", sessions.first().startSurahName)
      assertEquals(84, sessions.first().startAyahNumber)
      assertEquals(93, sessions.first().endAyahNumber)
      assertEquals(11, sessions.first().endJuzNumber)
      assertEquals("00:02:11", com.example.util.PrayerTimesCalculator.formatDurationHms(sessions.first().durationSeconds))
      assertTrue(com.example.util.PrayerTimesCalculator.formatHijriDateWithDay(endMillis).isNotBlank())
    } finally {
      db.close()
    }
  }

  @Test
  fun `arabic design preferences and custom background palettes persist and compute contrast`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val prefs = com.example.data.local.UserPreferencesDataStore(context)

    prefs.setArabicFont(ArabicFontChoice.SCHEHERAZADE_NEW)
    prefs.setArabicFontWeight(ArabicFontWeightChoice.BOLD)
    prefs.setFontSizeSp(30)
    prefs.setFrameStyle(IslamicFrameStyle.GILDED_ANDALUSIAN)
    prefs.setCustomBgColor(0xFFFFFFFFL)

    assertEquals(ArabicFontChoice.SCHEHERAZADE_NEW, prefs.arabicFont.first())
    assertEquals(ArabicFontWeightChoice.BOLD, prefs.arabicFontWeight.first())
    assertEquals(30, prefs.fontSizeSp.first())
    assertEquals(IslamicFrameStyle.GILDED_ANDALUSIAN, prefs.frameStyle.first())
    assertEquals(ReaderTheme.CUSTOM_COLOR, prefs.readerTheme.first())
    assertEquals(0xFFFFFFFFL, prefs.customBgColorArgb.first())

    val lightCustom = ReaderTheme.CUSTOM_COLOR.toPalette(0xFFFFFFFFL)
    assertEquals(false, lightCustom.isDark)
    val darkCustom = ReaderTheme.CUSTOM_COLOR.toPalette(0xFF0A211EL)
    assertEquals(true, darkCustom.isDark)

    assertEquals(ReaderTheme.WARM_SAND_BEIGE, ReaderTheme.fromRaw("SEPIA_PARCHMENT"))
    assertEquals("DARK_LUXURY", ReaderTheme.ISLAMIC_EMERALD_DARK.toCloudThemeName())
    assertEquals("SEPIA_PARCHMENT", ReaderTheme.ANTIQUE_PARCHMENT.toCloudThemeName())

    prefs.resetArabicDesignDefaults()
  }
}
