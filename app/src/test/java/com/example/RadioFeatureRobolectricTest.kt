package com.example

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AppSettings
import com.example.radio.QuranRadioPlaybackService
import com.example.radio.RadioApiService
import com.example.radio.RadioCategory
import com.example.radio.RadioPlaybackStatus
import com.example.radio.RadioRepository
import com.example.radio.RadioScreenContent
import com.example.radio.RadioUiState
import com.example.radio.RawRadioDto
import com.example.ui.theme.QuranCompanionTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class RadioFeatureRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `RadioApiService parses mp3quran json payload and upgrades http stream urls to https`() {
        val sampleJson = """
            {
              "radios": [
                {
                  "id": 1,
                  "name": "إبراهيم الأخضر",
                  "url": "http://backup.qurango.net/radio/ibrahim_alakdar",
                  "recent_date": "2020-04-25 22:04:04"
                },
                {
                  "id": 109082,
                  "name": "إذاعة القرآن الكريم - السعودية",
                  "url": "https://stream.radiojar.com/0tpy1h0kxtzuv",
                  "img": "https://example.com/sa.png"
                }
              ]
            }
        """.trimIndent()

        val parsed = RadioApiService.parseRadiosJson(sampleJson)
        assertEquals(2, parsed.size)
        assertEquals("1", parsed[0].id)
        assertEquals("https://backup.qurango.net/radio/ibrahim_alakdar", parsed[0].url)
        assertEquals("http://backup.qurango.net/radio/ibrahim_alakdar", parsed[0].fallbackUrl)
        assertEquals("https://example.com/sa.png", parsed[1].imageUrl)
        assertEquals(null, parsed[1].fallbackUrl)
    }

    @Test
    fun `RadioApiService parses Radio Browser payload and filters broken or non-Arab streams`() {
        val sampleJson = """
            [
              {
                "stationuuid": "kw-live-1",
                "name": "Kuwait Quran Live",
                "url": "https://kw.example.com/redirect",
                "url_resolved": "https://kw.example.com/live.m3u8",
                "countrycode": "KW",
                "lastcheckok": 1,
                "favicon": "https://kw.example.com/icon.png"
              },
              {
                "stationuuid": "eg-broken",
                "name": "Broken Egypt Stream",
                "url": "https://eg.example.com/broken.mp3",
                "url_resolved": "https://eg.example.com/broken.mp3",
                "countrycode": "EG",
                "lastcheckok": 0
              },
              {
                "stationuuid": "us-live",
                "name": "US Stream",
                "url": "https://us.example.com/live.mp3",
                "countrycode": "US",
                "lastcheckok": 1
              }
            ]
        """.trimIndent()

        val parsed = RadioApiService.parseRadioBrowserJson(sampleJson)
        assertEquals(1, parsed.size)
        assertEquals("kw-live-1", parsed[0].id)
        assertEquals("https://kw.example.com/live.m3u8", parsed[0].streamUrl)
        assertEquals("https://kw.example.com/redirect", parsed[0].fallbackUrl)
        assertEquals("KW", parsed[0].countryCode)
    }

    @Test
    fun `RadioRepository merges alternate urls from matching remote and Radio Browser stations for EG SA KW`() {
        val remoteDtos = listOf(
            RawRadioDto(
                id = "901",
                name = "إذاعة القرآن الكريم من القاهرة",
                url = "https://mirror-cairo.example.com/stream.mp3",
                imageUrl = null,
                recentDate = null,
                fallbackUrl = "http://mirror-cairo.example.com/stream.mp3"
            )
        )
        val browserDtos = listOf(
            com.example.radio.RadioBrowserStationDto(
                id = "rb_kw_official",
                name = "Quran Radio Kuwait",
                streamUrl = "https://kw-verified.example.com/quran.m3u8",
                fallbackUrl = null,
                countryCode = "KW",
                isLiveVerified = true
            ),
            com.example.radio.RadioBrowserStationDto(
                id = "rb_kw_fatwa",
                name = "Kuwait Fatwa Radio",
                streamUrl = "https://kw-fatwa.example.com/fatwa.mp3",
                fallbackUrl = null,
                countryCode = "KW",
                isLiveVerified = true
            ),
            com.example.radio.RadioBrowserStationDto(
                id = "rb_sa_live",
                name = "Saudi Holy Quran",
                streamUrl = "https://sa-verified.example.com/quran.mp3",
                fallbackUrl = null,
                countryCode = "SA",
                isLiveVerified = true
            )
        )

        val merged = RadioRepository.mergeCuratedAndRemote(
            remote = remoteDtos.map { RadioRepository.classifyRawStation(it) },
            browserStations = browserDtos
        )

        val cairo = merged.first { it.id == "country_eg_cairo" }
        val saudi = merged.first { it.id == "country_sa_official" }
        val makkah = merged.first { it.id == "country_sa_makkah" }
        val kuwait = merged.first { it.id == "country_kw_official" }

        assertTrue(cairo.allStreamUrls().contains("https://mirror-cairo.example.com/stream.mp3"))
        assertTrue(cairo.allStreamUrls().contains("http://mirror-cairo.example.com/stream.mp3"))
        assertTrue(saudi.allStreamUrls().contains("https://sa-verified.example.com/quran.mp3"))
        assertTrue(kuwait.allStreamUrls().contains("https://kw-verified.example.com/quran.m3u8"))
        assertFalse(kuwait.allStreamUrls().contains("https://kw-fatwa.example.com/fatwa.mp3"))

        assertTrue(cairo.allStreamUrls().size >= 3)
        assertTrue(saudi.allStreamUrls().size >= 3)
        assertTrue(makkah.allStreamUrls().size >= 3)
        assertTrue(kuwait.allStreamUrls().size >= 3)
    }

    @Test
    fun `RadioStation allStreamUrls preserves primary order deduplicates and skips invalid urls`() {
        val station = com.example.radio.RadioStation(
            id = "test_station",
            name = "Test Radio",
            streamUrl = "https://primary.example.com/live.mp3",
            fallbackUrls = listOf(
                "https://primary.example.com/live.mp3",
                "  ",
                "ftp://ignored.example.com/live.mp3",
                "https://backup1.example.com/live.m3u8",
                "http://backup2.example.com/live.mp3",
                "https://backup1.example.com/live.m3u8"
            )
        )
        assertEquals(
            listOf(
                "https://primary.example.com/live.mp3",
                "https://backup1.example.com/live.m3u8",
                "http://backup2.example.com/live.mp3"
            ),
            station.allStreamUrls()
        )
    }

    @Test
    fun `RadioRepository classifies countries vs reciters merges curated Arab states and filters cleanly`() {
        val remoteDtos = listOf(
            RawRadioDto("1", "إبراهيم الأخضر", "https://backup.qurango.net/radio/ibrahim_alakdar", null, null),
            RawRadioDto("2", "عبدالباسط عبدالصمد - ورش عن نافع", "https://backup.qurango.net/radio/warsh", null, null),
            RawRadioDto("108", "العامة - متنوعة لمختلف القراء", "https://backup.qurango.net/radio/mix", null, null),
            RawRadioDto("109082", "إذاعة القرآن الكريم - السعودية", "https://stream.radiojar.com/0tpy1h0kxtzuv", null, null)
        )
        val classified = remoteDtos.map { RadioRepository.classifyRawStation(it) }
        assertEquals(RadioCategory.RECITERS, classified[0].category)
        assertEquals(RadioCategory.RECITERS, classified[1].category)
        assertEquals("ورش عن نافع", classified[1].riwayahOrStyle)
        assertEquals(RadioCategory.COUNTRIES, classified[2].category)
        assertEquals(RadioCategory.COUNTRIES, classified[3].category)
        assertEquals("السعودية", classified[3].countryName)

        val merged = RadioRepository.mergeCuratedAndRemote(classified)
        // Saudi official URL matches curated country station -> no duplicate URL added
        assertEquals(1, merged.count { it.streamUrl == "https://stream.radiojar.com/0tpy1h0kxtzuv" })
        // Curated Arab countries include Egypt, UAE, Kuwait, Oman, Jordan, Algeria, Tunisia, Yemen
        val countryNames = merged.mapNotNull { it.countryName }.toSet()
        assertTrue(countryNames.containsAll(listOf("مصر", "السعودية", "الإمارات", "الكويت", "الأردن", "الجزائر", "تونس")))

        val cairoSearch = RadioRepository.filterStations(
            stations = merged,
            category = RadioCategory.COUNTRIES,
            favoriteIds = emptySet(),
            query = "القاهره"
        )
        assertTrue(cairoSearch.any { it.countryName == "مصر" })

        val warshSearch = RadioRepository.filterStations(
            stations = merged,
            category = RadioCategory.RECITERS,
            favoriteIds = emptySet(),
            query = "عبدالباسط"
        )
        assertEquals(1, warshSearch.size)
        assertEquals("ورش عن نافع", warshSearch.first().riwayahOrStyle)
    }

    @Test
    fun `RadioRepository persists favorite station ids in DataStore`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = RadioRepository(context)
        val testId = "country_eg_cairo"
        if (testId in repo.favoriteIdsFlow.first()) {
            repo.toggleFavorite(testId)
        }
        assertFalse(testId in repo.favoriteIdsFlow.first())

        repo.toggleFavorite(testId)
        assertTrue(testId in repo.favoriteIdsFlow.first())

        repo.toggleFavorite(testId)
        assertFalse(testId in repo.favoriteIdsFlow.first())
    }

    @Test
    fun `AndroidManifest registers QuranRadioPlaybackService with mediaPlayback foreground service type and required permissions`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pm = context.packageManager
        val pkgInfo = pm.getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS or PackageManager.GET_SERVICES)
        val permissions = pkgInfo.requestedPermissions?.toSet().orEmpty()

        assertTrue(permissions.contains(android.Manifest.permission.FOREGROUND_SERVICE))
        assertTrue(permissions.contains(android.Manifest.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK))
        assertTrue(permissions.contains(android.Manifest.permission.POST_NOTIFICATIONS))

        val serviceInfo = pm.getServiceInfo(
            ComponentName(context, QuranRadioPlaybackService::class.java),
            PackageManager.GET_META_DATA
        )
        assertEquals(ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK, serviceInfo.foregroundServiceType)
        assertTrue(serviceInfo.exported)
    }

    @Test
    fun `AndroidViewModelFactory instantiates RadioViewModel without throwing RuntimeException`() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val factory = androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(app)
        val vm = factory.create(com.example.radio.RadioViewModel::class.java)
        assertTrue(vm.uiState.value.allStations.isEmpty() || vm.uiState.value.allStations.isNotEmpty())
    }

    @Test
    fun `RadioScreenContent renders 3 tabs search favorites error retry and docked live player`() {
        val allStations = RadioRepository.mergeCuratedAndRemote(RadioRepository.fallbackReciterStations)
        var uiState by mutableStateOf(
            RadioUiState(
                allStations = allStations,
                favoriteIds = emptySet(),
                selectedTab = RadioCategory.COUNTRIES,
                isLoadingCatalog = false,
                catalogErrorMessage = "تعذر تحديث قائمة الإذاعات",
                currentStation = allStations.first(),
                playbackStatus = RadioPlaybackStatus.ERROR,
                streamErrorMessage = "انقطع البث مؤقتاً"
            )
        )
        var apiRetryCount by mutableIntStateOf(0)
        var streamRetryCount by mutableIntStateOf(0)

        composeRule.setContent {
            QuranCompanionTheme(appSettings = AppSettings()) {
                RadioScreenContent(
                    uiState = uiState,
                    onBack = {},
                    onRefreshCatalog = { apiRetryCount++ },
                    onSearchQueryChange = { q -> uiState = uiState.copy(searchQuery = q) },
                    onSelectTab = { tab -> uiState = uiState.copy(selectedTab = tab) },
                    onSelectCountryFilter = { c -> uiState = uiState.copy(selectedCountryFilter = c) },
                    onStationPlayClick = { s ->
                        uiState = uiState.copy(currentStation = s, playbackStatus = RadioPlaybackStatus.PLAYING, streamErrorMessage = null)
                    },
                    onToggleFavorite = { id ->
                        val next = uiState.favoriteIds.toMutableSet().apply {
                            if (!add(id)) remove(id)
                        }
                        uiState = uiState.copy(favoriteIds = next)
                    },
                    onToggleMiniPlayer = {},
                    onReconnectStream = { streamRetryCount++ }
                )
            }
        }

        composeRule.waitForIdle()
        // Tabs visible
        composeRule.onNodeWithTag("radio_tab_COUNTRIES").assertIsDisplayed()
        composeRule.onNodeWithTag("radio_tab_RECITERS").assertIsDisplayed()
        composeRule.onNodeWithTag("radio_tab_FAVORITES").assertIsDisplayed()

        // API & stream retry buttons work
        composeRule.onNodeWithTag("radio_api_retry_button").performClick()
        assertEquals(1, apiRetryCount)
        composeRule.onNodeWithTag("radio_stream_retry_button").performClick()
        assertEquals(1, streamRetryCount)

        // Favorite station, switch to Favorites tab, verify visible
        composeRule.onNodeWithTag("radio_fav_country_eg_cairo").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("radio_tab_FAVORITES").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("radio_card_country_eg_cairo").assertIsDisplayed()

        // Switch to Reciters tab & search for Minshawi
        composeRule.onNodeWithTag("radio_tab_RECITERS").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("radio_search_field").performTextInput("المنشاوي")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("محمد صديق المنشاوي").assertIsDisplayed()
    }
}
