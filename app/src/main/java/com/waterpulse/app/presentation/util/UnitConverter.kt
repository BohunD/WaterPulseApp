package com.waterpulse.app.presentation.util

import com.waterpulse.app.domain.models.TimeFormat
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt
object UnitConverter {

    private const val LITERS_TO_OUNCES = 33.814
    private const val OUNCES_TO_LITERS = 1 / LITERS_TO_OUNCES
    private const val KG_TO_POUNDS = 2.20462
    private const val POUNDS_TO_KG = 1 / KG_TO_POUNDS
    private const val ML_TO_OUNCES = 0.033814
    private const val OUNCES_TO_ML = 1 / ML_TO_OUNCES

    fun litersToOunces(liters: Float): Float {
        return liters.toFloat() * LITERS_TO_OUNCES.toFloat()
    }

    fun ouncesToLiters(ounces: Double): Double {
        return ounces * OUNCES_TO_LITERS
    }

    fun kgToPounds(kg: Int): Int {
        return (kg * KG_TO_POUNDS).roundToInt()
    }

    fun poundsToKg(pounds: Int): Int {
        return (pounds * POUNDS_TO_KG).roundToInt()
    }

    fun millilitersToOunces(ml: Int): Int {
        return (ml * ML_TO_OUNCES).roundToInt()
    }

    fun ouncesToMilliliters(ounces: Double): Int {
        return (ounces * OUNCES_TO_ML).roundToInt()
    }

    private val formatter24 = DateTimeFormatter.ofPattern("HH:mm", Locale.US)
    private val formatter12 = DateTimeFormatter.ofPattern("hh:mm a", Locale.US)

    fun convertTimeFormat(time: String): String {
        return try {
            if (time.contains("AM") || time.contains("PM")) {
                val parsedTime = LocalTime.parse(time, formatter12)
                parsedTime.format(formatter24)
            } else {
                val parsedTime = LocalTime.parse(time, formatter24)
                parsedTime.format(formatter12)
            }
        } catch (e: Exception) {
            "Invalid time format"
        }
    }
}
