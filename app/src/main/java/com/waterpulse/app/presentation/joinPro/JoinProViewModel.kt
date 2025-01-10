/*
package com.waterpulse.app.presentation.joinPro

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.waterpulse.app.domain.repository.SharedPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

@HiltViewModel
class JoinProViewModel @Inject constructor(
    @ApplicationContext val context: Context,
    val sharedPreferencesRepository: SharedPreferencesRepository,
) : ViewModel() {
    private lateinit var billingClient: BillingClient
    private val _productDetails = MutableLiveData<ProductDetails?>()

    private val PRODUCT_ID = "product_1_id"

    init {
        setupBillingClient()
    }

    private fun setupBillingClient() {
        billingClient = BillingClient.newBuilder(context)
            .setListener { billingResult, purchases ->
                handlePurchaseUpdates(purchases)
            }
            .enablePendingPurchases()
            .build()

        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                billingClient.queryPurchasesAsync(
                    QueryPurchasesParams.newBuilder().setProductType("Type1")
                        .build()
                ) { result, purchaseList ->
                    if (purchaseList != null && purchaseList.isNotEmpty()) {
                        handlePurchaseUpdates(purchaseList)
                        Log.e("JOIN_PRO_VM", "list is not empty")
                    } else {
                        sharedPreferencesRepository.setIsPurchased(false)
                        Log.e("JOIN_PRO_VM", "list  not EMPTy")

                    }
                }
            }

            override fun onBillingServiceDisconnected() {
            }
        })
    }

    private fun handlePurchaseUpdates(purchases: List<Purchase>?) {
        purchases?.forEach { purchase ->
            if (PRODUCT_ID.equals(purchase.products[0])&&purchase.purchaseState==Purchase.PurchaseState.PURCHASED) {
                if (!purchase.isAcknowledged) {
                    acknowledgePurchase(purchase)
                }
            }
        }
    }

    private fun acknowledgePurchase(purchase: Purchase) {
        val acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        billingClient.acknowledgePurchase(acknowledgePurchaseParams) {
            if (it.responseCode == BillingClient.BillingResponseCode.OK) {
            }
        }
    }

    fun purchase1(){
        if(billingClient.isReady){
            initiatePurchase()
        }else{
            billingClient = BillingClient.newBuilder(context)
                .enablePendingPurchases()
                .setListener { billingResult, purchases ->
                    handlePurchaseUpdates(purchases)
                }
                .build()
            billingClient.startConnection(object : BillingClientStateListener{
                override fun onBillingServiceDisconnected() {
                    TODO("Not yet implemented")
                }

                override fun onBillingSetupFinished(p0: BillingResult) {
                    if(p0.responseCode == BillingClient.BillingResponseCode.OK){
                        initiatePurchase()
                    }else{
                        Log.e("JOIN_PRO_VM", "error: ${p0.debugMessage}")
                    }
                }

            })
        }
    }
    private fun initiatePurchase(){
        val productsList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(PRODUCT_ID)
                .setProductType("Type1")
                .build()
        )
    }

    fun launchPurchaseFlow(activity: Activity, productDetails: ProductDetails) {
        val productDetailsParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(productDetails)
            .build()

        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParams))
            .build()

        billingClient.launchBillingFlow(activity, billingFlowParams)
    }

}
*/
