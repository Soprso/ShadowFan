package com.shadowstudiolabs.shadowfan

import android.os.SystemClock
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun TimerButton(modifier: Modifier, c: Theme, deadline: Long?, open: () -> Unit) {
    val owner = LocalLifecycleOwner.current
    var remaining by remember(deadline) { mutableStateOf("") }
    LaunchedEffect(deadline, owner) {
        if (deadline != null) owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                val millis = (deadline - SystemClock.elapsedRealtime()).coerceAtLeast(0)
                val seconds = (millis + 999) / 1000
                remaining = String.format(Locale.ROOT, "%d:%02d:%02d", seconds/3600, seconds/60%60, seconds%60)
                if (millis == 0L) break
                delay((millis - 1)%1000 + 1)
            }
        }
    }
    ToolChip(modifier,c,Glyph.Timer,remaining.ifEmpty { "Timer" },"Sleep timer $remaining",
        deadline != null,open)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerSheet(c: Theme, playback: Playback, apply: (Int?, Boolean) -> Unit, dismiss: () -> Unit) {
    val end = playback.deadline
    var duration by rememberSaveable {
        mutableIntStateOf(if (end == null) 30 else
            ((end-SystemClock.elapsedRealtime()+59999)/60000).toInt().coerceIn(1,1440))
    }
    val sheet = rememberModalBottomSheetState(skipPartiallyExpanded=true)
    val scope = rememberCoroutineScope()
    val close: () -> Unit = { scope.launch { sheet.hide(); dismiss() } }
    ModalBottomSheet(onDismissRequest=dismiss,sheetState=sheet,
        shape=RoundedCornerShape(topStart=32.dp,topEnd=32.dp),
        containerColor=c.bg,contentColor=c.ink,scrimColor=Color(0x72070d10),dragHandle={
            Spacer(Modifier.padding(vertical=12.dp).size(34.dp,4.dp)
                .background(c.muted.copy(alpha=.32f),CircleShape))
        }) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp,4.dp,20.dp,22.dp),
            horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(18.dp)) {
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                Icon(Glyph.Timer,c.accent,23)
                Label("Sleep timer",c.ink,21,weight=700)
                Spacer(Modifier.weight(1f))
                Press(Modifier.size(40.dp).glass(c,24,2),"Close timer",close) {
                    Icon(Glyph.Close,c.muted,18)
                }
            }
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp),
                verticalAlignment=Alignment.CenterVertically) {
                Stepper(Modifier.weight(1f),c,"Hours",duration/60,24) {
                    duration = (it*60 + duration%60).coerceAtMost(1440)
                }
                Column(verticalArrangement=Arrangement.spacedBy(9.dp)) {
                    repeat(2) { Spacer(Modifier.size(5.dp).background(c.muted,CircleShape)) }
                }
                Stepper(Modifier.weight(1f),c,"Minutes",duration%60,if (duration==1440) 0 else 59) {
                    duration = duration/60*60+it
                }
            }
            Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                listOf(30,60,120,240,420,480).chunked(3).forEach { row ->
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        row.forEach { m ->
                            val name = if (m==30) "30 min" else "${m/60} h"
                            val active = duration == m
                            Press(Modifier.weight(1f).heightIn(min=42.dp)
                                .background(if (active) c.wash else c.surface,CircleShape)
                                .border(1.dp,if (active) c.accent else c.edge,CircleShape),
                                name,{duration=m},active) {
                                Row(verticalAlignment=Alignment.CenterVertically,
                                    horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                                    if (active) Icon(Glyph.Check,c.accent,15,2.2f)
                                    Label(name,if (active) c.accent else c.ink,14,weight=600,numeric=true)
                                }
                            }
                        }
                    }
                }
            }
            Label(if (duration == 0) "Choose at least one minute." else "Sound fades out over the last 10 seconds.",
                c.muted,13)
            val action = when {
                !playback.on -> "Start fan & timer"
                end != null -> "Modify timer"
                else -> "Start timer"
            }
            Press(Modifier.fillMaxWidth().heightIn(min=52.dp).background(
                c.accent.copy(alpha=if (duration==0) .4f else 1f),CircleShape),action,
                { apply(duration,!playback.on); close() },enabled=duration>0) {
                Label(action,c.onAccent,16,weight=600)
            }
            if (end != null) Press(Modifier.fillMaxWidth().heightIn(min=44.dp)
                .border(1.dp,c.edge,CircleShape),"Cancel timer",
                { apply(null,false); close() }) { Label("Cancel timer",c.ink,15,weight=600) }
        }
    }
}

@Composable
private fun Stepper(modifier: Modifier, c: Theme, name: String, value: Int, max: Int, set: (Int)->Unit) {
    Column(modifier.glass(c,24).padding(vertical=12.dp),
        horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp)) {
        Label(name,c.muted,13,weight=600)
        Label(value.toString().padStart(2,'0'),c.ink,42,weight=600,tracking=-1f,numeric=true)
        Row(Modifier.fillMaxWidth().alpha(if (max==0) .4f else 1f),verticalAlignment=Alignment.CenterVertically,
            horizontalArrangement=Arrangement.spacedBy(12.dp,Alignment.CenterHorizontally)) {
            Press(Modifier.size(40.dp).background(c.track,CircleShape),"Decrease $name",
                { set(if (value==0) max else value-1) },enabled=max>0) {
                Icon(Glyph.Minus,c.ink,18)
            }
            Press(Modifier.size(40.dp).background(c.track,CircleShape),"Increase $name",
                { set((value+1)%(max+1)) },enabled=max>0) {
                Icon(Glyph.Plus,c.ink,18)
            }
        }
    }
}
