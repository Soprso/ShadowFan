package com.shadowstudiolabs.shadowfan

import android.app.*
import android.content.*
import android.media.*
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.*
import androidx.core.content.ContextCompat
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.abs
import kotlin.math.exp

internal val mediaAttributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()

// In-memory only: a fresh process always starts silent. The exponential solution
// keeps rendering and audio on the same curve even when no frames are produced.
data class Playback(
    val on: Boolean = false,
    val level: Int = 2,
    val skin: Skin = Skin.Classic,
    val deadline: Long? = null,
    private val initial: Float = 0f,
    private val changed: Long = 0L
) {
    val target get() = if (on) speeds[level] else 0f

    fun velocity(now: Long = SystemClock.elapsedRealtime()): Float {
        val tau = if (target > initial) 720f else 1180f
        val delta = (initial - target) * exp(-(now - changed) / tau)
        return if (abs(delta) < .05f) target else (target + delta).coerceIn(0f, speeds.last())
    }

    fun transition(running: Boolean, speed: Int = level): Playback {
        val now = SystemClock.elapsedRealtime()
        return copy(on = running, level = speed, deadline = if (running) deadline else null,
            initial = velocity(now), changed = now)
    }
}

object FanPlayback {
    val state = MutableStateFlow(Playback())

    fun start(context: Context, skin: Skin, minutes: Int? = null) {
        state.update { it.transition(true).copy(skin = skin, deadline = minutes?.let(::endTime)) }
        ContextCompat.startForegroundService(context, Intent(context, FanService::class.java))
    }

    fun timer(minutes: Int?) = state.update {
        if (it.on) it.copy(deadline = minutes?.let(::endTime)) else it
    }

    fun selectSkin(skin: Skin) = state.update { it.copy(skin = skin) }

    private fun endTime(minutes: Int) = SystemClock.elapsedRealtime() + minutes.coerceIn(1,1440)*60_000L
    fun stop() = state.update { it.transition(false) }
}

@Suppress("DEPRECATION")
class FanService : Service(), AudioManager.OnAudioFocusChangeListener {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val manager by lazy { getSystemService(AudioManager::class.java) }
    private val focus by lazy {
        if (Build.VERSION.SDK_INT >= 26) AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(mediaAttributes).setOnAudioFocusChangeListener(this).build() else null
    }
    private lateinit var session: MediaSession
    private val loop by lazy { FanLoop(this,scope) { finishPlayback() } }
    private var job: Job? = null
    private var started = false
    private var interrupted = false
    private var ducked = false
    private var sleepGain = 1f
    private var lastSkin: Skin? = null
    private val noisy = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = finishPlayback()
    }

    override fun onBind(intent: Intent?) = null

    override fun onCreate() {
        super.onCreate()
        session = MediaSession(this, "Fan").apply {
            setCallback(object : MediaSession.Callback() {
                override fun onStop() = finishPlayback()
                override fun onPause() = finishPlayback()
            })
        }
        ContextCompat.registerReceiver(this, noisy, IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY),
            ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "stop" || !FanPlayback.state.value.on) {
            finishPlayback()
        } else if (!started) {
            started = true
            session.isActive = true
            notifyPlayback(FanPlayback.state.value)
            val granted = if (Build.VERSION.SDK_INT >= 26) manager.requestAudioFocus(focus!!)
                else manager.requestAudioFocus(this, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN)
            if (granted != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) finishPlayback()
            else scope.launch {
                FanPlayback.state.collect {
                    if (started) {
                        notifyPlayback(it)
                        schedule()
                    }
                }
            }
        }
        return START_NOT_STICKY
    }

    private fun notifyPlayback(state: Playback) {
        val channel = "fan_playback"
        val builder = if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(channel, "Fan playback", NotificationManager.IMPORTANCE_LOW))
            Notification.Builder(this, channel)
        } else Notification.Builder(this)
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP), PendingIntent.FLAG_IMMUTABLE)
        val stop = PendingIntent.getService(this, 1, Intent(this, FanService::class.java)
            .setAction("stop"), PendingIntent.FLAG_IMMUTABLE)
        session.setSessionActivity(open)
        session.setPlaybackState(PlaybackState.Builder()
            .setActions(PlaybackState.ACTION_STOP or PlaybackState.ACTION_PAUSE)
            .setState(if (interrupted) PlaybackState.STATE_PAUSED else PlaybackState.STATE_PLAYING,
                PlaybackState.PLAYBACK_POSITION_UNKNOWN, 1f).build())
        session.setMetadata(MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, state.skin.title)
            .putString(MediaMetadata.METADATA_KEY_ARTIST, "Breeze level ${state.level}").build())
        startForeground(10, builder.setSmallIcon(R.drawable.ic_fan)
            .setContentTitle(state.skin.title).setContentText("Breeze level ${state.level}")
            .setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true).setShowWhen(false)
            .addAction(android.R.drawable.ic_media_pause, "Stop", stop)
            .setStyle(Notification.MediaStyle().setMediaSession(session.sessionToken)
                .setShowActionsInCompactView(0)).build())
    }

    // Sleep until the fade window when steady. No ticking service or alarm at rest.
    private fun schedule() {
        if (!started) return
        job?.cancel()
        job = scope.launch {
            while (isActive) {
                val state = FanPlayback.state.value
                val now = SystemClock.elapsedRealtime()
                val remaining = state.deadline?.minus(now)
                val speed = state.velocity(now)
                if (lastSkin != state.skin) {
                    lastSkin = state.skin
                    // Force the loop to observe the new profile on this same
                    // service tick, without changing power, level or deadline.
                    loop.update(state.skin, speed, 0f, ::schedule)
                }
                if ((remaining != null && remaining <= 0) || (!state.on && (speed < 2 || interrupted))) {
                    finishPlayback()
                    return@launch
                }
                if (!interrupted) {
                    // Power-off clears the deadline. Keep its last attenuation during
                    // spin-down so stopping in the fade window cannot raise the volume.
                    if (state.on) sleepGain = remaining?.let { (it / 10_000f).coerceIn(0f,1f) } ?: 1f
                    loop.update(state.skin, speed, sleepGain * (if (ducked) .2f else 1f), ::schedule)
                }
                delay(when {
                    interrupted -> remaining ?: return@launch
                    loop.fading -> 20L
                    speed != state.target -> 32L
                    remaining == null -> return@launch
                    remaining > 10_000 -> remaining - 10_000
                    else -> minOf(remaining, 100L)
                })
            }
        }
    }

    override fun onAudioFocusChange(change: Int) {
        if (!started) return
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS -> return finishPlayback()
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> { interrupted = true; loop.release() }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> ducked = true
            AudioManager.AUDIOFOCUS_GAIN -> { interrupted = false; ducked = false }
        }
        notifyPlayback(FanPlayback.state.value)
        schedule()
    }

    private fun finishPlayback() {
        started = false
        job?.cancel()
        loop.release()
        if (FanPlayback.state.value.on) FanPlayback.stop()
        stopSelf()
    }

    override fun onDestroy() {
        scope.cancel()
        loop.release()
        unregisterReceiver(noisy)
        if (Build.VERSION.SDK_INT >= 26) manager.abandonAudioFocusRequest(focus!!)
        else manager.abandonAudioFocus(this)
        session.release()
        stopForeground(STOP_FOREGROUND_REMOVE)
        if (started && FanPlayback.state.value.on) FanPlayback.stop()
        super.onDestroy()
    }
}
