package com.hydroguru.app.presentation.hydrationChallenge.challengeHistory.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.hydroguru.app.presentation.hydrationChallenge.challengeHistory.viewmodel.ChallengeHistoryContract
import com.hydroguru.app.presentation.util.gradientBackground


@Composable
internal fun HistorySharingView(
    state: ChallengeHistoryContract.State,
    onSizeCalculated: (Int, Int)->Unit
) {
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
                    colorResource(R.color.GradientFullBlue1),
                    colorResource(R.color.GradientFullBlue2),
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
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(3.dp))
                Text(
                    text = stringResource(R.string.app_name_lowercase),
                    style = TextStyle(
                        fontSize = 8.sp,
                        lineHeight = 18.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.white),
                        textAlign = TextAlign.Center,
                    )
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.share_view_my_hydration_challenge),
                    style = TextStyle(
                        fontSize = 16.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.white),
                    ),
                    modifier = Modifier.weight(0.8f)
                )
                Row(modifier = Modifier.weight(1.1f)) {
                    FinishedChallengesNumberSectionSharing(
                        modifier = Modifier.weight(1f),
                        imageId = R.drawable.reward_3_days,
                        challengesNumber = state.completed3DaysChallenges.size,
                        text = stringResource(R.string.hydration_track_3_days_streak),
                        gradientColorId = R.color.ThemeRelatedLines,

                        )
                    FinishedChallengesNumberSectionSharing(
                        modifier = Modifier.weight(1f),
                        imageId = R.drawable.reward_7_days,
                        challengesNumber = state.completed7DaysChallenges.size,
                        text = stringResource(R.string.hydration_track_7_days_streak),
                        gradientColorId = R.color.SharingHistoryItem7DaysBg,

                        )
                    FinishedChallengesNumberSectionSharing(
                        modifier = Modifier.weight(1f),
                        imageId = R.drawable.reward_30_days,
                        challengesNumber = state.completed30DaysChallenges.size,
                        text = stringResource(R.string.hydration_track_90_days_streak),
                        gradientColorId = R.color.ChallengeYellowGradientEnd,
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            LetsHydrateImage()
        }
    }
}



@Composable
fun LetsHydrateImage() {
    Row(
        modifier = Modifier
            .padding( bottom = 8.dp)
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
                    fontSize = 10.sp,
                    fontFamily = FontFamily(Font(R.font.nunito)),
                    fontWeight = FontWeight(800),
                    color = colorResource(R.color.white),
                )
            )
            Text(
                text = stringResource(R.string.share_view_tracking_your_water_intake_has_never_been_easier),
                style = TextStyle(
                    fontSize = 7.sp,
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
            modifier = Modifier.width(70.dp)
        )
    }
}


@Composable
private fun FinishedChallengesNumberSectionSharing(
    modifier: Modifier,
    imageId: Int,
    challengesNumber: Int,
    text: String,
    gradientColorId: Int,
) {
    Box(modifier.shadow(
        shape = RoundedCornerShape(8.dp),
        elevation = 6.dp,
        spotColor = Color.Gray,
        ambientColor = Color.Gray
    )
        .padding(horizontal = 3.dp)
        .clip(RoundedCornerShape(9.dp))
        .gradientBackground(
            colors = listOf(
                colorResource(gradientColorId).copy(alpha = 0.4f),
                colorResource(R.color.SharingHistoryItemBg)
            ),
            angle = 270f
        )
        .padding(1.dp)

    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(colorResource(R.color.SharingHistoryItemBg))
                .gradientBackground(
                    colors = listOf(
                        colorResource(gradientColorId).copy(alpha = 0.3f),
                        colorResource(R.color.SharingHistoryItemBg),
                        colorResource(R.color.SharingHistoryItemBg)
                    ),
                    angle = 270f
                )
                .padding(vertical = 6.dp)
        ) {

            Image(
                painter = painterResource(imageId),
                contentDescription = null,
                modifier = Modifier.height(56.dp),
                contentScale = ContentScale.FillHeight
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "$challengesNumber",
                style = TextStyle(
                    fontSize = 12.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                    fontWeight = FontWeight(700),
                    color = colorResource(R.color.white),
                    textAlign = TextAlign.Center,
                )
            )
            Text(
                text = text,
                style = TextStyle(
                    fontSize = 8.sp,
                    fontFamily = FontFamily(Font(R.font.nunito_light)),
                    fontWeight = FontWeight(400),
                    color = colorResource(R.color.NeurtalsAlphaL50,),
                ),
                maxLines = 1
            )
        }
    }
}