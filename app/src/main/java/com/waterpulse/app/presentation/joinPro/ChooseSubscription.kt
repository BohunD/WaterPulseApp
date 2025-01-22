/*
package com.waterpulse.app.presentation.joinPro
import android.app.Activity
import android.util.Log
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClient.BillingResponseCode
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.ConsumeResponseListener
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.google.common.collect.ImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ChooseSubscription(
    private val activity: Activity
) {
    private val TAG = "ChooseSubscription"

    private val _subscriptions = MutableStateFlow<List<String>>(emptyList())

    private val purchaseUpdateListener = PurchasesUpdatedListener { result, purchases ->
        Log.d(TAG, "Purchase update listener called. ResponseCode: ${result.responseCode}")

        if (result.responseCode == BillingResponseCode.OK && purchases != null) {
            Log.d(TAG, "Purchases retrieved successfully.")
            for (purchase in purchases) {
                Log.d(TAG, "Handling purchase: ${purchase.products}")
                handlePurchase(purchase)
            }
        } else if (result.responseCode == BillingResponseCode.USER_CANCELED) {
            Log.d(TAG, "Purchase was canceled by the user.")
        } else {
            Log.e(TAG, "Error during purchase update: ${result.debugMessage}")
        }
    }

    private var billingClient: BillingClient = BillingClient.newBuilder(activity)
        .setListener(purchaseUpdateListener)
        .enablePendingPurchases()
        .build()

    private fun handlePurchase(purchase: Purchase) {
        Log.d(TAG, "Processing purchase: ${purchase.products}")

        val consumeParams = ConsumeParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()

        val listener = ConsumeResponseListener { billingResult, _ ->
            Log.d(TAG, "Consume response: ${billingResult.responseCode}")
        }

        billingClient.consumeAsync(consumeParams, listener)

        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            Log.d(TAG, "Purchase state is PURCHASED.")
            if (!purchase.isAcknowledged) {
                val acknowledgePurchaseParams = AcknowledgePurchaseParams
                    .newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()

                billingClient.acknowledgePurchase(acknowledgePurchaseParams) { billingResult ->
                    if (billingResult.responseCode == BillingResponseCode.OK) {
                        Log.d(TAG, "Purchase acknowledged successfully.")
                        _subscriptions.update {
                            val newList = it.toMutableList()
                            newList.addAll(purchase.products)
                            newList
                        }
                    } else {
                        Log.e(TAG, "Error acknowledging purchase: ${billingResult.debugMessage}")
                    }
                }
            }
        }
    }

    fun billingSetup() {
        Log.d(TAG, "Setting up billing client.")
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                Log.d(TAG, "Billing setup finished. ResponseCode: ${result.responseCode}")
                if (result.responseCode == BillingResponseCode.OK) {
                    hasSubscription()
                }
            }

            override fun onBillingServiceDisconnected() {
                Log.w(TAG, "Billing service disconnected.")
            }
        })
    }

    fun hasSubscription() {
        Log.d(TAG, "Checking for existing subscriptions.")
        val queryPurchaseParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()

        billingClient.queryPurchasesAsync(queryPurchaseParams) { result, purchases ->
            Log.d(TAG, "Query purchases async completed. ResponseCode: ${result.responseCode}")

            when (result.responseCode) {
                BillingResponseCode.OK -> {
                    Log.d(TAG, "Query successful.")
                    for (purchase in purchases) {
                        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                            Log.d(TAG, "Active subscription found: ${purchase.products}")
                            _subscriptions.update {
                                val newList = it.toMutableList()
                                newList.addAll(purchase.products)
                                newList
                            }
                            return@queryPurchasesAsync
                        }
                    }
                }
                BillingResponseCode.USER_CANCELED -> {
                    Log.d(TAG, "Query was canceled by the user.")
                }
                else -> {
                    Log.e(TAG, "Error querying purchases: ${result.debugMessage}")
                }
            }
            Log.d(TAG, "No active subscriptions found.")
        }
    }

    fun checkSubscriptionStatus(subscriptionPlanId: String) {
        Log.d(TAG, "Checking subscription status for plan ID: $subscriptionPlanId")
        val queryPurchaseParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()

        billingClient.queryPurchasesAsync(queryPurchaseParams) { result, purchases ->
            Log.d(TAG, "Querying purchases. ResponseCode: ${result.responseCode}")

            when (result.responseCode) {
                BillingResponseCode.OK -> {
                    for (purchase in purchases) {
                        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED &&
                            purchase.products.contains(subscriptionPlanId)
                        ) {
                            Log.d(TAG, "Subscription active for plan: $subscriptionPlanId")
                            _subscriptions.update {
                                val newList = it.toMutableList()
                                newList.addAll(purchase.products)
                                newList
                            }
                            return@queryPurchasesAsync
                        }
                    }
                }
                BillingResponseCode.USER_CANCELED -> {
                    Log.d(TAG, "User canceled the purchase check.")
                }
                else -> {
                    Log.e(TAG, "Error checking subscription status: ${result.debugMessage}")
                }
            }

            Log.d(TAG, "No active subscription found. Querying plans.")
            querySubscriptionPlans(subscriptionPlanId)
        }
    }

    fun querySubscriptionPlans(subscriptionPlanId: String) {
        Log.d(TAG, "Querying subscription plans for plan ID: $subscriptionPlanId")
        val queryProductDetailsParams = QueryProductDetailsParams.newBuilder()
            .setProductList(
                ImmutableList.of(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(subscriptionPlanId)
                        .setProductType(BillingClient.ProductType.SUBS)
                        .build(),
                )
            )
            .build()

        billingClient.queryProductDetailsAsync(queryProductDetailsParams) { billingResult, productDetailsList ->
            Log.d(TAG, "Query product details completed. ResponseCode: ${billingResult.responseCode}")

            if (billingResult.responseCode == BillingResponseCode.OK) {
                var offerToken = ""
                val productDetails = productDetailsList.firstOrNull { productDetails ->
                    productDetails.subscriptionOfferDetails?.any {
                        if (it.basePlanId == subscriptionPlanId) {
                            offerToken = it.offerToken
                            true
                        } else {
                            false
                        }
                    } == true
                }
                productDetails?.let {
                    Log.d(TAG, "Launching billing flow for product: ${it.name}")
                    val productDetailsParamsList = listOf(
                        BillingFlowParams.ProductDetailsParams.newBuilder()
                            .setProductDetails(it)
                            .setOfferToken(offerToken)
                            .build()
                    )

                    val billingFlowParams = BillingFlowParams.newBuilder()
                        .setProductDetailsParamsList(productDetailsParamsList)
                        .build()

                    billingClient.launchBillingFlow(activity, billingFlowParams)
                } ?: Log.e(TAG, "No matching product details found.")
            } else {
                Log.e(TAG, "Error querying product details: ${billingResult.debugMessage}")
            }
        }
    }
}*/
