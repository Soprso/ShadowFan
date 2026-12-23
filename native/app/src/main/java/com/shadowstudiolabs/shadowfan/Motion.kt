package com.shadowstudiolabs.shadowfan

import android.content.Context
import android.media.*
import androidx.compose.runtime.*

internal val speeds = floatArrayOf(0f, 520f, 920f, 1450f, 2150f, 3100f)

class Motion {
    var velocity by mutableFloatStateOf(0f)
    var rotation by mutableFloatStateOf(0f)
    var phase by mutableFloatStateOf(0f)
    var drift by mutableFloatStateOf(0f)
    private var variant = Skin.Classic

    suspend fun run(skin: Skin, playback: Playback) {
        if (variant != skin) {
            variant = skin
            rotation = 0f
            phase = 0f
        }
        velocity = playback.velocity()
        // Travel per complete effect cycle, in rotor-equivalent degrees.
        val cycle = when (skin) {
            Skin.Frost -> 340f
            Skin.Infinity -> 3900f
            else -> 390f
        }
        var last = withFrameNanos { it }
        while (playback.on || velocity > 0) {
            withFrameNanos { now ->
                val dt = ((now - last) / 1e9f).coerceAtMost(.08f)
                last = now
                velocity = playback.velocity()
                if (skin != Skin.Infinity) rotation = (rotation + velocity * dt) % 360
                phase = (phase + velocity * dt / cycle) % 1f
                drift = (drift + dt * (.07f + velocity / 31000f)) % 1f
            }
        }
    }
}

class FanSound(private val context: Context) {
    private val switches = SoundPool.Builder().setMaxStreams(1).build()
    private val click = switches.load(context, R.raw.switch_sound, 1)
    fun tap() { switches.play(click, 1f, 1f, 1, 0, 1f) }
    fun release() = switches.release()
}
