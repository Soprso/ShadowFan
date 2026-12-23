package com.shadowstudiolabs.shadowfan

import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*

@Immutable
data class Theme(
    val bg: Color, val surface: Color, val track: Color, val ink: Color, val muted: Color,
    val accent: Color, val onAccent: Color, val wash: Color, val edge: Color, val highlight: Color
)

val day = Theme(
    Color(0xfff2f4f3), Color(0xfffdfefd), Color(0xffe9edeb), Color(0xff202a29), Color(0xff576663),
    Color(0xff366653), Color.White, Color(0xffdcece4), Color(0x18314340), Color.White
)
val night = Theme(
    Color(0xff121517), Color(0xff212528), Color(0xff191d20), Color(0xffeef1ef), Color(0xffadb8b6),
    Color(0xff91d8ba), Color(0xff102d23), Color(0xff263e37), Color(0x18ffffff), Color(0x0dffffff)
)

@OptIn(ExperimentalTextApi::class)
private val manrope = if (Build.VERSION.SDK_INT >= 26) {
    FontFamily(listOf(400,500,600,700).map { weight ->
        Font(R.font.manrope, weight = FontWeight(weight),
            variationSettings = FontVariation.Settings(FontVariation.weight(weight)))
    })
} else FontFamily.SansSerif

@Composable
fun Label(text: String, color: Color, size: Int, modifier: Modifier = Modifier,
          weight: Int = 500, tracking: Float = if (size >= 18) -.45f else 0f,
          lines: Int = Int.MAX_VALUE, numeric: Boolean = false, align: TextAlign = TextAlign.Center) {
    BasicText(text, modifier, style = TextStyle(color = color, fontSize = size.sp,
        fontFamily = manrope, fontWeight = FontWeight(weight), letterSpacing = tracking.sp,
        fontFeatureSettings = if (numeric) "tnum" else null, textAlign = align), maxLines = lines)
}

fun Modifier.glass(c: Theme, radius: Int = 24, depth: Int = 4, selected: Boolean = false): Modifier {
    val shape = RoundedCornerShape(radius.dp)
    val shade = Color(0x48233132)
    return shadow(depth.dp,shape,clip=false,ambientColor=shade,spotColor=shade)
        .clip(shape).background(c.surface)
        .background(Brush.verticalGradient(listOf(c.highlight,Color.Transparent)))
        .border(1.dp,if (selected) c.accent.copy(alpha=.72f) else c.edge,shape)
}

@Composable
fun Press(modifier: Modifier, label: String, action: () -> Unit, active: Boolean? = null,
          enabled: Boolean = true, role: Role = Role.Button, shrink: Float = .96f,
          content: @Composable BoxScope.() -> Unit) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val zoom by animateFloatAsState(if (pressed) shrink else 1f,tween(110))
    Box(Modifier.graphicsLayer { scaleX = zoom; scaleY = zoom }
        .then(modifier).semantics { if (active != null) selected = active }
        .clickable(source,null,enabled,role=role,onClick=action),contentAlignment=Alignment.Center) {
        Box(Modifier.clearAndSetSemantics { contentDescription = label },
            contentAlignment=Alignment.Center,content=content)
    }
}

enum class Glyph(val data: String) {
    Bag("M4.5 7.5H19.5L21 19Q21 21 19 21H5Q3 21 3 19Z M8 10V7A4 4 0 0 1 16 7V10"),
    Timer("M21 13A9 9 0 1 1 3 13A9 9 0 1 1 21 13 M10 1H14 M12 1V4 M12 13L16 9 M19 6L20.5 4.5"),
    Star("M12 2.5L15 8.7L22 9.7L17 14.5L18.2 21.5L12 18.2L5.8 21.5L7 14.5L2 9.7L9 8.7Z"),
    Sun("M16.5 12A4.5 4.5 0 1 1 7.5 12A4.5 4.5 0 1 1 16.5 12 M12 2V4 M12 20V22 M2 12H4 M20 12H22 M5 5L6.5 6.5 M17.5 17.5L19 19 M5 19L6.5 17.5 M17.5 6.5L19 5"),
    Moon("M20.8 14.1A9 9 0 1 1 9.9 3.2A8.5 8.5 0 0 0 20.8 14.1Z"),
    Wind("M3 8H11A3 3 0 1 0 8 5 M2 12H19A2.5 2.5 0 1 0 16.5 9.5 M4 16H13A3 3 0 1 1 10 19"),
    Power("M12 2V11 M6.5 5.5A9 9 0 1 0 17.5 5.5"),
    Back("M20 12H4 M11 5L4 12L11 19"),
    Check("M4 12L9.5 17.5L20 6.5"),
    Lock("M6 10H18Q20 10 20 12V19Q20 21 18 21H6Q4 21 4 19V12Q4 10 6 10Z M7.5 10V7A4.5 4.5 0 0 1 16.5 7V10 M12 14V17"),
    Play("M7 4L20 12L7 20Z"),
    Minus("M5 12H19"),
    Plus("M5 12H19 M12 5V19"),
    Close("M6 6L18 18 M6 18L18 6"),
    Layers("M2 8L12 3L22 8L12 13Z M2 12L12 17L22 12 M2 16L12 21L22 16")
}

@Composable
fun Icon(glyph: Glyph, color: Color, sizeDp: Int = 20, width: Float = 1.75f) {
    val path = remember(glyph) { PathParser().parsePathString(glyph.data).toPath() }
    val stroke = remember(width) { Stroke(width,cap=StrokeCap.Round,join=StrokeJoin.Round) }
    Canvas(Modifier.size(sizeDp.dp)) {
        scale(size.width/24f,pivot=Offset.Zero) { drawPath(path,color,style=stroke) }
    }
}

@Composable
fun ToolChip(modifier: Modifier,c: Theme,icon: Glyph,text: String,label: String,
             active: Boolean = false,action: () -> Unit) {
    val color = if (active) c.accent else c.ink
    Press(modifier.heightIn(min=44.dp).glass(c,28,2,active),label,action) {
        Row(Modifier.padding(15.dp,9.dp),verticalAlignment=Alignment.CenterVertically,
            horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            Icon(icon,color,18)
            Label(text,color,14,weight=600,numeric=active)
        }
    }
}

@Composable
fun Segments(c: Theme,count: Int,index: Int,label: (Int)->String,select: (Int)->Unit,
             tabs: Boolean = false, item: @Composable (Int,Color)->Unit) {
    val position by animateFloatAsState(index.toFloat(),tween(210))
    BoxWithConstraints(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
        .background(c.track).padding(4.dp)) {
        val cell = maxWidth / count
        Box(Modifier.matchParentSize()) {
            Spacer(Modifier.offset(x=cell*position).width(cell).fillMaxHeight()
                .then(if (tabs) Modifier.glass(c,15,2) else Modifier.background(c.accent,RoundedCornerShape(15.dp))))
        }
        Row(Modifier.fillMaxWidth()) {
            repeat(count) { i ->
                val active = i == index
                val ink = if (tabs) c.ink else c.onAccent
                Press(Modifier.weight(1f).heightIn(min=43.dp),label(i),{select(i)},active,
                    role=if (tabs) Role.Tab else Role.Button) {
                    item(i,if (active) ink else c.muted)
                }
            }
        }
    }
}
