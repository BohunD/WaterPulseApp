package com.hydroguru.app.presentation.ads

import android.app.Activity
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.OnUserEarnedRewardListener
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.hydroguru.app.R

class AdMobRewardedAdHelper(private val context: Context) {

    private var rewardedAd: RewardedAd? = null
    var isAdLoaded: Boolean = false
        private set

    fun loadRewardedAd(onAdLoaded: (Boolean) -> Unit) {
        val adRequest = AdRequest.Builder().build()
        RewardedAd.load(
            context,
            context.getString(R.string.admob_rewarded_id),
            adRequest,
            object : RewardedAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    Log.d("RewardAd", "Ad failed to load: $adError")
                    rewardedAd = null
                    isAdLoaded = false
                    onAdLoaded(false)
                }

                override fun onAdLoaded(ad: RewardedAd) {
                    Log.d("RewardAd", "Ad was loaded.")
                    rewardedAd = ad
                    isAdLoaded = true
                    onAdLoaded(true)
                }
            }
        )
    }

    fun showRewardedAd(
        activity: Activity,
        onRewarded: (Boolean) -> Unit
    ) {
        rewardedAd?.let { ad ->
            var userEarnedReward = false

            ad.fullScreenContentCallback = object : com.google.android.gms.ads.FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d("AdMobHelper", "Ad was closed.")
                    rewardedAd = null
                    isAdLoaded = false
                    onRewarded(userEarnedReward)
                }
            }

            ad.show(activity, OnUserEarnedRewardListener {
                Log.d("AdMobHelper", "User earned reward.")
                userEarnedReward = true
            })
        } ?: run {
            Log.d("AdMobHelper", "Ad is not available.")
            onRewarded(false)
        }
    }

}
