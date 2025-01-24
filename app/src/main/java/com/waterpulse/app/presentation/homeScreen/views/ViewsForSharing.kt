package com.waterpulse.app.presentation.homeScreen.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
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
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieComposition
import com.waterpulse.app.R
import com.waterpulse.app.presentation.common.RoundedButton
import com.waterpulse.app.presentation.util.gradientBackground


@Composable
fun TotalDrankView(
    volume: Int,
    selectedItem: String,
    onSizeCalculated: (Int, Int) -> Unit
) {
    val periods = listOf(
        stringResource(R.string.daily),
        stringResource(R.string.weekly), stringResource(R.string.quarterly),
        stringResource(R.string.yearly), stringResource(R.string.all)
    )

    Box(
        modifier = Modifier.fillMaxWidth()
            .height(400.dp)
            .background(colorResource(R.color.ThemeRelatedMain))

    ) {
        Column(
            Modifier

                .fillMaxWidth()
                .onGloballyPositioned {
                    onSizeCalculated(it.size.width, it.size.height)
                }
            ,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(60.dp))
            LazyRow(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .fillMaxWidth()
            ) {
                item {
                    Spacer(Modifier.width(11.dp))
                }
                items(periods) {
                    PeriodItem(it, it == selectedItem) { }
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(top = 26.dp)
                    .paint(
                        painterResource(id = R.drawable.total_drank_volume_bg),
                        contentScale = ContentScale.FillBounds
                    )
            ) {
                Text(
                    text = stringResource(R.string.value_ml, volume),
                    modifier = Modifier.padding(25.dp),
                    style = TextStyle(
                        fontSize = 40.93.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(900),
                        brush = Brush.verticalGradient(
                            tileMode = TileMode.Mirror,
                            colors = listOf(
                                colorResource(R.color.GradientFullBlue1),
                                colorResource(R.color.GradientFullBlue2)
                            ),
                        ),
                        textAlign = TextAlign.Center,
                    )
                )
            }
            Spacer(modifier = Modifier.height(60.dp))

        }

    }
}

@Composable
fun DailyGoalAchievedDialogView(
    isFull: Boolean,
    onSizeCalculated: (Int, Int)->Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .background(Color.Transparent)
            .onGloballyPositioned {
                onSizeCalculated(it.size.width, it.size.height)
            }
        //.background(colorResource(R.color.ThemeRelatedMain)),
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .padding(bottom = 60.dp)
                    .fillMaxWidth(0.9f)
                    .background(Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
                Column {
                    Spacer(Modifier.height(79.dp))
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .fillMaxWidth()
                            .border(
                                width = 3.dp,
                                color = colorResource(R.color.PrimaryColorPrimaryBG),
                                shape = RoundedCornerShape(24.dp)
                            )
                            .gradientBackground(
                                listOf(
                                    colorResource(R.color.GradientBlue),
                                    colorResource(R.color.MainBG),
                                    colorResource(R.color.MainBG),
                                    colorResource(R.color.MainBG),
                                ), angle = 270f
                            )
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val text =
                            if (isFull) stringResource(R.string.daily_goal_achieved) else stringResource(
                                R.string._50_of_dail_goal_achieved
                            )
                        Text(
                            text = text,
                            modifier = Modifier.padding(top = 130.dp),
                            style = TextStyle(
                                fontSize = 32.sp,
                                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                                fontWeight = FontWeight(900),
                                color = colorResource(R.color.ThemeRelatedContent),
                                textAlign = TextAlign.Center,
                            )
                        )
                        Text(
                            text = stringResource(R.string.share_your_achievements_with_friends),
                            modifier = Modifier.padding(top = 7.dp),
                            style = TextStyle(
                                fontSize = 16.sp,
                                fontFamily = FontFamily(Font(R.font.nunito)),
                                fontWeight = FontWeight(600),
                                color = colorResource(R.color.ThemeRelatedContent),
                                textAlign = TextAlign.Center,
                            )
                        )
                        Spacer(Modifier.height(30.dp))
                        RoundedButton(
                            text = stringResource(R.string.great),
                            paddingValues = PaddingValues(),
                            textColorId = R.color.white,
                            containerColorId = R.color.PrimaryColorPrimary
                        ) {  }

                        Spacer(modifier = Modifier.height(12.dp))

                        Spacer(modifier = Modifier.height(24.dp))

                    }
                }
                val imageId = if (isFull)
                    R.drawable.cup_golden
                else R.drawable.cup_silver
                Image(
                    painter = painterResource(imageId),
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .size(180.dp)
                )
            }
            if(isFull)
            {
                val preloaderLottieComposition by rememberLottieComposition(
                    LottieCompositionSpec.RawRes(
                        R.raw.confeti
                    )
                )

                LottieAnimation(
                    composition = preloaderLottieComposition,
                    progress = 0.3f,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

    }


}
