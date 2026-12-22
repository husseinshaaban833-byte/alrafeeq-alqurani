package com.example.data.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.util.Log
import com.example.data.local.QuranCatalog
import com.example.data.model.AudioPlaybackState
import com.example.data.model.Reciter
import com.example.data.model.RepeatMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File

class QuranAudioPlayer(
    private val localFileResolver: ((reciterId: String, globalAyah: Int) -> File?)? = null
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var sleepTimerJob: Job? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun playAyah(
        surahNumber: Int,
        ayahNumber: Int,
        reciter: Reciter = _state.value.reciter
    ) {
        val surah = QuranCatalog.getSurah(surahNumber)
        val safeAyah = ayahNumber.coerceIn(1, surah.ayahCount)
        _state.update {
            it.copy(
                surahNumber = surah.number,
                surahName = "سورة ${surah.arabicName}",
                currentAyahNumber = safeAyah,
                totalAyahsInSurah = surah.ayahCount,
                reciter = reciter,
                isBuffering = true,
                errorMessage = null,
                repeatCountRemaining = if (it.repeatMode == RepeatMode.SINGLE_AYAH || it.repeatMode == RepeatMode.AYAH_RANGE) {
                    it.repeatCountTarget
                } else 0
            )
        }
        startStreamingAyah(surah.number, safeAyah, reciter)
    }

    fun playRange(
        surahNumber: Int,
        startAyah: Int,
        endAyah: Int,
        repeatCount: Int
    ) {
        val surah = QuranCatalog.getSurah(surahNumber)
        val s = startAyah.coerceIn(1, surah.ayahCount)
        val e = endAyah.coerceIn(s, surah.ayahCount)
        _state.update {
            it.copy(
                repeatMode = RepeatMode.AYAH_RANGE,
                rangeStartAyah = s,
                rangeEndAyah = e,
                repeatCountTarget = repeatCount,
                repeatCountRemaining = repeatCount
            )
        }
        playAyah(surah.number, s)
    }

    fun togglePlayPause() {
        val current = _state.value
        val mp = mediaPlayer
        if (mp == null) {
            playAyah(current.surahNumber, current.currentAyahNumber, current.reciter)
            return
        }
        try {
            if (mp.isPlaying) {
                mp.pause()
                _state.update { it.copy(isPlaying = false) }
            } else {
                mp.start()
                applySpeed(mp, current.playbackSpeed)
                _state.update { it.copy(isPlaying = true, errorMessage = null) }
                startProgressLoop()
            }
        } catch (e: Exception) {
            Log.w("QuranAudio", "togglePlayPause failed", e)
            playAyah(current.surahNumber, current.currentAyahNumber, current.reciter)
        }
    }

    fun nextAyah() {
        val st = _state.value
        if (st.currentAyahNumber < st.totalAyahsInSurah) {
            playAyah(st.surahNumber, st.currentAyahNumber + 1, st.reciter)
        } else if (st.surahNumber < 114) {
            playAyah(st.surahNumber + 1, 1, st.reciter)
        }
    }

    fun previousAyah() {
        val st = _state.value
        if (st.currentAyahNumber > 1) {
            playAyah(st.surahNumber, st.currentAyahNumber - 1, st.reciter)
        } else if (st.surahNumber > 1) {
            val prevSurah = QuranCatalog.getSurah(st.surahNumber - 1)
            playAyah(prevSurah.number, prevSurah.ayahCount, st.reciter)
        }
    }

    fun seekToFraction(fraction: Float) {
        val mp = mediaPlayer ?: return
        try {
            val dur = mp.duration
            if (dur > 0) {
                val target = (dur * fraction.coerceIn(0f, 1f)).toInt()
                mp.seekTo(target)
                _state.update { it.copy(progressFraction = fraction, currentPositionMs = target) }
            }
        } catch (_: Exception) {
        }
    }

    fun setReciter(reciter: Reciter) {
        val st = _state.value
        _state.update { it.copy(reciter = reciter) }
        if (st.isPlaying || st.isBuffering) {
            playAyah(st.surahNumber, st.currentAyahNumber, reciter)
        }
    }

    fun setSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.75f, 1.5f)
        _state.update { it.copy(playbackSpeed = clamped) }
        mediaPlayer?.let { applySpeed(it, clamped) }
    }

    fun setAutoPlayNext(enabled: Boolean) {
        _state.update { it.copy(autoPlayNext = enabled) }
    }

    fun cycleRepeatMode() {
        val next = when (_state.value.repeatMode) {
            RepeatMode.NONE -> RepeatMode.SINGLE_AYAH
            RepeatMode.SINGLE_AYAH -> RepeatMode.AYAH_RANGE
            RepeatMode.AYAH_RANGE -> RepeatMode.SURAH_LOOP
            RepeatMode.SURAH_LOOP -> RepeatMode.NONE
        }
        _state.update {
            it.copy(
                repeatMode = next,
                repeatCountRemaining = it.repeatCountTarget
            )
        }
    }

    fun setRepeatMode(mode: RepeatMode, repeatCount: Int = _state.value.repeatCountTarget) {
        _state.update {
            it.copy(
                repeatMode = mode,
                repeatCountTarget = repeatCount,
                repeatCountRemaining = repeatCount
            )
        }
    }

    fun setSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            _state.update { it.copy(sleepTimerMinutes = 0, sleepTimerRemainingSec = 0) }
            return
        }
        _state.update { it.copy(sleepTimerMinutes = minutes, sleepTimerRemainingSec = minutes * 60) }
        sleepTimerJob = scope.launch {
            while (isActive && _state.value.sleepTimerRemainingSec > 0) {
                delay(1000L)
                val remaining = _state.value.sleepTimerRemainingSec - 1
                _state.update { it.copy(sleepTimerRemainingSec = remaining) }
                if (remaining <= 0) {
                    pause()
                    _state.update { it.copy(sleepTimerMinutes = 0, sleepTimerRemainingSec = 0) }
                    break
                }
            }
        }
    }

    fun pause() {
        try {
            if (mediaPlayer?.isPlaying == true) {
                mediaPlayer?.pause()
            }
        } catch (_: Exception) {
        }
        _state.update { it.copy(isPlaying = false, isBuffering = false) }
    }

    fun release() {
        progressJob?.cancel()
        sleepTimerJob?.cancel()
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    private fun startStreamingAyah(surahNumber: Int, ayahNumber: Int, reciter: Reciter) {
        progressJob?.cancel()
        val globalAyah = QuranCatalog.getGlobalAyahNumber(surahNumber, ayahNumber)
        val localFile = localFileResolver?.invoke(reciter.id, globalAyah)
        val candidateSources = buildList {
            if (localFile != null) add(localFile.absolutePath)
            addAll(reciter.audioCandidateUrls(surahNumber, ayahNumber, globalAyah))
        }
        startStreamingCandidate(candidateSources, 0)
    }

    private fun startStreamingCandidate(candidateSources: List<String>, index: Int) {
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null

        val audioSource = candidateSources.getOrNull(index)
        if (audioSource == null) {
            _state.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = "تعذر تشغيل التلاوة — يرجى التحقق من الاتصال بالإنترنت"
                )
            }
            return
        }

        val mp = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setOnPreparedListener { player ->
                applySpeed(player, _state.value.playbackSpeed)
                player.start()
                _state.update {
                    it.copy(
                        isPlaying = true,
                        isBuffering = false,
                        durationMs = player.duration.coerceAtLeast(1),
                        currentPositionMs = 0,
                        progressFraction = 0f,
                        errorMessage = null
                    )
                }
                startProgressLoop()
            }
            setOnCompletionListener {
                handleAyahCompleted()
            }
            setOnErrorListener { _, what, extra ->
                Log.w("QuranAudio", "MediaPlayer error what=$what extra=$extra src=$audioSource (attempt ${index + 1}/${candidateSources.size})")
                if (index + 1 < candidateSources.size) {
                    startStreamingCandidate(candidateSources, index + 1)
                } else {
                    _state.update {
                        it.copy(
                            isPlaying = false,
                            isBuffering = false,
                            errorMessage = "تعذر تشغيل التلاوة — يرجى التحقق من الاتصال بالإنترنت"
                        )
                    }
                }
                true
            }
        }

        mediaPlayer = mp
        try {
            mp.setDataSource(audioSource)
            mp.prepareAsync()
        } catch (e: Exception) {
            Log.w("QuranAudio", "Failed preparing data source $audioSource", e)
            if (index + 1 < candidateSources.size) {
                startStreamingCandidate(candidateSources, index + 1)
            } else {
                _state.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessage = "تعذر تحميل ملف التلاوة الصوتي"
                    )
                }
            }
        }
    }

    private fun handleAyahCompleted() {
        val st = _state.value
        when (st.repeatMode) {
            RepeatMode.SINGLE_AYAH -> {
                if (st.repeatCountTarget == 0 || st.repeatCountRemaining > 1) {
                    val nextRemaining = if (st.repeatCountTarget == 0) 0 else st.repeatCountRemaining - 1
                    _state.update { it.copy(repeatCountRemaining = nextRemaining) }
                    startStreamingAyah(st.surahNumber, st.currentAyahNumber, st.reciter)
                    return
                }
            }
            RepeatMode.AYAH_RANGE -> {
                if (st.currentAyahNumber < st.rangeEndAyah) {
                    val nextAyah = st.currentAyahNumber + 1
                    _state.update { it.copy(currentAyahNumber = nextAyah) }
                    startStreamingAyah(st.surahNumber, nextAyah, st.reciter)
                    return
                } else if (st.repeatCountTarget == 0 || st.repeatCountRemaining > 1) {
                    val nextRemaining = if (st.repeatCountTarget == 0) 0 else st.repeatCountRemaining - 1
                    _state.update {
                        it.copy(
                            currentAyahNumber = st.rangeStartAyah,
                            repeatCountRemaining = nextRemaining
                        )
                    }
                    startStreamingAyah(st.surahNumber, st.rangeStartAyah, st.reciter)
                    return
                }
            }
            RepeatMode.SURAH_LOOP -> {
                val nextAyah = if (st.currentAyahNumber < st.totalAyahsInSurah) st.currentAyahNumber + 1 else 1
                _state.update { it.copy(currentAyahNumber = nextAyah) }
                startStreamingAyah(st.surahNumber, nextAyah, st.reciter)
                return
            }
            RepeatMode.NONE -> Unit
        }

        if (!st.autoPlayNext) {
            _state.update { it.copy(isPlaying = false, progressFraction = 1f) }
            return
        }

        if (st.currentAyahNumber < st.totalAyahsInSurah) {
            val nextAyah = st.currentAyahNumber + 1
            _state.update { it.copy(currentAyahNumber = nextAyah) }
            startStreamingAyah(st.surahNumber, nextAyah, st.reciter)
        } else {
            _state.update { it.copy(isPlaying = false, progressFraction = 1f) }
        }
    }

    private fun applySpeed(player: MediaPlayer, speed: Float) {
        try {
            val params: PlaybackParams = player.playbackParams
            params.speed = speed
            player.playbackParams = params
        } catch (e: Exception) {
            Log.w("QuranAudio", "Playback speed change unsupported", e)
        }
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null && _state.value.isPlaying) {
                    try {
                        val pos = mp.currentPosition
                        val dur = mp.duration.coerceAtLeast(1)
                        _state.update {
                            it.copy(
                                currentPositionMs = pos,
                                durationMs = dur,
                                progressFraction = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                            )
                        }
                    } catch (_: Exception) {
                    }
                }
                delay(80L)
            }
        }
    }
}
