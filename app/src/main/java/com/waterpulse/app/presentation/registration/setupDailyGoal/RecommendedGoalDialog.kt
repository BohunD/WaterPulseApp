package com.waterpulse.app.presentation.registration.setupDailyGoal

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.WaterMeasure
import com.waterpulse.app.presentation.common.RoundedButton
import com.waterpulse.app.presentation.common.RoundedButtonCenterContent

@Composable
fun RecommendedAmountOfWaterDialog(waterMeasureName: String, recommendedGoal: String, onContinue: () -> Unit, onSetupOwn: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }

    Dialog(
        onDismissRequest = {
            onSetupOwn()
        },
        properties = DialogProperties().let {
            DialogProperties(
                dismissOnBackPress = it.dismissOnBackPress,
                dismissOnClickOutside = it.dismissOnClickOutside,
                securePolicy = it.securePolicy,
                usePlatformDefaultWidth = false,
            )
        },
        content = {
            (LocalView.current.parent as DialogWindowProvider).window.setDimAmount(0.8f)
            Box(
                modifier = Modifier
                    .padding(bottom = 10.dp)
                    .fillMaxSize()
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) {
                        onSetupOwn()
                    },
                content = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .fillMaxHeight(0.6f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(colorResource(R.color.RecommendedGoalBlueBG))
                            .padding(4.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .align(Alignment.Center)
                    ) {
                        DialogContent(waterMeasureName, recommendedGoal, { onContinue() }) { onSetupOwn() }
                    }
                }
            )
        }
    )

}

@Composable
private fun DialogContent(waterMeasureName: String, recommendedGoal: String, onContinue: () -> Unit, onSetupOwn: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colorResource(R.color.MainBG))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    colorResource(R.color.RecommendedGoalBlueBG)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = recommendedGoal + " "+ if (waterMeasureName == WaterMeasure.LITERS.name) stringResource(R.string.ml) else stringResource(
                    R.string.oz
                ),
                style = TextStyle(
                    fontSize = 46.55.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(900),
                    color = colorResource(R.color.RecommendedGoalText),
                    textAlign = TextAlign.Center,
                )
            )
        }
        Spacer(modifier = Modifier.weight(24f))
        Text(
            text = stringResource(R.string.recommended_daily_amount_of_water),
            style = TextStyle(
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(800),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = stringResource(R.string.based_on_your_age_and_weight),
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )
        Spacer(modifier = Modifier.weight(32f))
        RoundedButton(
            text = stringResource(R.string.continue_with_recommended),
            textColorId = R.color.white, containerColorId = R.color.PrimaryColorPrimary,
            paddingValues = PaddingValues()
        ) {
            onContinue()
        }
        Spacer(modifier = Modifier.weight(16f))
        Box(
            modifier = Modifier
                .height(56.dp)
                .clip(RoundedCornerShape(46.dp))
                .background(colorResource(R.color.ThemeRelatedLines))
                .padding(2.dp),
            contentAlignment = Alignment.Center
        ) {
            RoundedButtonCenterContent(
                modifier = Modifier.background(colorResource(R.color.MainBG)),
                text = stringResource(R.string.setup_my_own),
                textColorId = R.color.ThemeRelatedContent,
                paddingValues = PaddingValues(),
                iconId = R.drawable.ic_edit,
                iconWidth = 24.dp, iconHeight = 24.dp,
            ) { onSetupOwn() }
        }
        Spacer(modifier = Modifier.weight(15f))
    }
}