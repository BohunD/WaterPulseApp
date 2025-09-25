package com.hydroguru.app.data.healthconnect

import android.util.Log
import com.hydroguru.app.domain.models.DataType

data class GoalRule(
    val type: DataType,
    val factor: Double,
    val unit: String,
    val description: String
)


object GoalAdjustmentHelper {

    private val rules = listOf(
        GoalRule(
            type = DataType.ACTIVE_CALORIES,
            factor = 200.0 / 500.0,
            unit = "kcal",
            description = "500 калорій = 200 мл води"
        ),
        GoalRule(
            type = DataType.STEPS,
            factor = 300.0 / 40.0,
            unit = "steps",
            description = "40 кроків = 300 мл води"
        ),
        GoalRule(
            type = DataType.SLEEP,
            factor = 200.0 / 180.0,
            unit = "minutes",
            description = "3 години сну = 200 мл води"
        )
    )


    suspend fun calculateAdjustedGoal(baseGoal: Int): Pair<Int, List<String>> {
        val explanations = mutableListOf<String>()
        var extraWater = 0.0

        val calories = HealthConnectUtils.readActiveCaloriesToday().metricValue.toDouble()
        val steps = HealthConnectUtils.readStepsForInterval(1).lastOrNull()?.metricValue?.toDouble() ?: 0.0
        val sleep = HealthConnectUtils.readLastSleep()?.metricValue?.toDouble() ?: 0.0


        val dataMap = mapOf(
            DataType.ACTIVE_CALORIES to calories,
            DataType.STEPS to steps,
            DataType.SLEEP to sleep
        )

        for (rule in rules) {
            val value = dataMap[rule.type] ?: continue
            Log.d("GoalUpdate value", value.toString())

            val waterFromRule = value * rule.factor
            Log.d("GoalUpdate waterFromRule", waterFromRule.toString())

            if (waterFromRule > 0) {
                extraWater += waterFromRule
                explanations.add("${rule.description} → +${waterFromRule.toInt()} мл (за ${value.toInt()} ${rule.unit})")
            }
        }

        val finalGoal = baseGoal + extraWater.toInt()

        return Pair(finalGoal, explanations)
    }
}
