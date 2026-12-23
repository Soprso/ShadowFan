package com.shadowstudiolabs.shadowfan

import android.app.Application
import android.os.Bundle
import android.os.SystemClock
import androidx.lifecycle.Lifecycle
import androidx.activity.ComponentActivity
import java.lang.ref.WeakReference
import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.*
import com.google.android.gms.ads.rewarded.*
import kotlinx.coroutines.flow.MutableStateFlow

class Rewards(private val app: Application) {
    val busy = MutableStateFlow(false)
    val error = MutableStateFlow<ShopItem?>(null)
    private var ready: RewardedAd? = null
    private var loadedAt = 0L
    private var initialized = false

    fun preload() = load(null)

    private fun load(onResult: ((Boolean) -> Unit)?) {
        if (busy.value || (ready != null && SystemClock.elapsedRealtime() - loadedAt < 3_600_000)) return
        ready = null
        busy.value = true
        if (!initialized) {
            initialized = true
            MobileAds.initialize(app) {}
        }
        val request = AdRequest.Builder()
            .addNetworkExtrasBundle(AdMobAdapter::class.java, Bundle().apply { putString("npa", "1") })
            .build()
        RewardedAd.load(app, app.getString(R.string.reward_unit), request, object : RewardedAdLoadCallback() {
            override fun onAdLoaded(ad: RewardedAd) {
                ready = ad
                loadedAt = SystemClock.elapsedRealtime()
                busy.value = false
                onResult?.invoke(true)
            }
            override fun onAdFailedToLoad(reason: LoadAdError) {
                busy.value = false
                onResult?.invoke(false)
            }
        })
    }

    fun <T : ShopItem> watch(activity: ComponentActivity, item: T, grant: (T) -> Unit) {
        if (busy.value) return
        val ad = ready
        if (ad == null || SystemClock.elapsedRealtime() - loadedAt >= 3_600_000) {
            val host = WeakReference(activity)
            error.value = null
            load { success ->
                val screen = host.get()
                if (!success) error.value = item
                else if (screen?.lifecycle?.currentState == Lifecycle.State.RESUMED && skinsTab == (item is Skin)) {
                    watch(screen, item, grant)
                }
            }
            return
        }
        ready = null
        busy.value = true
        error.value = null
        var canGrant = true
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                canGrant = false
                busy.value = false
                preload()
            }
            override fun onAdFailedToShowFullScreenContent(reason: AdError) {
                canGrant = false
                busy.value = false
                error.value = item
                preload()
            }
        }
        ad.show(activity) {
            if (canGrant) {
                canGrant = false
                grant(item)
            }
        }
    }

    var skinsTab: Boolean? = null
}
