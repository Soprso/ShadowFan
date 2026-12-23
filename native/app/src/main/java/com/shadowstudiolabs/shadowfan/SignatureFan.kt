package com.shadowstudiolabs.shadowfan

import android.graphics.*
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils

/** Shared material tools. The origin is the centre of the housing, with the foot at y=211. */
internal abstract class SignatureFan(settings: Settings, protected val preview: Boolean) {
    protected val accent = settings.palette.blade.toArgb()
    protected val deep = settings.palette.hub.toArgb()
    protected val pearl = settings.palette.air.toArgb()
    protected val dark = settings.dark
    protected val white = Color.WHITE
    private val ink = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val contact = radial(117f, if (dark) 0x99000000.toInt() else 0x62203140,0x20000000,0)

    protected fun mix(a: Int,b: Int,t: Float) = ColorUtils.blendARGB(a,b,t)
    protected fun fade(c: Int,a: Int) = ColorUtils.setAlphaComponent(c,a)
    protected fun color(rgb: Int) = rgb or Color.BLACK
    protected fun radial(r: Float,vararg colors: Int) =
        RadialGradient(0f,0f,r,colors,null,Shader.TileMode.CLAMP)
    protected fun vertical(y: Float,end: Float,vararg colors: Int) =
        LinearGradient(0f,y,0f,end,colors,null,Shader.TileMode.CLAMP)
    protected fun across(r: Float,vararg colors: Int) =
        LinearGradient(-r,0f,r,0f,colors,null,Shader.TileMode.CLAMP)
    protected fun turned(vararg colors: Int) = SweepGradient(0f,0f,colors,null)

    protected fun solid(c: Int,width: Float = 0f): Paint {
        ink.shader = null
        ink.color = c
        ink.style = if (width == 0f) Paint.Style.FILL else Paint.Style.STROKE
        ink.strokeWidth = width
        return ink
    }

    protected fun material(s: Shader,width: Float = 0f,opacity: Int = 255): Paint {
        ink.shader = s
        ink.alpha = opacity.coerceIn(0,255)
        ink.style = if (width == 0f) Paint.Style.FILL else Paint.Style.STROKE
        ink.strokeWidth = width
        return ink
    }

    protected fun Canvas.disc(radius: Float,paint: Paint) = drawCircle(0f,0f,radius,paint)
    protected fun Canvas.band(half: Float,y: Float,h: Float,r: Float,p: Paint) =
        drawRoundRect(-half,y,half,y+h,r,r,p)

    protected fun Canvas.floorShadow() {
        save()
        translate(0f,210f)
        scale(1f,.15f)
        disc(117f,material(contact))
        restore()
    }

    /** Combine repeated static details into one cached path rather than rotating the canvas per wire. */
    protected fun array(count: Int,element: Path.() -> Unit): Path {
        val piece = Path().apply(element)
        val matrix = Matrix()
        return Path().apply {
            repeat(count) {
                matrix.setRotate(it*360f/count)
                addPath(piece,matrix)
            }
        }
    }

    abstract fun draw(canvas: Canvas,angle: Float,power: Float,phase: Float,drift: Float)
}
