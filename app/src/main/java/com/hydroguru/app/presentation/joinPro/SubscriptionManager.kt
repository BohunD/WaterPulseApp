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
    val yearlyDiscountText: String = ""
)
enum class PurchaseStatus {
    Idle,
    Success,
    Cancelled,
    Error
}
@Singleton
class SubscriptionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private lateinit var billingClient: BillingClient

    val planPrices = MutableStateFlow(SubscriptionPlanPrices())

    val hasActiveSubscription = MutableStateFlow(false)

    fun startBillingConnection(activity: Activity, onReady: () -> Unit = {}) {
        billingClient = BillingClient.newBuilder(activity)
            .setListener(purchaseUpdateListener)
            .enablePendingPurchases()
            .build()

        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    loadAllSubscriptions()
                    onReady()
                    billingClient.queryPurchasesAsync(
                        QueryPurchasesParams.newBuilder()
                            .setProductType(BillingClient.ProductType.SUBS)
                            .build()
                    ) { result, purchases ->
                        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                            hasActiveSubscription.value = purchases.any { it.purchaseState == Purchase.PurchaseState.PURCHASED }
                        }
                    }

                    billingClient.queryPurchasesAsync(
                        QueryPurchasesParams.newBuilder()
                            .setProductType(BillingClient.ProductType.INAPP)
                            .build()
                    ) { result, purchases ->
                        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                            val isLifetimePurchased = purchases.any { it.products.contains("pro_lifetime") && it.purchaseState == Purchase.PurchaseState.PURCHASED }
                            if (isLifetimePurchased) {
                                hasActiveSubscription.value = true
                            }
                        }
                    }

                }
            }

            override fun onBillingServiceDisconnected() {}
        })
    }
    val purchaseResult = MutableStateFlow(PurchaseStatus.Idle)


    private val TAG = "SubscriptionManager"

    fun resetPurchaseStatus() {
        purchaseResult.value = PurchaseStatus.Idle
    }

    private val purchaseUpdateListener = PurchasesUpdatedListener { result, purchases ->
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (!purchases.isNullOrEmpty()) {
                    for (purchase in purchases) {
                        handlePurchase(purchase)
                    }
                    purchaseResult.value = PurchaseStatus.Success
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                purchaseResult.value = PurchaseStatus.Cancelled
                Log.d(TAG, "User cancelled the purchase")
            }
            else -> {
                purchaseResult.value = PurchaseStatus.Error
                Log.e(TAG, "Purchase failed: ${result.debugMessage}")
            }
        }
    }


    private val cachedProductDetails = mutableMapOf<String, ProductDetails>()

    fun loadAllSubscriptions() {
        val subsIds = listOf("pro_one_month", "pro_six_month", "pro_one_year")
        val inAppIds = listOf("pro_lifetime")

        val subsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                subsIds.map {
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(it)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build()
                }
            ).build()

        val inAppParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                inAppIds.map {
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(it)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                }
            ).build()

        billingClient.queryProductDetailsAsync(subsParams) { billingResult, subsList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                handleProductDetails(subsList)
            } else {
                Log.e(TAG, "Error loading subs: ${billingResult.debugMessage}")
            }
        }

        billingClient.queryProductDetailsAsync(inAppParams) { billingResult, inAppList ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                handleProductDetails(inAppList)
            } else {
                Log.e(TAG, "Error loading inapp: ${billingResult.debugMessage}")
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
                    val pricing = offer?.pricingPhases?.pricingPhaseList?.firstOrNull() ?: return@forEach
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

        val (sixMonthDiscount, yearlyDiscount) = calculateDiscounts(monthMicros, sixMonthMicros, yearMicros)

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
        yearMicros: Long?
    ): Pair<String, String> {
        if (monthMicros == null || sixMonthMicros == null || yearMicros == null) {
            return "" to ""
        }

        val monthlyTotalSixMonth = monthMicros * 6
        val monthlyTotalYear = monthMicros * 12

        val sixMonthDiscountPercent = ((1 - sixMonthMicros.toDouble() / monthlyTotalSixMonth) * 100).toInt()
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
            val oneTimeOffer = productDetails.oneTimePurchaseOfferDetails
            if (oneTimeOffer == null) {
                Log.e(TAG, "No oneTimePurchaseOfferDetails for pro_lifetime")
                return
            }

            val billingFlowParams = BillingFlowParams.newBuilder()
                .setProductDetailsParamsList(
                    listOf(
                        BillingFlowParams.ProductDetailsParams.newBuilder()
                            .setProductDetails(productDetails)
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

    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED && !purchase.isAcknowledged) {
            val acknowledgeParams = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()

            billingClient.acknowledgePurchase(acknowledgeParams) { billingResult ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    Log.d(TAG, "Purchase acknowledged: ${purchase.products}")
                } else {
                    Log.e(TAG, "Error acknowledging purchase: ${billingResult.debugMessage}")
                }
            }
        }
    }
}
