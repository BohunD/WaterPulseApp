package com.hydroguru.app.presentation.mainActivity

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.nativead.NativeAd
import com.hydroguru.app.domain.models.PaywallStage
import com.hydroguru.app.domain.models.SubscriptionType
import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.domain.repository.SharedPreferencesRepository
import com.hydroguru.app.presentation.ads.AdMobBannerAdHelper
import com.hydroguru.app.presentation.ads.AdMobInterstitialAdHelper
import com.hydroguru.app.presentation.ads.AdMobNativeAdHelper
import com.hydroguru.app.presentation.ads.AdMobRewardedAdHelper
import com.hydroguru.app.presentation.ads.ConsentManager
import com.hydroguru.app.presentation.homeScreen.TAB_CALENDAR
import com.hydroguru.app.presentation.joinPro.PurchaseStatus
import com.hydroguru.app.presentation.joinPro.SubscriptionManager
import com.hydroguru.app.presentation.joinPro.SubscriptionPlanPrices
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val sharedPreferencesRepository: SharedPreferencesRepository,
    private val databaseRepository: DatabaseRepository,
) : ViewModel() {

    private val _nativeAd = MutableStateFlow<NativeAd?>(null)
    val nativeAd: StateFlow<NativeAd?> = _nativeAd.asStateFlow()
    private val nativeAdHelper = AdMobNativeAdHelper(context)

    private val _isNativeAdLoaded = MutableStateFlow(false)
    val isNativeAdLoaded: StateFlow<Boolean> = _isNativeAdLoaded.asStateFlow()


    private val interstitialAdHelper = AdMobInterstitialAdHelper(context)
    private val _isInterstitialLoaded = MutableStateFlow(false)
    val isInterstitialLoaded: StateFlow<Boolean> = _isInterstitialLoaded.asStateFlow()

    private val rewardedAdHelper = AdMobRewardedAdHelper(context)
    private val _isRewardedAdLoaded = MutableStateFlow(false)
    val isRewardedAdLoaded: StateFlow<Boolean> = _isRewardedAdLoaded.asStateFlow()

    private val _paywallStage = MutableStateFlow<PaywallStage?>(null)
    val paywallStage: StateFlow<PaywallStage?> = _paywallStage.asStateFlow()

    private val _showNotificationsAreOffDialog = MutableStateFlow(true)
    val showNotificationsAreOffDialog: StateFlow<Boolean> = _showNotificationsAreOffDialog.asStateFlow()

    var currentTab = TAB_CALENDAR

    var showReminderWarning= MutableStateFlow<Boolean>(false)

    var consentManager : MutableStateFlow<ConsentManager?> = MutableStateFlow(null)

    @Inject lateinit var subscriptionManager: SubscriptionManager

    val planPrices: StateFlow<SubscriptionPlanPrices> get() = subscriptionManager.planPrices
    val purchaseResult: StateFlow<PurchaseStatus> get() = subscriptionManager.purchaseResult

    private val _isProUser = MutableStateFlow(false)
    val isProUser: StateFlow<Boolean> = _isProUser

    fun setShowNotificationsAreOffDialog(showed: Boolean){
        _showNotificationsAreOffDialog.value = showed
    }
    init {
        getUserInfo()
        determinePaywallStage()
    }

    fun initBilling(activity: Activity) {
        subscriptionManager.startBillingConnection(activity)
    }

    fun purchase(planId: String, activity: Activity) {
        subscriptionManager.purchaseSubscription(planId, activity)
    }

    private fun determinePaywallStage() {
        val installDateStr = sharedPreferencesRepository.getInstallDateTime()
        if (installDateStr.isBlank()) {

            _paywallStage.value = null
            return
        }

        try {
            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            val installDate = LocalDateTime.parse(installDateStr, formatter)

            val daysSinceInstall = java.time.Duration.between(installDate, java.time.LocalDateTime.now()).toDays()
            Log.d("PAYWALL_STAGE2", "installDate: $installDate")

            _paywallStage.value = when {
                daysSinceInstall < 3 -> PaywallStage.LIGHT
                daysSinceInstall in 3..7 -> PaywallStage.NORMAL_NO_LIFETIME
                else -> PaywallStage.NORMAL_WITH_LIFETIME
            }

        } catch (e: Exception) {
            _paywallStage.value = null
        }
    }

    private fun getUserInfo(){
        viewModelScope.launch(Dispatchers.Main) {
            val user = databaseRepository.getUser()
            if(user!=null){
                if(user.subscriptionType == SubscriptionType.PAID){
                    _isProUser.emit(true)
                }else{
                    loadAllAds()
                }
            }else{
                loadAllAds()
            }
        }
    }

    fun refreshUserInfo(){
        viewModelScope.launch(Dispatchers.IO) {
            val user = databaseRepository.getUser()
            _isProUser.emit(user?.subscriptionType == SubscriptionType.PAID)
        }
    }

    private fun loadAllAds() {
        changeAppTheme()
        loadNativeAd()
        loadInterstitialAd()
        loadRewardedAd()
    }

    private fun changeAppTheme() {
        val mode = sharedPreferencesRepository.getAppTheme()
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    fun loadNativeAd() {
        if(!_isProUser.value) {
            Log.d("LOAD_AD_NATIVE", "")
            nativeAdHelper.loadAd("ca-app-pub-3940256099942544/2247696110") { ad ->
                _nativeAd.value = ad
                _isNativeAdLoaded.value = ad != null
            }
        }
    }

    private fun loadInterstitialAd() {
        if(!_isProUser.value) {
            Log.d("LOAD_AD_INTERSTITIAL", "")
            interstitialAdHelper.loadAd("ca-app-pub-3940256099942544/1033173712") { isLoaded ->
                _isInterstitialLoaded.value = isLoaded
            }
        }
    }

    fun showInterstitialAd(activity: Activity, onAdClosed: () -> Unit) {
        if(!_isProUser.value) {
            interstitialAdHelper.showAd(activity) {
                onAdClosed()
                _isInterstitialLoaded.value = false
                loadInterstitialAd()
            }
        }else{
            onAdClosed()
        }
    }

    fun loadRewardedAd() {
        if(!_isProUser.value) {
            Log.d("LOAD_AD_REWARDED", "")
            rewardedAdHelper.loadRewardedAd { isLoaded ->
                _isRewardedAdLoaded.value = isLoaded
            }
        }
    }

    fun showRewardedAd(activity: Activity, onRewarded: (Boolean) -> Unit) {
        if(!_isProUser.value) {
            rewardedAdHelper.showRewardedAd(activity) { wasRewarded ->
                onRewarded(wasRewarded)
                loadRewardedAd()
            }
        }else{
            onRewarded(true)
        }
    }
}
