package com.shadowstudiolabs.shadowfan

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle

private const val listing = "https://play.google.com/store/apps/details?id=com.shadowstudiolabs.shadowfan"

private fun rateApp(context: Context) {
    val view = Intent(Intent.ACTION_VIEW,Uri.parse(listing))
    try {
        context.startActivity(Intent(view).setPackage("com.android.vending"))
    } catch (_: ActivityNotFoundException) {
        try {
            context.startActivity(view)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context,"No browser or Play Store available.",Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
fun Home(s: Settings, c: Theme, model: FanModel, playback: Playback,
         motion: Motion, sound: FanSound, open: () -> Unit) {
    val bg by animateColorAsState(c.bg,tween(260))
    var timer by rememberSaveable { mutableStateOf(false) }
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(owner,playback,s.skin) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) { motion.run(s.skin,playback) }
    }
    if (timer) TimerSheet(c,playback,model::timer) { timer = false }
    BoxWithConstraints(Modifier.fillMaxSize().background(bg).safeDrawingPadding(),
        contentAlignment=Alignment.Center) {
        val wide = maxWidth > maxHeight && maxWidth >= 530.dp
        val inset = if (maxWidth < 350.dp || wide) 12.dp else 20.dp
        val compact = maxHeight < if (wide) 375.dp else 650.dp
        val scroll = if (maxHeight < if (wide) 318.dp else 555.dp)
            Modifier.verticalScroll(rememberScrollState()) else Modifier
        Column(Modifier.widthIn(max=if (wide) 1080.dp else 540.dp).fillMaxSize().then(scroll)
            .padding(horizontal=inset,vertical=if (compact) 6.dp else 14.dp),
            horizontalAlignment=Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,
                verticalAlignment=Alignment.CenterVertically) {
                ToolChip(Modifier,c,Glyph.Bag,"Shop","Open the fan shop",action=open)
                TimerButton(Modifier,c,playback.deadline) { timer = true }
            }
            if (wide) {
                Row(Modifier.weight(1f).fillMaxWidth().heightIn(min=254.dp,max=600.dp),
                    verticalAlignment=Alignment.CenterVertically) {
                    FanStage(Modifier.weight(1f).fillMaxHeight(),s,playback,motion)
                    Controls(Modifier.weight(1f),s,c,model,playback,sound,compact)
                }
            } else {
                FanStage(Modifier.weight(1f).fillMaxWidth().heightIn(min=240.dp,max=560.dp),s,playback,motion)
                Controls(Modifier.fillMaxWidth(),s,c,model,playback,sound,compact)
            }
        }
    }
}

@Composable
private fun FanStage(modifier: Modifier,s: Settings,playback: Playback,motion: Motion) {
    BoxWithConstraints(modifier,contentAlignment=Alignment.Center) {
        val scale = minOf(1f,(maxHeight.value-12)/362,maxWidth.value/292).coerceAtLeast(.4f)
        val name = if (s.skin == Skin.Classic) "Fan" else s.skin.title.replace("Fan","fan")
        FanArt(Modifier.offset(y=4.dp).size(292.dp*scale,362.dp*scale).semantics {
            contentDescription = if (playback.on) "$name on, speed ${playback.level}" else "$name off"
        },s,motion)
    }
}

@Composable
private fun Controls(modifier: Modifier,s: Settings,c: Theme,model: FanModel,
                     playback: Playback,sound: FanSound,compact: Boolean) {
    val context = LocalContext.current
    val gap = if (compact) 6.dp else 12.dp
    Column(modifier,verticalArrangement=Arrangement.spacedBy(gap)) {
        Column(Modifier.fillMaxWidth().glass(c,30,6).padding(14.dp,gap+3.dp),
            verticalArrangement=Arrangement.spacedBy(gap)) {
            Row(Modifier.fillMaxWidth().padding(horizontal=6.dp),verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                Icon(Glyph.Wind,c.muted,18)
                Label("Breeze level",c.ink,14,weight=600)
                Spacer(Modifier.weight(1f))
                Row(horizontalArrangement=Arrangement.spacedBy(3.dp),verticalAlignment=Alignment.Bottom) {
                    repeat(5) { i ->
                        val ink by animateColorAsState(if (i < playback.level) c.accent else c.muted.copy(alpha=.22f))
                        Spacer(Modifier.size(3.dp,(5+i*2).dp).background(ink,CircleShape))
                    }
                }
            }
            Segments(c,5,playback.level-1,{"Set speed ${it+1}"},{sound.tap(); model.setSpeed(it+1)}) { i,ink ->
                Label("${i+1}",ink,16,weight=600,numeric=true)
            }
            Row(Modifier.fillMaxWidth().semantics { contentDescription = "Fan color" }) {
                palettes.forEach { p ->
                    val chosen = p == s.palette
                    val amount by animateFloatAsState(if (chosen) 1f else 0f,tween(180))
                    Press(Modifier.weight(1f).height(40.dp),"Set fan color to ${p.label}",
                        {model.paint(p)},chosen,shrink=.9f) {
                        Box(Modifier.size(34.dp).border(1.6.dp,c.ink.copy(alpha=amount*.85f),CircleShape),
                            contentAlignment=Alignment.Center) {
                            Spacer(Modifier.size(22.dp).scale(1f+amount*.08f)
                                .background(p.swatch,CircleShape).border(1.dp,c.edge,CircleShape))
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
            Secondary(Modifier.weight(1f),c,if (s.dark) Glyph.Sun else Glyph.Moon,
                if (s.dark) "Light mode" else "Dark mode") { model.toggleTheme() }
            Power(c,playback.on,compact) { sound.tap(); model.togglePower() }
            Secondary(Modifier.weight(1f),c,Glyph.Star,"Rate this app") { rateApp(context) }
        }
    }
}

@Composable
private fun Secondary(modifier: Modifier,c: Theme,glyph: Glyph,title: String,action: () -> Unit) {
    Press(modifier.heightIn(min=64.dp),title,action) {
        Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)) {
            Icon(glyph,c.muted,21)
            Label(title,c.muted,12,weight=600)
        }
    }
}

@Composable
private fun Power(c: Theme,on: Boolean,compact: Boolean,toggle: () -> Unit) {
    val amount by animateFloatAsState(if (on) 1f else 0f,tween(320))
    val face = lerp(c.surface,c.accent,amount)
    val ink = lerp(c.ink,c.onAccent,amount)
    val diameter = if (compact) 74.dp else 86.dp
    Box(Modifier.size(diameter+16.dp).drawWithCache {
        val halo = Brush.radialGradient(listOf(c.accent.copy(alpha=.34f*amount),Color.Transparent),
            radius=size.width*.66f)
        onDrawBehind { drawCircle(halo,radius=size.width*.66f) }
    },contentAlignment=Alignment.Center) {
        Press(Modifier.size(diameter).glass(c,60,5).padding(5.dp)
            .border(1.dp,lerp(c.edge,c.accent,amount),CircleShape).padding(3.dp)
            .shadow(3.dp,CircleShape).background(face)
            .background(Brush.verticalGradient(listOf(Color.White.copy(alpha=.13f),Color.Black.copy(alpha=.035f)))),
            if (on) "Turn fan off" else "Turn fan on",toggle,on,shrink=.93f) {
            Icon(Glyph.Power,ink,if (compact) 26 else 30,2.1f)
        }
    }
}
