package com.example

import android.content.Context
import com.husseinshaaban.rafiqquran.R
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

      // Upserting the same session id updates end boundary in-place without duplicating
      val insertedId = sessions.first().id
      assertTrue(insertedId > 0L)
      repo.saveReadingSession(
        sessions.first().copy(
          id = insertedId,
          endedAtMillis = endMillis + 30_000L,
          durationSeconds = 161L,
          endAyahNumber = 99,
          endPageNumber = 203
        )
      )
      val afterUpsert = repo.getReadingSessionsSnapshot()
      assertEquals(1, afterUpsert.size)
      assertEquals(99, afterUpsert.first().endAyahNumber)
      assertEquals(203, afterUpsert.first().endPageNumber)
      assertEquals(161L, afterUpsert.first().durationSeconds)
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

  @Test
  fun `settings repository persists all five categories and resets defaults`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = com.example.data.local.SettingsRepository(context)

    // Verify default values first
    repo.resetAllSettings()
    val initial = repo.settingsFlow.first()
    assertEquals(true, initial.showDecorativeBg)
    assertEquals(true, initial.isQuranTextBold)
    assertEquals(0xFFD32F2FL, initial.letterOutlineColorArgb)

    // 1. العرض والمظهر
    repo.setDarkMode(false)
    repo.setAppThemePreset(com.example.data.model.AppThemePreset.CALM_TURQUOISE)
    repo.setBrowseMode(com.example.data.model.BrowseMode.SWIPE_UP)
    repo.setShowDecorativeBg(false)
    repo.setKeepScreenOn(false)
    repo.setShowAyahNumbers(false)
    repo.setShowTashkeel(false)
    repo.setDisplayDensity(com.example.data.model.DisplayDensity.COMFORTABLE)

    // 2. خط القرآن الكريم
    repo.setShowLetterOutline(true)
    repo.setLetterOutlineColor(0xFFC9A961L)
    repo.setQuranTextColor(0xFF0E5A47L)
    repo.setQuranTextBold(false)

    // 3. الصوتيات والتلاوة
    repo.setPreferredReciterId("ar.husary")
    repo.setAudioStorageMode(com.example.data.model.AudioStorageMode.APP_EXTERNAL_MEDIA)
    repo.setWifiOnlyDownload(true)
    repo.setPlaybackSpeed(1.25f)
    repo.setAudioRepeatUnit(com.example.data.model.AudioRepeatUnit.SURAH)
    repo.setRepeatAyahEnabled(true)
    repo.setAyahRepeatCount(5)

    // 4. التفسير والتدبر
    repo.setWordTapEnabled(false)
    repo.setShowTafsirUnderAyah(true)
    repo.setSelectedTafsirEdition(com.example.data.model.TafsirSourceEdition.JALALAYN)
    repo.setTafsirFontSizeSp(20)

    // 5. البحث والتنبيهات والمزامنة
    repo.recordSearchQuery("الصبر")
    repo.recordSearchQuery("الرحمة")
    repo.setPrayerNotificationsEnabled(true)
    repo.setWirdReminderEnabled(true)
    repo.setWirdReminderTime(5, 45)
    repo.setDailyReadingReminderEnabled(true)
    repo.setDailyReminderTime(22, 15)
    repo.setCloudBackupEnabled(true)

    val updated = repo.settingsFlow.first()
    assertEquals(false, updated.isDarkMode)
    assertEquals(com.example.data.model.AppThemePreset.CALM_TURQUOISE, updated.appThemePreset)
    assertEquals(com.example.data.model.BrowseMode.SWIPE_UP, updated.browseMode)
    assertEquals(false, updated.showDecorativeBg)
    assertEquals(false, updated.keepScreenOn)
    assertEquals(false, updated.showAyahNumbers)
    assertEquals(false, updated.showTashkeel)
    assertEquals(com.example.data.model.DisplayDensity.COMFORTABLE, updated.displayDensity)
    assertEquals(true, updated.showLetterOutline)
    assertEquals(0xFFC9A961L, updated.letterOutlineColorArgb)
    assertEquals(0xFF0E5A47L, updated.quranTextColorArgb)
    assertEquals(false, updated.isQuranTextBold)
    assertEquals("ar.husary", updated.preferredReciterId)
    assertEquals(com.example.data.model.AudioStorageMode.APP_EXTERNAL_MEDIA, updated.audioStorageMode)
    assertEquals(true, updated.wifiOnlyDownload)
    assertEquals(1.25f, updated.playbackSpeed, 0.001f)
    assertEquals(com.example.data.model.AudioRepeatUnit.SURAH, updated.audioRepeatUnit)
    assertEquals(true, updated.repeatAyahEnabled)
    assertEquals(5, updated.ayahRepeatCount)
    assertEquals(false, updated.wordTapEnabled)
    assertEquals(true, updated.showTafsirUnderAyah)
    assertEquals(com.example.data.model.TafsirSourceEdition.JALALAYN, updated.selectedTafsirEdition)
    assertEquals(20, updated.tafsirFontSizeSp)
    assertEquals(listOf("الرحمة", "الصبر"), updated.searchHistory.take(2))
    assertEquals(true, updated.prayerNotificationsEnabled)
    assertEquals(true, updated.wirdReminderEnabled)
    assertEquals(5, updated.wirdReminderHour)
    assertEquals(45, updated.wirdReminderMinute)
    assertEquals(true, updated.dailyReadingReminderEnabled)
    assertEquals(22, updated.dailyReminderHour)
    assertEquals(15, updated.dailyReminderMinute)
    assertEquals(true, updated.cloudBackupEnabled)

    repo.clearSearchHistory()
    assertTrue(repo.settingsFlow.first().searchHistory.isEmpty())

    repo.resetAllSettings()
    val reset = repo.settingsFlow.first()
    assertEquals(true, reset.isDarkMode)
    assertEquals(true, reset.showDecorativeBg)
    assertEquals(true, reset.isQuranTextBold)
    assertEquals(false, reset.showLetterOutline)
    assertEquals(0xFFD32F2FL, reset.letterOutlineColorArgb)
  }

  @Test
  fun `audio download manager resolves storage paths and arabic text utils strip tashkeel`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val downloadManager = com.example.data.audio.AudioDownloadManager(context)

    val internalPath = downloadManager.getStorageDisplayPath(com.example.data.model.AudioStorageMode.INTERNAL_APP)
    val externalPath = downloadManager.getStorageDisplayPath(com.example.data.model.AudioStorageMode.APP_EXTERNAL_MEDIA)
    assertTrue(internalPath.endsWith("quran_audio"))
    assertTrue(externalPath.endsWith("quran_audio"))

    // Verify local audio resolution falls back cleanly across storage modes
    val reciterId = "ar.alafasy"
    val testFile = java.io.File(downloadManager.getStorageDir(com.example.data.model.AudioStorageMode.INTERNAL_APP), "$reciterId/1.mp3").apply {
      parentFile?.mkdirs()
      writeBytes(ByteArray(512) { 1 })
    }
    try {
      val resolved = downloadManager.resolveLocalAudioFile(reciterId, 1, com.example.data.model.AudioStorageMode.APP_EXTERNAL_MEDIA)
      assertEquals(testFile.absolutePath, resolved?.absolutePath)
      val summaries = downloadManager.scanDownloadedAudio()
      assertTrue(summaries.any { it.reciter.id == reciterId && it.fileCount >= 1 })
    } finally {
      downloadManager.deleteReciterDownloads(reciterId)
    }

    val stripped = com.example.util.ArabicTextUtils.stripTashkeel("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ")
    assertEquals("بسم الله الرحمن الرحيم", stripped)
    assertEquals("٠ م.ب", com.example.util.ArabicTextUtils.formatBytesReadable(0L))
    assertTrue(com.example.util.ArabicTextUtils.formatBytesReadable(2L * 1024L * 1024L).contains("2.0 م.ب"))
  }

  @Test
  fun `last reading position tracks surah progress and relative arabic timestamps`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, QuranAppDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      val repo = LocalQuranStoreRepository(db.quranLocalDao())
      val fixedTime = 1_765_500_000_000L
      // Surah Al-Mulk (67) has 30 ayahs -> ayah 15 = 50%
      repo.updateReadingProgress(
        surahNumber = 67,
        surahName = "الملك",
        ayahNumber = 15,
        pageNumber = 563,
        khatmahTargetDays = 30,
        pagesReadToday = 3,
        totalPagesRead = 150,
        streakCount = 7,
        timestampMillis = fixedTime
      )
      val snap = repo.getReadingProgressSnapshot()
      assertEquals(67L, snap.lastSurahNumber)
      assertEquals(15L, snap.lastAyahNumber)
      assertEquals(563L, snap.lastPageNumber)
      assertEquals(50L, snap.surahProgressPercent)
      assertEquals(fixedTime, snap.lastReadTimeMillis)

      assertEquals("الآن", com.example.util.ArabicTextUtils.formatRelativeTimeArabic(fixedTime, fixedTime + 15_000L))
      assertTrue(com.example.util.ArabicTextUtils.formatRelativeTimeArabic(fixedTime, fixedTime + 120_000L).contains("منذ"))
      assertTrue(com.example.util.ArabicTextUtils.formatGregorianArabicDate(fixedTime).isNotBlank())

      // Restore from cloud with missing surahProgressPercent computes accurately
      repo.restoreCloudReadingProgress(
        com.example.data.model.ReadingProgress(
          lastSurahNumber = 114,
          lastSurahName = "الناس",
          lastAyahNumber = 3,
          lastPageNumber = 604,
          surahProgressPercent = 0,
          lastReadTimeMillis = fixedTime + 5_000L
        )
      )
      val restored = repo.getReadingProgressSnapshot()
      assertEquals(114L, restored.lastSurahNumber)
      assertEquals(50, restored.effectiveSurahProgressPercent(6))
    } finally {
      db.close()
    }
  }

  @Test
  fun `bookmarks prevent exact duplicates distinguish notes preserve creation date and support page level`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, QuranAppDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      val repo = LocalQuranStoreRepository(db.quranLocalDao())
      val first = repo.saveBookmark(
        surahNumber = 2,
        surahName = "البقرة",
        ayahNumber = 255,
        pageNumber = 42,
        ayahText = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ",
        colorTag = com.example.data.model.BookmarkColorTag.GREEN,
        note = "آية الكرسي",
        pageLevel = false
      )
      assertEquals(false, first.isDuplicateSkipped)
      val createdTime = repo.getFavoriteById(first.id)!!.createdAtMillis

      // Exact duplicate same ayah + same note + same color -> skipped
      val duplicate = repo.saveBookmark(
        surahNumber = 2,
        surahName = "البقرة",
        ayahNumber = 255,
        pageNumber = 42,
        ayahText = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ",
        colorTag = com.example.data.model.BookmarkColorTag.GREEN,
        note = "آية الكرسي",
        pageLevel = false
      )
      assertTrue(duplicate.isDuplicateSkipped)
      assertEquals(1, repo.getFavoritesSnapshot().size)

      // Different color on same note -> updates existing and preserves createdAtMillis
      val updatedColor = repo.saveBookmark(
        surahNumber = 2,
        surahName = "البقرة",
        ayahNumber = 255,
        pageNumber = 42,
        ayahText = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ",
        colorTag = com.example.data.model.BookmarkColorTag.YELLOW,
        note = "آية الكرسي",
        pageLevel = false
      )
      assertTrue(updatedColor.wasUpdated)
      assertEquals(createdTime, repo.getFavoriteById(first.id)!!.createdAtMillis)
      assertEquals(com.example.data.model.BookmarkColorTag.YELLOW, repo.getFavoriteById(first.id)!!.colorTagEnum())

      // Different note on same ayah -> allowed as distinct bookmark
      val distinctNote = repo.saveBookmark(
        surahNumber = 2,
        surahName = "البقرة",
        ayahNumber = 255,
        pageNumber = 42,
        ayahText = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ",
        colorTag = com.example.data.model.BookmarkColorTag.RED,
        note = "مراجعة يومية",
        pageLevel = false
      )
      assertEquals(false, distinctNote.isDuplicateSkipped)
      assertEquals(2, repo.getFavoritesSnapshot().size)

      // Page-level bookmark on same page/ayah is stored separately
      val pageBookmark = repo.saveBookmark(
        surahNumber = 2,
        surahName = "البقرة",
        ayahNumber = 255,
        pageNumber = 42,
        ayahText = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ",
        colorTag = com.example.data.model.BookmarkColorTag.BLUE,
        note = "صفحة كاملة",
        pageLevel = true
      )
      assertEquals(false, pageBookmark.isDuplicateSkipped)
      val all = repo.getFavoritesSnapshot()
      assertEquals(3, all.size)
      assertTrue(all.any { it.pageLevel && it.pageNumber == 42L })
    } finally {
      db.close()
    }
  }

  @Test
  fun `prayer calculator supports all 12 global methods madhabs offsets dst and qibla`() {
    val cairo = com.example.data.model.CityLocation(
      nameArabic = "القاهرة",
      countryArabic = "مصر",
      latitude = 30.0444,
      longitude = 31.2357,
      timeZoneOffsetHours = 2.0,
      timeZoneId = "Africa/Cairo"
    )
    val fixedDay = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("Africa/Cairo")).apply {
      set(2026, java.util.Calendar.DECEMBER, 12, 10, 0, 0)
    }

    // 1. All 12 global methods must yield strictly increasing Fajr < Sunrise < Dhuhr < Asr < Maghrib < Isha
    com.example.data.model.PrayerCalculationMethod.entries.forEach { method ->
      val res = com.example.util.PrayerTimesCalculator.calculate(
        city = cairo,
        calendar = fixedDay,
        method = method
      )
      assertEquals(6, res.prayers.size)
      for (i in 0 until res.prayers.lastIndex) {
        assertTrue(
          "Method ${method.name} ordering failed at $i",
          res.prayers[i].totalMinutes < res.prayers[i + 1].totalMinutes
        )
      }
      assertTrue(res.sunriseTime.isNotBlank())
      assertTrue(res.duhaTime.isNotBlank())
      assertTrue(res.zawalTime.isNotBlank())
      assertTrue(res.islamicMidnightTime.isNotBlank())
      assertTrue(res.lastThirdNightTime.isNotBlank())
      assertTrue(res.qiyamTimeWindow.contains("-"))
      assertTrue(res.gregorianDateFormatted.isNotBlank())
      assertTrue(res.nextPrayerCountdownHms.matches(Regex("\\d{2}:\\d{2}:\\d{2}")))
    }

    // 2. Hanafi Asr is significantly later than Shafi Asr
    val shafi = com.example.util.PrayerTimesCalculator.calculate(
      city = cairo,
      calendar = fixedDay,
      madhab = com.example.data.model.AsrMadhabChoice.SHAFI_STANDARD
    )
    val hanafi = com.example.util.PrayerTimesCalculator.calculate(
      city = cairo,
      calendar = fixedDay,
      madhab = com.example.data.model.AsrMadhabChoice.HANAFI
    )
    val shafiAsrMin = shafi.prayers.first { it.id == "asr" }.totalMinutes
    val hanafiAsrMin = hanafi.prayers.first { it.id == "asr" }.totalMinutes
    assertTrue(hanafiAsrMin > shafiAsrMin + 20)

    // 3. Manual minute offsets shift prayer times exactly
    val shifted = com.example.util.PrayerTimesCalculator.calculate(
      city = cairo,
      calendar = fixedDay,
      offsets = com.example.util.PrayerMinuteOffsets(fajr = 5, dhuhr = -3)
    )
    val baseFajr = shafi.prayers.first { it.id == "fajr" }.totalMinutes
    val shiftedFajr = shifted.prayers.first { it.id == "fajr" }.totalMinutes
    val baseDhuhr = shafi.prayers.first { it.id == "dhuhr" }.totalMinutes
    val shiftedDhuhr = shifted.prayers.first { it.id == "dhuhr" }.totalMinutes
    assertEquals(baseFajr + 5, shiftedFajr)
    assertEquals(baseDhuhr - 3, shiftedDhuhr)

    // 4. Qibla bearing & distance for Cairo (~136 deg, ~1284 km) + 5km travel check
    assertTrue(shafi.qiblaBearingDegrees in 132.0..140.0)
    assertTrue(shafi.distanceToMeccaKm in 1240..1320)
    assertEquals(true, com.example.util.LocationHelper.hasTraveledSignificantly(30.0444, 31.2357, 30.1200, 31.2357))
    assertEquals(false, com.example.util.LocationHelper.hasTraveledSignificantly(30.0444, 31.2357, 30.0500, 31.2357))

    // 5. DST timezone resolution (Europe/London winter UTC+0 vs summer UTC+1)
    val london = com.example.data.model.CityLocation("لندن", "بريطانيا", 51.5074, -0.1278, 0.0, "Europe/London")
    val winterCal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("Europe/London")).apply {
      set(2026, java.util.Calendar.JANUARY, 15, 12, 0, 0)
    }
    val summerCal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("Europe/London")).apply {
      set(2026, java.util.Calendar.JULY, 15, 12, 0, 0)
    }
    assertEquals(0.0, com.example.util.PrayerTimesCalculator.resolveEffectiveTimeZoneOffsetHours(london, winterCal.timeInMillis), 0.01)
    assertEquals(1.0, com.example.util.PrayerTimesCalculator.resolveEffectiveTimeZoneOffsetHours(london, summerCal.timeInMillis), 0.01)
  }

  @Test
  fun `settings repository persists prayer qibla location and manual offsets`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = com.example.data.local.SettingsRepository(context)
    repo.resetAllSettings()

    repo.setPrayerCalculationMethod(com.example.data.model.PrayerCalculationMethod.EGYPTIAN)
    repo.setAsrMadhab(com.example.data.model.AsrMadhabChoice.HANAFI)
    repo.setAthanEnabled(false)
    repo.setMuezzin(com.example.data.model.MuezzinChoice.ALAFASY)
    repo.setAutoUpdateLocation(false)
    repo.setPrayerVibrationEnabled(false)
    repo.setShowPrayerCountdown(false)
    repo.setAutoCompassCorrection(false)
    repo.setShowHijriDate(false)
    repo.setPrayerMinuteOffset("fajr", 4)
    repo.setPrayerMinuteOffset("isha", -2)
    repo.setLocationOnboardingCompleted(true)
    repo.saveLocation(
      com.example.data.model.CityLocation("الرياض", "السعودية", 24.7136, 46.6753, 3.0, "Asia/Riyadh"),
      usingGps = false
    )

    val saved = repo.settingsFlow.first()
    assertEquals(com.example.data.model.PrayerCalculationMethod.EGYPTIAN, saved.prayerCalculationMethod)
    assertEquals(com.example.data.model.AsrMadhabChoice.HANAFI, saved.asrMadhab)
    assertEquals(false, saved.athanEnabled)
    assertEquals(com.example.data.model.MuezzinChoice.ALAFASY, saved.muezzin)
    assertEquals(false, saved.autoUpdateLocation)
    assertEquals(false, saved.prayerVibrationEnabled)
    assertEquals(false, saved.showPrayerCountdown)
    assertEquals(false, saved.autoCompassCorrection)
    assertEquals(false, saved.showHijriDate)
    assertEquals(4, saved.fajrOffsetMin)
    assertEquals(-2, saved.ishaOffsetMin)
    assertEquals(true, saved.locationOnboardingCompleted)
    assertEquals("الرياض", saved.savedLocationName)
    assertEquals("السعودية", saved.savedCountryName)
    assertEquals("Asia/Riyadh", saved.savedTimeZoneId)

    repo.resetPrayerOffsets()
    assertEquals(0, repo.settingsFlow.first().fajrOffsetMin)
    assertEquals(0, repo.settingsFlow.first().ishaOffsetMin)
  }
}
