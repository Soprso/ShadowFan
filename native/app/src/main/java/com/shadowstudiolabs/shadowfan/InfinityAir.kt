package com.shadowstudiolabs.shadowfan

import android.graphics.*
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt

/** The opening is negative space, not a disc painted in the background colour. */
internal class InfinityAir(settings: Settings, preview: Boolean) : SignatureFan(settings,preview) {
    private val slate = color(0x42515d)
    private val pewter = color(0x98a6b1)
    private val satin = color(0xe6ebef)
    private val tint = mix(accent,white,.52f)
    private val graphite = mix(slate,deep,.24f)
    private val signal = mix(accent,color(0x9feeff),.38f)
    private val air = if (dark) mix(signal,white,.45f) else mix(deep,color(0x377a95),.46f)
    private val edge = across(104f,graphite,pewter,white,slate,pewter,satin,graphite)
    private val ceramic = LinearGradient(-86f,-121f,80f,119f,
        intArrayOf(tint,satin,white,mix(accent,satin,.65f),pewter,satin,tint),
        floatArrayOf(0f,.12f,.3f,.54f,.81f,.91f,1f),Shader.TileMode.CLAMP)
    private val chamfer = turned(slate,white,accent,pewter,white,graphite,satin,accent,white,slate)
    private val throat = vertical(-111f,110f,graphite,deep,pewter,slate,tint)
    private val inset = vertical(-128f,126f,white,pearl,accent,slate)
    private val wall = across(55f,graphite,pewter,satin,white,tint,pewter,graphite)
    private val deck = across(76f,slate,pewter,satin,white,accent,graphite)
    private val shadow = vertical(117f,152f,fade(slate,202),fade(slate,0))
    private val stream = LinearGradient(-154f,0f,154f,0f,
        intArrayOf(fade(air,0),air,fade(air,118),air,fade(air,0)),null,Shader.TileMode.CLAMP)
    private val halo = radial(200f,fade(accent,0),fade(accent,0),fade(signal,if (dark) 49 else 57),fade(signal,0))
    private val holes = Path().apply {
        repeat(6) { row ->
            repeat(33) { col ->
                val x = (col-16)*2.83f+if (row%2==0) 0f else 1.4f
                addCircle(x,154f+row*3f,.84f,Path.Direction.CW)
            }
        }
    }

    // All lips follow one continuous racetrack. Retain an unobstructed 144 x 196 aperture.
    private fun loop(radius: Float) = Path().apply {
        addRoundRect(-radius,-radius-26f,radius,radius+26f,radius,radius,Path.Direction.CW)
    }
    private fun shell(outer: Float,inner: Float) = loop(outer).apply {
        fillType = Path.FillType.EVEN_ODD
        addPath(loop(inner))
    }

    private val back = shell(104f,72f)
    private val face = shell(101f,84f)
    private val crown = loop(99f)
    private val bevel = loop(85f)
    private val vent = shell(84f,72f)
    private val slit = loop(80f)
    private val light = loop(79f)
    private val lip = loop(72.75f)
    private val wave = Path()

    override fun draw(canvas: Canvas,angle: Float,power: Float,phase: Float,drift: Float) {
        with(canvas) {
            val flow = sqrt(power)
            val strength = (flow*(.91f+.09f*sin(2f*PI.toFloat()*drift)))
            disc(200f,material(halo,opacity=102+(150*strength).toInt()))
            pedestal(strength)
            save()
            translate(0f,3f)
            drawPath(back,solid(graphite))
            restore()
            drawPath(back,material(edge))
            drawPath(face,material(ceramic))
            drawPath(crown,material(inset,1.35f))
            drawPath(bevel,material(chamfer,3.6f))
            drawPath(vent,material(throat))
            drawPath(slit,solid(color(0x273743),4.5f))
            drawPath(light,solid(fade(signal,98+(150*strength).toInt()),2.5f))
            drawPath(lip,material(inset,1.4f))
            if (power > 0f) {
                drawPath(light,solid(fade(signal,(58*strength).toInt()),10f))
                drawPath(light,solid(fade(white,(176*strength).toInt()),1.1f))
                airflow(phase,flow)
            }
        }
    }

    private fun Canvas.airflow(phase: Float,flow: Float) {
        // Expanding pressure fronts leave the slot, then dissolve toward the viewer.
        val fronts = if (preview) 2 else 3
        repeat(fronts) { i ->
            val t = (phase+i.toFloat()/fronts)%1f
            val opacity = flow*sin(PI.toFloat()*t)
            save()
            translate(0f,12f*t)
            scale(.67f+t*.67f,.67f+t*.53f)
            drawPath(light,solid(fade(air,(83*opacity).toInt()),1.6f))
            drawPath(light,solid(fade(signal,(32*opacity).toInt()),7f))
            restore()
        }

        // Staggered tapered streamlines arc through the opening and curl past
        // the side walls. Phase advances with velocity, not the display refresh.
        val lanes = if (preview) 6 else 10
        repeat(lanes) { i ->
            val t = (phase*2f+i*.618034f)%1f
            val side = if (i%2==0) -1f else 1f
            val y = (i.toFloat()/(lanes-1)-.5f)*116f
            val arc = sin(2f*PI.toFloat()*(phase+i*.21f))*9f
            val start = 8f+t*88f
            val end = start+42f+flow*32f
            val lift = (y*.58f-12f)*t
            val opacity = flow*sin(t*PI.toFloat())
            save()
            scale(side,1f)
            wave.rewind()
            wave.moveTo(start,y+lift+arc)
            wave.cubicTo(start+22f,y+lift+arc-9f,end-25f,y+lift*1.6f-9f,end,y+lift*1.7f)
            wave.cubicTo(end-25f,y+lift*1.6f-3f,start+22f,y+lift+arc-5f,start,y+lift+arc)
            wave.close()
            drawPath(wave,material(stream,opacity=(191*opacity).toInt()))
            translate(0f,6f)
            drawPath(wave,material(stream,opacity=(65*opacity).toInt()))
            restore()
        }
    }

    private fun Canvas.pedestal(strength: Float) {
        floorShadow()
        band(71f,197f,14f,7f,solid(slate))
        band(76f,190f,17f,8f,material(deck))
        drawOval(-75f,184f,75f,200f,material(ceramic))
        drawOval(-56f,185f,56f,196f,solid(graphite))
        band(54f,112f,82f,12f,material(wall))
        band(54f,118f,34f,8f,material(shadow))
        band(54f,144f,1.2f,.6f,solid(fade(slate,113)))
        drawPath(holes,solid(fade(graphite,176)))
        band(15f,178f,5f,2.5f,solid(slate))
        band(12f,179f,3f,1.5f,solid(fade(signal,80+(170*strength).toInt())))
    }
}
