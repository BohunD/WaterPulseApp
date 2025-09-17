package com.hydroguru.app.data.analytics

import android.content.SharedPreferences
import android.util.Log
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteConfigManager @Inject constructor(
    private val sharedPreferences: SharedPreferences
) {
    
    private val firebaseRemoteConfig: FirebaseRemoteConfig by lazy {
        FirebaseRemoteConfig.getInstance().apply {
            setConfigSettingsAsync(FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(3600)
                .build())
        }
    }

    companion object {
        private const val KEY_IS_PROMO_DIALOG_WITH_BUY = "isPromoDialogWithBuy"
        private const val KEY_LOCK_WATER_ADD_PER_SESSION = "lockWaterAddPerSession"
        private const val KEY_ADS_SHOW_LOCATIONS = "adsShowLocations"
        private const val KEY_DISCOUNT_CODE = "discount_code"
    }

    fun fetchRemoteConfig() {
        firebaseRemoteConfig.fetchAndActivate()
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("RemoteConfig_fetch", "successful")
                    saveToSharedPreferences()
                } else {
                    Log.e("RemoteConfig_fetch", "failed")
                }
            }
    }

    private fun saveToSharedPreferences() {
        sharedPreferences.edit().apply {
            putBoolean(KEY_IS_PROMO_DIALOG_WITH_BUY, firebaseRemoteConfig.getBoolean(KEY_IS_PROMO_DIALOG_WITH_BUY))
            Log.d("RemoteConfig_saveToSharedPreferences", "IS_PROMO_DIALOG: ${firebaseRemoteConfig.getBoolean(KEY_IS_PROMO_DIALOG_WITH_BUY)}" )
            putInt(KEY_LOCK_WATER_ADD_PER_SESSION, firebaseRemoteConfig.getLong(KEY_LOCK_WATER_ADD_PER_SESSION).toInt())
            Log.d("RemoteConfig_saveToSharedPreferences", "LOCK_WATER_ADD_PER_SESSION: ${firebaseRemoteConfig.getLong(KEY_LOCK_WATER_ADD_PER_SESSION).toInt()}" )
            putString(KEY_ADS_SHOW_LOCATIONS, firebaseRemoteConfig.getString(KEY_ADS_SHOW_LOCATIONS))
            Log.d("RemoteConfig_saveToSharedPreferences", "KEY_ADS_SHOW_LOCATIONS: ${firebaseRemoteConfig.getString(KEY_ADS_SHOW_LOCATIONS)}" )

        }.apply()
    }

    fun isPromoDialogWithBuy(): Boolean =
        sharedPreferences.getBoolean(KEY_IS_PROMO_DIALOG_WITH_BUY, false)

    fun getLockWaterAddPerSession(): Int =
        sharedPreferences.getInt(KEY_LOCK_WATER_ADD_PER_SESSION, 3)

    fun getAdsShowLocations(): String =
        sharedPreferences.getString(KEY_ADS_SHOW_LOCATIONS, "{}") ?: "{}"

}
