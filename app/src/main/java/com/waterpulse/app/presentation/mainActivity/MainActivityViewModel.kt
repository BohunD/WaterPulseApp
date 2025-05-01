package com.waterpulse.app.presentation.mainActivity

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.ViewModel
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.nativead.NativeAd
import com.waterpulse.app.domain.repository.SharedPreferencesRepository
import com.waterpulse.app.presentation.ads.AdMobBannerAdHelper
import com.waterpulse.app.presentation.ads.AdMobInterstitialAdHelper
import com.waterpulse.app.presentation.ads.AdMobNativeAdHelper
import com.waterpulse.app.presentation.ads.AdMobRewardedAdHelper
import com.waterpulse.app.presentation.ads.ConsentManager
import com.waterpulse.app.presentation.homeScreen.TAB_CALENDAR
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val sharedPreferencesRepository: SharedPreferencesRepository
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

    private val bannerAdHelper = AdMobBannerAdHelper(context)
    private val _isBannerAdLoaded = MutableStateFlow(false)
    val isBannerAdLoaded: StateFlow<Boolean> = _isBannerAdLoaded.asStateFlow()
    private val _bannerAd = MutableStateFlow<AdView?>(null)
    val bannerAd: StateFlow<AdView?> = _bannerAd.asStateFlow()

    private val _showNotificationsAreOffDialog = MutableStateFlow(true)
    val showNotificationsAreOffDialog: StateFlow<Boolean> = _showNotificationsAreOffDialog.asStateFlow()

    var currentTab = TAB_CALENDAR

    var showReminderWarning= MutableStateFlow<Boolean>(false)

    var consentManager : MutableStateFlow<ConsentManager?> = MutableStateFlow(null)

    fun setShowNotificationsAreOffDialog(showed: Boolean){
        _showNotificationsAreOffDialog.value = showed
    }
    init {
        loadAllAds()
    }

    private fun loadAllAds() {
        changeAppTheme()
        loadNativeAd()
        loadInterstitialAd()
        loadRewardedAd()
        loadBannerAd()
    }

    private fun changeAppTheme() {
        val mode = sharedPreferencesRepository.getAppTheme()
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    fun loadNativeAd() {
        Log.d("LOAD_AD_NATIVE", "")
        nativeAdHelper.loadAd("ca-app-pub-3940256099942544/2247696110") { ad ->
            _nativeAd.value = ad
        }
    }

    private fun loadInterstitialAd() {
        interstitialAdHelper.loadAd("ca-app-pub-3940256099942544/1033173712") { isLoaded ->
            _isInterstitialLoaded.value = isLoaded
        }
    }

    fun showInterstitialAd(activity: Activity, onAdClosed: () -> Unit) {
        interstitialAdHelper.showAd(activity) {
            onAdClosed()
            _isInterstitialLoaded.value = false
            loadInterstitialAd()
        }
    }

    fun loadRewardedAd() {
        rewardedAdHelper.loadRewardedAd { isLoaded ->
            _isRewardedAdLoaded.value = isLoaded
        }
    }

    fun showRewardedAd(activity: Activity, onRewarded: (Boolean) -> Unit) {
        rewardedAdHelper.showRewardedAd(activity) { wasRewarded ->
            onRewarded(wasRewarded)
            loadRewardedAd()
        }
    }

    fun loadBannerAd() {
        val adUnitId = "ca-app-pub-3940256099942544/9214589741"
        _bannerAd.value = bannerAdHelper.loadBannerAd(adUnitId) {
            _isBannerAdLoaded.value = true
        }
    }
}
