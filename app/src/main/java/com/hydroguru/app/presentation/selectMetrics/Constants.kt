package com.hydroguru.app.presentation.selectMetrics

import android.content.Context
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.TimeFormat
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.domain.models.WeightMeasure

object Constants {
    fun getWaterMetricsMap(context: Context): Map<WaterMeasure, Pair<String, String>> {
        return mapOf(
            WaterMeasure.LITERS to Pair(
                first = context.getString(R.string.select_metrics_liters),
                second = context.getString(R.string.select_metrics_ml_example)
            ),
            WaterMeasure.OUNCES to Pair(
                context.getString(R.string.select_metrics_ounces),
                context.getString(R.string.select_metrics_oz_example)
            )
        )
    }

    fun getWeightMetricsMap(context: Context): Map<WeightMeasure, Pair<String, String>> {
        return mapOf(
            WeightMeasure.KILOGRAMS to Pair(
                context.getString(R.string.select_metrics_kilograms),
                context.getString(R.string.select_metrics_kg_example)
            ),
            WeightMeasure.POUNDS to Pair(
                context.getString(R.string.select_metrics_pounds),
                context.getString(R.string.select_metrics_lb_example)
            )
        )
    }

    fun getTimeFormatMap(context: Context): Map<TimeFormat, Pair<String, String>> {
        return mapOf(
            TimeFormat.TWELVE to Pair(context.getString(R.string.select_metrics__time_format_12h),
                context.getString(R.string.select_metrics_12h_example))
            ,
            TimeFormat.TWENTY_FOUR to Pair(context.getString(R.string.select_metrics_time_format_24h), "23:12"),

            )
    }


    }