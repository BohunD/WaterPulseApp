package com.hydroguru.app.presentation.ads

import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions

class AdMobNativeAdHelper(private val context: Context) {
    private var nativeAd: NativeAd? = null
    private var tag = "AdMobNativeAdHelper"

    fun loadAd(currentTag: String, adUnitId: String, onLoadingFinished: (NativeAd?) -> Unit) {
        tag = currentTag
        Log.d(tag, "Loading native ad with unit ID: $adUnitId")
        val adLoader = AdLoader.Builder(context, adUnitId)
            .forNativeAd { ad: NativeAd ->
                Log.d(tag, "Native ad loaded successfully")
                nativeAd = ad
                onLoadingFinished(ad)
            }
            .withAdListener(object : AdListener() {
                override fun onAdFailedToLoad(error: com.google.android.gms.ads.LoadAdError) {
                    Log.e(tag, "Native ad failed to load: ${error.message}")
                    nativeAd = null
                    onLoadingFinished(null)
                }
            })
            .withNativeAdOptions(NativeAdOptions.Builder().build())
            .build()

        adLoader.loadAd(AdRequest.Builder().build())
    }

    fun getNativeAd(): NativeAd? = nativeAd
}
