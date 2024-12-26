package com.waterpulse.app.data.repository

import android.content.SharedPreferences
import com.waterpulse.app.domain.repository.SharedPreferencesRepository


class SharedPreferencesRepositoryImpl(private val sharedPreferences: SharedPreferences): SharedPreferencesRepository {
    companion object {
        private const val DEFAULT_WATER_VOLUME_KEY = "default_water_volume"
        private const val APP_THEME_KEY = "app_theme_key"
        private const val APP_THEME_AUTO = -1
    }


    override fun saveDefaultWaterVolume(volume: Int) {
        sharedPreferences.edit().putInt(DEFAULT_WATER_VOLUME_KEY, volume).apply()
    }

    override fun getDefaultWaterVolume(): Int {
        return sharedPreferences.getInt(DEFAULT_WATER_VOLUME_KEY, 150)
    }

    override fun saveAppTheme(appTheme: Int) {
        sharedPreferences.edit().putInt(APP_THEME_KEY, appTheme).apply()

    }

    override fun getAppTheme(): Int {
        val themeName = sharedPreferences.getInt(APP_THEME_KEY, APP_THEME_AUTO)
        return try {
            themeName
        } catch (e: IllegalArgumentException) {
            APP_THEME_AUTO
        }
    }

    override fun setDefaultData() {
        saveDefaultWaterVolume(150)
        saveAppTheme(APP_THEME_AUTO)
    }


}