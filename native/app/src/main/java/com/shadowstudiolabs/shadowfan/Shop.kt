package com.shadowstudiolabs.shadowfan

import androidx.activity.ComponentActivity
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.isActive

@Composable
fun Shop(s: Settings, c: Theme, model: FanModel, activity: ComponentActivity, back: () -> Unit) {
    var skins by rememberSaveable { mutableStateOf(true) }
    val busy by model.ads.busy.collectAsStateWithLifecycle()
    val error by model.ads.error.collectAsStateWithLifecycle()
    DisposableEffect(skins) {
        model.ads.shopVisible = skins
        model.ads.preload()
        onDispose { model.ads.shopVisible = false }
    }
    Column(Modifier.fillMaxSize().background(c.bg).safeDrawingPadding().padding(24.dp,18.dp)) {
        Box(Modifier.fillMaxWidth().height(44.dp),contentAlignment=Alignment.Center) {
            Press(Modifier.align(Alignment.CenterStart).size(40.dp).background(c.control,CircleShape),
                "Go back",back) { Label("‹",c.text,26,weight=600) }
            Label("Fan Shop",c.text,22,weight=800,tracking=.3f)
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth().background(c.control,RoundedCornerShape(20.dp)).padding(5.dp),
            horizontalArrangement=Arrangement.spacedBy(5.dp)) {
            listOf("Skins","Breeze Animations").forEachIndexed { index, name ->
                val active = skins == (index == 0)
                Press(Modifier.weight(1f).height(40.dp)
                    .background(if (active) c.active else c.control,RoundedCornerShape(15.dp)),
                    name,{ skins = index == 0 },active,role=Role.Tab,shrink=.97f) {
                    Label(name,if (active) Color.White else c.text,14,weight=700)
                }
            }
        }
        if (!skins) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement=Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                horizontalAlignment=Alignment.CenterHorizontally) {
                Box(Modifier.size(72.dp).background(c.control,CircleShape),contentAlignment=Alignment.Center) {
                    Label("🌀",c.text,36)
                }
                Label("Breeze Animations",c.text,20,weight=800)
                Label("Coming soon",Color.White,12,Modifier.background(c.active,CircleShape)
                    .padding(14.dp,5.dp),700,.5f)
                Label("New ways to feel the wind are on the way. Check back soon!",
                    c.text.copy(alpha=.72f),14,Modifier.widthIn(max=260.dp))
            }
        } else {
            val motion = remember { Motion().apply { velocity = 1450f } }
            val owner = LocalLifecycleOwner.current
            LaunchedEffect(owner) {
                owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                    var last = withFrameNanos { it }
                    while (isActive) withFrameNanos { now ->
                        val dt = (now-last)/1e9f
                        last = now
                        motion.rotation = (motion.rotation+70*dt)%360
                        motion.phase = (motion.phase+.35f*dt)%1f
                    }
                }
            }
            Column(Modifier.padding(top=16.dp).verticalScroll(rememberScrollState()).padding(bottom=24.dp),
                verticalArrangement=Arrangement.spacedBy(14.dp)) {
                Skin.entries.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),horizontalArrangement=Arrangement.SpaceBetween,
                        verticalAlignment=Alignment.Top) {
                        pair.forEachIndexed { index, skin ->
                            val width = if (index == 0) .48f else .48f/.52f
                            val locked = skin.id !in s.unlocked
                            SkinCard(Modifier.fillMaxWidth(width).fillMaxHeight(),s,c,skin,motion,locked,busy,error == skin) {
                                if (locked) model.ads.watch(activity,skin,model::unlock)
                                else model.applySkin(skin)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SkinCard(modifier: Modifier, s: Settings, c: Theme, skin: Skin, motion: Motion,
                     locked: Boolean, busy: Boolean, error: Boolean, action: () -> Unit) {
    val selected = skin == s.skin
    val shape = RoundedCornerShape(18.dp)
    Column(modifier.background(c.control,shape)
        .border(2.dp,if (selected) c.active else Color.Transparent,shape).padding(16.dp),
        horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(8.dp)) {
        FanArt(Modifier.size(80.dp),s.copy(skin=skin),motion,true)
        Label(skin.title,c.text,15,weight=700,lines=1)
        if (skin != Skin.Classic) Label(if (locked) "🔒 Locked" else "✓ Unlocked",
            c.text.copy(alpha=.62f),12,lines=1)
        val description = when {
            locked -> "Watch a short ad to unlock ${skin.title}"
            selected -> "${skin.title} skin applied"
            else -> "Apply ${skin.title} skin"
        }
        val text = when {
            locked && busy -> "Loading ad…"
            locked -> "Watch Ad to Unlock"
            selected -> "✓ Applied"
            else -> "Apply"
        }
        val button = if (selected) Modifier.background(c.active,CircleShape)
            else Modifier.border(1.5.dp,c.text,CircleShape)
        Press(Modifier.fillMaxWidth().height(36.dp).then(button),description,action,
            if (locked) null else selected, !selected && !(locked && busy)) {
            Label(text,if (selected) Color.White else c.text,13,Modifier.padding(horizontal=8.dp),700)
        }
        if (locked && error) Label("Ad isn't available right now. Please try again.",
            c.text.copy(alpha=.72f),11)
    }
}
