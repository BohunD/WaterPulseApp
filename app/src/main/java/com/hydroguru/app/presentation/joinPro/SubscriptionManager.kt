package com.hydroguru.app.presentation.joinPro

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class SubscriptionPlanPrices(
    val monthlyPrice: String = "",
    val sixMonthPrice: String = "",
    val yearlyPrice: String = "",
    val lifetimePrice: String = "",
    val sixMonthDiscountText: String = "",
    val yearlyDiscountText: String = "",
)

enum class PurchaseStatus {
    Idle,
    Success,
    Cancelled,
    Error
}

@Singleton
class SubscriptionManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private lateinit var billingClient: BillingClient

    val planPrices = MutableStateFlow(SubscriptionPlanPrices())

    val hasActiveSubscription = MutableStateFlow(false)

    private var connectionCounter = 0

    val purchaseResult = MutableStateFlow(PurchaseStatus.Idle)


    private val TAG = "SubscriptionManager"

    private var purchaseListener: ((String) -> Unit)? = null

    fun setPurchaseListener(listener: (String) -> Unit) {
        purchaseListener = listener
    }

    fun resetPurchaseStatus() {
        purchaseResult.value = PurchaseStatus.Idle
    }

    fun startBillingConnection(activity: Activity) {
        billingClient =
            BillingClient.newBuilder(activity)
                .setListener(purchaseUpdateListener)
                .enablePendingPurchases(
                    PendingPurchasesParams.newBuilder()
                        .enablePrepaidPlans()
                        .enableOneTimeProducts()
                        .build()
                )
                .enableAutoServiceReconnection()
                .build()
        startConnection()
    }

    private fun startConnection() {
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    checkOwnedSubscriptions()
                    loadProductDetails()
                }
            }

            override fun onBillingServiceDisconnected() {
                if (connectionCounter < 3) {
                    connectionCounter.inc()
                    billingClient.startConnection(this)
                }
            }
        })
    }


    fun checkOwnedSubscriptions() {
        Log.d(TAG, "Checking owned subscriptions...")

        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        ) { billingResult, purchasesList ->
            Log.d(TAG, "SUBS response code: ${billingResult.responseCode}")
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                if (purchasesList.isNotEmpty()) {
                    Log.d(TAG, "Active subscriptions found: ${purchasesList.size}")
                    purchasesList.forEach {
                        Log.d(
                            TAG,
                            "Subscription purchase: ${it.products}, state: ${it.purchaseState}, acknowledged: ${it.isAcknowledged}"
                        )
                    }
                    hasActiveSubscription.value = true
                } else {
                    Log.d(TAG, "No active subscriptions found.")
                }
            } else {
                Log.e(
                    TAG,
                    "Failed to query SUBS purchases. Response code: ${billingResult.responseCode}"
                )
            }
        }

        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        ) { billingResult, purchasesList ->
            Log.d(TAG, "INAPP response code: ${billingResult.responseCode}")
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                if (purchasesList.isNotEmpty()) {
                    Log.d(TAG, "Non-subscription purchases found: ${purchasesList.size}")
                    purchasesList.forEach {
                        Log.d(
                            TAG,
                            "In-app purchase: ${it.products}, state: ${it.purchaseState}, acknowledged: ${it.isAcknowledged}"
                        )
                    }
                    hasActiveSubscription.value = true
                } else {
                    Log.d(TAG, "No in-app purchases found.")
                }
            } else {
                Log.e(
                    TAG,
                    "Failed to query INAPP purchases. Response code: ${billingResult.responseCode}"
                )
            }
        }
    }


    private val purchaseUpdateListener = PurchasesUpdatedListener { result, purchases ->
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                Log.d(TAG, "Purchase successful: ${purchases?.map { it.products }}")
                handlePurchases(purchases)
                purchaseResult.value = PurchaseStatus.Success
            }

            BillingClient.BillingResponseCode.USER_CANCELED -> {
                Log.w(TAG, "Purchase canceled by user")
                purchaseResult.value = PurchaseStatus.Cancelled
            }

            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                Log.w(TAG, "Item already owned — checking purchases")
                handlePurchases(purchases)
                purchaseResult.value = PurchaseStatus.Success
            }

            else -> {
                Log.e(TAG, "Purchase failed: ${result.debugMessage} [code=${result.responseCode}]")
                purchaseResult.value = PurchaseStatus.Error
            }
        }
    }


    private val cachedProductDetails = mutableMapOf<String, ProductDetails>()

    fun loadProductDetails() {
        val subsIds = listOf("pro_one_month", "pro_six_month", "pro_one_year")
        val inAppIds = listOf("pro_lifetime")

        // Load subscriptions
        val subsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                subsIds.map {
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(it)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build()
                }
            )
            .build()

        billingClient.queryProductDetailsAsync(subsParams) { result, subsDetails ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                Log.d(TAG, "Loaded ${subsDetails.productDetailsList.size} SUBS products")
                subsDetails.productDetailsList.forEach {
                    Log.d(
                        TAG,
                        "SUBS: ${it.productId} - offers=${it.subscriptionOfferDetails?.size ?: 0}"
                    )
                }
                handleProductDetails(subsDetails.productDetailsList)
            } else {
                Log.e(TAG, "Failed to load SUBS: ${result.debugMessage} [${result.responseCode}]")
            }
        }

        // Load in-apps
        val inAppParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                inAppIds.map {
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(it)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                }
            )
            .build()

        billingClient.queryProductDetailsAsync(inAppParams) { result, inAppDetails ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                Log.d(TAG, "Loaded ${inAppDetails.productDetailsList.size} INAPP products")
                inAppDetails.productDetailsList.forEach {
                    Log.d(TAG, "INAPP: ${it.productId}")
                }
                handleProductDetails(inAppDetails.productDetailsList)
            } else {
                Log.e(TAG, "Failed to load INAPP: ${result.debugMessage} [${result.responseCode}]")
            }
        }
    }


    private fun handleProductDetails(productDetailsList: List<ProductDetails>) {
        var monthMicros: Long? = null
        var sixMonthMicros: Long? = null
        var yearMicros: Long? = null

        var monthlyPriceText = planPrices.value.monthlyPrice
        var sixMonthPriceText = planPrices.value.sixMonthPrice
        var yearlyPriceText = planPrices.value.yearlyPrice
        var lifetimePriceText = planPrices.value.lifetimePrice

        productDetailsList.forEach { product ->
            cachedProductDetails[product.productId] = product
            when (product.productId) {
                "pro_one_month", "pro_six_month", "pro_one_year" -> {
                    val offer = product.subscriptionOfferDetails?.firstOrNull()
                    val pricing =
                        offer?.pricingPhases?.pricingPhaseList?.firstOrNull() ?: return@forEach
                    val micros = pricing.priceAmountMicros
                    val formatted = pricing.formattedPrice

                    when (product.productId) {
                        "pro_one_month" -> {
                            monthMicros = micros
                            monthlyPriceText = formatted
                        }

                        "pro_six_month" -> {
                            sixMonthMicros = micros
                            sixMonthPriceText = formatted
                        }

                        "pro_one_year" -> {
                            yearMicros = micros
                            yearlyPriceText = formatted
                        }
                    }
                }

                "pro_lifetime" -> {
                    val oneTime = product.oneTimePurchaseOfferDetails
                    if (oneTime != null) {
                        lifetimePriceText = oneTime.formattedPrice
                        yearMicros = oneTime.priceAmountMicros
                    } else {
                        Log.e(TAG, "pro_lifetime has null oneTimePurchaseOfferDetails")
                    }
                }
            }
        }


        val (sixMonthDiscount, yearlyDiscount) = if (
            monthMicros != null && sixMonthMicros != null && yearMicros != null
        ) {
            calculateDiscounts(monthMicros, sixMonthMicros, yearMicros)
        } else {
            planPrices.value.sixMonthDiscountText to planPrices.value.yearlyDiscountText
        }

        planPrices.value = SubscriptionPlanPrices(
            monthlyPrice = monthlyPriceText,
            sixMonthPrice = sixMonthPriceText,
            yearlyPrice = yearlyPriceText,
            lifetimePrice = lifetimePriceText,
            sixMonthDiscountText = sixMonthDiscount,
            yearlyDiscountText = yearlyDiscount
        )

        Log.d(TAG, "Updated planPrices: ${planPrices.value}")
    }


    private fun calculateDiscounts(
        monthMicros: Long?,
        sixMonthMicros: Long?,
        yearMicros: Long?,
    ): Pair<String, String> {
        if (monthMicros == null || sixMonthMicros == null || yearMicros == null) {
            return "" to ""
        }

        val monthlyTotalSixMonth = monthMicros * 6
        val monthlyTotalYear = monthMicros * 12

        val sixMonthDiscountPercent =
            ((1 - sixMonthMicros.toDouble() / monthlyTotalSixMonth) * 100).toInt()
        val yearDiscountPercent = ((1 - yearMicros.toDouble() / monthlyTotalYear) * 100).toInt()

        val sixMonthText = if (sixMonthDiscountPercent > 0) "$sixMonthDiscountPercent%" else ""
        val yearText = if (yearDiscountPercent > 0) "$yearDiscountPercent%" else ""

        return sixMonthText to yearText
    }


    fun purchaseSubscription(planId: String, activity: Activity) {
        Log.d(TAG, "\n==== PURCHASE STARTED ====")
        Log.d(TAG, "Requested planId: $planId")

        val productId = when {
            planId.startsWith("pro-one-month") -> "pro_one_month"
            planId.startsWith("pro-six-month") -> "pro_six_month"
            planId.startsWith("pro-one-year") -> "pro_one_year"
            planId.startsWith("pro_lifetime") -> "pro_lifetime"
            else -> {
                Log.e(TAG, "Unknown planId: $planId")
                return
            }
        }
        Log.d(TAG, "Mapped to productId: $productId")

        val productDetails = cachedProductDetails[productId]

        if (productDetails == null) {
            Log.e(TAG, "ProductDetails for $productId not cached")
            return
        }

        if (productId == "pro_lifetime") {
            val offerToken = productDetails.oneTimePurchaseOfferDetails?.offerToken
            if (offerToken == null) {
                Log.e(TAG, "No oneTimePurchaseOfferDetails for pro_lifetime")
                return
            }
            val billingFlowParams = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(
                    listOf(
                        BillingFlowParams.ProductDetailsParams.newBuilder()
                            .setProductDetails(productDetails)
                            .setOfferToken(offerToken)
                            .build()
                    )
                )
                .build()

            val result = billingClient.launchBillingFlow(activity, billingFlowParams)
            Log.d(TAG, "launchBillingFlow result: ${result.debugMessage} (${result.responseCode})")
        } else {
            val offerDetailsList = productDetails.subscriptionOfferDetails
            if (offerDetailsList.isNullOrEmpty()) {
                Log.e(TAG, "No offerDetails for $productId")
                return
            }

            val selectedOffer = offerDetailsList.firstOrNull { offer ->
                offer.basePlanId == planId
            } ?: run {
                Log.e(TAG, "No matching offer found for offerTag = $planId")
                return
            }

            val phaseDescriptions =
                selectedOffer.pricingPhases.pricingPhaseList.joinToString("\n") { phase ->
                    "Price: ${phase.priceAmountMicros / 1_000_000.0} ${phase.priceCurrencyCode}, " +
                            "Period: ${phase.billingPeriod}, Recurrence: ${phase.recurrenceMode}"
                }
            Log.d(TAG, "Pricing phases:\n$phaseDescriptions")

            val offerToken = selectedOffer.offerToken
            val billingFlowParams = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(
                    listOf(
                        BillingFlowParams.ProductDetailsParams.newBuilder()
                            .setProductDetails(productDetails)
                            .setOfferToken(offerToken)
                            .build()
                    )
                )
                .build()

            val result = billingClient.launchBillingFlow(activity, billingFlowParams)
            Log.d(TAG, "launchBillingFlow result: ${result.debugMessage} (${result.responseCode})")
        }

        Log.d(TAG, "==== PURCHASE END ====")
    }

    private fun handlePurchases(purchases: List<Purchase?>?) {
        purchases?.forEach {
            if (it != null && it.purchaseState == Purchase.PurchaseState.PURCHASED) {
                if (!it.isAcknowledged) acknowledgePurchase(it) else makeProAccount(it)
            }
        }
    }

    private fun acknowledgePurchase(purchase: Purchase) {
        val params: AcknowledgePurchaseParams =
            AcknowledgePurchaseParams.newBuilder().setPurchaseToken(purchase.purchaseToken).build()
        billingClient.acknowledgePurchase(params, acknowledgeListener)
    }

    private val acknowledgeListener = AcknowledgePurchaseResponseListener {
        if (it.responseCode == BillingClient.BillingResponseCode.OK || it.responseCode == BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
            makeProAccount()
        }
    }

    private fun makeProAccount(purchase: Purchase? = null) {
        hasActiveSubscription.value = true
        purchaseListener?.invoke(purchase?.products?.firstOrNull() ?: "NULL")
    }
}
