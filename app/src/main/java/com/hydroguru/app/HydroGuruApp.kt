package com.hydroguru.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class HydroGuruApp: Application() {
    override fun onCreate() {
        super.onCreate()
    }
}