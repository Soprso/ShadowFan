package com.shadowstudiolabs.shadowfan

import android.graphics.*

internal class TitaniumStorm(settings: Settings, preview: Boolean) : SignatureFan(settings,preview) {
    private val graphite = color(0x161d24)
    private val black = color(0x080e15)
    private val gunmetal = color(0x394552)
    private val steel = color(0x8999a7)
    private val frost = color(0xe7f1fb)
    private val trim = mix(accent,frost,.24f)
    private val anodized = mix(deep,gunmetal,.55f)
    private val glow = radial(195f,fade(steel,100),fade(color(0x94bfe3),if (dark) 44 else 66),0)
    private val lathe = turned(steel,graphite,gunmetal,steel,white,steel,gunmetal,graphite,
        steel,frost,steel,gunmetal,graphite,steel,frost,steel)
    private val rim = turned(gunmetal,steel,white,steel,gunmetal,anodized,graphite,steel,
        frost,steel,gunmetal,graphite,gunmetal,steel,white,steel,gunmetal)
    private val casing = vertical(-126f,126f,steel,gunmetal,graphite,black,gunmetal)
    private val well = radial(99f,graphite,black,gunmetal,black)
    private val lipShadow = radial(98f,0,0,0,0x06000000,0x25000000,0xc8000000.toInt())
    private val vaneMetal = LinearGradient(-6f,-76f,49f,-42f,
        intArrayOf(graphite,steel,frost,steel,anodized,graphite,black),
        floatArrayOf(0f,.18f,.32f,.51f,.73f,.91f,1f),Shader.TileMode.CLAMP)
    private val leading = LinearGradient(-8f,-34f,49f,-93f,
        intArrayOf(gunmetal,steel,white,steel,gunmetal),null,Shader.TileMode.CLAMP)
    private val trailing = vertical(-85f,-26f,steel,anodized,graphite,black)
    private val wire = vertical(-100f,100f,frost,gunmetal,steel,graphite,steel)
    private val bearing = RadialGradient(-7f,-11f,29f,white,gunmetal,Shader.TileMode.CLAMP)
    private val forkMetal = across(129f,gunmetal,steel,graphite,gunmetal,steel,graphite,steel,gunmetal)
    private val weight = vertical(174f,211f,steel,graphite,gunmetal,graphite,black)
    private val bevel = across(100f,graphite,steel,gunmetal,steel,frost,steel,gunmetal,steel,graphite)

    // Nine 40° sectors. A swept leading edge meets a concentric tip with
    // clearance to the next vane. The folded trailing face sits below the lip.
    private val vane = Path().apply {
        moveTo(-9f,-28f)
        cubicTo(-15f,-56f,3f,-81f,29.36f,-90.35f)
        arcTo(-95f,-95f,95f,95f,-72f,34f,false)
        cubicTo(46f,-64f,21f,-48f,9f,-27f)
        close()
    }
    private val bevelFace = Path().apply {
        moveTo(-9f,-28f)
        cubicTo(-15f,-56f,3f,-81f,29.36f,-90.35f)
        arcTo(-95f,-95f,95f,95f,-72f,7f,false)
        cubicTo(8f,-76f,-7f,-56f,-9f,-28f)
        close()
    }
    private val fold = Path().apply {
        moveTo(6f,-29f)
        cubicTo(16f,-61f,42f,-74f,74.86f,-58.49f)
        cubicTo(46f,-64f,21f,-48f,9f,-27f)
        close()
    }
    private val ridge = Path().apply {
        moveTo(-6f,-35f)
        cubicTo(-3f,-62f,19f,-80f,44f,-83f)
    }
    private val grain = Path().apply {
        repeat(9) { i ->
            val offset = i*1.4f
            moveTo(-4f+offset*.5f,-38f)
            cubicTo(1f+offset,-60f,21f+offset,-78f,43f+offset,-80f+offset*.66f)
        }
    }
    private val grooves = Path().apply {
        repeat(4) { addCircle(0f,0f,120.2f+it*.8f,Path.Direction.CW) }
        repeat(3) { addCircle(0f,0f,22.5f+it*.8f,Path.Direction.CW) }
    }
    private val bars = array(6) {
        moveTo(-2f,-31f); lineTo(-2f,-99f)
        moveTo(2f,-31f); lineTo(2f,-99f)
    }
    private val cage = Path().apply {
        addCircle(0f,0f,56f,Path.Direction.CW)
        addCircle(0f,0f,78f,Path.Direction.CW)
        addCircle(0f,0f,96f,Path.Direction.CW)
    }
    private val fasteners = array(12) { addCircle(0f,-113f,3.8f,Path.Direction.CW) }
    private val sockets = array(12) {
        moveTo(-1.8f,-113f); lineTo(-.9f,-114.6f); lineTo(.9f,-114.6f)
        lineTo(1.8f,-113f); lineTo(.9f,-111.4f); lineTo(-.9f,-111.4f); close()
    }
    private val vents = array(12) {
        repeat(5) {
            val x = (it-2)*6f
            val y = -113f+x*x/226f
            moveTo(x-1.5f,y-2.8f); lineTo(x+1.5f,y+2.8f)
        }
    }
    private val knurl = array(48) { moveTo(0f,-30f); lineTo(0f,-27f) }
    private val bolts = array(6) { addCircle(0f,-19.5f,1.7f,Path.Direction.CW) }
    private val yoke = Path().apply {
        moveTo(-125f,17f); lineTo(-110f,72f)
        quadTo(-107f,86f,-90f,103f)
        lineTo(-37f,155f); quadTo(-30f,161f,-30f,181f)
        lineTo(30f,181f); quadTo(30f,161f,37f,155f)
        lineTo(90f,103f); quadTo(107f,86f,110f,72f); lineTo(125f,17f)
    }

    override fun draw(canvas: Canvas,angle: Float,power: Float,phase: Float,drift: Float) {
        with(canvas) {
            disc(195f,material(glow))
            stand()
            drawCircle(0f,4f,125f,solid(black))
            disc(126f,material(lathe))
            disc(123f,material(casing))
            disc(120f,material(rim))
            disc(119f,solid(graphite))
            disc(118f,material(casing))
            save()
            rotate(15f)
            drawPath(vents,solid(black,2.75f))
            restore()
            drawPath(fasteners,material(lathe))
            drawPath(fasteners,solid(black,.85f))
            drawPath(sockets,solid(black))
            disc(107f,material(lathe))
            disc(105f,solid(black))
            disc(103f,solid(trim))
            disc(101f,material(rim))
            disc(98f,material(well))
            save()
            rotate(angle)
            repeat(9) {
                drawPath(vane,material(vaneMetal))
                drawPath(fold,material(trailing))
                drawPath(bevelFace,material(leading))
                drawPath(vane,solid(black,.95f))
                if (!preview) {
                    drawPath(grain,solid(fade(white,37),.36f))
                    drawPath(ridge,solid(fade(white,141),.8f))
                }
                rotate(40f)
            }
            restore()
            disc(98f,material(lipShadow))
            drawPath(bars,solid(black,2.9f))
            drawPath(bars,material(wire,1.4f))
            drawPath(cage,solid(fade(black,204),2.6f))
            drawPath(cage,material(lathe,1.35f))
            motor()
            if (!preview) drawPath(grooves,solid(fade(white,91),.34f))
        }
    }

    private fun Canvas.motor() {
        drawCircle(0f,2f,35f,solid(fade(black,206)))
        disc(34f,material(lathe))
        disc(31f,solid(graphite))
        drawPath(knurl,material(rim,1.45f))
        disc(25.5f,solid(trim))
        disc(24f,material(lathe))
        disc(22f,solid(gunmetal))
        drawPath(bolts,solid(black))
        disc(16f,solid(black))
        disc(14.5f,material(rim))
        disc(12f,material(bearing))
        disc(9f,solid(fade(graphite,100),.8f))
        disc(5f,solid(anodized))
        disc(3f,solid(trim))
    }

    private fun Canvas.stand() {
        floorShadow()
        drawPath(yoke,solid(black,19f))
        drawPath(yoke,material(forkMetal,16f))
        drawPath(yoke,solid(graphite,8f))
        drawPath(yoke,solid(anodized,3f))
        repeat(2) {
            val x = if (it==0) -124f else 124f
            drawCircle(x,17f,13f,solid(black))
            drawCircle(x,17f,10f,solid(steel))
            drawCircle(x,17f,8f,solid(gunmetal))
            drawCircle(x,17f,5f,solid(trim))
        }
        band(38f,156f,30f,8f,material(bevel))
        band(38f,161f,5f,1f,solid(graphite))
        band(94f,197f,14f,5f,solid(black))
        band(103f,174f,33f,10f,material(weight))
        band(98f,172f,10f,5f,material(bevel))
        band(100f,185f,2f,1f,solid(black))
        band(32f,191f,6f,2f,solid(black))
        band(27f,192.5f,3f,1f,solid(trim))
        repeat(5) {
            val x = 52f+it*7
            drawLine(x,191f,x-3,197f,solid(black,3f))
            drawLine(-x,191f,3-x,197f,solid(black,3f))
        }
    }
}
