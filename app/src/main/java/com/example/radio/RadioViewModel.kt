package com.example.radio

import android.app.Application
import android.content.ComponentName
import android.net.Uri
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.radio.livetracking.LiveRecitationTracker
import com.example.radio.livetracking.LiveTrackingSettings
import com.example.radio.livetracking.LiveTrackingUiState
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

data class RadioUiState(
    val allStations: List<RadioStation> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val selectedTab: RadioCategory = RadioCategory.COUNTRIES,
    val selectedCountryFilter: String? = null,
    val searchQuery: String = "",
    val isLoadingCatalog: Boolean = true,
    val catalogErrorMessage: String? = null,
    val isFromRemoteApi: Boolean = false,
    val currentStation: RadioStation? = null,
    val playbackStatus: RadioPlaybackStatus = RadioPlaybackStatus.IDLE,
    val streamErrorMessage: String? = null,
    val statusHint: String? = null
) {
    val displayedStations: List<RadioStation>
        get() = RadioRepository.filterStations(
            stations = allStations,
            category = selectedTab,
            favoriteIds = favoriteIds,
            query = searchQuery,
            selectedCountry = selectedCountryFilter
        )

    val availableCountries: List<String>
        get() = allStations
            .filter {
                it.category == RadioCategory.COUNTRIES &&
                    !it.countryName.isNullOrBlank() &&
                    it.countryName != "إذاعات عامة"
            }
            .mapNotNull { it.countryName }
            .distinct()
}

class RadioViewModel(
    application: Application,
    private val repository: RadioRepository = RadioRepository(application.applicationContext)
) : AndroidViewModel(application) {

    constructor(application: Application) : this(
        application = application,
        repository = RadioRepository(application.applicationContext)
    )

    private val _uiState = MutableStateFlow(RadioUiState())
    val uiState: StateFlow<RadioUiState> = _uiState.asStateFlow()

    private val liveRecitationTracker = LiveRecitationTracker(
        context = application.applicationContext,
        scope = viewModelScope
    )
    val liveTrackingState: StateFlow<LiveTrackingUiState> = liveRecitationTracker.uiState

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var autoReconnectJob: Job? = null
    private var currentCandidateUrls: List<String> = emptyList()
    private var currentUrlIndex = 0
    private var activeAttemptUrl: String? = null
    private val workingUrlByStationId = LinkedHashMap<String, String>()

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            syncPlayerState()
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            syncPlayerState()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val matchedId = mediaItem?.mediaId
            if (!matchedId.isNullOrBlank()) {
                val matched = _uiState.value.allStations.firstOrNull { it.id == matchedId }
                if (matched != null) {
                    _uiState.update { it.copy(currentStation = matched) }
                }
            }
            syncPlayerState()
        }

        override fun onPlayerError(error: PlaybackException) {
            Log.w(TAG, "Radio stream error on url=${activeAttemptUrl.orEmpty()}: ${error.errorCodeName}", error)
            val station = _uiState.value.currentStation
            val nextIndex = currentUrlIndex + 1
            if (station != null && nextIndex < currentCandidateUrls.size) {
                currentUrlIndex = nextIndex
                val nextUrl = currentCandidateUrls[nextIndex]
                _uiState.update {
                    it.copy(
                        playbackStatus = RadioPlaybackStatus.LOADING,
                        streamErrorMessage = null,
                        statusHint = "جاري التحويل لرابط بث بديل (${nextIndex + 1}/${currentCandidateUrls.size})..."
                    )
                }
                autoReconnectJob?.cancel()
                autoReconnectJob = viewModelScope.launch {
                    delay(450L)
                    prepareAndPlayInternal(station, nextUrl)
                }
            } else {
                autoReconnectJob?.cancel()
                _uiState.update {
                    it.copy(
                        playbackStatus = RadioPlaybackStatus.ERROR,
                        statusHint = null,
                        streamErrorMessage = "تعذر الوصول لجميع روابط البث لهذه الإذاعة حالياً — تحقق من الإنترنت أو جرّب إذاعة أخرى."
                    )
                }
            }
        }
    }

    init {
        viewModelScope.launch {
            repository.favoriteIdsFlow.collect { favs ->
                _uiState.update { it.copy(favoriteIds = favs) }
            }
        }
        refreshCatalog(forceRefresh = false)
    }

    fun refreshCatalog(forceRefresh: Boolean = true) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingCatalog = true, catalogErrorMessage = null) }
            val result = repository.loadStations(forceRefresh = forceRefresh)
            val restoredLastId = if (_uiState.value.currentStation == null) {
                repository.getLastPlayedStationId()
            } else null

            _uiState.update { current ->
                val resolvedCurrent = current.currentStation
                    ?: restoredLastId?.let { id -> result.stations.firstOrNull { it.id == id } }
                current.copy(
                    allStations = result.stations,
                    isLoadingCatalog = false,
                    catalogErrorMessage = result.apiErrorMessage,
                    isFromRemoteApi = result.isFromRemoteApi,
                    currentStation = resolvedCurrent
                )
            }
        }
    }

    fun selectTab(tab: RadioCategory) {
        _uiState.update {
            it.copy(
                selectedTab = tab,
                selectedCountryFilter = if (tab == RadioCategory.COUNTRIES) it.selectedCountryFilter else null
            )
        }
    }

    fun selectCountryFilter(country: String?) {
        _uiState.update { it.copy(selectedCountryFilter = country) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleFavorite(stationId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(stationId)
        }
    }

    fun playStation(station: RadioStation, onBeforeStartPlayback: () -> Unit = {}) {
        onBeforeStartPlayback()
        autoReconnectJob?.cancel()

        val resolvedStation = _uiState.value.allStations.firstOrNull { it.id == station.id } ?: station
        val current = _uiState.value
        if (current.currentStation?.id == resolvedStation.id &&
            (current.playbackStatus == RadioPlaybackStatus.PLAYING || current.playbackStatus == RadioPlaybackStatus.LOADING)
        ) {
            togglePlayPause()
            return
        }

        val candidates = buildCandidateUrls(resolvedStation)
        currentCandidateUrls = candidates
        currentUrlIndex = 0
        val firstUrl = candidates.firstOrNull() ?: resolvedStation.streamUrl

        _uiState.update {
            it.copy(
                currentStation = resolvedStation,
                playbackStatus = RadioPlaybackStatus.LOADING,
                streamErrorMessage = null,
                statusHint = null
            )
        }
        // Reset previous station's recognition session immediately on station switch
        liveRecitationTracker.onPlaybackContextChanged(
            stationId = resolvedStation.id,
            stationName = resolvedStation.name,
            streamUrl = firstUrl,
            isPlaying = false
        )
        viewModelScope.launch {
            repository.saveLastPlayedStationId(resolvedStation.id)
            prepareAndPlayInternal(resolvedStation, firstUrl)
        }
    }

    fun togglePlayPause() {
        val current = _uiState.value
        val station = current.currentStation ?: return
        val controller = mediaController
        if (controller == null) {
            playStation(station)
            return
        }

        when {
            current.playbackStatus == RadioPlaybackStatus.ERROR ||
                controller.currentMediaItem?.mediaId != station.id -> {
                reconnectCurrentStation()
            }
            controller.isPlaying || controller.playWhenReady -> {
                controller.pause()
                _uiState.update { it.copy(playbackStatus = RadioPlaybackStatus.PAUSED) }
                syncLiveTracker(isPlaying = false)
            }
            else -> {
                if (controller.playbackState == Player.STATE_IDLE || controller.playbackState == Player.STATE_ENDED) {
                    reconnectCurrentStation()
                } else {
                    controller.play()
                    syncPlayerState()
                }
            }
        }
    }

    fun pausePlayback() {
        val controller = mediaController ?: return
        if (controller.isPlaying || controller.playWhenReady) {
            controller.pause()
            _uiState.update { it.copy(playbackStatus = RadioPlaybackStatus.PAUSED) }
            syncLiveTracker(isPlaying = false)
        }
    }

    fun updateLiveTrackingSettings(transform: (LiveTrackingSettings) -> LiveTrackingSettings) {
        liveRecitationTracker.updateSettings(transform)
    }

    fun setLiveFollowModeActive(active: Boolean) {
        liveRecitationTracker.setFollowModeActive(active)
    }

    fun toggleLiveFollowMode(): Boolean = liveRecitationTracker.toggleFollowMode()

    fun retryLiveTracking() {
        liveRecitationTracker.retryNow()
    }

    private fun syncLiveTracker(isPlaying: Boolean) {
        val station = _uiState.value.currentStation
        val streamUrl = activeAttemptUrl ?: station?.streamUrl
        liveRecitationTracker.onPlaybackContextChanged(
            stationId = station?.id,
            stationName = station?.name,
            streamUrl = streamUrl,
            isPlaying = isPlaying
        )
    }

    fun reconnectCurrentStation() {
        val rawStation = _uiState.value.currentStation ?: return
        val station = _uiState.value.allStations.firstOrNull { it.id == rawStation.id } ?: rawStation
        autoReconnectJob?.cancel()

        val candidates = buildCandidateUrls(station)
        currentCandidateUrls = candidates
        currentUrlIndex = 0
        val firstUrl = candidates.firstOrNull() ?: station.streamUrl

        _uiState.update {
            it.copy(
                currentStation = station,
                playbackStatus = RadioPlaybackStatus.LOADING,
                streamErrorMessage = null,
                statusHint = null
            )
        }
        viewModelScope.launch {
            prepareAndPlayInternal(station, firstUrl)
        }
    }

    private fun buildCandidateUrls(station: RadioStation): List<String> {
        val allUrls = station.allStreamUrls()
        val lastWorking = workingUrlByStationId[station.id] ?: return allUrls
        if (lastWorking !in allUrls) return allUrls
        return listOf(lastWorking) + allUrls.filterNot { it == lastWorking }
    }

    private suspend fun prepareAndPlayInternal(station: RadioStation, streamUrl: String) {
        val controller = getOrConnectController()
        if (controller == null) {
            _uiState.update {
                it.copy(
                    playbackStatus = RadioPlaybackStatus.ERROR,
                    statusHint = null,
                    streamErrorMessage = "تعذر تهيئة خدمة تشغيل البث في الخلفية."
                )
            }
            return
        }
        activeAttemptUrl = streamUrl
        val pathWithoutQuery = streamUrl.substringBefore('?').substringBefore('#').lowercase()
        val mediaItemBuilder = MediaItem.Builder()
            .setMediaId(station.id)
            .setUri(streamUrl)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(station.name)
                    .setArtist(station.displaySubtitle())
                    .setSubtitle(station.displaySubtitle())
                    .setMediaType(MediaMetadata.MEDIA_TYPE_RADIO_STATION)
                    .setIsPlayable(true)
                    .apply {
                        station.imageUrl?.takeIf { it.isNotBlank() }?.let { url ->
                            runCatching { setArtworkUri(Uri.parse(url)) }
                        }
                    }
                    .build()
            )
        if (pathWithoutQuery.endsWith(".m3u8")) {
            mediaItemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
        }

        controller.setMediaItem(mediaItemBuilder.build())
        controller.prepare()
        controller.play()
        syncPlayerState()
    }

    fun ensureControllerConnected() {
        if (mediaController?.isConnected == true) {
            syncPlayerState()
            return
        }
        viewModelScope.launch {
            getOrConnectController()
            syncPlayerState()
        }
    }

    private suspend fun getOrConnectController(): MediaController? {
        mediaController?.let { if (it.isConnected) return it }
        return try {
            val appContext = getApplication<Application>().applicationContext
            val token = SessionToken(appContext, ComponentName(appContext, QuranRadioPlaybackService::class.java))
            val future = controllerFuture ?: MediaController.Builder(appContext, token).buildAsync().also {
                controllerFuture = it
            }
            val controller = suspendCancellableCoroutine<MediaController?> { cont ->
                future.addListener(
                    {
                        val result = runCatching { future.get() }.getOrNull()
                        if (cont.isActive) cont.resume(result)
                    },
                    ContextCompat.getMainExecutor(appContext)
                )
            }
            if (controller != null && mediaController !== controller) {
                mediaController?.removeListener(playerListener)
                mediaController = controller
                controller.addListener(playerListener)
            }
            controller
        } catch (e: Exception) {
            Log.w(TAG, "Unable to connect MediaController", e)
            null
        }
    }

    private fun syncPlayerState() {
        val controller = mediaController ?: return
        val currentId = controller.currentMediaItem?.mediaId
        val matchedStation = currentId?.let { id ->
            _uiState.value.allStations.firstOrNull { it.id == id }
        }
        val isFailoverSwitching = autoReconnectJob?.isActive == true
        val nextStatus = when {
            isFailoverSwitching -> RadioPlaybackStatus.LOADING
            controller.playerError != null -> RadioPlaybackStatus.ERROR
            controller.playbackState == Player.STATE_BUFFERING -> RadioPlaybackStatus.LOADING
            controller.isPlaying -> RadioPlaybackStatus.PLAYING
            controller.playbackState == Player.STATE_READY && !controller.playWhenReady -> RadioPlaybackStatus.PAUSED
            controller.playWhenReady && controller.playbackState == Player.STATE_IDLE -> RadioPlaybackStatus.LOADING
            else -> if (_uiState.value.playbackStatus == RadioPlaybackStatus.ERROR) RadioPlaybackStatus.ERROR else RadioPlaybackStatus.IDLE
        }
        if (nextStatus == RadioPlaybackStatus.PLAYING) {
            val stationId = matchedStation?.id ?: _uiState.value.currentStation?.id
            val workingUrl = activeAttemptUrl
            if (!stationId.isNullOrBlank() && !workingUrl.isNullOrBlank()) {
                workingUrlByStationId[stationId] = workingUrl
            }
        }
        _uiState.update { state ->
            state.copy(
                currentStation = matchedStation ?: state.currentStation,
                playbackStatus = nextStatus,
                streamErrorMessage = if (nextStatus == RadioPlaybackStatus.PLAYING || isFailoverSwitching) null else state.streamErrorMessage,
                statusHint = when {
                    nextStatus == RadioPlaybackStatus.LOADING -> state.statusHint
                    else -> null
                }
            )
        }
        syncLiveTracker(isPlaying = nextStatus == RadioPlaybackStatus.PLAYING)
    }

    override fun onCleared() {
        liveRecitationTracker.stopAll()
        autoReconnectJob?.cancel()
        mediaController?.removeListener(playerListener)
        mediaController = null
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        super.onCleared()
    }

    companion object {
        private const val TAG = "RadioViewModel"
    }
}
