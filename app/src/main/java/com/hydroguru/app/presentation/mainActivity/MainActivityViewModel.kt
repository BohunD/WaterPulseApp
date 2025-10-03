package com.hydroguru.app.presentation.mainActivity

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import com.google.android.gms.ads.nativead.NativeAd
import com.hydroguru.app.R
import com.hydroguru.app.data.analytics.AnalyticsEvent
import com.hydroguru.app.data.analytics.AnalyticsManager
import com.hydroguru.app.data.healthconnect.GoalReason
import com.hydroguru.app.domain.models.AppSettings
import com.hydroguru.app.domain.models.DailyGoal
import com.hydroguru.app.domain.models.GetProPlace
import com.hydroguru.app.domain.models.LoginSource
import com.hydroguru.app.domain.models.Notification
import com.hydroguru.app.domain.models.PaywallStage
import com.hydroguru.app.domain.models.PushAction
import com.hydroguru.app.domain.models.PushType
import com.hydroguru.app.domain.models.Record
import com.hydroguru.app.domain.models.SharePlace
import com.hydroguru.app.domain.models.Sound
import com.hydroguru.app.domain.models.SubscriptionType
import com.hydroguru.app.domain.models.TipInfo
import com.hydroguru.app.domain.models.User
import com.hydroguru.app.domain.models.UserType
import com.hydroguru.app.domain.repository.DatabaseRepository
import com.hydroguru.app.domain.repository.FirebaseDatabaseRepository
import com.hydroguru.app.domain.repository.SharedPreferencesRepository
import com.hydroguru.app.presentation.ads.AdMobInterstitialAdHelper
import com.hydroguru.app.presentation.ads.AdMobNativeAdHelper
import com.hydroguru.app.presentation.ads.AdMobRewardedAdHelper
import com.hydroguru.app.presentation.ads.ConsentManager
import com.hydroguru.app.presentation.homeScreen.TAB_CALENDAR
import com.hydroguru.app.presentation.joinPro.PurchaseStatus
import com.hydroguru.app.presentation.joinPro.SubscriptionManager
import com.hydroguru.app.presentation.joinPro.SubscriptionPlanPrices
import com.hydroguru.app.presentation.welcomePage.LanguageModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
open class MainActivityViewModel @Inject constructor(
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
                Duration.between(installDate, LocalDateTime.now()).toDays()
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

/*class PreviewMainViewModel(val context: Context) : MainActivityViewModel(
    context = context,
    sharedPreferencesRepository =  object : SharedPreferencesRepository {
    override fun saveDefaultWaterVolume(volume: Int) {}
    override fun getDefaultWaterVolume(): Int = 250

    override fun saveAppTheme(appTheme: Int) {}
    override fun getAppTheme(): Int = AppCompatDelegate.MODE_NIGHT_NO

    override fun saveNextReminder(reminder: Long) {}
    override fun getNextReminder(): Long = 0L

    override fun saveGoalAchievedDate(date: String) {}
    override fun getGoalAchievedDate(): String = ""

    override fun saveHalfGoalAchievedDate(date: String) {}
    override fun getHalfGoalAchievedDate(): String = ""

    override fun setDefaultData() {}
    override fun setIsPurchased(purchased: Boolean) {}
    override fun getIsPurchased(): Boolean = false

    override fun saveTrialEndDate(date: String) {}
    override fun getTrialEndDate(): String = ""

    override fun saveNotLoggedInNotificationHiddenTime(dateTime: String) {}
    override fun getNotLoggedInNotificationHiddenTime(): String = ""

    override fun saveDoNotShowAfterTwoIntakesDialog() {}
    override fun getDoNotShowAfterTwoIntakesDialog(): Boolean = false

    override fun saveSalesDialogShownDate(date: String) {}
    override fun getSalesDialogShownDate(): String = ""

    override fun saveGetMoreInsightsShownDate(date: String) {}
    override fun getGetMoreInsightsShownDate(): String = ""

    override fun saveTipsJson(json: String) {}
    override fun getTipsJson(): String = "[]"

    override fun setWelcomePageShowed(showed: Boolean) {}
    override fun getWelcomePageShowed(): Boolean = true

    override fun saveOnboardingAnswersJson(json: String) {}
    override fun getOnboardingAnswersJson(): String = ""

    override fun saveChallengeFinishedDialogShowed(showed: Boolean) {}
    override fun getChallengeFinishedDialogShowed(): Boolean = false

    override fun saveMuteNotificationsDuration(duration: String) {}
    override fun getMuteNotificationsDuration(): String = "0"

    override fun saveUserRatedUs(rated: Boolean) {}
    override fun getUserRatedUs(): Boolean = false

    override fun saveInstallDateTime(dateTime: String) {}
    override fun getInstallDateTime(): String = ""

    override fun saveWidgetVolume(volume: Int) {}
    override fun getWidgetVolume(): Int = 0

    override fun saveHydrationChallengeNotificationShowedDate(date: LocalDate) {}
    override fun getHydrationChallengeNotificationShowedDate(): LocalDate? = null

    override fun clearData() {}

    override fun save7DaysNotificationSent() {}
    override fun get7DaysNotificationSent(): Boolean = false

    override fun saveUserViewedMainScreen() {}
    override fun getUserViewedMainScreen(): Boolean = false

    override fun saveLanguage(language: LanguageModel) {}
    override fun getLanguage(): LanguageModel = LanguageModel.ENGLISH

    override fun saveNotificationReceivedTimes() {}
    override fun getNotificationReceivedTimes(): Int = 0

    override fun saveNotificationReactedTimes() {}
    override fun getNotificationReactedTimes(): Int = 0
        override fun saveGoalReasons(reasons: List<GoalReason>) {
            TODO("Not yet implemented")
        }

        override fun getGoalReasons(): List<GoalReason> {
            TODO("Not yet implemented")
        }

        override fun saveFactorEnabled(factor: String, enabled: Boolean) {
            TODO("Not yet implemented")
        }

        override fun getFactorEnabled(factor: String): Boolean {
            TODO("Not yet implemented")
        }
    },

databaseRepository = object : DatabaseRepository {
    override suspend fun addRecord(entity: Record) {}
    override suspend fun getAllRecords(): List<Record>? = emptyList()
    override suspend fun removeLastRecord() {}
    override suspend fun removeRecord(record: Record) {}
    override suspend fun getLastRecord(): Record = Record(0, 0.toString(), LocalDateTime.now().toString())
    override suspend fun getRecordsForWeek(startOfWeek: String, endOfWeek: String): List<Record> = emptyList()
    override suspend fun getRecordsForMonth(year: String, month: String): List<Record> = emptyList()
    override suspend fun hasRecords(): Boolean = false
    override suspend fun getRecordsForDay(date: LocalDateTime): List<Record> = emptyList()
    override suspend fun getRecordsForQuarter(date: LocalDateTime): List<Record> = emptyList()
    override suspend fun getRecordsForYear(date: LocalDateTime): List<Record> = emptyList()
    override suspend fun deleteAllRecords() {}
    override suspend fun addUser(entity: User) {}
    override suspend fun getUser(): User? = null
    override suspend fun updateUser(user: User) {}
    override suspend fun addAppSettings(entity: AppSettings) {}
    override suspend fun getAppSettings(): AppSettings? = null
    override suspend fun updateAppSettings(settings: AppSettings) {}
    override suspend fun clearLocalDB() {}
    override suspend fun saveSound(sound: Sound) {}
    override suspend fun getSound(): Sound? = null
    override suspend fun addCustomSoundToList(sound: Sound) {}
    override suspend fun getCustomSoundsList(): List<Sound> = emptyList()
    override suspend fun addTip(tip: TipInfo) {}
    override suspend fun getAllTips(): List<TipInfo> = emptyList()
    override suspend fun deleteTipById(id: Int) {}
    override suspend fun clearTips() {}
    override suspend fun updateTip(tip: TipInfo) {}
    override suspend fun addNotification(notification: Notification) {}
    override suspend fun updateNotification(notification: Notification) {}
    override suspend fun deleteNotification(notification: Notification) {}
    override suspend fun observeNotifications(): Flow<List<Notification>> = flowOf(emptyList())
    override suspend fun getAllNotifications(): List<Notification> = emptyList()
    override suspend fun getDailyGoals(): List<DailyGoal> = emptyList()
    override suspend fun getDailyGoalForDate(date: LocalDate): DailyGoal? = null
    override suspend fun insertDailyGoal(dailyGoal: DailyGoal) {}
    override suspend fun insertAutoDailyGoal() {}
},
    firebaseDatabaseRepository = object : FirebaseDatabaseRepository {
        override suspend fun saveUserInfo(userInfo: User) {
        }

        override suspend fun updateUser(user: User) {
        }

        override suspend fun saveRecord(record: Record) {
        }

        override suspend fun getRecords(): List<Record> {
            return listOf(
                Record(
                    id = 0,
                    clientRecordId = "",
                    healthConnectRecordId = "",
                    volume = 500,
                    dateTime = "12.05.2025"
                )
            )
        }

        override suspend fun getUserInfo(): User? {
            return User(
                id = "0",
                username = "Username",
                email = "Email@gmail.com",
                photoUrl = "",
                age = 20,
                weight = 65,
                dailyGoal = 1500,
                userType = UserType.GUEST,
                subscriptionType = SubscriptionType.FREE,
                accountCreatedDateTime = "12.12.2025",
                accountUpdatedDateTime = "13.12.2025",
            )
        }

        override fun isUserLoggedIn(): Boolean = false

        override suspend fun deleteLastRecord() {
        }

        override suspend fun deleteRecord(record: Record) {
        }

        override suspend fun deleteAllRecords() {
        }

        override suspend fun getAppSettings(): AppSettings? {
            return AppSettings(
                id = 0,
                notificationsEnabled = false,
                notificationsIntervalMillis = 36000000,
                notificationsStart = "12:00",
                notificationsEnd = "18:00",
                customNotificationMessage = "custom message",
                selectedSoundJson = "SOund345",
                customSoundsJsonList = ""
            )
        }

        override suspend fun saveAppSettings(appSettings: AppSettings) {
        }

        override suspend fun updateAppSettings(appSettings: AppSettings) {
        }

        override suspend fun deleteAllUserData() {
        }
    },
    analyticsManager = object : AnalyticsManager {
        override fun logShareClick(place: SharePlace) {
        }

        override fun logTipClick(id: String) {
        }

        override fun logTipUnlock(id: String) {
        }

        override fun logWaterIntake() {
        }

        override fun logGetProClick(place: GetProPlace) {
        }

        override fun trackAdShown(place: AnalyticsEvent.AdPlace, type: AnalyticsEvent.AdType) {
        }

        override fun trackPurchase(
            place: AnalyticsEvent.AdPlace,
            purchaseId: String,
            isPurchaseDone: Boolean,
        ) {
        }

        override fun logBuyClick(subscriptionId: String, place: GetProPlace) {
        }

        override fun logStartSession(isChallengeActive: Boolean) {
        }

        override fun logLogin(source: LoginSource) {
        }

        override fun logPushAction(action: PushAction, type: PushType) {
        }

        override fun logPushPermission(success: Boolean) {
        }
    }
)*/
