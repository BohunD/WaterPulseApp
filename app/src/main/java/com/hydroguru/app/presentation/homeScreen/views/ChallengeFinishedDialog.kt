package com.hydroguru.app.presentation.homeScreen.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.hydroguru.app.R
import com.hydroguru.app.presentation.util.gradientBackground
import com.hydroguru.app.presentation.util.rememberHapticFeedbackHelper

@Composable
fun ChallengeFinishedDialog(
    challengeDuration: Int,
    challengeReward: Int,
    onDismiss: () -> Unit,
    onClaimReward: () -> Unit,
) {
    val hapticHelper = rememberHapticFeedbackHelper()
    hapticHelper.medium()
    Dialog(
        onDismissRequest = {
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
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 60.dp)
                        .fillMaxWidth(0.9f)
                        .background(Color.Transparent),
                    contentAlignment = Alignment.Center
                ) {
                    Column {
                        Spacer(Modifier.height(42.dp))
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

                            Text(
                                text = stringResource(R.string.challenge_finished_dialog_header),
                                modifier = Modifier.padding(top = 56.dp),
                                style = TextStyle(
                                    fontSize = 28.sp,
                                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                                    fontWeight = FontWeight(800),
                                    color = colorResource(R.color.ThemeRelatedContent),
                                    textAlign = TextAlign.Center,
                                )
                            )
                            val annotatedString = buildAnnotatedString {
                                append(stringResource(R.string.challenge_finished_dialog_you_ve_completed_your))
                                withStyle(
                                    style = SpanStyle(
                                        fontFamily = FontFamily(Font(R.font.nunito_bold)),
                                        fontWeight = FontWeight(700)
                                    )
                                ) {
                                    append(stringResource(R.string.challenge_finished_dialog_days, challengeDuration))
                                }
                                append(stringResource(R.string.challenge_finished_dialog_body))
                            }

                            Text(
                                text = annotatedString,
                                modifier = Modifier.padding(top = 12.dp),
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    fontFamily = FontFamily(Font(R.font.nunito)),
                                    fontWeight = FontWeight(600),
                                    color = colorResource(R.color.ThemeRelatedContent),
                                    textAlign = TextAlign.Center,
                                )
                            )
                            Spacer(Modifier.height(24.dp))
                            HorizontalDivider(
                                modifier = Modifier.fillMaxWidth(),
                                thickness = 1.dp,
                                color = colorResource(R.color.ThemeRelatedLines)
                            )
                            Spacer(Modifier.height(24.dp))
                            Text(
                                text = stringResource(
                                    R.string.challenge_finished_dialog_reward_unlocked_days_of_free_pro,
                                    challengeReward
                                ),
                                style = TextStyle(
                                    fontSize = 18.sp,
                                    fontFamily = FontFamily(Font(R.font.nunito_bold)),
                                    fontWeight = FontWeight(800),
                                    color = colorResource(R.color.ThemeRelatedContent),
                                    textAlign = TextAlign.Center,
                                )
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.challenge_finished_dialog_body_bottom),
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

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(46.dp))
                                    .background(color = colorResource(R.color.PrimaryColorPrimary))
                                    .clickable {
                                        onClaimReward()
                                        onDismiss()
                                    }
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = stringResource(R.string.challenge_finished_dialog_confirm_btn),
                                    style = TextStyle(
                                        fontSize = 18.sp,
                                        fontFamily = FontFamily(Font(R.font.nunito)),
                                        fontWeight = FontWeight(700),
                                        color = colorResource(R.color.white)
                                    )
                                )
                                Text(
                                    text = stringResource(R.string.challenge_finished_dialog_days_free_pro, challengeReward),
                                    style = TextStyle(
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily(Font(R.font.nunito)),
                                        fontWeight = FontWeight(700),
                                        color = colorResource(R.color.white).copy(alpha = 0.5f),
                                    )
                                )
                            }
                            Spacer(Modifier.height(24.dp))
                        }
                    }
                    Image(
                        painter = painterResource(R.drawable.ic_logo_smile),
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .size(81.dp)
                    )
                }
                AnimatedPreloader(Modifier.fillMaxSize())
            }
        }
    )

}

@Preview
@Composable
fun ChallengeFinishedDialogPreview() {
    ChallengeFinishedDialog(7, 14, {}) { }
}