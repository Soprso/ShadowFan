package com.shadowstudiolabs.shadowfan

import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.*

@Composable
fun FanArt(modifier: Modifier, settings: Settings, motion: Motion, preview: Boolean = false) {
    val art = remember(settings, preview) { Artwork(settings, preview) }
    Canvas(modifier) {
        val scale = size.width / if (preview) 80f else 292f
        val canvas = drawContext.canvas.nativeCanvas
        canvas.save()
        canvas.scale(scale, scale)
        art.draw(canvas, motion.rotation, motion.phase, motion.velocity / 3100f, motion.drift)
        canvas.restore()
    }
}

private val fireColors = intArrayOf(0xffffc45e.toInt(), 0xffff9a3d.toInt(), 0xffe85d2a.toInt(), 0xffffe0a0.toInt())
private val iceColors = intArrayOf(-1, 0xffe4f7ff.toInt(), 0xffc9eeff.toInt(), 0xffabe3ff.toInt())

// Original 292 x 362 artboard. All rotating geometry is local to the motor axis.
private class Artwork(settings: Settings, val preview: Boolean) {
    private val skin = settings.skin
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val classic = if (skin == Skin.Classic) ClassicFan(settings) else null
    private val premium = if (skin == Skin.Frost || skin == Skin.Furnace) PremiumFan(settings, preview) else null
    private val signature = when (skin) {
        Skin.Cosmic -> CosmicVortex(settings,preview)
        Skin.Titanium -> TitaniumStorm(settings,preview)
        Skin.Infinity -> InfinityAir(settings,preview)
        else -> null
    }
    private val effect = if (preview) Breeze.None else settings.breeze
    private val breeze = if (effect == Breeze.None) null else BreezeArt(effect,settings.dark)
    private val nativeParticles = (skin == Skin.Frost && effect != Breeze.Snow) ||
        (skin == Skin.Furnace && effect != Breeze.Ember)

    private fun Canvas.box(c: Int, x: Float, y: Float, w: Float, h: Float, r: Float = 0f) {
        paint.color = c
        drawRoundRect(x, y, x+w, y+h, r, r, paint)
    }

    private fun Canvas.disc(c: Int, r: Float, x: Float = 0f, y: Float = 0f) {
        paint.color = c
        drawCircle(x, y, r, paint)
    }

    fun draw(canvas: Canvas, angle: Float, phase: Float, power: Float, drift: Float) = with(canvas) {
        if (preview) translate(40f,30f) else translate(146f,133f)
        if (power > 0f) breeze?.draw(this,drift,power)
        save()
        if (preview) scale(.23f,.23f)
        classic?.draw(this,angle)
        premium?.draw(this,angle,power,drift)
        signature?.draw(this,angle,power,phase,drift)
        restore()
        if (power > 0 && nativeParticles) particles(phase, power)
    }

    private fun Canvas.particles(phase: Float, power: Float) {
        val specs = when (skin) {
            Skin.Furnace -> embers
            Skin.Frost -> if (preview) previewSnow else snow
            else -> return
        }
        for (s in specs) {
            val t = (phase+s.offset)%1f
            val alpha = power*sin(PI.toFloat()*t)
            val half = s.size/2
            save()
            when (skin) {
                Skin.Furnace -> {
                    val k = if (preview) .25f else 1f
                    val d = (54+t*(94+power*48))*k
                    disc(tint(fireColors[s.index],alpha*.85f),half*(.52f+power*.32f)*k,
                        s.x*d,s.y*d-power*t*35*k)
                }
                Skin.Frost -> {
                    val scale = if (preview) .3f else 1f
                    val d = (46+t*(91+power*50))*scale
                    val sway = sin(t*2*PI.toFloat()*s.frequency+s.angle)*(5+power*s.sway*1.6f)*scale
                    translate(half+s.x*d-s.y*sway,half+s.y*d+s.x*sway-power*t*20*s.rise*scale)
                    rotate(t*360*s.spin)
                    val flake = (.7f+power*.55f)*if (preview) .65f else 1f
                    scale(flake,flake)
                    box(tint(iceColors[s.index],alpha*.9f),-half,-half,s.size,s.size,s.size*.2f)
                    if (!preview && s.size >= 5) {
                        paint.color = tint(iceColors[s.index],alpha)
                        paint.strokeWidth = 1f
                        repeat(3) {
                            drawLine(-s.size,0f,s.size,0f,paint)
                            rotate(60f)
                        }
                    }
                }
                else -> Unit
            }
            restore()
        }
    }

    private fun tint(color: Int, opacity: Float) =
        (color and 0xffffff) or ((opacity*255).roundToInt() shl 24)
}
