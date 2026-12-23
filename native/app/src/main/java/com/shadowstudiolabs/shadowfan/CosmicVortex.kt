package com.shadowstudiolabs.shadowfan

import android.graphics.*
import kotlin.math.PI
import kotlin.math.sin

internal class CosmicVortex(settings: Settings, preview: Boolean) : SignatureFan(settings,preview) {
    private val night = color(0x080a22)
    private val midnight = color(0x171b48)
    private val indigo = color(0x36327a)
    private val violet = color(0x7851c8)
    private val iris = color(0xb3a2ff)
    private val silver = color(0xe8e5ff)
    private val plasma = mix(accent,iris,.32f)
    private val anodized = mix(deep,indigo,.58f)
    private val aura = radial(211f,fade(indigo,100),fade(violet,if (dark) 110 else 74),fade(iris,0))
    private val metal = turned(indigo,iris,midnight,violet,silver,indigo,midnight,iris,
        violet,midnight,indigo,silver,indigo)
    private val outer = LinearGradient(-78f,-117f,68f,118f,
        intArrayOf(iris,indigo,midnight,anodized,indigo,night),null,Shader.TileMode.CLAMP)
    private val vault = radial(105f,indigo,midnight,night)
    private val galaxy = LinearGradient(-39f,-72f,31f,-36f,
        intArrayOf(midnight,indigo,violet,plasma,anodized,indigo,midnight),
        floatArrayOf(0f,.19f,.39f,.55f,.66f,.87f,1f),Shader.TileMode.CLAMP)
    private val cloud = RadialGradient(-8f,-72f,43f,
        intArrayOf(fade(silver,192),fade(color(0xdb83f7),133),fade(violet,0)),null,Shader.TileMode.CLAMP)
    private val edge = vertical(-98f,-20f,silver,iris,plasma,indigo)
    private val grille = vertical(-104f,104f,iris,indigo,violet,midnight,iris)
    private val bloom = radial(48f,fade(white,197),fade(plasma,120),fade(violet,0))
    private val star = RadialGradient(-3f,-4f,19f,intArrayOf(white,pearl,plasma,violet,midnight),
        null,Shader.TileMode.CLAMP)
    private val column = across(27f,midnight,violet,iris,indigo,midnight,anodized,iris,midnight)
    private val plinth = vertical(176f,212f,iris,indigo,midnight,night,indigo)
    private val foot = across(91f,midnight,indigo,iris,anodized,indigo,midnight)

    private val blade = Path().apply {
        moveTo(-11f,-15f)
        cubicTo(-22f,-39f,-71f,-47f,-57f,-72f)
        cubicTo(-45f,-91f,5f,-105f,25f,-92f)
        cubicTo(45f,-78f,-2f,-62f,11f,-19f)
        close()
    }
    private val filament = Path().apply {
        moveTo(-51f,-74f)
        cubicTo(-43f,-48f,9f,-89f,4f,-45f)
        cubicTo(-5f,-76f,-44f,-43f,-51f,-74f)
    }
    private val glints = Path().apply {
        addCircle(-36f,-73f,1.3f,Path.Direction.CW)
        addCircle(-27f,-78f,.7f,Path.Direction.CW)
        addCircle(-29f,-55f,.75f,Path.Direction.CW)
        addCircle(-17f,-83f,.95f,Path.Direction.CW)
        addCircle(-12f,-52f,.85f,Path.Direction.CW)
        addCircle(13f,-78f,1f,Path.Direction.CW)
    }
    private val wires = array(18) {
        moveTo(0f,-29f)
        cubicTo(18f,-47f,16f,-77f,0f,-104f)
    }
    private val hoops = Path().apply {
        addCircle(0f,0f,56f,Path.Direction.CW)
        addCircle(0f,0f,83f,Path.Direction.CW)
    }
    private val marks = array(72) { moveTo(0f,-114f); lineTo(0f,-116f) }
    private val highlights = array(6) {
        moveTo(-3f,-115f); lineTo(-.7f,-115.7f); lineTo(0f,-119f)
        lineTo(.7f,-115.7f); lineTo(3f,-115f); lineTo(.7f,-114.3f)
        lineTo(0f,-111f); lineTo(-.7f,-114.3f); close()
    }
    private val neck = Path().apply {
        moveTo(-31f,110f)
        cubicTo(-11f,142f,-22f,170f,-46f,184f)
        quadTo(0f,196f,46f,184f)
        cubicTo(22f,170f,11f,142f,31f,110f)
        close()
    }

    override fun draw(canvas: Canvas,angle: Float,power: Float,phase: Float,drift: Float) {
        with(canvas) {
            val energy = (power*(.87f+.13f*sin(drift*2f*PI.toFloat())))
            disc(211f,material(aura,opacity=177+(75*energy).toInt()))
            stand()
            drawCircle(0f,3f,124f,solid(night))
            disc(125f,material(metal))
            disc(122f,material(outer))
            disc(120f,material(metal,1.2f))
            drawPath(marks,solid(fade(iris,152),.85f))
            drawPath(highlights,solid(silver))
            disc(110f,material(metal))
            disc(108f,solid(night))
            disc(105f,solid(plasma))
            disc(103f,material(vault))
            save()
            rotate(angle)
            repeat(6) {
                drawPath(blade,material(galaxy))
                drawPath(blade,material(cloud))
                drawPath(filament,material(edge,opacity=156))
                drawPath(blade,material(edge,1.2f))
                if (!preview) drawPath(glints,solid(fade(silver,210)))
                rotate(60f)
            }
            restore()
            drawPath(wires,solid(fade(night,208),2.5f))
            drawPath(wires,material(grille,1.2f))
            drawPath(hoops,solid(fade(night,190),2.3f))
            drawPath(hoops,material(metal,1.1f))
            disc(101f,material(metal,2.3f))
            disc(32f,solid(night))
            disc(30f,material(metal))
            disc(26f,solid(midnight))
            disc(23f,solid(iris,1f))
            disc(20f,material(metal))
            disc(18f,solid(night))
            disc(15f,material(star))
            disc(48f,material(bloom,opacity=65+(157*energy).toInt()))
            drawCircle(-3f,-4f,3f,solid(white))
        }
    }

    private fun Canvas.stand() {
        floorShadow()
        band(82f,191f,20f,10f,solid(night))
        band(94f,176f,31f,15f,material(plinth))
        drawOval(-92f,169f,92f,193f,material(foot))
        drawOval(-78f,172f,78f,190f,solid(midnight))
        drawOval(-78f,172f,78f,190f,solid(fade(plasma,196),1f))
        drawPath(neck,material(column))
        drawPath(neck,material(metal,1.4f))
        band(9f,129f,46f,9f,solid(midnight))
        band(1.6f,134f,33f,1.6f,solid(plasma))
        drawArc(-89f,181f,89f,200f,10f,160f,false,solid(plasma,1.4f))
    }
}
