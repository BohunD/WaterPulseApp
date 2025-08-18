package com.hydroguru.app.presentation.hydrationChallenge.challengeHistory

import android.app.Activity
import android.view.ViewGroup
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import com.hydroguru.app.R
import com.hydroguru.app.presentation.common.ButtonBack
import com.hydroguru.app.presentation.hydrationChallenge.challengeHistory.viewmodel.ChallengeHistoryContract
import com.hydroguru.app.presentation.hydrationChallenge.challengeHistory.viewmodel.ChallengeHistoryViewModel
import com.hydroguru.app.presentation.hydrationChallenge.challengeHistory.views.HistorySharingView
import com.hydroguru.app.presentation.util.ShareView
import com.hydroguru.app.presentation.util.gradientBackground
import com.hydroguru.app.ui.mvi.use
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun ChallengeHistoryScreen(onBack: () -> Unit) {
    val viewModel: ChallengeHistoryViewModel = hiltViewModel()
    val (state, event) = use(viewModel)
    LaunchedEffect(Unit) {
        event(ChallengeHistoryContract.Event.GetData)
    }
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.ThemeRelatedBG))
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 16.dp)
        ) {
            ButtonBack { onBack() }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.challenge_history_title),
            style = TextStyle(
                fontSize = 40.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.ThemeRelatedContent),
            ),
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(17.dp))
        Row(
            modifier = Modifier
                .padding(horizontal = 7.dp)
                .fillMaxWidth()
        ) {
            FinishedChallengesNumberSection(
                modifier = Modifier.weight(1f),
                imageId = R.drawable.reward_3_days,
                challengesNumber = state.completed3DaysChallenges.size,
                text = stringResource(R.string.hydration_track_3_days_streak),
                gradientColorId = R.color.ThemeRelatedSecondary
            )
            FinishedChallengesNumberSection(
                modifier = Modifier.weight(1f),
                imageId = R.drawable.reward_7_days,
                challengesNumber = state.completed7DaysChallenges.size,
                text = stringResource(R.string.hydration_track_7_days_streak),
                gradientColorId = R.color.PrimaryColorPrimary
            )
            FinishedChallengesNumberSection(
                modifier = Modifier.weight(1f),
                imageId = R.drawable.reward_30_days,
                challengesNumber = state.completed30DaysChallenges.size,
                text = stringResource(R.string.hydration_track_90_days_streak),
                gradientColorId = R.color.ChallengeYellowGradientEnd
            )
        }
        Spacer(Modifier.height(17.dp))
        Box(modifier = Modifier.fillMaxWidth()) {
            var heightSharingView by remember { mutableStateOf<Int?>(null) }
            var widthSharingView by remember { mutableStateOf<Int?>(null) }
            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .shadow(
                        shape = RoundedCornerShape(16.dp),
                        elevation = 8.dp,
                        spotColor = Color.Gray,
                        ambientColor = Color.Gray
                    )
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        event(ChallengeHistoryContract.Event.LogShareAnalytics)
                        val shareView = ShareView(context, null, 0)
                        shareView.setContent {
                            HistorySharingView(
                                state
                            ) { width, height ->
                                heightSharingView = height
                                widthSharingView = width
                            }

                        }

                        val rootView =
                            (context as? Activity)?.findViewById<ViewGroup>(android.R.id.content)
                        rootView?.addView(shareView)

                        shareView.post {
                            if (heightSharingView != null && widthSharingView != null) {
                                shareView.setDimensions(heightSharingView!!, widthSharingView!!)

                                shareView.post {
                                    shareView.run { captureAndShare(context.getString(R.string.share_view_sharing_text)) }
                                    rootView?.removeView(shareView)
                                }
                            }
                        }
                    }
                    .background(colorResource(R.color.ThemeRelatedMain))
                    .padding(vertical = 8.dp, horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_share),
                    contentDescription = "share",
                    tint = colorResource(R.color.ThemeRelatedContent),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.home_btn_share_with_friends),
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.ThemeRelatedContent),
                    )
                )
            }
        }
        Spacer(Modifier.height(31.dp))
        Text(
            text = stringResource(R.string.challenge_history_history),
            style = TextStyle(
                fontSize = 18.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(800),
                color = colorResource(R.color.ThemeRelatedContent),
                textAlign = TextAlign.Center,
            ),
            modifier = Modifier.padding(horizontal = 16.dp)

        )
        val bottomBarHeight = with(LocalDensity.current) {
            WindowInsetsCompat.toWindowInsetsCompat(
                androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
            ).systemWindowInsetBottom.toDp()
        }
        Spacer(Modifier.height(16.dp))
        LazyColumn(
            modifier = Modifier
                .padding(start = 17.dp, end = 15.dp)
                .clip(RoundedCornerShape(topEnd = 16.dp, topStart = 16.dp))
        ) {
            val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            val outputFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

            items(state.allCompletedChallenges) {
                val imageId = when (it.durationDays) {
                    3 -> R.drawable.reward_3_days
                    7 -> R.drawable.reward_7_days
                    30 -> R.drawable.reward_30_days
                    else -> R.drawable.reward_30_days
                }

                val finishDate = try {
                    LocalDateTime.parse(it.finishDateTime, inputFormatter).format(outputFormatter)
                } catch (e: Exception) {
                    ""
                }

                if (it.durationDays != null && it.rewardProDays != null)
                    HistoryItem(
                        imageId,
                        streakDays = it.durationDays,
                        proDays = it.rewardProDays,
                        date = finishDate
                    )
            }

            item {
                Spacer(Modifier.height(28.dp + bottomBarHeight))
            }
        }

    }
}

@Composable
private fun HistoryItem(
    imageId: Int,
    streakDays: Int,
    proDays: Int,
    date: String,
) {
    Row(
        modifier = Modifier
            .padding(top = 4.dp, bottom = 4.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colorResource(R.color.ThemeRelatedMain))
            .padding(start = 7.dp, top = 5.dp, end = 16.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(imageId),
            contentDescription = null,
            modifier = Modifier.height(88.dp),
            contentScale = ContentScale.FillHeight
        )
        Spacer(Modifier.width(5.dp))
        Column {
            Text(
                text = stringResource(R.string.hydration_track_days_streak, streakDays),
                style = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(700),
                    color = colorResource(R.color.ThemeRelatedContent),
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                Text(
                    text = stringResource(R.string.challenge_history_received),
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_light)),
                        fontWeight = FontWeight(400),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                    )
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = date,
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Right,
                    )
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                Text(
                    text = stringResource(R.string.challenge_history_reward),
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_light)),
                        fontWeight = FontWeight(400),
                        color = colorResource(R.color.ThemeRelatedSecondary),
                    )
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = stringResource(R.string.hydration_challenge_reward_days_free_pro, proDays),
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Right,
                    )
                )
            }
        }
    }
}

@Composable
private fun FinishedChallengesNumberSection(
    modifier: Modifier,
    imageId: Int,
    challengesNumber: Int,
    text: String,
    gradientColorId: Int,
    mainTextColorId: Int = R.color.ThemeRelatedContent,
    streakTextColorId: Int = R.color.ThemeRelatedSecondary,
    backgroundColorId: Int = R.color.ThemeRelatedMain
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .shadow(
                shape = RoundedCornerShape(16.dp),
                elevation = 6.dp,
                spotColor = Color.Gray,
                ambientColor = Color.Gray
            )
            .padding(horizontal = 3.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(colorResource(backgroundColorId))
            .gradientBackground(
                colors = listOf(
                    colorResource(gradientColorId).copy(alpha = 0.3f),
                    colorResource(backgroundColorId),
                    colorResource(backgroundColorId)
                ),
                angle = 270f
            )
            .padding(vertical = 16.dp)
    ) {

        Image(
            painter = painterResource(imageId),
            contentDescription = null,
            modifier = Modifier.height(95.dp),
            contentScale = ContentScale.FillHeight
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = "$challengesNumber",
            style = TextStyle(
                fontSize = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(700),
                color = colorResource(mainTextColorId),
                textAlign = TextAlign.Center,
            )
        )
        Text(
            text = text,
            style = TextStyle(
                fontSize = 14.sp,
                fontFamily = FontFamily(Font(R.font.nunito_light)),
                fontWeight = FontWeight(400),
                color = colorResource(streakTextColorId),
            ),
            maxLines = 1
        )
    }
}
