package com.waterpulse.app.presentation.widgetSettings

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import androidx.core.view.WindowInsetsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.waterpulse.app.R
import com.waterpulse.app.domain.models.WaterMeasure
import com.waterpulse.app.presentation.registration.enterAge.PlusMinusButton
import com.waterpulse.app.presentation.widget.HorizontalWidget
import com.waterpulse.app.presentation.widget.VerticalWidget
import com.waterpulse.app.presentation.widgetSettings.viewmodel.WidgetSettingsContract
import com.waterpulse.app.presentation.widgetSettings.viewmodel.WidgetSettingsViewModel
import com.waterpulse.app.ui.mvi.use

@Composable
fun WidgetSettingsScreen(onBackClicked:()->Unit, onGetPro: ()->Unit) {
    val viewModel: WidgetSettingsViewModel = hiltViewModel()
    val (state, event) = use(viewModel)
    val statusBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetTop.toDp()
    }
    val bottomBarHeight = with(LocalDensity.current) {
        WindowInsetsCompat.toWindowInsetsCompat(
            androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
        ).systemWindowInsetBottom.toDp()
    }
    val context = LocalContext.current.applicationContext
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(colorResource(R.color.ThemeRelatedBG))
            .padding(horizontal = 16.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 22.dp.plus(statusBarHeight))
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(colorResource(R.color.MainBG))
                .border(
                    width = 1.5.dp,
                    color = colorResource(R.color.ThemeRelatedLines),
                    shape = RoundedCornerShape(16.dp)
                )
                .clickable {
                    onBackClicked()
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back_settings),
                contentDescription = null,
                tint = colorResource(R.color.ThemeRelatedContent),
                modifier = Modifier
                    .padding(1.dp)
                    .size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Image(painter = painterResource(if(state.isProUser) R.drawable.widget_settings_pro else  R.drawable.widget_settings_not_pro),
            contentDescription = null,
            modifier = Modifier
                .padding(horizontal = 6.dp)
                .fillMaxWidth(),
            contentScale = ContentScale.FillWidth)
        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.widget_settings),
            style = TextStyle(
                fontSize = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(900),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text =
            if(state.isProUser) stringResource(R.string.set_the_amount_of_water_you_typically_drink_and_this_will_be_used_in_the_shortcut_widget)
            else stringResource(R.string.quickly_assess_your_daily_progress_directly_from_your_home_screen),
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(400),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )
        Spacer(Modifier.weight(1f))
        InputVolumeRow(
            value = state.currentVolume.toString(),
            waterMeasureName = state.waterMeasureName,
            isProUser = state.isProUser,
            onMinusClicked = {event(WidgetSettingsContract.Event.DecrementVolume)},
            onPlusClicked = {event(WidgetSettingsContract.Event.IncrementVolume)},
        )
        if (!state.isProUser){
            Text(
                text = stringResource(R.string.adding_water_intake_directly_from_your_home_screen_widget_available_only_for_pro_users),
                style = TextStyle(
                    fontSize = 14.sp,
                    lineHeight = 24.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_light)),
                    fontWeight = FontWeight(500),
                    color = colorResource(R.color.ThemeRelatedSecondary),
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.weight(1f))
        if(!state.isProUser){
            Row(modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(colorResource(R.color.ThemeRelatedWhiteOnWhite))
                .clickable { onGetPro() }
                .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically) {

                Icon(
                    painter = painterResource(R.drawable.ic_crown_default),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.get_pro),
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(500),
                        color = colorResource(R.color.ThemeRelatedContent),
                    )
                )
                Spacer(Modifier.weight(1f))

                Text(
                    text = stringResource(R.string.limited_offer),
                    style = TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 20.sp,
                        fontFamily = FontFamily(Font(R.font.sf_pro)),
                        fontWeight = FontWeight(800),
                        color = Color(0xFFFFFFFF),
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            color = Color(0xFFFF455E),
                            shape = RoundedCornerShape(size = 6.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_next_gray),
                    contentDescription = null,
                    tint = colorResource(R.color.ThemeRelatedSecondary),
                    modifier = Modifier.size(24.dp)
                )
            }

        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.confirm_changes),
            style = TextStyle(
                textAlign = TextAlign.Center,
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(700),
                color = Color(0xFFFFFFFF),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(CircleShape)
                .clickable {
                    event(WidgetSettingsContract.Event.ConfirmChanges)
                    val horizontalWidgetIntent = Intent(HorizontalWidget.UPDATE_ACTION)
                    LocalBroadcastManager
                        .getInstance(context)
                        .sendBroadcast(horizontalWidgetIntent)
                    val verticalWidgetIntent = Intent(VerticalWidget.UPDATE_ACTION)
                    LocalBroadcastManager
                        .getInstance(context)
                        .sendBroadcast(verticalWidgetIntent)
                    onBackClicked()
                }
                .background(Color(0xFF058CFA))
                .padding(16.dp)
        )
        Spacer(Modifier.height(bottomBarHeight+30.dp))

    }
}


@Composable
private fun InputVolumeRow(
    value: String,
    waterMeasureName: String,
    isProUser: Boolean,
    onMinusClicked: () -> Unit,
    onPlusClicked: () -> Unit,
) {



    Row(
        modifier = Modifier
            .padding(horizontal = 40.dp)
            .fillMaxWidth()
            .alpha(if (isProUser) 1f else 0.4f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        PlusMinusButton(
            stringResource(R.string.minus),
            backgroundColor = colorResource(R.color.ThemeRelatedBg2),
            paddingValues = PaddingValues(end = 0.dp)
        ) {
            if(isProUser)
                onMinusClicked()
        }
        Spacer(Modifier.width(20.dp))
            Text(
                text = "$value ",
                style = TextStyle(
                    fontSize = 32.sp,
                    fontFamily = FontFamily(Font(R.font.raleway_bold)),
                    fontWeight = FontWeight(900),
                    color = colorResource(R.color.ThemeRelatedContent),
                    textAlign = TextAlign.Center,
                )
            )

        Text(
            text = if (waterMeasureName == WaterMeasure.LITERS.name) stringResource(R.string.ml) else stringResource(
                R.string.oz
            ),
            style = TextStyle(
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.nunito_light)),
                color = colorResource(R.color.ThemeRelatedSecondary),
                textAlign = TextAlign.Center,

                )
        )
        PlusMinusButton(
            stringResource(R.string.plus),
            backgroundColor = colorResource(R.color.ThemeRelatedBg2),
            paddingValues = PaddingValues(start = 24.dp)
        ) {
            if(isProUser)
                onPlusClicked()
        }

    }
}


