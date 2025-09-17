package com.hydroguru.app.presentation.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

class GooglePlayUtils {
    companion object{
        fun openGooglePlaySubscriptions(context: Context) {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://play.google.com/store/account/subscriptions?package=${context.packageName}")
                setPackage("com.android.vending")
            }

            try {
                context.startActivity(intent)
            } catch (e: ActivityNotFoundException) {
                // Fallback to browser
                val fallbackIntent = Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse("https://play.google.com/store/account/subscriptions")
                }
                context.startActivity(fallbackIntent)
            }
        }
    }
}