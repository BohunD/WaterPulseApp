package com.hydroguru.app.presentation.hydrationChallenge.hydrationTrack

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import com.hydroguru.app.R
import com.hydroguru.app.presentation.common.ButtonBack
import com.hydroguru.app.presentation.hydrationChallenge.hydrationTrack.viewmodel.HydrationTrackContract
import com.hydroguru.app.presentation.hydrationChallenge.hydrationTrack.viewmodel.HydrationTrackViewModel
import com.hydroguru.app.presentation.profileScreen.ProfileButton
import com.hydroguru.app.presentation.util.gradientBackground
import com.hydroguru.app.ui.mvi.use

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
    BoxWithConstraints {
        Log.d("MAX_HEIGHT", maxHeight.toString())
        if (maxHeight <= 850.dp) {

            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxSize()
                    .gradientBackground(
                        colors = listOf(
                            colorResource(R.color.GradientBlue),
                            colorResource(R.color.GradientBlue),
                            colorResource(R.color.ThemeRelatedBG),
                            colorResource(R.color.ThemeRelatedBG),
                            colorResource(R.color.ThemeRelatedBG),
                        ),
                        angle = 270f
                    ),
                horizontalAlignment = Alignment.CenterHorizontally

            ) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                ) {
                    ButtonBack { onBack() }
                }
                Spacer(Modifier.height(56.dp))
                Text(
                    text = stringResource(R.string.hydration_track_title),
                    style = TextStyle(
                        fontSize = 40.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.hydration_track_body),
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.ThemeRelatedContent),
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                ProgressView(state.daysOfChallenge, state.challengeTargetDays)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.hydration_track_keep_going),
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )
                Text(
                    text = stringResource(
                        R.string.hydration_track_days_left_to_get_days_free_pro,
                        state.challengeTargetDays - state.daysOfChallenge,
                        state.challengeTargetDays
                    ),
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(500),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )
                Spacer(Modifier.height(31.dp))
                val bottomBarHeight = with(LocalDensity.current) {
                    WindowInsetsCompat.toWindowInsetsCompat(
                        androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
                    ).systemWindowInsetBottom.toDp()
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(
                            RoundedCornerShape(16.dp)
                        )
                        .background(colorResource(R.color.ThemeRelatedMain))
                ) {
                    Box(
                        Modifier
                            //.clickable {}
                            .padding(8.dp)
                    ) {
                        ProfileButton(
                            containerColorId = R.color.ThemeRelatedMain,
                            textColorId = R.color.ThemeRelatedContent,
                            leftIconId = R.drawable.ic_challenge_calendar_with_bg,
                            leftIconSize = 36.dp,
                            text = stringResource(R.string.challenge_history_title),
                            rightText = state.completedChallenges.toString(),
                            rightIconTintId = R.color.ThemeRelatedTertiary,
                            showRightIcon = true,
                            leftIconTint = Color.Unspecified
                        ) {
                            onHistory()
                        }
                    }
                    HorizontalDivider(
                        thickness = 1.5.dp,
                        color = colorResource(R.color.ThemeRelatedLines),
                        modifier = Modifier
                            .padding(horizontal = 24.dp)
                            .fillMaxWidth()
                    )
                    Text(
                        text = stringResource(R.string.hydration_track_stop_challenge),
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(600),
                            color = colorResource(R.color.SuccessFail100),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .clip(
                                RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                event(HydrationTrackContract.Event.StopChallenge)
                                onBack()
                            }
                            .padding(horizontal = 16.dp, vertical = 20.dp)
                    )

                }
                Spacer(Modifier.height(bottomBarHeight + 24.dp))

            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .gradientBackground(
                        colors = listOf(
                            colorResource(R.color.GradientBlue),
                            colorResource(R.color.GradientBlue),
                            colorResource(R.color.ThemeRelatedBG),
                            colorResource(R.color.ThemeRelatedBG),
                            colorResource(R.color.ThemeRelatedBG),
                        ),
                        angle = 270f
                    ),
                horizontalAlignment = Alignment.CenterHorizontally

            ) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth()
                ) {
                    ButtonBack { onBack() }
                }
                Spacer(Modifier.weight(56f))
                Text(
                    text = stringResource(R.string.hydration_track_title),
                    style = TextStyle(
                        fontSize = 40.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(700),
                        color = colorResource(R.color.ThemeRelatedContent),
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.weight(8f))
                Text(
                    text = stringResource(R.string.hydration_track_body),
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.ThemeRelatedContent),
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                ProgressView(state.daysOfChallenge, state.challengeTargetDays)
                Spacer(Modifier.weight(6f))
                Text(
                    text = stringResource(R.string.hydration_track_keep_going),
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                        fontWeight = FontWeight(600),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )
                Text(
                    text = stringResource(
                        R.string.hydration_track_days_left_to_get_days_free_pro,
                        state.challengeTargetDays - state.daysOfChallenge,
                        state.challengeTargetDays
                    ),
                    style = TextStyle(
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontFamily = FontFamily(Font(R.font.nunito)),
                        fontWeight = FontWeight(500),
                        color = colorResource(R.color.ThemeRelatedContent),
                        textAlign = TextAlign.Center,
                    )
                )
                Spacer(Modifier.weight(31f))
                val bottomBarHeight = with(LocalDensity.current) {
                    WindowInsetsCompat.toWindowInsetsCompat(
                        androidx.compose.ui.platform.LocalView.current.rootView.rootWindowInsets
                    ).systemWindowInsetBottom.toDp()
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(
                            RoundedCornerShape(16.dp)
                        )
                        .background(colorResource(R.color.ThemeRelatedMain))
                ) {
                    Box(
                        Modifier
                            //.clickable {}
                            .padding(8.dp)
                    ) {
                        ProfileButton(
                            containerColorId = R.color.ThemeRelatedMain,
                            textColorId = R.color.ThemeRelatedContent,
                            leftIconId = R.drawable.ic_challenge_calendar_with_bg,
                            leftIconSize = 36.dp,
                            text = stringResource(R.string.challenge_history_title),
                            rightText = state.completedChallenges.toString(),
                            rightIconTintId = R.color.ThemeRelatedTertiary,
                            showRightIcon = true,
                            leftIconTint = Color.Unspecified
                        ) {
                            onHistory()
                        }
                    }
                    HorizontalDivider(
                        thickness = 1.5.dp,
                        color = colorResource(R.color.ThemeRelatedLines),
                        modifier = Modifier
                            .padding(horizontal = 24.dp)
                            .fillMaxWidth()
                    )
                    Text(
                        text = stringResource(R.string.hydration_track_stop_challenge),
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(600),
                            color = colorResource(R.color.SuccessFail100),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .clip(
                                RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                event(HydrationTrackContract.Event.StopChallenge)
                                onBack()
                            }
                            .padding(horizontal = 16.dp, vertical = 20.dp)
                    )

                }
                Spacer(Modifier.height(bottomBarHeight))
                Spacer(Modifier.weight(24f))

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
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.6f)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    colorResource(R.color.YellowGradientStart).copy(alpha = 0.2f),
                                    Color.Transparent,

                                    )
                            )
                        )
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.hydration_track_current_progress),
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(500),
                            color = colorResource(R.color.ThemeRelatedContent),
                            textAlign = TextAlign.Center,
                        )
                    )
                    Text(
                        text = "$currentDuration/$challengeTarget",
                        style = TextStyle(
                            fontSize = 58.69.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(800),
                            color = colorResource(R.color.ThemeRelatedContent),
                            textAlign = TextAlign.Center,
                        )

                    )
                    Text(
                        text = stringResource(R.string.hydration_track_days),
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontFamily = FontFamily(Font(R.font.nunito)),
                            fontWeight = FontWeight(500),
                            color = colorResource(R.color.ThemeRelatedContent),
                            textAlign = TextAlign.Center,
                        )
                    )
                }
            }
        }
    }
}