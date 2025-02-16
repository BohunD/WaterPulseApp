package com.waterpulse.app.presentation.hydrationChallenge.hydrationTrack

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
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
import com.waterpulse.app.R
import com.waterpulse.app.presentation.common.ButtonBack
import com.waterpulse.app.presentation.common.formatNumberWithSpaces
import com.waterpulse.app.presentation.hydrationChallenge.hydrationTrack.viewmodel.HydrationTrackContract
import com.waterpulse.app.presentation.hydrationChallenge.hydrationTrack.viewmodel.HydrationTrackViewModel
import com.waterpulse.app.presentation.profileScreen.ProfileButton
import com.waterpulse.app.presentation.util.gradientBackground
import com.waterpulse.app.ui.mvi.use

@Composable
fun HydrationTrackScreen(
    onHistory: () -> Unit,
    onBack: () -> Unit,
) {
    val viewModel = hiltViewModel<HydrationTrackViewModel>()
    val (state, event) = use(viewModel)
    LaunchedEffect(Unit) {
        event(HydrationTrackContract.Event.GetData)
    }
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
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
            text = stringResource(R.string.hydration_track),
            style = TextStyle(
                fontSize = 40.sp,
                fontFamily = FontFamily(Font(R.font.nunito_bold)),
                fontWeight = FontWeight(700),
                color = colorResource(R.color.ThemeRelatedContent),
            ),
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.keep_up_the_habit_and_your_body_will_thank_you),
            style = TextStyle(
                fontSize = 16.sp,
                lineHeight = 24.sp,
                fontFamily = FontFamily(Font(R.font.nunito)),
                fontWeight = FontWeight(600),
                color = colorResource(R.color.ThemeRelatedContent),
            ),
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(19.dp))
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .padding(top = 34.dp)
                    .fillMaxWidth()
                    .height(350.dp)
                    .gradientBackground(
                        colors = listOf(
                            colorResource(R.color.PrimaryColorPrimary).copy(alpha = 0.5f),
                            Color.Transparent
                        ),
                        angle = 270f
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ProfileButton(
                    containerColorId = R.color.ThemeRelatedMain,
                    textColorId = R.color.ThemeRelatedContent,
                    leftIconId = R.drawable.ic_challenge_calendar_with_bg,
                    leftIconSize = 36.dp,
                    text = stringResource(R.string.challenge_history),
                    rightText = state.completedChallenges.toString(),
                    rightIconTintId = R.color.ThemeRelatedTertiary,
                    showRightIcon = true
                ) {
                    onHistory()
                }
                Spacer(Modifier.height(19.dp))
                Text(
                    text = "Current progress",
                    style = TextStyle(
                        fontSize = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(800),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    ),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.you_re_making_great_progress_staying_hydrated_helps_with_energy_focus_and_overall_well_being),
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(500),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )
                Spacer(Modifier.height(6.dp))
                ProgressView(state.daysOfChallenge, state.challengeTargetDays)

                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.keep_going),
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(800),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )
                Text(
                    text = "${state.challengeTargetDays - state.daysOfChallenge} Days left to get ${state.challengeTargetDays} Days Free Pro",
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(500),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )
                val bottomBarHeight = with(LocalDensity.current) {
                    WindowInsetsCompat.toWindowInsetsCompat(
                        androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
                    ).systemWindowInsetBottom.toDp()
                }
                Spacer(Modifier.height(34.dp+bottomBarHeight))

            }

        }
    }
}

@Composable
private fun ProgressView(currentDuration: Int, challengeTarget: Int) {
    Box(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth()
            .aspectRatio(1f)
            .padding(start = 12.dp, end = 12.dp, bottom = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .shadow(
                    shape = CircleShape,
                    elevation = 30.dp,
                    spotColor = Color.Gray,
                    ambientColor = Color.Gray
                )
                .fillMaxSize(0.98f)
                .clip(CircleShape)
                .background(Color.Transparent)
        )
        Box(
            Modifier
                .padding(top = 14.dp, start = 12.dp, end = 12.dp)
                .fillMaxSize()
                .aspectRatio(1f)
                .clip(CircleShape)
                .gradientBackground(
                    colors = listOf(
                        colorResource(R.color.LightBlueGradientProgressBorder),
                        colorResource(R.color.ThemeRelatedBG),
                        colorResource(R.color.ThemeRelatedBG),
                    ),
                    angle = 270f
                )
                .padding(12.dp)
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .background(colorResource(R.color.ThemeRelatedMain)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = {
                        currentDuration.toFloat() / if (challengeTarget != 0) challengeTarget.toFloat() else 1f
                    },
                    trackColor = colorResource(R.color.ProgressTrackGray),
                    color = colorResource(R.color.YellowProgressIndicator),
                    strokeWidth = 12.dp,
                    gapSize = (-12).dp,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxSize()

                )
                Text(
                    text = "$currentDuration/$challengeTarget",
                    style = TextStyle(
                        fontSize = 58.69.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(800),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    ),
                    modifier = Modifier
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    colorResource(R.color.YellowGradientStart).copy(alpha = 0.2f),
                                    Color.Transparent,

                                    )
                            )
                        )
                        .padding(40.dp)
                )
            }
        }
    }
}