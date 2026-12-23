package com.shadowstudiolabs.shadowfan

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*

data class Theme(val bg: Color, val control: Color, val text: Color, val active: Color,
                 val off: Color, val on: Color, val iconOn: Color, val iconOff: Color)
val day = Theme(Color(0xfff7fbf8), Color(0xffe8f4ee), Color(0xff5d8376), Color(0xff54ad91),
    Color(0xff315f51), Color(0xffe5f5ec), Color(0xff427d68), Color.White)
val night = Theme(Color(0xff13211d), Color(0xff22352f), Color(0xffb7d5c8), Color(0xff5a9a84),
    Color(0xffc3e3d5), Color(0xff29453b), Color(0xffd2f2e4), Color(0xff183128))

@Composable
fun Label(text: String, color: Color, size: Int, modifier: Modifier = Modifier,
          weight: Int = 400, tracking: Float = 0f, lines: Int = Int.MAX_VALUE) {
    BasicText(text, modifier, style = TextStyle(color = color, fontSize = size.sp,
        fontWeight = FontWeight(weight), letterSpacing = tracking.sp, textAlign = TextAlign.Center),
        maxLines = lines)
}

@Composable
fun Press(modifier: Modifier, label: String, action: () -> Unit, active: Boolean? = null,
          enabled: Boolean = true, role: Role = Role.Button, shrink: Float = .95f,
          content: @Composable BoxScope.() -> Unit) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    Box(Modifier.graphicsLayer {
        scaleX = if (pressed) shrink else 1f
        scaleY = scaleX
        alpha = if (pressed) .9f else 1f
    }.then(modifier).semantics {
        contentDescription = label
        if (active != null) selected = active
    }.clickable(source, null, enabled, role = role, onClick = action),
        contentAlignment = Alignment.Center, content = content)
}

@Composable
fun Home(s: Settings, c: Theme, model: FanModel, power: Boolean, speed: Int,
         motion: Motion, sound: FanSound, open: () -> Unit) {
    val bg by animateColorAsState(c.bg, tween(260))
    Box(Modifier.fillMaxSize().background(bg).safeDrawingPadding()) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val compact = maxHeight < 535.dp || maxWidth < 277.dp
            val side = if (maxWidth < 277.dp) 8.dp else 24.dp
            val scroll = if (compact) Modifier.verticalScroll(rememberScrollState()) else Modifier
            Column(Modifier.fillMaxSize().then(scroll).padding(vertical = 18.dp)) {
                val stage = if (compact) Modifier.height(300.dp) else Modifier.weight(1f)
                BoxWithConstraints(stage.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (s.skin != Skin.Classic) {
                        val fire = s.skin == Skin.Furnace
                        val band = maxWidth
                        Box(Modifier.fillMaxSize().padding(top = 36.dp,bottom = 8.dp).clipToBounds(),
                            contentAlignment = Alignment.Center) {
                            Box(Modifier.requiredSize(band, band * (if (fire) 329f/740 else 493f/740))) {
                                Image(painterResource(if (fire) R.drawable.fire else R.drawable.frost),
                                    null, Modifier.fillMaxSize(), alpha = .55f)
                                Spacer(Modifier.fillMaxSize().background(c.bg.copy(alpha = if (s.dark) .5f else .68f)))
                            }
                        }
                    }
                    val scale = minOf(1f,(maxHeight.value-16)/362,(maxWidth.value-60)/292).coerceAtLeast(.6f)
                    val name = if (s.skin == Skin.Classic) "Fan" else s.skin.title.replace("Fan","fan")
                    FanArt(Modifier.offset(y = 4.dp).size(292.dp*scale,362.dp*scale).semantics {
                        contentDescription = if (power) "$name on, speed $speed" else "$name off"
                    },s,motion)
                }
                Column(Modifier.padding(horizontal = side)
                    .padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(Modifier.fillMaxWidth().background(c.control, RoundedCornerShape(20.dp))
                        .padding(6.dp).semantics { contentDescription = "Fan color" },
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        palettes.forEach { p ->
                            val selected = p == s.palette
                            val outline = if (selected) Modifier.shadow(3.dp,CircleShape)
                                .border(2.dp,Color.White,CircleShape) else Modifier
                            Press(Modifier.size(31.dp).then(outline),"Set fan color to ${p.label}",
                                { model.paint(p) },selected,shrink = .9f) {
                                Spacer(Modifier.size(19.dp).background(p.swatch,CircleShape))
                            }
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Label("BREEZE LEVEL",c.text.copy(alpha=.62f),11,Modifier.padding(start=2.dp),700,1.4f)
                        Row(Modifier.fillMaxWidth().semantics { contentDescription = "Fan speed" },
                            horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            for (i in 1..5) {
                                val current = speed == i
                                Press(Modifier.weight(1f).height(44.dp)
                                    .background(if (current) c.active else c.control, RoundedCornerShape(15.dp)),
                                    "Set speed $i",{ sound.tap(); model.speed.value = i },current) {
                                    Label("$i",if (current) Color.White else c.text,16,weight=800)
                                }
                            }
                        }
                    }
                    Box(Modifier.padding(top=3.dp).fillMaxWidth(),contentAlignment = Alignment.Center) {
                        Press(Modifier.align(Alignment.CenterStart).size(44.dp).background(c.control,CircleShape),
                            if (s.dark) "Switch to light mode" else "Switch to dark mode", { model.toggleTheme() }) {
                            Label(if (s.dark) "☀" else "☾",c.text,23,weight=500)
                        }
                        Press(Modifier.size(70.dp).shadow(5.dp,CircleShape).background(if (power) c.on else c.off),
                            if (power) "Turn fan off" else "Turn fan on",
                            { sound.tap(); model.power.value = !power }) {
                            Canvas(Modifier.size(22.dp)) {
                                val ink = if (power) c.iconOn else c.iconOff
                                drawCircle(ink,9.65.dp.toPx(),style=Stroke(2.7.dp.toPx()))
                                drawRoundRect(ink,Offset(9.5.dp.toPx(),(-3.3).dp.toPx()),
                                    Size(3.dp.toPx(),12.dp.toPx()),CornerRadius(1.5.dp.toPx()))
                            }
                        }
                    }
                }
            }
        }
        Press(Modifier.padding(start=24.dp,top=10.dp).height(40.dp)
            .shadow(2.dp,CircleShape).background(c.control),"Open the fan shop",open) {
            Row(Modifier.padding(horizontal=14.dp),verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                PaletteIcon(c.text)
                Label("Shop",c.text,13,weight=700,tracking=.3f)
            }
        }
    }
}

@Composable
private fun PaletteIcon(color: Color) {
    Canvas(Modifier.size(17.dp)) {
        scale(size.width/24, pivot = Offset.Zero) {
            val path = Path().apply {
                moveTo(12f,22f)
                cubicTo(6.5f,22f,2f,17.5f,2f,12f)
                cubicTo(2f,6.5f,6.5f,2f,12f,2f)
                cubicTo(17.5f,2f,22f,6f,22f,11f)
                cubicTo(22f,14f,20f,16f,17f,16f)
                lineTo(15f,16f)
                cubicTo(10f,16f,17f,22f,12f,22f)
            }
            drawPath(path,color,style=Stroke(2f))
            drawCircle(color,1.5f,Offset(7f,12f))
            drawCircle(color,1.5f,Offset(10f,7.5f))
            drawCircle(color,1.5f,Offset(15f,7.5f))
            drawCircle(color,1.5f,Offset(18f,12f))
        }
    }
}
