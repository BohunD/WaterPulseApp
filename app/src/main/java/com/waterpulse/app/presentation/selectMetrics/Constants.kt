package com.waterpulse.app.presentation.selectMetrics

import android.content.Context
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.TimeFormat
import com.waterpulse.app.domain.models.WaterMeasure
import com.waterpulse.app.domain.models.WeightMeasure

object Constants {
    fun getWaterMetricsMap(context: Context): Map<WaterMeasure, Pair<String, String>> {
        return mapOf(
            WaterMeasure.LITERS to Pair(
                first = context.getString(R.string.liters),
                second = context.getString(R.string._1_000_ml)
            ),
            WaterMeasure.OUNCES to Pair(
                context.getString(R.string.ounces),
                context.getString(R.string._3_3_oz)
            )
        )
    }

    fun getWeightMetricsMap(context: Context): Map<WeightMeasure, Pair<String, String>> {
        return mapOf(
            WeightMeasure.KILOGRAMS to Pair(
                context.getString(R.string.kilograms),
                context.getString(R.string._100_kg)
            ),
            WeightMeasure.POUNDS to Pair(
                context.getString(R.string.pounds),
                context.getString(R.string._220_4_lb)
            )
        )
    }

    fun getTimeFormatMap(context: Context): Map<TimeFormat, Pair<String, String>> {
        return mapOf(
            TimeFormat.TWELVE to Pair(context.getString(R.string._12h),
                context.getString(R.string._11_12_pm))
            ,
            TimeFormat.TWENTY_FOUR to Pair(context.getString(R.string._24h), "23:12"),

            )
    }


    }