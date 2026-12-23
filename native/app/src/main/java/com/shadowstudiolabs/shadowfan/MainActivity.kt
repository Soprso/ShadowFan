package com.shadowstudiolabs.shadowfan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.compose.*
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val model by viewModels<FanModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by model.settings.collectAsStateWithLifecycle()
            val failed by model.failed.collectAsStateWithLifecycle()
            val state = settings
            val power by model.power.collectAsStateWithLifecycle()
            val speed by model.speed.collectAsStateWithLifecycle()
            val sound = remember { FanSound(applicationContext) }
            val motion = remember { Motion() }
            DisposableEffect(sound) { onDispose { sound.release() } }
            androidx.lifecycle.compose.LifecycleResumeEffect(sound) {
                onPauseOrDispose { sound.stop() }
            }
            LaunchedEffect(power, speed, state?.skin) {
                lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                    if (state != null) motion.run(state.skin, if (power) speed else 0, sound)
                }
            }
            Box(Modifier.fillMaxSize().background(Color(0xff0a0c22))) {
                if (failed) {
                    Label("Couldn’t read or save preferences. Reopen FAN to retry.", Color.White,
                        16, Modifier.align(Alignment.Center).padding(24.dp))
                } else if (state != null) {
                    val colors = if (state.dark) night else day
                    SideEffect {
                        WindowCompat.getInsetsController(window,window.decorView).apply {
                            isAppearanceLightStatusBars = !state.dark
                            isAppearanceLightNavigationBars = !state.dark
                        }
                    }
                    val nav = rememberNavController()
                    LaunchedEffect(nav) {
                        if (savedInstanceState == null && intent.data?.let {
                            it.host == "shop" || it.path == "/shop"
                        } == true) nav.navigate("shop")
                    }
                    NavHost(nav, "home", enterTransition = { fadeIn(tween(250)) },
                        exitTransition = { fadeOut(tween(250)) }) {
                        composable("home") {
                            Home(state, colors, model, power, speed, motion, sound) {
                                nav.navigate("shop") { launchSingleTop = true }
                            }
                        }
                        composable("shop") {
                            Shop(state, colors, model, this@MainActivity) { nav.popBackStack() }
                        }
                    }
                }
                if (savedInstanceState == null) Loading()
            }
        }
    }
}

@Composable
private fun Loading() {
    val opacity = remember { Animatable(1f) }
    var visible by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(350)
        opacity.animateTo(0f, tween(450, easing = FastOutSlowInEasing))
        visible = false
    }
    if (visible) Column(
        Modifier.fillMaxSize().graphicsLayer { alpha = opacity.value }.background(Color(0xff0a0c22)),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        Image(painterResource(R.drawable.loading), null, Modifier.width(160.dp).aspectRatio(1.5f))
        Label("Shadow Studio Labs", Color(0xffe4e2f6), 16, Modifier.padding(top = 24.dp), 600, 3f)
    }
}
