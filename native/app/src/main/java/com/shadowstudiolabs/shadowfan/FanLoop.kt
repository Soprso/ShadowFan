package com.shadowstudiolabs.shadowfan

import android.content.Context
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.PowerManager
import android.os.SystemClock
import android.util.Log
import kotlinx.coroutines.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private class Voice(val skin: Skin) {
    private val profile = audioProfiles.getValue(skin.id)
    private var original: MediaPlayer? = null
    private var stems: StemPlayer? = null
    private var previous = -1f
    private val params = PlaybackParams()
    private var playing = false

    suspend fun prepare(context: Context) {
        if (profile.airflow != null) {
            stems = StemPlayer.prepare(context,profile.resource)
        } else {
            val mp = MediaPlayer()
            original = mp
            mp.setAudioAttributes(mediaAttributes)
            context.resources.openRawResourceFd(profile.resource).use {
                mp.setDataSource(it.fileDescriptor,it.startOffset,it.length)
            }
            mp.isLooping = true
            mp.setVolume(0f,0f)
            mp.prepare()
        }
    }

    fun onFailure(action: () -> Unit) {
        original?.setOnErrorListener { _,_,_ -> action(); true }
    }

    fun play(velocity: Float, gain: Float) {
        val volume = profile.at(profile.volume,velocity)*gain
        val change = if (velocity != previous) {
            previous = velocity
            params.setSpeed(profile.at(profile.rate,velocity)).setPitch(profile.at(profile.pitch,velocity))
        } else null
        original?.let {
            it.setVolume(volume,volume)
            if (change != null) it.playbackParams = change
            if (!playing) {
                it.start()
                playing = true
            }
        }
        profile.airflow?.let { stems?.update(volume,profile.at(it,velocity),change) }
    }

    fun release() {
        original?.release()
        stems?.release()
    }
}

/** One active profile. A second is audible only during a bounded handoff.
 * The service owns the clock and the final gain (sleep fade and audio focus). */
internal class FanLoop(
    private val context: Context,
    private val scope: CoroutineScope,
    private val failed: () -> Unit
) {
    private val wake = context.getSystemService(PowerManager::class.java)
        .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,"ShadowFan:Playback").apply { setReferenceCounted(false) }
    private var active: Voice? = null
    private var incoming: Voice? = null
    private var preparing: Skin? = null
    private var load: Job? = null
    private var requested: Skin? = null
    private var generation = 0L
    private var fadeStart = 0L
    val fading get() = incoming != null

    private fun prepare(skin: Skin, generationAtStart: Long, ready: () -> Unit) {
        preparing = skin
        load = scope.launch {
            val voice = Voice(skin)
            var handedOff = false
            try {
                withContext(Dispatchers.IO) { voice.prepare(context) }
                ensureActive()
                if (generationAtStart != generation || requested != skin) return@launch
                voice.onFailure { if (active === voice || incoming === voice) failed() }
                preparing = null
                incoming = voice
                handedOff = true
                fadeStart = SystemClock.elapsedRealtime()
                ready()
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (e: Exception) {
                if (isActive) {
                    Log.e("FanLoop","Cannot prepare ${skin.id}",e)
                    failed()
                }
            } finally {
                if (!handedOff) voice.release()
            }
        }
    }

    fun update(skin: Skin, velocity: Float, volumeScale: Float, ready: () -> Unit) {
        if (!wake.isHeld) wake.acquire()
        if (requested != skin) {
            requested = skin
            generation++
            load?.cancel()
            load = null
            preparing = null
            incoming?.release()
            incoming = null
            if (active?.skin != skin) {
                prepare(skin,generation,ready)
            }
        }
        val next = incoming
        try {
            if (next != null) {
                val duration = if (active == null) 320f else 950f
                val progress = ((SystemClock.elapsedRealtime()-fadeStart)/duration).coerceIn(0f,1f)
                val angle = progress*PI/2
                active?.play(velocity,volumeScale*cos(angle).toFloat().coerceAtLeast(0f))
                next.play(velocity,volumeScale*sin(angle).toFloat())
                if (progress < 1f) return
                active?.release()
                active = next
                incoming = null
            } else {
                active?.play(velocity,volumeScale)
            }
            if (active?.skin != skin && preparing == null && incoming == null) {
                generation++
                prepare(skin,generation,ready)
            }
        } catch (e: RuntimeException) {
            Log.e("FanLoop","Cannot play ${skin.id}",e)
            failed()
        }
    }

    fun release() {
        load?.cancel()
        load = null
        preparing = null
        active?.release()
        active = null
        incoming?.release()
        incoming = null
        if (wake.isHeld) wake.release()
    }
}
