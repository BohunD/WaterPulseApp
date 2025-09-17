package com.hydroguru.app

import android.app.Application
import com.facebook.FacebookSdk
import dagger.hilt.android.HiltAndroidApp
import pro.userx.UserX

@HiltAndroidApp
class HydroGuruApp : Application() {
    override fun onCreate() {
        super.onCreate()
        //UserX.init(this, "b594f1b2-f8bb-4f1e-9d1e-985a71c8b921")
    }
}