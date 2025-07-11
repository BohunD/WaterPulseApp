package com.hydroguru.app.presentation.joinPro

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject

data class SubscriptionPlanPrices(
    val monthlyPrice: String = "",
    val sixMonthPrice: String = "",
    val yearlyPrice: String = "",
    val lifetimePrice: String = "",
    val sixMonthDiscountText: String = "",
    val yearlyDiscountText: String = ""
)

class SubscriptionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private lateinit var billingClient: BillingClient

    val planPrices = MutableStateFlow(SubscriptionPlanPrices())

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
                }
            }

            override fun onBillingServiceDisconnected() {}
        })
    }


    private val TAG = "SubscriptionManager"

    private val purchaseUpdateListener = PurchasesUpdatedListener { result, purchases ->
        if (result.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            for (purchase in purchases) {
                handlePurchase(purchase)
            }
        } else {
            Log.e(TAG, "Error during purchase update: ${result.debugMessage}")
        }
    }

    private val cachedProductDetails = mutableMapOf<String, ProductDetails>()

    fun loadAllSubscriptions() {
        val productIds = listOf("pro_one_month", "pro_six_month", "pro_one_year", "pro_lifetime")

        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                productIds.map {
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(it)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build()
                }
            ).build()

        billingClient.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
            if (billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
                Log.e(TAG, "Error loading subscriptions: ${billingResult.debugMessage}")
                return@queryProductDetailsAsync
            }

            var monthMicros: Long? = null
            var sixMonthMicros: Long? = null
            var yearMicros: Long? = null

            var monthlyPriceText = ""
            var sixMonthPriceText = ""
            var yearlyPriceText = ""
            var lifetimePriceText = ""
            cachedProductDetails.clear()
            productDetailsList.forEach { product ->
                cachedProductDetails[product.productId] = product
                val offer = product.subscriptionOfferDetails?.firstOrNull()
                val oneTimeOffer = product.subscriptionOfferDetails
                Log.d(TAG, "ONE_TIME_OFFER " + oneTimeOffer.toString())
                val pricingPhase = offer?.pricingPhases?.pricingPhaseList?.firstOrNull()
                val micros = pricingPhase?.priceAmountMicros ?: return@forEach
                val formattedPrice = pricingPhase.formattedPrice ?: return@forEach

                when (product.productId) {
                    "pro_one_month" -> {
                        monthMicros = micros
                        monthlyPriceText = formattedPrice
                    }

                    "pro_six_month" -> {
                        sixMonthMicros = micros
                        sixMonthPriceText = formattedPrice
                    }

                    "pro_one_year" -> {
                        yearMicros = micros
                        yearlyPriceText = formattedPrice
                    }

                    "pro_lifetime" -> {
                       // lifetimeMicros = oneTimeOffer?.priceAmountMicros
                        lifetimePriceText = oneTimeOffer.toString()
                    }
                }
            }

            val (sixMonthDiscount, yearlyDiscount) = calculateDiscounts(
                monthMicros,
                sixMonthMicros,
                yearMicros
            )

            planPrices.value = SubscriptionPlanPrices(
                monthlyPrice = monthlyPriceText,
                sixMonthPrice = sixMonthPriceText,
                yearlyPrice = yearlyPriceText,
                lifetimePrice = lifetimePriceText,
                sixMonthDiscountText = sixMonthDiscount,
                yearlyDiscountText = yearlyDiscount
            )

            Log.d(TAG, "planPrices.value: ${planPrices.value}")


        }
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

        val offerDetailsList = productDetails.subscriptionOfferDetails
        if (offerDetailsList.isNullOrEmpty()) {
            Log.e(TAG, "No offerDetails for $productId")
            return
        }

        Log.d(TAG, "Available offers for productId: $productId")
        offerDetailsList.forEachIndexed { index, offer ->
            Log.d(TAG, "Offer #$index → basePlanId: ${offer.basePlanId}, offerToken: ${offer.offerToken}, offerTags: ${offer.offerTags}")
        }

        val selectedOffer = offerDetailsList.firstOrNull { offer ->
            offer.basePlanId == (planId)
        } ?: run {
            Log.e(TAG, "No matching offer found for offerTag = $planId")
            return
        }

        Log.d(TAG, "Selected offer → basePlanId: ${selectedOffer.basePlanId}, offerToken: ${selectedOffer.offerToken}")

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
