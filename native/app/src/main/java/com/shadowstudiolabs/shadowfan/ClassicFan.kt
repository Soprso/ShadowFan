package com.shadowstudiolabs.shadowfan

import android.graphics.*
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils.blendARGB

/** Local coordinates are centred on the spindle, as in the other skin renderer. */
internal class ClassicFan(settings: Settings) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val accent = settings.palette.blade.toArgb()
    private val enamel = settings.palette.hub.toArgb()
    private val porcelain = settings.palette.air.toArgb()
    private val steel = blendARGB(0xffaab6bd.toInt(),accent,.23f)
    private val graphite = blendARGB(0xff243138.toInt(),enamel,.18f)
    private val satin = blendARGB(steel,Color.WHITE,.7f)
    private val white = Color.WHITE
    private val clamp = Shader.TileMode.CLAMP
    private val alloy = SweepGradient(0f,0f,intArrayOf(
        steel,white,steel,graphite,satin,steel,white,steel,graphite,satin,white,steel),null)
    private val shell = LinearGradient(-36f,-122f,45f,124f,
        intArrayOf(white,porcelain,steel,satin,enamel),null,clamp)
    private val well = RadialGradient(-12f,-16f,126f,intArrayOf(porcelain,satin,steel,graphite),null,clamp)
    private val rotor = LinearGradient(-46f,-80f,44f,-30f,
        intArrayOf(porcelain,accent,accent,enamel,blendARGB(enamel,graphite,.42f)),null,clamp)
    private val glint = LinearGradient(-25f,-95f,12f,-23f,0xbaffffff.toInt(),0x00ffffff,clamp)
    private val wire = LinearGradient(0f,-104f,0f,104f,
        intArrayOf(white,steel,satin,steel,graphite),null,clamp)
    private val motor = RadialGradient(-8f,-10f,32f,porcelain,enamel,clamp)
    private val stem = LinearGradient(-20f,0f,20f,0f,
        intArrayOf(graphite,steel,white,satin,steel,graphite),null,clamp)
    private val base = LinearGradient(0f,172f,0f,210f,
        intArrayOf(satin,porcelain,accent,enamel,graphite),null,clamp)
    private val deck = LinearGradient(-88f,0f,88f,0f,
        intArrayOf(steel,satin,white,porcelain,steel),null,clamp)
    private val shadow = RadialGradient(0f,0f,117f,if (settings.dark) 0x77000000 else 0x4412252a,0,clamp)
    private val blade = Path().apply {
        moveTo(-13f,-9f)
        cubicTo(-9f,-38f,-67f,-63f,-29f,-91f)
        cubicTo(-4f,-108f,57f,-89f,69f,-63f)
        cubicTo(81f,-36f,32f,-49f,11f,-7f)
        close()
    }
    private val reflection = Path().apply {
        moveTo(-16f,-41f)
        cubicTo(-65f,-113f,22f,-99f,52f,-72f)
        cubicTo(5f,-93f,-36f,-89f,-16f,-41f)
    }
    private val neck = Path().apply {
        moveTo(-24f,111f)
        cubicTo(-14f,142f,-21f,167f,-36f,183f)
        quadTo(0f,194f,36f,183f)
        cubicTo(21f,167f,14f,142f,24f,111f)
        close()
    }

    private fun fill(c: Int) = paint.apply {
        shader = null
        color = c
        style = Paint.Style.FILL
    }
    private fun metal(s: Shader) = fill(white).apply { shader = s }
    private fun line(p: Paint, width: Float) = p.apply {
        style = Paint.Style.STROKE
        strokeWidth = width
    }

    fun draw(canvas: Canvas, angle: Float) = with(canvas) {
        save()
        translate(0f,209f)
        scale(1f,.15f)
        drawCircle(0f,0f,117f,metal(shadow))
        restore()
        drawRoundRect(-86f,192f,86f,210f,10f,10f,fill(graphite))
        drawRoundRect(-91f,173f,91f,206f,17f,17f,metal(base))
        drawRoundRect(-85f,170f,85f,193f,14f,14f,metal(deck))
        drawOval(-40f,175f,40f,190f,fill(0x44000000))
        drawPath(neck,metal(stem))
        drawPath(neck,line(fill(0x55344348),1f))
        drawRoundRect(-23f,125f,23f,140f,5f,5f,metal(base))
        drawRoundRect(-23f,135f,23f,139f,2f,2f,fill(enamel))
        drawRoundRect(-18f,197f,18f,199f,1f,1f,fill(porcelain))

        drawCircle(0f,4f,124f,fill(graphite))
        drawCircle(0f,0f,125f,metal(alloy))
        drawCircle(0f,0f,122f,metal(shell))
        drawCircle(0f,0f,117f,line(fill(white),1.2f))
        drawCircle(0f,0f,114f,fill(enamel))
        drawCircle(0f,0f,111f,metal(alloy))
        drawCircle(0f,0f,107f,fill(graphite))
        drawCircle(0f,0f,104f,metal(well))
        save()
        rotate(angle)
        repeat(3) {
            save()
            translate(1f,3f)
            drawPath(blade,fill(0x40203239))
            restore()
            drawPath(blade,metal(rotor))
            drawPath(blade,line(fill(0x99ffffff.toInt()),1.3f))
            drawPath(reflection,metal(glint))
            rotate(120f)
        }
        restore()
        save()
        repeat(20) {
            drawLine(0f,-25f,0f,-106f,line(fill(0x80324047.toInt()),2.3f))
            drawLine(-.3f,-25f,-.3f,-106f,line(metal(wire),1.25f))
            rotate(18f)
        }
        restore()
        repeat(4) {
            val radius = 44f + it*19f
            drawCircle(0f,0f,radius,line(fill(0x80324047.toInt()),2.3f))
            drawCircle(0f,-.35f,radius,line(metal(wire),1.3f))
        }
        drawCircle(0f,2f,30f,fill(0x66213137))
        drawCircle(0f,0f,29f,metal(alloy))
        drawCircle(0f,0f,25f,fill(graphite))
        drawCircle(0f,0f,23f,metal(motor))
        drawCircle(0f,0f,18f,line(fill(porcelain),1f))
        drawCircle(0f,0f,12f,metal(alloy))
        drawCircle(0f,0f,9f,fill(enamel))
        drawCircle(-1f,-1f,6f,fill(accent))
        drawCircle(-3f,-3f,2f,fill(porcelain))
    }
}
