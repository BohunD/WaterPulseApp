package com.hydroguru.app.presentation.util

import android.content.Context
import java.time.LocalDate

class SessionTracker(context: Context) {

    private val prefs = context.getSharedPreferences("session_prefs", Context.MODE_PRIVATE)

    fun shouldTrigger(): Boolean {
        val today = LocalDate.now().toString()

        val lastDate = prefs.getString("date", "")
        var sessionCount = prefs.getInt("count", 0)
        var triggerCount = prefs.getInt("trigger", 0)

        // Reset if it's a new day
        if (today != lastDate) {
            sessionCount = 0
            triggerCount = 0
        }

        sessionCount += 1
        val shouldTrigger = (sessionCount % 3 == 0) && (triggerCount < 3)

        if (shouldTrigger) {
            triggerCount += 1
        }

        // Save updated values
        prefs.edit()
            .putString("date", today)
            .putInt("count", sessionCount)
            .putInt("trigger", triggerCount)
            .apply()

        return shouldTrigger
    }
}
