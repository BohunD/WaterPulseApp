package com.hydroguru.app.presentation.util

import java.text.NumberFormat
import java.util.Locale

fun formatWithCommas(value: Int): String {
    val locale = Locale.getDefault()
    val formatter = NumberFormat.getInstance(locale)
    return formatter.format(value)
}

