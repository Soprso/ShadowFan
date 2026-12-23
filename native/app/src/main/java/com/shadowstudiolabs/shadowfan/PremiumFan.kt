package com.shadowstudiolabs.shadowfan

import android.graphics.*
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils
import kotlin.math.PI
import kotlin.math.sin

// Cached paths and material shaders are shared by the stationary and moving passes.
internal class PremiumFan(settings: Settings, private val preview: Boolean) {
    private val frost = settings.skin == Skin.Frost
    private val ink = Paint(Paint.ANTI_ALIAS_FLAG)
    private val accent = settings.palette.blade.toArgb()
    private val glow = if (frost) 0xff9be7ff.toInt() else 0xffff9a39.toInt()
    private val tint = if (frost) 0xffe8faff.toInt() else 0xffffcb90.toInt()
    private val dark = if (frost) 0xff153248.toInt() else 0xff211c1b.toInt()
    private val steel = mix(accent, if (frost) 0xffcedbe8.toInt() else 0xff484348.toInt(), .68f)
    private val edge = mix(steel,dark,.66f)
    private val white = Color.WHITE
    private fun mix(a: Int,b: Int,t: Float) = ColorUtils.blendARGB(a,b,t)
    private fun alpha(c: Int,a: Int) = ColorUtils.setAlphaComponent(c,a)
    private fun horizontal(radius: Float,vararg colors: Int) =
        LinearGradient(-radius,0f,radius,0f,colors,null,Shader.TileMode.CLAMP)
    private fun vertical(top: Float,bottom: Float,vararg colors: Int) =
        LinearGradient(0f,top,0f,bottom,colors,null,Shader.TileMode.CLAMP)
    private fun radial(r: Float,vararg colors: Int) =
        RadialGradient(0f,0f,r,colors,null,Shader.TileMode.CLAMP)

    private val aura = radial(221f,alpha(glow,if (settings.dark) 108 else 126),
        alpha(glow,if (settings.dark) 65 else 86),alpha(glow,0))
    private val haze = radial(66f,alpha(if (frost) white else glow,90),alpha(glow,0))
    private val footShadow = radial(113f,alpha(Color.BLACK,if (settings.dark) 140 else 62),0)
    private val bright = mix(steel,white,if (frost) .88f else .48f)
    private val metal = SweepGradient(0f,0f,intArrayOf(steel,bright,edge,steel,bright,steel,
        edge,bright,steel,edge,bright,steel),null)
    private val enamel = vertical(-124f,124f,bright,steel,mix(accent,edge,.55f),edge)
    private val vent = radial(108f,edge,mix(accent,dark,if (frost) .42f else .8f),dark)
    private val inside = radial(106f,0,0,alpha(glow,12),alpha(glow,88))
    private val glass = LinearGradient(-33f,-80f,36f,-38f,
        if (frost) intArrayOf(tint,alpha(mix(accent,white,.36f),240),alpha(accent,200),
            alpha(mix(accent,edge,.36f),231),tint)
        else intArrayOf(mix(accent,tint,.5f),accent,mix(accent,edge,.42f),edge,glow),
        null,Shader.TileMode.CLAMP)
    private val shine = vertical(-100f,-15f,alpha(white,183),alpha(white,12))
    private val grille = vertical(-104f,104f,bright,steel,edge,steel)
    private val cap = RadialGradient(-8f,-12f,38f,bright,edge,Shader.TileMode.CLAMP)
    private val neck = horizontal(26f,edge,steel,bright,steel,accent,edge)
    private val plinth = vertical(173f,210f,bright,steel,edge,dark)
    private val baseTop = horizontal(88f,edge,steel,bright,steel,edge)
    private val blade = Path().apply {
        moveTo(-9f,-8f)
        if (frost) {
            cubicTo(-9f,-38f,-53f,-63f,-30f,-88f)
            cubicTo(-18f,-101f,34f,-99f,42f,-81f)
            cubicTo(51f,-64f,11f,-58f,10f,-8f)
        } else {
            cubicTo(-20f,-31f,-64f,-49f,-54f,-73f)
            cubicTo(-47f,-91f,21f,-108f,44f,-81f)
            cubicTo(65f,-55f,9f,-62f,11f,-8f)
        }
        close()
    }
    private val bevel = Path().apply {
        moveTo(8f,-16f)
        cubicTo(7f,-50f,26f,-62f,39f,-78f)
        cubicTo(29f,-53f,14f,-54f,8f,-16f)
        close()
    }
    private val column = Path().apply {
        moveTo(-26f,106f)
        lineTo(26f,106f)
        cubicTo(17f,138f,14f,164f,38f,185f)
        lineTo(-38f,185f)
        cubicTo(-14f,164f,-17f,138f,-26f,106f)
        close()
    }
    private val spoke = Path().apply {
        moveTo(0f,-26f)
        cubicTo(if (frost) 10f else 0f,-49f,if (frost) 11f else 0f,-81f,0f,-104f)
    }

    private fun material(shader: Shader, opacity: Int = 255): Paint = ink.apply {
        style = Paint.Style.FILL
        color = white
        this.shader = shader
        alpha = opacity
    }
    private fun solid(c: Int): Paint = ink.apply {
        style = Paint.Style.FILL
        shader = null
        color = c
    }
    private fun stroke(p: Paint,w: Float): Paint = p.apply {
        style = Paint.Style.STROKE
        strokeWidth = w
    }

    fun draw(canvas: Canvas, angle: Float, power: Float, drift: Float) = with(canvas) {
        drawCircle(0f,0f,221f,material(aura))
        stand()
        housing()
        save()
        rotate(angle)
        val count = if (frost) 5 else 4
        repeat(count) {
            drawPath(blade,material(glass))
            drawPath(blade,stroke(solid(alpha(tint,180)),1.3f))
            drawPath(bevel,material(shine))
            rotate(360f/count)
        }
        restore()
        drawCircle(0f,0f,105f,material(inside))
        guard()
        motor()
        if (power > .001f && !preview) atmosphere(power,drift)
    }

    private fun Canvas.stand() {
        save()
        translate(0f,211f)
        scale(1f,.15f)
        drawCircle(0f,0f,113f,material(footShadow))
        restore()
        drawRoundRect(-84f,194f,84f,211f,10f,10f,solid(dark))
        drawRoundRect(-91f,175f,91f,207f,17f,17f,material(plinth))
        drawRoundRect(-86f,171f,86f,194f,15f,15f,material(baseTop))
        drawOval(-45f,175f,45f,190f,solid(alpha(dark,110)))
        drawPath(column,material(neck))
        drawPath(column,stroke(solid(alpha(edge,120)),1.2f))
        drawRoundRect(-24f,127f,24f,136f,4f,4f,solid(edge))
        drawRoundRect(-23f,129f,23f,131f,1f,1f,solid(glow))
        drawRoundRect(-22f,197f,22f,200f,1.5f,1.5f,solid(glow))
    }

    private fun Canvas.housing() {
        if (frost) {
            drawCircle(0f,3f,124f,solid(edge))
            drawCircle(0f,0f,124f,material(metal))
            drawCircle(0f,0f,122f,stroke(solid(alpha(white,190)),1.4f))
            drawCircle(0f,0f,119f,material(enamel))
            drawCircle(0f,0f,114f,stroke(solid(edge),1f))
            drawCircle(0f,0f,112f,stroke(solid(tint),2f))
        } else {
            drawRoundRect(-123f,-119f,123f,128f,36f,36f,solid(dark))
            drawRoundRect(-123f,-123f,123f,123f,36f,36f,material(metal))
            drawRoundRect(-120f,-120f,120f,120f,33f,33f,material(enamel))
            drawRoundRect(-114f,-114f,114f,114f,28f,28f,stroke(solid(edge),2f))
            save()
            repeat(4) {
                drawCircle(96f,96f,7f,solid(edge))
                drawCircle(96f,96f,5f,solid(steel))
                drawLine(94f,98f,98f,94f,stroke(solid(dark),1.6f))
                drawRoundRect(-26f,-119f,26f,-116f,1.5f,1.5f,solid(glow))
                rotate(90f)
            }
            restore()
        }
        drawCircle(0f,0f,109f,solid(dark))
        drawCircle(0f,0f,107f,solid(glow))
        drawCircle(0f,0f,105f,material(vent))
    }

    private fun Canvas.guard() {
        val n = if (frost) 24 else 12
        val width = if (frost) 1.1f else 2.6f
        save()
        repeat(n) {
            drawPath(spoke,stroke(solid(alpha(dark,145)),width+1))
            drawPath(spoke,stroke(material(grille,210),width))
            rotate(360f/n)
        }
        restore()
        val rings = if (frost) 3 else 5
        repeat(rings) {
            val r = 27f+(it+1)*78f/(rings+1)
            drawCircle(0f,0f,r,stroke(solid(alpha(dark,150)),width+1))
            drawCircle(0f,0f,r,stroke(material(grille,200),width))
        }
        drawCircle(0f,0f,103f,stroke(material(metal),3f))
    }

    private fun Canvas.motor() {
        drawCircle(0f,2f,31f,solid(alpha(dark,200)))
        drawCircle(0f,0f,30f,material(metal))
        drawCircle(0f,0f,26f,solid(dark))
        drawCircle(0f,0f,23.5f,solid(glow))
        drawCircle(0f,0f,22f,material(cap))
        drawCircle(0f,0f,16f,stroke(solid(alpha(white,130)),1f))
        drawCircle(0f,0f,12f,material(metal))
        drawCircle(0f,0f,9f,solid(edge))
        drawCircle(0f,0f,6f,solid(accent))
        drawCircle(-1f,-2f,3f,solid(tint))
    }

    private fun Canvas.atmosphere(power: Float, drift: Float) {
        repeat(7) { i ->
            val t = (drift+i/7f)%1f
            val wave = sin((t*2*PI+i).toFloat())
            save()
            translate((if (i%2==0) 1 else -1)*(83+38*t+wave*20), 62-216*t)
            scale(if (frost) 1.2f else .54f,if (frost) .48f else 1.15f)
            drawCircle(0f,0f,66f,material(haze,(power*220*sin(t*PI)).toInt()))
            restore()
        }
    }
}
