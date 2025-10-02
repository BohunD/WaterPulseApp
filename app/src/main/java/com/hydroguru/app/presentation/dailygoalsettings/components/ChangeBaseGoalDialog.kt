package com.hydroguru.app.presentation.dailygoalsettings.components

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.presentation.registration.setupDailyGoal.InputGoalTextField

@Composable
internal fun ChangeBaseGoalDialog(
    currentGoal: String,
    currentWaterMeasure: WaterMeasure,
    isBtnEnabled: Boolean,
    onCurrentGoalChange: (goal: String) -> Unit,
    onPlusClick: () -> Unit,
    onMinusClick: () -> Unit,
    onSaveClick: () -> Unit,
    onDismiss: () -> Unit,
    onSwitchWaterMeasure: () -> Unit,
) {
    Box(
        modifier = Modifier
            .imePadding()
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(onClick = onDismiss)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 16.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    color = colorResource(
                        R.color.ThemeRelatedBg2
                    )
                )
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.change_goal_dialog_title),
                color = colorResource(R.color.ThemeRelatedContent),
                fontSize = 32.sp,
                textAlign = TextAlign.Center,
                fontFamily = FontFamily(Font(R.font.nunito_bold))
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.change_goal_dialog_description),
                color = colorResource(R.color.ThemeRelatedContent),
                fontSize = 16.sp,
                textAlign = TextAlign.Center,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight.W700
            )

            Spacer(Modifier.height(45.dp))

            InputGoalTextField(
                value = currentGoal,
                showDialog = false,
                waterMeasureName = currentWaterMeasure.name,
                onValueChanged = onCurrentGoalChange,
                onMinusClicked = onMinusClick,
                onPlusClicked = onPlusClick
            )

            Spacer(Modifier.height(45.dp))

            Text(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(color = colorResource(if(isBtnEnabled) R.color.PrimaryColorPrimary else R.color.ThemeRelatedTertiary))
                    .clickable(onClick = {if(isBtnEnabled) onSaveClick()})
                    .padding(horizontal = 62.dp, vertical = 16.dp),
                text = stringResource(R.string.change_goal_dialog_save_btn),
                color = if(isBtnEnabled) Color.White else colorResource(R.color.ThemeRelatedSecondary),
                fontSize = 18.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold))
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .imePadding()
                .background(colorResource(R.color.ThemeRelatedGrayOnWhite))
                .navigationBarsPadding()
                .clickable(onClick = onSwitchWaterMeasure)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Spacer(Modifier.size(24.dp))

            Text(
                text = if (currentWaterMeasure == WaterMeasure.LITERS) {
                    stringResource(R.string.setup_goal_bottom_option_to_oz)
                } else stringResource(R.string.setup_goal_bottom_option_to_ml),
                fontSize = 14.sp,
                color = colorResource(R.color.ThemeRelatedContent),
                fontWeight = FontWeight(700),
                fontFamily = FontFamily(Font(R.font.nunito))
            )

            Icon(
                painter = painterResource(R.drawable.ic_arrow_down_up),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = colorResource(R.color.ThemeRelatedSecondary)
            )
        }
    }
}

@Preview
@Composable
private fun ChangeBaseGoalDialogPreview(){
    ChangeBaseGoalDialog(
        currentGoal = "1000",
        currentWaterMeasure = WaterMeasure.LITERS,
        isBtnEnabled = false,
        onCurrentGoalChange = {},
        onPlusClick = {  },
        onMinusClick = {},
        onSaveClick = {},
        onDismiss = {},
    ) { }
}