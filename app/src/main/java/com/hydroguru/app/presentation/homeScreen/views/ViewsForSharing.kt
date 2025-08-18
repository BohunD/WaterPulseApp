package com.hydroguru.app.presentation.homeScreen.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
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
import com.hydroguru.app.R
import com.hydroguru.app.domain.models.WaterMeasure
import com.hydroguru.app.presentation.util.UnitConverter
import com.hydroguru.app.presentation.util.gradientBackground


@Composable
fun TotalDrankView(
    volume: Int,
    periodType: String,
    periodInterval: String,
    waterMeasureName: String,
    onSizeCalculated: (Int, Int) -> Unit,
) {


    val period = when (periodType) {
        stringResource(R.string.home_statistics_option_daily) -> stringResource(R.string.home_statistics_option_daily)
        stringResource(R.string.home_statistics_option_weekly) -> stringResource(R.string.home_statistics_option_weekly)
        stringResource(R.string.home_statistics_option_quarterly) -> stringResource(R.string.home_statistics_option_quarterly)
        stringResource(R.string.home_statistics_option_yearly) -> stringResource(R.string.share_view_annual)
        stringResource(R.string.home_statistics_option_all) -> stringResource(R.string.share_view_all_time)
        else -> ""
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned {
                onSizeCalculated(it.size.width, it.size.height)
            }
            .wrapContentHeight()
            .gradientBackground(
                colors =
                listOf(
                    colorResource(R.color.BlueShareViewGradient1),
                    colorResource(R.color.BlueShareViewGradient2),
                ),
                angle = 270f
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_logo_smile),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = stringResource(R.string.app_name_lowercase),
                    style = TextStyle(
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.white),
                        textAlign = TextAlign.Center,
                    )
                )
                Spacer(Modifier.weight(1f))
                Text(
                    modifier = Modifier
                        .clip(RoundedCornerShape(51.dp))
                        .background(colorResource(R.color.NeurtalsAlphaL20))
                        .border(
                            width = 0.5.dp,
                            colorResource(R.color.white),
                            RoundedCornerShape(51.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    text = periodInterval,
                    style = TextStyle(
                        fontSize = 10.sp,
                        lineHeight = 20.44.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_light)),
                        fontWeight = FontWeight(400),
                        color = colorResource(R.color.white),
                        textAlign = TextAlign.Center,
                    )
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.share_view_my),
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_light)),
                        fontWeight = FontWeight(400),
                        color = Color(0xFFFFFFFF),
                        textAlign = TextAlign.Center,
                    )
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.wrapContentSize()
                ) {
                    Image(
                        painter = painterResource(R.drawable.message_period_type_background),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.matchParentSize()
                    )
                    Text(
                        text = period,
                        style = TextStyle(
                            fontSize = 20.sp,
                            fontFamily = FontFamily(Font(R.font.nunito_bold)),
                            fontWeight = FontWeight.W600,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    )
                }

                Text(
                    text = stringResource(R.string.share_view_water_consumption),
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_light)),
                        fontWeight = FontWeight(400),
                        color = Color(0xFFFFFFFF),
                        textAlign = TextAlign.Center,
                    )
                )

            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = if(waterMeasureName == WaterMeasure.LITERS.name) "$volume " else "${UnitConverter.millilitersToOunces(volume)} ",
                    style = TextStyle(
                        fontSize = 40.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )
                )
                Text(
                    text = if(waterMeasureName == WaterMeasure.LITERS.name) stringResource(R.string.setup_goal_ml_placeholder) else stringResource(R.string.setup_goal_oz_placeholder),
                    style = TextStyle(
                        fontSize = 40.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_light)),
                        fontWeight = FontWeight(400),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )
                )
            }
            Spacer(Modifier.height(4.dp))
        }
        Spacer(Modifier.height(22.dp))
        LetsHydrateImage()
    }
}


@Composable
fun DailyGoalAchievedDialogView(
    isFull: Boolean,
    currentVolume: String,
    goalVolume: String,
    onSizeCalculated: (Int, Int) -> Unit,
) {
    Box(
        modifier = Modifier
            .wrapContentHeight()
            .fillMaxWidth()
            .gradientBackground(
                colors =
                listOf(
                    colorResource(R.color.BlueShareViewGradient1),
                    colorResource(R.color.BlueShareViewGradient2),
                ),
                angle = 270f
            )
    ) {
        Image(
            painter = painterResource(if (isFull) R.drawable.sunrise_golden else R.drawable.sunrise_silver),
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.matchParentSize(),
            contentDescription = null
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned {
                    onSizeCalculated(it.size.width, it.size.height)
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth().padding(top = 16.dp).wrapContentHeight()) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_logo_smile),
                            contentDescription = null,
                            tint = Color.Unspecified,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = stringResource(R.string.app_name_lowercase),
                            style = TextStyle(
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                fontFamily = FontFamily(Font(R.font.nunito)),
                                fontWeight = FontWeight(700),
                                color = colorResource(R.color.white),
                                textAlign = TextAlign.Center,
                            )
                        )
                    }
                    Spacer(Modifier.height(44.dp))
                    Text(
                        text = if (isFull) "100%" else "50%",
                        style = TextStyle(
                            fontSize = 36.sp,
                            fontFamily = FontFamily(Font(R.font.nunito_bold)),
                            fontWeight = FontWeight(900),
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )
                    )
                    Text(
                        text = stringResource(R.string.share_view_of_daily_goal_achieved),
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontFamily = FontFamily(Font(R.font.nunito_light)),
                            fontWeight = FontWeight(500),
                            color = colorResource(R.color.white),
                        )
                    )
                    Spacer(Modifier.height(22.dp))

                }
                Spacer(Modifier.weight(1f))
                Column(
                    modifier = Modifier.padding(top = 5.dp, end = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(modifier = Modifier
                            .shadow(
                                elevation = 20.dp,
                                spotColor = Color.Black,
                                ambientColor = Color.Black
                            )
                            .padding(bottom = 13.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF121212))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            if(isFull){
                                Icon(painter = painterResource(R.drawable.ic_tick_golden),
                                    tint = Color.Unspecified,
                                    contentDescription = null,
                                    modifier = Modifier.padding(end = 3.dp).size(12.dp))
                            }
                            Text(
                                text = "$currentVolume mL/$goalVolume mL",
                                style = TextStyle(
                                    fontSize = 10.sp,
                                    lineHeight = 10.sp,
                                    fontFamily = FontFamily(Font(R.font.nunito_light)),
                                    fontWeight = FontWeight(400),
                                    color = colorResource(R.color.white),
                                    textAlign = TextAlign.Center,
                                )
                            )
                        }
                        Box(
                            modifier = Modifier
                                .padding(bottom = 10.dp)
                                .size(6.dp)
                                .rotate(45f)
                                .background(Color(0xFF121212))
                                .align(Alignment.BottomCenter)
                        )
                    }
                    Image(painter = painterResource(if(isFull) R.drawable.cup_golden else R.drawable.cup_silver),
                        contentDescription = null,
                        )
                }
            }
            LetsHydrateImage()
        }
    }
}

@Composable
fun LetsHydrateImage() {
    Row(
        modifier = Modifier
            .padding(start = 16.dp, bottom = 16.dp, end = 16.dp)
            .fillMaxWidth()
            .shadow(elevation = 20.dp, shape = RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF121212))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = stringResource(R.string.share_view_let_s_hydrate_smart),
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(800),
                    color = colorResource(R.color.white),
                )
            )
            Text(
                text = stringResource(R.string.share_view_tracking_your_water_intake_has_never_been_easier),
                style = TextStyle(
                    fontSize = 9.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_light)),
                    fontWeight = FontWeight(500),
                    color = colorResource(R.color.white),
                )
            )
        }
        Spacer(Modifier.weight(1f))
        Image(
            painter = painterResource(R.drawable.get_on_google_play),
            contentDescription = null,
            modifier = Modifier.width(80.dp)
        )
    }
}



