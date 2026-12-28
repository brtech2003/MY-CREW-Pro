package com.example.ui

import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.media.ToneGenerator
import android.os.SystemClock
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.R

/**
 * Plays a crisp, clear, normalized 115 ms scanner-style beep (res/raw/app_beep.wav)
 * using Android's notification stream so it is clearly audible in normal surroundings
 * while respecting silent mode, vibrate mode, Do Not Disturb, user volume settings,
 * and the persisted BEEP SOUND ON/OFF preference.
 *
 * Uses a single-stream SoundPool with debounce + stop-previous semantics so rapid taps
 * never overlap or distort, and never modifies device system/media/ringtone volumes.
 */
class SoundManager(context: Context) {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val notificationManager =
        appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager

    @Volatile
    var isEnabled: Boolean = true

    @Volatile
    private var isSoundLoaded: Boolean = false

    @Volatile
    private var lastPlayElapsedMs: Long = 0L

    @Volatile
    private var lastStreamId: Int = 0

    @Volatile
    private var soundPool: SoundPool? = null

    @Volatile
    private var beepSoundId: Int = 0

    @Volatile
    private var fallbackToneGenerator: ToneGenerator? = null

    init {
        runCatching {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val pool = SoundPool.Builder()
                .setMaxStreams(1)
                .setAudioAttributes(attrs)
                .build()

            pool.setOnLoadCompleteListener { _, sampleId, status ->
                if (sampleId == beepSoundId && status == 0) {
                    isSoundLoaded = true
                }
            }

            beepSoundId = pool.load(appContext, R.raw.app_beep, 1)
            soundPool = pool
        }
    }

    fun playClick() {
        if (!isEnabled) return
        if (!shouldPlayForDeviceState()) return

        val now = SystemClock.elapsedRealtime()
        if (now - lastPlayElapsedMs < MIN_REPEAT_INTERVAL_MS) return
        lastPlayElapsedMs = now

        val pool = soundPool
        if (pool != null && isSoundLoaded && beepSoundId != 0) {
            runCatching {
                if (lastStreamId != 0) {
                    pool.stop(lastStreamId)
                }
                lastStreamId = pool.play(
                    beepSoundId,
                    1.0f,
                    1.0f,
                    1,
                    0,
                    1.0f
                )
            }
        } else {
            // Brief cold-start fallback if SoundPool is still finishing decode
            runCatching {
                val gen = fallbackToneGenerator
                    ?: ToneGenerator(AudioManager.STREAM_NOTIFICATION, FALLBACK_TONE_VOLUME).also {
                        fallbackToneGenerator = it
                    }
                gen.startTone(ToneGenerator.TONE_PROP_BEEP, FALLBACK_TONE_DURATION_MS)
            }
        }
    }

    private fun shouldPlayForDeviceState(): Boolean {
        val am = audioManager
        if (am != null) {
            // Respect silent and vibrate modes
            if (am.ringerMode != AudioManager.RINGER_MODE_NORMAL) return false
            // Respect explicit 0 notification volume without modifying user volume
            if (am.getStreamVolume(AudioManager.STREAM_NOTIFICATION) <= 0) return false
        }

        val nm = notificationManager
        if (nm != null) {
            // Respect Do Not Disturb (Alarms only / Total silence)
            val filter = nm.currentInterruptionFilter
            if (filter == NotificationManager.INTERRUPTION_FILTER_NONE ||
                filter == NotificationManager.INTERRUPTION_FILTER_ALARMS
            ) {
                return false
            }
        }
        return true
    }

    fun release() {
        runCatching {
            if (lastStreamId != 0) {
                soundPool?.stop(lastStreamId)
                lastStreamId = 0
            }
            soundPool?.release()
            soundPool = null
            isSoundLoaded = false
        }
        runCatching {
            fallbackToneGenerator?.release()
            fallbackToneGenerator = null
        }
    }

    companion object {
        private const val MIN_REPEAT_INTERVAL_MS = 90L
        private const val FALLBACK_TONE_VOLUME = 85
        private const val FALLBACK_TONE_DURATION_MS = 115
    }
}

val LocalBeepPlayer = staticCompositionLocalOf<() -> Unit> { {} }
