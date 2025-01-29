package com.waterpulse.app.presentation.ads

import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

class AdMobBannerAdHelper(private val context: Context) {
    fun loadBannerAd(adUnitId: String, onAdLoaded: () -> Unit): AdView {
        val adView = AdView(context).apply {
            this.adUnitId = adUnitId
            this.setAdSize(AdSize.BANNER)
        }

        val adRequest = AdRequest.Builder().build()
        adView.loadAd(adRequest)

        adView.adListener = object : com.google.android.gms.ads.AdListener() {
            override fun onAdLoaded() {
                Log.d("AdMobBannerAdHelper", "Banner ad loaded successfully")
                onAdLoaded()
            }

            override fun onAdFailedToLoad(error: com.google.android.gms.ads.LoadAdError) {
                Log.e("AdMobBannerAdHelper", "Banner ad failed to load: ${error.message}")
            }
        }
        return adView
    }
}
