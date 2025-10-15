package com.hydroguru.app.data.healthconnect

import android.content.Context
import com.hydroguru.app.domain.models.HealthConnectDataType
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

data class GoalRule(
    val type: HealthConnectDataType,
    val factor: Double,
    val unit: String,
    val description: String
)

data class GoalReason(
    val reason: String,
    val value: String,
    val waterVolume: Int,
    val action: String,
    val dateTime: String = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
)

const val GOAL_REASON_ADD = "Add"
const val GOAL_REASON_REMOVE = "Remove"

object GoalAdjustmentHelper {

    private val rules = listOf(
        GoalRule(
            type = HealthConnectDataType.ACTIVE_CALORIES,
            factor = 200.0 / 500.0,
            unit = "kcal",
            description = "500 калорій = 200 мл води"
        ),
        GoalRule(
            type = HealthConnectDataType.STEPS,
            factor = 300.0 / 400.0,
            unit = "steps",
            description = "40 кроків = 300 мл води"
        ),
        GoalRule(
            type = HealthConnectDataType.SLEEP,
            factor = -200.0 / 180.0,
            unit = "minutes",
            description = "3 години сну = -200 мл води"
        ),
        GoalRule(
            type = HealthConnectDataType.TEMPERATURE,
            factor = 100.0 / 10.0,
            unit = "°C",
            description = "Кожні +10°C = +100 мл води"
        )
    )

    suspend fun calculateAdjustedGoal(context: Context, baseGoal: Int): Pair<Int, List<GoalReason>> {
        val reasons = mutableListOf<GoalReason>()
        var extraWater = 0.0

        val calories = HealthConnectUtils.readActiveCaloriesToday().metricValue.toDouble()
        val steps = HealthConnectUtils.readStepsForInterval(1).lastOrNull()?.metricValue?.toDouble() ?: 0.0
        val sleep = HealthConnectUtils.readLastSleep()?.metricValue?.toDouble() ?: 0.0

        val temperature = 0.0

        val dataMap = mapOf(
            HealthConnectDataType.ACTIVE_CALORIES to calories,
            HealthConnectDataType.STEPS to steps,
            HealthConnectDataType.SLEEP to sleep,
            HealthConnectDataType.TEMPERATURE to temperature
        )

        for (rule in rules) {
            val value = dataMap[rule.type] ?: continue
            val waterFromRule = value * rule.factor

            val action = if (waterFromRule > 0) GOAL_REASON_ADD else GOAL_REASON_REMOVE
            val displayValue = when (rule.type) {
                HealthConnectDataType.SLEEP,
                HealthConnectDataType.MINS -> {
                    val hours = (value / 60).toInt()
                    "${hours}h"
                }
                else -> value.toInt().toString()
            }

            reasons.add(
                GoalReason(
                    reason = context.getString(rule.type.displayNameId),
                    value = displayValue,
                    waterVolume = kotlin.math.abs(waterFromRule.toInt()),
                    action = action
                )
            )
            extraWater += waterFromRule
        }

        val finalGoal = baseGoal + extraWater.toInt()
        return Pair(finalGoal, reasons)
    }
}
