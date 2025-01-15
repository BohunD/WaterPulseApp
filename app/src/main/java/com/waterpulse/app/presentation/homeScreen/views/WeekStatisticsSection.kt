package com.waterpulse.app.presentation.homeScreen.views

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.OnUserEarnedRewardListener
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.waterpulse.app.R
import com.waterpulse.app.presentation.common.RoundedButton
import com.waterpulse.app.presentation.homeScreen.formatToShortNumber
import com.waterpulse.app.presentation.util.gradientBackground
import kotlinx.coroutines.launch


@Composable
fun StatisticsChart(
    headerText: String,
    averageVolume: Float,
    statistics: List<Pair<String, Float>>,
    dailyGoal: String,
    nextButtonEnabled: Boolean,
    showDataStoredDeeply: Boolean,
    rewardedAdLoaded: Boolean,
    rewardedAd: RewardedAd?,
    onBackBtnClicked: () -> Unit,
    onNextBtnClicked: () -> Unit,
    onContinueFromDataStoredDeeply: () -> Unit,
    onRewardedAdLoaded: (Boolean)->Unit,
    onChangeRewardedAd : (RewardedAd?)->Unit
) {
    Column(
        modifier = Modifier
            .padding(start = 16.dp, end = 16.dp, top = 16.dp)
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(size = 17.dp),
                spotColor = Color.Black,
            )
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colorResource(R.color.ThemeRelatedWhiteOnWhite))
            .border(
                1.5.dp,
                color = colorResource(R.color.ThemeRelatedLines),
                shape = RoundedCornerShape(16.dp)
            ),
        horizontalAlignment = Alignment.CenterHorizontally

    ) {
        Spacer(Modifier.height(13.dp))
        Row(
            modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(painter = painterResource(R.drawable.ic_arrow_back_black),
                contentDescription = null,
                tint = colorResource(R.color.ThemeRelatedContent),
                modifier = Modifier
                    .padding(start = 16.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable { onBackBtnClicked() }
                    .padding(6.dp)
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = headerText,
                    style = TextStyle(
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )
                Text(
                    text = stringResource(R.string.in_average_l, averageVolume),
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(400),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                        textAlign = TextAlign.Center,
                    )
                )

            }

            Icon(painter = painterResource(R.drawable.ic_arrow_next_gray),
                contentDescription = null,
                tint = if (nextButtonEnabled) colorResource(R.color.ThemeRelatedContent) else colorResource(
                    R.color.ThemeRelatedTertiary
                ),
                modifier = Modifier
                    .padding(end = 16.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .then(
                        if (nextButtonEnabled)
                            Modifier.clickable {

                                onNextBtnClicked()
                            }
                        else Modifier
                    )
                    .padding(6.dp)

            )
        }

        Spacer(Modifier.height(8.dp))

        HorizontalDivider(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxWidth(),
            thickness = 1.5.dp,
            color = colorResource(R.color.ThemeRelatedLines)
        )
        val context = LocalContext.current
        val coroutineScope = rememberCoroutineScope()
        Log.e("ADVERT11", "rewardedAd: $rewardedAd")
        LaunchedEffect(rewardedAdLoaded) {
            if(!rewardedAdLoaded) {
                loadRewardedAd(context, { onRewardedAdLoaded(it) }) {
                    Log.i("ADVERT12", "OnLoaded: $it")
                    onChangeRewardedAd(it)
                }
            }
        }


        if (showDataStoredDeeply) {
            DataStoredDeeply(rewardedAdLoaded) {
                coroutineScope.launch {
                    showRewardedAd(context, rewardedAd, onChangeRewardedAd = {onChangeRewardedAd(it)}, onLoadAd = {onRewardedAdLoaded(it)}){
                        onContinueFromDataStoredDeeply()
                    }
                }
            }
        } else {
            Spacer(Modifier.height(10.dp))
            val dailyGoalInt = try {
                dailyGoal.replace(" ", "").toInt()
            } catch (e: Exception) {
                1000
            }
            WeeklyBarChart(statistics = statistics, dailyGoal = dailyGoalInt)
        }
    }
}

private fun loadRewardedAd(
    context: Context,
    onLoadAd: (Boolean)->Unit,
    onChangeRewardedAd: (RewardedAd?)->Unit
) {
    val adRequest = AdRequest.Builder().build()
    RewardedAd.load(
        context,
        "ca-app-pub-3940256099942544/5224354917",
        adRequest,
        object : RewardedAdLoadCallback() {
            override fun onAdFailedToLoad(adError: LoadAdError) {
                Log.d("ADVERT", adError.toString())
                onChangeRewardedAd(null)

            }

            override fun onAdLoaded(ad: RewardedAd) {
                Log.d("ADVERT", "Ad was loaded.")
                onLoadAd(true)
                onChangeRewardedAd(ad)
            }
        })
}

private fun showRewardedAd(context: Context, rewardedAd: RewardedAd?,
                           onLoadAd: (Boolean) -> Unit,
                           onChangeRewardedAd: (RewardedAd?)->Unit, onAdDismissed: ()->Unit){
    rewardedAd?.show(context as Activity,  {
        loadRewardedAd(context, {onLoadAd(it)}){onChangeRewardedAd(it)}
        onAdDismissed()
        onChangeRewardedAd(null)
        onLoadAd(false)
    })
}

@Composable
fun WeeklyBarChart(statistics: List<Pair<String, Float>>, dailyGoal: Int) {
    val maxValue = statistics.maxOfOrNull { it.second } ?: 1f
    val goal = formatToShortNumber(dailyGoal, 1)
    Row(
        modifier = Modifier
            .padding(vertical = 16.dp, horizontal = 11.dp)
            .fillMaxWidth()
            .height(202.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {

        val textMeasurer = rememberTextMeasurer()
        val textStyle = TextStyle(
            fontSize = 12.sp,
            fontFamily = FontFamily(Font(R.font.nunito)),
            fontWeight = FontWeight(600)
        )

        val textHeight = with(LocalDensity.current) {
            textMeasurer.measure(
                text = AnnotatedString("1l"),
                style = textStyle
            ).size.height.toDp()
        }.value * 1.5
        statistics.forEachIndexed { index, value ->
            val goalAchieved = value.second >= goal
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(horizontal = 7.dp)
                    .weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((value.second / maxValue * (164 - textHeight) + textHeight).dp)
                        .clip(RoundedCornerShape(8.dp))
                        .then(
                            if (goalAchieved) {
                                val gradientBgColors =
                                    listOf(
                                        colorResource(R.color.GradientFullBlue1),
                                        colorResource(R.color.GradientFullBlue2)
                                    )
                                Modifier.gradientBackground(gradientBgColors, angle = 270f)
                            } else
                                Modifier.background(colorResource(R.color.PrimaryColorPrimaryBG))
                        )
                ) {
                    Text(
                        text = "${value.second}l",
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 4.dp),
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(600),
                            color = if (goalAchieved) colorResource(R.color.ThemeRelatedMain) else colorResource(
                                R.color.GradientFullBlue2
                            ),
                        )
                    )
                    if (goalAchieved) {
                        Icon(
                            painter = painterResource(R.drawable.ic_tick),
                            contentDescription = null,
                            tint = colorResource(R.color.ThemeRelatedMain),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 12.dp)
                                .fillMaxWidth()
                                .height(30.dp)

                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = statistics[index].first,
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(500),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                    )
                )
            }
        }
    }
}

@Composable
private fun DataStoredDeeply(btnEnabled: Boolean, onContinueClicked: () -> Unit) {
    Log.e("ADVERT", "enabled: $btnEnabled")
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            painter = painterResource(R.drawable.ic_warning), contentDescription = null,
            modifier = Modifier
                .padding(top = 16.dp)
                .size(40.dp),
            tint = Color.Unspecified
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.this_data_is_stored_deeply_on_our_servers),
            style = TextStyle(
                fontSize = 18.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.we_need_some_time_to_calculate_it),
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            )
        )
        Spacer(Modifier.height(24.dp))
        RoundedButton(
            text = stringResource(R.string._continue),
            containerColorId = if(btnEnabled) R.color.PrimaryColorPrimary else R.color.ThemeRelatedTertiary,
            textColorId = if(btnEnabled)  R.color.white else R.color.ThemeRelatedSecondary,
            paddingValues = PaddingValues(horizontal = 32.dp),
        ) {
            onContinueClicked()
        }
        Spacer(Modifier.height(16.dp))
    }
}
