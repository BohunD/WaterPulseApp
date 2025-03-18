package com.waterpulse.app.presentation.common

import java.text.NumberFormat
import java.util.Locale

fun formatNumberWithSpaces(number: String): String {
    return try {
        val formattedNumber = NumberFormat.getNumberInstance(Locale.US).format(number.toLong())
        formattedNumber.replace(",", "")
    } catch (e: NumberFormatException) {
        number
    }
}

fun formatNumberAddSpace(number: String): String {
    return try {
        val formattedNumber = NumberFormat.getNumberInstance(Locale.US).format(number.toLong())
        formattedNumber.replace(",", " ")
    } catch (e: NumberFormatException) {
        number
    }
}