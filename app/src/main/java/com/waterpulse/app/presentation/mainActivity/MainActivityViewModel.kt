package com.waterpulse.app.presentation.mainActivity

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.android.gms.ads.nativead.NativeAd
import com.waterpulse.app.presentation.ads.AdMobInterstitialAdHelper
import com.waterpulse.app.presentation.ads.AdMobNativeAdHelper
import com.waterpulse.app.presentation.ads.AdMobRewardedAdHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _nativeAd = MutableStateFlow<NativeAd?>(null)
    val nativeAd: StateFlow<NativeAd?> = _nativeAd.asStateFlow()
    private val nativeAdHelper = AdMobNativeAdHelper(context)

    private val interstitialAdHelper = AdMobInterstitialAdHelper(context)
    private val _isInterstitialLoaded = MutableStateFlow(false)
    val isInterstitialLoaded: StateFlow<Boolean> = _isInterstitialLoaded.asStateFlow()

    private val rewardedAdHelper = AdMobRewardedAdHelper(context)
    private val _isRewardedAdLoaded = MutableStateFlow(false)
    val isRewardedAdLoaded: StateFlow<Boolean> = _isRewardedAdLoaded.asStateFlow()

    init {
        loadAllAds()
    }

    private fun loadAllAds() {
        loadNativeAd()
        loadInterstitialAd()
        loadRewardedAd()
    }

    private fun loadNativeAd() {
        Log.d("LOAD_AD_NATIVE", "")
        nativeAdHelper.loadAd("ca-app-pub-3940256099942544/2247696110") { ad ->
            _nativeAd.value = ad
        }
    }

    private fun loadInterstitialAd() {
        Log.d("LOAD_AD_INTERSTITIAL", "")
        interstitialAdHelper.loadAd("ca-app-pub-3940256099942544/1033173712") { isLoaded ->
            _isInterstitialLoaded.value = isLoaded
            Log.d("LOAD_AD_INTERSTITIAL_LOADED", isLoaded.toString())

        }
    }

    fun showInterstitialAd(activity: android.app.Activity, onAdClosed: () -> Unit) {
        interstitialAdHelper.showAd(activity) {
            onAdClosed()
            _isInterstitialLoaded.value = false
            loadInterstitialAd()
        }
    }

    fun loadRewardedAd() {
        Log.d("LOAD_AD_REWARDED", "")
        rewardedAdHelper.loadRewardedAd { isLoaded ->
            _isRewardedAdLoaded.value = isLoaded
        }
    }

    fun showRewardedAd(activity: android.app.Activity, onRewarded: (Boolean) -> Unit) {
        Log.d("LOAD_SHOW_REWARDED", "")
        rewardedAdHelper.showRewardedAd(activity) { wasRewarded ->
            Log.d("LOAD_SHOW_REWARDE2", "")

            onRewarded(wasRewarded)
            loadRewardedAd()
        }
    }
}
