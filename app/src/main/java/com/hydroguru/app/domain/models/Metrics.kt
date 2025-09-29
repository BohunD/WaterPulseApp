package com.hydroguru.app.domain.models

import com.hydroguru.app.R

enum class WaterMeasure(val suffixId: Int, val suffixLowercaseId: Int){
    LITERS(R.string.setup_goal_ml_placeholder, suffixLowercaseId = R.string.statistics_ml), OUNCES(R.string.setup_goal_oz_placeholder, suffixLowercaseId = R.string.statistics_oz)
}

enum class WeightMeasure{
    KILOGRAMS, POUNDS
}

enum class TimeFormat{
    TWENTY_FOUR, TWELVE
}