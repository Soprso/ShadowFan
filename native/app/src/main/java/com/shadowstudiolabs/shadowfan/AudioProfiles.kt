package com.shadowstudiolabs.shadowfan

/** Points correspond to the shared motor velocity at rest and levels 1..5. */
internal class AudioProfile(
    val resource: Int,
    val rate: FloatArray,
    val pitch: FloatArray,
    val volume: FloatArray,
    val airflow: FloatArray? = null
) {
    fun at(curve: FloatArray, velocity: Float): Float {
        var hi = 1
        while (hi < speeds.lastIndex && velocity > speeds[hi]) hi++
        val lo = hi - 1
        val t = (velocity - speeds[lo]) / (speeds[hi] - speeds[lo])
        return curve[lo] + t * (curve[hi] - curve[lo])
    }
}

private fun original(resource: Int): AudioProfile {
    val rate = floatArrayOf(.55f, .55f, .7f, .82f, .92f, 1f)
    return AudioProfile(resource, rate, rate, floatArrayOf(0f, .2f, .31f, .43f, .56f, .7f))
}

internal val audioProfiles = mapOf(
    Skin.Classic.id to original(R.raw.fanlevel5),
    Skin.Frost.id to original(R.raw.frost),
    Skin.Furnace.id to original(R.raw.furnace),
    Skin.Infinity.id to AudioProfile(
        R.raw.infinity_air,
        rate = floatArrayOf(.92f, .94f, .96f, .98f, .99f, 1f),
        pitch = floatArrayOf(.98f, .985f, .99f, .995f, .998f, 1f),
        volume = floatArrayOf(0f, .21f, .32f, .43f, .56f, .69f),
        airflow = floatArrayOf(.76f, .82f, .86f, .91f, .96f, 1f)
    ),
    Skin.Titanium.id to AudioProfile(
        R.raw.titanium_storm,
        rate = floatArrayOf(.71f, .76f, .81f, .87f, .93f, 1f),
        pitch = floatArrayOf(.75f, .79f, .84f, .89f, .94f, 1f),
        volume = floatArrayOf(0f, .21f, .32f, .44f, .57f, .7f),
        airflow = floatArrayOf(.54f, .64f, .72f, .82f, .91f, 1f)
    ),
    Skin.Cosmic.id to AudioProfile(
        R.raw.cosmic_vortex,
        rate = floatArrayOf(.76f, .80f, .85f, .90f, .95f, 1f),
        pitch = floatArrayOf(.82f, .86f, .89f, .93f, .97f, 1f),
        volume = floatArrayOf(0f, .21f, .32f, .43f, .56f, .69f),
        airflow = floatArrayOf(.61f, .72f, .79f, .86f, .93f, 1f)
    )
)
