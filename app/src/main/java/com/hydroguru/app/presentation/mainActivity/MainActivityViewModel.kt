package com.hydroguru.app.presentation.mainActivity

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.nativead.NativeAd
import com.hydroguru.app.R
import com.hydroguru.app.data.analytics.AnalyticsEvent
import com.hydroguru.app.data.analytics.AnalyticsManager
import com.hydroguru.app.domain.models.PaywallStage
import com.hydroguru.app.domain.models.SubscriptionType
import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.domain.repository.FirebaseDatabaseRepository
import com.hydroguru.app.domain.repository.SharedPreferencesRepository
import com.hydroguru.app.presentation.ads.AdMobBannerAdHelper
import com.hydroguru.app.presentation.ads.AdMobInterstitialAdHelper
import com.hydroguru.app.presentation.ads.AdMobNativeAdHelper
import com.hydroguru.app.presentation.ads.AdMobRewardedAdHelper
import com.hydroguru.app.presentation.ads.ConsentManager
import com.hydroguru.app.presentation.homeScreen.TAB_CALENDAR
import com.hydroguru.app.presentation.homeScreen.viewmodel.HomeScreenContract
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
    private val firebaseDatabaseRepository: FirebaseDatabaseRepository,
    private val analyticsManager: AnalyticsManager,
) : ViewModel() {

    private val _nativeAd = MutableStateFlow<NativeAd?>(null)
    val nativeAd: StateFlow<NativeAd?> = _nativeAd.asStateFlow()
    private val nativeAdHelper = AdMobNativeAdHelper(context)

    private val _nativeAdBig = MutableStateFlow<NativeAd?>(null)
    val nativeAdBig: StateFlow<NativeAd?> = _nativeAdBig.asStateFlow()
    private val _isLoadingNativeAd = MutableStateFlow(false)
    val isLoadingNativeAd: StateFlow<Boolean> = _isLoadingNativeAd.asStateFlow()
    private val nativeAdHelperBig = AdMobNativeAdHelper(context)
    private val _isLoadingNativeAdBig = MutableStateFlow(false)
    val isLoadingNativeAdBig: StateFlow<Boolean> = _isLoadingNativeAdBig.asStateFlow()

    private val _isNativeAdLoaded = MutableStateFlow(false)
    val isNativeAdLoaded: StateFlow<Boolean> = _isNativeAdLoaded.asStateFlow()

    private val _isNativeAdLoadedBig = MutableStateFlow(false)
    val isNativeAdLoadedBig: StateFlow<Boolean> = _isNativeAdLoadedBig.asStateFlow()


    private val interstitialAdHelper = AdMobInterstitialAdHelper(context)
    private val _isInterstitialLoaded = MutableStateFlow(false)
    val isInterstitialLoaded: StateFlow<Boolean> = _isInterstitialLoaded.asStateFlow()
    private val _isLoadingInterstitial = MutableStateFlow(false)
    val isLoadingInterstitial: StateFlow<Boolean> = _isLoadingInterstitial.asStateFlow()

    private val rewardedAdHelper = AdMobRewardedAdHelper(context)
    private val _isRewardedAdLoaded = MutableStateFlow(false)
    val isRewardedAdLoaded: StateFlow<Boolean> = _isRewardedAdLoaded.asStateFlow()

    private val _isLoadingRewardedAd = MutableStateFlow(false)
    val isLoadingRewardedAd: StateFlow<Boolean> = _isLoadingRewardedAd.asStateFlow()

    private val _paywallStage = MutableStateFlow<PaywallStage?>(null)
    val paywallStage: StateFlow<PaywallStage?> = _paywallStage.asStateFlow()

    private val _showNotificationsAreOffDialog = MutableStateFlow(true)
    val showNotificationsAreOffDialog: StateFlow<Boolean> =
        _showNotificationsAreOffDialog.asStateFlow()

    var currentTab = TAB_CALENDAR

    var showReminderWarning = MutableStateFlow<Boolean>(false)

    var consentManager: MutableStateFlow<ConsentManager?> = MutableStateFlow(null)

    @Inject
    lateinit var subscriptionManager: SubscriptionManager

    val planPrices: StateFlow<SubscriptionPlanPrices> get() = subscriptionManager.planPrices
    val purchaseResult: StateFlow<PurchaseStatus> get() = subscriptionManager.purchaseResult

    private val _isProUser = MutableStateFlow(false)
    val isProUser: StateFlow<Boolean> = _isProUser

    fun setShowNotificationsAreOffDialog(showed: Boolean) {
        _showNotificationsAreOffDialog.value = showed
    }

    init {
        getUserInfo()
        determinePaywallStage()
    }

    fun saveNotificationReacted(){
        sharedPreferencesRepository.saveNotificationReactedTimes()
    }

    fun initBilling(activity: Activity) {
        viewModelScope.launch {
            subscriptionManager.hasActiveSubscription.collect { isPro ->
                val trialEndDateStr = sharedPreferencesRepository.getTrialEndDate()
                val now = LocalDateTime.now()
                val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

                val subscriptionType = when {
                    trialEndDateStr.isNotBlank() -> {
                        val trialEndDate = LocalDateTime.parse(trialEndDateStr, formatter)
                        if (trialEndDate.isAfter(now) || isPro) SubscriptionType.PAID else SubscriptionType.FREE
                    }

                    isPro -> SubscriptionType.PAID
                    else -> SubscriptionType.FREE
                }

                _isProUser.value = subscriptionType == SubscriptionType.PAID
                databaseRepository.getUser()?.let {
                    databaseRepository.updateUser(it.copy(subscriptionType = subscriptionType))
                    val isUserLoggedIn = firebaseDatabaseRepository.isUserLoggedIn()
                    if (isUserLoggedIn) {
                        firebaseDatabaseRepository.saveUserInfo(it.copy(subscriptionType = subscriptionType))
                    }
                }
            }
        }
        subscriptionManager.startBillingConnection(activity)
        subscriptionManager.setPurchaseListener {
            trackPurchase(AnalyticsEvent.AdPlace.PRO_SCREEN, it, true)
        }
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

            val daysSinceInstall =
                java.time.Duration.between(installDate, java.time.LocalDateTime.now()).toDays()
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

    private fun getUserInfo() {
        viewModelScope.launch(Dispatchers.Main) {
            val language = sharedPreferencesRepository.getLanguage()
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(language.languageCode))

            val user = databaseRepository.getUser()
            if (user != null) {
                if (user.subscriptionType == SubscriptionType.PAID) {
                    _isProUser.emit(true)
                } else {
                    changeAppTheme()
                }
            } else {
                changeAppTheme()
            }
        }
    }

    fun refreshUserInfo() {
        viewModelScope.launch(Dispatchers.IO) {
            val user = databaseRepository.getUser()
            _isProUser.emit(user?.subscriptionType == SubscriptionType.PAID)
        }
    }


    public fun loadAds() {
        if (_isProUser.value) return
        loadNativeAd()
        loadNativeAdBig()
        loadInterstitialAd()
        loadRewardedAd()
    }

    private fun changeAppTheme() {
        val mode = sharedPreferencesRepository.getAppTheme()
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    fun loadNativeAd() {
        if (_isProUser.value) return

        if (_isNativeAdLoaded.value || _isLoadingNativeAd.value) {
            Log.d("NativeAdSmall", "Loading native SKIPPED")
            return
        }

        _isLoadingNativeAd.value = true

        nativeAdHelperBig.loadAd(
            currentTag = "NativeAdSmall",
            adUnitId = context.getString(R.string.admob_native_small_id)
        ) { ad ->
            Log.w("NativeAdSmall", "loaded: ${ad?.responseInfo?.responseId}")
            _nativeAd.value = ad
            _isNativeAdLoaded.value = ad != null
            _isLoadingNativeAd.value = false
        }
    }

    fun trackAdShown(place: AnalyticsEvent.AdPlace, type: AnalyticsEvent.AdType) {
        analyticsManager.trackAdShown(place, type)
    }

    fun trackPurchase(
        place: AnalyticsEvent.AdPlace,
        purchaseId: String,
        isPurchaseDone: Boolean = false,
    ) {
        analyticsManager.trackPurchase(place, purchaseId, isPurchaseDone)
    }

    fun trackWaterIntake() {
        analyticsManager.logWaterIntake()
    }


    fun useNativeAd() {
        _isNativeAdLoaded.value = false
    }

    fun useNativeAdBig() {
        _isNativeAdLoadedBig.value = false
    }

    fun loadNativeAdBig() {
        if (_isProUser.value) return

        if (_isNativeAdLoadedBig.value || _isLoadingNativeAdBig.value) {
            Log.d("NativeAdBig", "Loading native SKIPPED")
            return
        }

        _isLoadingNativeAdBig.value = true

        nativeAdHelperBig.loadAd(
            currentTag = "NativeAdBig",
            adUnitId = context.getString(R.string.admob_native_big_id)
        ) { ad ->
            _nativeAdBig.value = ad
            _isNativeAdLoadedBig.value = ad != null
            _isLoadingNativeAdBig.value = false
        }
    }


    fun loadInterstitialAd() {
        if (_isProUser.value) return

        if (_isInterstitialLoaded.value || _isLoadingInterstitial.value) {
            Log.d("InterstitialAd", "Skipped: already loaded or loading")
            return
        }

        _isLoadingInterstitial.value = true
        Log.d("InterstitialAd", "Start loading interstitial ad")

        interstitialAdHelper.loadAd(context.getString(R.string.admob_interstitial_id)) { isSuccess ->
            _isInterstitialLoaded.value = isSuccess
            _isLoadingInterstitial.value = false
            Log.d("InterstitialAd", "Loading finished. Success = $isSuccess")
        }
    }


    fun showInterstitialAd(activity: Activity, onAdClosed: () -> Unit) {
        if (!_isProUser.value) {
            interstitialAdHelper.showAd(activity) {
                onAdClosed()
                _isInterstitialLoaded.value = false
                loadInterstitialAd()
            }
        } else {
            onAdClosed()
        }
    }

    fun loadRewardedAd() {
        if (_isProUser.value) return

        if (_isRewardedAdLoaded.value || _isLoadingRewardedAd.value) {
            Log.d("RewardAd", "Skipped: already loaded or loading in progress")
            return
        }

        Log.d("RewardAd", "Start loading rewarded ad")
        _isLoadingRewardedAd.value = true

        rewardedAdHelper.loadRewardedAd { isLoaded ->
            Log.d("RewardAd", "Finished rewarded ad: $isLoaded")
            _isRewardedAdLoaded.value = isLoaded
            _isLoadingRewardedAd.value = false
        }
    }

    fun showRewardedAd(activity: Activity, onRewarded: (Boolean) -> Unit) {
        if (!_isProUser.value) {
            rewardedAdHelper.showRewardedAd(activity) { wasRewarded ->
                onRewarded(wasRewarded)
                _isRewardedAdLoaded.value = false
                loadRewardedAd()
            }
        } else {
            onRewarded(true)
        }
    }
}
