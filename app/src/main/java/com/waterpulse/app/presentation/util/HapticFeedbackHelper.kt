package com.waterpulse.app.presentation.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

class HapticFeedbackHelper(private val haptic: HapticFeedback) {

    fun low() {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun medium() {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun high() {
        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
    }
}

@Composable
fun rememberHapticFeedbackHelper(): HapticFeedbackHelper {
    val haptic = LocalHapticFeedback.current
    return HapticFeedbackHelper(haptic)
}