package com.shadowstudiolabs.shadowfan

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import kotlin.math.*

@Composable
fun FanArt(modifier: Modifier, settings: Settings, motion: Motion, preview: Boolean = false) {
    val art = remember(settings, preview) { Artwork(settings, preview) }
    Canvas(modifier) {
        val scale = size.width / if (preview) 80f else 292f
        val canvas = drawContext.canvas.nativeCanvas
        canvas.save()
        canvas.scale(scale, scale)
        art.draw(canvas, motion.rotation, motion.phase, motion.velocity / 3100f)
        canvas.restore()
    }
}

private val fireColors = intArrayOf(0xffffc45e.toInt(), 0xffff9a3d.toInt(), 0xffe85d2a.toInt(), 0xffffe0a0.toInt())
private val iceColors = intArrayOf(-1, 0xffe4f7ff.toInt(), 0xffc9eeff.toInt(), 0xffabe3ff.toInt())

private fun Int.shade(factor: Float): Int {
    fun mix(c: Int) = (c + ((if (factor < 0) 0 else 255) - c) * abs(factor)).roundToInt()
    return Color.rgb(mix(Color.red(this)), mix(Color.green(this)), mix(Color.blue(this)))
}

// Original 292 x 362 artboard. All rotating geometry is local to the motor axis.
private class Artwork(settings: Settings, val preview: Boolean) {
    private val skin = settings.skin
    private val p = settings.palette
    private val blade = p.blade.toArgb()
    private val hub = p.hub.toArgb()
    private val rim = p.rim.toArgb()
    private val aura = if (settings.dark) 0xff1b332b.toInt() else 0xffddf3ea.toInt()
    private val shadow = if (settings.dark) 0x52000000 else 0x24254c42
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val leaf = Path().apply {
        addRoundRect(-38f, -97f, 38f, 21f, floatArrayOf(56f,56f,18f,18f,58f,58f,18f,18f), Path.Direction.CW)
    }
    private val tip = Path().apply {
        moveTo(-18f,-74.5f); lineTo(18f,-74.5f); lineTo(0f,-62.5f); close()
    }

    private fun Canvas.box(c: Int, x: Float, y: Float, w: Float, h: Float, r: Float = 0f) {
        paint.color = c
        drawRoundRect(x, y, x+w, y+h, r, r, paint)
    }

    private fun Canvas.disc(c: Int, r: Float, x: Float = 0f, y: Float = 0f) {
        paint.color = c
        drawCircle(x, y, r, paint)
    }

    private fun Canvas.ring(c: Int, diameter: Float, width: Float) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = width
        disc(c, (diameter-width)/2)
        paint.style = Paint.Style.FILL
    }

    private inline fun Canvas.around(angle: Float, block: Canvas.() -> Unit) {
        save()
        rotate(angle)
        block()
        restore()
    }

    private fun elevation(radius: Float, offset: Float) {
        if (!preview && android.os.Build.VERSION.SDK_INT >= 28)
            paint.setShadowLayer(radius, 0f, offset, 0x32000000)
    }

    fun draw(canvas: Canvas, angle: Float, phase: Float, power: Float) = with(canvas) {
        if (!preview) {
            val half = if (skin == Skin.Frost) 109.25f else 97.75f
            box(shadow, 146-half, 340f, half*2, 22f, 11f)
            translate(146f, if (skin == Skin.Classic) 143f else 123f)
        } else {
            translate(40f, if (skin == Skin.Frost) 30.5f else 40f)
        }
        when (skin) {
            Skin.Classic -> if (preview) miniClassic() else classic(angle)
            Skin.Furnace -> furnace(angle)
            Skin.Frost -> {
                save()
                if (preview) scale(58f/246,58f/246)
                frost(angle)
                restore()
            }
        }
        if (power > 0 && (!preview || skin == Skin.Frost)) particles(phase, power)
    }

    private fun Canvas.classic(angle: Float) {
        disc(aura, 138f, 0f, 3f)
        box(p.stem.toArgb(), -16f,124f,32f,53f,8f)
        elevation(6f,3f)
        box(p.base.toArgb(),-80f,176f,160f,40f,20f)
        paint.clearShadowLayer()
        box(0x6effffff,-45f,184f,90f,9f,4.5f)
        elevation(15f,9f)
        disc(rim,126f)
        paint.clearShadowLayer()
        disc(p.air.toArgb(),108f)
        repeat(3) {
            around(angle + it*120f) {
                rotate(22f,0f,-38f)
                paint.color = blade
                drawPath(leaf,paint)
            }
        }
        elevation(5f,3f)
        disc(hub,24f)
        paint.clearShadowLayer()
        disc(p.air.toArgb(),9f)
    }

    private fun Canvas.miniClassic() {
        disc(rim,40f)
        disc(p.air.toArgb(),36f)
        repeat(3) { around(it*120f) { box(blade,-7f,-18.5f,14f,37f,7f) } }
        disc(hub,11.5f)
        disc(p.air.toArgb(),5f)
    }

    private fun Canvas.furnace(angle: Float) {
        val half = if (preview) 40f else 123f
        val border = if (preview) 3f else 10f
        val radius = if (preview) 9f else 28f
        fun frame(inset: Float, color: Int, round: Float) {
            val h = half-inset
            box(color,-h,-h,h*2,h*2,round)
        }
        elevation(14f,8f)
        frame(0f,blade.shade(-.42f),radius)
        paint.clearShadowLayer()
        frame(border,hub.shade(-.58f),radius-border)
        frame(border*2,rim,radius-border)
        val stroke = if (preview) 1f else 2f
        frame(border*2+stroke,hub.shade(-.58f),radius-border-stroke)
        repeat(4) {
            around(angle+it*90f) {
                if (preview) box(blade,-9f,-27.5f,18f,31f,4f)
                else box(blade,-29.5f,-89.5f,59f,99f,14f)
            }
        }
        val bar = if (preview) 2f else 5f
        val reach = half-2*border
        val quarter = if (preview) 17f else 55f
        repeat(2) { axis ->
            around(axis*90f) {
                repeat(2) {
                    val x = (if (it == 0) -quarter else quarter) - floor(bar/2)
                    box(blade.shade(-.22f),x,-reach,bar,reach*2)
                }
            }
        }
        elevation(4f,2f)
        disc(hub.shade(-.18f),if (preview) 10f else 30f)
        paint.clearShadowLayer()
        disc(rim,if (preview) 5.5f else 17f)
        disc(hub.shade(-.42f),if (preview) 3.5f else 14f)
        disc(hub,if (preview) 2.5f else 8f)
        if (!preview) {
            box(hub.shade(-.3f),-17f,121f,34f,50f,7f)
            elevation(5f,3f)
            box(blade.shade(-.32f),-86f,170f,172f,34f,17f)
            paint.clearShadowLayer()
            box(blade.shade(.32f),-48f,177f,96f,7f,3.5f)
        }
    }

    private fun Canvas.frost(angle: Float) {
        val grille = blade.shade(-.56f)
        val edge = blade.shade(.3f)
        val light = blade.shade(.52f)
        val ice = blade.shade(.6f)
        if (!preview) disc((blade.shade(.88f) and 0xffffff) or 0x80000000.toInt(),135.5f)
        elevation(13f,7f)
        disc(edge,123f)
        paint.clearShadowLayer()
        disc(blade.shade(.78f),118f)
        disc(blade.shade(.55f),101f)
        ring(ice,207f,3f)
        repeat(5) {
            around(angle+it*72f) {
                paint.color = ice
                drawPath(tip,paint)
                box(blade.shade(-.24f),-18f,-62.5f,36f,52f,18f)
                box(blade,-16f,-60.5f,32f,48f,16f)
                box(blade,-10f,-11.5f,20f,25f,10f)
                box(light,-1.5f,-59.5f,3f,46f,1.5f)
            }
        }
        ring(grille,187f,if (preview) 8.5f else 7f)
        val spoke = if (preview) 8.5f else 4f
        repeat(4) { around(it*45f) { box(grille,-spoke/2,-98.5f,spoke,197f) } }
        ring(grille,133f,if (preview) 4.25f else 3f)
        ring(grille,81f,if (preview) 4.25f else 2f)
        elevation(4f,2f)
        disc(hub.shade(-.28f),28.5f)
        paint.clearShadowLayer()
        disc(rim,20f)
        disc(hub.shade(-.52f),16f)
        disc(hub,14.5f)
        disc(light,4.5f)
        repeat(3) {
            val x = (it-1)*39.36f
            disc(edge,7f,x,84f)
            disc(blade.shade(.7f),3f,x,84f)
        }
        box(blade.shade(-.5f),-32f,122f,64f,44f,14f)
        box(blade.shade(-.5f),-32f,122f,64f,20f)
        box(blade.shade(-.44f),-88.5f,166f,177f,39f,19.5f)
        box(light,-49.5f,172f,99f,11f,5.5f)
    }

    private fun Canvas.particles(phase: Float, power: Float) {
        val specs = when (skin) {
            Skin.Classic -> air
            Skin.Furnace -> embers
            Skin.Frost -> if (preview) previewSnow else snow
        }
        for (s in specs) {
            val t = (phase+s.offset)%1f
            val alpha = power*sin(PI.toFloat()*t)
            val half = s.size/2
            save()
            when (skin) {
                Skin.Classic -> {
                    val d = 32+t*(78+power*72)
                    translate(s.x*d+half-14,s.y*d+s.index/2f-2)
                    rotate(s.angle)
                    scale(.72f+power*.48f,1f)
                    box(tint(p.air.toArgb(),alpha*.52f),-half,-s.index/2f,s.size,s.index.toFloat(),3f)
                }
                Skin.Furnace -> {
                    val d = 30+t*(64+power*62)
                    disc(tint(fireColors[s.index],alpha*.85f),half*(.75f+power*.5f),
                        half+s.x*d,half+s.y*d-power*t*30)
                }
                Skin.Frost -> {
                    val scale = if (preview) .3f else 1f
                    val d = (26+t*(58+power*60))*scale
                    val sway = sin(t*2*PI.toFloat()*s.frequency+s.angle)*(5+power*s.sway*1.6f)*scale
                    translate(half+s.x*d-s.y*sway,half+s.y*d+s.x*sway-power*t*20*s.rise*scale)
                    rotate(t*360*s.spin)
                    scale(.7f+power*.55f,.7f+power*.55f)
                    box(tint(iceColors[s.index],alpha*.9f),-half,-half,s.size,s.size,s.size*.2f)
                }
            }
            restore()
        }
    }

    private fun tint(color: Int, opacity: Float) =
        (color and 0xffffff) or ((opacity*255).roundToInt() shl 24)
}
