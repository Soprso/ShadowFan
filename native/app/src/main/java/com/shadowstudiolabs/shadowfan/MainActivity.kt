package com.shadowstudiolabs.shadowfan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.*

class MainActivity : ComponentActivity() {
    private val model by viewModels<FanModel>()
    private companion object {
        // A notification can create a new activity in the same playback process.
        var firstLaunch = true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val coldStart = firstLaunch && savedInstanceState == null
        firstLaunch = false
        setContent {
            var loading by rememberSaveable { mutableStateOf(coldStart) }
            val settings by model.settings.collectAsStateWithLifecycle()
            val failed by model.failed.collectAsStateWithLifecycle()
            val state = settings
            val playback by model.playback.collectAsStateWithLifecycle()
            val sound = remember { FanSound(applicationContext) }
            val motion = remember { Motion() }
            DisposableEffect(sound) { onDispose { sound.release() } }
            val dark = state?.dark ?: isSystemInDarkTheme()
            val colors = if (dark) night else day
            SideEffect {
                WindowCompat.getInsetsController(window,window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
            }
            Box(Modifier.fillMaxSize().background(colors.bg)) {
                if (failed) {
                    Column(Modifier.align(Alignment.Center).safeDrawingPadding().padding(24.dp),
                        horizontalAlignment=Alignment.CenterHorizontally,
                        verticalArrangement=Arrangement.spacedBy(18.dp)) {
                        if (state == null) {
                            Label("Couldn’t load your preferences.",colors.ink,16)
                            Press(Modifier.glass(colors),"Try again",model::retryStartup) {
                                Label("Try again",colors.accent,15,Modifier.padding(24.dp,12.dp),600)
                            }
                        } else {
                            Label("Couldn’t read or save preferences. Reopen FAN to retry.",colors.ink,16)
                        }
                    }
                } else if (state != null) {
                    val nav = rememberNavController()
                    LaunchedEffect(nav,loading) {
                        if (!loading && savedInstanceState == null && intent.data?.let {
                            it.host == "shop" || it.path == "/shop"
                        } == true) nav.navigate("shop")
                    }
                    val host = if (loading) Modifier.clearAndSetSemantics {} else Modifier
                    NavHost(nav, "home", modifier=host, enterTransition = { fadeIn(tween(250)) },
                        exitTransition = { fadeOut(tween(250)) }) {
                        composable("home") {
                            Box(Modifier.onGloballyPositioned { model.homeLaidOut() }) {
                                Home(state, colors, model, playback, motion, sound) {
                                    nav.navigate("shop") { launchSingleTop = true }
                                }
                            }
                        }
                        composable("shop") {
                            Shop(state, colors, model, this@MainActivity) { nav.popBackStack() }
                        }
                    }
                }
                if (loading && !failed) {
                    val step by model.startup.collectAsStateWithLifecycle()
                    LaunchScreen(colors,step) { loading = false }
                }
            }
        }
    }
}
