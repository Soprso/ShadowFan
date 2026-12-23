package com.shadowstudiolabs.shadowfan

import kotlin.math.cos
import kotlin.math.sin

class Particle(val angle: Float, val offset: Float, val size: Float, val index: Int,
    val sway: Float = 0f, val frequency: Float = 0f, val spin: Float = 0f, val rise: Float = 0f) {
    val x = cos(Math.toRadians(angle.toDouble())).toFloat()
    val y = sin(Math.toRadians(angle.toDouble())).toFloat()
}

val air = arrayOf(
    Particle(-156f, 0.0f, 29f, 4),
    Particle(-128f, 0.18f, 43f, 5),
    Particle(-108f, 0.44f, 31f, 4),
    Particle(-72f, 0.12f, 39f, 4),
    Particle(-48f, 0.56f, 47f, 5),
    Particle(-23f, 0.29f, 28f, 4),
    Particle(24f, 0.7f, 42f, 5),
    Particle(52f, 0.37f, 32f, 4),
    Particle(112f, 0.63f, 38f, 4),
    Particle(148f, 0.82f, 27f, 4),
)

val embers = arrayOf(
    Particle(-168f, 0.0f, 5f, 0),
    Particle(-138f, 0.16f, 4f, 2),
    Particle(-112f, 0.34f, 5f, 1),
    Particle(-84f, 0.07f, 4f, 3),
    Particle(-58f, 0.46f, 5f, 1),
    Particle(-32f, 0.21f, 4f, 0),
    Particle(-8f, 0.6f, 6f, 1),
    Particle(20f, 0.37f, 4f, 3),
    Particle(46f, 0.73f, 5f, 2),
    Particle(76f, 0.27f, 4f, 0),
    Particle(106f, 0.55f, 5f, 1),
    Particle(142f, 0.1f, 4f, 2),
    Particle(176f, 0.43f, 5f, 0),
    Particle(156f, 0.78f, 4f, 3),
)

val snow = arrayOf(
    Particle(-170f, 0.0f, 5f, 0, 7f, 0.9f, 0.6f, 1f),
    Particle(-140f, 0.13f, 4f, 2, 9f, 0.7f, 0.8f, 0.7f),
    Particle(-112f, 0.3f, 5f, 1, 6f, 1.1f, 0.5f, 1.3f),
    Particle(-86f, 0.05f, 4f, 3, 8f, 0.8f, 1f, 0.9f),
    Particle(-58f, 0.42f, 5f, 1, 7f, 1.0f, 0.7f, 1.1f),
    Particle(-30f, 0.18f, 4f, 0, 10f, 0.6f, 0.9f, 0.8f),
    Particle(-4f, 0.55f, 6f, 1, 6f, 0.9f, 0.5f, 1.4f),
    Particle(24f, 0.34f, 4f, 3, 9f, 0.7f, 0.8f, 0.9f),
    Particle(52f, 0.68f, 5f, 2, 7f, 1.1f, 0.6f, 1.2f),
    Particle(82f, 0.22f, 4f, 0, 8f, 0.8f, 0.9f, 0.7f),
    Particle(110f, 0.5f, 5f, 1, 6f, 0.9f, 0.7f, 1.0f),
    Particle(138f, 0.08f, 4f, 2, 10f, 0.7f, 0.8f, 0.8f),
    Particle(162f, 0.75f, 5f, 3, 7f, 1.0f, 0.6f, 1.1f),
    Particle(-150f, 0.6f, 4f, 0, 8f, 0.8f, 1f, 0.9f),
)

val previewSnow = arrayOf(
    Particle(-160f, 0.0f, 4f, 0, 5f, 0.8f, 0.7f, 1f),
    Particle(-110f, 0.2f, 3f, 2, 6f, 0.9f, 0.6f, 0.8f),
    Particle(-70f, 0.42f, 4f, 1, 5f, 0.7f, 0.8f, 1.1f),
    Particle(-25f, 0.12f, 3f, 3, 6f, 1.0f, 0.7f, 0.9f),
    Particle(20f, 0.55f, 4f, 1, 5f, 0.8f, 0.6f, 1.2f),
    Particle(65f, 0.3f, 3f, 0, 6f, 0.9f, 0.8f, 0.8f),
    Particle(115f, 0.66f, 4f, 2, 5f, 0.7f, 0.7f, 1f),
    Particle(160f, 0.08f, 3f, 3, 6f, 1.0f, 0.6f, 0.9f),
)
