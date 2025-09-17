package com.hydroguru.app.presentation.registration.setupDailyGoal

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowInsetsCompat
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.presentation.common.RoundedButton
import com.hydroguru.app.presentation.common.RoundedButtonCenterContent
import com.hydroguru.app.presentation.common.formatNumberAddSpace
import com.hydroguru.app.presentation.util.gradientBackground

@Composable
fun RecommendedAmountOfWaterDialog(
    waterMeasureName: String,
    recommendedGoal: String,
    onContinue: () -> Unit,
    onSetupOwn: () -> Unit,
) {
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
                    val bottomBarHeight = with(LocalDensity.current) {
                        WindowInsetsCompat.toWindowInsetsCompat(
                            LocalView.current.rootView.rootWindowInsets
                        ).systemWindowInsetBottom.toDp()
                    }
                    Box(
                        modifier = Modifier
                            .padding(bottom = bottomBarHeight + 24.dp)
                            .fillMaxWidth(0.9f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(colorResource(R.color.RecommendedGoalBlueBG))
                            .padding(4.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .align(Alignment.BottomCenter),
                    ) {
                        DialogContent(
                            waterMeasureName,
                            recommendedGoal,
                            { onContinue() }) { onSetupOwn() }
                    }
                }
            )
        }
    )

}

@Composable
private fun DialogContent(
    waterMeasureName: String,
    recommendedGoal: String,
    onContinue: () -> Unit,
    onSetupOwn: () -> Unit,
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colorResource(R.color.MainBG))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(Modifier.height(13.dp))
        Text(
            text = formatNumberAddSpace(recommendedGoal) + " " + if (waterMeasureName == WaterMeasure.LITERS.name) stringResource(
                R.string.setup_goal_ml_placeholder
            ) else stringResource(
                R.string.setup_goal_oz_placeholder
            ),
            style = TextStyle(
                fontSize = 46.55.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(900),
                color = colorResource(R.color.white),
                textAlign = TextAlign.Center,
            ),
            modifier = Modifier
                .padding(horizontal = 6.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .gradientBackground(
                    colors = listOf(Color(0xFFF92E71), Color(0xFF06466E)),
                    angle = 0f
                )
                .padding(vertical = 33.dp)
        )

        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.calculated_goal_dialog_title),
            modifier = Modifier.padding(horizontal = 14.dp),
            style = TextStyle(
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(900),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )

        Spacer(Modifier.height(14.dp))

        Text(
            text = stringResource(R.string.calculated_goal_dialog_details),
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )

        Spacer(Modifier.height(32.dp))

        RoundedButton(
            text = stringResource(R.string.calculated_goal_dialog_details_btn_continue_with_recommended),
            textColorId = R.color.white, containerColorId = R.color.PrimaryColorPrimary,
            paddingValues = PaddingValues()
        ) {
            onContinue()
        }

        Spacer(Modifier.height(16.dp))

        RoundedButtonCenterContent(
            modifier = Modifier.background(colorResource(R.color.ThemeRelatedGrayOnWhite)),
            text = stringResource(R.string.calculated_goal_dialog_details_btn_setup_my_own),
            textColorId = R.color.ThemeRelatedContent,
            paddingValues = PaddingValues(),
            iconId = R.drawable.ic_edit,
            iconWidth = 24.dp, iconHeight = 24.dp,
        ) { onSetupOwn() }
        Spacer(Modifier.height(15.dp))
    }
}

@Composable
@Preview
private fun RecommendedAmountOfWaterDialogPreview() {
    RecommendedAmountOfWaterDialog(
        waterMeasureName = WaterMeasure.OUNCES.name,
        recommendedGoal = "2000",
        onContinue = {},
        onSetupOwn = {}
    )
}