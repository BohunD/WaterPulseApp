package com.hydroguru.app.presentation.dailygoalsettings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import com.hydroguru.app.data.healthconnect.GOAL_REASON_ADD
import com.hydroguru.app.data.healthconnect.GoalReason
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.presentation.common.CustomSwitchButton

@Composable
fun ReasonElement(reason: GoalReason, waterMeasure: WaterMeasure, isChecked: Boolean, onCheck: (Boolean) -> Unit) {
    val arrowIconId =
        if (reason.action == GOAL_REASON_ADD) R.drawable.ic_arrow_up_rounded else R.drawable.ic_arrow_down_rounded
    val bgColor = if (reason.action == GOAL_REASON_ADD) R.color.AccentsC100 else R.color.AccentsV100
    val sign = if (reason.action == GOAL_REASON_ADD) "+" else "-"
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column {
            Row {
                Text(
                    text = reason.reason,
                    fontSize = 16.sp,
                    color = colorResource(R.color.ThemeRelatedContent),
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight.W600
                )

                Spacer(Modifier.width(4.dp))

                Text(
                    text = reason.value.toString(),
                    fontSize = 16.sp,
                    color = colorResource(R.color.ThemeRelatedSecondary),
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight.W400
                )
            }

            Spacer(Modifier.height(6.dp))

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

                Spacer(Modifier.width(4.dp))

                Text(
                    text = sign + "${waterMeasure.getDisplayValue(reason.waterVolume)}" + " " + stringResource(
                        waterMeasure.suffixId
                    ),
                    fontSize = 14.sp,
                    lineHeight = 14.sp,
                    color = Color.White,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight.W600
                )
            }
        }

        Spacer(Modifier.weight(1f))

        CustomSwitchButton(isChecked = isChecked, onText = "", offText = "", onCheckedChange = onCheck)
    }
}