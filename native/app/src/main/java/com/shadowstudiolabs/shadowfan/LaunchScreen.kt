package com.shadowstudiolabs.shadowfan

import android.os.SystemClock
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private const val MIN_VISIBLE_MS = 1820L
private const val PROGRESS_MS = 1480L

@Composable
internal fun LaunchScreen(c: Theme,step: StartupStep,finished: () -> Unit) {
    val start = rememberSaveable { SystemClock.elapsedRealtime() }
    val progress = remember { Animatable(0f) }
    val opacity = remember { Animatable(1f) }
    var ready by remember { mutableStateOf(false) }
    val done by rememberUpdatedState(finished)
    LaunchedEffect(step) {
        // Never extrapolate beyond the latest completed work. A slow startup
        // only animates the remaining increment, not the full minimum again.
        val target = step.percent / 100f
        val elapsed = SystemClock.elapsedRealtime() - start
        val duration = (PROGRESS_MS * target - elapsed).toInt().coerceAtLeast(150)
        if (target > progress.value) {
            progress.animateTo(target,tween(duration,easing=LinearOutSlowInEasing))
        }
        if (step == StartupStep.Home) {
            ready = true
            delay((MIN_VISIBLE_MS - (SystemClock.elapsedRealtime()-start)).coerceAtLeast(320))
            opacity.animateTo(0f,tween(250))
            done()
        }
    }

    // Android's initial surface follows the device. Ease into the saved theme
    // if it differs, including the text and metal highlights.
    val deviceDark = isSystemInDarkTheme()
    val startDark = remember { deviceDark }
    val theme = remember { Animatable(if (startDark) 1f else 0f) }
    LaunchedEffect(c) { theme.animateTo(if (c == night) 1f else 0f,tween(240)) }
    val bg = lerp(day.bg,night.bg,theme.value)
    val ink = lerp(day.ink,night.ink,theme.value)
    val muted = lerp(day.muted,night.muted,theme.value)
    val mint = lerp(day.accent,night.accent,theme.value)

    BoxWithConstraints(Modifier.fillMaxSize().graphicsLayer { alpha = opacity.value }
        .background(bg).pointerInput(Unit) {
            // The real Home is already being laid out underneath this surface.
            awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } }
        }.safeDrawingPadding().padding(horizontal=24.dp)) {
        val compact = maxHeight < 480.dp
        val inset = if (compact) 8.dp else 30.dp
        val diameter = minOf(222.dp,maxWidth,maxHeight * if (compact) .33f else .37f)
        Column(Modifier.fillMaxSize().padding(vertical=inset),
            horizontalAlignment=Alignment.CenterHorizontally) {
            Column(Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally) {
                Emblem(Modifier.weight(1f,fill=false).size(diameter),mint,c == night)
                Spacer(Modifier.height(if (compact) 2.dp else 13.dp))
                Label("FAN",ink,if (compact) 28 else 40,Modifier.padding(start=7.dp),600,7f)
                Label("VIRTUAL BREEZE",mint,11,Modifier.padding(start=3.dp,top=3.dp),600,3f)
                Spacer(Modifier.height(if (compact) 8.dp else 22.dp))
                Crossfade(ready,animationSpec=tween(170)) { complete ->
                    Label(if (complete) "Ready to relax." else "Your moment of calm.",
                        muted,if (compact) 13 else 15,Modifier.fillMaxWidth(),500,.15f)
                }
            }
            ProgressRail(progress.asState(),mint,muted)
            Spacer(Modifier.height(if (compact) 9.dp else 29.dp))
            Label("Shadow Studio Labs",muted,11,weight=500,tracking=1.3f)
        }
    }
}

@Composable
private fun ProgressRail(progress: State<Float>,mint: Color,muted: Color) {
    val percent by remember(progress) { derivedStateOf { (progress.value*100).toInt() } }
    Row(Modifier.widthIn(max=308.dp).fillMaxWidth().semantics(mergeDescendants=true) {
        progressBarRangeInfo = ProgressBarRangeInfo(progress.value,0f..1f)
    },verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)) {
        Spacer(Modifier.weight(1f).height(3.dp).drawWithCache {
            val track = muted.copy(alpha=.19f)
            val radius = androidx.compose.ui.geometry.CornerRadius(size.height/2)
            val fill = Brush.horizontalGradient(listOf(mint.copy(alpha=.64f),mint))
            onDrawBehind {
                drawRoundRect(track,cornerRadius=radius)
                drawRoundRect(fill,size=Size(size.width*progress.value,size.height),cornerRadius=radius)
            }
        })
        Label("$percent%",mint,13,Modifier.widthIn(min=42.dp),600,numeric=true)
    }
}

@Composable
private fun Emblem(modifier: Modifier,mint: Color,dark: Boolean) {
    val turn = rememberInfiniteTransition(label="Emblem")
    val angle by turn.animateFloat(0f,360f,
        infiniteRepeatable(tween(3900,easing=LinearEasing)),label="Rotor")
    Box(modifier,contentAlignment=Alignment.Center) {
        Spacer(Modifier.matchParentSize().drawWithCache {
            val radius = size.minDimension*.355f
            val light = if (dark) Color(0xff93ecc7) else Color(0xff70bc9a)
            val glow = Brush.radialGradient(listOf(light.copy(alpha=.20f),light.copy(alpha=.09f),
                light.copy(alpha=0f)),radius=radius*1.65f)
            val metal = Brush.sweepGradient(listOf(mint,Color(0xffb4c9c2),mint.copy(alpha=.3f),
                mint,Color(0xffb4c9c2),mint.copy(alpha=.3f),mint))
            val lip = Stroke(radius*.024f)
            val hairline = Stroke(radius*.009f)
            val glint = Stroke(radius*.032f,cap=StrokeCap.Round)
            val topLeft = size.center-Offset(radius,radius)
            val diameter = Size(radius*2,radius*2)
            onDrawBehind {
                drawCircle(glow,radius*1.65f)
                drawCircle(metal,radius,style=lip)
                drawCircle(mint.copy(alpha=.31f),radius*.94f,style=hairline)
                repeat(3) { drawArc(mint,205f+120f*it,19f,false,topLeft,diameter,style=glint) }
            }
        })
        Spacer(Modifier.matchParentSize().graphicsLayer { rotationZ = angle }.drawWithCache {
            val blade = Path().apply {
                moveTo(-8f,-7f)
                cubicTo(-13f,-29f,-50f,-48f,-21f,-57f)
                cubicTo(7f,-68f,39f,-49f,37f,-34f)
                cubicTo(36f,-24f,13f,-28f,7f,-6f)
                close()
            }
            val bevel = Path().apply {
                moveTo(-24f,-51f)
                cubicTo(-9f,-61f,22f,-55f,33f,-36f)
                cubicTo(16f,-51f,-5f,-55f,-24f,-51f)
            }
            val metal = Brush.linearGradient(
                listOf(Color(0xffe0f4ec),Color(0xff8cb7ab),mint,Color(0xff386158)),
                Offset(-27f,-55f),Offset(17f,-13f))
            val rim = Stroke(1f)
            val k = size.minDimension/200
            onDrawBehind {
                drawContext.canvas.save()
                drawContext.canvas.translate(center.x,center.y)
                scale(k,pivot=Offset.Zero) {
                    repeat(3) {
                        rotate(it*120f,pivot=Offset.Zero) {
                            drawPath(blade,metal)
                            drawPath(blade,mint.copy(alpha=.52f),style=rim)
                            drawPath(bevel,Color.White.copy(alpha=.54f))
                        }
                    }
                }
                drawContext.canvas.restore()
            }
        })
        Spacer(Modifier.matchParentSize().drawWithCache {
            val hub = size.minDimension*.071f
            val steel = Brush.linearGradient(listOf(Color(0xfff4fffa),mint,Color(0xff264039)),
                size.center-Offset(hub,hub),size.center+Offset(hub,hub))
            val centre = if (dark) night.bg else day.bg
            onDrawBehind {
                drawCircle(steel,hub)
                drawCircle(centre,hub*.79f)
                drawCircle(mint,hub*.46f)
            }
        })
    }
}
