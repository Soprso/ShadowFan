package com.shadowstudiolabs.shadowfan

import androidx.activity.ComponentActivity
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.isActive

@Composable
fun Shop(s: Settings,c: Theme,model: FanModel,activity: ComponentActivity,back: () -> Unit) {
    var skins by rememberSaveable { mutableStateOf(true) }
    val busy by model.ads.busy.collectAsStateWithLifecycle()
    val error by model.ads.error.collectAsStateWithLifecycle()
    val owner = LocalLifecycleOwner.current
    DisposableEffect(skins,owner) {
        model.ads.skinsTab = skins
        model.ads.preload()
        onDispose { model.ads.skinsTab = null }
    }
    val motion = remember { Motion().apply { velocity = 1450f } }
    LaunchedEffect(owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            var last = withFrameNanos { it }
            while (isActive) withFrameNanos { now ->
                if (now-last >= 30_000_000L) {
                    val dt = (now-last)/1e9f
                    last = now
                    motion.rotation = (motion.rotation+70*dt)%360
                    motion.phase = (motion.phase+.35f*dt)%1f
                    motion.drift = (motion.drift+.1f*dt)%1f
                }
            }
        }
    }
    Box(Modifier.fillMaxSize().background(c.bg).safeDrawingPadding(),contentAlignment=Alignment.TopCenter) {
        BoxWithConstraints(Modifier.widthIn(max=920.dp).fillMaxSize().padding(horizontal=16.dp)) {
            val compact = maxHeight < 460.dp
            val horizontal = maxWidth in 288.dp..559.dp
            val icons = maxWidth >= 355.dp
            val cells = if (skins) GridCells.Fixed(if (maxWidth >= 560.dp) 3 else 1)
                else GridCells.Adaptive(149.dp)
            val tabs = listOf("Fan Skins","Breeze Animations")
            Column(Modifier.fillMaxSize().padding(top=if (compact) 4.dp else 12.dp)) {
                Box(Modifier.fillMaxWidth(),contentAlignment=Alignment.Center) {
                    Press(Modifier.align(Alignment.CenterStart).size(44.dp).glass(c,24,2),"Go back",back) {
                        Icon(Glyph.Back,c.ink)
                    }
                    Label("Fan Shop",c.ink,21,weight=700)
                }
                Spacer(Modifier.height(if (compact) 8.dp else 18.dp))
                Segments(c,2,if (skins) 0 else 1,{tabs[it]},{skins=it==0},tabs=true) { i,ink ->
                    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                        if (icons) Icon(if (i==0) Glyph.Layers else Glyph.Wind,ink,17)
                        Label(tabs[i],ink,13,weight=600)
                    }
                }
                key(skins) {
                    LazyVerticalGrid(cells,Modifier.fillMaxSize(),
                        horizontalArrangement=Arrangement.spacedBy(12.dp),
                        verticalArrangement=Arrangement.spacedBy(14.dp),
                        contentPadding=PaddingValues(top=16.dp,bottom=24.dp)) {
                        if (skins) items(Skin.entries,key={it.id}) { skin ->
                            val locked = skin.id !in s.unlocked
                            val subtitle = when (skin) {
                                Skin.Classic -> "Soft satin finish"
                                Skin.Furnace -> "Warm industrial glow"
                                Skin.Frost -> "Icy glass blades"
                                Skin.Cosmic -> "Violet nebula core"
                                Skin.Titanium -> "Nine-blade turbine"
                                Skin.Infinity -> "Bladeless air loop"
                            }
                            Product(c,skin.title,subtitle,horizontal,s.skin==skin,locked,busy,error==skin,
                                lockHint=if (skin == Skin.Frost || skin == Skin.Furnace) "Watch one ad"
                                    else "Locked · Watch one ad",
                                action={
                                    if (locked) model.ads.watch(activity,skin,model::unlock)
                                    else model.applySkin(skin)
                                }) {
                                FanArt(Modifier.widthIn(max=if (horizontal) 202.dp else 224.dp)
                                    .fillMaxWidth().aspectRatio(1f),s.copy(skin=skin),motion,true)
                            }
                        } else items(Breeze.entries,key={it.id}) { effect ->
                            val locked = !s.owns(effect)
                            Product(c,effect.title,effect.description,false,s.breeze==effect,locked,busy,error==effect,
                                action={
                                    if (locked) model.ads.watch(activity,effect,model::rewardBreeze)
                                    else model.applyBreeze(effect)
                                }) {
                                val scene = when (effect) {
                                    Breeze.Firefly -> Color(0xff172e34)
                                    Breeze.Aurora -> Color(0xff16283e)
                                    Breeze.Ember -> Color(0xff402927)
                                    Breeze.Snow -> Color(0xff305069)
                                    else -> c.track
                                }
                                BreezePreview(Modifier.fillMaxWidth().height(120.dp).background(scene),
                                    effect,motion,s.dark || scene != c.track)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Product(c: Theme,title: String,description: String,horizontal: Boolean,
                    selected: Boolean,locked: Boolean,busy: Boolean,error: Boolean,
                    lockHint: String = "Watch one ad",action: () -> Unit,preview: @Composable () -> Unit) {
    val card = Modifier.fillMaxWidth().glass(c,26,4,selected).padding(10.dp)
    val stage: @Composable (Modifier)->Unit = { modifier ->
        Box(modifier.clip(RoundedCornerShape(18.dp))
            .background(Brush.radialGradient(listOf(c.surface,c.track))),
            contentAlignment=Alignment.Center) {
            preview()
            if (locked) {
                Spacer(Modifier.matchParentSize().background(Color.Black.copy(alpha=.065f)))
                Box(Modifier.align(Alignment.TopEnd).padding(8.dp).size(26.dp)
                    .background(Color(0x990f1719),CircleShape),contentAlignment=Alignment.Center) {
                    Icon(Glyph.Lock,Color.White,14)
                }
            }
        }
    }
    val details: @Composable (Modifier)->Unit = { modifier ->
        Column(modifier.padding(horizontal=4.dp,vertical=5.dp)) {
            Label(title,c.ink,16,weight=700,tracking=-.2f,align=TextAlign.Start)
            Spacer(Modifier.height(4.dp))
            Label(description,c.muted,12,Modifier.heightIn(min=if (horizontal) 20.dp else 48.dp),
                align=TextAlign.Start)
            Spacer(Modifier.height(12.dp))
            val label = when {
                selected -> "Applied"
                locked && busy -> "Loading…"
                locked -> "Unlock"
                else -> "Apply"
            }
            val bg = when {
                selected -> c.wash
                locked -> c.track
                else -> c.accent
            }
            val ink = when {
                selected -> c.accent
                locked -> c.ink
                else -> c.onAccent
            }
            Press(Modifier.fillMaxWidth().heightIn(min=40.dp).background(bg,CircleShape),
                if (locked) "Watch an ad to unlock $title" else "$label: $title",
                action,selected,!selected && !(locked && busy)) {
                Row(Modifier.padding(6.dp),verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                    if (selected) Icon(Glyph.Check,ink,16,2.4f)
                    if (locked && !busy) Icon(Glyph.Play,ink,14,2f)
                    Label(label,ink,13,weight=600)
                }
            }
            if (locked) Label(if (error) "Ad unavailable. Try again." else lockHint,
                c.muted,11,Modifier.fillMaxWidth().padding(top=5.dp))
            else if (!horizontal) Spacer(Modifier.height(20.dp))
        }
    }
    if (horizontal) {
        Row(card.heightIn(min=146.dp),verticalAlignment=Alignment.CenterVertically,
            horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            stage(Modifier.weight(1.1f).aspectRatio(1f))
            details(Modifier.weight(1f))
        }
    } else {
        Column(card,verticalArrangement=Arrangement.spacedBy(7.dp)) {
            stage(Modifier.fillMaxWidth())
            details(Modifier.fillMaxWidth())
        }
    }
}
