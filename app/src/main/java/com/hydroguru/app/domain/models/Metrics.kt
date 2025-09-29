package com.hydroguru.app.domain.models

import com.hydroguru.app.R
import com.hydroguru.app.presentation.util.UnitConverter

enum class WaterMeasure(val suffixId: Int, val suffixLowercaseId: Int){
    LITERS(R.string.setup_goal_ml_placeholder, suffixLowercaseId = R.string.statistics_ml){
        override fun getDisplayValue(initialValue: Int): Int {
            return initialValue
        }

    },

    OUNCES(R.string.setup_goal_oz_placeholder, suffixLowercaseId = R.string.statistics_oz){
        override fun getDisplayValue(initialValue: Int): Int {
            return UnitConverter.millilitersToOunces(initialValue)
        }

    };


    abstract fun getDisplayValue(initialValue: Int): Int
}

enum class WeightMeasure{
    KILOGRAMS, POUNDS
}

enum class TimeFormat{
    TWENTY_FOUR, TWELVE
}