package com.waterpulse.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class WaterPulseApp: Application() {
    override fun onCreate() {
        super.onCreate()
    }
}