package com.waterpulse.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.waterpulse.app.domain.repository.SharedPreferencesRepository

class SharedPreferencesRepositoryImpl(context: Context): SharedPreferencesRepository {
    companion object {
        private const val PREFS_NAME = "water_pulse_shared_preferences"
        private const val DEFAULT_WATER_VOLUME_KEY = "default_water_volume"
    }

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun saveDefaultWaterVolume(volume: Int) {
        sharedPreferences.edit().putInt(DEFAULT_WATER_VOLUME_KEY, volume).apply()
    }

    override fun getDefaultWaterVolume(): Int {
        return sharedPreferences.getInt(DEFAULT_WATER_VOLUME_KEY, 150)
    }

}