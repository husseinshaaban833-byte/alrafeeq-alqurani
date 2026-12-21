package com.example.muezzin

import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.io.File

/**
 * Coordinates audio focus, volume, DND/silent/call awareness, built-in fallback tones,
 * and optional pause/resume hooks with Quran recitation and Radio streams.
 */
object MuezzinAdhanPlayer {

    private val _playbackState = MutableStateFlow(AdhanPlaybackState())
    val playbackState: StateFlow<AdhanPlaybackState> = _playbackState.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var audioManager: AudioManager? = null

    /** Optional coordination hooks registered by the app shell (MainActivity). */
    var onPauseCompetingAudio: ((pauseQuran: Boolean, pauseRadio: Boolean) -> Unit)? = null
    var onResumeCompetingAudio: (() -> Unit)? = null

    private var shouldResumeAfterStop: Boolean = false
    private val inMemoryTriggeredKeys = mutableSetOf<String>()

    fun isInPhoneCall(context: Context): Boolean {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        return am.mode == AudioManager.MODE_IN_CALL ||
            am.mode == AudioManager.MODE_IN_COMMUNICATION ||
            am.mode == AudioManager.MODE_RINGTONE
    }

    fun isSilentOrDndActive(context: Context): Boolean {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val ringerSilent = am != null && am.ringerMode != AudioManager.RINGER_MODE_NORMAL
        val dndActive = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            val filter = nm?.currentInterruptionFilter ?: NotificationManager.INTERRUPTION_FILTER_ALL
            filter == NotificationManager.INTERRUPTION_FILTER_NONE ||
                filter == NotificationManager.INTERRUPTION_FILTER_PRIORITY ||
                filter == NotificationManager.INTERRUPTION_FILTER_ALARMS
        } else {
            false
        }
        return ringerSilent || dndActive
    }

    /** In-memory deduplication check paired with DataStore persistence in scheduler/repository. */
    fun claimInMemoryTrigger(dedupKey: String): Boolean {
        if (dedupKey.isBlank()) return false
        synchronized(inMemoryTriggeredKeys) {
            if (inMemoryTriggeredKeys.contains(dedupKey)) return false
            if (inMemoryTriggeredKeys.size > 100) inMemoryTriggeredKeys.clear()
            inMemoryTriggeredKeys.add(dedupKey)
            return true
        }
    }

    fun clearInMemoryTriggersForTest() {
        synchronized(inMemoryTriggeredKeys) { inMemoryTriggeredKeys.clear() }
    }

    fun startAdhan(
        context: Context,
        prayerId: PrayerId,
        cityDisplayName: String,
        muezzinId: String,
        timeFormatted: String,
        volumeFraction: Float = 0.85f,
        respectSilentAndDnd: Boolean = true,
        isPreview: Boolean = false,
        pauseQuran: Boolean = true,
        pauseRadio: Boolean = true,
        autoResumeAfter: Boolean = false
    ) {
        stopAdhan(resumeCompeting = false)

        val item = MuezzinAudioCatalog.findById(muezzinId)
        val clampedVol = volumeFraction.coerceIn(0f, 1f)

        // Respect active phone calls unless user explicitly tapped preview inside UI
        if (!isPreview && isInPhoneCall(context)) {
            _playbackState.value = AdhanPlaybackState(
                isPlaying = false,
                isPreview = false,
                prayerId = prayerId,
                prayerNameArabic = prayerId.arabicName,
                cityDisplayName = cityDisplayName,
                muezzinId = item.id,
                muezzinNameArabic = item.nameArabic,
                currentTimeFormatted = timeFormatted,
                startedAtMillis = System.currentTimeMillis(),
                usingFallbackTone = false,
                statusNote = "تم كتم صوت الأذان تلقائيًا لوجود مكالمة جارية، مع عرض الإشعار فقط.",
                volumeFraction = clampedVol
            )
            return
        }

        // Respect silent / Do Not Disturb mode
        if (!isPreview && respectSilentAndDnd && isSilentOrDndActive(context)) {
            _playbackState.value = AdhanPlaybackState(
                isPlaying = false,
                isPreview = false,
                prayerId = prayerId,
                prayerNameArabic = prayerId.arabicName,
                cityDisplayName = cityDisplayName,
                muezzinId = item.id,
                muezzinNameArabic = item.nameArabic,
                currentTimeFormatted = timeFormatted,
                startedAtMillis = System.currentTimeMillis(),
                usingFallbackTone = false,
                statusNote = "الهاتف في وضع الصمت أو عدم الإزعاج؛ تم إرسال إشعار هادئ احترامًا لوضع الجهاز.",
                volumeFraction = clampedVol
            )
            return
        }

        if (!isPreview && (pauseQuran || pauseRadio)) {
            onPauseCompetingAudio?.invoke(pauseQuran, pauseRadio)
            shouldResumeAfterStop = autoResumeAfter
        } else if (isPreview) {
            onPauseCompetingAudio?.invoke(true, true)
            shouldResumeAfterStop = false
        }

        val resolvedSource = resolveAudioSource(context, item, prayerId)
        _playbackState.value = AdhanPlaybackState(
            isPlaying = true,
            isPreview = isPreview,
            prayerId = prayerId,
            prayerNameArabic = prayerId.arabicName,
            cityDisplayName = cityDisplayName,
            muezzinId = item.id,
            muezzinNameArabic = item.nameArabic,
            currentTimeFormatted = timeFormatted,
            startedAtMillis = System.currentTimeMillis(),
            usingFallbackTone = resolvedSource.isFallback,
            statusNote = resolvedSource.note,
            volumeFraction = clampedVol
        )

        if (item.id == MuezzinAudioCatalog.BUILT_IN_SILENT_ID) {
            // Visual-only alert when user selects silent system option
            return
        }

        requestAudioFocus(context)
        playAudioFileOrFallback(context, resolvedSource.localFile, prayerId, clampedVol)
    }

    fun playShortChime(context: Context, volumeFraction: Float = 0.7f) {
        if (isInPhoneCall(context) || isSilentOrDndActive(context)) return
        val file = MuezzinAudioCatalog.ensureBuiltInToneFile(context, MuezzinAudioCatalog.BUILT_IN_IQAMAH_ID)
        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(file.absolutePath)
                setVolume(volumeFraction.coerceIn(0f, 1f), volumeFraction.coerceIn(0f, 1f))
                setOnCompletionListener { release() }
                setOnErrorListener { player, _, _ ->
                    player.release()
                    true
                }
                prepare()
                start()
            }
            if (!mp.isPlaying) mp.release()
        }
    }

    fun setVolume(fraction: Float) {
        val clamped = fraction.coerceIn(0f, 1f)
        runCatching { mediaPlayer?.setVolume(clamped, clamped) }
        _playbackState.update { it.copy(volumeFraction = clamped) }
    }

    fun stopAdhan(resumeCompeting: Boolean = shouldResumeAfterStop) {
        val resumeFlag = resumeCompeting && shouldResumeAfterStop
        shouldResumeAfterStop = false
        runCatching {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        }
        mediaPlayer = null
        abandonAudioFocus()
        _playbackState.update { it.copy(isPlaying = false, statusNote = null) }
        if (resumeFlag) {
            onResumeCompetingAudio?.invoke()
        }
    }

    fun dismissOverlay() {
        stopAdhan()
        _playbackState.update { it.copy(isPlaying = false, startedAtMillis = 0L, statusNote = null) }
    }

    private data class ResolvedAudio(val localFile: File?, val isFallback: Boolean, val note: String?)

    private fun resolveAudioSource(
        context: Context,
        item: MuezzinCatalogItem,
        prayerId: PrayerId
    ): ResolvedAudio {
        if (item.id == MuezzinAudioCatalog.BUILT_IN_SILENT_ID) {
            return ResolvedAudio(null, isFallback = false, note = "تنبيه صامت مرئي")
        }
        if (item.isBuiltInTone) {
            val file = MuezzinAudioCatalog.ensureBuiltInToneFile(context, item.id)
            return ResolvedAudio(file, isFallback = false, note = "تشغيل نغمة مدمجة أصلية")
        }
        val downloaded = MuezzinAudioCatalog.localAudioFile(context, item.id)
        if (downloaded.exists() && downloaded.length() > 1024L) {
            return ResolvedAudio(downloaded, isFallback = false, note = "تشغيل من الملف المحمّل محليًا")
        }
        // Fallback cleanly to built-in synthesized chime so Adhan never silently fails offline
        val fallbackId = if (prayerId == PrayerId.FAJR) {
            MuezzinAudioCatalog.BUILT_IN_FAJR_ID
        } else {
            MuezzinAudioCatalog.DEFAULT_BUILT_IN_ID
        }
        val fallbackFile = MuezzinAudioCatalog.ensureBuiltInToneFile(context, fallbackId)
        return ResolvedAudio(
            localFile = fallbackFile,
            isFallback = true,
            note = "لم يُحمَّل الملف الخارجي بعد — تم تشغيل النغمة المدمجة كبديل أوفلاين."
        )
    }

    private fun playAudioFileOrFallback(
        context: Context,
        file: File?,
        prayerId: PrayerId,
        volumeFraction: Float
    ) {
        if (file == null || !file.exists()) return
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(file.absolutePath)
                setVolume(volumeFraction, volumeFraction)
                setOnCompletionListener {
                    this@MuezzinAdhanPlayer.stopAdhan()
                }
                setOnErrorListener { _, what, extra ->
                    Log.w("MuezzinAdhan", "MediaPlayer error what=$what extra=$extra")
                    playSafeFallbackWav(context, prayerId, volumeFraction)
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            Log.w("MuezzinAdhan", "Failed to start MediaPlayer, using fallback chime", e)
            playSafeFallbackWav(context, prayerId, volumeFraction)
        }
    }

    private fun playSafeFallbackWav(context: Context, prayerId: PrayerId, volumeFraction: Float) {
        val fallbackId = if (prayerId == PrayerId.FAJR) {
            MuezzinAudioCatalog.BUILT_IN_FAJR_ID
        } else {
            MuezzinAudioCatalog.DEFAULT_BUILT_IN_ID
        }
        val fallbackFile = MuezzinAudioCatalog.ensureBuiltInToneFile(context, fallbackId)
        runCatching {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(fallbackFile.absolutePath)
                setVolume(volumeFraction, volumeFraction)
                setOnCompletionListener { stopAdhan() }
                prepare()
                start()
            }
            _playbackState.update {
                it.copy(
                    usingFallbackTone = true,
                    statusNote = "تعذّر تشغيل الملف — تم التبديل تلقائيًا للنغمة المدمجة."
                )
            }
        }.onFailure {
            _playbackState.update { it.copy(isPlaying = false, statusNote = "تعذّر تشغيل الصوت على هذا الجهاز.") }
        }
    }

    private fun requestAudioFocus(context: Context) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        audioManager = am
        val listener = AudioManager.OnAudioFocusChangeListener { change ->
            when (change) {
                AudioManager.AUDIOFOCUS_LOSS,
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> stopAdhan(resumeCompeting = false)
                AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                    val lowered = (_playbackState.value.volumeFraction * 0.25f).coerceIn(0.05f, 1f)
                    runCatching { mediaPlayer?.setVolume(lowered, lowered) }
                }
                AudioManager.AUDIOFOCUS_GAIN -> {
                    val vol = _playbackState.value.volumeFraction
                    runCatching { mediaPlayer?.setVolume(vol, vol) }
                }
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setOnAudioFocusChangeListener(listener)
                .build()
            audioFocusRequest = req
            am.requestAudioFocus(req)
        } else {
            @Suppress("DEPRECATION")
            am.requestAudioFocus(listener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
        }
    }

    private fun abandonAudioFocus() {
        val am = audioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest?.let { am.abandonAudioFocusRequest(it) }
            audioFocusRequest = null
        }
    }
}
