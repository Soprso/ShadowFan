package com.shadowstudiolabs.shadowfan

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.*

@Composable
fun BreezePreview(modifier: Modifier, effect: Breeze, motion: Motion, dark: Boolean) {
    val art = remember(effect,dark) { BreezeArt(effect,dark,true) }
    Canvas(modifier) {
        val canvas = drawContext.canvas.nativeCanvas
        val k = min(size.width/340f,size.height/232f)
        canvas.save()
        canvas.translate(center.x,center.y)
        canvas.scale(k,k)
        art.draw(canvas,motion.drift,.85f)
        canvas.restore()
    }
}

// Normalised phase is integrated from the same velocity as the rotor. Each path
// closes over a whole cycle, with the endpoints fading instead of popping.
internal class BreezeArt(private val effect: Breeze, private val dark: Boolean,
                         private val preview: Boolean = false) {
    private class Seed(i: Int) {
        val offset = i * .618034f % 1f
        val side = if (i%2 == 0) -1f else 1f
        val depth = .55f + (i*.371f % 1f)*.65f
        val lane = i*.719f % 1f
        val spin = side * (1 + i%3)
        val cycles = if (i%4 == 0) 2 else 1
    }

    private val seeds = Array(if (preview) 12 else 24) { Seed(it) }
    private val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val wave = Path()
    private val crystal = Path().apply {
        repeat(6) {
            val a = it*PI/3
            val x = cos(a).toFloat()
            val y = sin(a).toFloat()
            moveTo(0f,0f); lineTo(7*x,7*y)
            moveTo(6*x-2*y,6*y+2*x); lineTo(4*x,4*y); lineTo(6*x+2*y,6*y-2*x)
        }
    }
    private val petal = Path().apply {
        moveTo(0f,9f)
        cubicTo(-8f,4f,-9f,-6f,-2f,-9f)
        lineTo(0f,-6.5f); lineTo(2f,-9f)
        cubicTo(10f,-6f,7f,5f,0f,9f)
    }
    private val pink = LinearGradient(-5f,-7f,4f,9f,
        intArrayOf(0xffffe6ee.toInt(),0xffff9dbd.toInt(),0xffcc457b.toInt()),null,Shader.TileMode.CLAMP)
    private val halo = RadialGradient(0f,0f,18f,
        intArrayOf(0xffffe688.toInt(),if (effect==Breeze.Ember) 0xaaff6622.toInt() else 0x88ffbd22.toInt(),
            0x00ff9f22),null,Shader.TileMode.CLAMP)
    private val air = if (dark) 0xffb8eced.toInt() else 0xff468eaa.toInt()
    private val ice = if (dark) Color.WHITE else 0xff438cbd.toInt()
    private val strands = Array(3) { i ->
        val c = if (effect != Breeze.Aurora) air else when (i) {
            0 -> 0xff00cbe5.toInt()
            1 -> 0xff9967ff.toInt()
            else -> 0xff19d693.toInt()
        }
        val end = c and 0xffffff
        LinearGradient(-205f,0f,205f,0f,intArrayOf(end,c,c,c,end),null,Shader.TileMode.CLAMP)
    }

    private fun brush(c: Int, opacity: Float, width: Float = 0f, shader: Shader? = null): Paint =
        ink.apply {
            this.shader = shader
            color = c
            alpha = (opacity*255).roundToInt().coerceIn(0,255)
            style = if (width > 0f) Paint.Style.STROKE else Paint.Style.FILL
            strokeWidth = width
        }

    fun draw(canvas: Canvas, phase: Float, power: Float) = with(canvas) {
        val strength = sqrt(power)
        val pulse = sin(phase*2f*PI.toFloat())
        if (effect == Breeze.None) {
            // A still-air emblem only in the gallery. None has no home renderer.
            drawCircle(0f,0f,48f+pulse*4,brush(air,.24f,3f))
            drawCircle(0f,0f,34f,brush(air,.65f,4f))
            drawLine(-14f,0f,14f,0f,brush(air,.8f,4f))
        } else {
            if (effect == Breeze.Aurora || effect == Breeze.Gentle) ribbons(phase,strength)
            if (effect != Breeze.Aurora) {
                for (s in seeds) {
                    val t = (phase*s.cycles + s.offset)%1f
                    val a = 2f*PI.toFloat()*t
                    val opacity = strength * sin(PI.toFloat()*t)
                    val sway = sin(a+s.spin)
                    val rise = effect == Breeze.Ember || effect == Breeze.Firefly
                    val progress = if (rise) 1-t else t
                    val y = if (preview) -110+220*progress else -122+319*progress
                    val x = if (preview) -135+270*s.lane else s.side*(120+46*s.lane)
                    save()
                    translate(x+sway*(10+power*10),y)
                    val k = s.depth * if (preview) 1.55f else 1f
                    scale(k,k)
                    when (effect) {
                        Breeze.Gentle -> {
                            drawCircle(0f,0f,1.9f,brush(air,opacity*.66f))
                            drawLine(-11f,2f,-3f,.5f,brush(air,opacity*.4f,1.1f))
                        }
                        Breeze.Firefly -> {
                            val light = opacity*(.72f+.28f*sin(3*a+s.spin))
                            translate(sin(2*a)*5,cos(a*3)*9)
                            drawCircle(0f,0f,18f,brush(Color.WHITE,light,shader=halo))
                            drawCircle(0f,0f,3.1f,brush(0xffffae21.toInt(),light))
                            drawCircle(0f,0f,1.7f,brush(0xfffffac6.toInt(),light))
                        }
                        Breeze.Petal -> {
                            rotate(360*t*s.spin+25*sway)
                            scale(.23f+.77f*abs(cos(a+s.spin)),1f)
                            drawPath(petal,brush(Color.WHITE,opacity,shader=pink))
                            drawPath(petal,brush(0xffb74878.toInt(),opacity*.5f,.65f))
                            drawLine(0f,7f,0f,-3f,brush(Color.WHITE,opacity*.7f,.85f))
                        }
                        Breeze.Snow -> {
                            rotate(t*360*s.spin)
                            drawPath(crystal,brush(ice,opacity,1.35f))
                            drawCircle(0f,0f,1.5f,brush(Color.WHITE,opacity))
                        }
                        Breeze.Ember -> {
                            rotate(18f*cos(a+s.spin))
                            drawCircle(0f,0f,18f,brush(Color.WHITE,opacity*.72f,shader=halo))
                            repeat(5) { i ->
                                drawLine(0f,i*3f,0f,i*3f+3,brush(0xffff7627.toInt(),opacity*(5-i)*.13f,2f))
                            }
                            drawOval(-2f,-3.6f,2f,3.6f,brush(0xffff8b25.toInt(),opacity))
                            drawCircle(0f,-1f,1.5f,brush(0xffffe58c.toInt(),opacity))
                        }
                        else -> Unit
                    }
                    restore()
                }
            }
        }
    }

    private fun Canvas.ribbons(phase: Float, strength: Float) {
        val aurora = effect == Breeze.Aurora
        repeat(3) { i ->
            val a = phase*2*PI.toFloat()+i*1.42f
            val y = (if (preview) 0f else 35f)+(i-1)*44f
            val height = (if (preview) 35f else 58f)*sin(a)
            val bend = (if (preview) 66f else 115f)*cos(a)
            wave.rewind()
            wave.moveTo(-205f,y+height)
            wave.cubicTo(-135f,y-bend,-52f,y+height,0f,y)
            wave.cubicTo(75f,y-height,124f,y+bend,205f,y-height)
            val strengthScale = strength*(if (dark) 1f else .85f)
            if (aurora) {
                repeat(12) { layer ->
                    drawPath(wave,brush(Color.WHITE,strengthScale*.039f,5f+layer*4,strands[i]))
                }
            } else {
                drawPath(wave,brush(Color.WHITE,strengthScale*.14f,9f,strands[i]))
                drawPath(wave,brush(Color.WHITE,strengthScale*.58f,1.8f,strands[i]))
                save()
                translate(0f,9f+4*sin(a))
                drawPath(wave,brush(Color.WHITE,strengthScale*.35f,1.25f,strands[i]))
                restore()
            }
        }
    }
}
