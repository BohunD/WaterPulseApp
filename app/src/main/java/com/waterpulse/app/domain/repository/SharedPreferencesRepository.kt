package com.waterpulse.app.domain.repository


interface SharedPreferencesRepository {

    fun saveDefaultWaterVolume(volume: Int)

    fun getDefaultWaterVolume(): Int

    fun saveAppTheme(appTheme: Int)

    fun getAppTheme(): Int

    fun saveNextReminder(reminder: Long)

    fun getNextReminder(): Long

    fun setDefaultData()

    fun setIsPurchased(purchased: Boolean)

    fun getIsPurchased(): Boolean
}
