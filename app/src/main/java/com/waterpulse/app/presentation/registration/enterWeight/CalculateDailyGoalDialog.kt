package com.waterpulse.app.presentation.registration.enterWeight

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.painterResource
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
import androidx.core.view.WindowInsetsCompat
import com.waterpulse.app.R
import com.waterpulse.app.presentation.common.RoundedButton
import com.waterpulse.app.presentation.common.RoundedButtonCenterContent
import com.waterpulse.app.presentation.login.lightGradientBackground
import com.waterpulse.app.presentation.util.gradientBackground

@Composable
internal fun CalculateDailyGoalDialog(
    onDismiss: ()->Unit,
    onWatchAd: ()->Unit,
    onGetPro: ()-> Unit,
    onEnterManually: ()-> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    Dialog(
        onDismissRequest = {
            onDismiss()},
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
                        onDismiss()
                    },
                content = {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .fillMaxHeight(0.7f)
                            .clip(RoundedCornerShape(24.dp))
                            .gradientBackground(
                                colors = listOf(
                                    colorResource(R.color.CalculateDailyGoalBGTop),
                                    colorResource(R.color.CalculateDailyGoalBGBottom)
                                ), angle = 270f
                            )
                            .padding(4.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .align(Alignment.BottomCenter)
                    ) {
                        DialogContent(onWatchAd, onGetPro, onEnterManually)
                    }
                }
            )
        }
    )

}

@Composable
private fun DialogContent(
    onWatchAdd: () -> Unit,
    onGetPro: () -> Unit,
    onEnterManually: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bottomBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetBottom.toDp()
    }
    Column(
        modifier = Modifier
            .lightGradientBackground(whiteParts = 3)
            .fillMaxSize()
            .padding(16.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
            },
        horizontalAlignment = Alignment.CenterHorizontally

    ) {
        Spacer(modifier = Modifier.weight(3.1f))
        Icon(
            painter = painterResource(R.drawable.ic_drop),
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.size(65.dp)
        )
        Spacer(modifier = Modifier.weight(3.5f))

        Text(
            text = stringResource(R.string.calculate_your_water_daily_goal),
            style = TextStyle(
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(900),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )
        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = stringResource(R.string.we_will_calculate_your_daily_water_goal_on_our_servers_with_ai_assistant),
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )
        Spacer(modifier = Modifier.weight(3.6f))
        RoundedButton (
            //modifier = Modifier.background(colorResource(R.color.PrimaryColorPrimary)),
            text = /*stringResource(R.string.watch_add_calculate_free)*/ stringResource(R.string.calculate),//TODO TEST VERSION
            textColorId = R.color.white,
            paddingValues = PaddingValues(),
            //iconId = R.drawable.empty_image,// TODO TEST VERSION change to ic_play
            iconWidth = 24.dp, iconHeight = 24.dp,
            containerColorId = R.color.PrimaryColorPrimary
        ) { onWatchAdd() }
        Spacer(modifier = Modifier.weight(1f))

        /*RoundedButtonCenterContent(
            modifier = Modifier.gradientBackground(
                colors = listOf(
                    colorResource(R.color.YellowGradientStart),
                    colorResource(R.color.YellowGradientEnd)
                ),
                angle = 0f
            ),
            text = stringResource(R.string.get_pro),
            textColorId = R.color.ThemeRelatedContent,
            paddingValues = PaddingValues(),
            iconId = R.drawable.ic_crown,
            iconWidth = 24.dp, iconHeight = 24.dp,
        ) { onGetPro() }
        Spacer(modifier = Modifier.weight(1f))*/ //TODO TEST VERSION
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
                text = stringResource(R.string.enter_manually),
                textColorId = R.color.ThemeRelatedContent,
                paddingValues = PaddingValues(),
                iconId = R.drawable.ic_edit,
                iconWidth = 24.dp, iconHeight = 24.dp,
            ) { onEnterManually() }
        }
    }
}