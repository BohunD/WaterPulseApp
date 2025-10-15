package com.hydroguru.app.presentation.dailygoalsettings.components

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydroguru.app.R
import com.hydroguru.app.data.healthconnect.GoalReason
import com.hydroguru.app.domain.models.HealthConnectDataType
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.presentation.dailygoalsettings.viewmodel.DailyGoalSettingsContract

@Composable
fun DynamicGoalContainer(
    currentDailyGoalStr: String,
    lastUpdateText: String,
    lastUpdateTimeText: String,
    goalReasons: List<GoalReason>,
    waterMeasure: WaterMeasure,
    isStepsChecked: Boolean,
    isSleepChecked: Boolean,
    isActiveCaloriesChecked: Boolean,
    isTemperatureChecked: Boolean,
    event: (DailyGoalSettingsContract.Event) -> Unit,
) {

    val bgColor = if (lastUpdateText.startsWith("+")) R.color.AccentsC100 else R.color.AccentsV100
    val arrowIconId =
        if (lastUpdateText.startsWith("+")) R.drawable.ic_arrow_up_rounded else R.drawable.ic_arrow_down_rounded

    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(color = colorResource(R.color.ThemeRelatedMain))
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(R.string.daily_goal_settings_dynamic_goal_header),
            fontFamily = FontFamily(Font(R.font.nunito_bold)),
            fontSize = 20.sp,
            color = colorResource(R.color.ThemeRelatedContent)
        )

        Spacer(Modifier.height(16.dp))

        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            color = colorResource(R.color.ThemeRelatedLines),
            thickness = 1.dp
        )

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(color = colorResource(R.color.PrimaryColorPrimary).copy(alpha = 0.1f))
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = currentDailyGoalStr,
                    fontSize = 32.sp,
                    color = colorResource(R.color.ThemeRelatedContent),
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight.W700
                )

                Spacer(Modifier.weight(1f))

                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(color = colorResource(bgColor))
                        .padding(3.5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(arrowIconId), tint = Color.Unspecified,
                        modifier = Modifier.size(16.dp),
                        contentDescription = null
                    )

                    Spacer(Modifier.width(2.dp))

                    Text(
                        text = lastUpdateText,
                        fontSize = 14.sp,
                        lineHeight = 14.sp,
                        color = Color.White,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight.W600
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.daily_goal_settings_today_final_goal),
                    fontSize = 12.sp,
                    color = colorResource(R.color.ThemeRelatedContent),
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight.W700
                )

                Spacer(Modifier.weight(1f))

                Text(
                    text = lastUpdateTimeText,
                    fontSize = 12.sp,
                    color = colorResource(R.color.AccentsC100),
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight.W700
                )
            }

        }

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    shape = RoundedCornerShape(16.dp),
                    width = 1.dp,
                    color = colorResource(R.color.ThemeRelatedLines)
                )
                .padding(16.dp)
        ) {
            goalReasons.forEachIndexed { index, reason ->
                when (reason.reason) {
                    stringResource(HealthConnectDataType.STEPS.displayNameId) -> ReasonElement(
                        reason,
                        waterMeasure,
                        isChecked = isStepsChecked,
                        onCheck = { event(DailyGoalSettingsContract.Event.OnStepsCheck(it)) })

                    stringResource(HealthConnectDataType.SLEEP.displayNameId) -> ReasonElement(
                        reason,
                        waterMeasure,
                        isChecked = isSleepChecked,
                        onCheck = { event(DailyGoalSettingsContract.Event.OnSleepCheck(it)) })

                    stringResource(HealthConnectDataType.ACTIVE_CALORIES.displayNameId) -> ReasonElement(
                        reason,
                        waterMeasure,
                        isChecked = isActiveCaloriesChecked,
                        onCheck = { event(DailyGoalSettingsContract.Event.OnActiveCaloriesCheck(it)) })

                    stringResource(HealthConnectDataType.TEMPERATURE.displayNameId) -> ReasonElement(
                        reason,
                        waterMeasure,
                        isChecked = isTemperatureChecked,
                        onCheck = { event(DailyGoalSettingsContract.Event.OnTemperatureCheck(it)) })
                }

                if (index != goalReasons.size - 1) {
                    Spacer(Modifier.height(16.dp))

                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth(),
                        thickness = 1.dp,
                        color = colorResource(R.color.ThemeRelatedLines)
                    )

                    Spacer(Modifier.height(16.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.daily_goals_settings_based_on),
                color = colorResource(R.color.ThemeRelatedSecondary),
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight.W700,
                fontSize = 12.sp
            )

            Spacer(Modifier.width(8.dp))

            Icon(
                painter = painterResource(R.drawable.ic_health_connect),
                tint = Color.Unspecified,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}