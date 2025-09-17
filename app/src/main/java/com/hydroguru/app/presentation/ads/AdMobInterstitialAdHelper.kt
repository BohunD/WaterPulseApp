package com.hydroguru.app.presentation.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError

class AdMobInterstitialAdHelper(private val context: Context) {

    private var interstitialAd: InterstitialAd? = null
    private val tag = "InterstitialAd"

    fun loadAd(adUnitId: String, onLoadingFinished: (Boolean) -> Unit) {
        Log.d(tag, "Loading ad with unit ID: $adUnitId")
        val adRequest = AdRequest.Builder().build()

        InterstitialAd.load(context, adUnitId, adRequest, object : InterstitialAdLoadCallback() {
            override fun onAdLoaded(ad: InterstitialAd) {
                Log.d(tag, "Ad loaded successfully")
                interstitialAd = ad
                onLoadingFinished(true)
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                Log.e(tag, "Ad failed to load: ${error.message}")
                interstitialAd = null
                onLoadingFinished(false)
            }
        })
    }

    fun showAd(activity: Activity, onAdClosed: () -> Unit) {
        if (interstitialAd != null) {
            interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d(tag, "Ad dismissed")
                    interstitialAd = null
                    onAdClosed()
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    Log.e(tag, "Ad failed to show: ${error.message}")
                    interstitialAd = null
                }

                override fun onAdShowedFullScreenContent() {
                    Log.d(tag, "Ad showed full screen content")
                    interstitialAd = null
                }
            }
            Log.d(tag, "Showing ad")
            interstitialAd?.show(activity)
        } else {
            onAdClosed()
            Log.d(tag, "Ad is not ready to be shown")
        }
    }
}
