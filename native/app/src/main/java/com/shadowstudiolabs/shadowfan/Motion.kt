package com.shadowstudiolabs.shadowfan

import android.content.Context
import android.media.*
import androidx.compose.runtime.*
import kotlin.math.abs
import kotlin.math.exp

private val speeds = floatArrayOf(0f, 520f, 920f, 1450f, 2150f, 3100f)
private val rates = floatArrayOf(.55f, .55f, .7f, .82f, .92f, 1f)
private val volumes = floatArrayOf(0f, .2f, .31f, .43f, .56f, .7f)

class Motion {
    var velocity by mutableFloatStateOf(0f)
    var rotation by mutableFloatStateOf(0f)
    var phase by mutableFloatStateOf(0f)
    private var variant = Skin.Classic

    suspend fun run(skin: Skin, level: Int, sound: FanSound) {
        if (variant != skin) {
            variant = skin
            rotation = 0f
            phase = 0f
        }
        val target = speeds[level]
        var last = withFrameNanos { it }
        while (target > 0 || velocity > 0) {
            withFrameNanos { now ->
                val dt = ((now - last) / 1e9f).coerceAtMost(.08f)
                last = now
                val diff = target - velocity
                val tau = if (diff > 0) .72f else 1.18f
                velocity = if (abs(diff) < .05f) target else velocity + diff * (1 - exp(-dt / tau))
                rotation = (rotation + velocity * dt) % 360
                phase = (phase + velocity * dt / if (skin == Skin.Frost) 340 else 390) % 1f
                sound.update(skin, velocity, target > 0)
            }
        }
    }
}

class FanSound(private val context: Context) {
    private val switches = SoundPool.Builder().setMaxStreams(1).build()
    private val click = switches.load(context, R.raw.switch_sound, 1)
    private var player: MediaPlayer? = null
    private var prepared = false
    private var source: Skin? = null
    private var previous = -100f

    fun tap() { switches.play(click, 1f, 1f, 1, 0, 1f) }

    fun update(skin: Skin, velocity: Float, on: Boolean) {
        if (!on && velocity < 2) {
            if (player != null) releaseLoop()
            return
        }
        if (source != skin) {
            releaseLoop()
            source = skin
            player = MediaPlayer().apply {
                context.resources.openRawResourceFd(skin.sound).use {
                    setDataSource(it.fileDescriptor, it.startOffset, it.length)
                }
                isLooping = true
                setOnPreparedListener { if (it === player) prepared = true }
                setOnErrorListener { failed, _, _ ->
                    if (failed === player) releaseLoop()
                    true
                }
                prepareAsync()
            }
        }
        val loop = player ?: return
        if (!prepared || previous == velocity || (abs(previous - velocity) < 18 && speeds.none { it == velocity })) return
        previous = velocity
        val i = speeds.indexOfFirst { it >= velocity }.coerceAtLeast(1)
        val fraction = (velocity - speeds[i-1]) / (speeds[i] - speeds[i-1])
        fun interpolate(a: FloatArray) = a[i-1] + fraction * (a[i] - a[i-1])
        val volume = interpolate(volumes)
        val rate = interpolate(rates)
        loop.setVolume(volume, volume)
        loop.playbackParams = PlaybackParams().setPitch(rate).setSpeed(rate)
        if (!loop.isPlaying) loop.start()
    }

    private fun releaseLoop() {
        player?.release()
        player = null
        prepared = false
        source = null
        previous = -100f
    }

    fun stop() {
        releaseLoop()
        switches.autoPause()
    }

    fun release() {
        stop()
        switches.release()
    }
}
